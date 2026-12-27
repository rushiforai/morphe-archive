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
    private const val version = "1.16.3"
    private const val versionCode = 103
    const val assetPath = "assets/index.android.bundle"
    const val originalSha256 = "622c1c4ce5a4b25ae72f15f100d1844dc8da1fbed5a738225ff25380cbd9e98c"
    const val patchedSha256 = "a2ca8cac5afdb2837aca95b529ddc8eefa4988a678afbb665f34ea36be44edf5"
    const val startupDexPath = "classes2.dex"
    private const val startupDexSha256 = "a05b506b0da901f3ca73828cf425764e66c9f9734b53cb66db389f3604285231"

    val compatibility = Compatibility(
        packageName = packageName,
        name = "Habit Tracker - Flame",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF5504,
        signatures = setOf("96e238c12937a4eda1bf44e605b4c66aa3e8844765bf171e30c574b6824b31d2"),
        targets = listOf(AppTarget(
            version = version,
            // The base APK's edited files are byte-identical in the ARM64 and ARMv7 downloads.
            versionCodes = mapOf(
                SupportedAbi.ARM64_V8A to versionCode,
                SupportedAbi.ARMEABI_V7A to versionCode,
            ),
            minSdk = 32,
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
