package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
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

private val LOADER_RUNTIME_CALL = RuntimeCallId.CLIPBOARD_RUNTIME_MAYBE_BUILD_LOADER_RESULT

internal val gboardClipboardLoaderPatch = bytecodePatch(
    description = "Adjust clipboard visible list rebuilding and the TTL cutoff."
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val mutableMethod = findMutableMethodOrThrow(
            classType = CLIPBOARD_LOADER_CALLABLE_CLASS,
            name = "call",
            returnType = "Ljava/lang/Object;",
            parameterTypes = emptyList()
        )
        mutableMethod.applyClipboardLoaderDelegate()

        val optInGate = findMutableMethodOrThrow(
            classType = CLIPBOARD_PRUNE_CALLABLE_CLASS,
            name = "x",
            returnType = "Z",
            parameterTypes = emptyList()
        )
        optInGate.applyClipboardOptInGate()

        val keyboardOptInGate = findMutableMethodOrThrow(
            classType = CLIPBOARD_KEYBOARD_CLASS,
            name = "av",
            returnType = "Z",
            parameterTypes = emptyList()
        )
        keyboardOptInGate.applyKeyboardOptInGate()
    }
}

internal fun MutableMethod.applyKeyboardOptInGate() {
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    if (instructions.any { it.isMethodReference(OPT_IN_GATE_METHOD_DESCRIPTOR) }) {
        return
    }
    removeInstructions(0, instructions.count())
    addInstructions(0, OPT_IN_GATE_DELEGATE)
}

internal fun MutableMethod.applyClipboardOptInGate() {
    requireExactClipboardTarget(
        CLIPBOARD_PRUNE_CALLABLE_CLASS,
        "x",
        "Z",
        emptyList(),
    )
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    if (instructions.any { it.isMethodReference(OPT_IN_GATE_METHOD_DESCRIPTOR) }) {
        return
    }
    removeInstructions(0, instructions.count())
    addInstructions(0, OPT_IN_GATE_DELEGATE)
}

private val OPT_IN_GATE_METHOD_DESCRIPTOR =
    "Ldev/jason/gboardpatches/extension/clipboard/GboardClipboardRuntime;->forceEnableStockClipboardOptIn(Ljava/lang/Object;)Z"

private val OPT_IN_GATE_DELEGATE = """
    invoke-static {p0}, $OPT_IN_GATE_METHOD_DESCRIPTOR

    move-result v0

    return v0
""".trimIndent()

internal fun MutableMethod.applyClipboardLoaderDelegate() {
    requireExactClipboardTarget(
        CLIPBOARD_LOADER_CALLABLE_CLASS,
        "call",
        "Ljava/lang/Object;",
        emptyList(),
    )
    applyVerified(
        VerifiedTransformationPlan(
            targetName = "$CLIPBOARD_LOADER_CALLABLE_CLASS->call()Ljava/lang/Object;",
            classify = MutableMethod::classifyClipboardLoader,
            mutate = { method ->
                method.addInstructions(0, LOADER_DELEGATE)
                method
            },
        ),
    )
}

private fun MutableMethod.classifyClipboardLoader(): VerifiedTransformationState {
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    val delegateCount = instructions.count { it.isMethodReference(LOADER_METHOD_DESCRIPTOR) }
    
    // Pattern 1: Old simple pattern (pre-18.8.3 or other variants)
    val completedOld = instructions.size >= 4 &&
        instructions[0].isExactRangeInvoke(LOADER_METHOD_DESCRIPTOR, p0Register(), 1) &&
        instructions[1].isOpcode("MOVE_RESULT_OBJECT") &&
        (instructions[1] as? OneRegisterInstruction)?.registerA == 0 &&
        instructions[2].isOpcode("IF_EQZ") &&
        (instructions[2] as? OneRegisterInstruction)?.registerA == 0 &&
        instructions.hasExactBranchTarget(2, 4) &&
        instructions[3].isOpcode("RETURN_OBJECT") &&
        (instructions[3] as? OneRegisterInstruction)?.registerA == 0
    
    // Pattern 2: 18.8.3 release pattern - Lfrc;->call() starts with flag store check
    val completedNew = instructions.size >= 10 &&
        instructions[0].isOpcode("SGET_OBJECT") && // sget-object v0, Lftu;->d:Lomh;
        instructions[1].isMethodReference("Lomh;->g()Ljava/lang/Object;") && // invoke-interface {v0}, Lomh;->g()
        instructions[2].isOpcode("MOVE_RESULT_OBJECT") &&
        instructions[3].isOpcode("CHECK_CAST") &&
        instructions[4].isMethodReference("Ljava/lang/Boolean;->booleanValue()Z") &&
        instructions[5].isOpcode("MOVE_RESULT") &&
        (instructions[6].isOpcode("MOVE_OBJECT") || instructions[6].isOpcode("MOVE_OBJECT_FROM16")) &&
        instructions[7].isOpcode("IGET_OBJECT") && // iget-object v1, v1, Lfrc;->a:Lfrd;
        instructions[8].isOpcode("IF_EQZ")
    
    val completed = completedOld || completedNew
    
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

private val LOADER_DELEGATE = """
    ${RuntimeCallEmitter.invoke(LOADER_RUNTIME_CALL, "p0 .. p0")}

    move-result-object v0

    if-eqz v0, :jasondev_continue

    return-object v0

    :jasondev_continue
    nop
""".trimIndent()

private val LOADER_METHOD_DESCRIPTOR = RuntimeAbiCatalog.abi(LOADER_RUNTIME_CALL).reference
