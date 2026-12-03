package com.Baxmimo4.Tollid.presentation.game

import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.domain.model.LevelResult
import com.Baxmimo4.Tollid.domain.model.Peg
import com.Baxmimo4.Tollid.domain.model.SnowDensity
import com.Baxmimo4.Tollid.domain.model.TokenType

enum class GamePhase {
    LOADING,
    IDLE,
    FALLING,
    RESOLVE,
    FINISHED
}

data class GameUiState(
    val phase: GamePhase = GamePhase.LOADING,
    val levelIndex: Int = 0,
    val attempt: Int = 0,
    val aimSlot: Int = GameConfig.AIM_SLOTS / 2,
    val tokensLeft: Int = GameConfig.TOKENS_PER_LEVEL,
    val tokensTotal: Int = GameConfig.TOKENS_PER_LEVEL,
    val ribbonsLeft: Int = GameConfig.RIBBONS_PER_LEVEL,
    val ribbonsTotal: Int = GameConfig.RIBBONS_PER_LEVEL,
    val score: Int = 0,
    val matched: Int = 0,
    val multiplier: Float = 1f,
    val frost: Float = 0f,
    val nudgeArmed: Boolean = false,
    val targetToken: TokenType = TokenType.STAR,
    val zoneOrder: List<TokenType> = emptyList(),
    val pegs: List<Peg> = emptyList(),
    val litPegs: Set<Int> = emptySet(),
    val spentRibbonPegs: Set<Int> = emptySet(),
    val tokenX: Float = 0.5f,
    val tokenY: Float = 0f,
    val landedZone: Int = -1,
    val lastMatch: Boolean = false,
    val shaking: Boolean = false,
    val hintVisible: Boolean = true,
    val paused: Boolean = false,
    val aimGuide: Boolean = true,
    val dropOnLeft: Boolean = true,
    val snow: SnowDensity = SnowDensity.FULL
) {
    val targetZone: Int get() = zoneOrder.indexOf(targetToken)
    val aimFraction: Float get() = (aimSlot + 0.5f) / GameConfig.AIM_SLOTS
    val dropEnabled: Boolean get() = phase == GamePhase.IDLE && !paused
    val nudgeEnabled: Boolean get() = phase == GamePhase.IDLE && !paused && frost >= 1f && !nudgeArmed
}

sealed interface GameEvent {
    data class RoundFinished(val result: LevelResult) : GameEvent
}
