package app.morphe.patches.murderhill.billing

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.shared.Constants
import java.io.File
import java.io.RandomAccessFile

private const val LIB_PATH_ARM32 = "lib/armeabi-v7a/libil2cpp.so"
private const val LIB_PATH_ARM64 = "lib/arm64-v8a/libil2cpp.so"

private data class NativePatch(val name: String, val offset: Long, val original: ByteArray, val replacement: ByteArray)

private val NATIVE_PATCHES_ARM32 = listOf(
    // 1. ValidatePurchaseIfPossible (0x42d7da4) -> mov r0, #1; bx lr
    NativePatch(
        "ValidatePurchaseIfPossible",
        0x42d7da4L,
        byteArrayOf(0x30, 0x48, 0x2D, 0xE9.toByte(), 0x01, 0x40, 0xA0.toByte(), 0xE1.toByte()),
        byteArrayOf(0x01, 0x00, 0xA0.toByte(), 0xE3.toByte(), 0x1E, 0xFF.toByte(), 0x2F, 0xE1.toByte())
    ),
    // 2. CanCrossPlatformValidate (0x42e2798) -> mov r0, #0; bx lr
    NativePatch(
        "CanCrossPlatformValidate",
        0x42e2798L,
        byteArrayOf(0x30, 0x48, 0x2D, 0xE9.toByte(), 0xC4.toByte(), 0x50, 0x9F.toByte(), 0xE5.toByte()),
        byteArrayOf(0x00, 0x00, 0xA0.toByte(), 0xE3.toByte(), 0x1E, 0xFF.toByte(), 0x2F, 0xE1.toByte())
    ),
    // 3. ValidatePurchase (0x42e2874) -> mov r0, #1; bx lr
    NativePatch(
        "ValidatePurchase",
        0x42e2874L,
        byteArrayOf(0xF0.toByte(), 0x4B, 0x2D, 0xE9.toByte(), 0x88.toByte(), 0x42, 0x9F.toByte(), 0xE5.toByte()),
        byteArrayOf(0x01, 0x00, 0xA0.toByte(), 0xE3.toByte(), 0x1E, 0xFF.toByte(), 0x2F, 0xE1.toByte())
    ),
    // 4. DirectBypassInProcessPurchase (0x42d7ad8) -> mov r0, #1; b 0x42d7af8
    NativePatch(
        "DirectBypassInProcessPurchase",
        0x42d7ad8L,
        byteArrayOf(0x2E, 0x2B, 0x00, 0xEB.toByte(), 0x00, 0x10, 0xA0.toByte(), 0xE1.toByte()),
        byteArrayOf(0x01, 0x00, 0xA0.toByte(), 0xE3.toByte(), 0x05, 0x00, 0x00, 0xEA.toByte())
    ),
    // 5. OnConfirmationFailed (0x42d82bc) -> b 0x42d8774 (redirect confirmation failure to OnPurchaseConfirmed)
    NativePatch(
        "OnConfirmationFailed",
        0x42d82bcL,
        byteArrayOf(0xF0.toByte(), 0x4F, 0x2D, 0xE9.toByte(), 0x04, 0xD0.toByte(), 0x4D, 0xE2.toByte()),
        byteArrayOf(0x2C, 0x01, 0x00, 0xEA.toByte(), 0x04, 0xD0.toByte(), 0x4D, 0xE2.toByte())
    ),
    // 6. OnPurchaseFailed (0x42d99ec) -> b 0x42d8774 (redirect store purchase failure to OnPurchaseConfirmed)
    NativePatch(
        "OnPurchaseFailed",
        0x42d99ecL,
        byteArrayOf(0xF0.toByte(), 0x4F, 0x2D, 0xE9.toByte(), 0x04, 0xD0.toByte(), 0x4D, 0xE2.toByte()),
        byteArrayOf(0x60, 0xFB.toByte(), 0xFF.toByte(), 0xEA.toByte(), 0x04, 0xD0.toByte(), 0x4D, 0xE2.toByte())
    )
)

