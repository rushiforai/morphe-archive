package app.southstar21.patches.youtube.misc.flags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Passes the answer of every read of YouTube's server flag [flag] through [hook], a static
 * `(Z)Z` extension method, and returns how many reads there were.
 *
 * YouTube reads a flag as `flags.isOn(long id, boolean fallback)`, inlined all over the app and
 * with the id sometimes loaded far ahead of the call, so a read is found by what the call's id
 * register holds, not by the first result after the number. Morphe Patches pass some of the same
 * reads through their own code: call this from `finalize`, once every patch of every source is in,
 * and [hook] gets the answer after theirs, whichever order the patches were applied in.
 */
context(_: BytecodePatchContext)
internal fun hookFlagReads(flag: Long, hook: String): Int = Fingerprint(filters = listOf(literal(flag))).matchAllOrNull().orEmpty()
    .distinctBy { it.originalMethod.toString() }
    .sumOf { it.method.hookFlagReads(flag, hook) }

private fun MutableMethod.hookFlagReads(flag: Long, hook: String): Int {
    val code = implementation!!.instructions.toList()
    val held = registersHolding(flag, wide = true)
    val results = code.indices.filter { index ->
        val id = code[index].flagIdRegister() ?: return@filter false
        val holds = held[index]?.get(id) ?: return@filter false
        // One call for several flags can't be told apart here, and the others must keep their answer.
        if (holds == VALUE or OTHER) throw PatchException("$definingClass->$name reads flag $flag together with others")
        holds == VALUE && code.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT
    }.map { it + 1 }
    results.asReversed().forEach { result ->
        val register = (code[result] as OneRegisterInstruction).registerA
        var after = result + 1
        while (code.passesOn(after, register)) after += 2
        addInstructions(
            after,
            """
                invoke-static/range { v$register .. v$register }, $hook
                move-result v$register
            """,
        )
    }
    return results.size
}

/** The register with the id when this is a call like `isOn(long, boolean)`, or null. */
private fun Instruction.flagIdRegister(): Int? {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (reference.returnType != "Z" || reference.parameterTypes.map { it.toString() } != listOf("J", "Z")) return null
    return when (opcode) {
        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE -> (this as FiveRegisterInstruction).registerD
        Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE_RANGE -> (this as RegisterRangeInstruction).startRegister + 1
        else -> null
    }
}

/** Whether another patch passes [register] through a `(Z)Z` method of its own here. */
private fun List<Instruction>.passesOn(index: Int, register: Int): Boolean {
    val call = getOrNull(index) ?: return false
    val passed = when (call.opcode) {
        Opcode.INVOKE_STATIC -> (call as FiveRegisterInstruction).registerC
        Opcode.INVOKE_STATIC_RANGE -> (call as RegisterRangeInstruction).startRegister
        else -> return false
    }
    val reference = (call as ReferenceInstruction).reference as MethodReference
    val result = getOrNull(index + 1)
    return passed == register && reference.returnType == "Z" &&
        reference.parameterTypes.map { it.toString() } == listOf("Z") &&
        result?.opcode == Opcode.MOVE_RESULT && (result as OneRegisterInstruction).registerA == register
}
