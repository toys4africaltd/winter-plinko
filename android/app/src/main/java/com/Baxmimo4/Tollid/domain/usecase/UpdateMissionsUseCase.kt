package com.Baxmimo4.Tollid.domain.usecase

import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.domain.model.MissionCard
import com.Baxmimo4.Tollid.domain.model.MissionGoal
import com.Baxmimo4.Tollid.domain.model.MissionState
import com.Baxmimo4.Tollid.domain.model.MissionTemplate
import com.Baxmimo4.Tollid.domain.model.Progress
import com.Baxmimo4.Tollid.domain.model.RoundStats
import kotlin.random.Random

class UpdateMissionsUseCase(private val templates: List<MissionTemplate>) {

    fun ensure(progress: Progress): Progress {
        val valid = progress.missions.filter { state -> templates.any { it.id == state.id } }
        if (valid.size >= GameConfig.ACTIVE_MISSIONS) {
            return if (valid.size == progress.missions.size) progress else progress.copy(missions = valid)
        }
        val taken = valid.map { it.id }.toMutableList()
        val filled = valid.toMutableList()
        for (template in templates) {
            if (filled.size >= GameConfig.ACTIVE_MISSIONS) break
            if (!taken.contains(template.id)) {
                filled.add(MissionState(template.id, 0))
                taken.add(template.id)
            }
        }
        return progress.copy(missions = filled)
    }

    fun cards(progress: Progress): List<MissionCard> = progress.missions.mapNotNull { state ->
        templates.firstOrNull { it.id == state.id }?.let { MissionCard(it, state.progress) }
    }

    fun advance(progress: Progress, stats: RoundStats): Progress {
        val updated = progress.missions.map { state ->
            val template = templates.firstOrNull { it.id == state.id } ?: return@map state
            val gain = when (template.goal) {
                MissionGoal.MATCHES -> stats.matched
                MissionGoal.RIBBON_PEGS -> stats.ribbonPegs
                MissionGoal.STARS -> stats.stars
                MissionGoal.CLEAN_LEVEL -> if (stats.lostRibbons == 0 && stats.matched > 0) 1 else 0
                MissionGoal.CARDS -> stats.cardsOpened
                MissionGoal.MULTIPLIER -> if (stats.bestMultiplier >= GameConfig.MAX_MULTIPLIER) 1 else 0
            }
            if (gain <= 0) state else state.copy(progress = (state.progress + gain).coerceAtMost(template.target))
        }
        return progress.copy(missions = updated)
    }

    fun claim(progress: Progress, missionId: String, seed: Long): Progress {
        val state = progress.missions.firstOrNull { it.id == missionId } ?: return progress
        val template = templates.firstOrNull { it.id == missionId } ?: return progress
        if (state.progress < template.target) return progress
        val active = progress.missions.map { it.id }.toSet()
        val pool = templates.filter { !active.contains(it.id) }
        val replacement = if (pool.isEmpty()) {
            MissionState(template.id, 0)
        } else {
            MissionState(pool[Random(seed).nextInt(pool.size)].id, 0)
        }
        val missions = progress.missions.map { if (it.id == missionId) replacement else it }
        return progress.copy(
            missions = missions,
            snowflakes = progress.snowflakes + template.reward
        )
    }
}
