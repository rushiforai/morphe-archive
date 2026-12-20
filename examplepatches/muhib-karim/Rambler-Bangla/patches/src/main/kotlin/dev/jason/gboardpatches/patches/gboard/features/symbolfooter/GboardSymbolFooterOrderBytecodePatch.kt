package dev.jason.gboardpatches.patches.gboard.features.symbolfooter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private const val EXPRESSION_CORPUS_MANAGER_CLASS = "Lgyo;"
private const val TARGET_METHOD_NAME = "a"
private const val TARGET_RETURN_TYPE = "Lwns;"
private val TARGET_PARAMETERS = listOf("Landroid/view/inputmethod/EditorInfo;", "Z")
private const val TARGET_DESCRIPTOR = "Lgyo;->a(Landroid/view/inputmethod/EditorInfo;Z)Lwns;"
private val FOOTER_RUNTIME_CALL = RuntimeCallId.SYMBOL_FOOTER_ORDER_RUNTIME_REORDER_EXPRESSION_CORPUS_LIST
private val FOOTER_RUNTIME_DESCRIPTOR = RuntimeAbiCatalog.abi(FOOTER_RUNTIME_CALL).reference
private const val FINAL_COLLECT_DESCRIPTOR = "Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;"
private const val RECEIVER_LAST_USE_DESCRIPTOR = "Lgym;-><init>(Lgyo;Landroid/view/inputmethod/EditorInfo;Z)V"
private const val STOCK_REGISTER_COUNT = 14
private const val PATCHED_REGISTER_COUNT = 17
private const val LEGACY_P0_REGISTER = 11
private const val PATCHED_P0_REGISTER = 14

internal val gboardSymbolFooterOrderBytecodePatch = bytecodePatch(description = "依使用者設定重排 expression footer corpus list。") {
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        val m = mutableClass(EXPRESSION_CORPUS_MANAGER_CLASS).methods.single {
            it.name == TARGET_METHOD_NAME && it.returnType == TARGET_RETURN_TYPE && it.parameterTypes == TARGET_PARAMETERS
        }
        val patched = m.applySymbolFooterOrderDelegate()
        if (patched !== m) check(mutableClass(EXPRESSION_CORPUS_MANAGER_CLASS).methods.let { it.remove(m) && it.add(patched) }) {
            "Could not replace expanded $TARGET_DESCRIPTOR"
        }
    }
}

internal fun MutableMethod.applySymbolFooterOrderDelegate(): MutableMethod {
    requireExactTarget()
    return applyVerified(VerifiedTransformationPlan(TARGET_DESCRIPTOR, MutableMethod::classifySymbolFooterOrder) { stock ->
        check(stock.implementation != null) { "No instructions in $TARGET_DESCRIPTOR" }
        stock.expandRegisterCount(PATCHED_REGISTER_COUNT).also { expanded ->
            expanded.addInstructions(0, ENTRY_PARAMETER_COPIES)
            expanded.addInstructions(
                expanded.singleReturnIndex(),
                "${RuntimeCallEmitter.invoke(FOOTER_RUNTIME_CALL, "p0, v$LEGACY_P0_REGISTER")}\nmove-result-object v$LEGACY_P0_REGISTER\ncheck-cast v$LEGACY_P0_REGISTER, $TARGET_RETURN_TYPE",
            )
        }
    })
}

private fun MutableMethod.classifySymbolFooterOrder() = when (requireGboardExpressionCorpusPatchState()) {
    GboardExpressionCorpusPatchState.STOCK, GboardExpressionCorpusPatchState.CUSTOM_ONLY -> {
        val regCount = implementation?.registerCount ?: error("No instructions in $TARGET_DESCRIPTOR")
        check(regCount == STOCK_REGISTER_COUNT) { "Unexpected register count in $TARGET_DESCRIPTOR: $regCount" }
        validateStockShape(); VerifiedTransformationState.STOCK
    }
    GboardExpressionCorpusPatchState.TAB_ONLY, GboardExpressionCorpusPatchState.COMPOSED -> { validateCompletedPatch(); VerifiedTransformationState.PATCHED }
}

