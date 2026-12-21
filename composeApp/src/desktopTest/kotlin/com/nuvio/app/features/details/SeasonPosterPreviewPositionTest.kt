package com.nuvio.app.features.details

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nuvio.app.features.details.components.SeasonPosterPreviewOverlay
import com.nuvio.app.features.details.components.SeasonPosterPreviewController
import com.nuvio.app.features.details.components.SeasonPreviewAnchor
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule

class SeasonPosterPreviewPositionTest {
    @get:Rule val compose = createComposeRule()

    @Test fun previewStaysAboveSeasonInRtl() = verifyPlacement(LayoutDirection.Rtl)

    @Test fun previewStaysAboveSeasonInLtr() = verifyPlacement(LayoutDirection.Ltr)

    private fun verifyPlacement(direction: LayoutDirection) {
        val anchorBounds = AtomicReference<Rect>()
        val previewBounds = AtomicReference<Rect>()
        compose.setContent {
            val controller = remember { SeasonPosterPreviewController() }
            val row = rememberLazyListState()
            val token = remember { Any() }
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Box(Modifier.size(580.dp, 340.dp)) {
                    Box(
                        Modifier.align(AbsoluteAlignment.TopLeft).absoluteOffset(x = 425.dp, y = 280.dp)
                            .size(76.dp, 32.dp)
                            .onGloballyPositioned {
                                val bounds = it.boundsInRoot()
                                anchorBounds.set(bounds)
                                controller.update(token, SeasonPreviewAnchor("season", true, bounds, bounds, row))
                            },
                    )
                    SeasonPosterPreviewOverlay(
                        controller = controller,
                        suppressed = false,
                        previewContent = {
                            Box(Modifier.fillMaxSize().onGloballyPositioned {
                                previewBounds.set(it.boundsInRoot())
                            })
                        },
                    )
                }
            }
        }
        compose.waitUntil(5_000) { previewBounds.get() != null }
        compose.waitForIdle()
        val anchor = anchorBounds.get()
        val preview = previewBounds.get()
        assertEquals(anchor.center.x, preview.center.x, 2f)
        assertTrue(preview.bottom < anchor.top)
    }
}
