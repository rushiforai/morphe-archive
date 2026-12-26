package me.toidicakhia.patches.shared

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.Compatibility

object Constants {
    const val LOCKET_PACKAGE_NAME = "com.locket.Locket"
    const val GNAV_PACKAGE_NAME = "com.gnavigation.mobile"
    const val TDTU_PACKAGE_NAME = "tdtu.edu.vn.apptdtsinhvien"

    // NetMonster 5.5.0 (version code 289), distributed as an APKM bundle with
    // a base APK plus ABI/density splits (Android 12L+). Keep the version
    // pinned to the build the fingerprints were verified against (base APK
    // SHA-256 ef3280991d5a71a19c1f70f8c86b568f364e062b24ad49165bdbf8e21457d64a).
    val NETMONSTER_COMPATIBILITY = Compatibility(
        name = "NetMonster",
        packageName = "cz.mroczis.netmonster",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0A995B,
        targets = listOf(
            AppTarget(
                version = "5.5.0",
                versionCode = 289,
                minSdk = 32,
                description = "Requires Android 12L+.",
            ),
        ),
    )

    // EZVIZ 7.6.12.1208 (version code 2280) and 7.6.11.1125 (version code
    // 2236), distributed as APKS bundles (APKCube) with a base APK plus
    // arm64-v8a and ezviz_assets splits (Android 9+). All fingerprints were
    // verified against the 7.6.12.1208 build (base APK SHA-256
    // 46c061ffccb3af11bae1ca45d80ae6c38be7c70ae0be106ef432d4f2e1393b18)
    // and match the 7.6.11.1125 build unchanged.
    val EZVIZ_COMPATIBILITY = Compatibility(
        name = "EZVIZ",
        packageName = "com.ezviz",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFFFFFF,
        targets = listOf(
            AppTarget(
                version = "7.6.12.1208",
                versionCode = 2280,
                minSdk = 28,
            ),
            AppTarget(
                version = "7.6.11.1125",
                versionCode = 2236,
                minSdk = 28,
            ),
        ),
    )

    // EZVIZ 7.6.11.1125 (version code 2236), also distributed as an XAPK
    // bundle (Android 9+). Same version and build as the APKS target above,
    // so it shares every fingerprint and the signature hash.
    val EZVIZ_XAPK_COMPATIBILITY = Compatibility(
        name = "EZVIZ",
        packageName = "com.ezviz",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFFFFFF,
        targets = listOf(
            AppTarget(
                version = "7.6.11.1125",
                versionCode = 2236,
                minSdk = 28,
            ),
        ),
    )

    // HTTP Sniffer 3.1.2-ad_mob (version code 187), distributed as an APKCube
    // APKS bundle with a base APK plus arm64-v8a/armeabi-v7a and density splits
    // (Android 10+). Since 3.1.x the real dex files are AES-GCM encrypted in
    // assets/aiaso_hardening/payload.bin; the httpmock patches decrypt,
    // patch and re-encrypt them (see httpmock/HardenedPayloadWorkspace.kt). All
    // fingerprints were verified against this exact build (base APK SHA-256
    // 2ae4ec5612cd1463607007968bd154efe930b3ad760d3fc0e8269982bf679669).
    val HTTPMOCK_COMPATIBILITY = Compatibility(
        name = "HTTP Sniffer",
        packageName = "com.anetcapture.mock",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x673AB7,
        targets = listOf(
            AppTarget(
                version = "3.1.2-ad_mob",
                versionCode = 187,
                minSdk = 29,
            ),
        ),
    )

    // TeraBox 4.31.0 (version code 714), distributed as an XAPK bundle
    // with an arm64-v8a split (Android 6.0+).
    val TERABOX_COMPATIBILITY = Compatibility(
        name = "TeraBox",
        packageName = "com.dubox.drive",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x226DF6,
        signatures = setOf(
            "b75fd2b70084d7e0813b8f74dd74b62ab79b2aa0ce1372331a1841bd88eed993",
        ),
        targets = listOf(
            AppTarget(
                version = "4.31.0",
                versionCode = 714,
                minSdk = 23,
            ),
        ),
    )

