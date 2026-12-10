package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val IN_CALL_ACTIVITY = "Lzm/voip/ui/incall/ZmInCallActivity;"
private const val CALL_CALLBACK_BASE = "Lcom/vng/zing/vn/zrtc/CallCallback;"

private object InCallLogoFingerprint : Fingerprint(
    definingClass = IN_CALL_ACTIVITY,
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(fieldAccess(opcode = Opcode.SGET, name = "call_waterMaskZalo")),
)
// ZaloVoipCallback (extends CallCallback) overrides; names are JNI callbacks so they are not obfuscated.
private object CallStateFingerprint : Fingerprint(
    name = "onCallState",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I"),
    filters = listOf(string("onCallState: ")),
)

private object MakeCallFingerprint : Fingerprint(
    name = "onMakeCall",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(string("onMakeCall")),
)

private object IncomingCallFingerprint : Fingerprint(
    name = "onIncomingCall",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(string("onIncomingCall")),
)

private object CallServiceDestroyFingerprint : Fingerprint(
    definingClass = "Lzm/voip/service/CallService;",
    name = "onDestroy",
    returnType = "V",
    parameters = listOf(),
)

// [Antigravity 2026-12-06] Group call recording fingerprints (ported from Nezumi v1.10.0)
private const val GROUP_CALL_ACTIVITY = "Lzm/voip/ui/incall/GroupCallActivity;"
private const val GROUP_CALLBACK_BASE = "Lcom/vng/zing/vn/zrtc/GroupCallback;"
private const val GROUP_FLAG = "Lf9t;->B:Z"
private const val VOICE_ENGINE = "Lorg/webrtc/voiceengine"
private const val AUDIO_MANAGER = "$VOICE_ENGINE/WebRtcAudioManager;"
private const val AUDIO_UTILS = "$VOICE_ENGINE/WebRtcAudioUtils;"
private const val AUDIO_TRACK = "$VOICE_ENGINE/WebRtcAudioTrack;"
private const val AUDIO_RECORD = "$VOICE_ENGINE/WebRtcAudioRecord;"
private const val BYTE_BUFFER = "Ljava/nio/ByteBuffer;"

private object LowLatencyOutputFingerprint : Fingerprint(
    definingClass = AUDIO_MANAGER,
    name = "isLowLatencyOutputSupported",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(),
    filters = listOf(string("android.hardware.audio.low_latency")),
)

private object OpenSlBlacklistFingerprint : Fingerprint(
    definingClass = AUDIO_UTILS,
    name = "deviceIsBlacklistedForOpenSLESUsage",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(),
    filters = listOf(fieldAccess(opcode = Opcode.SGET_OBJECT, name = "BLACKLISTED_OPEN_SL_ES_MODELS")),
)

private object PlayoutInitFingerprint : Fingerprint(
    definingClass = AUDIO_TRACK,
    name = "initPlayout",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("I", "I"),
)

private object PlayoutStopFingerprint : Fingerprint(
    definingClass = AUDIO_TRACK,
    name = "stopPlayout",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(),
)

private object RecordInitFingerprint : Fingerprint(
    definingClass = AUDIO_RECORD,
    name = "initRecording",
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("I", "I", "I"),
)

private object RecordStopFingerprint : Fingerprint(
    definingClass = AUDIO_RECORD,
    name = "stopRecording",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(),
)

private object AudioTrackThreadRunFingerprint : Fingerprint(
    definingClass = "$VOICE_ENGINE/WebRtcAudioTrack${'$'}AudioTrackThread;",
    name = "run",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_WIDE, definingClass = AUDIO_TRACK, name = "nativeAudioTrack"),
        methodCall(definingClass = AUDIO_TRACK, name = "nativeGetPlayoutData", location = MatchAfterImmediately()),
    ),
)

private object AudioRecordThreadRunFingerprint : Fingerprint(
    definingClass = "$VOICE_ENGINE/WebRtcAudioRecord${'$'}AudioRecordThread;",
    name = "run",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_WIDE, definingClass = AUDIO_RECORD, name = "nativeAudioRecord"),
        methodCall(definingClass = AUDIO_RECORD, name = "nativeDataIsRecorded", location = MatchAfterImmediately()),
    ),
)

