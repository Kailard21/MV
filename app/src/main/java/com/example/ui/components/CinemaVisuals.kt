package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.KenBurnsStyle
import com.example.model.MemorySlide
import com.example.model.PhotoFilter
import com.example.model.SlideImageSource
import com.example.model.TransitionEffect
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.SunsetGoldBright
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

fun formatTimeMs(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

fun buildFilterColorMatrix(filter: PhotoFilter): ColorFilter? {
    return when (filter) {
        PhotoFilter.ORIGINAL -> null
        PhotoFilter.GOLDEN_HOUR -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.08f, 0.04f, 0f, 0f, 8f,
                    0.02f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 0.88f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            ),
        )

        PhotoFilter.WARM_CINEMA -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.14f, 0.05f, 0.02f, 0f, -4f,
                    0.04f, 0.98f, 0.02f, 0f, -2f,
                    0f, 0.02f, 0.84f, 0f, 4f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            ),
        )

        PhotoFilter.TWILIGHT -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.92f, 0.04f, 0.06f, 0f, -8f,
                    0.02f, 0.88f, 0.08f, 0f, -4f,
                    0.04f, 0.08f, 1.08f, 0f, 8f,
                    0f, 0f, 0f, 1f, 0f,
                ),
            ),
        )
    }
}

@Composable
fun SlideImage(
    source: SlideImageSource,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    photoFilter: PhotoFilter = PhotoFilter.ORIGINAL,
) {
    val context = LocalContext.current
    val model = remember(source) {
        val data = when (source) {
            is SlideImageSource.BundledDrawable -> source.resId
            is SlideImageSource.UserPickedUri -> source.uri
        }
        ImageRequest.Builder(context)
            .data(data)
            .crossfade(false)
            .build()
    }
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        colorFilter = buildFilterColorMatrix(photoFilter),
    )
}

