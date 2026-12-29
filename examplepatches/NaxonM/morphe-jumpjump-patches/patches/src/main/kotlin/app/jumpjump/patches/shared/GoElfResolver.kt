package app.jumpjump.patches.shared

import java.nio.ByteBuffer
import java.nio.ByteOrder

internal data class GoFunc(
    val name: String,
    val va: Long,
    val fo: Int,
    val size: Int,
)

/**
 * Dual-architecture (ELF64 arm64-v8a & ELF32 armeabi-v7a) resolver for Go .gopclntab,
 * .dynsym text-base anchors (handling ARM32 LLD veneer islands), and .rodata padding slots.
 */
internal class GoElfResolver(private val data: ByteArray) {
    private data class LoadSeg(val vaddr: Long, val filesz: Long, val offset: Long)
    private data class Section(val name: String, val addr: Long, val offset: Long, val size: Long, val link: Int)

    private val bb: ByteBuffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
    val is64Bit: Boolean
    private val loadSegs: List<LoadSeg>
    private val sections: Map<String, Section>
    private val sectionList: List<Section>
    private val text: Section
    private val functions: Map<String, Pair<Long, Int>> // name -> (entryOff, size)
    private val textBase64: Long
    private val arm32LowBase: Long
    private val arm32HighBase: Long

