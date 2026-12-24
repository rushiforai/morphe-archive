package dev.jason.gboardpatches.patches.gboard.features.appcorrection

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/**
 * LatinIme.y(EditorInfo, zaz) decides autocorrect for each text field. Suggestions go through
 * EditorInfoUtil.shouldShowSuggestions instead, so answering no here keeps the strip.
 */
internal val gboardAppCorrectionBytecodePatch = bytecodePatch(
    description = "在選定的應用程式中讓 LatinIme 的自動更正判斷回傳 false，保留建議列。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val method = findMutableMethodOrThrow(
            classType = LATIN_IME_CLASS,
            name = SHOULD_AUTOCORRECT,
            returnType = "Z",
            parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Lzaz;"),
        )
        val call = RuntimeCallId.APP_CORRECTION_RUNTIME_IS_OFF
        val instructions = method.implementation?.instructions
            ?: error("No instructions in $LATIN_IME_CLASS->$SHOULD_AUTOCORRECT")
        val reference = RuntimeAbiCatalog.abi(call).reference
        if (instructions.none { it.isMethodReference(reference) }) {
            // v0 is free on entry: the method has locals and none is set yet.
            method.addInstructionsWithLabels(
                0,
                """
                    ${RuntimeCallEmitter.invoke(call, "p1")}
                    move-result v0
                    if-eqz v0, :stock
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("stock", instructions.first()),
            )
        }
    }
}

private const val LATIN_IME_CLASS =
    "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
private const val SHOULD_AUTOCORRECT = "y"
