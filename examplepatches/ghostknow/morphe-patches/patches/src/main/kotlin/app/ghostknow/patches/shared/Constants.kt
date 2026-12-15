package app.ghostknow.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_TRANSOCKS = Compatibility(
        name = "穿梭",
        packageName = "com.fobwifi.normal",
        // 穿梭 ships as a split APK archive (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1890FF,
        signatures = setOf(
            // CN=transocks
            "67888267da7e5b3041f79ed81892c2a0617b0818b32e2f6cdd30d3f102ce3505",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: class and method names are
            // not obfuscated so fingerprints should survive minor updates.
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "4.4.6",
                minSdk = 24,
            ),
        ),
    )

    val COMPATIBILITY_LIHKG = Compatibility(
        name = "LIHKG",
        packageName = "com.lihkg.app",
        // LIHKG ships as a split APK archive on APKMirror (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFF00A0,
        signatures = setOf(
            // CN=LIHKG, C=HK
            "b0dfb049866ff1a6a018d74a7c2daa30560a86be0a16ae264a27e095c4724bf8",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: the fingerprints below match
            // by shape and by un-obfuscated model field names, so they usually survive
            // app updates, but they are not verified against those versions.
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "19.1.4",
                minSdk = 24,
            ),
        ),
    )

    val COMPATIBILITY_MYTVSUPER = Compatibility(
        name = "myTV SUPER",
        packageName = "com.tvb.mytvsuper",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE50914,
        signatures = setOf(
            // CN=TVB
            "9b7bd6127019450538117789ba8f2cdacc9992e8fc77e53505c40569a78d6b45",
        ),
        targets = listOf(
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            AppTarget(
                version = "8.3.1",
                minSdk = 24,
            ),
        ),
    )

    val COMPATIBILITY_HIKINGTRAILHK = Compatibility(
        name = "香港遠足路線",
        packageName = "tsoiyatshing.hikingtrailhk",
        // 香港遠足路線 ships as a split APK archive (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x4CAF50,
        signatures = setOf(
            // CN=Tsui Yatsing, C=HK (placeholder - update after signing)
            "0000000000000000000000000000000000000000000000000000000000000000",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: the fingerprints below match
            // by shape and by class/method name, so they usually survive minor updates,
            // but they are not verified against those versions.
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "10.33",
                minSdk = 24,
            ),
        ),
        formFactor = FormFactor.MOBILE,
    )

    val COMPATIBILITY_MYTVSUPER_ATV = Compatibility(
        name = "myTV SUPER (Android TV)",
        packageName = "com.tvb.mytvsuper.atv",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xE50914,
        signatures = setOf(
            // CN=TVB
            "00842e3c0fbff4a1699fae12506f5aaba694c4dac5d67db4c46c9c86c31d7afc",
        ),
        targets = listOf(
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            AppTarget(
                version = "4.3.6",
                minSdk = 24,
            ),
        ),
        formFactor = FormFactor.TV,
    )

    val COMPATIBILITY_OPENRICE = Compatibility(
        name = "OpenRice 開飯喇",
        packageName = "com.openrice.android",
        // OpenRice ships as a split APK archive (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFFD400,
        signatures = setOf(
            // CN=OpenRice
            "1692d788639c2ca0c770783c7ee8095fc19cf988a599cb6d385ea23d101034be",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: the ad entry points are
            // matched by class + method name, which usually survive minor updates.
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "7.22.1",
                minSdk = 24,
            ),
        ),
    )

    val COMPATIBILITY_APPCLONER = Compatibility(
        name = "App Cloner Premium & Add-ons",
        packageName = "com.applisto.appcloner.premium",
        // Single APK distributed from appcloner.app / Google Play.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2196F3,
        signatures = setOf(
            // CN=AppListo, O=AppListo, L=Zuchwil, ST=Solothurn, C=CH
            // (AppListo's own release certificate; SHA-256 of its DER form.)
            "f76b40a563b1d9d3f6afbb7944c9fa09e5a20ca84573349c54f33c8c32f5827d",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: the fingerprints below match
            // by the DexProtector host class shape, which is stable across versions, but
            // they are not verified against those versions.
            AppTarget(
                version = null,
                minSdk = 23,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "4.1.1",
                minSdk = 23,
            ),
        ),
        formFactor = FormFactor.MOBILE,
    )
}
