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
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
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

/** Zalo's soft keyboard height for a chat screen: `(View view, KeyboardState state, int previousHeight)`. */
private object SoftKeyboardHeightFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "L", "I"),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/View;", name = "getRootView"),
        methodCall(definingClass = "Landroid/view/View;", name = "getWindowVisibleDisplayFrame"),
        string("KeyboardUtils"),
    ),
)

private const val VIEW_MANAGER = "Landroid/view/ViewManager;"
private const val WINDOW_MANAGER = "Landroid/view/WindowManager;"
private const val VIEW_GROUP_LAYOUT_PARAMS = "Landroid/view/ViewGroup\$LayoutParams;"

/** Library and extension code whose window calls are left alone. */
private val WINDOW_CALL_EXCLUDED_PREFIXES = listOf(
    "Lapp/zaxor/", "Landroid/", "Landroidx/", "Lkotlin/", "Lkotlinx/", "Lcom/google/", "Lj$/",
)

/**
 * A window add/update/remove call and its two [CHAT_HEAD_ACTION] replacements. Both apply the same
 * overlay policy and pass every non-overlay window straight through. Classes already known to
 * manage Mini Chat windows keep the `safe*` hooks, which also swallow stale-window errors; every
 * other Zalo class gets the strict hooks, which let errors reach Zalo exactly as without the patch.
 */
private enum class WindowCall(
    private val knownManagerHook: String,
    private val strictHook: String,
    private val signature: String,
) {
    ADD("safeAddOverlayView", "addOverlayWindow", "(Landroid/view/ViewManager;Landroid/view/View;$VIEW_GROUP_LAYOUT_PARAMS)V"),
    UPDATE("safeUpdateOverlayLayout", "updateOverlayWindow", "(Landroid/view/ViewManager;Landroid/view/View;$VIEW_GROUP_LAYOUT_PARAMS)V"),
    REMOVE("safeRemoveOverlayView", "removeOverlayWindow", "(Landroid/view/ViewManager;Landroid/view/View;)V"),
    REMOVE_IMMEDIATE("safeRemoveOverlayViewImmediate", "removeOverlayWindowImmediate", "(Landroid/view/WindowManager;Landroid/view/View;)V");

    fun hook(knownManager: Boolean) = (if (knownManager) knownManagerHook else strictHook) + signature
}

/**
 * The window call [ref] makes, or null. Both receivers are matched: Java and Kotlin name the
 * receiver's static type, so code holding a `WindowManager` emits `WindowManager;->addView`, which a
 * `ViewManager`-only match never sees.
 */
private fun windowCallOf(ref: MethodReference): WindowCall? {
    if (ref.definingClass != VIEW_MANAGER && ref.definingClass != WINDOW_MANAGER) return null
    if (ref.returnType != "V") return null
    val params = ref.parameterTypes.map(CharSequence::toString)
    return when {
        ref.name == "addView" && params == listOf("Landroid/view/View;", VIEW_GROUP_LAYOUT_PARAMS) -> WindowCall.ADD
        ref.name == "updateViewLayout" && params == listOf("Landroid/view/View;", VIEW_GROUP_LAYOUT_PARAMS) -> WindowCall.UPDATE
        ref.name == "removeView" && params == listOf("Landroid/view/View;") -> WindowCall.REMOVE
        ref.name == "removeViewImmediate" && ref.definingClass == WINDOW_MANAGER && params == listOf("Landroid/view/View;") ->
            WindowCall.REMOVE_IMMEDIATE
        else -> null
    }
}

/** The window call [instruction] makes if it is an `invoke-interface` (plain or `/range`), or null. */
private fun windowCallOf(instruction: Instruction): WindowCall? {
    if (instruction.opcode != Opcode.INVOKE_INTERFACE && instruction.opcode != Opcode.INVOKE_INTERFACE_RANGE) return null
    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return windowCallOf(ref)
}

/**
 * Hooks the start of `HostFrameLayout.dispatchTouchEvent` and `dispatchKeyEvent` so the open Mini
 * Chat can be closed by an edge swipe where the launcher keeps the back gesture (HyperOS home
 * screen). Either hook can take an event from Zalo: the touch hook keeps an edge swipe it took
 * from the chat (after sending Zalo a cancel), the key hook drops a late system back after the
 * extension already sent one. A method that is missing or has no free register is left alone.
 * Returns the hooked methods.
 */
