package app.template.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.FreeRegisterProvider
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getFreeRegisterProvider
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
import java.util.logging.Logger

/*
 * Exception-aware free registers (2026-12-18).
 *
 * morphe-patcher 2.3.0's findFreeRegister / getFreeRegisterProvider walk the normal control flow
 * only (their bytecode references no try block or handler). A register that is dead on that path
 * can still be read by a catch handler covering the insertion point, so a hook that writes it
 * changes behaviour only when an exception is thrown, which no smoke test exercises.
 *
 * [liveRegistersAt] computes classic backward liveness over normal AND exceptional edges, plus
 * the live-in registers of every handler whose try range covers the insertion point (the inserted
 * code may itself throw there). The checked variants exclude that set and log when the patcher's
 * own pick would have been live, so a changed choice is visible in the patch log.
 * dexlib2's Opcode.name is the smali name ("return-object", "if-eqz", "add-int/2addr"), not the enum
 * constant name: match on that.
 * Conservative on purpose: wide reads/writes mark both halves live and a wide write kills only
 * its first register, so the set can only be too large, never too small.
 */

private val logger = Logger.getLogger("app.template.patches.shared.FreeRegisters")

/** Registers that inserted code at [index] must not overwrite: live on any path, exceptions included. */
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
    lastWitness = { reg -> witness(insns, normal, handlersOf, uses, defs, index, reg, endingHere) }
    return live.stream().toArray().toSet()
}

/** Explains the last [liveRegistersAt] result for one register (used in the warning only). */
private var lastWitness: ((Int) -> String)? = null

/** First read of [reg] reachable from [start] before a write, with the path that leads there. */
private fun witness(
    insns: List<Instruction>, normal: Array<List<Int>>, handlersOf: Array<MutableSet<Int>>,
    uses: Array<BitSet>, defs: IntArray, start: Int, reg: Int, extraHandlers: List<Int>,
): String {
    val from = HashMap<Int, Int>()
    val viaException = HashSet<Int>()
    val todo = ArrayDeque<Int>()
    fun push(next: Int, prev: Int, exceptional: Boolean) {
        if (next in from) return
        from[next] = prev
        if (exceptional || prev in viaException) viaException.add(next)
        todo.add(next)
    }
    from[start] = -1
    todo.add(start)
    (handlersOf[start] + extraHandlers).forEach { push(it, start, true) }
    while (todo.isNotEmpty()) {
        val i = todo.removeFirst()
        if (uses[i][reg]) {
            val path = generateSequence(i) { from[it]?.takeIf { p -> p >= 0 } }.toList().reversed()
            val shown = (if (path.size > 12) path.take(4) + listOf(-2) + path.takeLast(7) else path)
                .joinToString(" > ") { if (it == -2) "..." else "#$it ${describe(insns[it])}" }
            return "read by #$i ${if (i in viaException) "via an exception edge" else "on the normal path"}: $shown"
        }
        if (defs[i] == reg) continue
        normal[i].forEach { push(it, i, false) }
        if (insns[i].opcode.canThrow()) handlersOf[i].forEach { push(it, i, true) }
    }
    return "kept live by a wide pair"
}

private fun describe(insn: Instruction) = insn.opcode.name + " " + registersOf(insn).joinToString(",") { "v$it" }

/**
 * [findFreeRegister] that also avoids registers live in catch handlers (see file comment).
 * Logs when the patcher's own choice was unsafe, so a re-anchored build that hits it is visible.
 */
fun Method.findFreeRegisterChecked(index: Int, vararg exclude: Int): Int {
    val unsafe = liveRegistersAt(index)
    val plain = findFreeRegister(index, *exclude)
    if (plain !in unsafe) return plain
    val safe = findFreeRegister(index, *(exclude.toSet() + unsafe).toIntArray())
    logger.warning("$definingClass->$name@$index: v$plain is live (${lastWitness?.invoke(plain)}), using v$safe")
    return safe
}

/**
 * [getFreeRegisterProvider] that also avoids registers live in catch handlers. The live set is always
 * excluded, whatever width the caller asks for (getFreeRegister4Bit can pick other registers than the
 * look-ahead); the look-ahead only decides whether to log that the patcher's own picks were unsafe.
 */
fun Method.freeRegisterProviderChecked(index: Int, count: Int, exclude: List<Int> = emptyList()): FreeRegisterProvider {
    val unsafe = liveRegistersAt(index)
    val clash = getFreeRegisterProvider(index, count, exclude).getAllocatedFreeRegistersPeek(count).filter { it in unsafe }
    if (clash.isNotEmpty()) {
        logger.warning("$definingClass->$name@$index: ${clash.joinToString { "v$it (${lastWitness?.invoke(it)})" }} live, excluded")
    }
    return getFreeRegisterProvider(index, count, (exclude.toSet() + unsafe).toList())
}

/** The registers a fresh provider would hand out first, without consuming the caller's provider. */
private fun FreeRegisterProvider.getAllocatedFreeRegistersPeek(count: Int): List<Int> =
    List(count.coerceAtMost(availableCount())) { getFreeRegister() }

private fun normalSuccessors(insns: List<Instruction>, i: Int, target: (Int, Int) -> Int): List<Int> {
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
