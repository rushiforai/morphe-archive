package me.toidicakhia.patches.zalo

import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.ZALO_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.ZALO_COMPATIBILITY
import java.security.MessageDigest

private const val PATCH_NAME = "Zalo Bypass signature check"
private const val NATIVE_LIB_NAME = "libnative_utils.so"
private const val ARM64 = "arm64-v8a"
private const val ARMV7 = "armeabi-v7a"

internal const val ZALO_NATIVE_LIB_ARM64_SHA256 =
    "93e4426d45ee0a0648a2a0947f24b49cce2789cbdf85ba32caf0c1a008fbc24f"
internal const val ZALO_NATIVE_LIB_ARMV7_SHA256 =
    "02b9ea5e3201693b9894913fa86ef736a104326a40af5c64082d6b7e26208167"

internal data class NativePatch(
    val offset: Int,
    val expected: ByteArray,
    val replacement: ByteArray,
)

private fun patch(offset: Int, expected: String, replacement: String) = NativePatch(
    offset = offset,
    expected = expected.hexToBytes(),
    replacement = replacement.hexToBytes(),
)

internal fun zaloNativePatches(abi: String): List<NativePatch> = when (abi) {
    ARM64 -> listOf(
        // 0x36960: ZIP/certificate check used by InitializeConfig. Returning 0
        // reproduces the valid-signature path, so InitializeConfig returns
        // early instead of reporting apk_tampered.
        patch(0x36960, "ff8304d1fd7b0da9", "00008052c0035fd6"),
        // 0x36f24: fallback signature check used by InitializeConfig and
        // AESUtils. Return 1 (verified) so the AES static-value / key checks
        // keep working.
        patch(0x36f24, "ff8302d1fd7b04a9", "20008052c0035fd6"),
        // 0x37c2c: System.exit wrapper called by the native security paths.
        // Make it return instead of terminating the process.
        patch(0x37c2c, "fd7bbda9", "c0035fd6"),
    )

    ARMV7 -> listOf(
        // ARMv7 equivalents of the three arm64 patches above.
        patch(0x230c4, "f0b503af", "00207047"),
        patch(0x234ac, "f0b503af", "01207047"),
        patch(0x23ce0, "f0b5", "7047"),
    )

    else -> throw PatchException("$PATCH_NAME: unsupported Zalo native ABI $abi.")
}

internal fun patchZaloNativeUtils(original: ByteArray, abi: String): ByteArray {
    val expectedSha = when (abi) {
        ARM64 -> ZALO_NATIVE_LIB_ARM64_SHA256
        ARMV7 -> ZALO_NATIVE_LIB_ARMV7_SHA256
        else -> throw PatchException("$PATCH_NAME: unsupported Zalo native ABI $abi.")
    }
    val actualSha = sha256Hex(original)
    if (actualSha != expectedSha) {
        throw PatchException(
            "$PATCH_NAME: unexpected libnative_utils.so ($abi) SHA-256 ($actualSha); " +
                "this patch targets Zalo 26.12.02.r1.",
        )
    }
    return applyZaloNativePatches(original, abi)
}

internal fun applyZaloNativePatches(original: ByteArray, abi: String): ByteArray {
    val patches = zaloNativePatches(abi)
    val out = original.copyOf()
    for (patch in patches) {
        if (patch.expected.size != patch.replacement.size) {
            throw PatchException("$PATCH_NAME: replacement size mismatch at 0x${patch.offset.toString(16)}.")
        }
        if (patch.offset < 0 || patch.offset + patch.expected.size > original.size) {
            throw PatchException("$PATCH_NAME: patch offset 0x${patch.offset.toString(16)} is out of range.")
        }
        val actual = original.copyOfRange(patch.offset, patch.offset + patch.expected.size)
        if (!actual.contentEquals(patch.expected)) {
            throw PatchException(
                "$PATCH_NAME: unexpected bytes at 0x${patch.offset.toString(16)} in libnative_utils.so ($abi): " +
                    actual.toHex(),
            )
        }
        System.arraycopy(patch.replacement, 0, out, patch.offset, patch.replacement.size)
    }
    return out
}

private fun String.hexToBytes(): ByteArray = chunked(2).map { it.toInt(16).toByte() }.toByteArray()

private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

private fun sha256Hex(data: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }

@Suppress("unused")
val zaloBypassSignatureCheckPatch = resourcePatch(
    name = "Bypass signature check",
    description = "Bypasses Zalo's native APK signature check in libnative_utils.so (arm64-v8a, armeabi-v7a) " +
        "so re-signed/repacked builds start without reporting apk_tampered or exiting.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY, ZALO_APKS_COMPATIBILITY)

    execute {
        val entries = listApkEntries("lib/")
        val supportedPaths = linkedMapOf(
            ARM64 to "lib/$ARM64/$NATIVE_LIB_NAME",
            ARMV7 to "lib/$ARMV7/$NATIVE_LIB_NAME",
        )
        val patched = mutableListOf<String>()
        for ((abi, path) in supportedPaths) {
            if (path !in entries) continue
            val library = resourceFile(path, copy = true)
            if (!library.exists()) continue
            library.writeBytes(patchZaloNativeUtils(library.readBytes(), abi))
            patched += abi
        }

        val unsupported = entries.filter { entry ->
            entry.endsWith("/$NATIVE_LIB_NAME") &&
                entry.startsWith("lib/") &&
                entry !in supportedPaths.values
        }
        if (unsupported.isNotEmpty()) {
            throw PatchException(
                "$PATCH_NAME: unsupported libnative_utils.so ABI(s): ${unsupported.joinToString()}. " +
                    "This patch supports arm64-v8a and armeabi-v7a.",
            )
        }
        if (patched.isEmpty()) {
            throw PatchException(
                "$PATCH_NAME: no supported libnative_utils.so was found " +
                    "(expected one of ${supportedPaths.values.joinToString()}).",
            )
        }
    }
}
