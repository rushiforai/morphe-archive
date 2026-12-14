package app.jpnumbers.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_NEW_X = Compatibility(
        name = "NewX",
        packageName = "com.twitter.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(
                version = "12.45.1-prod.01",
            ),
            AppTarget(
                version = "12.46.1-prod.01",
            ),
            AppTarget(
                version = "12.47.0-prod.01",
            ),
            AppTarget(
                version = "12.48.1-prod.01",
            ),
            AppTarget(
                version = "12.49.0-prod.01",
            ),
            AppTarget(
                version = "12.50.0-prod.01",
            ),
            // 'any' version supported experimentally.
            AppTarget(
                version = null,
                isExperimental = true,
            ),
        ),
    )
}
