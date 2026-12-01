package app.s.chzzk.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    internal val CHZZK_TV_VERSIONS = setOf("1.5.1", "1.5.0", "1.4.0", "1.3.0")

    val COMPATIBILITY_CHZZK_MOBILE = Compatibility(
        name = "Chzzk",
        packageName = "com.navercorp.game.android.community",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00FFA3,
        signatures = setOf("0b8b8523bb4aeffa346e4bdd4fbf7d193450569aa14aaad4adfd94a3f7b227bb"),
        targets = listOf(
            AppTarget(
                version = "3.18.1",
                minSdk = 26,
            ),
            AppTarget(
                version = "3.18.0",
                minSdk = 26,
            ),
            AppTarget(
                version = "3.17.0",
                minSdk = 26,
            ),
            AppTarget(
                version = "3.16.0",
                minSdk = 26,
            ),
            AppTarget(
                version = "3.15.2",
                minSdk = 26,
            ),
            AppTarget(
                version = "3.15.0",
                minSdk = 26,
            ),
            AppTarget(
                version = "3.14.10",
                minSdk = 26,
            ),
            AppTarget(
                version = "3.14.0",
                minSdk = 26,
            ),
        )
    )

    val COMPATIBILITY_CHZZK = Compatibility(
        name = "Chzzk",
        packageName = "com.navercorp.game.android.community",
        apkFileType = COMPATIBILITY_CHZZK_MOBILE.apkFileType,
        appIconColor = COMPATIBILITY_CHZZK_MOBILE.appIconColor,
        signatures = COMPATIBILITY_CHZZK_MOBILE.signatures,
        targets = COMPATIBILITY_CHZZK_MOBILE.targets + CHZZK_TV_VERSIONS.map { version ->
            AppTarget(
                version = version,
                minSdk = 26,
                isExperimental = true,
                description = "Android TV",
            )
        },
    )
}
