package com.Baxmimo4.Tollid.domain.usecase

import com.Baxmimo4.Tollid.core.config.GameConfig

class ScoreRoundUseCase {

    fun par(levelIndex: Int): Int = GameConfig.PAR_BASE + levelIndex * GameConfig.PAR_STEP

    fun stars(levelIndex: Int, score: Int, matched: Int): Int {
        if (matched <= 0) return 0
        val par = par(levelIndex)
        return when {
            score >= par -> 3
            score >= (par * 0.6f).toInt() -> 2
            else -> 1
        }
    }

    fun snowflakes(score: Int): Int = score / GameConfig.SNOW_PER_SCORE

    fun dropValue(multiplier: Float, ribbonHits: Int): Int =
        (GameConfig.BASE_MATCH_SCORE * multiplier).toInt() + ribbonHits * GameConfig.RIBBON_PEG_BONUS

    fun nextMultiplier(current: Float): Float = when {
        current < 1.5f -> 1.5f
        current < 2f -> 2f
        else -> GameConfig.MAX_MULTIPLIER
    }
}
