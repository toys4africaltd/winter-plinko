package com.Baxmimo4.Tollid.domain.usecase

import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.domain.model.BoardLayout
import com.Baxmimo4.Tollid.domain.model.Peg
import com.Baxmimo4.Tollid.domain.model.TokenType
import kotlin.random.Random

class GenerateBoardUseCase(private val simulateDrop: SimulateDropUseCase) {

    operator fun invoke(levelIndex: Int, attempt: Int): BoardLayout {
        val baseSeed = levelIndex.toLong() * 7919L xor ((attempt + 1).toLong() * 104729L)
        var tries = 0
        var layout = build(levelIndex, attempt, baseSeed)
        while (tries < MAX_TRIES && !solvable(layout)) {
            tries++
            layout = build(levelIndex, attempt, baseSeed + tries * 31L)
        }
        return if (solvable(layout)) layout else fallback(levelIndex, attempt, baseSeed)
    }

    fun winningSlots(layout: BoardLayout, targetZone: Int): List<Int> =
        (0 until GameConfig.AIM_SLOTS).filter { simulateDrop(layout, it, null).zone == targetZone }

    private fun build(levelIndex: Int, attempt: Int, seed: Long): BoardLayout {
        val random = Random(seed)
        val pegs = ArrayList<Peg>()
        var id = 0
        for (row in 0 until GameConfig.PEG_ROWS) {
            val wide = row % 2 == 0
            val count = if (wide) WIDE_PEGS else WIDE_PEGS - 1
            for (index in 0 until count) {
                val x = if (wide) (index + 0.5f) / WIDE_PEGS else (index + 1f) / WIDE_PEGS
                pegs.add(Peg(id++, row, x, false))
            }
        }
        val ribbonCount = MIN_RIBBON_PEGS + random.nextInt(MAX_RIBBON_PEGS - MIN_RIBBON_PEGS + 1)
        val ribbonIds = HashSet<Int>()
        var guard = 0
        while (ribbonIds.size < ribbonCount && guard < RIBBON_GUARD) {
            guard++
            val candidate = pegs[random.nextInt(pegs.size)]
            if (candidate.row in 1 until GameConfig.PEG_ROWS - 1) ribbonIds.add(candidate.id)
        }
        val decorated = pegs.map { if (ribbonIds.contains(it.id)) it.copy(ribbon = true) else it }
        val zoneOrder = TokenType.entries.shuffled(random)
        val tokenSequence = List(GameConfig.TOKENS_PER_LEVEL + MAX_BONUS_TOKENS) {
            zoneOrder[random.nextInt(zoneOrder.size)]
        }
        val spread = BIAS_BASE + levelIndex * BIAS_STEP
        val bias = List(GameConfig.PEG_ROWS) { (random.nextFloat() - 0.5f) * 2f * spread }
        return BoardLayout(levelIndex, attempt, seed, decorated, zoneOrder, tokenSequence, bias, false)
    }

    private fun fallback(levelIndex: Int, attempt: Int, seed: Long): BoardLayout {
        val pegs = ArrayList<Peg>()
        var id = 0
        for (row in 0 until GameConfig.PEG_ROWS) {
            val wide = row % 2 == 0
            val count = if (wide) WIDE_PEGS else WIDE_PEGS - 1
            for (index in 0 until count) {
                val x = if (wide) (index + 0.5f) / WIDE_PEGS else (index + 1f) / WIDE_PEGS
                pegs.add(Peg(id, row, x, row == 2 && index == 3 || row == 4 && index == 2))
                id++
            }
        }
        val zoneOrder = TokenType.entries.toList()
        val tokenSequence = List(GameConfig.TOKENS_PER_LEVEL + MAX_BONUS_TOKENS) { zoneOrder[it % zoneOrder.size] }
        val bias = List(GameConfig.PEG_ROWS) { 0f }
        return BoardLayout(levelIndex, attempt, seed, pegs, zoneOrder, tokenSequence, bias, true)
    }

    private fun solvable(layout: BoardLayout): Boolean {
        val target = layout.tokenSequence.first()
        val targetZone = layout.zoneOrder.indexOf(target)
        if (targetZone < 0) return false
        var winning = 0
        var ribbonLane = false
        for (slot in 0 until GameConfig.AIM_SLOTS) {
            val path = simulateDrop(layout, slot, null)
            if (path.zone == targetZone) {
                winning++
                if (path.ribbonHits > 0) ribbonLane = true
            }
        }
        val required = if (layout.levelIndex == 0) EASY_WINNING_SLOTS else MIN_WINNING_SLOTS
        return winning >= required && ribbonLane
    }

    private companion object {
        const val WIDE_PEGS = 8
        const val MIN_RIBBON_PEGS = 2
        const val MAX_RIBBON_PEGS = 4
        const val RIBBON_GUARD = 80
        const val MAX_TRIES = 20
        const val MIN_WINNING_SLOTS = 3
        const val EASY_WINNING_SLOTS = 5
        const val MAX_BONUS_TOKENS = 2
        const val BIAS_BASE = 0.08f
        const val BIAS_STEP = 0.012f
    }
}
