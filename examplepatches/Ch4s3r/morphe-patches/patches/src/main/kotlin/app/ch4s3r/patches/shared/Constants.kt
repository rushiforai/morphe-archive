package app.ch4s3r.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GETCARDS = Compatibility(
        name = "getcards",
        packageName = "io.cards.getcards",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1E1E1E,
        targets = listOf(
            AppTarget(version = "6.3.1"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
