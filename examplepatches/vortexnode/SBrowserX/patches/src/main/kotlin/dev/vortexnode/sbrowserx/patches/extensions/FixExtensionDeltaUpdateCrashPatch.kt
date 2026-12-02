package dev.vortexnode.sbrowserx.patches.extensions

import app.morphe.patcher.patch.resourcePatch
import dev.vortexnode.sbrowserx.shared.Constants.COMPATIBILITY_SBROWSER
import java.io.RandomAccessFile

/**
 * Fixes native SIGSEGV (null PatcherFactory dereference at 0x10) in libterrace.so
 * when Chromium's update_client receives a differential CRX update ("puff" or "zucchini")
 * for an installed Chrome Web Store extension (GitHub issue #23).
 *
 * Inside components/update_client/pipeline.cc::MakePipeline:
 * 1) "puff" branch (0x08d38878..0x08d38888):
 *      0x08d38878: ldr  w9, [x8]               (09 01 40 b9)
 *      0x08d3887c: cmp  w9, w10                (3f 01 0a 6b)
 *      0x08d38880: b.ne #0x8d387a8             (41 f9 ff 54) -> b #0x8d387a8 (ca ff ff 17)
 *      0x08d38884: ldrsb x8, [x24, #0x5f]      (08 7f 81 39)
 *
 * 2) "zucchini" branch (0x08d387b0..0x08d387c0):
 *      0x08d387b0: movk w10, #0x6363, lsl #16  (6a 6c ac 72)
 *      0x08d387b4: cmp  w9, w10                (3f 01 0a 6b)
 *      0x08d387b8: b.ne #0x8d385dc             (21 f1 ff 54) -> b #0x8d385dc (89 ff ff 17)
 *      0x08d387bc: ldrsb x8, [x24, #0x5f]      (08 7f 81 39)
 *
 * Skipping both delta operations makes update_client cleanly fall back to the full CRX3
 * download pipeline, which does not require PatcherFactory.
 */
private const val PUFF_BRANCH_SIG_HEX = "090140b93f010a6b41f9ff54087f8139"
private val PUFF_SKIP_ARM64 = byteArrayOf(
    0xCA.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x17.toByte(),
)

private const val ZUCCHINI_BRANCH_SIG_HEX = "6a6cac723f010a6b21f1ff54087f8139"
private val ZUCCHINI_SKIP_ARM64 = byteArrayOf(
    0x89.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0x17.toByte(),
)

private fun hexToBytes(hex: String): ByteArray {
    val len = hex.length / 2
    val out = ByteArray(len)
    for (i in 0 until len) {
        out[i] = hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
    }
    return out
}

private fun findPatternStreaming(raf: RandomAccessFile, pattern: ByteArray): List<Long> {
    val chunkSize = 4 * 1024 * 1024
    val overlap = pattern.size - 1
    val buffer = ByteArray(chunkSize + overlap)
    val hits = mutableListOf<Long>()

    raf.seek(0L)
    var filePos = 0L
    var carried = 0

    while (true) {
        val read = raf.read(buffer, carried, chunkSize)
        if (read <= 0) break
        val total = carried + read
        val limit = total - pattern.size
        var i = 0
        while (i <= limit) {
            if (buffer[i] == pattern[0]) {
                var matched = true
                for (j in 1 until pattern.size) {
                    if (buffer[i + j] != pattern[j]) {
                        matched = false
                        break
                    }
                }
                if (matched) {
                    hits.add(filePos - carried + i)
                }
            }
            i++
        }
        filePos += read
        if (total >= overlap) {
            System.arraycopy(buffer, total - overlap, buffer, 0, overlap)
            carried = overlap
        } else {
            carried = total
        }
    }
    return hits
}

internal val fixExtensionDeltaUpdateCrashPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_SBROWSER)

    execute {
        val libFile = get("lib/arm64-v8a/libterrace.so")
        if (!libFile.exists() || libFile.length() == 0L) {
            return@execute
        }

        val puffSig = hexToBytes(PUFF_BRANCH_SIG_HEX)
        val zuccSig = hexToBytes(ZUCCHINI_BRANCH_SIG_HEX)
        RandomAccessFile(libFile, "rw").use { raf ->
            val hitsPuff = findPatternStreaming(raf, puffSig)
            if (hitsPuff.size == 1) {
                raf.seek(hitsPuff[0] + 8L)
                raf.write(PUFF_SKIP_ARM64)
            } else if (hitsPuff.size > 1) {
                error("Ambiguous MakePipeline puff signature in libterrace.so (${hitsPuff.size} matches)")
            }

            val hitsZucc = findPatternStreaming(raf, zuccSig)
            if (hitsZucc.size == 1) {
                raf.seek(hitsZucc[0] + 8L)
                raf.write(ZUCCHINI_SKIP_ARM64)
            } else if (hitsZucc.size > 1) {
                error("Ambiguous MakePipeline zucchini signature in libterrace.so (${hitsZucc.size} matches)")
            }
        }
    }
}
