// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcDocument.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Mutable HBC v96 bundle document with string-kind table & growable tail

package io.github.ryuuseiakira.locket.patches.shared.hermes

import java.security.MessageDigest
import java.util.Arrays

/**
 * Growable byte buffer used both for bytecode assembly and for the append-only relocation tail
 * of [HbcDocument], eliminating per-relocation 11 MB bundle array copies.
 */
internal class ByteArrayList(initialCapacity: Int = 256) {
    private var data = ByteArray(initialCapacity.coerceAtLeast(16))
    var size: Int = 0
        private set

    fun byteAt(index: Int): Byte = data[index]

    fun setByte(index: Int, value: Byte) {
        data[index] = value
    }

    fun addByte(value: Byte) {
        ensureCapacity(1)
        data[size++] = value
    }

    fun addByte(value: Int) = addByte((value and 0xff).toByte())

    fun addU16Le(value: Int) {
        ensureCapacity(2)
        data[size++] = (value and 0xff).toByte()
        data[size++] = ((value ushr 8) and 0xff).toByte()
    }

    fun addI32Le(value: Int) {
        ensureCapacity(4)
        data[size++] = (value and 0xff).toByte()
        data[size++] = ((value ushr 8) and 0xff).toByte()
        data[size++] = ((value ushr 16) and 0xff).toByte()
        data[size++] = ((value ushr 24) and 0xff).toByte()
    }

    fun patchI32Le(offset: Int, value: Int) {
        data[offset] = (value and 0xff).toByte()
        data[offset + 1] = ((value ushr 8) and 0xff).toByte()
        data[offset + 2] = ((value ushr 16) and 0xff).toByte()
        data[offset + 3] = ((value ushr 24) and 0xff).toByte()
    }

    fun addBytes(src: ByteArray, offset: Int = 0, length: Int = src.size - offset) {
        ensureCapacity(length)
        System.arraycopy(src, offset, data, size, length)
        size += length
    }

    fun addZeroPadding(count: Int) {
        if (count <= 0) return
        ensureCapacity(count)
        for (i in 0 until count) {
            data[size++] = 0
        }
    }

    fun copyInto(dst: ByteArray, dstOffset: Int) {
        System.arraycopy(data, 0, dst, dstOffset, size)
    }

    fun overwriteBytes(dstOffset: Int, src: ByteArray, srcOffset: Int, length: Int) {
        require(dstOffset >= 0 && dstOffset + length <= size) {
            "Tail overwrite [$dstOffset, ${dstOffset + length}) out of bounds [0, $size)."
        }
        System.arraycopy(src, srcOffset, data, dstOffset, length)
    }

    fun copySlice(offset: Int, length: Int): ByteArray = data.copyOfRange(offset, offset + length)

    fun toByteArray(): ByteArray = data.copyOf(size)

    private fun ensureCapacity(extra: Int) {
        val needed = size + extra
        if (needed <= data.size) return
        var newCap = data.size * 2
        while (newCap < needed) newCap *= 2
        data = data.copyOf(newCap)
    }
}

/** Parsed metadata for one Hermes HBC v96 function table entry. */
internal data class FunctionMeta(
    val index: Int,
    val nameId: Int,
    val codeOffset: Int,
    val codeSize: Int,
    val paramCount: Int,
    val frameSize: Int,
    val envSize: Int,
    val highestReadCacheIndex: Int,
    val highestWriteCacheIndex: Int,
    val flags: Int,
    val infoOffset: Int,
    val overflowed: Boolean,
)

/**
 * Mutable in-memory representation of a Hermes HBC v96 bytecode bundle.
 *
 * Original bytes up to [origContentEnd] stay in [base] (mutated in-place for headers, string
 * repurposing, and fixed-size bytecode patches), while all relocated function bodies and exception
 * tables append to [tail]. Calling [toFinalBytes] performs a single final allocation and a single
 * SHA-1 footer digest pass.
 */
