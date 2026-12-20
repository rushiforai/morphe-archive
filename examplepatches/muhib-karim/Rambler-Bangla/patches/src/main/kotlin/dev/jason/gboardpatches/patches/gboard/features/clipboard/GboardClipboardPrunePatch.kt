package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private val PRUNE_RUNTIME_CALL = RuntimeCallId.CLIPBOARD_RUNTIME_HANDLE_CUSTOM_PRUNE
private val PRUNE_METHOD_DESCRIPTOR = RuntimeAbiCatalog.abi(PRUNE_RUNTIME_CALL).reference

internal val gboardClipboardPrunePatch = bytecodePatch(description = "調整 clipboard DB prune 策略") {
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute { findMutableMethodOrThrow(classType = CLIPBOARD_PRUNE_CALLABLE_CLASS, name = "g", returnType = "V", parameterTypes = emptyList()).applyClipboardPruneDelegate() }
}

internal fun MutableMethod.applyClipboardPruneDelegate() {
    requireExactClipboardTarget(CLIPBOARD_PRUNE_CALLABLE_CLASS, "g", "V", emptyList())
    applyVerified(VerifiedTransformationPlan("$CLIPBOARD_PRUNE_CALLABLE_CLASS->g()V", MutableMethod::classifyClipboardPrune) { it.addInstructions(0, PRUNE_DELEGATE); it })
}

private fun MutableMethod.classifyClipboardPrune(): VerifiedTransformationState {
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val completed = insns.size >= 4 && insns[0].isExactRangeInvoke(PRUNE_METHOD_DESCRIPTOR, p0Register(), 1) &&
        insns[1].isRegisterOperation("MOVE_RESULT", 0) && insns[2].isRegisterOperation("IF_EQZ", 0) &&
        insns.hasExactBranchTarget(2, 4) && insns[3].isOpcode("RETURN_VOID")
    return when (insns.clipboardRuntimeReferenceCount()) {
        0 -> VerifiedTransformationState.STOCK
        1 -> if (insns.count { it.isMethodReference(PRUNE_METHOD_DESCRIPTOR) } == 1 && completed) VerifiedTransformationState.PATCHED else VerifiedTransformationState.MALFORMED
        else -> VerifiedTransformationState.MALFORMED
    }
}

private val PRUNE_DELEGATE = "${RuntimeCallEmitter.invoke(PRUNE_RUNTIME_CALL, "p0 .. p0")}\nmove-result v0\nif-eqz v0, :jasondev_continue\nreturn-void\n:jasondev_continue\nnop"
