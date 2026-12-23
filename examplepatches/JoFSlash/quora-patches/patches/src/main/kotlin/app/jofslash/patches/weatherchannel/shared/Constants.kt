package app.jofslash.patches.weatherchannel.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.weather.Weather"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "98a68ac97ca542b8aa18a3cae7c60217bde976d1"

    val COMPATIBILITY_WEATHER_CHANNEL = Compatibility(
        name = "The Weather Channel",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x003399,
        targets = listOf(
            AppTarget(version = "16.33.0"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
