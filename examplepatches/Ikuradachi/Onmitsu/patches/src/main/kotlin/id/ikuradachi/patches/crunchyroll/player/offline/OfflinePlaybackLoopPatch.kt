package id.ikuradachi.patches.crunchyroll.player.offline

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import id.ikuradachi.patches.crunchyroll.shared.Constants.COMPATIBILITY_CRUNCHYROLL

private const val PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY = 3
private const val PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM = 5

@Suppress("unused")
val offlinePlaybackLoopPatch = bytecodePatch(
    name = "Fix offline playback loop",
    description = "Fixes infinite retry, state desync, heartbeat, and cache-miss loops during offline playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRUNCHYROLL)
    category("Player")

    execute {
        // Resolve shared player/state/metadata descriptors before mutating target methods.
        val listenerMatch = PlayerEventListenerOnPlayWhenReadyChangedFingerprint.matchAll(1..1).single()
        val listenerMethod = listenerMatch.method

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
        val invokeGetValueOp = invokeOpcodeName(getValueMatch.instruction.opcode, "StateFlow.getValue")

        val isPlayingMatch = listenerMatch.instructionMatches[1]
        val playerReg = isPlayingMatch.getInstruction<FiveRegisterInstruction>().registerC
        val basePlayerClass = isPlayingMatch.getMethodCalled().definingClass
        val basePlayerMatch = createBasePlayerIsPlayingFingerprint(basePlayerClass).matchAll(1..1).single()
        val getPlaybackStateMatch = basePlayerMatch.instructionMatches[0]
        val invokePlaybackStateOp =
            invokeOpcodeName(getPlaybackStateMatch.instruction.opcode, "getPlaybackState")
        val getPlaybackStateMethod = getPlaybackStateMatch.getMethodCalled()

        val playbackStateInfo = PlaybackStateInfo(
            videoPlayerStateClass = videoPlayerStateClass,
            videoMetaContentClass = videoMetaContentClass,
            contentMetadataField = contentMetadataField,
            playbackSourceField = playbackSourceField,
            localSourceField = localSourceField,
            getPlaybackStateMethod = getPlaybackStateMethod,
            invokePlaybackStateOp = invokePlaybackStateOp,
        )

        // Target 1: Refresh cooldown timestamp for non-LOCAL streams, and skip all prepare() retries
        // (0x3ea behind-live-window, surface timeout, and HttpDataSourceException/CryptoException)
        // when playbackSource == LOCAL by jumping to error state.
        patchPlaybackExceptionHandler(playbackStateInfo)

        // Target 2: Map ExoPlayer.getPlaybackState() instead of PlayWhenReadyChangeReason in
        // PlayerEventListener.onPlayWhenReadyChanged, and compare reason-specific branches against p2.
        patchPlayerEventListener(
            listenerMatch = listenerMatch,
            playerReg = playerReg,
            getPlaybackStateMethod = getPlaybackStateMethod,
            invokePlaybackStateOp = invokePlaybackStateOp,
        )

        // Target 2b: Fix sibling heartbeat listeners (V2 & V1) and disable their active-content
        // guards when playbackSource == LOCAL.
        patchHeartbeatListener(
            ctorFingerprint = HeartbeatListenerV2ConstructorFingerprint,
            label = "HeartbeatListenerV2",
            info = playbackStateInfo,
        )
        patchHeartbeatListener(
            ctorFingerprint = HeartbeatListenerV1ConstructorFingerprint,
            label = "HeartbeatListenerV1",
            info = playbackStateInfo,
        )

        // Target 3: Allow playback immediately in CellularControllerImpl.a()Z when source is LOCAL.
        patchCellularController(
            playerImplClass = playerImplClass,
            getStateMethod = getStateMethod,
            invokeGetValueOp = invokeGetValueOp,
            getValueMethod = getValueMethod,
            info = playbackStateInfo,
        )

        // Target 4: For complete downloads in ExoDownloadsProvider, clone CacheDataSource.Factory
        // without upstream DataSource.Factory so cache misses fail fast instead of stalling on HTTP.
        patchOfflineCacheDataSource()

        // Target 5: Skip registering ContentExpirationMonitorImpl's playhead observer so
        // OfflineLicenseHelper.getLicenseDurationRemainingSec() does not stall Widevine decryption.
        patchContentExpirationMonitor()
    }
}

