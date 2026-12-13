/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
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

/** Colours that are #ff121212 in the stock resources.arsc (dark page/surface/background). */
internal val OLED_COLOR_NAMES = setOf(
    "dark_base_background_base",
    "design_dark_default_color_background",
    "design_dark_default_color_surface",
    "gray_7",
    "gray_background",
    "spotify_black_7",
    "sthlm_blk",
    "bg_gradient_bottom",
    "fallback_extracted_color",
    "user_message_bg_normal",
)

/** Returns the new value for [name]/[current], or null when it must stay untouched. */
internal fun oledReplacement(name: String, current: String): String? =
    if (name in OLED_COLOR_NAMES && current.trim().equals(SPOTIFY_DARK, ignoreCase = true)) OLED_BLACK else null

@Suppress("unused")
val oledThemePatch = patch(
    name = "True Black OLED Audio Surface",
    description = "Replaces Spotify's #121212 dark backgrounds with true black.",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_SPOTIFY)

    execute {
        var changed = 0
        document("res/values/colors.xml").use { doc ->
            val nodes = doc.getElementsByTagName("color")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as Element
                val next = oledReplacement(el.getAttribute("name"), el.textContent) ?: continue
                el.textContent = next
                changed++
            }
        }
        if (changed == 0) throw PatchException("No Spotify dark colour resources found to rewrite")
    }
}