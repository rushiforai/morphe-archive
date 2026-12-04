package app.template.patches.fotmob.controls

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * FotMob's typed Remote Config reader is one shared R8 method (243: h05.b(KSerializer, String)Object),
 * and 243 inlined the per-key wrappers (the update and promo getters of 242) into their callers. The
 * call sites all look the same: `invoke-static reader(KSerializer, String)Object`, `move-result-object`,
 * `check-cast <config model>`, then the caller's own null check. This finds the one such check-cast of
 * [castType] (a kept-name model class) in [this] method and, while [featureId] is on, sets the cast
 * result to null before the null check: the same as Remote Config sending no value for that key.
 * Off, the stock value flows through. Throws unless there is exactly one such site.
 */
internal fun MutableMethod.hevalNullConfigObject(featureId: String, castType: String) {
    val code = instructions.toList()
    val sites = code.withIndex().filter { (index, instruction) ->
        instruction.opcode == Opcode.CHECK_CAST &&
            ((instruction as ReferenceInstruction).reference as? TypeReference)?.type == castType &&
            index >= 2 &&
            code[index - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            isTypedConfigRead(code[index - 2])
    }
    val site = sites.singleOrNull()?.index
        ?: throw PatchException("${definingClass}->$name has ${sites.size} typed Remote Config reads cast to $castType, expected one")
    val register = (code[site] as OneRegisterInstruction).registerA
    if (register > 255) throw PatchException("${definingClass}->$name: v$register is not addressable")

    // Before the caller's null check that follows the cast.
    requireNoBranchTargetAt(site + 1, "null $castType")
    addHevalGate(featureId, site + 1) {
        val const = if (register < 16) "const/4" else "const/16"
        "$const v$register, 0x0"
    }
}

private fun isTypedConfigRead(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Boolean {
    if (instruction.opcode != Opcode.INVOKE_STATIC && instruction.opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.returnType == "Ljava/lang/Object;" &&
        reference.parameterTypes.map(CharSequence::toString) == listOf("Lkotlinx/serialization/KSerializer;", "Ljava/lang/String;")
}
