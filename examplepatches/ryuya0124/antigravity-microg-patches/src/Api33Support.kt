package app.morphe.patches.antigravity

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.Label
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val COMPAT = "${extensionPrefix}Api33Compat;"
private const val JOB_SCHEDULER = "Landroid/app/job/JobScheduler;"
private const val BROADCAST_OPTIONS = "Landroid/app/BroadcastOptions;"
private const val ACTIVITY_OPTIONS = "Landroid/app/ActivityOptions;"
private const val PENDING_INTENT = "Landroid/app/PendingIntent;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val RESOURCES = "Landroid/content/res/Resources;"
private const val THEME = "Landroid/content/res/Resources\$Theme;"
private const val COLOR_STATE_LIST = "Landroid/content/res/ColorStateList;"
private const val INT_CONSUMER = "Ljava/util/function/IntConsumer;"
private const val NODE_INFO = "Landroid/view/accessibility/AccessibilityNodeInfo;"
private const val ACTION = "Landroid/view/accessibility/AccessibilityNodeInfo\$AccessibilityAction;"
private const val CHARACTERISTICS = "Landroid/hardware/camera2/CameraCharacteristics;"
private const val CHARACTERISTICS_KEY = "Landroid/hardware/camera2/CameraCharacteristics\$Key;"
private const val CAPTURE_REQUEST = "Landroid/hardware/camera2/CaptureRequest;"
private const val CAPTURE_KEY = "Landroid/hardware/camera2/CaptureRequest\$Key;"
private const val CURSOR_BUILDER = "Landroid/view/inputmethod/CursorAnchorInfo\$Builder;"
private const val EDITOR_INFO = "Landroid/view/inputmethod/EditorInfo;"
private const val AUDIO_BUILDER = "Landroid/media/AudioTrack\$Builder;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val VIEW_CONFIG = "Landroid/view/ViewConfiguration;"
private const val MOTION_EVENT = "Landroid/view/MotionEvent;"
private const val BITMAP = "Landroid/graphics/Bitmap;"

private val lineHeight = ImmutableMethodReference(TEXT_VIEW, "setLineHeight", listOf("I", "F"), "V")
private val lineHeightGuard = ImmutableMethodReference(COMPAT, "handleSetLineHeightBelow34", listOf(TEXT_VIEW, "I", "F"), "Z")
private val handwriting = ImmutableMethodReference(
    EDITOR_INFO, "setSupportedHandwritingGestures", listOf("Ljava/util/List;"), "V"
)
private val handwritingPreviews = ImmutableMethodReference(
    EDITOR_INFO, "setSupportedHandwritingGesturePreviews", listOf("Ljava/util/Set;"), "V"
)

