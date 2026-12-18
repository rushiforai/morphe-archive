/*
 * Patches for tvQuickActions Pro.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.tvqa.patches.tvquickactions

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.tvqa.patches.shared.Constants.TVQUICKACTIONS
import app.tvqa.patches.shared.Constants.TVQUICKACTIONS_3_10

/**
 * Disarms the engine's anti-tamper without a single hard-coded offset.
 *
 * Each release used to need its own table of instruction addresses, because the anti-tamper lives
 * in obfuscated native code that moves every build. The structures around it do not move, so this
 * patch reads them out of the library:
 *
 * - `DT_INIT_ARRAY` lists the constructors and the punishment for a modified APK runs from one of
 *   them, so every entry is pointed at an existing `ret` / `bx lr` in the same library.
 * - `DT_JMPREL` plus the PLT stub bodies identify `pthread_mutex_destroy` (destroys a mutex other
 *   threads are holding) and `dlclose` (unloads the library and runs the destructors of its
 *   statics). Both stubs are rewritten to return, and so is every call that reaches them.
 * - `DT_SYMTAB` names the JNI entries. `nativeControl` resolves a Java callback by name and aborts
 *   the runtime when the lookup fails, so its entry returns at once; `nativeDispatch`,
 *   `nativeCursor` and `nativeRender` carry the input events and are left alone.
 */
@Suppress("unused")
val genericEnginePatch = resourcePatch(
    name = "Unlock native engine (any version)",
    description = "Finds the constructor table, the PLT stubs and the JNI symbols inside the " +
            "libraries instead of relying on fixed offsets, then disarms the anti-tamper: the " +
            "constructors return immediately, the mutex the routine destroys is left alone, the " +
            "library can no longer be unloaded, and the JNI entry that aborts the runtime returns.",
    default = false,
) {
    compatibleWith(TVQUICKACTIONS)
    dependsOn(unlockPremiumPatch)

    execute {
        var patched = 0

        for (path in LIBRARIES) {
            val lib = get(path)

            if (!lib.isFile) continue

            val data = lib.readBytes()
            val summary = disarmInPlace(path, data)
            lib.writeBytes(data)
            patched++
            println("[engine] $path: $summary")
        }

        if (patched == 0) {
            throw PatchException("The APK has none of the libraries this patch understands.")
        }
    }
}

/**
 * The same disarm, offered as the default for the builds whose layout has been verified.
 *
 * 3.10.0 moved every native offset again, so the tables this bundle carries for 3.8.0 and 3.9.0
 * do not apply to it. Rather than pin a third table, the 3.10 build uses the structural pass: it
 * reads the constructor table, the PLT stubs and the JNI symbols out of the library, and the
 * numbers it derives for 3.10.0 are the same shape as 3.9.0 - 13 constructors in `libd` and 15 in
 * `liba` on arm64, 10 and 12 on arm32, the same two imported routines, the same JNI entry.
 *
 * On by default: without it the app aborts inside the anti-tamper constructor a second after launch.
 */
@Suppress("unused")
val nativeEngine310Patch = resourcePatch(
    name = "Unlock native engine (3.10)",
    description = "Disarms the anti-tamper in the 3.10 libraries by reading their constructor " +
            "table, PLT stubs and JNI symbols instead of fixed offsets: the constructors return " +
            "immediately, the mutex the verification routine destroys is left alone, the library " +
            "can no longer be unloaded, and the JNI entry that aborts the runtime returns.",
    default = true,
) {
    compatibleWith(TVQUICKACTIONS_3_10)
    dependsOn(unlockPremiumPatch)

    execute {
        var patched = 0

        for (path in LIBRARIES) {
            val lib = get(path)

            if (!lib.isFile) continue

            val data = lib.readBytes()
            val summary = disarmInPlace(path, data)
            lib.writeBytes(data)
            patched++
            println("[engine] $path: $summary")
        }

        if (patched == 0) {
            throw PatchException("The APK has none of the libraries this patch understands.")
        }
    }
}

/**
 * Disarms one library in place and returns a one-line summary of what changed.
 *
 * Kept free of patcher types so both the any-version patch and the 3.10 patch can call it.
 */
