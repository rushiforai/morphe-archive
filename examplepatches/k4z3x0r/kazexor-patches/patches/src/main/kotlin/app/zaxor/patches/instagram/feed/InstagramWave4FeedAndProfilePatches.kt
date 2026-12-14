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
    description = "Sorts profile Reels by views, likes, or date, jumps profile feeds to any calendar date, and adds a clean vertical list view for profile posts. [Off by default, toggle live in Aurora Hub]",
    default = true,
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
    description = "Adds left/right Carousel arrows, skips the collections tray on Save, exposes Save in the 3-dot post menu, and pins Saved on profiles. [Off by default, toggle live in Aurora Hub]",
    default = true,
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
    description = "Adds inline comment search, opens comments without auto-popping the keyboard, auto-expands and preserves post captions, and curbs endless comment scroll. [Off by default, toggle live in Aurora Hub]",
    default = true,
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
    description = "Restores the Map shortcut on Search, disables Explore personalization, shows all recent searches, adds Select-All in Activity, searches blocked accounts, and lists sent follow requests. [Off by default, toggle live in Aurora Hub]",
    default = true,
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
    description = "Expands 3-dot post/profile menus, enables swipe-left-to-open-profile, hides blocked users' posts immediately, and configures Back-leaves-Home behavior. [Off by default, toggle live in Aurora Hub]",
    default = true,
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
    description = "Saves incoming Instants media directly to Pictures/InstagramX0R and enables uploading existing gallery photos and videos as Instants. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.INSTANTS_GALLERY_SAVER_UPLOADER)
    }
}
