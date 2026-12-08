package app.nelsonator.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_REDDIT = Compatibility(
        name = "Reddit",
        packageName = "com.reddit.frontpage",
        // Distributed on APKMirror as an APKM bundle.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF4500,
        targets = listOf(
            AppTarget(
                version = "2026.24.0"
            )
        )
    )

    val COMPATIBILITY_BOOST = Compatibility(
        name = "Boost for Reddit",
        packageName = "com.rubenmayayo.reddit",
        // Distributed as a plain APK on the GitHub releases page.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2196F3,
        targets = listOf(
            AppTarget(
                version = "1.14.4"
            )
        )
    )

    val COMPATIBILITY_X = Compatibility(
        name = "X",
        packageName = "com.twitter.android",
        // Distributed on APKMirror as an APKM bundle.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(
                version = "12.46.1-prod.01"
            ),
            AppTarget(
                version = "12.43.0-prod.01"
            )
        )
    )
}
