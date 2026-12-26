package app.notknownn.patches.afv

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_AFV = Compatibility(
        name = "Android File Viewer",
        packageName = "com.sharpened.androidfileviewer",
        // Base + split_config.arm64_v8a + split_config.en + split_config.xxhdpi split set.
        apkFileType = ApkFileType.APKS,
        // res/values/colors.xml: afv4_primary_blue = #1565c0.
        appIconColor = 0x1565C0,
        targets = listOf(
            AppTarget(
                version = "5.2.1",
                // apktool.yml declares minSdkVersion 28, so this matches the APK.
                minSdk = 28
            )
        )
    )

    internal const val AFV_VERSION_HINT =
        "This patch was written for Android File Viewer 5.2.1 (versionCode 8000231)."
}
