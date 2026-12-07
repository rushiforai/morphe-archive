package app.fyfix.patches.acalendar.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ACALENDAR = Compatibility(
        name = "aCalendar",
        packageName = "org.withouthat.acalendar",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF7043,
        targets = listOf(
            AppTarget(version = "2.9.5"),
            AppTarget(version = "2.9.6")
        )
    )
}
