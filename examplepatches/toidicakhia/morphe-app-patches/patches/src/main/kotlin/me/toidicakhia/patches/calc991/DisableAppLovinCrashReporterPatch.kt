package me.toidicakhia.patches.calc991

import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY

@Suppress("unused")
val disableAppLovinCrashReporterPatch = bytecodePatch(
    name = "Disable AppLovin crash reporter",
    description = "Prevents the AppLovin native crash reporter library and its signal handlers from being installed.",
    default = true
) {
    compatibleWith(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY)
    dependsOn(pairIpBypassPatch)

    execute {
        // Report a load failure so the native library is never loaded and
        // its signal handlers are never installed; the caller treats this
        // exactly like a missing library.
        prependInstructions(ApplovinNativeLoadFingerprint, "const/4 v0, 0x0\nreturn v0")
    }
}
