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
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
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
import com.android.tools.smali.dexlib2.iface.reference.StringReference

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

// ZaloVoipCallback.onCallVideoState(int): camera/video events of the 1-1 call (JNI callback name).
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

// ---- Pure-Java WebRTC audio tap (1-1 & group calls) + group lifecycle ----
// Whenever call recording is enabled, WebRTC is switched to its safe Java audio path (AudioTrack/AudioRecord)
// and both Java buffers are tapped by JavaAudioCaptureSession.

private const val GROUP_CALL_ACTIVITY = "Lzm/voip/ui/incall/GroupCallActivity;"
private const val GROUP_CALLBACK_BASE = "Lcom/vng/zing/vn/zrtc/GroupCallback;"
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

internal val callRecordingPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CALL_RECORDING)
        installSharedConversationMenuHook(PatchId.CALL_RECORDING)
        enableConversationMenuContributor("isCallRecordingPatchApplied")
        registerChatInfoRowFeature(PatchId.CALL_RECORDING, RECORDING_LIBRARY)
        check(InCallMinimizeButtonFingerprint.matchAll(1..1).size == 1)
        check(CallStateFingerprint.matchAll(1..1).size == 1)
        check(MakeCallFingerprint.matchAll(1..1).size == 1)
        check(IncomingCallFingerprint.matchAll(1..1).size == 1)
        check(ZaloVoipAndMessageAnchor.CallServiceDestroyFingerprint.matchAll(1..1).size == 1)
        check(CallVideoStateFingerprint.matchAll(1..1).size == 1)
        check(TextureRendererRenderFrameFingerprint.matchAll(1..1).size == 1)

        // Lifecycle: all callbacks live in the same CallCallback subclass.
        val callState = CallStateFingerprint.method
        val makeCall = MakeCallFingerprint.method
        val incoming = IncomingCallFingerprint.method
        check(callState.definingClass == makeCall.definingClass)
        check(callState.definingClass == incoming.definingClass)
        val callbackCls = mutableClassDefBy(callState.definingClass)
        check(callbackCls.superclass == CALL_CALLBACK_BASE)
        check(callState.implementation!!.registerCount >= 2)
        val videoState = CallVideoStateFingerprint.method
        check(videoState.definingClass == callState.definingClass)

        // Video recording: renderer views are TextureViews; the hook needs one scratch register before params.
        check(mutableClassDefBy(TEXTURE_VIEW_RENDERER).superclass == "Landroid/view/TextureView;")
        val renderFrame = TextureRendererRenderFrameFingerprint.method
        check(renderFrame.implementation!!.registerCount - 3 >= 1)
        // Pause rule: CallScreen tracks this activity by class name through lifecycle callbacks.
        check(mutableClassDefBy(IN_CALL_ACTIVITY).methods.any { it.name == "onResume" && it.parameterTypes.isEmpty() })

        fun descToBinary(desc: String) = desc.removePrefix("L").removeSuffix(";").replace('/', '.')

        // Structurally resolve & bake 1-1 peer holder + CallCallback subclass + call model (zero R8 pins).
        val peerChain = ZaloVoipAndMessageAnchor.resolvePeerHolderChain()
        bakeStringStub(CALL_RECORDER, "bakedPeerHolderClass", descToBinary(peerChain.holderGetter.definingClass))
        bakeStringStub(CALL_RECORDER, "bakedPeerHolderGetter", peerChain.holderGetter.name)
        bakeStringStub(CALL_RECORDER, "bakedPeerFieldName", peerChain.peerField.name)
        bakeStringStub(CALL_RECORDER, "bakedCallCallbackClass", descToBinary(callState.definingClass))

        // Structurally resolve & bake VoIP manager (f9t) + native ACTION_NOTI_END_CALL handler for SmartCallShield (zero R8 pins).
        var voipManagerClass: String? = null
        var voipManagerGetter: String? = null
        var voipProfileField: String? = null
        var endCallMethodName: String? = null
        classDefForEach { cls ->
            if (voipManagerClass != null) return@classDefForEach
            val staticGetter = cls.methods.firstOrNull { g ->
                AccessFlags.STATIC.isSet(g.accessFlags) &&
                    g.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                    g.returnType == cls.type
            } ?: return@classDefForEach
            val profField = cls.fields.firstOrNull { f ->
                f.type == "Lcom/zing/zalo/control/ContactProfile;"
            } ?: return@classDefForEach
            val endMethod = cls.methods.firstOrNull { m ->
                m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Landroid/content/Intent;") &&
                    m.implementation?.instructions?.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                            "m.voip.api.action.ACTION_NOTI_END_CALL"
                    } == true
            }
            if (endMethod != null) {
                voipManagerClass = cls.type
                voipManagerGetter = staticGetter.name
                voipProfileField = profField.name
                endCallMethodName = endMethod.name
            }
        }
        val resolvedVoipMgr = voipManagerClass
        val resolvedVoipGetter = voipManagerGetter
        val resolvedVoipProf = voipProfileField
        val resolvedEndMethod = endCallMethodName
        check(resolvedVoipMgr != null && resolvedVoipGetter != null && resolvedVoipProf != null && resolvedEndMethod != null) {
            "CallRecordingPatch: could not structurally resolve VoIP manager ACTION_NOTI_END_CALL handler"
        }
        bakeStringStub(SMART_CALL_SHIELD, "bakedVoipManagerClass", descToBinary(resolvedVoipMgr))
        bakeStringStub(SMART_CALL_SHIELD, "bakedVoipManagerGetter", resolvedVoipGetter)
        bakeStringStub(SMART_CALL_SHIELD, "bakedVoipProfileField", resolvedVoipProf)
        bakeStringStub(SMART_CALL_SHIELD, "bakedEndCallMethod", resolvedEndMethod)

        val callModelGetter = callbackCls.methods.single { it.name == "c" && it.parameterTypes.isEmpty() }
        val callModel = classDefBy(callModelGetter.returnType)
        check(callModel.methods.any { it.name == "v" && it.parameterTypes.isEmpty() && it.returnType == "Z" })
        check(callModel.fields.any { it.type == "J" })

        // Structurally resolve & bake Zalo's chat message entity and send-file DI pipeline for RecordingSender.
        val messageType = ZaloVoipAndMessageAnchor.resolveMessageEntityClass()
        val messageCls = mutableClassDefBy(messageType)
        val setSendState = messageCls.methods.singleOrNull {
            it.name == "a7" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
        } ?: messageCls.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                m.implementation?.instructions?.let { insns ->
                    insns.firstOrNull()?.opcode == Opcode.IGET_OBJECT &&
                        insns.count() <= 20 &&
                        insns.any { it.opcode == Opcode.INSTANCE_OF } &&
                        insns.any { it.opcode == Opcode.IF_EQ } &&
                        insns.any { it.opcode == Opcode.IPUT } &&
                        insns.none { it.toString().contains("JSONObject") }
                } == true
        }
        check(messageCls.fields.any { it.name == "b" && it.type == ZALO_MESSAGE_ID })
        check(classDefBy(ZALO_MESSAGE_ID).fields.any { it.name == "a" && it.type == "Ljava/lang/String;" })

        val mainAppGet = classDefBy(ZALO_MAIN_APP_CLASS).methods.single {
            it.name == "a" && it.parameterTypes.size == 1 && it.returnType == "Ljava/lang/Object;"
        }
        val kClassType = mainAppGet.parameterTypes.single().toString()
        var kClassOfType: String? = null
        val fileInfoCandidates = mutableListOf<String>()
        val queueParamsCandidates = mutableListOf<String>()
        val useCaseCandidates = mutableListOf<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.methods.any { m ->
                    AccessFlags.STATIC.isSet(m.accessFlags) && m.name == "a" &&
                        m.returnType == kClassType &&
                        m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Class;")
                }
            ) {
                kClassOfType = cls.type
            }
            if (cls.methods.any { m ->
                    m.name == "<init>" && m.returnType == "V" &&
                        m.parameterTypes.map(CharSequence::toString) == listOf(
                            "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
                            "J", "J", "J", "Ljava/lang/String;",
                        )
                }
            ) {
                fileInfoCandidates += cls.type
            }
            if (cls.methods.any { m ->
                    m.name == "<init>" && m.returnType == "V" &&
                        m.parameterTypes.map(CharSequence::toString) == listOf(messageType, "Ljava/lang/String;")
                }
            ) {
                queueParamsCandidates += cls.type
            }
            val factoryField = cls.fields.firstOrNull { it.name == "s" && it.type.startsWith("L") }
            val queueField = cls.fields.firstOrNull { it.name == "t" && it.type.startsWith("L") }
            if (factoryField != null && queueField != null) {
                val factoryCls = classDefByOrNull(factoryField.type)
                val queueCls = classDefByOrNull(queueField.type)
                val hasFactoryBuild = factoryCls?.methods?.any { m ->
                    m.name == "C" && m.returnType == "Ljava/lang/Object;" &&
                        m.parameterTypes.map(CharSequence::toString) ==
                            listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;")
                } == true
                val queueSend = queueCls?.methods?.singleOrNull { m ->
                    m.name == "d" && m.returnType == "V" && m.parameterTypes.size == 2 &&
                        m.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                        m.parameterTypes[1].toString().startsWith("L")
                }
                if (hasFactoryBuild && queueSend != null) {
                    useCaseCandidates += cls.type to queueSend.parameterTypes[1].toString()
                }
            }
        }

        val resolvedKClassOf = checkNotNull(kClassOfType) { "Kotlin KClass factory for $kClassType not found" }
        val factoryPairs = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            for (fi in fileInfoCandidates) {
                if (cls.methods.any { m ->
                        m.name == "<init>" && m.returnType == "V" &&
                            m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", fi, "I")
                    }
                ) {
                    factoryPairs += fi to cls.type
                }
            }
        }
        val (fileInfoType, factoryParamsType) = factoryPairs.distinct().single()
        val queueParamsType = queueParamsCandidates.singleOrNull()
            ?: queueParamsCandidates.single { desc ->
                classDefBy(desc).methods.any { m ->
                    m.implementation?.instructions?.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "chat_send"
                    } == true
                }
            }
        val useCasePair = useCaseCandidates.distinct().singleOrNull()
        if (useCasePair != null) {
            val (sendFileUseCaseType, sendCallbackType) = useCasePair
            bakeStringStub(RECORDING_SENDER, "bakedKClassOf", descToBinary(resolvedKClassOf))
            bakeStringStub(RECORDING_SENDER, "bakedKClass", descToBinary(kClassType))
            bakeStringStub(RECORDING_SENDER, "bakedSendFileUseCase", descToBinary(sendFileUseCaseType))
            bakeStringStub(RECORDING_SENDER, "bakedFileInfo", descToBinary(fileInfoType))
            bakeStringStub(RECORDING_SENDER, "bakedFactoryParams", descToBinary(factoryParamsType))
            bakeStringStub(RECORDING_SENDER, "bakedMessageClass", descToBinary(messageType))
            bakeStringStub(RECORDING_SENDER, "bakedQueueParams", descToBinary(queueParamsType))
            bakeStringStub(RECORDING_SENDER, "bakedCallbackClass", descToBinary(sendCallbackType))
        }

        // Direction: remember whether the call being set up is outgoing or incoming.
        makeCall.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onMakeCall()V")
        incoming.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onIncomingCall()V")
        // Auto-stop when the call ends (6 = ended). p1 is the state int.
        callState.addInstructions(0, "invoke-static {p1}, $CALL_RECORDER->onCallState(I)V")
        // Voice -> video switch while recording (the extension re-checks the call type). p1 is the event.
        videoState.addInstructions(0, "invoke-static {p1}, $CALL_RECORDER->onCallVideoState(I)V")
        // Which TextureView shows the remote / local video and when it last got a frame.
        renderFrame.addInstructions(0, """
            iget-object v0, p0, $TEXTURE_VIEW_RENDERER->resourceName:Ljava/lang/String;
            invoke-static {p0, v0}, $CALL_VIDEO_CAPTURE->onRender(Landroid/view/TextureView;Ljava/lang/String;)V
        """.trimIndent())
        // Safety net if the end callback was missed.
        val serviceDestroy = ZaloVoipAndMessageAnchor.CallServiceDestroyFingerprint.method
        serviceDestroy.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onCallEnded()V")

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
        check(addView.registerCount == 2)
        minimize.addInstructions(addViewIndex + 1, """
            invoke-static/range {v${addView.registerD} .. v${addView.registerD}}, $CALL_RECORDING_UI->attach(Landroid/view/View;)V
        """.trimIndent())

        // Send state of every chat message (2..4 sent, 0 failed); the extension filters for its own sends.
        setSendState.addInstructions(0, "invoke-static {p0, p1}, $RECORDING_SENDER->onMessageState(Ljava/lang/Object;I)V")

        registerHooks(PatchId.CALL_RECORDING, makeCall, incoming, callState, videoState,
            serviceDestroy, minimize)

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

    // Structurally resolve group callback holder, group model, and group peer holder (zero R8 pins).
    fun hasField(type: String, name: String, fieldType: String, static: Boolean = false) =
        classDefBy(type).fields.any {
            it.name == name && it.type == fieldType && (!static || AccessFlags.STATIC.isSet(it.accessFlags))
        }
    val groupCallback = GroupCallConfirmedFingerprint.method.definingClass
    check(groupCallback == GroupCallJoinMeetingSuccessFingerprint.method.definingClass)
    check(groupCallback == GroupCallEndFingerprint.method.definingClass)
    val groupModelType = classDefBy(groupCallback).methods.single {
        it.name == "a" && it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
    }.returnType
    check(hasField(groupModelType, "H", "I"))
    check(hasField(groupModelType, "j", "Ljava/lang/String;"))
    check(hasField(groupModelType, "J", "Z"))

    var groupCallbackHolderType: String? = null
    var groupPeerHolderType: String? = null
    classDefForEach { cls ->
        if (cls.fields.any { f -> f.name == "a" && f.type == groupCallback && AccessFlags.STATIC.isSet(f.accessFlags) }) {
            groupCallbackHolderType = cls.type
        }
        val hasSingleton = cls.methods.any { m ->
            m.name == "a" && m.parameterTypes.isEmpty() && m.returnType == cls.type && AccessFlags.STATIC.isSet(m.accessFlags)
        }
        val hasInCall = cls.methods.any { m ->
            m.name == "b" && m.parameterTypes.isEmpty() && m.returnType == "Z" &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "group_call_peer_is_in_call"
                } == true
        }
        if (hasSingleton && hasInCall) {
            groupPeerHolderType = cls.type
        }
    }
    val resolvedGroupHolder = checkNotNull(groupCallbackHolderType) { "GroupCallback holder for $groupCallback not found" }
    val resolvedGroupPeerHolder = checkNotNull(groupPeerHolderType) { "GroupCallPeerJNI in-call holder not found" }
    bakeStringStub(GROUP_CALL_RECORDER, "bakedGroupCallbackHolder", resolvedGroupHolder.removePrefix("L").removeSuffix(";").replace('/', '.'))
    bakeStringStub(GROUP_CALL_RECORDER, "bakedGroupPeerHolder", resolvedGroupPeerHolder.removePrefix("L").removeSuffix(";").replace('/', '.'))

    // Structurally resolve GroupInfo singleton holder + groupName / groupId fields (zero R8 pins).
    var groupInfoType: String? = null
    var groupInfoNameField: String? = null
    var groupInfoIdField: String? = null
    classDefForEach { cls ->
        if (groupInfoType != null) return@classDefForEach
        for (m in cls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            var foundId: String? = null
            var foundName: String? = null
            for (i in insns.indices) {
                val str = ((insns[i] as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                val next = insns.getOrNull(i + 1)
                val fRef = (next as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (fRef.definingClass != cls.type) continue
                if (str == "groupId" && (next.opcode == Opcode.IGET || next.opcode == Opcode.IGET_OBJECT || next.opcode == Opcode.IGET_WIDE)) {
                    foundId = fRef.name
                } else if (str == "groupName" && next.opcode == Opcode.IGET_OBJECT && fRef.type == "Ljava/lang/String;") {
                    foundName = fRef.name
                }
            }
            if (foundId != null && foundName != null) {
                groupInfoType = cls.type
                groupInfoIdField = foundId
                groupInfoNameField = foundName
                break
            }
        }
    }
    if (groupInfoType != null) {
        var groupInfoHolderType: String? = null
        classDefForEach { cls ->
            if (groupInfoHolderType != null) return@classDefForEach
            if (cls.fields.any { f -> f.name == "a" && f.type == groupInfoType && AccessFlags.STATIC.isSet(f.accessFlags) }) {
                groupInfoHolderType = cls.type
            }
        }
        val resolvedGroupInfoHolder = groupInfoHolderType
        val resolvedGroupNameField = groupInfoNameField
        val resolvedGroupIdField = groupInfoIdField
        if (resolvedGroupInfoHolder != null && resolvedGroupNameField != null && resolvedGroupIdField != null) {
            bakeStringStub(GROUP_CALL_RECORDER, "bakedGroupInfoHolder",
                resolvedGroupInfoHolder.removePrefix("L").removeSuffix(";").replace('/', '.'))
            bakeStringStub(GROUP_CALL_RECORDER, "bakedGroupInfoNameField", resolvedGroupNameField)
            bakeStringStub(GROUP_CALL_RECORDER, "bakedGroupInfoIdField", resolvedGroupIdField)
        }
    }

    check(hasField(AUDIO_TRACK, "byteBuffer", BYTE_BUFFER))
    check(hasField(AUDIO_RECORD, "byteBuffer", BYTE_BUFFER))
    // Pause rule / call screen tracking: the activity is matched by class name.
    check(mutableClassDefBy(GROUP_CALL_ACTIVITY).methods.any { it.name == "onResume" && it.parameterTypes.isEmpty() })

    // Force WebRTC's safe Java AudioTrack/AudioRecord path for BOTH 1-1 and group calls via 0-arg
    // GroupCallRecorder.forceJavaAudio()Z (reads group flag inside Java; zero hardcoded R8 field in Smali).
    LowLatencyOutputFingerprint.method.let { method ->
        check(method.implementation!!.registerCount - 1 >= 1) // one local (v0) besides p0
        method.addInstructionsWithLabels(0, """
            invoke-static {}, $GROUP_CALL_RECORDER->forceJavaAudio()Z
            move-result v0
            if-eqz v0, :zaxor_low_latency_original
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("zaxor_low_latency_original", method.getInstruction(0)))
    }
    OpenSlBlacklistFingerprint.method.let { method ->
        check(method.implementation!!.registerCount >= 1)
        method.addInstructionsWithLabels(0, """
            invoke-static {}, $GROUP_CALL_RECORDER->forceJavaAudio()Z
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
