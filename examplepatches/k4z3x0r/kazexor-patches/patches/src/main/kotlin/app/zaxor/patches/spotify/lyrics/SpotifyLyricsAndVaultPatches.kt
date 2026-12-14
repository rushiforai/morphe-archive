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
    name = "Keep Screen Awake on Lyrics & LRCLIB Fetcher",
    description = "Keeps screen awake on Lyrics, enables multi-language/car-player lyrics flags, and adds an open LRCLIB.net synced lyrics fetcher inside Aurora Hub.",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.KEEP_AWAKE_ENHANCED_LYRICS)
        markSpotifyFeatureApplied(SpotifyFeatureId.LRCLIB_SYNCED_LYRICS_FETCHER)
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
    name = "Driving HUD & Compact Now-Playing Ticker",
    description = "Provides a floating big-button high-contrast Driving/Desk HUD with landscape lock plus an optional compact Now-Playing status ticker.",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.DRIVING_DESK_HUD)
        markSpotifyFeatureApplied(SpotifyFeatureId.COMPACT_NOW_PLAYING_TICKER)
    }
}

@Suppress("unused")
val personalTrackNotesVaultPatch = patch(
    name = "Track Notes, Podcast Bookmarks & Anki Flashcards",
    description = "100% offline vault inside Aurora Hub for track notes, timestamped podcast/audiobook bookmarks, and Anki-ready language study flashcards (.CSV).",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.PERSONAL_TRACK_NOTES_VAULT)
        markSpotifyFeatureApplied(SpotifyFeatureId.PODCAST_EPISODE_BOOKMARKS)
        markSpotifyFeatureApplied(SpotifyFeatureId.ANKI_LYRIC_FLASHCARDS)
    }
}

@Suppress("unused")
val listeningStatsCurfewPatch = patch(
    name = "Listening Stats, Mini Wrapped & Session M3U Backup",
    description = "Tracks offline listening time, bedtime curfew, live Top-Artists Mini Wrapped, and 1-tap session .M3U queue backup (zero telemetry).",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LISTENING_STATS_CURFEW)
        markSpotifyFeatureApplied(SpotifyFeatureId.OFFLINE_MINI_WRAPPED)
        markSpotifyFeatureApplied(SpotifyFeatureId.SESSION_M3U_QUEUE_BACKUP)
    }
}
