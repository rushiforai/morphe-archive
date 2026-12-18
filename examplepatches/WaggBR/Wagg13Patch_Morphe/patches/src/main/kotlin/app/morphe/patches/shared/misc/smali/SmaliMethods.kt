/*
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * reduzido aos membros usados pelo patch do DevCheck (descriptor +
 * addDefaultConstructor). Ver shared/misc/pairip/VirtualizedMethods.kt.
 */
package app.morphe.patches.shared.misc.smali

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.formatter.DexFormatter
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.nio.ByteBuffer

internal fun descriptor(method: MethodReference): String = DexFormatter.INSTANCE.getMethodDescriptor(method)

internal fun descriptor(field: FieldReference): String = DexFormatter.INSTANCE.getFieldDescriptor(field)

private fun MutableClass.compileMethod(
    name: String,
    parameters: List<ImmutableMethodParameter>,
    returnType: String,
    accessFlags: Int,
    registers: Int,
    smali: String,
): MutableMethod {
    val hasTryBlocks = ".catch" in smali
    val implementation = if (hasTryBlocks) {
        assembleImplementation(name, parameters, returnType, accessFlags, registers, smali)
    } else {
        MutableMethodImplementation(registers)
    }
    return ImmutableMethod(type, name, parameters, returnType, accessFlags, null, null, implementation)
        .toMutable().apply { if (!hasTryBlocks) addInstructions(0, smali) }
}

private fun MutableClass.assembleImplementation(
    name: String,
    parameters: List<ImmutableMethodParameter>,
    returnType: String,
    accessFlags: Int,
    registers: Int,
    smali: String,
): MutableMethodImplementation {
    val signature = "$name(${parameters.joinToString("") { it.type }})$returnType"
    val source = """
        .class public $type
        .super Ljava/lang/Object;
        .method ${AccessFlags.formatAccessFlagsForMethod(accessFlags)} $signature
            .registers $registers
            $smali
        .end method
    """.trimIndent()
    val method = DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(assembleDex(listOf(source))))
        .classes.single().methods.single()
    return MutableMethodImplementation(checkNotNull(method.implementation) { "$type->$signature has no body" })
}

internal fun MutableClass.addMethod(
    name: String,
    parameters: List<String>,
    returnType: String,
    accessFlags: Int,
    registers: Int,
    smali: String,
): MutableMethod = compileMethod(
    name,
    parameters.map { ImmutableMethodParameter(it, null, null) },
    returnType,
    accessFlags,
    registers,
    smali,
).also(methods::add)

// Port 1.14.1: o InlineSmaliCompiler não aceita registradores temporários t0..t9
// (2.x). Aloca n registradores locais livres, crescendo o registerCount via
// reflexão quando o método não tem locais bastantes (mesmo truque do patch
// LightroomPairipBytecodePatch deste repo).
internal fun MutableMethod.allocateRegisters(count: Int): List<String> {
    val impl = implementation
        ?: throw IllegalStateException("allocateRegisters: $definingClass->$name has no implementation")
    fun width(type: String) = if (type == "J" || type == "D") 2 else 1
    val paramRegisters = (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.sumOf { width(it.toString()) }
    val available = impl.registerCount - paramRegisters
    if (available < count) {
        val field = impl.javaClass.getDeclaredField("registerCount")
            .apply { isAccessible = true }
        field.setInt(impl, impl.registerCount + (count - available))
    }
    return (0 until count).map { "v$it" }
}

internal fun MutableClass.addDefaultConstructor() {
    if (methods.any { it.name == "<init>" && it.parameterTypes.isEmpty() }) return
    methods.add(
        compileMethod(
            "<init>",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            1,
            "invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nreturn-void",
        ),
    )
}
