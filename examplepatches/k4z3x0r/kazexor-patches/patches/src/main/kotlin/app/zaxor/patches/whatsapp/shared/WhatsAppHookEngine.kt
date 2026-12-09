// patches/src/main/kotlin/app/zaxor/patches/whatsapp/shared/WhatsAppHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Zero-R8 WhatsApp structural hook engine

package app.zaxor.patches.whatsapp.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.EXTENSION_PREFIX
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.HOOKS_CLASS
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.RUNTIME_CLASS
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.SETTINGS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

private class WhatsAppRunState {
    var applicationOnCreateClass: String? = null
    var lifecycleHooked = false
    val appliedFeatures = mutableSetOf<String>()
    val appliedDefaults = mutableSetOf<String>()
}

private val waRunStates = WeakHashMap<Any, WhatsAppRunState>()

private fun currentWaState(): WhatsAppRunState = synchronized(waRunStates) {
    waRunStates.getOrPut(packageMetadata) { WhatsAppRunState() }
}

internal fun Instruction.waMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.waFieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.waStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Method.waContainsString(needle: String): Boolean =
    implementation?.instructions?.any { it.waStringRef() == needle } == true

internal fun Method.waContainsStringContaining(sub: String): Boolean =
    implementation?.instructions?.any { it.waStringRef()?.contains(sub) == true } == true

internal fun MutableMethod.waLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
    return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
}

internal fun Document.waEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    for (c in children) appendChild(c)
}

internal fun findWaClassesByString(needle: String): List<ClassDef> {
    val out = mutableListOf<ClassDef>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) && cls.methods.any { it.waContainsString(needle) }) {
            out += cls
        }
    }
    return out
}

internal fun isWaAssignable(type: String, target: String, visited: MutableSet<String> = mutableSetOf()): Boolean {
    if (type == target) return true
    if (!visited.add(type)) return false
    val def = classDefByOrNull(type) ?: return false
    val sup = def.superclass
    if (sup != null && sup != "Ljava/lang/Object;" && isWaAssignable(sup, target, visited)) return true
    return def.interfaces.any { isWaAssignable(it.toString(), target, visited) }
}

internal fun resolveWhatsAppApplicationOnCreate(): MutableMethod {
    val state = currentWaState()
    state.applicationOnCreateClass?.let { cached ->
        return mutableClassDefBy(cached).methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
    }

    var appClassName = "com.whatsapp.AppShell"
    document("AndroidManifest.xml").use { manifest ->
        val app = manifest.getElementsByTagName("application").item(0) as? Element
        val declared = app?.getAttribute("android:name").orEmpty().trim()
        if (declared.isNotEmpty()) {
            val pkg = (manifest.getElementsByTagName("manifest").item(0) as? Element)?.getAttribute("package")
                ?: WhatsAppConstants.PACKAGE_NAME
            appClassName = when {
                declared.startsWith(".") -> pkg + declared
                !declared.contains('.') -> "$pkg.$declared"
                else -> declared
            }
        }
    }

    var cursor: String? = "L${appClassName.replace('.', '/')};"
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
        ?: throw PatchException("WhatsApp: Could not locate Application.onCreate() starting from $appClassName")
    state.applicationOnCreateClass = chosen
    return mutableClassDefBy(chosen).methods.single {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    }
}

internal fun ensureWhatsAppLifecycleHooked() {
    val state = currentWaState()
    if (state.lifecycleHooked) return

    val appOnCreate = resolveWhatsAppApplicationOnCreate()
    appOnCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )

    for (actDesc in listOf(
        "L${WhatsAppConstants.HOME_ACTIVITY_NAME.replace('.', '/')};",
        "L${WhatsAppConstants.MAIN_ACTIVITY_NAME.replace('.', '/')};",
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

internal fun markWhatsAppFeatureApplied(featureId: String) {
    ensureWhatsAppLifecycleHooked()
    val state = currentWaState()
    if (!state.appliedFeatures.add(featureId)) return
    val onCreate = resolveWhatsAppApplicationOnCreate()
    if (onCreate.waLocalRegisterCount() < 1) {
        throw PatchException("WhatsApp: Application.onCreate has no local register for markApplied($featureId)")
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

internal fun applyWhatsAppDefault(key: String, value: String) {
    ensureWhatsAppLifecycleHooked()
    val pair = "$key=$value"
    val state = currentWaState()
    if (!state.appliedDefaults.add(pair)) return
    val onCreate = resolveWhatsAppApplicationOnCreate()
    if (onCreate.waLocalRegisterCount() < 1) {
        throw PatchException("WhatsApp: Application.onCreate has no local register for applyDefault($key)")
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

internal fun hookWaEarlyReturnVoid(method: MutableMethod, hooksBoolMethod: String) {
    if (method.waLocalRegisterCount() < 1) return
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :wa_x0r_continue
            return-void
        """.trimIndent(),
        ExternalLabel("wa_x0r_continue", orig),
    )
}

internal fun hookWaEarlyReturnBool(method: MutableMethod, hooksBoolMethod: String, valueWhenActive: Boolean) {
    if (method.waLocalRegisterCount() < 1) return
    val orig = method.getInstruction(0)
    val lit = if (valueWhenActive) "0x1" else "0x0"
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :wa_x0r_continue
            const/4 v0, $lit
            return v0
        """.trimIndent(),
        ExternalLabel("wa_x0r_continue", orig),
    )
}

internal fun hookWaEarlyReturnIntZero(method: MutableMethod, hooksBoolMethod: String) {
    if (method.waLocalRegisterCount() < 1) return
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :wa_x0r_continue
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("wa_x0r_continue", orig),
    )
}