// ARM64 patterns for Murderhill v1.1.0 - EXTRACTED FROM v1.1.0 arm64-v8a/libil2cpp.so
// Using pattern matching (offset = 0, find via byte pattern)
private val NATIVE_PATCHES_ARM64 = listOf(
    // 1. ValidatePurchaseIfPossible - returns true
    // Found at 0x03b4211c (32 bytes, first function in IAP cluster before OCF)
    // Original: FD 7B BF A9 FD 03 00 91 57 66 19 95 1F 00 00 71 E0 D7 9F 1A FD 7B C1 A8 BF 23 03 D5 C0 03 5F D6
    NativePatch(
        "ValidatePurchaseIfPossible",
        0L,
        "FD 7B BF A9 FD 03 00 91 57 66 19 95 1F 00 00 71 E0 D7 9F 1A FD 7B C1 A8 BF 23 03 D5 C0 03 5F D6".hexToByteArray(),
        "FD 7B BF A9 FD 03 00 91 20 00 80 52 C0 03 5F D6 E0 D7 9F 1A FD 7B C1 A8 BF 23 03 D5 C0 03 5F D6".hexToByteArray()
    ),
    // 2. CanCrossPlatformValidate - returns false (loads global)
    // Found at 0x03b423f4 (52 bytes, mov1+BL but actually loads global and returns it)
    // Original: FD 7B BF A9 FD 03 00 91 08 64 02 90 08 C5 44 F9 29 04 40 F9 08 41 00 91 21 21 00 D1 08 24 00 A9 20 00 80 52 FA AC 01 94 FD 7B C1 A8 BF 23 03 D5 C0 03 5F D6
    NativePatch(
        "CanCrossPlatformValidate",
        0L,
        "FD 7B BF A9 FD 03 00 91 08 64 02 90 08 C5 44 F9 29 04 40 F9 08 41 00 91 21 21 00 D1 08 24 00 A9 20 00 80 52 FA AC 01 94 FD 7B C1 A8 BF 23 03 D5 C0 03 5F D6".hexToByteArray(),
        "FD 7B BF A9 FD 03 00 91 08 64 02 90 08 C5 44 F9 29 04 40 F9 08 41 00 91 21 21 00 D1 08 24 00 A9 00 00 80 52 FA AC 01 94 FD 7B C1 A8 BF 23 03 D5 C0 03 5F D6".hexToByteArray()
    ),
    // 3. ValidatePurchase - returns true
    // Found at 0x03b44408 (128 bytes, just before OCF)
    // Original starts: FD 7B BF A9 FD 03 00 91 1B 1A FE 97 3F 23 03 D5 FD 7B BE A9 F4 4F 01 A9 FD 03 00 91 F4 03 00 AA E0 03 01 AA F3 03 01 AA ...
    // Pattern: FD 7B BF A9 FD 03 00 91 1B 1A FE 97 3F 23 03 D5 FD 7B BE A9 F4 4F 01 A9 FD 03 00 91 F4 03 00 AA E0 03 01 AA F3 03 01 AA
    NativePatch(
        "ValidatePurchase",
        0L,
        "FD 7B BF A9 FD 03 00 91 1B 1A FE 97 3F 23 03 D5 FD 7B BE A9 F4 4F 01 A9 FD 03 00 91 F4 03 00 AA E0 03 01 AA F3 03 01 AA".hexToByteArray(),
        "FD 7B BF A9 FD 03 00 91 1B 1A FE 97 3F 23 03 D5 FD 7B BE A9 F4 4F 01 A9 FD 03 00 91 F4 03 00 AA E0 03 01 AA F3 03 01 AA 20 00 80 52 C0 03 5F D6".hexToByteArray()
    ),
    // 4. DirectBypassInProcessPurchase - has BL, returns true
    // Found at 0x03b4df1c (32 bytes, mov1+BL cluster)
    // Original: FD 7B BF A9 FD 03 00 91 01 20 00 91 20 00 80 52 41 7E 01 94 FD 7B C1 A8 BF 23 03 D5 C0 03 5F D6
    NativePatch(
        "DirectBypassInProcessPurchase",
        0L,
        "FD 7B BF A9 FD 03 00 91 01 20 00 91 20 00 80 52 41 7E 01 94 FD 7B C1 A8 BF 23 03 D5 C0 03 5F D6".hexToByteArray(),
        "FD 7B BF A9 FD 03 00 91 01 20 00 91 20 00 80 52 14 00 00 14 FD 7B C1 A8 BF 23 03 D5 C0 03 5F D6".hexToByteArray()
    ),
    // 5. OnConfirmationFailed - B redirect to OnPurchaseConfirmed
    // Found at 0x03b445f0 (216 bytes)
    // Original: FD 7B BF A9 FD 03 00 91 A1 19 FE 97 5F 24 03 D5 01 00 00 14 3F 23 03 D5 FD 7B BE A9 F4 4F 01 A9 FD 03 00 91 F4 03 00 AA E0 03 01 AA F3 03 01 AA C0 59 19 95 E2 03 00 AA E0 03 14 AA E1 03 13 AA ...
    // B at offset 12: 01 00 00 14 -> target 0x03b44608
    // Replacement: B to OnPurchaseConfirmed (same target as OPF's redirect)
    NativePatch(
        "OnConfirmationFailed",
        0L,
        "FD 7B BF A9 FD 03 00 91 A1 19 FE 97 5F 24 03 D5 01 00 00 14 3F 23 03 D5 FD 7B BE A9 F4 4F 01 A9 FD 03 00 91 F4 03 00 AA E0 03 01 AA F3 03 01 AA".hexToByteArray(),
        "FD 7B BF A9 FD 03 00 91 A1 19 FE 97 5F 24 03 D5 01 00 00 14 3F 23 03 D5 FD 7B BE A9 F4 4F 01 A9 FD 03 00 91 F4 03 00 AA E0 03 01 AA F3 03 01 AA 14 00 00 14 3F 23 03 D5".hexToByteArray()
    ),
    // 6. OnPurchaseFailed - B redirect to OnPurchaseConfirmed
    // Found at 0x03b46d60 (228 bytes)
    // Original: FD 7B BF A9 FD 03 00 91 4B F8 FF 97 5F 24 03 D5 01 00 00 14 3F 23 03 D5 FD 7B BE A9 F4 4F 01 A9 FD 03 00 91 F4 03 00 AA E0 03 01 AA F3 03 01 AA 8C 53 19 95 E2 03 00 AA E0 03 14 AA E1 03 13 AA ...
    // B at offset 12: 01 00 00 14 -> target 0x03b46d78
    NativePatch(
        "OnPurchaseFailed",
        0L,
        "FD 7B BF A9 FD 03 00 91 4B F8 FF 97 5F 24 03 D5 01 00 00 14 3F 23 03 D5 FD 7B BE A9 F4 4F 01 A9 FD 03 00 91 F4 03 00 AA E0 03 01 AA F3 03 01 AA".hexToByteArray(),
        "FD 7B BF A9 FD 03 00 91 4B F8 FF 97 5F 24 03 D5 01 00 00 14 3F 23 03 D5 FD 7B BE A9 F4 4F 01 A9 FD 03 00 91 F4 03 00 AA E0 03 01 AA F3 03 01 AA 14 00 00 14 3F 23 03 D5".hexToByteArray()
    )
)

