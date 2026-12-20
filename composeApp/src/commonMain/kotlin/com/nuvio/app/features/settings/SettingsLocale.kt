package com.nuvio.app.features.settings

import androidx.compose.runtime.Composable
import com.nuvio.app.core.build.AppVersionConfig

/** Preserve technical values in entry order while their labels stay RTL. */
@Composable
internal fun technicalTextStyle(
    style: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current,
) = if (AppVersionConfig.ISOLATED_WINDOWS)
    style.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr)
else style
