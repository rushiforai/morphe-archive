package app.xfilter.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_X = Compatibility(
        name = "X",
        packageName = "com.twitter.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "12.19.1-release.0"),
            // NewX only: the legacy app is removed. Hooks OkHttp and the HomeTimeline query instead.
            AppTarget(version = "12.48.1-prod.01"),
            // The NewX hooks are OkHttp's own names and query strings, so nearby versions will likely work.
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