    // Universal Copy 8.0.2 (version code 116), distributed as an XAPK
    // (Android 12L+). The signing certificate is unchanged and every
    // fingerprint was verified against its base APK (SHA-256
    // c4ed959cd1ceead15d1d8b7174ecb2fec04619d56b8a2bb9d3ed84a867ce6d6b).
    val UNIVERSAL_COPY_COMPATIBILITY = Compatibility(
        name = "Universal Copy",
        packageName = "com.camel.corp.universalcopy",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4B5CBA,
        signatures = setOf(
            "b9e533d4e4bab571fb513666d485fbe32a208c02995208812ab5fcbeb9a085d8",
        ),
        targets = listOf(
            AppTarget(
                version = "8.0.2",
                versionCode = 116,
                minSdk = 32,
            ),
        ),
    )

    // Same 8.0.2 build distributed as APKM bundles (APKMirror) with a base APK
    // plus arch/density/locale splits. The Android 8.0+ bundle (base APK
    // SHA-256 09f4d7089a00738aa00ff2204069fe9c702f7121e1ec38efece019fd2e392588)
    // and the Android 12L+ bundle (base APK SHA-256
    // c4ed959cd1ceead15d1d8b7174ecb2fec04619d56b8a2bb9d3ed84a867ce6d6b) share
    // byte-identical DEX files with the XAPK build. The signing certificate and
    // version code are unchanged, and every fingerprint was verified against
    // the Android 8.0+ base APK.
    val UNIVERSAL_COPY_APKM_COMPATIBILITY = Compatibility(
        name = "Universal Copy",
        packageName = "com.camel.corp.universalcopy",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4B5CBA,
        signatures = setOf(
            "b9e533d4e4bab571fb513666d485fbe32a208c02995208812ab5fcbeb9a085d8",
        ),
        targets = listOf(
            AppTarget(
                version = "8.0.2",
                versionCode = 116,
                minSdk = 26,
            ),
        ),
    )

    // VTVGo 12.12.18 (version code 260950), distributed as XAPK/APKM bundles
    // with arm64-v8a, armeabi-v7a and x86_64 splits (Android 12L+). It keeps
    // every obfuscated class name and target method signature from 12.12.10;
    // only BetterPlayer internals changed.
    val VTVGO_COMPATIBILITY = Compatibility(
        name = "VTVGo",
        packageName = "vn.vtv.vtvgo",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xDC0000,
        signatures = setOf(
            "651a068b47d26e1a79ba6fcdae64eab8b512bde27d1ca60e20686cf06c94f227",
        ),
        targets = listOf(
            AppTarget(
                version = "12.12.18",
                versionCode = 260950,
                minSdk = 32,
            ),
        ),
    )

    // Locket Widget 2.6.2 (version code 688), distributed as an APKM bundle
    // with a base APK plus ABI/locale/density splits (universal Android 8.1+,
    // API 27, 480-640dpi). Verified DEX MD5s: classes.dex
    // a1db1386b75ad29b7d2419b8e8c7215a, classes2.dex
    // 405d8c66cd5046d05a5524c4e903482e, classes3.dex
    // f2f8181e13fce2f11476d3ab5f232dde; base APK SHA-256
    // 256b1043d53242a5b09caefdb3c686d1e492f26014fc1662238301a7bf44b24a; signing
    // certificate unchanged.
    val LOCKET_COMPATIBILITY = Compatibility(
        name = "Locket Widget",
        packageName = LOCKET_PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFB000,
        signatures = setOf(
            "f7dd2c755cbbdf342b216c453e76e2ffcb34d688e5f91499bec0341648cbcb16",
        ),
        targets = listOf(
            AppTarget(
                version = "2.6.2",
                versionCode = 688,
                minSdk = 27,
                description = "Requires Android 8.1+.",
            ),
        ),
    )

