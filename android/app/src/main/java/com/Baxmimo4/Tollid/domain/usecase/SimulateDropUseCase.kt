package com.Baxmimo4.Tollid.domain.usecase

import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.domain.model.BoardLayout
import com.Baxmimo4.Tollid.domain.model.DropPath
import com.Baxmimo4.Tollid.domain.model.DropStep
import kotlin.math.abs
import kotlin.random.Random

class SimulateDropUseCase {

    operator fun invoke(layout: BoardLayout, aimSlot: Int, nudgeZone: Int?): DropPath {
        val random = Random(layout.seed * 131L + aimSlot.toLong() * 17L + (nudgeZone ?: -1).toLong() * 7L)
        val start = (aimSlot + 0.5f) / GameConfig.AIM_SLOTS
        var x = start
        val steps = ArrayList<DropStep>(GameConfig.PEG_ROWS + 1)
        var ribbonHits = 0

        for (row in 0 until GameConfig.PEG_ROWS) {
            val peg = layout.pegs.filter { it.row == row }.minByOrNull { abs(it.x - x) } ?: continue
            val towardsRight = if (peg.x > x) 1f else -1f
            val chanceRight = (0.5f + layout.bias[row] * towardsRight).coerceIn(0.18f, 0.82f)
            val goRight = random.nextFloat() < chanceRight
            x = (if (goRight) x + LANE_SHIFT else x - LANE_SHIFT).coerceIn(EDGE, 1f - EDGE)
            if (peg.ribbon) ribbonHits++
            steps.add(DropStep(peg.id, row, x, peg.ribbon))

            if (nudgeZone != null && row == NUDGE_ROW) {
                val targetX = (nudgeZone + 0.5f) / GameConfig.ZONE_COUNT
                x = (if (targetX > x) x + LANE_SHIFT else x - LANE_SHIFT).coerceIn(EDGE, 1f - EDGE)
                steps.add(DropStep(NUDGE_STEP_ID, row, x, false))
            }
        }

        val zone = (x * GameConfig.ZONE_COUNT).toInt().coerceIn(0, GameConfig.ZONE_COUNT - 1)
        return DropPath(start, steps, x, zone, ribbonHits)
    }

    private companion object {
        const val LANE_SHIFT = 0.0625f
        const val EDGE = 0.045f
        const val NUDGE_ROW = 4
        const val NUDGE_STEP_ID = -1
    }
}
