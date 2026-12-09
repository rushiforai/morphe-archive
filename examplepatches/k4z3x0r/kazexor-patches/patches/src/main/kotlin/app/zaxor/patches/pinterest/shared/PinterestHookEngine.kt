// patches/src/main/kotlin/app/zaxor/patches/pinterest/shared/PinterestHookEngine.kt
// Kotlin / Morphe Patcher 2.7 / ART-verifier-safe bytecode helpers for Pinterest X0R

package app.zaxor.patches.pinterest.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.pinterest.shared.PinterestConstants.HOOKS_CLASS
import app.zaxor.patches.pinterest.shared.PinterestConstants.RUNTIME_CLASS
import app.zaxor.patches.pinterest.shared.PinterestConstants.SETTINGS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

internal fun MutableMethod.pinParamRegisterCount(): Int {
    var count = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (p in parameterTypes) {
        val d = p.toString()
        count += if (d == "J" || d == "D") 2 else 1
    }
    return count
}

internal fun MutableMethod.pinLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - pinParamRegisterCount()).coerceAtLeast(0)
}

internal fun markPinterestFeatureApplied(feature: PinterestFeatureId) {
    val runtimeCls = mutableClassDefByOrNull(RUNTIME_CLASS) ?: return
    val target = runtimeCls.methods.firstOrNull {
        it.name == "onApplicationCreate" && it.parameterTypes.size == 1 && it.implementation != null
    } ?: return
    if (target.pinLocalRegisterCount() < 1) return
    val escaped = feature.id.replace("\\", "\\\\").replace("\"", "\\\"")
    target.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun serializedNameOf(field: Field): String? {
    for (anno in field.annotations) {
        for (el in anno.elements) {
            if (el.name == "value") {
                val v = el.value
                if (v is StringEncodedValue) return v.value
            }
        }
    }
    return null
}

internal fun ClassDef.matchesSerializedGetter(
    instructions: List<Instruction>,
    expectedType: String?,
    jsonNames: Set<String>,
): Boolean {
    val ref = (instructions.firstOrNull() as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    if (ref.definingClass != this.type) return false
    if (expectedType != null && ref.type != expectedType) return false
    val f = this.fields.firstOrNull { it.name == ref.name } ?: return false
    return serializedNameOf(f) in jsonNames
}

internal fun hookPinReturnBool(method: MutableMethod, filterMethod: String): Boolean {
    val impl = method.implementation ?: return false
    val rets = impl.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }
    if (rets.isEmpty() || rets.any { ((it.value as? OneRegisterInstruction)?.registerA ?: 999) >= 256 }) return false
    for ((idx, insn) in rets.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->$filterMethod(Z)Z")
        method.addInstructions(idx + 1, "move-result v$reg\nreturn v$reg")
    }
    return true
}

internal fun hookPinReturnBoxedBool(method: MutableMethod, filterMethod: String): Boolean {
    val impl = method.implementation ?: return false
    val rets = impl.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
    if (rets.isEmpty() || rets.any { ((it.value as? OneRegisterInstruction)?.registerA ?: 999) >= 256 }) return false
    for ((idx, insn) in rets.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(
            idx,
            "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->$filterMethod(Ljava/lang/Boolean;)Ljava/lang/Boolean;",
        )
        method.addInstructions(idx + 1, "move-result-object v$reg\nreturn-object v$reg")
    }
    return true
}

internal fun hookPinReturnObj(method: MutableMethod, filterMethod: String): Boolean {
    val impl = method.implementation ?: return false
    val retType = method.returnType
    if (!retType.startsWith("L") && !retType.startsWith("[")) return false
    val rets = impl.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
    if (rets.isEmpty() || rets.any { ((it.value as? OneRegisterInstruction)?.registerA ?: 999) >= 256 }) return false
    val castTpl = if (retType == "Ljava/lang/Object;") "" else "check-cast vREG, $retType\n"
    for ((idx, insn) in rets.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(
            idx,
            "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->$filterMethod(Ljava/lang/Object;)Ljava/lang/Object;",
        )
        method.addInstructions(idx + 1, "move-result-object v$reg\n${castTpl.replace("vREG", "v$reg")}return-object v$reg")
    }
    return true
}

internal fun hookPinEarlyReturnVoid(method: MutableMethod, predicateMethod: String): Boolean {
    val impl = method.implementation ?: return false
    if (impl.instructions.isEmpty() || method.pinLocalRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
            move-result v0
            if-eqz v0, :zaxor_pin_cont
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_pin_cont", orig),
    )
    return true
}
