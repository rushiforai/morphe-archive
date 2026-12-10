package dev.betteronenote.patches

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale

internal class ElfBinary(private val data: ByteArray) {
    private data class Section(
        val type: Int,
        val off: Long,
        val size: Long,
        val link: Int,
        val entsize: Long,
    )

    private data class LoadSegment(
        val vaddr: Long,
        val offset: Long,
        val filesz: Long,
    )

    val machine: Int
    val symbols = LinkedHashMap<String, Long>()
    private val loads = ArrayList<LoadSegment>()

    init {
        require(data.size > 64 && data[0] == 0x7f.toByte() && data[1] == 'E'.code.toByte() && data[2] == 'L'.code.toByte() && data[3] == 'F'.code.toByte()) {
            "Not a valid ELF binary"
        }
        val is64 = data[4] == 2.toByte()
        val buf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        machine = buf.getShort(18).toInt() and 0xFFFF

        val phoff: Long
        val shoff: Long
        val phentsize: Int
        val phnum: Int
        val shentsize: Int
        val shnum: Int

        if (is64) {
            phoff = buf.getLong(32)
            shoff = buf.getLong(40)
            phentsize = buf.getShort(54).toInt() and 0xFFFF
            phnum = buf.getShort(56).toInt() and 0xFFFF
            shentsize = buf.getShort(58).toInt() and 0xFFFF
            shnum = buf.getShort(60).toInt() and 0xFFFF
        } else {
            phoff = buf.getInt(28).toLong() and 0xFFFFFFFFL
            shoff = buf.getInt(32).toLong() and 0xFFFFFFFFL
            phentsize = buf.getShort(42).toInt() and 0xFFFF
            phnum = buf.getShort(44).toInt() and 0xFFFF
            shentsize = buf.getShort(46).toInt() and 0xFFFF
            shnum = buf.getShort(48).toInt() and 0xFFFF
        }

        for (i in 0 until phnum) {
            val base = (phoff + i.toLong() * phentsize).toInt()
            if (buf.getInt(base) == 1) { // PT_LOAD
                if (is64) {
                    loads.add(LoadSegment(buf.getLong(base + 16), buf.getLong(base + 8), buf.getLong(base + 32)))
                } else {
                    loads.add(
                        LoadSegment(
                            buf.getInt(base + 8).toLong() and 0xFFFFFFFFL,
                            buf.getInt(base + 4).toLong() and 0xFFFFFFFFL,
                            buf.getInt(base + 16).toLong() and 0xFFFFFFFFL,
                        ),
                    )
                }
            }
        }

        val sections = ArrayList<Section>(shnum)
        for (i in 0 until shnum) {
            val base = (shoff + i.toLong() * shentsize).toInt()
            if (is64) {
                sections.add(
                    Section(
                        buf.getInt(base + 4),
                        buf.getLong(base + 24),
                        buf.getLong(base + 32),
                        buf.getInt(base + 40),
                        buf.getLong(base + 56),
                    ),
                )
            } else {
                sections.add(
                    Section(
                        buf.getInt(base + 4),
                        buf.getInt(base + 16).toLong() and 0xFFFFFFFFL,
                        buf.getInt(base + 20).toLong() and 0xFFFFFFFFL,
                        buf.getInt(base + 24),
                        buf.getInt(base + 36).toLong() and 0xFFFFFFFFL,
                    ),
                )
            }
        }

        for (sec in sections) {
            if ((sec.type == 2 || sec.type == 11) && sec.entsize != 0L) {
                val strOff = sections[sec.link].off
                val count = (sec.size / sec.entsize).toInt()
                for (i in 0 until count) {
                    val entryOff = (sec.off + i.toLong() * sec.entsize).toInt()
                    val nameIdx = buf.getInt(entryOff)
                    val value = if (is64) buf.getLong(entryOff + 8) else (buf.getInt(entryOff + 4).toLong() and 0xFFFFFFFFL)
                    if (nameIdx != 0 && value != 0L) {
                        val name = readCString((strOff + nameIdx).toInt())
                        if (!symbols.containsKey(name)) {
                            symbols[name] = value
                        }
                    }
                }
            }
        }
    }

    private fun readCString(start: Int): String {
        var end = start
        while (end < data.size && data[end] != 0.toByte()) end++
        return String(data, start, end - start, Charsets.UTF_8)
    }

    fun findSymbol(predicate: (String) -> Boolean): Long? =
        symbols.entries.firstOrNull { predicate(it.key) }?.value

    fun vaToOff(va: Long): Int {
        for (seg in loads) {
            if (va >= seg.vaddr && va < seg.vaddr + seg.filesz) {
                return (seg.offset + (va - seg.vaddr)).toInt()
            }
        }
        error("Virtual address 0x${va.toString(16)} outside PT_LOAD")
    }

    fun offToVa(off: Long): Long {
        for (seg in loads) {
            if (off >= seg.offset && off < seg.offset + seg.filesz) {
                return seg.vaddr + (off - seg.offset)
            }
        }
        error("File offset 0x${off.toString(16)} outside PT_LOAD")
    }
}

