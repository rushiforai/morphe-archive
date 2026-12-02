package id.ikuradachi.patches.crunchyroll.player.keepawake

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import id.ikuradachi.patches.crunchyroll.shared.Constants.COMPATIBILITY_CRUNCHYROLL

@Suppress("unused")
val keepScreenAwakePatch = bytecodePatch(
    name = "Keep screen awake",
    description = "Keeps the screen awake while media playback is active.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRUNCHYROLL)
    category("Player")

    execute {
        val listenerMatch = PlayerEventListenerOnPlayWhenReadyChangedFingerprint.matchAll(1..1).single()
        val method = listenerMatch.method
        val implementation = requireNotNull(method.implementation) {
            "Missing implementation for PlayerEventListener.onPlayWhenReadyChanged"
        }
        val instructions = implementation.instructions

        val isPlayingMatch = listenerMatch.instructionMatches[1]
        val playerReg = isPlayingMatch.getInstruction<FiveRegisterInstruction>().registerC
        val basePlayerClass = isPlayingMatch.getMethodCalled().definingClass

        val basePlayerMatch = createBasePlayerIsPlayingFingerprint(basePlayerClass).matchAll(1..1).single()
        val getPlaybackStateMatch = basePlayerMatch.instructionMatches[0]
        val getPlaybackStateOpcode = getPlaybackStateMatch.instruction.opcode
        check(
            getPlaybackStateOpcode == Opcode.INVOKE_VIRTUAL ||
                getPlaybackStateOpcode == Opcode.INVOKE_INTERFACE,
        ) {
            "Unexpected invoke opcode for getPlaybackState: $getPlaybackStateOpcode"
        }
        val invokePlaybackStateOp = if (getPlaybackStateOpcode == Opcode.INVOKE_INTERFACE) {
            "invoke-interface"
        } else {
            "invoke-virtual"
        }
        val getPlaybackStateMethod = getPlaybackStateMatch.getMethodCalled()

        val playerViewMatch = listenerMatch.instructionMatches[2]
        val playerViewGetIdx = playerViewMatch.index
        val playerViewReg = playerViewMatch.getInstruction<TwoRegisterInstruction>().registerA

        val setKeepScreenOnMatch = listenerMatch.instructionMatches[3]
        val setKeepScreenOnIdx = setKeepScreenOnMatch.index
        val setKeepScreenOnInstr = setKeepScreenOnMatch.getInstruction<FiveRegisterInstruction>()
        check(setKeepScreenOnInstr.registerCount == 2 && setKeepScreenOnInstr.registerC == playerViewReg) {
            "Unexpected setKeepScreenOn call arguments in onPlayWhenReadyChanged"
        }
        val keepOnReg = setKeepScreenOnInstr.registerD

        check(
            playerReg in 0..15 &&
                playerViewReg in 0..15 &&
                keepOnReg in 0..15 &&
                setOf(playerReg, playerViewReg, keepOnReg).size == 3,
        ) {
            "Registers invalid or colliding: player=v$playerReg, view=v$playerViewReg, keepOn=v$keepOnReg"
        }

        val ifEqzIdx = playerViewGetIdx + 1
        val startIdx = playerViewGetIdx + 2
        check(startIdx < setKeepScreenOnIdx) {
            "Unexpected keep-screen-on block layout ($startIdx >= $setKeepScreenOnIdx)"
        }
        val ifEqzInstr = instructions[ifEqzIdx]
        check(
            ifEqzInstr.opcode == Opcode.IF_EQZ &&
                (ifEqzInstr as OneRegisterInstruction).registerA == playerViewReg,
        ) {
            "Expected PlayerView null guard at index $ifEqzIdx"
        }
        check(instructions[startIdx].location.labels.isEmpty()) {
            "Unexpected branch label on replaced keep-screen-on entry at index $startIdx"
        }
        for (i in instructions.indices) {
            if (i in startIdx until setKeepScreenOnIdx) continue
            val instr = instructions[i]
            if (instr is BuilderOffsetInstruction) {
                val targetIdx = instr.target.location.index
                check(targetIdx !in startIdx..setKeepScreenOnIdx) {
                    "Unexpected external branch from $i to $targetIdx in onPlayWhenReadyChanged"
                }
            }
        }
        for (i in (isPlayingMatch.index + 1) until setKeepScreenOnIdx) {
            val instr = instructions[i]
            val op = instr.opcode
            if (op.setsRegister() && instr is OneRegisterInstruction) {
                check(
                    instr.registerA != playerReg &&
                        (!op.setsWideRegister() || instr.registerA + 1 != playerReg),
                ) {
                    "Player register v$playerReg overwritten at index $i before setKeepScreenOn"
                }
            }
        }

        val paramRegCount = 1 + method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
        val localRegisterLimit = implementation.registerCount - paramRegCount
        val cmpReg = findFreeLowRegister(
            instructions = instructions,
            fromIndex = setKeepScreenOnIdx + 1,
            localRegisterLimit = localRegisterLimit,
            protectedRegs = setOf(playerReg, playerViewReg, keepOnReg),
        )

        val setKeepScreenOnInstrObj = instructions[setKeepScreenOnIdx]
        method.addInstructionsWithLabels(
            setKeepScreenOnIdx,
            """
                if-eqz p1, :keep_off
                $invokePlaybackStateOp {v$playerReg}, $getPlaybackStateMethod
                move-result v$keepOnReg
                const/4 v$cmpReg, 0x1
                if-eq v$keepOnReg, v$cmpReg, :keep_off
                const/4 v$cmpReg, 0x4
                if-eq v$keepOnReg, v$cmpReg, :keep_off
                const/4 v$keepOnReg, 0x1
                goto :apply_keep_screen_on
                :keep_off
                const/4 v$keepOnReg, 0x0
            """.trimIndent(),
            ExternalLabel("apply_keep_screen_on", setKeepScreenOnInstrObj),
        )
        method.removeInstructions(startIdx, setKeepScreenOnIdx - startIdx)
    }
}

