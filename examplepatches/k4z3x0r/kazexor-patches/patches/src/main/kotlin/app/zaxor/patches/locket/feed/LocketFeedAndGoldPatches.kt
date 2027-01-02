/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/feed/LocketFeedAndGoldPatches.kt
// Kotlin / Morphe Patcher 2.7 / Feed, Captions & Gold patches (9 patches) for Locket 2.6.0

package app.zaxor.patches.locket.feed

import app.zaxor.patches.locket.shared.installAutoSaveHook
import app.zaxor.patches.locket.shared.installDeletedMomentsGuardHook
import app.zaxor.patches.locket.shared.installGoldBadgeHook
import app.zaxor.patches.locket.shared.installGoldEntitlementHook
import app.zaxor.patches.locket.shared.installHistoryReactionFixHook
import app.zaxor.patches.locket.shared.installHistoryVideoSoundHook
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.settings.locketConfigReaderPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_FEED_GOLD
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.installNimbusAdShieldHook
import app.zaxor.patches.locket.shared.installUnsendWindowHook
import app.zaxor.patches.locket.shared.markLocketFeatureApplied

@Suppress("unused")
val locketLocalGoldSuitePatch = bytecodePatch(
    name = "Locket Local Gold & Upsell Blocker",
    description = "Enables local Gold UI perks and celebrity star badge while hiding subscription upsell prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketConfigReaderPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.GOLD_SUITE)
        installGoldBadgeHook()
        installGoldEntitlementHook()
    }
}

@Suppress("unused")
val locketAdFreeNimbusShieldPatch = bytecodePatch(
    name = "Locket Nimbus Startup Control",
    description = "Prevent the Nimbus advertising service from starting.",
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
    name = "Locket Music Captions",
    description = "Show the music option in the native caption editor.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketConfigReaderPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CAPTIONS_OVERLAYS)
    }
}

@Suppress("unused")
val locketSeasonalCaptionPacksPatch = bytecodePatch(
    name = "Locket Caption Templates",
    description = "Choose a preset caption to copy to the clipboard.",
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
    name = "Locket Copy Current Time",
    description = "Add the current time with seconds to the caption menu.",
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
    description = "Edit the default emoji list in the reaction menu. Reopen Locket to reload.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketConfigReaderPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.QUICK_REACTIONS)
    }
}

@Suppress("unused")
val locketWatermarkFreeDownloaderPatch = bytecodePatch(
    name = "Locket Account Export & ZIP Media Saver",
    description = "Request an account export in Locket settings and save supported media from a ZIP you select. Archive contents depend on Locket.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketConfigReaderPatch)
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
        installDeletedMomentsGuardHook()
        installUnsendWindowHook()
    }
}

@Suppress("unused")
val locketCatchUpRewindPatch = bytecodePatch(
    name = "Locket History Catch Up",
    description = "Use the native Catch Up viewer when available.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketConfigReaderPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CATCHUP_REWIND)
    }
}

@Suppress("unused")
val locketMonthlyZipPatch = bytecodePatch(
    name = "Locket Monthly Media ZIP",
    description = "Archive local photos and videos by month.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.MONTHLY_ZIP)
    }
}

@Suppress("unused")
val locketCaptionPhrasesPatch = bytecodePatch(
    name = "Locket Offline Caption Phrases",
    description = "Translate common captions between English and Vietnamese.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.CAPTION_PHRASES)
    }
}

@Suppress("unused")
val locketAutoSavePatch = bytecodePatch(
    name = "Locket Auto-Save Moments",
    description = "Save new photos and videos from friends to the gallery, once each.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        installAutoSaveHook()
        markLocketFeatureApplied(LocketFeatureId.AUTO_SAVE)
    }
}

@Suppress("unused")
val locketHistoryVideoSoundPatch = bytecodePatch(
    name = "Locket History Video Sound",
    description = "Play videos in history with sound instead of muted.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.HISTORY_SOUND)
        installHistoryVideoSoundHook()
    }
}

@Suppress("unused")
val locketFixHistoryReactionsPatch = bytecodePatch(
    name = "Locket Fix History Reactions",
    description = "Include the from_memory flag on reactions sent from History so recipients receive them.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.HISTORY_REACTION_FIX)
        installHistoryReactionFixHook()
    }
}

@Suppress("unused")
val locketFixHistorySwipePatch = bytecodePatch(
    name = "Locket Fix History Swipe Stall",
    description = "Disable overscroll stretch on History pagers and scroll containers so rapid swipes stay smooth.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.HISTORY_SWIPE_FIX)
    }
}

@Suppress("unused")
val locketStreakSilencerPatch = bytecodePatch(
    name = "Locket Streak Silencer",
    description = "Silence daily streak reminder nudges and streak notification prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_GOLD)
    dependsOn(locketConfigReaderPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.STREAK_SILENCER)
    }
}
