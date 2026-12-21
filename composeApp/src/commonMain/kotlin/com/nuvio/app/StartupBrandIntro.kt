package com.nuvio.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.features.settings.rememberAppBrandIconPainter
import kotlinx.coroutines.flow.first
import kotlin.math.sin

internal fun startupIntroShouldShow(desktop: Boolean, ownsRuntime: Boolean, finished: Boolean): Boolean =
    desktop && ownsRuntime && !finished

internal data class StartupBrandFrame(val iconScale: Float, val arcAlpha: Float, val wordmarkAlpha: Float)

internal fun startupBrandFrame(progress: Float): StartupBrandFrame {
    val t = progress.coerceIn(0f, 1f)
    val shrink = FastOutSlowInEasing.transform(((t - .23f) / .45f).coerceIn(0f, 1f))
    val arc = ((t - .24f) / .38f).coerceIn(0f, 1f)
    return StartupBrandFrame(
        iconScale = 1f - .72f * shrink,
        arcAlpha = sin(arc * kotlin.math.PI).toFloat().coerceAtLeast(0f),
        wordmarkAlpha = ((t - .60f) / .26f).coerceIn(0f, 1f),
    )
}

@Composable
internal fun StartupBrandIntro(
    ready: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    onReveal: () -> Unit = {},
) {
    val progress = remember { Animatable(0f) }
    val opacity = remember { Animatable(1f) }
    val painter = rememberAppBrandIconPainter()
    var labelWidth by remember { mutableIntStateOf(0) }
    val gapPx = with(LocalDensity.current) { 8.dp.toPx() }
    val labelShift = with(LocalDensity.current) { (134.dp.toPx() * .28f + gapPx) / 2f }
    val readyState = rememberUpdatedState(ready)
    val finish = rememberUpdatedState(onFinished)
    val reveal = rememberUpdatedState(onReveal)
    LaunchedEffect(Unit) {
        // Readiness must not cancel the part of the intro that the user is about to see.
        // Initialization and the profile picker are already running below this layer.
        progress.animateTo(1f, tween(1500, easing = LinearEasing))
        snapshotFlow { readyState.value }.first { it }
        reveal.value()
        opacity.animateTo(0f, tween(200))
        finish.value()
    }

    Box(
        modifier.fillMaxSize()
            .drawBehind { drawRect(Color(0xFF101010).copy(alpha = opacity.value)) }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                }
            }
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.graphicsLayer { alpha = opacity.value },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(154.dp)) {
                val frame = startupBrandFrame(progress.value)
                if (frame.arcAlpha > 0f) {
                    val diameter = size.minDimension * (.82f - progress.value * .54f)
                    val start = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
                    val rotation = -142f + 420f * progress.value
                    for ((index, color) in listOf(Color(0xFF26D9EE), Color(0xFF5355F4), Color(0xFFB83CEB)).withIndex()) {
                        drawArc(color, rotation + index * 120f, 64f, false,
                            topLeft = start, size = Size(diameter, diameter), alpha = frame.arcAlpha,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
                    }
                    val point = 5.dp.toPx()
                    drawPath(Path().apply {
                        moveTo(center.x - point * .55f, center.y - point)
                        lineTo(center.x + point, center.y)
                        lineTo(center.x - point * .55f, center.y + point)
                        close()
                    }, Color.White, alpha = frame.arcAlpha)
                }
            }
            Image(painter, contentDescription = null, modifier = Modifier.size(134.dp).graphicsLayer {
                val frame = startupBrandFrame(progress.value)
                scaleX = frame.iconScale
                scaleY = frame.iconScale
                translationX = -(labelWidth + gapPx) / 2f * frame.wordmarkAlpha
                alpha = 1f - .88f * frame.arcAlpha
            })
            Text("NuvioCodeineXO", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold,
                maxLines = 1, softWrap = false, modifier = Modifier.onSizeChanged { labelWidth = it.width }.graphicsLayer {
                    val reveal = startupBrandFrame(progress.value).wordmarkAlpha
                    alpha = reveal
                    translationX = labelShift * (1f + (1f - reveal) * .4f)
                })
        }
    }
}