private fun findFreeLowRegister(
    instructions: List<BuilderInstruction>,
    fromIndex: Int,
    localRegisterLimit: Int,
    protectedRegs: Set<Int>,
): Int {
    val size = instructions.size
    check(fromIndex < size) { "Invalid liveness start index $fromIndex/$size" }
    val liveIn = Array(size) { mutableSetOf<Int>() }
    val uses = Array(size) { mutableSetOf<Int>() }
    val defs = Array(size) { mutableSetOf<Int>() }
    val succs = Array(size) { emptyList<Int>() }

    for (i in fromIndex until size) {
        val instr = instructions[i]
        val op = instr.opcode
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
                    if (op.name.contains("_LONG") || op.name.contains("_DOUBLE") || op == Opcode.CMP_LONG) {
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
                    if (op.name.endsWith("_2ADDR")) {
                        u += instr.registerA
                        u += instr.registerB
                        if (op.setsWideRegister()) {
                            u += instr.registerA + 1
                            u += instr.registerB + 1
                        }
                    } else {
                        u += instr.registerB
                        if (op == Opcode.MOVE_WIDE ||
                            op == Opcode.MOVE_WIDE_FROM16 ||
                            op == Opcode.MOVE_WIDE_16 ||
                            op.name.startsWith("LONG_TO_") ||
                            op.name.startsWith("DOUBLE_TO_") ||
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
            op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32 -> {
                val target = (instr as BuilderOffsetInstruction).target.location.index
                check(target >= fromIndex) { "Unexpected backward branch from $i to $target" }
                listOf(target)
            }
            instr is BuilderOffsetInstruction -> {
                val target = instr.target.location.index
                check(target >= fromIndex) { "Unexpected backward branch from $i to $target" }
                listOfNotNull((i + 1).takeIf { it < size }, target)
            }
            else -> listOfNotNull((i + 1).takeIf { it < size })
        }
    }

    var changed = true
    while (changed) {
        changed = false
        for (i in (size - 1) downTo fromIndex) {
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

    val liveAtEntry = liveIn[fromIndex]
    return (0 until minOf(localRegisterLimit, 16)).firstOrNull {
        it !in liveAtEntry && it !in protectedRegs
    } ?: error("No free 4-bit comparison register available (live=$liveAtEntry)")
}
