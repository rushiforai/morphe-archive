package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal enum class GboardFlagFamilyArgumentShape { FLAG_NAME_AND_RESULT, RECEIVER_AND_RESULT }

internal enum class GboardFlagFamilyFeature(
    val compositionOrder: Int, val runtimeCall: RuntimeCallId,
    val argumentShape: GboardFlagFamilyArgumentShape = GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
) {
    LANGUAGE_MODELS(5, RuntimeCallId.LANGUAGE_MODELS_RUNTIME_APPLY_FLAG_VALUE, GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT),
    DEVICE_INTELLIGENCE(10, RuntimeCallId.DEVICE_INTELLIGENCE_RUNTIME_APPLY_FLAG_VALUE),
    GRAMMAR_CHECKER(20, RuntimeCallId.GRAMMAR_CHECKER_RUNTIME_APPLY_FLAG_VALUE),
    INLINE_SUGGESTIONS(30, RuntimeCallId.INLINE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE),
    KEY_SHAPE_SELECTION(40, RuntimeCallId.KEY_SHAPE_SELECTION_RUNTIME_APPLY_FLAG_VALUE),
    ACCESS_POINTS_MENU_STYLE(100, RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE),
    ADVANCED_VOICE_TYPING(200, RuntimeCallId.ADVANCED_VOICE_RUNTIME_AFTER_FLAG_VALUE, GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT),
    AI_WRITING_TOOLS(300, RuntimeCallId.AI_WRITING_TOOLS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE, GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT),
    CHANGE_EMOJI_SIZE(400, RuntimeCallId.EMOJI_SIZE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE),
    CLIPBOARD_CUSTOM_CHARACTER_LIMIT(500, RuntimeCallId.CLIPBOARD_CONTENT_LIMIT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE),
    ENABLE_ACCESSIBILITY_LAYOUT(600, RuntimeCallId.ACCESSIBILITY_LAYOUT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE),
    ENABLE_CURSOR_TRACKPAD_MODE(700, RuntimeCallId.CURSOR_TRACKPAD_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE),
    ENABLE_OCR_SCAN_TEXT(800, RuntimeCallId.OCR_RUNTIME_APPLY_FLAG_VALUE),
    USE_BLUETOOTH_MICROPHONE(900, RuntimeCallId.BLUETOOTH_MICROPHONE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE, GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT),
    CLOSE_PROACTIVE_SUGGESTIONS(1000, RuntimeCallId.CLOSE_PROACTIVE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE),
    QUICK_INSERT(1200, RuntimeCallId.QUICK_INSERT_RUNTIME_APPLY_FLAG_VALUE),
    ACCESS_POINT_COUNT(1300, RuntimeCallId.ACCESS_POINT_COUNT_RUNTIME_APPLY_FLAG_VALUE),
    KEYPRESS_HAPTICS(1400, RuntimeCallId.KEYPRESS_HAPTICS_RUNTIME_APPLY_FLAG_VALUE),
    GBOARD_DATA_BACKUP(1500, RuntimeCallId.GBOARD_DATA_BACKUP_RUNTIME_APPLY_FLAG_VALUE);

    val spec: GboardFlagFamilyFeatureSpec get() = GboardFlagFamilyFeatureSpec(this, runtimeCall, argumentShape)
}

internal data class GboardFlagFamilyFeatureSpec(val feature: GboardFlagFamilyFeature, val runtimeCall: RuntimeCallId, val argumentShape: GboardFlagFamilyArgumentShape)

internal fun interface GboardFlagFamilyTransformation { fun apply(method: MutableMethod, selectedFeatures: Collection<GboardFlagFamilyFeatureSpec>) }

