package dev.jason.gboardpatches.patches.gboard.features.customsettings

import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget
import dev.jason.gboardpatches.patches.gboard.shared.applyEntryLifecycleDelegate
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private val onStartInputView = GboardMethodTarget(
    classType = "Lpki;",
    name = "onStartInputView",
    parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
    returnType = "V",
)

// Loads the CustomSettingsHelper cache at input view start so the flag overrides and the
// GboardTweaks features read the saved values before the first key press.
internal val gboardCustomSettingsLifecyclePatch = bytecodePatch(
    description = "Initialize the Custom Settings cache at input view start.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        findMutableMethodOrThrow(onStartInputView)
            .applyEntryLifecycleDelegate(
                RuntimeCallId.CUSTOMSETTINGS_RUNTIME_ENSURE_INITIALIZED,
                "p0",
            )
    }
}
