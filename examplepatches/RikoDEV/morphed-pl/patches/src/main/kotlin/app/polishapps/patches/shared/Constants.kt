package app.polishapps.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    const val YANOSIK_26_8_1 = "26.8.1"
    const val YANOSIK_26_9_0 = "26.9.0"
    const val YANOSIK_26_10_0 = "26.10.0"
    const val YANOSIK_26_11_0 = "26.11.0"

    private val TARGET_26_8_1 = AppTarget(
        version = YANOSIK_26_8_1,
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 6001507, SupportedAbi.ARMEABI_V7A to 6001507),
    )
    private val TARGET_26_9_0 = AppTarget(
        version = YANOSIK_26_9_0,
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 6001512),
    )
    private val TARGET_26_10_0 = AppTarget(
        version = YANOSIK_26_10_0,
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 6012223),
    )

    private val TARGET_26_11_0 = AppTarget(
        version = YANOSIK_26_11_0,
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 6012229),
    )

    private fun yanosik(vararg targets: AppTarget) = Compatibility(
        name = "Yanosik",
        packageName = "pl.neptis.yanosik.mobi.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xD4443C,
        targets = targets.toList(),
    )

    /**
     * Yanosik is distributed by APKMirror as an APKM bundle.
     *
     * Targets are pinned to exact version codes because the obfuscated class names the patches rely
     * on (gbf, kbb, fz1, ...) change between releases. Each patch keeps its targets per version, see
     * [targetsFor].
     */
    val COMPATIBILITY_YANOSIK = yanosik(TARGET_26_8_1, TARGET_26_9_0, TARGET_26_10_0, TARGET_26_11_0)

    /** For patches written against 26.11.0 only. */
    val COMPATIBILITY_YANOSIK_26_11_0 = yanosik(TARGET_26_11_0)

    /** For patches that have not been ported past 26.9.0. */
    val COMPATIBILITY_YANOSIK_26_9_0 = yanosik(TARGET_26_9_0)

    const val MOJ_ORANGE_5_153_0 = "5.153.0.87591"

    val COMPATIBILITY_MOJ_ORANGE = Compatibility(
        name = "Mój Orange",
        packageName = "pl.orange.mojeorange",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFF7900,
        targets = listOf(AppTarget(version = MOJ_ORANGE_5_153_0, versionCode = 87591)),
    )

    const val INPOST_4_23_1 = "4.23.1"
    const val INPOST_4_24_0 = "4.24.0"
    const val INPOST_4_25_0 = "4.25.0"

    val COMPATIBILITY_INPOST = Compatibility(
        name = "InPost Mobile",
        packageName = "pl.inpost.inmobile",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFCD00,
        targets = listOf(
            AppTarget(version = INPOST_4_23_1, versionCode = 42301000),
            AppTarget(version = INPOST_4_24_0, versionCode = 42400002),
            AppTarget(version = INPOST_4_25_0, versionCode = 42500001),
        ),
    )

    const val ZABKA_4_50_0 = "4.50.0"
    const val ZABKA_4_51_2 = "4.51.2"
    const val ZABKA_4_52_1 = "4.52.1"
    const val ZABKA_4_53_2 = "4.53.2"

    val COMPATIBILITY_ZABKA = Compatibility(
        name = "Żappka",
        packageName = "pl.zabka.apb2c",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x08A848,
        targets = listOf(
            AppTarget(version = ZABKA_4_50_0, versionCode = 60310),
            AppTarget(version = ZABKA_4_51_2, versionCode = 60768),
            AppTarget(version = ZABKA_4_52_1, versionCode = 61033),
            AppTarget(version = ZABKA_4_53_2, versionCode = 61791),
        ),
    )

    /** For Żappka patches written against the 4.51.2 home feed, which older builds do not have. */
    val COMPATIBILITY_ZABKA_HOME = Compatibility(
        name = "Żappka",
        packageName = "pl.zabka.apb2c",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x08A848,
        targets = listOf(
            AppTarget(version = ZABKA_4_51_2, versionCode = 60768),
            AppTarget(version = ZABKA_4_52_1, versionCode = 61033),
            AppTarget(version = ZABKA_4_53_2, versionCode = 61791),
        ),
    )

    const val LIDL_PLUS_17_13_6 = "17.13.6"
    const val LIDL_PLUS_17_14_6 = "17.14.6"
    const val LIDL_PLUS_17_14_7 = "17.14.7"
    const val LIDL_PLUS_17_14_21 = "17.14.21"
    const val LIDL_PLUS_17_14_23 = "17.14.23"
    const val LIDL_PLUS_17_14_24 = "17.14.24"
    const val LIDL_PLUS_17_14_25 = "17.14.25"

    /**
     * Lidl Plus is a single APK from APKMirror (arm64-v8a, nodpi). The patches pin obfuscated names
     * of the coupon list screen, so only this exact build is listed.
     */
    val COMPATIBILITY_LIDL_PLUS = Compatibility(
        name = "Lidl Plus",
        packageName = "com.lidl.eci.lidlplus",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0050AA,
        targets = listOf(
            AppTarget(
                version = LIDL_PLUS_17_13_6,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1470410212),
            ),
            AppTarget(
                version = LIDL_PLUS_17_14_6,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1470410272),
            ),
            AppTarget(
                version = LIDL_PLUS_17_14_7,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1470410282),
            ),
            AppTarget(
                version = LIDL_PLUS_17_14_21,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1470410422),
            ),
            AppTarget(
                version = LIDL_PLUS_17_14_23,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1470410442),
            ),
            AppTarget(
                version = LIDL_PLUS_17_14_24,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1470410452),
            ),
            AppTarget(
                version = LIDL_PLUS_17_14_25,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1470410462),
            ),
        ),
    )

    const val METEO_ICM_4_2_8 = "4.2.8"
    const val METEO_ICM_4_2_10 = "4.2.10"
    const val METEO_ICM_4_2_13 = "4.2.13"

    /** Flutter app, split bundle (base + arm64 + language + density). The ad glue classes keep R8 names, see the patches. */
    val COMPATIBILITY_METEO_ICM = Compatibility(
        name = "Meteo ICM",
        packageName = "pl.janpogocki.icm.pogoda",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x145097,
        targets = listOf(
            AppTarget(version = METEO_ICM_4_2_8, versionCode = 160),
            AppTarget(version = METEO_ICM_4_2_10, versionCode = 162),
            AppTarget(version = METEO_ICM_4_2_13, versionCode = 165),
        ),
    )

    const val OLX_5_188_3 = "5.188.3"
    const val OLX_5_189_0 = "5.189.0"
    const val OLX_5_190_0 = "5.190.0"
    const val OLX_5_191_4 = "5.191.4"

    /**
     * OLX is a native Kotlin app with Flutter screens, distributed by APKMirror as an APKM bundle
     * (base + arm64 + density splits). The patches anchor on SDK class names that R8 keeps (Baxter,
     * Ninja, Braze, Gemius, google_mobile_ads), and on one literal URL in `libapp.so`.
     */
    val COMPATIBILITY_OLX = Compatibility(
        name = "OLX",
        packageName = "pl.tablica",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x23E5DB,
        targets = listOf(
            AppTarget(
                version = OLX_5_188_3,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 8453),
            ),
            AppTarget(
                version = OLX_5_189_0,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 8475),
            ),
            AppTarget(
                version = OLX_5_190_0,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 8500),
            ),
            AppTarget(
                version = OLX_5_191_4,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 8529),
            ),
        ),
    )

    const val OPEN_FM_4_5_1 = "4.5.1"

    /**
     * Open FM is a WebView shell around open.fm with a native player for Android Auto, distributed as a
     * single universal APK. The patches find their targets by strings and platform calls.
     */
    val COMPATIBILITY_OPEN_FM = Compatibility(
        name = "Open FM",
        packageName = "pl.wp.android.openfm",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE8112D,
        targets = listOf(AppTarget(version = OPEN_FM_4_5_1, versionCode = 2013813133)),
    )

    const val WP_POCZTA_6_1_1 = "6.1.1"

    /**
     * WP Poczta is a native Kotlin app, distributed as an XAPK bundle (base + arm64 + language + density).
     * The patches name classes of the app's own code, which R8 does not rename.
     */
    val COMPATIBILITY_WP_POCZTA = Compatibility(
        name = "WP Poczta",
        packageName = "pl.wp.wppoczta",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xDC0000,
        targets = listOf(AppTarget(version = WP_POCZTA_6_1_1, versionCode = 1402082630)),
    )

    const val VULCAN_26_08_00 = "26.08.00 (G)"
    const val VULCAN_26_09_00 = "26.09.00 (G)"
    const val VULCAN_26_09_01 = "26.09.01 (G)"
    const val VULCAN_26_09_02 = "26.09.02 (G)"

    val COMPATIBILITY_VULCAN = Compatibility(
        name = "eduVULCAN",
        packageName = "pl.edu.vulcan.hebe.ce",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0000FF,
        targets = listOf(
            AppTarget(
                version = VULCAN_26_08_00,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1017),
            ),
            AppTarget(
                version = VULCAN_26_09_00,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1027),
            ),
            AppTarget(
                version = VULCAN_26_09_01,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1037),
            ),
            AppTarget(
                version = VULCAN_26_09_02,
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1042),
            ),
        ),
    )

    const val ONET_4_1_0 = "4.1.0"

    /**
     * The Onet app (news and mail) keeps the package name of the old Onet Poczta. It is a Kotlin
     * Multiplatform app, distributed as an APKS bundle (base + arm64 + language + density).
     */
    val COMPATIBILITY_ONET = Compatibility(
        name = "Onet",
        packageName = "pl.onet.poczta",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFFB800,
        targets = listOf(AppTarget(version = ONET_4_1_0, versionCode = 2473)),
    )

    const val BIEDRONKA_2_27_0 = "2.27.0"

    /**
     * Moja Biedronka is a native Kotlin / Compose app, distributed as an XAPK bundle (base + arm64 +
     * density). R8 renames everything but the extension finds its hook points by structure and strings.
     */
    val COMPATIBILITY_BIEDRONKA = Compatibility(
        name = "Moja Biedronka",
        packageName = "pl.jmpolska.clos0.mojabiedronka",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xE30613,
        targets = listOf(AppTarget(version = BIEDRONKA_2_27_0, versionCode = 8411)),
    )

    const val GG_4_39_18 = "4.39.18.20779"

    /**
     * GG (Gadu-Gadu) is a native Kotlin app with a Flutter module for payments, distributed by APKMirror as
     * an APKM bundle (base + ABI + language + density). R8 renames most classes, so the patches find their
     * targets by strings and shapes.
     */
    val COMPATIBILITY_GG = Compatibility(
        name = "GG",
        packageName = "pl.gadugadu",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE42028,
        targets = listOf(AppTarget(version = GG_4_39_18, versionCode = 20779)),
    )

    const val BLIX_5_63_1 = "5.63.1"

    /**
     * Blix is a native Kotlin / Compose app, distributed as an XAPK bundle (base + arm64 + density). R8 renames
     * most classes, so the patches find their targets by strings and shapes.
     */
    val COMPATIBILITY_BLIX = Compatibility(
        name = "Blix",
        packageName = "com.gazetki.gazetki",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xE2001A,
        targets = listOf(AppTarget(version = BLIX_5_63_1, versionCode = 1377)),
    )

    const val POLOMARKET_2_3_3 = "2.3.3"

    /**
     * POLOmarket is a Flutter app, distributed as an XAPK bundle (base + arm64 + language + density). The app's
     * own code is in `libapp.so`; the DEX files hold only plugins and SDKs.
     */
    val COMPATIBILITY_POLOMARKET = Compatibility(
        name = "POLOmarket",
        packageName = "pl.polomarket.android",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xED1C24,
        targets = listOf(AppTarget(version = POLOMARKET_2_3_3, versionCode = 919)),
    )
}
