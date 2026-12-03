package com.Baxmimo4.Tollid.data.repository

import com.Baxmimo4.Tollid.data.local.PreferencesStorage
import com.Baxmimo4.Tollid.domain.model.DropSide
import com.Baxmimo4.Tollid.domain.model.GameSettings
import com.Baxmimo4.Tollid.domain.model.SnowDensity
import com.Baxmimo4.Tollid.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val storage: PreferencesStorage) : SettingsRepository {

    override fun load(): GameSettings {
        val snowName = storage.readString(PreferencesStorage.KEY_SNOWFALL, SnowDensity.FULL.name)
        val sideName = storage.readString(PreferencesStorage.KEY_DROP_SIDE, DropSide.LEFT.name)
        return GameSettings(
            snow = SnowDensity.entries.firstOrNull { it.name == snowName } ?: SnowDensity.FULL,
            aimGuide = storage.readBoolean(PreferencesStorage.KEY_AIM_GUIDE, true),
            dropSide = DropSide.entries.firstOrNull { it.name == sideName } ?: DropSide.LEFT
        )
    }

    override fun save(settings: GameSettings) {
        storage.writeString(PreferencesStorage.KEY_SNOWFALL, settings.snow.name)
        storage.writeBoolean(PreferencesStorage.KEY_AIM_GUIDE, settings.aimGuide)
        storage.writeString(PreferencesStorage.KEY_DROP_SIDE, settings.dropSide.name)
    }
}