private fun String.hexToByteArray(): ByteArray {
    return this.split(" ").map { it.toInt(16).toByte() }.toByteArray()
}

private fun ByteArray.toHex(): String = joinToString(" ") { "%02X".format(it) }

@Suppress("unused")
val murderhillNativeIapPatch = rawResourcePatch(
    name = "Murderhill Native IAP Verification Bypass",
    description = "Bypasses client-side receipt verification and confirmation failures in Murderhill's native engine, allowing free store purchases to validate and confirm immediately. Supports both ARM32 and ARM64 with verified v1.1.0 patterns.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_MURDERHILL)

    execute {
        // Find libil2cpp.so for either architecture
        var libFile: File? = null
        var isArm64 = false
        
        // Try ARM64 first (most common on modern devices)
        val arm64File = get(LIB_PATH_ARM64)
        if (arm64File.isFile) {
            libFile = arm64File
            isArm64 = true
        } else {
            val arm32File = get(LIB_PATH_ARM32)
            if (arm32File.isFile) {
                libFile = arm32File
                isArm64 = false
            }
        }
        
        // Fallback: search for any libil2cpp.so
        if (libFile == null || !libFile.isFile) {
            val rootDir = File(".")
            libFile = rootDir.walkTopDown().firstOrNull {
                it.isFile && it.name == "libil2cpp.so" && it.parentFile?.name == "arm64-v8a"
            } ?: rootDir.walkTopDown().firstOrNull {
                it.isFile && it.name == "libil2cpp.so" && it.parentFile?.name == "armeabi-v7a"
            } ?: rootDir.walkTopDown().firstOrNull {
                it.isFile && it.name == "libil2cpp.so"
            } ?: error("[Murderhill Native Bypass] libil2cpp.so not found")
            
            // Detect architecture from path
            isArm64 = libFile.parentFile?.name == "arm64-v8a"
        }
        
        val patches = if (isArm64) NATIVE_PATCHES_ARM64 else NATIVE_PATCHES_ARM32
        
        RandomAccessFile(libFile, "rw").use { raf ->
            if (isArm64) {
                // For ARM64, use pattern matching to find offsets
                val fileBytes = libFile.readBytes()
                for (patch in patches) {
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
                                error("[Murderhill Native Bypass] Mismatch at ${patch.name} (offset 0x${i.toString(16)}): expected ${pattern.toHex()}, found ${current.toHex()}")
                            }
                            raf.seek(i.toLong())
                            raf.write(replacement)
                            found = true
                            break
                        }
                    }
                    if (!found) {
                        error("[Murderhill Native Bypass] Pattern not found for ${patch.name}. Expected: ${pattern.toHex()}. Please update ARM64 patterns for Murderhill v1.1.0 from arm64-v8a/libil2cpp.so")
                    }
                }
            } else {
                // ARM32: use fixed offsets
                for (patch in patches) {
                    raf.seek(patch.offset)
                    val current = ByteArray(patch.original.size)
                    raf.readFully(current)
                    if (!current.contentEquals(patch.original)) {
                        error("[Murderhill Native Bypass] Mismatch at ${patch.name} (0x${patch.offset.toString(16)}): expected ${patch.original.toHex()}, found ${current.toHex()}")
                    }
                    raf.seek(patch.offset)
                    raf.write(patch.replacement)
                }
            }
        }
    }
}