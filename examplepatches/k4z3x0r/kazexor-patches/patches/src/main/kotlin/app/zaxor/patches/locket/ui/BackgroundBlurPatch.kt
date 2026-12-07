// patches/src/main/kotlin/app/zaxor/patches/locket/ui/BackgroundBlurPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Frosted background blur patch

package app.zaxor.patches.locket.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

@Suppress("unused")
val backgroundBlurPatch = patch(
    name = "Frosted background blur",
    description = "Enables Locket's frosted glass background blur across navigation bars, reply bars, and sheets. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.BACKGROUND_BLUR)

        queueBundleMutations(
            "Frosted background blur",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidBackgroundBlurEnabled",
                configKey = "android_background_blur_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
