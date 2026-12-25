/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VALUE_ANIMATOR = "Landroid/animation/ValueAnimator;"
private const val VALUE_UPDATE_LISTENER = "Landroid/animation/ValueAnimator\$AnimatorUpdateListener;"

private val cameraZoomModel = Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf("CameraZoom(minimum=", ", maximum=", ", ratio="),
)

private val cameraZoomButton = Fingerprint(
    returnType = "V",
    strings = listOf("camera-zoom"),
)

internal data class LocketZoomSites(
    val tap: MethodReference,
    val composeButton: MethodReference,
    val minimum: FieldReference,
    val maximum: FieldReference,
    val ratio: FieldReference,
    val destinationJoin: Int,
    val modelRegister: Int,
    val destinationRegister: Int,
)

/**
 * Resolve the stock tap destination immediately before the host decides whether to
 * rebind the lens. Avoid the common zoom setter, which also handles pinch and rebind.
 */
internal fun BytecodePatchContext.resolveLocketZoomSites(): LocketZoomSites {
    val model = cameraZoomModel.method
    val button = cameraZoomButton.method
    val fields = model.implementation?.instructions?.mapNotNull { it.floatFieldRead() }.orEmpty()
    if (fields.size != 3 || fields.distinct().size != 3 || fields.any { it.definingClass != model.definingClass }) {
        throw PatchException("Expected distinct minimum, maximum and ratio fields in Locket CameraZoom")
    }
    val (minimum, maximum, ratio) = fields
    val buttonReads = button.implementation?.instructions?.mapNotNull { it.floatFieldRead() }.orEmpty()
    if (button.parameterTypes.firstOrNull() != model.definingClass || minimum !in buttonReads || ratio !in buttonReads) {
        throw PatchException("Locket camera zoom button did not read its CameraZoom model")
    }
    val tapMatches = mutableListOf<LocketZoomSites>()
    classDefForEach { cls ->
        cls.methods.filter { it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;" }
            .forEach { tap ->
                val site = locateTapDestination(tap, minimum, ratio) ?: return@forEach
                tapMatches += LocketZoomSites(
                    tap, button, minimum, maximum, ratio, site.index, site.modelRegister, site.destinationRegister,
                )
            }
    }
    return tapMatches.singleOrNull()
        ?: throw PatchException("Expected one Locket stock zoom tap destination, found ${tapMatches.size}")
}

private data class TapJoin(val index: Int, val modelRegister: Int, val destinationRegister: Int)

private fun locateTapDestination(tap: Method, minimum: FieldReference, ratio: FieldReference): TapJoin? {
    val insns = tap.implementation?.instructions?.toList() ?: return null
    val animatorCalls = insns.indices.filter { i ->
        insns[i].methodCall()?.matches(VALUE_ANIMATOR, "ofFloat", listOf("[F"), VALUE_ANIMATOR) == true
    }
    val animator = animatorCalls.singleOrNull() ?: return null
    if (insns.drop(animator).none {
            it.methodCall()?.matches(VALUE_ANIMATOR, "addUpdateListener", listOf(VALUE_UPDATE_LISTENER), "V") == true
        }
    ) return null

    val assignment = insns.getOrNull(animator - 1) as? ThreeRegisterInstruction ?: return null
    val factoryCall = insns[animator] as? FiveRegisterInstruction ?: return null
    if (assignment.opcode != Opcode.APUT || factoryCall.registerCount != 1 ||
        assignment.registerB != factoryCall.registerC
    ) return null
    val destination = assignment.registerA

    val candidates = (3 until animator).mapNotNull { i ->
        val lensLookup = insns[i].methodCall() ?: return@mapNotNull null
        val baselineLookup = insns[i - 2].methodCall() ?: return@mapNotNull null
        val baselineResult = insns[i - 1] as? OneRegisterInstruction ?: return@mapNotNull null
        val baselineCall = insns[i - 2] as? FiveRegisterInstruction ?: return@mapNotNull null
        val stockBranch = insns[i - 3] as? OffsetInstruction ?: return@mapNotNull null
        if (insns[i].opcode != Opcode.INVOKE_VIRTUAL || lensLookup.returnType != "Lkotlin/Pair;" ||
            lensLookup.parameterTypes.isNotEmpty() ||
            insns[i - 2].opcode != Opcode.INVOKE_VIRTUAL || baselineLookup.definingClass != minimum.definingClass ||
            baselineLookup.returnType != "F" || baselineLookup.parameterTypes.isNotEmpty() ||
            baselineCall.registerCount != 1 || baselineResult.opcode != Opcode.MOVE_RESULT ||
            baselineResult.registerA != destination || stockBranch.opcode != Opcode.IF_LEZ ||
            stockBranch.codeOffset != stockBranch.codeUnits + baselineCall.codeUnits + baselineResult.codeUnits
        ) return@mapNotNull null

        val model = baselineCall.registerC
        val before = insns.subList(0, i - 2)
        val readsMinimum = before.any { it.reads(minimum, model, destination) }
        val readsCurrent = before.any { it.reads(ratio, model) }
        if (readsMinimum && readsCurrent) TapJoin(i, model, destination) else null
    }
    return candidates.singleOrNull()
}

private fun Instruction.methodCall(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.floatFieldRead(): FieldReference? =
    if (opcode == Opcode.IGET) ((this as? ReferenceInstruction)?.reference as? FieldReference)
        ?.takeIf { it.type == "F" } else null

private fun Instruction.reads(field: FieldReference, receiver: Int, result: Int? = null): Boolean =
    this is TwoRegisterInstruction && floatFieldRead() == field && registerB == receiver &&
        (result == null || registerA == result)

private fun MethodReference.matches(owner: String, method: String, args: List<String>, result: String): Boolean =
    definingClass == owner && name == method && parameterTypes == args && returnType == result
