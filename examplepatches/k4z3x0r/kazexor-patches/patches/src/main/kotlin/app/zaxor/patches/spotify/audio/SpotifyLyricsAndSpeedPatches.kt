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

import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_AUDIO
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_LYRICS_VAULT
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val spotifyLyricsLrcAndSpeedStudioPatch = patch(
    name = "Lyrics .LRC Exporter & Custom Speed Studio",
    description = "Combines 1-tap full lyrics copy & timed .lrc file export with live 0.5x–3.0x Music & Podcast Speed Studio inside Aurora Hub. [Off by default]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_LYRICS_VAULT)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LYRICS_LRC_EXPORTER)
        markSpotifyFeatureApplied(SpotifyFeatureId.CUSTOM_SPEED_STUDIO)
    }
}

@Suppress("unused")
val spotifyPodcastSponsorPatch = patch(
    name = "Podcast Sponsor Chapters",
    description = "Opt in to skip sponsored sections of matching Spotify podcast episodes via SponsorBlock. Off by default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_AUDIO)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markSpotifyFeatureApplied(SpotifyFeatureId.PODCAST_SPONSORS) }
}
