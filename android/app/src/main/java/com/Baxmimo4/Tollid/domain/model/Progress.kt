package com.Baxmimo4.Tollid.domain.model

import com.Baxmimo4.Tollid.core.config.GameConfig

data class Progress(
    val levelStars: List<Int> = List(GameConfig.LEVEL_COUNT) { 0 },
    val unlockedCards: Set<String> = emptySet(),
    val cardProgress: Int = 0,
    val snowflakes: Int = 0,
    val bestScore: Int = 0,
    val missions: List<MissionState> = emptyList(),
    val tutorialSeen: Boolean = false
) {
    val totalStars: Int get() = levelStars.sum()

    val unlockedLevels: Int
        get() {
            var count = 1
            for (index in levelStars.indices) {
                if (levelStars[index] > 0 && count < GameConfig.LEVEL_COUNT) count = index + 2
            }
            return count.coerceAtMost(GameConfig.LEVEL_COUNT)
        }

    val nextLevel: Int
        get() {
            val first = levelStars.indexOfFirst { it == 0 }
            return if (first < 0) 0 else first.coerceAtMost(unlockedLevels - 1)
        }
}
