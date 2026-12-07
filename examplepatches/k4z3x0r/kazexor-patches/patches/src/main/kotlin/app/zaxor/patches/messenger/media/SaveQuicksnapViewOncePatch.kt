// patches/src/main/kotlin/app/zaxor/patches/messenger/media/SaveQuicksnapViewOncePatch.kt
// Kotlin / Morphe Patcher 2.7 / Non-root gallery saver for Quicksnap & View Once photos and videos

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EPHEMERAL_VIEWER_FRAGMENT_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.QUICKSNAP_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.QUICKSNAP_VIEWER_FRAGMENT_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMediaViewFragmentHooked
import app.zaxor.patches.messenger.shared.indexAfterSuperCall
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val saveQuicksnapViewOncePatch = bytecodePatch(
    name = "Save Quicksnap & View Once media",
    description = "Adds a draggable 💾 Save button to Quicksnap and View Once viewers (with optional Auto-Save for Quicksnap) and unlocks native Save/Forward actions on E2EE View Once photos and videos using 100% non-root Android MediaStore. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SAVE_QUICKSNAP_VIEWONCE)

        var hooked = 0

        // 1) Modern E2EE View Once viewer (MediaViewFragment): unlock native Save/Forward/Read-Only toolbar
        if (ensureMediaViewFragmentHooked()) {
            hooked++
        }

        // 2) Quicksnap viewer (MsgrQuicksnapViewerFragment.onViewCreated): attach draggable Save pill
        mutableClassDefByOrNull(QUICKSNAP_VIEWER_FRAGMENT_CLASS)?.let { cls ->
            val onViewCreated = cls.methods.firstOrNull { m ->
                m.name == "onViewCreated" &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                    m.returnType == "V" &&
                    m.implementation != null
            }
            if (onViewCreated != null) {
                val insertIdx = onViewCreated.indexAfterSuperCall("onViewCreated")
                onViewCreated.addInstruction(
                    insertIdx,
                    "invoke-static/range {p0 .. p1}, $QUICKSNAP_CLASS->attachQuicksnapSaveOverlay(Ljava/lang/Object;Landroid/view/View;)V",
                )
                hooked++
            }
        }

        // 3) Legacy View Once viewer (EphemeralMediaViewerFragment.onViewCreated): attach draggable Save pill
        mutableClassDefByOrNull(EPHEMERAL_VIEWER_FRAGMENT_CLASS)?.let { cls ->
            val onViewCreated = cls.methods.firstOrNull { m ->
                m.name == "onViewCreated" &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                    m.returnType == "V" &&
                    m.implementation != null
            }
            if (onViewCreated != null) {
                val insertIdx = onViewCreated.indexAfterSuperCall("onViewCreated")
                onViewCreated.addInstruction(
                    insertIdx,
                    "invoke-static/range {p0 .. p1}, $QUICKSNAP_CLASS->attachEphemeralSaveOverlay(Ljava/lang/Object;Landroid/view/View;)V",
                )
                hooked++
            }
        }

        if (hooked < 2) {
            throw PatchException("Messenger saveQuicksnapViewOnce: Expected >= 2 viewer hooks, found $hooked")
        }
    }
}
