package app.jofslash.patches.accuweather.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.accuweather.android"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "9474bd7f671c570ca60bdea2e5ae794fa05aeb86"

    val COMPATIBILITY_ACCUWEATHER = Compatibility(
        name = "AccuWeather",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xF05514,
        targets = listOf(
            AppTarget(version = "21.2.3-1-rc"),
            AppTarget(version = "21.2.2-1-rc"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