private object GroupCallMinimizeButtonFingerprint : Fingerprint(
    definingClass = GROUP_CALL_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "call_minimizeBtn"),
        fieldAccess(opcode = Opcode.SGET, name = "zds_ic_chevron_left_line_24"),
    ),
)

private object GroupCallConfirmedFingerprint : Fingerprint(
    name = "onCallConfirmed",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    custom = { _, classDef -> classDef.superclass == GROUP_CALLBACK_BASE },
)

private object GroupCallJoinMeetingSuccessFingerprint : Fingerprint(
    name = "onCallJoinMeetingSuccess",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    custom = { _, classDef -> classDef.superclass == GROUP_CALLBACK_BASE },
)

private object GroupCallEndFingerprint : Fingerprint(
    name = "onCallEnd",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    custom = { _, classDef -> classDef.superclass == GROUP_CALLBACK_BASE },
)

private fun singleInvokeIndex(method: MutableMethod, definingClass: String, name: String): Int {
    val indexes = method.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == definingClass && ref.name == name
    }.map { it.index }
    check(indexes.size == 1) { "expected one call of $name in ${method.name}, found ${indexes.size}" }
    return indexes.single()
}

private fun checkOverwrittenBeforeRead(method: MutableMethod, index: Int, register: Int) {
    val instructions = method.implementation!!.instructions.toList()
    for (next in index + 1 until instructions.size) {
        val instruction = instructions[next]
        val opcode = instruction.opcode
        check(instruction !is OffsetInstruction && opcode.canContinue()) {
            "control flow at $next before v$register is rewritten in ${method.name}"
        }
        val writes = opcode.setsRegister() && opcode != Opcode.CHECK_CAST
        val reads = when (instruction) {
            is FiveRegisterInstruction -> listOf(instruction.registerC, instruction.registerD, instruction.registerE,
                instruction.registerF, instruction.registerG).take(instruction.registerCount)
            is RegisterRangeInstruction ->
                (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
            is ThreeRegisterInstruction -> listOf(instruction.registerB, instruction.registerC) +
                (if (writes) emptyList() else listOf(instruction.registerA))
            is TwoRegisterInstruction -> listOf(instruction.registerB) +
                (if (writes) emptyList() else listOf(instruction.registerA))
            is OneRegisterInstruction -> if (writes) emptyList() else listOf(instruction.registerA)
            else -> emptyList()
        }
        check(register !in reads) { "v$register is read at $next in ${method.name}" }
        if (writes && (instruction as? OneRegisterInstruction)?.registerA == register) return
    }
    error("v$register is never rewritten in ${method.name}")
}

private val recordingShareProviderPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val provider = document.createElement("provider")
            provider.setAttribute("android:name", "app.template.extension.zalo.call.RecordingShareProvider")
            provider.setAttribute("android:authorities",
                document.documentElement.getAttribute("package") + ".zen.recordings")
            provider.setAttribute("android:exported", "false")
            provider.setAttribute("android:grantUriPermissions", "true")
            document.getElementsByTagName("application").item(0).appendChild(provider)
        }
    }
}

