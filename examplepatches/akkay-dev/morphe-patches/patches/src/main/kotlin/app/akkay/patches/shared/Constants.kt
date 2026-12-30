package app.akkay.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_ESTRONGS = Compatibility(
        name = "ES File Explorer",
        packageName = "com.estrongs.android.pop",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x228B22,
        targets = listOf(
            AppTarget(
                version = "4.4.3.9"
            ),
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_BATTERYGURU = Compatibility(
        name = "Battery Guru",
        packageName = "com.paget96.batteryguru",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x146478,
        targets = listOf(
            AppTarget(
                version = "2.5.1.5",
                minSdk = 32
            ),
            AppTarget(
                version = "2.5.1.1",
                minSdk = 32
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 32
            )
        )
    )

    val COMPATIBILITY_ADGUARD = Compatibility(
        name = "AdGuard",
        packageName = "com.adguard.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x67B279,
        targets = listOf(
            AppTarget(
                version = "4.17.0",
                minSdk = 28
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 28
            )
        )
    )

    val COMPATIBILITY_ADGUARD_TV = Compatibility(
        name = "AdGuard TV",
        packageName = "com.adguard.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x67B279,
        formFactor = FormFactor.TV,
        targets = listOf(
            AppTarget(
                version = "4.16.2",
                minSdk = 28
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 28
            )
        )
    )

    val COMPATIBILITY_FILEMANAGER = Compatibility(
        name = "File Manager Plus",
        packageName = "com.alphainventor.filemanager",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF5A623,
        targets = listOf(
            AppTarget(
                version = "3.8.6",
                minSdk = 29
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 29
            )
        )
    )

    val COMPATIBILITY_SAI = Compatibility(
        name = "SAI",
        packageName = "com.mtv.sai",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x3DDC84,
        targets = listOf(
            AppTarget(
                version = "2.4.3",
                minSdk = 29
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 29
            )
        )
    )
}
