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

    // EZVIZ 7.6.13.1224 (version code 2336), 7.6.12.1208 (version code 2280)
    // and 7.6.11.1125 (version code 2236), distributed as APKS bundles
    // (APKCube) with a base APK plus arm64-v8a and ezviz_assets splits
    // (Android 9+). All fingerprints were verified against the 7.6.13.1224
    // build (base APK SHA-256
    // eec744a4bc3518b270fa2fa3b294a311867562f8529920c193b7dc9c23ba74a3)
    // and match the 7.6.12.1208 and 7.6.11.1125 builds unchanged.
    val EZVIZ_COMPATIBILITY = Compatibility(
        name = "EZVIZ",
        packageName = "com.ezviz",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFFFFFF,
        targets = listOf(
            AppTarget(
                version = "7.6.13.1224",
                versionCode = 2336,
                minSdk = 28,
            ),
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

    // HTTP Sniffer 3.1.3-ad_mob (version code 188), distributed as an APKCube
    // APKS bundle with a base APK plus arm64-v8a and density splits
    // (Android 10+). Since 3.1.x the real dex files are AES-GCM encrypted in
    // assets/aiaso_hardening/payload.bin; the httpmock patches decrypt,
    // patch and re-encrypt them (see httpmock/HardenedPayloadWorkspace.kt). All
    // fingerprints were verified against this exact build (base APK SHA-256
    // 53f3a1b54d9cd140688399c9755bfb1c38a9af38240479ea21f542447b1ecacd).
    val HTTPMOCK_COMPATIBILITY = Compatibility(
        name = "HTTP Sniffer",
        packageName = "com.anetcapture.mock",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x673AB7,
        targets = listOf(
            AppTarget(
                version = "3.1.3-ad_mob",
                versionCode = 188,
                minSdk = 29,
            ),
        ),
    )

    // TeraBox 4.32.5 (version code 716), distributed as an APKS split bundle
    // with arm64-v8a, en and xxhdpi splits (Android 6.0+). The signing
    // certificate is unchanged; every fingerprint was verified against its
    // base APK (SHA-256
    // 78cef3ecb7c86ea885e5d4ac09de40a5ad27b3cbbfda9676a7aca970a11e5d5c).
    val TERABOX_COMPATIBILITY = Compatibility(
        name = "TeraBox",
        packageName = "com.dubox.drive",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x226DF6,
        signatures = setOf(
            "b75fd2b70084d7e0813b8f74dd74b62ab79b2aa0ce1372331a1841bd88eed993",
        ),
        targets = listOf(
            AppTarget(
                version = "4.32.5",
                versionCode = 716,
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

    // VTVGo 13.01.01 (version code 270101), distributed as XAPK/APKM bundles
    // with arm64-v8a, armeabi-v7a and x86_64 splits (Android 12L+). Obfuscated
    // class names are unchanged from 12.12.27, so the fingerprints target the
    // same names (base APK SHA-256
    // c486edb9f0afe667cebd431b51d121e5a7349ef3c052f27552db78d8db982c63);
    // the signing certificate is unchanged, and BetterPlayer's redesigned
    // setTrackParameters (now .locals 0) is handled by the video-quality patch.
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
                version = "13.01.01",
                versionCode = 270101,
                minSdk = 32,
            ),
        ),
    )

    // VTV Go for Smart TV 13.01.01 (version code 270101), distributed as APKM
    // bundles with base APK + ABI/density splits. The universal Android 6.0+
    // (minSdk 23), Play TV armeabi-v7a Android 10+ (minSdk 29) and arm64
    // Android 12L+ (minSdk 32) variants share byte-identical DEX files
    // (classes.dex f9eeae203f8e52aa9460ee2b81b6ea8905af73c0668fd7a13d974ccfab37ee7d,
    // classes2.dex 768bf642e57db5ab0839fbd16fa8121edf61fa76f8eb68860b7c7b11ae4f74a1,
    // classes3.dex 7fe8df6db00b7a9faaca13873d8f4965914a0c94d5d488e3c00f04786d94c410).
    // Fingerprints were verified against all three base APKs; the signing
    // certificate is the same one used by VTVGo. Like Universal Copy's APKM
    // entry, minSdk is pinned to the lowest bundle (universal Android 6.0+) so
    // every API level that has an installable variant is offered the version.
    val VTVGOTV_COMPATIBILITY = Compatibility(
        name = "VTV Go for Smart TV",
        packageName = "vn.vtv.vtvgotv",
        apkFileType = ApkFileType.APKM,
        formFactor = FormFactor.TV,
        appIconColor = 0xF42020,
        signatures = setOf(
            "651a068b47d26e1a79ba6fcdae64eab8b512bde27d1ca60e20686cf06c94f227",
        ),
        targets = listOf(
            AppTarget(
                version = "13.01.01",
                versionCode = 270101,
                minSdk = 23,
            ),
        ),
    )

    // Locket Widget 2.6.2 (version code 688), distributed as an APKM bundle
    // with a base APK plus ABI/locale/density splits (Android 8.1+, SDK 27). Verified DEX MD5s: classes.dex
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

    // Proxyman 1.36.0 (version code 77), distributed as an XAPK with a base APK
    // plus config.arm64_v8a, config.en, config.vi and config.xxhdpi splits
    // (Android 12L+). Version 1.36.0 remaps the R8-obfuscated UI classes, so the
    // fingerprints and patch targets were refreshed against this build (base APK
    // SHA-256
    // 065f9ec8f0a675cdbfa96c9cd85cbbad94ab5d98f9e794a770efa47983dc566b;
    // signing certificate SHA-256
    // a4df951c3df60683024f119851ff4a93bd3572f45c7f873c18aa2de35a39038c
    // unchanged).
    val PROXYMAN_COMPATIBILITY = Compatibility(
        name = "Proxyman",
        packageName = "com.proxyman.proxymanandroid",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4F46E5,
        targets = listOf(
            AppTarget(
                version = "1.36.0",
                versionCode = 77,
                minSdk = 32,
            ),
        ),
    )

    // Scientific Calculator 991+ (CalcES) 7.8.4.99 (version code 20261229),
    // distributed as an XAPK with config.arm64_v8a and config.xxhdpi splits
    // (Android 10+, API 29). It ships the VM-based PairIP variant, whose
    // signature check expects this signing certificate (Play base APK SHA-256
    // 9db8558db50621cfeaa8c0eae011376387a5348b9ee2d5cb7438af1599a3928d;
    // APKPure publishes the same build as a minSdk 29 XAPK, base APK SHA-256
    // 4f61e568e232f19a001e205b01d61f479632e4f610181718652227f9f6a75554, and
    // Google Play ships a minSdk 32 variant of the same version). No 7.8.4.99
    // build supports Android 7.0-9: the newest minSdk 24 release is 7.4.7.69.
    // minSdk 29 is the floor of the version as published by the vendor.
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
                version = "7.8.4.99",
                versionCode = 20261229,
                minSdk = 29,
            ),
        ),
    )

    // Same 7.8.4.99 build distributed as an APKS split bundle (APKCube) for
    // Android 10+ (API 29; the APKCube listing states "for Android 10 and
    // up"). The dex code and signing certificate are identical to the XAPK
    // build; only the native library split and the base manifest minSdk differ.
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
                version = "7.8.4.99",
                versionCode = 20261229,
                minSdk = 29,
            ),
        ),
    )

    // WiFi Master 5.6.11 (version code 2612311), distributed as an XAPK from
    // APKPure with a base APK plus arm64-v8a, density and locale splits
    // (Android 6.0+). All fingerprints were verified against this exact build
    // (base APK SHA-256
    // c8a678586fb09e00992fed4679c3e1a70db8f331878e41d27d3ae41efe61b183; XAPK
    // SHA-256 16ac33906ebe51069226166256086c94b7f094fd97427dd3ceced57b75b54664).
    val WIFIMASTER_COMPATIBILITY = Compatibility(
        name = "WiFi Master",
        packageName = "com.halo.wifikey.wifilocating",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x30A0FC,
        signatures = setOf(
            "5ee87ad2883465b0b3f27e9f08d6ceb5aea0400004027475a552d20c9cb563af",
        ),
        targets = listOf(
            AppTarget(
                version = "5.6.11",
                versionCode = 2612311,
                minSdk = 23,
            ),
        ),
    )

    // WiFi Map 8.6.83 (version code 9510), distributed as an XAPK with a base
    // APK plus config.arm64_v8a and config.xxhdpi splits (Android 9.0+, API 28).
    // Protected by DexProtector: the app code lives in assets/assets.dat and the
    // runtime binds its master key to the APK signing block, classes*.dex prefixes
    // and libdp image, so repacked builds need the native bypass patch. All
    // fingerprints were verified against this exact build (base APK SHA-256
    // bed30404b87ca000ff856b70f627e56e96f038ab4b9b34a975d8db3802dc739f).
    val WIFIMAP_COMPATIBILITY = Compatibility(
        name = "WiFi Map",
        packageName = "io.wifimap.wifimap",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x477EFC,
        signatures = setOf(
            "8adafcc95451733230781b8664365407e2b464d6534d48874206ed5f3ee15a67",
        ),
        targets = listOf(
            AppTarget(
                version = "8.6.83",
                versionCode = 9510,
                minSdk = 28,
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

    // Claude 1.261231.19 (version code 26123119), distributed as an APKS
    // split bundle (APKCube) and as an XAPK (APKPure), each with a base APK
    // plus arm64-v8a and density splits (Android 8.0+). The APKPure XAPK and
    // Play split base APKs carry byte-identical DEX files; all fingerprints
    // were verified against them (APKPure XAPK base APK SHA-256
    // 9c84fe2cc5fd123e11c3dc4ca334e49521b1c56119ca12b8af7fce4b9a9c0f11,
    // Play base APK SHA-256
    // 589d3e449f478164d5c0470e08d97df4e6260974fdc4d0c3962e5cc83fabed1b).
    // Signing certificate is unchanged.
    val CLAUDE_COMPATIBILITY = Compatibility(
        name = "Claude",
        packageName = "com.anthropic.claude",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xD97757,
        signatures = setOf(
            "305a1e8a432e5ec0c612b2465359c3b88e3c95d6253599ac6088562b818b64a0",
        ),
        targets = listOf(
            AppTarget(
                version = "1.261231.19",
                versionCode = 26123119,
                minSdk = 26,
            ),
        ),
    )

    // Same 1.261231.19 build distributed as an APKPure XAPK. The DEX files
    // are byte-identical to the APKS/Play builds above, so it shares every
    // fingerprint and the signature hash.
    val CLAUDE_XAPK_COMPATIBILITY = Compatibility(
        name = "Claude",
        packageName = "com.anthropic.claude",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xD97757,
        signatures = setOf(
            "305a1e8a432e5ec0c612b2465359c3b88e3c95d6253599ac6088562b818b64a0",
        ),
        targets = listOf(
            AppTarget(
                version = "1.261231.19",
                versionCode = 26123119,
                minSdk = 26,
            ),
        ),
    )

    // QuickEdit Text Editor 1.12.14 (version code 288), distributed as an XAPK
    // bundle from APKPure with a base APK plus arm64-v8a split (Android 7.0+).
    // The signing certificate is unchanged from the Play build and every
    // fingerprint was verified against this exact build (base APK SHA-256
    // d91deeb19776f191e3744fa8b309b227f93c36f080553a8191a162407fce4d75).
    // The app has no in-app purchase: the ad-free build is a separate paid
    // package (com.rhmsoft.edit.pro).
    val QUICKEDIT_COMPATIBILITY = Compatibility(
        name = "QuickEdit Text Editor",
        packageName = "com.rhmsoft.edit",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x5D75FE,
        signatures = setOf(
            "b67b7353c0b834c814539220ae707a401d1a1a4747b78a020bcb75ead03c93ce",
        ),
        targets = listOf(
            AppTarget(
                version = "1.12.14",
                versionCode = 288,
                minSdk = 24,
            ),
        ),
    )

    // G Navigation 3.3 (version code 2236), distributed as an XAPK bundle with a
    // base APK plus arm64-v8a, locale and xxhdpi splits. APKPure publishes a
    // minSdk 29 XAPK (base APK SHA-256
    // 938c1d26522ff02285c3109eeee72b47c00836639a88b846940be71ad299c4a0) and
    // Google Play ships a minSdk 32 variant of the same build (base APK SHA-256
    // a4dbc3f8fcf7689eab5b82e252240db9b6f9b194e9db3a6c88db296a18e58093); the
    // dex and resource files are byte-identical. minSdk is pinned to the 29
    // floor published by APKPure. Signing certificate is unchanged.
    val GNAV_COMPATIBILITY = Compatibility(
        name = "G Navigation",
        packageName = GNAV_PACKAGE_NAME,
        description = "Smartwatch navigation & companion.",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1E88E5,
        signatures = setOf(
            "aa43e2978fcc41aa7e6d0714b52e49b2e9b7c7d93b3f374ed3cff72230db8a07",
        ),
        targets = listOf(
            AppTarget(
                version = "3.3",
                versionCode = 2236,
                minSdk = 29,
            ),
        ),
    )

    // NCT 8.5.06 (version code 299), distributed as an XAPK bundle from APKPure
    // (https://apkpure.com/vn/nct-nhaccuatui-nghe-mp3/ht.nct/download) with a
    // base APK plus arm64-v8a and xxhdpi splits (Android 10+, API 29). All
    // fingerprints were verified against this build (APKPure XAPK arm64-v8a
    // base APK SHA-256
    // cb1688f16ce39eb8bf9ac38f995a8d8c1eb2453dfca5a324994440a080ef4bf7; XAPK
    // SHA-256 d29b1cc31d61b774877288ae195cfb5697cda731a38644049b675b86c5add96c).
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
                version = "8.5.06",
                versionCode = 299,
                minSdk = 29,
            ),
        ),
    )

    // Shopee 3.88.18 (version code 38818), distributed as an APKM bundle with
    // a base APK plus ABI, density and locale splits (Android 6.0+). All
    // fingerprints were verified against this exact build (base APK SHA-256
    // d5b5ddb4e3a9e100fd96e442837554a793a26e63df11305e76a2ae0b839d1081).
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
                version = "3.88.18",
                versionCode = 38818,
                minSdk = 23,
            ),
        ),
    )

    // Shopee PH 3.88.18 shares version code and signing certificate with
    // Shopee VN 3.88.18 (APKM bundle: base + config splits; base APK SHA-256
    // 44b99fe38701c4f631d9694e7e0ac9a51de8f7728c8fef61a78cd3dbe349f3d0).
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
                version = "3.88.18",
                versionCode = 38818,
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

    // TV360 6.7.4 (version code 692), distributed as an APKM bundle with a
    // base APK plus arm64-v8a and density splits (Android 7.0+). Protected by
    // PairIP 2.x (com.pairip.* classes, libpairipcore.so and 20 VM bridge
    // classes in the encrypted startup asset). All fingerprints were verified
    // against this exact build (base APK SHA-256
    // 6befa8e503da347ccae52e8c9fbc31fecb50262ab62d749c9325b61e53d71ab4).
    val TV360_COMPATIBILITY = Compatibility(
        name = "TV360",
        packageName = "com.viettel.tv360",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE30613,
        signatures = setOf(
            "eec4a1c85ff09df4201b883837d4a8581ea1e6030b7cd3f1f2a28ffbf590357b"
        ),
        targets = listOf(
            AppTarget(
                version = "6.7.4",
                versionCode = 692,
                minSdk = 24,
                description = "Requires Android 7.0+."
            )
        )
    )

    // TV360 SmartTV 6.5 (version code 653), distributed as an APKM bundle with a
    // base APK plus arm64-v8a/armeabi-v7a and density splits (Android 6.0+,
    // Android TV/leanback). All fingerprints were verified against this exact
    // build (base APK SHA-256
    // 7fe1006e3732d7cb44cf689fe1ab73ae4cdeafd0cce2eec51ea8ee02c6d00344).
    val TV360_SMARTTV_COMPATIBILITY = Compatibility(
        name = "TV360 SmartTV",
        packageName = "com.viettel.tv360.tv",
        apkFileType = ApkFileType.APKM,
        formFactor = FormFactor.TV,
        appIconColor = 0xEC2C28,
        signatures = setOf(
            "7bba67a2808917665408a339cd2f06c00194a5f3f4164208959737c93e5d764e"
        ),
        targets = listOf(
            AppTarget(
                version = "6.5",
                versionCode = 653,
                minSdk = 23,
                description = "Requires Android 6.0+."
            )
        )
    )

    // T2S: Text to Voice/Read Aloud 13.2.5 (version code 1326), distributed as a
    // universal APK containing all four ABIs (Android 6.0+). All fingerprints
    // were verified against this exact build (APK SHA-256
    // 872efa880f83e128d06cc282034969698e5ac8bb3f2c19e2f355c3ec471e0dfe;
    // signing certificate SHA-256
    // 41f8d92862b86dfa22950f77de5dfe95692ff48186b4956786d434a8169f655d).
    val T2S_COMPATIBILITY = Compatibility(
        name = "T2S: Text to Voice/Read Aloud",
        packageName = "hesoft.T2S",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x35AE6A,
        signatures = setOf(
            "41f8d92862b86dfa22950f77de5dfe95692ff48186b4956786d434a8169f655d"
        ),
        targets = listOf(
            AppTarget(
                version = "13.2.5",
                versionCode = 1326,
                minSdk = 23
            )
        )
    )

    // Zalo 26.12.02.r1 (version code 261202911), distributed as an XAPK
    // (APKPure) and APKS split bundle (APKMirror) with a base APK plus ABI
    // and density splits (Android 7.0+). The native anti-tamper lives in
    // libnative_utils.so inside the ABI split; the base APKs are byte-identical
    // across the Play arm64/armv7/x86_64 bundles except for the manifest minSdk
    // (24 armv7, 29 x86_64, 32 arm64) and split selection, with all seven DEX
    // files byte-identical. minSdk is pinned to the 24 floor so every API
    // level that has an installable variant is offered the version, like
    // VTV Go for Smart TV. Fingerprints were verified against the Google Play
    // builds: arm64 base APK SHA-256
    // 7c22679288595be38bd229d94db8d84194d751ccdd80f19f044d2d140c9a79c9,
    // armv7 base APK SHA-256
    // 930fafa43b10ca743919fdfb74fa6108062beb6b8dffa1cab6c5250f83a6a0cf.
    // Signing certificate SHA-256
    // d86efe151e09bf4ca8440cb3bfa0a81be2544f70c78587daf0266dfca2fa25df.
    val ZALO_COMPATIBILITY = Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Vietnamese messaging and calling app.",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0068FF,
        signatures = setOf(
            "d86efe151e09bf4ca8440cb3bfa0a81be2544f70c78587daf0266dfca2fa25df",
        ),
        targets = listOf(
            AppTarget(
                version = "26.12.02.r1",
                versionCode = 261202911,
                minSdk = 24,
            ),
        ),
    )

    val ZALO_APKS_COMPATIBILITY = Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Vietnamese messaging and calling app.",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0068FF,
        signatures = setOf(
            "d86efe151e09bf4ca8440cb3bfa0a81be2544f70c78587daf0266dfca2fa25df",
        ),
        targets = listOf(
            AppTarget(
                version = "26.12.02.r1",
                versionCode = 261202911,
                minSdk = 24,
            ),
        ),
    )

    // Chess DNA 1.0.21 (version code 22), distributed as a Google Play split
    // bundle (base APK plus config.arm64_v8a/x86_64, config.en/vi and
    // config.xxhdpi splits; Android 7.0+). The base APK is byte-identical
    // across the Play arm64 and x86_64 bundles (base APK SHA-256
    // 4e9d26aee1490e8d1519daf35cbb94f48f2a40dcb29a7b9ff7fe4a05939568d2).
    // The app is a Flutter WebView shell whose business logic lives in the
    // remote chessdna.app web bundle, so the core patches cover PairIP 1.x,
    // Firebase Analytics, AD_ID permissions and TLS inspection support.
    // Signing certificate SHA-256
    // edb96b87a18f2f949266772e2375b34f2594c630470e209f0a465486d825962f.
    val CHESSDNA_COMPATIBILITY = Compatibility(
        name = "Chess DNA",
        packageName = "com.base69a04516fd2be6e9fdd5fbde.app",
        description = "AI chess coach and game analysis app.",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4ADE80,
        signatures = setOf(
            "edb96b87a18f2f949266772e2375b34f2594c630470e209f0a465486d825962f",
        ),
        targets = listOf(
            AppTarget(
                version = "1.0.21",
                versionCode = 22,
                minSdk = 24,
            ),
        ),
    )

    val CHESSDNA_APKS_COMPATIBILITY = Compatibility(
        name = "Chess DNA",
        packageName = "com.base69a04516fd2be6e9fdd5fbde.app",
        description = "AI chess coach and game analysis app.",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x4ADE80,
        signatures = setOf(
            "edb96b87a18f2f949266772e2375b34f2594c630470e209f0a465486d825962f",
        ),
        targets = listOf(
            AppTarget(
                version = "1.0.21",
                versionCode = 22,
                minSdk = 24,
            ),
        ),
    )
}
