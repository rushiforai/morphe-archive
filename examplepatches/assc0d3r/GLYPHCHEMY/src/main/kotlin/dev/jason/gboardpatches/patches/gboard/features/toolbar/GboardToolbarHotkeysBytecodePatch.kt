package dev.jason.gboardpatches.patches.gboard.features.toolbar

import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_1

@Suppress("unused")
internal val gboardToolbarHotkeysBytecodePatch = bytecodePatch(
    name = "Toolbar Hotkeys",
    description = "Add eight configurable hotkey slots to Gboard's toolbar.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_1())
    dependsOn(gboardPatchesExtensionCarrierPatch)
    dependsOn(gboardToolbarIdAdmissionPatch)
    // A tap commits through the captured service; without it every hotkey press is a no-op.
    dependsOn(gboardImeServiceCapturePatch)
    // The icon pack and the feature marker both come from this one resource patch: without it the
    // slots would be handed icon id 0, and the settings section that fills them would stay hidden,
    // because its availability *is* the marker this patch writes.
    dependsOn(gboardToolbarHotkeysFeatureMarkerPatch)

    execute {
        val builder = resolveAccessPointBuilder()
        emitNativeHotkeys(builder)
        emitHotkeyRefresh(builder)
    }
}