package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    /**
     * Morphe patch metadata has no dedicated stock-app download field. Exact stock download
     * links and file hashes intentionally live in the project README instead of user-facing
     * descriptions, so Manager's version cards stay readable.
     */

    /** SHA-256 of the official Vicky Bonick signing certificate used by 1DM 21.0 (30271). */
    private const val ONEDM_SIGNER_SHA256 = "9f48b6b2741fe7e4f78ea7375f469e99086c07f45a6c7f38407f0483d2451ce7"

    /** SHA-256 of the official signing certificate used by CRICFy TV 7.6 (56). */
    private const val CRICFY_SIGNER_SHA256 = "f2cd86fcbc92461a3300cec47b6f74d20f0c89dd7162ecc333b3dd2c16e79841"

    /** SHA-256 of the official signing certificate used by CricZ TV 7.3 (10). */
    private const val CRICZ_SIGNER_SHA256 = "9ff349c0c047abd68e169980484b43926b6ff2d251a430fe44e3ae3e2930e1d2"

    /** SHA-256 of the official signing certificate used by PlayZ TV (unchanged across builds). */
    private const val PLAYZ_TV_SIGNER_SHA256 = "05ecca660d7656ce2c65a878c9e49a169558c2a44976f26c369393eccf9dc44b"

    /** SHA-256 of the official signing certificate used by MX Player (com.mxtech.videoplayer.ad). */
    private const val MXPLAYER_SIGNER_SHA256 = "0d9b4c778672e753d45aba4f10df31e1d10bf75b1245469131ef01b82f0f91b6"

    /** SHA-256 of the official signing certificate used by SK Tech TV 2.8 (18).
     *  Identical to CRICZ_SIGNER_SHA256 — same developer key. */
    private const val SK_TECH_SIGNER_SHA256 = "9ff349c0c047abd68e169980484b43926b6ff2d251a430fe44e3ae3e2930e1d2"

    /** SHA-256 of the official signing certificate used by LivXow 2.5 (7).
     *  Identical to CRICZ_SIGNER_SHA256 — same developer key (sibling fork). */
    private const val LIVXOW_SIGNER_SHA256 = "9ff349c0c047abd68e169980484b43926b6ff2d251a430fe44e3ae3e2930e1d2"

    /**
     * SHA-256 of the official signing certificate used by fctv33 3.0.325.
     *
     * Issuer/subject are "live" with a 2023-04-17 to 2123-03-24 validity window; the SHA-1 that the
     * app compiles in for its own self-check is 0AD61B698455C4A4A56AF6875A398BD22AF5E92F.
     */
    private const val FCTV33_SIGNER_SHA256 = "9dc7d4202e31b81fcef60937d02cfeac67e260559c299b47d82cc0c521f9117e"

    /** SHA-256 of the official signing certificate used by Playfy TV 1.7 (8). */
    private const val PLAYFY_TV_SIGNER_SHA256 = "38cde288f060fa8f476ab6811ff215767c35117bf6248fd8ad157cd4566898cc"

    /** SHA-256 of the official signing certificate used by AK47Sports 1.7 (8). */
    private const val AK47_SIGNER_SHA256 = "98b7f4eeb9cfc4f723d1d1fc2b210d07254e714db29f9069ccc4d4eac3b794f9"

    /** SHA-256 of the official signing certificate used by TFLIX 4.0 (12). */
    private const val TFLIX_SIGNER_SHA256 = "c3ec2135f691da1bd85cb572b6cf6add530c775d5ca997106adfbcce1607fbfa"

    /** SHA-256 of the official WPS Office signing certificate (CN "KSO Agent", Zhuhai Kingsoft). */
    private const val WPS_OFFICE_SIGNER_SHA256 = "643990878d3ca83952a5be5f3e58d9f8bb6cdc57bf0f228700212071c68db3d7"

    /** SHA-256 of the official Daylio signing certificate, unchanged in 1.74.0. */
    private const val DAYLIO_SIGNER_SHA256 = "6afb7e4100413a77e13b6a1e4f8ac1f9e3421862b3678fb9abe6aa531e859a9d"

    val COMPATIBILITY_ONEDM = Compatibility(
        name = "1DM",
        packageName = "idm.internet.download.manager",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x43A047,
        signatures = setOf(ONEDM_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "21.0",
                versionCode = 30271,
                minSdk = 24,
                description = "Universal APKM (160-640 dpi, Android 7.0+), build 30271"
            )
        )
    )

    val COMPATIBILITY_CRICFY_TV = Compatibility(
        name = "CRICFy TV",
        packageName = "com.cricfytv.sports",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xEE4326,
        signatures = setOf(CRICFY_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "7.6",
                versionCode = 56,
                minSdk = 24,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 7.0+), build 56"
            )
        ),
        formFactor = null
    )

    val COMPATIBILITY_CRICZ_TV = Compatibility(
        name = "CricZ TV",
        packageName = "com.pro.cricztv",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x08C7D6,
        signatures = setOf(CRICZ_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "7.4",
                versionCode = 11,
                minSdk = 23,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 11"
            )
        ),
        formFactor = null
    )

    /** CricPK build 8 shares the audited CricZ/SK Tech/LivXow signing family. */
    val COMPATIBILITY_CRICPK_BUILD8 = Compatibility(
        name = "CricPK TV",
        packageName = "com.pro.cricpk",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x08C7D6,
        signatures = setOf(CRICZ_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "2.5",
                versionCode = 8,
                minSdk = 23,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 8"
            )
        ),
        formFactor = null,
    )

    /** Signing certificate of the tested CrexiFy TV 4.5 (12) universal APK. */
    val COMPATIBILITY_CREXIFY_TV = Compatibility(
        name = "CrexiFy TV",
        packageName = "com.crexify.tv",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x08C7D6,
        signatures = setOf("17e2ae241663794ce890f350e1e0d884c59727418bac22518a62ac2e66131062"),
        targets = listOf(
            AppTarget(
                version = "4.5",
                versionCode = 12,
                minSdk = 23,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 12"
            )
        ),
        formFactor = null
    )

    /**
     * PlayZ TV 2.6 (build 10) — the only supported PlayZ target. This pre-release ships a
     * single PlayZ patch (`Remove ads & restrictions`); the older PlayZ-only patches were
     * removed from dev along with their compatibility entry.
     */
    val COMPATIBILITY_PLAYZ_TV_26 = Compatibility(
        name = "PlayZ TV",
        packageName = "com.playz.tv",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00A6A6,
        signatures = setOf(PLAYZ_TV_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "2.6",
                versionCode = 10,
                minSdk = 23,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 10"
            )
        ),
        formFactor = null
    )

    /** SHA-256 of the FalconCast 4.3.4 (14) signer verified from the supplied stock APK. */
    private const val FALCONCAST_SIGNER_SHA256 = "7859132d7a4b8162405f6d94d4e2582a478137b83a76a34b029612e9f5e5e00c"

    val COMPATIBILITY_FALCONCAST = Compatibility(
        name = "FalconCast",
        packageName = "com.falconnew.live",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1596FF,
        signatures = setOf(FALCONCAST_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "4.3.4",
                versionCode = 14,
                minSdk = 23,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 14"
            )
        ),
        formFactor = null
    )

    val COMPATIBILITY_AK47 = Compatibility(
        name = "AK47 Sports",
        packageName = "app.aksports.live",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE53935,
        signatures = setOf(AK47_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "1.7",
                versionCode = 8,
                minSdk = 23,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 8"
            )
        ),
        formFactor = null
    )

    val COMPATIBILITY_TFLIX = Compatibility(
        name = "TFLIX",
        packageName = "com.tflix.rebuilt",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xA81878,
        signatures = setOf(TFLIX_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "4.0",
                versionCode = 12,
                minSdk = 23,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 12"
            )
        ),
        formFactor = null
    )

    val COMPATIBILITY_MX_PLAYER_AD = Compatibility(
        name = "MX Player",
        packageName = "com.mxtech.videoplayer.ad",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0080FF,
        signatures = setOf(MXPLAYER_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "3.7.1",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 2001003591, SupportedAbi.ARMEABI_V7A to 2001003591),
                minSdk = 24,
                description = "Standalone APK (arm64-v8a / armeabi-v7a, Android 7.0+), build 2001003591"
            ),
        )
    )

    val COMPATIBILITY_SK_TECH_TV = Compatibility(
        name = "SK Tech TV",
        packageName = "com.live.sktechtv",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x08C7D6,
        signatures = setOf(SK_TECH_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "2.8",
                versionCode = 18,
                minSdk = 23,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 18"
            )
        ),
        formFactor = null
    )

    val COMPATIBILITY_LIVXOW = Compatibility(
        name = "LivXow",
        packageName = "com.livxow.tv",
        apkFileType = ApkFileType.APK,
        signatures = setOf(LIVXOW_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "2.5",
                versionCode = 7,
                minSdk = 23,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 7"
            )
        ),
        formFactor = null
    )

    val COMPATIBILITY_PLAYFY_TV = Compatibility(
        name = "Playfy TV",
        packageName = "com.playfy.tv",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x5E35B1,
        signatures = setOf(PLAYFY_TV_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "1.7",
                versionCode = 8,
                minSdk = 21,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 5.0+), build 8"
            )
        ),
        formFactor = null
    )

    val COMPATIBILITY_WPS_OFFICE = Compatibility(
        name = "WPS Office",
        packageName = "cn.wps.moffice_eng",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE64A19,
        signatures = setOf(WPS_OFFICE_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "26.12.1",
                versionCode = 1661,
                minSdk = 24,
                description = "Standalone APK (arm64-v8a, Android 7.0+), build 1661, APKMirror"
            )
        )
    )

    val COMPATIBILITY_DAYLIO = Compatibility(
        name = "Daylio",
        packageName = "net.daylio",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x26A69A,
        signatures = setOf(DAYLIO_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "1.74.0",
                versionCode = 297,
                minSdk = 26,
                description = "Universal APKM (arm64-v8a / armeabi-v7a / x86 / x86_64, 480–640 dpi, Android 8.0+), build 297"
            )
        )
    )

    /** SHA-256 of the official AdGuard signing certificate (C=RU, ST=Moscow, O=Adguard). */
    private const val ADGUARD_SIGNER_SHA256 = "bdcc3c69c26d4627773ae6d7e7e5b2c89e94ed8dc02261525ff80ac4c9412db7"

    /** AdGuard for Android 4.16.2 ships as two builds of the same release:
     *  phone build 42422001 and Android TV build 42422002 — both universal
     *  APKs (arm64-v8a, armeabi-v7a, x86, x86_64), same package, same
     *  signer. One AppTarget holds both version codes in the versionCodes
     *  map (same shape as Xodo): the patcher matches on the map values, so
     *  both builds pass. The ABI keys are labels only — both builds ship
     *  every ABI. */
    val COMPATIBILITY_ADGUARD = Compatibility(
        name = "AdGuard",
        packageName = "com.adguard.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x67B346,
        signatures = setOf(ADGUARD_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "4.16.2",
                versionCodes = mapOf(
                    SupportedAbi.ARMEABI_V7A to 42422001, // phone build
                    SupportedAbi.ARM64_V8A to 42422002,   // Android TV build
                ),
                minSdk = 28,
                description = "Universal APK (arm64-v8a, armeabi-v7a, x86, x86_64), Android 9+ — " +
                    "phone build 42422001, Android TV build 42422002"
            )
        )
    )

    /** GitHub release v3.1.1 and the supplied APK share AdGuard's signing certificate. */
    private const val ADGUARD_MINI_SIGNER_SHA256 = "bdcc3c69c26d4627773ae6d7e7e5b2c89e94ed8dc02261525ff80ac4c9412db7"

    /** AdGuard Mini (Content Blocker). Single universal APK, no splits. */
    val COMPATIBILITY_ADGUARD_MINI = Compatibility(
        name = "AdGuard Mini",
        packageName = "com.adguard.android.contentblocker",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x67B346,
        signatures = setOf(ADGUARD_MINI_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "3.1.1",
                versionCode = 30705001,
                minSdk = 28,
                description = "Universal APK (arm64-v8a, armeabi-v7a, x86, x86_64), Android 9+, build 30705001"
            )
        )
    )

    /** Xodo PDF Reader. Two standalone per-ABI builds of the same release:
     *  the ABI is encoded in the most-significant digit of the versionCode
     *  (1=armeabi-v7a, 2=arm64-v8a), encoded here as ONE target with per-ABI
     *  version codes (AppTarget's versionCodes map — Morphe's native dual-ABI
     *  representation; target dedupe forbids a second row with the same
     *  version string, and the patcher matches on packageName+versionName
     *  only — verified by probe applies). The dex bytecode is semantically
     *  identical in both builds (verified: same obfuscation map, same
     *  anchors — the R8 run is ABI-independent), so one fingerprint set
     *  patches both.
     *  Certificates verified against the APK signing blocks of the official
     *  11.4.0 builds (111040001 / 211040001) and against the certificate PEM
     *  embedded in the audited mods' signature killers (byte-identical). */
    private const val XODO_SIGNER_SHA256 = "4b64ff7b9eabd688754309e19167b3db49cd327577f37081c9bcbf19deab10a3"

    val COMPATIBILITY_XODO = Compatibility(
        name = "Xodo PDF",
        packageName = "com.xodo.pdf.reader",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF4438,
        signatures = setOf(XODO_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "11.4.0",
                versionCodes = mapOf(
                    SupportedAbi.ARMEABI_V7A to 111040001, // 32-bit build
                    SupportedAbi.ARM64_V8A to 211040001,   // 64-bit build
                ),
                minSdk = 24,
                description = "Standalone APK, Android 7+ — two per-ABI builds: " +
                    "armeabi-v7a 32-bit (build 111040001) & arm64-v8a 64-bit (build 211040001)"
            )
        )
    )

    /** SHA-256 of the official Adobe signing certificate used by Lightroom Mobile
     *  12.0.11 Play base (v2=v3, CN "Adobe Systems Incorporated", 2011 cert —
     *  the same cert the audited YRF mod's signature killer embeds). */
    private const val LIGHTROOM_SIGNER_SHA256 = "a51dccb1a7a0da2c24f51c334da578c71e1fc51282983d1dc78a793876e64e7f"

    /** Adobe Lightroom Mobile. Play .APKM bundle (base + density + per-ABI splits);
     *  the merged base manifest reports versionCode 711201110 for every ABI.
     *  Patches target the PLAY base (Pairip-wrapped) — not the Galaxy flavor the
     *  audited mod was built on. The dex anchors (kept thfoundation/library paths,
     *  getAccountStatus symbol, unobfuscated com/pairip/…) are identical in both
     *  flavors (verified: same obfuscation map, 53,599 shared classes). */
    val COMPATIBILITY_LIGHTROOM = Compatibility(
        name = "Lightroom",
        packageName = "com.adobe.lrmobile",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x31A8FF,
        signatures = setOf(LIGHTROOM_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "12.0.11",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 711201110,
                    SupportedAbi.X86_64 to 711201110,
                ),
                minSdk = 26,
                description = "Play .APKM (arm64-v8a / x86_64, Android 8.0+), build 711201110"
            )
        )
    )

    /**
     * fctv33 3.0.325 (325).
     *
     * One APK, two UI trees: `com.rblive.app.*` for phones and `com.rblive.tv.*` for TV boxes, chosen
     * at runtime by `DeviceUtils.isTVDeviceType()`. Both ship in the same package, so this covers the
     * whole app rather than a form factor.
     */
    val COMPATIBILITY_FCTV33 = Compatibility(
        name = "FCTV33",
        packageName = "com.fctv77.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B5E20,
        signatures = setOf(FCTV33_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "3.0.325",
                versionCode = 325,
                minSdk = 21,
                description = "Universal APK (arm64-v8a / armeabi-v7a, Android 5.0+), build 325",
            )
        ),
        formFactor = FormFactor.MOBILE
    )


    /** SHA-256 of the official Way2News 9.7 (415) signing certificate. */
    private const val WAY2NEWS_SIGNER_SHA256 = "768cac508e58f01b8d369e76d37a4ffabfcb34ae2fc85525623c8e5acb622992"

    val COMPATIBILITY_WAY2NEWS = Compatibility(
        name = "Way2News",
        packageName = "sun.way2sms.hyd.com",
        apkFileType = ApkFileType.APK,
        signatures = setOf(WAY2NEWS_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "9.7",
                versionCode = 415,
                minSdk = 21,
                description = "Base APK, version 9.7 (415)",
            )
        )
    )
}
