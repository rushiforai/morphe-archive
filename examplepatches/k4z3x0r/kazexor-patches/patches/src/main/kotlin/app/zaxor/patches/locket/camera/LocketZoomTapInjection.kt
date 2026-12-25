/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val ZOOM_RUNTIME = "Lapp/zaxor/extension/locket/LocketZoomRuntime;"

internal fun BytecodePatchContext.installLocketZoomStops() {
    val sites = resolveLocketZoomSites()
    val selector = ImmutableMethodReference(ZOOM_RUNTIME, "select", List(4) { "F" }, "F")
    val bridge = installLocketZoomTapDestination(sites, selector)
    installLocketZoomActionLabel(sites, bridge)
    installLocketZoomEligibility(sites)
}

/**
 * Route the tap's candidate through a selector taking (stock, minimum, maximum, current).
 * The selector must return the stock ratio whenever the live setting is inactive.
 * Returns the model bridge reference so the UI can call exactly the same selector.
 */
internal fun BytecodePatchContext.installLocketZoomTapDestination(
    sites: LocketZoomSites,
    selector: MethodReference,
): String {
    val selectorClass = mutableClassDefBy(selector.definingClass)
    val selectorMethod = selectorClass.methods.singleOrNull {
        it.name == selector.name && it.parameterTypes == listOf("F", "F", "F", "F") && it.returnType == "F"
    }
    if (selectorMethod == null ||
        !AccessFlags.PUBLIC.isSet(selectorMethod.accessFlags) ||
        !AccessFlags.STATIC.isSet(selectorMethod.accessFlags)
    ) throw PatchException("Expected a public static Locket zoom selector taking four floats")

    val tap = mutableClassDefBy(sites.tap.definingClass).methods.singleOrNull {
        it.name == sites.tap.name && it.parameterTypes == sites.tap.parameterTypes && it.returnType == sites.tap.returnType
    } ?: throw PatchException("Locket zoom tap callback changed before injection")
    val original = tap.instructions.getOrNull(sites.destinationJoin) as? FiveRegisterInstruction
        ?: throw PatchException("Locket zoom tap no longer reaches the lens lookup")
    val lensLookup = (original as? ReferenceInstruction)?.reference as? MethodReference
        ?: throw PatchException("Locket zoom lens lookup has no reference")
    if (original.opcode != Opcode.INVOKE_VIRTUAL || original.registerCount != 1 ||
        lensLookup.parameterTypes.isNotEmpty() || lensLookup.returnType != "Lkotlin/Pair;" ||
        tap.instructions.getOrNull(sites.destinationJoin + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT ||
        sites.modelRegister !in 0..15 || sites.destinationRegister !in 0..15 ||
        sites.modelRegister == sites.destinationRegister ||
        original.registerC == sites.modelRegister || original.registerC == sites.destinationRegister
    ) throw PatchException("Unexpected register layout at the Locket zoom tap destination")

    val model = mutableClassDefBy(sites.minimum.definingClass)
    val bridgeName = "kxSelectCameraZoomTarget"
    if (model.methods.any { it.name == bridgeName }) throw PatchException("Locket zoom bridge already exists")
    val bridge = ImmutableMethod(
        model.type, bridgeName, listOf(ImmutableMethodParameter("F", null, null)), "F",
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value or AccessFlags.SYNTHETIC.value,
        null, null, MutableMethodImplementation(5),
    ).toMutable()
    bridge.addInstructions(
        0,
        """
            iget v0, p0, ${sites.minimum.smaliField()}
            iget v1, p0, ${sites.maximum.smaliField()}
            iget v2, p0, ${sites.ratio.smaliField()}
            invoke-static {p1, v0, v1, v2}, ${selector.smaliMethod()}
            move-result v0
            return v0
        """.trimIndent(),
    )
    val bridgeRef = "${model.type}->$bridgeName(F)F"

    // Replace at the labelled location so the original branch and fallthrough both use
    // the bridge. The original lens lookup must stay adjacent to its move-result-object.
    val destination = "v${sites.destinationRegister}"
    tap.replaceInstruction(
        sites.destinationJoin,
        "invoke-virtual {v${sites.modelRegister}, $destination}, $bridgeRef",
    )
    tap.addInstructions(
        sites.destinationJoin + 1,
        """
            move-result $destination
            invoke-static {$destination}, $ZOOM_RUNTIME->recordTapRequest(F)V
            invoke-virtual {v${original.registerC}}, ${lensLookup.smaliMethod()}
        """.trimIndent(),
    )
    model.methods.add(bridge)
    return bridgeRef
}

private fun FieldReference.smaliField(): String = "$definingClass->$name:$type"

private fun MethodReference.smaliMethod(): String = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** Update only the stock accessibility action label. The current-ratio text stays unchanged. */
internal fun BytecodePatchContext.installLocketZoomActionLabel(sites: LocketZoomSites, bridge: String) {
    val button = mutableClassDefBy(sites.composeButton.definingClass).methods.singleOrNull {
        it.name == sites.composeButton.name && it.parameterTypes == sites.composeButton.parameterTypes &&
            it.returnType == sites.composeButton.returnType
    } ?: throw PatchException("Locket Compose zoom button changed before injection")
    val instructions = button.instructions.toList()
    val modelReceivers = instructions.mapNotNull {
        val ref = (it as? ReferenceInstruction)?.reference as? FieldReference
        if (it.opcode == Opcode.IGET && ref == sites.minimum) (it as? TwoRegisterInstruction)?.registerB else null
    }.distinct()
    val model = modelReceivers.singleOrNull() ?: throw PatchException("Expected one Locket zoom model register")

    val sitesForLabel = (0 until instructions.size - 11).mapNotNull { i ->
        val compare = instructions[i] as? ThreeRegisterInstruction ?: return@mapNotNull null
        val labelResult = instructions[i + 6] as? OneRegisterInstruction ?: return@mapNotNull null
        val scratch = instructions[i + 10] as? OneRegisterInstruction ?: return@mapNotNull null
        val descriptionCheck = instructions[i + 7] as? FiveRegisterInstruction ?: return@mapNotNull null
        val currentReadingFormatArgs = instructions[i + 8] as? FiveRegisterInstruction ?: return@mapNotNull null
        val loadLabel = (instructions[i + 5] as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@mapNotNull null
        val formatReading = (instructions[i + 11] as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@mapNotNull null
        val stock = compare.registerB
        val label = labelResult.registerA
        val temp = scratch.registerA
        if (compare.opcode != Opcode.CMPG_FLOAT || compare.registerA != label || compare.registerC != label ||
            instructions[i + 1].opcode != Opcode.IF_NEZ || instructions[i + 2].opcode != Opcode.CONST ||
            instructions[i + 3].opcode != Opcode.GOTO || instructions[i + 4].opcode != Opcode.CONST ||
            instructions[i + 5].opcode != Opcode.INVOKE_STATIC || labelResult.opcode != Opcode.MOVE_RESULT_OBJECT ||
            descriptionCheck.opcode != Opcode.INVOKE_VIRTUAL || descriptionCheck.registerCount != 1 ||
            currentReadingFormatArgs.opcode != Opcode.FILLED_NEW_ARRAY || currentReadingFormatArgs.registerCount != 1 ||
            descriptionCheck.registerC == temp || currentReadingFormatArgs.registerC == temp ||
            instructions[i + 9].opcode != Opcode.MOVE_RESULT_OBJECT || scratch.opcode != Opcode.CONST ||
            instructions[i + 11].opcode != Opcode.INVOKE_STATIC ||
            loadLabel.returnType != "Ljava/lang/String;" || loadLabel.parameterTypes.firstOrNull() != "I" ||
            formatReading.returnType != "Ljava/lang/String;" || formatReading.parameterTypes.getOrNull(1) != "[Ljava/lang/Object;" ||
            listOf(model, stock, label, temp).distinct().size != 4 ||
            listOf(model, stock, label, temp).any { it !in 0..15 }
        ) return@mapNotNull null
        ZoomLabelSite(i + 7, stock, label, temp)
    }
    val site = sitesForLabel.singleOrNull()
        ?: throw PatchException("Expected one Locket zoom action label, found ${sitesForLabel.size}")
    button.addInstructions(
        site.index,
        """
            invoke-virtual {v$model, v${site.stock}}, $bridge
            move-result v${site.scratch}
            invoke-static {v${site.label}, v${site.stock}, v${site.scratch}}, $ZOOM_RUNTIME->actionLabel(Ljava/lang/String;FF)Ljava/lang/String;
            move-result-object v${site.label}
        """.trimIndent(),
    )
}

private data class ZoomLabelSite(val index: Int, val stock: Int, val label: Int, val scratch: Int)

private fun BytecodePatchContext.installLocketZoomEligibility(sites: LocketZoomSites) {
    val model = mutableClassDefBy(sites.minimum.definingClass)
    val baseline = model.methods.singleOrNull { method ->
        method.parameterTypes.isEmpty() && method.returnType == "F" &&
            method.implementation?.instructions?.any { (it as? ReferenceInstruction)?.reference == sites.minimum } == true &&
            method.implementation?.instructions?.any { (it as? ReferenceInstruction)?.reference == sites.maximum } == true
    } ?: throw PatchException("No unique Locket camera neutral-ratio method")

    // The UI owner and stock tap each compare minimum against a neutral ratio.
    // Leave the camera-mode and viewfinder guards immediately before and after them intact.
    val matches = mutableListOf<Pair<MethodReference, ZoomEligibilitySite>>()
    classDefForEach { cls ->
        cls.methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            eligibilitySites(instructions, sites.minimum, baseline).forEach { matches += method to it }
        }
    }
    val tapMatch = matches.singleOrNull { it.first == sites.tap }
        ?: throw PatchException("No unique Locket stock tap eligibility check")
    val uiMatch = matches.singleOrNull { it.first != sites.tap && it.second.minimumImmediatelyBefore }
        ?: throw PatchException("No unique Locket stock zoom visibility check")
    if (matches.size != 2) throw PatchException("Unexpected Locket zoom eligibility checks: ${matches.size}")

    val bridgeName = "kxCameraZoomEligibility"
    if (model.methods.any { it.name == bridgeName }) throw PatchException("Locket zoom eligibility bridge already exists")
    val bridge = ImmutableMethod(
        model.type, bridgeName, emptyList(), "I",
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value or AccessFlags.SYNTHETIC.value,
        null, null, MutableMethodImplementation(5),
    ).toMutable()
    bridge.addInstructions(
        0,
        """
            invoke-virtual {p0}, ${baseline.smaliMethod()}
            move-result v0
            iget v1, p0, ${sites.minimum.smaliField()}
            iget v2, p0, ${sites.maximum.smaliField()}
            iget v3, p0, ${sites.ratio.smaliField()}
            invoke-static {v0, v1, v2, v3}, $ZOOM_RUNTIME->eligibility(FFFF)I
            move-result v0
            return v0
        """.trimIndent(),
    )
    for ((ref, _) in listOf(tapMatch, uiMatch)) {
        val method = mutableClassDefBy(ref.definingClass).methods.singleOrNull {
            it.name == ref.name && it.parameterTypes == ref.parameterTypes && it.returnType == ref.returnType
        } ?: throw PatchException("Missing mutable Locket zoom eligibility owner")
        val site = eligibilitySites(method.instructions.toList(), sites.minimum, baseline).singleOrNull()
            ?: throw PatchException("Locket zoom eligibility moved before patching")
        method.replaceInstruction(site.index, "invoke-virtual {v${site.model}}, ${model.type}->$bridgeName()I")
        // Replace in place to retain labels and the branch that consumes the signed result.
        method.replaceInstruction(site.index + 2, "nop")
    }
    model.methods.add(bridge)
}

private data class ZoomEligibilitySite(val index: Int, val model: Int, val minimumImmediatelyBefore: Boolean)

private fun eligibilitySites(
    instructions: List<Instruction>, minimum: FieldReference, baseline: MethodReference,
): List<ZoomEligibilitySite> = (1 until instructions.size - 3).mapNotNull { i ->
    val call = instructions[i] as? FiveRegisterInstruction ?: return@mapNotNull null
    val result = instructions[i + 1] as? OneRegisterInstruction ?: return@mapNotNull null
    val compare = instructions[i + 2] as? ThreeRegisterInstruction ?: return@mapNotNull null
    val branch = instructions[i + 3] as? OneRegisterInstruction ?: return@mapNotNull null
    if (call.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 1 ||
        (call as? ReferenceInstruction)?.reference != baseline ||
        result.opcode != Opcode.MOVE_RESULT || compare.opcode != Opcode.CMPG_FLOAT ||
        compare.registerA != result.registerA || compare.registerC != result.registerA ||
        branch.opcode != Opcode.IF_GEZ || branch.registerA != compare.registerA
    ) return@mapNotNull null
    val minIndex = (i - 1 downTo maxOf(0, i - 9)).firstOrNull { j ->
        val read = instructions[j] as? TwoRegisterInstruction
        read?.opcode == Opcode.IGET && read.registerA == compare.registerB && read.registerB == call.registerC &&
            (read as? ReferenceInstruction)?.reference == minimum
    } ?: return@mapNotNull null
    ZoomEligibilitySite(i, call.registerC, minIndex == i - 1)
}
