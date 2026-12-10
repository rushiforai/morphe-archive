package app.v4n1x.patches.rawcam.premium

import app.morphe.patcher.Fingerprint

// The premium flag is read from the "is_premium" preference in the CameraViewModel
// constructor and later written back by h0(boolean). Both are anchored on the stable
// "rawcam_prefs" file and "is_premium" key instead of the obfuscated method names.
internal object PremiumStateConstructorFingerprint : Fingerprint(
    definingClass = "Lq2/I;",
    name = "<init>",
    parameters = listOf("Landroid/app/Application;"),
    returnType = "V",
    strings = listOf("is_premium"),
)

internal object PremiumStateSetterFingerprint : Fingerprint(
    definingClass = "Lq2/I;",
    name = "h0",
    parameters = listOf("Z"),
    returnType = "V",
    strings = listOf("is_premium"),
)

// PairIP license check. The manifest Application (com.pairip.application.Application) and
// LicenseContentProvider both call LicenseClient.checkLicense(Context). A re-signed APK fails
// the check and the app is bounced to the Play Store (then System.exit after 30s), so the
// method is short-circuited. The PairIP package is not obfuscated, so these names are stable.
internal object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)
