package app.template.patches.meroshare.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableAdvertisingIdPatch = patch(
    name = "Disable advertising ID",
    description = "Hides the Google advertising ID by returning an empty ID and reporting limit ad tracking as enabled.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        AdvertisingIdInfoGetIdFingerprint.method.returnEarly("")
        AdvertisingIdInfoIsLimitAdTrackingEnabledFingerprint.method.returnEarly(true)
    }
}

