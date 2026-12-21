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

    val COMPATIBILITY_RUMMIKUB = Compatibility(
        name = "Rummikub",
        packageName = "com.rummikubfree",
        // Rummikub ships as a split APK archive (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xA4C639,
        signatures = setOf(
            // CN=Roy Sharon, O=Kimaia
            "a9c3ee740157819f972cf69d0bbd12fa923627ae3eef7a332088c297e5a02161",
        ),
        targets = listOf(
            // The native byte patches are verified at runtime against the exact
            // libil2cpp.so of the confirmed build below, so any other build fails
            // fast with a clear error instead of corrupting the library.
            AppTarget(
                version = null,
                minSdk = 32,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "4.14.18",
                versionCode = 20261202,
                minSdk = 32,
            ),
        ),
        formFactor = FormFactor.MOBILE,
    )

    val COMPATIBILITY_FLYFISH = Compatibility(
        name = "Fly Fish",
        packageName = "com.vm.shadowsocks.sockhome",
        // Fly Fish ships as a single APK.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00BCD4,
        signatures = setOf(
            // Fly Fish 86.0 release certificate (SHA-256 of the signing cert).
            "19afd3f9c4fd68a5b0212a3bd51fd370b1a5e7c9e0c647f533f79db19d0c2cfa",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: the patched classes and
            // method names are not obfuscated, so fingerprints should survive updates.
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "86.0",
                minSdk = 24,
            ),
        ),
        formFactor = FormFactor.MOBILE,
    )

    val COMPATIBILITY_VPNCATMASTER = Compatibility(
        name = "VPN Cat Master",
        packageName = "com.vpncat.master.safesecure",
        // VPN Cat Master ships as a split APK archive (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x22C55E,
        signatures = setOf(
            // Certificate of the .apks bundle used for development (bundletool re-sign).
            "d624b564d47e3cc9ede0745977555756019e19ae20280ae60bd18e7fba234cab",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: the patched classes and
            // method names are not obfuscated, so fingerprints should survive updates.
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "1.0",
                minSdk = 24,
            ),
        ),
        formFactor = FormFactor.MOBILE,
    )

    val COMPATIBILITY_KAIVPN = Compatibility(
        name = "Kai VPN",
        packageName = "com.virtupn.kai",
        // Kai VPN ships as a split APK archive (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x049172,
        signatures = setOf(
            // CN=Android, OU=Android, O=Google Inc. (release certificate of the .apks bundle)
            "4e41012669600ab47daa060da49bda1a4abb120b6e03034329876bb6c5392db1",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: the patched methods are located by
            // stable string constants and instruction shapes, so they usually survive updates.
            AppTarget(
                version = null,
                minSdk = 32,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "26.10.3",
                versionCode = 3,
                minSdk = 32,
            ),
        ),
        formFactor = FormFactor.MOBILE,
    )

    val COMPATIBILITY_LJVIDEO = Compatibility(
        name = "Lj Video Downloader",
        packageName = "com.leavjenn.m3u8downloader",
        // Lj Video Downloader ships as a split APK archive (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x673AB7,
        signatures = setOf(
            // CN=Android, OU=Android, O=Google Inc. (release certificate of the .apks bundle)
            "41c407d12e5370e3738850304d0c7b6f1f8d2e2378705258a3ced7f9176ed206",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: the patched methods are located by
            // stable string constants and instruction shapes, so they usually survive updates.
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "1.1.79",
                versionCode = 4202,
                minSdk = 24,
            ),
        ),
        formFactor = FormFactor.MOBILE,
    )

    val COMPATIBILITY_ATVTOOLS = Compatibility(
        name = "atvTools",
        packageName = "dev.vodik7.atvtools",
        // atvTools ships as a split APK archive (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x26A69A,
        signatures = setOf(
            // CN=Android, OU=Android, O=Google Inc. (Play release certificate)
            "27c97c3fe97f85b061ee5683cc95d4f024c35909a38d2f72965ecef2b013c672",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: the patched methods are
            // located by stable string constants and instruction shapes, so they
            // usually survive updates.
            AppTarget(
                version = null,
                minSdk = 26,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "1.3.2",
                versionCode = 49,
                minSdk = 26,
            ),
        ),
        formFactor = FormFactor.MOBILE,
    )

    val COMPATIBILITY_ULTRASURF = Compatibility(
        name = "Ultrasurf VPN",
        packageName = "us.ultrasurf.mobile.ultrasurf",
        // Ultrasurf ships as a split APK archive (.apks).
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFF9800,
        signatures = setOf(
            // CN=O=Ultrareach (Ultrasurf release certificate)
            "7933b12808c6079f9f8d6a3e3ebf84351d4a639815d4b7bd42d166dc7e156ded",
        ),
        targets = listOf(
            // Any newer release is accepted experimentally: the patch locates the premium
            // flag by its field reference, so method and class obfuscation changes do not
            // matter, but an R8 field rename would need the new name.
            AppTarget(
                version = null,
                minSdk = 32,
                isExperimental = true,
            ),
            // Confirmed working version.
            AppTarget(
                version = "3.3.6",
                versionCode = 336,
                minSdk = 32,
            ),
        ),
        formFactor = FormFactor.MOBILE,
    )
}
