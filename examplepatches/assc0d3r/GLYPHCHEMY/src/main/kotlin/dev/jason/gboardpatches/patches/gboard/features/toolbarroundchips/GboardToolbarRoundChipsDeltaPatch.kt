package dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import dev.jason.gboardpatches.patches.gboard.features.secondtoolbar.gboardSecondToolbarLifecyclePatch
import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget
import dev.jason.gboardpatches.patches.gboard.shared.addInstructionsBeforeReturnOnAllPaths
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.returnInstructionIndices
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private val controllerConstructor = GboardMethodTarget(
    "Laajh;",
    "<init>",
    listOf("Landroid/content/Context;", "Laalq;"),
    "V",
)

/**
 * GboardSamsung v4.24.0 DELTA: Second Toolbar Row Round Chips + Live Color Sampling
 *
 * This patch hooks into the access point controller constructor to inject calls to
 * createSecondToolbarChipDrawable and sampleRenderedColor runtime methods.
 */
internal val gboardToolbarRoundChipsDeltaPatch = bytecodePatch(
    description = "GboardSamsung v4.24.0 DELTA: Round chips and live color sampling for second toolbar row",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)
    dependsOn(gboardSecondToolbarLifecyclePatch)

    execute {
        findMutableMethodOrThrow(controllerConstructor).applyToolbarRoundChipsDelta()
    }
}

private fun MutableMethod.applyToolbarRoundChipsDelta() {
    val createChipDrawableCall = RuntimeCallId.TOOLBAR_ROUND_CHIPS_RUNTIME_CREATE_CHIP_DRAWABLE
    val sampleColorCall = RuntimeCallId.TOOLBAR_ROUND_CHIPS_RUNTIME_SAMPLE_RENDERED_COLOR

    val createChipDrawableAbi = RuntimeAbiCatalog.abi(createChipDrawableCall)
    val sampleColorAbi = RuntimeAbiCatalog.abi(sampleColorCall)

    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")

    // Check if already patched
    val existingCreateChip = instructions.count { it.isMethodReference(createChipDrawableAbi.reference) }
    val existingSampleColor = instructions.count { it.isMethodReference(sampleColorAbi.reference) }
    if (existingCreateChip > 0 || existingSampleColor > 0) {
        check(existingCreateChip == 1 && existingSampleColor == 1) {
            "Malformed toolbar round chips delta patch: createChip=$existingCreateChip, sampleColor=$existingSampleColor"
        }
        return
    }

    // Find the return instruction to inject before it
    val returns = returnInstructionIndices().filter { instructions[it].isOpcode("RETURN_VOID") }
    check(returns.size == 1) {
        "Expected one return in controller constructor, found ${returns.size}"
    }

    // Insert the toolbar round chips delta calls before return
    addInstructionsBeforeReturnOnAllPaths(
        returns.single(),
        """
            # Create second toolbar chip drawable (compact=false, isSecondToolbar=true)
            move-object/from16 v0, p0
            const/4 v1, 0x0
            const/4 v2, 0x1
            ${RuntimeCallEmitter.invoke(createChipDrawableCall, "v0, v1, v2")}
            move-result-object v0

            # Sample rendered color from the keyboard view (p1)
            move-object/from16 v1, p1
            ${RuntimeCallEmitter.invoke(sampleColorCall, "v1")}
            move-result v1
        """.trimIndent(),
    )
}