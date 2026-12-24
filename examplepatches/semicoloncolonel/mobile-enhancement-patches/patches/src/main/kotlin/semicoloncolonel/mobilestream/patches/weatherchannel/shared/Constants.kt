package semicoloncolonel.mobilestream.patches.weatherchannel.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "The Weather Channel",
        packageName = "com.weather.Weather",
        description = "The Weather Channel forecasts, radar, and alerts.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1D4ED8,
        targets = listOf(
            AppTarget("16.31.0", versionCode = 1080016320),
            devTarget("16.32.0", versionCode = 1080016452),
            devTarget("16.33.0", versionCode = 1080016506),
        )
    )
}
