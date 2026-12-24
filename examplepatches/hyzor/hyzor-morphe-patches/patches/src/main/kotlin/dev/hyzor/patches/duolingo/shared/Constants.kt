package dev.hyzor.patches.duolingo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val DUOLINGO = Compatibility(
        name = "Duolingo",
        packageName = "com.duolingo",

        // The tested artifacts are APKMs (base.apk + arm64-v8a + dpi splits). All patched code
        // lives in the base APK. 6.110.2 is a beta, so 6.107.4 stays as the stable fallback.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x58CC02,

        targets = listOf(
            AppTarget(version = "6.110.2", versionCode = 2523, minSdk = 29),
            AppTarget(version = "6.107.4", versionCode = 2510, minSdk = 29),
        ),
    )
}
