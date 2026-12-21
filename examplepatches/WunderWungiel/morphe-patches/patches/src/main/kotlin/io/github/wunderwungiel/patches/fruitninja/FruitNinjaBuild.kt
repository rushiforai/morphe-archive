package io.github.wunderwungiel.patches.fruitninja

import app.morphe.patcher.PackageMetadata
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

internal object FruitNinjaBuild {
    private const val packageName = "com.halfbrick.fruitninja"
    const val version = "2.4.6"
    const val versionCode = 54474303
    const val minSdk = 16
    const val libraryPath = "lib/arm64-v8a/libmortargame.so"
    const val originalSha256 = "67e6d84e4ac77acbfd6822030cbcfed7573433224984eede0784c4dd8b41257f"
    const val patchedSha256 = "696d1bbca29abfba21a0ff832428ac50b42dd8456d5e0fce6d62f6aa8c9c14fc"
    val compatibility = Compatibility(
        packageName = packageName,
        name = "Fruit Ninja Classic",
        targets = listOf(AppTarget(
            version = version,
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to versionCode),
            minSdk = minSdk,
            isExperimental = false,
        )),
    )

    fun validate(metadata: PackageMetadata) {
        if (metadata.packageName != packageName || metadata.versionName != version ||
            metadata.versionCode != versionCode.toString()) {
            throw PatchException("Only the analyzed Fruit Ninja Classic $version ($versionCode) build is accepted.")
        }
    }
}

internal object RefreshRateEdits {
    // GameTaskUpdate(float, bool) at file offset 0x9dbf08 compares real dt with the
    // threshold at 0x1334044 and falls back to the fixed step at 0x1334040. Lower both
    // while keeping fallback = threshold * 0.94 so every refresh rate up to 1000 Hz
    // follows real time. The two constants are read only by that function.
    val build = NativeBuild(
        version = FruitNinjaBuild.version,
        versionCode = FruitNinjaBuild.versionCode,
        abi = SupportedAbi.ARM64_V8A,
        minSdk = FruitNinjaBuild.minSdk,
        originalSha256 = FruitNinjaBuild.originalSha256,
        patchedSha256 = FruitNinjaBuild.patchedSha256,
        edits = listOf(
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
        ),
    )

    fun apply(original: ByteArray): ByteArray = NativePatcher.apply(original, listOf(build))
}
