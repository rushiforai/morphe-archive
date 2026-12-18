package com.stsmorphe.patches.input

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.stsmorphe.patches.shared.Constants
import com.stsmorphe.patches.shared.findMutableMethod

private const val DEFAULT_INPUT_MAX_LENGTH = 32

@Suppress("unused")
val seedInputLimitPatch = patch(
    name = "Extend text & seed input length",
    description = "Raises the 32-character cap on Android text entry dialogs (for longer seeds or save names).",
) {
    compatibleWith(Constants.COMPATIBILITY_SLAY_THE_SPIRE)
    category("Display & Input")

    val maxLength by intOption(
        key = "max-length",
        default = 128,
        title = "Max character limit",
        description = "Maximum characters allowed in the text dialog (1 to 1024).",
    ) { value ->
        value != null && value in 1..1024
    }

    execute {
        val targetLimit = maxLength ?: 128
        if (targetLimit !in 1..1024) {
            throw PatchException("Max character limit must be between 1 and 1024, got $targetLimit.")
        }

        val showDialogMethod = findMutableMethod(
            classDescriptor = "Lcom/humble/SlayTheSpire/TextEntry/Dialog;",
            methodName = "showMyDialog",
            parameterTypes = listOf("Landroid/app/NativeActivity;", "Ljava/lang/String;"),
            returnType = "V",
        )

        val insns = showDialogMethod.instructions
        val initCallIndex = insns.indexOfFirst { instruction ->
            if (instruction.opcode != Opcode.INVOKE_DIRECT) return@indexOfFirst false
            val methodRef = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@indexOfFirst false
            methodRef.definingClass == "Landroid/text/InputFilter\$LengthFilter;" &&
                methodRef.name == "<init>"
        }
        if (initCallIndex <= 0) {
            throw PatchException("Could not find LengthFilter.<init> call in TextEntry.Dialog.showMyDialog().")
        }

        val lengthConstIndex = initCallIndex - 1
        val lengthConstInsn = insns[lengthConstIndex]
        val literal = (lengthConstInsn as? NarrowLiteralInstruction)?.narrowLiteral
        val targetRegister = (lengthConstInsn as? OneRegisterInstruction)?.registerA
        if (literal != DEFAULT_INPUT_MAX_LENGTH || targetRegister == null) {
            throw PatchException(
                "Expected const/16 = $DEFAULT_INPUT_MAX_LENGTH before LengthFilter.<init>, found ${lengthConstInsn.opcode}.",
            )
        }

        showDialogMethod.replaceInstruction(
            lengthConstIndex,
            "const/16 v$targetRegister, 0x${targetLimit.toString(16)}",
        )
    }
}
