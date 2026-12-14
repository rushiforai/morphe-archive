/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/ads/SpotifyFeedAndUpsellPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Home/Browse proto section filters & remote-config upsell suppressors

package app.zaxor.patches.spotify.ads

import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_ADS
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureBrowseSectionsFiltered
import app.zaxor.patches.spotify.shared.ensureHomeSectionsFiltered
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlags
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

internal val PLAYER_UPSELL_FLAG_KEYS = listOf(
    "is_promo_indicator_enabled",
    "is_npb_promo_indicator_enabled",
    "enable_membership_upsell_in_about_card",
    "enable_paid_podcast_banner_npv_card",
    "gbb_upsells_enabled",
    "should_show_pigeon_upsell",
    "preview_ended_upsell_enabled",
    "enable_jam_upsell_in_context_menu_item",
    "enable_jam_survey",
    "enable_video_promo_recsplanation_header_in_main_feed",
    "enable_podcast_creator_sponsorship_npv",
)

internal val VIDEO_AD_CACHE_FLAG_KEYS = listOf(
    "video_ads_caching_enabled",
)

internal val PLAYLIST_AD_AND_TRACKER_FLAG_KEYS = listOf(
    "display_ad_element_v2_enabled",
    "embedded_ad_html_element_enabled",
    "display_ad_viewability_tracker_enabled",
    "ads_android_turn_on_comscore",
    "enable_ads_connect_state_observer",
    "enable_contiguous_viewability_observer_for_in_stream_ads",
    "enable_continuous_viewability_observer_for_in_stream_ads",
    "enable_sponsored_playlist_horizontal_video",
    "enable_campaign_promo_card_v2",
    "enable_campaign_promo_card_v3",
    "enable_premium_banner",
    "enable_premium_upsell_dialog",
    "membership_upsell_enabled",
    "enable_track_preview_upsell",
    "mftplus_show_upsell_skip_next_limit",
    "is_skip_limit_upsell_enabled_for_multi_song_tracks",
    "gated_content_custom_upsell_enabled",
    "kodiak_medium_promo_card_enabled",
    "kodiak_medium_promo_carousel_enabled",
)

internal val AD_DISMISS_AND_STOP_FLAG_KEYS = listOf(
    "stop_ad_player_on_transition_enabled",
    "ad_auto_dismiss",
)

@Suppress("unused")
val hideHomeBrandAdsAndWatchFeedPatch = patch(
    name = "Hide Home/Browse Brand Ads, Promos & Watch Feed",
    description = "Filters BrandAds, PromotionV1/V3, Banners, CTAs, WatchFeed, Stories & video carousels out of Home and Browse via zero-reflection ProtobufList filter.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_HOME_BRAND_ADS_PROMOS)
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_WATCH_FEED_STORIES)
        ensureHomeSectionsFiltered()
        ensureBrowseSectionsFiltered()
    }
}

@Suppress("unused")
val suppressPlayerUpsellsAndVideoAdCachePatch = patch(
    name = "Suppress Player Upsells & Block Video Ad Pre-Cache",
    description = "Turns off Now Playing promo badges, membership/paid-podcast banners, contextual upsells, and background video ad pre-caching — each toggleable inside Aurora Hub.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SUPPRESS_PLAYER_UPSELLS)
        markSpotifyFeatureApplied(SpotifyFeatureId.BLOCK_VIDEO_AD_CACHING)
        hookRemoteConfigBooleanFlags(
            flagKeys = PLAYER_UPSELL_FLAG_KEYS,
            predicateMethod = "isSuppressPlayerUpsellsEnabled",
            forceTrue = false,
            requireAtLeast = 5,
            labelPrefix = "zx_upsell",
        )
        hookRemoteConfigBooleanFlags(
            flagKeys = VIDEO_AD_CACHE_FLAG_KEYS,
            predicateMethod = "isBlockVideoAdCachingEnabled",
            forceTrue = false,
            requireAtLeast = 1,
            labelPrefix = "zx_vadcache",
        )
    }
}

@Suppress("unused")
val blockPlaylistAdsAndTrackersPatch = patch(
    name = "Block playlist display ads & ad telemetry",
    description = "Disables 19 verified Spotify flags for playlist display/HTML/sponsored-video ads, Premium upsell dialogs, and ComScore ad telemetry (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.BLOCK_PLAYLIST_ADS_TRACKERS)
        hookRemoteConfigBooleanFlags(
            flagKeys = PLAYLIST_AD_AND_TRACKER_FLAG_KEYS,
            predicateMethod = "isBlockPlaylistAdsTrackersEnabled",
            forceTrue = false,
            requireAtLeast = 10,
            labelPrefix = "zx_plads",
        )
        hookRemoteConfigBooleanFlags(
            flagKeys = AD_DISMISS_AND_STOP_FLAG_KEYS,
            predicateMethod = "isBlockPlaylistAdsTrackersEnabled",
            forceTrue = true,
            requireAtLeast = 1,
            labelPrefix = "zx_adstop",
        )
    }
}

@Suppress("unused")
val smartAudioAdAutoMutePatch = patch(
    name = "Smart audio-ad automatic volume mute",
    description = "Automatically mutes media volume whenever a server-injected audio ad plays and restores volume immediately when real music resumes (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SMART_AUDIO_AD_AUTO_MUTE)
    }
}
