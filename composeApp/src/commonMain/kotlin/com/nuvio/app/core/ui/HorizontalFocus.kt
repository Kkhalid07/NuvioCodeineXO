package com.nuvio.app.core.ui

import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.unit.LayoutDirection

internal fun LayoutDirection.startFocusDirection(): FocusDirection =
    if (this == LayoutDirection.Rtl) FocusDirection.Right else FocusDirection.Left

internal fun LayoutDirection.endFocusDirection(): FocusDirection =
    if (this == LayoutDirection.Rtl) FocusDirection.Left else FocusDirection.Right

/** Convert physical movement to an index delta only at ordered UI collections. */
internal fun horizontalFocusStep(direction: FocusDirection, layout: LayoutDirection, reverseLayout: Boolean = false): Int? =
    when (direction) {
        layout.startFocusDirection() -> if (reverseLayout) 1 else -1
        layout.endFocusDirection() -> if (reverseLayout) -1 else 1
        else -> null
    }
