package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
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
    description = "Ghi âm cuộc gọi thoại và lưu cuộc gọi video 1–1 thành MP4. Chọn ghi tự động hoặc chạm chữ Zalo để ghi thủ công, tùy chỉnh riêng cho thoại và video. Xem lại bản ghi theo hội thoại hoặc lọc cuộc gọi đến và đi trong danh sách toàn màn hình.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.11.01")),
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
        val holder = mutableClassDefBy("Ldx2;")
        check(holder.fields.any { it.name == "a" && it.type == "Lsyj;" })
        check(mutableClassDefBy("Lsyj;").fields.any { it.name == "e" && it.type == "J" })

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
                    "Lvkk;->watermark_zalo:I"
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
        check(ChatDrawerButtonFingerprint.matchAll(1..1).size == 1)
        val toolbar = ChatDrawerButtonFingerprint.method
        val exits = toolbar.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
        check(exits.isNotEmpty())
        exits.asReversed().forEach { (index, _) ->
            toolbar.addInstructions(index, "invoke-static/range {p0 .. p0}, Lapp/template/extension/zalo/call/RecordingLibrary;->attach(Ljava/lang/Object;)V")
        }
        attachNezumiSettings("attachCallRecording")
    }
}
