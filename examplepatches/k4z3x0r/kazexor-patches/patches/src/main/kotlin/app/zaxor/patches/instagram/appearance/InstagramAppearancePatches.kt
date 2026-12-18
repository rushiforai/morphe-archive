/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAppearancePatches.kt
// Kotlin / Morphe Patcher / 4 Clean-Room Instagram Appearance patches

package app.zaxor.patches.instagram.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramTrueBlackOledPatch = bytecodePatch(
    name = "Instagram True Black OLED Surface",
    description = "Forces pure #000000 OLED window, status bar, and navigation bar chrome across Instagram.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.TRUE_BLACK_OLED) }
}

@Suppress("unused")
val instagramOledBedtimeVeilPatch = bytecodePatch(
    name = "Instagram OLED Bedtime Comfort Veil",
    description = "Overlays a subtle warm extra-dim filter for comfortable late-night Instagram browsing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.OLED_BEDTIME_VEIL) }
}

@Suppress("unused")
val instagramRefresh120HzPatch = bytecodePatch(
    name = "Instagram 120Hz Smooth Scroll Refresh Lock",
    description = "Locks Instagram activities to the highest supported display refresh mode (90Hz/120Hz/144Hz).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.REFRESH_120HZ) }
}

@Suppress("unused")
val instagramCustomFontScalePatch = bytecodePatch(
    name = "Instagram Custom Font Scale & Typography Studio",
    description = "Enables application-wide custom font scale (75%–140%), font weight control, built-in typeface presets, and local .ttf/.otf font picker inside Aurora Hub. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_FONT_SCALE) }
}
