package dev.jason.gboardpatches.patches.gboard.features.suggestionslots

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.indexOfFirstMethodCall
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/**
 * LatinFixedCountCandidatesHolderView(Context, AttributeSet) reads its slot count with
 * TypedArray.getInteger(MaxCandidatesDisplayedCount, 9) and sizes the whole strip from it, so
 * the runtime rewrites that value right after it is read.
 */
internal val gboardSuggestionSlotsBytecodePatch = bytecodePatch(
    description = "在建議列建構時改寫候選字欄位數量，讓手機建議列顯示 5 個字詞。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val method = findMutableMethodOrThrow(
            classType = HOLDER_CLASS,
            name = "<init>",
            returnType = "V",
            parameterTypes = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
        )
        val call = RuntimeCallId.SUGGESTION_SLOTS_RUNTIME_COUNT
        val instructions = method.implementation?.instructions
            ?: error("No instructions in $HOLDER_CLASS-><init>")
        if (instructions.any { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }) {
            return@execute
        }
        val read = method.indexOfFirstMethodCall(
            definingClass = "Landroid/content/res/TypedArray;",
            name = "getInteger",
            returnType = "I",
            parameterTypes = listOf("I", "I"),
        )
        check(read >= 0) { "No slot count read in $HOLDER_CLASS-><init>" }
        val count = (instructions[read + 1] as? OneRegisterInstruction)?.registerA
            ?: error("No move-result after the slot count read in $HOLDER_CLASS-><init>")
        method.addInstructions(
            read + 2,
            """
                ${RuntimeCallEmitter.invoke(call, "p1, v$count")}
                move-result v$count
            """.trimIndent(),
        )
    }
}

private const val HOLDER_CLASS =
    "Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;"
