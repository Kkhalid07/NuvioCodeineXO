package com.nuvio.app.features.profiles

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.navigationMotionDuration
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.coroutineContext

internal data class ProfileAvatarVisual(
    val bounds: Rect,
    val background: Color,
    val foreground: Color,
    val initial: String?,
    val painter: Painter?,
)

internal fun profileAvatarInitial(name: String): String? =
    name.trim().takeIf { it.isNotEmpty() }?.take(1)?.uppercase()

internal data class ProfileAvatarFlight(
    val profileIndex: Int,
    val visual: ProfileAvatarVisual,
    val homeReady: Boolean = false,
)

internal class ProfileAvatarHandoff {
    private val sources = mutableMapOf<Int, () -> ProfileAvatarVisual?>()
    var flight by mutableStateOf<ProfileAvatarFlight?>(null)
        private set
    var destination by mutableStateOf<Rect?>(null)
        private set

    fun updateSource(profileIndex: Int, visual: () -> ProfileAvatarVisual?) {
        sources[profileIndex] = visual
    }

    fun removeSource(profileIndex: Int) {
        sources.remove(profileIndex)
    }

    fun start(profileIndex: Int) {
        if (flight != null) return
        val visual = sources[profileIndex]?.invoke() ?: return
        if (visual.bounds.width <= 0 || visual.bounds.height <= 0) return
        destination = null
        flight = ProfileAvatarFlight(profileIndex, visual)
    }

    fun updateDestination(profileIndex: Int, bounds: Rect) {
        if (flight?.profileIndex == profileIndex && bounds.width > 0 && bounds.height > 0) {
            destination = bounds
        }
    }

    fun clearDestination(profileIndex: Int) {
        if (flight?.profileIndex == profileIndex) destination = null
    }

    fun homeIsReady() {
        flight = flight?.copy(homeReady = true)
    }

    fun reset() {
        flight = null
        destination = null
    }
}

internal val LocalProfileAvatarHandoff = staticCompositionLocalOf<ProfileAvatarHandoff?> { null }

@Composable
internal fun ProfileAvatarFlightOverlay(handoff: ProfileAvatarHandoff, modifier: Modifier = Modifier) {
    val flight = handoff.flight ?: return
    val visual = flight.visual
    val progress = remember(flight.profileIndex) { Animatable(0f) }
    val opacity = remember(flight.profileIndex) { Animatable(1f) }
    val response = remember(flight.profileIndex) { Animatable(.96f) }
    val staging = remember(flight.profileIndex) { Animatable(0f) }
    val density = LocalDensity.current
    val targetWaitingSize = with(density) { 108.dp.toPx() }
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }
    var overlaySize by remember { mutableStateOf(IntSize.Zero) }
    val baseWidth = with(density) { visual.bounds.width.toDp() }
    val baseHeight = with(density) { visual.bounds.height.toDp() }
    val fallbackSize = with(density) { visual.bounds.width.toSp() * .38f }

    LaunchedEffect(flight.profileIndex, flight.homeReady) {
        if (!flight.homeReady) {
            response.animateTo(1f, tween(navigationMotionDuration(85)))
            staging.animateTo(1f, tween(navigationMotionDuration(300), easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(flight.homeReady, flight.profileIndex) {
        if (!flight.homeReady) return@LaunchedEffect
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) {
            handoff.reset()
            return@LaunchedEffect
        }
        // Some layouts or routes have no avatar in the visible bar.
        val destination = withTimeoutOrNull(240L) { snapshotFlow { handoff.destination }.filterNotNull().first() }
        if (destination == null) {
            opacity.animateTo(0f, tween(navigationMotionDuration(115)))
        } else {
            progress.animateTo(1f, tween(navigationMotionDuration(560), easing = FastOutSlowInEasing))
        }
        handoff.reset()
    }

    Box(
        modifier.fillMaxSize()
            .onSizeChanged { overlaySize = it }
            .onGloballyPositioned { overlayOrigin = it.positionInRoot() }
            .clearAndSetSemantics {},
    ) {
        Box(
            Modifier.align(AbsoluteAlignment.TopLeft).size(baseWidth, baseHeight)
                .graphicsLayer {
                    // Keep the avatar, including its fallback glyph, at a fixed layout size.
                    // The layer tracks the live destination without remeasuring on each frame.
                    val center = overlayOrigin + Offset(overlaySize.width / 2f, overlaySize.height / 2f)
                    val waiting = profileAvatarWaitingBounds(visual.bounds, center, targetWaitingSize, staging.value)
                    val fraction = progress.value
                    val bounds = lerp(waiting, handoff.destination ?: waiting, fraction)
                    val feedbackScale = response.value + (1f - response.value) * fraction
                    transformOrigin = TransformOrigin(0f, 0f)
                    translationX = bounds.left - overlayOrigin.x + bounds.width * (1f - feedbackScale) / 2f
                    translationY = bounds.top - overlayOrigin.y + bounds.height * (1f - feedbackScale) / 2f
                    scaleX = bounds.width / size.width.coerceAtLeast(1f) * feedbackScale
                    scaleY = bounds.height / size.height.coerceAtLeast(1f) * feedbackScale
                    alpha = opacity.value
                }.clip(CircleShape).background(visual.background),
            contentAlignment = Alignment.Center,
        ) {
            val painter = visual.painter
            if (painter != null) {
                Image(painter, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else if (visual.initial != null) {
                Text(visual.initial, color = visual.foreground, fontWeight = FontWeight.Bold,
                    fontSize = fallbackSize, maxLines = 1)
            } else {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = visual.foreground,
                    modifier = Modifier.fillMaxSize(.60f))
            }
        }
    }
}

internal fun profileAvatarWaitingBounds(source: Rect, center: Offset, size: Float, progress: Float): Rect {
    val half = size / 2f
    val target = Rect(center - Offset(half, half), center + Offset(half, half))
    return lerp(source, target, progress.coerceIn(0f, 1f))
}
