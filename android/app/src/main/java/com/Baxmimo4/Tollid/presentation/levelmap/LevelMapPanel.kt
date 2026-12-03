package com.Baxmimo4.Tollid.presentation.levelmap

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.di.ServiceLocator
import com.Baxmimo4.Tollid.core.theme.AccentPink
import com.Baxmimo4.Tollid.core.theme.AccentRed
import com.Baxmimo4.Tollid.core.theme.Disabled
import com.Baxmimo4.Tollid.core.theme.DisabledText
import com.Baxmimo4.Tollid.core.theme.FrostBgDeep
import com.Baxmimo4.Tollid.core.theme.FrostBgMid
import com.Baxmimo4.Tollid.core.theme.FrostBgTop
import com.Baxmimo4.Tollid.core.theme.SurfaceWhite
import com.Baxmimo4.Tollid.core.theme.TextPrimary
import com.Baxmimo4.Tollid.core.theme.TextSecondary
import com.Baxmimo4.Tollid.core.theme.TokenPlum
import com.Baxmimo4.Tollid.core.ui.MenuBlobs
import com.Baxmimo4.Tollid.core.ui.ScreenHeader
import com.Baxmimo4.Tollid.core.ui.SecondaryButton
import com.Baxmimo4.Tollid.core.ui.SnowfallBackground
import com.Baxmimo4.Tollid.core.ui.StarStrip

@Composable
fun LevelMapRoute(
    onPlayLevel: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val levelMapViewModel: LevelMapViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by levelMapViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        levelMapViewModel.refresh()
    }

    LevelMapPanel(
        state = state,
        onPlayLevel = onPlayLevel,
        onMenu = onMenu
    )
}

@Composable
fun LevelMapPanel(
    state: LevelMapUiState,
    onPlayLevel: (Int) -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "levelMap")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "levelPulse"
    )

    SnowfallBackground(
        density = state.snow,
        gradient = listOf(FrostBgTop, FrostBgMid, FrostBgDeep),
        imageAlpha = 0.45f,
        overlayAlpha = 0.9f,
        modifier = modifier,
        blobs = MenuBlobs,
        flakeColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.levelmap_title),
                trailing = {
                    Text(
                        text = stringResource(R.string.value_fraction, state.totalStars, state.maxStars),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
            ) {
                state.nodes.chunked(3).forEachIndexed { rowIndex, rowNodes ->
                    val ordered = if (rowIndex % 2 == 0) rowNodes else rowNodes.reversed()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ordered.forEach { node ->
                            LevelNodeTile(
                                node = node,
                                pulse = pulse,
                                onPlayLevel = onPlayLevel
                            )
                        }
                    }
                }

                if (state.nodes.count { it.unlocked } <= 1) {
                    Text(
                        text = stringResource(R.string.levelmap_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                accent = TokenPlum,
                leadingPainter = painterResource(R.drawable.icon_home),
                leadingDescription = stringResource(R.string.cd_home),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LevelNodeTile(
    node: LevelNode,
    pulse: Float,
    onPlayLevel: (Int) -> Unit
) {
    val lockedDescription = stringResource(R.string.cd_locked)
    val openDescription = stringResource(R.string.cd_level, node.index + 1, node.stars)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .scale(if (node.current) pulse else 1f)
                .shadow(10.dp, CircleShape, spotColor = AccentPink.copy(alpha = 0.45f))
                .clip(CircleShape)
                .background(
                    if (node.unlocked) {
                        Brush.verticalGradient(listOf(SurfaceWhite, FrostBgMid))
                    } else {
                        Brush.verticalGradient(listOf(Disabled, Disabled))
                    }
                )
                .border(
                    if (node.current) 3.dp else 1.5.dp,
                    if (node.current) AccentRed else AccentPink.copy(alpha = 0.35f),
                    CircleShape
                )
                .semantics { stateDescription = if (node.unlocked) openDescription else lockedDescription }
                .clickable(enabled = node.unlocked) { onPlayLevel(node.index) },
            contentAlignment = Alignment.Center
        ) {
            if (node.unlocked) {
                Text(
                    text = stringResource(R.string.level_number, node.index + 1),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            } else {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_lock),
                    contentDescription = null,
                    tint = DisabledText,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        if (node.unlocked) {
            StarStrip(earned = node.stars, size = 13.dp)
        } else {
            Text(
                text = stringResource(R.string.locked),
                style = MaterialTheme.typography.labelSmall,
                color = DisabledText
            )
        }
    }
}
