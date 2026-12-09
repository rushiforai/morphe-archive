package app.hellvetica.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Sankaku Channel app (APK variant — "black" flavor).
     * Package name confirmed from BuildConfig: com.sankakucomplex.channel.black
     * Targeted versions: 4.23 (versionCode 91 = rc91), 4.24 (versionCode 92 = rc92),
     *                    4.25 (versionCode 93 = rc93), 4.26 (versionCode 96 = rc96),
     *                    4.28 (versionCode 100 = rc100), 4.29 (versionCode 103 = rc103),
     *                    4.30 (versionCode 107 = rc107)
     */
    val COMPATIBILITY_SANKAKU = Compatibility(
        name = "Sankaku App",
        packageName = "com.sankakucomplex.channel.black",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B1B2F, // Dark blue from Sankaku branding
        targets = listOf(
            AppTarget(
                version = "4.23",
            ),
            AppTarget(
                version = "4.24",
            ),
            AppTarget(
                version = "4.25",
            ),
            AppTarget(
                version = "4.26",
            ),
            AppTarget(
                version = "4.28",
            ),
            AppTarget(
                version = "4.29",
            ),
            AppTarget(
                version = "4.30",
            )
        )
    )
}
