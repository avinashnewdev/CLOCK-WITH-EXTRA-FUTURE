package com.avinash.chronos.steps

import com.avinash.chronos.data.CoreLogic
import com.avinash.chronos.data.LocalStore
import com.avinash.chronos.data.WearStepDataProtocol
import com.avinash.chronos.ui.ChronosClockWidgetProvider
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Receives durable minute buckets from the Wear OS companion. Each bucket is persisted before
 * any derived UI is refreshed. Re-delivered data is safe because the phone stores max per minute.
 */
class WearStepDataListenerService : WearableListenerService() {
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        try {
            for (event in dataEvents) {
                if (event.type != DataEvent.TYPE_CHANGED) continue
                val item = event.dataItem
                val data = DataMapItem.fromDataItem(item).dataMap
                val minuteEpoch = if (data.containsKey(WearStepDataProtocol.KEY_MINUTE_EPOCH)) {
                    data.getLong(WearStepDataProtocol.KEY_MINUTE_EPOCH)
                } else -1L
                val steps = if (data.containsKey(WearStepDataProtocol.KEY_STEPS)) {
                    data.getInt(WearStepDataProtocol.KEY_STEPS)
                } else -1
                val schema = if (data.containsKey(WearStepDataProtocol.KEY_SCHEMA)) {
                    data.getInt(WearStepDataProtocol.KEY_SCHEMA)
                } else -1
                val nowMinute = System.currentTimeMillis() / 60_000L
                if (!WearStepDataProtocol.acceptsMinute(
                        path = item.uri.path,
                        schemaVersion = schema,
                        minuteEpoch = minuteEpoch,
                        steps = steps,
                        nowMinuteEpoch = nowMinute
                    )
                ) continue

                LocalStore.setWatchStepMinute(this, minuteEpoch, steps)
                LocalStore.putLong(this, "wear_last_sync_at_ms", System.currentTimeMillis())

                val eventDate = Instant.ofEpochMilli(minuteEpoch * 60_000L)
                    .atZone(ZoneId.systemDefault()).toLocalDate()
                if (eventDate != LocalDate.now()) LocalStore.refreshArchivedStepDay(this, eventDate)

                // A delayed sync of old data must not masquerade as current activity.
                val updatedAt = if (data.containsKey(WearStepDataProtocol.KEY_UPDATED_AT)) {
                    data.getLong(WearStepDataProtocol.KEY_UPDATED_AT)
                } else 0L
                val wallNow = System.currentTimeMillis()
                if (WearStepDataProtocol.isRecentUpdateTimestamp(updatedAt, wallNow)) {
                    LocalStore.putLong(
                        this,
                        "lastStepAtMs",
                        maxOf(LocalStore.getLong(this, "lastStepAtMs", 0L), updatedAt)
                    )
                }

                val phoneTotal = LocalStore.getLong(this, StepTrackingService.KEY_DAILY, 0L)
                val mergedToday = LocalStore.mergedStepTotalForDate(this, LocalDate.now(), phoneTotal)
                StepGoalNotifier.check(this, mergedToday)
                ChronosClockWidgetProvider.refreshAll(this)
            }
        } finally {
            dataEvents.release()
        }
    }

    override fun onPeerConnected(node: com.google.android.gms.wearable.Node) {
        LocalStore.putString(this, "wear_peer_name", node.displayName)
        LocalStore.putBoolean(this, "wear_peer_connected", true)
        LocalStore.putLong(this, "wear_peer_last_seen_at_ms", System.currentTimeMillis())
    }

    override fun onPeerDisconnected(node: com.google.android.gms.wearable.Node) {
        LocalStore.putBoolean(this, "wear_peer_connected", false)
    }
}
