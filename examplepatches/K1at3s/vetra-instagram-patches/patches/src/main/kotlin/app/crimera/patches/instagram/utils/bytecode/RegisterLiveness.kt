/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.utils.bytecode

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.BitSet

/** Every register an instruction names, in operand order, whether it reads or writes it. */
internal fun Instruction.namedRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction ->
        listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

/**
 * Computes which registers are live on entry to each instruction over the full control-flow graph
 * (branches, switches, and exception handlers).
 */
internal class RegisterLiveness private constructor(private val liveIn: Array<BitSet>) {
    fun liveInto(index: Int): Set<Int> {
        val bits = liveIn[index]
        val registers = mutableSetOf<Int>()
        var register = bits.nextSetBit(0)
        while (register >= 0) {
            registers += register
            register = bits.nextSetBit(register + 1)
        }
        return registers
    }

    companion object {
        fun of(method: Method): RegisterLiveness {
            val flow = ControlFlow.of(method)
            val instructions = flow.instructions
            val count = instructions.size
            val use = Array(count) { BitSet() }
            val def = Array(count) { BitSet() }
            for (index in 0 until count) {
                val instruction = instructions[index]
                val opcode = instruction.opcode
                val name = opcode.name.lowercase()
                val wide = "wide" in name || "long" in name || "double" in name
                val twoAddress = name.endsWith("/2addr") || name.endsWith("_2addr")
                val plainWrite = opcode.setsRegister() && !twoAddress && opcode != Opcode.CHECK_CAST
                instruction.namedRegisters().forEachIndexed { position, register ->
                    if (position == 0 && opcode.setsRegister()) {
                        def[index].set(register)
                        if (opcode.setsWideRegister()) def[index].set(register + 1)
                        if (plainWrite) return@forEachIndexed
                    }
                    use[index].set(register)
                    if (wide) use[index].set(register + 1)
                }
            }

            val liveIn = Array(count) { BitSet() }
            var changed = true
            while (changed) {
                changed = false
                for (index in count - 1 downTo 0) {
                    val live = BitSet()
                    flow.normal[index].forEach { live.or(liveIn[it]) }
                    live.andNot(def[index])
                    flow.exceptional[index].forEach { live.or(liveIn[it]) }
                    live.or(use[index])
                    if (live != liveIn[index]) {
                        liveIn[index] = live
                        changed = true
                    }
                }
            }
            return RegisterLiveness(liveIn)
        }
    }
}

/**
 * Method control-flow graph separating normal successors and exception handlers.
 */
internal class ControlFlow private constructor(
    val instructions: List<Instruction>,
    val normal: Array<List<Int>>,
    val exceptional: Array<List<Int>>,
) {
    companion object {
        private val payloadOpcodes = setOf(
            Opcode.PACKED_SWITCH_PAYLOAD, Opcode.SPARSE_SWITCH_PAYLOAD, Opcode.ARRAY_PAYLOAD,
        )
        private val switchOpcodes = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)

        fun of(method: Method): ControlFlow {
            val implementation = requireNotNull(method.implementation) { "Method has no implementation: $method" }
            val instructions = implementation.instructions.toList()
            val count = instructions.size
            val address = IntArray(count + 1)
            val indexAt = HashMap<Int, Int>(count * 2)
            for (index in 0 until count) {
                indexAt[address[index]] = index
                address[index + 1] = address[index] + instructions[index].codeUnits
            }
            fun target(from: Int, offset: Int): Int = indexAt[address[from] + offset]
                ?: throw IllegalArgumentException(
                    "A branch at instruction $from of $method lands between instructions.",
                )

            val normal = Array(count) { mutableListOf<Int>() }
            for (index in 0 until count) {
                val instruction = instructions[index]
                val opcode = instruction.opcode
                val out = normal[index]
                when {
                    opcode in payloadOpcodes -> {}
                    opcode in switchOpcodes -> {
                        val payload = instructions[target(index, (instruction as OffsetInstruction).codeOffset)]
                            as SwitchPayload
                        payload.switchElements.forEach { out += target(index, it.offset) }
                        if (index + 1 < count) out += index + 1
                    }
                    opcode == Opcode.FILL_ARRAY_DATA -> if (index + 1 < count) out += index + 1
                    instruction is OffsetInstruction -> {
                        out += target(index, instruction.codeOffset)
                        if (opcode.canContinue() && index + 1 < count) out += index + 1
                    }
                    opcode.canContinue() -> if (index + 1 < count) out += index + 1
                }
            }
            val exceptional = Array(count) { mutableListOf<Int>() }
            implementation.tryBlocks.forEach { tryBlock ->
                val start = tryBlock.startCodeAddress
                val end = start + tryBlock.codeUnitCount
                val handlers = tryBlock.exceptionHandlers.map { handler ->
                    indexAt[handler.handlerCodeAddress] ?: throw IllegalArgumentException(
                        "A handler of $method starts between instructions.",
                    )
                }
                for (index in 0 until count) {
                    if (address[index] >= start && address[index] < end) exceptional[index] += handlers
                }
            }
            return ControlFlow(instructions, Array(count) { normal[it] }, Array(count) { exceptional[it] })
        }
    }
}

