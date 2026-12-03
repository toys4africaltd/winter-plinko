package com.Baxmimo4.Tollid.domain.model

data class LevelResult(
    val levelIndex: Int,
    val attempt: Int,
    val score: Int,
    val matched: Int,
    val stars: Int,
    val snowflakes: Int,
    val ribbonPegs: Int,
    val cardId: String?,
    val cardProgress: Int,
    val bestScore: Int,
    val won: Boolean
)

data class RoundStats(
    val matched: Int,
    val ribbonPegs: Int,
    val stars: Int,
    val lostRibbons: Int,
    val cardsOpened: Int,
    val bestMultiplier: Float
)
