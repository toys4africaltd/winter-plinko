package com.Baxmimo4.Tollid.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.core.di.ServiceLocator
import com.Baxmimo4.Tollid.core.theme.AccentFrost
import com.Baxmimo4.Tollid.core.theme.AccentPink
import com.Baxmimo4.Tollid.core.theme.SnowBgDeep
import com.Baxmimo4.Tollid.core.theme.SnowBgMid
import com.Baxmimo4.Tollid.core.theme.SnowBgTop
import com.Baxmimo4.Tollid.core.theme.TextPrimary
import com.Baxmimo4.Tollid.core.theme.TextSecondary
import com.Baxmimo4.Tollid.core.theme.TokenGold
import com.Baxmimo4.Tollid.core.theme.TokenPlum
import com.Baxmimo4.Tollid.core.ui.ClayCard
import com.Baxmimo4.Tollid.core.ui.MenuBlobs
import com.Baxmimo4.Tollid.core.ui.PrimaryButton
import com.Baxmimo4.Tollid.core.ui.SecondaryButton
import com.Baxmimo4.Tollid.core.ui.SnowBalancePill
import com.Baxmimo4.Tollid.core.ui.SnowfallBackground
import com.Baxmimo4.Tollid.core.ui.StarStrip
import com.Baxmimo4.Tollid.core.ui.StatCard
import com.Baxmimo4.Tollid.core.ui.TokenEmblem
import com.Baxmimo4.Tollid.core.ui.formatScore

@Composable
fun MenuRoute(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onTutorial: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    MenuScreen(
        state = state,
        onPlay = onPlay,
        onLevels = onLevels,
        onTutorial = onTutorial,
        onCollection = onCollection,
        onMissions = onMissions,
        onSettings = onSettings
    )
}

private data class StatEntry(val label: String, val value: String, val accent: Color)

@Composable
fun MenuScreen(
    state: MenuUiState,
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onTutorial: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "menu")
    val ctaScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "menuCta"
    )

    val maxStars = GameConfig.LEVEL_COUNT * GameConfig.STARS_PER_LEVEL
    val stats = listOfNotNull(
        if (state.bestScore > 0) {
            StatEntry(stringResource(R.string.stat_best), formatScore(state.bestScore), AccentPink)
        } else {
            null
        },
        if (state.totalStars > 0) {
            StatEntry(
                stringResource(R.string.stat_stars),
                stringResource(R.string.value_fraction, state.totalStars, maxStars),
                TokenGold
            )
        } else {
            null
        },
        if (state.cards > 0) {
            StatEntry(
                stringResource(R.string.stat_cards),
                stringResource(R.string.value_fraction, state.cards, GameConfig.CARD_COUNT),
                TokenPlum
            )
        } else {
            null
        },
        if (state.sets > 0) {
            StatEntry(
                stringResource(R.string.stat_sets),
                stringResource(R.string.value_fraction, state.sets, GameConfig.SET_COUNT),
                AccentFrost
            )
        } else {
            null
        }
    )

    SnowfallBackground(
        density = state.snow,
        gradient = listOf(SnowBgTop, SnowBgMid, SnowBgDeep),
        imageAlpha = 0.5f,
        overlayAlpha = 0.88f,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_logo),
                        modifier = Modifier.size(40.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.splash_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                SnowBalancePill(amount = state.snowflakes)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = AccentPink,
                    corner = 28.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.menu_level_ready, state.nextLevel + 1),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            StarStrip(earned = state.nextLevelStars, size = 20.dp)
                        }
                        TokenEmblem(type = state.nextToken, size = 48.dp)
                    }
                }

                if (stats.size >= 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        stats.take(3).forEach { entry ->
                            StatCard(
                                label = entry.label,
                                value = entry.value,
                                accent = entry.accent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.menu_empty),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.levels),
                        onClick = onLevels,
                        accent = AccentFrost,
                        height = 52.dp,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.tutorial),
                        onClick = onTutorial,
                        accent = TokenPlum,
                        height = 52.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.collection),
                        onClick = onCollection,
                        accent = TokenPlum,
                        height = 52.dp,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.missions),
                        onClick = onMissions,
                        accent = AccentFrost,
                        height = 52.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Text(
                text = stringResource(R.string.menu_hint),
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 15.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            PrimaryButton(
                text = stringResource(R.string.play),
                onClick = { onPlay(state.nextLevel) },
                leadingIcon = ImageVector.vectorResource(R.drawable.ic_play_arrow),
                height = 72.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(ctaScale)
            )

            Spacer(modifier = Modifier.height(16.dp))

            SecondaryButton(
                text = stringResource(R.string.settings),
                onClick = onSettings,
                accent = AccentFrost,
                height = 56.dp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
