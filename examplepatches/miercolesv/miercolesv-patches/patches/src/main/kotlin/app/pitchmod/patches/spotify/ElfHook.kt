package app.pitchmod.patches.spotify

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Hooks libpmshim.so into liborbit-jni-spotify.so (arm64, ELF64 little-endian), in place,
 * nothing moves (port of patch_native.py):
 *  1. DT_NEEDED "libOpenSLES.so" -> "libpmshim.so" (libpmshim needs libOpenSLES itself).
 *  2. Import "dlsym" -> "pmsym" (same length): libpmshim's pmsym forwards to dlsym and wraps
 *     AAudioStreamBuilder_setDataCallback.
 *  3. That import's version -> 1 (global): pmsym is unversioned.
 */
internal object ElfHook {
    private const val SHT_DYNSYM = 11
    private const val SHT_GNU_VERSYM = 0x6fffffff

    private class Section(val type: Int, val offset: Int, val size: Int, val link: Int)

    fun hook(input: ByteArray): ByteArray {
        val data = input.copyOf()
        val b = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        if (b.getInt(0) != 0x464c457f || data[4].toInt() != 2 || data[5].toInt() != 1)
            throw PatchException("liborbit-jni-spotify.so is not a 64-bit little-endian ELF", null)
        val shoff = b.getLong(0x28).toInt()
        val shentsize = b.getShort(0x3A).toInt()
        val shnum = b.getShort(0x3C).toInt()
        if (shoff == 0 || shnum == 0) throw PatchException("liborbit-jni-spotify.so has no section headers", null)
        val sections = (0 until shnum).map {
            val h = shoff + it * shentsize
            Section(b.getInt(h + 4), b.getLong(h + 0x18).toInt(), b.getLong(h + 0x20).toInt(), b.getInt(h + 0x28))
        }
        val dynsym = sections.single { it.type == SHT_DYNSYM }
        val dynstr = sections[dynsym.link]
        val versym = sections.single { it.type == SHT_GNU_VERSYM }

        fun find(s: String): List<Int> {
            val needle = ("\u0000" + s + "\u0000").toByteArray()
            return (dynstr.offset until dynstr.offset + dynstr.size - needle.size + 1)
                .filter { i -> needle.indices.all { data[i + it] == needle[it] } }.map { it + 1 }
        }

        fun rename(old: String, new: String): Int {
            val hits = find(old)
            if (hits.isEmpty() && find(new).size == 1) return find(new).single()   // already hooked
            if (hits.size != 1) throw PatchException("\"$old\" not found exactly once in .dynstr", null)
            val at = hits.single()
            val bytes = new.toByteArray()
            for (k in old.indices) data[at + k] = if (k < bytes.size) bytes[k] else 0
            return at
        }

        rename("libOpenSLES.so", "libpmshim.so")
        val nameOff = rename("dlsym", "pmsym") - dynstr.offset

        val count = dynsym.size / 24
        val idx = (0 until count).firstOrNull { b.getInt(dynsym.offset + it * 24) == nameOff }
            ?: throw PatchException("pmsym import not found in .dynsym", null)
        b.putShort(versym.offset + idx * 2, 1)
        return data
    }
}