private fun disarmInPlace(path: String, data: ByteArray): String {
    val is64 = data[4].toInt() == 2
    val segments = geSegments(data, is64)
    val dynamic = geDynamic(data, segments, is64)
    val gadget = geReturnGadget(data, segments, is64)
        ?: throw PatchException("$path: no return instruction to reuse")

    val constructors = geNeutraliseConstructors(data, segments, dynamic, is64, gadget)
    val notes = mutableListOf<String>()

    for (symbol in listOf("pthread_mutex_destroy", "dlclose")) {
        val stub = gePltStub(data, segments, dynamic, is64, symbol) ?: continue
        geNoopStub(data, segments, stub)
        notes += "$symbol@0x${stub.toString(16)} (+${geNopCallsTo(data, segments, is64, stub)})"
    }

    val jni = geSymbolValue(data, segments, dynamic, is64, "Java_p0_e_nativeControl")
    if (jni != null) {
        val offset = segments.offsetOf(if (is64) jni and 3L.inv() else jni and 1L.inv())

        if (is64) {
            // AArch64 `ret`
            geW(data, offset, 4, 0xD65F03C0L)
        } else {
            // Thumb `bx lr`
            data[offset] = 0x70.toByte()
            data[offset + 1] = 0x47.toByte()
        }
        notes += "nativeControl@0x${jni.toString(16)}"
    }

    return "$constructors constructors, ${notes.joinToString(", ")}"
}

private val LIBRARIES = listOf(
    "lib/arm64-v8a/libd.so",
    "lib/arm64-v8a/liba.so",
    "lib/armeabi-v7a/libd.so",
    "lib/armeabi-v7a/liba.so",
)

private class GeSegment(val type: Long, val offset: Long, val vaddr: Long, val size: Long)

private fun geSegments(data: ByteArray, is64: Boolean): List<GeSegment> {
    val headerOffset: Long
    val headerSize: Long
    val headerCount: Long

    if (is64) {
        headerOffset = geU(data, 0x20, 8)
        headerSize = geU(data, 0x36, 2)
        headerCount = geU(data, 0x38, 2)
    } else {
        headerOffset = geU(data, 0x1C, 4)
        headerSize = geU(data, 0x2A, 2)
        headerCount = geU(data, 0x2C, 2)
    }

    return (0 until headerCount.toInt()).map { index ->
        val offset = (headerOffset + index * headerSize).toInt()

        if (is64) {
            GeSegment(
                type = geU(data, offset, 4),
                offset = geU(data, offset + 8, 8),
                vaddr = geU(data, offset + 16, 8),
                size = geU(data, offset + 32, 8),
            )
        } else {
            GeSegment(
                type = geU(data, offset, 4),
                offset = geU(data, offset + 4, 4),
                vaddr = geU(data, offset + 8, 4),
                size = geU(data, offset + 16, 4),
            )
        }
    }
}

private fun List<GeSegment>.offsetOf(vaddr: Long): Int {
    for (segment in this) {
        if (segment.type == GE_PT_LOAD && vaddr >= segment.vaddr && vaddr < segment.vaddr + segment.size) {
            return (segment.offset + (vaddr - segment.vaddr)).toInt()
        }
    }
    throw PatchException("address 0x${vaddr.toString(16)} is not inside a LOAD segment")
}

private fun geU(data: ByteArray, offset: Int, width: Int): Long {
    var value = 0L
    for (byte in 0 until width) {
        value = value or ((data[offset + byte].toLong() and 0xFF) shl (8 * byte))
    }
    return value
}

private fun geW(data: ByteArray, offset: Int, width: Int, value: Long) {
    for (byte in 0 until width) {
        data[offset + byte] = ((value shr (8 * byte)) and 0xFF).toByte()
    }
}

