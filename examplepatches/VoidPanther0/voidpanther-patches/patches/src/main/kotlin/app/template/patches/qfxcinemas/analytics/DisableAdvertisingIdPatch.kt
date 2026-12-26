package app.template.patches.qfxcinemas.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_QFX_CINEMAS

@Suppress("unused")
val disableAdvertisingIdPatch = patch(
    name = "Disable QFX advertising ID",
    description = "Spoofs the Google Advertising ID and enables limit-ad-tracking to reduce ad tracking and attribution fingerprinting.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QFX_CINEMAS)

    execute {
        AdvertisingIdInfoGetIdFingerprint.method.returnEarly("")
        AdvertisingIdInfoLimitAdTrackingFingerprint.method.returnEarly(true)
    }
}
