/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.patches.youtube.layout.playlistautoplay

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.util.findFreeRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Hooks the handlers of the native Next controls: the Next button of the player controls
 * and the Next action of the media notification and media session.
 *
 * The navigation intent hook does not see every Next. The player controls of some builds, which the server
 * chooses with a flag, handle the button themselves when the native Next is unavailable (a single video, no
 * playlist) and play the recommended video without any navigation request. These handlers run before every
 * other native Next path, so the hook sees each press.
 *
 * The extension method has no parameters and returns true to cancel the native Next.
 *
 * @return The number of hooked handlers.
 */
context(_: BytecodePatchContext)
internal fun nextControlHook(extensionClass: String, extensionMethod: String): Int {
    val enumClassDef = NavigationIntentEnumFingerprint.originalClassDef
    val requestClassDef = navigationRequestClassDef(enumClassDef.type)

    val nextIntent = enumClassDef.staticInitializer().fieldStoredAfter(enumClassDef.type) {
        it.stringOrNull() == "NEXT"
    }
    val nextRequest = requestClassDef.staticInitializer().fieldStoredAfter(requestClassDef.type) {
        it.fieldOrNull()?.isSameField(nextIntent) == true
    }

    val handlers = Fingerprint(
        returnType = "V",
        parameters = listOf(),
        custom = { method, _ -> method.sendsNextRequest(nextRequest, requestClassDef.type) }
    ).matchAllOrNull().orEmpty()

    // A subclass of the controls overrides the handler and calls the original one only in some states.
    val overrides = handlers.flatMap { handler ->
        Fingerprint(
            returnType = "V",
            parameters = listOf(),
            custom = { method, classDef ->
                classDef.superclass == handler.originalClassDef.type &&
                        method.name == handler.originalMethod.name &&
                        method.implementation != null
            }
        ).matchAllOrNull().orEmpty()
    }

    (handlers + overrides).forEach { match ->
        val method = match.method
        val register = method.findFreeRegister(0)

        method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $extensionClass->$extensionMethod()Z
                move-result v$register
                if-eqz v$register, :continue
                return-void
                :continue
                nop
            """
        )
    }

    return handlers.size + overrides.size
}

private fun ClassDef.staticInitializer(): Method = methods.first { it.name == "<clinit>" }

/**
 * The first field of the given type that the method stores an object to after the anchor instruction.
 */
private fun Method.fieldStoredAfter(fieldType: String, isAnchor: (Instruction) -> Boolean): FieldReference {
    val instructions = implementation!!.instructions.toList()
    val anchorIndex = instructions.indexOfFirst(isAnchor)
    check(anchorIndex >= 0) { "The anchor instruction was not found in $this" }

    return instructions.drop(anchorIndex + 1)
        .mapNotNull { if (it.opcode == Opcode.SPUT_OBJECT) it.fieldOrNull() else null }
        .first { it.type == fieldType }
}

/**
 * If the method loads the Next request and sends it to an interface method, as the handlers of the Next controls do.
 */
private fun Method.sendsNextRequest(nextRequest: FieldReference, requestType: String): Boolean {
    val instructions = implementation?.instructions ?: return false

    return instructions.asSequence().zipWithNext().any { (load, call) ->
        load.opcode == Opcode.SGET_OBJECT &&
                load.fieldOrNull()?.isSameField(nextRequest) == true &&
                call.opcode == Opcode.INVOKE_INTERFACE &&
                call.methodOrNull()?.takesOnly(requestType) == true
    }
}

private fun MethodReference.takesOnly(requestType: String) =
    parameterTypes.singleOrNull() == requestType && returnType == "V"

private fun Instruction.stringOrNull() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.fieldOrNull() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.methodOrNull() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun FieldReference.isSameField(other: FieldReference) =
    definingClass == other.definingClass && name == other.name
