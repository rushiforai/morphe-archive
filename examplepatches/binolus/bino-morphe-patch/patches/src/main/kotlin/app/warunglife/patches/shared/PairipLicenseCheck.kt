/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.warunglife.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * `com.pairip.licensecheck.LicenseClient.checkLicense(Context)`, called from
 * `com.pairip.application.Application.attachBaseContext` and `LicenseContentProvider.onCreate`. It asks the Play
 * licensing service about the install and closes the app, or opens a "Get this app from Play" screen, when the
 * response fails to verify. A repackaged APK always fails it.
 *
 * Builds without Pairip (e.g. third-party repacks) simply have nothing to patch, so a missing fingerprint is a
 * no-op instead of an error.
 */
private val checkLicenseFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/pairip/licensecheck/") && method.name == "checkLicense"
    },
)

/** Makes Pairip's license check return at once. Apps that carry it can depend on this patch. */
val pairipLicenseCheckPatch = patch {
    execute {
        checkLicenseFingerprint.methodOrNull?.addInstructions(0, "return-void")
    }
}
