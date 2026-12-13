/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/lyrics/SpotifyLyricsAndVaultPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Lyrics Keep-Awake, Driving HUD, Offline Track Notes Vault & Listening Stats

package app.zaxor.patches.spotify.lyrics

import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_LYRICS_VAULT
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlags
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

internal val ENHANCED_LYRICS_FLAG_KEYS = listOf(
    "enable_lyrics_multilanguage",
    "lyrics_on_car_player_enabled",
    "lyrics_entry_point_enabled",
    "enable_lyrics_fullscreen_from_anywhere",
    "enable_lyrics_sticker_creation",
    "enable_translated_lyrics_request_sharing",
)

@Suppress("unused")
val keepAwakeEnhancedLyricsPatch = patch(
    name = "Keep screen awake on Lyrics & enhanced lyrics flags",
    description = "Keeps the screen awake while toggled on in Aurora Hub and enables multi-language and car-player lyrics entry flags.",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.KEEP_AWAKE_ENHANCED_LYRICS)
        hookRemoteConfigBooleanFlags(
            flagKeys = ENHANCED_LYRICS_FLAG_KEYS,
            predicateMethod = "isEnhancedLyricsFlagsEnabled",
            forceTrue = true,
            requireAtLeast = 2,
            labelPrefix = "zx_lyrics",
        )
    }
}

@Suppress("unused")
val drivingDeskHudPatch = patch(
    name = "Driving & Desk high-contrast HUD with landscape lock",
    description = "Provides a floating big-button high-contrast media HUD with optional landscape orientation lock for car and desk mounts.",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.DRIVING_DESK_HUD)
    }
}

@Suppress("unused")
val personalTrackNotesVaultPatch = patch(
    name = "Personal track notes & podcast timestamp vault",
    description = "Adds a 100% offline on-device vault inside Aurora Hub for track notes, guitar chords and podcast timestamps with JSON clipboard export.",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.PERSONAL_TRACK_NOTES_VAULT)
    }
}

@Suppress("unused")
val listeningStatsCurfewPatch = patch(
    name = "On-device listening time stats & bedtime curfew",
    description = "Tracks daily and total listening time purely on-device (zero telemetry) and reminds you when listening past your bedtime curfew hour.",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LISTENING_STATS_CURFEW)
    }
}
