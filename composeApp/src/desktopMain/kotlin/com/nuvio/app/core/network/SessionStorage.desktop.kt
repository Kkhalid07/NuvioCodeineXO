package com.nuvio.app.core.network

import com.nuvio.app.core.build.AppVersionConfig
import com.russhwolf.settings.PreferencesSettings
import io.github.jan.supabase.auth.AuthConfig
import io.github.jan.supabase.auth.SettingsCodeVerifierCache
import io.github.jan.supabase.auth.SettingsSessionManager
import java.security.MessageDigest
import java.util.prefs.Preferences

internal actual fun AuthConfig.configureSessionStorage(backendUrl: String) {
    if (!AppVersionConfig.ISOLATED_WINDOWS) return

    // The SDK's JVM default uses the shared preferences root, including legacy session migration.
    val serverId = MessageDigest.getInstance("SHA-256")
        .digest(backendUrl.trimEnd('/').toByteArray()).toHexString()
    val settings = PreferencesSettings(
        Preferences.userRoot().node("NuvioCodeineXO-Arabic/auth/$serverId")
    )
    sessionManager = SettingsSessionManager(settings)
    codeVerifierCache = SettingsCodeVerifierCache(settings)
}
