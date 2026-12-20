package com.nuvio.app.features.player

import java.util.Locale

internal actual object DeviceLanguagePreferences {
    actual fun preferredLanguageCodes(): List<String> =
        (if (com.nuvio.app.core.build.AppVersionConfig.ISOLATED_WINDOWS)
            com.nuvio.app.features.settings.ThemeSettingsStorage.deviceLocale
        else Locale.getDefault())
            .toLanguageTag()
            .takeIf { it.isNotBlank() }
            ?.let(::listOf)
            ?: emptyList()
}
