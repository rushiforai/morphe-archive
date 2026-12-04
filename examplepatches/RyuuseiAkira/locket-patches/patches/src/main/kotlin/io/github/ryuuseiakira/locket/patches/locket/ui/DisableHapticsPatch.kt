// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/DisableHapticsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Disable haptic feedback patch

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
val disableHapticsPatch = patch(
    name = "Disable haptic feedback",
    description = "Disables vibration and haptic feedback across camera, tabs, and buttons. [Toggle in Settings: Restart (defaults OFF)]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.DISABLE_HAPTICS)

        queueBundleMutations(
            "Disable haptic feedback",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidHapticsEnabled",
                configKey = "android_haptics_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
        )
    }
}
