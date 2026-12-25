/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.kwgt.pro

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.kwgt.shared.KWGTConstants.COMPATIBILITY_KWGT
import com.nth.patches.shared.misc.pairip.vmintegrity.bypassPairipIntegrityPatch

@Suppress("unused")
val kwgtProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks KWGT Pro features and bypasses license checks. Automatically downloads the original APK from GitHub Releases during patching.",
    default = true
) {
    compatibleWith(COMPATIBILITY_KWGT)
    dependsOn(bypassPairipIntegrityPatch)

    execute {
        LicenseStateIsLicensedFingerprint.method.returnEarly(true)
        LicenseStateIsValidFingerprint.method.returnEarly(true)
    }
}
