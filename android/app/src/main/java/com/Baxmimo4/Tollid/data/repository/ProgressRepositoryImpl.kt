package com.Baxmimo4.Tollid.data.repository

import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.data.local.PreferencesStorage
import com.Baxmimo4.Tollid.domain.model.MissionState
import com.Baxmimo4.Tollid.domain.model.Progress
import com.Baxmimo4.Tollid.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val storage: PreferencesStorage) : ProgressRepository {

    override fun load(): Progress {
        val stars = storage.readString(PreferencesStorage.KEY_LEVEL_STARS, "")
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
        val levelStars = List(GameConfig.LEVEL_COUNT) { index ->
            stars.getOrElse(index) { 0 }.coerceIn(0, GameConfig.STARS_PER_LEVEL)
        }
        val cards = storage.readString(PreferencesStorage.KEY_UNLOCKED_CARDS, "")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
        val missions = storage.readString(PreferencesStorage.KEY_MISSIONS, "")
            .split(";")
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size != 2 || parts[0].isBlank()) return@mapNotNull null
                MissionState(parts[0], parts[1].toIntOrNull() ?: 0)
            }
        return Progress(
            levelStars = levelStars,
            unlockedCards = cards,
            cardProgress = storage.readInt(PreferencesStorage.KEY_CARD_PROGRESS, 0),
            snowflakes = storage.readInt(PreferencesStorage.KEY_SNOWFLAKES, 0),
            bestScore = storage.readInt(PreferencesStorage.KEY_BEST_SCORE, 0),
            missions = missions,
            tutorialSeen = storage.readBoolean(PreferencesStorage.KEY_TUTORIAL_SEEN, false)
        )
    }

    override fun save(progress: Progress) {
        storage.writeString(PreferencesStorage.KEY_LEVEL_STARS, progress.levelStars.joinToString(","))
        storage.writeString(PreferencesStorage.KEY_UNLOCKED_CARDS, progress.unlockedCards.joinToString(","))
        storage.writeInt(PreferencesStorage.KEY_CARD_PROGRESS, progress.cardProgress)
        storage.writeInt(PreferencesStorage.KEY_SNOWFLAKES, progress.snowflakes)
        storage.writeInt(PreferencesStorage.KEY_BEST_SCORE, progress.bestScore)
        storage.writeString(
            PreferencesStorage.KEY_MISSIONS,
            progress.missions.joinToString(";") { it.id + ":" + it.progress }
        )
        storage.writeBoolean(PreferencesStorage.KEY_TUTORIAL_SEEN, progress.tutorialSeen)
    }

    override fun clear() {
        storage.removeKeys(
            listOf(
                PreferencesStorage.KEY_LEVEL_STARS,
                PreferencesStorage.KEY_UNLOCKED_CARDS,
                PreferencesStorage.KEY_CARD_PROGRESS,
                PreferencesStorage.KEY_SNOWFLAKES,
                PreferencesStorage.KEY_BEST_SCORE,
                PreferencesStorage.KEY_MISSIONS
            )
        )
    }
}
