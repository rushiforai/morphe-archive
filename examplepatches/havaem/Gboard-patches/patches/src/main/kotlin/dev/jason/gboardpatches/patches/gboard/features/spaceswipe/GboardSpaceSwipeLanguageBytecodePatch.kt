package dev.jason.gboardpatches.patches.gboard.features.spaceswipe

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
 * The space bar swipe reaches the IME input event entry as SCRUB_MOVE_* key events. The runtime
 * consumes them only while it turns the swipe into a language switch; every other event falls
 * through to the stock entry unchanged.
 */
internal val gboardSpaceSwipeLanguageBytecodePatch = bytecodePatch(
    description = "在 IME 輸入事件入口攔截空白鍵滑動（SCRUB_MOVE），改為切換鍵盤語言。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val method = findMutableMethodOrThrow(
            classType = INPUT_SERVICE_CLASS,
            name = INPUT_EVENT_NAME,
            returnType = "V",
            parameterTypes = listOf(INPUT_EVENT_TYPE),
        )
        val call = RuntimeCallId.SPACE_SWIPE_LANGUAGE_RUNTIME_ON_INPUT
        val body = method.implementation ?: error("No instructions in $INPUT_SERVICE_CLASS->$INPUT_EVENT_NAME")
        if (body.instructions.any { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }) {
            return@execute
        }
        // v0 is a local: the stock body overwrites it before reading it.
        check(body.registerCount > method.parameterTypes.size + 1) {
            "No scratch register in $INPUT_SERVICE_CLASS->$INPUT_EVENT_NAME"
        }
        method.addInstructions(
            0,
            """
                ${RuntimeCallEmitter.invoke(call, "p0 .. p1")}

                move-result v0

                if-eqz v0, :jasondev_space_swipe_stock

                return-void

                :jasondev_space_swipe_stock
            """.trimIndent(),
        )
    }
}

private const val INPUT_SERVICE_CLASS = "Lpki;"
private const val INPUT_EVENT_NAME = "dQ"
private const val INPUT_EVENT_TYPE = "Lojj;"
