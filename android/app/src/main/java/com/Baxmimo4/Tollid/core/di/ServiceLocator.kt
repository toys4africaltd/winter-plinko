package com.Baxmimo4.Tollid.core.di

import android.content.Context
import com.Baxmimo4.Tollid.data.local.PreferencesStorage
import com.Baxmimo4.Tollid.data.repository.ProgressRepositoryImpl
import com.Baxmimo4.Tollid.data.repository.SettingsRepositoryImpl
import com.Baxmimo4.Tollid.data.sample.SampleData
import com.Baxmimo4.Tollid.domain.usecase.AwardCardUseCase
import com.Baxmimo4.Tollid.domain.usecase.GenerateBoardUseCase
import com.Baxmimo4.Tollid.domain.usecase.ScoreRoundUseCase
import com.Baxmimo4.Tollid.domain.usecase.SimulateDropUseCase
import com.Baxmimo4.Tollid.domain.usecase.UpdateMissionsUseCase

object ServiceLocator {

    private var factory: AppViewModelFactory? = null

    fun init(context: Context) {
        if (factory != null) return
        val storage = PreferencesStorage(context.applicationContext)
        val simulate = SimulateDropUseCase()
        factory = AppViewModelFactory(
            progressRepository = ProgressRepositoryImpl(storage),
            settingsRepository = SettingsRepositoryImpl(storage),
            generateBoard = GenerateBoardUseCase(simulate),
            simulateDrop = simulate,
            scoreRound = ScoreRoundUseCase(),
            awardCard = AwardCardUseCase(SampleData.cards, SampleData.cardSets),
            updateMissions = UpdateMissionsUseCase(SampleData.missionTemplates)
        )
    }

    val viewModelFactory: AppViewModelFactory
        get() = requireNotNull(factory)
}
