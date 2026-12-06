/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.railone

import app.mix.patches.railone.shared.Constants.COMPATIBILITY_RAILONE
import app.morphe.patcher.patch.patch

@Suppress("unused")
val bypassDeveloperOptionsPatch = patch(
    name = "Bypass developer options",
    description = "Bypasses app usb debugging, wireless debugging and developer options checks.",
) {
    compatibleWith(COMPATIBILITY_RAILONE)

    dependsOn(bypassSignaturePatch)

    execute {
        setResultValue(IsUsbDebuggingEnabledFingerprint, "0x0")
        setResultValue(IsWifiDebuggingEnabledFingerprint, "0x0")
        setResultValue(IsDeveloperOptionsEnabledFingerprint, "0x0")
    }
}