internal val gboardFlagFamilyTransformation = GboardFlagFamilyTransformation { method, specs ->
    if (specs.isEmpty()) return@GboardFlagFamilyTransformation
    val selected = specs.associateBy { it.feature }
    check(selected.size == specs.size) { "Duplicate flag-family feature intent" }
    val ordered = selected.values.sortedBy { it.feature.compositionOrder }
    check(ordered.zipWithNext().all { (a, b) -> a.feature.compositionOrder < b.feature.compositionOrder }) { "Duplicate flag-family composition order" }
    val plan = GboardFlagFamilyTransformationPlan.preflight(method, ordered)
    if (plan.patched) return@GboardFlagFamilyTransformation
    plan.apply(method)
    check(GboardFlagFamilyTransformationPlan.preflight(method, ordered).patched) { "Flag-family transformation did not produce the selected exact call chain" }
}

private val gboardFlagFamilyComposerPatch = bytecodePatch(description = "Compose selected Gboard flag getter policies in one verified transformation.") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch); execute { }
    finalize {
        val selected = GboardFlagFamilyFeatureSelections.take(this)
        if (selected.isEmpty()) return@finalize
        mutableFieldOrThrow(GboardVersionBindings.flagNameField)
        gboardFlagFamilyTransformation.apply(findMutableMethodOrThrow(GboardVersionBindings.flagBoolGetter), selected)
    }
}

internal fun gboardFlagFamilyFeaturePatch(description: String, feature: GboardFlagFamilyFeature) =
    bytecodePatch(description = description) {
        compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardFlagFamilyComposerPatch); execute { GboardFlagFamilyFeatureSelections.add(this, feature.spec) }
    }

internal class GboardFlagFamilySelectionStore<K : Any> : ContextMapSelectionStore<K, GboardFlagFamilyFeature, GboardFlagFamilyFeatureSpec>("flag-family") {
    fun add(context: K, spec: GboardFlagFamilyFeatureSpec) = add(context, spec.feature, spec)
}

private object GboardFlagFamilyFeatureSelections {
    private val store = GboardFlagFamilySelectionStore<BytecodePatchContext>()
    fun add(context: BytecodePatchContext, spec: GboardFlagFamilyFeatureSpec) = store.add(context, spec)
    fun take(context: BytecodePatchContext) = store.take(context)
}

private data class GboardFlagFamilyTransformationPlan(val patched: Boolean, val returns: List<Pair<Int, String>>, val receiverPreservationIndex: Int) {
    fun apply(method: MutableMethod) {
        check(!patched)
        returns.asReversed().forEach { (retIdx, delegate) -> method.addInstructions(retIdx, delegate) }
        method.addInstructions(receiverPreservationIndex, "move-object v$RECEIVER_SCRATCH_REGISTER, p0")
        method.protectGuardedFlagCalls()
    }

