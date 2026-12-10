/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/UnlockOverlaysPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unlock all caption overlays patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: `androidMusicCaptionSendEnabled` and `isItemEnabled` inside `useOverlays`.
 * Mechanism: Enables Music caption sending and bypasses Remote Config allowlists and time-window
 * (`startDate`/`endDate`/`dailyStartHour`) gates while keeping client-side local component checks.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val unlockOverlaysPatch = patch(
    name = "Unlock all caption overlays",
    description = "Unlocks Music, Weather, Location, Review, Streak, and all time-locked decorative camera overlays 24/7. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_OVERLAYS)

        queueBundleMutations(
            "Unlock all caption overlays",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidMusicCaptionSendEnabled",
                configKey = "android_overlay_items_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.UnlockAllCaptionOverlays(
                configKey = "android_overlay_items_enabled",
            ),
        )
    }
}
