// patches/src/main/kotlin/app/zaxor/patches/discord/shared/DiscordHbcEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Dynamic zero-hardcoded-offset HBC98 prelude injector
// Adapted & generalized from fyfixCOM/fifix HbcPrelude.kt (GPL-3.0) to resolve ALL HBC98 offsets & string IDs dynamically.

package app.zaxor.patches.discord.shared

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

internal object DiscordHbcEngine {
    private const val MAX_PIECE = 64

    data class InjectResult(
        val hbcVersion: Int,
        val functionCount: Int,
        val prefixSize: Int,
        val originalCodeSize: Int,
        val codeOffset: Int,
        val joinId: Int,
        val evalId: Int,
        val emptyStringId: Int,
    )

    private fun streamDigestBytes(file: File, algorithm: String, length: Long): ByteArray {
        val digest = MessageDigest.getInstance(algorithm)
        file.inputStream().use { input ->
            val buf = ByteArray(1 shl 20)
            var left = length
            while (left > 0) {
                val n = input.read(buf, 0, minOf(buf.size.toLong(), left).toInt())
                if (n < 0) break
                digest.update(buf, 0, n)
                left -= n
            }
        }
        return digest.digest()
    }

    /**
     * Dynamically injects a pure-ASCII JS prelude into an HBC98 bundle's global entry function.
     * - Zero hardcoded FUNCTION_COUNT, GLOBAL_OFFSET, GLOBAL_SIZE, or string IDs.
     * - Verifies incoming 20-byte SHA-1 footer before modifying and re-signs SHA-1 footer after.
     * - Wraps prelude eval in an HBC exception handler (fail-open to stock Discord if eval throws).
     */
    fun injectPrelude(file: File, source: String): InjectResult {
        require(file.isFile && file.length() >= 148L) {
            "Discord HBC98 bundle missing or truncated: ${file.absolutePath}"
        }
        require(source.isNotEmpty()) { "Discord X0R bootstrap source is empty." }

        val origLen = file.length()
        val expectedFooter = streamDigestBytes(file, "SHA-1", origLen - 20L)
        val tmpFile = File(file.parentFile, "${file.name}.zaxor_tmp")
        file.copyTo(tmpFile, overwrite = true)

        var result: InjectResult
        try {
            RandomAccessFile(tmpFile, "rw").use { raf ->
            fun intAt(offset: Long): Int {
                raf.seek(offset)
                return Integer.reverseBytes(raf.readInt())
            }
            fun putInt(offset: Long, value: Int) {
                raf.seek(offset)
                raf.writeInt(Integer.reverseBytes(value))
            }

            val actualFooter = ByteArray(20).also {
                raf.seek(origLen - 20L)
                raf.readFully(it)
            }
            require(expectedFooter.contentEquals(actualFooter)) {
                "Discord HBC98 SHA-1 footer verification failed before patching."
            }

            val version = intAt(8)
            require(version == 98) { "Unsupported Hermes bytecode version $version (expected HBC98)." }
            val oldLength = raf.length().toInt()
            require(intAt(32) == oldLength) { "HBC98 header fileLength mismatch." }

            val globalIdx = intAt(36)
            val funcCount = intAt(40)
            val stringKindCount = intAt(44)
            val identCount = intAt(48)
            val stringCount = intAt(52)
            val overflowCount = intAt(56)
            val storageSize = intAt(60)
            require(globalIdx in 0 until funcCount) { "Invalid HBC98 globalCodeIndex=$globalIdx" }

            // HBC98 128-byte aligned header + 12-byte compact function headers.
            val small = 128L + globalIdx.toLong() * 12L
            val word0 = intAt(small)
            val word1 = intAt(small + 4)
            raf.seek(small + 11)
            require(raf.readUnsignedByte() and 0x20 != 0) {
                "Expected expanded HBC98 global function header."
            }
            val large = (((word1 ushr 14) and 255).toLong() shl 24) or (word0 and 0xffffff).toLong()
            val offset = intAt(large)
            val size = intAt(large + 12)
            val frame = intAt(large + 28)
            raf.seek(large + 32)
            val reads = raf.readUnsignedByte()
            val writes = raf.readUnsignedByte()
            val cacheNewObjects = raf.readUnsignedByte()
            val privateNames = raf.readUnsignedByte()
            val flags = raf.readUnsignedByte()

            require(frame >= 20 && reads <= 253 && flags and 8 == 0) {
                "Unexpected HBC98 global function frame=$frame reads=$reads flags=0x${flags.toString(16)}"
            }

            raf.seek(offset.toLong())
            val original = ByteArray(size).also { raf.readFully(it) }

            val table = 128L + funcCount.toLong() * 12L + stringKindCount.toLong() * 4L + identCount.toLong() * 4L
            val storage = table + stringCount.toLong() * 4L + overflowCount.toLong() * 8L
            require(stringCount in 1..2_000_000 && storageSize in 1..(oldLength - 20) && storage + storageSize.toLong() <= oldLength.toLong() - 20L) {
                "HBC98 string table bounds exceed bundle file length."
            }
            val entries = ByteArray(stringCount * 4).also {
                raf.seek(table)
                raf.readFully(it)
            }
            val words = ByteBuffer.wrap(entries).order(ByteOrder.LITTLE_ENDIAN)
            val storageBytes = ByteArray(storageSize).also {
                raf.seek(storage)
                raf.readFully(it)
            }

            val n = source.length
            val srcBytes = ByteArray(n)
            for (i in 0 until n) {
                val ch = source[i].code
                require(ch in 0..127) { "Discord X0R bootstrap contains non-ASCII char at $i (code=$ch)" }
                srcBytes[i] = ch.toByte()
            }

            // Build 1/2/3-byte direct maps + 4-byte position-indexed Trie over existing ASCII strings,
            // AND dynamically resolve "join", "eval", and "" string IDs in the same single scan!
            val id1 = IntArray(128) { -1 }
            val id2 = IntArray(128 * 128) { -1 }
            val id3 = IntArray(128 * 128 * 128) { -1 }
            val head4 = IntArray(65536) { -1 }
            val nextPos4 = IntArray(n)
            for (i in n - 4 downTo 0) {
                val w = ((srcBytes[i].toInt() and 127) shl 21) or
                    ((srcBytes[i + 1].toInt() and 127) shl 14) or
                    ((srcBytes[i + 2].toInt() and 127) shl 7) or
                    (srcBytes[i + 3].toInt() and 127)
                val h = (w * -1640531527) ushr 16
                nextPos4[i] = head4[h]
                head4[h] = i
            }

            var nodeCap = 32768
            var firstChild = IntArray(nodeCap) { -1 }
            var nextSibling = IntArray(nodeCap) { -1 }
            var nodeChar = ByteArray(nodeCap)
            var nodeStrId = IntArray(nodeCap) { -1 }
            var nodeCount = 1

            var joinId = -1
            var evalId = -1
            var emptyStringId = -1

            for (id in 0 until stringCount) {
                val entry = words.getInt(id * 4)
                val isUtf16 = (entry and 1) != 0
                val length = entry ushr 24
                if (isUtf16) continue
                if (length == 0) {
                    if (emptyStringId == -1) emptyStringId = id
                    continue
                }
                if (length == 255 || length > MAX_PIECE) continue
                val start = (entry ushr 1) and 0x7fffff
                if (start + length > storageSize) continue

                if (length == 4) {
                    if (joinId == -1 &&
                        storageBytes[start] == 'j'.code.toByte() &&
                        storageBytes[start + 1] == 'o'.code.toByte() &&
                        storageBytes[start + 2] == 'i'.code.toByte() &&
                        storageBytes[start + 3] == 'n'.code.toByte()
                    ) {
                        joinId = id
                    } else if (evalId == -1 &&
                        storageBytes[start] == 'e'.code.toByte() &&
                        storageBytes[start + 1] == 'v'.code.toByte() &&
                        storageBytes[start + 2] == 'a'.code.toByte() &&
                        storageBytes[start + 3] == 'l'.code.toByte()
                    ) {
                        evalId = id
                    }
                }

                val b0 = storageBytes[start].toInt()
                if (b0 < 0) continue
                if (length == 1) {
                    if (id1[b0] == -1) id1[b0] = id
                    continue
                }
                val b1 = storageBytes[start + 1].toInt()
                if (b1 < 0) continue
                if (length == 2) {
                    val k2 = (b0 shl 7) or b1
                    if (id2[k2] == -1) id2[k2] = id
                    continue
                }
                val b2 = storageBytes[start + 2].toInt()
                if (b2 < 0) continue
                if (length == 3) {
                    val k3 = (b0 shl 14) or (b1 shl 7) or b2
                    if (id3[k3] == -1) id3[k3] = id
                    continue
                }
                val b3 = storageBytes[start + 3].toInt()
                if (b3 < 0) continue
                val w = (b0 shl 21) or (b1 shl 14) or (b2 shl 7) or b3
                var p = head4[(w * -1640531527) ushr 16]
                if (p == -1) continue
                val lastByte = storageBytes[start + length - 1]
                var foundInSrc = false
                while (p != -1) {
                    if (p + length <= n && srcBytes[p + length - 1] == lastByte &&
                        srcBytes[p] == b0.toByte() && srcBytes[p + 1] == b1.toByte() &&
                        srcBytes[p + 2] == b2.toByte() && srcBytes[p + 3] == b3.toByte()
                    ) {
                        var eq = true
                        for (k in 4 until length - 1) {
                            if (srcBytes[p + k] != storageBytes[start + k]) {
                                eq = false
                                break
                            }
                        }
                        if (eq) {
                            foundInSrc = true
                            break
                        }
                    }
                    p = nextPos4[p]
                }
                if (!foundInSrc) continue
                var cur = 0
                for (k in start until start + length) {
                    val ch = storageBytes[k]
                    var child = firstChild[cur]
                    while (child != -1 && nodeChar[child] != ch) child = nextSibling[child]
                    if (child == -1) {
                        if (nodeCount == nodeCap) {
                            nodeCap *= 2
                            firstChild = firstChild.copyOf(nodeCap).also { it.fill(-1, nodeCount, nodeCap) }
                            nextSibling = nextSibling.copyOf(nodeCap).also { it.fill(-1, nodeCount, nodeCap) }
                            nodeChar = nodeChar.copyOf(nodeCap)
                            nodeStrId = nodeStrId.copyOf(nodeCap).also { it.fill(-1, nodeCount, nodeCap) }
                        }
                        child = nodeCount++
                        nodeChar[child] = ch
                        nextSibling[child] = firstChild[cur]
                        firstChild[cur] = child
                    }
                    cur = child
                }
                if (nodeStrId[cur] == -1) nodeStrId[cur] = id
            }

            require(joinId in 0..65535 && evalId in 0..65535 && emptyStringId in 0..65535) {
                "Could not resolve core HBC98 16-bit string IDs (join=$joinId, eval=$evalId, empty=$emptyStringId)"
            }

            // Minimum-byte DP piece selection over existing HBC98 ASCII strings
            val cost = IntArray(n + 1) { Int.MAX_VALUE / 2 }
            val nextLen = IntArray(n)
            val nextId = IntArray(n)
            cost[n] = 0
            for (i in n - 1 downTo 0) {
                val c0 = srcBytes[i].toInt()
                var bestCost = Int.MAX_VALUE / 2
                var bestLen = 0
                var bestId = -1
                val s1 = id1[c0]
                if (s1 != -1) {
                    bestCost = (if (s1 < 65536) 9 else 11) + cost[i + 1]
                    bestLen = 1
                    bestId = s1
                }
                if (i + 1 < n) {
                    val c1 = srcBytes[i + 1].toInt()
                    val s2 = id2[(c0 shl 7) or c1]
                    if (s2 != -1) {
                        val sc = (if (s2 < 65536) 9 else 11) + cost[i + 2]
                        if (sc < bestCost) {
                            bestCost = sc
                            bestLen = 2
                            bestId = s2
                        }
                    }
                    if (i + 2 < n) {
                        val c2 = srcBytes[i + 2].toInt()
                        val s3 = id3[(c0 shl 14) or (c1 shl 7) or c2]
                        if (s3 != -1) {
                            val sc = (if (s3 < 65536) 9 else 11) + cost[i + 3]
                            if (sc < bestCost) {
                                bestCost = sc
                                bestLen = 3
                                bestId = s3
                            }
                        }
                    }
                }
                var cur = 0
                var len = 0
                val maxLen = minOf(MAX_PIECE, n - i)
                while (len < maxLen) {
                    val ch = srcBytes[i + len]
                    var child = firstChild[cur]
                    while (child != -1 && nodeChar[child] != ch) child = nextSibling[child]
                    if (child == -1) break
                    cur = child
                    len++
                    val id = nodeStrId[cur]
                    if (id != -1) {
                        val stepCost = (if (id < 65536) 9 else 11) + cost[i + len]
                        if (stepCost < bestCost) {
                            bestCost = stepCost
                            bestLen = len
                            bestId = id
                        }
                    }
                }
                require(bestId >= 0) { "Bootstrap contains char missing from HBC98 string table at $i" }
                cost[i] = bestCost
                nextLen[i] = bestLen
                nextId[i] = bestId
            }

            var partCount = 0
            var pos = 0
            while (pos < n) {
                partCount++
                pos += nextLen[pos]
            }
            val parts = IntArray(partCount)
            pos = 0
            for (idx in 0 until partCount) {
                parts[idx] = nextId[pos]
                pos += nextLen[pos]
            }

            val prefix = ByteArrayOutputStream(partCount * 11 + 64)
            fun emit(vararg bytes: Int) {
                for (b in bytes) prefix.write(b)
            }
            fun u32(value: Int) {
                for (shift in 0..24 step 8) prefix.write(value ushr shift)
            }
            fun loadStr(reg: Int, id: Int) {
                if (id < 65536) emit(144, reg, id and 255, id ushr 8)
                else {
                    emit(145, reg)
                    u32(id)
                }
            }

            // Build source string into r11 using dense arrays + Array.prototype.join("")
            emit(61, 10) // GetGlobalObject r10
            val blockCount = (parts.size + 65534) / 65535
            require(blockCount in 1..256) { "Bootstrap too large for HBC98 dense blocks" }
            emit(8, 14, blockCount and 255, blockCount ushr 8) // NewArray r14
            for (block in 0 until blockCount) {
                val first = block * 65535
                val blkSize = minOf(65535, parts.size - first)
                emit(8, 11, blkSize and 255, blkSize ushr 8) // NewArray r11
                for (index in 0 until blkSize) {
                    loadStr(12, parts[first + index])
                    if (index < 256) emit(90, 11, 12, index) // DefineOwnInDenseArray
                    else emit(91, 11, 12, index and 255, index ushr 8) // DefineOwnInDenseArrayL
                }
                emit(69, 12, 11, reads, joinId and 255, joinId ushr 8) // GetById join
                loadStr(13, emptyStringId)
                emit(110, 11, 12, 11, 13) // Call2 join -> r11
                emit(90, 14, 11, block) // DefineOwnInDenseArray r14[block] = r11
            }
            emit(69, 12, 14, reads, joinId and 255, joinId ushr 8) // GetById join
            loadStr(13, emptyStringId)
            emit(110, 11, 12, 14, 13) // Call2 join -> r11
            emit(69, 12, 10, reads + 1, evalId and 255, evalId ushr 8) // GetById eval
            emit(110, 13, 12, 10, 11) // Call2 indirect eval(source)
            val end = prefix.size()
            emit(175)
            u32(7) // JmpLong +7 (5B JmpLong + 2B Catch) lands right on LoadConstUndefined r10..r16
            val handler = prefix.size()
            emit(119, 14) // Catch r14 (fail-open to stock Discord!)
            for (r in 10..16) emit(147, r) // Clear every register touched by prelude before original global runs

            val prelude = prefix.toByteArray()
            require(prelude.size.toLong() + original.size < Int.MAX_VALUE) {
                "Relocated HBC98 global function exceeds 32-bit addressable limit."
            }

            raf.setLength((oldLength - 20).toLong())
            var bodyOffset = oldLength - 20
            while (bodyOffset % 4 != 0) {
                raf.seek(bodyOffset++.toLong())
                raf.write(0)
            }
            raf.seek(bodyOffset.toLong())
            raf.write(prelude)
            raf.write(original)
            while (raf.filePointer % 4 != 0L) raf.write(0)
            val newHeader = raf.filePointer
            require(newHeader < 0x100000000L)

            raf.seek(large)
            val expanded = ByteArray(40).also { raf.readFully(it) }
            raf.seek(newHeader)
            raf.write(expanded)
            putInt(newHeader, bodyOffset)
            putInt(newHeader + 12, prelude.size + original.size)
            raf.seek(newHeader + 32)
            raf.write(reads + 2)
            raf.write(writes)
            raf.write(cacheNewObjects)
            raf.write(privateNames)
            raf.write((flags and 0xef) or 8) // clear debugInfo bit, set hasExceptionHandler bit
            putInt(newHeader + 40, 1) // 1 exception handler
            putInt(newHeader + 44, 0) // start
            putInt(newHeader + 48, end) // end
            putInt(newHeader + 52, handler) // target

            // Point compact global header to new expanded header
            putInt(small, newHeader.toInt() and 0xffffff)
            putInt(small + 4, ((newHeader.toInt() ushr 24) and 255) shl 14)
            putInt(32, (raf.length() + 20).toInt())

            result = InjectResult(
                hbcVersion = version,
                functionCount = funcCount,
                prefixSize = prelude.size,
                originalCodeSize = original.size,
                codeOffset = bodyOffset,
                joinId = joinId,
                evalId = evalId,
                emptyStringId = emptyStringId,
            )
            }

            // Write fresh 20-byte SHA-1 footer on temp bundle and atomically replace target
            val newFooter = streamDigestBytes(tmpFile, "SHA-1", tmpFile.length())
            FileOutputStream(tmpFile, true).use { it.write(newFooter) }
            java.nio.file.Files.move(
                tmpFile.toPath(),
                file.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING,
            )
            return result
        } catch (t: Throwable) {
            tmpFile.delete()
            throw t
        }
    }
}
