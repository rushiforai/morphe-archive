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

@Suppress("unused")
val hideHomeBrandAdsAndPromosPatch = patch(
    name = "Hide Home & Browse brand ads and promo shelves",
    description = "Filters ImageBrandAd, VideoBrandAd, BrandAds, PromotionV1/V3, Banner and CTA sections out of Home and Browse using a zero-reflection ProtobufList filter.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_HOME_BRAND_ADS_PROMOS)
        ensureHomeSectionsFiltered()
        ensureBrowseSectionsFiltered()
    }
}

@Suppress("unused")
val hideWatchFeedStoriesPatch = patch(
    name = "Hide Watch Feed, Stories & video carousels",
    description = "Removes TikTok-style WatchFeed, VideoCarousel and TopStory shelves from Home and Browse feeds (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HIDE_WATCH_FEED_STORIES)
        ensureHomeSectionsFiltered()
        ensureBrowseSectionsFiltered()
    }
}

@Suppress("unused")
val suppressPlayerUpsellsPatch = patch(
    name = "Suppress player & context upsell indicators",
    description = "Turns off Now Playing promo badges, membership cards, paid-podcast banners and contextual upsell flags (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.SUPPRESS_PLAYER_UPSELLS)
        hookRemoteConfigBooleanFlags(
            flagKeys = PLAYER_UPSELL_FLAG_KEYS,
            predicateMethod = "isSuppressPlayerUpsellsEnabled",
            forceTrue = false,
            requireAtLeast = 5,
            labelPrefix = "zx_upsell",
        )
    }
}

@Suppress("unused")
val blockVideoAdCachingPatch = patch(
    name = "Block video ad pre-caching",
    description = "Disables Spotify's background video ad caching flag to save mobile data and local cache storage (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.BLOCK_VIDEO_AD_CACHING)
        hookRemoteConfigBooleanFlags(
            flagKeys = VIDEO_AD_CACHE_FLAG_KEYS,
            predicateMethod = "isBlockVideoAdCachingEnabled",
            forceTrue = false,
            requireAtLeast = 1,
            labelPrefix = "zx_vadcache",
        )
    }
}
