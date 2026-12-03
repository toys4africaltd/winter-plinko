package com.Baxmimo4.Tollid.core.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Baxmimo4.Tollid.R
import com.Baxmimo4.Tollid.domain.model.SnowDensity
import kotlin.math.sin
import kotlin.random.Random

data class BackdropBlob(
    val color: Color,
    val radius: Dp,
    val x: Float,
    val y: Float
)

@Composable
fun SnowfallBackground(
    density: SnowDensity,
    gradient: List<Color>,
    imageAlpha: Float,
    overlayAlpha: Float,
    modifier: Modifier = Modifier,
    blobs: List<BackdropBlob> = emptyList(),
    flakeColor: Color = Color.White,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = imageAlpha
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(overlayAlpha)
                .background(Brush.verticalGradient(gradient))
        )
        if (blobs.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                blobs.forEach { blob ->
                    val center = Offset(size.width * blob.x, size.height * blob.y)
                    val radius = blob.radius.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(blob.color, Color.Transparent),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
            }
        }
        if (density.flakes > 0) {
            Snowfall(count = density.flakes, color = flakeColor)
        }
        content()
    }
}

@Composable
private fun Snowfall(count: Int, color: Color) {
    val transition = rememberInfiniteTransition(label = "snowfall")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 9000, easing = LinearEasing)),
        label = "snowfallPhase"
    )
    val flakes = remember(count) {
        val random = Random(count * 977L)
        List(count) {
            Flake(
                x = random.nextFloat(),
                offset = random.nextFloat(),
                radius = 1.6f + random.nextFloat() * 3.2f,
                sway = 6f + random.nextFloat() * 16f
            )
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        flakes.forEach { flake ->
            val progress = (flake.offset + phase) % 1f
            val drift = sin((progress + flake.offset) * TAU) * flake.sway
            drawCircle(
                color = color.copy(alpha = 0.22f + flake.offset * 0.45f),
                radius = flake.radius,
                center = Offset(flake.x * size.width + drift, progress * size.height)
            )
        }
    }
}

private data class Flake(
    val x: Float,
    val offset: Float,
    val radius: Float,
    val sway: Float
)

private const val TAU = 6.2831855f

val MenuBlobs: List<BackdropBlob>
    get() = listOf(
        BackdropBlob(Color(0x1AFF69B4), 150.dp, 0.18f, 0.16f),
        BackdropBlob(Color(0x1A3E7BD6), 190.dp, 0.84f, 0.82f)
    )
