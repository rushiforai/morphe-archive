package app.morphe.util

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Returns `true` when [opcode] is an invoke instruction carrying a method reference.
 */
internal fun isInvokeOpcode(opcode: Opcode): Boolean = when (opcode) {
    Opcode.INVOKE_VIRTUAL,
    Opcode.INVOKE_SUPER,
    Opcode.INVOKE_DIRECT,
    Opcode.INVOKE_STATIC,
    Opcode.INVOKE_INTERFACE,
    Opcode.INVOKE_VIRTUAL_RANGE,
    Opcode.INVOKE_SUPER_RANGE,
    Opcode.INVOKE_DIRECT_RANGE,
    Opcode.INVOKE_STATIC_RANGE,
    Opcode.INVOKE_INTERFACE_RANGE,
    Opcode.INVOKE_POLYMORPHIC,
    Opcode.INVOKE_POLYMORPHIC_RANGE,
    -> true
    else -> false
}

/**
 * Extracts the string literal when the instruction is a string constant opcode.
 */
internal fun Instruction.stringConstantOrNull(): String? {
    val op = opcode
    if (op != Opcode.CONST_STRING && op != Opcode.CONST_STRING_JUMBO) return null
    val reference = (this as? ReferenceInstruction)?.reference as? StringReference ?: return null
    return reference.string
}

/**
 * Single-pass check for an exact string constant without allocating intermediate instruction lists.
 */
internal fun Method.containsStringConstant(value: String): Boolean {
    val instructions = implementation?.instructions ?: return false
    for (insn in instructions) {
        if (insn.stringConstantOrNull() == value) return true
    }
    return false
}

/**
 * Zero-allocation single-pass check that both [first] and [second] appear as string constants.
 */
internal fun Method.containsAllStringConstants(first: String, second: String): Boolean {
    val instructions = implementation?.instructions ?: return false
    var mask = 0
    for (insn in instructions) {
        val literal = insn.stringConstantOrNull() ?: continue
        if (literal == first) mask = mask or 1
        if (literal == second) mask = mask or 2
        if (mask == 3) return true
    }
    return false
}

/**
 * Single-pass check that every literal in [targets] appears as a string constant in this method.
 */
internal fun Method.containsAllStringConstants(targets: Array<String>): Boolean {
    if (targets.isEmpty()) return true
    val instructions = implementation?.instructions ?: return false
    if (targets.size <= 30) {
        val fullMask = (1 shl targets.size) - 1
        var seenMask = 0
        for (insn in instructions) {
            val literal = insn.stringConstantOrNull() ?: continue
            for (i in targets.indices) {
                if (literal == targets[i]) {
                    seenMask = seenMask or (1 shl i)
                }
            }
            if (seenMask == fullMask) return true
        }
        return false
    }

    val seen = BooleanArray(targets.size)
    var remaining = targets.size
    for (insn in instructions) {
        val literal = insn.stringConstantOrNull() ?: continue
        for (i in targets.indices) {
            if (!seen[i] && literal == targets[i]) {
                seen[i] = true
                if (--remaining == 0) return true
            }
        }
    }
    return false
}

/**
 * Scans string constant instructions once and returns a bitmask of matched indices in [targets].
 * [targets] must contain at most 31 elements.
 */
internal fun Method.collectExactStringMask(targets: Array<String>): Int {
    require(targets.size <= 31) { "Bitmask supports at most 31 targets, got ${targets.size}" }
    if (targets.isEmpty()) return 0
    val instructions = implementation?.instructions ?: return 0
    val fullMask = if (targets.size == 31) Int.MAX_VALUE else (1 shl targets.size) - 1
    var mask = 0
    for (insn in instructions) {
        val literal = insn.stringConstantOrNull() ?: continue
        for (i in targets.indices) {
            if (literal == targets[i]) {
                mask = mask or (1 shl i)
            }
        }
        if (mask == fullMask) return mask
    }
    return mask
}

/**
 * Single-pass check for a wide integer/constant literal without materializing instruction lists.
 */
internal fun Method.containsWideLiteral(value: Long): Boolean {
    val instructions = implementation?.instructions ?: return false
    for (insn in instructions) {
        if (insn is WideLiteralInstruction && insn.wideLiteral == value) return true
    }
    return false
}

/**
 * Single-pass check for a method invocation matching the non-null criteria, gated by invoke opcodes.
 */
internal fun Method.containsMethodCall(
    definingClass: String? = null,
    name: String? = null,
    returnType: String? = null,
): Boolean {
    val instructions = implementation?.instructions ?: return false
    for (insn in instructions) {
        if (!isInvokeOpcode(insn.opcode)) continue
        val methodRef = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (definingClass != null && methodRef.definingClass != definingClass) continue
        if (name != null && methodRef.name != name) continue
        if (returnType != null && methodRef.returnType != returnType) continue
        return true
    }
    return false
}

/**
 * Matches [this] fingerprint exclusively across pre-filtered [classes], avoiding a full-DEX scan.
 */
internal fun Fingerprint.matchAllInClasses(classes: Iterable<ClassDef>): List<Match> {
    clearMatch()
    val results = ArrayList<Match>()
    for (classDef in classes) {
        matchAllOrNull(classDef)?.let(results::addAll)
    }
    clearMatch()
    return results
}