internal object LibPlatPatcher {
    private const val EM_ARM = 40
    private const val EM_X86_64 = 62
    private const val EM_AARCH64 = 183

    private val RET_ZERO = mapOf(
        EM_AARCH64 to byteArrayOf(0xE0.toByte(), 0x03, 0x1F, 0x2A, 0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte()),
        EM_ARM to byteArrayOf(0x00, 0x20, 0x70, 0x47),
        EM_X86_64 to byteArrayOf(0x31, 0xC0.toByte(), 0xC3.toByte()),
    )

    private val CERT_BRANCH_GUARDS = mapOf(
        EM_AARCH64 to setOf("41fbff54"),
        EM_ARM to setOf("a3d1"),
        EM_X86_64 to setOf("e966ffffff", "e94fffffff"),
    )

    fun patch(original: ByteArray): ByteArray {
        val elf = ElfBinary(original)
        val out = original.copyOf()

        val initSym = elf.findSymbol { it.contains("OfficeNativeHelpers") && it.contains("Initialize") }
            ?: error("OfficeNativeHelpers::Initialize symbol not found in libplat.so")
        val createThreadSym = elf.symbols["CreateThread"]
            ?: error("CreateThread symbol not found in libplat.so")

        val base = initSym and -2L
        val nextSym = elf.symbols.values.map { it and -2L }.filter { it > base }.minOrNull()
        val scanSize = minOf((nextSym ?: (base + 24576L)) - base, 24576L).toInt()
        val fileBase = elf.vaToOff(base)

        val (callVa, callLen) = findCreateThreadCall(elf, out, fileBase, base, scanSize, createThreadSym)
        writeNop(elf, out, callVa, callLen)

        val guards = CERT_BRANCH_GUARDS[elf.machine] ?: error("Unsupported ELF machine: ${elf.machine}")
        val certBranches = findCertBranches(elf, out, fileBase, base, scanSize, callVa, callLen)
            .filter { (va, len) -> hex(out, elf.vaToOff(va), len) in guards }

        if (certBranches.isEmpty()) {
            error("No guarded cert-mismatch branch found in libplat.so")
        }
        for ((va, len) in certBranches) {
            writeNop(elf, out, va, len)
        }

        val wiperVa = decodeWiperAddress(elf, out, callVa) and -2L
        val retZero = RET_ZERO[elf.machine] ?: error("Unsupported ELF machine: ${elf.machine}")
        retZero.copyInto(out, elf.vaToOff(wiperVa))
        return out
    }

    private fun writeNop(elf: ElfBinary, out: ByteArray, va: Long, len: Int) {
        val alignedVa = if (elf.machine == EM_ARM) va and -2L else va
        val fileOff = elf.vaToOff(alignedVa)
        val nop = when (elf.machine) {
            EM_ARM -> byteArrayOf(0x00, 0xBF.toByte())
            EM_AARCH64 -> byteArrayOf(0x1F, 0x20, 0x03, 0xD5.toByte())
            else -> byteArrayOf(0x90.toByte())
        }
        var offset = 0
        while (offset < len) {
            nop.copyInto(out, fileOff + offset)
            offset += nop.size
        }
    }

    private fun findCreateThreadCall(
        elf: ElfBinary,
        data: ByteArray,
        fileBase: Int,
        base: Long,
        size: Int,
        target: Long,
    ): Pair<Long, Int> {
        val targetAligned = target and -2L
        when (elf.machine) {
            EM_ARM -> {
                var i = 0
                while (i < size - 4) {
                    val h1 = u16(data, fileBase + i)
                    val h2 = u16(data, fileBase + i + 2)
                    if ((h1 and 0xF800) == 0xF000 && (h2 and 0xC000) == 0xC000) {
                        val s = (h1 shr 10) and 1
                        val j1 = (h2 shr 13) and 1
                        val j2 = (h2 shr 11) and 1
                        var imm = (s shl 24) or ((1 - (j1 xor s)) shl 23) or ((1 - (j2 xor s)) shl 22) or
                            ((h1 and 0x3FF) shl 12) or ((h2 and 0x7FF) shl 1)
                        if (s != 0) imm -= (1 shl 25)
                        val pc = base + i
                        var dest = pc + 4 + imm
                        if (((h2 shr 12) and 1) == 0) dest = dest and -4L
                        if (dest == targetAligned || dest == target) return pc to 4
                    }
                    i += 2
                }
            }
            EM_X86_64 -> {
                for (i in 0 until size - 5) {
                    if (data[fileBase + i] == 0xE8.toByte()) {
                        val pc = base + i
                        if (pc + 5 + s32(data, fileBase + i + 1) == targetAligned) return pc to 5
                    }
                }
            }
            EM_AARCH64 -> {
                var i = 0
                while (i < size) {
                    val insn = u32(data, fileBase + i)
                    if ((insn and 0xFC000000.toInt()) == 0x94000000.toInt()) {
                        var imm = insn and 0x03FFFFFF
                        if ((insn and 0x02000000) != 0) imm -= 0x04000000
                        val pc = base + i
                        if (pc + imm.toLong() * 4L == targetAligned) return pc to 4
                    }
                    i += 4
                }
            }
        }
        error("CreateThread call not found in OfficeNativeHelpers::Initialize")
    }

