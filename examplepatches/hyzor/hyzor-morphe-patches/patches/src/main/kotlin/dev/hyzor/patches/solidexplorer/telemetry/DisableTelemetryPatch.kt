/*
 * Copyright 2026 BholeyKaBhakt
 * https://github.com/BholeyKaBhakt/android-patches-xtra
 *
 * Ported from the Solid Explorer "Disable Telemetry" patch in BholeyKaBhakt/android-patches-xtra
 * (GPLv3).
 */

package dev.hyzor.patches.solidexplorer.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.solidexplorer.shared.Constants.SOLID_EXPLORER_BETA
import dev.hyzor.patches.solidexplorer.shared.Constants.SOLID_EXPLORER_STABLE

/**
 * Turns Firebase Analytics and Crashlytics collection off, at the two places the app decides.
 *
 * 1. `SEApp.setAnalyticsEnabled(boolean)` gets `false` forced into its argument register. Overwriting `p0` rather than returning early matters: the original body then
 *    stores `analyticsEnabled = false`, skips creating the tracker and the crash service, and
 *    tells any instance that already exists to stop collecting. An early `return-void` would
 *    leave the field as the caller set it and the already-created instances collecting.
 * 2. The manifest's Firebase/Google Analytics flags are pinned off
 *    ([analyticsMetaDataPatch]), so a later build that starts honouring them still starts
 *    silent.
 *
 * That pair is the upstream patch's design. Neither hook changes anything the file manager
 * does: it is a reporter switch and a set of SDK flags. Firebase Auth is untouched, so sign-in
 * and the licence backend keep working.
 */
@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Stops Solid Explorer's Firebase Analytics and Crashlytics collection, both " +
        "at the app's own analytics switch and through the SDK manifest flags.",
    default = true,
) {
    compatibleWith(SOLID_EXPLORER_BETA, SOLID_EXPLORER_STABLE)

    dependsOn(analyticsMetaDataPatch)

    execute {
        SetAnalyticsEnabledFingerprint.method.addInstructions(0, "const/4 p0, 0x0")
    }
}
