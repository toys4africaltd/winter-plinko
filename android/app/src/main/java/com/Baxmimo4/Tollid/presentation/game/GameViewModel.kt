package com.Baxmimo4.Tollid.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.domain.model.BoardLayout
import com.Baxmimo4.Tollid.domain.model.DropPath
import com.Baxmimo4.Tollid.domain.model.DropSide
import com.Baxmimo4.Tollid.domain.model.LevelResult
import com.Baxmimo4.Tollid.domain.model.RoundStats
import com.Baxmimo4.Tollid.domain.repository.ProgressRepository
import com.Baxmimo4.Tollid.domain.repository.SettingsRepository
import com.Baxmimo4.Tollid.domain.usecase.AwardCardUseCase
import com.Baxmimo4.Tollid.domain.usecase.GenerateBoardUseCase
import com.Baxmimo4.Tollid.domain.usecase.ScoreRoundUseCase
import com.Baxmimo4.Tollid.domain.usecase.SimulateDropUseCase
import com.Baxmimo4.Tollid.domain.usecase.UpdateMissionsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.random.Random

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateBoard: GenerateBoardUseCase,
    private val simulateDrop: SimulateDropUseCase,
    private val scoreRound: ScoreRoundUseCase,
    private val awardCard: AwardCardUseCase,
    private val updateMissions: UpdateMissionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = eventChannel.receiveAsFlow()

    private var layout: BoardLayout? = null
    private var loadedLevel = -1
    private var loadedAttempt = -1
    private var tokenIndex = 0
    private var dropsMade = 0
    private var ribbonPegsHit = 0
    private var bestMultiplier = 1f
    private var lostRibbons = 0
    private var roundClosed = false
    private var dropJob: Job? = null
    private var idleJob: Job? = null

    fun ensureLevel(levelIndex: Int, attempt: Int) {
        val sameRound = loadedLevel == levelIndex && loadedAttempt == attempt
        if (sameRound && _state.value.phase != GamePhase.FINISHED) {
            resume()
            return
        }
        loadedLevel = levelIndex
        loadedAttempt = attempt
        prepare(levelIndex, attempt)
    }

    fun aimAt(fraction: Float) {
        if (_state.value.phase != GamePhase.IDLE) return
        val slot = (fraction * GameConfig.AIM_SLOTS).toInt().coerceIn(0, GameConfig.AIM_SLOTS - 1)
        if (slot != _state.value.aimSlot) {
            _state.update { it.copy(aimSlot = slot, tokenX = (slot + 0.5f) / GameConfig.AIM_SLOTS) }
        }
    }

    fun aimBy(deltaFraction: Float) {
        if (_state.value.phase != GamePhase.IDLE) return
        val current = _state.value.aimFraction
        aimAt((current + deltaFraction).coerceIn(0f, 0.999f))
    }

    fun armNudge() {
        if (!_state.value.nudgeEnabled) return
        _state.update { it.copy(nudgeArmed = true, frost = 0f) }
    }

    fun drop() {
        launchDrop(penalty = true)
    }

    fun pause() {
        idleJob?.cancel()
        idleJob = null
        if (_state.value.phase == GamePhase.FALLING) {
            dropJob?.cancel()
            dropJob = null
            _state.update {
                it.copy(
                    phase = GamePhase.IDLE,
                    tokenY = 0f,
                    tokenX = it.aimFraction,
                    litPegs = emptySet(),
                    landedZone = -1
                )
            }
        }
    }

    fun setPaused(paused: Boolean) {
        if (paused) {
            pause()
            _state.update { it.copy(paused = true) }
        } else {
            _state.update { it.copy(paused = false) }
            resume()
        }
    }

    fun resume() {
        if (_state.value.phase == GamePhase.IDLE && !_state.value.paused) armIdleBackstop()
    }

    private fun prepare(levelIndex: Int, attempt: Int) {
        dropJob?.cancel()
        idleJob?.cancel()
        tokenIndex = 0
        dropsMade = 0
        ribbonPegsHit = 0
        bestMultiplier = 1f
        lostRibbons = 0
        roundClosed = false
        viewModelScope.launch {
            val progress = progressRepository.load()
            val options = settingsRepository.load()
            val board = generateBoard(levelIndex, attempt)
            layout = board
            val tokens = GameConfig.TOKENS_PER_LEVEL + awardCard.bonusTokens(progress)
            val ribbons = GameConfig.RIBBONS_PER_LEVEL + awardCard.bonusRibbons(progress)
            _state.value = GameUiState(
                phase = GamePhase.IDLE,
                levelIndex = levelIndex,
                attempt = attempt,
                tokensLeft = tokens,
                tokensTotal = tokens,
                ribbonsLeft = ribbons,
                ribbonsTotal = ribbons,
                targetToken = board.tokenSequence[0],
                zoneOrder = board.zoneOrder,
                pegs = board.pegs,
                tokenX = 0.5f,
                aimSlot = GameConfig.AIM_SLOTS / 2,
                hintVisible = true,
                aimGuide = options.aimGuide,
                dropOnLeft = options.dropSide == DropSide.LEFT,
                snow = options.snow
            )
            armIdleBackstop()
        }
    }

    private fun armIdleBackstop() {
        idleJob?.cancel()
        idleJob = viewModelScope.launch {
            delay(GameConfig.IDLE_AUTO_DROP_MS)
            launchDrop(penalty = false)
        }
    }

    private fun launchDrop(penalty: Boolean) {
        val board = layout ?: return
        val current = _state.value
        if (current.phase != GamePhase.IDLE || current.paused) return
        idleJob?.cancel()
        idleJob = null
        val nudgeZone = if (current.nudgeArmed) current.targetZone else null
        val path = simulateDrop(board, current.aimSlot, nudgeZone)
        dropsMade++
        dropJob = viewModelScope.launch {
            animateDrop(path)
            resolveDrop(path, penalty)
        }
    }

    private suspend fun animateDrop(path: DropPath) {
        _state.update {
            it.copy(
                phase = GamePhase.FALLING,
                nudgeArmed = false,
                multiplier = 1f,
                litPegs = emptySet(),
                spentRibbonPegs = emptySet(),
                landedZone = -1,
                tokenY = 0f,
                hintVisible = it.hintVisible && dropsMade <= HINT_DROPS
            )
        }
        val positions = ArrayList<Float>(path.steps.size + 1)
        positions.add(path.startX)
        path.steps.forEach { positions.add(it.x) }
        val segments = path.steps.size
        if (segments == 0) return
        val frames = (GameConfig.DROP_DURATION_MS / GameConfig.FRAME_MS).toInt()
        var handled = 0
        var multiplier = 1f
        for (frame in 0..frames) {
            val progress = frame.toFloat() / frames
            val scaled = progress * segments
            val index = scaled.toInt().coerceAtMost(segments - 1)
            val local = (scaled - index).coerceIn(0f, 1f)
            val x = positions[index] + (positions[index + 1] - positions[index]) * local
            while (handled < segments && scaled >= handled + 1) {
                val step = path.steps[handled]
                if (step.ribbon) {
                    ribbonPegsHit++
                    multiplier = scoreRound.nextMultiplier(multiplier)
                    bestMultiplier = max(bestMultiplier, multiplier)
                }
                val reached = multiplier
                _state.update {
                    it.copy(
                        litPegs = it.litPegs + step.pegId,
                        spentRibbonPegs = if (step.ribbon) it.spentRibbonPegs + step.pegId else it.spentRibbonPegs,
                        multiplier = reached
                    )
                }
                handled++
            }
            _state.update { it.copy(tokenX = x, tokenY = progress) }
            delay(GameConfig.FRAME_MS)
        }
    }

    private suspend fun resolveDrop(path: DropPath, penalty: Boolean) {
        val board = layout ?: return
        val current = _state.value
        val matched = path.zone == current.targetZone
        val gained = if (matched) scoreRound.dropValue(current.multiplier, path.ribbonHits) else 0
        val reshuffled = if (matched) {
            current.zoneOrder
        } else {
            current.zoneOrder.shuffled(Random(board.seed + tokenIndex * 613L))
        }
        val ribbonsLeft = if (!matched && penalty) current.ribbonsLeft - 1 else current.ribbonsLeft
        if (!matched && penalty) lostRibbons++
        _state.update {
            it.copy(
                phase = GamePhase.RESOLVE,
                landedZone = path.zone,
                lastMatch = matched,
                shaking = !matched,
                score = it.score + gained,
                matched = if (matched) it.matched + 1 else it.matched,
                frost = if (matched) (it.frost + GameConfig.FROST_PER_MATCH).coerceAtMost(1f) else it.frost,
                ribbonsLeft = ribbonsLeft,
                zoneOrder = reshuffled,
                tokenX = path.landingX,
                tokenY = 1f
            )
        }
        delay(GameConfig.RESOLVE_DURATION_MS)
        tokenIndex++
        val tokensLeft = (_state.value.tokensLeft - 1).coerceAtLeast(0)
        val over = tokensLeft <= 0 || _state.value.ribbonsLeft <= 0
        if (over) {
            _state.update { it.copy(tokensLeft = tokensLeft, phase = GamePhase.FINISHED, shaking = false) }
            closeRound()
        } else {
            val nextToken = board.tokenSequence[tokenIndex % board.tokenSequence.size]
            _state.update {
                it.copy(
                    tokensLeft = tokensLeft,
                    phase = GamePhase.IDLE,
                    shaking = false,
                    landedZone = -1,
                    litPegs = emptySet(),
                    multiplier = 1f,
                    targetToken = nextToken,
                    tokenY = 0f,
                    tokenX = it.aimFraction
                )
            }
            armIdleBackstop()
        }
    }

    private fun closeRound() {
        if (roundClosed) return
        roundClosed = true
        idleJob?.cancel()
        idleJob = null
        viewModelScope.launch {
            val current = _state.value
            val stored = progressRepository.load()
            val stars = scoreRound.stars(current.levelIndex, current.score, current.matched)
            val earnedSnow = scoreRound.snowflakes(current.score)
            val levelStars = stored.levelStars.toMutableList()
            if (current.levelIndex in levelStars.indices) {
                levelStars[current.levelIndex] = max(levelStars[current.levelIndex], stars)
            }
            val withRound = stored.copy(
                levelStars = levelStars,
                snowflakes = stored.snowflakes + earnedSnow,
                bestScore = max(stored.bestScore, current.score)
            )
            val award = awardCard.advance(
                withRound,
                current.matched,
                (layout?.seed ?: 0L) + current.score.toLong()
            )
            val cardsOpened = award.progress.unlockedCards.size - withRound.unlockedCards.size
            val stats = RoundStats(
                matched = current.matched,
                ribbonPegs = ribbonPegsHit,
                stars = stars,
                lostRibbons = lostRibbons,
                cardsOpened = cardsOpened,
                bestMultiplier = bestMultiplier
            )
            val finalProgress = updateMissions.ensure(updateMissions.advance(award.progress, stats))
            progressRepository.save(finalProgress)
            val result = LevelResult(
                levelIndex = current.levelIndex,
                attempt = current.attempt,
                score = current.score,
                matched = current.matched,
                stars = stars,
                snowflakes = earnedSnow,
                ribbonPegs = ribbonPegsHit,
                cardId = award.cardId,
                cardProgress = finalProgress.cardProgress,
                bestScore = finalProgress.bestScore,
                won = current.matched > 0 && current.ribbonsLeft > 0
            )
            eventChannel.send(GameEvent.RoundFinished(result))
        }
    }

    override fun onCleared() {
        dropJob?.cancel()
        idleJob?.cancel()
        super.onCleared()
    }

    private companion object {
        const val HINT_DROPS = 3
    }
}
