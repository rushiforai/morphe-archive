/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.Method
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
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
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
            val staticGetter = cls.methods.singleOrNull { g ->
                AccessFlags.STATIC.isSet(g.accessFlags) &&
                    g.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                    g.returnType == cls.type
            } ?: return@classDefForEach
            val profField = cls.fields.singleOrNull { f ->
                f.type == "Lcom/zing/zalo/control/ContactProfile;"
            } ?: return@classDefForEach
            val endMethod = cls.methods.singleOrNull { m ->
                m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "Landroid/content/Intent;") &&
                    m.implementation?.instructions?.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                            "m.voip.api.action.ACTION_NOTI_END_CALL"
                    } == true
            }
            if (endMethod != null) {
                check(voipManagerClass == null) { "Ambiguous VoIP manager" }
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

        val callbackGetter = callbackCls.methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == callbackCls.type
        }
        val callModelGetter = callbackCls.methods.single {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() &&
                it.returnType.startsWith("L") && it.returnType != "Ljava/lang/String;"
        }
        val callModel = classDefBy(callModelGetter.returnType)
        val displayName = callModel.methods.singleOrNull(::isPeerDisplayName)
            ?: error("Call recording: expected one display formatter that reads the peer UID")
        val nameCode = displayName.implementation!!.instructions.toList()
        val peerUid = nameCode.filter { it.opcode == Opcode.IGET_WIDE }.map {
            (it as ReferenceInstruction).reference as FieldReference
        }.distinct().single { it.definingClass == callModel.type && it.type == "J" }
        val formatter = nameCode.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.single {
            it.definingClass == callModel.type && it.returnType == "Ljava/lang/String;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I")
        }
        val fallback = callModel.methods.single { it.name == formatter.name && it.parameterTypes == formatter.parameterTypes }
            .implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.distinct().single {
                it.definingClass == callModel.type && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
            }
        bakeStringStub(CALL_RECORDER, "bakedCallbackGetter", callbackGetter.name)
        bakeStringStub(CALL_RECORDER, "bakedModelGetter", callModelGetter.name)
        bakeStringStub(CALL_RECORDER, "bakedPeerUid", peerUid.name)
        bakeStringStub(CALL_RECORDER, "bakedDisplayName", displayName.name)
        bakeStringStub(CALL_RECORDER, "bakedFallbackName", fallback.name)
        bakeStringStub(CALL_RECORDER, "bakedConnected", callModel.methods.single { isCallFlag(it, 5L) }.name)
        bakeStringStub(CALL_RECORDER, "bakedVideo", callModel.methods.single { isCallFlag(it, 1L) }.name)

        // Structurally resolve & bake Zalo's chat message entity and send-file DI pipeline for RecordingSender.
        val messageType = ZaloVoipAndMessageAnchor.resolveMessageEntityClass()
        val messageCls = mutableClassDefBy(messageType)
        val setSendState = messageCls.methods.single { m ->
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
        val messageId = messageCls.fields.single { it.type == ZALO_MESSAGE_ID && !AccessFlags.STATIC.isSet(it.accessFlags) }
        val idCtor = classDefBy(ZALO_MESSAGE_ID).methods.single {
            it.name == "<init>" && it.parameterList() == List(4) { "Ljava/lang/String;" }
        }.implementation!!
        val clientId = idCtor.instructions.filterIsInstance<TwoRegisterInstruction>().single { ins ->
            ins.opcode == Opcode.IPUT_OBJECT && ins.registerA == idCtor.registerCount - 4 &&
                ((ins as ReferenceInstruction).reference as FieldReference).type == "Ljava/lang/String;"
        }
        bakeStringStub(RECORDING_SENDER, "bakedMessageId", messageId.name)
        bakeStringStub(RECORDING_SENDER, "bakedClientId", ((clientId as ReferenceInstruction).reference as FieldReference).name)
        val mainAppGet = classDefBy(ZALO_MAIN_APP_CLASS).methods.single {
            it.parameterTypes.size == 1 && it.returnType == "Ljava/lang/Object;" && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        bakeStringStub(RECORDING_SENDER, "bakedDiGet", mainAppGet.name)
        val kClassType = mainAppGet.parameterTypes.single().toString()
        val kClassFactories = mutableListOf<Pair<String, String>>()
        val fileInfoCandidates = mutableListOf<String>()
        val queueParamsCandidates = mutableListOf<String>()

        classDefForEach { cls ->
            cls.methods.filter { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == kClassType &&
                    m.parameterList() == listOf("Ljava/lang/Class;") && constructs(m, kClassType)
            }.forEach { kClassFactories += cls.type to it.name }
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
        }

        val (resolvedKClassOf, factoryMethod) = kClassFactories.singleOrNull()
            ?: error("RecordingSender: expected one KClass constructor bridge, got ${kClassFactories.size}")
        bakeStringStub(RECORDING_SENDER, "bakedKClassMethod", factoryMethod)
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
        run {
            val factories = mutableMapOf<String, String>()
            classDefForEach { cls ->
                cls.methods.singleOrNull { isFactoryBuild(it, factoryParamsType) }?.let { factories[cls.type] = it.name }
            }
            val found = mutableListOf<List<String>>()
            classDefForEach { cls ->
                if (cls.methods.none { constructs(it, factoryParamsType) }) return@classDefForEach
                val factory = cls.fields.singleOrNull { it.type in factories } ?: return@classDefForEach
                val (queue, send) = cls.fields.mapNotNull { field ->
                    classDefByOrNull(field.type)?.methods?.singleOrNull(::isQueueSend)?.let { field to it }
                }.singleOrNull() ?: return@classDefForEach
                found += listOf(cls.type, send.parameterTypes[1].toString(), factory.name, queue.name, factories.getValue(factory.type), send.name)
            }
            val route = found.singleOrNull()
                ?: error("RecordingSender: expected one file send route, got ${found.size}")
            val (sendFileUseCaseType, sendCallbackType, factoryField, queueField, build) = route
            bakeStringStub(RECORDING_SENDER, "bakedFactoryField", factoryField)
            bakeStringStub(RECORDING_SENDER, "bakedQueueField", queueField)
            bakeStringStub(RECORDING_SENDER, "bakedFactoryBuild", build)
            bakeStringStub(RECORDING_SENDER, "bakedQueueSend", route[5])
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

        applyGroupCallRecording(classDefBy(resolvedVoipMgr).methods.single {
            it.name == resolvedEndMethod && it.parameterList() == listOf("Landroid/content/Context;", "Landroid/content/Intent;")
        })
        // Hot paths (every message / every video frame): crash attribution only, no hit breadcrumb.
        registerTouched(PatchId.CALL_RECORDING, setSendState)
        registerTouched(PatchId.CALL_RECORDING, renderFrame)
        attachZaxorSettings("attachCallRecording")
    }
}

/** Group call recording: Java audio switch, audio taps, record button on GroupCallActivity, group lifecycle. */
private fun applyGroupCallRecording(endCall: Method) {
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
    val endCode = endCall.implementation!!.instructions.toList()
    fun List<Instruction>.fieldsOf(owner: String, opcode: Opcode) = filter { it.opcode == opcode }
        .map { (it as ReferenceInstruction).reference as FieldReference }.filter { it.definingClass == owner }.distinct()
    val flag = endCode.fieldsOf(endCall.definingClass, Opcode.SGET_BOOLEAN).single()
    val holder = endCode.filter { it.opcode == Opcode.SGET_OBJECT }.map {
        (it as ReferenceInstruction).reference as FieldReference
    }.single { it.type == groupCallback }
    val model = endCode.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.distinct().single {
        it.definingClass == groupCallback && it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
    }
    val state = classDefBy(model.returnType).methods.single { isCallFlag(it, 5L) }
        .implementation!!.instructions.toList().fieldsOf(model.returnType, Opcode.IGET).single()
    val outgoing = GroupCallJoinMeetingSuccessFingerprint.method.implementation!!.instructions.toList()
        .fieldsOf(model.returnType, Opcode.IGET_BOOLEAN).single()
    val groupName = endCode.zipWithNext().mapNotNull { (load, call) ->
        val field = (load as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapNotNull null
        val target = (call as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
        field.takeIf { load.opcode == Opcode.IGET_OBJECT && it.definingClass == model.returnType &&
            it.type == "Ljava/lang/String;" && target.returnType == it.type &&
            target.parameterTypes.map(CharSequence::toString) == listOf(it.type, "Z") }
    }.single()
    val peers = mutableListOf<Triple<String, String, String>>()
    classDefForEach { cls ->
        val getters = cls.methods.filter { it.parameterTypes.isEmpty() && it.returnType == cls.type && AccessFlags.STATIC.isSet(it.accessFlags) }
        if (getters.isEmpty()) return@classDefForEach
        cls.methods.filter { m ->
            m.parameterTypes.isEmpty() && m.returnType == "Z" && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == "group_call_peer_is_in_call"
                } == true
        }.forEach { peers += Triple(cls.type, getters.single().name, it.name) }
    }
    val (peer, getter, inCall) = peers.single()
    fun binary(type: String) = type.removePrefix("L").removeSuffix(";").replace('/', '.')
    fun bind(name: String, value: String) = bakeStringStub(GROUP_CALL_RECORDER, name, value)
    bind("bakedGroupFlagClass", binary(flag.definingClass))
    bind("bakedGroupFlag", flag.name)
    bind("bakedGroupCallbackHolder", binary(holder.definingClass))
    bind("bakedGroupCallbackField", holder.name)
    bind("bakedGroupModel", model.name)
    bind("bakedGroupState", state.name)
    bind("bakedGroupName", groupName.name)
    bind("bakedGroupOutgoing", outgoing.name)
    bind("bakedGroupPeerHolder", binary(peer))
    bind("bakedGroupPeerGetter", getter)
    bind("bakedGroupPeerInCall", inCall)

    // Structurally resolve GroupInfo singleton holder + groupName / groupId fields (zero R8 pins).
    val infoCandidates = mutableSetOf<Triple<String, String, String>>()
    val infoHolders = mutableMapOf<String, MutableList<Pair<String, String>>>()
    classDefForEach { cls ->
        cls.fields.filter { AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) &&
            AccessFlags.FINAL.isSet(it.accessFlags) && it.type.startsWith("L") }.forEach {
            infoHolders.getOrPut(it.type) { mutableListOf() }.add(cls.type to it.name)
        }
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
                infoCandidates += Triple(cls.type, foundName, foundId)
            }
        }
    }
    val (infoType, nameField, idField) = infoCandidates.single { infoHolders[it.first]?.size == 1 }
    val (infoOwner, infoField) = infoHolders.getValue(infoType).single()
    bind("bakedGroupInfoHolder", binary(infoOwner))
    bind("bakedGroupInfoField", infoField)
    bind("bakedGroupInfoNameField", nameField)
    bind("bakedGroupInfoIdField", idField)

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