    init {
        require(
            data.size >= 64 &&
                data[0] == 0x7F.toByte() &&
                data[1] == 'E'.code.toByte() &&
                data[2] == 'L'.code.toByte() &&
                data[3] == 'F'.code.toByte() &&
                (data[4] == 2.toByte() || data[4] == 1.toByte()) &&
                data[5] == 1.toByte() // Little-endian
        ) { "libgojni.so is not a little-endian ELF32/ELF64 binary" }

        is64Bit = data[4] == 2.toByte()

        val segs = mutableListOf<LoadSeg>()
        val secs = mutableListOf<Section>()
        val secMap = mutableMapOf<String, Section>()

        if (is64Bit) {
            val ePhoff = bb.getLong(32).toInt()
            val eShoff = bb.getLong(40).toInt()
            val ePhentsize = bb.getShort(54).toInt() and 0xFFFF
            val ePhnum = bb.getShort(56).toInt() and 0xFFFF
            val eShentsize = bb.getShort(58).toInt() and 0xFFFF
            val eShnum = bb.getShort(60).toInt() and 0xFFFF
            val eShstrndx = bb.getShort(62).toInt() and 0xFFFF

            for (i in 0 until ePhnum) {
                val off = ePhoff + i * ePhentsize
                if (bb.getInt(off) == 1) {
                    segs.add(LoadSeg(bb.getLong(off + 16), bb.getLong(off + 32), bb.getLong(off + 8)))
                }
            }
            val shstrOff = bb.getLong(eShoff + eShstrndx * eShentsize + 24).toInt()
            for (i in 0 until eShnum) {
                val off = eShoff + i * eShentsize
                val sName = readCString(shstrOff + bb.getInt(off))
                val sec = Section(sName, bb.getLong(off + 16), bb.getLong(off + 24), bb.getLong(off + 32), bb.getInt(off + 40))
                secs.add(sec)
                if (sName.isNotEmpty()) secMap[sName] = sec
            }
        } else {
            val ePhoff = bb.getInt(28).toLong() and 0xFFFFFFFFL
            val eShoff = bb.getInt(32).toLong() and 0xFFFFFFFFL
            val ePhentsize = bb.getShort(42).toInt() and 0xFFFF
            val ePhnum = bb.getShort(44).toInt() and 0xFFFF
            val eShentsize = bb.getShort(46).toInt() and 0xFFFF
            val eShnum = bb.getShort(48).toInt() and 0xFFFF
            val eShstrndx = bb.getShort(50).toInt() and 0xFFFF

            for (i in 0 until ePhnum) {
                val off = (ePhoff + i * ePhentsize).toInt()
                if (bb.getInt(off) == 1) {
                    val pOff = bb.getInt(off + 4).toLong() and 0xFFFFFFFFL
                    val pVa = bb.getInt(off + 8).toLong() and 0xFFFFFFFFL
                    val pFilesz = bb.getInt(off + 16).toLong() and 0xFFFFFFFFL
                    segs.add(LoadSeg(pVa, pFilesz, pOff))
                }
            }
            val shstrOff = (bb.getInt((eShoff + eShstrndx * eShentsize + 16).toInt()).toLong() and 0xFFFFFFFFL).toInt()
            for (i in 0 until eShnum) {
                val off = (eShoff + i * eShentsize).toInt()
                val sName = readCString(shstrOff + bb.getInt(off))
                val sAddr = bb.getInt(off + 12).toLong() and 0xFFFFFFFFL
                val sOff = bb.getInt(off + 16).toLong() and 0xFFFFFFFFL
                val sSize = bb.getInt(off + 20).toLong() and 0xFFFFFFFFL
                val sLink = bb.getInt(off + 24)
                val sec = Section(sName, sAddr, sOff, sSize, sLink)
                secs.add(sec)
                if (sName.isNotEmpty()) secMap[sName] = sec
            }
        }

        loadSegs = segs
        sectionList = secs
        sections = secMap
        text = sections[".text"] ?: error("Missing .text section in libgojni.so")
        val pcln = sections[".gopclntab"] ?: error("Missing .gopclntab section in libgojni.so")

        val pclnOff = pcln.offset.toInt()
        val magic = bb.getInt(pclnOff)
        require(magic == 0xFFFFFFF1.toInt()) {
            "Unsupported .gopclntab magic: 0x${Integer.toHexString(magic)}"
        }
        val minLC = data[pclnOff + 6].toInt() and 0xFF
        val ptrSize = data[pclnOff + 7].toInt() and 0xFF
        val expectedPtr = if (is64Bit) 8 else 4
        require(minLC == 4 && ptrSize == expectedPtr) {
            "Unexpected .gopclntab header: minLC=$minLC ptrSize=$ptrSize (expected $expectedPtr)"
        }

        val nfunc: Int
        val funcnameOffset: Int
        val pclnOffset: Int
        if (is64Bit) {
            nfunc = bb.getLong(pclnOff + 8).toInt()
            funcnameOffset = bb.getLong(pclnOff + 32).toInt()
            pclnOffset = bb.getLong(pclnOff + 64).toInt()
        } else {
            nfunc = bb.getInt(pclnOff + 8)
            funcnameOffset = bb.getInt(pclnOff + 20)
            pclnOffset = bb.getInt(pclnOff + 36)
        }
        val ftabOff = pclnOff + pclnOffset

        val map = HashMap<String, Pair<Long, Int>>(nfunc)
        for (i in 0 until nfunc) {
            val entryOff = bb.getInt(ftabOff + i * 8).toLong() and 0xFFFFFFFFL
            val funcOff = bb.getInt(ftabOff + i * 8 + 4)
            val nextEntryOff = bb.getInt(ftabOff + (i + 1) * 8).toLong() and 0xFFFFFFFFL
            val nameOff = bb.getInt(ftabOff + funcOff + 4)
            val name = readCString(pclnOff + funcnameOffset + nameOff)
            if (name.isNotEmpty() && !map.containsKey(name)) {
                map[name] = entryOff to (nextEntryOff - entryOff).toInt()
            }
        }
        functions = map

        if (is64Bit) {
            textBase64 = resolveTextBaseArm64()
            arm32LowBase = 0L
            arm32HighBase = 0L
        } else {
            textBase64 = 0L
            val (low, high) = resolveTextBasesArm32()
            arm32LowBase = low
            arm32HighBase = high
        }
    }

