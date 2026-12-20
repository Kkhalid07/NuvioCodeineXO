package com.nuvio.app.features.home

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nuvio.app.features.home.components.PersistentHomeHero
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertFalse

class HomeLogoOnlyTest {
    @get:Rule val compose = createComposeRule()

    @Test fun hidingDetailsKeepsTitleAndRestoresDescription() {
        val enabled = mutableStateOf(HomeCatalogSettingsUiState().homeLogoOnly)
        assertFalse(enabled.value)
        val item = MetaPreview(id = "example", type = "movie", name = "العنوان", description = "وصف تجريبي")
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PersistentHomeHero(
                        item = item, onDetailsClick = {}, logo = null,
                        showImdbRating = false, showMdbListRatings = false,
                        modifier = Modifier.size(800.dp, 440.dp), logoOnly = enabled.value,
                    )
                }
            }
        }
        compose.onNodeWithText("وصف تجريبي").assertExists()
        compose.runOnIdle { enabled.value = true }
        compose.onNodeWithText("العنوان").assertExists()
        compose.onNodeWithText("وصف تجريبي").assertDoesNotExist()
        compose.runOnIdle { enabled.value = false }
        compose.onNodeWithText("وصف تجريبي").assertExists()
    }
}
