package app.notknownn.patches.oktransport

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_OKTRANSPORT = Compatibility(
        name = "Madrid Transit Planner & Times",
        packageName = "com.oktransportemadrid",
        // Base + config.en + config.es + config.xxhdpi split set
        // (com.oktransportemadrid-51.apks).
        apkFileType = ApkFileType.APKS,
        // res/values/colors.xml: colorPrimary = #000000 (colorPrimaryDark is also #000000).
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(
                version = "1.51",
                // apktool.yml declares minSdkVersion 24, so this matches the APK.
                minSdk = 24
            )
        )
    )
}
