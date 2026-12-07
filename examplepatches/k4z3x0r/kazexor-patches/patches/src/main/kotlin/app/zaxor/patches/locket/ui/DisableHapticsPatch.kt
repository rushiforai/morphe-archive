// patches/src/main/kotlin/app/zaxor/patches/locket/ui/DisableHapticsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Disable haptic feedback patch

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
val disableHapticsPatch = patch(
    name = "Disable haptic feedback",
    description = "Disables vibration and haptic feedback across camera, tabs, and buttons. [Toggle in Settings: Restart (defaults OFF)]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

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
