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

    /** SHA-256 of the official Vicky Bonick signing certificate used by 1DM 20.0 (30257). */
    private const val ONEDM_SIGNER_SHA256 = "9f48b6b2741fe7e4f78ea7375f469e99086c07f45a6c7f38407f0483d2451ce7"

    /** SHA-256 of the official signing certificate used by CRICFy TV 7.5 (55). */
    private const val CRICFY_SIGNER_SHA256 = "f2cd86fcbc92461a3300cec47b6f74d20f0c89dd7162ecc333b3dd2c16e79841"

    /** SHA-256 of the official signing certificate used by CricZ TV 7.3 (10). */
    private const val CRICZ_SIGNER_SHA256 = "9ff349c0c047abd68e169980484b43926b6ff2d251a430fe44e3ae3e2930e1d2"

    /** SHA-256 of the official signing certificate used by PlayZ TV (unchanged across 2.3.1 and 2.5). */
    private const val PLAYZ_TV_SIGNER_SHA256 = "05ecca660d7656ce2c65a878c9e49a169558c2a44976f26c369393eccf9dc44b"

    /** SHA-256 of the official signing certificate used by MX Player (com.mxtech.videoplayer.ad). */
    private const val MXPLAYER_SIGNER_SHA256 = "0d9b4c778672e753d45aba4f10df31e1d10bf75b1245469131ef01b82f0f91b6"

    /** SHA-256 of the official signing certificate used by SK Tech TV 2.8 (18).
     *  Identical to CRICZ_SIGNER_SHA256 — same developer key. */
    private const val SK_TECH_SIGNER_SHA256 = "9ff349c0c047abd68e169980484b43926b6ff2d251a430fe44e3ae3e2930e1d2"

    /**
     * SHA-256 of the official signing certificate used by fctv33 3.0.324.
     *
     * Issuer/subject are "live" with a 2023-04-17 to 2123-03-24 validity window; the SHA-1 that the
     * app compiles in for its own self-check is 0AD61B698455C4A4A56AF6875A398BD22AF5E92F.
     */
    private const val FCTV33_SIGNER_SHA256 = "9dc7d4202e31b81fcef60937d02cfeac67e260559c299b47d82cc0c521f9117e"

    /** SHA-256 of the official signing certificate used by Playfy TV 1.7 (8). */
    private const val PLAYFY_TV_SIGNER_SHA256 = "38cde288f060fa8f476ab6811ff215767c35117bf6248fd8ad157cd4566898cc"

    /** SHA-256 of the official WPS Office signing certificate (CN "KSO Agent", Zhuhai Kingsoft). */
    private const val WPS_OFFICE_SIGNER_SHA256 = "643990878d3ca83952a5be5f3e58d9f8bb6cdc57bf0f228700212071c68db3d7"

    val COMPATIBILITY_ONEDM = Compatibility(
        name = "1DM",
        packageName = "idm.internet.download.manager",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x43A047,
        signatures = setOf(ONEDM_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "20.0",
                versionCode = 30257,
                minSdk = 24,
                description = "Universal APKM (160-640 dpi, Android 7.0+), build 30257"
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
                version = "7.5",
                versionCode = 55,
                minSdk = 24,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 7.0+), build 55"
            )
        ),
        formFactor = FormFactor.TV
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
        formFactor = FormFactor.TV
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
        formFactor = FormFactor.TV
    )

    val COMPATIBILITY_PLAYZ_TV = Compatibility(
        name = "PlayZ TV",
        packageName = "com.playz.tv",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00A6A6,
        signatures = setOf(PLAYZ_TV_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "2.5",
                versionCode = 9,
                minSdk = 23,
                description = "Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 9"
            )
        ),
        formFactor = FormFactor.TV
    )

    val COMPATIBILITY_MX_PLAYER_AD = Compatibility(
        name = "MX Player",
        packageName = "com.mxtech.videoplayer.ad",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0080FF,
        signatures = setOf(MXPLAYER_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "3.4.1",
                versionCode = 2001003551,
                minSdk = 24,
                description = "Standalone APK (arm64-v8a / armeabi-v7a, Android 7.0+), build 2001003551"
            ),
            AppTarget(
                version = "3.4.3",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 2001003553, SupportedAbi.ARMEABI_V7A to 2001003553),
                minSdk = 24,
                description = "Standalone APK (arm64-v8a / armeabi-v7a, Android 7.0+), build 2001003553"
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
        formFactor = FormFactor.TV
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
        formFactor = FormFactor.TV
    )

    val COMPATIBILITY_APK_DECOMPILER = Compatibility(
        name = "APK Decompiler",
        packageName = "com.apktools.app.decompile",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x456BDB,
        signatures = setOf("80c8e7990b68af1301f76057e7eabe63de4240e3ca74da46c36a9c8084c68386"),
        targets = listOf(
            AppTarget(
                version = "4.12.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 4120, SupportedAbi.ARMEABI_V7A to 4120),
                isExperimental = false,
                minSdk = 28,
                description = "Standalone APK (arm64-v8a / armeabi-v7a, Android 9.0+), build 4120"
            )
        )
    )

    val COMPATIBILITY_WPS_OFFICE = Compatibility(
        name = "WPS Office",
        packageName = "cn.wps.moffice_eng",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE64A19,
        signatures = setOf(WPS_OFFICE_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "26.11.1",
                versionCode = 1651,
                minSdk = 29,
                description = "Standalone APK (arm64-v8a, Android 10+), build 1651, APKMirror"
            )
        )
    )

    val COMPATIBILITY_DAYLIO = Compatibility(
        name = "Daylio",
        packageName = "net.daylio",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x00BFA5,
        signatures = setOf("6afb7e4100413a77e13b6a1e4f8ac1f9e3421862b3678fb9abe6aa531e859a9d"),
        targets = listOf(
            AppTarget(
                version = "1.72.0", versionCode = 291, isExperimental = false, minSdk = 26,
                description = "APKM (arm64-v8a / armeabi-v7a / x86 / x86_64, 480-640 dpi, Android 8.0+), build 291"
            )
        )
    )


    /** SHA-256 of the official AdGuard signing certificate (C=RU, ST=Moscow, O=Adguard). */
    private const val ADGUARD_SIGNER_SHA256 = "bdcc3c69c26d4627773ae6d7e7e5b2c89e94ed8dc02261525ff80ac4c9412db7"

    /** AdGuard for Android. Single universal APK, no splits. */
    val COMPATIBILITY_ADGUARD = Compatibility(
        name = "AdGuard",
        packageName = "com.adguard.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x67B346,
        signatures = setOf(ADGUARD_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "4.16.1",
                versionCode = 42421001,
                minSdk = 28,
                description = "Universal APK (arm64-v8a, armeabi-v7a, x86, x86_64), Android 9+"
            )
        )
    )

    /** SHA-256 of the official AdGuard Mini 3.1.1 signing certificate
     *  (AdguardTeam/ContentBlocker GitHub release v3.1.1). */
    private const val ADGUARD_MINI_SIGNER_SHA256 = "7e23148da1c93e19d3b1d7e96e3d30741af07b2dacc19cf2a4251c542b4db7c3"

    /** AdGuard Mini (Content Blocker). Single universal APK, no splits.
     *  NOTE: 3.1.0 builds used a different AdGuard signing certificate
     *  (ce55a694b01249af61aeac7b05c29bbe36e584ab1b3b34ec5d85f6ffbba9c0be);
     *  the fingerprints are verified against 3.1.1 only. */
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
    /** SHA-256 of the official signing certificate used by Quick Rename 7.3 (73). */
    private const val QUICKRENAME_SIGNER_SHA256 = "d77177c55219ffabc4299f69adcbabaf0660fa99e87b8a539e490fb9cc351298"

    val COMPATIBILITY_QUICKRENAME = Compatibility(
        name = "Quick Rename",
        packageName = "com.krepelstudio.quickrename",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00A884,
        signatures = setOf(QUICKRENAME_SIGNER_SHA256),
        targets = listOf(
            AppTarget(
                version = "7.3",
                versionCodes = mapOf(
                    SupportedAbi.ARMEABI_V7A to 73, // 32-bit APKCube bundle
                    SupportedAbi.ARM64_V8A to 73,   // 64-bit APKCube bundle
                ),
                minSdk = 29,
                description = "APKCube bundles (armeabi-v7a 32-bit & arm64-v8a 64-bit), build 73 — " +
                    "dex byte-identical across ABIs (verified af9bde46/f71c0100)"
            )
        )
    )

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
     * fctv33 3.0.324 (324).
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
                version = "3.0.324",
                versionCode = 324,
                minSdk = 21,
                description = "Universal APK (arm64-v8a / armeabi-v7a, Android 5.0+), build 324",
            )
        ),
        formFactor = FormFactor.MOBILE
    )
}
