package dev.jason.gboardpatches.patches.gboard.features.shiftrecase

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8And18_8_3
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch

private const val HELPER_CLASS =
    "Ldev/jason/gboardpatches/extension/typing/ShiftRecaseGuard;"

internal val gboardShiftRecaseBytecodePatch = bytecodePatch(
    name = "Shift Recase Guard Selection Hook",
    description = "Resets Shift re-case when the selection or cursor changes.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8And18_8_3())
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val inputServices = listOf("Lafae;", "Lpki;")
        val targetClass = inputServices.firstOrNull { classType ->
            try {
                findMutableMethodOrThrow(
                    classType = classType,
                    name = "onUpdateSelection",
                    returnType = "V",
                    parameterTypes = listOf("I", "I", "I", "I", "I", "I"),
                )
                true
            } catch (t: Throwable) {
                false
            }
        } ?: return@execute

        val onUpdateSelection = findMutableMethodOrThrow(
            classType = targetClass,
            name = "onUpdateSelection",
            returnType = "V",
            parameterTypes = listOf("I", "I", "I", "I", "I", "I"),
        )

        onUpdateSelection.addInstructions(
            0,
            "invoke-static {p3, p4}, $HELPER_CLASS->onUpdateSelection(II)Z\n" +
                "move-result v0"
        )
    }
}
