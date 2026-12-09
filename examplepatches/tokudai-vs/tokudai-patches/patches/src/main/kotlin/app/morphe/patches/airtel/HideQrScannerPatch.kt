/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.morphe.patches.airtel

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

private val airtelCompatibility = Compatibility(
    packageName = "com.myairtelapp",
    name = "Airtel",
)

@Suppress("unused")
val hideQrScannerPatch = patch(
    name = "Hide QR scanner",
    description = "Hides the top-right QR scanner button and floating Scan any QR pill across Airtel screens.",
) {
    compatibleWith(airtelCompatibility)
    dependsOn(layoutSanitizerPatch)

    execute {
        AirtelLayoutSanitizer.hideQrScanner = true
    }
}
