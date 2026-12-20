package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private val LOADER_RUNTIME_CALL = RuntimeCallId.CLIPBOARD_RUNTIME_MAYBE_BUILD_LOADER_RESULT
private val LOADER_METHOD_DESCRIPTOR = RuntimeAbiCatalog.abi(LOADER_RUNTIME_CALL).reference

internal val gboardClipboardLoaderPatch = bytecodePatch(description = "調整 clipboard visible list 重組與 TTL cutoff") {
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute { findMutableMethodOrThrow(classType = CLIPBOARD_LOADER_CALLABLE_CLASS, name = "call", returnType = "Ljava/lang/Object;", parameterTypes = emptyList()).applyClipboardLoaderDelegate() }
}

internal fun MutableMethod.applyClipboardLoaderDelegate() {
    requireExactClipboardTarget(CLIPBOARD_LOADER_CALLABLE_CLASS, "call", "Ljava/lang/Object;", emptyList())
    applyVerified(VerifiedTransformationPlan("$CLIPBOARD_LOADER_CALLABLE_CLASS->call()Ljava/lang/Object;", MutableMethod::classifyClipboardLoader) { it.addInstructions(0, LOADER_DELEGATE); it })
}

private fun MutableMethod.classifyClipboardLoader(): VerifiedTransformationState {
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val completed = insns.size >= 4 && insns[0].isExactRangeInvoke(LOADER_METHOD_DESCRIPTOR, p0Register(), 1) &&
        insns[1].isRegisterOperation("MOVE_RESULT_OBJECT", 0) && insns[2].isRegisterOperation("IF_EQZ", 0) &&
        insns.hasExactBranchTarget(2, 4) && insns[3].isRegisterOperation("RETURN_OBJECT", 0)
    return when (insns.clipboardRuntimeReferenceCount()) {
        0 -> VerifiedTransformationState.STOCK
        1 -> if (insns.count { it.isMethodReference(LOADER_METHOD_DESCRIPTOR) } == 1 && completed) VerifiedTransformationState.PATCHED else VerifiedTransformationState.MALFORMED
        else -> VerifiedTransformationState.MALFORMED
    }
}

private val LOADER_DELEGATE = "${RuntimeCallEmitter.invoke(LOADER_RUNTIME_CALL, "p0 .. p0")}\nmove-result-object v0\nif-eqz v0, :jasondev_continue\nreturn-object v0\n:jasondev_continue\nnop"
