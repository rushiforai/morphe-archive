/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.ipay_srilanka

import app.mix.patches.all.pairip.license.disableLicenseCheckPatch
import app.mix.patches.ipay_srilanka.shared.Constants.COMPATIBILITY_IPAY_SRILANKA
import app.morphe.patcher.patch.patch

@Suppress("unused")
val bypassDeviceIntegrityChecksPatch = patch(
    name = "Bypass device integrity checks",
    description = "Bypasses startup validation: client-side licensing and " +
        "Developer Option / USB / Wireless debugging state checks.",
) {
    compatibleWith(COMPATIBILITY_IPAY_SRILANKA)

    dependsOn(
        disableLicenseCheckPatch,
        neutralizeDeviceIntegrityNativePatch,
    )
}
