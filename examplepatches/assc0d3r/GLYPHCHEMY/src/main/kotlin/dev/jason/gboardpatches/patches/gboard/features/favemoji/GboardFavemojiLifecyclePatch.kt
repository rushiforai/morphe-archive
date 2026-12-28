package dev.jason.gboardpatches.patches.gboard.features.favemoji

import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.applyEntryLifecycleDelegate
import dev.jason.gboardpatches.patches.gboard.shared.applyVoidExitLifecycleDelegate
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardFavemojiLifecyclePatch = bytecodePatch(
    description = "Install Favemoji SQLite write-freeze triggers at input view start and hook the emoji panel AppBarLayout attach point.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        findMutableMethodOrThrow(GboardFavemojiTargets.onStartInputView)
            .applyEntryLifecycleDelegate(
                RuntimeCallId.FAVEMOJI_RUNTIME_ENSURE_SYNCED_ON_STARTUP,
                "p0",
            )
        findMutableMethodOrThrow(GboardFavemojiTargets.appBarOnAttachedToWindow)
            .applyVoidExitLifecycleDelegate(
                RuntimeCallId.FAVEMOJI_RUNTIME_ON_APP_BAR_ATTACHED,
                "p0",
            )
    }
}
