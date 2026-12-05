package org.ungoogled.patches.vietmap

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import java.io.RandomAccessFile
import java.security.MessageDigest

private const val LIBRARY = "lib/arm64-v8a/libapp.so"
private const val STOCK_SHA256 = "83b239fe57fd2ccbb18cafdb8a794f9df221ca9cd86a5573ca2043a6348da476"
private const val PROMOTION_HANDLER = 0x2224cb4L

@Suppress("unused")
val vietmapHideFloatingPromotionsPatch = resourcePatch(
    name = "VIETMAP LIVE Hide Floating Promotions",
    description = "Hides the floating product promotion buttons on VIETMAP LIVE's phone screen. " +
        "Vietmap Live Pro or Plus account required.",
    default = false,
) {
    compatibleWith(vietmapCompatibility)

    execute {
        val library = get(LIBRARY)
        if (!library.isFile) throw PatchException("The VIETMAP LIVE arm64 split is required")
        val digest = MessageDigest.getInstance("SHA-256")
        library.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count == -1) break
                digest.update(buffer, 0, count)
            }
        }
        val hash = digest.digest().joinToString("") { "%02x".format(it) }
        if (hash != STOCK_SHA256) throw PatchException("Unsupported VIETMAP LIVE 3.4.5 Flutter build")

        // After InitAsync, use the handler's existing async return at 0x2224cf8.
        // This skips emitting the loaded floating-ad state in both of its callers.
        RandomAccessFile(library, "rw").use { elf ->
            elf.seek(PROMOTION_HANDLER)
            val instruction = ByteArray(4).also(elf::readFully)
            if (!instruction.contentEquals(byteArrayOf(0xa2.toByte(), 0x83.toByte(), 0x5e, 0xf8.toByte()))) {
                throw PatchException("Unexpected VIETMAP LIVE floating promotion instruction")
            }
            elf.seek(PROMOTION_HANDLER)
            elf.write(byteArrayOf(0x11, 0x00, 0x00, 0x14))
        }
    }
}
