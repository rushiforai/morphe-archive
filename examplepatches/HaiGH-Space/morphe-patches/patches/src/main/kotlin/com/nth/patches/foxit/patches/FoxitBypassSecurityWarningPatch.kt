package com.nth.patches.foxit.patches

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.foxit.fingerprints.FoxitSecurityCheckFingerprint
import com.nth.patches.foxit.fingerprints.IntuneCheckSignaturesFingerprint
import com.nth.patches.foxit.shared.FoxitConstants.COMPATIBILITY_FOXIT

@Suppress("unused")
val foxitBypassSecurityWarningPatch = patch(
    name = "Bypass Security Warning",
    description = "Bypasses Foxit root and certificate security warnings and Intune MAM signature verification.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FOXIT)

    execute {
        // 1. Bypass Foxit's internal security/root warning popups by returning early from x1.b.a()
        FoxitSecurityCheckFingerprint.method.returnEarly()

        // 2. Bypass Microsoft Intune MAM SDK signature checks
        IntuneCheckSignaturesFingerprint.method.returnEarly(true)
    }
}
