package com.Baxmimo4.Tollid.presentation.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.domain.model.CardSet
import com.Baxmimo4.Tollid.domain.model.PictureCard
import com.Baxmimo4.Tollid.domain.model.SetBonus
import com.Baxmimo4.Tollid.domain.model.SnowDensity
import com.Baxmimo4.Tollid.domain.repository.ProgressRepository
import com.Baxmimo4.Tollid.domain.repository.SettingsRepository
import com.Baxmimo4.Tollid.domain.usecase.AwardCardUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectionCardUi(
    val card: PictureCard,
    val unlocked: Boolean
)

data class CollectionSetUi(
    val set: CardSet,
    val cards: List<CollectionCardUi>,
    val owned: Int,
    val total: Int,
    val bonus: SetBonus
)

data class CollectionUiState(
    val loaded: Boolean = false,
    val sets: List<CollectionSetUi> = emptyList(),
    val unlockedCount: Int = 0,
    val totalCount: Int = GameConfig.CARD_COUNT,
    val snowflakes: Int = 0,
    val packAffordable: Boolean = false,
    val packAvailable: Boolean = true,
    val revealed: PictureCard? = null,
    val snow: SnowDensity = SnowDensity.FULL
)

class CollectionViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val awardCard: AwardCardUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CollectionUiState())
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val options = settingsRepository.load()
            _state.update {
                it.copy(
                    loaded = true,
                    sets = buildSets(progress.unlockedCards),
                    unlockedCount = progress.unlockedCards.size,
                    snowflakes = progress.snowflakes,
                    packAffordable = progress.snowflakes >= GameConfig.PACK_COST,
                    packAvailable = progress.unlockedCards.size < GameConfig.CARD_COUNT,
                    snow = options.snow
                )
            }
        }
    }

    fun openPack() {
        viewModelScope.launch {
            val progress = progressRepository.load()
            val award = awardCard.openPack(progress, progress.snowflakes.toLong() * 31L + progress.unlockedCards.size)
            if (award.cardId == null) return@launch
            progressRepository.save(award.progress)
            _state.update {
                it.copy(
                    sets = buildSets(award.progress.unlockedCards),
                    unlockedCount = award.progress.unlockedCards.size,
                    snowflakes = award.progress.snowflakes,
                    packAffordable = award.progress.snowflakes >= GameConfig.PACK_COST,
                    packAvailable = award.progress.unlockedCards.size < GameConfig.CARD_COUNT,
                    revealed = awardCard.card(award.cardId)
                )
            }
        }
    }

    fun dismissReveal() {
        _state.update { it.copy(revealed = null) }
    }

    private fun buildSets(unlocked: Set<String>): List<CollectionSetUi> =
        awardCard.allSets.map { set ->
            val cards = awardCard.setCards(set.id).map { CollectionCardUi(it, unlocked.contains(it.id)) }
            CollectionSetUi(
                set = set,
                cards = cards,
                owned = cards.count { it.unlocked },
                total = cards.size,
                bonus = set.bonus
            )
        }
}