internal fun hookMiniChatHostInput(hostMethods: Iterable<MutableMethod>): List<MutableMethod> {
    val hooked = mutableListOf<MutableMethod>()
    // The hook returns true to take the event from Zalo: the method then returns true at once.
    fun hook(name: String, eventType: String, hookName: String) {
        val m = hostMethods.firstOrNull { m ->
            m.name == name && m.returnType == "Z" && m.parameterTypes.map(CharSequence::toString) == listOf(eventType) &&
                m.implementation != null && !AccessFlags.STATIC.isSet(m.accessFlags)
        } ?: return
        val impl = m.implementation!!
        // p0 (this) and p1 (event) are the last two registers; v0 must be a free local.
        if (impl.registerCount < 3) return
        m.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $CHAT_HEAD_ACTION->$hookName(Landroid/view/View;$eventType)Z
                move-result v0
                if-eqz v0, :zaxor_host_input_continue
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_host_input_continue", impl.instructions.first()),
        )
        hooked.add(m)
    }
    hook("dispatchTouchEvent", "Landroid/view/MotionEvent;", "onHostTouchEvent")
    hook("dispatchKeyEvent", "Landroid/view/KeyEvent;", "onHostKeyEvent")
    return hooked
}

/**
 * Lets the extension correct the soft keyboard height Zalo computes for the Mini Chat window. Zalo
 * takes the system bar insets out of the height, which fits an activity, whose content ends at the
 * navigation bar, but the Mini Chat window covers the whole screen. The method's first instruction
 * hands the view it measures for to the extension. The second hook goes right after the method
 * stores the height in its state object, the last int it stores there, and stores the corrected
 * height. A method that does not have that shape is left alone. Returns whether the method was hooked.
 */
internal fun hookMiniChatKeyboardHeight(method: MutableMethod): Boolean {
    if (method.accessFlags and AccessFlags.STATIC.value == 0) return false
    val impl = method.implementation ?: return false
    val stateType = method.parameterTypes.getOrNull(1)?.toString() ?: return false
    val insns = impl.instructions.toList()
    val rootCall = insns.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_VIRTUAL &&
            ((ins as ReferenceInstruction).reference as? MethodReference)?.let {
                it.definingClass == "Landroid/view/View;" && it.name == "getRootView"
            } == true
    }
    if (rootCall < 0 || insns.getOrNull(rootCall + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) return false
    val rootRegister = (insns[rootCall + 1] as OneRegisterInstruction).registerA
    val heightStore = insns.indexOfLast { ins ->
        ins.opcode == Opcode.IPUT &&
            ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                it.definingClass == stateType && it.type == "I"
            } == true
    }
    if (heightStore <= rootCall + 1) return false
    // The root view must still be in its register where the height is stored.
    for (i in rootCall + 2 until heightStore) {
        val ins = insns[i]
        if (!ins.opcode.setsRegister() || ins !is OneRegisterInstruction) continue
        val written = ins.registerA
        if (written == rootRegister || (ins.opcode.setsWideRegister() && written + 1 == rootRegister)) return false
    }
    val store = insns[heightStore] as TwoRegisterInstruction
    val heightRegister = store.registerA
    val stateRegister = store.registerB
    if (rootRegister > 15 || heightRegister > 15) return false
    // The first parameter (the view measured for) sits in the last registers, after the locals.
    val parameterRegisters = method.parameterTypes.sumOf { type ->
        val name = type.toString()
        if (name == "J" || name == "D") 2 else 1
    }
    val viewRegister = impl.registerCount - parameterRegisters
    if (viewRegister < 0) return false
    val field = (insns[heightStore] as ReferenceInstruction).reference as FieldReference
    method.addInstructions(
        heightStore + 1,
        """
            invoke-static {v$rootRegister, v$heightRegister}, $CHAT_HEAD_ACTION->miniChatKeyboardHeight(Landroid/view/View;I)I
            move-result v$heightRegister
            iput v$heightRegister, v$stateRegister, ${field.definingClass}->${field.name}:I
        """.trimIndent(),
    )
    method.addInstructions(
        0,
        "invoke-static/range {v$viewRegister .. v$viewRegister}, $CHAT_HEAD_ACTION->beginKeyboardHeight(Landroid/view/View;)V",
    )
    return true
}

