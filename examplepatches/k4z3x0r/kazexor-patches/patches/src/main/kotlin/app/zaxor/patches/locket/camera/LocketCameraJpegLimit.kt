/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.locket.shared.LocketConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val FILE = "Ljava/io/File;"
private val encodeParameters = listOf(BITMAP, "Landroid/graphics/Bitmap\$CompressFormat;", "I", "Ljava/io/OutputStream;")

internal fun BytecodePatchContext.installLocketCameraJpegLimit() {
    val writers = mutableListOf<Pair<Method, List<String>>>()
    val captureInterface = mutableSetOf<String>()
    classDefForEach { cls ->
        val methods = cls.methods.toList()
        if (methods.size == 2 && methods.all { it.implementation == null } &&
            methods.any { it.returnType == BITMAP && it.parameterTypes.isEmpty() } &&
            methods.any { it.returnType == "V" && it.parameterTypes == listOf(FILE) }
        ) captureInterface += cls.type
        for (method in methods) {
            if (method.returnType != "V" || method.parameterTypes != listOf(FILE)) continue
            if (cameraEncodingCall(method, allowStock = true) != null) writers += method to cls.interfaces.toList()
        }
    }
    if (writers.size != 2 || writers.map { it.first.name }.distinct().size != 1) {
        throw PatchException("Expected one Locket CameraX and one fallback still-photo JPEG writer")
    }
    val writerContract = writers.map { it.second.toSet() }.reduce { a, b -> a intersect b } intersect captureInterface
    val owner = writerContract.singleOrNull() ?: throw PatchException("Ambiguous Locket still-photo writer contract")
    val writerName = writers.first().first.name
    if (mutableClassDefBy(owner).methods.none {
            it.name == writerName && it.returnType == "V" && it.parameterTypes == listOf(FILE)
        }) throw PatchException("Locket still-photo writers do not implement the same save method")
    for ((ref, _) in writers) {
        val method = mutableClassDefBy(ref.definingClass).methods.single {
            it.name == ref.name && it.parameterTypes == ref.parameterTypes && it.returnType == ref.returnType
        }
        val call = cameraEncodingCall(method) ?: throw PatchException("Locket JPEG policy call site changed")
        val signature = encodeParameters.joinToString("")
        method.replaceInstruction(call.first, "${call.second}, $HOOKS_CLASS->compressCameraJpegWithLimit($signature)Z")
    }
}

internal fun cameraEncodingCall(method: Method, allowStock: Boolean = false): Pair<Int, String>? {
    val insns = method.implementation?.instructions?.toList() ?: return null
    if (insns.none { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "JPEG encoding failed" }) return null
    return insns.mapIndexedNotNull { i, insn ->
        val m = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapIndexedNotNull null
        val policy = m.definingClass == HOOKS_CLASS && m.name == "compressBitmapWithPolicy" && m.parameterTypes == encodeParameters
        val stock = allowStock && m.definingClass == BITMAP && m.name == "compress" && m.parameterTypes == encodeParameters.drop(1) &&
            insn.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
        if ((!policy && !stock) || m.returnType != "Z" || insns.getOrNull(i + 1)?.opcode != Opcode.MOVE_RESULT)
            return@mapIndexedNotNull null
        val registers = when {
            (insn.opcode == Opcode.INVOKE_STATIC || stock && insn.opcode == Opcode.INVOKE_VIRTUAL) && insn is FiveRegisterInstruction && insn.registerCount == 4 ->
                "invoke-static {v${insn.registerC}, v${insn.registerD}, v${insn.registerE}, v${insn.registerF}}"
            (insn.opcode == Opcode.INVOKE_STATIC_RANGE || stock && insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) && insn is RegisterRangeInstruction && insn.registerCount == 4 ->
                "invoke-static/range {v${insn.startRegister} .. v${insn.startRegister + 3}}"
            else -> return@mapIndexedNotNull null
        }
        i to registers
    }.singleOrNull()
}