private fun Method.parameterList() = parameterTypes.map(CharSequence::toString)

internal fun isFactoryBuild(method: Method, paramsType: String) =
    method.returnType == "Ljava/lang/Object;" &&
        method.parameterList() == listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;") &&
        method.implementation?.instructions?.any {
            it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == paramsType
        } == true

internal fun constructs(method: Method, type: String) =
    method.implementation?.instructions?.any {
        it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == type
    } == true

internal fun isQueueSend(method: Method) =
    !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && method.parameterList().let {
        it.size == 2 && it[0] == "Ljava/lang/Object;" && it[1].startsWith("L")
    }

/** A no-argument flag comparing one call-model integer to an enum value. */
internal fun isCallFlag(method: Method, value: Long): Boolean {
    if (method.returnType != "Z" || method.parameterTypes.isNotEmpty() || AccessFlags.STATIC.isSet(method.accessFlags)) return false
    val code = method.implementation?.instructions?.toList() ?: return false
    if (code.size !in 6..7 || code[0].opcode != Opcode.IGET || code[2].opcode != Opcode.IF_NE) return false
    if ((code[1] as? WideLiteralInstruction)?.wideLiteral != value) return false
    return code.drop(3).map { it.opcode } == (if (code.size == 7) listOf(Opcode.CONST_4) else emptyList()) +
        listOf(Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN) &&
        (code[code.lastIndex - 1] as? WideLiteralInstruction)?.wideLiteral == 0L
}

/** Other Context-to-string methods format call duration and status without reading the peer UID. */
internal fun isPeerDisplayName(method: Method): Boolean {
    if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Ljava/lang/String;" ||
        method.parameterList() != listOf("Landroid/content/Context;")) return false
    val code = method.implementation?.instructions ?: return false
    return code.any {
        val field = (it as? ReferenceInstruction)?.reference as? FieldReference
        it.opcode == Opcode.IGET_WIDE && field?.definingClass == method.definingClass && field.type == "J"
    } && code.any {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == method.definingClass && ref.returnType == method.returnType &&
            ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I")
    }
}
