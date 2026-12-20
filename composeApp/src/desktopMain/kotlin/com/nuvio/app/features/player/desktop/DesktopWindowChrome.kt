package com.nuvio.app.features.player.desktop

import androidx.compose.ui.awt.ComposeWindow
import com.sun.jna.Function
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import java.awt.Window

private const val NuvioWindowBackgroundRgb = 0x0D0D0D
private const val NuvioWindowTextRgb = 0xF5F7F8

/**
 * Configures Apple's native full-window-content title bar before AWT creates the
 * NSWindow peer. The native traffic-light controls and standard window behavior
 * stay owned by macOS, while the Compose content can render under the title bar.
 */
internal fun configureMacosWindowBeforePeer(window: ComposeWindow) {
    if (DesktopHostOs.current != DesktopHostOs.MACOS) return

    check(!window.isDisplayable) {
        "macOS window chrome must be configured before the native peer is created"
    }
    window.rootPane.apply {
        putClientProperty("apple.awt.fullWindowContent", true)
        putClientProperty("apple.awt.transparentTitleBar", true)
        putClientProperty("apple.awt.windowTitleVisible", false)
    }
}

internal fun applyNativeDesktopWindowChrome(window: Window) {
    if (DesktopHostOs.current != DesktopHostOs.WINDOWS || !window.isDisplayable) return
    applyWindowsWindowChrome(window)
}

private fun applyWindowsWindowChrome(window: Window) {
    val handle = runCatching { AwtNativeViewResolver.resolveNativeViewPointer(window) }.getOrDefault(0L)
    if (handle == 0L) return
    val hwnd = Pointer(handle)
    // Use Windows directly so painting a caption does not initialize libmpv or WebView2.
    runCatching { WindowsWindowChrome.setColors(hwnd) }
    runCatching { WindowsWindowChrome.setBlackBackground(hwnd) }
}

private object WindowsWindowChrome {
    private const val ImmersiveDarkMode = 20
    private const val LegacyImmersiveDarkMode = 19
    private const val BorderColor = 34
    private const val CaptionColor = 35
    private const val TextColor = 36
    private const val BackgroundBrush = -10
    private const val StockBlackBrush = 4

    private val setAttribute by lazy { winFunction("dwmapi", "DwmSetWindowAttribute") }
    private val getStockObject by lazy { winFunction("gdi32", "GetStockObject") }
    private val setClassPointer by lazy { winFunction("user32", "SetClassLongPtrW") }

    fun setColors(hwnd: Pointer) {
        fun set(attribute: Int, value: Int): Int =
            setAttribute.invokeInt(arrayOf(hwnd, attribute, IntByReference(value), Int.SIZE_BYTES))

        if (set(ImmersiveDarkMode, 1) < 0) set(LegacyImmersiveDarkMode, 1)
        set(CaptionColor, colorRef(NuvioWindowBackgroundRgb))
        set(BorderColor, colorRef(NuvioWindowBackgroundRgb))
        set(TextColor, colorRef(NuvioWindowTextRgb))
    }

    fun setBlackBackground(hwnd: Pointer) {
        val brush = getStockObject.invokePointer(arrayOf(StockBlackBrush)) ?: return
        setClassPointer.invokePointer(arrayOf(hwnd, BackgroundBrush, brush))
    }

    private fun winFunction(library: String, name: String) =
        NativeLibrary.getInstance(library).getFunction(name, Function.ALT_CONVENTION)

    private fun colorRef(rgb: Int): Int =
        ((rgb and 0xFF) shl 16) or (rgb and 0xFF00) or ((rgb ushr 16) and 0xFF)
}
