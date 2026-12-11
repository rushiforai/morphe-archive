package com.topgboard.voicefirst.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal fun Instruction.stringLiteralOrNull(): String? =
    if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
    } else {
        null
    }

internal fun Instruction.methodRefOrNull(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.fieldRefOrNull(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Method.containsString(value: String): Boolean =
    implementation?.instructions?.any { it.stringLiteralOrNull() == value } == true

internal fun ClassDef.containsString(value: String): Boolean =
    methods.any { it.containsString(value) }

internal fun BytecodePatchContext.findClassByString(value: String): MutableClass {
    val def = classDefByOrNull { it.containsString(value) }
        ?: error("Class containing string \"$value\" not found")
    return mutableClassDefBy(def)
}

internal fun BytecodePatchContext.findClassByStringOrNull(value: String): MutableClass? {
    val def = classDefByOrNull { it.containsString(value) } ?: return null
    return mutableClassDefBy(def)
}

internal fun BytecodePatchContext.findClassByPredicate(
    description: String,
    predicate: (ClassDef) -> Boolean,
): MutableClass {
    val def = classDefByOrNull(predicate) ?: error("Class matching [$description] not found")
    return mutableClassDefBy(def)
}

internal fun MutableClass.findMethod(
    description: String,
    predicate: (MutableMethod) -> Boolean,
): MutableMethod = methods.firstOrNull(predicate)
    ?: error("Method [$description] not found in $type")

internal fun MutableMethod.returnIndices(): List<Int> =
    implementation?.instructions?.withIndex()
        ?.filter {
            it.value.opcode == Opcode.RETURN ||
                it.value.opcode == Opcode.RETURN_OBJECT ||
                it.value.opcode == Opcode.RETURN_VOID ||
                it.value.opcode == Opcode.RETURN_WIDE
        }
        ?.map { it.index }
        ?: emptyList()

/**
 * Finds an aabw (AccessoryInputModeNotification) static `()Z` is-active check that
 * references exactly the given zyr enum field (e.g. isVoice / isRambler) and no other
 * zyr enum field. Shared by the Rambler-in-toolbar and auto-collapse patches.
 */
internal fun findAabwIsMethod(
    aabwClass: MutableClass,
    enumFieldRef: String,
): String {
    val m = aabwClass.methods.firstOrNull { method ->
        val insns = method.implementation?.instructions ?: return@firstOrNull false
        method.returnType == "Z" &&
            method.parameterTypes.isEmpty() &&
            insns.size in 2..35 &&
            insns.any { it.fieldRefOrNull()?.toString() == enumFieldRef } &&
            insns.none { it.fieldRefOrNull()?.definingClass == enumFieldRef.substringBefore("->") && it.fieldRefOrNull()?.toString() != enumFieldRef }
    } ?: error("No aabw is-active method referencing $enumFieldRef")
    return "${aabwClass.type}->${m.name}()Z"
}