    companion object {
        fun preflight(method: MutableMethod, selected: List<GboardFlagFamilyFeatureSpec>): GboardFlagFamilyTransformationPlan {
            check(method.parameterTypes.isEmpty()) { "Flag-family composition requires the zero-argument flag getter" }
            selected.forEach { spec ->
                val abi = RuntimeAbiCatalog.abi(spec.runtimeCall)
                val expected = if (spec.argumentShape == GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT) listOf("Ljava/lang/String;", "Ljava/lang/Object;") else listOf("Ljava/lang/Object;", "Ljava/lang/Object;")
                check(abi.parameters == expected && abi.returnType == "Ljava/lang/Object;") { "Flag-family Runtime ABI shape mismatch for ${spec.runtimeCall}: ${abi.reference}" }
            }
            val impl = method.implementation ?: error("No instructions available in the flag getter")
            val insns = impl.instructions; val receiverReg = impl.registerCount - 1
            check(impl.registerCount == 3 && receiverReg == 2) { "Unexpected 18.0.3 flag getter register layout: count=${impl.registerCount} receiver=v$receiverReg" }
            val returnIndices = method.returnInstructionIndices().filter { insns[it].isOpcode("RETURN_OBJECT") }
            check(returnIndices.size == 1) { "18.0.3 flag getter must expose exactly one RETURN_OBJECT" }
            val resultRegs = returnIndices.associateWith { idx ->
                ((insns[idx] as? OneRegisterInstruction)?.registerA ?: error("RETURN_OBJECT at $idx does not expose registerA")).also { check(it <= 255) { "RETURN_OBJECT at $idx cannot be encoded by move-result-object" } }
            }
            check(resultRegs.values.single() == receiverReg) { "18.0.3 flag getter must materialize its result in p0" }
            val flagNameScratch = FLAG_NAME_SCRATCH_REGISTER.takeIf { selected.any { it.argumentShape == GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT } }
            if (GboardVersionBindings.targetVersion == "18.5.4") {
                val snapshots = insns.count { insn ->
                    val load = insn as? TwoRegisterInstruction; val field = insn.fieldReference()
                    insn.isOpcode("IGET_OBJECT") && load?.registerA == 0 && load.registerB == receiverReg && field?.definingClass == "Loki;" && field.name == "f" && field.type == "Lokr;"
                }
                check(snapshots == 1) { "18.5.4 flag snapshot carrier drift" }
            }
            val matIdx = insns.indices.singleOrNull { insns[it].isFormalResultMaterialization(receiverReg) } ?: error("Could not resolve exact 18.0.3 nxw#g result materialization")
            check(matIdx < returnIndices.single()) { "18.0.3 flag result materialization must precede RETURN_OBJECT" }
            val returnPlans = returnIndices.map { it to buildFlagFamilyDelegate(selected, resultRegs.getValue(it), flagNameScratch) }
            val receiverMoves = insns.indices.filter { insns[it].isReceiverPreservationMove(receiverReg) }
            val familyCalls = insns.indices.filter { insns[it].isFlagFamilyRuntimeReference() }
            val patched = when {
                receiverMoves.isEmpty() && familyCalls.isEmpty() -> { insns.requireScratchLiveness(matIdx, null); false }
                receiverMoves == listOf(matIdx - 1) && insns.hasExactSelectedCallChains(returnIndices, resultRegs, selected, familyCalls, flagNameScratch, matIdx) && method.hasGuardedFlagCalls() -> true
                else -> error("Malformed or extraneous flag-family transformation before mutation: receiverMoves=$receiverMoves, familyCalls=$familyCalls, returns=$returnIndices")
            }
            return GboardFlagFamilyTransformationPlan(patched, returnPlans, matIdx)
        }
    }
}

/** Ignore an extension linkage/initialization failure without clobbering the three live registers. */
internal fun MutableMethod.protectGuardedFlagCalls() {
    val code = checkNotNull(implementation)
    code.instructions.indices.filter { code.instructions[it].runtimeCallId() in GUARDED_FLAG_FAMILY_CALLS }.forEach { i ->
        check(code.instructions[i + 1].isOpcode("MOVE_RESULT_OBJECT"))
        val resume = code.newLabelForIndex(i + 2)
        code.addCatch("Ljava/lang/Throwable;", code.newLabelForIndex(i), resume, resume)
    }
}

private fun MutableMethod.hasGuardedFlagCalls(): Boolean {
    val code = checkNotNull(implementation); val insns = code.instructions
    return insns.indices.filter { insns[it].runtimeCallId() in GUARDED_FLAG_FAMILY_CALLS }.all { idx ->
        val start = insns.codeAddressOf(idx); val end = start + insns.drop(idx).take(2).sumOf { it.codeUnits }
        code.tryBlocks.count { b ->
            b.startCodeAddress == start && b.codeUnitCount == end - start &&
                b.exceptionHandlers.singleOrNull()?.let { it.exceptionType == "Ljava/lang/Throwable;" && it.handlerCodeAddress == end } == true
        } == 1
    }
}

private fun Instruction.isReceiverPreservationMove(receiverReg: Int) =
    (isOpcode("MOVE_OBJECT") || isOpcode("MOVE_OBJECT_FROM16")) && this is TwoRegisterInstruction && registerA == RECEIVER_SCRATCH_REGISTER && registerB == receiverReg

