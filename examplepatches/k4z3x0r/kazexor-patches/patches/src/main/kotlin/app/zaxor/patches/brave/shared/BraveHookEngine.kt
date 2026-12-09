// patches/src/main/kotlin/app/zaxor/patches/brave/shared/BraveHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Zero-R8 Brave multi-channel structural hook engine

package app.zaxor.patches.brave.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.brave.shared.BraveConstants.HOOKS_CLASS
import app.zaxor.patches.brave.shared.BraveConstants.RUNTIME_CLASS
import app.zaxor.patches.brave.shared.BraveConstants.SETTINGS_CLASS
import app.zaxor.patches.brave.shared.BraveConstants.SPLIT_APP_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

private class BraveRunState {
    var applicationOnCreateClass: String? = null
    var lifecycleHooked = false
    val appliedFeatures = mutableSetOf<String>()
    val appliedDefaults = mutableSetOf<String>()
}

private val braveRunStates = WeakHashMap<Any, BraveRunState>()

private fun currentBraveState(): BraveRunState = synchronized(braveRunStates) {
    braveRunStates.getOrPut(packageMetadata) { BraveRunState() }
}

internal fun Instruction.braveMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.braveFieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.braveStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Method.braveStrings(): List<String> =
    implementation?.instructions?.mapNotNull { it.braveStringRef() }.orEmpty()

internal fun Method.braveContainsString(needle: String): Boolean =
    implementation?.instructions?.any { it.braveStringRef() == needle } == true

internal fun MutableMethod.braveLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
    return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
}

internal fun Document.braveEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    for (c in children) appendChild(c)
}

internal fun resolveBraveApplicationOnCreate(): MutableMethod {
    val state = currentBraveState()
    state.applicationOnCreateClass?.let { cached ->
        return mutableClassDefBy(cached).methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
    }

    var cursor: String? = SPLIT_APP_CLASS
    if (classDefByOrNull(SPLIT_APP_CLASS) == null) {
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            val declared = app?.getAttribute("android:name").orEmpty().trim()
            if (declared.isNotEmpty()) {
                val pkg = (manifest.getElementsByTagName("manifest").item(0) as? Element)?.getAttribute("package")
                    ?: BraveConstants.PACKAGE_STABLE
                val fqcn = when {
                    declared.startsWith(".") -> pkg + declared
                    !declared.contains('.') -> "$pkg.$declared"
                    else -> declared
                }
                cursor = "L${fqcn.replace('.', '/')};"
            }
        }
    }

    var fallback: String? = null
    while (cursor != null && cursor != "Landroid/app/Application;" && cursor != "Ljava/lang/Object;") {
        val def = classDefByOrNull(cursor) ?: break
        val onCreate = def.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        if (onCreate != null) {
            if (fallback == null) fallback = def.type
            if (onCreate.implementation!!.registerCount >= 2) {
                state.applicationOnCreateClass = def.type
                return mutableClassDefBy(def.type).methods.single {
                    it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
                }
            }
        }
        cursor = def.superclass
    }

    val chosen = fallback
        ?: throw PatchException("Brave: Could not locate Application.onCreate() starting from $SPLIT_APP_CLASS")
    state.applicationOnCreateClass = chosen
    return mutableClassDefBy(chosen).methods.single {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    }
}

internal fun ensureBraveLifecycleHooked() {
    val state = currentBraveState()
    if (state.lifecycleHooked) return

    val appOnCreate = resolveBraveApplicationOnCreate()
    appOnCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )

    for (actDesc in listOf(
        "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
        "Lorg/chromium/chrome/browser/app/BraveActivity;",
    )) {
        val def = classDefByOrNull(actDesc) ?: continue
        val mut = mutableClassDefBy(def.type)
        mut.methods.firstOrNull {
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

internal fun markBraveFeatureApplied(featureId: String) {
    ensureBraveLifecycleHooked()
    val state = currentBraveState()
    if (!state.appliedFeatures.add(featureId)) return
    val onCreate = resolveBraveApplicationOnCreate()
    if (onCreate.braveLocalRegisterCount() < 1) {
        throw PatchException("Brave: Application.onCreate lacks local register for markApplied($featureId)")
    }
    val esc = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$esc"
            invoke-static { v0 }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun applyBraveDefault(key: String, value: String) {
    ensureBraveLifecycleHooked()
    val pair = "$key=$value"
    val state = currentBraveState()
    if (!state.appliedDefaults.add(pair)) return
    val onCreate = resolveBraveApplicationOnCreate()
    if (onCreate.braveLocalRegisterCount() < 1) {
        throw PatchException("Brave: Application.onCreate lacks local register for applyDefault($key)")
    }
    val esc = pair.replace("\\", "\\\\").replace("\"", "\\\"")
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$esc"
            invoke-static { v0 }, $SETTINGS_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun hookBraveEarlyReturnVoid(method: MutableMethod, hooksBoolMethod: String) {
    if (method.braveLocalRegisterCount() < 1) return
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :brave_x0r_continue
            return-void
        """.trimIndent(),
        ExternalLabel("brave_x0r_continue", orig),
    )
}

internal fun hookBraveEarlyReturnBool(method: MutableMethod, hooksBoolMethod: String, valueWhenActive: Boolean) {
    if (method.braveLocalRegisterCount() < 1) return
    val orig = method.getInstruction(0)
    val lit = if (valueWhenActive) "0x1" else "0x0"
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :brave_x0r_continue
            const/4 v0, $lit
            return v0
        """.trimIndent(),
        ExternalLabel("brave_x0r_continue", orig),
    )
}

internal fun hookBraveEarlyReturnNull(method: MutableMethod, hooksBoolMethod: String) {
    if (method.braveLocalRegisterCount() < 1) return
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :brave_x0r_continue
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
        ExternalLabel("brave_x0r_continue", orig),
    )
}
