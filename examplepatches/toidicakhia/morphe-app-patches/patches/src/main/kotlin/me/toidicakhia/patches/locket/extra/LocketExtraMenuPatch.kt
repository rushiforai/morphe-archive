package me.toidicakhia.patches.locket.extra

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val EXTRA_MENU_ENTRY = "Lme/toidicakhia/extension/locket/extra/LocketExtraEntry;"

/**
 * Opens the Locket Extra dialog from the inserted "Locket Extra" row in
 * Locket's settings (profile menu). [locketExtraEntryPatch] adds the row and
 * makes its handler open Locket's existing `com.locket.locket` deep-link
 * scheme, so this patch only has to intercept the resulting intent in
 * MainActivity.
 *
 * The menu itself is a native dialog drawn over the React Native host. No new
 * Activity is declared and no permission or network access is added.
 */
@Suppress("unused")
internal val locketExtraMenuPatch = bytecodePatch(
    description = "Adds a Locket Extra row after Locket's beta-features row. The row opens a " +
        "native menu with the Gold runtime switches, camera capture mode, JPEG quality, a " +
        "pause control and a restart action."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketExtraEntryPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // MainActivity.onResume starts with super.onResume(), so install after it.
        LocketMainActivityOnResumeFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {p0}, $EXTRA_MENU_ENTRY->install(Landroid/app/Activity;)V"
        )

        // Insert before super so the handler can clear the deep-link data and
        // stop React Native's Linking module from also handling the synthetic
        // com.locket.locket:// URL.
        LocketMainActivityOnNewIntentFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static {p0, p1}, $EXTRA_MENU_ENTRY->handleIntent(Landroid/app/Activity;Landroid/content/Intent;)V"
        )
    }
}
