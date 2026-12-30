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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Passes every read of the size with the resource id [size] through [hook], a static `(I)I`
 * extension method, and returns how many reads there were.
 */
context(_: BytecodePatchContext)
internal fun hookSizeReads(size: Long, hook: String): Int = Fingerprint(filters = listOf(literal(size))).matchAllOrNull().orEmpty()
    .distinctBy { it.originalMethod.toString() }
    .sumOf { it.method.hookSizeReads(size, hook) }

private fun MutableMethod.hookSizeReads(size: Long, hook: String): Int {
    val code = implementation!!.instructions.toList()
    val held = registersHolding(size, wide = false)
    val results = code.indices.filter { index ->
        if (!code[index].readsSize()) return@filter false
        val holds = held[index]?.get((code[index] as FiveRegisterInstruction).registerD) ?: return@filter false
        if (holds == VALUE or OTHER) throw PatchException("$definingClass->$name reads size $size together with others")
        holds == VALUE && code.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT
    }.map { it + 1 }
    results.asReversed().forEach { result ->
        val register = (code[result] as OneRegisterInstruction).registerA
        addInstructions(
            result + 1,
            """
                invoke-static/range { v$register .. v$register }, $hook
                move-result v$register
            """,
        )
    }
    return results.size
}

private fun Instruction.readsSize(): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return opcode == Opcode.INVOKE_VIRTUAL && reference.name == "getDimensionPixelSize" &&
        reference.definingClass == "Landroid/content/res/Resources;"
}
