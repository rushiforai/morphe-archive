package semicoloncolonel.mobilestream.patches.iheartradio.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "iHeartRadio",
        packageName = "com.clearchannel.iheartradio.controller",
        description = "The iHeartRadio free radio, music, and podcast app. Google Play serves a single universal " +
            "APK, so patch the Play Store copy with \"Use installed app\", or patch that .apk.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xC6002B,
        targets = listOf(
            devTarget("10.68.0", versionCode = 710680002),
        )
    )
}
