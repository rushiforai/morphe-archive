package dev.jason.gboardpatches.patches.gboard.features.manualincognito

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardManualIncognitoLifecyclePatch = bytecodePatch(description = "在 18.0.3 input session lifecycle 與 incognito predicate 加入薄 delegate。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        findMutableMethodOrThrow(GboardManualIncognitoTargets.onStartInput).applyManualIncognitoEntryDelegate(RuntimeCallId.MANUAL_INCOGNITO_RUNTIME_ON_INPUT_STARTING)
        findMutableMethodOrThrow(GboardManualIncognitoTargets.onStartInputView).applyManualIncognitoEntryDelegate(RuntimeCallId.MANUAL_INCOGNITO_RUNTIME_ON_INPUT_VIEW_STARTING)
        findMutableMethodOrThrow(GboardManualIncognitoTargets.onWindowHidden).applyVoidExitLifecycleDelegate(RuntimeCallId.MANUAL_INCOGNITO_RUNTIME_ON_INPUT_WINDOW_HIDDEN, "p0")
        findMutableMethodOrThrow(GboardManualIncognitoTargets.incognitoPredicate).applyManualIncognitoBooleanReturnDelegate(RuntimeCallId.MANUAL_INCOGNITO_RUNTIME_APPLY_INCOGNITO_PREDICATE)
    }
}

internal fun MutableMethod.applyManualIncognitoEntryDelegate(call: RuntimeCallId) {
    val ref = RuntimeAbiCatalog.abi(call).reference; val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(ref) }
    if (existing > 0) { check(existing == 1 && insns[0].isMethodReference(ref)) { "Malformed manual incognito entry delegate in $definingClass->$name" }; return }
    addInstructions(0, RuntimeCallEmitter.invoke(call, "p0 .. p1"))
}

internal fun MutableMethod.applyManualIncognitoBooleanReturnDelegate(call: RuntimeCallId) {
    val ref = RuntimeAbiCatalog.abi(call).reference; val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val returns = returnInstructionIndices().filter { insns[it].isOpcode("RETURN") }.also { check(it.isNotEmpty()) { "No boolean RETURN in $definingClass->$name" } }
    val existing = insns.count { it.isMethodReference(ref) }
    if (existing > 0) {
        check(existing == returns.size && returns.all { idx ->
            val reg = (insns[idx] as OneRegisterInstruction).registerA
            insns.getOrNull(idx - 2)?.isInvoke("INVOKE_STATIC", ref, reg) == true && insns.getOrNull(idx - 1)?.isRegisterOperation("MOVE_RESULT", reg) == true
        }) { "Malformed manual incognito boolean delegate in $definingClass->$name" }
        return
    }
    returns.asReversed().forEach { idx ->
        val reg = (insns[idx] as OneRegisterInstruction).registerA
        addInstructions(idx, "${RuntimeCallEmitter.invoke(call, "v$reg")}\nmove-result v$reg")
    }
}
