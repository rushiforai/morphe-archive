package org.ungoogled.patches.wyn

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import java.io.RandomAccessFile
import java.security.DigestInputStream
import java.security.MessageDigest

private const val LIBRARY = "lib/arm64-v8a/libapp.so"
private const val STOCK_SHA256 = "cc5bdf9c044847ea45a4635c2c79698db12a889f9d9c02be9e008924abd64544"
private const val MOCK_FIX_BRANCH = 0xc9ab54L
private const val BRANCH_IF_MOCK_ALLOWED = 0x362000a0
private const val CONTINUE_PROCESSING_FIX = 0x14000005

@Suppress("unused")
val wynAllowMockGpsPatch = resourcePatch(
    name = "WYN Allow Mock GPS",
    description = "Lets WYN process Android mock GPS fixes for route and alert testing.",
    default = false,
) {
    compatibleWith(wynCompatibility)

    execute {
        val library = get(LIBRARY)
        if (!library.isFile) throw PatchException("The WYN arm64 split is required")
        val digest = MessageDigest.getInstance("SHA-256")
        DigestInputStream(library.inputStream(), digest).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (input.read(buffer) != -1) {
                // DigestInputStream updates the hash for each chunk read.
            }
        }
        val hash = digest.digest().joinToString("") { "%02x".format(it) }
        if (hash != STOCK_SHA256) throw PatchException("Unsupported WYN 2.3.0 Flutter build")

        // The handler has already recorded mockGPS=true. Take its existing path that
        // processes the fix, keeping subsequent accuracy checks and the mock flag.
        RandomAccessFile(library, "rw").use { elf ->
            elf.seek(MOCK_FIX_BRANCH)
            if (Integer.reverseBytes(elf.readInt()) != BRANCH_IF_MOCK_ALLOWED) {
                throw PatchException("Unexpected WYN mock GPS branch")
            }
            elf.seek(MOCK_FIX_BRANCH)
            elf.writeInt(Integer.reverseBytes(CONTINUE_PROCESSING_FIX))
        }
    }
}
