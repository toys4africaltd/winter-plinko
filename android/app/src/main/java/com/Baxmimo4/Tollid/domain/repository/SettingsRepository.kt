package com.Baxmimo4.Tollid.domain.repository

import com.Baxmimo4.Tollid.domain.model.GameSettings

interface SettingsRepository {
    fun load(): GameSettings
    fun save(settings: GameSettings)
}