// MethodReference の一致には宣言クラス、名前、引数型、戻り値型のすべてが必要。
private val virtualCalls = buildMap<MethodReference, MethodReference> {
    fun redirect(owner: String, name: String, result: String, vararg params: String, helper: String = name) {
        val original = ImmutableMethodReference(owner, name, params.asList(), result)
        put(original, ImmutableMethodReference(COMPAT, helper, listOf(owner) + params, result))
    }

    redirect(JOB_SCHEDULER, "forNamespace", JOB_SCHEDULER, STRING)
    redirect(BROADCAST_OPTIONS, "setShareIdentityEnabled", BROADCAST_OPTIONS, "Z")
    redirect(BROADCAST_OPTIONS, "toBundle", BUNDLE, helper = "broadcastOptionsToBundle")
    redirect(CONTEXT, "sendBroadcast", "V", "Landroid/content/Intent;", STRING, BUNDLE)
    redirect(ACTIVITY_OPTIONS, "setPendingIntentBackgroundActivityStartMode", ACTIVITY_OPTIONS, "I")
    redirect(ACTIVITY_OPTIONS, "setShareIdentityEnabled", ACTIVITY_OPTIONS, "Z")
    redirect(PENDING_INTENT, "send", "V", BUNDLE, helper = "sendPendingIntent")
    redirect(CONTEXT, "getDeviceId", "I")
    redirect(CONTEXT, "getColor", "I", "I")
    redirect(RESOURCES, "getColor", "I", "I", THEME)
    redirect(CONTEXT, "getColorStateList", COLOR_STATE_LIST, "I")
    redirect(RESOURCES, "getColorStateList", COLOR_STATE_LIST, "I", THEME)
    redirect(CONTEXT, "createDeviceContext", CONTEXT, "I")
    redirect(CONTEXT, "registerDeviceIdChangeListener", "V", "Ljava/util/concurrent/Executor;", INT_CONSUMER)
    redirect(CONTEXT, "unregisterDeviceIdChangeListener", "V", INT_CONSUMER)
    redirect("Landroid/view/WindowMetrics;", "getDensity", "F", helper = "getWindowMetricsDensity")
    redirect("Landroid/view/accessibility/AccessibilityEvent;", "setAccessibilityDataSensitive", "V", "Z")
    redirect("Landroid/view/accessibility/AccessibilityManager;", "isRequestFromAccessibilityTool", "Z")
    redirect(NODE_INFO, "isAccessibilityDataSensitive", "Z")
    redirect(NODE_INFO, "setAccessibilityDataSensitive", "V", "Z")
    redirect(NODE_INFO, "getContainerTitle", "Ljava/lang/CharSequence;")
    redirect(NODE_INFO, "getBoundsInWindow", "V", "Landroid/graphics/Rect;")
    redirect(CURSOR_BUILDER, "addVisibleLineBounds", CURSOR_BUILDER, "F", "F", "F", "F")
    redirect("Landroid/graphics/Typeface;", "getSystemFontFamilyName", STRING)
    redirect(TEXT_VIEW, "setLineHeight", "V", "I", "F")
    redirect(VIEW_CONFIG, "getScaledHandwritingSlop", "I")
    redirect(VIEW_CONFIG, "getScaledHandwritingGestureLineMargin", "I")
    redirect(VIEW_CONFIG, "getScaledMinimumFlingVelocity", "I", "I", "I", "I")
    redirect(VIEW_CONFIG, "getScaledMaximumFlingVelocity", "I", "I", "I", "I")
    redirect("Landroid/view/VelocityTracker;", "getAxisVelocity", "F", "I")
    redirect("Landroid/view/SurfaceView;", "setSurfaceLifecycle", "V", "I")
    redirect(AUDIO_BUILDER, "setContext", AUDIO_BUILDER, CONTEXT, helper = "setAudioTrackContext")
    redirect(BITMAP, "hasGainmap", "Z")
    redirect(BITMAP, "getGainmap", "Landroid/graphics/Gainmap;")
    redirect("Landroid/service/quicksettings/TileService;", "startActivityAndCollapse", "V", PENDING_INTENT)
}

private val staticCalls = buildMap<MethodReference, MethodReference> {
    fun redirect(owner: String, name: String, helper: String, result: String, vararg params: String) {
        val original = ImmutableMethodReference(owner, name, params.asList(), result)
        put(original, ImmutableMethodReference(COMPAT, helper, params.asList(), result))
    }

    redirect(BROADCAST_OPTIONS, "makeBasic", "makeBasicBroadcastOptions", BROADCAST_OPTIONS)
    redirect("Landroid/view/WindowInsets\$Type;", "systemOverlays", "systemOverlaysInsetsType", "I")
    redirect(MOTION_EVENT, "obtain", "obtainMotionEvent", MOTION_EVENT,
        "J", "J", "I", "I", "[Landroid/view/MotionEvent\$PointerProperties;", "[Landroid/view/MotionEvent\$PointerCoords;",
        "I", "I", "F", "F", "I", "I", "I", "I", "I", "I")
}

private val staticFields = buildMap<FieldReference, MethodReference> {
    fun redirect(owner: String, name: String, type: String, helper: String) {
        put(ImmutableFieldReference(owner, name, type), ImmutableMethodReference(COMPAT, helper, emptyList(), type))
    }

    redirect(ACTION, "ACTION_SCROLL_IN_DIRECTION", ACTION, "actionScrollInDirection")
    redirect(CHARACTERISTICS, "CONTROL_AVAILABLE_SETTINGS_OVERRIDES", CHARACTERISTICS_KEY, "controlAvailableSettingsOverrides")
    redirect(CHARACTERISTICS, "REQUEST_AVAILABLE_COLOR_SPACE_PROFILES", CHARACTERISTICS_KEY, "requestAvailableColorSpaceProfiles")
    redirect(CAPTURE_REQUEST, "CONTROL_SETTINGS_OVERRIDE", CAPTURE_KEY, "controlSettingsOverride")
    redirect(CAPTURE_REQUEST, "EXTENSION_STRENGTH", CAPTURE_KEY, "extensionStrength")
}

private val frameworkOwners = (virtualCalls.keys + staticCalls.keys).mapTo(hashSetOf()) { it.definingClass }

