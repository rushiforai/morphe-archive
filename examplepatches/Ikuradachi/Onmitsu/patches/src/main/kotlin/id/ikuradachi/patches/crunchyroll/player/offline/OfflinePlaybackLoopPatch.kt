package id.ikuradachi.patches.crunchyroll.player.offline

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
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

private const val PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY = 3
private const val PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM = 5

@Suppress("unused")
val offlinePlaybackLoopPatch = bytecodePatch(
    name = "Fix offline playback loop",
    description = "Fixes infinite retry, state desync, and cellular pause loops during offline playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRUNCHYROLL)
    category("Player")

    execute {
        // Target 1: Refresh retry cooldown timestamp on every recoverable player error
        // instead of skipping updates when a previous timestamp has expired.
        val errorMatch = PlaybackExceptionHandlerOnPlayerErrorFingerprint.matchAll(1..1).single()
        val errorMethod = errorMatch.method
        val errorImpl = requireNotNull(errorMethod.implementation) {
            "Missing implementation for PlaybackExceptionHandler.onPlayerError"
        }
        val igetLongReg = errorMatch.instructionMatches[3]
            .getInstruction<TwoRegisterInstruction>()
            .registerA
        val ifNezMatch = errorMatch.instructionMatches[4]
        val ifNezIdx = ifNezMatch.index
        val ifNezInstr = ifNezMatch.getInstruction<OneRegisterInstruction>()
        check(ifNezInstr.registerA == igetLongReg) {
            "Unexpected register on PlaybackExceptionHandler retry guard: v${ifNezInstr.registerA} != v$igetLongReg"
        }
        check(errorImpl.instructions[ifNezIdx].location.labels.isEmpty()) {
            "Unexpected branch label on PlaybackExceptionHandler retry guard at index $ifNezIdx"
        }
        errorMethod.removeInstruction(ifNezIdx)

        // Resolve player/state/metadata descriptors before mutating onPlayWhenReadyChanged.
        val listenerMatch = PlayerEventListenerOnPlayWhenReadyChangedFingerprint.matchAll(1..1).single()
        val listenerMethod = listenerMatch.method
        val listenerImpl = requireNotNull(listenerMethod.implementation) {
            "Missing implementation for PlayerEventListener.onPlayWhenReadyChanged"
        }

        val metaContentMatch = VideoMetaContentPlaybackSourceFingerprint.matchAll(1..1).single()
        val videoMetaContentClass = metaContentMatch.classDef.type
        val playbackSourceField = metaContentMatch.instructionMatches[2].getFieldAccessed()
        val sourceEnumClass = playbackSourceField.type
        val localSourceField = createPlaybackSourceClinitFingerprint(sourceEnumClass)
            .matchAll(1..1)
            .single()
            .instructionMatches[1]
            .getFieldAccessed()

        val playerStateMatch = createVideoPlayerStateMetadataFingerprint(videoMetaContentClass)
            .matchAll(1..1)
            .single()
        val videoPlayerStateClass = playerStateMatch.classDef.type
        val contentMetadataField = playerStateMatch.instructionMatches[2].getFieldAccessed()

        val playerImplClass = PlayerImplConstructorFingerprint.matchAll(1..1).single().classDef.type
        val getStateDef = createPlayerImplGetStateFingerprint(playerImplClass)
            .matchAll(1..1)
            .single()
            .originalMethod
        val getStateMethod =
            "${getStateDef.definingClass}->${getStateDef.name}()${getStateDef.returnType}"
        val stateFlowType = getStateDef.returnType

        val getValueMatch = createStateFlowGetValueFingerprint(
            stateFlowType = stateFlowType,
            videoPlayerStateClass = videoPlayerStateClass,
        ).match(listenerMethod).instructionMatches[0]
        val getValueMethod = getValueMatch.getMethodCalled()
        val invokeGetValueOp = when (val op = getValueMatch.instruction.opcode) {
            Opcode.INVOKE_INTERFACE -> "invoke-interface"
            Opcode.INVOKE_VIRTUAL -> "invoke-virtual"
            else -> error("Unexpected invoke opcode for StateFlow.getValue: $op")
        }

        // Target 2: Map ExoPlayer.getPlaybackState() instead of PlayWhenReadyChangeReason into
        // PlaybackState, and compare the two reason-specific branches against p2 directly.
        val isPlayingMatch = listenerMatch.instructionMatches[1]
        val playerReg = isPlayingMatch.getInstruction<FiveRegisterInstruction>().registerC
        val basePlayerClass = isPlayingMatch.getMethodCalled().definingClass
        val basePlayerMatch = createBasePlayerIsPlayingFingerprint(basePlayerClass).matchAll(1..1).single()
        val getPlaybackStateMatch = basePlayerMatch.instructionMatches[0]
        val invokePlaybackStateOp = when (val op = getPlaybackStateMatch.instruction.opcode) {
            Opcode.INVOKE_INTERFACE -> "invoke-interface"
            Opcode.INVOKE_VIRTUAL -> "invoke-virtual"
            else -> error("Unexpected invoke opcode for getPlaybackState: $op")
        }
        val getPlaybackStateMethod = getPlaybackStateMatch.getMethodCalled()

        val mapMatch = PlaybackStateCompanionMapFingerprint.match(listenerMethod)
        val playbackStateClass = mapMatch.instructionMatches[0].getFieldAccessed().definingClass
        val mapCallMatch = mapMatch.instructionMatches[2]
        val mapCallIdx = mapCallMatch.index
        val mapCallInstr = mapCallMatch.instruction
        val p2Reg = listenerImpl.registerCount - 1
        val passesReasonParam = when (mapCallInstr) {
            is RegisterRangeInstruction ->
                mapCallInstr.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    mapCallInstr.registerCount == 1 &&
                    mapCallInstr.startRegister == p2Reg
            is FiveRegisterInstruction ->
                mapCallInstr.opcode == Opcode.INVOKE_STATIC &&
                    mapCallInstr.registerCount == 1 &&
                    mapCallInstr.registerC == p2Reg
            else -> false
        }
        check(passesReasonParam) {
            "Expected PlaybackState mapper to receive reason parameter v$p2Reg at index $mapCallIdx"
        }
        val mapIntToStateMethod = mapCallMatch.getMethodCalled()
        check(mapIntToStateMethod.returnType == playbackStateClass) {
            "Unexpected PlaybackState mapper return type: ${mapIntToStateMethod.returnType}"
        }
        val moveStateMatch = mapMatch.instructionMatches[3]
        val moveStateIdx = moveStateMatch.index
        val stateEnumReg = moveStateMatch.getInstruction<OneRegisterInstruction>().registerA

        val playerFieldMatch = createPlaybackStatePlayerFieldFingerprint(getPlaybackStateMethod.definingClass)
            .match(listenerMethod)
            .instructionMatches[0]
        val playerField = playerFieldMatch.getFieldAccessed()
        val thisReg = playerFieldMatch.getInstruction<TwoRegisterInstruction>().registerB
        check(thisReg in 0..15) {
            "Expected 4-bit receiver register for player field access, got v$thisReg"
        }

        val readyCmpMatch = createPlaybackStateComparisonFingerprint(
            playbackStateClass = playbackStateClass,
            enumFieldName = "READY",
            maxDistance = 6,
        ).match(listenerMethod)
        val readyFieldReg = readyCmpMatch.instructionMatches[0].getInstruction<OneRegisterInstruction>().registerA
        val readyIfNeIdx = readyCmpMatch.instructionMatches[1].index
        val readyIfNeInstr = readyCmpMatch.instructionMatches[1].getInstruction<TwoRegisterInstruction>()
        check(
            (readyIfNeInstr.registerA == stateEnumReg && readyIfNeInstr.registerB == readyFieldReg) ||
                (readyIfNeInstr.registerA == readyFieldReg && readyIfNeInstr.registerB == stateEnumReg),
        ) {
            "Unexpected registers in READY comparison at index $readyIfNeIdx"
        }

        val endCmpMatch = createPlaybackStateComparisonFingerprint(
            playbackStateClass = playbackStateClass,
            enumFieldName = "END_OF_MEDIA_ITEM",
            maxDistance = 1,
        ).match(listenerMethod)
        val endFieldReg = endCmpMatch.instructionMatches[0].getInstruction<OneRegisterInstruction>().registerA
        val endIfNeIdx = endCmpMatch.instructionMatches[1].index
        val endIfNeInstr = endCmpMatch.instructionMatches[1].getInstruction<TwoRegisterInstruction>()
        check(
            (endIfNeInstr.registerA == stateEnumReg && endIfNeInstr.registerB == endFieldReg) ||
                (endIfNeInstr.registerA == endFieldReg && endIfNeInstr.registerB == stateEnumReg),
        ) {
            "Unexpected registers in END_OF_MEDIA_ITEM comparison at index $endIfNeIdx"
        }

        check(mapCallIdx < moveStateIdx && moveStateIdx < readyIfNeIdx && readyIfNeIdx < endIfNeIdx) {
            "Unexpected instruction order in onPlayWhenReadyChanged: $mapCallIdx, $moveStateIdx, $readyIfNeIdx, $endIfNeIdx"
        }

        val paramRegCount = 1 + listenerMethod.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
        val localRegisterLimit = listenerImpl.registerCount - paramRegCount

        // Mutate onPlayWhenReadyChanged from highest index to lowest index so earlier indices stay valid.
        check(listenerImpl.instructions[endIfNeIdx].location.labels.isEmpty()) {
            "Unexpected branch label on END_OF_MEDIA_ITEM branch at index $endIfNeIdx"
        }
        val endProtected = setOf(playerReg, thisReg)
        val endRegA = findFreeLowRegister(
            instructions = listenerImpl.instructions,
            fromIndex = endIfNeIdx + 1,
            localRegisterLimit = localRegisterLimit,
            protectedRegs = endProtected,
        )
        val endRegB = findFreeLowRegister(
            instructions = listenerImpl.instructions,
            fromIndex = endIfNeIdx + 1,
            localRegisterLimit = localRegisterLimit,
            protectedRegs = endProtected + endRegA,
        )
        val endTargetInstr = requireNotNull(
            (listenerImpl.instructions[endIfNeIdx] as BuilderOffsetInstruction).target.location.instruction,
        ) {
            "Missing branch target instruction at END_OF_MEDIA_ITEM check ($endIfNeIdx)"
        }
        listenerMethod.addInstructionsWithLabels(
            endIfNeIdx,
            """
                move/from16 v$endRegA, p2
                const/4 v$endRegB, 0x$PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM
                if-ne v$endRegA, v$endRegB, :end_target
            """.trimIndent(),
            ExternalLabel("end_target", endTargetInstr),
        )
        listenerMethod.removeInstruction(endIfNeIdx + 3)

        check(listenerImpl.instructions[readyIfNeIdx].location.labels.isEmpty()) {
            "Unexpected branch label on READY branch at index $readyIfNeIdx"
        }
        val readyProtected = setOf(playerReg, thisReg, stateEnumReg)
        val readyRegA = findFreeLowRegister(
            instructions = listenerImpl.instructions,
            fromIndex = readyIfNeIdx + 1,
            localRegisterLimit = localRegisterLimit,
            protectedRegs = readyProtected,
        )
        val readyRegB = findFreeLowRegister(
            instructions = listenerImpl.instructions,
            fromIndex = readyIfNeIdx + 1,
            localRegisterLimit = localRegisterLimit,
            protectedRegs = readyProtected + readyRegA,
        )
        val readyTargetInstr = requireNotNull(
            (listenerImpl.instructions[readyIfNeIdx] as BuilderOffsetInstruction).target.location.instruction,
        ) {
            "Missing branch target instruction at READY check ($readyIfNeIdx)"
        }
        listenerMethod.addInstructionsWithLabels(
            readyIfNeIdx,
            """
                move/from16 v$readyRegA, p2
                const/4 v$readyRegB, 0x$PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY
                if-ne v$readyRegA, v$readyRegB, :ready_target
            """.trimIndent(),
            ExternalLabel("ready_target", readyTargetInstr),
        )
        listenerMethod.removeInstruction(readyIfNeIdx + 3)

        check(listenerImpl.instructions[mapCallIdx].location.labels.isEmpty()) {
            "Unexpected branch label on PlaybackState mapper call at index $mapCallIdx"
        }
        val stateScratchReg = findFreeLowRegister(
            instructions = listenerImpl.instructions,
            fromIndex = moveStateIdx + 1,
            localRegisterLimit = localRegisterLimit,
            protectedRegs = setOf(thisReg, stateEnumReg),
        )
        listenerMethod.addInstructions(
            mapCallIdx,
            """
                iget-object v$stateScratchReg, v$thisReg, $playerField
                $invokePlaybackStateOp {v$stateScratchReg}, $getPlaybackStateMethod
                move-result v$stateScratchReg
                invoke-static {v$stateScratchReg}, $mapIntToStateMethod
            """.trimIndent(),
        )
        listenerMethod.removeInstruction(mapCallIdx + 4)

        // Target 3: Allow playback immediately in CellularControllerImpl.a()Z when the
        // current media source origin is LOCAL (downloaded playback inside WatchScreenActivity).
        val cellularCtorMatch = CellularControllerConstructorFingerprint.matchAll(1..1).single()
        val cellularControllerClass = cellularCtorMatch.classDef.type
        val cellularPlayerField = createCellularControllerPlayerFieldFingerprint(
            cellularControllerClass = cellularControllerClass,
            playerImplClass = playerImplClass,
        ).match(cellularCtorMatch.originalMethod).instructionMatches[0].getFieldAccessed()

        val canStreamMethod = createCellularControllerCanStreamFingerprint(cellularControllerClass)
            .matchAll(1..1)
            .single()
            .method
        val canStreamImpl = requireNotNull(canStreamMethod.implementation) {
            "Missing implementation for CellularControllerImpl.a()Z"
        }
        val canStreamThisReg = canStreamImpl.registerCount - 1
        check(canStreamImpl.registerCount >= 3 && canStreamThisReg in 0..15) {
            "Unexpected register layout in CellularControllerImpl.a()Z: ${canStreamImpl.registerCount}"
        }
        val canStreamEntryInstr = canStreamImpl.instructions[0]
        check(canStreamEntryInstr.location.labels.isEmpty()) {
            "Unexpected label at entry of CellularControllerImpl.a()Z"
        }
        canStreamMethod.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, $cellularPlayerField
                if-eqz v0, :continue_check
                invoke-virtual {v0}, $getStateMethod
                move-result-object v0
                if-eqz v0, :continue_check
                $invokeGetValueOp {v0}, $getValueMethod
                move-result-object v0
                if-eqz v0, :continue_check
                check-cast v0, $videoPlayerStateClass
                iget-object v0, v0, $contentMetadataField
                if-eqz v0, :continue_check
                iget-object v0, v0, $playbackSourceField
                sget-object v1, $localSourceField
                if-ne v0, v1, :continue_check
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("continue_check", canStreamEntryInstr),
        )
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
