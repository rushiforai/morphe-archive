package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val CLUE_COMPATIBILITY = Compatibility(
        name = "Clue Period & Cycle Tracker",
        packageName = "com.clue.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE91E63,
        targets = listOf(
            // Allows testing against newer Clue versions; pin the exact latest version once verified.
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "282.0",
                versionCode = 3202
            ),
            AppTarget(
                version = "281.0",
                versionCode = 3201
            ),
            AppTarget(
                version = "275.0",
                versionCode = 3195
            )
        )
    )

    val MOVINGLIFE_COMPATIBILITY = Compatibility(
        name = "MovingLife",
        packageName = "com.moving.movinglife",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1C7898,
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "5.13.1"
            )
        )
    )
}
