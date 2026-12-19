/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/feed/LocketFeedAndGoldPatches.kt
// Kotlin / Morphe Patcher 2.7 / Independent Feed, Captions & Gold patches (9 patches) for Locket 2.6.0

package app.zaxor.patches.locket.feed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_FEED_GOLD
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.installNimbusAdShieldHook
import app.zaxor.patches.locket.shared.markLocketFeatureApplied

@Suppress("unused")
val locketLocalGoldSuitePatch = bytecodePatch(
    name = "Locket Local Gold & Upsell Blocker",
    description = "Enables local Gold UI perks and celebrity star badge while hiding subscription upsell prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_SUITE)
    }
}

@Suppress("unused")
val locketAdFreeNimbusShieldPatch = bytecodePatch(
    name = "Locket Ad-Free History & Nimbus Shield",
    description = "Blocks Nimbus ad SDK initialization in Locket 2.6.0 so history and friend feeds remain ad-free.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.AD_SHIELD)
        installNimbusAdShieldHook()
    }
}

@Suppress("unused")
val locketEndlessCaptionsPatch = bytecodePatch(
    name = "Locket Endless Captions & 24/7 Overlays",
    description = "Removes local caption length ceilings and keeps weather, location, music, and mood overlays available anytime.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CAPTIONS_OVERLAYS)
    }
}

@Suppress("unused")
val locketSeasonalCaptionPacksPatch = bytecodePatch(
    name = "Locket Seasonal & Viral Caption Packs",
    description = "Provides quick-fill holiday, seasonal, and Vietnamese viral caption templates plus aesthetic story cards.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CAPTION_PACKS)
    }
}

@Suppress("unused")
val locketExactTimestampsCopyPatch = bytecodePatch(
    name = "Locket Exact Timestamps & Text Copy",
    description = "Shows exact HH:mm:ss capture timestamps on moments and enables copying any caption or bio text.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.TIMESTAMPS_COPY)
    }
}

@Suppress("unused")
val locketCustomQuickReactionsPatch = bytecodePatch(
    name = "Locket Custom Quick Emoji Reactions",
    description = "Customizes the quick-reaction emoji bar and preserves animated reaction bursts in history.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.QUICK_REACTIONS)
    }
}

@Suppress("unused")
val locketWatermarkFreeDownloaderPatch = bytecodePatch(
    name = "Locket Watermark-Free Clean Downloader",
    description = "Saves full-resolution moments, avatars, and VIP friend posts cleanly without watermarks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CLEAN_SAVE)
    }
}

@Suppress("unused")
val locketMomentRecallVaultPatch = bytecodePatch(
    name = "Locket Moment Recall & Deleted Vault",
    description = "Archives recalled moments and unsent chat messages locally so deleted memories stay viewable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.RECALL_VAULT)
    }
}

@Suppress("unused")
val locketCatchUpRewindPatch = bytecodePatch(
    name = "Locket Catch-Up Deck & Annual Rewind",
    description = "Unlocks Catch-Up recap decks, On This Day offline memories, and monthly/annual rewind summaries.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CATCHUP_REWIND)
    }
}
