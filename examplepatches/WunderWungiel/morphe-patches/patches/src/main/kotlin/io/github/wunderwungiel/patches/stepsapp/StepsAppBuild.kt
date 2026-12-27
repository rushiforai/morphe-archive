package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativePatcher

/** ABIs with analyzed PairIP libraries and the official Cloudy 0.7.1 toolkit that replaces the wrapped one. */
internal enum class StepsAppAbi(val abi: SupportedAbi, val directory: String, val stockToolkitSha256: String) {
    ARM64(SupportedAbi.ARM64_V8A, "arm64-v8a", "c0422aaaceeda2c60585256e3fdfaf3130e90753bb32b02986e753a531bf21a0"),
    ARMV7(SupportedAbi.ARMEABI_V7A, "armeabi-v7a", "d79dfb9a96a35199998b442915af93be3ad10cb99040881783875ae5ad4ee667");

    val pairipPath get() = "lib/$directory/libpairipcore.so"
    val toolkitPath get() = "lib/$directory/librenderscript-toolkit.so"

    fun stockToolkit(): ByteArray {
        val stock = StepsAppAbi::class.java.getResourceAsStream("/stepsapp/$directory/librenderscript-toolkit.so")
            ?.use { it.readBytes() } ?: throw PatchException("Missing the official Cloudy 0.7.1 native dependency.")
        StepsAppBuild.requireHash(stock, stockToolkitSha256, "Cloudy replacement")
        return stock
    }
}

internal object StepsAppBuild {
    const val packageName = "com.stepsappgmbh.stepsapp"

    val builds: List<StepsAppProfile> get() = listOf(StepsAppRelease.build)

    val compatibility: Compatibility get() = Compatibility(
        packageName = packageName,
        name = "StepsApp",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00CFFF,
        signatures = setOf("63e7caf7c3f7ba0c038b9956d1d05481afc84620bb69475410c52af28c4dcb69"),
        targets = builds.map { build -> AppTarget(
            version = build.version,
            versionCodes = StepsAppAbi.entries.associate { it.abi to build.versionCode.toInt() },
            minSdk = 32,
            isExperimental = false,
        ) },
    )

    fun forMetadata(metadata: PackageMetadata): StepsAppProfile = builds.singleOrNull {
        metadata.packageName == packageName && metadata.versionName == it.version &&
            metadata.versionCode == it.versionCode
    } ?: throw PatchException("Only analyzed StepsApp builds are accepted: " +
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
    /** Base APK entries, identical for every ABI. */
    val inputHashes: Map<String, String>,
    val nativeHashes: Map<StepsAppAbi, Map<String, String>>,
    val bindings: List<PairipStrings.Binding>,
    val premium: PremiumEdits.Symbols,
    val sdkSpecs: List<SdkCallbacks.Spec>,
)
