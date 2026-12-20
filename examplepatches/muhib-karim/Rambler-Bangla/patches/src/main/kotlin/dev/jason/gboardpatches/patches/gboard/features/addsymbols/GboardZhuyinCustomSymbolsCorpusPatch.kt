package dev.jason.gboardpatches.patches.gboard.features.addsymbols

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private const val EXPRESSION_CORPUS_MANAGER_CLASS = "Lgyo;"
private val CUSTOM_SYMBOLS_RUNTIME_DESCRIPTOR = RuntimeAbiCatalog.abi(RuntimeCallId.ADD_SYMBOLS_RUNTIME_APPEND_CUSTOM_CORPUS_ITEM).reference

internal val gboardZhuyinCustomSymbolsCorpusPatch = bytecodePatch(description = "在 expression corpus list 追加自訂 symbol tab。") {
    dependsOn(gboardZhuyinCustomSymbolsExtensionPatch)
    execute {
        findMutableMethodOrThrow(EXPRESSION_CORPUS_MANAGER_CLASS, name = "a", returnType = "Lwns;", parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z")).applyZhuyinCustomSymbolsCorpusDelegate()
    }
}

internal fun MutableMethod.applyZhuyinCustomSymbolsCorpusDelegate(): MutableMethod {
    check(definingClass == EXPRESSION_CORPUS_MANAGER_CLASS && name == "a" && returnType == "Lwns;" && parameterTypes == listOf("Landroid/view/inputmethod/EditorInfo;", "Z")) {
        "Refusing non-target Custom Symbols corpus method $definingClass->$name(${parameterTypes.joinToString("")})$returnType"
    }
    val state = requireGboardExpressionCorpusPatchState()
    val insns = implementation?.instructions ?: error("No instructions available in Lgyo;->a")
    val collectIndices = collectCallIndices(); val customRefs = insns.count { it.isMethodReference(CUSTOM_SYMBOLS_RUNTIME_DESCRIPTOR) }
    if (state == GboardExpressionCorpusPatchState.CUSTOM_ONLY || state == GboardExpressionCorpusPatchState.COMPOSED) {
        check(customRefs == 1) { "Completed Custom Symbols state is missing its exact runtime delegate" }
        validateCustomSymbolsCorpusDelegate(); return this
    }
    check(customRefs == 0) { "Stock/Tab-only expression corpus state contains an orphan Custom Symbols delegate" }
    val moveResult = indexOfFirstMoveResultAfter(collectIndices.last())
    check(moveResult >= 0) { "Could not resolve final collect() move-result in Lgyo;->a" }
    val reg = returnRegisterAt(moveResult)
    check(insns.getOrNull(moveResult + 1)?.isOpcode("CHECK_CAST") == true) { "Final collect() result in Lgyo;->a is not cast to Lwns;" }
    addInstructions(moveResult + 2, "${RuntimeCallEmitter.invoke(RuntimeCallId.ADD_SYMBOLS_RUNTIME_APPEND_CUSTOM_CORPUS_ITEM, "v$reg")}\nmove-result-object v$reg\ncheck-cast v$reg, Lwns;")
    validateCustomSymbolsCorpusDelegate(); return this
}

private fun MutableMethod.collectCallIndices() =
    methodCallIndices("Lj$/util/stream/Stream;", "collect", "Ljava/lang/Object;", listOf("Lj$/util/stream/Collector;")).also {
        check(it.size == 2) { "Expected exactly two Stream.collect calls in Lgyo;->a" }
    }

private fun MutableMethod.validateCustomSymbolsCorpusDelegate() {
    val insns = implementation?.instructions ?: error("No instructions available in Lgyo;->a")
    val moveResult = indexOfFirstMoveResultAfter(collectCallIndices().last())
    check(moveResult >= 0) { "Could not resolve final collect() move-result in Lgyo;->a" }
    val expectedReg = returnRegisterAt(moveResult)
    val customIndex = insns.indexOfFirst { it.isMethodReference(CUSTOM_SYMBOLS_RUNTIME_DESCRIPTOR) }
    check(customIndex >= 0 && insns.count { it.isMethodReference(CUSTOM_SYMBOLS_RUNTIME_DESCRIPTOR) } == 1) { "Custom Symbols corpus delegate is duplicated or orphaned" }
    val reg = insns[customIndex].invokeRegisters(CUSTOM_SYMBOLS_RUNTIME_DESCRIPTOR)?.singleOrNull() ?: error("Custom Symbols corpus delegate has an unexpected invoke format")
    check(customIndex == moveResult + 2 && insns.getOrNull(moveResult + 1)?.isRegisterOperation("CHECK_CAST", expectedReg) == true &&
        reg == expectedReg && insns.getOrNull(customIndex + 1)?.isRegisterOperation("MOVE_RESULT_OBJECT", reg) == true &&
        insns.getOrNull(customIndex + 2)?.isRegisterOperation("CHECK_CAST", reg) == true) { "Custom Symbols corpus delegate is incomplete or malformed" }
}
