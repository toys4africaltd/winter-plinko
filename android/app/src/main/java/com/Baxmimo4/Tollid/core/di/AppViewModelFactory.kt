package com.Baxmimo4.Tollid.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Baxmimo4.Tollid.domain.repository.ProgressRepository
import com.Baxmimo4.Tollid.domain.repository.SettingsRepository
import com.Baxmimo4.Tollid.domain.usecase.AwardCardUseCase
import com.Baxmimo4.Tollid.domain.usecase.GenerateBoardUseCase
import com.Baxmimo4.Tollid.domain.usecase.ScoreRoundUseCase
import com.Baxmimo4.Tollid.domain.usecase.SimulateDropUseCase
import com.Baxmimo4.Tollid.domain.usecase.UpdateMissionsUseCase
import com.Baxmimo4.Tollid.presentation.app.AppViewModel
import com.Baxmimo4.Tollid.presentation.collection.CollectionViewModel
import com.Baxmimo4.Tollid.presentation.game.GameViewModel
import com.Baxmimo4.Tollid.presentation.gameover.GameOverViewModel
import com.Baxmimo4.Tollid.presentation.levelmap.LevelMapViewModel
import com.Baxmimo4.Tollid.presentation.menu.MenuViewModel
import com.Baxmimo4.Tollid.presentation.missions.MissionsViewModel
import com.Baxmimo4.Tollid.presentation.settings.SettingsViewModel
import com.Baxmimo4.Tollid.presentation.splash.SplashViewModel
import com.Baxmimo4.Tollid.presentation.tutorial.TutorialViewModel

class AppViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateBoard: GenerateBoardUseCase,
    private val simulateDrop: SimulateDropUseCase,
    private val scoreRound: ScoreRoundUseCase,
    private val awardCard: AwardCardUseCase,
    private val updateMissions: UpdateMissionsUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when (modelClass) {
            AppViewModel::class.java -> AppViewModel()
            SplashViewModel::class.java -> SplashViewModel()
            MenuViewModel::class.java -> MenuViewModel(progressRepository, settingsRepository, awardCard, updateMissions)
            GameViewModel::class.java -> GameViewModel(
                progressRepository,
                settingsRepository,
                generateBoard,
                simulateDrop,
                scoreRound,
                awardCard,
                updateMissions
            )
            GameOverViewModel::class.java -> GameOverViewModel(progressRepository, settingsRepository, scoreRound, awardCard)
            TutorialViewModel::class.java -> TutorialViewModel(progressRepository, settingsRepository)
            LevelMapViewModel::class.java -> LevelMapViewModel(progressRepository, settingsRepository, scoreRound)
            CollectionViewModel::class.java -> CollectionViewModel(progressRepository, settingsRepository, awardCard)
            MissionsViewModel::class.java -> MissionsViewModel(progressRepository, settingsRepository, updateMissions)
            SettingsViewModel::class.java -> SettingsViewModel(progressRepository, settingsRepository)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        return created as T
    }
}
