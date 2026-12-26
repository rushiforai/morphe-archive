package app.template.patches.myworldlink.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MYWORLDLINK

private object AdvertisingIdGetIdFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    name = "getId",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

private object AdvertisingIdLimitTrackingFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    name = "isLimitAdTrackingEnabled",
    returnType = "Z",
    parameters = emptyList(),
)

@Suppress("unused")
val spoofAdvertisingIdPatch = patch(
    name = "Spoof advertising ID",
    description = "Replaces the Google advertising ID with an empty value and reports limit ad tracking as enabled.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYWORLDLINK)

    execute {
        AdvertisingIdGetIdFingerprint.method.returnEarly("")
        AdvertisingIdLimitTrackingFingerprint.method.returnEarly(true)
    }
}