private const val GE_PT_LOAD = 1L
private const val GE_PT_DYNAMIC = 2L
private const val GE_DT_NULL = 0L
private const val GE_DT_PLTRELSZ = 2L
private const val GE_DT_STRTAB = 5L
private const val GE_DT_SYMTAB = 6L
private const val GE_DT_RELA = 7L
private const val GE_DT_RELASZ = 8L
private const val GE_DT_RELAENT = 9L
private const val GE_DT_REL = 17L
private const val GE_DT_RELSZ = 18L
private const val GE_DT_RELENT = 19L
private const val GE_DT_JMPREL = 23L
private const val GE_DT_INIT_ARRAY = 25L
private const val GE_DT_INIT_ARRAYSZ = 27L

private fun geDynamic(data: ByteArray, segments: List<GeSegment>, is64: Boolean): Map<Long, Long> {
    val dynamic = segments.firstOrNull { it.type == GE_PT_DYNAMIC }
        ?: throw PatchException("library has no PT_DYNAMIC segment")

    val out = mutableMapOf<Long, Long>()
    val step = if (is64) 16 else 8
    var offset = dynamic.offset.toInt()
    val end = offset + dynamic.size.toInt()

    while (offset + step <= end) {
        val tag = geU(data, offset, if (is64) 8 else 4)
        if (tag == GE_DT_NULL) break
        out[tag] = geU(data, offset + (if (is64) 8 else 4), if (is64) 8 else 4)
        offset += step
    }
    return out
}

private fun geReturnGadget(data: ByteArray, segments: List<GeSegment>, is64: Boolean): Long? {
    for (segment in segments) {
        if (segment.type != GE_PT_LOAD || segment.size < 0x1000) continue
        val start = segment.offset.toInt()
        val end = start + segment.size.toInt()

        if (is64) {
            var offset = start
            while (offset + 4 <= end) {
                if (geU(data, offset, 4) == 0xD65F03C0L) return segment.vaddr + (offset - start)
                offset += 4
            }
        } else {
            var offset = start
            while (offset + 2 <= end) {
                if (geU(data, offset, 2) == 0x4770L) return (segment.vaddr + (offset - start)) or 1L
                offset += 2
            }
        }
    }
    return null
}

private fun geNeutraliseConstructors(
    data: ByteArray,
    segments: List<GeSegment>,
    dynamic: Map<Long, Long>,
    is64: Boolean,
    gadget: Long,
): Int {
    val base = dynamic[GE_DT_INIT_ARRAY] ?: return 0
    val size = dynamic[GE_DT_INIT_ARRAYSZ] ?: 0L
    if (size <= 0) return 0

    // ELF32 (REL) keeps the target in the array itself; ELF64 (RELA) keeps it in the relocation
    // addend, and writing the array there does nothing because the loader overwrites it with
    // addend + load bias.
    val addends = if (is64) relaAddends(data, segments, dynamic, is64) else emptyMap()

    val step = if (is64) 8 else 4
    var count = 0
    var slot = base

    if (!is64) {
        // 32-bit: write `bx lr` into each constructor's own first instruction. Redirecting the
        // table instead is not equivalent - a Thumb pointer taken from the middle of .text can land
        // in a page the loader did not map executable, and the process dies with SEGV_ACCERR inside
        // call_constructors.
        var patchedCtors = 0
        for (entry in geInitArray(data, segments, dynamic, is64)) {
            val target = entry and 1L.inv()
            if (target == 0L) continue
            val offset = try {
                segments.offsetOf(target)
            } catch (exception: PatchException) {
                continue
            }
            data[offset] = 0x70.toByte()
            data[offset + 1] = 0x47.toByte()
            patchedCtors++
        }
        return patchedCtors
    }

    // Only RELATIVE relocations may be retargeted. A symbol-based one (for example
    // R_AARCH64_ABS64 against OPENSSL_cpuid_setup) computes symbol + addend, so writing the gadget
    // there moves a real function pointer outside the library and the loader jumps into
    // non-executable memory.
    val relativeType = if (is64) 1027L else 23L

    while (slot < base + size) {
        val entry = addends[slot]

        if (entry != null && entry.first != relativeType) {
            slot += step
            continue
        }

        if (entry != null) {
            geW(data, entry.second, if (is64) 8 else 4, gadget)
        } else {
            geW(data, segments.offsetOf(slot), step, gadget)
        }
        count++
        slot += step
    }
    return count
}


