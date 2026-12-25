package app.purepatches.pure.prompts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.patch
import app.purepatches.pure.settings.patchesSettingsPatch
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE
import app.purepatches.pure.shared.PREFS_CLASS

internal object CheckAppUpdateFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        newInstance("Lcom/soulplatform/platformservice/misc/AppUpdateCheckerImpl\$checkAndShowAppUpdate\$1;")
    )
)

@Suppress("unused")
val disableUpdatePromptPatch = patch(
    name = "Disable update prompt",
    description = "Hides the in-app prompt to install a newer version from Google Play.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    dependsOn(patchesSettingsPatch)

    execute {
        CheckAppUpdateFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $PREFS_CLASS->update()Z
                move-result t0
                if-eqz t0, :vs_off
                return-void
                :vs_off
            """
        )
    }
}
