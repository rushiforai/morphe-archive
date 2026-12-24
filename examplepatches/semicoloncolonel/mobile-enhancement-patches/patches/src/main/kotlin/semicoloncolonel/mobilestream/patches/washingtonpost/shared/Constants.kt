package semicoloncolonel.mobilestream.patches.washingtonpost.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "The Washington Post",
        packageName = "com.washingtonpost.android",
        description = "The Washington Post news app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x111111,
        targets = listOf(
            AppTarget("7.21.1", versionCode = 2284),
            AppTarget("7.19.0 (3221)", versionCode = 2277),
            // No version code: predates the version code rule.
            AppTarget("7.18.4"),
            // No version code: predates the version code rule.
            AppTarget("7.18.3"),
            // No version code: predates the version code rule.
            AppTarget("7.18.1"),
        )
    )

    // Hide paywall sheet and Skip age check errors are tested only on these
    // versions, so they are offered only for them.
    val V7_19_COMPATIBILITY = Compatibility(
        name = "The Washington Post",
        packageName = "com.washingtonpost.android",
        description = "The Washington Post news app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x111111,
        targets = listOf(
            AppTarget("7.21.1", versionCode = 2284),
            AppTarget("7.19.0 (3221)", versionCode = 2277),
        )
    )
}
