package com.Baxmimo4.Tollid.presentation.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.core.di.ServiceLocator
import com.Baxmimo4.Tollid.core.theme.AccentFrost
import com.Baxmimo4.Tollid.core.theme.AccentRed
import com.Baxmimo4.Tollid.core.theme.Disabled
import com.Baxmimo4.Tollid.core.theme.FrostBgDeep
import com.Baxmimo4.Tollid.core.theme.FrostBgMid
import com.Baxmimo4.Tollid.core.theme.FrostBgTop
import com.Baxmimo4.Tollid.core.theme.SurfaceWhite
import com.Baxmimo4.Tollid.core.theme.TextPrimary
import com.Baxmimo4.Tollid.core.theme.TextSecondary
import com.Baxmimo4.Tollid.core.ui.BackdropBlob
import com.Baxmimo4.Tollid.core.ui.PrimaryButton
import com.Baxmimo4.Tollid.core.ui.ProgressTrack
import com.Baxmimo4.Tollid.core.ui.SecondaryButton
import com.Baxmimo4.Tollid.core.ui.SnowfallBackground
import com.Baxmimo4.Tollid.core.ui.TokenEmblem
import com.Baxmimo4.Tollid.core.ui.formatMultiplier
import com.Baxmimo4.Tollid.core.ui.formatScore
import com.Baxmimo4.Tollid.core.ui.tokenColor
import com.Baxmimo4.Tollid.core.ui.tokenNameRes
import com.Baxmimo4.Tollid.domain.model.LevelResult
import com.Baxmimo4.Tollid.presentation.dialog.PauseDialog

@Composable
fun GameRoute(
    levelIndex: Int,
    attempt: Int,
    onFinished: (LevelResult) -> Unit,
    onTutorial: () -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(levelIndex, attempt) {
        gameViewModel.ensureLevel(levelIndex, attempt)
    }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.RoundFinished -> onFinished(event.result)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameScreen(
        state = state,
        onAimAt = { fraction -> gameViewModel.aimAt(fraction) },
        onAimBy = { delta -> gameViewModel.aimBy(delta) },
        onDrop = { gameViewModel.drop() },
        onNudge = { gameViewModel.armNudge() },
        onPause = { gameViewModel.setPaused(true) },
        onResume = { gameViewModel.setPaused(false) },
        onTutorial = {
            gameViewModel.setPaused(false)
            onTutorial()
        },
        onMenu = onMenu
    )
}

@Composable
fun GameScreen(
    state: GameUiState,
    onAimAt: (Float) -> Unit,
    onAimBy: (Float) -> Unit,
    onDrop: () -> Unit,
    onNudge: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onTutorial: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val boardWidth: Dp = minOf(configuration.screenWidthDp.dp - 32.dp, GameConfig.BOARD_MAX_W_DP.dp)
    val scoreDescription = stringResource(R.string.score_state, state.score)
    val ribbonDescription = stringResource(
        R.string.game_ribbons_state,
        state.ribbonsLeft,
        state.ribbonsTotal
    )
    val frostDescription = stringResource(R.string.nudge_state, (state.frost * 100).toInt())

    SnowfallBackground(
        density = state.snow,
        gradient = listOf(FrostBgTop, FrostBgMid, FrostBgDeep),
        imageAlpha = 0.62f,
        overlayAlpha = 0.88f,
        modifier = modifier,
        blobs = listOf(
            BackdropBlob(AccentFrost.copy(alpha = 0.12f), 180.dp, 0.15f, 0.2f),
            BackdropBlob(AccentRed.copy(alpha = 0.10f), 200.dp, 0.88f, 0.78f)
        ),
        flakeColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(SurfaceWhite.copy(alpha = 0.78f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onPause,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.icon_pause),
                            contentDescription = stringResource(R.string.cd_pause),
                            modifier = Modifier.size(26.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Row(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(tokenColor(state.targetToken).copy(alpha = 0.18f))
                            .border(
                                1.5.dp,
                                tokenColor(state.targetToken).copy(alpha = 0.6f),
                                RoundedCornerShape(22.dp)
                            )
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TokenEmblem(type = state.targetToken, size = 26.dp, decorative = true)
                        Text(
                            text = stringResource(tokenNameRes(state.targetToken)),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }

                    Text(
                        text = formatScore(state.score),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Polite
                            stateDescription = scoreDescription
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.semantics { stateDescription = ribbonDescription },
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(state.ribbonsTotal) { index ->
                            Box(
                                modifier = Modifier
                                    .size(width = 18.dp, height = 12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (index < state.ribbonsLeft) {
                                            AccentRed
                                        } else {
                                            Disabled.copy(alpha = 0.6f)
                                        }
                                    )
                            )
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.game_tokens,
                            state.tokensLeft,
                            state.tokensTotal
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )

                    if (state.multiplier > 1f) {
                        Text(
                            text = stringResource(
                                R.string.game_multiplier,
                                formatMultiplier(state.multiplier)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentRed
                        )
                    }

                    ProgressTrack(
                        progress = state.frost,
                        accent = AccentFrost,
                        height = 8.dp,
                        modifier = Modifier
                            .width(72.dp)
                            .semantics { stateDescription = frostDescription }
                    )
                }
            }

            if (state.hintVisible) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.game_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(AccentFrost.copy(alpha = 0.9f))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                PegBoard(
                    state = state,
                    boardWidth = boardWidth,
                    onAimAt = onAimAt,
                    onAimBy = onAimBy
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(SurfaceWhite.copy(alpha = 0.92f))
                    .padding(horizontal = 14.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                if (state.dropOnLeft) {
                    DropControl(state = state, onDrop = onDrop)
                    NudgeControl(state = state, onNudge = onNudge)
                } else {
                    NudgeControl(state = state, onNudge = onNudge)
                    DropControl(state = state, onDrop = onDrop)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (state.paused) {
        PauseDialog(
            onResume = onResume,
            onTutorial = onTutorial,
            onMenu = onMenu
        )
    }
}

@Composable
private fun DropControl(state: GameUiState, onDrop: () -> Unit) {
    PrimaryButton(
        text = stringResource(R.string.drop),
        onClick = onDrop,
        enabled = state.dropEnabled,
        height = 64.dp,
        stateInfo = if (state.dropEnabled) null else stringResource(R.string.drop_disabled),
        modifier = Modifier.width(188.dp)
    )
}

@Composable
private fun NudgeControl(state: GameUiState, onNudge: () -> Unit) {
    val ready = state.frost >= 1f
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SecondaryButton(
            text = stringResource(R.string.nudge),
            onClick = onNudge,
            enabled = state.nudgeEnabled,
            accent = AccentFrost,
            height = 56.dp,
            stateInfo = stringResource(R.string.nudge_state, (state.frost * 100).toInt()),
            modifier = Modifier.width(110.dp)
        )
        if (ready) {
            Text(
                text = stringResource(R.string.nudge_ready),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = AccentFrost
            )
        }
    }
}
