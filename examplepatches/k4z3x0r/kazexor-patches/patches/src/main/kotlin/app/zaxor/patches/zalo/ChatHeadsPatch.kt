package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ZALO_CAMERA_VIEW = "Lcom/zing/zalo/camera/ZaloCameraView;"
private const val CAMERA_INPUT_PARAMS = "Lcom/zing/zalo/camera/common/models/CameraInputParams;"
private const val ZALO_BUBBLE_ACTIVITY = "Lcom/zing/zalo/comm/chathead/bubblechat/ui/ZaloBubbleActivity;"
private const val ZALO_HOST_FRAME_LAYOUT = "Lcom/zing/zalo/comm/chathead/minichat/ui/container/HostFrameLayout;"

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
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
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
            check(service.implementation!!.registerCount == 3 && !app.zaxor.patches.shared.isParamRegisterClobbered(service, 0))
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

            // 6) Repair Mini Chat WindowManager touch modality & Android 12-18 untrusted-touch occlusion:
            //    Sanitize LayoutParams alpha (<= InputManager.getMaximumObscuringOpacityForTouch()),
            //    collapse invisible touch-proxy views when maximized/hidden, preserve non-touch-modal
            //    behavior, upgrade SHORT_EDGES cutout mode on API 30+, and guard stale removals.
            val wmHookedMethods = mutableListOf<MutableMethod>()
            val overlayManagerTypes = linkedSetOf<String>()
            val layoutBuilderHelpers = linkedSetOf<MethodReference>()
            var controllerClassType: String? = null
            val miniChatLiterals = setOf(65824, 65816, 8388659)

            classDefForEach { cd ->
                if (cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
                for (m in cd.methods) {
                    val impl = m.implementation ?: continue
                    val insns = impl.instructions
                    // (a) Locate Mini Chat LayoutParams builder & its (Context, LayoutParams)V helper
                    if (m.returnType == "Landroid/view/WindowManager\$LayoutParams;") {
                        val hitLits = mutableSetOf<Int>()
                        var createsWmParams = false
                        for (ins in insns) {
                            (ins as? NarrowLiteralInstruction)?.narrowLiteral?.let { lit ->
                                if (lit in miniChatLiterals) hitLits.add(lit)
                            }
                            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                            if (ref != null && ref.definingClass == "Landroid/view/WindowManager\$LayoutParams;" && ref.name == "<init>") {
                                createsWmParams = true
                            }
                        }
                        if (createsWmParams && hitLits.size >= 2) {
                            overlayManagerTypes.add(cd.type)
                            for (ins in insns) {
                                if (ins.opcode != Opcode.INVOKE_STATIC) continue
                                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                                if (ref.returnType == "V" &&
                                    ref.parameterTypes == listOf("Landroid/content/Context;", "Landroid/view/WindowManager\$LayoutParams;")
                                ) {
                                    layoutBuilderHelpers.add(ref)
                                }
                            }
                        }
                    }
                    // (b) Locate MiniChat maximize/minimize controller class
                    var hasMax = false
                    var hasMin = false
                    var touchesHostOrWm = false
                    for (ins in insns) {
                        val ref = (ins as? ReferenceInstruction)?.reference
                        if (ref is com.android.tools.smali.dexlib2.iface.reference.StringReference) {
                            if (ref.string == "MiniChat onMaximize: appOnForeground(%s)") hasMax = true
                            if (ref.string == "MiniChat onMinimize: appOnForeground(%s)") hasMin = true
                        } else if (ref is MethodReference) {
                            if (cd.type.startsWith("Lcom/zing/zalo/comm/chathead/") &&
                                (ref.definingClass == "Landroid/view/ViewManager;" || ref.definingClass == "Landroid/view/WindowManager;")
                            ) {
                                touchesHostOrWm = true
                            }
                        }
                    }
                    if (hasMax && hasMin) {
                        controllerClassType = cd.type
                        overlayManagerTypes.add(cd.type)
                    } else if (touchesHostOrWm) {
                        overlayManagerTypes.add(cd.type)
                    }
                }
            }

            for (helperCall in layoutBuilderHelpers) {
                val helperMethod = mutableClassDefBy(helperCall.definingClass).methods.singleOrNull {
                    it.name == helperCall.name &&
                        it.returnType == "V" &&
                        it.parameterTypes == listOf("Landroid/content/Context;", "Landroid/view/WindowManager\$LayoutParams;")
                } ?: continue
                val hImpl = helperMethod.implementation ?: continue
                val hInsns = hImpl.instructions.toList()
                val lpParamReg = hImpl.registerCount - 1
                // Ensure p1 (LayoutParams) is never overwritten by D8 narrow or wide register reuse before return-void.
                val lpClobbered = hInsns.any { ins ->
                    ins is OneRegisterInstruction && (
                        (ins.opcode.setsRegister() && ins.registerA == lpParamReg) ||
                            (ins.opcode.setsWideRegister() && ins.registerA + 1 == lpParamReg)
                        )
                }
                if (lpClobbered) continue
                val returnIndices = hInsns.indices.filter { hInsns[it].opcode == Opcode.RETURN_VOID }.reversed()
                if (returnIndices.isNotEmpty()) {
                    for (retIdx in returnIndices) {
                        helperMethod.replaceInstruction(
                            retIdx,
                            "invoke-static/range {p1 .. p1}, $CHAT_HEAD_ACTION->sanitizeInitialOverlayParams(Landroid/view/WindowManager\$LayoutParams;)V",
                        )
                        helperMethod.addInstruction(retIdx + 1, "return-void")
                    }
                    // Capture Context at index 0 before the helper body reuses p0 for Resources/Configuration/int.
                    helperMethod.addInstruction(
                        0,
                        "invoke-static/range {p0 .. p0}, $CHAT_HEAD_ACTION->rememberOverlayContext(Landroid/content/Context;)V",
                    )
                    wmHookedMethods.add(helperMethod)
                }
            }
            if (controllerClassType != null) {
                val controllerCls = mutableClassDefBy(controllerClassType!!)
                val visToggle = controllerCls.methods.firstOrNull { m ->
                    m.returnType == "V" && m.parameterTypes == listOf("Z") &&
                        m.implementation?.instructions?.any { ins ->
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                ref.name == "setVisibility" && ref.parameterTypes == listOf("I") &&
                                    ref.definingClass == ZALO_HOST_FRAME_LAYOUT
                            } == true
                        } == true
                }
                if (visToggle != null) {
                    val vInsns = visToggle.implementation!!.instructions.toList()
                    var patchedVis = false
                    for (idx in vInsns.indices) {
                        val ins = vInsns[idx]
                        if (ins.opcode != Opcode.INVOKE_VIRTUAL) continue
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (ref.name == "setVisibility" && ref.parameterTypes == listOf("I") &&
                            (ref.definingClass == ZALO_HOST_FRAME_LAYOUT || ref.definingClass == "Landroid/view/View;")
                        ) {
                            val fr = ins as FiveRegisterInstruction
                            visToggle.replaceInstruction(
                                idx,
                                "invoke-static {v${fr.registerC}, v${fr.registerD}}, $CHAT_HEAD_ACTION->setOverlayVisibilityAndSync(Landroid/view/View;I)V",
                            )
                            patchedVis = true
                        }
                    }
                    if (patchedVis) wmHookedMethods.add(visToggle)
                }
            }
            overlayManagerTypes.add(ZALO_HOST_FRAME_LAYOUT)
            for (clsType in overlayManagerTypes) {
                val mCls = mutableClassDefBy(clsType)
                for (m in mCls.methods) {
                    val impl = m.implementation ?: continue
                    val insns = impl.instructions.toList()
                    var touched = false
                    for (idx in insns.indices) {
                        val ins = insns[idx]
                        if (ins.opcode != Opcode.INVOKE_INTERFACE && ins.opcode != Opcode.INVOKE_INTERFACE_RANGE) continue
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        val isRange = ins.opcode == Opcode.INVOKE_INTERFACE_RANGE
                        val invokeOp = if (isRange) "invoke-static/range" else "invoke-static"
                        val regExpr = if (isRange) {
                            val rr = ins as RegisterRangeInstruction
                            "{v${rr.startRegister} .. v${rr.startRegister + rr.registerCount - 1}}"
                        } else {
                            val fr = ins as FiveRegisterInstruction
                            val regs = listOf("v${fr.registerC}", "v${fr.registerD}", "v${fr.registerE}").take(fr.registerCount)
                            "{${regs.joinToString(", ")}}"
                        }
                        when (ref.toString()) {
                            "Landroid/view/ViewManager;->addView(Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V",
                            "Landroid/view/WindowManager;->addView(Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V" -> {
                                m.replaceInstruction(
                                    idx,
                                    "$invokeOp $regExpr, $CHAT_HEAD_ACTION->safeAddOverlayView(Landroid/view/ViewManager;Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V",
                                )
                                touched = true
                            }
                            "Landroid/view/ViewManager;->updateViewLayout(Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V",
                            "Landroid/view/WindowManager;->updateViewLayout(Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V" -> {
                                m.replaceInstruction(
                                    idx,
                                    "$invokeOp $regExpr, $CHAT_HEAD_ACTION->safeUpdateOverlayLayout(Landroid/view/ViewManager;Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;)V",
                                )
                                touched = true
                            }
                            "Landroid/view/ViewManager;->removeView(Landroid/view/View;)V",
                            "Landroid/view/WindowManager;->removeView(Landroid/view/View;)V" -> {
                                m.replaceInstruction(
                                    idx,
                                    "$invokeOp $regExpr, $CHAT_HEAD_ACTION->safeRemoveOverlayView(Landroid/view/ViewManager;Landroid/view/View;)V",
                                )
                                touched = true
                            }
                            "Landroid/view/WindowManager;->removeViewImmediate(Landroid/view/View;)V" -> {
                                m.replaceInstruction(
                                    idx,
                                    "$invokeOp $regExpr, $CHAT_HEAD_ACTION->safeRemoveOverlayViewImmediate(Landroid/view/WindowManager;Landroid/view/View;)V",
                                )
                                touched = true
                            }
                        }
                    }
                    if (touched) wmHookedMethods.add(m)
                }
            }
            check(wmHookedMethods.isNotEmpty()) { "Failed to hook Zalo Mini Chat WindowManager overlay methods" }

            registerHooks(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, initializer, service, posture, router, *wmHookedMethods.toTypedArray())
            return@execute
    }
}