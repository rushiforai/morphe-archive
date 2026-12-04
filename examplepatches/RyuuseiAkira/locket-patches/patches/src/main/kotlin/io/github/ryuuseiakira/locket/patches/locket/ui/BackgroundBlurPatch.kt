// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/BackgroundBlurPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Frosted background blur patch

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_GOLD_APPEARANCE
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

@Suppress("unused")
val backgroundBlurPatch = patch(
    name = "Frosted background blur",
    description = "Enables Locket's frosted glass background blur across navigation bars, reply bars, and sheets. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
