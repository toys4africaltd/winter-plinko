package com.Baxmimo4.Tollid.presentation.tutorial

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.di.ServiceLocator
import com.Baxmimo4.Tollid.core.theme.AccentFrost
import com.Baxmimo4.Tollid.core.theme.AccentPink
import com.Baxmimo4.Tollid.core.theme.Disabled
import com.Baxmimo4.Tollid.core.theme.PegPlain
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
import com.Baxmimo4.Tollid.core.ui.ScreenHeader
import com.Baxmimo4.Tollid.core.ui.SecondaryButton
import com.Baxmimo4.Tollid.core.ui.SnowfallBackground

@Composable
fun TutorialRoute(onMenu: () -> Unit) {
    val tutorialViewModel: TutorialViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val state by tutorialViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        tutorialViewModel.refresh()
    }

    TutorialPanel(
        state = state,
        onNext = { tutorialViewModel.goNext() },
        onBack = { tutorialViewModel.goBack() },
        onMenu = onMenu
    )
}

@Composable
fun TutorialPanel(
    state: TutorialUiState,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    SnowfallBackground(
        density = state.snow,
        gradient = listOf(SnowBgTop, SnowBgMid, SnowBgDeep),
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
            ScreenHeader(title = stringResource(R.string.tutorial_title))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    accent = AccentPink,
                    corner = 28.dp,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TutorialDiagram(step = state.step)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(state.titleRes),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(state.bodyRes),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    repeat(state.total) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == state.step) 12.dp else 8.dp)
                                .background(
                                    if (index == state.step) AccentPink else Disabled,
                                    CircleShape
                                )
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.step_counter, state.step + 1, state.total),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.back),
                    onClick = onBack,
                    enabled = state.step > 0,
                    accent = AccentFrost,
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = stringResource(R.string.next),
                    onClick = onNext,
                    enabled = state.step < state.total - 1,
                    height = 56.dp,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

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
private fun TutorialDiagram(step: Int) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        val width = size.width
        val height = size.height
        drawLine(
            color = AccentFrost.copy(alpha = 0.3f),
            start = Offset(width * 0.1f, height * 0.16f),
            end = Offset(width * 0.9f, height * 0.16f),
            strokeWidth = 10f,
            cap = StrokeCap.Round
        )
        when (step) {
            0 -> {
                drawCircle(AccentPink, radius = 14f, center = Offset(width * 0.3f, height * 0.16f))
                drawLine(
                    color = AccentPink.copy(alpha = 0.6f),
                    start = Offset(width * 0.3f, height * 0.38f),
                    end = Offset(width * 0.68f, height * 0.38f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                )
                drawCircle(AccentPink.copy(alpha = 0.35f), radius = 20f, center = Offset(width * 0.68f, height * 0.38f))
            }

            1 -> {
                for (row in 0 until 2) {
                    val count = if (row == 0) 5 else 4
                    for (index in 0 until count) {
                        val x = width * ((index + if (row == 0) 0.5f else 1f) / 5f)
                        drawCircle(PegPlain, radius = 9f, center = Offset(x, height * (0.45f + row * 0.24f)))
                    }
                }
                drawCircle(AccentPink, radius = 14f, center = Offset(width * 0.42f, height * 0.16f))
                drawCircle(AccentPink.copy(alpha = 0.4f), radius = 11f, center = Offset(width * 0.5f, height * 0.56f))
                drawCircle(AccentPink.copy(alpha = 0.2f), radius = 9f, center = Offset(width * 0.58f, height * 0.82f))
            }

            2 -> {
                for (index in 0 until 5) {
                    val boxWidth = width * 0.17f
                    val left = width * 0.06f + index * (boxWidth + width * 0.025f)
                    drawRoundRect(
                        color = if (index == 2) TokenPlum else PegPlain.copy(alpha = 0.6f),
                        topLeft = Offset(left, height * 0.55f),
                        size = androidx.compose.ui.geometry.Size(boxWidth, height * 0.3f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                    )
                }
                drawCircle(TokenPlum, radius = 14f, center = Offset(width * 0.5f, height * 0.16f))
            }

            else -> {
                for (index in 0 until 5) {
                    val x = width * ((index + 0.5f) / 5f)
                    drawCircle(
                        color = if (index == 2) TokenGold else PegPlain,
                        radius = if (index == 2) 13f else 9f,
                        center = Offset(x, height * 0.5f)
                    )
                }
                drawCircle(
                    color = TokenGold.copy(alpha = 0.3f),
                    radius = 30f,
                    center = Offset(width * 0.5f, height * 0.5f),
                    style = Stroke(width = 5f)
                )
                drawCircle(AccentPink, radius = 14f, center = Offset(width * 0.5f, height * 0.16f))
            }
        }
    }
}
