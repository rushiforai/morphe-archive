/*
 * Forked from De-Vanced (https://github.com/RookieEnough/De-Vanced), which forked it from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/googlephotos/misc/login/SelectedAccountPatch.kt
 * Changed in December 2026 to cover only Google Photos.
 */
package app.agcclean.patches.photos.microg

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.agcclean.patches.photos.GOOGLE_PHOTOS
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val selectedAccountPatch = patch(
    name = "Fix selected account persistence",
    description = "Prevents Google Photos from clearing the selected account after cold start when using MicroG.",
    default = true,
) {
    compatibleWith(GOOGLE_PHOTOS)

    execute {
        // 1) Disable the AccountValidityMonitor check that runs on resume.
        AccountValidityMonitorCheckFingerprint.method.addInstruction(
            0,
            "return-void",
        )

        // 2) Keep the frictionless eligibility result intact, but prevent the
        //    MicroG failure path from clearing the selected account.
        FrictionlessEligibilityFingerprint.method.apply {
            val clearSelectedAccountIndex = instructions.indexOfFirst {
                it.getReference<MethodReference>()?.let { ref ->
                    ref.name == "o" &&
                        ref.returnType == "V" &&
                        ref.parameterTypes.toList() == listOf("I")
                } == true
            }
            val accountHandlerClass = instructions[clearSelectedAccountIndex]
                .getReference<MethodReference>()!!
                .definingClass

            replaceInstruction(clearSelectedAccountIndex, "invoke-virtual {p0}, $accountHandlerClass->p()V")
        }
    }
}