private fun MutableMethod.requireExactTarget() = check(
    definingClass == EXPRESSION_CORPUS_MANAGER_CLASS && name == TARGET_METHOD_NAME && returnType == TARGET_RETURN_TYPE && parameterTypes == TARGET_PARAMETERS,
) { "Refusing non-target Symbol Footer method $definingClass->$name(${parameterTypes.joinToString("")})$returnType" }

private fun MutableMethod.validateStockShape() {
    val insns = (implementation ?: error("No instructions in $TARGET_DESCRIPTOR")).instructions
    check(singleReturnIndex() == insns.lastIndex) { "$TARGET_DESCRIPTOR must end at its single RETURN_OBJECT" }
    check((insns.last() as OneRegisterInstruction).registerA == LEGACY_P0_REGISTER) { "$TARGET_DESCRIPTOR must return legacy p0/v$LEGACY_P0_REGISTER" }
    check(insns.count { it.isMethodReference(FINAL_COLLECT_DESCRIPTOR) } == 2) { "$TARGET_DESCRIPTOR must contain exactly two Stream.collect calls" }
    check(insns.count { it.isMethodReference(RECEIVER_LAST_USE_DESCRIPTOR) } == 1) { "$TARGET_DESCRIPTOR must contain the exact final original-receiver use" }
    check(insns.count { it.isMethodReference(FOOTER_RUNTIME_DESCRIPTOR) } == 0) { "$TARGET_DESCRIPTOR contains an orphan Symbol Footer delegate" }
}

private fun MutableMethod.validateCompletedPatch() {
    requireExactTarget()
    val impl = implementation ?: error("No instructions in $TARGET_DESCRIPTOR")
    check(impl.registerCount == PATCHED_REGISTER_COUNT) { "Malformed expanded register state in $TARGET_DESCRIPTOR" }
    val insns = impl.instructions
    check(insns.getOrNull(0).isExactMove("MOVE_OBJECT_FROM16", LEGACY_P0_REGISTER, PATCHED_P0_REGISTER) &&
        insns.getOrNull(1).isExactMove("MOVE_OBJECT_FROM16", LEGACY_P0_REGISTER + 1, PATCHED_P0_REGISTER + 1) &&
        insns.getOrNull(2).isExactMove("MOVE_FROM16", LEGACY_P0_REGISTER + 2, PATCHED_P0_REGISTER + 2)) {
        "$TARGET_DESCRIPTOR entry parameter copies are missing or malformed"
    }
    val ret = singleReturnIndex()
    check((insns[ret] as OneRegisterInstruction).registerA == LEGACY_P0_REGISTER)
    check(insns.size > 3 && insns[ret - 3].isInvoke("INVOKE_STATIC", FOOTER_RUNTIME_DESCRIPTOR, PATCHED_P0_REGISTER, LEGACY_P0_REGISTER) &&
        insns[ret - 2].isRegisterOperation("MOVE_RESULT_OBJECT", LEGACY_P0_REGISTER) && insns[ret - 1].isRegisterOperation("CHECK_CAST", LEGACY_P0_REGISTER)) {
        "$TARGET_DESCRIPTOR final Symbol Footer delegate is missing or malformed"
    }
    check(insns.count { it.isMethodReference(FOOTER_RUNTIME_DESCRIPTOR) } == 1 && insns.count { it.isMethodReference(FINAL_COLLECT_DESCRIPTOR) } == 2 &&
        insns.count { it.isMethodReference(RECEIVER_LAST_USE_DESCRIPTOR) } == 1)
}

private fun MutableMethod.singleReturnIndex(): Int {
    val insns = implementation?.instructions ?: error("No instructions in $TARGET_DESCRIPTOR")
    return returnInstructionIndices().filter { insns[it].isOpcode("RETURN_OBJECT") }.also { check(it.size == 1) { "$TARGET_DESCRIPTOR must contain exactly one RETURN_OBJECT" } }.single()
}

private val ENTRY_PARAMETER_COPIES = "move-object/from16 v$LEGACY_P0_REGISTER, p0\nmove-object/from16 v${LEGACY_P0_REGISTER + 1}, p1\nmove/from16 v${LEGACY_P0_REGISTER + 2}, p2"
