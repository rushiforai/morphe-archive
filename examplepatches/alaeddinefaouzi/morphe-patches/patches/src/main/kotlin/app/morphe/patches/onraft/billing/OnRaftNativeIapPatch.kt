package app.morphe.patches.onraft.billing

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.shared.Constants
import java.io.File
import java.io.RandomAccessFile

private const val LIB_PATH = "lib/arm64-v8a/libil2cpp.so"

private data class NativePatch(val name: String, val offset: Long, val original: ByteArray, val replacement: ByteArray)

private val NATIVE_PATCHES = listOf(
    // 1. ValidatePurchaseIfPossible (0x63d9ccc) -> mov w0, #1; ret
    NativePatch(
        "ValidatePurchaseIfPossible",
        0x63d9cccL,
        byteArrayOf(0xFE.toByte(), 0x0F, 0x1E, 0xF8.toByte(), 0xF4.toByte(), 0x4F, 0x01, 0xA9.toByte()),
        byteArrayOf(0x20, 0x00, 0x80.toByte(), 0x52, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())
    ),
    // 2. CanCrossPlatformValidate (0x63e2734) -> mov w0, #0; ret
    NativePatch(
        "CanCrossPlatformValidate",
        0x63e2734L,
        byteArrayOf(0xFE.toByte(), 0x0F, 0x1E, 0xF8.toByte(), 0xF4.toByte(), 0x4F, 0x01, 0xA9.toByte()),
        byteArrayOf(0x00, 0x00, 0x80.toByte(), 0x52, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())
    ),
    // 3. ValidatePurchase (0x63e27ec) -> mov w0, #1; ret
    NativePatch(
        "ValidatePurchase",
        0x63e27ecL,
        byteArrayOf(0xFE.toByte(), 0x0F, 0x1D, 0xF8.toByte(), 0xF6.toByte(), 0x57, 0x01, 0xA9.toByte()),
        byteArrayOf(0x20, 0x00, 0x80.toByte(), 0x52, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte())
    ),
    // 4. DirectBypassInProcessPurchase (0x63d9ad0) -> b 0x63ddae8 (skip validation call, jump straight to verified branch)
    NativePatch(
        "DirectBypassInProcessPurchase",
        0x63d9ad0L,
        byteArrayOf(0x19, 0x23, 0x00, 0x94.toByte()),
        byteArrayOf(0x06, 0x00, 0x00, 0x14)
    ),
    // 5. OnConfirmationFailed (0x63da150) -> b 0x63de524 (redirect confirmation failure directly to OnPurchaseConfirmed)
    NativePatch(
        "OnConfirmationFailed",
        0x63da150L,
        byteArrayOf(0xFF.toByte(), 0xC3.toByte(), 0x01, 0xD1.toByte(), 0xFE.toByte(), 0x6F, 0x02, 0xA9.toByte()),
        byteArrayOf(0xF5.toByte(), 0x00, 0x00, 0x14, 0x1F, 0x20, 0x03, 0xD5.toByte())
    ),
    // 6. OnPurchaseFailed (0x63db3e0) -> b 0x63de524 (redirect store purchase failure directly to OnPurchaseConfirmed)
    NativePatch(
        "OnPurchaseFailed",
        0x63db3e0L,
        byteArrayOf(0xFF.toByte(), 0xC3.toByte(), 0x01, 0xD1.toByte(), 0xFE.toByte(), 0x6F, 0x02, 0xA9.toByte()),
        byteArrayOf(0x51, 0xFC.toByte(), 0xFF.toByte(), 0x17, 0x1F, 0x20, 0x03, 0xD5.toByte())
    )
)

private fun ByteArray.toHex(): String = joinToString(" ") { "%02X".format(it) }

@Suppress("unused")
val onRaftNativeIapPatch = rawResourcePatch(
    name = "On Raft Native IAP Verification Bypass",
    description = "Bypasses client-side receipt and signature verification in On Raft's native engine, allowing free store purchases to validate and confirm immediately.",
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
            for (patch in NATIVE_PATCHES) {
                raf.seek(patch.offset)
                val current = ByteArray(patch.original.size)
                raf.readFully(current)
                if (!current.contentEquals(patch.original)) {
                    error("[On Raft Native Bypass] Mismatch at ${patch.name} (0x${patch.offset.toString(16)}): expected ${patch.original.toHex()}, found ${current.toHex()}")
                }
                raf.seek(patch.offset)
                raf.write(patch.replacement)
            }
        }
    }
}
