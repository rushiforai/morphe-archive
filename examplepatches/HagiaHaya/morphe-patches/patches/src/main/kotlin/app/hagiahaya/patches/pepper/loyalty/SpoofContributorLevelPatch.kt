package app.hagiahaya.patches.pepper.loyalty

import app.hagiahaya.patches.pepper.settings.addPatchedFeature
import app.hagiahaya.patches.pepper.settings.settingsPatch
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/SpoofContributorLevelPatch;"

@Suppress("unused")
val spoofContributorLevelPatch = patch(
    name = "Spoof contributor level",
    description = "Adds a setting to show Silver, Gold or Platinum in the app, such as on the profile, " +
        "instead of the contributor level earned. It unlocks the app icons of the level, " +
        "but rewards granted by Pepper, such as more deal stats, are not unlocked.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(
            EXTENSION_CLASS,
            "getCurrentTierLevel",
            "getPointsToNextTierLevel",
            "isTierLevelAboutToBeLost",
        )

        addPatchedFeature("spoofContributorLevel")

        mapOf(
            GetCurrentTierLevelFingerprint to "getCurrentTierLevel(Ljava/lang/Integer;)Ljava/lang/Integer;",
            // Hide "10 points to unlock Platinum rewards!", as for the highest level.
            GetPointsToNextTierLevelFingerprint to "getPointsToNextTierLevel(Ljava/lang/Integer;)Ljava/lang/Integer;",
            // The warning is about the level earned.
            IsTierLevelAboutToBeLostFingerprint to "isTierLevelAboutToBeLost(Ljava/lang/Boolean;)Ljava/lang/Boolean;",
        ).forEach { (fingerprint, extensionMethod) ->
            val method = fingerprint.method

            // Insert before every return of the getter, from last to first, so the earlier
            // indexes stay valid.
            method.findInstructionIndicesReversed(opcode(Opcode.RETURN_OBJECT)).forEach { returnIndex ->
                val register = method.getInstruction<OneRegisterInstruction>(returnIndex).registerA

                method.addInstructions(
                    returnIndex,
                    """
                        invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->$extensionMethod
                        move-result-object v$register
                    """
                )
            }
        }
    }
}
