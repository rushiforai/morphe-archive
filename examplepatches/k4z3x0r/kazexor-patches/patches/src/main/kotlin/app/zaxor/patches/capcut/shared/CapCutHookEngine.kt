// patches/src/main/kotlin/app/zaxor/patches/capcut/shared/CapCutHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Zero-hardcoded-R8 structural CapCut hook engine (JNI NATIVE-safe)

package app.zaxor.patches.capcut.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_PREFIX
import app.zaxor.patches.capcut.shared.CapCutConstants.HOOKS_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.PRIVACY_BRIDGE_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.RUNTIME_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.SETTINGS_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.SIGNATURE_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

private const val MAIN_ACTIVITY_DESC = "Lcom/vega/main/MainActivity;"

private class CapCutRunState {
    var applicationOnCreateClass: String? = null
    var lifecycleHooked = false
    var startActivityWrapped = false
    var clipboardWrapped = false
    var originalVersionCode = 0
    val appliedFeatures = mutableSetOf<String>()
    val appliedDefaults = mutableSetOf<String>()
}

private val capcutRunStates = WeakHashMap<Any, CapCutRunState>()

private fun currentCapCutState(): CapCutRunState = synchronized(capcutRunStates) {
    capcutRunStates.getOrPut(packageMetadata) { CapCutRunState() }
}

internal fun setCapCutOriginalVersionCode(vc: Int) {
    currentCapCutState().originalVersionCode = vc
}

internal fun getCapCutOriginalVersionCode(): Int = currentCapCutState().originalVersionCode

internal fun Instruction.capcutMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.capcutFieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.capcutStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Instruction.capcutIntLiteral(): Int? =
    (this as? NarrowLiteralInstruction)?.narrowLiteral

internal fun Method.isPatchableBytecode(): Boolean =
    implementation != null && !AccessFlags.NATIVE.isSet(accessFlags) && !AccessFlags.ABSTRACT.isSet(accessFlags)

internal fun MutableMethod.capcutLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
    return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
}

internal fun capcutInvokeArgs(insn: Instruction): String? = when (insn) {
    is FiveRegisterInstruction -> {
        val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
            .take(insn.registerCount)
        "{ ${regs.joinToString(", ") { "v$it" }} }"
    }
    is RegisterRangeInstruction -> {
        val start = insn.startRegister
        val end = start + insn.registerCount - 1
        "{ v$start .. v$end }"
    }
    else -> null
}

internal fun isCapCutSubtypeOf(typeDesc: String, targetBase: String): Boolean {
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
        return stopped == "Landroid/view/View;" || stopped == "Landroid/view/ViewGroup;" ||
            stopped.startsWith("Landroid/widget/") || stopped.startsWith("Landroid/webkit/WebView")
    }
    if (targetBase == "Landroid/content/Context;") {
        return stopped == "Landroid/content/Context;" ||
            stopped == "Landroid/content/ContextWrapper;" ||
            stopped == "Landroid/view/ContextThemeWrapper;" ||
            stopped == "Landroid/app/Activity;" ||
            stopped == "Landroid/app/Application;" ||
            stopped == "Landroid/app/Service;" ||
            stopped == "Landroid/app/IntentService;" ||
            stopped == "Landroid/app/NativeActivity;" ||
            stopped == "Landroid/app/ListActivity;"
    }
    if (targetBase == "Landroid/app/Activity;") {
        return stopped == "Landroid/app/Activity;" ||
            stopped == "Landroid/app/NativeActivity;" ||
            stopped == "Landroid/app/ListActivity;"
    }
    return false
}

internal fun Document.capcutEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    for (c in children) appendChild(c)
}

internal fun resolveCapCutApplicationOnCreate(): MutableMethod {
    val state = currentCapCutState()
    state.applicationOnCreateClass?.let { cached ->
        return mutableClassDefBy(cached).methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.isPatchableBytecode()
        }
    }

    var appClassName = "com.vega.launcher.ScaffoldApplication"
    document("AndroidManifest.xml").use { manifest ->
        val app = manifest.getElementsByTagName("application").item(0) as? Element
        val declared = app?.getAttribute("android:name").orEmpty().trim()
        if (declared.isNotEmpty()) {
            val pkg = (manifest.getElementsByTagName("manifest").item(0) as? Element)?.getAttribute("package")
                ?: CapCutConstants.PACKAGE_NAME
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
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.isPatchableBytecode()
        }
        if (onCreate != null) {
            state.applicationOnCreateClass = def.type
            return mutableClassDefBy(def.type).methods.single {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.isPatchableBytecode()
            }
        }
        cursor = def.superclass
    }

    throw PatchException("CapCut: Could not locate patchable Application.onCreate() starting from $appClassName")
}