    // WeDJ 1.1.4.5 (version code 1145), distributed as an APKM with arm64-v8a and
    // armeabi-v7a splits (Android 13+).
    val WEDJ_COMPATIBILITY = Compatibility(
        name = "WeDJ",
        packageName = "com.pioneerdj.WeDJ",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x007CFC,
        signatures = setOf(
            "f17221c501b8a3b13a6903419fe9afd62653c5898f6c80be698f9e10ade998c1",
        ),
        targets = listOf(
            AppTarget(
                version = "1.1.4.5",
                versionCode = 1145,
                minSdk = 33,
                description = "Requires Android 13+.",
            ),
        ),
    )

    // Proxyman 1.34.0 (version code 75), distributed as an XAPK with a base APK
    // plus config.arm64_v8a, config.en, config.fr and config.xxhdpi splits
    // (Android 12L+). The entitlement data class, its six-argument constructor
    // and both entitlement enums kept their obfuscated names, so the Unlock Pro
    // patch applies unchanged (base APK SHA-256
    // 247bb085e624ec42d252dec099467c5be2b7d367682d1e8bf61a7682e9b8afd4).
    val PROXYMAN_COMPATIBILITY = Compatibility(
        name = "Proxyman",
        packageName = "com.proxyman.proxymanandroid",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4F46E5,
        targets = listOf(
            AppTarget(
                version = "1.34.0",
                versionCode = 75,
                minSdk = 32,
            ),
        ),
    )

    // Scientific Calculator 991+ (CalcES) 7.7.8.345 (version code 20261210),
    // distributed as an XAPK with config.arm64_v8a and config.mdpi splits
    // (Android 12+). It ships the VM-based PairIP variant, whose signature
    // check expects this signing certificate.
    val CALC991_COMPATIBILITY = Compatibility(
        name = "Scientific Calculator 991+",
        packageName = "advanced.scientific.calculator.calc991.plus",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x37474F,
        signatures = setOf(
            "61888656933fe13e5479b6013bee04b9dd99593b179e0c0f02d5f6c08f0940c2",
        ),
        targets = listOf(
            AppTarget(
                version = "7.7.8.345",
                versionCode = 20261210,
                minSdk = 32,
            ),
        ),
    )

    // Same 7.7.8.345 build distributed as an APKS bundle (APKCube) with the
    // armeabi-v7a split instead of arm64-v8a and locale/density splits. The
    // dex code and signing certificate are identical to the XAPK build; only
    // the native library split and the base manifest minSdk (24) differ.
    val CALC991_APKS_COMPATIBILITY = Compatibility(
        name = "Scientific Calculator 991+",
        packageName = "advanced.scientific.calculator.calc991.plus",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x37474F,
        signatures = setOf(
            "61888656933fe13e5479b6013bee04b9dd99593b179e0c0f02d5f6c08f0940c2",
        ),
        targets = listOf(
            AppTarget(
                version = "7.7.8.345",
                versionCode = 20261210,
                minSdk = 24,
            ),
        ),
    )

    // WiFi Master 5.6.9 (version code 2612191), distributed as an APKM
    // bundle with a base APK plus arm64-v8a/armeabi-v7a, density and locale
    // splits (Android 6.0+). All fingerprints were verified against this
    // exact build (base APK SHA-256
    // 8d5b31f8c4ec3eb47c92ebfae97af3f1c13cb2f050e40697967c108639cca921).
    val WIFIMASTER_COMPATIBILITY = Compatibility(
        name = "WiFi Master",
        packageName = "com.halo.wifikey.wifilocating",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x30A0FC,
        signatures = setOf(
            "5ee87ad2883465b0b3f27e9f08d6ceb5aea0400004027475a552d20c9cb563af",
        ),
        targets = listOf(
            AppTarget(
                version = "5.6.9",
                versionCode = 2612191,
                minSdk = 23,
            ),
        ),
    )

    // 1.1.1.1 6.38.12 (version code 5722), distributed as an APKM.
    val WARP_COMPATIBILITY = Compatibility(
        name = "1.1.1.1",
        packageName = "com.cloudflare.onedotonedotonedotone",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF16F69,
        targets = listOf(
            AppTarget(
                version = "6.38.12",
                versionCode = 5722,
                minSdk = 24,
            ),
        ),
    )

