package dev.jason.gboardpatches.patches.gboard.features.writingtools

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardAiWritingToolsFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "以 18.0.3 typed flag tuple 啟用 Writing Tools 與官方 backend selector。", feature = GboardFlagFamilyFeature.AI_WRITING_TOOLS,
)

internal val autoFixRouteBuilder = GboardMethodTarget(classType = "Lrzb;", name = "v", parameterTypes = emptyList(), returnType = "Lvvw;")
internal val autoFixAmbiguityGate = GboardMethodTarget(classType = "Lgwf;", name = "a", parameterTypes = listOf("Lgwo;"), returnType = "Llyg;")
internal val genAiVoiceEditInit = GboardMethodTarget(classType = "Lifn;", name = "c", parameterTypes = listOf("Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;", "Lhmi;"), returnType = "V")
internal val smartEditInit = GboardMethodTarget(classType = "Lifn;", name = "d", parameterTypes = emptyList(), returnType = "V")
internal val genAiClientRefresh = GboardMethodTarget(classType = "Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;", name = "e", parameterTypes = emptyList(), returnType = "V")

private val genAiInitClientTypeRuntime = RuntimeCallId.AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_APPLY_GEN_AI_INIT_CLIENT_TYPE
private val smartEditInitClientTypeRuntime = RuntimeCallId.AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_APPLY_SMART_EDIT_INIT_CLIENT_TYPE
private val rememberGenAiInitRuntime = RuntimeCallId.AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_REMEMBER_GEN_AI_INIT_CALL
private val beginGenAiRefreshRuntime = RuntimeCallId.AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_BEGIN_GEN_AI_REFRESH
private val observeGenAiRefreshRuntime = RuntimeCallId.AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_OBSERVE_GEN_AI_REFRESH_CLIENT_TYPE
private val finishGenAiRefreshRuntime = RuntimeCallId.AI_WRITING_TOOLS_VOICE_COMMAND_RUNTIME_FINISH_GEN_AI_REFRESH

internal val gboardAiWritingTools1803AutoFixRoutePatch = bytecodePatch(description = "將 18.0.3 INTENT_AUTO_FIX 加入官方 Writing Tools v2 路由集合。") {
    compatibleWith(COMPATIBILITY_GBOARD); execute { findMutableMethodOrThrow(autoFixRouteBuilder).applyAutoFixRoute() }
}
internal val gboardAiWritingTools1803AutoFixAcceptancePatch = bytecodePatch(description = "讓 18.0.3 MobileBERT 已確認的 INTENT_AUTO_FIX 通過 V2 消歧。") {
    compatibleWith(COMPATIBILITY_GBOARD); execute { findMutableMethodOrThrow(autoFixAmbiguityGate).applyAutoFixAcceptance() }
}
internal val gboardAiWritingTools1803GenAiInitPatch = bytecodePatch(description = "在 18.0.3 GenAI voice-edit 初始化點相容 transient UNKNOWN client type。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute { findMutableMethodOrThrow(genAiVoiceEditInit).applyGenAiInitClientTypeCompatibility() }
}
internal val gboardAiWritingTools1803SmartEditInitPatch = bytecodePatch(description = "在 18.0.3 SmartEdit 初始化點相容 transient UNKNOWN client type。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute { findMutableMethodOrThrow(smartEditInit).applySmartEditInitClientTypeCompatibility() }
}
internal val gboardAiWritingTools1803GenAiRefreshPatch = bytecodePatch(description = "在 18.0.3 Smart Dictation client refresh 後重試缺失的 GenAI manager。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute { findMutableMethodOrThrow(genAiClientRefresh).applyGenAiClientRefreshRetry() }
}

internal fun MutableMethod.applyAutoFixRoute() {
    val insns = implementation?.instructions ?: error("No 18.0.3 Writing Tools v2 route builder implementation")
    check(implementation!!.registerCount == 3) { "18.0.3 Writing Tools v2 route builder register drift" }
    val existing = insns.count { it.isFieldReference("Lzxi;->c:Lzxi;") }
    if (existing != 0) { check(existing == 1) { "Duplicate INTENT_AUTO_FIX route entries" }; return }
    val builderInitIndices = insns.indices.filter { insns[it].isMethodReference("Lvvl;-><init>(I)V") }
    check(builderInitIndices.size == 1) { "Expected one exact Writing Tools v2 route-set builder initialization" }
    val builderInit = insns[builderInitIndices.single()] as? FiveRegisterInstruction
    check(builderInit != null && builderInit.registerCount == 2 && builderInit.registerC == 0 && builderInit.registerD == 1) { "18.0.3 Writing Tools v2 route-set builder register drift" }
    check(insns.count { it.isMethodReference("Lvvr;->g()Lvvw;") } == 1) { "Expected one exact Writing Tools v2 route-set freeze call" }
    addInstructions(builderInitIndices.single() + 1, "sget-object v1, Lzxi;->c:Lzxi;\ninvoke-virtual {v0, v1}, Lvvr;->h(Ljava/lang/Object;)V")
}

