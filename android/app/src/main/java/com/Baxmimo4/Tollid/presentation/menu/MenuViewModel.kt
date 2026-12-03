package com.Baxmimo4.Tollid.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Baxmimo4.Tollid.domain.model.TokenType
import com.Baxmimo4.Tollid.domain.repository.ProgressRepository
import com.Baxmimo4.Tollid.domain.repository.SettingsRepository
import com.Baxmimo4.Tollid.domain.usecase.AwardCardUseCase
import com.Baxmimo4.Tollid.domain.usecase.UpdateMissionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val awardCard: AwardCardUseCase,
    private val updateMissions: UpdateMissionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val stored = progressRepository.load()
            val progress = updateMissions.ensure(stored)
            if (progress != stored) progressRepository.save(progress)
            val options = settingsRepository.load()
            val level = progress.nextLevel
            _state.update {
                it.copy(
                    loaded = true,
                    nextLevel = level,
                    nextToken = TokenType.entries[level % TokenType.entries.size],
                    nextLevelStars = progress.levelStars.getOrElse(level) { 0 },
                    bestScore = progress.bestScore,
                    totalStars = progress.totalStars,
                    cards = progress.unlockedCards.size,
                    sets = awardCard.completedSets(progress).size,
                    snowflakes = progress.snowflakes,
                    snow = options.snow
                )
            }
        }
    }
}