    private fun resolveTextBaseArm64(): Long {
        val certOff = functions[SYM_CERT_STRING]?.first
            ?: error("Missing Go symbol $SYM_CERT_STRING")
        val pkgOff = functions[SYM_GET_PKG]?.first
            ?: error("Missing Go symbol $SYM_GET_PKG")
        val logOff = functions[SYM_LOGGER_SUBMIT]?.first
            ?: error("Missing Go symbol $SYM_LOGGER_SUBMIT")
        val adxOff = functions[SYM_ADX_GROUPS]?.first
            ?: error("Missing Go symbol $SYM_ADX_GROUPS")

        val certHead = hexToBytes("900b40f9f1c300d13f0210eb")
        val stackCheck = hexToBytes("900b40f9")
        val textStart = text.offset.toInt()
        val textEnd = textStart + text.size.toInt()
        val candidates = mutableListOf<Long>()

        var pos = textStart
        val maxSearch = minOf(textEnd - 16, textStart + 0x2000000)
        while (pos < maxSearch) {
            val idx = indexOfBytes(data, certHead, pos, maxSearch)
            if (idx < 0) break
            val baseVa = (text.addr + (idx - textStart)) - certOff
            if (baseVa >= text.addr && baseVa < text.addr + 0x20000L && (baseVa and 0xFL) == 0L) {
                val pFo = vaToFo(baseVa + pkgOff)
                val lFo = vaToFo(baseVa + logOff)
                val aFo = vaToFo(baseVa + adxOff)
                if (pFo != null && lFo != null && aFo != null &&
                    (matchesAt(data, pFo, stackCheck) || isAdrpStrRetStub(pFo)) &&
                    (matchesAt(data, lFo, stackCheck) || matchesAt(data, lFo, RET_ERR_NIL)) &&
                    (matchesAt(data, aFo, stackCheck) || matchesAt(data, aFo, RET_ERR_NIL))
                ) {
                    candidates.add(baseVa)
                }
            }
            pos = idx + 4
        }

        // Fallback if CertInfo.String was already replaced by our ADRP stub.
        if (candidates.isEmpty()) {
            val pkgStub = hexToBytes("900b40f9ff6330eb")
            pos = textStart
            while (pos < maxSearch) {
                val idx = indexOfBytes(data, pkgStub, pos, maxSearch)
                if (idx < 0) break
                val baseVa = (text.addr + (idx - textStart)) - pkgOff
                if (baseVa >= text.addr && baseVa < text.addr + 0x20000L && (baseVa and 0xFL) == 0L) {
                    val lFo = vaToFo(baseVa + logOff)
                    val aFo = vaToFo(baseVa + adxOff)
                    val cFo = vaToFo(baseVa + certOff)
                    if (lFo != null && aFo != null && cFo != null &&
                        (matchesAt(data, lFo, stackCheck) || matchesAt(data, lFo, RET_ERR_NIL)) &&
                        (matchesAt(data, aFo, stackCheck) || matchesAt(data, aFo, RET_ERR_NIL)) &&
                        isAdrpStrRetStub(cFo)
                    ) {
                        candidates.add(baseVa)
                    }
                }
                pos = idx + 4
            }
        }

        require(candidates.size == 1) {
            "Expected unique Go text_base in arm64 libgojni.so, found ${candidates.map { "0x${it.toString(16)}" }}"
        }
        return candidates[0]
    }

    /**
     * ARM32 Go shared libraries compiled with LLD can contain thunk/veneer islands
     * that shift upper .gopclntab entry offsets relative to lower ones (e.g. +0xadc in 3.6.6).
     * Resolve exact bases directly from exported _cgoexp_* symbols in .dynsym.
     */
    private fun resolveTextBasesArm32(): Pair<Long, Long> {
        val dynsym = sections[".dynsym"] ?: error("Missing .dynsym section in arm32 libgojni.so")
        val dynstr = sectionList.getOrNull(dynsym.link) ?: error("Missing .dynstr section in arm32 libgojni.so")
        val symOff = dynsym.offset.toInt()
        val symCount = (dynsym.size / 16L).toInt()
        val strOff = dynstr.offset.toInt()

        var lowBase: Long? = null
        var highBase: Long? = null
        for (i in 0 until symCount) {
            val base = symOff + i * 16
            val stName = bb.getInt(base)
            val stValue = bb.getInt(base + 4).toLong() and 0xFFFFFFFFL
            if (stValue == 0L) continue
            val name = readCString(strOff + stName)
            if (!name.startsWith("_cgoexp_")) continue
            val (eo, _) = functions[name] ?: continue
            val candidateBase = stValue - eo
            if (eo < 0x1000000L && name.endsWith("_callMain")) {
                lowBase = candidateBase
            } else if (name.endsWith("_proxyxvpnmobilesdk__InitPprof")) {
                highBase = candidateBase
            }
        }

        // General fallback if symbol names ever change: anchor low on CertInfo+getPackageName+submitLogItems
        // and high on any _cgoexp_*_proxyxvpnmobilesdk__* symbol.
        if (lowBase == null || highBase == null) {
            for (i in 0 until symCount) {
                val base = symOff + i * 16
                val stName = bb.getInt(base)
                val stValue = bb.getInt(base + 4).toLong() and 0xFFFFFFFFL
                if (stValue == 0L) continue
                val name = readCString(strOff + stName)
                if (!name.startsWith("_cgoexp_")) continue
                val (eo, _) = functions[name] ?: continue
                if (lowBase == null && eo < 0x1000000L) lowBase = stValue - eo
                if (highBase == null && eo >= 0x1800000L) highBase = stValue - eo
            }
        }

        require(lowBase != null && highBase != null) {
            "Failed to resolve ARM32 dual text bases from .dynsym (low=$lowBase high=$highBase)"
        }
        // Validate the verified 3.6.6 midpoint (0x1500000) still separates core Go funcs from cgo proxies.
        val certOff = functions[SYM_CERT_STRING]?.first ?: error("Missing $SYM_CERT_STRING")
        val pkgOff = functions[SYM_GET_PKG]?.first ?: error("Missing $SYM_GET_PKG")
        val initPprofOff = functions.entries.firstOrNull {
            it.key.startsWith("_cgoexp_") && it.key.endsWith("_proxyxvpnmobilesdk__InitPprof")
        }?.value?.first ?: error("Missing _cgoexp_*_InitPprof")
        require(certOff < ARM32_HIGH_BASE_SPLIT && pkgOff < ARM32_HIGH_BASE_SPLIT && initPprofOff >= ARM32_HIGH_BASE_SPLIT) {
            "ARM32 dual-base split 0x${ARM32_HIGH_BASE_SPLIT.toString(16)} does not separate symbols in this binary; re-verify before patching."
        }
        return lowBase to highBase
    }

