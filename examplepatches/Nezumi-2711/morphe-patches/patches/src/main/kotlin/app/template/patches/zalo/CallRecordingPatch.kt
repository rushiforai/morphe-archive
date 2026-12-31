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
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.mutableClassDefBy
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

// ZmInCallActivity.k0() (j0() in 26.11.01): builds the top-left minimise button (id call_minimizeBtn, chevron icon)
// and adds it to the root FrameLayout. The record button is attached right after that addView.
private object InCallMinimizeButtonFingerprint : Fingerprint(
    definingClass = IN_CALL_ACTIVITY,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "call_minimizeBtn"),
        fieldAccess(opcode = Opcode.SGET, name = "zds_ic_chevron_left_line_24"),
    ),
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

// sgw.onCallVideoState(int): camera/video events of the 1-1 call (JNI callback name). The group callback has
// the same log string but takes (int, int).
private object CallVideoStateFingerprint : Fingerprint(
    name = "onCallVideoState",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I"),
    filters = listOf(string("onCallVideoState state: ")),
)

private const val TEXTURE_VIEW_RENDERER = "Lorg/webrtc/TextureViewRenderer;"

// org.webrtc.TextureViewRenderer.renderFrame(I420Frame, boolean): native zrtc calls it (by name, over JNI) with
// every remote and local frame of each call video window. resourceName tells the window apart
// ("partnerView"/"render_mini_view" remote, "selfView"/"capture_mini_view" local).
private object TextureRendererRenderFrameFingerprint : Fingerprint(
    definingClass = TEXTURE_VIEW_RENDERER,
    name = "renderFrame",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Lorg/webrtc/VideoRenderer\$I420Frame;", "Z"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = TEXTURE_VIEW_RENDERER,
            name = "resourceName",
            type = "Ljava/lang/String;",
        ),
        methodCall(definingClass = "Lorg/webrtc/EglRenderer;", name = "renderFrame"),
    ),
)

// h04.a7(int): a chat message's send state setter (2 = sent, 0 = failed). The message class is obfuscated
// like the other names this patch checks, so it is matched by class and name.
internal object MessageSendStateFingerprint : Fingerprint(
    definingClass = "Lh04;",
    name = "a7",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I"),
)

// ---- Group calls ----
// Group calls have no native recorder (the group handle must never reach PeerJNI.zrtc_peer_start_record_audio).
// During a group call WebRTC is switched to its Java audio path and both Java buffers are tapped instead.

private const val GROUP_CALL_ACTIVITY = "Lzm/voip/ui/incall/GroupCallActivity;"
private const val GROUP_CALLBACK_BASE = "Lcom/vng/zing/vn/zrtc/GroupCallback;"
// f9t.B: Zalo's static "current call is a group call" flag (already true at the first audio query of a group call).
private const val GROUP_FLAG = "Lf9t;->B:Z"
private const val VOICE_ENGINE = "Lorg/webrtc/voiceengine"
private const val AUDIO_MANAGER = "$VOICE_ENGINE/WebRtcAudioManager;"
private const val AUDIO_UTILS = "$VOICE_ENGINE/WebRtcAudioUtils;"
private const val AUDIO_TRACK = "$VOICE_ENGINE/WebRtcAudioTrack;"
private const val AUDIO_RECORD = "$VOICE_ENGINE/WebRtcAudioRecord;"
private const val BYTE_BUFFER = "Ljava/nio/ByteBuffer;"

// WebRTC asks this when it picks the audio layer; false (with the blacklist below) selects the Java path.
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

// (sampleRate, channels, audioSource); the (II) overload delegates here with source 7.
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

// Playout loop: nativeGetPlayoutData(capacity, nativeAudioTrack) fills track.byteBuffer with 10 ms of remote audio.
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

// Mic loop: after a full AudioRecord.read, nativeDataIsRecorded(bytes, nativeAudioRecord) hands record.byteBuffer to WebRTC.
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

// GroupCallActivity.onCreate builds the minimise chevron R1 (call_minimizeBtn, chevron icon) and adds it to the root.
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

// Overrides in Zalo's GroupCallback subclass (q2w); the names are JNI callbacks, so they are not obfuscated.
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

/** Index of the single invoke of [name] on [definingClass] in [method], searched in its current instructions. */
private fun singleInvokeIndex(method: MutableMethod, definingClass: String, name: String): Int {
    val indexes = method.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == definingClass && ref.name == name
    }.map { it.index }
    check(indexes.size == 1) { "expected one call of $name in ${method.name}, found ${indexes.size}" }
    return indexes.single()
}