internal val chatHeadsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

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
            invoke-static {}, $CHAT_HEAD_ACTION->shouldUseLegacyChatHeads()Z
            move-result v0
            if-eqz v0, :zalo_original_chat_mode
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
            // Every Zalo class that adds, updates or removes a window. The overlay touch fix cannot
            // depend on guessing which obfuscated classes manage the Mini Chat windows.
            val windowCallSiteTypes = linkedSetOf<String>()

            classDefForEach { cd ->
                if (cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
                val hooksWindowCalls = WINDOW_CALL_EXCLUDED_PREFIXES.none { cd.type.startsWith(it) }
                for (m in cd.methods) {
                    val impl = m.implementation ?: continue
                    val insns = impl.instructions
                    if (hooksWindowCalls && cd.type !in windowCallSiteTypes &&
                        insns.any { windowCallOf(it) != null }
                    ) {
                        windowCallSiteTypes.add(cd.type)
                    }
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
                val controllerCls = mutableClassDefBy(controllerClassType)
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
            for (clsType in overlayManagerTypes + windowCallSiteTypes) {
                val knownManager = clsType in overlayManagerTypes
                val mCls = mutableClassDefBy(clsType)
                for (m in mCls.methods) {
                    val impl = m.implementation ?: continue
                    val insns = impl.instructions.toList()
                    var touched = false
                    for (idx in insns.indices) {
                        val ins = insns[idx]
                        val windowCall = windowCallOf(ins) ?: continue
                        val call = when (ins) {
                            is FiveRegisterInstruction -> {
                                val registers = listOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG)
                                    .take(ins.registerCount)
                                "invoke-static {${registers.joinToString { "v$it" }}}"
                            }
                            is RegisterRangeInstruction ->
                                "invoke-static/range {v${ins.startRegister} .. v${ins.startRegister + ins.registerCount - 1}}"
                            else -> continue
                        }
                        m.replaceInstruction(idx, "$call, $CHAT_HEAD_ACTION->${windowCall.hook(knownManager)}")
                        touched = true
                    }
                    if (touched) wmHookedMethods.add(m)
                }
            }
            check(wmHookedMethods.isNotEmpty()) { "Failed to hook Zalo Mini Chat WindowManager overlay methods" }

            // 7) Edge-swipe back for the open Mini Chat where the launcher keeps the back gesture.
            for (m in hookMiniChatHostInput(mutableClassDefBy(ZALO_HOST_FRAME_LAYOUT).methods)) {
                if (m !in wmHookedMethods) wmHookedMethods.add(m)
            }

            // 8) Mini Chat composer right above the keyboard.
            SoftKeyboardHeightFingerprint.methodOrNull?.let { m ->
                if (hookMiniChatKeyboardHeight(m) && m !in wmHookedMethods) wmHookedMethods.add(m)
            }

            // 9) Prevent server config from hiding the Bubble Chat settings entry point.
            val bubbleHideFp = Fingerprint(
                filters = listOf(
                    string("features@bubble_chat@hide_entry_point"),
                    methodCall(parameters = listOf("Ljava/lang/String;"), returnType = "I"),
                    opcode(Opcode.MOVE_RESULT),
                ),
            )
            bubbleHideFp.matchAll(0..4).forEach { match ->
                val method = match.method
                val moveIndex = match.instructionMatches[2].index
                val reg = (method.implementation!!.instructions.toList()[moveIndex] as OneRegisterInstruction).registerA
                method.addInstructions(moveIndex + 1, ZaloPolicyKernel.emitZeroIntRegister(reg))
                if (method !in wmHookedMethods) wmHookedMethods.add(method)
            }

            registerHooks(PatchId.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, initializer, service, posture, router, *wmHookedMethods.toTypedArray())
            attachZaxorSettings("attachChatHeads")
            return@execute
    }
}