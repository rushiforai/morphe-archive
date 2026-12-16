package me.toidicakhia.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val LOCKET_PACKAGE_NAME = "com.locket.Locket"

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

    // EZVIZ 7.6.11.1125 (version code 2236), distributed as an XAPK.
    val EZVIZ_COMPATIBILITY = Compatibility(
        name = "EZVIZ",
        packageName = "com.ezviz",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFFFFFF,
        targets = listOf(
            AppTarget(
                version = "7.6.11.1125",
                versionCode = 2236,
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

    // TeraBox 4.30.0 (version code 712), distributed as an APKCube/APKM bundle
    // with an arm64-v8a split (Android 6.0+).
    val TERABOX_COMPATIBILITY = Compatibility(
        name = "TeraBox",
        packageName = "com.dubox.drive",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x226DF6,
        signatures = setOf(
            "b75fd2b70084d7e0813b8f74dd74b62ab79b2aa0ce1372331a1841bd88eed993"
        ),
        targets = listOf(
            AppTarget(
                version = "4.30.0",
                versionCode = 712,
                minSdk = 23
            )
        )
    )

    // Universal Copy 7.2.3 (version code 111), distributed as an XAPK.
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
                version = "7.2.3",
                versionCode = 111,
                minSdk = 32
            )
        )
    )

    // Universal Copy 7.2.3 distributed as an APKM bundle (APKMirror,
    // Android 12L+) with a base APK plus
    // arch/density/locale splits. This build carries version code 110 instead
    // of the XAPK's 111, but the signing certificate is unchanged and every
    // fingerprint was verified against its base APK (SHA-256
    // 6f715dfe5119a3a9f24c1fb0813dc5078360e8b61c83ee439945eef1dabc3dcc).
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
                version = "7.2.3",
                versionCode = 110,
                minSdk = 32
            )
        )
    )

    // VTVGo 12.12.10 (version code 260946), distributed as XAPK/APKM bundles with
    // arm64-v8a, armeabi-v7a and x86_64 splits (Android 12L+).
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
                version = "12.12.10",
                versionCode = 260946,
                minSdk = 32
            )
        )
    )

    // Locket Widget 2.5.1 (version code 680), distributed as an APKM bundle
    // with a base APK plus ABI/locale/density splits. APKMirror publishes
    // three variants of this build: universal Android 12L+ (API 32,
    // 120-480dpi), universal Android 8.1+ (API 27, 480-640dpi) and arm64-v8a
    // Android 10+ (API 29, 480-640dpi). All three base APKs carry byte-identical
    // DEX code (verified by MD5: classes.dex
    // 6b43cba9e332178d11f10b58d79c70a8, classes2.dex
    // aac1825a537cc13b3238057427b2b731, classes3.dex
    // 2d72b508d1609714076859c3282915ed; base APK SHA-256 of the Android 8.1+
    // variant c950c8524a3a8350c64557f5693549c63dc6e6e0d328f342da365bbce519e4e6);
    // only the manifest minSdk and density resources differ, and the signing
    // certificate is unchanged, so a single target covers all of them: every
    // fingerprint was verified against all three APKM bundles
    // (…_4arch_6dpi_…_bc20880cfff8f157102ec8fb1adcde6c11bba1cb193fccbbf6c4ad2e02ad5b76…,
    // …_4arch_2dpi_…_534c2dec96eb731c5c309f057b6cc2b258836cbd464d393340568122bdd2010f… and
    // …_1arch_2dpi_…_792efcb1df4e8ab21fc206fbc884d8910b66f5018663c3d167f009a188d4c0e3…).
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
                version = "2.5.1",
                versionCode = 680,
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

    // Proxyman 1.33.0 (version code 70), distributed as an XAPK with a base APK
    // plus config.arm64_v8a, config.en, config.fr and config.xxhdpi splits
    // (Android 12L+).
    val PROXYMAN_COMPATIBILITY = Compatibility(
        name = "Proxyman",
        packageName = "com.proxyman.proxymanandroid",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4F46E5,
        targets = listOf(
            AppTarget(
                version = "1.33.0",
                versionCode = 70,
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

    // Claude 1.261211.51 (version code 26121151), distributed as an APKS
    // bundle with a base APK plus arm64-v8a and locale/density splits
    // (Android 10+). All fingerprints were verified against this exact build
    // (base APK SHA-256
    // b266fa923873989e87b0141e1c252b294de9988af7d69febbfe83a7be30687e4).
    val CLAUDE_COMPATIBILITY = Compatibility(
        name = "Claude",
        packageName = "com.anthropic.claude",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xD97757,
        signatures = setOf(
            "305a1e8a432e5ec0c612b2465359c3b88e3c95d6253599ac6088562b818b64a0"
        ),
        targets = listOf(
            AppTarget(
                version = "1.261211.51",
                versionCode = 26121151,
                minSdk = 29
            )
        )
    )
}
