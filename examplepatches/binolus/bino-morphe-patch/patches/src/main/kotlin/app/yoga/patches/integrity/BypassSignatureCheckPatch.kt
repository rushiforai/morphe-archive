package app.yoga.patches.integrity

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourceFile
import app.yoga.patches.shared.Constants.COMPATIBILITY_YOGA

private data class LibPatch(val path: String, val offset: Int, val original: ByteArray, val replacement: ByteArray)

private val LIB_PATCHES = listOf(
    LibPatch(
        "lib/arm64-v8a/liblpcore.so",
        0x295c,
        byteArrayOf(0xfd.toByte(), 0x7b, 0xbc.toByte(), 0xa9.toByte()),
        byteArrayOf(0x20, 0x00, 0x80.toByte(), 0x52, 0xc0.toByte(), 0x03, 0x5f, 0xd6.toByte()),
    ),
    LibPatch(
        "lib/armeabi-v7a/liblpcore.so",
        0x1dc8,
        byteArrayOf(0xf0.toByte(), 0xb5.toByte(), 0x03, 0xaf.toByte()),
        byteArrayOf(0x01, 0x20, 0x70, 0x47),
    ),
    LibPatch(
        "lib/x86_64/liblpcore.so",
        0x2a50,
        byteArrayOf(0x55, 0x48, 0x89.toByte(), 0xe5.toByte()),
        byteArrayOf(0xb8.toByte(), 0x01, 0x00, 0x00, 0x00, 0xc3.toByte()),
    ),
    LibPatch(
        "lib/x86/liblpcore.so",
        0x2530,
        byteArrayOf(0x55, 0x89.toByte(), 0xe5.toByte(), 0x53),
        byteArrayOf(0xb8.toByte(), 0x01, 0x00, 0x00, 0x00, 0xc3.toByte()),
    ),
)

// liblpcore.so refuses to load when the APK signing certificate differs from the
// original, which breaks all string decryption after re-patching. Make its
// signature check return true in every bundled ABI.
internal val bypassSignatureCheckPatch = rawResourcePatch(
    name = "Bypass native signature check",
    description = "Disables the native liblpcore signature check so the repatched APK can decrypt its resources.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOGA)

    execute {
        for (patch in LIB_PATCHES) {
            val file = resourceFile(patch.path)
            val bytes = file.readBytes()
            check(bytes.copyOfRange(patch.offset, patch.offset + patch.original.size).contentEquals(patch.original)) {
                "Unexpected liblpcore bytes in ${patch.path}"
            }
            patch.replacement.copyInto(bytes, patch.offset)
            file.writeBytes(bytes)
        }
    }
}