private fun buildFlagFamilyDelegate(selected: List<GboardFlagFamilyFeatureSpec>, resultReg: Int, flagNameScratch: Int?) = buildString {
    flagNameScratch?.let { append("iget-object v$it, v$RECEIVER_SCRATCH_REGISTER, ").append(GboardVersionBindings.flagNameField.reference).append('\n') }
    append(selected.joinToString("\n") { spec ->
        val firstArg = if (spec.argumentShape == GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT) "v${checkNotNull(flagNameScratch)}" else "v$RECEIVER_SCRATCH_REGISTER"
        "${emitFlagFamilyRuntimeCall(spec.runtimeCall, "$firstArg, v$resultReg")}\nmove-result-object v$resultReg"
    })
}

private fun List<Instruction>.hasExactSelectedCallChains(
    returnIndices: List<Int>, resultRegs: Map<Int, Int>, selected: List<GboardFlagFamilyFeatureSpec>,
    familyCalls: List<Int>, flagNameScratch: Int?, matIdx: Int,
): Boolean {
    val callsBySegment = returnIndices.mapIndexed { ord, retIdx ->
        familyCalls.filter { it in (if (ord == 0) 0 else returnIndices[ord - 1] + 1) until retIdx }
    }
    if (familyCalls.any { it > returnIndices.last() } || callsBySegment.flatten() != familyCalls) return false
    if (indices.filter { get(it).isExactFlagNameLoad(flagNameScratch) } != if (flagNameScratch == null) emptyList() else listOf(matIdx + 1)) return false
    requireScratchLiveness(matIdx, matIdx - 1)
    return callsBySegment.zip(returnIndices).all { (indices, retIdx) ->
        indices.size == selected.size && indices.zip(selected).all { (invokeIdx, spec) ->
            val insn = getOrNull(invokeIdx) ?: return@all false; val inv = insn as? FiveRegisterInstruction ?: return@all false
            val first = if (spec.argumentShape == GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT) checkNotNull(flagNameScratch) else RECEIVER_SCRATCH_REGISTER
            val move = getOrNull(invokeIdx + 1) as? OneRegisterInstruction ?: return@all false
            insn.isOpcode("INVOKE_STATIC") && inv.registerCount == 2 && inv.registerC == first && inv.registerD == resultRegs.getValue(retIdx) &&
                insn.runtimeCallId() == spec.runtimeCall && move.isOpcode("MOVE_RESULT_OBJECT") && move.registerA == resultRegs.getValue(retIdx)
        }
    }
}

private fun Instruction.isFormalResultMaterialization(receiverReg: Int): Boolean {
    val load = this as? TwoRegisterInstruction ?: return false; val field = fieldReference() ?: return false
    val (cls, fName) = when (GboardVersionBindings.targetVersion) {
        "18.0.3" -> "Lnyf;" to "c"; "18.5.4" -> "Lokr;" to "a"
        else -> error("Unsupported Gboard flag stock contract for ${GboardVersionBindings.targetVersion}")
    }
    return isOpcode("IGET_OBJECT") && load.registerA == receiverReg && load.registerB == FLAG_NAME_SCRATCH_REGISTER &&
        field.definingClass == cls && field.name == fName && field.type == "Ljava/lang/Object;"
}

private fun Instruction.isExactFlagNameLoad(scratch: Int?): Boolean {
    val s = scratch ?: return false; val load = this as? TwoRegisterInstruction ?: return false; val field = fieldReference() ?: return false
    return isOpcode("IGET_OBJECT") && load.registerA == s && load.registerB == RECEIVER_SCRATCH_REGISTER && GboardVersionBindings.flagNameField.matches(field)
}

private fun List<Instruction>.requireScratchLiveness(matIdx: Int, preservationIdx: Int?) {
    val writes = (0 until matIdx).filter { (get(it) as? OneRegisterInstruction)?.registerA == RECEIVER_SCRATCH_REGISTER }
    check(writes == listOfNotNull(preservationIdx)) { "18.0.3 receiver scratch v$RECEIVER_SCRATCH_REGISTER liveness drift: $writes" }
}

