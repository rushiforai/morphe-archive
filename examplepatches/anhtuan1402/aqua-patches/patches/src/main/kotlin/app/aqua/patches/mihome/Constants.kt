package app.aqua.patches.mihome

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val MIHOME_PACKAGE_NAME = "com.xiaomi.smarthome"

    val COMPATIBILITY_MIHOME = Compatibility(
        name = "Xiaomi Home",
        packageName = MIHOME_PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x32BAC0,
        targets = listOf(
            AppTarget(
                version = "11.6.501",
                isExperimental = true,
            ),
        ),
    )
}