@Composable
fun KenBurnsPhotoStage(
    slide: MemorySlide,
    isPlaying: Boolean,
    transitionEffect: TransitionEffect,
    photoFilter: PhotoFilter,
    fillCrop: Boolean,
    showBokeh: Boolean,
    beatIntensity: Float,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ken_burns")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift",
    )
    val beatPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 470, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beat_pulse",
    )

    val activePulse = if (isPlaying) beatPulse * beatIntensity else 0f

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background),
    ) {
        AnimatedContent(
            targetState = slide,
            transitionSpec = {
                when (transitionEffect) {
                    TransitionEffect.CROSSFADE -> {
                        fadeIn(tween(850, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(750, easing = FastOutSlowInEasing))
                    }

                    TransitionEffect.GOLDEN_FADE -> {
                        fadeIn(tween(1100, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(900, easing = FastOutSlowInEasing))
                    }

                    TransitionEffect.SLIDE -> {
                        (slideInHorizontally(tween(650)) { it / 2 } + fadeIn(tween(500))) togetherWith
                            (slideOutHorizontally(tween(650)) { -it / 2 } + fadeOut(tween(500)))
                    }
                }
            },
            label = "slide_transition",
        ) { targetSlide ->
            val scale = when (targetSlide.kenBurns) {
                KenBurnsStyle.ZOOM_IN -> 1.03f + (0.11f * drift) + (0.014f * activePulse)
                KenBurnsStyle.ZOOM_OUT -> 1.15f - (0.10f * drift) + (0.014f * activePulse)
                KenBurnsStyle.PAN_RIGHT, KenBurnsStyle.PAN_LEFT -> 1.12f + (0.014f * activePulse)
            }
            val txFraction = when (targetSlide.kenBurns) {
                KenBurnsStyle.PAN_RIGHT -> -0.045f + (0.09f * drift)
                KenBurnsStyle.PAN_LEFT -> 0.045f - (0.09f * drift)
                else -> 0f
            }

            Box(modifier = Modifier.fillMaxSize()) {
                // Soft blurred-style ambient backdrop when Fit mode is active
                if (!fillCrop) {
                    SlideImage(
                        source = targetSlide.source,
                        contentDescription = "",
                        contentScale = ContentScale.Crop,
                        photoFilter = PhotoFilter.TWILIGHT,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = 0.28f
                                scaleX = 1.15f
                                scaleY = 1.15f
                            },
                    )
                }

                SlideImage(
                    source = targetSlide.source,
                    contentDescription = targetSlide.title,
                    contentScale = if (fillCrop) ContentScale.Crop else ContentScale.Fit,
                    photoFilter = photoFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (fillCrop) {
                                scaleX = scale
                                scaleY = scale
                                translationX = size.width * txFraction
                            } else {
                                val fitScale = 1f + (0.015f * activePulse)
                                scaleX = fitScale
                                scaleY = fitScale
                            }
                        },
                )
            }
        }

        // Subtle golden-hour vignette & edge atmosphere
        if (transitionEffect == TransitionEffect.GOLDEN_FADE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                AmberGlow.copy(alpha = 0.08f + 0.06f * activePulse),
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.48f),
                            ),
                        ),
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.56f),
                                Color.Transparent,
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                            ),
                        ),
                    ),
            )
        }

        if (showBokeh) {
            GoldenBokehOverlay(
                isPlaying = isPlaying,
                beatPulse = activePulse,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private data class BokehParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val phase: Float,
    val baseAlpha: Float,
)

@Composable
fun GoldenBokehOverlay(
    isPlaying: Boolean,
    beatPulse: Float,
    modifier: Modifier = Modifier,
) {
    val particles = remember {
        val rng = Random(2026)
        List(18) {
            BokehParticle(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusDp = 2.5f + rng.nextFloat() * 6.5f,
                speedFactor = 0.4f + rng.nextFloat() * 0.9f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                baseAlpha = 0.14f + rng.nextFloat() * 0.28f,
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "bokeh")
    val time by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bokeh_time",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val speedBoost = if (isPlaying) 1f else 0.25f

        particles.forEach { p ->
            val progress = (p.yFraction - time * p.speedFactor * speedBoost + 2f) % 1f
            val xDrift = sin((time * 2f * PI * p.speedFactor + p.phase).toDouble()).toFloat() * 0.03f
            val cx = ((p.xFraction + xDrift + 1f) % 1f) * w
            val cy = progress * h
            val r = p.radiusDp.dp.toPx() * (1f + 0.18f * beatPulse)
            val alpha = (p.baseAlpha + 0.14f * beatPulse).coerceIn(0f, 0.6f)

            drawCircle(
                color = SunsetGoldBright.copy(alpha = alpha * 0.35f),
                radius = r * 2.1f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = AmberGlow.copy(alpha = alpha),
                radius = r,
                center = Offset(cx, cy),
            )
        }
    }
}

@Composable
fun EqualizerBars(
    isPlaying: Boolean,
    intensity: Float,
    modifier: Modifier = Modifier,
    barCount: Int = 9,
    maxHeight: Dp = 20.dp,
    barWidth: Dp = 3.dp,
) {
    val infinite = rememberInfiniteTransition(label = "eq")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 920, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "eq_phase",
    )

    val barColor = MaterialTheme.colorScheme.primary
    val idleColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)

    Row(
        modifier = modifier.height(maxHeight),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(barCount) { idx ->
            val fraction = if (isPlaying) {
                val wave = (sin((phase + idx * 0.85f).toDouble()).toFloat() + 1f) / 2f
                (0.24f + 0.76f * wave * intensity).coerceIn(0.2f, 1f)
            } else {
                0.22f + (idx % 3) * 0.08f
            }
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .height(maxHeight * fraction)
                    .clip(RoundedCornerShape(50))
                    .background(if (isPlaying) barColor else idleColor),
            )
        }
    }
}