internal fun MutableMethod.applyAutoFixAcceptance() {
    val insns = implementation?.instructions ?: error("No 18.0.3 Writing Tools ambiguity implementation")
    check(implementation!!.registerCount == 6) { "18.0.3 Writing Tools ambiguity register drift" }
    val existing = insns.count { it.isFieldReference("Lzxi;->c:Lzxi;") }
    if (existing != 0) { check(existing == 1) { "Duplicate INTENT_AUTO_FIX ambiguity delegates" }; return }
    addInstructionsWithLabels(
        0, "iget-object v0, p1, Lgwo;->a:Lzxi;\nsget-object v1, Lzxi;->c:Lzxi;\nif-ne v0, v1, :jasondev_auto_fix_stock_ambiguity\nsget-object v0, Llyg;->e:Llyg;\nreturn-object v0",
        ExternalLabel("jasondev_auto_fix_stock_ambiguity", insns.first()),
    )
}

internal fun MutableMethod.applyGenAiInitClientTypeCompatibility() =
    applyClientTypeInitCompat(7, "Lunb;->cH(Lknm;)Z", 0, genAiInitClientTypeRuntime, rememberGenAiInitRuntime, "18.0.3 GenAI voice-edit init")

internal fun MutableMethod.applySmartEditInitClientTypeCompatibility() =
    applyClientTypeInitCompat(19, "Lunb;->cG(Lknm;)Z", 10, smartEditInitClientTypeRuntime, null, "18.0.3 SmartEdit init")

internal fun MutableMethod.applyGenAiClientRefreshRetry() {
    val insns = implementation?.instructions ?: error("No 18.0.3 GenAI client refresh implementation")
    check(implementation!!.registerCount == 4) { "18.0.3 GenAI client refresh register drift" }
    val counts = listOf(beginGenAiRefreshRuntime, observeGenAiRefreshRuntime, finishGenAiRefreshRuntime).map { id ->
        insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(id).reference) }
    }
    if (counts.sum() != 0) { check(counts.all { it == 1 }) { "Incomplete 18.0.3 GenAI client refresh delegates" }; return }
    val (_, producerIndex) = findClientTypePredicateAndProducer("Lunb;->cH(Lknm;)Z", 0, "18.0.3 refresh", requireMoveResult = false)
    val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
    check(returns.size == 1) { "Expected one 18.0.3 refresh RETURN_VOID" }
    addInstructions(returns.single(), RuntimeCallEmitter.invoke(finishGenAiRefreshRuntime, "p0"))
    addInstructions(producerIndex + 1, RuntimeCallEmitter.invoke(observeGenAiRefreshRuntime, "p0, v0"))
    addInstructions(0, RuntimeCallEmitter.invoke(beginGenAiRefreshRuntime, "p0"))
}

private fun MutableMethod.applyClientTypeInitCompat(
    expectedRegCount: Int, predicateDesc: String, reg: Int, runtimeCall: RuntimeCallId, rememberCall: RuntimeCallId?, label: String,
) {
    val insns = implementation?.instructions ?: error("No $label implementation")
    check(implementation!!.registerCount == expectedRegCount) { "$label register drift" }
    val rememberCalls = rememberCall?.let { id ->
        insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(id).reference) }.also { check(it <= 1) { "Duplicate $label remember delegates" } }
    } ?: 0
    val existing = insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(runtimeCall).reference) }
    if (existing != 0) { check(existing == 1 && (rememberCall == null || rememberCalls == 1)) { "Incomplete or duplicate $label delegates" }; return }
    val (predicateIndex, producerIndex) = findClientTypePredicateAndProducer(predicateDesc, reg, label, requireMoveResult = true)
    addInstructions(predicateIndex + 2, "${RuntimeCallEmitter.invoke(runtimeCall, "v${reg + 1}, v$reg")}\nmove-result v$reg")
    addInstructions(producerIndex + 1, "move-object v${reg + 1}, v$reg")
    if (rememberCall != null && rememberCalls == 0) addInstructions(0, RuntimeCallEmitter.invoke(rememberCall, "p0, p1, p2"))
}

private fun MutableMethod.findClientTypePredicateAndProducer(
    predicateDesc: String, reg: Int, label: String, requireMoveResult: Boolean,
): Pair<Int, Int> {
    val insns = implementation!!.instructions
    val predicateIndices = insns.indices.filter { insns[it].isMethodReference(predicateDesc) }
    check(predicateIndices.size == 1) { "Expected one exact $label client-type predicate" }
    val predicateIndex = predicateIndices.single()
    val predicate = insns[predicateIndex] as? FiveRegisterInstruction
    check(predicate != null && predicate.registerCount == 1 && predicate.registerC == reg) { "$label client-type predicate register drift" }
    if (requireMoveResult) {
        val moveResult = insns.getOrNull(predicateIndex + 1) as? OneRegisterInstruction
        check(moveResult != null && moveResult.opcode == Opcode.MOVE_RESULT && moveResult.registerA == reg) { "$label client-type predicate result drift" }
    }
    val producerIndices = insns.indices.filter { i ->
        i < predicateIndex && insns[i].isFieldReference("Lidr;->j:Lknm;") &&
            (insns[i] as? TwoRegisterInstruction)?.let { it.opcode == Opcode.IGET_OBJECT && it.registerA == reg } == true
    }
    check(producerIndices.size == 1) { "Expected one exact $label client-type producer" }
    return predicateIndex to producerIndices.single()
}
