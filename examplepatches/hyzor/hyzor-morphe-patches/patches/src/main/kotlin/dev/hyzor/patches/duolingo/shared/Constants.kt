package dev.hyzor.patches.duolingo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val DUOLINGO = Compatibility(
        name = "Duolingo",
        packageName = "com.duolingo",

        // The tested artifacts are APKMs (base.apk + arm64-v8a + dpi splits). All patched code
        // lives in the base APK. 6.109.5 is the latest stable and 6.110.2 the newer beta.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x58CC02,

        targets = listOf(
            AppTarget(version = "6.110.2", versionCode = 2523, minSdk = 29),
            AppTarget(version = "6.109.5", versionCode = 2520, minSdk = 29),
        ),
    )
}
