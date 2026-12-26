package app.morphe.patches.shared.compat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

internal object AppCompatibilities {
    const val VIX_NAME = "ViX"
    const val VIX_PACKAGE = "com.univision.prendetv"
    const val VIX_COLOR = 0xFF6B00
    const val VIX_SIGNER_SHA256 = "eb6f3b76c6110bb945f88530ff5742634e48223c382931c319daceb431fe666d"
    const val VIX_4530_VERSION_CODE = 8116
    const val VIX_4540_VERSION_CODE = 8282

    fun vix(): Array<Compatibility> = arrayOf(
        Compatibility(
            name = VIX_NAME,
            packageName = VIX_PACKAGE,
            apkFileType = ApkFileType.APKM,
            appIconColor = VIX_COLOR,
            signatures = setOf(VIX_SIGNER_SHA256),
            targets = listOf(
                AppTarget(version = "4.54.0_mobile", versionCode = VIX_4540_VERSION_CODE),
                AppTarget(version = "4.53.0_mobile", versionCode = VIX_4530_VERSION_CODE),
            ),
        ),
    )

    fun ditu(): Array<Compatibility> = arrayOf(
        Compatibility(
            name = "Ditu",
            packageName = "com.caracol.streaming",
            apkFileType = ApkFileType.XAPK,
            appIconColor = 0xFF6600,
            signatures = setOf("6cc4605aa7b9ee71a34e0f8125a9050330563d795e87ae54b5c792868c188895"),
            targets = listOf(AppTarget(version = "2.8.1", versionCode = 4731)),
        ),
    )

    const val YOUTUBE_NAME = "YouTube"
    const val YOUTUBE_PACKAGE = "com.google.android.youtube"
    const val YOUTUBE_COLOR = 0xFF0000
    // v2/v3 certificate SHA-256
    const val YOUTUBE_SIGNER_SHA256 = "3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a"
    // v3.1 certificate SHA-256 (for rotation)
    const val YOUTUBE_SIGNER_SHA256_V31 = "5aad2bee6db95d17e05a08d7d1e64c10a1511879154483916b6ae6c7fd9cb0c6"
    const val YOUTUBE_21_46_VERSION_CODE = 1561314016
    // 21.46.524 is the Android 12L+ (API 32) build. Its version code was read from the original
    // APKMirror bundle (versionCode 1561314026), not derived from 21.46.523.
    const val YOUTUBE_21_46_524_VERSION_CODE = 1561314026
    const val YOUTUBE_21_46_524_MIN_SDK = 32
    // 21.49.124 is the Android 12L+ (API 32) build (versionCode 1561319576).
    const val YOUTUBE_21_49_124_VERSION_CODE = 1561319576
    const val YOUTUBE_21_49_124_MIN_SDK = 32
    // 21.49.128 is the Android 10+ (API 29) build (versionCode 1561319616).
    const val YOUTUBE_21_49_128_VERSION_CODE = 1561319616
    const val YOUTUBE_21_49_128_MIN_SDK = 29
    // 21.51.370 is the Android 12L+ (API 32) build (versionCode 1561325216).
    const val YOUTUBE_21_51_370_VERSION_CODE = 1561325216
    const val YOUTUBE_21_51_370_MIN_SDK = 32

    fun youtube(): Array<Compatibility> = arrayOf(
        Compatibility(
            name = YOUTUBE_NAME,
            packageName = YOUTUBE_PACKAGE,
            apkFileType = ApkFileType.APK_REQUIRED,
            appIconColor = YOUTUBE_COLOR,
            signatures = setOf(YOUTUBE_SIGNER_SHA256, YOUTUBE_SIGNER_SHA256_V31),
            targets = listOf(
                AppTarget(
                    version = "21.51.370",
                    versionCode = YOUTUBE_21_51_370_VERSION_CODE,
                    minSdk = YOUTUBE_21_51_370_MIN_SDK,
                ),
                AppTarget(
                    version = "21.49.128",
                    versionCode = YOUTUBE_21_49_128_VERSION_CODE,
                    minSdk = YOUTUBE_21_49_128_MIN_SDK,
                ),
                AppTarget(
                    version = "21.49.124",
                    versionCode = YOUTUBE_21_49_124_VERSION_CODE,
                    minSdk = YOUTUBE_21_49_124_MIN_SDK,
                ),
                AppTarget(
                    version = "21.46.524",
                    versionCode = YOUTUBE_21_46_524_VERSION_CODE,
                    minSdk = YOUTUBE_21_46_524_MIN_SDK,
                ),
                AppTarget(
                    version = "21.46.523",
                    versionCode = YOUTUBE_21_46_VERSION_CODE,
                ),
            ),
        ),
    )

    const val OBSIDIAN_NAME = "Obsidian"
    const val OBSIDIAN_PACKAGE = "md.obsidian"
    const val OBSIDIAN_COLOR = 0x7C3AED
    // Google Play App Signing (XAPK) & Official GitHub Releases (Dynalist Inc. universal APK)
    const val OBSIDIAN_SIGNER_SHA256 = "f6eec988e36eed4e9165b5b4bf2083ec1b1cf26611fabb01db4d4aa75735d999"
    const val OBSIDIAN_GITHUB_SIGNER_SHA256 = "bd3bd52f4427b5ab7f8059d071a35e3de943c646546d32313da5f1cac254b7e4"
    const val OBSIDIAN_1_16_2_VERSION_CODE = 438
    const val OBSIDIAN_1_15_1_VERSION_CODE = 404

