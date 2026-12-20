package com.nuvio.app.features.settings

import androidx.compose.runtime.*
import com.nuvio.app.features.onboarding.OnboardingScreen
import com.nuvio.app.features.randompicker.*
import nuvio.composeapp.generated.resources.picker_title
import nuvio.composeapp.generated.resources.wizard_recommended_setup
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.nuvio.app.core.build.AppFeaturePolicy
import com.nuvio.app.core.build.AppVersionConfig
import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.ui.NuvioTheme
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.settings_page_shortcuts
import org.jetbrains.compose.resources.stringResource
import java.io.File
import java.util.Locale
import javax.imageio.ImageIO
import kotlin.test.*
import org.junit.Rule

@OptIn(ExperimentalTestApi::class)
class IsolatedSettingsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun isolatedStorage() {
        if (!AppVersionConfig.ISOLATED_WINDOWS) return
        assertEquals("NuvioCodeineXO-Arabic", DesktopStorage.rootDir.fileName.toString())
        assertEquals("NuvioCodeineXO-Arabic", DesktopStorage.cacheDir.parent.fileName.toString())
        assertFalse(AppFeaturePolicy.inAppUpdaterEnabled)
    }

    private val originalLocale = Locale.getDefault()
    @BeforeTest fun selectArabic() {
        Locale.setDefault(Locale.forLanguageTag("ar-u-nu-latn"))
    }
    @AfterTest fun restoreLocale() { Locale.setDefault(originalLocale) }

    @Test fun sharedArabicResources() {
        compose.setContent {
            val labels = listOf(
                stringResource(Res.string.settings_page_shortcuts),
                stringResource(Res.string.wizard_recommended_setup),
                stringResource(Res.string.picker_title),
            )
            SideEffect {
                assertEquals(listOf("اختصارات لوحة المفاتيح", "الإعداد الموصى به", "اختيار عشوائي"), labels)
            }
        }
        compose.waitForIdle()
    }

    private fun capture(name: String) {
        val dir = System.getenv("NUVIO_FULL_CAPTURE")?.let(::File) ?: return
        dir.mkdirs()
        val root = compose.onAllNodes(isRoot(), useUnmergedTree = true).onLast()
        ImageIO.write(root.captureToImage().toAwtImage(), "png", File(dir, "$name.png"))
    }

    @Test fun recommendedSetup() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                NuvioTheme(darkTheme = true) { OnboardingScreen(isReviewMode = true, onBack = {}) }
            }
        }
        compose.mainClock.advanceTimeBy(1200)
        compose.onNodeWithText("الإعداد الموصى به").assertExists()
        capture("Onboarding")
        compose.onNodeWithText("تخصيص").performClick()
        compose.mainClock.advanceTimeBy(700)
        compose.onNodeWithText("استعادة الإعدادات الافتراضية").assertExists()
        capture("Customize")
    }

    @Test fun shuffleArabic() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                NuvioTheme(darkTheme = true) {
                    RandomPickerContent(PickerState(phase = PickerPhase.Idle), {}, {}, {}, {}, {}, {})
                }
            }
        }
        compose.mainClock.advanceTimeBy(900)
        compose.onNodeWithText("أنواع المحتوى").assertExists()
        capture("Shuffle")
    }

    @Test fun arabicSearchAndNavigation() {
        if (!AppVersionConfig.ISOLATED_WINDOWS) return
        compose.mainClock.autoAdvance = false
        compose.setContent { NuvioTheme(darkTheme = true) { SettingsScreen() } }
        compose.mainClock.advanceTimeBy(700)
        compose.onNodeWithText("اختصارات لوحة المفاتيح").performClick()
        compose.mainClock.advanceTimeBy(700)
        compose.onNodeWithText("رفع الصوت").assertExists()
        compose.onNodeWithText("الوسائط").performClick()
        compose.mainClock.advanceTimeBy(700)
        compose.onNode(hasSetTextAction()).performTextInput("الصوت")
        compose.mainClock.advanceTimeBy(700)
        compose.onNodeWithText("النتائج").assertExists()
        System.getenv("NUVIO_SETTINGS_CAPTURE")?.let { path ->
            val dir = File(path).apply { mkdirs() }
            val root = compose.onRoot(useUnmergedTree = true)
            ImageIO.write(root.captureToImage().toAwtImage(), "png", File(dir, "Search.png"))
            File(dir, "Search.txt").writeText(root.printToString())
        }
    }

    @Test fun settingsPages() {
        if (!AppVersionConfig.ISOLATED_WINDOWS) return
        val directory = System.getenv("NUVIO_SETTINGS_CAPTURE")?.let(::File) ?: return
        directory.mkdirs()
        val locale = Locale.getDefault()
        var page by mutableStateOf(SettingsPage.Root)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            NuvioTheme(darkTheme = true) {
                key(page) { SettingsScreen(initialPageName = page.name) }
            }
        }
        for (item in SettingsPage.entries) {
            if (item.name.startsWith("Usenet") || item in setOf(SettingsPage.SupportersContributors, SettingsPage.Notifications)) continue
            compose.runOnUiThread { page = item }
            compose.mainClock.advanceTimeBy(650)
            compose.waitForIdle()
            val root = compose.onRoot(useUnmergedTree = true)
            ImageIO.write(root.captureToImage().toAwtImage(), "png", File(directory, item.name + ".png"))
            File(directory, item.name + ".txt").writeText(root.printToString())
            assertEquals(locale, Locale.getDefault())
        }
    }
}
