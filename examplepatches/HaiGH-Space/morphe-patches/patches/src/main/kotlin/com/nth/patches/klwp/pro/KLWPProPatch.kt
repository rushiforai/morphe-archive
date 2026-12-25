/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.klwp.pro

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.klwp.shared.KLWPConstants.COMPATIBILITY_KLWP
import com.nth.patches.shared.misc.pairip.vmintegrity.bypassPairipIntegrityPatch

@Suppress("unused")
val klwpProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks KLWP Pro features and bypasses license checks. Automatically downloads the original APK from GitHub Releases during patching.",
    default = true
) {
    compatibleWith(COMPATIBILITY_KLWP)
    dependsOn(bypassPairipIntegrityPatch)

    execute {
        LicenseStateIsLicensedFingerprint.method.returnEarly(true)
        LicenseStateIsValidFingerprint.method.returnEarly(true)
    }
}