internal class HbcDocument private constructor(
    private val base: ByteArray,
    val origContentEnd: Int,
    val functionCount: Int,
    val stringKindCount: Int,
    val identifierCount: Int,
    val stringCount: Int,
    val overflowStringCount: Int,
    val stringStorageSize: Int,
    val stringKindOff: Int,
    val identifierOff: Int,
    val smallStrOff: Int,
    val ovfStrOff: Int,
    val strStorageOff: Int,
    val objValueBufferOff: Int,
    val objValueBufferSize: Int,
    private val identifierMask: BooleanArray?,
    val hasStringKindTable: Boolean,
) {
    private val tail = ByteArrayList(16 * 1024)
    private val functionsByName = HashMap<Int, MutableList<FunctionMeta>>()
    private val repurposedStringIds = HashSet<Int>(4)
    private var cachedSortedSpans: LongArray? = null
    private var cachedPrefixMaxEnd: IntArray? = null

    /** Current byte length of content before the 20-byte SHA-1 trailer. */
    val contentEnd: Int
        get() = origContentEnd + tail.size

    /**
     * Returns `true` if [stringId] has `StringKind::Identifier` in the bundle's `stringKindTable`
     * (required for Hermes `GetById*` / `PutById*` / `PutNewOwnById*` opcodes).
     *
     * Synthetic test bundles that omit the string-kind table (`stringKindCount == 0`) return `true`
     * so legacy minimal fixtures continue to work; real bundles and full fixtures enforce strict
     * `StringKind::Identifier` checks.
     */
    fun isIdentifier(stringId: Int): Boolean {
        val mask = identifierMask ?: return true
        return stringId in mask.indices && mask[stringId]
    }

    fun byteAt(offset: Int): Byte =
        if (offset < origContentEnd) base[offset] else tail.byteAt(offset - origContentEnd)

    fun setByte(offset: Int, value: Byte) {
        require(offset in 0 until contentEnd) {
            "Write offset $offset outside document content [0, $contentEnd)."
        }
        if (offset < origContentEnd) {
            base[offset] = value
        } else {
            tail.setByte(offset - origContentEnd, value)
        }
    }

    fun writeBytes(offset: Int, src: ByteArray, srcOffset: Int = 0, length: Int = src.size - srcOffset) {
        require(offset >= 0 && offset + length <= contentEnd) {
            "Write span [$offset, ${offset + length}) outside document content [0, $contentEnd)."
        }
        if (length <= 0) return
        if (offset + length <= origContentEnd) {
            System.arraycopy(src, srcOffset, base, offset, length)
        } else if (offset >= origContentEnd) {
            tail.overwriteBytes(offset - origContentEnd, src, srcOffset, length)
        } else {
            val basePart = origContentEnd - offset
            System.arraycopy(src, srcOffset, base, offset, basePart)
            tail.overwriteBytes(0, src, srcOffset + basePart, length - basePart)
        }
    }

    fun writeU16Le(offset: Int, value: Int) {
        setByte(offset, (value and 0xff).toByte())
        setByte(offset + 1, ((value ushr 8) and 0xff).toByte())
    }

    fun writeU32Le(offset: Int, value: Long) {
        setByte(offset, (value and 0xffL).toByte())
        setByte(offset + 1, ((value ushr 8) and 0xffL).toByte())
        setByte(offset + 2, ((value ushr 16) and 0xffL).toByte())
        setByte(offset + 3, ((value ushr 24) and 0xffL).toByte())
    }

    fun copySlice(offset: Int, length: Int): ByteArray {
        if (offset + length <= origContentEnd) {
            return base.copyOfRange(offset, offset + length)
        }
        if (offset >= origContentEnd) {
            return tail.copySlice(offset - origContentEnd, length)
        }
        val out = ByteArray(length)
        val firstLen = origContentEnd - offset
        System.arraycopy(base, offset, out, 0, firstLen)
        val tailPart = tail.copySlice(0, length - firstLen)
        System.arraycopy(tailPart, 0, out, firstLen, tailPart.size)
        return out
    }

    fun u16Le(offset: Int): Int =
        (byteAt(offset).toInt() and 0xff) or ((byteAt(offset + 1).toInt() and 0xff) shl 8)

    fun i32Le(offset: Int): Int =
        (byteAt(offset).toInt() and 0xff) or
            ((byteAt(offset + 1).toInt() and 0xff) shl 8) or
            ((byteAt(offset + 2).toInt() and 0xff) shl 16) or
            ((byteAt(offset + 3).toInt() and 0xff) shl 24)

    fun u32Le(offset: Int): Long = i32Le(offset).toLong() and 0xffffffffL

    /** Appends [bytes] to the relocation tail aligned to a 4-byte boundary and returns its bundle offset. */
    fun appendAligned4(bytes: ByteArray): Int {
        val aligned = HbcOpcodes.align4(contentEnd)
        val pad = aligned - contentEnd
        if (pad > 0) tail.addZeroPadding(pad)
        val startOffset = contentEnd
        tail.addBytes(bytes, 0, bytes.size)
        return startOffset
    }

    fun appendAligned4U32Array(values: IntArray): Int {
        val aligned = HbcOpcodes.align4(contentEnd)
        val pad = aligned - contentEnd
        if (pad > 0) tail.addZeroPadding(pad)
        val startOffset = contentEnd
        for (v in values) tail.addI32Le(v)
        return startOffset
    }

    /** Writes a single string ID operand anywhere in the document (base or relocated tail). */
    fun writeStringIdOperand(offset: Int, width: Int, stringId: Int, label: String) {
        when (width) {
            1 -> {
                require(stringId <= 0xff) {
                    "Replacement string '$label' ID $stringId exceeds 8-bit short operand width."
                }
                setByte(offset, stringId.toByte())
            }
            2 -> {
                require(stringId <= 0xffff) {
                    "Replacement string '$label' ID $stringId exceeds 16-bit operand width."
                }
                writeU16Le(offset, stringId)
            }
            4 -> {
                writeU32Le(offset, stringId.toLong() and 0xffffffffL)
            }
            else -> error("Unsupported string operand width $width.")
        }
    }

    fun writeSmallFuncHighestReadCacheIndex(funcIdx: Int, newCacheIdx: Int) {
        require(newCacheIdx in 0..0xff) {
            "fn#$funcIdx highestReadCacheIndex ($newCacheIdx) out of 8-bit range [0, 255]."
        }
        val current = readFunctionMeta(funcIdx)
        require(!current.overflowed) {
            "Cannot write small highestReadCacheIndex on overflowed fn#$funcIdx."
        }
        val hOff = HEADER_SIZE + funcIdx * SMALL_FUNC_HEADER_SIZE
        val origW3 = HbcOpcodes.readI32Le(base, hOff + 12)
        val newW3 = (origW3 and 0xffff00ff.toInt()) or ((newCacheIdx and 0xff) shl 8)
        HbcOpcodes.writeU32Le(base, hOff + 12, newW3.toLong() and 0xffffffffL)
        refreshFunction(readFunctionMeta(funcIdx))
    }

    fun clearSmallFuncExceptionHandlerFlag(funcIdx: Int) {
        val current = readFunctionMeta(funcIdx)
        require(!current.overflowed) {
            "Cannot clear small exception-handler flag on overflowed fn#$funcIdx."
        }
        if ((current.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) return
        val hOff = HEADER_SIZE + funcIdx * SMALL_FUNC_HEADER_SIZE
        val origW3 = HbcOpcodes.readI32Le(base, hOff + 12)
        val newW3 = origW3 and (FLAG_HAS_EXCEPTION_HANDLER shl 24).inv()
        HbcOpcodes.writeU32Le(base, hOff + 12, newW3.toLong() and 0xffffffffL)
        refreshFunction(readFunctionMeta(funcIdx))
    }

    fun writeSmallFuncRelocationHeader(
        funcIdx: Int,
        orig: FunctionMeta,
        newOffset: Int,
        newSize: Int,
        newFrameSize: Int,
        newHighestReadCacheIndex: Int,
        newInfoOffset: Int = orig.infoOffset,
        newEnvSize: Int = orig.envSize,
        newParamCount: Int = orig.paramCount,
        newFlags: Int = orig.flags,
    ) {
        require(newHighestReadCacheIndex in 0..0xff) {
            "Relocated fn#$funcIdx newHighestReadCacheIndex ($newHighestReadCacheIndex) out of 8-bit range [0, 255]."
        }
        require(newEnvSize in orig.envSize..0xff) {
            "Relocated fn#$funcIdx newEnvSize ($newEnvSize) out of range [${orig.envSize}, 255]."
        }
        require(newParamCount in 1..0x7f) {
            "Relocated fn#$funcIdx newParamCount ($newParamCount) out of SmallFuncHeader range [1, 127]."
        }
        val cleanFlags = newFlags and FLAG_OVERFLOWED.inv() and FLAG_HAS_DEBUG_INFO.inv()
        val hOff = HEADER_SIZE + funcIdx * SMALL_FUNC_HEADER_SIZE
        val w0 = (newOffset and 0x1ffffff) or ((newParamCount and 0x7f) shl 25)
        val w1 = (newSize and 0x7fff) or ((orig.nameId and 0x1ffff) shl 15)
        val w2 = (newInfoOffset and 0x1ffffff) or ((newFrameSize and 0x7f) shl 25)
        val w3 = (newEnvSize and 0xff) or
            ((newHighestReadCacheIndex and 0xff) shl 8) or
            ((orig.highestWriteCacheIndex and 0xff) shl 16) or
            ((cleanFlags and 0xff) shl 24)
        HbcOpcodes.writeU32Le(base, hOff + 0, w0.toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(base, hOff + 4, w1.toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(base, hOff + 8, w2.toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(base, hOff + 12, w3.toLong() and 0xffffffffL)
    }

    /**
     * Emits a 32-byte `LargeFuncHeader` in the append tail and rewrites the 16-byte function table
     * entry at [funcIdx] as an overflowed pointer (`FLAG_OVERFLOWED = 0x20`).
     */
    fun writeLargeFuncRelocationHeader(
        funcIdx: Int,
        orig: FunctionMeta,
        newOffset: Int,
        newSize: Int,
        newFrameSize: Int,
        newHighestReadCacheIndex: Int,
        newInfoOffset: Int = orig.infoOffset,
        newEnvSize: Int = orig.envSize,
        newParamCount: Int = orig.paramCount,
        newFlags: Int = orig.flags,
    ) {
        require(newHighestReadCacheIndex in 0..0xff) {
            "Relocated fn#$funcIdx newHighestReadCacheIndex ($newHighestReadCacheIndex) out of 8-bit range [0, 255]."
        }
        require(newEnvSize >= orig.envSize) {
            "Relocated fn#$funcIdx newEnvSize ($newEnvSize) must be >= original (${orig.envSize})."
        }
        require(newParamCount >= 1) {
            "Relocated fn#$funcIdx newParamCount ($newParamCount) must be >= 1."
        }
        val cleanFlags = newFlags and FLAG_OVERFLOWED.inv() and FLAG_HAS_DEBUG_INFO.inv()
        val cacheAndFlagsWord = (newHighestReadCacheIndex and 0xff) or
            ((orig.highestWriteCacheIndex and 0xff) shl 8) or
            ((cleanFlags and 0xff) shl 16)
        val largeWords = intArrayOf(
            newOffset,
            newParamCount,
            newSize,
            orig.nameId,
            newInfoOffset,
            newFrameSize,
            newEnvSize,
            cacheAndFlagsWord,
        )
        val largeOff = appendAligned4U32Array(largeWords)
        val smallFlags = (cleanFlags or FLAG_OVERFLOWED) and 0xff
        val hOff = HEADER_SIZE + funcIdx * SMALL_FUNC_HEADER_SIZE
        val w0 = largeOff and 0xffff
        val w1 = 0
        val w2 = (largeOff ushr 16) and 0xffff
        val w3 = smallFlags shl 24
        HbcOpcodes.writeU32Le(base, hOff + 0, w0.toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(base, hOff + 4, w1.toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(base, hOff + 8, w2.toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(base, hOff + 12, w3.toLong() and 0xffffffffL)
    }

    fun readFunctionMeta(index: Int): FunctionMeta {
        val hOff = HEADER_SIZE + index * SMALL_FUNC_HEADER_SIZE
        val w0 = HbcOpcodes.readU32Le(base, hOff)
        val w1 = HbcOpcodes.readU32Le(base, hOff + 4)
        val w2 = HbcOpcodes.readU32Le(base, hOff + 8)
        val w3 = HbcOpcodes.readU32Le(base, hOff + 12)
        val flags = ((w3 ushr 24) and 0xffL).toInt()
        val overflowed = (flags and FLAG_OVERFLOWED) != 0

        val codeOffset: Int
        val codeSize: Int
        val nameId: Int
        val paramCount: Int
        val frameSize: Int
        val envSize: Int
        val readCache: Int
        val writeCache: Int
        val infoOffset: Int

        if (!overflowed) {
            codeOffset = (w0 and 0x1ffffffL).toInt()
            paramCount = ((w0 ushr 25) and 0x7fL).toInt()
            codeSize = (w1 and 0x7fffL).toInt()
            nameId = ((w1 ushr 15) and 0x1ffffL).toInt()
            infoOffset = (w2 and 0x1ffffffL).toInt()
            frameSize = ((w2 ushr 25) and 0x7fL).toInt()
            envSize = (w3 and 0xffL).toInt()
            readCache = ((w3 ushr 8) and 0xffL).toInt()
            writeCache = ((w3 ushr 16) and 0xffL).toInt()
        } else {
            val largeOffsetLong = (((w2 and 0xffffL) shl 16) or (w0 and 0xffffL))
            require(largeOffsetLong + LARGE_FUNC_HEADER_SIZE <= contentEnd.toLong()) {
                "LargeFuncHeader #$index out of bounds at offset $largeOffsetLong (contentEnd=$contentEnd)."
            }
            val lo = largeOffsetLong.toInt()
            codeOffset = u32Le(lo).toInt()
            paramCount = u32Le(lo + 4).toInt()
            codeSize = u32Le(lo + 8).toInt()
            nameId = u32Le(lo + 12).toInt()
            infoOffset = u32Le(lo + 16).toInt()
            frameSize = u32Le(lo + 20).toInt()
            envSize = u32Le(lo + 24).toInt()
            val cacheWord = u32Le(lo + 28)
            readCache = (cacheWord and 0xffL).toInt()
            writeCache = ((cacheWord ushr 8) and 0xffL).toInt()
        }

        require(codeOffset >= 0 && codeSize >= 0 && codeOffset.toLong() + codeSize.toLong() <= contentEnd.toLong()) {
            "Function #$index bytecode range [$codeOffset, ${codeOffset.toLong() + codeSize}) out of bounds."
        }

        return FunctionMeta(
            index = index,
            nameId = nameId,
            codeOffset = codeOffset,
            codeSize = codeSize,
            paramCount = paramCount,
            frameSize = frameSize,
            envSize = envSize,
            highestReadCacheIndex = readCache,
            highestWriteCacheIndex = writeCache,
            flags = flags,
            infoOffset = infoOffset,
            overflowed = overflowed,
        )
    }

    /**
     * Resolves exact string IDs for all strings in [targets] in a single linear scan, preferring
     * `StringKind::Identifier` entries when duplicate strings exist across `String` and `Identifier`
     * kinds, and comparing full 16-bit UTF-16LE code units for UTF-16 entries.
     */
    fun resolveStringIds(targets: Set<String>): Map<String, Int> {
        if (targets.isEmpty()) return emptyMap()
        val byLength = HashMap<Int, MutableList<String>>()
        for (target in targets) {
            byLength.getOrPut(target.length) { ArrayList() }.add(target)
        }

        val resolved = HashMap<String, Int>(targets.size)
        var identResolvedCount = 0
        for (index in 0 until stringCount) {
            val entry = HbcOpcodes.readI32Le(base, smallStrOff + index * 4)
            val isUtf16 = (entry and 1) != 0
            var off = (entry ushr 1) and 0x7fffff
            var len = (entry ushr 24) and 0xff
            if (len == 0xff) {
                require(off < overflowStringCount) {
                    "Overflow string index $off out of bounds ($overflowStringCount)."
                }
                val ovfPos = ovfStrOff + off * OVERFLOW_STRING_ENTRY_SIZE
                off = HbcOpcodes.readU32Le(base, ovfPos).toInt()
                len = HbcOpcodes.readU32Le(base, ovfPos + 4).toInt()
            }

            val candidates = byLength[len] ?: continue
            val byteLen = if (isUtf16) len * 2 else len
            require(off >= 0 && off.toLong() + byteLen.toLong() <= stringStorageSize.toLong()) {
                "String #$index storage span out of bounds."
            }
            val start = strStorageOff + off
            val curIsIdent = isIdentifier(index)
            for (name in candidates) {
                val prev = resolved[name]
                if ((prev == null || (!isIdentifier(prev) && curIsIdent)) &&
                    matchesCodeUnits(start, isUtf16, name)
                ) {
                    if (curIsIdent) identResolvedCount++
                    resolved[name] = index
                }
            }
            if (identResolvedCount == targets.size) break
        }
        return resolved
    }

    /**
     * Scans the HBC string table for a unique string containing [needle] and returns its
     * `(stringId, fullString)` pair. Throws if 0 or >1 strings match.
     */
    fun findUniqueStringContaining(needle: String, label: String): Pair<Int, String> {
        require(needle.isNotEmpty()) { "Needle for $label must not be empty." }
        var foundId = -1
        var foundStr: String? = null
        for (index in 0 until stringCount) {
            val entry = HbcOpcodes.readI32Le(base, smallStrOff + index * 4)
            val isUtf16 = (entry and 1) != 0
            var off = (entry ushr 1) and 0x7fffff
            var len = (entry ushr 24) and 0xff
            if (len == 0xff) {
                require(off < overflowStringCount) {
                    "Overflow string index $off out of bounds ($overflowStringCount)."
                }
                val ovfPos = ovfStrOff + off * OVERFLOW_STRING_ENTRY_SIZE
                off = HbcOpcodes.readU32Le(base, ovfPos).toInt()
                len = HbcOpcodes.readU32Le(base, ovfPos + 4).toInt()
            }
            if (len < needle.length) continue
            val byteLen = if (isUtf16) len * 2 else len
            require(off >= 0 && off.toLong() + byteLen.toLong() <= stringStorageSize.toLong()) {
                "String #$index storage span out of bounds."
            }
            val start = strStorageOff + off
            val decoded = if (!isUtf16) {
                val chars = CharArray(len) { i -> (base[start + i].toInt() and 0xff).toChar() }
                String(chars)
            } else {
                val chars = CharArray(len) { i -> HbcOpcodes.readU16Le(base, start + i * 2).toChar() }
                String(chars)
            }
            if (decoded.contains(needle)) {
                require(foundId < 0) {
                    "Ambiguous match for $label containing '$needle' (str#$foundId and str#$index)."
                }
                foundId = index
                foundStr = decoded
            }
        }
        require(foundId >= 0 && foundStr != null) {
            "Could not locate $label containing '$needle' in HBC string table."
        }
        return foundId to foundStr
    }

    /** Populates function lookup buckets for all functions whose `nameId` is in [wantedNameIds]. */
    fun indexWantedFunctions(wantedNameIds: Set<Int>) {
        functionsByName.clear()
        if (wantedNameIds.isEmpty()) return
        for (index in 0 until functionCount) {
            val hOff = HEADER_SIZE + index * SMALL_FUNC_HEADER_SIZE
            val w0 = HbcOpcodes.readU32Le(base, hOff)
            val w1 = HbcOpcodes.readU32Le(base, hOff + 4)
            val w2 = HbcOpcodes.readU32Le(base, hOff + 8)
            val w3 = HbcOpcodes.readU32Le(base, hOff + 12)
            val flags = ((w3 ushr 24) and 0xffL).toInt()
            val overflowed = (flags and FLAG_OVERFLOWED) != 0
            val nameId = if (!overflowed) {
                ((w1 ushr 15) and 0x1ffffL).toInt()
            } else {
                val largeOffsetLong = (((w2 and 0xffffL) shl 16) or (w0 and 0xffffL))
                require(largeOffsetLong + LARGE_FUNC_HEADER_SIZE <= contentEnd.toLong()) {
                    "LargeFuncHeader #$index out of bounds at offset $largeOffsetLong (contentEnd=$contentEnd)."
                }
                val lo = largeOffsetLong.toInt()
                u32Le(lo + 12).toInt()
            }
            if (nameId !in wantedNameIds) continue
            functionsByName.getOrPut(nameId) { ArrayList(2) }.add(readFunctionMeta(index))
        }
    }

    fun functionsNamed(nameId: Int): List<FunctionMeta> = functionsByName[nameId].orEmpty()

    fun refreshFunction(updated: FunctionMeta) {
        val list = functionsByName[updated.nameId] ?: return
        for (i in list.indices) {
            if (list[i].index == updated.index) {
                list[i] = updated
            }
        }
    }

    /**
     * Repurposes a non-overlapping ASCII string slot from [candidates] in-place to [targetValue],
     * updating the HBC identifier hash table if the repurposed slot is an identifier.
     *
     * Uses cached sorted `[start, end)` storage intervals + prefix-max end bounds so overlap
     * verification runs in $O(\log S)$ per candidate without boxing 65,000 span objects.
     *
     * @param maxStringId Optional upper bound on the accepted string ID (inclusive), e.g. `0xffff`
     *   when callers prefer a 16-bit string table slot.
     */
    fun repurposeExclusiveStringInPlace(
        candidates: List<String>,
        targetValue: String,
        requireIdentifier: Boolean,
        maxStringId: Int = Int.MAX_VALUE,
    ) {
        require(targetValue.isNotEmpty()) { "Cannot repurpose an empty string slot." }
        require(targetValue.all { it.code <= 0xff }) {
            "Cannot write non-Latin-1 string '$targetValue' into 8-bit HBC string storage."
        }
        val targetBytes = ByteArray(targetValue.length) { targetValue[it].code.toByte() }
        val candidateSpans = HashMap<String, MutableList<StringStorageSpan>>(candidates.size * 2)
        val scanLimit = minOf(stringCount, if (maxStringId == Int.MAX_VALUE) stringCount else maxStringId + 1)

        for (index in 0 until scanLimit) {
            val span = readStringEntry(index)
            if (span.isUtf16) continue // Skip UTF-16 entries
            if (span.byteLength != targetBytes.size) continue

            val absOff = strStorageOff + span.byteOffset
            if (matchesCodeUnits(absOff, false, targetValue)) {
                if (!requireIdentifier || isIdentifier(index)) {
                    return // Already present with compatible string kind and ID <= maxStringId.
                }
            }
            if (index in repurposedStringIds) continue
            if (requireIdentifier && !isIdentifier(index)) continue

            for (candName in candidates) {
                if (candName.length == span.byteLength && matchesCodeUnits(absOff, false, candName)) {
                    candidateSpans.getOrPut(candName) { ArrayList(2) }.add(span)
                }
            }
        }

        val (sortedSpans, prefixMaxEnd) = ensureSortedSpanIndex()

        fun isExclusiveSpan(target: StringStorageSpan): Boolean {
            val tStart = target.byteOffset
            val tEnd = tStart + target.byteLength
            val lo = lowerBoundStart(sortedSpans, tStart)
            if (lo > 0 && prefixMaxEnd[lo - 1] > tStart) return false

            var countInWindow = 0
            var i = lo
            while (i < sortedSpans.size) {
                val sStart = (sortedSpans[i] ushr 32).toInt()
                if (sStart >= tEnd) break
                if (++countInWindow > 1) return false
                i++
            }
            return countInWindow == 1
        }

        fun identifierIndexFor(targetId: Int): Int? {
            if (!hasStringKindTable || identifierCount <= 0 || !isIdentifier(targetId)) return null
            var curStr = 0
            var identOrdinal = 0
            for (k in 0 until stringKindCount) {
                val entry = HbcOpcodes.readU32Le(base, stringKindOff + k * 4)
                val isIdent = ((entry ushr 31) and 1L) == 1L
                val count = (entry and 0x7fffffffL).toInt()
                if (targetId in curStr until (curStr + count)) {
                    return if (isIdent) identOrdinal + (targetId - curStr) else null
                }
                if (isIdent) identOrdinal += count
                curStr += count
            }
            return null
        }

        for (candName in candidates) {
            val spans = candidateSpans[candName] ?: continue
            for (span in spans) {
                if (requireIdentifier && !isIdentifier(span.index)) continue
                if (!isExclusiveSpan(span)) continue

                val identIdx = identifierIndexFor(span.index)
                val absOff = strStorageOff + span.byteOffset
                System.arraycopy(targetBytes, 0, base, absOff, targetBytes.size)
                if (identIdx != null && identIdx < identifierCount) {
                    val newHash = hermesIdentifierHash(targetValue)
                    HbcOpcodes.writeU32Le(base, identifierOff + identIdx * 4, newHash.toLong() and 0xffffffffL)
                }
                repurposedStringIds.add(span.index)
                return
            }
        }

        throw IllegalArgumentException(
            "Unable to find a non-overlapping ${targetBytes.size}-byte candidate string to repurpose for '$targetValue' (tried $candidates).",
        )
    }

    private fun readStringEntry(index: Int): StringStorageSpan {
        require(index in 0 until stringCount) {
            "String index $index out of bounds [0, $stringCount)."
        }
        val entry = HbcOpcodes.readI32Le(base, smallStrOff + index * 4)
        val isUtf16 = (entry and 1) != 0
        var off = (entry ushr 1) and 0x7fffff
        var len = (entry ushr 24) and 0xff
        if (len == 0xff) {
            require(off in 0 until overflowStringCount) {
                "Overflow string index $off out of bounds ($overflowStringCount) for string #$index."
            }
            val ovfPos = ovfStrOff + off * OVERFLOW_STRING_ENTRY_SIZE
            val offLong = HbcOpcodes.readU32Le(base, ovfPos)
            val lenLong = HbcOpcodes.readU32Le(base, ovfPos + 4)
            require(offLong <= Int.MAX_VALUE && lenLong <= Int.MAX_VALUE) {
                "Overflow string #$index offset/length exceeds 31-bit bounds."
            }
            off = offLong.toInt()
            len = lenLong.toInt()
        }
        val byteLenLong = if (isUtf16) len.toLong() * 2L else len.toLong()
        require(off >= 0 && byteLenLong >= 0 && off.toLong() + byteLenLong <= stringStorageSize.toLong()) {
            "String #$index storage span [$off, ${off.toLong() + byteLenLong}) exceeds stringStorageSize ($stringStorageSize)."
        }
        return StringStorageSpan(index, isUtf16, off, byteLenLong.toInt())
    }

    private fun ensureSortedSpanIndex(): Pair<LongArray, IntArray> {
        val existingSpans = cachedSortedSpans
        val existingPrefix = cachedPrefixMaxEnd
        if (existingSpans != null && existingPrefix != null) {
            return existingSpans to existingPrefix
        }
        val raw = LongArray(stringCount)
        var n = 0
        for (index in 0 until stringCount) {
            val span = readStringEntry(index)
            if (span.byteLength > 0) {
                raw[n++] = (span.byteOffset.toLong() shl 32) or
                    ((span.byteOffset + span.byteLength).toLong() and 0xffffffffL)
            }
        }
        val spans = raw.copyOf(n)
        Arrays.sort(spans) // Non-negative offsets sort identically under signed & unsigned Long order.
        val prefix = IntArray(n)
        var maxEnd = 0
        for (i in 0 until n) {
            val end = spans[i].toInt()
            if (end > maxEnd) maxEnd = end
            prefix[i] = maxEnd
        }
        cachedSortedSpans = spans
        cachedPrefixMaxEnd = prefix
        return spans to prefix
    }

    private fun lowerBoundStart(sortedSpans: LongArray, targetStart: Int): Int {
        var lo = 0
        var hi = sortedSpans.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            val midStart = (sortedSpans[mid] ushr 32).toInt()
            if (midStart < targetStart) lo = mid + 1 else hi = mid
        }
        return lo
    }

    /** Materializes the final HBC v96 bundle bytes with updated `fileLength` and trailing SHA-1 footer. */
    fun toFinalBytes(): ByteArray {
        val finalContentEnd = contentEnd
        val totalSize = finalContentEnd + SHA1_SIZE
        val out = ByteArray(totalSize)
        System.arraycopy(base, 0, out, 0, origContentEnd)
        if (tail.size > 0) {
            tail.copyInto(out, origContentEnd)
        }
        HbcOpcodes.writeU32Le(out, OFF_FILE_LENGTH, totalSize.toLong())
        val digest = sha1(out, finalContentEnd)
        System.arraycopy(digest, 0, out, finalContentEnd, SHA1_SIZE)
        return out
    }

    private fun matchesCodeUnits(start: Int, isUtf16: Boolean, target: String): Boolean {
        if (!isUtf16) {
            for (i in target.indices) {
                val code = target[i].code
                if (code > 0xff || (base[start + i].toInt() and 0xff) != code) return false
            }
            return true
        }
        for (i in target.indices) {
            val code = target[i].code
            val lo = base[start + i * 2].toInt() and 0xff
            val hi = base[start + i * 2 + 1].toInt() and 0xff
            if ((lo or (hi shl 8)) != code) return false
        }
        return true
    }

    private data class StringStorageSpan(
        val index: Int,
        val isUtf16: Boolean,
        val byteOffset: Int,
        val byteLength: Int,
    )

    companion object {
        const val BUNDLE_PATH: String = "assets/index.android.bundle"
        const val HBC_MAGIC: Long = 0x1f1903c103bc1fc6L
        const val HBC_VERSION: Int = 96
        const val HEADER_SIZE: Int = 128
        const val SHA1_SIZE: Int = 20

        const val SMALL_FUNC_HEADER_SIZE: Int = 16
        const val LARGE_FUNC_HEADER_SIZE: Int = 32
        const val OVERFLOW_STRING_ENTRY_SIZE: Int = 8

        const val FLAG_HAS_EXCEPTION_HANDLER: Int = 0x08
        const val FLAG_HAS_DEBUG_INFO: Int = 0x10
        const val FLAG_OVERFLOWED: Int = 0x20

        const val MAX_SMALL_OFFSET: Int = 0x1ffffff
        const val MAX_SMALL_BYTECODE_SIZE: Int = 0x7fff
        const val MAX_SMALL_FRAME_SIZE: Int = 0x7f

        const val OFF_MAGIC: Int = 0x00
        const val OFF_VERSION: Int = 0x08
        const val OFF_FILE_LENGTH: Int = 0x20
        const val OFF_FUNCTION_COUNT: Int = 0x28
        const val OFF_STRING_KIND_COUNT: Int = 0x2c
        const val OFF_IDENTIFIER_COUNT: Int = 0x30
        const val OFF_STRING_COUNT: Int = 0x34
        const val OFF_OVERFLOW_STRING_COUNT: Int = 0x38
        const val OFF_STRING_STORAGE_SIZE: Int = 0x3c
        const val OFF_ARRAY_BUFFER_SIZE: Int = 0x50
        const val OFF_OBJ_KEY_BUFFER_SIZE: Int = 0x54
        const val OFF_OBJ_VALUE_BUFFER_SIZE: Int = 0x58

        fun parse(bundle: ByteArray): HbcDocument {
            require(bundle.size >= HEADER_SIZE + SHA1_SIZE) {
                "Hermes bundle too small (${bundle.size} bytes)."
            }
            val magic = HbcOpcodes.readU64Le(bundle, OFF_MAGIC)
            require(magic == HBC_MAGIC) {
                "Unsupported bundle magic: 0x${magic.toULong().toString(16)}."
            }
            val version = HbcOpcodes.readU32Le(bundle, OFF_VERSION).toInt()
            require(version == HBC_VERSION) {
                "Unsupported Hermes bytecode version $version (expected $HBC_VERSION)."
            }
            val fileLength = HbcOpcodes.readU32Le(bundle, OFF_FILE_LENGTH)
            require(fileLength == bundle.size.toLong()) {
                "Hermes bundle length mismatch: header=$fileLength actual=${bundle.size}."
            }

            val contentEnd = bundle.size - SHA1_SIZE
            val expectedDigest = sha1(bundle, contentEnd)
            for (i in 0 until SHA1_SIZE) {
                require(bundle[contentEnd + i] == expectedDigest[i]) {
                    "Hermes bundle SHA-1 footer does not match payload."
                }
            }

            val functionCount = readCount(bundle, OFF_FUNCTION_COUNT, contentEnd, "functionCount")
            val stringKindCount = readCount(bundle, OFF_STRING_KIND_COUNT, contentEnd, "stringKindCount")
            val identifierCount = readCount(bundle, OFF_IDENTIFIER_COUNT, contentEnd, "identifierCount")
            val stringCount = readCount(bundle, OFF_STRING_COUNT, contentEnd, "stringCount")
            val overflowStringCount = readCount(bundle, OFF_OVERFLOW_STRING_COUNT, contentEnd, "overflowStringCount")
            val stringStorageSize = readCount(bundle, OFF_STRING_STORAGE_SIZE, contentEnd, "stringStorageSize")

            var cursor = HEADER_SIZE.toLong()
            cursor = HbcOpcodes.align4(cursor + functionCount.toLong() * SMALL_FUNC_HEADER_SIZE)
            val stringKindOff = cursor
            cursor = HbcOpcodes.align4(cursor + stringKindCount.toLong() * 4L)
            val identifierOff = cursor
            cursor = HbcOpcodes.align4(cursor + identifierCount.toLong() * 4L)
            val smallStrOff = cursor
            cursor = HbcOpcodes.align4(cursor + stringCount.toLong() * 4L)
            val ovfStrOff = cursor
            cursor = HbcOpcodes.align4(cursor + overflowStringCount.toLong() * OVERFLOW_STRING_ENTRY_SIZE)
            val strStorageOff = cursor
            val strStorageEnd = strStorageOff + stringStorageSize.toLong()
            require(strStorageEnd <= contentEnd.toLong()) {
                "Hermes string storage end ($strStorageEnd) exceeds bundle content ($contentEnd)."
            }

            val arrayBufferSize = readCount(bundle, OFF_ARRAY_BUFFER_SIZE, contentEnd, "arrayBufferSize")
            val objKeyBufferSize = readCount(bundle, OFF_OBJ_KEY_BUFFER_SIZE, contentEnd, "objKeyBufferSize")
            val objValueBufferSize = readCount(bundle, OFF_OBJ_VALUE_BUFFER_SIZE, contentEnd, "objValueBufferSize")
            val bufCursor0 = HbcOpcodes.align4(strStorageEnd)
            val bufCursor1 = HbcOpcodes.align4(bufCursor0 + arrayBufferSize.toLong())
            val objValueBufferOffLong = HbcOpcodes.align4(bufCursor1 + objKeyBufferSize.toLong())
            val validObjVal = objValueBufferSize > 0 &&
                objValueBufferOffLong + objValueBufferSize.toLong() <= contentEnd.toLong()
            val objValueBufferOff = if (validObjVal) objValueBufferOffLong.toInt() else 0
            val safeObjValueBufferSize = if (validObjVal) objValueBufferSize else 0

            val hasStringKindTable = stringKindCount > 0
            val identifierMask = if (hasStringKindTable) {
                decodeStringKindMask(bundle, stringKindOff.toInt(), stringKindCount, stringCount)
            } else {
                null
            }

            return HbcDocument(
                base = bundle.copyOf(contentEnd),
                origContentEnd = contentEnd,
                functionCount = functionCount,
                stringKindCount = stringKindCount,
                identifierCount = identifierCount,
                stringCount = stringCount,
                overflowStringCount = overflowStringCount,
                stringStorageSize = stringStorageSize,
                stringKindOff = stringKindOff.toInt(),
                identifierOff = identifierOff.toInt(),
                smallStrOff = smallStrOff.toInt(),
                ovfStrOff = ovfStrOff.toInt(),
                strStorageOff = strStorageOff.toInt(),
                objValueBufferOff = objValueBufferOff,
                objValueBufferSize = safeObjValueBufferSize,
                identifierMask = identifierMask,
                hasStringKindTable = hasStringKindTable,
            )
        }

        private fun decodeStringKindMask(
            bundle: ByteArray,
            stringKindOff: Int,
            stringKindCount: Int,
            stringCount: Int,
        ): BooleanArray {
            val mask = BooleanArray(stringCount)
            var cursor = 0
            for (i in 0 until stringKindCount) {
                val entry = HbcOpcodes.readU32Le(bundle, stringKindOff + i * 4)
                val isIdent = ((entry ushr 31) and 1L) == 1L
                val count = (entry and 0x7fffffffL).toInt()
                require(count >= 0 && cursor + count <= stringCount) {
                    "Hermes stringKindTable run #$i ($cursor + $count) exceeds stringCount $stringCount."
                }
                if (isIdent) {
                    for (j in cursor until (cursor + count)) {
                        mask[j] = true
                    }
                }
                cursor += count
            }
            require(cursor == stringCount) {
                "Hermes stringKindTable covers $cursor strings (expected $stringCount)."
            }
            return mask
        }

        /** Hermes `hashString` (Jenkins loop without final avalanche, matching HBC v96 identifier table). */
        internal fun hermesIdentifierHash(value: String): Int {
            var hash = 0
            for (ch in value) {
                hash += ch.code
                hash += hash shl 10
                hash = hash xor (hash ushr 6)
            }
            return hash
        }

        private fun readCount(bundle: ByteArray, offset: Int, maxBound: Int, name: String): Int {
            val raw = HbcOpcodes.readU32Le(bundle, offset)
            require(raw in 0..maxBound.toLong()) {
                "Hermes header field $name ($raw) out of range."
            }
            return raw.toInt()
        }

        private fun sha1(bytes: ByteArray, length: Int): ByteArray {
            val digest = MessageDigest.getInstance("SHA-1")
            digest.update(bytes, 0, length)
            return digest.digest()
        }
    }
}