private data class PlaybackStateInfo(
    val videoPlayerStateClass: String,
    val videoMetaContentClass: String,
    val contentMetadataField: FieldReference,
    val playbackSourceField: FieldReference,
    val localSourceField: FieldReference,
    val getPlaybackStateMethod: MethodReference,
    val invokePlaybackStateOp: String,
)

private fun BytecodePatchContext.patchPlaybackExceptionHandler(info: PlaybackStateInfo) {
    val errorMatch = PlaybackExceptionHandlerOnPlayerErrorFingerprint.matchAll(1..1).single()
    val errorClass = errorMatch.classDef
    val errorMethod = errorMatch.method
    val errorImpl = requireNotNull(errorMethod.implementation) {
        "Missing implementation for PlaybackExceptionHandler.onPlayerError"
    }

    val ctorMatch = PlaybackExceptionHandlerConstructorFingerprint.match(errorClass)
    val ctorImpl = requireNotNull(ctorMatch.originalMethod.implementation) {
        "Missing implementation for PlaybackExceptionHandler.<init>"
    }
    val ctorParamRegs = ctorMatch.originalMethod.parameterTypes.sumOf {
        if (it == "J" || it == "D") 2 else 1
    }
    val ctorThisReg = ctorImpl.registerCount - 1 - ctorParamRegs
    val playerStateParamReg = ctorMatch.instructionMatches[2]
        .getInstruction<FiveRegisterInstruction>()
        .registerC
    val errorPlayerStateField = ctorImpl.instructions
        .filter { it.opcode == Opcode.IPUT_OBJECT }
        .map { (it as TwoRegisterInstruction) to ((it as ReferenceInstruction).reference as FieldReference) }
        .single { (instr, field) ->
            field.definingClass == errorClass.type &&
                instr.registerA == playerStateParamReg &&
                instr.registerB == ctorThisReg
        }
        .second

    val getValueFp = createStateFlowGetValueFingerprint(
        stateFlowType = errorPlayerStateField.type,
        videoPlayerStateClass = info.videoPlayerStateClass,
    )
    val (errorGetValueMethod, errorGetValueOpcode) = errorMatch.originalClassDef.methods
        .mapNotNull { getValueFp.matchOrNull(it)?.instructionMatches?.firstOrNull() }
        .map { it.getMethodCalled() to it.instruction.opcode }
        .distinct()
        .single()
    val errorInvokeGetValueOp = invokeOpcodeName(errorGetValueOpcode, "StateFlow.getValue")

    val ifGezMatch = errorMatch.instructionMatches[3]
    val igetLongMatch = errorMatch.instructionMatches[4]
    val ifNezMatch = errorMatch.instructionMatches[5]
    val igetLongIdx = igetLongMatch.index
    val ifNezIdx = ifNezMatch.index
    val igetLongReg = igetLongMatch.getInstruction<TwoRegisterInstruction>().registerA
    val ifNezInstr = ifNezMatch.getInstruction<OneRegisterInstruction>()
    check(ifNezInstr.registerA == igetLongReg) {
        "Unexpected register on PlaybackExceptionHandler retry guard: v${ifNezInstr.registerA} != v$igetLongReg"
    }
    check(errorImpl.instructions[ifNezIdx].location.labels.isEmpty()) {
        "Unexpected branch label on PlaybackExceptionHandler retry guard at index $ifNezIdx"
    }
    check(errorImpl.instructions[igetLongIdx].location.labels.isEmpty()) {
        "Unexpected branch label on PlaybackExceptionHandler timestamp load at index $igetLongIdx"
    }

    val errorStateLocation = (errorImpl.instructions[ifGezMatch.index] as BuilderOffsetInstruction).target.location
    val errorStateIdx = errorStateLocation.index
    val errorStateInstr = requireNotNull(errorStateLocation.instruction) {
        "Missing :cond_10c error state instruction in PlaybackExceptionHandler.onPlayerError"
    }
    val nullReg = (errorStateInstr as TwoRegisterInstruction).registerA
    val errorStateCallInstr = errorImpl.instructions[errorStateIdx + 1] as FiveRegisterInstruction
    val p0Reg = errorImpl.registerCount - 2
    val p1Reg = errorImpl.registerCount - 1
    check(p0Reg in 0..15 && p1Reg in 0..15) {
        "Expected 4-bit receiver/exception registers in onPlayerError, got v$p0Reg, v$p1Reg"
    }
    check(
        errorStateCallInstr.registerCount == 3 &&
            errorStateCallInstr.registerC == p0Reg &&
            errorStateCallInstr.registerD == p1Reg,
    ) {
        "Unexpected error state call registers at index ${errorStateIdx + 1}"
    }
    val httpExReg = errorStateCallInstr.registerE
    check(nullReg in 0..15 && httpExReg in 0..15) {
        "Expected 4-bit error state registers, got v$nullReg, v$httpExReg"
    }

    val behindLiveWindowIdx = BehindLiveWindowRetryFingerprint.match(errorMethod).instructionMatches[2].index
    check(errorImpl.instructions[behindLiveWindowIdx].location.labels.isEmpty()) {
        "Unexpected branch label at behind-live-window retry index $behindLiveWindowIdx"
    }
    val surfaceTimeoutIdx = SurfaceTimeoutRetryFingerprint.match(errorMethod).instructionMatches[7].index
    check(errorImpl.instructions[surfaceTimeoutIdx].location.labels.isEmpty()) {
        "Unexpected branch label at surface-timeout retry index $surfaceTimeoutIdx"
    }
    check(
        behindLiveWindowIdx < surfaceTimeoutIdx &&
            surfaceTimeoutIdx < igetLongIdx &&
            igetLongIdx < ifNezIdx &&
            ifNezIdx < errorStateIdx,
    ) {
        "Unexpected instruction order in PlaybackExceptionHandler.onPlayerError"
    }

    val localRegisterLimit = errorImpl.registerCount - 2

    fun insertLocalJumpToErrorState(
        insertIdx: Int,
        protectedRegs: Set<Int>,
        clearErrorStateRegs: Boolean,
    ) {
        val regA = findFreeLowRegister(
            instructions = errorImpl.instructions,
            fromIndex = insertIdx,
            localRegisterLimit = localRegisterLimit,
            protectedRegs = protectedRegs,
        )
        val regB = findFreeLowRegister(
            instructions = errorImpl.instructions,
            fromIndex = insertIdx,
            localRegisterLimit = localRegisterLimit,
            protectedRegs = protectedRegs + regA,
        )
        val continueInstr = errorImpl.instructions[insertIdx]
        val clearSmali = if (clearErrorStateRegs) {
            """
                const/4 v$nullReg, 0x0
                const/4 v$httpExReg, 0x0
            """.trimIndent()
        } else {
            ""
        }
        errorMethod.addInstructionsWithLabels(
            insertIdx,
            """
                iget-object v$regA, v$p0Reg, $errorPlayerStateField
                if-eqz v$regA, :continue_check
                $errorInvokeGetValueOp {v$regA}, $errorGetValueMethod
                move-result-object v$regA
                if-eqz v$regA, :continue_check
                check-cast v$regA, ${info.videoPlayerStateClass}
                iget-object v$regA, v$regA, ${info.contentMetadataField}
                if-eqz v$regA, :continue_check
                iget-object v$regA, v$regA, ${info.playbackSourceField}
                sget-object v$regB, ${info.localSourceField}
                if-ne v$regA, v$regB, :continue_check
                $clearSmali
                goto/16 :error_state
            """.trimIndent(),
            ExternalLabel("continue_check", continueInstr),
            ExternalLabel("error_state", errorStateInstr),
        )
    }

    // Edit strictly from highest index to lowest index so earlier indices stay valid.
    errorMethod.removeInstruction(ifNezIdx)
    insertLocalJumpToErrorState(
        insertIdx = igetLongIdx,
        protectedRegs = setOf(p0Reg, p1Reg, nullReg, httpExReg),
        clearErrorStateRegs = false,
    )
    insertLocalJumpToErrorState(
        insertIdx = surfaceTimeoutIdx,
        protectedRegs = setOf(p0Reg, p1Reg),
        clearErrorStateRegs = true,
    )
    insertLocalJumpToErrorState(
        insertIdx = behindLiveWindowIdx,
        protectedRegs = setOf(p0Reg, p1Reg),
        clearErrorStateRegs = true,
    )
}

