package com.nuvio.app.features.settings

import androidx.compose.runtime.Composable
import com.nuvio.app.features.player.*
import com.nuvio.app.features.debrid.DebridStreamLanguage
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AnimeUpscalerOption.settingsLabel(): String = when (this) {
    AnimeUpscalerOption.OFF -> stringResource(Res.string.settings_local_animeupscaleroption_off)
    AnimeUpscalerOption.AUTO -> stringResource(Res.string.settings_local_animeupscaleroption_auto)
    AnimeUpscalerOption.ALWAYS_ON -> stringResource(Res.string.settings_local_animeupscaleroption_always_on)
}

@Composable
internal fun SvpMotionOption.settingsLabel(): String = when (this) {
    SvpMotionOption.OFF -> stringResource(Res.string.settings_local_svpmotionoption_off)
    SvpMotionOption.AUTO -> stringResource(Res.string.settings_local_svpmotionoption_auto)
    SvpMotionOption.GLOBAL -> stringResource(Res.string.settings_local_svpmotionoption_global)
}

@Composable
internal fun SvpMotionOption.settingsDescription(): String = when (this) {
    SvpMotionOption.OFF -> stringResource(Res.string.settings_local_svpmotionoption_off_desc)
    SvpMotionOption.AUTO -> stringResource(Res.string.settings_local_svpmotionoption_auto_desc)
    SvpMotionOption.GLOBAL -> stringResource(Res.string.settings_local_svpmotionoption_global_desc)
}

@Composable
internal fun AnimeUpscalerMode.settingsLabel(): String = when (this) {
    AnimeUpscalerMode.FAST -> stringResource(Res.string.settings_local_animeupscalermode_fast)
    AnimeUpscalerMode.LINE_RECOVERY -> stringResource(Res.string.settings_local_animeupscalermode_line_recovery)
    AnimeUpscalerMode.SHARP_DETAIL -> stringResource(Res.string.settings_local_animeupscalermode_sharp_detail)
}

@Composable
internal fun AnimeUpscalerMode.settingsDescription(): String = when (this) {
    AnimeUpscalerMode.FAST -> stringResource(Res.string.settings_local_animeupscalermode_fast_desc)
    AnimeUpscalerMode.LINE_RECOVERY -> stringResource(Res.string.settings_local_animeupscalermode_line_recovery_desc)
    AnimeUpscalerMode.SHARP_DETAIL -> stringResource(Res.string.settings_local_animeupscalermode_sharp_detail_desc)
}

@Composable
internal fun SubtitleOutlineEffect.settingsLabel(): String = when (this) {
    SubtitleOutlineEffect.OUTLINE -> stringResource(Res.string.settings_local_subtitleoutlineeffect_outline)
    SubtitleOutlineEffect.SOFT_GLOW -> stringResource(Res.string.settings_local_subtitleoutlineeffect_soft_glow)
    SubtitleOutlineEffect.OUTLINE_AND_SHADOW -> stringResource(Res.string.settings_local_subtitleoutlineeffect_outline_and_shadow)
    SubtitleOutlineEffect.BACKGROUND_BOX -> stringResource(Res.string.settings_local_subtitleoutlineeffect_background_box)
    SubtitleOutlineEffect.NONE -> stringResource(Res.string.settings_local_subtitleoutlineeffect_none)
}

@Composable
internal fun DebridStreamLanguage.settingsLabel(): String = when (this) {
    DebridStreamLanguage.EN -> stringResource(Res.string.settings_local_debrid_en)
    DebridStreamLanguage.HI -> stringResource(Res.string.settings_local_debrid_hi)
    DebridStreamLanguage.IT -> stringResource(Res.string.settings_local_debrid_it)
    DebridStreamLanguage.ES -> stringResource(Res.string.settings_local_debrid_es)
    DebridStreamLanguage.FR -> stringResource(Res.string.settings_local_debrid_fr)
    DebridStreamLanguage.DE -> stringResource(Res.string.settings_local_debrid_de)
    DebridStreamLanguage.PT -> stringResource(Res.string.settings_local_debrid_pt)
    DebridStreamLanguage.PL -> stringResource(Res.string.settings_local_debrid_pl)
    DebridStreamLanguage.CS -> stringResource(Res.string.settings_local_debrid_cs)
    DebridStreamLanguage.LA -> stringResource(Res.string.settings_local_debrid_la)
    DebridStreamLanguage.JA -> stringResource(Res.string.settings_local_debrid_ja)
    DebridStreamLanguage.KO -> stringResource(Res.string.settings_local_debrid_ko)
    DebridStreamLanguage.ZH -> stringResource(Res.string.settings_local_debrid_zh)
    DebridStreamLanguage.MULTI -> stringResource(Res.string.settings_local_debrid_multi)
    DebridStreamLanguage.UNKNOWN -> stringResource(Res.string.settings_local_debrid_unknown)
}
