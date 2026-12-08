package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ZALO_CAMERA_VIEW = "Lcom/zing/zalo/camera/ZaloCameraView;"
private const val CAMERA_INPUT_PARAMS = "Lcom/zing/zalo/camera/common/models/CameraInputParams;"
private const val ZALO_BUBBLE_ACTIVITY = "Lcom/zing/zalo/comm/chathead/bubblechat/ui/ZaloBubbleActivity;"

private object ChatModeFlagsFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, definingClass = "Landroid/os/Build\$VERSION;", name = "SDK_INT"),
        literal(29),
        literal(30),
        literal(26),
        literal(33),
    ),
)

private object MiniChatReceiverFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/IntentFilter;", name = "addAction"),
        methodCall(definingClass = "Landroid/content/Context;", name = "registerReceiver", parameters = listOf("Landroid/content/BroadcastReceiver;", "Landroid/content/IntentFilter;")),
    ),
)

private object CurrentChatPostureFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("ZPF-DevicePostureInfo"),
        methodCall(definingClass = "Landroid/app/UiModeManager;", name = "getCurrentModeType"),
    ),
)

private object MiniChatViewRouterFingerprint : Fingerprint(
    parameters = listOf("I", "Ljava/lang/Class;", "Landroid/os/Bundle;", "I", "Ljava/lang/String;", "I", "Z"),
    filters = listOf(
        string("EXTRA_FLOATING_CHAT_OPEN_SOURCE"),
        fieldAccess(opcode = Opcode.SGET, name = "chat_head_full_container", type = "I"),
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "startActivity",
            parameters = listOf("Landroid/content/Intent;"),
        ),
    ),
)

private object OpenCameraViewFingerprint : Fingerprint(
    returnType = ZALO_CAMERA_VIEW,
    filters = listOf(
        string("extra_input_params"),
        string("BUNDLE_FORCE_OPEN_MAIN_APP"),
        string("ZaloCameraView"),
    ),
)