    // W3Schools 1.0.12 (version code 900), distributed as an APKS bundle with a
    // base APK plus arm64-v8a, density and locale splits (Android 7.0+). All
    // patches were verified against this exact build (base APK SHA-256
    // dfce8d875cf496a0e0e1abf01d7265af77fc6a2a0a90adbcb2c1d02ae7a8dfbe).
    val W3SCHOOLS_COMPATIBILITY = Compatibility(
        name = "W3Schools",
        packageName = "com.w3schools.app.prod",
        description = "Learn to code with W3Schools.",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x04AA6D,
        signatures = setOf(
            "bc4474ff6fc461207f02a711092d7eb0d3f92adfb08775394b4fb615b0263ad4",
        ),
        targets = listOf(
            AppTarget(
                version = "1.0.12",
                versionCode = 900,
                minSdk = 24,
            ),
        ),
    )

    // Claude 1.261223.19 (version code 26122319), distributed as an XAPK
    // split bundle with a base APK plus arm64-v8a and locale/density splits
    // (Android 12L+). All fingerprints were verified against this exact build
    // (base APK SHA-256
    // 9544940b0d35adb05d5accdce7523643ec3a1162d05ddde8d8951965627f0f98).
    // Signing certificate is unchanged.
    val CLAUDE_COMPATIBILITY = Compatibility(
        name = "Claude",
        packageName = "com.anthropic.claude",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xD97757,
        signatures = setOf(
            "305a1e8a432e5ec0c612b2465359c3b88e3c95d6253599ac6088562b818b64a0",
        ),
        targets = listOf(
            AppTarget(
                version = "1.261223.19",
                versionCode = 26122319,
                minSdk = 32,
            ),
        ),
    )

    // QuickEdit Text Editor 1.12.13 (version code 286), distributed as an APKM
    // bundle with a base APK plus arm64-v8a/armeabi-v7a/x86/x86_64 splits
    // (Android 7.0+). The signing certificate is unchanged from the Play build
    // and every fingerprint was verified against this exact build (base APK
    // SHA-256 e8c86f4d2fef04af150f335f16f3f03aeab607ecf63f5c4408db3e55a15077d7).
    // The app has no in-app purchase: the ad-free build is a separate paid
    // package (com.rhmsoft.edit.pro).
    val QUICKEDIT_COMPATIBILITY = Compatibility(
        name = "QuickEdit Text Editor",
        packageName = "com.rhmsoft.edit",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x5D75FE,
        signatures = setOf(
            "b67b7353c0b834c814539220ae707a401d1a1a4747b78a020bcb75ead03c93ce",
        ),
        targets = listOf(
            AppTarget(
                version = "1.12.13",
                versionCode = 286,
                minSdk = 24,
            ),
        ),
    )

    // G Navigation 3.0 (version code 2173), 2.9 (version code 2148), 2.8 (version code 2130), & 2.7 (version code 2106),
    // distributed as APKS bundles with a base APK plus arm64-v8a and density splits.
    val GNAV_COMPATIBILITY = Compatibility(
        name = "G Navigation",
        packageName = GNAV_PACKAGE_NAME,
        description = "Smartwatch navigation & companion.",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1E88E5,
        signatures = setOf(
            "aa43e2978fcc41aa7e6d0714b52e49b2e9b7c7d93b3f374ed3cff72230db8a07",
        ),
        targets = listOf(
            AppTarget(
                version = "3.0",
                versionCode = 2173,
                minSdk = 29,
            ),
            AppTarget(
                version = "2.9",
                versionCode = 2148,
                minSdk = 32,
            ),
            AppTarget(
                version = "2.8",
                versionCode = 2130,
                minSdk = 32,
            ),
            AppTarget(
                version = "2.7",
                versionCode = 2106,
                minSdk = 32,
            ),
        ),
    )