@Suppress("unused")
val callRecordingPatch = bytecodePatch(
    name = "Ghi âm cuộc gọi",
    description = "Ghi âm cuộc gọi 1–1 và cuộc gọi nhóm (thoại & video MP4). Hỗ trợ tùy chỉnh định dạng âm thanh (AAC/Opus, bitrate), chất lượng và codec video (H.264/H.265), ghi tự động hoặc thủ công.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, recordingShareProviderPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.CALL_RECORDING)
        val renderer = mutableClassDefBy("Lorg/webrtc/TextureViewRenderer;")
        check(renderer.superclass == "Landroid/view/TextureView;")
        val renderFrame = renderer.methods.single {
            it.name == "renderFrame" &&
                it.parameterTypes == listOf("Lorg/webrtc/VideoRenderer\$I420Frame;", "Z") && it.returnType == "V"
        }
        val renderCode = checkNotNull(renderFrame.implementation)
        check(renderCode.registerCount in 4..16 &&
            renderCode.instructions.first().opcode == Opcode.CONST_STRING)
        renderFrame.addInstructions(0, """
            iget-object v0, p0, Lorg/webrtc/TextureViewRenderer;->resourceName:Ljava/lang/String;
            invoke-static {p0, v0}, Lapp/template/extension/zalo/call/CallVideoCapture;->onRender(Landroid/view/TextureView;Ljava/lang/String;)V
        """.trimIndent())

        check(InCallLogoFingerprint.matchAll(1..1).size == 1)
        check(CallStateFingerprint.matchAll(1..1).size == 1)
        check(MakeCallFingerprint.matchAll(1..1).size == 1)
        check(IncomingCallFingerprint.matchAll(1..1).size == 1)
        check(CallServiceDestroyFingerprint.matchAll(1..1).size == 1)

        // Lifecycle: all three callbacks must live in the same ZaloVoipCallback class.
        val callState = CallStateFingerprint.method
        val makeCall = MakeCallFingerprint.method
        val incoming = IncomingCallFingerprint.method
        check(callState.definingClass == makeCall.definingClass)
        check(callState.definingClass == incoming.definingClass)
        check(mutableClassDefBy(callState.definingClass).superclass == CALL_CALLBACK_BASE)
        check(callState.implementation!!.registerCount >= 2)

        // Native recorder entry point and the obfuscated peer holder the extension reads reflectively.
        val peerJni = mutableClassDefBy("Lcom/vng/zing/vn/zrtc/PeerJNI;")
        check(peerJni.methods.any {
            it.name == "zrtc_peer_start_record_audio" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("J", "Z", "Ljava/lang/String;")
        })
        val holder = mutableClassDefBy("Ll13;")
        check(holder.fields.any { it.name == "a" && it.type == "Lkek;" })
        check(mutableClassDefBy("Lkek;").fields.any { it.name == "e" && it.type == "J" })

        // Direction: remember whether the call being set up is outgoing or incoming.
        makeCall.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onMakeCall()V")
        incoming.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onIncomingCall()V")
        // Auto-stop when the call ends (6 = ended). p1 is the state int.
        callState.addInstructions(0, "invoke-static {p1}, $CALL_RECORDER->onCallState(I)V")
        // Safety net if the end callback was missed.
        CallServiceDestroyFingerprint.method.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onCallEnded()V")

        val screen = InCallLogoFingerprint.method
        val instructions = screen.implementation!!.instructions.toList()
        val logos = instructions.indices.filter { index ->
            instructions[index].opcode == Opcode.SGET &&
                (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Lp0l;->watermark_zalo:I"
        }
        check(logos.size == 2)
        logos.asReversed().forEach { index ->
            val setImage = instructions[index + 1] as FiveRegisterInstruction
            check((setImage as ReferenceInstruction).reference.toString().endsWith("->setImageResource(I)V"))
            val image = setImage.registerC
            screen.addInstructions(index + 2,
                "invoke-static/range {v$image .. v$image}, $CALL_RECORDING_UI->attach(Landroid/view/View;)V")
        }

        registerHooks(PatchId.CALL_RECORDING, makeCall, incoming, callState, CallServiceDestroyFingerprint.method, screen)
        registerTouched(PatchId.CALL_RECORDING, renderFrame)
        applyGroupCallRecording()
        check(ChatDrawerButtonFingerprint.matchAll(1..1).size == 1)
        val toolbar = ChatDrawerButtonFingerprint.method
        val exits = toolbar.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
        check(exits.isNotEmpty())
        exits.asReversed().forEach { (index, _) ->
            toolbar.addInstructions(index, "invoke-static/range {p0 .. p0}, Lapp/template/extension/zalo/call/RecordingLibrary;->attach(Ljava/lang/Object;)V")
        }
        attachZenSettings("attachCallRecording")
    }
}

