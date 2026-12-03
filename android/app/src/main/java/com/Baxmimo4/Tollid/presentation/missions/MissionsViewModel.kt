package com.Baxmimo4.Tollid.presentation.missions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Baxmimo4.Tollid.domain.model.MissionCard
import com.Baxmimo4.Tollid.domain.model.SnowDensity
import com.Baxmimo4.Tollid.domain.repository.ProgressRepository
import com.Baxmimo4.Tollid.domain.repository.SettingsRepository
import com.Baxmimo4.Tollid.domain.usecase.UpdateMissionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MissionsUiState(
    val loaded: Boolean = false,
    val missions: List<MissionCard> = emptyList(),
    val snowflakes: Int = 0,
    val snow: SnowDensity = SnowDensity.FULL
)

class MissionsViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val updateMissions: UpdateMissionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MissionsUiState())
    val state: StateFlow<MissionsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val stored = progressRepository.load()
            val progress = updateMissions.ensure(stored)
            if (progress != stored) progressRepository.save(progress)
            val options = settingsRepository.load()
            _state.update {
                it.copy(
                    loaded = true,
                    missions = updateMissions.cards(progress),
                    snowflakes = progress.snowflakes,
                    snow = options.snow
                )
            }
        }
    }

    fun claim(missionId: String) {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val updated = updateMissions.claim(progress, missionId, progress.snowflakes.toLong() * 97L + missionId.length)
            if (updated == progress) return@launch
            progressRepository.save(updated)
            _state.update {
                it.copy(
                    missions = updateMissions.cards(updated),
                    snowflakes = updated.snowflakes
                )
            }
        }
    }
}