    // NCT 8.5.04 (version code 297), distributed as an XAPK bundle from APKPure
    // (https://apkpure.com/vn/nct-nhaccuatui-nghe-mp3/ht.nct/download) with a
    // base APK plus split APKs. The armeabi-v7a variant supports Android 7.0+
    // (API 24); the arm64-v8a variant requires Android 10+ and ships
    // byte-identical DEX files. All fingerprints were verified against the
    // armeabi-v7a build (base APK SHA-256
    // 01f0164cc8453f29a507c6cf4f0b91da8fcad99c326d2f503659ed8d5cf4d53a).
    val HTNCT_COMPATIBILITY = Compatibility(
        name = "NCT",
        packageName = "ht.nct",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00D3E5,
        signatures = setOf(
            "da5549263c5328a4475da88a0ec4093de484343c4ecde97ee9726dcef75ca60f",
        ),
        targets = listOf(
            AppTarget(
                version = "8.5.04",
                versionCode = 297,
                minSdk = 24,
            ),
        ),
    )

    // Shopee 3.88.15 (version code 38815), distributed as an APKM bundle with
    // a base APK plus ABI, density and locale splits (Android 6.0+). All
    // fingerprints were verified against this exact build (base APK SHA-256
    // 53c2aedd389baccb479b059430e584408bc243da3bc16c03362909bb1e827c57).
    val SHOPEE_COMPATIBILITY = Compatibility(
        name = "Shopee VN",
        packageName = "com.shopee.vn",
        description = "Shopee Vietnam shopping app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFC3810,
        signatures = setOf(
            "621c7b228d3e8f84278a445b228b82a9acfca7e45ef7a0fadb1cada7d87e1a02",
        ),
        targets = listOf(
            AppTarget(
                version = "3.88.15",
                versionCode = 38815,
                minSdk = 23,
            ),
        ),
    )

    // Shopee PH 3.88.15 shares version code and signing certificate with
    // Shopee VN 3.88.15 (APKM bundle: base + config splits; base APK SHA-256
    // 39828293324a6360ca86c50964c3eadc5b7e1ddb797fa59992b0bbcca69c7825).
    val SHOPEE_PH_COMPATIBILITY = Compatibility(
        name = "Shopee PH",
        packageName = "com.shopee.ph",
        description = "Shopee Philippines shopping app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFC5830,
        signatures = setOf(
            "621c7b228d3e8f84278a445b228b82a9acfca7e45ef7a0fadb1cada7d87e1a02",
        ),
        targets = listOf(
            AppTarget(
                version = "3.88.15",
                versionCode = 38815,
                minSdk = 23,
            ),
        ),
    )

    // Azota Student 9.7.3 (version code 125) and 9.7.2 (version code 124),
    // distributed as XAPK bundles with a base APK (azt.azt.apk) plus
    // config.arm64_v8a, config.xxhdpi, config.en and config.vi splits
    // (Android 8.1+). Verified against base APK SHA-256:
    // 9.7.3: 3e6f84fdb9b7297e13012b1cb6996f7a345d5b62a216fe3af0ef21671feb136d
    // 9.7.2: d31b28bfa4f3142a7d3777d6d882a1826dcd43bf737a2ad74ec0b2d87bf92d52
    val AZOTA_COMPATIBILITY = Compatibility(
        name = "Azota Student",
        packageName = "azt.azt",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x2361AE,
        signatures = setOf(
            "5b2c91bbb6d1fa90f754c834cfa35a3baa03ac720100bdcfa18bb44c999034da"
        ),
        targets = listOf(
            AppTarget(
                version = "9.7.3",
                versionCode = 125,
                minSdk = 27,
                description = "Requires Android 8.1+."
            ),
            AppTarget(
                version = "9.7.2",
                versionCode = 124,
                minSdk = 27,
                description = "Requires Android 8.1+."
            )
        )
    )

    // TDTU Student 2.0.21 (version code 52), distributed as an APKS bundle
    // (Android 6.0+).
    val TDTU_COMPATIBILITY = Compatibility(
        name = "TDTU Student",
        packageName = TDTU_PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1D4ED8,
        signatures = setOf(
            "dd7f6b02906960d2e8a6246156b562131377439245ba9f77b1bdae76802825be"
        ),
        targets = listOf(
            AppTarget(
                version = "2.0.21",
                versionCode = 52,
                minSdk = 23
            )
        )
    )
}
