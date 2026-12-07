/*
 * Derived from hyzor/hyzor-morphe-patches, quwi26/Quwis-Patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0),
 * adapted for KazeXor Chess X0R (Morphe Patcher 2.7).
 */
package app.zaxor.patches.chess.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.lang.reflect.Modifier

internal fun Method.instructionList(): List<Instruction> =
    implementation?.instructions?.toList()
        ?: throw PatchException("$name has no implementation")

internal fun Method.indexOfFirst(startIndex: Int = 0, predicate: (Instruction) -> Boolean): Int {
    val instructions = instructionList()
    for (index in startIndex until instructions.size) {
        if (predicate(instructions[index])) return index
    }
    return -1
}

internal fun Method.indexOfFirstOrThrow(
    startIndex: Int = 0,
    description: String,
    predicate: (Instruction) -> Boolean,
): Int = indexOfFirst(startIndex, predicate).also {
    if (it < 0) throw PatchException("Could not find $description in $name")
}

internal fun Method.indexOfLast(endIndex: Int, predicate: (Instruction) -> Boolean): Int {
    val instructions = instructionList()
    for (index in (endIndex - 1) downTo 0) {
        if (predicate(instructions[index])) return index
    }
    return -1
}

internal fun MutableMethod.returnString(value: String) {
    replaceInstruction(0, "const-string v0, \"$value\"")
}

internal fun ClassDef.boundReceiverType(): String =
    fields.firstOrNull { it.name == "this\$0" || it.name == "b" || it.name == "a" }?.type
        ?: throw PatchException("$type has no bound receiver field")

internal fun MutableClass.getterForLabel(label: String): MutableMethod {
    val code = methods.single { it.name == "toString" }.instructionList()
    val at = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == label }
    val value = (code.getOrNull(at + 2) as? FiveRegisterInstruction)?.registerD?.takeIf { at >= 0 }
        ?: throw PatchException("$type has no $label")
    val field = code.take(at).lastOrNull { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        reference?.definingClass == type && (instruction as? TwoRegisterInstruction)?.registerA == value
    }?.let { (it as ReferenceInstruction).reference as FieldReference }
        ?: throw PatchException("$type's $label is not a field")
    return methods.firstOrNull { method ->
        method.parameterTypes.isEmpty() && method.returnType == field.type && !method.name.startsWith("component") &&
            method.implementation?.instructions?.toList()?.let { body ->
                body.size == 2 && ((body[0] as? ReferenceInstruction)?.reference as? FieldReference)?.name == field.name
            } == true
    } ?: throw PatchException("$type has no getter for $label")
}

private const val PARCELABLE_STATE = "Landroidx/compose/runtime/ParcelableSnapshotMutableState;"

internal data class ArrowsStateFactory(val call: String, val arguments: Int)

internal fun mutableStateFactory(): ArrowsStateFactory? {
    val simple = mutableListOf<String>()
    val full = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.substringBeforeLast('/') != "Landroidx/compose/runtime") return@classDefForEach
        classDef.methods.forEach { method ->
            if (!Modifier.isStatic(method.accessFlags)) return@forEach
            val parameters = method.parameterTypes.map(CharSequence::toString)
            val returnType = method.returnType
            if (!returnType.startsWith("L")) return@forEach
            val createsState = method.implementation?.instructions?.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference.let { reference ->
                    reference is TypeReference && reference.type == PARCELABLE_STATE
                }
            } == true
            if (parameters.size == 1 && parameters[0] == "Ljava/lang/Object;" && createsState) {
                simple += "${classDef.type}->${method.name}(Ljava/lang/Object;)$returnType"
            }
            if (parameters.size == 4 && parameters[0] == "Ljava/lang/Object;" &&
                parameters[2] == "I" && parameters[3] == "Ljava/lang/Object;"
            ) {
                full += "${classDef.type}->${method.name}(${parameters.joinToString("")})$returnType"
            }
        }
    }
    val simpleCall = simple.minOrNull()
    if (simpleCall != null) return ArrowsStateFactory(simpleCall, 1)
    val fullCall = full.minOrNull() ?: return null
    return ArrowsStateFactory(fullCall, 4)
}

internal fun MutableMethod.addArrowsState(factory: ArrowsStateFactory) {
    if (implementation!!.registerCount - parameterTypes.size < 5) {
        throw PatchException("Too few registers for the arrows state in $name")
    }
    val create = if (factory.arguments == 1) {
        """
            const/4 v0, 0x0
            invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            invoke-static { v0 }, ${factory.call}
        """
    } else {
        """
            const/4 v0, 0x0
            invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            const/4 v1, 0x0
            const/4 v2, 0x2
            const/4 v3, 0x0
            invoke-static { v0, v1, v2, v3 }, ${factory.call}
        """
    }
    addInstructionsWithLabels(
        0,
        """
            invoke-static { }, ${Constants.EXTENSION_PACKAGE}/arrows/ArrowsBar;->readState()Ljava/lang/Object;
            move-result-object v0
            if-nez v0, :morphe_has_state
            $create
            move-result-object v0
            invoke-static { v0 }, ${Constants.EXTENSION_PACKAGE}/arrows/ArrowsBar;->bindState(Ljava/lang/Object;)V
        """,
        ExternalLabel("morphe_has_state", implementation!!.instructions.first()),
    )
}
