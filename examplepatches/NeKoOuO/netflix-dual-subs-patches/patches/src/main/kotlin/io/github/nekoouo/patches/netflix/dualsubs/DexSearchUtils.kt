/*
 * [INPUT]: Morphe 位元碼與 dexlib2 指令
 * [OUTPUT]: 類別、方法與欄位指紋查詢
 * [POS]: 符號解析器共用的搜尋函式
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.patches.netflix.dualsubs

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal fun BytecodePatchContext.findUniqueClassByStrings(
    vararg needles: String,
    extraFilter: (ClassDef) -> Boolean = { true }
): ClassDef {
    val seed = classDefByStrings(needles[0], StringComparisonType.EQUALS)
    val matches = seed.filter { cls ->
        needles.drop(1).all { s -> cls.containsAnyString(s) } && extraFilter(cls)
    }
    if (matches.size != 1) {
        throw PatchException("Expected 1 class matching strings ${needles.toList()}, found ${matches.size}: ${matches.map { it.type }}")
    }
    return matches[0]
}

internal fun BytecodePatchContext.isSameOrSuperclass(cls: ClassDef, targetType: String): Boolean {
    var cur: ClassDef? = cls
    var depth = 0
    while (cur != null && depth++ < 16) {
        if (cur.type == targetType) return true
        val sup = cur.superclass ?: return false
        cur = classDefByOrNull(sup)
    }
    return false
}

internal fun ClassDef.findMethodReadingField(fieldName: String, returnType: String): Method? =
    methods.firstOrNull { m ->
        m.parameterTypes.isEmpty() &&
            m.returnType == returnType &&
            m.readsFieldName(fieldName)
    }

internal fun ClassDef.containsAnyString(needle: String): Boolean =
    methods.any { it.containsString(needle) }

internal fun Method.instructionsList(): List<Instruction> =
    implementation?.instructions?.toList().orEmpty()

internal fun Method.instructionsOrThrow(): List<Instruction> =
    implementation?.instructions?.toList()
        ?: throw PatchException("Method has no implementation: $definingClass->$name")

internal fun Method.containsString(needle: String): Boolean =
    instructionsList().any { insn ->
        insn.stringLiteralOrNull() == needle
    }

internal fun Instruction.stringLiteralOrNull(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Method.readsField(ownerType: String, fieldName: String): Boolean =
    instructionsList().any { insn ->
        insn.opcode == Opcode.IGET_OBJECT &&
            (insn as? ReferenceInstruction)?.reference?.let { ref ->
                ref is FieldReference && ref.definingClass == ownerType && ref.name == fieldName
            } == true
    }

internal fun Method.readsFieldName(fieldName: String): Boolean =
    instructionsList().any { insn ->
        (insn.opcode == Opcode.IGET_OBJECT || insn.opcode == Opcode.IGET_WIDE || insn.opcode == Opcode.IGET) &&
            (insn as? ReferenceInstruction)?.reference?.let { ref ->
                ref is FieldReference && ref.name == fieldName
            } == true
    }

internal fun Method.callsMethod(predicate: (MethodReference) -> Boolean): Boolean =
    instructionsList().any { insn ->
        (insn as? ReferenceInstruction)?.reference?.let { ref ->
            ref is MethodReference && predicate(ref)
        } == true
    }

internal fun List<Instruction>.firstMethodRef(predicate: (MethodReference) -> Boolean): MethodReference? =
    firstNotNullOfOrNull { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference
        if (ref is MethodReference && predicate(ref)) ref else null
    }

internal fun List<Instruction>.firstFieldRef(predicate: (FieldReference) -> Boolean): FieldReference? =
    firstNotNullOfOrNull { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference
        if (ref is FieldReference && predicate(ref)) ref else null
    }

internal fun List<Instruction>.findBackwardsFieldRef(
    fromIndex: Int,
    maxLookback: Int = 12,
    predicate: (FieldReference) -> Boolean
): FieldReference? {
    for (i in fromIndex - 1 downTo maxOf(0, fromIndex - maxLookback)) {
        val insn = this[i]
        if (insn.opcode == Opcode.IGET_OBJECT) {
            val ref = (insn as? ReferenceInstruction)?.reference
            if (ref is FieldReference && predicate(ref)) return ref
        }
    }
    return null
}

internal fun MethodReference.descriptorSignature(): String =
    buildString {
        append('(')
        parameterTypes.forEach { append(it) }
        append(')')
        append(returnType)
    }

internal fun descriptorToJavaName(desc: String): String =
    desc.removePrefix("L").removeSuffix(";").replace('/', '.')
