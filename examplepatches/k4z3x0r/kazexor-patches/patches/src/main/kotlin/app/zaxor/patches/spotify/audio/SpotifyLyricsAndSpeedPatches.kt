/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/audio/SpotifyLyricsAndSpeedPatches.kt
// Kotlin / Morphe Patcher / Spotify Lyrics Copy & .LRC Exporter + Custom Music/Podcast Speed Studio

package app.zaxor.patches.spotify.audio

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_AUDIO
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_LYRICS_VAULT
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val spotifyLyricsLrcExporterPatch = bytecodePatch(
    name = "Spotify Lyrics Copy & Timed .LRC Exporter",
    description = "Adds 1-tap full lyrics copy and timed .lrc file export into Documents/SpotifyX0R directly inside Spotify X0R Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_LYRICS_VAULT)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markSpotifyFeatureApplied(SpotifyFeatureId.LYRICS_LRC_EXPORTER) }
}

@Suppress("unused")
val spotifyCustomSpeedStudioPatch = bytecodePatch(
    name = "Spotify Custom Music & Podcast Speed Studio",
    description = "Adds live playback speed presets (0.5x–3.0x) with vocal pitch-lock option directly inside Spotify X0R Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_AUDIO)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markSpotifyFeatureApplied(SpotifyFeatureId.CUSTOM_SPEED_STUDIO) }
}
