package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativePatcher

internal object StepsAppBuild {
    const val packageName = "com.stepsappgmbh.stepsapp"
    const val nativePath = "lib/arm64-v8a/librenderscript-toolkit.so"
    const val stockNativeSha256 = "c0422aaaceeda2c60585256e3fdfaf3130e90753bb32b02986e753a531bf21a0"

    val builds: List<StepsAppProfile> get() = listOf(StepsAppRelease.build)

    val compatibility: Compatibility get() = Compatibility(
        packageName = packageName,
        name = "StepsApp",
        targets = builds.map { build -> AppTarget(
            version = build.version,
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to build.versionCode.toInt()),
            minSdk = 29,
            isExperimental = false,
        ) },
    )

    fun forMetadata(metadata: PackageMetadata): StepsAppProfile = builds.singleOrNull {
        metadata.packageName == packageName && metadata.versionName == it.version &&
            metadata.versionCode == it.versionCode
    } ?: throw PatchException("Only analyzed StepsApp ARM64 builds are accepted: " +
        builds.joinToString { "${it.version} (${it.versionCode})" })

    fun forAsset(asset: ByteArray): StepsAppProfile {
        val hash = NativePatcher.sha256(asset)
        return builds.singleOrNull { it.startupSha256 == hash }
            ?: throw PatchException("StepsApp startup asset differs from the analyzed originals.")
    }

    fun requireHash(bytes: ByteArray, expected: String, label: String) {
        if (NativePatcher.sha256(bytes) != expected) {
            throw PatchException("StepsApp $label differs from the analyzed original.")
        }
    }
}

internal data class StepsAppProfile(
    val version: String,
    val versionCode: String,
    val startupAsset: String,
    val startupSha256: String,
    val recoveredDexSha256: String,
    val recoveredDexOffset: Int,
    val recoveredDexSize: Int,
    val inputHashes: Map<String, String>,
    val bindings: List<PairipStrings.Binding>,
    val premium: PremiumEdits.Symbols,
    val sdkSpecs: List<SdkCallbacks.Spec>,
)
