package dev.jason.gboardpatches.patches.gboard.features.selectioncaps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val SELECTION_CAPS_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.selection_caps"

/**
 * 18.8.3 SelectionManager.nextSelectionCaseForKeyEvent
 * Hooks the selection case cycling for key events.
 */
private const val SELECTION_MANAGER = "Lcom/google/android/libraries/inputmethod/selection/SelectionManager;"
private const val NEXT_SELECTION_CASE_SIG = "(Landroid/view/KeyEvent;)Z"

/**
 * 18.8.3 TextProcessor.onSelectionCaseChanged
 * Hooks when selection case changes to update UI.
 */
private const val TEXT_PROCESSOR = "Lcom/google/android/libraries/inputmethod/compat/TextProcessor;"
private const val ON_SELECTION_CASE_CHANGED_SIG = "(I)V"

private const val HELPER_CLASS =
    "Ldev/jason/gboardpatches/extension/selectioncaps/SelectionCapsRuntime;"

/**
 * Declares the feature marker for the Selection Caps Cycling patch.
 */
internal val gboardSelectionCapsManifestPatch = resourcePatch(
    description = "Mark the Selection Caps Cycling feature.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize {
        applyFeatureMarker(SELECTION_CAPS_FEATURE_MARKER)
    }
}

/**
 * Bytecode hooks for Selection Caps Cycling - allows cycling through case options
 * (lowercase, UPPERCASE, Title Case, Sentence case) for selected text via key events.
 */
internal val gboardSelectionCapsBytecodePatch = bytecodePatch(
    description = "Selection Caps Cycling: cycle through case options for selected text.",
) {
    compatibleWith(gboardCompatibility18_8Release())

    execute {
        if (listOf(SELECTION_MANAGER, TEXT_PROCESSOR)
                .any { mutableClassDefByOrNull(it) == null }) return@execute
        // Hook 1: SelectionManager.nextSelectionCaseForKeyEvent
        val selectionManager = mutableClass(SELECTION_MANAGER)
        val nextSelectionCase = selectionManager.methods.firstOrNull { method ->
            method.name == "nextSelectionCaseForKeyEvent" &&
                method.returnType == "Z" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Landroid/view/KeyEvent;" &&
                method.implementation != null
        } ?: error("Expected SelectionManager.nextSelectionCaseForKeyEvent in $SELECTION_MANAGER.")

        if (!nextSelectionCase.callsRuntime("onNextSelectionCase")) {
            nextSelectionCase.addInstructions(
                0,
                "invoke-static {p0, p1}, $HELPER_CLASS->onNextSelectionCase(Lcom/google/android/libraries/inputmethod/selection/SelectionManager;Landroid/view/KeyEvent;)Z",
            )
        }
        check(nextSelectionCase.callsRuntime("onNextSelectionCase")) {
            "SelectionManager nextSelectionCaseForKeyEvent hook was not installed."
        }

        // Hook 2: TextProcessor.onSelectionCaseChanged
        val textProcessor = mutableClass(TEXT_PROCESSOR)
        val onSelectionCaseChanged = textProcessor.methods.firstOrNull { method ->
            method.name == "onSelectionCaseChanged" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "I" &&
                method.implementation != null
        } ?: error("Expected TextProcessor.onSelectionCaseChanged in $TEXT_PROCESSOR.")

        if (!onSelectionCaseChanged.callsRuntime("onSelectionCaseChanged")) {
            onSelectionCaseChanged.addInstructions(
                0,
                "invoke-static {p0, p1}, $HELPER_CLASS->onSelectionCaseChanged(Lcom/google/android/libraries/inputmethod/compat/TextProcessor;I)V",
            )
        }
        check(onSelectionCaseChanged.callsRuntime("onSelectionCaseChanged")) {
            "TextProcessor onSelectionCaseChanged hook was not installed."
        }
    }
}

@Suppress("unused")
val gboardSelectionCapsPatch = bytecodePatch(
    name = "Selection Caps Cycling",
    description = "Cycle through case options (lowercase, UPPERCASE, Title Case, Sentence case) for selected text via keyboard shortcuts.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSelectionCapsManifestPatch,
        gboardSelectionCapsBytecodePatch,
    )
}

private fun MutableMethod.callsRuntime(name: String): Boolean =
    instructions.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == HELPER_CLASS && reference.name == name
    }