package io.github.supsugam.patches.basel.fonts

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal fun List<Instruction>.firstIgetOn(owner: String, predicate: (FieldReference) -> Boolean): FieldReference =
    asSequence()
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
        .firstOrNull { it.definingClass == owner && predicate(it) }
        ?: error("Missing IGET_OBJECT field on $owner")

internal fun List<Instruction>.lastIgetOn(owner: String, type: String): FieldReference =
    asSequence()
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
        .lastOrNull { it.definingClass == owner && it.type == type }
        ?: error("Missing $type field on $owner")

internal fun List<Instruction>.firstStaticCall(predicate: (MethodReference) -> Boolean): MethodReference =
    asSequence()
        .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
        .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
        .firstOrNull(predicate) ?: error("Missing expected INVOKE_STATIC call")

internal fun findKeyFieldBeforeString(instructions: List<Instruction>, itemType: String, needle: String): FieldReference {
    val idx = instructions.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == needle }
    check(idx > 0) { "Missing '$needle' in TextComposerFormatItem" }
    return (idx - 1 downTo maxOf(0, idx - 4))
        .mapNotNull { (instructions[it] as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull { it.definingClass == itemType && it.type == "Ljava/lang/String;" }
        ?: error("Missing font key field on $itemType")
}

internal fun findLastIntField(instructions: List<Instruction>, itemType: String): FieldReference =
    instructions.asSequence()
        .filter { it.opcode == Opcode.IGET }
        .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
        .lastOrNull { it.definingClass == itemType && it.type == "I" }
        ?: error("Missing int label resource field on $itemType")

internal fun findLocalContextAccessor(instructions: List<Instruction>): Pair<FieldReference, MethodReference> {
    val localsType = "Landroidx/compose/ui/platform/AndroidCompositionLocals_androidKt;"
    for (i in 0 until instructions.lastIndex - 3) {
        val field = (instructions[i] as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (instructions[i].opcode != Opcode.SGET_OBJECT || field.definingClass != localsType) continue
        val window = instructions.subList(i + 1, minOf(i + 6, instructions.size))
        val method = window.firstOrNull { it.opcode == Opcode.INVOKE_INTERFACE }
            ?.let { (it as ReferenceInstruction).reference as? MethodReference } ?: continue
        val hasContextCast = window.any {
            it.opcode == Opcode.CHECK_CAST &&
                ((it as ReferenceInstruction).reference as? TypeReference)?.type == "Landroid/content/Context;"
        }
        if (hasContextCast) return field to method
    }
    error("Unable to locate Compose LocalContext accessor")
}

internal fun findCustomFontField(instructions: List<Instruction>, descriptorType: String): Pair<String, FieldReference> {
    for (i in 0 until instructions.lastIndex - 2) {
        if (instructions[i].opcode != Opcode.INSTANCE_OF) continue
        val customType = ((instructions[i] as ReferenceInstruction).reference as? TypeReference)?.type ?: continue
        val pathField = (1..4).mapNotNull { off ->
            instructions.getOrNull(i + off)?.takeIf { it.opcode == Opcode.IGET_OBJECT }
                ?.let { (it as ReferenceInstruction).reference as? FieldReference }
        }.firstOrNull { it.definingClass == customType && it.type == "Ljava/lang/String;" }
        if (customType != descriptorType && pathField != null) return customType to pathField
    }
    error("Missing CustomFont descriptor class")
}

internal fun findFutureAtomicRefField(resolveMethod: MutableMethod): FieldReference {
    val instructions = resolveMethod.implementation?.instructions?.toList()
        ?: error("Missing instructions for AssetLoadHandle.resolve")
    for (i in 0 until instructions.lastIndex - 3) {
        val field = (instructions[i] as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (instructions[i].opcode != Opcode.IGET_OBJECT || field.type != "Ljava/util/concurrent/atomic/AtomicReference;") continue
        val nextCast = instructions.subList(i + 1, minOf(i + 5, instructions.size))
            .firstOrNull { it.opcode == Opcode.CHECK_CAST }
            ?.let { (it as ReferenceInstruction).reference as? TypeReference }
        if (nextCast?.type == "Ljava/util/concurrent/Future;") return field
    }
    error("Missing Future AtomicReference field on ${resolveMethod.definingClass}")
}

internal fun findLastCheckCastRegister(instructions: List<Instruction>, beforeIndex: Int, targetType: String): Int =
    (beforeIndex - 1 downTo 0)
        .firstOrNull { idx ->
            val instr = instructions[idx]
            instr.opcode == Opcode.CHECK_CAST &&
                ((instr as ReferenceInstruction).reference as? TypeReference)?.type == targetType
        }
        ?.let { (instructions[it] as OneRegisterInstruction).registerA }
        ?: error("Missing CHECK_CAST to $targetType before clickable call")

internal fun toBinaryName(dexDescriptor: String): String =
    dexDescriptor.removePrefix("L").removeSuffix(";").replace('/', '.')
