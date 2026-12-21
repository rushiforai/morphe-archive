package app.swiftbackup.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/*
 * Helpers for deriving obfuscated references from stock code instead of hardcoding R8 names.
 * Every lookup either finds exactly what it expects or throws, so a changed app layout fails the
 * patch with a message naming the anchor rather than producing bytecode that breaks at runtime.
 */

internal fun fail(message: String): Nothing = throw PatchException("Swift Backup: $message")

internal val Method.instructionList: List<Instruction>
    get() = implementation?.instructions?.toList() ?: emptyList()

internal val Instruction.methodRef: MethodReference?
    get() = (this as? ReferenceInstruction)?.reference as? MethodReference

internal val Instruction.fieldRef: FieldReference?
    get() = (this as? ReferenceInstruction)?.reference as? FieldReference

internal val Instruction.stringRef: String?
    get() = ((this as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string

internal val Instruction.typeRef: String?
    get() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

/** Parameter types as plain strings (dexlib2 may hand out other CharSequence implementations). */
internal val MethodReference.params: List<String>
    get() = parameterTypes.map { it.toString() }

internal val MethodReference.smali: String
    get() = "$definingClass->$name(${params.joinToString("")})$returnType"

internal val FieldReference.smali: String
    get() = "$definingClass->$name:$type"

internal val Opcode.isInvoke: Boolean
    get() = name.startsWith("invoke-") // dexlib2 Opcode.name is the smali mnemonic

/** Method references called from [method], in order, optionally filtered. */
internal fun calls(method: Method, predicate: (Instruction, MethodReference) -> Boolean = { _, _ -> true }) =
    method.instructionList.mapNotNull { i -> i.methodRef?.takeIf { i.opcode.isInvoke && predicate(i, it) } }

/** The single call in [method] matching [predicate]; [what] names it in the failure message. */
internal fun singleCall(method: Method, what: String, predicate: (Instruction, MethodReference) -> Boolean) =
    calls(method, predicate).distinctBy { it.smali }.singleOrNull()
        ?: fail("expected one $what in ${method.smali}, found ${calls(method, predicate).map { it.smali }.distinct()}")

/** The single field accessed by [method] matching [predicate]. */
internal fun singleField(method: Method, what: String, predicate: (Instruction, FieldReference) -> Boolean) =
    method.instructionList.mapNotNull { i -> i.fieldRef?.takeIf { predicate(i, it) } }.distinctBy { it.smali }
        .singleOrNull() ?: fail("expected one $what in ${method.smali}")

/** The single method of [classDef] matching [predicate]. */
internal fun singleMethod(classDef: ClassDef, what: String, predicate: (Method) -> Boolean): Method =
    classDef.methods.filter(predicate).singleOrNull()
        ?: fail("expected one $what in ${classDef.type}, found ${classDef.methods.filter(predicate).map { it.smali }}")

/**
 * Replaces a placeholder method of an extension class with a public static implementation.
 * Parameters are addressed as plain registers: with N registers and P parameter words, the first
 * parameter is v(N - P).
 */
internal fun MutableClass.implementStatic(name: String, registers: Int, smali: String) {
    val stub = methods.filter { it.name == name }.singleOrNull()
        ?: fail("extension placeholder $type->$name is missing or overloaded")
    val replacement = MutableMethod(
        ImmutableMethod(
            type,
            name,
            stub.parameters.map { ImmutableMethodParameter(it.type, null, null) },
            stub.returnType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(registers)
        )
    ).apply { addInstructionsWithLabels(0, smali.trimIndent()) }
    methods.remove(stub)
    methods.add(replacement)
}
