package dev.jason.gboardpatches.patches.gboard.features.appsuggestions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/**
 * EditorInfoUtil.shouldShowSuggestions(EditorInfo, boolean) returns its boolean argument
 * unless Gboard itself turns suggestions off, so the runtime rewrites that argument on entry.
 * Gboard honors TYPE_TEXT_FLAG_NO_SUGGESTIONS only for a short list of Google apps.
 */
internal val gboardAppSuggestionsBytecodePatch = bytecodePatch(
    description = "在選定的應用程式中讓 Gboard 的 shouldShowSuggestions 回傳 false，關閉建議與自動更正。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val method = findMutableMethodOrThrow(
            classType = EDITOR_INFO_UTIL_CLASS,
            name = SHOULD_SHOW_SUGGESTIONS,
            returnType = "Z",
            parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        )
        val call = RuntimeCallId.APP_SUGGESTIONS_RUNTIME_FILTER
        val instructions = method.implementation?.instructions
            ?: error("No instructions in $EDITOR_INFO_UTIL_CLASS->$SHOULD_SHOW_SUGGESTIONS")
        val reference = RuntimeAbiCatalog.abi(call).reference
        if (instructions.none { it.isMethodReference(reference) }) {
            method.addInstructions(
                0,
                """
                    ${RuntimeCallEmitter.invoke(call, "p0 .. p1")}
                    move-result p1
                """.trimIndent(),
            )
        }
    }
}

private const val EDITOR_INFO_UTIL_CLASS = "Lodi;"
private const val SHOULD_SHOW_SUGGESTIONS = "an"
