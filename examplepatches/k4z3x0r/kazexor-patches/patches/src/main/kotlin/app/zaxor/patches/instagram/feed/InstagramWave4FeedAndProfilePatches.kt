/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave4FeedAndProfilePatches.kt
// Kotlin / Morphe Patcher / 6 Clean-Room Instagram Profile, Carousel, Comments, Search & Instants patches

package app.zaxor.patches.instagram.feed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramProfileReelsSortDateJumpPatch = bytecodePatch(
    name = "Instagram Profile Reels Sorter & Date Jumper",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.PROFILE_REELS_SORT_DATE_JUMP)
    }
}

@Suppress("unused")
val instagramCarouselArrowsQuickSavePatch = bytecodePatch(
    name = "Instagram Carousel Navigation Arrows & Quick Save",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CAROUSEL_ARROWS_QUICK_SAVE)
    }
}

@Suppress("unused")
val instagramCommentSearchExpandQuietPatch = bytecodePatch(
    name = "Instagram Comment Search, Auto-Expand & Quiet Keyboard",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.COMMENT_SEARCH_EXPAND_QUIET)
    }
}

@Suppress("unused")
val instagramSearchMapRecentsActivityPatch = bytecodePatch(
    name = "Instagram Search Map, Full Recents & Activity Select-All",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SEARCH_MAP_RECENTS_ACTIVITY)
    }
}

@Suppress("unused")
val instagramProfileMenuSwipeNavPatch = bytecodePatch(
    name = "Instagram Profile Three-Dot & Swipe Navigation Suite",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.PROFILE_MENU_SWIPE_NAV)
    }
}

@Suppress("unused")
val instagramInstantsGallerySaverUploaderPatch = bytecodePatch(
    name = "Instagram Instants Gallery Saver & Uploader",
    description = "Experimental registration only. No runtime behavior or in-app switch is available in this build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.INSTANTS_GALLERY_SAVER_UPLOADER)
    }
}