private fun readsRegister(instruction: Instruction, register: Int): Boolean {
    val opcode = instruction.opcode
    val name = opcode.name.lowercase()
    val wide = "wide" in name || "long" in name || "double" in name
    val twoAddress = name.endsWith("/2addr") || name.endsWith("_2addr")
    val plainWrite = opcode.setsRegister() && !twoAddress && opcode != Opcode.CHECK_CAST
    instruction.namedRegisters().forEachIndexed { position, named ->
        if (position == 0 && plainWrite) return@forEachIndexed
        if (named == register || (wide && named + 1 == register)) return true
    }
    return false
}

private fun writesRegister(instruction: Instruction, register: Int): Boolean {
    val opcode = instruction.opcode
    if (!opcode.setsRegister()) return false
    val destination = (instruction as? OneRegisterInstruction)?.registerA ?: return false
    return destination == register || (opcode.setsWideRegister() && destination + 1 == register)
}

internal fun Method.literalReads(index: Int): List<Int> {
    val flow = ControlFlow.of(this)
    val definition = flow.instructions[index]
    require(definition.opcode.setsRegister() && !definition.opcode.setsWideRegister()) {
        "Instruction $index of $this does not write a single register."
    }
    return flow.readsFrom(flow.normal[index], (definition as OneRegisterInstruction).registerA)
}

internal fun Method.readsAfter(index: Int, register: Int): List<Int> {
    val flow = ControlFlow.of(this)
    return flow.readsFrom(flow.normal[index] + flow.exceptional[index], register)
}

internal fun Method.entryReads(register: Int): List<Int> {
    val flow = ControlFlow.of(this)
    return if (flow.instructions.isEmpty()) emptyList() else flow.readsFrom(listOf(0), register)
}

private fun ControlFlow.readsFrom(starts: List<Int>, register: Int): List<Int> {
    val reads = sortedSetOf<Int>()
    val seen = BitSet()
    val pending = ArrayDeque<Int>()
    fun enqueue(successors: List<Int>) = successors.forEach { if (!seen[it]) { seen.set(it); pending += it } }
    enqueue(starts)
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        val instruction = instructions[at]
        if (readsRegister(instruction, register)) reads += at
        enqueue(exceptional[at])
        if (!writesRegister(instruction, register)) enqueue(normal[at])
    }
    return reads.toList()
}

internal fun Method.readsRegisterAsFloat(index: Int, register: Int): Boolean {
    val instruction = implementation!!.instructions.elementAt(index)
    val registers = instruction.namedRegisters()
    return when (instruction.opcode) {
        Opcode.CMPL_FLOAT, Opcode.CMPG_FLOAT,
        Opcode.ADD_FLOAT, Opcode.SUB_FLOAT, Opcode.MUL_FLOAT, Opcode.DIV_FLOAT, Opcode.REM_FLOAT,
        Opcode.ADD_FLOAT_2ADDR, Opcode.SUB_FLOAT_2ADDR, Opcode.MUL_FLOAT_2ADDR,
        Opcode.DIV_FLOAT_2ADDR, Opcode.REM_FLOAT_2ADDR,
        Opcode.NEG_FLOAT, Opcode.FLOAT_TO_INT, Opcode.FLOAT_TO_LONG, Opcode.FLOAT_TO_DOUBLE,
        -> register in registers
        Opcode.IPUT, Opcode.SPUT -> {
            val field = (instruction as ReferenceInstruction).reference as FieldReference
            (instruction as OneRegisterInstruction).registerA == register &&
                (instruction !is TwoRegisterInstruction || instruction.registerB != register) &&
                field.type == "F"
        }
        Opcode.RETURN -> returnType == "F" && (instruction as OneRegisterInstruction).registerA == register
        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_SUPER, Opcode.INVOKE_DIRECT, Opcode.INVOKE_STATIC,
        Opcode.INVOKE_INTERFACE, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_SUPER_RANGE,
        Opcode.INVOKE_DIRECT_RANGE, Opcode.INVOKE_STATIC_RANGE, Opcode.INVOKE_INTERFACE_RANGE,
        -> {
            val reference = (instruction as ReferenceInstruction).reference as MethodReference
            val slots = mutableListOf<String>()
            if (instruction.opcode != Opcode.INVOKE_STATIC && instruction.opcode != Opcode.INVOKE_STATIC_RANGE) {
                slots += reference.definingClass
            }
            reference.parameterTypes.forEach { type ->
                slots += type.toString()
                if (type == "J" || type == "D") slots += "$type (upper half)"
            }
            registers.contains(register) &&
                registers.withIndex().all { (slot, named) -> named != register || slots.getOrNull(slot) == "F" }
        }
        else -> false
    }
}

internal fun reachingWrites(method: Method, code: List<Instruction>, register: Int, at: Int): Set<Int> {
    val flow = ControlFlow.of(method)
    val written = code.map { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == register }
    val into = arrayOfNulls<MutableSet<Int>>(code.size)
    into[0] = mutableSetOf(-1)
    val pending = ArrayDeque(listOf(0))
    while (pending.isNotEmpty()) {
        val index = pending.removeFirst()
        val state = into[index]!!
        val out: Set<Int> = if (written[index]) setOf(index) else state
        for (next in flow.normal[index] + flow.exceptional[index]) {
            val target = into[next] ?: mutableSetOf<Int>().also { into[next] = it }
            if (target.addAll(out)) pending.addLast(next)
        }
    }
    val reaching = into[at] ?: return emptySet()
    return if (-1 in reaching) emptySet() else reaching
}
