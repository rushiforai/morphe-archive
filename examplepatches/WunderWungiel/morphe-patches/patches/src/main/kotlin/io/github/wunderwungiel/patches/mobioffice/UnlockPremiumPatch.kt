package io.github.wunderwungiel.patches.mobioffice

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/**
 * Makes the stored license, its level, its features and the trial and purchase checks all say premium.
 *
 * `LicenseLevel.a(String)` must keep returning null for null. The license state uses it to detect the app's
 * internal test activation, which would replace the stored license and show a toast on every load.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks MobiOffice Premium and removes paywall restrictions.",
    default = true,
) {
    compatibleWith(MobiOfficeBuild.compatibility)

    execute {
        MobiOfficeBuild.validate(packageMetadata)

        val (premiumFlag, premiumLevel) = LicenseLevelPremiumFingerprint.instructionMatches.map { it.fieldReference }

        // The flag starts as true and nothing writes it again. Changing only the writes would not be enough:
        // the app skips them when a loaded license leaves the flag at its default of false.
        fieldAccess(reference = premiumFlag, opcode = Opcode.IPUT_BOOLEAN).matchAllMethodIndicesForEach { index ->
            removeInstruction(index)
        }
        LicenseStateConstructorFingerprint.clearMatch()
        LicenseStateConstructorFingerprint.method.addInstructions(
            LicenseStateConstructorFingerprint.instructionMatches.first().index + 1,
            """
                const/4 t0, 0x1
                iput-boolean t0, p0, $premiumFlag
            """,
        )

        LicenseLevelConstructorFingerprint.instructionMatches.first().let { write ->
            val value = write.getInstruction<TwoRegisterInstruction>().registerA
            LicenseLevelConstructorFingerprint.method.addInstruction(write.index, "const/4 v$value, 0x2")
        }
        OldLicenseTypeFingerprint.method.returnEarly(2)

        PricingPlanLevelFingerprint.method.addInstructions(
            0,
            """
                sget-object p0, $premiumLevel
                return-object p0
            """,
        )
        PricingPlanFeatureFingerprint.method.returnEarly("yes")

        LicenseLevelPremiumFingerprint.method.returnEarly(true)
        TrialFingerprint.method.returnEarly(false)
        ShouldCheckIfPurchasedFingerprint.method.returnEarly(false)
        StartAddOnsFingerprint.method.returnEarly()
    }
}
