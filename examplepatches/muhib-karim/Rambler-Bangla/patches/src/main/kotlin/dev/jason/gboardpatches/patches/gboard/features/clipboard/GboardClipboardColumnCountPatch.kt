package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private val COLUMN_RUNTIME_CALL = RuntimeCallId.CLIPBOARD_RUNTIME_RESOLVE_COLUMN_COUNT_OVERRIDE
private val COLUMN_METHOD_DESCRIPTOR = RuntimeAbiCatalog.abi(COLUMN_RUNTIME_CALL).reference

internal val gboardClipboardColumnCountPatch = bytecodePatch(description = "調整 clipboard 欄數 override。") {
    dependsOn(gboardPatchesExtensionCarrierPatch); execute { installClipboard1853GridAdapter(this) }
}

internal fun MutableMethod.applyClipboardColumnCountDelegate() {
    requireExactClipboardTarget(CLIPBOARD_KEYBOARD_CLASS, "l", "I", emptyList())
    applyVerified(VerifiedTransformationPlan("$CLIPBOARD_KEYBOARD_CLASS->l()I", MutableMethod::classifyClipboardColumnCount) { it.addInstructions(0, COLUMN_COUNT_DELEGATE); it })
}

private fun MutableMethod.classifyClipboardColumnCount(): VerifiedTransformationState {
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val p0 = p0Register(); val invoke = insns.getOrNull(1) as? FiveRegisterInstruction
    val completed = insns.size >= 8 && insns[0].isExactMove("MOVE_OBJECT", 0, p0) &&
        insns[1].isOpcode("INVOKE_STATIC") && insns[1].isMethodReference(COLUMN_METHOD_DESCRIPTOR) && invoke?.registerCount == 1 && invoke.registerC == 0 &&
        insns[2].isRegisterOperation("MOVE_RESULT_OBJECT", p0) && insns[3].isRegisterOperation("IF_EQZ", p0) && insns.hasExactBranchTarget(3, 7) &&
        insns[4].isMethodReference("Ljava/lang/Integer;->intValue()I") && insns[5].isRegisterOperation("MOVE_RESULT", p0) &&
        insns[6].isRegisterOperation("RETURN", p0) && insns[7].isExactMove("MOVE_OBJECT", p0, 0)
    return when (insns.clipboardRuntimeReferenceCount()) {
        0 -> VerifiedTransformationState.STOCK
        1 -> if (insns.count { it.isMethodReference(COLUMN_METHOD_DESCRIPTOR) } == 1 && completed) VerifiedTransformationState.PATCHED else VerifiedTransformationState.MALFORMED
        else -> VerifiedTransformationState.MALFORMED
    }
}

private val COLUMN_COUNT_DELEGATE = """
    move-object v0, p0
    ${RuntimeCallEmitter.invoke(COLUMN_RUNTIME_CALL, "v0")}
    move-result-object p0
    if-eqz p0, :jasondev_continue
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I
    move-result p0
    return p0
    :jasondev_continue
    move-object p0, v0
""".trimIndent()
