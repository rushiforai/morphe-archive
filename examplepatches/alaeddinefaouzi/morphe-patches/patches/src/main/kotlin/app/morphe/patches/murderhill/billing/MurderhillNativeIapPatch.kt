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

// ARM64 patterns for Murderhill v1.1.0 - TO BE UPDATED with real patterns from ARM64 libil2cpp.so
// Current patterns are placeholders - need actual dump from v1.1.0 XAPK arm64-v8a/libil2cpp.so
private val NATIVE_PATCHES_ARM64 = listOf(
    // 1. ValidatePurchaseIfPossible -> mov w0, #1; ret
    NativePatch(
        "ValidatePurchaseIfPossible",
        0L,
        "FD 7B BF A9 F4 4F 01 A9 FD 03 00 91".hexToByteArray(),
        "20 00 80 52 C0 03 5F D6".hexToByteArray()
    ),
    // 2. CanCrossPlatformValidate -> mov w0, #0; ret
    NativePatch(
        "CanCrossPlatformValidate",
        0L,
        "FD 7B BF A9 F4 4F 01 A9 F3 03 00 AA".hexToByteArray(),
        "00 00 80 52 C0 03 5F D6".hexToByteArray()
    ),
    // 3. ValidatePurchase -> mov w0, #1; ret
    NativePatch(
        "ValidatePurchase",
        0L,
        "FD 7B BF A9 F4 4F 01 A9 F3 03 00 AA".hexToByteArray(),
        "20 00 80 52 C0 03 5F D6".hexToByteArray()
    ),
    // 4. DirectBypassInProcessPurchase -> mov w0, #1; b skip
    NativePatch(
        "DirectBypassInProcessPurchase",
        0L,
        "94 00 00 00 F4 03 00 AA".hexToByteArray(),
        "20 00 80 52 14 00 00 14".hexToByteArray()
    ),
    // 5. OnConfirmationFailed -> b OnPurchaseConfirmed
    NativePatch(
        "OnConfirmationFailed",
        0L,
        "94 00 00 00 F0 4F 2D E9".hexToByteArray(),
        "14 00 00 14 F0 4F 2D E9".hexToByteArray()
    ),
    // 6. OnPurchaseFailed -> b OnPurchaseConfirmed
    NativePatch(
        "OnPurchaseFailed",
        0L,
        "94 00 00 00 F0 4F 2D E9".hexToByteArray(),
        "14 00 00 14 F0 4F 2D E9".hexToByteArray()
    )
)

private fun String.hexToByteArray(): ByteArray {
    return this.split(" ").map { it.toInt(16).toByte() }.toByteArray()
}

private fun ByteArray.toHex(): String = joinToString(" ") { "%02X".format(it) }

private fun dumpHex(bytes: ByteArray, offset: Int, length: Int): String {
    val len = minOf(length, bytes.size - offset)
    return bytes.copyOfRange(offset, offset + len).toHex()
}

@Suppress("unused")
val murderhillNativeIapPatch = rawResourcePatch(
    name = "Murderhill Native IAP Verification Bypass",
    description = "Bypasses client-side receipt verification and confirmation failures in Murderhill's native engine, allowing free store purchases to validate and confirm immediately. Supports both ARM32 and ARM64.",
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
                        // Diagnostic: dump surrounding bytes for debugging
                        val searchPattern = "FD 7B BF A9".hexToByteArray() // Common ARM64 function prologue
                        var diagnosticOffset = -1
                        for (i in 0..fileBytes.size - searchPattern.size) {
                            var match = true
                            for (j in 0 until searchPattern.size) {
                                if (fileBytes[i + j] != searchPattern[j]) {
                                    match = false
                                    break
                                }
                            }
                            if (match) {
                                diagnosticOffset = i
                                break
                            }
                        }
                        val diagMsg = if (diagnosticOffset >= 0) {
                            " Nearby function prologue at 0x${diagnosticOffset.toString(16)}: ${dumpHex(fileBytes, diagnosticOffset, 64)}"
                        } else {
                            " No standard function prologue (FD 7B BF A9) found in lib."
                        }
                        error("[Murderhill Native Bypass] Pattern not found for ${patch.name}. Expected: ${pattern.toHex()}. $diagMsg. Please update ARM64 patterns for Murderhill v1.1.0 from arm64-v8a/libil2cpp.so")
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