/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/share/SaveMomentsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Save & share any moment patch

package app.zaxor.patches.locket.share

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.LocketPolicyKernel

/**
 * Attachment: `useCurrentHistoryMoment`, Rewind video config mapper, and `useShareMoment`.
 * Mechanism: Unlocks History Share on celebrity/restricted accounts (`canShare = true`), disables
 * Rewind TikTok watermark (`tikTokWatermark = false`), and upgrades video Memory shares to export
 * raw `.mp4` video without photo watermarking.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart).
 */
internal val saveMomentsPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindHermesPolicy(
            featureId = PatchFeatureId.SAVE_MOMENTS,
            label = "Direct moment download & share",
            HermesMutation.UnlockMomentSavingAndSharing(
                configKey = "android_history_share_config",
            ),
        )
    }
}
