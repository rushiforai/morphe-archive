package app.shared

import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Decode the reference of an instruction as one specific kind, or null if it isn't that kind.
 *
 * Declarative [app.morphe.patcher.Fingerprint] filters cover most patches, but a RASP bypass
 * often needs a manual pass over every instruction in every class (e.g. "fold every call to
 * this (class, method) anywhere in the dex", not just one pinned call site). These three are
 * the shared primitive behind that manual pass. Convention seen across xob0t/, ru-apps-patches/
 * and hxreborn/'s morphe-patches: keep this trio in one place instead of re-decoding references
 * by hand in every patch file.
 */
internal fun Instruction.methodReferenceOrNull(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.fieldReferenceOrNull(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.stringReferenceOrNull(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/**
 * The registers an instruction reads or writes, in operand order, regardless of its concrete
 * instruction-format interface (five-register vs register-range vs one/two/three-register).
 */
internal fun Instruction.registersUsed(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

/**
 * Whether [this] instruction defines (overwrites) [register] as its destination register.
 * Used to bound a backward dataflow scan: stop looking once something redefines the register
 * you're tracing, otherwise you'd attribute an unrelated later value to an earlier call site.
 */
internal fun Instruction.writesRegister(register: Int): Boolean = when (this) {
    is OneRegisterInstruction -> registerA == register
    is TwoRegisterInstruction -> registerA == register
    else -> false
}

/**
 * Resolve the string constant most recently loaded into [register] by scanning backward from
 * [beforeIndex] (exclusive), up to [window] instructions. Bails out (returns null) the moment
 * an intervening instruction redefines the register with something else, so the result is never
 * attributed to the wrong write. This is the "no real dataflow/SSA pass" trick every RASP-bypass
 * repo surveyed (Nai64, ru-apps-patches, xob0t) reimplements per patch file to resolve a
 * Settings.Global key, a Build-detection marker string, etc. without assuming the literal sits
 * immediately before the call.
 */
internal fun List<Instruction>.constantStringForRegisterBefore(
    beforeIndex: Int,
    register: Int,
    window: Int = 16,
): String? {
    val start = (beforeIndex - window).coerceAtLeast(0)
    for (i in beforeIndex - 1 downTo start) {
        val instruction = this[i]
        if (!instruction.writesRegister(register)) continue
        return instruction.stringReferenceOrNull()
    }
    return null
}
