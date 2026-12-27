package io.github.wunderwungiel.patches.fruitninja

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativeBuild
import io.github.wunderwungiel.patches.shared.native.NativeEdit
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.NativePattern
import io.github.wunderwungiel.patches.shared.native.NativeReplacement
import io.github.wunderwungiel.patches.shared.native.hex

/** Each ABI is a separate APK with its own version code. */
internal enum class FruitNinjaBuild(
    val abi: SupportedAbi,
    val versionCode: Int,
    val libraryPath: String,
    val originalSha256: String,
    val patchedSha256: String,
) {
    ARM64(
        abi = SupportedAbi.ARM64_V8A,
        versionCode = 54474303,
        libraryPath = "lib/arm64-v8a/libmortargame.so",
        originalSha256 = "67e6d84e4ac77acbfd6822030cbcfed7573433224984eede0784c4dd8b41257f",
        patchedSha256 = "696d1bbca29abfba21a0ff832428ac50b42dd8456d5e0fce6d62f6aa8c9c14fc",
    ),
    ARMV7(
        abi = SupportedAbi.ARMEABI_V7A,
        versionCode = 54474301,
        libraryPath = "lib/armeabi-v7a/libmortargame.so",
        originalSha256 = "7bfcd85754ad5981c07d99560eea760c7118adf3f0b9668c5f4508349a7cd06f",
        patchedSha256 = "2ec8c419b1f5658e05b1794dde3675d74fe6521dfe65bb9c2c31c88e742aa92c",
    );

    companion object {
        private const val packageName = "com.halfbrick.fruitninja"
        const val version = "2.4.6"
        const val minSdk = 16
        val compatibility = Compatibility(
            packageName = packageName,
            name = "Fruit Ninja Classic",
            apkFileType = ApkFileType.APK,
            appIconColor = 0x563019,
            signatures = setOf("c3e0ef6a2f0ab978a9bbea30af5e216a8140037ab9349cadadbd34862cf316b9"),
            targets = listOf(AppTarget(
                version = version,
                versionCodes = entries.associate { it.abi to it.versionCode },
                minSdk = minSdk,
                isExperimental = false,
            )),
        )

        fun forMetadata(metadata: PackageMetadata): FruitNinjaBuild = entries.singleOrNull {
            metadata.packageName == packageName && metadata.versionName == version &&
                metadata.versionCode == it.versionCode.toString()
        } ?: throw PatchException("Only the analyzed Fruit Ninja Classic $version builds are accepted: " +
            entries.joinToString { "${it.versionCode} (${it.abi})" })
    }
}

internal object RefreshRateEdits {
    // GameTaskUpdate(float, bool) compares real dt with a threshold and falls back to a fixed
    // step. Lower both while keeping fallback = threshold * 0.94 so every refresh rate up to
    // 1000 Hz follows real time. The two constants are read only by that function. They are
    // adjacent in both libraries: at 0x1334040 in ARM64 .rodata, and at 0x7c579c in the
    // function's own literal pool in ARMv7.
    val edits = listOf(
        NativeEdit(
            name = "fixed fallback step",
            pattern = NativePattern(hex("eba77f3cb9fc873c")),
            before = hex("eba77f3c"),
            replacement = NativeReplacement.Bytes(hex("556a763a")),
        ),
        NativeEdit(
            name = "frame time threshold",
            pattern = NativePattern(hex("eba77f3cb9fc873c")),
            before = hex("b9fc873c"),
            replacement = NativeReplacement.Bytes(hex("6f12833a")),
            offset = 4,
        ),
    )

    fun apply(original: ByteArray, build: FruitNinjaBuild): ByteArray = NativePatcher.apply(original, listOf(NativeBuild(
        version = FruitNinjaBuild.version,
        versionCode = build.versionCode,
        abi = build.abi,
        minSdk = FruitNinjaBuild.minSdk,
        originalSha256 = build.originalSha256,
        patchedSha256 = build.patchedSha256,
        edits = edits,
    )))
}