private fun BytecodePatchContext.patchPlayerEventListener(
    listenerMatch: app.morphe.patcher.Match,
    playerReg: Int,
    getPlaybackStateMethod: MethodReference,
    invokePlaybackStateOp: String,
) {
    val listenerMethod = listenerMatch.method
    val listenerImpl = requireNotNull(listenerMethod.implementation) {
        "Missing implementation for PlayerEventListener.onPlayWhenReadyChanged"
    }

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
}

private fun BytecodePatchContext.patchHeartbeatListener(
    ctorFingerprint: app.morphe.patcher.Fingerprint,
    label: String,
    info: PlaybackStateInfo,
) {
    val ctorMatch = ctorFingerprint.matchAll(1..1).single()
    val heartbeatClass = ctorMatch.classDef
    val playerType = info.getPlaybackStateMethod.definingClass
    val heartbeatPlayerField = heartbeatClass.fields.single { it.type == playerType }

    val playbackStateClass = PlaybackStateCompanionMapFingerprint
        .match(PlayerEventListenerOnPlayWhenReadyChangedFingerprint.originalMethod)
        .instructionMatches[0]
        .getFieldAccessed()
        .definingClass

    val hbMatch = createHeartbeatOnPlayWhenReadyChangedFingerprint(
        definingClass = heartbeatClass.type,
        videoPlayerStateClass = info.videoPlayerStateClass,
        playbackStateClass = playbackStateClass,
    ).match(heartbeatClass)

    val guardMethodRef = hbMatch.instructionMatches[0].getMethodCalled()
    val guardClass = mutableClassDefBy(guardMethodRef.definingClass)
    val guardMatch = createHeartbeatGuardMethodFingerprint(
        definingClass = guardMethodRef.definingClass,
        methodName = guardMethodRef.name,
        videoPlayerStateClass = info.videoPlayerStateClass,
        videoMetaContentClass = info.videoMetaContentClass,
    ).match(guardClass)
    val streamingStatusField = guardMatch.instructionMatches[1].getFieldAccessed()
    val completeField = guardMatch.instructionMatches[2].getFieldAccessed()
    val guardMethod = guardMatch.method
    val guardImpl = requireNotNull(guardMethod.implementation) {
        "Missing implementation for $label guard helper ${guardMethod.definingClass}->${guardMethod.name}"
    }
    check(guardImpl.registerCount >= 2) {
        "Unexpected register count ${guardImpl.registerCount} in $label guard helper"
    }
    val replacement = MutableMethod(
        ImmutableMethod(
            guardMethod.definingClass,
            guardMethod.name,
            guardMethod.parameters,
            guardMethod.returnType,
            guardMethod.accessFlags,
            guardMethod.annotations,
            guardMethod.hiddenApiRestrictions,
            MutableMethodImplementation(3),
        ),
    )
    replacement.addInstructions(
        0,
        """
            if-eqz p0, :return_false
            iget-object v0, p0, ${info.contentMetadataField}
            if-eqz v0, :return_false
            iget-object p0, v0, ${info.playbackSourceField}
            sget-object v1, ${info.localSourceField}
            if-ne p0, v1, :check_complete
            :return_false
            const/4 v0, 0x0
            return v0
            :check_complete
            iget-object p0, v0, $streamingStatusField
            sget-object v1, $completeField
            if-eq p0, v1, :return_false
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
    )
    check(guardClass.methods.remove(guardMethod)) {
        "Failed to remove original $label guard helper"
    }
    guardClass.methods.add(replacement)

    val hbMethod = hbMatch.method
    val hbImpl = requireNotNull(hbMethod.implementation) {
        "Missing implementation for $label.onPlayWhenReadyChanged"
    }
    val sgetCompanionMatch = hbMatch.instructionMatches[1]
    val mapCallMatch = hbMatch.instructionMatches[3]
    val moveStateMatch = hbMatch.instructionMatches[4]
    val endSgetMatch = hbMatch.instructionMatches[5]
    val endIfNeMatch = hbMatch.instructionMatches[6]
    val idleSgetMatch = hbMatch.instructionMatches[7]
    val idleIfNeMatch = hbMatch.instructionMatches[8]

    val sgetCompanionIdx = sgetCompanionMatch.index
    val moveStateIdx = moveStateMatch.index
    val endSgetIdx = endSgetMatch.index
    val idleSgetIdx = idleSgetMatch.index
    check(sgetCompanionIdx + 3 == moveStateIdx && moveStateIdx < endSgetIdx && endSgetIdx < idleSgetIdx) {
        "Unexpected instruction layout in $label.onPlayWhenReadyChanged"
    }

    val p0Reg = hbImpl.registerCount - 3
    val p1Reg = hbImpl.registerCount - 2
    val p2Reg = hbImpl.registerCount - 1
    check(p0Reg in 0..15) {
        "Expected 4-bit receiver register in $label.onPlayWhenReadyChanged, got v$p0Reg"
    }
    val mapCallInstr = mapCallMatch.instruction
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
        "Expected $label mapper to receive reason parameter v$p2Reg"
    }
    val stateEnumReg = moveStateMatch.getInstruction<OneRegisterInstruction>().registerA
    check(stateEnumReg == p2Reg) {
        "Expected $label state enum register v$stateEnumReg == p2 (v$p2Reg)"
    }

    val endTempReg = endSgetMatch.getInstruction<OneRegisterInstruction>().registerA
    check(endTempReg in 0..15) {
        "Expected 4-bit END_OF_MEDIA_ITEM register in $label, got v$endTempReg"
    }
    val endIfNeInstr = endIfNeMatch.getInstruction<TwoRegisterInstruction>()
    check(
        (endIfNeInstr.registerA == stateEnumReg && endIfNeInstr.registerB == endTempReg) ||
            (endIfNeInstr.registerA == endTempReg && endIfNeInstr.registerB == stateEnumReg),
    ) {
        "Unexpected registers in $label END_OF_MEDIA_ITEM comparison"
    }

    val idleTempReg = idleSgetMatch.getInstruction<OneRegisterInstruction>().registerA
    val idleIfNeInstr = idleIfNeMatch.getInstruction<TwoRegisterInstruction>()
    check(
        (idleIfNeInstr.registerA == stateEnumReg && idleIfNeInstr.registerB == idleTempReg) ||
            (idleIfNeInstr.registerA == idleTempReg && idleIfNeInstr.registerB == stateEnumReg),
    ) {
        "Unexpected registers in $label IDLE comparison"
    }

    for (idx in (sgetCompanionIdx..moveStateIdx) + listOf(endSgetIdx, idleSgetIdx)) {
        check(hbImpl.instructions[idx].location.labels.isEmpty()) {
            "Unexpected branch label at index $idx in $label.onPlayWhenReadyChanged"
        }
    }

    val mapCompanionField = sgetCompanionMatch.getFieldAccessed()
    val mapIntToStateMethod = mapCallMatch.getMethodCalled()
    val paramRegCount = 1 + hbMethod.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val localRegisterLimit = hbImpl.registerCount - paramRegCount
    val scratchReg = findFreeLowRegister(
        instructions = hbImpl.instructions,
        fromIndex = idleSgetIdx,
        localRegisterLimit = localRegisterLimit,
        protectedRegs = setOf(p0Reg, p1Reg, p2Reg, stateEnumReg, idleTempReg),
    )

    // Mutate from highest index to lowest index so earlier indices stay valid.
    hbMethod.addInstructions(
        idleSgetIdx,
        """
            sget-object v$scratchReg, $mapCompanionField
            invoke-virtual {v$scratchReg}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            iget-object v$scratchReg, v$p0Reg, $heartbeatPlayerField
            ${info.invokePlaybackStateOp} {v$scratchReg}, ${info.getPlaybackStateMethod}
            move-result v$scratchReg
            invoke-static {v$scratchReg}, $mapIntToStateMethod
            move-result-object v$stateEnumReg
        """.trimIndent(),
    )
    hbMethod.replaceInstruction(
        endSgetIdx,
        "const/4 v$endTempReg, 0x$PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM",
    )
    hbMethod.removeInstructions(sgetCompanionIdx, 4)
}

private fun BytecodePatchContext.patchCellularController(
    playerImplClass: String,
    getStateMethod: String,
    invokeGetValueOp: String,
    getValueMethod: MethodReference,
    info: PlaybackStateInfo,
) {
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
            check-cast v0, ${info.videoPlayerStateClass}
            iget-object v0, v0, ${info.contentMetadataField}
            if-eqz v0, :continue_check
            iget-object v0, v0, ${info.playbackSourceField}
            sget-object v1, ${info.localSourceField}
            if-ne v0, v1, :continue_check
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
        ExternalLabel("continue_check", canStreamEntryInstr),
    )
}

private fun BytecodePatchContext.patchOfflineCacheDataSource() {
    val providerClass = ExoDownloadsProviderConstructorFingerprint.matchAll(1..1).single().classDef.type
    val createMatch = createExoDownloadsProviderCreateMediaSourceFingerprint(providerClass)
        .matchAll(1..1)
        .single()
    val createMethod = createMatch.method
    val createImpl = requireNotNull(createMethod.implementation) {
        "Missing implementation for ExoDownloadsProvider.createMediaSource"
    }

    val incompleteReg = createMatch.instructionMatches[0].getInstruction<TwoRegisterInstruction>().registerA
    val getFactoryMatch = createMatch.instructionMatches[5]
    val getFactoryIdx = getFactoryMatch.index
    val factoryReg = getFactoryMatch.getInstruction<TwoRegisterInstruction>().registerA
    val factoryType = getFactoryMatch.getFieldAccessed().type
    val dataSourceFactoryInterface = createMatch.instructionMatches[6]
        .getMethodCalled()
        .parameterTypes[1]
        .toString()

    check(factoryReg in 0..15) {
        "Expected 4-bit CacheDataSource.Factory register, got v$factoryReg"
    }

    val factoryClassDef = classDefBy(factoryType)
    val hasNoArgCtor = factoryClassDef.methods.any {
        AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            it.parameterTypes.isEmpty()
    }
    check(hasNoArgCtor) {
        "Missing public no-arg constructor on $factoryType"
    }

    val mutableFields = factoryClassDef.fields.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && !AccessFlags.FINAL.isSet(it.accessFlags)
    }
    val boolFlagField = mutableFields.single { it.type == "Z" }
    val intFlagsField = mutableFields.single { it.type == "I" }
    mutableFields.single { it.type == dataSourceFactoryInterface }
    val cacheField = mutableFields.single {
        it.type != "Z" && it.type != "I" && it.type != dataSourceFactoryInterface
    }

    val insertIdx = getFactoryIdx + 1
    val continueInstr = createImpl.instructions[insertIdx]
    check(continueInstr.location.labels.isEmpty()) {
        "Unexpected branch label after CacheDataSource.Factory load at index $insertIdx"
    }

    val paramRegCount = 1 + createMethod.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val localRegisterLimit = createImpl.registerCount - paramRegCount
    val cloneReg = findFreeLowRegister(
        instructions = createImpl.instructions,
        fromIndex = insertIdx,
        localRegisterLimit = localRegisterLimit,
        protectedRegs = setOf(incompleteReg, factoryReg),
    )
    val tmpReg = findFreeLowRegister(
        instructions = createImpl.instructions,
        fromIndex = insertIdx,
        localRegisterLimit = localRegisterLimit,
        protectedRegs = setOf(incompleteReg, factoryReg, cloneReg),
    )

    createMethod.addInstructionsWithLabels(
        insertIdx,
        """
            if-nez v$incompleteReg, :use_shared_factory
            new-instance v$cloneReg, $factoryType
            invoke-direct {v$cloneReg}, $factoryType-><init>()V
            iget-object v$tmpReg, v$factoryReg, $cacheField
            iput-object v$tmpReg, v$cloneReg, $cacheField
            iget-boolean v$tmpReg, v$factoryReg, $boolFlagField
            iput-boolean v$tmpReg, v$cloneReg, $boolFlagField
            iget v$tmpReg, v$factoryReg, $intFlagsField
            iput v$tmpReg, v$cloneReg, $intFlagsField
            move-object v$factoryReg, v$cloneReg
        """.trimIndent(),
        ExternalLabel("use_shared_factory", continueInstr),
    )
}

private fun BytecodePatchContext.patchContentExpirationMonitor() {
    val ctorMatch = ContentExpirationMonitorConstructorFingerprint.matchAll(1..1).single()
    val ctorMethod = ctorMatch.method
    val ctorImpl = requireNotNull(ctorMethod.implementation) {
        "Missing implementation for ContentExpirationMonitorImpl.<init>"
    }

    val iput1Idx = ctorMatch.instructionMatches[3].index
    val iput2Idx = ctorMatch.instructionMatches[4].index
    val invokeInterfaceMatch = ctorMatch.instructionMatches[5]
    val invokeInterfaceIdx = invokeInterfaceMatch.index
    check(iput1Idx + 1 == iput2Idx && iput2Idx + 1 == invokeInterfaceIdx) {
        "Unexpected constructor instruction order in ContentExpirationMonitorImpl.<init>: $iput1Idx, $iput2Idx, $invokeInterfaceIdx"
    }

    val p2Reg = ctorImpl.registerCount - 3
    val invokeInstr = invokeInterfaceMatch.getInstruction<FiveRegisterInstruction>()
    check(invokeInstr.registerCount == 1 && invokeInstr.registerC == p2Reg) {
        "Expected playerPlayheadMonitor parameter v$p2Reg in ContentExpirationMonitorImpl.<init>, got v${invokeInstr.registerC}"
    }
    check(ctorImpl.instructions[invokeInterfaceIdx].location.labels.isEmpty()) {
        "Unexpected branch label at observer registration index $invokeInterfaceIdx in ContentExpirationMonitorImpl.<init>"
    }

    ctorMethod.addInstruction(invokeInterfaceIdx, "return-void")
}

private fun invokeOpcodeName(opcode: Opcode, label: String): String = when (opcode) {
    Opcode.INVOKE_INTERFACE -> "invoke-interface"
    Opcode.INVOKE_VIRTUAL -> "invoke-virtual"
    else -> error("Unexpected invoke opcode for $label: $opcode")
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
                    } else if (opName.endsWith("_LONG") || opName.endsWith("_DOUBLE")) {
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
