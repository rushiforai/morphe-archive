package app.fyfix.patches.podcastrepublic.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PODCAST_REPUBLIC = Compatibility(
        name = "Podcast Republic",
        packageName = "com.itunestoppodcastplayer.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF4511E,
        targets = listOf(
            AppTarget(version = "26.11.28R"),
            AppTarget(version = "26.11.4R")
        )
    )
}
