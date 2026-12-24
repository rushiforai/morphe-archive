package semicoloncolonel.mobilestream.patches.carrotweather.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "CARROT Weather",
        packageName = "com.grailr.carrotweather",
        description = "CARROT Weather forecasts, radar, and alerts with a snarky personality.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF5871F,
        targets = listOf(
            devTarget("2.5.2", versionCode = 70),
        )
    )
}
