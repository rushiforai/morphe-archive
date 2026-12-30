package io.github.wunderwungiel.patches.flame

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativePatcher

internal object FlameBuild {
    private const val packageName = "com.aura.streaktracker"
    private const val version = "1.16.4"
    private const val versionCode = 105
    const val assetPath = "assets/index.android.bundle"
    const val originalSha256 = "1f05925446e0c7d81366331408cebcacab5923d68d6d068b832dbaea30a6ba51"
    const val patchedSha256 = "da7312b6be31d42f6051d9ab78c434b85661764b79c9fd2a5b778f4ac1c47a23"
    const val startupDexPath = "classes2.dex"
    private const val startupDexSha256 = "ea58dd4a806c07233ce9409117d838e984b26e92bd1fa4330b0ae5e1dc4870bb"

    val compatibility = Compatibility(
        packageName = packageName,
        name = "Habit Tracker - Flame",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFF5504,
        signatures = setOf("96e238c12937a4eda1bf44e605b4c66aa3e8844765bf171e30c574b6824b31d2"),
        targets = listOf(AppTarget(
            version = version,
            // The base APK is shared by the ARM64 and ARMv7 splits.
            versionCodes = mapOf(
                SupportedAbi.ARM64_V8A to versionCode,
                SupportedAbi.ARMEABI_V7A to versionCode,
            ),
            minSdk = 29,
            isExperimental = false,
        )),
    )

    fun validate(metadata: PackageMetadata) {
        if (metadata.packageName != packageName || metadata.versionName != version ||
            metadata.versionCode != versionCode.toString()) {
            throw PatchException("Only the analyzed Flame $version ($versionCode) build is accepted.")
        }
    }

    fun validateStartupDex(original: ByteArray) {
        if (NativePatcher.sha256(original) != startupDexSha256) {
            throw PatchException("Flame startup DEX differs from the analyzed original.")
        }
    }
}
