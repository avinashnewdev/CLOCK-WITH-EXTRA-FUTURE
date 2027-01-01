package com.avinash.chronos.alarm

import com.avinash.chronos.data.TimerItem

/** Pure state transitions shared by notification actions and deterministic unit tests. */
object TimerCountdownNotificationLogic {
    const val ONE_MINUTE_MS = 60_000L

    fun remainingMillis(timer: TimerItem, nowMs: Long): Long =
        if (timer.running) (timer.endAtMs - nowMs).coerceAtLeast(0L)
        else timer.remainingMs.coerceAtLeast(0L)

    fun formatCountdown(milliseconds: Long): String {
        val totalSeconds = (milliseconds.coerceAtLeast(0L) + 999L) / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) "%d:%02d:%02d".format(hours, minutes, seconds)
        else "%02d:%02d".format(minutes, seconds)
    }

    /** Returns null for stale/inapplicable actions; callers then leave alarms and storage untouched. */
    fun applyAction(timer: TimerItem, action: String, nowMs: Long): TimerItem? {
        return when (action) {
            TimerCountdownNotifications.ACTION_PAUSE -> {
                if (!timer.running) null
                else {
                    val remaining = remainingMillis(timer, nowMs)
                    if (remaining <= 0L) null
                    else timer.copy(running = false, endAtMs = 0L, remainingMs = remaining)
                }
            }
            TimerCountdownNotifications.ACTION_RESUME -> {
                if (timer.running || timer.remainingMs <= 0L) null
                else timer.copy(running = true, endAtMs = nowMs + timer.remainingMs)
            }
            TimerCountdownNotifications.ACTION_RESET ->
                timer.copy(running = false, endAtMs = 0L, remainingMs = timer.durationMs)
            TimerCountdownNotifications.ACTION_EXTEND -> {
                if (timer.running) {
                    val remaining = remainingMillis(timer, nowMs) + ONE_MINUTE_MS
                    timer.copy(endAtMs = nowMs + remaining, remainingMs = remaining)
                } else {
                    timer.copy(remainingMs = timer.remainingMs + ONE_MINUTE_MS)
                }
            }
            else -> null
        }
    }
}
