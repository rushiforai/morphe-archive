// Ported from xob0t/morphe-patches (GPLv3), app/avito/patches/shared/Constants.kt.
package app.ru_apps.avito

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.avito.android"

    val COMPATIBILITY_AVITO = Compatibility(
        name = "Avito",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00AAFF,
        targets = listOf(
            AppTarget(
                isExperimental = true,
                version = "234.5",
                versionCode = 3561,
                minSdk = 28,
            ),
            AppTarget(
                isExperimental = true,
                version = "234.0",
                versionCode = 3556,
                minSdk = 28,
            ),
            AppTarget(
                isExperimental = true,
                version = "233.5",
                versionCode = 3548,
                minSdk = 28,
            ),
            AppTarget(
                isExperimental = true,
                version = "233.1",
                versionCode = 3541,
                minSdk = 28,
            ),
            AppTarget(
                isExperimental = true,
                version = "232.0",
                versionCode = 3517,
                minSdk = 28,
            ),
            AppTarget(
                isExperimental = true,
                version = "231.5",
                versionCode = 3502,
                minSdk = 28,
            ),
            AppTarget(
                isExperimental = true,
                version = "231.0",
                versionCode = 3489,
                minSdk = 28,
            ),
            AppTarget(
                isExperimental = true,
                version = "230.5",
                versionCode = 3476,
                minSdk = 28,
            ),
            AppTarget(
                isExperimental = true,
                version = "230.0",
                versionCode = 3472,
                minSdk = 28,
            ),
            AppTarget(
                isExperimental = true,
                version = "229.1",
                versionCode = 3444,
                minSdk = 28,
            ),
        ),
    )
}
