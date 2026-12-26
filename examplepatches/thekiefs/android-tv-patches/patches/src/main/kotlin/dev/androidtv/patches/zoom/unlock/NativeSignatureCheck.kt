package dev.androidtv.patches.zoom.unlock

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

/**
 * Disables the native APK-signature self-check in `libzLoader.so`.
 *
 * `Mainboard.initMainboard()` calls `checkSignature()` once during startup. That function compares
 * the signing certificate SHA-1 of the installed APK with three hard-coded Zoom certificate hashes
 * and calls `kill(getpid(), 9)` when it does not match. Re-signing the APK with any other key would
 * otherwise make the app die silently a moment after launch.
 *
 * The check is bypassed by replacing the first instruction of `checkSignature()` (ARM Thumb
 * `push {r4,r5,r7,lr}`, bytes `b0 b5`) with `bx lr` (bytes `70 47`), so the function returns
 * immediately. The caller ignores the return value.
 */
internal object NativeSignatureCheck {
    const val LIBRARY_PATH = "lib/armeabi-v7a/libzLoader.so"

    private const val ORIGINAL_SHA256 = "6e269bf9a2ee5ab7d4f185414b52b7585fac1d28a27ff91176ab73de16b70913"

    // Virtual address and file offset in the first PT_LOAD segment of the original library.
    private const val CHECK_SIGNATURE_OFFSET = 0xDD68
    private val PROLOGUE = byteArrayOf(0xB0.toByte(), 0xB5.toByte())
    private val RETURN_IMMEDIATELY = byteArrayOf(0x70, 0x47)

    /**
     * Patches `libzLoader.so` inside the APK being patched.
     *
     * `resourceFile` extracts a native library on demand and records the write, so the modified
     * library is copied to the patched APK's `lib/armeabi-v7a/` directory.
     */
    fun apply() {
        if (LIBRARY_PATH !in listApkEntries("lib/")) {
            throw PatchException(
                "Missing $LIBRARY_PATH. Use the complete 6.7.0.9021 .apks bundle with its " +
                    "armeabi-v7a split, not base.apk on its own.",
            )
        }

        val file = resourceFile(LIBRARY_PATH)
        file.writeBytes(patch(file.readBytes()))
    }

    /** Validates the exact input library and returns a copy with only the two bypass bytes changed. */
    internal fun patch(original: ByteArray): ByteArray {
        if (original.sha256Hex() != ORIGINAL_SHA256) {
            throw PatchException(
                "Unsupported $LIBRARY_PATH; this patch is only validated for Zoom for Home TV " +
                    "6.7.0.9021 (version code 269).",
            )
        }

        if (!original.copyOfRange(CHECK_SIGNATURE_OFFSET, CHECK_SIGNATURE_OFFSET + 2).contentEquals(PROLOGUE)) {
            throw PatchException("Unexpected checkSignature() prologue in $LIBRARY_PATH.")
        }

        val patched = original.copyOf()
        RETURN_IMMEDIATELY.copyInto(patched, CHECK_SIGNATURE_OFFSET)

        val changed = original.indices.filter { original[it] != patched[it] }
        check(changed == listOf(CHECK_SIGNATURE_OFFSET, CHECK_SIGNATURE_OFFSET + 1)) {
            "Native patch changed unexpected bytes: $changed"
        }
        return patched
    }

    private fun ByteArray.sha256Hex(): String =
        MessageDigest.getInstance("SHA-256")
            .digest(this)
            .joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }
}
