// patches/src/main/kotlin/app/zaxor/patches/tinder/shared/TinderHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Version-resilient zero-hardcoded-R8 Tinder hook engine

package app.zaxor.patches.tinder.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_PREFIX
import app.zaxor.patches.tinder.shared.TinderConstants.RUNTIME_CLASS
import app.zaxor.patches.tinder.shared.TinderConstants.SETTINGS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

private const val MAIN_ACTIVITY_DESC = "Lcom/tinder/main/internal/MainActivity;"
private const val LAUNCH_ACTIVITY_DESC = "Lcom/tinder/launch/internal/LaunchActivity;"

private class TinderRunState {
    var applicationOnCreateClass: String? = null
    var lifecycleHooked = false
    var gamepadListenerHooked = false
    var originalVersionCode = 0
    var kotlinUnitField: String? = null
    var publicIds: Map<Pair<String, String>, Int>? = null
    val appliedFeatures = mutableSetOf<String>()
    val appliedDefaults = mutableSetOf<String>()
}

private val tinderRunStates = WeakHashMap<Any, TinderRunState>()

private fun currentTinderState(): TinderRunState = synchronized(tinderRunStates) {
    tinderRunStates.getOrPut(packageMetadata) { TinderRunState() }
}

internal fun setTinderOriginalVersionCode(vc: Int) {
    currentTinderState().originalVersionCode = vc
}

internal fun getTinderOriginalVersionCode(): Int = currentTinderState().originalVersionCode

// ---- Dexlib2 Structural Utilities ----

internal fun Instruction.tinderMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.tinderFieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.tinderStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Instruction.tinderTypeRef(): TypeReference? =
    (this as? ReferenceInstruction)?.reference as? TypeReference

internal fun Instruction.tinderIntLiteral(): Int? =
    (this as? NarrowLiteralInstruction)?.narrowLiteral

internal fun Method.containsString(needle: String): Boolean =
    implementation?.instructions?.any { it.tinderStringRef() == needle } == true

internal fun Method.containsStringPrefix(prefix: String): Boolean =
    implementation?.instructions?.any { it.tinderStringRef()?.startsWith(prefix) == true } == true

internal fun Method.containsIntLiteral(value: Int): Boolean =
    implementation?.instructions?.any { it.tinderIntLiteral() == value } == true

internal fun Method.containsTypeRef(typeDesc: String): Boolean =
    implementation?.instructions?.any { it.tinderTypeRef()?.type == typeDesc } == true

internal fun Method.containsMethodCall(definingClass: String? = null, name: String? = null): Boolean =
    implementation?.instructions?.any { insn ->
        val r = insn.tinderMethodRef() ?: return@any false
        (definingClass == null || r.definingClass == definingClass) && (name == null || r.name == name)
    } == true

internal fun Method.containsFieldRef(definingClass: String? = null, name: String? = null): Boolean =
    implementation?.instructions?.any { insn ->
        val f = insn.tinderFieldRef() ?: return@any false
        (definingClass == null || f.definingClass == definingClass) && (name == null || f.name == name)
    } == true

internal fun MutableMethod.tinderLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
    return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
}

internal fun MutableMethod.indexAfterSuperCall(superName: String): Int {
    val idx = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_SUPER && insn.tinderMethodRef()?.name == superName
    }
    return if (idx >= 0) idx + 1 else 0
}

internal fun Document.tinderEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    for (c in children) appendChild(c)
}

/**
 * Resolves a resource integer ID by (type, name) from res/values/public.xml without any hardcoded hex constants.
 */
internal fun resolveTinderPublicResourceId(type: String, name: String): Int? {
    val state = currentTinderState()
    val map = state.publicIds ?: run {
        val loaded = HashMap<Pair<String, String>, Int>()
        try {
            document("res/values/public.xml").use { doc ->
                val nodes = doc.getElementsByTagName("public")
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val t = el.getAttribute("type")
                    val n = el.getAttribute("name")
                    val rawId = el.getAttribute("id")
                    if (t.isNotEmpty() && n.isNotEmpty() && rawId.startsWith("0x")) {
                        rawId.substring(2).toLongOrNull(16)?.toInt()?.let { id ->
                            loaded[t to n] = id
                        }
                    }
                }
            }
        } catch (_: Throwable) {
        }
        state.publicIds = loaded
        loaded
    }
    return map[type to name]
}

/**
 * Dynamically resolves the static singleton field name of Lkotlin/Unit; ("INSTANCE" or R8-renamed "a").
 */
