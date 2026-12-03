package com.Baxmimo4.Tollid.domain.usecase

import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.domain.model.CardSet
import com.Baxmimo4.Tollid.domain.model.PictureCard
import com.Baxmimo4.Tollid.domain.model.Progress
import com.Baxmimo4.Tollid.domain.model.SetBonus
import kotlin.random.Random

data class CardAward(
    val progress: Progress,
    val cardId: String?
)

class AwardCardUseCase(
    private val cards: List<PictureCard>,
    private val sets: List<CardSet>
) {

    val allCards: List<PictureCard> get() = cards

    val allSets: List<CardSet> get() = sets

    fun card(id: String?): PictureCard? = cards.firstOrNull { it.id == id }

    fun setCards(setId: String): List<PictureCard> = cards.filter { it.setId == setId }

    fun advance(progress: Progress, matches: Int, seed: Long): CardAward {
        if (matches <= 0) return CardAward(progress, null)
        val total = progress.cardProgress + matches
        val opened = total / GameConfig.CARD_PROGRESS_PER_CARD
        val rest = total % GameConfig.CARD_PROGRESS_PER_CARD
        if (opened <= 0) return CardAward(progress.copy(cardProgress = total), null)
        var unlocked = progress.unlockedCards
        var lastId: String? = null
        val random = Random(seed)
        repeat(opened) {
            val locked = cards.filter { !unlocked.contains(it.id) }
            if (locked.isNotEmpty()) {
                val pick = locked[random.nextInt(locked.size)]
                unlocked = unlocked + pick.id
                lastId = pick.id
            }
        }
        return CardAward(progress.copy(cardProgress = rest, unlockedCards = unlocked), lastId)
    }

    fun openPack(progress: Progress, seed: Long): CardAward {
        if (progress.snowflakes < GameConfig.PACK_COST) return CardAward(progress, null)
        val locked = cards.filter { !progress.unlockedCards.contains(it.id) }
        if (locked.isEmpty()) return CardAward(progress, null)
        val pick = locked[Random(seed).nextInt(locked.size)]
        return CardAward(
            progress.copy(
                snowflakes = progress.snowflakes - GameConfig.PACK_COST,
                unlockedCards = progress.unlockedCards + pick.id
            ),
            pick.id
        )
    }

    fun completedSets(progress: Progress): List<CardSet> = sets.filter { set ->
        cards.filter { it.setId == set.id }.all { progress.unlockedCards.contains(it.id) }
    }

    fun bonusTokens(progress: Progress): Int =
        completedSets(progress).count { it.bonus == SetBonus.EXTRA_TOKEN }

    fun bonusRibbons(progress: Progress): Int =
        completedSets(progress).count { it.bonus == SetBonus.EXTRA_RIBBON }
}
