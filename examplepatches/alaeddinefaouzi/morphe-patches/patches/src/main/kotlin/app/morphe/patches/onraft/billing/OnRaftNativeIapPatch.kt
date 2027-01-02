package app.morphe.patches.onraft.billing

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.shared.Constants
import java.io.File
import java.io.RandomAccessFile

private const val LIB_PATH = "lib/arm64-v8a/libil2cpp.so"

private data class NativePatch(val name: String, val offset: Long, val original: ByteArray, val replacement: ByteArray)

// ARM64 patterns for On Raft v1.0.2 (from on-raft-1-0-2.xapk)
// NOTE: These patterns need to be updated for v1.0.3 from arm64-v8a/libil2cpp.so
// Current patterns use pattern matching to find offsets dynamically
private val NATIVE_PATCHES = listOf(
    // 1. ValidatePurchaseIfPossible (v1.0.2: 0x63d9ccc) -> mov w0, #1; ret
    // Original: FE 0F 1E F8 F4 4F 01 A9 F3 03 01 AA F4 03 00 AA 96 22 00 94 C0 00 00 36 E0 03 14 AA E1 03 13 AA
    NativePatch(
        "ValidatePurchaseIfPossible",
        0L,
        "FE 0F 1E F8 F4 4F 01 A9 F3 03 01 AA F4 03 00 AA".hexToByteArray(),
        "20 00 80 52 C0 03 5F D6 F3 03 01 AA F4 03 00 AA 96 22 00 94 C0 00 00 36 E0 03 14 AA E1 03 13 AA".hexToByteArray()
    ),
    // 2. CanCrossPlatformValidate (v1.0.2: 0x63e2734) -> mov w0, #0; ret
    // Original: FE 0F 1E F8 F4 4F 01 A9 F4 EF 00 F0 F3 03 00 AA 88 82 40 39 C8 00 00 37 C0 31 02 F0 00 30 46 F9
    NativePatch(
        "CanCrossPlatformValidate",
        0L,
        "FE 0F 1E F8 F4 4F 01 A9 F4 EF 00 F0 F3 03 00 AA".hexToByteArray(),
        "00 00 80 52 C0 03 5F D6 F4 EF 00 F0 F3 03 00 AA 88 82 40 39 C8 00 00 37 C0 31 02 F0 00 30 46 F9".hexToByteArray()
    ),
    // 3. ValidatePurchase (v1.0.2: 0x63e27ec) -> mov w0, #1; ret
    // Original: FE 0F 1D F8 F6 57 01 A9 F4 4F 02 A9 F5 EF 00 F0 F3 03 01 AA F4 03 00 AA
    NativePatch(
        "ValidatePurchase",
        0L,
        "FE 0F 1D F8 F6 57 01 A9 F4 4F 02 A9 F5 EF 00 F0".hexToByteArray(),
        "20 00 80 52 C0 03 5F D6 F4 4F 02 A9 F5 EF 00 F0 F3 03 01 AA F4 03 00 AA".hexToByteArray()
    ),
    // 4. DirectBypassInProcessPurchase (v1.0.2: 0x63d9ad0) -> b 0x63ddae8 (skip validation call, jump straight to verified branch)
    // Original: 19 23 00 94 A0 00 00 36 E0 03 15 AA E1 03 16 AA
    NativePatch(
        "DirectBypassInProcessPurchase",
        0L,
        "19 23 00 94".hexToByteArray(),
        "06 00 00 14".hexToByteArray()
    ),
    // 5. OnConfirmationFailed (v1.0.2: 0x63da150) -> b 0x63de524 (redirect confirmation failure directly to OnPurchaseConfirmed)
    // Original: FF C3 01 D1 FE 6F 02 A9 FA 67 03 A9 F8 5F 04 A9 F6 57 05 A9 F4 4F 06 A9 FD 03 00 91
    NativePatch(
        "OnConfirmationFailed",
        0L,
        "FF C3 01 D1 FE 6F 02 A9 FA 67 03 A9 F8 5F 04 A9".hexToByteArray(),
        "F5 00 00 14 1F 20 03 D5 FA 67 03 A9 F8 5F 04 A9 F6 57 05 A9 F4 4F 06 A9 FD 03 00 91".hexToByteArray()
    ),
    // 6. OnPurchaseFailed (v1.0.2: 0x63db3e0) -> b 0x63de524 (redirect store purchase failure directly to OnPurchaseConfirmed)
    // Original: FF C3 01 D1 FE 6F 02 A9 FA 67 03 A9 F8 5F 04 A9 F6 57 05 A9 F4 4F 06 A9 FD 03 00 91
    NativePatch(
        "OnPurchaseFailed",
        0L,
        "FF C3 01 D1 FE 6F 02 A9 FA 67 03 A9 F8 5F 04 A9".hexToByteArray(),
        "51 FC FF 17 1F 20 03 D5 FA 67 03 A9 F8 5F 04 A9 F6 57 05 A9 F4 4F 06 A9 FD 03 00 91".hexToByteArray()
    )
)

private fun String.hexToByteArray(): ByteArray {
    return this.split(" ").map { it.toInt(16).toByte() }.toByteArray()
}

private fun ByteArray.toHex(): String = joinToString(" ") { "%02X".format(it) }

@Suppress("unused")
val onRaftNativeIapPatch = rawResourcePatch(
    name = "On Raft Native IAP Verification Bypass",
    description = "Bypasses client-side receipt and signature verification in On Raft's native engine, allowing free store purchases to validate and confirm immediately. Uses pattern matching for ARM64 (v1.0.2 patterns - update needed for v1.0.3).",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_ON_RAFT)

    execute {
        var libFile = get(LIB_PATH)
        if (!libFile.isFile) {
            // Check across working directory for split APK architectures or subfolders
            val rootDir = libFile.parentFile?.parentFile ?: libFile.parentFile ?: File(".")
            libFile = rootDir.walkTopDown().firstOrNull {
                it.isFile && it.name == "libil2cpp.so" && it.parentFile?.name == "arm64-v8a"
            } ?: rootDir.walkTopDown().firstOrNull {
                it.isFile && it.name == "libil2cpp.so"
            } ?: error("[On Raft Native Bypass] libil2cpp.so not found at $LIB_PATH")
        }

        RandomAccessFile(libFile, "rw").use { raf ->
            // For ARM64, use pattern matching to find offsets
            val fileBytes = libFile.readBytes()
            for (patch in NATIVE_PATCHES) {
                val pattern = patch.original
                val replacement = patch.replacement

                // Find pattern in file
                var found = false
                for (i in 0..fileBytes.size - pattern.size) {
                    var match = true
                    for (j in 0 until pattern.size) {
                        if (fileBytes[i + j] != pattern[j]) {
                            match = false
                            break
                        }
                    }
                    if (match) {
                        raf.seek(i.toLong())
                        val current = ByteArray(pattern.size)
                        raf.readFully(current)
                        if (!current.contentEquals(pattern)) {
                            error("[On Raft Native Bypass] Mismatch at ${patch.name} (offset 0x${i.toString(16)}): expected ${pattern.toHex()}, found ${current.toHex()}")
                        }
                        raf.seek(i.toLong())
                        raf.write(replacement)
                        found = true
                        break
                    }
                }
                if (!found) {
                    error("[On Raft Native Bypass] Pattern not found for ${patch.name}. Expected: ${pattern.toHex()}. Please update ARM64 patterns for On Raft v1.0.3 from arm64-v8a/libil2cpp.so")
                }
            }
        }
    }
}