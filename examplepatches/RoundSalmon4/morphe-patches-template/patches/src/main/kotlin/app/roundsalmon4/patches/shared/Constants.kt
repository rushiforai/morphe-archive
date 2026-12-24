package app.roundsalmon4.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SERIESGUIDE = Compatibility(
        name = "SeriesGuide",
        packageName = "com.battlelancer.seriesguide",
        apkFileType = ApkFileType.APK,
        appIconColor = "#E53935",
        targets = listOf(
            AppTarget(version = "2026.2.2"),
            AppTarget(version = "2026.3.0"),
            AppTarget(version = "2026.3.1"),
            AppTarget(version = "2026.4.0"),
            AppTarget(version = "2026.4.1"),
            AppTarget(version = "2026.4.2"),
            AppTarget(version = "2026.4.3"),
            AppTarget(version = "2026.5.0"),
            AppTarget(version = "2026.5.1"),
            AppTarget(version = "2026.5.2"),
            AppTarget(version = "2026.5.3"),
            AppTarget(version = "2026.6.0"),
            AppTarget(version = "2026.6.1")
        )
    )
}