    fun resolve(symbolName: String): GoFunc {
        val (entryOff, size) = functions[symbolName]
            ?: error("Go symbol not found in .gopclntab: $symbolName")
        val va = if (is64Bit) {
            textBase64 + entryOff
        } else {
            val base = if (entryOff < ARM32_HIGH_BASE_SPLIT) arm32LowBase else arm32HighBase
            base + entryOff
        }
        val fo = vaToFo(va) ?: error("Cannot map VA 0x${va.toString(16)} to file offset for $symbolName")
        return GoFunc(symbolName, va, fo, size)
    }

    fun resolveCgoExport(suffix: String): GoFunc {
        val match = functions.keys.firstOrNull {
            it.startsWith("_cgoexp_") && it.endsWith("_$suffix")
        } ?: error("Go cgo export not found for suffix: $suffix")
        return resolve(match)
    }

    fun vaToFo(va: Long): Int? {
        for (seg in loadSegs) {
            if (va >= seg.vaddr && va < seg.vaddr + seg.filesz) {
                return (seg.offset + (va - seg.vaddr)).toInt()
            }
        }
        return null
    }

    private fun readCString(offset: Int): String {
        var end = offset
        while (end < data.size && data[end] != 0.toByte()) end++
        return String(data, offset, end - offset, Charsets.UTF_8)
    }

    private fun matchesAt(buf: ByteArray, offset: Int, expected: ByteArray): Boolean {
        if (offset < 0 || offset + expected.size > buf.size) return false
        for (i in expected.indices) {
            if (buf[offset + i] != expected[i]) return false
        }
        return true
    }

    private fun isAdrpStrRetStub(offset: Int): Boolean {
        if (offset < 0 || offset + 16 > data.size) return false
        val i0 = bb.getInt(offset)
        val i1 = bb.getInt(offset + 4)
        val i2 = bb.getInt(offset + 8)
        val i3 = bb.getInt(offset + 12)
        return (i0 and 0x9F00001F.toInt()) == 0x90000000.toInt() &&
            (i1 and 0xFFC003FF.toInt()) == 0x91000000.toInt() &&
            (i2 and 0xFFE0001F.toInt()) == 0x52800001 &&
            i3 == 0xD65F03C0.toInt()
    }

    private fun indexOfBytes(buf: ByteArray, needle: ByteArray, from: Int, to: Int): Int {
        val limit = minOf(to, buf.size) - needle.size
        var i = from
        val first = needle[0]
        while (i <= limit) {
            if (buf[i] == first) {
                var ok = true
                for (j in 1 until needle.size) {
                    if (buf[i + j] != needle[j]) {
                        ok = false
                        break
                    }
                }
                if (ok) return i
            }
            i++
        }
        return -1
    }

