import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import java.util.BitSet

/**
 * Registers that inserted code at [index] must not overwrite: live on any path, exceptions included.
 *
 * Patches pick registers with morphe-patcher's findFreeRegister. This is the smoke tests' own backward liveness pass, so
 * they do not judge the patcher with the patcher. It can only return too many registers, never too few: a wide write
 * ends the life of its first half only. dexlib2's Opcode.name is the smali name ("return-object"), not the constant.
 */
fun Method.liveRegistersAt(index: Int): Set<Int> {
    val impl = implementation ?: throw PatchException("$definingClass->$name has no implementation")
    val insns = impl.instructions.toList()
    if (index !in insns.indices) throw PatchException("$definingClass->$name: no instruction $index")
    val offsets = IntArray(insns.size)
    var at = 0
    insns.forEachIndexed { i, insn -> offsets[i] = at; at += insn.codeUnits }
    val indexOf = HashMap<Int, Int>(insns.size * 2).apply { offsets.forEachIndexed { i, o -> put(o, i) } }
    fun target(from: Int, offset: Int) = indexOf[offsets[from] + offset]
        ?: throw PatchException("$definingClass->$name: branch from $from to an unknown offset")

    // try ranges as instruction indices -> handler indices
    val tries = impl.tryBlocks.map { block ->
        val start = block.startCodeAddress
        val end = start + block.codeUnitCount
        val covered = insns.indices.filter { offsets[it] in start until end }
        Triple(covered, end, block.exceptionHandlers.mapNotNull { indexOf[it.handlerCodeAddress] })
    }
    val handlersOf = Array(insns.size) { mutableSetOf<Int>() }
    tries.forEach { (covered, _, handlers) -> covered.forEach { handlersOf[it].addAll(handlers) } }
    // dexlib2 keeps a try's end label on the instruction it was on, so code inserted at the first
    // instruction after a try lands inside it: that try's handlers can see what the insert clobbers.
    val endingHere = tries.filter { it.second == offsets[index] }.flatMap { it.third }

    val normal = Array(insns.size) { i -> normalSuccessors(insns, i, ::target) }
    val uses = Array(insns.size) { readRegisters(insns[it]) }
    val defs = IntArray(insns.size) { writtenRegister(insns[it]) }

    val liveIn = Array(insns.size) { BitSet() }
    var changed = true
    while (changed) {
        changed = false
        for (i in insns.indices.reversed()) {
            val out = BitSet()
            normal[i].forEach { out.or(liveIn[it]) }
            if (defs[i] >= 0) out.clear(defs[i])
            if (insns[i].opcode.canThrow()) handlersOf[i].forEach { out.or(liveIn[it]) }
            out.or(uses[i])
            if (out != liveIn[i]) {
                liveIn[i] = out
                changed = true
            }
        }
    }
    val live = liveIn[index].clone() as BitSet
    (handlersOf[index] + endingHere).forEach { live.or(liveIn[it]) }
    return live.stream().toArray().toSet()
}

internal fun normalSuccessors(insns: List<Instruction>, i: Int, target: (Int, Int) -> Int): List<Int> {
    val op = insns[i].opcode
    val next = if (i + 1 < insns.size) listOf(i + 1) else emptyList()
    return when {
        op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32 ->
            listOf(target(i, (insns[i] as OffsetInstruction).codeOffset))
        op.name.startsWith("if-") -> next + target(i, (insns[i] as OffsetInstruction).codeOffset)
        op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH -> {
            val payloadIndex = target(i, (insns[i] as OffsetInstruction).codeOffset)
            val payload = insns[payloadIndex] as SwitchPayload
            next + payload.switchElements.map { target(i, it.offset) }
        }
        op.name.startsWith("return") || op == Opcode.THROW -> emptyList()
        op == Opcode.PACKED_SWITCH_PAYLOAD || op == Opcode.SPARSE_SWITCH_PAYLOAD ||
            op == Opcode.ARRAY_PAYLOAD -> emptyList()
        else -> next
    }
}

private fun registersOf(insn: Instruction): List<Int> = when (insn) {
    is RegisterRangeInstruction -> (insn.startRegister until insn.startRegister + insn.registerCount).toList()
    is FiveRegisterInstruction -> listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
        .take(insn.registerCount)
    is ThreeRegisterInstruction -> listOf(insn.registerA, insn.registerB, insn.registerC)
    is TwoRegisterInstruction -> listOf(insn.registerA, insn.registerB)
    is OneRegisterInstruction -> listOf(insn.registerA)
    else -> emptyList()
}

/** registerA when the instruction writes it without reading it first, else -1. */
private fun writtenRegister(insn: Instruction): Int {
    val op = insn.opcode
    if (!op.setsRegister() || insn !is OneRegisterInstruction) return -1
    if (op.name.endsWith("/2addr") || op == Opcode.CHECK_CAST) return -1 // read-modify-write
    return insn.registerA
}

private fun readRegisters(insn: Instruction): BitSet {
    val regs = registersOf(insn).toMutableList()
    val written = writtenRegister(insn)
    if (written >= 0) regs.removeAt(0) // registerA is listed first
    val wide = insn.opcode.name.let { "-wide" in it || "long" in it || "double" in it }
    return BitSet().apply {
        regs.forEach { set(it); if (wide) set(it + 1) }
        if (insn.opcode.setsWideRegister() && written < 0 && insn is OneRegisterInstruction) set(insn.registerA + 1)
    }
}
