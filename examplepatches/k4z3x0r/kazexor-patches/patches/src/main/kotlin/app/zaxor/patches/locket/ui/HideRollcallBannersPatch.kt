/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/HideRollcallBannersPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Hide intrusive Rollcall home & profile banners

package app.zaxor.patches.locket.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Suppresses Locket's Rollcall promotional banners on both the Home camera screen and Profile
 * screen while keeping normal Rollcall posts accessible.
 */
@Suppress("unused")
val hideRollcallBannersPatch = patch(
    name = "Hide Rollcall banners",
    description = "Hides intrusive Rollcall promotional banners on the Home camera and Profile screens without breaking friends' Rollcall posts. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HIDE_ROLLCALL_BANNERS)

        queueBundleMutations(
            "Hide Rollcall banners",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidRollcallBannerHomeEnabledNow",
                configKey = "android_rollcall_banner_config",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidRollcallBannerProfileEnabledNow",
                configKey = "android_rollcall_banner_config",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
        )
    }
}
