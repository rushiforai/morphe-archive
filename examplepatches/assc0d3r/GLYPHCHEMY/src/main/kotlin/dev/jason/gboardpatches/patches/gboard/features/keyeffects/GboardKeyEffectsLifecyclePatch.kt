package dev.jason.gboardpatches.patches.gboard.features.keyeffects

import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.applyEntryLifecycleDelegate
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8Release
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId

internal val gboardKeyEffectsLifecyclePatch = bytecodePatch(
    description = "Install the key effects and custom sounds observer for the Gboard input session.",
) {
    compatibleWith(gboardCompatibility18_8Release())
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        findMutableMethodOrThrow(GboardKeyEffectsTargets.onStartInput)
            .applyEntryLifecycleDelegate(RuntimeCallId.KEY_EFFECTS_RUNTIME_ON_INPUT_SESSION_STARTED, "p1")
        findMutableMethodOrThrow(GboardKeyEffectsTargets.onStartInputView)
            .applyEntryLifecycleDelegate(RuntimeCallId.KEY_EFFECTS_RUNTIME_ON_INPUT_SESSION_STARTED, "p1")
    }
}

