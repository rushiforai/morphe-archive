package dev.vortexnode.sbrowserx.shared

import java.io.RandomAccessFile

internal object BinaryPatchUtils {
    private const val CHUNK_SIZE = 4 * 1024 * 1024

    fun hexToBytes(hex: String): ByteArray {
        val len = hex.length / 2
        val out = ByteArray(len)
        for (i in 0 until len) {
            out[i] = hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
        return out
    }

    /**
     * Streams a large native library (e.g. 180+ MB libterrace.so) in 4 MB chunks once
     * and returns all byte offsets where each pattern in [patterns] occurs.
     *
     * Handles chunk boundaries cleanly without duplicates even when patterns have different lengths.
     */
    fun findAllPatternsStreaming(
        raf: RandomAccessFile,
        patterns: List<ByteArray>,
    ): List<MutableList<Long>> {
        val results = List(patterns.size) { mutableListOf<Long>() }
        if (patterns.isEmpty()) return results

        val maxLen = patterns.maxOf { it.size }
        val overlap = (maxLen - 1).coerceAtLeast(0)
        val buffer = ByteArray(CHUNK_SIZE + overlap)

        raf.seek(0L)
        var filePos = 0L
        var carried = 0

        while (true) {
            val read = raf.read(buffer, carried, CHUNK_SIZE)
            if (read <= 0) break
            val total = carried + read
            val baseOffset = filePos - carried

            for (pIdx in patterns.indices) {
                val pattern = patterns[pIdx]
                val pLen = pattern.size
                if (pLen == 0 || total < pLen) continue

                val startIdx = if (carried == 0) 0 else maxOf(0, carried - pLen + 1)
                val endIdx = total - pLen
                val first = pattern[0]
                val hits = results[pIdx]

                var i = startIdx
                while (i <= endIdx) {
                    if (buffer[i] == first) {
                        var matched = true
                        for (j in 1 until pLen) {
                            if (buffer[i + j] != pattern[j]) {
                                matched = false
                                break
                            }
                        }
                        if (matched) {
                            hits.add(baseOffset + i)
                        }
                    }
                    i++
                }
            }

            filePos += read
            if (overlap == 0) {
                carried = 0
            } else if (total >= overlap) {
                System.arraycopy(buffer, total - overlap, buffer, 0, overlap)
                carried = overlap
            } else {
                carried = total
            }
        }
        return results
    }
}
