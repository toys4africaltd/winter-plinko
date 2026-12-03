package com.Baxmimo4.Tollid.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.core.di.ServiceLocator
import com.Baxmimo4.Tollid.core.theme.AccentFrost
import com.Baxmimo4.Tollid.core.theme.AccentPink
import com.Baxmimo4.Tollid.core.theme.PlumDeep
import com.Baxmimo4.Tollid.core.theme.PlumDisc
import com.Baxmimo4.Tollid.core.theme.PlumGlow
import com.Baxmimo4.Tollid.core.theme.PlumMid
import com.Baxmimo4.Tollid.core.theme.TextFaint
import com.Baxmimo4.Tollid.core.theme.TextOnDark
import com.Baxmimo4.Tollid.core.theme.TextOnDarkMuted
import com.Baxmimo4.Tollid.core.ui.BackdropBlob
import com.Baxmimo4.Tollid.core.ui.SnowfallBackground
import com.Baxmimo4.Tollid.domain.model.SnowDensity

@Composable
fun SplashRoute(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.viewModelFactory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    var handled by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        if (finished && !handled) {
            handled = true
            onFinished()
        }
    }

    SplashScreen()
}

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "splash")
    val breath by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splashBreath"
    )
    val ring by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 5200, easing = LinearEasing)),
        label = "splashRing"
    )

    SnowfallBackground(
        density = SnowDensity.FULL,
        gradient = listOf(PlumDeep, PlumMid, PlumDeep),
        imageAlpha = 0.22f,
        overlayAlpha = 0.94f,
        modifier = modifier,
        blobs = listOf(BackdropBlob(PlumGlow.copy(alpha = 0.30f), 220.dp, 0.5f, 0.38f)),
        flakeColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(212.dp).rotate(ring)) {
                    drawArc(
                        color = AccentFrost.copy(alpha = 0.55f),
                        startAngle = 0f,
                        sweepAngle = 300f,
                        useCenter = false,
                        topLeft = androidx.compose.ui.geometry.Offset(6f, 6f),
                        size = Size(size.width - 12f, size.height - 12f),
                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(breath)
                        .shadow(18.dp, CircleShape, spotColor = AccentPink.copy(alpha = 0.45f))
                        .clip(CircleShape)
                        .background(PlumDisc)
                        .border(1.5.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_logo),
                        modifier = Modifier.size(112.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Box(modifier = Modifier.height(44.dp))

            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.splash_title),
                    style = MaterialTheme.typography.displaySmall,
                    fontSize = 34.sp,
                    maxLines = 1,
                    color = AccentPink.copy(alpha = 0.35f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.offset(y = 3.dp)
                )
                Text(
                    text = stringResource(R.string.splash_title),
                    style = MaterialTheme.typography.displaySmall,
                    fontSize = 34.sp,
                    maxLines = 1,
                    color = TextOnDark,
                    textAlign = TextAlign.Center
                )
            }

            Box(modifier = Modifier.height(32.dp))

            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 13.sp,
                letterSpacing = 4.sp,
                color = TextOnDarkMuted,
                textAlign = TextAlign.Center
            )

            Box(modifier = Modifier.height(28.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = AccentPink,
                trackColor = Color.White.copy(alpha = 0.14f)
            )

            Box(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                letterSpacing = 5.sp,
                color = TextFaint,
                textAlign = TextAlign.Center
            )
        }
    }
}
