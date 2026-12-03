package com.Baxmimo4.Tollid.presentation.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.core.theme.AccentFrost
import com.Baxmimo4.Tollid.core.theme.AccentPink
import com.Baxmimo4.Tollid.core.theme.PegPlain
import com.Baxmimo4.Tollid.core.theme.SurfaceWhite
import com.Baxmimo4.Tollid.core.theme.TokenGold
import com.Baxmimo4.Tollid.core.ui.TokenEmblem
import com.Baxmimo4.Tollid.core.ui.tokenColor

private val BOARD_PADDING = GameConfig.BOARD_PADDING_DP.dp
private val BOARD_BORDER = GameConfig.BOARD_BORDER_DP.dp
private val RAIL_HEIGHT = 48.dp
private val FIELD_HEIGHT = 252.dp
private val ZONE_HEIGHT = 64.dp
private val TOKEN_SIZE = 26.dp

@Composable
fun PegBoard(
    state: GameUiState,
    boardWidth: Dp,
    onAimAt: (Float) -> Unit,
    onAimBy: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val innerWidth = boardWidth - (BOARD_PADDING + BOARD_BORDER) * 2
    val shape = RoundedCornerShape(28.dp)
    val shake by animateFloatAsState(
        targetValue = if (state.shaking) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.22f, stiffness = 1500f),
        label = "boardShake"
    )
    val pulse = rememberInfiniteTransition(label = "zonePulse")
    val zonePulse by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zonePulseScale"
    )

    Column(
        modifier = modifier
            .width(boardWidth)
            .graphicsLayer { translationX = shake * 10f }
            .shadow(16.dp, shape, spotColor = AccentFrost.copy(alpha = 0.4f))
            .clip(shape)
            .background(SurfaceWhite.copy(alpha = 0.9f))
            .border(BOARD_BORDER, AccentPink.copy(alpha = 0.3f), shape)
            .padding(BOARD_PADDING)
            .pointerInput(state.phase) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    onAimBy(dragAmount / size.width.toFloat())
                }
            }
            .pointerInput(state.phase) {
                detectTapGestures { offset ->
                    onAimAt(offset.x / size.width.toFloat())
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(RAIL_HEIGHT)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(5.dp))
                    .background(AccentFrost.copy(alpha = 0.18f))
            )
            if (state.phase != GamePhase.FALLING && state.phase != GamePhase.RESOLVE) {
                Box(
                    modifier = Modifier
                        .offset(x = innerWidth * state.aimFraction - TOKEN_SIZE / 2)
                        .align(Alignment.CenterStart)
                        .size(TOKEN_SIZE)
                        .shadow(6.dp, CircleShape, spotColor = AccentPink.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    TokenEmblem(type = state.targetToken, size = TOKEN_SIZE, decorative = true)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(FIELD_HEIGHT)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val rows = GameConfig.PEG_ROWS
                if (state.aimGuide && state.phase == GamePhase.IDLE) {
                    val guideX = state.aimFraction * size.width
                    drawLine(
                        color = AccentFrost.copy(alpha = 0.5f),
                        start = Offset(guideX, 0f),
                        end = Offset(guideX, size.height * (0.5f / rows)),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )
                }
                state.pegs.forEach { peg ->
                    val centerX = peg.x * size.width
                    val centerY = (peg.row + 0.5f) / rows * size.height
                    val goldActive = peg.ribbon && !state.spentRibbonPegs.contains(peg.id)
                    val lit = state.litPegs.contains(peg.id)
                    val baseRadius = if (peg.ribbon) 9f else 7f
                    val radius = baseRadius * (if (lit) 1.35f else 1f)
                    drawCircle(
                        color = when {
                            goldActive -> TokenGold
                            peg.ribbon -> TokenGold.copy(alpha = 0.35f)
                            else -> PegPlain
                        },
                        radius = radius,
                        center = Offset(centerX, centerY)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.7f),
                        radius = radius * 0.34f,
                        center = Offset(centerX - radius * 0.28f, centerY - radius * 0.3f)
                    )
                    if (lit) {
                        drawCircle(
                            color = AccentPink.copy(alpha = 0.28f),
                            radius = radius * 2.1f,
                            center = Offset(centerX, centerY)
                        )
                    }
                }
            }
            if (state.phase == GamePhase.FALLING || state.phase == GamePhase.RESOLVE) {
                Box(
                    modifier = Modifier
                        .offset(
                            x = innerWidth * state.tokenX - TOKEN_SIZE / 2,
                            y = (FIELD_HEIGHT - TOKEN_SIZE) * state.tokenY
                        )
                        .size(TOKEN_SIZE)
                        .shadow(8.dp, CircleShape, spotColor = AccentPink.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    TokenEmblem(type = state.targetToken, size = TOKEN_SIZE, decorative = true)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(ZONE_HEIGHT),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            state.zoneOrder.forEachIndexed { index, token ->
                val accent = tokenColor(token)
                val isTarget = index == state.targetZone
                val landedHere = state.landedZone == index
                val scale = when {
                    landedHere && state.lastMatch -> 1.06f
                    isTarget -> zonePulse
                    else -> 1f
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .scale(scale)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accent.copy(alpha = if (isTarget) 0.3f else 0.18f))
                        .border(2.dp, accent.copy(alpha = if (isTarget) 1f else 0.5f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .align(Alignment.TopCenter)
                            .background(Color.White.copy(alpha = 0.45f))
                    )
                    TokenEmblem(type = token, size = 30.dp, decorative = true)
                }
            }
        }
    }
}
