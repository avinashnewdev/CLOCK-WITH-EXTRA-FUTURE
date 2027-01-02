package com.avinash.chronos.wear

/** Must stay in sync with the phone app's WearStepDataProtocol wire contract. */
internal object WearStepDataProtocol {
    const val PATH_PREFIX = "/fitclock/steps/"
    const val KEY_MINUTE_EPOCH = "minute_epoch"
    const val KEY_STEPS = "steps"
    const val KEY_UPDATED_AT = "updated_at_ms"
    const val KEY_SCHEMA = "schema_version"
    const val SCHEMA_VERSION = 1

    fun pathForMinute(minuteEpoch: Long): String = "$PATH_PREFIX$minuteEpoch"
}
