package app.jpnumbers.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility

object Constants {
    // No targets: any X version. The formatter is found by fingerprint, which does
    // not depend on the app version, so there is no version list to keep bumping.
    // New X versions are verified against the published bundle as piko targets them.
    val COMPATIBILITY_NEW_X = Compatibility(
        name = "NewX",
        packageName = "com.twitter.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
    )
}
