/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramWave4DeclutterAndLayoutPatches.kt
// Kotlin / Morphe Patcher / 4 Clean-Room Instagram Tablet Layout, Branding, Granular Surface & Button Hider patches

package app.zaxor.patches.instagram.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramTabletLayoutPersistentBarsPatch = bytecodePatch(
    name = "Instagram Tablet Phone-Layout & Persistent Bars",
    description = "Forces phone layout on tablets/foldables, enables full-screen Home & Reels, keeps Home/Reels top bars and tab bars visible on reel links & profiles. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.TABLET_LAYOUT_PERSISTENT_BARS)
    }
}

@Suppress("unused")
val instagramCustomBrandingLikeFxIosPatch = bytecodePatch(
    name = "Instagram Custom Branding, Like FX & iOS Share Style",
    description = "Customizes Home header text, like-heart animations, iOS-style shared post cards, and Aurora visual styling preferences. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_BRANDING_LIKE_FX_IOS)
    }
}

@Suppress("unused")
val instagramGranularSurfaceHiderPatch = bytecodePatch(
    name = "Instagram Granular Feed, Story & Profile Surface Hider",
    description = "Provides fine-grained switches to hide the Stories tray, Home feed posts, Explore grid, Highlights, Comments, Captions, Profile counts/tabs/banners, activity bubbles, and subtitle lines. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GRANULAR_SURFACE_HIDER)
    }
}

@Suppress("unused")
val instagramGranularButtonSettingsHiderPatch = bytecodePatch(
    name = "Instagram Granular Action Button & Settings Row Hider",
    description = "Provides fine-grained switches to hide Like, Save, Reels Save, Share, Repost, sharesheet Group button, Audio icon, Reels 2x popup, comment GIFs/emoji row, Reels comment bar, Story reply box, DM search bar, and Settings rows. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GRANULAR_BUTTON_SETTINGS_HIDER)
    }
}