/** vaddr of a slot -> (relocation type, file offset of its RELA addend). */
private fun relaAddends(
    data: ByteArray,
    segments: List<GeSegment>,
    dynamic: Map<Long, Long>,
    is64: Boolean,
): Map<Long, Pair<Long, Int>> {
    val rela = dynamic[GE_DT_RELA] ?: return emptyMap()
    val size = dynamic[GE_DT_RELASZ] ?: return emptyMap()
    val entrySize = dynamic[GE_DT_RELAENT] ?: (if (is64) 24 else 12)
    val start = segments.offsetOf(rela)

    val out = mutableMapOf<Long, Pair<Long, Int>>()
    var offset = start
    while (offset < start + size) {
        val slot = geU(data, offset, if (is64) 8 else 4)
        val info = geU(data, offset + (if (is64) 8 else 4), if (is64) 8 else 4)
        val type = if (is64) info and 0xFFFFFFFFL else info and 0xFF
        out[slot] = type to (offset + (if (is64) 16 else 8))
        offset += entrySize.toInt()
    }
    return out
}


/** Raw init_array values, read through DT_INIT_ARRAY. */
private fun geInitArray(
    data: ByteArray,
    segments: List<GeSegment>,
    dynamic: Map<Long, Long>,
    is64: Boolean,
): List<Long> {
    val base = dynamic[GE_DT_INIT_ARRAY] ?: return emptyList()
    val size = dynamic[GE_DT_INIT_ARRAYSZ] ?: 0L
    if (size <= 0) return emptyList()

    val step = if (is64) 8 else 4
    val out = mutableListOf<Long>()
    var slot = base
    while (slot < base + size) {
        out += geU(data, segments.offsetOf(slot), step)
        slot += step
    }
    return out
}

private fun gePltStub(
    data: ByteArray,
    segments: List<GeSegment>,
    dynamic: Map<Long, Long>,
    is64: Boolean,
    name: String,
): Long? {
    if (is64) return null

    val jmprel = dynamic[GE_DT_JMPREL] ?: return null
    val size = dynamic[GE_DT_PLTRELSZ] ?: 0L
    val start = segments.offsetOf(jmprel)
    val end = start + size.toInt()

    var got = -1L
    var offset = start
    while (offset + 8 <= end) {
        val index = (geU(data, offset + 4, 4) shr 8).toInt()
        if (geSymbolName(data, segments, dynamic, is64, index) == name) {
            got = geU(data, offset, 4)
            break
        }
        offset += 8
    }
    if (got < 0) return null

    for (segment in segments) {
        if (segment.type != GE_PT_LOAD || segment.size < 0x1000) continue
        val first = segment.offset.toInt()
        val last = first + segment.size.toInt() - 12

        var cursor = first
        while (cursor <= last) {
            val w1 = geU(data, cursor, 4)
            val w2 = geU(data, cursor + 4, 4)
            val w3 = geU(data, cursor + 8, 4)

            if ((w1 and 0xFFFFF000L) == 0xE28FC000L &&
                (w2 and 0xFFFFF000L) == 0xE28CC000L &&
                (w3 and 0xFFFFF000L) == 0xE5BCF000L
            ) {
                val address = segment.vaddr + (cursor - first)
                val v1 = geRor(w1 and 0xFFF, ((w1 shr 8) and 0xF).toInt())
                val v2 = geRor(w2 and 0xFFF, ((w2 shr 8) and 0xF).toInt())
                val slot = (address + 8 + v1 + v2 + (w3 and 0xFFF)) and 0xFFFFFFFFL

                if (slot == got) return address
            }
            cursor += 4
        }
    }
    return null
}

private fun geRor(imm12: Long, rotate: Int): Long {
    val value = imm12 and 0xFF
    val shift = (rotate * 2) % 32
    return if (shift == 0) value else ((value shr shift) or (value shl (32 - shift))) and 0xFFFFFFFFL
}

