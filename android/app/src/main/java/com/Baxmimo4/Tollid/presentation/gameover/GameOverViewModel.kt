package com.Baxmimo4.Tollid.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Baxmimo4.Tollid.domain.model.LevelResult
import com.Baxmimo4.Tollid.domain.model.PictureCard
import com.Baxmimo4.Tollid.domain.model.SnowDensity
import com.Baxmimo4.Tollid.domain.repository.ProgressRepository
import com.Baxmimo4.Tollid.domain.repository.SettingsRepository
import com.Baxmimo4.Tollid.domain.usecase.AwardCardUseCase
import com.Baxmimo4.Tollid.domain.usecase.ScoreRoundUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameOverUiState(
    val loaded: Boolean = false,
    val snow: SnowDensity = SnowDensity.FULL,
    val snowflakes: Int = 0,
    val bestScore: Int = 0,
    val par: Int = 0,
    val card: PictureCard? = null
)

class GameOverViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val scoreRound: ScoreRoundUseCase,
    private val awardCard: AwardCardUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    fun load(result: LevelResult) {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val options = settingsRepository.load()
            _state.update {
                it.copy(
                    loaded = true,
                    snow = options.snow,
                    snowflakes = progress.snowflakes,
                    bestScore = progress.bestScore,
                    par = scoreRound.par(result.levelIndex),
                    card = awardCard.card(result.cardId)
                )
            }
        }
    }
}
