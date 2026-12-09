// patches/src/main/kotlin/app/zaxor/patches/gboard/shared/GboardHookEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Zero-R8 Gboard structural hook & Dynamic Flag Engine

package app.zaxor.patches.gboard.shared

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
import app.zaxor.patches.gboard.shared.GboardConstants.EXTENSION_PREFIX
import app.zaxor.patches.gboard.shared.GboardConstants.FLAG_ENGINE_CLASS
import app.zaxor.patches.gboard.shared.GboardConstants.HOOKS_CLASS
import app.zaxor.patches.gboard.shared.GboardConstants.RUNTIME_CLASS
import app.zaxor.patches.gboard.shared.GboardConstants.SETTINGS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.WeakHashMap

private class GboardRunState {
    var applicationOnCreateClass: String? = null
    var lifecycleHooked = false
    var flagEngineHooked = false
    val appliedFeatures = mutableSetOf<String>()
    val appliedDefaults = mutableSetOf<String>()
}

private val gboardRunStates = WeakHashMap<Any, GboardRunState>()

private fun currentGboardState(): GboardRunState = synchronized(gboardRunStates) {
    gboardRunStates.getOrPut(packageMetadata) { GboardRunState() }
}

internal fun Instruction.gbMethodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.gbFieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.gbStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Instruction.gbIntLiteral(): Int? =
    (this as? NarrowLiteralInstruction)?.narrowLiteral

internal fun Method.gbContainsString(needle: String): Boolean =
    implementation?.instructions?.any { it.gbStringRef() == needle } == true

internal fun Method.gbContainsAllStrings(vararg needles: String): Boolean {
    val insns = implementation?.instructions ?: return false
    val set = HashSet<String>()
    for (insn in insns) {
        insn.gbStringRef()?.let { set.add(it) }
    }
    return needles.all { it in set }
}

internal fun MutableMethod.gbLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
    return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
}

internal fun Document.gbEl(
    tag: String,
    vararg attrs: Pair<String, String>,
    children: List<Element> = emptyList(),
): Element = createElement(tag).apply {
    for ((k, v) in attrs) setAttribute(k, v)
    for (c in children) appendChild(c)
}

internal fun findGboardClasses(predicate: (ClassDef) -> Boolean): List<String> {
    val out = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) && predicate(cls)) {
            out += cls.type
        }
    }
    return out
}

internal fun resolveGboardApplicationOnCreate(): MutableMethod {
    val state = currentGboardState()
    state.applicationOnCreateClass?.let { cached ->
        return mutableClassDefBy(cached).methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
    }

    var appClassName = "com.google.android.apps.inputmethod.latin.HiltLatinApp"
    document("AndroidManifest.xml").use { manifest ->
        val app = manifest.getElementsByTagName("application").item(0) as? Element
        val declared = app?.getAttribute("android:name").orEmpty().trim()
        if (declared.isNotEmpty()) {
            val pkg = (manifest.getElementsByTagName("manifest").item(0) as? Element)?.getAttribute("package")
                ?: GboardConstants.PACKAGE_NAME
            appClassName = when {
                declared.startsWith(".") -> pkg + declared
                !declared.contains('.') -> "$pkg.$declared"
                else -> declared
            }
        }
    }

    // Walk up Application superclass chain to find an onCreate()V with at least 1 local register.
    var cursor: String? = "L${appClassName.replace('.', '/')};"
    var fallbackType: String? = null
    while (cursor != null && cursor != "Landroid/app/Application;" && cursor != "Ljava/lang/Object;") {
        val def = classDefByOrNull(cursor) ?: break
        val onCreate = def.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        if (onCreate != null) {
            if (fallbackType == null) fallbackType = def.type
            val impl = onCreate.implementation!!
            val locals = impl.registerCount - 1
            if (locals >= 1) {
                state.applicationOnCreateClass = def.type
                return mutableClassDefBy(def.type).methods.single {
                    it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
                }
            }
        }
        cursor = def.superclass
    }

    val chosen = fallbackType
        ?: throw PatchException("Gboard: Could not locate Application.onCreate() starting from $appClassName")
    state.applicationOnCreateClass = chosen
    return mutableClassDefBy(chosen).methods.single {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    }
}

