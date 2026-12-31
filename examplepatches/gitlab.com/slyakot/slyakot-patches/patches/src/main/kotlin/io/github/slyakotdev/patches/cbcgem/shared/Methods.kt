package io.github.slyakotdev.patches.cbcgem.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val EXTENSION = "Lio/github/slyakotdev/extension/cbcgem/"

internal const val RETURN_TRUE = """
    const/4 t0, 0x1
    return t0
"""
internal const val RETURN_FALSE = """
    const/4 t0, 0x0
    return t0
"""
internal const val RETURN_NULL = """
    const/4 t0, 0x0
    return-object t0
"""

/** Runs [smali] before the rest of the method. */
internal fun MutableMethod.prepend(smali: String) = addInstructions(0, smali)

/** Runs [smali] at [index]; it can jump to `:app` to carry on with the app's own code. */
internal fun MutableMethod.insertBefore(index: Int, smali: String) =
    addInstructionsWithLabels(index, smali, ExternalLabel("app", getInstruction(index)))

/** Index of the first instruction from [start] that satisfies [match]. */
internal fun MutableMethod.indexOf(what: String, start: Int = 0, match: Instruction.() -> Boolean): Int =
    (start until implementation!!.instructions.count()).firstOrNull { getInstruction<Instruction>(it).match() }
        ?: error("Missing $what in $definingClass->$name")

internal fun MutableMethod.indexOfCall(what: String, start: Int = 0, match: MethodReference.() -> Boolean): Int =
    indexOf(what, start) { ((this as? ReferenceInstruction)?.reference as? MethodReference)?.match() == true }

/** The register that instruction [index] writes or returns. */
internal fun MutableMethod.registerAt(index: Int) = getInstruction<OneRegisterInstruction>(index).registerA

/** The parent-class method that this override calls, as written in smali. */
internal fun MutableMethod.superCall(): String =
    getInstruction<ReferenceInstruction>(indexOf("the super call") { opcode == Opcode.INVOKE_SUPER }).reference.toString()

/** Supplies the body of a stub method in an extension class. */
internal fun fillStub(extensionClass: String, method: String, smali: String) =
    mutableClassDefBy("$EXTENSION$extensionClass;").methods.single { it.name == method }
        .addInstructionsWithLabels(0, smali)

/** Whether this instruction reads or writes a field of the given [type]. */
internal fun Instruction.usesFieldOf(type: String) =
    ((this as? ReferenceInstruction)?.reference as? FieldReference)?.type == type