// [Antigravity 2026-12-06] Group call recording hooks (WebRTC Java audio switch, audio taps, GroupCallActivity UI, lifecycle)
private fun BytecodePatchContext.applyGroupCallRecording() {
    check(LowLatencyOutputFingerprint.matchAll(1..1).size == 1)
    check(OpenSlBlacklistFingerprint.matchAll(1..1).size == 1)
    check(PlayoutInitFingerprint.matchAll(1..1).size == 1)
    check(PlayoutStopFingerprint.matchAll(1..1).size == 1)
    check(RecordInitFingerprint.matchAll(1..1).size == 1)
    check(RecordStopFingerprint.matchAll(1..1).size == 1)
    check(AudioTrackThreadRunFingerprint.matchAll(1..1).size == 1)
    check(AudioRecordThreadRunFingerprint.matchAll(1..1).size == 1)
    check(GroupCallMinimizeButtonFingerprint.matchAll(1..1).size == 1)
    check(GroupCallConfirmedFingerprint.matchAll(1..1).size == 1)
    check(GroupCallJoinMeetingSuccessFingerprint.matchAll(1..1).size == 1)
    check(GroupCallEndFingerprint.matchAll(1..1).size == 1)

    fun hasField(type: String, name: String, fieldType: String, static: Boolean = false) =
        mutableClassDefBy(type).fields.any {
            it.name == name && it.type == fieldType && (!static || AccessFlags.STATIC.isSet(it.accessFlags))
        }
    fun hasMethod(type: String, name: String, returns: String) =
        mutableClassDefBy(type).methods.any { it.name == name && it.parameterTypes.isEmpty() && it.returnType == returns }
    check(hasField("Lf9t;", "B", "Z", static = true))
    val groupCallback = GroupCallConfirmedFingerprint.method.definingClass
    check(groupCallback == GroupCallJoinMeetingSuccessFingerprint.method.definingClass)
    check(groupCallback == GroupCallEndFingerprint.method.definingClass)
    check(hasField("Lp2w;", "a", groupCallback, static = true))
    check(hasMethod(groupCallback, "a", "Lg5c;"))
    check(hasField("Lg5c;", "H", "I"))
    check(hasField("Lg5c;", "j", "Ljava/lang/String;"))
    check(hasField("Lg5c;", "J", "Z"))
    check(mutableClassDefBy("Lh5c;").methods.any {
        it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Lh5c;" && AccessFlags.STATIC.isSet(it.accessFlags)
    })
    check(hasMethod("Lh5c;", "b", "Z"))
    check(hasField("Lfat;", "a", "Lhat;", static = true))
    check(hasField("Lhat;", "h", "Ljava/lang/String;"))
    check(hasField(AUDIO_TRACK, "byteBuffer", BYTE_BUFFER))
    check(hasField(AUDIO_RECORD, "byteBuffer", BYTE_BUFFER))
    check(mutableClassDefBy(GROUP_CALL_ACTIVITY).methods.any { it.name == "onResume" && it.parameterTypes.isEmpty() })

    LowLatencyOutputFingerprint.method.let { method ->
        check(method.implementation!!.registerCount - 1 >= 1)
        method.addInstructionsWithLabels(0, """
            sget-boolean v0, $GROUP_FLAG
            invoke-static {v0}, $GROUP_CALL_RECORDER->forceJavaAudio(Z)Z
            move-result v0
            if-eqz v0, :zen_low_latency_original
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("zen_low_latency_original", method.getInstruction(0)))
    }
    OpenSlBlacklistFingerprint.method.let { method ->
        check(method.implementation!!.registerCount >= 1)
        method.addInstructionsWithLabels(0, """
            sget-boolean v0, $GROUP_FLAG
            invoke-static {v0}, $GROUP_CALL_RECORDER->forceJavaAudio(Z)Z
            move-result v0
            if-eqz v0, :zen_opensl_original
            const/4 v0, 0x1
            return v0
        """.trimIndent(), ExternalLabel("zen_opensl_original", method.getInstruction(0)))
    }

    val playoutInit = PlayoutInitFingerprint.method
    check(playoutInit.implementation!!.registerCount - 1 < 16)
    playoutInit.addInstructions(0, "invoke-static {p1, p2}, $GROUP_CALL_RECORDER->onPlayoutInit(II)V")
    val recordInit = RecordInitFingerprint.method
    check(recordInit.implementation!!.registerCount - 2 < 16)
    recordInit.addInstructions(0, "invoke-static {p1, p2}, $GROUP_CALL_RECORDER->onRecordInit(II)V")
    val playoutStop = PlayoutStopFingerprint.method
    playoutStop.addInstructions(0, "invoke-static {}, $GROUP_CALL_RECORDER->onPlayoutStop()V")
    val recordStop = RecordStopFingerprint.method
    recordStop.addInstructions(0, "invoke-static {}, $GROUP_CALL_RECORDER->onRecordStop()V")

    val trackRun = AudioTrackThreadRunFingerprint.method
    val playoutIndex = singleInvokeIndex(trackRun, AUDIO_TRACK, "nativeGetPlayoutData")
    val playout = trackRun.getInstruction<FiveRegisterInstruction>(playoutIndex)
    check(playout.registerCount == 4)
    val track = playout.registerC
    val capacity = playout.registerD
    val playoutScratch = playout.registerE
    check(playoutScratch != track && playoutScratch != capacity && maxOf(track, capacity, playoutScratch) < 16)
    checkOverwrittenBeforeRead(trackRun, playoutIndex, playoutScratch)
    trackRun.addInstructions(playoutIndex + 1, """
        iget-object v$playoutScratch, v$track, $AUDIO_TRACK->byteBuffer:$BYTE_BUFFER
        invoke-static {v$playoutScratch, v$capacity}, $GROUP_CALL_RECORDER->onPlayout(${BYTE_BUFFER}I)V
    """.trimIndent())

    val recordRun = AudioRecordThreadRunFingerprint.method
    val recordedIndex = singleInvokeIndex(recordRun, AUDIO_RECORD, "nativeDataIsRecorded")
    val recorded = recordRun.getInstruction<FiveRegisterInstruction>(recordedIndex)
    check(recorded.registerCount == 4)
    val nativeField = recordRun.getInstruction<TwoRegisterInstruction>(recordedIndex - 1)
    check(recordRun.getInstruction(recordedIndex - 1).opcode == Opcode.IGET_WIDE)
    check(((recordRun.getInstruction<ReferenceInstruction>(recordedIndex - 1)).reference as FieldReference).name == "nativeAudioRecord")
    val record = recorded.registerC
    val bytes = recorded.registerD
    val micScratch = (nativeField as OneRegisterInstruction).registerA
    check(nativeField.registerB == record && micScratch == recorded.registerE)
    check(micScratch != record && micScratch != bytes && maxOf(record, bytes, micScratch) < 16)
    recordRun.addInstructions(recordedIndex - 1, """
        iget-object v$micScratch, v$record, $AUDIO_RECORD->byteBuffer:$BYTE_BUFFER
        invoke-static {v$micScratch, v$bytes}, $GROUP_CALL_RECORDER->onRecorded(${BYTE_BUFFER}I)V
    """.trimIndent())

    val groupOnCreate = GroupCallMinimizeButtonFingerprint.method
    val instructions = groupOnCreate.implementation!!.instructions.toList()
    val chevronAdds = instructions.indices.filter { index ->
        val load = instructions[index]
        val field = (load as? ReferenceInstruction)?.reference as? FieldReference
        if (load.opcode != Opcode.IGET_OBJECT || field == null || field.definingClass != GROUP_CALL_ACTIVITY ||
            field.name != "R1" || index + 1 >= instructions.size) return@filter false
        val add = instructions[index + 1]
        val ref = (add as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.name == "addView" && ref.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;") &&
            (add as FiveRegisterInstruction).registerCount == 2 && add.registerD == (load as OneRegisterInstruction).registerA
    }
    check(chevronAdds.size == 1) { "expected one addView of the group call chevron, found ${chevronAdds.size}" }
    val chevronAddIndex = chevronAdds.single() + 1
    check(instructions[chevronAddIndex + 1].opcode != Opcode.RETURN_VOID)
    val chevron = groupOnCreate.getInstruction<FiveRegisterInstruction>(chevronAddIndex).registerD
    groupOnCreate.addInstructions(chevronAddIndex + 1,
        "invoke-static/range {v$chevron .. v$chevron}, $CALL_RECORDING_UI->attachGroup(Landroid/view/View;)V")

    val confirmed = GroupCallConfirmedFingerprint.method
    val joined = GroupCallJoinMeetingSuccessFingerprint.method
    val ended = GroupCallEndFingerprint.method
    confirmed.addInstructions(0, "invoke-static {}, $GROUP_CALL_RECORDER->onGroupConnected()V")
    joined.addInstructions(0, "invoke-static {}, $GROUP_CALL_RECORDER->onGroupConnected()V")
    ended.addInstructions(0, "invoke-static {}, $GROUP_CALL_RECORDER->onGroupCallEnd()V")

    registerHooks(PatchId.CALL_RECORDING, LowLatencyOutputFingerprint.method, OpenSlBlacklistFingerprint.method,
        playoutInit, recordInit, playoutStop, recordStop, groupOnCreate, confirmed, joined, ended)
    registerTouched(PatchId.CALL_RECORDING, trackRun)
    registerTouched(PatchId.CALL_RECORDING, recordRun)
}
