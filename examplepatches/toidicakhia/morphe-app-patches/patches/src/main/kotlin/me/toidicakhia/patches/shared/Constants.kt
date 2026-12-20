package me.toidicakhia.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val LOCKET_PACKAGE_NAME = "com.locket.Locket"
    const val GNAV_PACKAGE_NAME = "com.gnavigation.mobile"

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
                description = "Requires Android 12L+."
            )
        )
    )

    // EZVIZ 7.6.12.1208 (version code 2280), distributed as an APKS bundle
    // (APKCube) with a base APK plus arm64-v8a and ezviz_assets splits
    // (Android 9+). All fingerprints were verified against this exact build
    // (base APK SHA-256
    // 46c061ffccb3af11bae1ca45d80ae6c38be7c70ae0be106ef432d4f2e1393b18).
    val EZVIZ_COMPATIBILITY = Compatibility(
        name = "EZVIZ",
        packageName = "com.ezviz",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFFFFFF,
        targets = listOf(
            AppTarget(
                version = "7.6.12.1208",
                versionCode = 2280,
                minSdk = 28
            )
        )
    )

    // HTTP Sniffer 3.1.1-ad_mob (version code 186), distributed as an APKCube
    // APKS bundle with a base APK plus arm64-v8a/armeabi-v7a and density splits
    // (Android 10+). Since 3.1.x the real dex files are AES-GCM encrypted in
    // assets/aiaso_hardening/payload.bin; the httpmock patches decrypt,
    // patch and re-encrypt them (see httpmock/HardenedPayloadWorkspace.kt). All
    // fingerprints were verified against this exact build (base APK SHA-256
    // 0d8cacdbf5b74663c5377c7147006b478dcc9471c3162035ab31d787eaece74e).
    val HTTPMOCK_COMPATIBILITY = Compatibility(
        name = "HTTP Sniffer",
        packageName = "com.anetcapture.mock",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x673AB7,
        targets = listOf(
            AppTarget(
                version = "3.1.1-ad_mob",
                versionCode = 186,
                minSdk = 29
            )
        )
    )

    // TeraBox 4.31.0 (version code 714), distributed as an XAPK bundle
    // with an arm64-v8a split (Android 6.0+).
    val TERABOX_COMPATIBILITY = Compatibility(
        name = "TeraBox",
        packageName = "com.dubox.drive",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x226DF6,
        signatures = setOf(
            "b75fd2b70084d7e0813b8f74dd74b62ab79b2aa0ce1372331a1841bd88eed993"
        ),
        targets = listOf(
            AppTarget(
                version = "4.31.0",
                versionCode = 714,
                minSdk = 23
            )
        )
    )

    // Universal Copy 8.0.2 (version code 116), distributed as an XAPK.
    // The signing certificate is unchanged and every fingerprint was verified
    // against its base APK (SHA-256
    // c4ed959cd1ceead15d1d8b7174ecb2fec04619d56b8a2bb9d3ed84a867ce6d6b).
    val UNIVERSAL_COPY_COMPATIBILITY = Compatibility(
        name = "Universal Copy",
        packageName = "com.camel.corp.universalcopy",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4B5CBA,
        signatures = setOf(
            "b9e533d4e4bab571fb513666d485fbe32a208c02995208812ab5fcbeb9a085d8"
        ),
        targets = listOf(
            AppTarget(
                version = "8.0.2",
                versionCode = 116,
                minSdk = 32
            )
        )
    )

    // Universal Copy 8.0.2 (version code 116) distributed as an APKM bundle
    // (APKMirror) with a base APK plus arch/density/locale splits. The signing
    // certificate and version code are unchanged from the XAPK build, and the
    // fingerprints were verified against the 8.0.2 base APK (SHA-256
    // c4ed959cd1ceead15d1d8b7174ecb2fec04619d56b8a2bb9d3ed84a867ce6d6b).
    val UNIVERSAL_COPY_APKM_COMPATIBILITY = Compatibility(
        name = "Universal Copy",
        packageName = "com.camel.corp.universalcopy",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4B5CBA,
        signatures = setOf(
            "b9e533d4e4bab571fb513666d485fbe32a208c02995208812ab5fcbeb9a085d8"
        ),
        targets = listOf(
            AppTarget(
                version = "8.0.2",
                versionCode = 116,
                minSdk = 32
            )
        )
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
            "651a068b47d26e1a79ba6fcdae64eab8b512bde27d1ca60e20686cf06c94f227"
        ),
        targets = listOf(
            AppTarget(
                version = "12.12.18",
                versionCode = 260950,
                minSdk = 32
            )
        )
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
            "f7dd2c755cbbdf342b216c453e76e2ffcb34d688e5f91499bec0341648cbcb16"
        ),
        targets = listOf(
            AppTarget(
                version = "2.6.2",
                versionCode = 688,
                minSdk = 27,
                description = "Requires Android 8.1+."
            )
        )
    )

    // WeDJ 1.1.4.5 (version code 1145), distributed as an APKM with arm64-v8a and
    // armeabi-v7a splits (Android 13+).
    val WEDJ_COMPATIBILITY = Compatibility(
        name = "WeDJ",
        packageName = "com.pioneerdj.WeDJ",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x007CFC,
        signatures = setOf(
            "f17221c501b8a3b13a6903419fe9afd62653c5898f6c80be698f9e10ade998c1"
        ),
        targets = listOf(
            AppTarget(
                version = "1.1.4.5",
                versionCode = 1145,
                minSdk = 33,
                description = "Requires Android 13+."
            )
        )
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
                minSdk = 32
            )
        )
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
            "61888656933fe13e5479b6013bee04b9dd99593b179e0c0f02d5f6c08f0940c2"
        ),
        targets = listOf(
            AppTarget(
                version = "7.7.8.345",
                versionCode = 20261210,
                minSdk = 32
            )
        )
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
            "61888656933fe13e5479b6013bee04b9dd99593b179e0c0f02d5f6c08f0940c2"
        ),
        targets = listOf(
            AppTarget(
                version = "7.7.8.345",
                versionCode = 20261210,
                minSdk = 24
            )
        )
    )

    // WiFi Master 5.6.7 (version code 2611201), distributed as an APKM
    // bundle with a base APK plus arm64-v8a/armeabi-v7a, density and locale
    // splits (Android 6.0+).
    val WIFIMASTER_COMPATIBILITY = Compatibility(
        name = "WiFi Master",
        packageName = "com.halo.wifikey.wifilocating",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x30A0FC,
        signatures = setOf(
            "5ee87ad2883465b0b3f27e9f08d6ceb5aea0400004027475a552d20c9cb563af"
        ),
        targets = listOf(
            AppTarget(
                version = "5.6.7",
                versionCode = 2611201,
                minSdk = 23
            )
        )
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
                minSdk = 24
            )
        )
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
            "bc4474ff6fc461207f02a711092d7eb0d3f92adfb08775394b4fb615b0263ad4"
        ),
        targets = listOf(
            AppTarget(
                version = "1.0.12",
                versionCode = 900,
                minSdk = 24
            )
        )
    )

    // Claude 1.261217.19 (version code 26121719), distributed as an XAPK
    // split bundle with a base APK plus arm64-v8a and locale/density splits
    // (Android 8.0+). All fingerprints were verified against this exact build
    // (base APK SHA-256
    // e8c73c156ac839671a11c21516b8f279e745413c7e151c813c08f6493cf844c1).
    // Signing certificate is unchanged.
    val CLAUDE_COMPATIBILITY = Compatibility(
        name = "Claude",
        packageName = "com.anthropic.claude",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xD97757,
        signatures = setOf(
            "305a1e8a432e5ec0c612b2465359c3b88e3c95d6253599ac6088562b818b64a0"
        ),
        targets = listOf(
            AppTarget(
                version = "1.261217.19",
                versionCode = 26121719,
                minSdk = 26
            )
        )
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
            "b67b7353c0b834c814539220ae707a401d1a1a4747b78a020bcb75ead03c93ce"
        ),
        targets = listOf(
            AppTarget(
                version = "1.12.13",
                versionCode = 286,
                minSdk = 24
            )
        )
    )

    // G Navigation 2.9 (version code 2148), 2.8 (version code 2130), & 2.7 (version code 2106),
    // distributed as APKS bundles with a base APK plus arm64-v8a and xxxhdpi splits (Android 12L+).
    val GNAV_COMPATIBILITY = Compatibility(
        name = "G Navigation",
        packageName = GNAV_PACKAGE_NAME,
        description = "Smartwatch navigation & companion.",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1E88E5,
        signatures = setOf(
            "aa43e2978fcc41aa7e6d0714b52e49b2e9b7c7d93b3f374ed3cff72230db8a07"
        ),
        targets = listOf(
            AppTarget(
                version = "2.9",
                versionCode = 2148,
                minSdk = 32
            ),
            AppTarget(
                version = "2.8",
                versionCode = 2130,
                minSdk = 32
            ),
            AppTarget(
                version = "2.7",
                versionCode = 2106,
                minSdk = 32
            )
        )
    )

    // NCT 8.5.04 (version code 297), distributed as an XAPK bundle with a base
    // APK plus split APKs (Android 10+). All fingerprints were verified
    // against this exact build (base APK SHA-256
    // 2e1d1c0f0303c1357ac19a76cb7e39f026fce9f0f73d4163c142c4739e2082ad).
    val HTNCT_COMPATIBILITY = Compatibility(
        name = "NCT",
        packageName = "ht.nct",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00D3E5,
        signatures = setOf(
            "da5549263c5328a4475da88a0ec4093de484343c4ecde97ee9726dcef75ca60f"
        ),
        targets = listOf(
            AppTarget(
                version = "8.5.04",
                versionCode = 297,
                minSdk = 29
            )
        )
    )
}
