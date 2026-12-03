package com.Baxmimo4.Tollid.domain.model

enum class SnowDensity(val flakes: Int) {
    FULL(34),
    LIGHT(14),
    OFF(0)
}

enum class DropSide {
    LEFT,
    RIGHT
}

data class GameSettings(
    val snow: SnowDensity = SnowDensity.FULL,
    val aimGuide: Boolean = true,
    val dropSide: DropSide = DropSide.LEFT
)
