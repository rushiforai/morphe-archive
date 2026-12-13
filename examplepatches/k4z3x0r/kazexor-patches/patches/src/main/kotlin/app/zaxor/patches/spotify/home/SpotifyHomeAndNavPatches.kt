/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/home/SpotifyHomeAndNavPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Home, Library & Navigation declutter & ergonomics suite

package app.zaxor.patches.spotify.home

import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_HOME
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureHomeSectionsFiltered
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlags
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

internal val CONCERTS_MERCH_FLAG_KEYS = listOf(
    "concerts_enabled",
    "first_step_concerts_enabled",
    "live_events_filter_enabled",
    "prompted_playlist_merchandizing_enabled",
    "enable_artist_concerts_context_menu",
)

internal val CREATE_TAB_FLAG_KEYS = listOf(
    "create_menu_entry_point_enabled",
    "luc_create_menu_enabled",
)

internal val SMART_SHUFFLE_FLAG_KEYS = listOf(
    "smart_shuffle_as_default_for_liked_songs",
    "smart_shuffle_as_default_for_playlist",
    "smart_shuffle_user_created_playlists_enabled",
    "enable_contextual_shuffle_upsell",
    "is_shuffle_upsell_enabled_in_podcast_mode",
)

internal val AUDIOBOOKS_LOCKED_FLAG_KEYS = listOf(
    "show_locked_audiobook_strings_enabled",
)

@Suppress("unused")
val hideConcertsMerchPatch = patch(
    name = "Hide concerts, merch & live-event clutter",
    description = "Hides concert campaigns, live-event shelves and merch prompts on Home and artist context menus (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_HOME)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_CONCERTS_MERCH)
        ensureHomeSectionsFiltered()
        hookRemoteConfigBooleanFlags(
            flagKeys = CONCERTS_MERCH_FLAG_KEYS,
            predicateMethod = "isHideConcertsMerchEnabled",
            forceTrue = false,
            requireAtLeast = 3,
            labelPrefix = "zx_concert",
        )
    }
}

@Suppress("unused")
val hideCreateTabPatch = patch(
    name = "Hide Create (+) navigation entry",
    description = "Turns off Spotify's Create (+) navigation entry flags for a cleaner bottom navigation bar (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_HOME)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_CREATE_TAB)
        hookRemoteConfigBooleanFlags(
            flagKeys = CREATE_TAB_FLAG_KEYS,
            predicateMethod = "isHideCreateTabEnabled",
            forceTrue = false,
            requireAtLeast = 1,
            labelPrefix = "zx_create",
        )
    }
}

@Suppress("unused")
val disableSmartShufflePatch = patch(
    name = "Disable Smart Shuffle defaults & upsells",
    description = "Prevents Smart Shuffle from being forced as default on Liked Songs and playlists and suppresses shuffle upsells (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_HOME)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.DISABLE_SMART_SHUFFLE)
        hookRemoteConfigBooleanFlags(
            flagKeys = SMART_SHUFFLE_FLAG_KEYS,
            predicateMethod = "isDisableSmartShuffleEnabled",
            forceTrue = false,
            requireAtLeast = 3,
            labelPrefix = "zx_sshuf",
        )
    }
}

@Suppress("unused")
val hideAudiobooksPodcastHeroPatch = patch(
    name = "Hide audiobooks upsell & podcast hero shelves",
    description = "Hides locked audiobook prompt strings and oversized Podcast Hero carousels from the Home feed (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_HOME)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_AUDIOBOOKS_PODCAST_HERO)
        ensureHomeSectionsFiltered()
        hookRemoteConfigBooleanFlags(
            flagKeys = AUDIOBOOKS_LOCKED_FLAG_KEYS,
            predicateMethod = "isHideAudiobooksHeroEnabled",
            forceTrue = false,
            requireAtLeast = 1,
            labelPrefix = "zx_abhero",
        )
    }
}

@Suppress("unused")
val localQuickPinsDockPatch = patch(
    name = "Local Quick-Pins launcher dock",
    description = "Adds an on-device Quick-Pins dock inside Aurora Hub to save favorite Spotify playlists, albums or podcasts and launch them in 1 tap.",
    default = true,
) {
    category(CATEGORY_HOME)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LOCAL_QUICK_PINS_DOCK)
    }
}

@Suppress("unused")
val doubleBackExitGuardPatch = patch(
    name = "Double-Back exit guard",
    description = "Requires pressing Back twice within 2 seconds on the root Spotify screen to prevent accidental exits.",
    default = true,
) {
    category(CATEGORY_HOME)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.DOUBLE_BACK_EXIT)
    }
}
