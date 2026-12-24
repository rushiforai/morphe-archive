package id.ikuradachi.patches.crunchyroll.shared

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

internal fun computeLiveInRegisters(
    instructions: List<BuilderInstruction>,
    fromIndex: Int,
): Set<Int> {
    val size = instructions.size
    check(fromIndex in 0 until size) { "Invalid liveness start index $fromIndex/$size" }
    val liveIn = Array(size) { mutableSetOf<Int>() }
    val uses = Array(size) { mutableSetOf<Int>() }
    val defs = Array(size) { mutableSetOf<Int>() }
    val succs = Array(size) { emptyList<Int>() }

    for (i in 0 until size) {
        val instr = instructions[i]
        val op = instr.opcode
        val opName = (op as Enum<*>).name
        val u = uses[i]
        val d = defs[i]

        when (instr) {
            is FiveRegisterInstruction -> {
                val regs = intArrayOf(
                    instr.registerC,
                    instr.registerD,
                    instr.registerE,
                    instr.registerF,
                    instr.registerG,
                )
                for (r in 0 until instr.registerCount) u += regs[r]
            }
            is RegisterRangeInstruction -> {
                for (r in instr.startRegister until instr.startRegister + instr.registerCount) u += r
            }
            is ThreeRegisterInstruction -> {
                if (op.setsRegister()) {
                    d += instr.registerA
                    if (op.setsWideRegister()) d += instr.registerA + 1
                    u += instr.registerB
                    u += instr.registerC
                    if (op == Opcode.SHL_LONG || op == Opcode.SHR_LONG || op == Opcode.USHR_LONG) {
                        u += instr.registerB + 1
                    } else if (opName.endsWith("_LONG") || opName.endsWith("_DOUBLE") || op == Opcode.CMP_LONG) {
                        u += instr.registerB + 1
                        u += instr.registerC + 1
                    }
                } else {
                    u += instr.registerA
                    if (op == Opcode.APUT_WIDE) u += instr.registerA + 1
                    u += instr.registerB
                    u += instr.registerC
                }
            }
            is TwoRegisterInstruction -> {
                if (op.setsRegister()) {
                    if (opName.endsWith("_2ADDR")) {
                        u += instr.registerA
                        u += instr.registerB
                        if (op.setsWideRegister()) {
                            u += instr.registerA + 1
                            if (op != Opcode.SHL_LONG_2ADDR &&
                                op != Opcode.SHR_LONG_2ADDR &&
                                op != Opcode.USHR_LONG_2ADDR
                            ) {
                                u += instr.registerB + 1
                            }
                        }
                    } else {
                        u += instr.registerB
                        if (op == Opcode.MOVE_WIDE ||
                            op == Opcode.MOVE_WIDE_FROM16 ||
                            op == Opcode.MOVE_WIDE_16 ||
                            opName.startsWith("LONG_TO_") ||
                            opName.startsWith("DOUBLE_TO_") ||
                            op == Opcode.NEG_LONG ||
                            op == Opcode.NOT_LONG ||
                            op == Opcode.NEG_DOUBLE
                        ) {
                            u += instr.registerB + 1
                        }
                    }
                    d += instr.registerA
                    if (op.setsWideRegister()) d += instr.registerA + 1
                } else {
                    u += instr.registerA
                    if (op == Opcode.IPUT_WIDE) u += instr.registerA + 1
                    u += instr.registerB
                }
            }
            is OneRegisterInstruction -> {
                if (op == Opcode.CHECK_CAST) {
                    u += instr.registerA
                    d += instr.registerA
                } else if (op.setsRegister()) {
                    d += instr.registerA
                    if (op.setsWideRegister()) d += instr.registerA + 1
                } else {
                    u += instr.registerA
                    if (op == Opcode.RETURN_WIDE || op == Opcode.SPUT_WIDE) u += instr.registerA + 1
                }
            }
        }

        succs[i] = when {
            op == Opcode.RETURN_VOID ||
                op == Opcode.RETURN ||
                op == Opcode.RETURN_WIDE ||
                op == Opcode.RETURN_OBJECT ||
                op == Opcode.THROW -> emptyList()
            op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32 ->
                listOf((instr as BuilderOffsetInstruction).target.location.index)
            op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH -> {
                val payload = (instr as BuilderOffsetInstruction).target.location.instruction as? BuilderSwitchPayload
                buildList {
                    if (i + 1 < size) add(i + 1)
                    payload?.switchElements?.forEach { add(it.target.location.index) }
                }
            }
            op == Opcode.FILL_ARRAY_DATA ->
                listOfNotNull((i + 1).takeIf { it < size })
            instr is BuilderOffsetInstruction ->
                listOfNotNull((i + 1).takeIf { it < size }, instr.target.location.index)
            else -> listOfNotNull((i + 1).takeIf { it < size })
        }
    }

    var changed = true
    while (changed) {
        changed = false
        for (i in (size - 1) downTo 0) {
            val newLive = mutableSetOf<Int>()
            for (s in succs[i]) newLive += liveIn[s]
            newLive -= defs[i]
            newLive += uses[i]
            if (newLive != liveIn[i]) {
                liveIn[i] = newLive
                changed = true
            }
        }
    }

    return liveIn[fromIndex]
}

internal fun findFreeLowRegister(
    instructions: List<BuilderInstruction>,
    fromIndex: Int,
    localRegisterLimit: Int,
    protectedRegs: Set<Int> = emptySet(),
): Int {
    val liveAtEntry = computeLiveInRegisters(instructions, fromIndex)
    return (0 until minOf(localRegisterLimit, 16)).firstOrNull {
        it !in liveAtEntry && it !in protectedRegs
    } ?: error("No free 4-bit register available (limit=$localRegisterLimit, live=$liveAtEntry)")
}

internal fun findFreeScratchPair(
    instructions: List<BuilderInstruction>,
    fromIndex: Int,
    registerCount: Int,
    protectedRegs: Set<Int>,
    deadBeforeOverwrite: Set<Int> = emptySet(),
): Pair<Int, Int> {
    val liveAtEntry = computeLiveInRegisters(instructions, fromIndex)
    val liveOverwriteConflicts = deadBeforeOverwrite.filter { it in liveAtEntry }
    check(liveOverwriteConflicts.isEmpty()) {
        "Registers $liveOverwriteConflicts are still live at index $fromIndex and cannot be overwritten (live=$liveAtEntry)"
    }
    val maxReg = minOf(registerCount - 1, 15)
    for (r in 0 until maxReg) {
        if (r !in liveAtEntry &&
            (r + 1) !in liveAtEntry &&
            r !in protectedRegs &&
            (r + 1) !in protectedRegs
        ) {
            return r to (r + 1)
        }
    }
    error("No free adjacent scratch register pair available (registerCount=$registerCount, live=$liveAtEntry)")
}
