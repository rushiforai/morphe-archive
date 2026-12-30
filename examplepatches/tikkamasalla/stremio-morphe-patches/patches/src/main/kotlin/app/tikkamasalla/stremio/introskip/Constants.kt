package app.tikkamasalla.stremio.introskip

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val STREMIO_COMPATIBILITY = Compatibility(
        name = "Stremio",
        packageName = "com.stremio.one",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x7B5BF5,
        targets = listOf(
            AppTarget(version = "1.6.12", description = "Android TV reference build"),
            AppTarget(version = "1.10.4", description = "Android TV"),
            AppTarget(version = "1.12.0", description = "Android TV"),
            AppTarget(version = "1.13.1", description = "Android TV"),
            AppTarget(version = "1.14.0", description = "Android TV"),
            AppTarget(version = "1.14.1", description = "Android TV"),
            AppTarget(version = "2.4.0", description = "Android phone"),
            AppTarget(version = "2.5.0", description = "Android phone"),
            AppTarget(version = "2.7.1", description = "Android phone"),
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Experimental support for other Stremio Android versions.",
            ),
        ),
    )
}
