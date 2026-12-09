package app.morphe.patches.murderhill.billing

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.shared.Constants
import java.io.File
import java.io.RandomAccessFile

private const val LIB_PATH = "lib/armeabi-v7a/libil2cpp.so"

private data class NativePatch(val name: String, val offset: Long, val original: ByteArray, val replacement: ByteArray)

private val NATIVE_PATCHES = listOf(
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
    // 4. DirectBypassInProcessPurchase (0x42d7ad8) -> mov r0, #1; b 0x42d7af8 (skip validation call, jump straight to verified branch)
    NativePatch(
        "DirectBypassInProcessPurchase",
        0x42d7ad8L,
        byteArrayOf(0x2E, 0x2B, 0x00, 0xEB.toByte(), 0x00, 0x10, 0xA0.toByte(), 0xE1.toByte()),
        byteArrayOf(0x01, 0x00, 0xA0.toByte(), 0xE3.toByte(), 0x05, 0x00, 0x00, 0xEA.toByte())
    ),
    // 5. OnConfirmationFailed (0x42d82bc) -> b 0x42d8774 (redirect confirmation failure directly to OnPurchaseConfirmed)
    NativePatch(
        "OnConfirmationFailed",
        0x42d82bcL,
        byteArrayOf(0xF0.toByte(), 0x4F, 0x2D, 0xE9.toByte(), 0x04, 0xD0.toByte(), 0x4D, 0xE2.toByte()),
        byteArrayOf(0x2C, 0x01, 0x00, 0xEA.toByte(), 0x04, 0xD0.toByte(), 0x4D, 0xE2.toByte())
    ),
    // 6. OnPurchaseFailed (0x42d99ec) -> b 0x42d8774 (redirect store purchase failure directly to OnPurchaseConfirmed)
    NativePatch(
        "OnPurchaseFailed",
        0x42d99ecL,
        byteArrayOf(0xF0.toByte(), 0x4F, 0x2D, 0xE9.toByte(), 0x04, 0xD0.toByte(), 0x4D, 0xE2.toByte()),
        byteArrayOf(0x60, 0xFB.toByte(), 0xFF.toByte(), 0xEA.toByte(), 0x04, 0xD0.toByte(), 0x4D, 0xE2.toByte())
    )
)

private fun ByteArray.toHex(): String = joinToString(" ") { "%02X".format(it) }

@Suppress("unused")
val murderhillNativeIapPatch = rawResourcePatch(
    name = "Murderhill Native IAP Verification Bypass",
    description = "Bypasses client-side receipt verification and confirmation failures in Murderhill's native engine, allowing free store purchases to validate and confirm immediately.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_MURDERHILL)

    execute {
        var libFile = get(LIB_PATH)
        if (!libFile.isFile) {
            val rootDir = libFile.parentFile?.parentFile ?: libFile.parentFile ?: File(".")
            libFile = rootDir.walkTopDown().firstOrNull {
                it.isFile && it.name == "libil2cpp.so" && it.parentFile?.name == "armeabi-v7a"
            } ?: rootDir.walkTopDown().firstOrNull {
                it.isFile && it.name == "libil2cpp.so"
            } ?: error("[Murderhill Native Bypass] libil2cpp.so not found at $LIB_PATH")
        }

        RandomAccessFile(libFile, "rw").use { raf ->
            for (patch in NATIVE_PATCHES) {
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