internal fun ensureCapCutLifecycleHooked() {
    val state = currentCapCutState()
    if (state.lifecycleHooked) return

    val appOnCreate = resolveCapCutApplicationOnCreate()
    appOnCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )

    classDefByOrNull(MAIN_ACTIVITY_DESC)?.let { def ->
        val mutCls = mutableClassDefBy(def.type)
        mutCls.methods.firstOrNull {
            it.name == "onNewIntent" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;") &&
                it.returnType == "V" &&
                it.isPatchableBytecode()
        }?.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
        )
    }

    state.lifecycleHooked = true
}

internal fun markCapCutFeatureApplied(featureId: String) {
    ensureCapCutLifecycleHooked()
    val state = currentCapCutState()
    if (!state.appliedFeatures.add(featureId)) return
    val onCreate = resolveCapCutApplicationOnCreate()
    if (onCreate.capcutLocalRegisterCount() < 1) {
        throw PatchException("CapCut: Application.onCreate has no local register for markApplied($featureId)")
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

internal fun applyCapCutDefault(key: String, value: String) {
    ensureCapCutLifecycleHooked()
    val pair = "$key=$value"
    val state = currentCapCutState()
    if (!state.appliedDefaults.add(pair)) return
    val onCreate = resolveCapCutApplicationOnCreate()
    if (onCreate.capcutLocalRegisterCount() < 1) {
        throw PatchException("CapCut: Application.onCreate has no local register for applyCapCutDefault($key)")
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

internal fun hookCapCutEarlyReturnVoid(method: MutableMethod, hooksBoolMethod: String): Boolean {
    if (!method.isPatchableBytecode() || method.capcutLocalRegisterCount() < 1) return false
    val original = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :capcut_x0r_continue
            return-void
        """.trimIndent(),
        ExternalLabel("capcut_x0r_continue", original),
    )
    return true
}

internal fun hookCapCutEarlyReturnFalse(method: MutableMethod, hooksBoolMethod: String): Boolean {
    if (!method.isPatchableBytecode() || method.capcutLocalRegisterCount() < 1) return false
    val original = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :capcut_x0r_continue
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("capcut_x0r_continue", original),
    )
    return true
}

internal fun findCapCutClasses(predicate: (ClassDef) -> Boolean): List<String> {
    val result = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) && predicate(cls)) {
            result += cls.type
        }
    }
    return result
}

/**
 * Wraps Context.startActivity / Activity.startActivityForResult call sites once per patch run
 * to support both clone deeplink scoping and unsafe_pkg_modal intent filtering with zero recursion.
 */
internal fun ensureCapCutStartActivityWrapped(): Int {
    val state = currentCapCutState()
    if (state.startActivityWrapped) return 1

    val targets = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Lapp/zaxor/aurora/")) return@classDefForEach
        val isContextSub = isCapCutSubtypeOf(cls.type, "Landroid/content/Context;")
        val hit = cls.methods.any { m ->
            if (!m.isPatchableBytecode()) return@any false
            if (isContextSub && (m.name == "startActivity" || m.name == "startActivityForResult")) return@any false
            m.implementation?.instructions?.any { insn ->
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                val r = insn.capcutMethodRef() ?: return@any false
                (r.name == "startActivity" && r.returnType == "V" &&
                    isCapCutSubtypeOf(r.definingClass, "Landroid/content/Context;") &&
                    r.parameterTypes.map(CharSequence::toString).let {
                        it == listOf("Landroid/content/Intent;") ||
                            it == listOf("Landroid/content/Intent;", "Landroid/os/Bundle;")
                    }) ||
                    (r.name == "startActivityForResult" && r.returnType == "V" &&
                        isCapCutSubtypeOf(r.definingClass, "Landroid/app/Activity;") &&
                        r.parameterTypes.map(CharSequence::toString).let {
                            it == listOf("Landroid/content/Intent;", "I") ||
                                it == listOf("Landroid/content/Intent;", "I", "Landroid/os/Bundle;")
                        })
            } == true
        }
        if (hit) targets += cls.type
    }

    var replaced = 0
    for (clsType in targets) {
        val mut = mutableClassDefBy(clsType)
        val isContextSub = isCapCutSubtypeOf(clsType, "Landroid/content/Context;")
        for (m in mut.methods) {
            if (!m.isPatchableBytecode()) continue
            if (isContextSub && (m.name == "startActivity" || m.name == "startActivityForResult")) continue
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices.reversed()) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val r = insn.capcutMethodRef() ?: continue
                val args = capcutInvokeArgs(insn) ?: continue
                val inv = if (insn is RegisterRangeInstruction) "invoke-static/range" else "invoke-static"
                val params = r.parameterTypes.map(CharSequence::toString)
                val call = when {
                    r.name == "startActivity" && r.returnType == "V" &&
                        isCapCutSubtypeOf(r.definingClass, "Landroid/content/Context;") &&
                        params == listOf("Landroid/content/Intent;") ->
                        "$inv $args, $SIGNATURE_CLASS->startActivity(Landroid/content/Context;Landroid/content/Intent;)V"
                    r.name == "startActivity" && r.returnType == "V" &&
                        isCapCutSubtypeOf(r.definingClass, "Landroid/content/Context;") &&
                        params == listOf("Landroid/content/Intent;", "Landroid/os/Bundle;") ->
                        "$inv $args, $SIGNATURE_CLASS->startActivity(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;)V"
                    r.name == "startActivityForResult" && r.returnType == "V" &&
                        isCapCutSubtypeOf(r.definingClass, "Landroid/app/Activity;") &&
                        params == listOf("Landroid/content/Intent;", "I") ->
                        "$inv $args, $SIGNATURE_CLASS->startActivityForResult(Landroid/app/Activity;Landroid/content/Intent;I)V"
                    r.name == "startActivityForResult" && r.returnType == "V" &&
                        isCapCutSubtypeOf(r.definingClass, "Landroid/app/Activity;") &&
                        params == listOf("Landroid/content/Intent;", "I", "Landroid/os/Bundle;") ->
                        "$inv $args, $SIGNATURE_CLASS->startActivityForResult(Landroid/app/Activity;Landroid/content/Intent;ILandroid/os/Bundle;)V"
                    else -> null
                }
                if (call != null) {
                    m.replaceInstruction(i, call)
                    replaced++
                }
            }
        }
    }
    if (replaced > 0) {
        state.startActivityWrapped = true
    }
    return replaced
}

/**
 * Wraps ClipboardManager.setPrimaryClip(ClipData)V call sites once per patch run so both
 * Sanitize Shared Links and Sensitive Clipboard Flag + Auto-Clear work independently.
 */
internal fun ensureCapCutClipboardWrapped(): Int {
    val state = currentCapCutState()
    if (state.clipboardWrapped) return 1

    val targets = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Lapp/zaxor/aurora/")) return@classDefForEach
        val hit = cls.methods.any { m ->
            m.isPatchableBytecode() && m.implementation?.instructions?.any { insn ->
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                val r = insn.capcutMethodRef() ?: return@any false
                r.definingClass == "Landroid/content/ClipboardManager;" &&
                    r.name == "setPrimaryClip" &&
                    r.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/ClipData;") &&
                    r.returnType == "V"
            } == true
        }
        if (hit) targets += cls.type
    }

    var replaced = 0
    for (clsType in targets) {
        val mut = mutableClassDefBy(clsType)
        for (m in mut.methods) {
            if (!m.isPatchableBytecode()) continue
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices.reversed()) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val r = insn.capcutMethodRef() ?: continue
                if (r.definingClass != "Landroid/content/ClipboardManager;" ||
                    r.name != "setPrimaryClip" ||
                    r.returnType != "V" ||
                    r.parameterTypes.map(CharSequence::toString) != listOf("Landroid/content/ClipData;")
                ) continue
                val args = capcutInvokeArgs(insn) ?: continue
                val inv = if (insn is RegisterRangeInstruction) "invoke-static/range" else "invoke-static"
                m.replaceInstruction(
                    i,
                    "$inv $args, $PRIVACY_BRIDGE_CLASS->setPrimaryClip(Landroid/content/ClipboardManager;Landroid/content/ClipData;)V",
                )
                replaced++
            }
        }
    }
    if (replaced > 0) {
        state.clipboardWrapped = true
    }
    return replaced
}
