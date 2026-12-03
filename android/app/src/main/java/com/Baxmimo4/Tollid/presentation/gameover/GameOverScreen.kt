package com.Baxmimo4.Tollid.presentation.gameover

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.config.GameConfig
import com.Baxmimo4.Tollid.core.di.ServiceLocator
import com.Baxmimo4.Tollid.core.theme.AccentFrost
import com.Baxmimo4.Tollid.core.theme.AccentPink
import com.Baxmimo4.Tollid.core.theme.ResultBgDeep
import com.Baxmimo4.Tollid.core.theme.ResultBgMid
import com.Baxmimo4.Tollid.core.theme.ResultBgTop
import com.Baxmimo4.Tollid.core.theme.TextPrimary
import com.Baxmimo4.Tollid.core.theme.TextSecondary
import com.Baxmimo4.Tollid.core.theme.TokenGold
import com.Baxmimo4.Tollid.core.theme.TokenPlum
import com.Baxmimo4.Tollid.core.ui.BackdropBlob
import com.Baxmimo4.Tollid.core.ui.ClayCard
import com.Baxmimo4.Tollid.core.ui.PrimaryButton
import com.Baxmimo4.Tollid.core.ui.SecondaryButton
import com.Baxmimo4.Tollid.core.ui.SnowfallBackground
import com.Baxmimo4.Tollid.core.ui.StarStrip
import com.Baxmimo4.Tollid.core.ui.StatCard
import com.Baxmimo4.Tollid.core.ui.TokenEmblem
import com.Baxmimo4.Tollid.core.ui.formatScore
import com.Baxmimo4.Tollid.core.ui.tokenColor
import com.Baxmimo4.Tollid.domain.model.LevelResult

@Composable
fun GameOverRoute(
    result: LevelResult,
    onPlayAgain: () -> Unit,
    onLevels: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        gameOverViewModel.load(result)
    }

    GameOverScreen(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onLevels = onLevels,
        onMenu = onMenu
    )
}

private data class ResultStat(val label: String, val value: String, val accent: Color)

@Composable
fun GameOverScreen(
    result: LevelResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onLevels: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats = listOfNotNull(
        ResultStat(stringResource(R.string.stat_score), formatScore(result.score), AccentPink),
        ResultStat(stringResource(R.string.stat_matched), result.matched.toString(), TokenPlum),
        if (result.snowflakes > 0) {
            ResultStat(stringResource(R.string.stat_snow), result.snowflakes.toString(), AccentFrost)
        } else {
            null
        },
        if (state.bestScore > 0) {
            ResultStat(stringResource(R.string.stat_best), formatScore(state.bestScore), TokenGold)
        } else {
            null
        }
    )

    SnowfallBackground(
        density = state.snow,
        gradient = listOf(ResultBgTop, ResultBgMid, ResultBgDeep),
        imageAlpha = 0.45f,
        overlayAlpha = 0.9f,
        modifier = modifier,
        blobs = listOf(
            BackdropBlob(AccentPink.copy(alpha = 0.14f), 190.dp, 0.2f, 0.22f),
            BackdropBlob(TokenPlum.copy(alpha = 0.12f), 200.dp, 0.82f, 0.8f)
        ),
        flakeColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                Text(
                    text = stringResource(if (result.won) R.string.result_win else R.string.result_lose),
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                StarStrip(earned = result.stars, size = 34.dp)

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

                val card = state.card
                if (card != null) {
                    ClayCard(
                        modifier = Modifier.fillMaxWidth(),
                        accent = tokenColor(card.token),
                        corner = 24.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(tokenColor(card.token).copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                TokenEmblem(type = card.token, size = 42.dp, decorative = true)
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.new_card),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokenColor(card.token)
                                )
                                Text(
                                    text = stringResource(card.nameRes),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = stringResource(card.captionRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = stringResource(
                            R.string.card_progress,
                            result.cardProgress,
                            GameConfig.CARD_PROGRESS_PER_CARD
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            PrimaryButton(
                text = stringResource(R.string.drop_again),
                onClick = onPlayAgain,
                height = 72.dp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.levels),
                    onClick = onLevels,
                    accent = AccentFrost,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.menu),
                    onClick = onMenu,
                    accent = TokenPlum,
                    leadingPainter = painterResource(R.drawable.icon_home),
                    leadingDescription = stringResource(R.string.cd_home),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
