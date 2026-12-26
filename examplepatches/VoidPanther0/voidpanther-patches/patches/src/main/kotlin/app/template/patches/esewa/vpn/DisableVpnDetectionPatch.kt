package app.template.patches.esewa.vpn

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val disableVpnDetectionPatch = patch(
    name = "Disable VPN detection",
    description = "Makes the client-side VPN check return false, so the blocking VPN dialog is not shown.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        VpnDetectionFingerprint.method.returnEarly(false)
    }
}
