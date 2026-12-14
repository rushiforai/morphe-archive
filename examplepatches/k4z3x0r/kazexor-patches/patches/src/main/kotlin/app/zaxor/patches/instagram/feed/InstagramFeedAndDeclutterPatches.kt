/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramFeedAndDeclutterPatches.kt
// Kotlin / Morphe Patcher / 5 Clean-Room Instagram Feed, Ads & Declutter patches

package app.zaxor.patches.instagram.feed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramTigonFilterHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramSponsoredFeedReelsPatch = bytecodePatch(
    name = "Instagram Sponsored Feed & Reels Stripper",
    description = "Filters sponsored ad injection requests and promo surfaces across Home Feed and Reels. [Toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SPONSORED_FEED_REELS)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramMetaAiPurgePatch = bytecodePatch(
    name = "Instagram Meta AI Surface & Prompt Purge",
    description = "Hides Meta AI search prompts, floating AI buttons, and AI assistant clutter inside Instagram. [Toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.META_AI_PURGE) }
}

@Suppress("unused")
val instagramThreadsSuppressorPatch = bytecodePatch(
    name = "Instagram Threads Cross-Promo Suppressor",
    description = "Hides Threads (Barcelona) cross-promotion badges, cards, and upsells across the feed. [Toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.THREADS_SUPPRESSOR) }
}

@Suppress("unused")
val instagramSuggestedFollowHiderPatch = bytecodePatch(
    name = "Instagram Suggested Posts & Follow-Button Hider",
    description = "Hides 'Suggested for you' feed cards and distracting inline Follow/Subscribe buttons. [Toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.SUGGESTED_FOLLOW_HIDER) }
}

@Suppress("unused")
val instagramReelsTabDeclutterPatch = bytecodePatch(
    name = "Instagram Reels Tab & Distraction Declutter",
    description = "Optionally hides the Reels navigation entry for a focused, distraction-free Instagram layout. [Toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_ADS_FEED)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markInstagramFeatureApplied(InstagramFeatureId.REELS_TAB_DECLUTTER) }
}