private fun Instruction.runtimeCallId() = methodReference()?.let { ref -> ALL_FLAG_FAMILY_RUNTIME_CALLS.firstOrNull { ref.matches(RuntimeAbiCatalog.abi(it)) } }
private fun Instruction.isFlagFamilyRuntimeReference() = methodReference()?.let { ref ->
    ALL_FLAG_FAMILY_RUNTIME_CALLS.any { RuntimeAbiCatalog.abi(it).let { a -> ref.definingClass == a.owner && ref.name == a.name } }
} == true
private fun MethodReference.matches(abi: RuntimeAbi) = definingClass == abi.owner && name == abi.name && parameterTypes == abi.parameters && returnType == abi.returnType

private fun emitFlagFamilyRuntimeCall(call: RuntimeCallId, registers: String): String = when (call) {
    RuntimeCallId.GBOARD_DATA_BACKUP_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.GBOARD_DATA_BACKUP_RUNTIME_APPLY_FLAG_VALUE, registers)
    RuntimeCallId.KEYPRESS_HAPTICS_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.KEYPRESS_HAPTICS_RUNTIME_APPLY_FLAG_VALUE, registers)
    RuntimeCallId.LANGUAGE_MODELS_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.LANGUAGE_MODELS_RUNTIME_APPLY_FLAG_VALUE, registers)
    RuntimeCallId.ACCESS_POINT_COUNT_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINT_COUNT_RUNTIME_APPLY_FLAG_VALUE, registers)
    RuntimeCallId.ACCESSIBILITY_LAYOUT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.ACCESSIBILITY_LAYOUT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE, registers)
    RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.ACCESS_POINTS_MENU_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE, registers)
    RuntimeCallId.ADVANCED_VOICE_RUNTIME_AFTER_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.ADVANCED_VOICE_RUNTIME_AFTER_FLAG_VALUE, registers)
    RuntimeCallId.AI_WRITING_TOOLS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.AI_WRITING_TOOLS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE, registers)
    RuntimeCallId.BLUETOOTH_MICROPHONE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.BLUETOOTH_MICROPHONE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE, registers)
    RuntimeCallId.CLIPBOARD_CONTENT_LIMIT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.CLIPBOARD_CONTENT_LIMIT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE, registers)
    RuntimeCallId.CLOSE_PROACTIVE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.CLOSE_PROACTIVE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE, registers)
    RuntimeCallId.CURSOR_TRACKPAD_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.CURSOR_TRACKPAD_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE, registers)
    RuntimeCallId.DEVICE_INTELLIGENCE_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.DEVICE_INTELLIGENCE_RUNTIME_APPLY_FLAG_VALUE, registers)
    RuntimeCallId.EMOJI_SIZE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.EMOJI_SIZE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE, registers)
    RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE, registers)
    RuntimeCallId.GRAMMAR_CHECKER_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.GRAMMAR_CHECKER_RUNTIME_APPLY_FLAG_VALUE, registers)
    RuntimeCallId.INLINE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.INLINE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE, registers)
    RuntimeCallId.KEY_SHAPE_SELECTION_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.KEY_SHAPE_SELECTION_RUNTIME_APPLY_FLAG_VALUE, registers)
    RuntimeCallId.OCR_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.OCR_RUNTIME_APPLY_FLAG_VALUE, registers)
    RuntimeCallId.QUICK_INSERT_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(RuntimeCallId.QUICK_INSERT_RUNTIME_APPLY_FLAG_VALUE, registers)
    else -> error("Runtime call $call does not belong to the flag family")
}

private const val FLAG_NAME_SCRATCH_REGISTER = 0
private const val RECEIVER_SCRATCH_REGISTER = 1
private val GUARDED_FLAG_FAMILY_CALLS = setOf(
    RuntimeCallId.LANGUAGE_MODELS_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.KEYPRESS_HAPTICS_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.GBOARD_DATA_BACKUP_RUNTIME_APPLY_FLAG_VALUE,
)
private val ALL_FLAG_FAMILY_RUNTIME_CALLS = GboardFlagFamilyFeature.entries
    .mapTo(linkedSetOf(RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE)) { it.runtimeCall }
