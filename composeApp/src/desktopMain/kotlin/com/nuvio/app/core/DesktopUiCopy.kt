package com.nuvio.app.core

import java.util.Locale

internal object DesktopUiCopy {
    private val dictionary by lazy {
        requireNotNull(javaClass.getResource("/ui-ar.js")).readText()
    }

    fun render(template: String): String {
        val page = if (Locale.getDefault().language == "ar") {
            template.replaceFirst("<html lang=\"en\">", "<html lang=\"ar\">")
        } else template
        return page.replace("/* __NUVIO_UI_COPY__ */", dictionary)
    }
}
