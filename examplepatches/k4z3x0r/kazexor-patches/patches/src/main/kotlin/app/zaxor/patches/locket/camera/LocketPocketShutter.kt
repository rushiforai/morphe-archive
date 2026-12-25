/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.locket.shared.LocketConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val OBJECT = "Ljava/lang/Object;"
private const val UNIT = "Lkotlin/Unit;"

private val photoCoroutineFingerprint = Fingerprint(
    returnType = OBJECT,
    strings = listOf("camera_photo:io"),
)

internal data class LocketPocketCaptureSite(
    val callback: MethodReference,
    val beforePhotoStateWrite: Int,
    val noCaptureExit: Int,
    val temporaryRegister: Int,
    val captureSourceRegister: Int,
)

/** Resolve the still-photo callback and the join after its pending-capture check. */
internal fun BytecodePatchContext.resolveLocketPocketCaptureSite(): LocketPocketCaptureSite {
    val photoCoroutine = photoCoroutineFingerprint.method.definingClass
    val matches = mutableListOf<LocketPocketCaptureSite>()
    classDefForEach { cls ->
        cls.methods.filter { it.name == "invoke" && it.parameterTypes == listOf(OBJECT) && it.returnType == OBJECT }
            .mapNotNullTo(matches) { findPocketCaptureSite(it, photoCoroutine) }
    }
    return matches.singleOrNull()
        ?: throw PatchException("Expected one guarded Locket photo callback, found ${matches.size}")
}

internal fun findPocketCaptureSite(callback: Method, photoCoroutine: String): LocketPocketCaptureSite? {
    if (AccessFlags.STATIC.isSet(callback.accessFlags) || callback.parameterTypes != listOf(OBJECT) ||
        callback.returnType != OBJECT
    ) return null
    val insns = callback.implementation?.instructions?.toList() ?: return null
    val photoConstructor = insns.indices.filter { i ->
        val ref = insns[i].reference() as? MethodReference
        insns[i].opcode == Opcode.INVOKE_DIRECT_RANGE &&
            ref?.definingClass == photoCoroutine && ref.name == "<init>"
    }.singleOrNull() ?: return null
    val offsets = IntArray(insns.size)
    for (i in 1 until insns.size) offsets[i] = offsets[i - 1] + insns[i - 1].codeUnits

    return (4 until photoConstructor).mapNotNull { join ->
        // The null-job arm jumps here. The completed-job arm falls through.
        // The first instruction overwrites the register with the photo state sink.
        val load = insns[join] as? TwoRegisterInstruction ?: return@mapNotNull null
        val sink = load.reference() as? FieldReference ?: return@mapNotNull null
        val nullJob = insns[join - 4] as? OneRegisterInstruction ?: return@mapNotNull null
        val test = insns[join - 3].reference() as? MethodReference ?: return@mapNotNull null
        val result = insns[join - 2] as? OneRegisterInstruction ?: return@mapNotNull null
        val branch = insns[join - 1] as? OneRegisterInstruction ?: return@mapNotNull null
        val testCall = insns[join - 3] as? FiveRegisterInstruction ?: return@mapNotNull null
        val nullValue = insns.getOrNull(join + 1) as? OneRegisterInstruction ?: return@mapNotNull null
        val resetCall = insns.getOrNull(join + 2) as? FiveRegisterInstruction ?: return@mapNotNull null
        val reset = resetCall.reference() as? MethodReference ?: return@mapNotNull null
        if (load.opcode != Opcode.IGET_OBJECT || sink.type != reset.definingClass ||
            reset.parameterTypes != listOf(OBJECT) || reset.returnType != "V" ||
            nullJob.opcode != Opcode.IF_EQZ ||
            (nullJob as? OffsetInstruction)?.codeOffset != offsets[join] - offsets[join - 4] ||
            test.name != "isCompleted" || test.parameterTypes.isNotEmpty() || test.returnType != "Z" ||
            testCall.opcode != Opcode.INVOKE_VIRTUAL || testCall.registerCount != 1 ||
            testCall.registerC != nullJob.registerA ||
            result.opcode != Opcode.MOVE_RESULT || branch.opcode != Opcode.IF_EQZ ||
            listOf(nullJob.registerA, result.registerA, branch.registerA).any { it != load.registerA } ||
            nullValue.opcode != Opcode.CONST_4 || (nullValue as? NarrowLiteralInstruction)?.narrowLiteral != 0 ||
            resetCall.opcode != Opcode.INVOKE_VIRTUAL || resetCall.registerCount != 2 ||
            resetCall.registerC != load.registerA || resetCall.registerD != nullValue.registerA
        ) return@mapNotNull null

        val failed = branch as? OffsetInstruction ?: return@mapNotNull null
        val exit = offsets.indexOf(offsets[join - 1] + failed.codeOffset)
        val unit = insns.getOrNull(exit)?.reference() as? FieldReference ?: return@mapNotNull null
        val unitLoad = insns[exit] as? OneRegisterInstruction ?: return@mapNotNull null
        val unitReturn = insns.getOrNull(exit + 1) as? OneRegisterInstruction ?: return@mapNotNull null
        if (exit <= photoConstructor || insns[exit].opcode != Opcode.SGET_OBJECT ||
            unit.definingClass != UNIT || unit.type != UNIT ||
            unitReturn.opcode != Opcode.RETURN_OBJECT || unitReturn.registerA != unitLoad.registerA
        ) return@mapNotNull null

        val hardwareSource = insns.getOrNull(join + 4) as? OneRegisterInstruction ?: return@mapNotNull null
        val sourceField = hardwareSource.reference() as? FieldReference ?: return@mapNotNull null
        val compare = insns.getOrNull(join + 5) as? TwoRegisterInstruction ?: return@mapNotNull null
        val source = compare.registerA
        if (hardwareSource.opcode != Opcode.SGET_OBJECT || sourceField.definingClass != sourceField.type ||
            compare.opcode != Opcode.IF_NE || compare.registerB != hardwareSource.registerA ||
            source == load.registerA ||
            insns.subList(0, join).none {
                it.opcode == Opcode.CHECK_CAST && (it as? OneRegisterInstruction)?.registerA == source &&
                    (it.reference() as? TypeReference)?.type == sourceField.type
            }
        ) return@mapNotNull null

        LocketPocketCaptureSite(callback, join, exit, load.registerA, source)
    }.singleOrNull()
}

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference

