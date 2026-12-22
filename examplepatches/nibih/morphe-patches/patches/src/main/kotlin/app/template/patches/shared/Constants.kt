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
                version = "283.0",
                versionCode = 3203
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

    val READERA_COMPATIBILITY = Compatibility(
        name = "ReadEra",
        packageName = "org.readera",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0061BD,
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "26.12.04+2380",
                versionCode = 2380,
                minSdk = 23
            ),
            AppTarget(
                version = "26.11.06+2360",
                versionCode = 2360,
                minSdk = 23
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
