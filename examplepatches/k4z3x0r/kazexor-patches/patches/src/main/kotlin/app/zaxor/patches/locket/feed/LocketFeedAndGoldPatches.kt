/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/feed/LocketFeedAndGoldPatches.kt
// Kotlin / Morphe Patcher 2.7 / Feed, Captions & Gold patches (9 patches) for Locket 2.6.0

package app.zaxor.patches.locket.feed

import app.zaxor.patches.locket.shared.installHistoryVideoSoundHook
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.settings.locketConfigReaderPatch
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
val locketHistoryVideoSoundPatch = bytecodePatch(
    // Unpublished until playback is checked on a device: several history players may be alive at once.
    name = null,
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
