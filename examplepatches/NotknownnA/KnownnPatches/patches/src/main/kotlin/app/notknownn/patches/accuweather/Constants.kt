package app.notknownn.patches.accuweather

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ACCUWEATHER = Compatibility(
        name = "AccuWeather",
        packageName = "com.accuweather.android",
        // Base + config split set (com.accuweather.android-210201001.apks).
        apkFileType = ApkFileType.APKS,
        // res/values/colors.xml:86 colorOrange = #f05514 (AccuWeather brand accent).
        appIconColor = 0xF05514,
        targets = listOf(
            AppTarget(
                version = "21.2.1-1-rc",
                // apktool.yml declares minSdkVersion 32, so this matches the APK.
                minSdk = 32
            )
        )
    )
}