internal fun resolveKotlinUnitField(): String {
    val state = currentTinderState()
    state.kotlinUnitField?.let { return it }
    val unitCls = classDefByOrNull("Lkotlin/Unit;")
        ?: throw PatchException("Tinder: Lkotlin/Unit; class not found in DEX.")
    val field = unitCls.staticFields.firstOrNull { it.type == "Lkotlin/Unit;" }?.name
        ?: throw PatchException("Tinder: Could not resolve Lkotlin/Unit; singleton field.")
    state.kotlinUnitField = field
    return field
}

/**
 * Walks up a Fragment/DialogFragment class hierarchy to resolve the exact class defining dismissAllowingStateLoss()V.
 */
internal fun resolveDialogDismissOwner(startType: String): String {
    var cursor: String? = startType
    while (cursor != null && cursor != "Ljava/lang/Object;") {
        val def = classDefByOrNull(cursor) ?: break
        val hasDismiss = def.methods.any {
            it.name == "dismissAllowingStateLoss" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        if (hasDismiss) return def.type
        cursor = def.superclass
    }
    throw PatchException("Tinder: Could not locate dismissAllowingStateLoss()V in hierarchy of $startType")
}

/**
 * Checks whether [typeDesc] equals [targetBase] or inherits from it via the DEX superclass chain
 * (plus fast-path well-known framework prefixes for Android View/Activity subclasses).
 */
internal fun isTinderSubtypeOf(typeDesc: String, targetBase: String): Boolean {
    if (typeDesc == targetBase) return true
    var cursor: String? = typeDesc
    var hops = 0
    while (cursor != null && cursor != "Ljava/lang/Object;" && hops++ < 16) {
        if (cursor == targetBase) return true
        val def = classDefByOrNull(cursor) ?: break
        cursor = def.superclass
    }
    val stopped = cursor ?: typeDesc
    if (targetBase == "Landroid/view/View;") {
        return stopped == "Landroid/view/View;" ||
            stopped == "Landroid/view/ViewGroup;" ||
            stopped == "Landroid/view/SurfaceView;" ||
            stopped == "Landroid/view/TextureView;" ||
            stopped.startsWith("Landroid/widget/") ||
            stopped.startsWith("Landroid/webkit/WebView")
    }
    if (targetBase == "Landroid/app/Activity;") {
        return stopped.startsWith("Landroid/app/") && stopped.endsWith("Activity;")
    }
    return false
}

// ---- Lifecycle Bootstrap (Application + MainActivity + LaunchActivity) ----

internal fun resolveTinderApplicationOnCreate(): MutableMethod {
    val state = currentTinderState()
    state.applicationOnCreateClass?.let { cached ->
        return mutableClassDefBy(cached).methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
    }

    var appClassName = "com.tinder.application.ReleaseTinderApplication"
    document("AndroidManifest.xml").use { manifest ->
        val app = manifest.getElementsByTagName("application").item(0) as? Element
        val declared = app?.getAttribute("android:name").orEmpty().trim()
        if (declared.isNotEmpty()) {
            val pkg = (manifest.getElementsByTagName("manifest").item(0) as? Element)?.getAttribute("package")
                ?: TinderConstants.PACKAGE_NAME
            appClassName = when {
                declared.startsWith(".") -> pkg + declared
                !declared.contains('.') -> "$pkg.$declared"
                else -> declared
            }
        }
    }

    var cursor: String? = "L${appClassName.replace('.', '/')};"
    while (cursor != null && cursor != "Landroid/app/Application;" && cursor != "Ljava/lang/Object;") {
        val def = classDefByOrNull(cursor) ?: break
        val onCreate = def.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        if (onCreate != null) {
            state.applicationOnCreateClass = def.type
            return mutableClassDefBy(def.type).methods.single {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
        }
        cursor = def.superclass
    }

    throw PatchException("Tinder: Could not locate Application.onCreate() starting from $appClassName")
}

internal fun ensureTinderLifecycleHooked() {
    val state = currentTinderState()
    if (state.lifecycleHooked) return

    // 1. Insert onApplicationCreate(p0) at index 0 of Application.onCreate() BEFORE any markApplied/applyPatchDefault
    // prepends! At runtime: markApplied(...) -> applyPatchDefault(...) -> onApplicationCreate(this) -> Tinder onCreate().
    // This guarantees p0 is intact (zero D8 p0-reuse VerifyError) AND initializes Settings, Signature, AppLock, and
    // CrashGuard BEFORE Tinder's own Hilt/Firebase/AppsFlyer/Meta AN startup executes!
    val appOnCreate = resolveTinderApplicationOnCreate()
    appOnCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )

    // 2. Hook onNewIntent(Intent) at index 0 on MainActivity & LaunchActivity (p0/p1 guaranteed intact).
    // Activity.onCreate is already observed cleanly via Application.ActivityLifecycleCallbacks without touching
    // D8-reused p0 registers inside LaunchActivity.onCreate / MainActivity.onCreate!
    for (actDesc in listOf(MAIN_ACTIVITY_DESC, LAUNCH_ACTIVITY_DESC)) {
        val def = classDefByOrNull(actDesc) ?: continue
        val mutableCls = mutableClassDefBy(def.type)
        mutableCls.methods.firstOrNull {
            it.name == "onNewIntent" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;") &&
                it.returnType == "V" &&
                it.implementation != null
        }?.let { m ->
            m.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            )
        }
    }

    state.lifecycleHooked = true
}

