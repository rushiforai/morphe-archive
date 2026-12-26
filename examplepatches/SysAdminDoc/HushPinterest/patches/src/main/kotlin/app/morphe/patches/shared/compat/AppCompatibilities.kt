/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Forked from:
 * https://github.com/icysymmetra/tiktok-patches-for-morphe/blob/main/patches/src/main/kotlin/app/morphe/patches/shared/compat/AppCompatibilities.kt
 *
 * Modified for Hushfacebook (Facebook), 2026. The Facebook target followed
 * https://github.com/andrewliang25/morphe-patches/blob/5db2e57e133aede5297c48b419168cf30fd89953/patches/src/main/kotlin/app/andrewliang/patches/shared/Constants.kt
 * (GPL-3.0, Andrew Liang). HushThreads replaced it with the Threads target, HushTelegram
 * with the Telegram one and HushPinterest with the Pinterest one.
 *
 * Central Morphe `Compatibility` metadata so Morphe Manager shows human-readable app names.
 */
package app.morphe.patches.shared.compat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

internal object AppCompatibilities {
    /** Pinterest's brand red. */
    private const val PINTEREST_COLOR = 0xE60023

    /** Pinterest's package, the same for every build Pinterest hands out. */
    const val PINTEREST_PACKAGE = "com.pinterest"

    /**
     * SHA-256 of Pinterest's signing certificate (CN=Carl Rice, OU=Android, O=Pinterest Inc): the
     * "certificate SHA-256 digest" that `apksigner verify --print-certs` prints for a genuine
     * build. Morphe Manager holds an APK picked from storage to it and warns before patching one
     * another key signed.
     */
    const val PINTEREST_SIGNER_SHA256 = "341d6881b1ecf38361fbf8c8fbae0aa516b45375c39ef5e78b161869acc1bcfa"

    /** The newest Pinterest build every patch here was applied to and read against. */
    const val PINTEREST_TARGET_VERSION = "14.47.0"

    /**
     * The version code of the newest [PINTEREST_TARGET_VERSION] build the fixtures were read from:
     * APKMirror's universal APK for Android 10 and newer (arm64-v8a, armeabi-v7a, x86 and x86_64),
     * posted 2026-12-18.
     */
    const val PINTEREST_TARGET_VERSION_CODE = 14478020

    /**
     * Pinterest's first build of [PINTEREST_TARGET_VERSION], posted 2026-12-10 and universal too.
     * Its dex differs from the newer one's, and every patch finds its code in both.
     */
    const val PINTEREST_FIRST_VERSION_CODE = 14478010

    /**
     * That APK's own floor, Android 10. Manager offers the patches only where the build itself
     * installs. 14.41.0 came only as an arm64 bundle for Android 12L, and a release like that
     * brings its own floor and code here.
     */
    const val PINTEREST_TARGET_MIN_SDK = 29

    fun pinterest(): Array<Compatibility> = arrayOf(
        Compatibility(
            name = "Pinterest",
            packageName = PINTEREST_PACKAGE,
            apkFileType = ApkFileType.APK,
            appIconColor = PINTEREST_COLOR,
            signatures = setOf(PINTEREST_SIGNER_SHA256),
            targets = listOf(
                // Morphe holds one code for each ABI, refuses a second target of the same version,
                // and accepts an APK built as any code named here. Both builds run on every ABI,
                // so the key only picks the one Manager suggests: the newer build on 64-bit ARM,
                // which is nearly every phone.
                AppTarget(
                    version = PINTEREST_TARGET_VERSION,
                    versionCodes = mapOf(
                        SupportedAbi.ARM64_V8A to PINTEREST_TARGET_VERSION_CODE,
                        SupportedAbi.ARMEABI_V7A to PINTEREST_FIRST_VERSION_CODE,
                    ),
                    minSdk = PINTEREST_TARGET_MIN_SDK,
                ),
            ),
        ),
    )
}
