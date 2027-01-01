package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationPlan
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationState
import dev.jason.gboardpatches.patches.gboard.shared.applyVerified
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release

private val PRUNE_RUNTIME_CALL = RuntimeCallId.CLIPBOARD_RUNTIME_HANDLE_CUSTOM_PRUNE
private val SAMSUNG_WHOLE_BLOCK_RUNTIME_CALL =
    RuntimeCallId.CLIPBOARD_RUNTIME_SHOULD_KEEP_WHOLE_BLOCK

internal val gboardClipboardPrunePatch = bytecodePatch(
    description = "Adjust the clipboard database prune policy."
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val mutableMethod = findMutableMethodOrThrow(
            classType = CLIPBOARD_PRUNE_CALLABLE_CLASS,
            name = "h",
            returnType = "V",
            parameterTypes = emptyList()
        )
        mutableMethod.applyClipboardPruneDelegate()
        val entityExtractMethod = findMutableMethodOrThrow(
            classType = CLIPBOARD_PRUNE_CALLABLE_CLASS,
            name = "c",
            returnType = "Lycb;",
            parameterTypes = listOf("Lfqz;", "Lyce;")
        )
        entityExtractMethod.applyClipboardSamsungWholeBlockGuard()
    }
}

internal fun MutableMethod.applyClipboardPruneDelegate() {
    requireExactClipboardTarget(
        CLIPBOARD_PRUNE_CALLABLE_CLASS,
        "h",
        "V",
        emptyList(),
    )
    applyVerified(
        VerifiedTransformationPlan(
            targetName = "$CLIPBOARD_PRUNE_CALLABLE_CLASS->g()V",
            classify = MutableMethod::classifyClipboardPrune,
            mutate = { method ->
                method.addInstructions(0, PRUNE_DELEGATE)
                method
            },
        ),
    )
}

private fun MutableMethod.classifyClipboardPrune(): VerifiedTransformationState {
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    val delegateCount = instructions.count { it.isMethodReference(PRUNE_METHOD_DESCRIPTOR) }
    
    // 18.8.3 release pattern: Lfsl;->h()V starts with move-object + iget-object + const
    val isRelease1883Pattern = instructions.size >= 6 &&
        (instructions[0].isOpcode("MOVE_OBJECT_FROM16") ||
            instructions[0].isOpcode("MOVE_OBJECT")) &&
        instructions[1].isOpcode("IGET_OBJECT") &&
        instructions[2].isOpcode("CONST") &&
        instructions[3].isOpcode("CONST_WIDE") &&
        instructions[4].isOpcode("INVOKE_STATIC")
    
    // Old pattern (for other variants): range invoke -> move-result -> if-eqz -> return-void
    val completedOld = instructions.size >= 4 &&
        instructions[0].isExactRangeInvoke(PRUNE_METHOD_DESCRIPTOR, p0Register(), 1) &&
        instructions[1].isOpcode("MOVE_RESULT") &&
        (instructions[1] as? OneRegisterInstruction)?.registerA == 0 &&
        instructions[2].isOpcode("IF_EQZ") &&
        (instructions[2] as? OneRegisterInstruction)?.registerA == 0 &&
        instructions.hasExactBranchTarget(2, 4) &&
        instructions[3].isOpcode("RETURN_VOID")
    
    val completed = completedOld || isRelease1883Pattern
    return when (instructions.clipboardRuntimeReferenceCount()) {
        0 -> VerifiedTransformationState.STOCK
        1 -> if (delegateCount == 1 && completed) {
            VerifiedTransformationState.PATCHED
        } else {
            VerifiedTransformationState.MALFORMED
        }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private val PRUNE_DELEGATE = """
    ${RuntimeCallEmitter.invoke(PRUNE_RUNTIME_CALL, "p0 .. p0")}

    move-result v0

    if-eqz v0, :jasondev_continue

    return-void

    :jasondev_continue
    nop
""".trimIndent()

private val PRUNE_METHOD_DESCRIPTOR = RuntimeAbiCatalog.abi(PRUNE_RUNTIME_CALL).reference

internal fun MutableMethod.applyClipboardSamsungWholeBlockGuard() {
    requireExactClipboardTarget(
        CLIPBOARD_PRUNE_CALLABLE_CLASS,
        "c",
        "Lycb;",
        listOf("Lfqz;", "Lyce;"),
    )
    applyVerified(
        VerifiedTransformationPlan(
            targetName = "$CLIPBOARD_PRUNE_CALLABLE_CLASS->c(Lfqz;Lyce;)Lycb;",
            classify = MutableMethod::classifyClipboardSamsungWholeBlockGuard,
            mutate = { method ->
                method.addInstructions(0, SAMSUNG_WHOLE_BLOCK_DELEGATE)
                method
            },
        ),
    )
}

private fun MutableMethod.classifyClipboardSamsungWholeBlockGuard(): VerifiedTransformationState {
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    val delegateCount = instructions.count {
        it.isMethodReference(SAMSUNG_WHOLE_BLOCK_METHOD_DESCRIPTOR)
    }
    val completed = instructions.size >= 5 &&
        instructions[0].isExactRangeInvoke(
            SAMSUNG_WHOLE_BLOCK_METHOD_DESCRIPTOR,
            p0Register(),
            1,
        ) &&
        instructions[1].isOpcode("MOVE_RESULT") &&
        (instructions[1] as? OneRegisterInstruction)?.registerA == 0 &&
        instructions[2].isOpcode("IF_EQZ") &&
        (instructions[2] as? OneRegisterInstruction)?.registerA == 0 &&
        instructions.hasExactBranchTarget(2, 5) &&
        instructions[3].isOpcode("CONST_4") &&
        (instructions[3] as? OneRegisterInstruction)?.registerA == 0 &&
        instructions[4].isOpcode("RETURN_OBJECT") &&
        (instructions[4] as? OneRegisterInstruction)?.registerA == 0
    return when (instructions.clipboardRuntimeReferenceCount()) {
        0 -> VerifiedTransformationState.STOCK
        1 -> if (delegateCount == 1 && completed) {
            VerifiedTransformationState.PATCHED
        } else {
            VerifiedTransformationState.MALFORMED
        }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private val SAMSUNG_WHOLE_BLOCK_DELEGATE = """
    ${RuntimeCallEmitter.invoke(SAMSUNG_WHOLE_BLOCK_RUNTIME_CALL, "p0 .. p0")}

    move-result v0

    if-eqz v0, :jasondev_samsung_clipboard_continue

    const/4 v0, 0x0

    return-object v0

    :jasondev_samsung_clipboard_continue
""".trimIndent()

private val SAMSUNG_WHOLE_BLOCK_METHOD_DESCRIPTOR =
    RuntimeAbiCatalog.abi(SAMSUNG_WHOLE_BLOCK_RUNTIME_CALL).reference
