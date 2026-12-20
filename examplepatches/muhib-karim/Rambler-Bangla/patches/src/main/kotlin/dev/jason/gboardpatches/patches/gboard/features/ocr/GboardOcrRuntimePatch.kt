package dev.jason.gboardpatches.patches.gboard.features.ocr

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardOcrRuntimePatch = bytecodePatch(description = "覆寫 OCR backend、optional module request 與 non-Latin thin recognizer init。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        GboardOcrPatchTargets.preflight(this)
        findMutableMethodOrThrow(GboardOcrPatchTargets.configLabel).applyOcrObjectReturnDelegate(RuntimeCallId.OCR_RUNTIME_APPLY_CONFIG_LABEL)
        findMutableMethodOrThrow(GboardOcrPatchTargets.languageHint).applyOcrObjectReturnDelegate(RuntimeCallId.OCR_RUNTIME_APPLY_LANGUAGE_HINT)
        findMutableMethodOrThrow(GboardOcrPatchTargets.loggingLibrary).applyOcrObjectReturnDelegate(RuntimeCallId.OCR_RUNTIME_APPLY_LOGGING_LIBRARY)
        findMutableMethodOrThrow(GboardOcrPatchTargets.optionalModuleName).applyOcrObjectReturnDelegate(RuntimeCallId.OCR_RUNTIME_APPLY_OPTIONAL_MODULE_NAME)
        findMutableMethodOrThrow(GboardOcrPatchTargets.moduleId).applyOcrObjectReturnDelegate(RuntimeCallId.OCR_RUNTIME_APPLY_MODULE_ID)
        findMutableMethodOrThrow(GboardOcrPatchTargets.moduleAvailability).applyOcrBooleanReturnDelegate(RuntimeCallId.OCR_RUNTIME_APPLY_MODULE_AVAILABILITY)
        listOf(GboardOcrPatchTargets.optionalModuleBuilder, GboardOcrPatchTargets.moduleManagerRequest).forEach {
            findMutableMethodOrThrow(it).applyOcrObjectReturnDelegate(RuntimeCallId.OCR_RUNTIME_APPLY_OPTIONAL_MODULE_REQUEST, "[Llfy;")
        }
        findMutableMethodOrThrow(GboardOcrPatchTargets.thinRecognizerInit).applyOcrVoidReturnDelegate(RuntimeCallId.OCR_RUNTIME_AFTER_THIN_INIT)
    }
}

internal fun MutableMethod.applyOcrObjectReturnDelegate(call: RuntimeCallId, castType: String? = null) =
    applyOcrReturnDelegate(call, "RETURN_OBJECT", "MOVE_RESULT_OBJECT", "move-result-object", "object", castType)

internal fun MutableMethod.applyOcrBooleanReturnDelegate(call: RuntimeCallId) =
    applyOcrReturnDelegate(call, "RETURN", "MOVE_RESULT", "move-result", "boolean", null)

private fun MutableMethod.applyOcrReturnDelegate(call: RuntimeCallId, returnOpcode: String, moveOpcode: String, moveSmali: String, kind: String, castType: String?) {
    val abi = RuntimeAbiCatalog.abi(call)
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val returns = returnInstructionIndices().filter { insns[it].isOpcode(returnOpcode) }
    check(returns.isNotEmpty()) { "No $returnOpcode in $definingClass->$name" }
    val existing = insns.count { it.isMethodReference(abi.reference) }
    if (existing > 0) {
        val off = if (castType == null) 0 else 1
        check(existing == returns.size && returns.all { idx ->
            val reg = (insns[idx] as OneRegisterInstruction).registerA
            insns.getOrNull(idx - 2 - off)?.isInvoke("INVOKE_STATIC", abi.reference, reg) == true &&
                insns.getOrNull(idx - 1 - off)?.isRegisterOperation(moveOpcode, reg) == true &&
                (castType == null || insns.getOrNull(idx - 1)?.isRegisterOperation("CHECK_CAST", reg) == true)
        }) { "Malformed OCR $kind delegate in $definingClass->$name" }
        return
    }
    returns.asReversed().forEach { idx ->
        val reg = (insns[idx] as OneRegisterInstruction).registerA
        addInstructions(idx, "${RuntimeCallEmitter.invoke(call, "v$reg")}\n$moveSmali v$reg${castType?.let { "\ncheck-cast v$reg, $it" }.orEmpty()}")
    }
}

internal fun MutableMethod.applyOcrVoidReturnDelegate(call: RuntimeCallId) {
    val abi = RuntimeAbiCatalog.abi(call)
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val returns = returnInstructionIndices().filter { insns[it].isOpcode("RETURN_VOID") }
    check(returns.isNotEmpty()) { "No RETURN_VOID in $definingClass->$name" }
    val receiverReg = implementation!!.registerCount - 1; val existing = insns.count { it.isMethodReference(abi.reference) }
    if (existing > 0) {
        check(existing == returns.size && returns.all { insns.getOrNull(it - 1)?.isInvoke("INVOKE_STATIC", abi.reference, receiverReg) == true }) { "Malformed OCR void delegate in $definingClass->$name" }
        return
    }
    returns.asReversed().forEach { addInstructions(it, RuntimeCallEmitter.invoke(call, "p0")) }
}
