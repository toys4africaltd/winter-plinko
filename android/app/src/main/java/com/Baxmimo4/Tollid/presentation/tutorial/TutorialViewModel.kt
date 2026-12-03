package com.Baxmimo4.Tollid.presentation.tutorial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Baxmimo4.Tollid.data.sample.SampleData
import com.Baxmimo4.Tollid.domain.model.SnowDensity
import com.Baxmimo4.Tollid.domain.repository.ProgressRepository
import com.Baxmimo4.Tollid.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TutorialUiState(
    val step: Int = 0,
    val total: Int = 4,
    val titleRes: Int = 0,
    val bodyRes: Int = 0,
    val snow: SnowDensity = SnowDensity.FULL
)

class TutorialViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val steps = SampleData.tutorialSteps

    private val _state = MutableStateFlow(
        TutorialUiState(
            total = steps.size,
            titleRes = steps[0].first,
            bodyRes = steps[0].second
        )
    )
    val state: StateFlow<TutorialUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val options = settingsRepository.load()
            val progress = progressRepository.load()
            if (!progress.tutorialSeen) {
                progressRepository.save(progress.copy(tutorialSeen = true))
            }
            _state.update { it.copy(snow = options.snow) }
        }
    }

    fun goNext() {
        val next = (_state.value.step + 1).coerceAtMost(steps.size - 1)
        select(next)
    }

    fun goBack() {
        val previous = (_state.value.step - 1).coerceAtLeast(0)
        select(previous)
    }

    private fun select(index: Int) {
        _state.update {
            it.copy(step = index, titleRes = steps[index].first, bodyRes = steps[index].second)
        }
    }
}