internal fun ensureGboardLifecycleHooked() {
    val state = currentGboardState()
    if (state.lifecycleHooked) return

    val appOnCreate = resolveGboardApplicationOnCreate()
    appOnCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )

    // Hook onNewIntent on LauncherActivity & SettingsActivity if present
    for (actDesc in listOf(
        "L${GboardConstants.LAUNCHER_ACTIVITY_NAME.replace('.', '/')};",
        "L${GboardConstants.SETTINGS_HOST_ACTIVITY_NAME.replace('.', '/')};",
    )) {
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

/**
 * Dynamically locates Gboard's core Phenotype Flag implementation class without any hardcoded R8 class/field/method
 * names (`<init>(String, Class)V` + `String` flag-name field + 0-arg `()Object` getter containing `"Invalid flag: "`)
 * and routes its return value through `GboardFlagEngine.interceptFlag(String, Object)Object` cleanly with zero extra
 * registers and zero sibling-flag leakage.
 */
internal fun ensureGboardFlagEngineHooked() {
    ensureGboardLifecycleHooked()
    val state = currentGboardState()
    if (state.flagEngineHooked) return

    var matchedClassType: String? = null
    var matchedNameField: String? = null
    var matchedGetterName: String? = null

    classDefForEach { cls ->
        if (matchedClassType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hasCtor = cls.directMethods.any { m ->
            m.name == "<init>" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/Class;") &&
                m.returnType == "V"
        }
        if (!hasCtor) return@classDefForEach

        val nameField = cls.instanceFields.firstOrNull { it.type == "Ljava/lang/String;" } ?: return@classDefForEach
        val getter = cls.virtualMethods.firstOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType == "Ljava/lang/Object;" &&
                m.gbContainsString("Invalid flag: ")
        } ?: return@classDefForEach

        matchedClassType = cls.type
        matchedNameField = nameField.name
        matchedGetterName = getter.name
    }

    val clsType = matchedClassType
        ?: throw PatchException("Gboard: Could not structurally resolve Phenotype Flag getter class.")
    val nameField = matchedNameField!!
    val getterName = matchedGetterName!!

    val mutableCls = mutableClassDefBy(clsType)
    val getter = mutableCls.methods.single {
        it.name == getterName && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
    }
    val impl = getter.implementation
        ?: throw PatchException("Gboard: Flag getter $clsType->$getterName() has no implementation.")
    val insns = impl.instructions.toList()
    val retIdx = insns.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
    if (retIdx < 1) {
        throw PatchException("Gboard: Unexpected flag getter bytecode in $clsType->$getterName().")
    }
    val retReg = (insns[retIdx] as? OneRegisterInstruction)?.registerA
        ?: throw PatchException("Gboard: Could not read RETURN_OBJECT register in $clsType->$getterName().")
    val loadIdx = retIdx - 1
    val loadInsn = insns[loadIdx]
    val receiverReg = impl.registerCount - 1

    if (loadInsn.opcode != Opcode.IGET_OBJECT || loadInsn !is TwoRegisterInstruction) {
        throw PatchException("Gboard: Expected IGET_OBJECT before RETURN_OBJECT in $clsType->$getterName(), got ${loadInsn.opcode}.")
    }

    val snapshotReg = loadInsn.registerB
    // Pick a free low register (0..15) unused by snapshotReg and retReg/receiverReg.
    val freeReg = (0 until impl.registerCount).firstOrNull { r ->
        r != snapshotReg && r != retReg && r != receiverReg && r <= 15
    } ?: throw PatchException(
        "Gboard: No free local register in $clsType->$getterName() (regs=${impl.registerCount}, snap=$snapshotReg, ret=$retReg).",
    )

    if (retReg > 15 || receiverReg > 15) {
        throw PatchException("Gboard: High register layout in $clsType->$getterName() requires register-range adapter.")
    }

    // Apply edits in descending index order so instruction indices stay valid:
    // 1. Right before `return-object v$retReg`: pass (flagName, stockValue) through GboardFlagEngine.interceptFlag.
    getter.addInstructions(
        retIdx,
        """
            invoke-static { v$freeReg, v$retReg }, $FLAG_ENGINE_CLASS->interceptFlag(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$retReg
        """.trimIndent(),
    )
    // 2. Right before `loadIdx` (while p0 == this is still intact): load flag name string into freeReg.
    getter.addInstruction(
        loadIdx,
        "iget-object v$freeReg, v$receiverReg, $clsType->$nameField:Ljava/lang/String;",
    )

    state.flagEngineHooked = true
}

internal fun markGboardFeatureApplied(featureId: String) {
    ensureGboardLifecycleHooked()
    val state = currentGboardState()
    if (!state.appliedFeatures.add(featureId)) return
    val onCreate = resolveGboardApplicationOnCreate()
    if (onCreate.gbLocalRegisterCount() < 1) {
        throw PatchException("Gboard: Application.onCreate has no local register for markApplied($featureId)")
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

internal fun applyGboardDefault(key: String, value: String) {
    ensureGboardLifecycleHooked()
    val pair = "$key=$value"
    val state = currentGboardState()
    if (!state.appliedDefaults.add(pair)) return
    val onCreate = resolveGboardApplicationOnCreate()
    if (onCreate.gbLocalRegisterCount() < 1) {
        throw PatchException("Gboard: Application.onCreate has no local register for applyGboardDefault($key)")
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

internal fun hookGboardEarlyReturnVoid(method: MutableMethod, hooksBoolMethod: String) {
    if (method.gbLocalRegisterCount() < 1) {
        throw PatchException("Gboard: ${method.definingClass}->${method.name} lacks local register for early return-void")
    }
    val original = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$hooksBoolMethod()Z
            move-result v0
            if-eqz v0, :gb_x0r_continue
            return-void
        """.trimIndent(),
        ExternalLabel("gb_x0r_continue", original),
    )
}
