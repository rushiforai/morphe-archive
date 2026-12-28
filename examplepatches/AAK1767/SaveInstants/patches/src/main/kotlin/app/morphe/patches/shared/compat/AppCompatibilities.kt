/*
 * Forked from:
 * https://github.com/icysymmetra/tiktok-patches-for-morphe/blob/main/patches/src/main/kotlin/app/morphe/patches/shared/compat/AppCompatibilities.kt
 *
 * Modified for Hushfacebook (Facebook), 2026, for HushGram (Instagram), 2026, and trimmed for the
 * standalone Save Instants patch.
 *
 * Central Morphe `Compatibility` metadata so Morphe Manager shows human-readable app names.
 *
 * TO SUPPORT A NEW INSTAGRAM VERSION: see docs/UPDATING.md and add the verified build to the targets.
 */
package app.morphe.patches.shared.compat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

internal object AppCompatibilities {
    /** Instagram's magenta, the middle of its icon gradient. */
    private const val INSTAGRAM_COLOR = 0xE1306C

    const val INSTAGRAM_PACKAGE = "com.instagram.android"

    /**
     * SHA-256 of Instagram's original signing certificate (CN=Kevin Systrom, O=Instagram Inc): the
     * "certificate SHA-256 digest" `apksigner verify --print-certs` prints for the v3.0 signer of a
     * genuine build, which Android 7 to 12L check. Morphe Manager holds an APK picked from storage
     * to these and warns before patching one another key signed.
     */
    const val INSTAGRAM_SIGNER_SHA256 = "5f3e50f435583c9ae626302a71f7340044087a7e2c60adacfc254205a993e305"

    /**
     * SHA-256 of Meta's newer certificate (CN=Meta Platforms Inc.), the APK Signature Scheme v3.1
     * signer Android 13 and newer check. Its lineage is authorized by the original key.
     */
    const val META_ROTATED_SIGNER_SHA256 = "3a10c50c18ba937506c2875e9047be74f8fd8b86fae2ff9feaa50a81fcb4c014"

    /** The baseline Instagram release supported by this patch. */
    const val INSTAGRAM_TARGET_VERSION = "456.0.0.53.78"

    /** The version code of the arm64-v8a build of [INSTAGRAM_TARGET_VERSION] (APKMirror's arm64-v8a bundle). */
    const val INSTAGRAM_TARGET_VERSION_CODE = 386214574

    /** The other ABIs' builds of the same release, each with its own version code. */
    const val INSTAGRAM_TARGET_VERSION_CODE_ARMEABI_V7A = 386214562
    const val INSTAGRAM_TARGET_VERSION_CODE_X86 = 386214575

    /** Each declared ABI's build of [INSTAGRAM_TARGET_VERSION]. */
    val INSTAGRAM_TARGET_VERSION_CODES = mapOf(
        SupportedAbi.ARM64_V8A to INSTAGRAM_TARGET_VERSION_CODE,
        SupportedAbi.ARMEABI_V7A to INSTAGRAM_TARGET_VERSION_CODE_ARMEABI_V7A,
        SupportedAbi.X86 to INSTAGRAM_TARGET_VERSION_CODE_X86,
    )

    /** Instagram's own floor, Android 9. */
    const val INSTAGRAM_TARGET_MIN_SDK = 28

    /** Every ABI loading the extension needs Android 9 APIs. */
    const val INSTAGRAM_RUNTIME_MIN_SDK = 28

    fun instagram(): Array<Compatibility> = arrayOf(
        Compatibility(
            name = "Instagram",
            packageName = INSTAGRAM_PACKAGE,
            apkFileType = ApkFileType.APK,
            appIconColor = INSTAGRAM_COLOR,
            signatures = setOf(INSTAGRAM_SIGNER_SHA256, META_ROTATED_SIGNER_SHA256),
            targets = listOf(
                AppTarget(
                    version = "460.0.0.45.74",
                    versionCodes = mapOf(SupportedAbi.ARM64_V8A to 386614099),
                    minSdk = INSTAGRAM_TARGET_MIN_SDK,
                ),
                AppTarget(
                    version = "458.0.0.58.163",
                    versionCodes = mapOf(SupportedAbi.ARM64_V8A to 386421780),
                    minSdk = INSTAGRAM_TARGET_MIN_SDK,
                ),
                AppTarget(
                    version = "457.0.0.55.73",
                    versionCodes = mapOf(SupportedAbi.ARM64_V8A to 386314341),
                    minSdk = INSTAGRAM_TARGET_MIN_SDK,
                ),
                AppTarget(
                    version = INSTAGRAM_TARGET_VERSION,
                    versionCodes = INSTAGRAM_TARGET_VERSION_CODES,
                    minSdk = INSTAGRAM_TARGET_MIN_SDK,
                ),
            ),
        ),
    )
}