    private fun findCertBranches(
        elf: ElfBinary,
        data: ByteArray,
        fileBase: Int,
        base: Long,
        size: Int,
        callVa: Long,
        callLen: Int,
    ): List<Pair<Long, Int>> {
        val result = ArrayList<Pair<Long, Int>>()
        var i = (callVa - base).toInt() + callLen
        when (elf.machine) {
            EM_ARM -> {
                while (i < size - 1) {
                    val h = u16(data, fileBase + i)
                    if ((h and 0xF000) == 0xD000 && ((h shr 8) and 0xF) < 14) {
                        var imm = h and 0xFF
                        if ((h and 0x80) != 0) imm -= 256
                        val pc = base + i
                        val dest = pc + 4 + imm * 2
                        if (dest in base until callVa) result.add(pc to 2)
                    }
                    i += 2
                }
            }
            EM_X86_64 -> {
                while (i < size - 5) {
                    val b = data[fileBase + i]
                    if (b == 0xE9.toByte()) {
                        val pc = base + i
                        val dest = pc + 5 + s32(data, fileBase + i + 1)
                        if (dest in base until callVa) result.add(pc to 5)
                    } else if (b == 0x0F.toByte()) {
                        val op2 = data[fileBase + i + 1].toInt() and 0xFF
                        if (op2 in 0x80..0x8F) {
                            val pc = base + i
                            val dest = pc + 6 + s32(data, fileBase + i + 2)
                            if (dest in base until callVa) result.add(pc to 6)
                        }
                    }
                    i++
                }
            }
            EM_AARCH64 -> {
                while (i < size) {
                    val insn = u32(data, fileBase + i)
                    if ((insn and 0xFF000010.toInt()) == 0x54000000) {
                        var imm = (insn shr 5) and 0x7FFFF
                        if ((imm and 0x40000) != 0) imm -= 0x80000
                        val pc = base + i
                        val dest = pc + imm.toLong() * 4L
                        if (dest in base until callVa) result.add(pc to 4)
                    }
                    i += 4
                }
            }
        }
        return result
    }

    private fun decodeWiperAddress(elf: ElfBinary, data: ByteArray, callVa: Long): Long {
        when (elf.machine) {
            EM_ARM -> {
                val end = callVa and -2L
                var cur = end - 32
                var pendingLit: Int? = null
                var litAddr = 0L
                while (cur < end) {
                    val h = u16(data, elf.vaToOff(cur))
                    if ((h and 0xF800) == 0x4800 && ((h shr 8) and 7) == 2) {
                        val poolAddr = ((cur + 4) and -4L) + (h and 0xFF) * 4L
                        pendingLit = s32(data, elf.vaToOff(poolAddr))
                        litAddr = cur
                    } else if (h == 0x447A && pendingLit != null) {
                        return pendingLit.toLong() + cur + 4
                    }
                    cur += 2
                    if (litAddr != 0L && cur - litAddr > 8) pendingLit = null
                }
            }
            EM_X86_64 -> {
                val endOff = elf.vaToOff(callVa)
                for (off in (endOff - 32) until endOff) {
                    if (data[off] == 0x48.toByte() && data[off + 1] == 0x8D.toByte() && data[off + 2] == 0x15.toByte()) {
                        return elf.offToVa(off.toLong()) + 7 + s32(data, off + 3)
                    }
                }
            }
            EM_AARCH64 -> {
                var cur = callVa - 4
                while (cur >= callVa - 36) {
                    val insn = u32(data, elf.vaToOff(cur))
                    if ((insn and 0x9F00001F.toInt()) == 0x10000002) {
                        var imm = ((insn shr 29) and 3) or (((insn shr 5) and 0x7FFFF) shl 2)
                        if ((imm and 0x100000) != 0) imm -= 0x200000
                        return cur + imm
                    }
                    cur -= 4
                }
            }
        }
        error("Could not decode wiper thread address in libplat.so")
    }

    private fun u16(data: ByteArray, off: Int): Int =
        (data[off].toInt() and 0xFF) or ((data[off + 1].toInt() and 0xFF) shl 8)

    private fun u32(data: ByteArray, off: Int): Int =
        ByteBuffer.wrap(data, off, 4).order(ByteOrder.LITTLE_ENDIAN).int

    private fun s32(data: ByteArray, off: Int): Int = u32(data, off)

    private fun hex(data: ByteArray, off: Int, len: Int): String {
        val sb = StringBuilder(len * 2)
        for (i in 0 until len) {
            sb.append(String.format(Locale.ROOT, "%02x", data[off + i].toInt() and 0xFF))
        }
        return sb.toString()
    }
}
