package com.nuvio.app.features.streams

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.nuvio.app.core.ui.NuvioTheme
import java.io.File
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.math.abs

class StreamsRtlTest {
    @Test
    fun popupOpensOnReadingSideWithinMargins() {
        assertEquals(300, positionContextMenuAxis(500, 200, 800, 10, preferBefore = true))
        assertEquals(50, positionContextMenuAxis(50, 200, 800, 10, preferBefore = true))
        assertEquals(500, positionContextMenuAxis(500, 200, 800, 10))
    }

    @Composable
    private fun sample(direction: LayoutDirection) {
        val rtl = direction == LayoutDirection.Rtl
        val items = listOf("Torrentio", "MediaFusion", "Comet").mapIndexed { i, provider ->
            StreamItem(
                name = provider + if (i == 0) " 1080p" else " 4K HDR",
                description = if (i == 0)
                    "[PixelDrain] Vikings.S02E03.1080p.BluRay.REMUX.AVC.DTS-HD.MA.5.1.H.264.mkv\nEnglish + Hindi • WEB-DL"
                else "Vikings.S02E03.2160p.WEB-DL.HDR.Dolby.Vision.H265.mkv",
                badges = listOf("1080p", "REMUX", "DTS-HD", "H.264", "EN", "HI").map {
                    StreamBadge(it, tagStyle = "label", textColor = "#F4C36A")
                },
                url = "https://example.invalid/" + i,
                addonName = provider, addonId = provider,
                behaviorHints = StreamBehaviorHints(videoSize = if (i == 0) 7623566950L else 3006477107L)
            )
        }
        NuvioTheme(darkTheme = true) {
            CompositionLocalProvider(
                LocalLayoutDirection provides direction,
                LocalStreamHighlight provides { item ->
                    if (item == items.first()) StreamHighlight(if (rtl) "آخر تشغيل" else "Last played") else null
                }
            ) {
                assertEquals(if (rtl) "\u20662.8 GB\u2069" else "2.8 GB", isolateStreamValue("2.8 GB"))
                TabletStreamsLayout(
                    description = if (rtl) "يواجه الملك خطرًا جديدًا ويسابق الزمن للسيطرة على الغرب، لكن لدى رفيقه خطة مختلفة لمستقبل كاتيغات." else "The team returns to the city.",
                    isEpisode = true, title = "Vikings", logo = null, poster = null,
                    background = null, episodeThumbnail = null, seasonNumber = 2, episodeNumber = 3,
                    episodeTitle = if (rtl) "خيانة" else "The Return",
                    uiState = StreamsUiState(groups = items.map { AddonStreamGroup(it.addonName, it.addonId, listOf(it)) }),
                    debridEnabled = false, appendInstantServiceToDefaultName = false,
                    resumePositionMs = 75000L, resumeProgressFraction = null,
                    resumeControls = { StreamActionsHeader(it, 75000L, null, false, {}, StreamFilterSettings(), items) },
                    onStreamSelected = { _, _, _ -> }, onStreamLongPress = {},
                    onStreamSecondaryClick = { _, _ -> }, onRefresh = {}
                )
            }
        }
    }

    private fun SemanticsNode.findText(text: String): SemanticsNode? {
        if (config.getOrNull(SemanticsProperties.Text)?.any { it.text.contains(text) } == true) return this
        return children.firstNotNullOfOrNull { it.findText(text) }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun renderStreamsInBothDirections() {
        val output = System.getenv("NUVIO_RTL_CAPTURE")?.let { File(it).apply { mkdirs() } }
        val original = Locale.getDefault()
        try {
            for (lang in listOf("ar", "en")) {
                Locale.setDefault(Locale.forLanguageTag(lang))
                val direction = if (lang == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
                val sizes = listOf(1280 to 720, 1366 to 768, 1920 to 1080, 2560 to 1440, 1024 to 680, 1440 to 900)
                for ((w, h) in sizes.take(if (output == null) 1 else sizes.size)) {
                    for (scale in if (output == null) listOf(1f) else listOf(1f, 1.25f, 1.5f)) {
                        val scene = ImageComposeScene(w, h, Density(scale), direction) { sample(direction) }
                        try {
                            repeat(4) { scene.render(it * 200_000_000L).close() }
                            scene.render(900_000_000L).use { img ->
                                assertEquals(w, img.width)
                                val root = scene.semanticsOwners.first().unmergedRootSemanticsNode
                                val title = checkNotNull(root.findText("Vikings")).boundsInRoot
                                val provider = checkNotNull(root.findText("Torrentio")).boundsInRoot
                                assertTrue(provider.center.x > title.center.x, "Expected results at right for $lang, $w at $scale")
                                if (lang == "ar") {
                                    val expected = (w - (w * .36f).coerceAtLeast(minOf(440f * scale, w * .56f))) / 2f
                                    val episode = checkNotNull(root.findText("خيانة")).boundsInRoot
                                    val synopsis = checkNotNull(root.findText("يواجه الملك")).boundsInRoot
                                    for (bounds in listOf(title, episode, synopsis)) {
                                        assertTrue(abs(bounds.center.x - expected) <= 2f, "Off center at $w: $bounds")
                                    }
                                    assertTrue(title.bottom <= episode.top && episode.bottom <= synopsis.top)
                                    assertTrue(abs((title.top + synopsis.bottom - h) / 2f) <= 2f)
                                    val name = checkNotNull(root.findText("Torrentio 1080p")).boundsInRoot
                                    val file = checkNotNull(root.findText("[PixelDrain]")).boundsInRoot
                                    val status = checkNotNull(root.findText("آخر تشغيل")).boundsInRoot
                                    assertTrue(abs(name.left - file.left) <= 1f && name.left < status.left)
                                }
                                output?.resolve("streams-$lang-$w-$scale.png")?.writeBytes(checkNotNull(img.encodeToData()).bytes)
                            }
                        } finally {
                            scene.close()
                        }
                    }
                }
            }
        } finally {
            Locale.setDefault(original)
        }
    }
}