private fun Instruction.compatTarget(): MethodReference? {
    val calls = when (opcode) {
        Opcode.SGET_OBJECT -> return staticFields[ref as FieldReference]
        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> virtualCalls
        Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE -> staticCalls
        Opcode.INVOKE_SUPER, Opcode.INVOKE_SUPER_RANGE -> return if (ref == lineHeight) lineHeightGuard else null
        else -> return null
    }
    val method = ref as MethodReference
    val owner = method.definingClass
    if (owner == EDITOR_INFO && calls === virtualCalls && method == handwritingPreviews) return handwritingPreviews
    if (owner !in frameworkOwners) return null
    return calls[method]
}

// 仮想呼び出しの先頭のレジスタはそのまま静的メソッドの第 1 引数になる。long は 2 語のまま保つ。
private fun Instruction.staticCall(target: MethodReference): BuilderInstruction = when (this) {
    is FiveRegisterInstruction -> BuilderInstruction35c(
        Opcode.INVOKE_STATIC, registerCount, registerC, registerD, registerE, registerF, registerG, target
    )
    is RegisterRangeInstruction -> BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, startRegister, registerCount, target)
    else -> error("未対応の呼び出し命令: $opcode")
}

// Camera2 のキーを null のまま getClass() や Set.contains() に渡さない。
// 値がない場合の既存の分岐を使い、解除用リストではキーの追加だけを飛ばす。
private fun MutableMethod.cameraKeyFallback(code: List<Instruction>, index: Int, reg: Int): Label? {
    val next = code.getOrNull(index + 1) ?: return null
    fun absent(result: Int, branch: Int): Label {
        val test = code[branch] as BuilderInstruction21t
        check(test.opcode == Opcode.IF_EQZ && test.registerA == (code[result] as OneRegisterInstruction).registerA) { this }
        return test.target
    }
    when (next.ref.toString()) {
        "Ljava/util/Set;->contains(Ljava/lang/Object;)Z" -> {
            check(next.arguments().last() == reg && code[index + 2].opcode == Opcode.MOVE_RESULT) { this }
            return absent(index + 2, index + 3)
        }
        "Ljava/lang/Object;->getClass()Ljava/lang/Class;" -> {
            val call = code[index + 2]
            check(next.arguments() == listOf(reg) && call.opcode == Opcode.INVOKE_INTERFACE &&
                call.arguments().last() == reg) { this }
            if (call.ref.toString() == "Ljava/util/List;->add(Ljava/lang/Object;)Z") {
                check(code[index + 3].opcode != Opcode.MOVE_RESULT) { this }
                return checkNotNull(implementation).newLabelForIndex(index + 3)
            }
            check((call.ref as MethodReference).signature(OBJECT, CHARACTERISTICS_KEY) &&
                code[index + 3].opcode == Opcode.MOVE_RESULT_OBJECT && code[index + 4].opcode == Opcode.CHECK_CAST) { this }
            return absent(index + 3, index + 5)
        }
        else -> return null
    }
}

