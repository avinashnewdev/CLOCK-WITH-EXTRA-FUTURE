package com.avinash.chronos.data.persistence

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class FitClockSettingsViewModel @Inject constructor(
    private val repository: FitClockSettingsRepository
) : ViewModel() {
    val migratedPreferenceSnapshot: StateFlow<Map<String, String>> =
        repository.observeLegacySnapshot()
            .map { entries -> entries.associate { it.preferenceKey to it.serializedValue } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = emptyMap()
            )

    fun updateStringPreference(key: String, value: String) {
        viewModelScope.launch { repository.putString(key, value) }
    }
}
