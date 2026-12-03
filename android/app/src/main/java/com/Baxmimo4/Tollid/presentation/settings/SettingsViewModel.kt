package com.Baxmimo4.Tollid.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Baxmimo4.Tollid.domain.model.DropSide
import com.Baxmimo4.Tollid.domain.model.GameSettings
import com.Baxmimo4.Tollid.domain.model.SnowDensity
import com.Baxmimo4.Tollid.domain.repository.ProgressRepository
import com.Baxmimo4.Tollid.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val loaded: Boolean = false,
    val options: GameSettings = GameSettings(),
    val confirmReset: Boolean = false
)

class SettingsViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val options = settingsRepository.load()
            _state.update { it.copy(loaded = true, options = options) }
        }
    }

    fun setSnow(density: SnowDensity) {
        apply(_state.value.options.copy(snow = density))
    }

    fun setAimGuide(enabled: Boolean) {
        apply(_state.value.options.copy(aimGuide = enabled))
    }

    fun setDropSide(side: DropSide) {
        apply(_state.value.options.copy(dropSide = side))
    }

    fun askReset() {
        _state.update { it.copy(confirmReset = true) }
    }

    fun cancelReset() {
        _state.update { it.copy(confirmReset = false) }
    }

    fun confirmReset() {
        viewModelScope.launch {
            progressRepository.clear()
            _state.update { it.copy(confirmReset = false) }
        }
    }

    private fun apply(options: GameSettings) {
        viewModelScope.launch {
            settingsRepository.save(options)
            _state.update { it.copy(options = options) }
        }
    }
}