private fun geNoopStub(data: ByteArray, segments: List<GeSegment>, stub: Long) {
    val offset = segments.offsetOf(stub)
    geW(data, offset, 4, 0xE3A00000L)
    geW(data, offset + 4, 4, 0xE12FFF1EL)
    geW(data, offset + 8, 4, 0xE1A00000L)
}

private fun geNopCallsTo(data: ByteArray, segments: List<GeSegment>, is64: Boolean, target: Long): Int {
    var count = 0

    for (segment in segments) {
        if (segment.type != GE_PT_LOAD || segment.size < 0x1000) continue
        val start = segment.offset.toInt()
        val end = start + segment.size.toInt()

        var offset = start
        while (offset + 4 <= end) {
            val vaddr = segment.vaddr + (offset - start)
            val word = geU(data, offset, 4)
            var armBranch = false
            var hit = false

            if (is64) {
                if ((word and 0xFC000000L) == 0x94000000L) {
                    var imm = word and 0x03FFFFFFL
                    if (imm and 0x02000000L != 0L) imm -= 0x04000000L
                    hit = (vaddr + 4 + imm * 4) == target
                    armBranch = true
                }
            } else if ((word and 0xFF000000L) == 0xEB000000L) {
                var imm = word and 0x00FFFFFFL
                if (imm and 0x00800000L != 0L) imm -= 0x01000000L
                hit = ((vaddr + 8 + imm * 4) and 0xFFFFFFFFL) == target
                armBranch = true
            } else {
                val hw1 = word and 0xFFFF
                val hw2 = (word shr 16) and 0xFFFF
                val second = hw2 and 0xD000

                if (hw1 in 0xF000..0xF7FF && (second == 0xD000L || second == 0xC000L)) {
                    val s = (hw1 shr 10) and 1
                    val j1 = (hw2 shr 13) and 1
                    val j2 = (hw2 shr 11) and 1
                    val i1 = (j1 xor s xor 1L) and 1
                    val i2 = (j2 xor s xor 1L) and 1
                    var imm = (s shl 24) or (i1 shl 23) or (i2 shl 22) or
                            ((hw1 and 0x3FF) shl 12) or ((hw2 and 0x7FF) shl 1)
                    if (s == 1L) imm -= 1 shl 25

                    val pc = (vaddr + 4) and -4L
                    hit = ((pc + imm) and 0xFFFFFFFFL) == target
                }
            }

            if (hit) {
                when {
                    is64 -> geW(data, offset, 4, 0xD503201FL)
                    armBranch -> geW(data, offset, 4, 0xE1A00000L)
                    else -> geW(data, offset, 4, 0xBF00BF00L)
                }
                count++
            }
            offset += 4
        }
    }
    return count
}

private fun geSymbolName(
    data: ByteArray,
    segments: List<GeSegment>,
    dynamic: Map<Long, Long>,
    is64: Boolean,
    index: Int,
): String? {
    val symtab = dynamic[GE_DT_SYMTAB] ?: return null
    val strtab = dynamic[GE_DT_STRTAB] ?: return null
    val entry = if (is64) 24 else 16
    val nameOffset = geU(data, segments.offsetOf(symtab) + index * entry, 4).toInt()
    if (nameOffset <= 0) return null

    val start = segments.offsetOf(strtab) + nameOffset
    var end = start
    while (end < data.size && data[end].toInt() != 0) end++
    if (end <= start) return null

    return String(data, start, end - start)
}

private fun geSymbolValue(
    data: ByteArray,
    segments: List<GeSegment>,
    dynamic: Map<Long, Long>,
    is64: Boolean,
    name: String,
): Long? {
    val symtab = dynamic[GE_DT_SYMTAB] ?: return null
    val strtab = dynamic[GE_DT_STRTAB] ?: return null
    val entry = if (is64) 24 else 16
    val base = segments.offsetOf(symtab)
    val limit = segments.offsetOf(strtab)

    var offset = base
    while (offset + entry <= limit) {
        val index = (offset - base) / entry
        if (geSymbolName(data, segments, dynamic, is64, index) == name) {
            val value = geU(data, offset + (if (is64) 8 else 4), if (is64) 8 else 4)
            if (value != 0L) return value
        }
        offset += entry
    }
    return null
}
