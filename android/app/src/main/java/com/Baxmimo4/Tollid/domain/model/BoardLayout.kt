package com.Baxmimo4.Tollid.domain.model

data class Peg(
    val id: Int,
    val row: Int,
    val x: Float,
    val ribbon: Boolean
)

data class BoardLayout(
    val levelIndex: Int,
    val attempt: Int,
    val seed: Long,
    val pegs: List<Peg>,
    val zoneOrder: List<TokenType>,
    val tokenSequence: List<TokenType>,
    val bias: List<Float>,
    val fallback: Boolean
)

data class DropStep(
    val pegId: Int,
    val row: Int,
    val x: Float,
    val ribbon: Boolean
)

data class DropPath(
    val startX: Float,
    val steps: List<DropStep>,
    val landingX: Float,
    val zone: Int,
    val ribbonHits: Int
)