// 手書き入力の設定では、呼び出しに先立つ const-class も Android 13 で失敗する。
// 直後が return-void の設定処理だけを囲み、先頭の 2 命令が上書きするレジスタを借りる。
private fun guardHandwriting(method: MutableMethod, end: Int) {
    val code = method.code
    check(code[end + 1].opcode == Opcode.RETURN_VOID) { method }
    fun arrayStart(call: Int): Int {
        val array = call - 4
        check(code[array].opcode in setOf(Opcode.FILLED_NEW_ARRAY, Opcode.FILLED_NEW_ARRAY_RANGE) &&
            code[array].ref.toString() == "[Ljava/lang/Class;" &&
            code[array + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            code[array + 2].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
            code[array + 3].opcode == Opcode.MOVE_RESULT_OBJECT) { method }
        return array
    }
    val gestures = arrayStart(end) - 1
    check(code[gestures].ref == handwriting) { method }
    val array = arrayStart(gestures)
    var start = array
    while (start > 0 && code[start - 1].opcode == Opcode.CONST_CLASS) {
        val type = code[--start].ref.toString()
        check(type.startsWith("Landroid/view/inputmethod/") && type.endsWith("Gesture;")) { method }
    }
    check(array - start >= 2) { method }
    val sdk = (code[start] as OneRegisterInstruction).registerA
    val threshold = (code[start + 1] as OneRegisterInstruction).registerA
    check(sdk != threshold && sdk < 16 && threshold < 16) { method }
    method.addInstructionsWithLabels(start, """
        sget v$sdk, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v$threshold, 0x22
        if-lt v$sdk, v$threshold, :done
    """.trimIndent(), ExternalLabel("done", code[end + 1]))
}

private fun guardLineHeight(method: MutableMethod) {
    check(!method.isStatic && method.name == lineHeight.name && method.signature("V", "I", "F")) { method }
    val target = if (method.locals > 0) method else {
        // ローカル変数がない場合は v0 が this と重なる。判定用に 1 語足し、元の命令の前で引数を戻す。
        val body = checkNotNull(method.implementation)
        check(body.registerCount == 3) { method }
        val expanded = ImmutableMethod(
            method.definingClass, method.name, method.parameters, method.returnType, method.accessFlags,
            method.annotations, method.hiddenApiRestrictions,
            ImmutableMethodImplementation(4, body.instructions, body.tryBlocks, body.debugItems)
        ).toMutable()
        expanded.addInstructions(0, listOf(
            BuilderInstruction12x(Opcode.MOVE_OBJECT, 0, 1),
            BuilderInstruction12x(Opcode.MOVE, 1, 2),
            BuilderInstruction12x(Opcode.MOVE, 2, 3)
        ))
        val methods = mutableClassDefBy(method.definingClass).methods
        check(methods.remove(method) && methods.add(expanded)) { method }
        expanded
    }
    // Android 14 以降は元の invoke-super を残し、仮想呼び出しによる再帰を防ぐ。
    val original = checkNotNull(target.implementation).newLabelForIndex(0)
    target.addInstructions(0, listOf(
        BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, target.locals, 3, lineHeightGuard),
        BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
        BuilderInstruction21t(Opcode.IF_EQZ, 0, original),
        BuilderInstruction10x(Opcode.RETURN_VOID)
    ))
}

internal fun patchApi33Compat() {
    val helpers = classDefBy(COMPAT).methods.filter { it.isStatic && it.isPublic }.toSet<MethodReference>()
    for (target in virtualCalls.values + staticCalls.values + staticFields.values + lineHeightGuard) {
        check(target in helpers) { "互換メソッドが見つかりません: $target" }
    }

    var rewrittenCount = 0
    var namespaceCount = 0
    var actionScrollCount = 0
    val overrides = mutableListOf<MutableMethod>()
    classDefForEach { owner ->
        if (owner.type.startsWith(extensionPrefix)) return@classDefForEach
        for (method in owner.methods) {
            val body = method.implementation ?: continue
            if (body.instructions.none { it.compatTarget() != null }) continue
            val target = mutable(method)
            var needsGuard = false
            val code = target.code
            for (index in code.indices.reversed()) {
                val instruction = code[index]
                val helper = instruction.compatTarget() ?: continue
                if (helper == handwritingPreviews) {
                    guardHandwriting(target, index)
                    continue
                }
                if (helper == lineHeightGuard) {
                    needsGuard = true
                    continue
                }
                if (instruction.opcode == Opcode.SGET_OBJECT) {
                    val reg = (instruction as OneRegisterInstruction).registerA
                    val fallback = if (helper.returnType == ACTION) null else target.cameraKeyFallback(code, index, reg)
                    // 分岐先と try 境界を元の位置に保つため、結果の受け取りを後ろに挿入してから置換する。
                    val result = buildList {
                        add(BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, reg))
                        if (fallback != null) add(BuilderInstruction21t(Opcode.IF_EQZ, reg, fallback))
                    }
                    if (index + 1 == code.size) target.addInstructions(result)
                    else target.addInstructions(index + 1, result)
                    target.replaceInstruction(index, BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, helper))
                    if (helper.name == "actionScrollInDirection") actionScrollCount++
                } else {
                    target.replaceInstruction(index, instruction.staticCall(helper))
                }
                rewrittenCount++
                if (helper.name == "forNamespace") namespaceCount++
            }
            if (needsGuard) overrides.add(target)
        }
    }
    // メソッドの差し替えはクラスの走査を終えてから行う。
    overrides.forEach(::guardLineHeight)
    check(rewrittenCount > 0) { "Android 13 向けの置換対象が見つかりません" }
    check(namespaceCount > 0) { "JobScheduler.forNamespace の呼び出しが見つかりません" }
    check(actionScrollCount > 0) { "ACTION_SCROLL_IN_DIRECTION の読み取りが見つかりません" }
}
