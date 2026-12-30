package app.template.patches.transfermarkt.theme

import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TRANSFERMARKT
import app.template.patches.transfermarkt.shared.addStyle
import app.template.patches.transfermarkt.shared.mainBundle
import app.template.patches.transfermarkt.shared.replaceIn

private const val PATCH = "AMOLED black"

// The dark theme's own palette: page, bars, cards, and the raised or separating colour. Every dark surface
// refers to one of these, and only body.dark (the dark theme) gets the new values.
internal const val AMOLED_STYLE = "body.dark{--tm-dark-mode:#000!important;--tm-dark-blue:#000!important;" +
    "--tm-dark-mode-midnight-blue:#101114!important;--tm-twilight-blue:#1c1f24!important}"

internal const val STATUS_BAR_CALL = """window.statusbar.setBackgroundColor("#141a2f")"""
internal const val STATUS_BAR_CALL_AMOLED =
    """window.statusbar.setBackgroundColor(document.body.classList.contains("dark")?"#000000":"#141a2f")"""
internal const val APPLY_DARK_MODE = """applyDarkMode(){this.document.body.classList.toggle("dark",this.darkmode),"""
internal const val APPLY_DARK_MODE_AMOLED = APPLY_DARK_MODE +
    """void 0!==window.statusbar&&"function"==typeof window.statusbar.setBackgroundColor&&""" +
    """window.statusbar.setBackgroundColor(this.darkmode?"#000000":"#141a2f"),"""

// 2026-12-23, 4.4.2: the status bar is navy in both themes and set once at the start. It follows the theme
// here: at the start, and again when the theme is read or switched.
@Suppress("unused")
val amoledBlackPatch = rawResourcePatch(
    name = PATCH,
    description = "Makes the dark theme pure black on OLED screens.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TRANSFERMARKT)

    execute {
        replaceIn(mainBundle(PATCH), PATCH, STATUS_BAR_CALL to STATUS_BAR_CALL_AMOLED, APPLY_DARK_MODE to APPLY_DARK_MODE_AMOLED)
        addStyle(AMOLED_STYLE, PATCH)
    }
}
