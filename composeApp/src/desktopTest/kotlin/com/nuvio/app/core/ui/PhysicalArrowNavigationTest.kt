package com.nuvio.app.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nuvio.app.features.streams.adjacentStreamProviderIndex
import com.nuvio.app.features.streams.streamProviderStep
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class PhysicalArrowNavigationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun orderedShelvesFollowPhysicalDirection() {
        assertEquals(-1, horizontalFocusStep(FocusDirection.Left, LayoutDirection.Ltr))
        assertEquals(1, horizontalFocusStep(FocusDirection.Right, LayoutDirection.Ltr))
        assertEquals(1, horizontalFocusStep(FocusDirection.Left, LayoutDirection.Rtl))
        assertEquals(-1, horizontalFocusStep(FocusDirection.Right, LayoutDirection.Rtl))
        assertEquals(1, horizontalFocusStep(FocusDirection.Right, LayoutDirection.Rtl, reverseLayout = true))
        assertNull(horizontalFocusStep(FocusDirection.Down, LayoutDirection.Rtl))
    }

    @Test fun sourceTabsAndResultsFollowVisualProviderOrder() {
        assertEquals(1, streamProviderStep(Key.DirectionRight, LayoutDirection.Ltr))
        assertEquals(-1, streamProviderStep(Key.DirectionLeft, LayoutDirection.Ltr))
        assertEquals(1, streamProviderStep(Key.DirectionLeft, LayoutDirection.Rtl))
        assertEquals(-1, streamProviderStep(Key.DirectionRight, LayoutDirection.Rtl))
        assertNull(streamProviderStep(Key.DirectionUp, LayoutDirection.Rtl))
        assertEquals(1, adjacentStreamProviderIndex(0, 3, 1))
        assertNull(adjacentStreamProviderIndex(0, 3, -1))
        assertNull(adjacentStreamProviderIndex(2, 3, 1))
        assertNull(adjacentStreamProviderIndex(-1, 3, 1))
    }

    @Test fun profileCardRowLtr() = verifyProfileRow(LayoutDirection.Ltr)
    @Test fun profileCardRowRtl() = verifyProfileRow(LayoutDirection.Rtl)

    private fun verifyProfileRow(layout: LayoutDirection) {
        val firstFocus = FocusRequester()
        val forward = if (layout == LayoutDirection.Rtl) Key.DirectionLeft else Key.DirectionRight
        val backward = if (layout == LayoutDirection.Rtl) Key.DirectionRight else Key.DirectionLeft
        compose.setContent {
            NuvioTheme {
                CompositionLocalProvider(LocalLayoutDirection provides layout) {
                    RemoteNavigationHost(enabled = true) {
                        Row {
                            for (index in 0..2) {
                                val initial = if (index == 0) Modifier.focusRequester(firstFocus) else Modifier
                                Box(initial.size(80.dp).testTag("profile-$index").remoteNavigationTarget().clickable {})
                            }
                        }
                    }
                }
            }
        }
        compose.runOnIdle { firstFocus.requestFocus() }
        fun node(index: Int) = compose.onNodeWithTag("profile-$index")
        node(0).performKeyInput { pressKey(backward) }
        node(0).assertIsFocused()
        node(0).performKeyInput { pressKey(forward) }
        node(1).assertIsFocused()
        node(1).performKeyInput { pressKey(forward) }
        node(2).assertIsFocused()
        node(2).performKeyInput { pressKey(forward) }
        node(2).assertIsFocused()
        node(2).performKeyInput { pressKey(backward) }
        node(1).assertIsFocused()
    }
}
