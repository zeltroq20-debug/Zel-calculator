package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.GuideLanguage
import com.example.domain.VideoSceneType
import com.example.domain.VideoStep
import com.example.domain.VideoTutorial
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.ZalTheme
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * Interactive offline 8-second animated video tutorial player rendered inside a sleek
 * mobile phone frame ("mobile layer") with play/pause, timeline scrubbing, step navigation,
 * speed toggle, animated Canvas graphics, glowing finger tap ripple, and bilingual captions.
 */
@Composable
fun MiniVideoPlayer(
    tutorial: VideoTutorial,
    language: GuideLanguage,
    onTryLive: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val zalColors = ZalTheme.colors
    val accent = quantityColor(tutorial.accentQuantity)
    val accentContainer = quantityContainerColor(tutorial.accentQuantity)

    var positionMs by remember(tutorial.id) { mutableIntStateOf(0) }
    var isPlaying by remember(tutorial.id) { mutableStateOf(true) }
    var speed by remember(tutorial.id) { mutableFloatStateOf(1f) }

    val duration = tutorial.durationMs.coerceAtLeast(1000)

    LaunchedEffect(tutorial.id, isPlaying, speed) {
        if (!isPlaying) return@LaunchedEffect
        var lastFrame = withFrameMillis { it }
        while (isPlaying) {
            val now = withFrameMillis { it }
            val delta = ((now - lastFrame) * speed).toInt().coerceIn(0, 120)
            lastFrame = now
            val next = positionMs + delta
            positionMs = if (next >= duration) 0 else next
        }
    }

    val currentStepIndex = remember(tutorial.id, positionMs) {
        val idx = tutorial.steps.indexOfFirst { positionMs >= it.startMs && positionMs < it.endMs }
        if (idx >= 0) idx else (tutorial.steps.lastIndex.coerceAtLeast(0))
    }
    val currentStep = tutorial.steps.getOrNull(currentStepIndex)
    val stepProgress = if (currentStep != null) {
        ((positionMs - currentStep.startMs).toFloat() / (currentStep.endMs - currentStep.startMs).coerceAtLeast(1))
            .coerceIn(0f, 1f)
    } else 0f

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "tap_pulse",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("mini_video_player"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Video Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = accentContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "8s GUIDE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tutorial.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = tutorial.shortCode,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = accent,
                    )
                }
                Surface(
                    onClick = { speed = if (speed == 1f) 1.5f else 1f },
                    shape = RoundedCornerShape(10.dp),
                    color = zalColors.subtleSurface,
                    border = BorderStroke(1.dp, zalColors.cardBorder),
                    modifier = Modifier.testTag("video_speed_toggle"),
                ) {
                    Text(
                        text = if (speed == 1f) "1×" else "1.5×",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            // Mobile Phone Layer Viewport ("موبائل کی لیئر")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(228.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.22f),
                                Color(0xFF060A13),
                            ),
                        ),
                    )
                    .clickable { isPlaying = !isPlaying }
                    .testTag("video_canvas_surface"),
                contentAlignment = Alignment.Center,
            ) {
                // Sleek Smartphone Mockup Frame
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF0D1422),
                    border = BorderStroke(2.2.dp, accent.copy(alpha = 0.65f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .width(156.dp)
                        .height(206.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Top notch speaker bar
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 6.dp)
                                .width(44.dp)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                        )

                        // Animated Scene Layer
                        if (currentStep != null) {
                            VideoSceneCanvas(
                                step = currentStep,
                                accent = accent,
                                stepProgress = stepProgress,
                                pulse = pulse,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 18.dp, bottom = 14.dp, start = 10.dp, end = 10.dp),
                            )

                            // Crisp overlay text inside phone screen
                            AnimatedContent(
                                targetState = currentStep,
                                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                                label = "phone_step_overlay",
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 10.dp),
                            ) { step ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Surface(
                                        color = Color(0xFF090E19).copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                                    ) {
                                        Text(
                                            text = step.screenValue,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                            ),
                                            color = accent,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                    Text(
                                        text = step.formulaLine,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                        ),
                                        color = Color.White.copy(alpha = 0.82f),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }

                            // Bottom mini tap hint pill inside phone
                            Surface(
                                color = accent.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 10.dp),
                            ) {
                                Text(
                                    text = "Step ${currentStep.stepNumber}: ${currentStep.tapLabel}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }

                        // Paused indicator
                        if (!isPlaying) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Paused",
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp),
                                )
                            }
                        }
                    }
                }

                // Side Time Badge
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                ) {
                    val curSec = positionMs / 1000f
                    val totSec = duration / 1000f
                    Text(
                        text = String.format(Locale.US, "0:%02d / 0:%02d", curSec.toInt(), totSec.toInt()),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                // Step Badge Top-Right
                Surface(
                    color = accent.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                ) {
                    Text(
                        text = "${currentStepIndex + 1} / ${tutorial.steps.size}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            // Step Timeline Pill Strip (4 micro-steps × 2s each)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                tutorial.steps.forEachIndexed { idx, step ->
                    val isCurrent = idx == currentStepIndex
                    val isDone = idx < currentStepIndex
                    Surface(
                        onClick = { positionMs = step.startMs },
                        color = when {
                            isCurrent -> accentContainer
                            isDone -> accent.copy(alpha = 0.2f)
                            else -> zalColors.subtleSurface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isCurrent) accent else zalColors.cardBorder.copy(alpha = 0.7f),
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("video_step_chip_${step.stepNumber}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = "Step ${step.stepNumber}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                ),
                                color = if (isCurrent) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${step.startMs / 1000}–${step.endMs / 1000}s",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            )
                        }
                    }
                }
            }

            // Live Step Caption Box
            if (currentStep != null) {
                Surface(
                    color = zalColors.subtleSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, zalColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = if (language == GuideLanguage.ROMAN_URDU) currentStep.titleUr else currentStep.titleEn,
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                        )
                        Text(
                            text = if (language == GuideLanguage.ROMAN_URDU) currentStep.captionUr else currentStep.captionEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Scrubber Slider
            Slider(
                value = positionMs.toFloat(),
                onValueChange = {
                    positionMs = it.toInt().coerceIn(0, duration - 1)
                },
                valueRange = 0f..duration.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = zalColors.cardBorder,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_scrubber_slider"),
            )

            // Playback Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { positionMs = 0; isPlaying = true },
                    modifier = Modifier.testTag("video_replay_button"),
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = "Replay 8-second guide")
                }
                IconButton(
                    onClick = {
                        val prev = (currentStepIndex - 1).coerceAtLeast(0)
                        positionMs = tutorial.steps[prev].startMs
                    },
                    modifier = Modifier.testTag("video_prev_step"),
                ) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous step")
                }
                FilledIconButton(
                    onClick = { isPlaying = !isPlaying },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = accent,
                        contentColor = if (zalColors.isDark) Color(0xFF0A0F1A) else Color.White,
                    ),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("video_play_pause_button"),
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(28.dp),
                    )
                }
                IconButton(
                    onClick = {
                        val next = (currentStepIndex + 1).coerceAtMost(tutorial.steps.lastIndex)
                        positionMs = tutorial.steps[next].startMs
                    },
                    modifier = Modifier.testTag("video_next_step"),
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next step")
                }
            }

            if (onTryLive != null) {
                Button(
                    onClick = onTryLive,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = if (zalColors.isDark) Color(0xFF0A0F1A) else Color.White,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("video_try_live_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Launch, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Try This Function Live",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoSceneCanvas(
    step: VideoStep,
    accent: Color,
    stepProgress: Float,
    pulse: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (step.scene) {
            VideoSceneType.OHM_WHEEL -> {
                val diameter = minOf(w, h) * 0.72f
                val tl = Offset(cx - diameter / 2f, cy - diameter / 2f)
                val arcSize = Size(diameter, diameter)
                val colors = listOf(Color(0xFFF59E0B), Color(0xFF0EA5E9), Color(0xFFF43F5E), Color(0xFF10B981))
                colors.forEachIndexed { i, c ->
                    drawArc(
                        color = c.copy(alpha = if (c == accent) 0.75f else 0.22f),
                        startAngle = -90f + i * 90f + 4f,
                        sweepAngle = 82f,
                        useCenter = false,
                        topLeft = tl,
                        size = arcSize,
                        style = Stroke(width = 16f),
                    )
                }
            }
            VideoSceneType.INPUT_TYPING -> {
                repeat(3) { i ->
                    val y = h * (0.24f + i * 0.24f)
                    drawRoundRect(
                        color = if (i == 1) accent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                        topLeft = Offset(12f, y),
                        size = Size(w - 24f, 26f),
                        cornerRadius = CornerRadius(10f, 10f),
                    )
                    if (i == 1) {
                        val barW = (w - 44f) * (0.25f + stepProgress * 0.75f)
                        drawRoundRect(
                            color = accent.copy(alpha = 0.8f),
                            topLeft = Offset(22f, y + 10f),
                            size = Size(barW, 6f),
                            cornerRadius = CornerRadius(3f, 3f),
                        )
                    }
                }
            }
            VideoSceneType.AC_WAVE -> {
                val path = Path()
                val amp = h * 0.22f
                val phase = stepProgress * 2f * PI.toFloat()
                for (x in 0..w.toInt() step 4) {
                    val norm = x / w
                    val y = cy + sin(norm * 4f * PI.toFloat() + phase) * amp
                    if (x == 0) path.moveTo(x.toFloat(), y) else path.lineTo(x.toFloat(), y)
                }
                drawPath(path, color = accent.copy(alpha = 0.85f), style = Stroke(width = 4f))
            }
            VideoSceneType.ENERGY_METER -> {
                val bars = 5
                val barW = (w - 36f) / bars - 6f
                for (i in 0 until bars) {
                    val bh = (h * 0.14f) * (i + 1) * (0.4f + 0.6f * stepProgress)
                    drawRoundRect(
                        color = accent.copy(alpha = 0.35f + i * 0.12f),
                        topLeft = Offset(18f + i * (barW + 6f), h - 22f - bh),
                        size = Size(barW, bh),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                }
            }
            VideoSceneType.VOLTAGE_DROP_CABLE -> {
                drawLine(Color.White.copy(alpha = 0.2f), Offset(16f, cy - 22f), Offset(w - 16f, cy - 22f), strokeWidth = 10f)
                val flowX = 16f + (w - 32f) * stepProgress
                drawCircle(accent, radius = 9f, center = Offset(flowX, cy - 22f))
                drawLine(Color(0xFF10B981).copy(alpha = 0.7f), Offset(16f, cy + 28f), Offset(w - 16f, cy + 28f), strokeWidth = 6f)
            }
            VideoSceneType.RESISTOR_NETWORK -> {
                drawLine(Color.White.copy(alpha = 0.3f), Offset(8f, cy), Offset(w - 8f, cy), strokeWidth = 4f)
                repeat(3) { i ->
                    val bx = w * (0.14f + i * 0.26f)
                    drawRoundRect(
                        color = accent.copy(alpha = 0.3f + (if (i == (stepProgress * 3).toInt().coerceIn(0, 2)) 0.45f else 0f)),
                        topLeft = Offset(bx, cy - 16f),
                        size = Size(w * 0.2f, 32f),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                }
            }
            VideoSceneType.NORMAL_KEYPAD -> {
                val cols = 4
                val rows = 3
                val kw = (w - 32f) / cols - 6f
                val kh = (h * 0.45f) / rows - 6f
                val activeIdx = (stepProgress * 12).toInt().coerceIn(0, 11)
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        drawRoundRect(
                            color = if (idx == activeIdx) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.12f),
                            topLeft = Offset(16f + c * (kw + 6f), h * 0.48f + r * (kh + 6f)),
                            size = Size(kw, kh),
                            cornerRadius = CornerRadius(6f, 6f),
                        )
                    }
                }
            }
            VideoSceneType.PLUGIN_DOCK -> {
                val slide = w - 34f - (stepProgress * 8f)
                drawRoundRect(
                    color = Color(0xFFF59E0B),
                    topLeft = Offset(slide, h * 0.26f),
                    size = Size(30f, 44f),
                    cornerRadius = CornerRadius(10f, 10f),
                )
                drawRoundRect(
                    color = Color(0xFF0EA5E9),
                    topLeft = Offset(slide, h * 0.54f),
                    size = Size(30f, 44f),
                    cornerRadius = CornerRadius(10f, 10f),
                )
            }
            VideoSceneType.RESULT_GLOW -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.5f * (0.6f + 0.4f * pulse)), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = minOf(w, h) * 0.55f,
                    ),
                    radius = minOf(w, h) * 0.55f,
                    center = Offset(cx, cy),
                )
            }
        }

        // Animated glowing finger tap ripple
        val tapX = w * step.tapXFraction
        val tapY = h * step.tapYFraction
        drawCircle(
            color = accent.copy(alpha = (1f - pulse) * 0.7f),
            radius = 8f + pulse * 24f,
            center = Offset(tapX, tapY),
            style = Stroke(width = 3f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = 5f,
            center = Offset(tapX, tapY),
        )
    }
}
