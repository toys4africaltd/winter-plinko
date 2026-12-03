package com.Baxmimo4.Tollid.presentation.levelmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.domain.model.SnowDensity
import com.Baxmimo4.Tollid.domain.repository.ProgressRepository
import com.Baxmimo4.Tollid.domain.repository.SettingsRepository
import com.Baxmimo4.Tollid.domain.usecase.ScoreRoundUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LevelNode(
    val index: Int,
    val stars: Int,
    val unlocked: Boolean,
    val current: Boolean,
    val par: Int
)

data class LevelMapUiState(
    val loaded: Boolean = false,
    val nodes: List<LevelNode> = emptyList(),
    val totalStars: Int = 0,
    val maxStars: Int = GameConfig.LEVEL_COUNT * GameConfig.STARS_PER_LEVEL,
    val snow: SnowDensity = SnowDensity.FULL
)

class LevelMapViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val scoreRound: ScoreRoundUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LevelMapUiState())
    val state: StateFlow<LevelMapUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val options = settingsRepository.load()
            val unlocked = progress.unlockedLevels
            val current = progress.nextLevel
            val nodes = (0 until GameConfig.LEVEL_COUNT).map { index ->
                LevelNode(
                    index = index,
                    stars = progress.levelStars.getOrElse(index) { 0 },
                    unlocked = index < unlocked,
                    current = index == current,
                    par = scoreRound.par(index)
                )
            }
            _state.update {
                it.copy(
                    loaded = true,
                    nodes = nodes,
                    totalStars = progress.totalStars,
                    snow = options.snow
                )
            }
        }
    }
}
