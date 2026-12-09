package app.wouter0100.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_DONETICK = Compatibility(
        name = "Donetick",
        packageName = "com.donetick.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x488AFF,
        targets = listOf(
            // The patch only touches Capacitor classes that the app keeps unobfuscated,
            // so it is expected to work with future versions too.
            AppTarget(
                version = null,
                isExperimental = true,
            ),
            AppTarget(
                version = "1.2.81",
                minSdk = 28,
            ),
        ),
    )
}