/** Preserve the stock branch target at the photo-only join and reuse its exit. */
internal fun BytecodePatchContext.installLocketPocketShutter() {
    val site = resolveLocketPocketCaptureSite()
    val ref = site.callback
    val method = mutableClassDefBy(ref.definingClass).methods.single {
        it.name == ref.name && it.parameterTypes == ref.parameterTypes && it.returnType == ref.returnType
    }
    val implementation = method.implementation ?: throw PatchException("Missing Locket still shutter body")
    injectLocketPocketShutter(implementation, site)
}

internal fun injectLocketPocketShutter(implementation: MutableMethodImplementation, site: LocketPocketCaptureSite) {
    val join = site.beforePhotoStateWrite
    val original = implementation.instructions.getOrNull(join) as? BuilderInstruction22c
    val temporary = site.temporaryRegister
    val source = site.captureSourceRegister
    if (original?.opcode != Opcode.IGET_OBJECT || original.registerA != temporary ||
        implementation.instructions.getOrNull(site.noCaptureExit)?.opcode != Opcode.SGET_OBJECT ||
        implementation.instructions.getOrNull(site.noCaptureExit + 1)?.opcode != Opcode.RETURN_OBJECT ||
        temporary !in 0..15 || source !in 0..15 || temporary == source
    ) throw PatchException("Unexpected Locket still shutter register layout")
    val exit = implementation.newLabelForIndex(site.noCaptureExit)
    val hook = ImmutableMethodReference(HOOKS_CLASS, "shouldBlockPocketShutter", listOf(OBJECT), "Z")
    implementation.replaceInstruction(join, BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, source, 0, 0, 0, 0, hook))
    implementation.addInstruction(join + 1, BuilderInstruction11x(Opcode.MOVE_RESULT, temporary))
    implementation.addInstruction(join + 2, BuilderInstruction21t(Opcode.IF_NEZ, temporary, exit))
    implementation.addInstruction(join + 3, BuilderInstruction22c(
        original.opcode, original.registerA, original.registerB, original.reference,
    ))
}
