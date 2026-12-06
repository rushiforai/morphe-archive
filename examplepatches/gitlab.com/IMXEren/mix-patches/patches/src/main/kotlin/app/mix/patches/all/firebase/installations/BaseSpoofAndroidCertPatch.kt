/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.all.firebase.installations

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

fun baseSpoofAndroidCertPatch(certificateHash: () -> String) = patch {
    execute {
        fun BuilderInstruction.isAddRequestPropertyCall(): Boolean {
            return opcode == Opcode.INVOKE_VIRTUAL &&
                    getReference<MethodReference>()?.name == "addRequestProperty"
        }

        OpenHttpUrlConnectionFingerprint.method.apply {
            val certificateHash = certificateHash().uppercase()
            val xAndroidCertIndex =
                OpenHttpUrlConnectionFingerprint.stringMatches.first().index

            val addRequestPropertyInstruction = instructions
                .slice(xAndroidCertIndex until instructions.size)
                .first(BuilderInstruction::isAddRequestPropertyCall)

            val valueRegister =
                (addRequestPropertyInstruction as FiveRegisterInstruction).registerE

            addInstruction(
                index = addRequestPropertyInstruction.location.index,
                smaliInstructions = """
                    const-string v$valueRegister, "$certificateHash"
                """
            )
        }
    }
}
