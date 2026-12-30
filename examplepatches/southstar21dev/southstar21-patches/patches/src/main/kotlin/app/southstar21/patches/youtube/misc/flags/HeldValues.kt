package app.southstar21.patches.youtube.misc.flags

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

/** What a register can hold when an instruction is reached: the number looked for, anything else, or either. */
internal const val VALUE = 1
internal const val OTHER = 2

/**
 * What each register can hold before each instruction, told apart by whether it's [value] ([wide] for
 * a long, else an int), following every branch, switch and catch: in long methods an id is loaded far
 * from its call, with code for other cases written in between. Null for an instruction that is never reached.
 */
internal fun MutableMethod.registersHolding(value: Long, wide: Boolean): Array<IntArray?> {
    val implementation = implementation!!
    val code = implementation.instructions
    val before = arrayOfNulls<IntArray>(code.size)
    val open = ArrayDeque<Int>()

    fun reach(index: Int, registers: IntArray) {
        if (index >= code.size) return
        val known = before[index]
        if (known == null) {
            before[index] = registers.copyOf()
        } else {
            var changed = false
            registers.forEachIndexed { register, holds ->
                if (known[register] or holds != known[register]) {
                    known[register] = known[register] or holds
                    changed = true
                }
            }
            if (!changed) return
        }
        open += index
    }

    val catches = implementation.tryBlocks.map { block ->
        block.start.location.index until block.end.location.index to
            block.exceptionHandlers.map { it.handler.location.index }
    }

    val moves = if (wide) WIDE_MOVES else MOVES
    reach(0, IntArray(implementation.registerCount) { OTHER })
    while (open.isNotEmpty()) {
        val index = open.removeFirst()
        val instruction = code[index]
        val registers = before[index]!!.copyOf()
        catches.forEach { (range, handlers) -> if (index in range) handlers.forEach { reach(it, registers) } }

        if (instruction.opcode.setsRegister() && instruction is OneRegisterInstruction) {
            val to = instruction.registerA
            val holds = when {
                instruction is WideLiteralInstruction && instruction.opcode.setsWideRegister() == wide ->
                    if (instruction.wideLiteral == value) VALUE else OTHER

                instruction.opcode in moves -> registers[(instruction as TwoRegisterInstruction).registerB]

                else -> OTHER
            }
            // Writing the second half of a number ends it too.
            if (wide && to > 0) registers[to - 1] = OTHER
            registers[to] = holds
            if (instruction.opcode.setsWideRegister()) registers[to + 1] = OTHER
        }

        if (instruction is BuilderOffsetInstruction) {
            val target = instruction.target.location.index
            val payload = code[target]
            if (payload is BuilderSwitchPayload) {
                payload.switchElements.forEach { reach(it.target.location.index, registers) }
            } else if (instruction.opcode != Opcode.FILL_ARRAY_DATA) {
                reach(target, registers)
            }
        }
        if (instruction.opcode.canContinue()) reach(index + 1, registers)
    }
    return before
}

private val WIDE_MOVES = setOf(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16)
private val MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)
