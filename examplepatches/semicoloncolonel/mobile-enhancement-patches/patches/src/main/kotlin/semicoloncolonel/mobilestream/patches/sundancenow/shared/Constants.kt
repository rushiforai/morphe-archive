package semicoloncolonel.mobilestream.patches.sundancenow.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Sundance Now",
        packageName = "com.dramafever.docclub",
        description = "The Sundance Now streaming app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF5B400,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget("5.0.25.2"),
            AppTarget("5.0.30.1", versionCode = 1031111),
        ),
    )

    // Respect rotation lock was built against 5.0.30.1 and checked on it only.
    val PLAYER_FEATURES_COMPATIBILITY = Compatibility(
        name = "Sundance Now",
        packageName = "com.dramafever.docclub",
        description = "The Sundance Now streaming app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF5B400,
        targets = listOf(AppTarget("5.0.30.1", versionCode = 1031111)),
    )
}