@Suppress("unused")
val chatHeadsPatch = patch(
    name = "Chat heads instead of Android bubbles",
    description = "Use Zalo's overlay chat heads rather than native Android bubbles on Android 11 and newer.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 26), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES)
        check(ChatModeFlagsFingerprint.matchAll(1..1).size == 1)
        val initializer = ChatModeFlagsFingerprint.method
        val instructions = initializer.implementation!!.instructions.toList()
        check(initializer.implementation!!.registerCount >= 2)
        val legacyFlag = "${initializer.definingClass}->a:Z"
        val nativeFlag = "${initializer.definingClass}->b:Z"
        check(instructions.count { it.opcode == Opcode.SPUT_BOOLEAN && (it as ReferenceInstruction).reference.toString() == legacyFlag } == 1)
        check(instructions.count { it.opcode == Opcode.SPUT_BOOLEAN && (it as ReferenceInstruction).reference.toString() == nativeFlag } == 1)
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(returnIndex == instructions.lastIndex)
        initializer.addInstructionsWithLabels(returnIndex, """
            sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v1, 0x1e
            if-lt v0, v1, :zalo_original_chat_mode
            const/4 v0, 0x1
            sput-boolean v0, $legacyFlag
            const/4 v0, 0x0
            sput-boolean v0, $nativeFlag
        """.trimIndent(), ExternalLabel("zalo_original_chat_mode", instructions[returnIndex]))

            check(MiniChatReceiverFingerprint.matchAll(1..1).size == 1)
            val service = MiniChatReceiverFingerprint.method
            check(service.implementation!!.registerCount == 3)
            val receiverIndex = service.implementation!!.instructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                    "Landroid/content/Context;->registerReceiver(Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)Landroid/content/Intent;"
            }
            check(receiverIndex >= 0)
            service.addInstructionsWithLabels(receiverIndex,
                "invoke-static {p0, v1, v0}, $CHAT_HEAD_ACTION->registerMiniChatReceiver(Landroid/content/Context;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)V")
            service.removeInstruction(receiverIndex + 1)

            check(CurrentChatPostureFingerprint.matchAll(1..1).size == 1)
            val posture = CurrentChatPostureFingerprint.method
            check(posture.implementation!!.registerCount == 19)
            val postureInstructions = posture.implementation!!.instructions.toList()
            val flowIndices = postureInstructions.indices.filter { index ->
                val call = (postureInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                postureInstructions[index].opcode == Opcode.INVOKE_STATIC &&
                    call?.parameterTypes == listOf("Landroid/content/Context;") &&
                    index > 0 && (postureInstructions[index - 1] as? ReferenceInstruction)?.reference?.toString() ==
                    "Ljava/lang/Object;->getClass()Ljava/lang/Class;"
            }
            check(flowIndices.size == 1)
            val flowIndex = flowIndices.single()
            check((postureInstructions[flowIndex] as FiveRegisterInstruction).registerC == 1)
            posture.addInstructionsWithLabels(flowIndex, """
                invoke-static {v1}, $CHAT_HEAD_ACTION->canObservePosture(Landroid/content/Context;)Z
                move-result v0
                if-nez v0, :zalo_observe_posture
                return-void
            """.trimIndent(), ExternalLabel("zalo_observe_posture", postureInstructions[flowIndex]))

            check(MiniChatViewRouterFingerprint.matchAll(1..1).size == 1)
            val router = MiniChatViewRouterFingerprint.method
            val routerInstructions = router.implementation!!.instructions.toList()
            val routerLocalCount = router.implementation!!.registerCount - 8
            check(routerLocalCount >= 3) { "Mini chat router has fewer than 3 scratch registers" }
            val hostField = routerInstructions
                .filter { it.opcode == Opcode.IGET_OBJECT }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .filter { it.definingClass == router.definingClass }
                .distinct()
                .single()
            val contextStartIndex = routerInstructions.indexOfLast {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                    "Landroid/content/Context;->startActivity(Landroid/content/Intent;)V"
            }
            check(contextStartIndex >= 2)
            val miniChatContextField = (routerInstructions[contextStartIndex - 1] as? ReferenceInstruction)?.reference as? FieldReference
            check(miniChatContextField != null && miniChatContextField.type == "Landroid/content/Context;")
            val miniChatHostType = miniChatContextField.definingClass
            val castBeforeContext = (routerInstructions[contextStartIndex - 2] as? ReferenceInstruction)?.reference as? TypeReference
            check(castBeforeContext?.type == miniChatHostType)

            val hostStartActivity = classDefBy(miniChatHostType).methods.single {
                it.name == "startActivity" &&
                    it.parameterTypes == listOf("Landroid/content/Intent;") &&
                    it.returnType == "V"
            }
            val hostStartInstructions = hostStartActivity.implementation!!.instructions.toList()
            val hostStartCallIndex = hostStartInstructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference?.toString() ==
                    "Landroid/content/Context;->startActivity(Landroid/content/Intent;)V"
            }
            check(hostStartCallIndex >= 0 && hostStartCallIndex + 2 < hostStartInstructions.size)
            val controllerSingletonField =
                (hostStartInstructions[hostStartCallIndex + 1] as? ReferenceInstruction)?.reference as? FieldReference
            val collapseMethod =
                (hostStartInstructions[hostStartCallIndex + 2] as? ReferenceInstruction)?.reference as? MethodReference
            check(
                hostStartInstructions[hostStartCallIndex + 1].opcode == Opcode.SGET_OBJECT &&
                    controllerSingletonField != null &&
                    hostStartInstructions[hostStartCallIndex + 2].opcode == Opcode.INVOKE_VIRTUAL &&
                    collapseMethod != null &&
                    collapseMethod.definingClass == controllerSingletonField.type &&
                    collapseMethod.parameterTypes.isEmpty() &&
                    collapseMethod.returnType == "V",
            )

            val bubbleShowView = classDefBy(ZALO_BUBBLE_ACTIVITY).methods.single { method ->
                method.returnType == "V" &&
                    method.parameterTypes == listOf("Ljava/lang/Class;", "Landroid/os/Bundle;") &&
                    method.implementation?.instructions?.any {
                        it.opcode == Opcode.CONST_CLASS &&
                            ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == ZALO_CAMERA_VIEW
                    } == true
            }
            val cameraIntentBuilder = bubbleShowView.implementation!!.instructions
                .filter { it.opcode == Opcode.INVOKE_STATIC }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .single {
                    it.parameterTypes == listOf("Ljava/lang/Class;", "Landroid/os/Bundle;") &&
                        it.returnType == "Landroid/content/Intent;"
                }

            check(OpenCameraViewFingerprint.matchAll(1..1).size == 1)
            val openCameraInstructions = OpenCameraViewFingerprint.method.implementation!!.instructions.toList()
            val cameraModeField = openCameraInstructions
                .filter { it.opcode == Opcode.IGET }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .single { it.definingClass == CAMERA_INPUT_PARAMS && it.type == "I" }
            val editorModesField = openCameraInstructions
                .filter { it.opcode == Opcode.SGET_OBJECT }
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .single { it.definingClass == ZALO_CAMERA_VIEW && it.type == "[I" }
            bakeStringStub(CHAT_HEAD_ACTION, "cameraModeFieldName", cameraModeField.name)
            bakeStringStub(CHAT_HEAD_ACTION, "editorModesFieldName", editorModesField.name)

            router.addInstructionsWithLabels(
                0,
                """
                move-object/from16 v0, p0
                iget-object v0, v0, ${hostField.definingClass}->${hostField.name}:${hostField.type}
                instance-of v1, v0, $miniChatHostType
                if-eqz v1, :zalo_minichat_camera_passthrough
                move-object/from16 v1, p2
                move-object/from16 v2, p3
                invoke-static {v1, v2}, $CHAT_HEAD_ACTION->prepareCameraRedirectBundle(Ljava/lang/Class;Landroid/os/Bundle;)Landroid/os/Bundle;
                move-result-object v2
                if-eqz v2, :zalo_minichat_camera_passthrough
                invoke-static {v1, v2}, ${cameraIntentBuilder.definingClass}->${cameraIntentBuilder.name}(Ljava/lang/Class;Landroid/os/Bundle;)Landroid/content/Intent;
                move-result-object v1
                check-cast v0, $miniChatHostType
                iget-object v0, v0, ${miniChatContextField.definingClass}->${miniChatContextField.name}:Landroid/content/Context;
                invoke-static {v0, v1}, $CHAT_HEAD_ACTION->launchRedirectIntent(Landroid/content/Context;Landroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :zalo_minichat_camera_passthrough
                sget-object v0, ${controllerSingletonField.definingClass}->${controllerSingletonField.name}:${controllerSingletonField.type}
                if-eqz v0, :zalo_minichat_camera_done
                invoke-virtual {v0}, ${collapseMethod.definingClass}->${collapseMethod.name}()V
                :zalo_minichat_camera_done
                const/4 v0, 0x0
                return-object v0
                """.trimIndent(),
                ExternalLabel("zalo_minichat_camera_passthrough", routerInstructions[0]),
            )

            registerHooks(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, initializer, service, posture, router)
            return@execute
    }
}