package app.dabrogost.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {

    val TWITCH_COMPATIBILITY = Compatibility(
        name = "Twitch",
        packageName = "tv.twitch.android.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x9146FF,
        targets = listOf(
            AppTarget(version = "32.4.0", versionCode = 3204006),
            AppTarget(version = "32.3.0", versionCode = 3203006),
            AppTarget(version = "32.1.0", versionCode = 3201006),
        )
    )
}
