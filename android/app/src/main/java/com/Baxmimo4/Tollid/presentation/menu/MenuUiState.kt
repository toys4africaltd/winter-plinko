package com.Baxmimo4.Tollid.presentation.menu

import com.Baxmimo4.Tollid.domain.model.SnowDensity
import com.Baxmimo4.Tollid.domain.model.TokenType

data class MenuUiState(
    val loaded: Boolean = false,
    val nextLevel: Int = 0,
    val nextToken: TokenType = TokenType.STAR,
    val nextLevelStars: Int = 0,
    val bestScore: Int = 0,
    val totalStars: Int = 0,
    val cards: Int = 0,
    val sets: Int = 0,
    val snowflakes: Int = 0,
    val snow: SnowDensity = SnowDensity.FULL
)
