package app.hushmessenger.patches.controls

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload

/*
 * Register and control-flow facts the hook checks share. Dalvik keeps a long or a double in a register pair, so an
 * instruction that writes vN wide (move-wide, add-long, int-to-long, iget-wide...) overwrites vN+1 as well. A check that
 * compares registerA alone misses that and can prove a shape that no longer holds, so every check that asks whether a
 * register was written asks it here.
 */

/** Whether this instruction leaves a new value in [register], as its own register or as the high half of a wide pair. */
internal fun Instruction.writesRegister(register: Int): Boolean {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return false
    return registerA == register || (opcode.setsWideRegister() && registerA + 1 == register)
}

/** The registers this instruction writes: none, one, or a wide pair. */
internal fun Instruction.writtenRegisters(): List<Int> {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return emptyList()
    return if (opcode.setsWideRegister()) listOf(registerA, registerA + 1) else listOf(registerA)
}

/** The registers an invoke passes, in order, wide arguments as both halves; empty for any other instruction. */
internal fun Instruction.invokeArgs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/**
 * Instruction indexes a branch, a switch case or a catch handler can land on. With [branches] false, only the switch
 * cases and catch handlers, for a check that already counts the plain branches itself.
 */
internal fun Method.jumpTargets(branches: Boolean = true): Set<Int> {
    val code = implementation!!.instructions.toList()
    val addresses = IntArray(code.size + 1)
    for (i in code.indices) addresses[i + 1] = addresses[i] + code[i].codeUnits
    val indexAt = code.indices.associateBy { addresses[it] }
    val targets = mutableSetOf<Int>()
    code.forEachIndexed { i, instruction ->
        if (instruction !is OffsetInstruction) return@forEachIndexed
        val landing = addresses[i] + instruction.codeOffset
        if (instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH) {
            // Case offsets count from the switch instruction, not from its payload.
            (indexAt[landing]?.let(code::get) as? SwitchPayload)?.switchElements
                ?.forEach { case -> indexAt[addresses[i] + case.offset]?.let(targets::add) }
        } else if (branches) indexAt[landing]?.let(targets::add)
    }
    implementation!!.tryBlocks.forEach { block ->
        block.exceptionHandlers.forEach { handler -> indexAt[handler.handlerCodeAddress]?.let(targets::add) }
    }
    return targets
}

/**
 * Puts [new] in [old]'s place. MutableMethod.implementation has no setter, so a rebuilt method replaces the old one, and
 * the class keeps its methods in two indexes that both have to change.
 */
internal fun MutableClass.replaceDirectMethod(old: MutableMethod, new: MutableMethod) {
    methods.remove(old)
    directMethods.remove(old)
    methods.add(new)
    directMethods.add(new)
}
