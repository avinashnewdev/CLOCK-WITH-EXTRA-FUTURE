package com.avinash.chronos.steps

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.avinash.chronos.data.LocalStore
import com.google.android.gms.location.ActivityTransition
import com.google.android.gms.location.ActivityTransitionResult
import com.google.android.gms.location.DetectedActivity

/** Maintains current WALKING/RUNNING state from low-power Activity Recognition transitions. */
class ActivityRecognitionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null ||
            !LocalStore.getBoolean(context, "tracking", false) ||
            !LocalStore.getBoolean(context, "privacyMotion", true) ||
            !ActivityTransitionResult.hasResult(intent)
        ) return
        val result = ActivityTransitionResult.extractResult(intent) ?: return
        val events = result.transitionEvents.sortedBy { it.elapsedRealTimeNanos }
        if (events.isEmpty()) return
        var walking = LocalStore.getBoolean(context, "activity_recognition_walk_active", false)
        var running = LocalStore.getBoolean(context, "activity_recognition_run_active", false)
        events.forEach { event ->
            val entering = event.transitionType == ActivityTransition.ACTIVITY_TRANSITION_ENTER
            when (event.activityType) {
                DetectedActivity.WALKING -> walking = entering
                DetectedActivity.RUNNING -> running = entering
            }
        }
        val state = when { running -> "run"; walking -> "walk"; else -> "idle" }
        LocalStore.putBoolean(context, "activity_recognition_walk_active", walking)
        LocalStore.putBoolean(context, "activity_recognition_run_active", running)
        LocalStore.putString(context, "activity_recognition_state", state)
        LocalStore.putLong(context, "activity_recognition_at_ms", System.currentTimeMillis())
    }
}