    fun obsidian(): Array<Compatibility> = arrayOf(
        Compatibility(
            name = OBSIDIAN_NAME,
            packageName = OBSIDIAN_PACKAGE,
            apkFileType = ApkFileType.APK,
            appIconColor = OBSIDIAN_COLOR,
            signatures = setOf(OBSIDIAN_SIGNER_SHA256, OBSIDIAN_GITHUB_SIGNER_SHA256),
            targets = listOf(
                AppTarget(
                    version = "1.16.2",
                    versionCode = OBSIDIAN_1_16_2_VERSION_CODE,
                    minSdk = 23,
                ),
                AppTarget(
                    version = "1.15.1",
                    versionCode = OBSIDIAN_1_15_1_VERSION_CODE,
                    minSdk = 23,
                ),
            ),
        ),
    )

    const val YOUTUBE_MUSIC_NAME = "YouTube Music"
    const val YOUTUBE_MUSIC_PACKAGE = "com.google.android.apps.youtube.music"
    const val YOUTUBE_MUSIC_COLOR = 0xFF0034
    // Official Google YouTube Music v3.1 (API 33+) and v3 (API 24-32) certificate SHA-256 digests
    const val YOUTUBE_MUSIC_SIGNER_SHA256 = "6a2f65ec694a6a632acdcb5080912a565f903d4b8d83f0eb8e44fbdf2660d8e1"
    const val YOUTUBE_MUSIC_SIGNER_SHA256_LEGACY = "a2a1ad7ba7f41dfca4514e2afeb90691719af6d0fdbed4b09bbf0ed897701ceb"
    const val YOUTUBE_MUSIC_9_47_53_VERSION_CODE = 94753240
    const val YOUTUBE_MUSIC_9_47_53_MIN_SDK = 32
    const val YOUTUBE_MUSIC_9_50_51_VERSION_CODE = 95051240
    const val YOUTUBE_MUSIC_9_50_51_MIN_SDK = 29
    // 9.51.51 is the Android 12L+ (API 32) build (versionCode 95151240).
    const val YOUTUBE_MUSIC_9_51_51_VERSION_CODE = 95151240
    const val YOUTUBE_MUSIC_9_51_51_MIN_SDK = 32

    fun youtubeMusic(): Array<Compatibility> = arrayOf(
        Compatibility(
            name = YOUTUBE_MUSIC_NAME,
            packageName = YOUTUBE_MUSIC_PACKAGE,
            apkFileType = ApkFileType.APK_REQUIRED,
            appIconColor = YOUTUBE_MUSIC_COLOR,
            signatures = setOf(YOUTUBE_MUSIC_SIGNER_SHA256, YOUTUBE_MUSIC_SIGNER_SHA256_LEGACY),
            targets = listOf(
                AppTarget(
                    version = "9.51.51",
                    versionCode = YOUTUBE_MUSIC_9_51_51_VERSION_CODE,
                    minSdk = YOUTUBE_MUSIC_9_51_51_MIN_SDK,
                ),
                AppTarget(
                    version = "9.50.51",
                    versionCode = YOUTUBE_MUSIC_9_50_51_VERSION_CODE,
                    minSdk = YOUTUBE_MUSIC_9_50_51_MIN_SDK,
                ),
                AppTarget(
                    version = "9.47.53",
                    versionCode = YOUTUBE_MUSIC_9_47_53_VERSION_CODE,
                    minSdk = YOUTUBE_MUSIC_9_47_53_MIN_SDK,
                ),
            ),
        ),
    )

    const val YOUTUBE_TV_NAME = "YouTube for Android TV"
    const val YOUTUBE_TV_PACKAGE = "com.google.android.youtube.tv"
    const val YOUTUBE_TV_COLOR = 0xFF0000
    // Official Google YouTube for Android TV (CN=ytandroidtv) SHA-256 certificate digest
    const val YOUTUBE_TV_SIGNER_SHA256 = "21199d112cece428c82cb0df221da24ff8674c7a982a83a17a970eec43305b4a"
    const val YOUTUBE_TV_8_05_300_VERSION_CODE = 805300320
    const val YOUTUBE_TV_8_05_300_MIN_SDK = 29
    const val YOUTUBE_TV_8_08_300_VERSION_CODE = 808300320
    const val YOUTUBE_TV_8_08_300_MIN_SDK = 24

    fun youtubeTv(): Array<Compatibility> = arrayOf(
        Compatibility(
            name = YOUTUBE_TV_NAME,
            packageName = YOUTUBE_TV_PACKAGE,
            description = "Experimental PatchLab support for YouTube for Android TV (Chrobalt) with low-RAM tuning and crash-guard safe mode.",
            apkFileType = ApkFileType.APKM,
            appIconColor = YOUTUBE_TV_COLOR,
            signatures = setOf(YOUTUBE_TV_SIGNER_SHA256),
            formFactor = FormFactor.TV,
            targets = listOf(
                AppTarget(
                    version = "8.08.300",
                    versionCode = YOUTUBE_TV_8_08_300_VERSION_CODE,
                    isExperimental = true,
                    minSdk = YOUTUBE_TV_8_08_300_MIN_SDK,
                    description = "Experimental Chrobalt TV build (armeabi-v7a, v3 stability/low-RAM/safe-mode). Bytecode, Android 14 extension harness, and V8 JS runtime verified; physical TV hardware confirmation recommended.",
                ),
                AppTarget(
                    version = "8.05.300",
                    versionCode = YOUTUBE_TV_8_05_300_VERSION_CODE,
                    isExperimental = true,
                    minSdk = YOUTUBE_TV_8_05_300_MIN_SDK,
                    description = "Legacy experimental Chrobalt TV build (armeabi-v7a). Prefer 8.08.300 for v3 crash-guard and low-RAM fixes.",
                ),
            ),
        ),
    )
}
