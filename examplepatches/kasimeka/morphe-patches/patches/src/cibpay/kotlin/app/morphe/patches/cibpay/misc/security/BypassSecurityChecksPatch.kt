package app.morphe.patches.cibpay.misc.security

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.returnEarly

@Suppress("unused")
val bypassSecurityChecksPatch = bytecodePatch(
    name = "Bypass security checks",
    description = "Skips USB debugging and developer mode detection, and no-ops DexGuard isolated RASP services whose checks the system already rejects.",
) {
    compatibleWith(AppCompatibilities.CIB_PAY)

    execute {
        AdbEnabledFingerprint.method.returnEarly(false)
        GetThemeResIdOnBindFingerprint.method.returnEarly(null)
        HasPanelItemsOnBindFingerprint.method.returnEarly(null)
        SetMenuOnBindFingerprint.method.returnEarly(null)
    }
}
