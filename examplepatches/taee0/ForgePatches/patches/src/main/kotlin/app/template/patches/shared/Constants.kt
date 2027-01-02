package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BEFRIEND = Compatibility(
        name = "BeFriend",
        packageName = "com.guppir.swipr",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFFE103,
        signatures = setOf("b973b765b8e8a40f56c364599383752601b2f8c8d6d554afc8983dc594fccc4d"),
        targets = listOf(
            AppTarget(
                version = "11.7.3",
                minSdk = 26
            ),
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_HUBO = Compatibility(
        name = "purp",
        packageName = "com.hubolabs.hubo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x7C3AED,
        signatures = setOf("82477ce8183e9892c27f4ef01eb7b4a34c59f38c9c2a257006f8be00dbe8f5d4"),
        targets = listOf(
            AppTarget(
                version = "8.0.2",
                minSdk = 26
            ),
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