    companion object {
        const val SYM_CERT_STRING = "github.com/avast/apkverifier.(*CertInfo).String"
        const val SYM_GET_PKG = "x_sdk/utils.getPackageName"
        const val SYM_LOGGER_SUBMIT = "x_sdk/utils.(*LoggerService).submitLogItems"
        const val SYM_ADX_GROUPS = "x_sdk/utils.(*AdxService).UpdateGroups"
        private const val ARM32_HIGH_BASE_SPLIT = 0x1500000L
        val GO_STACK_CHECK = hexToBytes("900b40f9")
        val ARM32_STACK_CHECK = hexToBytes("08109ae5") // ldr r1, [sl, #8]
        val RET_ERR_NIL = hexToBytes("e0031faae1031faac0035fd6")

        /**
         * Overwrites a Go string-returning function with an inline stub + ASCII payload right
         * after the return instruction so .rodata (and Go GCData bitmaps) remain untouched.
         */
        fun patchInlineStringReturn(
            so: ByteArray,
            fn: GoFunc,
            payload: ByteArray,
            is64Bit: Boolean,
            arm32PtrStackOff: Int = 0,
            label: String,
        ) {
            val stub = if (is64Bit) {
                buildArm64InlineStringStub(fn.va, payload)
            } else {
                buildArm32InlineStringStub(fn.va, payload, arm32PtrStackOff)
            }
            require(fn.size >= stub.size) {
                "$label: ${fn.name} body too small (${fn.size} B < ${stub.size} B required for inline string return)"
            }
            require(fn.fo >= 0 && fn.fo + stub.size <= so.size) {
                "$label: ${fn.name} file range out of bounds (0x${fn.fo.toString(16)} + ${stub.size})"
            }
            if (so.copyOfRange(fn.fo, fn.fo + stub.size).contentEquals(stub)) {
                return
            }
            val expectedPrologue = if (is64Bit) GO_STACK_CHECK else ARM32_STACK_CHECK
            require(so.copyOfRange(fn.fo, fn.fo + expectedPrologue.size).contentEquals(expectedPrologue)) {
                "Unexpected prologue for $label at 0x${fn.fo.toString(16)}"
            }
            System.arraycopy(stub, 0, so, fn.fo, stub.size)
        }

        private fun buildArm64InlineStringStub(fnVa: Long, payload: ByteArray): ByteArray {
            require(payload.size <= 0xFFFF) { "Inline ARM64 string payload exceeds 65535 B: ${payload.size}" }
            val targetVa = fnVa + 16L
            val adrpOff = (targetVa and 0xFFFL).toInt()
            val stub = ByteArray(16 + payload.size)
            writeUInt32LE(stub, 0, encodeAdrp(0, fnVa, targetVa))
            writeUInt32LE(stub, 4, 0x91000000.toInt() or (adrpOff shl 10))
            writeUInt32LE(stub, 8, 0x52800000.toInt() or (payload.size shl 5) or 1)
            writeUInt32LE(stub, 12, 0xD65F03C0.toInt())
            System.arraycopy(payload, 0, stub, 16, payload.size)
            return stub
        }

        /**
         * Builds a 28-byte ARM32 Go ABI0 stub storing (fnVa + 28, len) at [sp, #ptrStackOff] /
         * [sp, #ptrStackOff+4], followed immediately by the payload bytes inside the dead body.
         */
        private fun buildArm32InlineStringStub(fnVa: Long, payload: ByteArray, ptrStackOff: Int): ByteArray {
            require(payload.size <= 0xFFFF) { "Inline ARM32 string payload exceeds 65535 B: ${payload.size}" }
            val strLen = payload.size
            val stub = ByteArray(28 + strLen)
            val delta = ((fnVa + 28L) - (fnVa + 12L)).toInt()
            val movwLen = 0xE3001000.toInt() or (((strLen ushr 12) and 0xF) shl 16) or (strLen and 0xFFF)
            writeUInt32LE(stub, 0, 0xE59F0010.toInt())                       // ldr r0, [pc, #0x10] -> word 6
            writeUInt32LE(stub, 4, 0xE08F0000.toInt())                       // add r0, pc, r0      -> pc = fnVa + 12
            writeUInt32LE(stub, 8, 0xE58D0000.toInt() or ptrStackOff)        // str r0, [sp, #ptrStackOff]
            writeUInt32LE(stub, 12, movwLen)                                 // movw r1, #strLen
            writeUInt32LE(stub, 16, 0xE58D1000.toInt() or (ptrStackOff + 4)) // str r1, [sp, #ptrStackOff+4]
            writeUInt32LE(stub, 20, 0xE12FFF1E.toInt())                      // bx lr
            writeUInt32LE(stub, 24, delta)                                   // .word delta (16)
            System.arraycopy(payload, 0, stub, 28, strLen)
            return stub
        }
    }
}