/**
 * Checks that [register] is free after [index]: going straight on (no branch, return or throw first), the
 * first later instruction that mentions it writes it without reading it.
 */
private fun checkOverwrittenBeforeRead(method: MutableMethod, index: Int, register: Int) {
    val instructions = method.implementation!!.instructions.toList()
    for (next in index + 1 until instructions.size) {
        val instruction = instructions[next]
        val opcode = instruction.opcode
        check(instruction !is OffsetInstruction && opcode.canContinue()) {
            "control flow at $next before v$register is rewritten in ${method.name}"
        }
        val writes = opcode.setsRegister() && opcode != Opcode.CHECK_CAST // check-cast reads its register too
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

@Suppress("unused")
val callRecordingPatch = patch(
    name = "Call recording",
    description = "Adds a record button to 1-1 and group calls, with optional auto-recording of voice and video calls and auto-sending of 1-1 recordings. Each chat's info lists its recordings, and a call's message has a play button for them.",
    default = true,
) {
    category("Calls")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, nativeCallRecorderPatch, chatInfoRowsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.CALL_RECORDING)
        check(InCallMinimizeButtonFingerprint.matchAll(1..1).size == 1)
        check(CallStateFingerprint.matchAll(1..1).size == 1)
        check(MakeCallFingerprint.matchAll(1..1).size == 1)
        check(IncomingCallFingerprint.matchAll(1..1).size == 1)
        check(CallServiceDestroyFingerprint.matchAll(1..1).size == 1)
        check(MessageSendStateFingerprint.matchAll(1..1).size == 1)
        check(CallVideoStateFingerprint.matchAll(1..1).size == 1)
        check(TextureRendererRenderFrameFingerprint.matchAll(1..1).size == 1)

        // Lifecycle: all three callbacks must live in the same ZaloVoipCallback class.
        val callState = CallStateFingerprint.method
        val makeCall = MakeCallFingerprint.method
        val incoming = IncomingCallFingerprint.method
        check(callState.definingClass == makeCall.definingClass)
        check(callState.definingClass == incoming.definingClass)
        check(mutableClassDefBy(callState.definingClass).superclass == CALL_CALLBACK_BASE)
        check(callState.implementation!!.registerCount >= 2)
        val videoState = CallVideoStateFingerprint.method
        check(videoState.definingClass == callState.definingClass)

        // Video recording: renderer views are TextureViews; the hook needs one scratch register before
        // the parameters (registers 10, parameters this/frame/flag in 26.11.01).
        check(mutableClassDefBy(TEXTURE_VIEW_RENDERER).superclass == "Landroid/view/TextureView;")
        val renderFrame = TextureRendererRenderFrameFingerprint.method
        check(renderFrame.implementation!!.registerCount - 3 >= 1)
        // Pause rule: CallScreen tracks this activity by class name through lifecycle callbacks.
        check(mutableClassDefBy(IN_CALL_ACTIVITY).methods.any { it.name == "onResume" && it.parameterTypes.isEmpty() })

        // Native recorder entry point and the obfuscated peer holder the extension reads reflectively.
        val peerJni = mutableClassDefBy("Lcom/vng/zing/vn/zrtc/PeerJNI;")
        check(peerJni.methods.any {
            it.name == "zrtc_peer_start_record_audio" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("J", "Z", "Ljava/lang/String;")
        })
        val holder = mutableClassDefBy("Ll13;")
        check(holder.fields.any { it.name == "a" && it.type == "Lkek;" })
        check(mutableClassDefBy("Lkek;").fields.any { it.name == "e" && it.type == "J" })

        // Call model members read reflectively by CallRecorder: v() = video call, field n = peer uid.
        val callModel = mutableClassDefBy("Lu8t;")
        check(callModel.methods.any { it.name == "v" && it.parameterTypes.isEmpty() && it.returnType == "Z" })
        check(callModel.fields.any { it.name == "n" && it.type == "J" })
        // xat.a = the 1-1 call session, H = its call id.
        check(mutableClassDefBy("Lxat;").fields.any { it.name == "a" && it.type == "Lyat;" })
        check(mutableClassDefBy("Lyat;").fields.any { it.name == "H" && it.type == "I" })

        // Auto-send: the send-file use case and the members RecordingSender calls reflectively.
        fun hasMethod(type: String, name: String, params: List<String>, returns: String) =
            mutableClassDefBy(type).methods.any {
                it.name == name && it.returnType == returns && it.parameterTypes.map { p -> p.toString() } == params
            }
        fun hasField(type: String, name: String, fieldType: String) =
            mutableClassDefBy(type).fields.any { it.name == name && it.type == fieldType }
        check(hasMethod("Lcom/zing/zalo/MainApplication;", "a", listOf("Lkz4;"), "Ljava/lang/Object;"))
        check(hasMethod("Lugl;", "a", listOf("Ljava/lang/Class;"), "Lkz4;"))
        check(hasField("Lmkn;", "s", "Lcm6;"))
        check(hasField("Lmkn;", "t", "Lwln;"))
        check(hasMethod("Lcm6;", "C", listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;"), "Ljava/lang/Object;"))
        check(hasMethod("Ljca;", "<init>", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
            "J", "J", "J", "Ljava/lang/String;"), "V"))
        check(hasMethod("Lbm6;", "<init>", listOf("Ljava/lang/String;", "Ljca;", "I"), "V"))
        check(hasMethod("Luln;", "<init>", listOf("Lh04;", "Ljava/lang/String;"), "V"))
        check(hasMethod("Lwln;", "d", listOf("Ljava/lang/Object;", "Lp33;"), "V"))
        check(hasField("Lh04;", "b", "Lcom/zing/zalo/data/entity/chat/message/MessageId;"))
        check(hasField("Lcom/zing/zalo/data/entity/chat/message/MessageId;", "a", "Ljava/lang/String;"))

        // Direction: remember whether the call being set up is outgoing or incoming.
        makeCall.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onMakeCall()V")
        incoming.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onIncomingCall()V")
        // Auto-stop when the call ends (6 = ended). p1 is the state int.
        callState.addInstructions(0, "invoke-static {p1}, $CALL_RECORDER->onCallState(I)V")
        // Voice -> video switch while recording (the extension re-checks the call type). p1 is the event.
        videoState.addInstructions(0, "invoke-static {p1}, $CALL_RECORDER->onCallVideoState(I)V")
        // Which TextureView shows the remote / local video and when it last got a frame. v0 is a local
        // that the original code overwrites (const-string) before reading.
        renderFrame.addInstructions(0, """
            iget-object v0, p0, $TEXTURE_VIEW_RENDERER->resourceName:Ljava/lang/String;
            invoke-static {p0, v0}, $CALL_VIDEO_CAPTURE->onRender(Landroid/view/TextureView;Ljava/lang/String;)V
        """.trimIndent())
        // Safety net if the end callback was missed.
        CallServiceDestroyFingerprint.method.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onCallEnded()V")

        // In-call button: right after `this.F.addView(<minimise button>)` at the end of k0().
        val minimize = InCallMinimizeButtonFingerprint.method
        val instructions = minimize.implementation!!.instructions.toList()
        val addViewIndex = instructions.indexOfLast {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.name == "addView" && ref.parameterTypes.map { type -> type.toString() } ==
                listOf("Landroid/view/View;")
        }
        check(addViewIndex >= 0)
        check(instructions[addViewIndex + 1].opcode == Opcode.RETURN_VOID)
        val addView = minimize.getInstruction<FiveRegisterInstruction>(addViewIndex)
        check(addView.registerCount == 2 && addView.registerD < 16)
        // p0 may be clobbered by the minimise-button load (iget-object v4, v4, field), so only the view is passed;
        // the extension unwraps the Activity from its context.
        minimize.addInstructions(addViewIndex + 1, """
            invoke-static {v${addView.registerD}}, $CALL_RECORDING_UI->attach(Landroid/view/View;)V
        """.trimIndent())

        // Send state of every chat message (2..4 sent, 0 failed); the extension filters for its own sends.
        val setSendState = MessageSendStateFingerprint.method
        setSendState.addInstructions(0, "invoke-static {p0, p1}, $RECORDING_SENDER->onMessageState(Ljava/lang/Object;I)V")

        registerHooks(PatchId.CALL_RECORDING, makeCall, incoming, callState, videoState,
            CallServiceDestroyFingerprint.method, minimize)

        applyGroupCallRecording()
        applyCallBubbles()
        // Hot paths (every message / every video frame): crash attribution only, no hit breadcrumb.
        registerTouched(PatchId.CALL_RECORDING, setSendState)
        registerTouched(PatchId.CALL_RECORDING, renderFrame)
        attachNezumiSettings("attachCallRecording")

        // "Call recordings" row in the conversation's ChatInfo list (shared rows hook).
        registerChatInfoRowFeature(PatchId.CALL_RECORDING, RECORDINGS_CHAT_ROW)
    }
}

private const val CHAT_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRow;"
private const val CALL_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowCallTime;"
private const val GROUP_CALL_ROW = "Lcom/zing/zalo/ui/chat/chatrow/ChatRowGroupCall;"

/** Play button on the chat messages of 1-1 and group calls that have a recording. */
private fun applyCallBubbles() {
    fun method(type: String, name: String, params: List<String>) = mutableClassDefBy(type).methods.single {
        it.name == name && it.parameterTypes.map { type -> type.toString() } == params
    }
    fun checkField(type: String, name: String, fieldType: String) =
        check(mutableClassDefBy(type).fields.any { it.name == name && it.type == fieldType }) { "$type->$name" }
    // Members CallBubble reads reflectively: row.i = message, its k = time, c = sender, b.c = conversation,
    // F1 = content, whose l = call info (d = seconds, f = call id).
    checkField(CHAT_ROW, "i", "Lh04;")
    checkField("Lh04;", "k", "J")
    checkField("Lh04;", "c", "Ljava/lang/String;")
    checkField("Lh04;", "F1", "Lrf4;")
    checkField("Lcom/zing/zalo/data/entity/chat/message/MessageId;", "c", "Ljava/lang/String;")
    checkField("Lvg4;", "l", "Lwi2;")
    checkField("Lwi2;", "d", "J")
    checkField("Lwi2;", "f", "I")
    checkField(CHAT_ROW, "K", "Z") // measured
    // Q and R = left and right edge of the bubble, M6 = paint of its lines.
    for (name in listOf("Q", "R")) checkField(CHAT_ROW, name, "I")
    checkField(CHAT_ROW, "M6", "Landroid/graphics/Paint;")
    // F7 = has "Call back", R7 = its paint.
    checkField(CALL_ROW, "F7", "Z")
    checkField(CALL_ROW, "R7", "Lnim;")
    // "Join": F7, G7 = left and top, D7, E7 = width and height, x7 = its paint.
    for (name in listOf("F7", "G7", "D7", "E7")) checkField(GROUP_CALL_ROW, name, "I")
    checkField(GROUP_CALL_ROW, "x7", "Lnim;")

    fun MutableMethod.superCall() = implementation!!.instructions.withIndex().single { (_, instruction) ->
        (instruction.opcode == Opcode.INVOKE_SUPER || instruction.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            ((instruction as ReferenceInstruction).reference as MethodReference).name == name
    }.index

    // 1-1. w1(int, int, int, kp7) measures the bubble; p1 is overwritten or unused after the super call.
    val measureCall = method(CALL_ROW, "w1", listOf("I", "I", "I", "Lkp7;"))
    val measured = measureCall.superCall()
    check(measureCall.getInstruction(measured + 1).opcode == Opcode.IGET_BOOLEAN &&
        measureCall.getInstruction<TwoRegisterInstruction>(measured + 1).registerA ==
        measureCall.implementation!!.registerCount - 4)
    measureCall.addInstructions(measured + 1, """
        iget p1, p4, Lkp7;->b:I
        invoke-static {p0, p1}, $CALL_BUBBLE->callHeight(Landroid/view/View;I)I
        move-result p1
        iput p1, p4, Lkp7;->b:I
    """.trimIndent())
    // f1(boolean, int, int bottom, int, int) lays it out and passes the bottom on to the super call.
    val layoutCall = method(CALL_ROW, "f1", listOf("Z", "I", "I", "I", "I"))
    val laidOut = layoutCall.superCall()
    val bottom = layoutCall.getInstruction<RegisterRangeInstruction>(laidOut).startRegister + 3
    layoutCall.addInstructions(laidOut, """
        invoke-static {p0, v$bottom}, $CALL_BUBBLE->callBottom(Landroid/view/View;I)I
        move-result v$bottom
    """.trimIndent())
    // T(Canvas) draws it.
    val drawCall = method(CALL_ROW, "T", listOf("Landroid/graphics/Canvas;"))
    drawCall.addInstructions(drawCall.superCall() + 1,
        "invoke-static {p0, p1}, $CALL_BUBBLE->drawCall(Landroid/view/View;Landroid/graphics/Canvas;)V")

    // Group. z1(int, int, kp7) measures the content: `iget p0, p0, E7` + `add-int/2addr height, p0` adds "Join" last.
    val measureGroup = method(GROUP_CALL_ROW, "z1", listOf("I", "I", "Lkp7;"))
    val join = measureGroup.implementation!!.instructions.withIndex().single { (_, instruction) ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        instruction.opcode == Opcode.IGET && field?.definingClass == GROUP_CALL_ROW && field.name == "E7"
    }.index
    val joinLoad = measureGroup.getInstruction<TwoRegisterInstruction>(join)
    val sum = measureGroup.getInstruction<TwoRegisterInstruction>(join + 1)
    check(joinLoad.registerB == measureGroup.implementation!!.registerCount - 4)
    check(sum.opcode == Opcode.ADD_INT_2ADDR && sum.registerB == joinLoad.registerA && sum.registerA != joinLoad.registerB)
    measureGroup.addInstructions(join, """
        invoke-static {p0, v${sum.registerA}}, $CALL_BUBBLE->groupHeight(Landroid/view/View;I)I
        move-result v${sum.registerA}
    """.trimIndent())
    // W(Canvas) draws it.
    val drawGroup = method(GROUP_CALL_ROW, "W", listOf("Landroid/graphics/Canvas;"))
    drawGroup.addInstructions(0,
        "invoke-static {p0, p1}, $CALL_BUBBLE->drawGroup(Landroid/view/View;Landroid/graphics/Canvas;)V")

    // Q1(x, y, action, event): touches inside a bubble. True on "down" keeps the bubble's own click (call back)
    // from firing. v0 is written before it is read.
    val touch = method(CHAT_ROW, "Q1", listOf("F", "F", "I", "Landroid/view/MotionEvent;"))
    check(touch.implementation!!.registerCount - 5 >= 1)
    touch.addInstructionsWithLabels(0, """
        invoke-static/range {p0 .. p4}, $CALL_BUBBLE->onTouch(Landroid/view/View;FFILandroid/view/MotionEvent;)Z
        move-result v0
        if-eqz v0, :nezumi_bubble_original
        return v0
    """.trimIndent(), ExternalLabel("nezumi_bubble_original", touch.getInstruction(0)))
    // Every frame / every touch: crash attribution only, no hit breadcrumb.
    for (hooked in listOf(measureCall, layoutCall, drawCall, measureGroup, drawGroup, touch)) registerTouched(PatchId.CALL_RECORDING, hooked)
}

/** Group call recording: Java audio switch, audio taps, record button on GroupCallActivity, group lifecycle. */
private fun applyGroupCallRecording() {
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

    // Group flag read by the Java audio switch, and the members GroupCallRecorder reads reflectively.
    fun hasField(type: String, name: String, fieldType: String, static: Boolean = false) =
        mutableClassDefBy(type).fields.any {
            it.name == name && it.type == fieldType && (!static || AccessFlags.STATIC.isSet(it.accessFlags))
        }
    fun hasMethod(type: String, name: String, returns: String) =
        mutableClassDefBy(type).methods.any { it.name == name && it.parameterTypes.isEmpty() && it.returnType == returns }
    check(hasField("Lf9t;", "B", "Z", static = true))
    // Option "Chỉ ghi hình người bên kia": GroupVideoScene finds the own tile by its ViewHolder's uid.
    check(mutableClassDefBy("Landroidx/recyclerview/widget/RecyclerView;").methods.any {
        it.name == "o0" && AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/view/View;") &&
            it.returnType == "Landroidx/recyclerview/widget/o;"
    })
    check(mutableClassDefBy("Lb4t;").superclass == "Landroidx/recyclerview/widget/o;")
    check(hasField("Lb4t;", "K", "Liul;"))
    check(hasField("Liul;", "a", "I"))
    check(hasField("Lhul;", "m", "I", static = true))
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
    check(hasField("Lhat;", "t", "I"))
    check(hasField("Lhat;", "y", "I"))
    check(hasField(AUDIO_TRACK, "byteBuffer", BYTE_BUFFER))
    check(hasField(AUDIO_RECORD, "byteBuffer", BYTE_BUFFER))
    // Pause rule / call screen tracking: the activity is matched by class name.
    check(mutableClassDefBy(GROUP_CALL_ACTIVITY).methods.any { it.name == "onResume" && it.parameterTypes.isEmpty() })

    // Java audio only while f9t.B says group call (1-1 calls keep OpenSL ES and the native recorder). v0 is
    // the only local of both methods (.registers 2) and nothing is read before the original first instruction.
    LowLatencyOutputFingerprint.method.let { method ->
        check(method.implementation!!.registerCount - 1 >= 1) // one local (v0) besides p0
        method.addInstructionsWithLabels(0, """
            sget-boolean v0, $GROUP_FLAG
            invoke-static {v0}, $GROUP_CALL_RECORDER->forceJavaAudio(Z)Z
            move-result v0
            if-eqz v0, :nezumi_low_latency_original
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("nezumi_low_latency_original", method.getInstruction(0)))
    }
    OpenSlBlacklistFingerprint.method.let { method ->
        check(method.implementation!!.registerCount >= 1)
        method.addInstructionsWithLabels(0, """
            sget-boolean v0, $GROUP_FLAG
            invoke-static {v0}, $GROUP_CALL_RECORDER->forceJavaAudio(Z)Z
            move-result v0
            if-eqz v0, :nezumi_opensl_original
            const/4 v0, 0x1
            return v0
        """.trimIndent(), ExternalLabel("nezumi_opensl_original", method.getInstruction(0)))
    }

    // Buffer format (sampleRate p1, channels p2) and teardown of the audio module, which is re-created 2-3
    // times per call. The classes are package-private, so only primitives and ByteBuffers reach the extension.
    val playoutInit = PlayoutInitFingerprint.method
    check(playoutInit.implementation!!.registerCount - 1 < 16) // p2 within invoke range
    playoutInit.addInstructions(0, "invoke-static {p1, p2}, $GROUP_CALL_RECORDER->onPlayoutInit(II)V")
    val recordInit = RecordInitFingerprint.method
    check(recordInit.implementation!!.registerCount - 2 < 16) // p2 within invoke range
    recordInit.addInstructions(0, "invoke-static {p1, p2}, $GROUP_CALL_RECORDER->onRecordInit(II)V")
    val playoutStop = PlayoutStopFingerprint.method
    playoutStop.addInstructions(0, "invoke-static {}, $GROUP_CALL_RECORDER->onPlayoutStop()V")
    val recordStop = RecordStopFingerprint.method
    recordStop.addInstructions(0, "invoke-static {}, $GROUP_CALL_RECORDER->onRecordStop()V")

    // Playout tap, right after `nativeGetPlayoutData(capacity, nativeAudioTrack)` on the track (v4, capacity v2
    // in 26.11.01). The low half of the consumed wide argument (v5) is free: the try block rewrites it with
    // `iget-object v5, v4, audioTrack` before any read.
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

    // Mic tap, right before `iget-wide v2, v1, nativeAudioRecord` + `nativeDataIsRecorded(bytes v0, ...)` on the
    // record (v1). The wide pair (v2) is rewritten by that iget-wide, so it is free here.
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

    // Record button: right after `y1.addView(R1)` (the chevron) in GroupCallActivity.onCreate. Found by its
    // registers in the current instructions, so the AMOLED patch's edit of this method does not shift it.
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
    check(chevron < 16)
    groupOnCreate.addInstructions(chevronAddIndex + 1,
        "invoke-static {v$chevron}, $CALL_RECORDING_UI->attach(Landroid/view/View;)V")

    // Group lifecycle: connected -> auto-record check; end -> stop and save.
    val confirmed = GroupCallConfirmedFingerprint.method
    val joined = GroupCallJoinMeetingSuccessFingerprint.method
    val ended = GroupCallEndFingerprint.method
    confirmed.addInstructions(0, "invoke-static {}, $GROUP_CALL_RECORDER->onGroupConnected()V")
    joined.addInstructions(0, "invoke-static {}, $GROUP_CALL_RECORDER->onGroupConnected()V")
    ended.addInstructions(0, "invoke-static {}, $GROUP_CALL_RECORDER->onGroupCallEnd()V")

    registerHooks(PatchId.CALL_RECORDING, LowLatencyOutputFingerprint.method, OpenSlBlacklistFingerprint.method,
        playoutInit, recordInit, playoutStop, recordStop, groupOnCreate, confirmed, joined, ended)
    // Audio threads (every 10 ms): crash attribution only, no hit breadcrumb.
    registerTouched(PatchId.CALL_RECORDING, trackRun)
    registerTouched(PatchId.CALL_RECORDING, recordRun)
}
