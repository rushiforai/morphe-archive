package app.aqua.patches.messenger

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload

/**
 * Computes the instruction index that a branch/goto instruction at [at] jumps to,
 * or `-1` if [at] is not an offset branch instruction or its target cannot be resolved.
 */
internal fun List<Instruction>.branchTarget(at: Int): Int {
    val insn = getOrNull(at) as? OffsetInstruction ?: return -1
    if (insn.opcode == Opcode.FILL_ARRAY_DATA ||
        insn.opcode == Opcode.PACKED_SWITCH ||
        insn.opcode == Opcode.SPARSE_SWITCH
    ) {
        return -1
    }
    val addresses = runningFold(0) { addr, i -> addr + i.codeUnits }
    val targetAddr = addresses[at] + insn.codeOffset
    return indices.firstOrNull { addresses[it] == targetAddr } ?: -1
}

/**
 * Returns the set of instruction indices that can be jumped to by branches, switches,
 * or exception handlers inside this method.
 */
internal fun Method.jumpTargets(branches: Boolean = true): Set<Int> {
    val impl = implementation ?: return emptySet()
    val code = impl.instructions.toList()
    if (code.isEmpty()) return emptySet()

    val addresses = code.runningFold(0) { addr, insn -> addr + insn.codeUnits }
    val indexAt = code.indices.associateBy { addresses[it] }
    val targets = hashSetOf<Int>()

    code.forEachIndexed { i, insn ->
        if (insn !is OffsetInstruction || insn.opcode == Opcode.FILL_ARRAY_DATA) return@forEachIndexed
        val landing = addresses[i] + insn.codeOffset
        if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
            val payload = indexAt[landing]?.let(code::get) as? SwitchPayload
            payload?.switchElements?.forEach { elem ->
                indexAt[addresses[i] + elem.offset]?.let(targets::add)
            }
        } else if (branches) {
            indexAt[landing]?.let(targets::add)
        }
    }

    impl.tryBlocks.forEach { block ->
        block.exceptionHandlers.forEach { handler ->
            indexAt[handler.handlerCodeAddress]?.let(targets::add)
        }
    }

    return targets
}
