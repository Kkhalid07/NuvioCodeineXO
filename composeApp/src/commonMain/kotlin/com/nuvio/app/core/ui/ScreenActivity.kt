package com.nuvio.app.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import com.nuvio.app.isWindows
import kotlinx.coroutines.CoroutineScope

internal val LocalScreenActive = compositionLocalOf { true }

@Composable
internal fun ScreenActivityEffect(
    vararg keys: Any?,
    block: suspend CoroutineScope.(Boolean) -> Unit,
) {
    val active = LocalScreenActive.current
    LaunchedEffect(active, *keys) { block(active) }
}

/** Gives each group time to draw before adding the next group of visible content on Windows. */
@Composable
internal fun rememberInitialContentStage(lastStage: Int, key: Any? = Unit): Int {
    val stage = remember(lastStage, key) { mutableIntStateOf(if (isWindows) 0 else lastStage) }
    LaunchedEffect(stage) {
        if (!isWindows) return@LaunchedEffect
        for (next in 1..lastStage) {
            // Frame callbacks run before drawing, so leave a frame to present each group.
            repeat(2) { withFrameNanos { } }
            stage.intValue = next
        }
    }
    return stage.intValue
}
