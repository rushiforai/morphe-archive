/*
 * Original work Copyright © 2026 hxreborn (GPL-3.0-only)
 * https://github.com/hxreborn/morphe-patches
 * Modified for DarkBytePatches structure.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.darkbyte.patches.shared.misc.smali

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.formatter.DexFormatter
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.nio.ByteBuffer

internal fun descriptor(method: MethodReference): String = DexFormatter.INSTANCE.getMethodDescriptor(method)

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

internal fun MutableClass.replaceMethod(name: String, registers: Int, smali: String) =
    replaceMethod(methods.single { it.name == name }, registers, smali)

internal fun MutableClass.replaceMethod(original: Method, registers: Int, smali: String) {
    methods.remove(original)
    methods.add(
        compileMethod(
            original.name,
            original.parameters.map { ImmutableMethodParameter.of(it) },
            original.returnType,
            original.accessFlags,
            registers,
            smali,
        ),
    )
}