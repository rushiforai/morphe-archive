/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/theme/OledThemePatch.kt
// Kotlin / Morphe Patcher / Resource patch: Spotify's #121212 dark base surfaces -> true black.
// Own RE of 9.2.8.2987 (aapt2 dump resources): the colour resources below all resolve to #ff121212.
// Static resource rewrite (irreversible without re-patching) => default = false per repo rule.

package app.zaxor.patches.spotify.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import org.w3c.dom.Element

internal const val OLED_BLACK = "#ff000000"
internal const val SPOTIFY_DARK = "#ff121212"

/**
 * Spotify dark surface & elevated-card grey values in stock resources.arsc (Settings, Active
 * Search, Library, Create sheet, Side Drawer, Bottom Navigation Bar, Mini-Player & Now Playing).
 */
internal val OLED_DARK_VALUES = setOf(
    "#ff121212",
    "#ff181818",
    "#ff191414",
    "#ff1f1f1f",
    "#ff212121",
    "#ff242424",
    "#ff282828",
    "#ff292929",
    "#ff2a2a2a",
    "#e6121212",
    "#d9121212",
    "#cc121212",
    "#b3121212",
    "#99121212",
)

/** Dark page/surface/elevated/drawer/sheet colour resources to rewrite to true OLED black. */
internal val OLED_COLOR_NAMES = setOf(
    "dark_base_background_base",
    "dark_base_background_elevated_base",
    "dark_base_background_elevated_highlight",
    "dark_base_background_elevated_press",
    "dark_base_background_highlight",
    "dark_base_background_press",
    "dark_base_background_tinted_base",
    "dark_bright_accent_background_base",
    "design_dark_default_color_background",
    "design_dark_default_color_surface",
    "encore_background_base",
    "encore_background_elevated_base",
    "gray_7",
    "gray_10",
    "gray_12",
    "gray_15",
    "gray_20",
    "gray_background",
    "spotify_black",
    "spotify_black_7",
    "spotify_black_10",
    "spotify_black_15",
    "sthlm_blk",
    "bg_gradient_bottom",
    "bg_gradient_center",
    "bg_gradient_top",
    "fallback_extracted_color",
    "user_message_bg_normal",
    "now_playing_background",
    "mini_player_background",
    "bottom_navigation_background",
    "navigation_bar_background",
    "drawer_background",
    "settings_background",
    "bottom_sheet_background",
    "card_background",
    "surface_background",
)

/** Returns the new value for [name]/[current], or null when it must stay untouched. */
internal fun oledReplacement(name: String, current: String): String? {
    val norm = current.trim().lowercase()
    return if (name in OLED_COLOR_NAMES && norm in OLED_DARK_VALUES) OLED_BLACK else null
}

@Suppress("unused")
val oledThemePatch = patch(
    name = "True Black OLED Audio Surface",
    description = "Replaces Spotify's dark grey base, elevated, drawer, settings, and sheet surfaces (#121212–#2a2a2a) with true OLED black (#000000).",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_SPOTIFY)

    execute {
        var changed = 0
        for (resPath in listOf("res/values/colors.xml", "res/values-night/colors.xml")) {
            runCatching {
                document(resPath).use { doc ->
                    val nodes = doc.getElementsByTagName("color")
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as Element
                        val next = oledReplacement(el.getAttribute("name"), el.textContent) ?: continue
                        el.textContent = next
                        changed++
                    }
                }
            }
        }
        if (changed == 0) throw PatchException("No Spotify dark colour resources found to rewrite")
    }
}