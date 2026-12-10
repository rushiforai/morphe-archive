/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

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

// ZmInCallActivity.j0(): builds the top-left minimise button (id call_minimizeBtn, chevron icon)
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

// vsv.onCallVideoState(int): camera/video events of the 1-1 call (JNI callback name). The group callback has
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
private object MessageSendStateFingerprint : Fingerprint(
    definingClass = "Lh04;",
    name = "a7",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I"),
)

// ---- Pure-Java WebRTC audio tap (1-1 & group calls) + group lifecycle ----
// Neither 1-1 nor group calls use Zalo's unmaintained native PeerJNI.zrtc_peer_start_record_audio
// (which segfaulted in webrtc::FileRecorderImpl::RecordMixAudioToFile / __memmove_aarch64_nt on
// modern Android). Whenever call recording is enabled, WebRTC is switched to its safe Java audio
// path (AudioTrack/AudioRecord) and both Java buffers are tapped by JavaAudioCaptureSession.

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

// Overrides in Zalo's GroupCallback subclass (cfv); the names are JNI callbacks, so they are not obfuscated.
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
    description = "Adds a record button to the Zalo call screen for 1-1 and group calls, with options to auto-record voice, " +
        "video and/or group calls and to auto-send each 1-1 recording to the other person. Voice recordings are saved as " +
        "m4a (AAC) or ogg (Opus) in Music/ZaloRecordings; video calls (1-1, and group calls while a camera is on) can be " +
        "recorded with picture as mp4 in Movies/ZaloRecordings. " +
        "A popup shows how each recording is processed, saved and sent; it can be hidden into a chip and reopened.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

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

        // Active 1-1 peer holder checked reflectively by CallRecorder.peerHandle() to confirm an active call.
        val holder = mutableClassDefBy("Ll13;")
        check(holder.methods.any {
            it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Ll13;" && AccessFlags.STATIC.isSet(it.accessFlags)
        })
        check(holder.fields.any { it.name == "a" && it.type == "Lkek;" })

        // Call model members read reflectively by CallRecorder: v() = video call, field n = peer uid.
        val callModel = mutableClassDefBy("Lu8t;")
        check(callModel.methods.any { it.name == "v" && it.parameterTypes.isEmpty() && it.returnType == "Z" })
        check(callModel.fields.any { it.name == "n" && it.type == "J" })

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

        // In-call button: right after `this.F.addView(this.R2)` at the end of j0().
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
        // p0 is clobbered by the R2 load in 26.11.01 (iget-object v4, v4, R2), so only the view is passed;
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
        // Hot paths (every message / every video frame): crash attribution only, no hit breadcrumb.
        registerTouched(PatchId.CALL_RECORDING, setSendState)
        registerTouched(PatchId.CALL_RECORDING, renderFrame)
        attachZaxorSettings("attachCallRecording")
    }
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
    // Pause rule / call screen tracking: the activity is matched by class name.
    check(mutableClassDefBy(GROUP_CALL_ACTIVITY).methods.any { it.name == "onResume" && it.parameterTypes.isEmpty() })

    // Force WebRTC's safe Java AudioTrack/AudioRecord path for BOTH 1-1 and group calls whenever
    // call recording (button or auto-record) is active, so JavaAudioCaptureSession can tap both
    // streams cleanly without ever invoking Zalo's crashing native FileRecorderImpl. v0 is the
    // only local of both methods (.registers 2) and nothing is read before the original first instruction.
    LowLatencyOutputFingerprint.method.let { method ->
        check(method.implementation!!.registerCount - 1 >= 1) // one local (v0) besides p0
        method.addInstructionsWithLabels(0, """
            sget-boolean v0, $GROUP_FLAG
            invoke-static {v0}, $GROUP_CALL_RECORDER->forceJavaAudio(Z)Z
            move-result v0
            if-eqz v0, :zaxor_low_latency_original
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("zaxor_low_latency_original", method.getInstruction(0)))
    }
    OpenSlBlacklistFingerprint.method.let { method ->
        check(method.implementation!!.registerCount >= 1)
        method.addInstructionsWithLabels(0, """
            sget-boolean v0, $GROUP_FLAG
            invoke-static {v0}, $GROUP_CALL_RECORDER->forceJavaAudio(Z)Z
            move-result v0
            if-eqz v0, :zaxor_opensl_original
            const/4 v0, 0x1
            return v0
        """.trimIndent(), ExternalLabel("zaxor_opensl_original", method.getInstruction(0)))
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
