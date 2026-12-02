// Ported from Solvo37/VK-Video-Morphe-Patches (GPLv3), dev/solvo37/vkvideopatches/NativeSignaturePatch.kt.
package app.ru_apps.vkvideo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.rawResourcePatch
import app.ru_apps.vkvideo.Constants.VK_VIDEO

// Current-version smoke coverage applies only to this native patch, not to the
// other VK Video features. The merged arm64 2.0 APK patched and signed successfully;
// installation and startup remain unverified.
private val VK_VIDEO_NATIVE = Compatibility(
    name = "VK Video",
    packageName = "com.vk.vkvideo",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x0077FF,
    targets = VK_VIDEO.targets + AppTarget(
        version = "2.0",
        versionCode = 57450,
        minSdk = 28,
        isExperimental = true,
    ),
)

internal val vkCoreOriginalPattern = byteArrayOf(
    0x1f, 0x1c, 0x00, 0x72,
    0xe8.toByte(), 0x07, 0x00, 0xf9.toByte(),
    0x00, 0x05, 0x00, 0x54,
)

internal val vkCorePatchedPattern = byteArrayOf(
    0x1f, 0x1c, 0x00, 0x72,
    0xe8.toByte(), 0x07, 0x00, 0xf9.toByte(),
    0x00, 0x04, 0x00, 0x54,
)

private fun ByteArray.indexesOf(pattern: ByteArray): List<Int> {
    if (pattern.isEmpty() || size < pattern.size) return emptyList()

    val matches = mutableListOf<Int>()
    for (offset in 0..size - pattern.size) {
        var matchesPattern = true
        for (index in pattern.indices) {
            if (this[offset + index] != pattern[index]) {
                matchesPattern = false
                break
            }
        }
        if (matchesPattern) matches += offset
    }
    return matches
}

/** Fail before writing anything unless every present native library is supported. */
internal fun prepareVkCoreLibraries(libraries: Map<String, ByteArray>): Map<String, ByteArray> {
    require(libraries.isNotEmpty()) {
        "VK Video libvkcore.so is missing; merge the complete split set before applying this patch"
    }
    require(libraries.keys == setOf("arm64-v8a")) {
        "VK Video native signature patch supports arm64-v8a only; found ${libraries.keys.sorted().joinToString()}"
    }
    return libraries.mapValues { (_, original) ->
        require(original.size >= 20 &&
            original.copyOfRange(0, 4).contentEquals(byteArrayOf(0x7f, 0x45, 0x4c, 0x46)) &&
            original[4].toInt() == 2 && original[5].toInt() == 1 &&
            (original[18].toInt() and 0xff) == 183 && original[19].toInt() == 0) {
            "VK Video libvkcore.so must be a little-endian AArch64 ELF library"
        }
        val patchedOffsets = original.indexesOf(vkCorePatchedPattern)
        val originalOffsets = original.indexesOf(vkCoreOriginalPattern)
        when {
            patchedOffsets.size == 1 && originalOffsets.isEmpty() -> original.copyOf()
            originalOffsets.size == 1 && patchedOffsets.isEmpty() -> original.copyOf().also { bytes ->
                vkCorePatchedPattern.copyInto(bytes, originalOffsets.single())
            }
            else -> error(
                "Expected exactly one VK core signature-check pattern, found " +
                    "${originalOffsets.size} original and ${patchedOffsets.size} patched. " +
                    "The native fingerprint needs updating.",
            )
        }
    }
}

@Suppress("unused")
val bypassNativeSignatureCheckPatch = rawResourcePatch(
    name = "Bypass native signature check",
    description = "Patches the recognized arm64 libvkcore.so signature check in a complete VK Video APK. Experimental; startup must be verified on a device.",
    default = false,
) {
    compatibleWith(VK_VIDEO_NATIVE)

    execute {
        val libraryPath = Regex("^lib/([^/]+)/libvkcore\\.so$")
        val libraries = listApkEntries("lib/")
            .mapNotNull { path -> libraryPath.matchEntire(path)?.let { it.groupValues[1] to get(path) } }
            .toMap()
        val prepared = prepareVkCoreLibraries(libraries.mapValues { (_, file) -> file.readBytes() })
        prepared.forEach { (abi, bytes) ->
            libraries.getValue(abi).writeBytes(bytes)
        }
        println("Bypass native signature check: validated and patched arm64-v8a libvkcore.so")
    }
}