internal fun markTinderFeatureApplied(featureId: String) {
    ensureTinderLifecycleHooked()
    val state = currentTinderState()
    if (!state.appliedFeatures.add(featureId)) return
    val onCreate = resolveTinderApplicationOnCreate()
    if (onCreate.tinderLocalRegisterCount() < 1) {
        throw PatchException("Tinder: Application.onCreate has no local register for markApplied($featureId)")
    }
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun applyTinderDefault(key: String, value: String) {
    ensureTinderLifecycleHooked()
    val pair = "$key=$value"
    val state = currentTinderState()
    if (!state.appliedDefaults.add(pair)) return
    val onCreate = resolveTinderApplicationOnCreate()
    if (onCreate.tinderLocalRegisterCount() < 1) {
        throw PatchException("Tinder: Application.onCreate has no local register for applyTinderDefault($key)")
    }
    val escaped = pair.replace("\\", "\\\\").replace("\"", "\\\"")
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $SETTINGS_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// ---- Reusable Runtime-Toggleable Method Hook Patterns ----

/**
 * Adds a live-toggleable early `return-void` guard at index 0 of [method].
 */
internal fun hookTinderEarlyReturnVoid(method: MutableMethod, hooksBoolMethod: String) {
    if (method.tinderLocalRegisterCount() < 1) {
        throw PatchException("Tinder: ${method.definingClass}->${method.name} lacks local register for early return-void")
    }
    val original = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, ${TinderConstants.HOOKS_CLASS}->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :tinder_x0r_continue
            return-void
        """.trimIndent(),
        ExternalLabel("tinder_x0r_continue", original),
    )
}

/**
 * Adds a live-toggleable early `return-object null` guard at index 0 of [method].
 */
internal fun hookTinderEarlyReturnNull(method: MutableMethod, hooksBoolMethod: String) {
    if (method.tinderLocalRegisterCount() < 1) {
        throw PatchException("Tinder: ${method.definingClass}->${method.name} lacks local register for early return-null")
    }
    val original = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, ${TinderConstants.HOOKS_CLASS}->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :tinder_x0r_continue
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
        ExternalLabel("tinder_x0r_continue", original),
    )
}

/**
 * Adds a live-toggleable early `return-object Boolean.FALSE` guard at index 0 of [method].
 */
internal fun hookTinderEarlyReturnBooleanFalse(method: MutableMethod, hooksBoolMethod: String) {
    if (method.tinderLocalRegisterCount() < 1) {
        throw PatchException("Tinder: ${method.definingClass}->${method.name} lacks local register for early return-false")
    }
    val original = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, ${TinderConstants.HOOKS_CLASS}->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :tinder_x0r_continue
            sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            return-object v0
        """.trimIndent(),
        ExternalLabel("tinder_x0r_continue", original),
    )
}

/**
 * Adds a live-toggleable DialogFragment dismiss guard.
 * Strategy order (never returns null from onCreateView, avoiding requireView()/lateinit crashes):
 *   1. onViewCreated with >=1 local register -> early dismissAllowingStateLoss() + return-void.
 *   2. Zero-local onViewCreated OR onCreateView -> index-0 zero-scratch bridge call posting dismissAllowingStateLoss()
 *      onto the Main Looper right after the lifecycle callback completes.
 */
internal fun hookTinderDismissDialogOnCreateView(
    classType: String,
    hooksBoolMethod: String,
    bridgeFallbackMethod: String = "dismissUpsellDialogIfBlocked",
) {
    val dismissOwner = resolveDialogDismissOwner(classType)
    val cls = mutableClassDefBy(classType)
    val onViewCreated = cls.methods.firstOrNull {
        it.name == "onViewCreated" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
            it.returnType == "V" &&
            it.implementation != null
    }
    if (onViewCreated != null && onViewCreated.tinderLocalRegisterCount() >= 1) {
        val original = onViewCreated.getInstruction(0)
        onViewCreated.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, ${TinderConstants.HOOKS_CLASS}->$hooksBoolMethod()Z
                move-result v0
                if-eqz v0, :tinder_x0r_show_dialog
                invoke-virtual/range { p0 .. p0 }, $dismissOwner->dismissAllowingStateLoss()V
                return-void
            """.trimIndent(),
            ExternalLabel("tinder_x0r_show_dialog", original),
        )
        return
    }

    val onCreateView = cls.methods.firstOrNull {
        it.name == "onCreateView" &&
            it.parameterTypes.map(CharSequence::toString) == listOf(
                "Landroid/view/LayoutInflater;",
                "Landroid/view/ViewGroup;",
                "Landroid/os/Bundle;",
            ) &&
            it.returnType == "Landroid/view/View;" &&
            it.implementation != null
    }

    val zeroLocalTarget = onViewCreated ?: onCreateView
        ?: throw PatchException("Tinder: $classType missing both onCreateView and onViewCreated")
    zeroLocalTarget.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, ${TinderConstants.PRIVACY_BRIDGE_CLASS}->$bridgeFallbackMethod(Ljava/lang/Object;)V",
    )
}

/**
 * Shared GamepadView Function1 listener hook used by Block User Button, Swipe Stats, and Confirm Super Like.
 * Dynamically resolves the Function1 class passed into GamepadView.setListener(Function1) inside MainCardStackRecsViewFragment.
 */
internal fun ensureTinderGamepadListenerHooked() {
    val state = currentTinderState()
    if (state.gamepadListenerHooked) return

    var listenerType: String? = null
    classDefForEach { cls ->
        if (listenerType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            val setIdx = insns.indexOfFirst { insn ->
                val ref = insn.tinderMethodRef()
                ref?.definingClass == "Lcom/tinder/feature/mainrecscardstack/internal/view/GamepadView;" &&
                    ref.name == "setListener"
            }
            if (setIdx < 0) continue
            // Walk backwards from setListener to find the new-instance of the Function1 passed in.
            for (k in (setIdx - 1) downTo maxOf(0, setIdx - 8)) {
                if (insns[k].opcode == Opcode.NEW_INSTANCE) {
                    val t = insns[k].tinderTypeRef()?.type
                    if (t != null) {
                        listenerType = t
                        break
                    }
                }
            }
        }
    }

    val targetType = listenerType
        ?: throw PatchException("Tinder: Could not locate GamepadView.setListener(Function1) implementation class.")
    val listenerCls = mutableClassDefBy(targetType)
    val invokeMethod = listenerCls.methods.firstOrNull {
        it.name == "invoke" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
            it.returnType == "Ljava/lang/Object;" &&
            it.implementation != null
    } ?: throw PatchException("Tinder: $targetType missing invoke(Object)Object")

    // Find the Fragment field stored on the Function1 synthetic class (the non-primitive instance field).
    val fragmentField = listenerCls.instanceFields.firstOrNull {
        val ft = it.type
        ft.startsWith("L") && ft != "Ljava/lang/Object;"
    } ?: throw PatchException("Tinder: $targetType missing Fragment field reference.")

    val regCount = invokeMethod.implementation?.registerCount ?: 0
    val localCount = invokeMethod.tinderLocalRegisterCount()
    val unitField = resolveKotlinUnitField()
    val original = invokeMethod.getInstruction(0)
    if (regCount > 16) {
        if (localCount < 3) {
            throw PatchException("Tinder: $targetType->invoke requires >=3 locals when registerCount=$regCount.")
        }
        invokeMethod.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget-object v1, v0, ${fragmentField.definingClass}->${fragmentField.name}:${fragmentField.type}
                move-object/from16 v2, p1
                invoke-static { v0, v1, v2 }, ${TinderConstants.BLOCK_BUTTON_CLASS}->handleGamepadEvent(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :tinder_x0r_gamepad_continue
                sget-object v0, Lkotlin/Unit;->$unitField:Lkotlin/Unit;
                return-object v0
            """.trimIndent(),
            ExternalLabel("tinder_x0r_gamepad_continue", original),
        )
    } else {
        if (localCount < 1) {
            throw PatchException("Tinder: $targetType->invoke lacks local register.")
        }
        invokeMethod.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, ${fragmentField.definingClass}->${fragmentField.name}:${fragmentField.type}
                invoke-static { p0, v0, p1 }, ${TinderConstants.BLOCK_BUTTON_CLASS}->handleGamepadEvent(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :tinder_x0r_gamepad_continue
                sget-object v0, Lkotlin/Unit;->$unitField:Lkotlin/Unit;
                return-object v0
            """.trimIndent(),
            ExternalLabel("tinder_x0r_gamepad_continue", original),
        )
    }

    state.gamepadListenerHooked = true
}

/**
 * Helper to find all ClassDefs outside our extension package matching a predicate.
 */
internal fun findTinderClasses(predicate: (ClassDef) -> Boolean): List<String> {
    val result = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) && predicate(cls)) {
            result += cls.type
        }
    }
    return result
}
