package dev.jason.gboardpatches.patches.gboard.features.vietnamesetone

import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.ocr.applyOcrObjectReturnDelegate
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/**
 * Gboard's two InputConnection wrappers fetch the editor connection through these getters
 * for every edit. The service's own getCurrentInputConnection is left alone: Gboard compares
 * it with the input binding to decide whether to show the keyboard.
 */
internal val gboardVietnameseToneBytecodePatch = bytecodePatch(
    description = "包裝 Gboard 取得的 InputConnection，依設定調整越南語 oa/oe/uy 聲調位置。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        CONNECTION_GETTERS.forEach { (classType, name) ->
            findMutableMethodOrThrow(
                classType = classType,
                name = name,
                returnType = INPUT_CONNECTION,
                parameterTypes = emptyList(),
            ).applyOcrObjectReturnDelegate(RuntimeCallId.VIETNAMESE_TONE_RUNTIME_WRAP)
        }
    }
}

private const val INPUT_CONNECTION = "Landroid/view/inputmethod/InputConnection;"
private val CONNECTION_GETTERS = listOf("Laerp;" to "d", "Laerg;" to "n")