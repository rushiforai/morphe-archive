/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/appearance/SpotifyAppearancePatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Visual Comfort, Canvas Loop Killer, 120Hz Lock & Haptic Mute

package app.zaxor.patches.spotify.appearance

import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlags
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

internal val CANVAS_FLAG_KEYS = listOf(
    "canvas_enabled",
    "explicit_canvas_enabled",
    "canvas_on_tablets_enabled",
    "canvas_on_tablets_landscape_enabled",
    "canvas_on_tablets_portrait_enabled",
)

internal val HEART_HAPTIC_FLAG_KEYS = listOf(
    "enable_haptic_feedback_on_heart",
)

@Suppress("unused")
val disableCanvasLoopsPatch = patch(
    name = "Disable Canvas video loops",
    description = "Disables Spotify's Canvas background video loops to keep static album art, save battery and cut mobile data usage (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.DISABLE_CANVAS_LOOPS)
        hookRemoteConfigBooleanFlags(
            flagKeys = CANVAS_FLAG_KEYS,
            predicateMethod = "isDisableCanvasEnabled",
            forceTrue = false,
            requireAtLeast = 2,
            labelPrefix = "zx_canvas",
        )
    }
}

@Suppress("unused")
val oledNightVeilPatch = patch(
    name = "OLED bedtime comfort veil & extra-dim filter",
    description = "Applies a hardware-accelerated warm blue-light tint and extra-dim night overlay on Spotify windows for comfortable bedtime listening.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.OLED_NIGHT_VEIL)
    }
}

@Suppress("unused")
val highRefresh120HzPatch = patch(
    name = "120Hz smooth scroll refresh lock",
    description = "Requests the highest available display refresh mode (90Hz/120Hz+) on Spotify windows for fluid library scrolling.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIGH_REFRESH_120HZ)
    }
}

@Suppress("unused")
val muteUiHapticsPatch = patch(
    name = "Mute heart & UI touch haptics",
    description = "Turns off Spotify's heart-button haptic vibration flag for quieter tactile operation (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.MUTE_UI_HAPTICS)
        hookRemoteConfigBooleanFlags(
            flagKeys = HEART_HAPTIC_FLAG_KEYS,
            predicateMethod = "isMuteHapticsEnabled",
            forceTrue = false,
            requireAtLeast = 1,
            labelPrefix = "zx_haptic",
        )
    }
}
