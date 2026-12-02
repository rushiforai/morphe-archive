package app.aninetmod.patches

import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.aninetmod.patches.shared.Constants.COMPATIBILITY_ANINET

/**
 * Disables the Google PairIP license check.
 *
 * AniNet 0.4.9 is distributed through Play and ships `com.pairip.application.Application`.
 * On a non-Play install its `LicenseClient.checkLicense()` schedules a task that calls
 * `System.exit(0)`, so the app dies a moment after launch.
 *
 * The patch removes that call from `Application.attachBaseContext`; the rest of PairIP stays
 * in the APK but is never reached through this path.
 */
@Suppress("unused")
val disablePairIpPatch = patch(
    name = "Disable PairIP license check",
    description = "Removes the Play integrity check that closes the app on non-Play installs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ANINET)

    execute {
        val mutableApplication = mutableClassDefBy("Lcom/pairip/application/Application;")

        val attach = mutableApplication.methods.firstOrNull {
            it.name == "attachBaseContext" && it.parameterTypes.size == 1
        } ?: throw PatchException("Application.attachBaseContext not found")

        val implementation = attach.implementation
            ?: throw PatchException("Application.attachBaseContext has no implementation")

        val index = implementation.instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference &&
                reference.definingClass == "Lcom/pairip/licensecheck/LicenseClient;" &&
                reference.name == "checkLicense"
        }

        if (index < 0) {
            throw PatchException(
                "LicenseClient.checkLicense call not found in Application.attachBaseContext"
            )
        }

        implementation.removeInstructions(index, 1)
    }
}
