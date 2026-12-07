// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/HideRollcallBannersPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Hide intrusive Rollcall home & profile banners
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Rollcall banner Remote Config guard concept)

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_APPEARANCE
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `androidRollcallBannerHomeEnabledNow` and `androidRollcallBannerProfileEnabledNow`
 * inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Guards both Rollcall promotional banner checks behind `RNFBConfigModule` flag
 * `"android_rollcall_banner_config"` returning `false` when active while keeping friends' normal
 * Rollcall posts accessible.
 * Constraint: Restart-toggleable in Locket Patches Settings (default OFF).
 */
@Suppress("unused")
val hideRollcallBannersPatch = patch(
    name = "Hide Rollcall banners",
    description = "Hides intrusive Rollcall promotional banners on the Home camera and Profile screens without breaking friends' Rollcall posts. [Toggle in Settings: Restart, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
