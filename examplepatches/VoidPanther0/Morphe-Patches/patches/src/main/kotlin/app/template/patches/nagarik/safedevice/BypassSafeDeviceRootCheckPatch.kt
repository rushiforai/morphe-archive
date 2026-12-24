package app.template.patches.nagarik.safedevice

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_NAGARIK_APP

@Suppress("unused")
val bypassSafeDeviceRootCheckPatch = patch(
    name = "Bypass safe_device root check",
    description = "Makes the safe_device isJailBroken check always return false.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NAGARIK_APP)

    execute {
        SafeDeviceJailBrokenFingerprint.method.returnEarly(false)
    }
}
