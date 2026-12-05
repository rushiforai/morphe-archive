/*
 * Copyright 2025 Morphe.
 * https://github.com/MorpheApp/morphe-patches-template
 */

package app.template.patches.shared.patching

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/**
 * Replaces the whole body of this method with [smaliBody], keeping the signature intact.
 *
 * The method is removed from [owner] and a fresh one added in its place, so the original
 * implementation — including any anti-decompiler damage — is discarded rather than edited.
 *
 * @param owner the class that declares this method.
 * @param registerCount register frame size for the new body.
 * @param clearFlags access flags to strip, e.g. [com.android.tools.smali.dexlib2.AccessFlags.NATIVE].
 * @param smaliBody the replacement body.
 * @return the new, mutable method.
 */
internal fun MutableMethod.replaceWithCleanBody(
    owner: MutableClass,
    registerCount: Int,
    clearFlags: Int = 0,
    smaliBody: String,
): MutableMethod {
    val cleanMethod = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags and clearFlags.inv(),
        annotations,
        hiddenApiRestrictions,
        MutableMethodImplementation(registerCount),
    ).toMutable()
    cleanMethod.addInstructions(0, smaliBody.trimIndent())
    owner.methods.remove(this)
    owner.methods.add(cleanMethod)
    return cleanMethod
}

/**
 * The receiver register of a five-register `invoke-*`, or null when the instruction is not one.
 *
 * Used to read back where a call's target view actually lives instead of assuming a register.
 *
 * The parameter is fully qualified on purpose: callers pass `Instruction` values they already hold
 * without every one of them needing to import the type.
 */
internal fun receiverRegisterOf(
    instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction,
): Int? {
    val five = instruction as? FiveRegisterInstruction ?: return null
    if (five.registerCount < 1) return null
    return five.registerC
}
