package app.template.patches.esewa.chucker

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val enableChuckerNetworkInspectorPatch = patch(
    name = "Enable Chucker network inspector",
    description = "Forces the Chucker network inspector on, so requests and responses can be inspected in the app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        NetworkDebugCheckerFingerprint.method.returnEarly(true)
    }
}
