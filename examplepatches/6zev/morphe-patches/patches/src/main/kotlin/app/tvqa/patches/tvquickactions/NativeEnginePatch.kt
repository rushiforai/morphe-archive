/*
 * Patches for tvQuickActions Pro.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.tvqa.patches.tvquickactions

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.tvqa.patches.shared.Constants.TVQUICKACTIONS_3_8
import app.tvqa.patches.shared.Constants.TVQUICKACTIONS_3_9
import java.io.File

/**
 * One architecture's copy of the engine library, and what has to be changed in it.
 *
 * The library kills the process on an APK that is not signed with the developer's certificate, in
 * two ways, and the device log shows both of them:
 *
 * - A constructor declared in `INIT_ARRAY` destroys a global mutex. Every thread that locks that
 *   mutex afterwards dies with `FORTIFY: pthread_mutex_lock called on a destroyed mutex`, which is
 *   exactly what happens on a re-signed APK: several worker threads abort within 200ms of start,
 *   before the first frame. `INIT_ARRAY` runs in order, and the constructor that follows it is the
 *   one calling the verification routine, so the two can be told apart by that neighbour.
 * - The verification routine, which the library runs at load time and again periodically on a
 *   worker thread, is salted with traps meant to fire on such an APK: `udf #0` (SIGILL) and stores
 *   of the markers `0xdead` and `0xdeadbeef` to a null pointer. A trap sits inside the routine's
 *   own arithmetic, which carries on both sides of it, so replacing the instruction with a no-op
 *   leaves the routine working.
 *
 * Neither dropping `System.loadLibrary("d")` nor answering the licence from Java keeps the engine:
 * the abort comes from the library's own code, as the log proves - an APK that was only re-signed
 * (no bytecode changed at all) crashes the same way.
 */
private class LibraryPatch(
    val path: String,
    /** `e_machine` of the ELF file, which also tells the two formats apart. */
    val machine: Long,
    /** An instruction that identifies the build, checked but never changed. */
    val guardAddress: Long,
    val guardWidth: Int,
    val guardExpected: Long,
    /** Instruction rewrites: where, how wide, what is there now, what it becomes. */
    val rewrites: List<Rewrite>,
    /**
     * The anti-tamper constructor, redirected by its `INIT_ARRAY` slot: the slot's address, the
     * constructor it holds now, and the harmless one to point it at instead.
     */
    val constructorSlot: Long? = null,
    val constructorExpected: Long? = null,
    val constructorReplacement: Long? = null,
    /**
     * Disables every constructor the library declares in `DT_INIT_ARRAY` instead of listing them
     * one by one. Their prologues differ (most start with `push {r4-r7, lr}`, but at least one
     * starts with a literal load), so a list that also pins the first instruction refuses a
     * library that is in fact correct.
     */
    val disableAllConstructors: Boolean = false,
)

private class Rewrite(val address: Long, val width: Int, val expected: Long, val replacement: Long)

private const val NOP_64 = 0xD503201FL
private const val NOP_16 = 0x0000BF00L
private const val BX_LR_16 = 0x00004770L

/**
 * 64-bit ARM.
 *
 * The anti-tamper constructor is `INIT_ARRAY[2]`; index 1 guards itself with a variable it sets on
 * its first run, so pointing index 2 at it turns that constructor into a no-op while the other
 * eleven keep initialising the engine.
 */
private val ARM64 = LibraryPatch(
    path = "lib/arm64-v8a/libd.so",
    machine = 0xB7,
    guardAddress = 0x6E2B80,
    guardWidth = 4,
    guardExpected = 0xA9BA7BFDL, // stp x29, x30, [sp, #-96]!
    rewrites = listOf(
        // The traps, in case anything else ever reaches the routine.
        Rewrite(0x6E2E1C, 4, 0x00000000L, NOP_64), // udf #0
        Rewrite(0x6E2E30, 4, 0x00000000L, NOP_64), // udf #0
        Rewrite(0x6E30D0, 4, 0x39000109L, NOP_64), // strb w9, [x8], x8 = 0xdeadbeef
        Rewrite(0x6E33F8, 4, 0xB900014BL, NOP_64), // str w11, [x10], x10 = 0
        Rewrite(0x6E3414, 4, 0xB900014DL, NOP_64), // str w13, [x10], x10 = 0

        // And every call into the routine, which is how it is actually kept out of the way: run in
        // full it never finishes on a re-signed APK and the app ANRs during startup.
        Rewrite(0x6D4DB4, 4, 0x94003773L, NOP_64), // bl -> 0x6e2b80
        Rewrite(0x8492F0, 4, 0x97FA6624L, NOP_64), // bl -> 0x6e2b80
        Rewrite(0x849700, 4, 0x97FA6520L, NOP_64), // bl -> 0x6e2b80
        Rewrite(0x85ED34, 4, 0x97FA0F93L, NOP_64), // bl -> 0x6e2b80
    ),
    constructorSlot = 0xBF96E8L + 8 * 2,
    constructorExpected = 0x68FB4CL,
    constructorReplacement = 0xB60CD8L,
)

/**
 * 32-bit ARM, which is what Android TV 10 boxes commonly run.
 *
 * The same two functions have the same neighbours as on 64-bit ARM: `INIT_ARRAY[1]` is the
 * constructor that calls the verification routine, and `INIT_ARRAY[0]` is the anti-tamper one -
 * both times the two largest functions of the array. This one is not redirected at a replacement
 * constructor but turned into `bx lr`, there being no guarded constructor to borrow here.
 */
private val ARM32 = LibraryPatch(
    path = "lib/armeabi-v7a/libd.so",
    machine = 0x28,
    guardAddress = 0x356AD8,
    guardWidth = 2,
    guardExpected = 0xB5F0L, // push {r4, r5, r6, r7, lr}
    rewrites = listOf(
        Rewrite(0x304304, 2, 0xB5F0L, BX_LR_16), // the anti-tamper constructor -> return
        Rewrite(0x356E14, 2, 0x7001L, NOP_16), // strb r1, [r0], r0 = 0xdeadbeef
        Rewrite(0x356FE8, 2, 0x6001L, NOP_16), // str r1, [r0], r0 = 0

        // The verification routine keeps its prologue, exactly as on 64-bit ARM: its four
        // callers are turned into no-ops instead. Each call is a Thumb `BL` pair, so the whole
        // 32-bit word becomes `nop.n; nop.n`.
        Rewrite(0x3497C4, 4, 0xF988F00DL, NOP_16 or (NOP_16 shl 16)),
        Rewrite(0x49C5D2, 4, 0xFA81F6BAL, NOP_16 or (NOP_16 shl 16)),
        Rewrite(0x49D2D0, 4, 0xFC02F6B9L, NOP_16 or (NOP_16 shl 16)),
        Rewrite(0x4AEE8A, 4, 0xFE25F6A7L, NOP_16 or (NOP_16 shl 16)),
    ),
)


/**
 * The server-side engine, `liba.so`, carries a shell path that stops the app when the ADB
 * speed-up server comes up: the command is assembled at runtime, so the calls into `system()`
 * are neutralised instead of a string. Setting `x0` to NULL before each call turns it into the
 * shell-availability probe (`system(NULL)`), which is non-zero when a shell exists, so callers
 * keep their flow; the wrapper at the end returns 0 without running anything.
 */
private val ARM64_SUPPORT = LibraryPatch(
    path = "lib/arm64-v8a/liba.so",
    machine = 0xB7,
    guardAddress = 0x7AC368,
    guardWidth = 4,
    guardExpected = 0x940D1F8AL, // the system@plt call that identifies this build
    rewrites = listOf(
        Rewrite(0x7AC364, 4, 0x9A9B1500L, 0xAA1F03E0L), // x0 = NULL before system()
        Rewrite(0x7AC3BC, 4, 0x9A9B1680L, 0xAA1F03E0L),
        Rewrite(0x7B04CC, 4, 0x9A961680L, 0xAA1F03E0L),
        Rewrite(0x7B5328, 4, 0x9A971520L, 0xAA1F03E0L),
        Rewrite(0x7B5340, 4, 0x9A971680L, 0xAA1F03E0L),
        Rewrite(0x7BD594, 4, 0x9A981500L, 0xAA1F03E0L),
        Rewrite(0x7BD5D4, 4, 0x9A981680L, 0xAA1F03E0L),
        Rewrite(0x84D620, 4, 0x940A9ADCL, 0x2A1F03E0L), // wrapper: return 0, run nothing
    ),
)

private val ARM32_SUPPORT = LibraryPatch(
    path = "lib/armeabi-v7a/liba.so",
    machine = 0x28,
    guardAddress = 0x430178,
    guardWidth = 2,
    guardExpected = 0xF2E5L, // first halfword of the `blx system` at 0x430178
    rewrites = listOf(
        Rewrite(0x430178, 2, 0xF2E5L, NOP_16),
        Rewrite(0x43017A, 2, 0xE8F2L, NOP_16),
    ),
)

/**
 * Disarms the engine's anti-tamper so it runs on a re-signed APK.
 *
 * On an untouched APK this patch is not needed; on a patched one it is what keeps the process
 * alive, because the crash happens with a re-signed APK alone, before any Java bytecode of this
 * bundle is involved.
 */
@Suppress("unused")
val nativeEnginePatch = resourcePatch(
    name = "Unlock native engine",
    description = "Patches libd.so so the engine runs on a re-signed APK: the anti-tamper " +
            "constructor that destroys a global mutex is disabled, and the traps the " +
            "verification routine plants inside its own code - udf #0 (SIGILL) and stores of the " +
            "markers 0xdead and 0xdeadbeef (SIGSEGV) - become no-ops, leaving the routine's work " +
            "intact. Without this the app aborts within a fraction of a second of launch.",
    default = true,
) {
    compatibleWith(TVQUICKACTIONS_3_8)
    dependsOn(unlockPremiumPatch)

    execute {
        val patched = listOf(ARM64, ARM32, ARM64_SUPPORT, ARM32_SUPPORT).filter { target ->
            val lib = get(target.path)

            if (lib.isFile) {
                patchLibrary(lib, target)
                true
            } else {
                false
            }
        }

        if (patched.isEmpty()) {
            throw PatchException(
                "The APK has neither lib/arm64-v8a/libd.so nor lib/armeabi-v7a/libd.so. " +
                        "This patch supports the ARM builds only."
            )
        }
    }
}

private fun patchLibrary(lib: File, target: LibraryPatch) {
    val data = lib.readBytes()
    val is64Bit = elfIs64Bit(data, lib.name)
    val segments = segments(data, is64Bit)

    if (target.machine != u16(data, 0x12)) {
        throw PatchException(
            "${target.path}: expected a 0x${target.machine.toString(16)} ELF, found " +
                    "0x${u16(data, 0x12).toString(16)}. Use an unmodified APK matching the selected patch's declared compatibility."
        )
    }

    // The build is identified by one instruction of the verification routine, which is never
    // changed. A library that does not match is refused rather than corrupted.
    if (u(data, segments.offsetOf(target.guardAddress), target.guardWidth) != target.guardExpected) {
        throw PatchException(
            "${target.path} is not the library this patch was written for. " +
                    "Use an unmodified APK matching the selected patch's declared compatibility."
        )
    }

    if (target.constructorSlot != null) {
        redirectConstructor(data, segments, target)
    }

    if (target.disableAllConstructors) {
        disableConstructors(data, segments, is64Bit, target)
    }

    for (rewrite in target.rewrites) {
        val offset = segments.offsetOf(rewrite.address)
        val found = u(data, offset, rewrite.width)

        if (found != rewrite.expected) {
            throw PatchException(
                "${target.path}: expected 0x${rewrite.expected.toString(16)} at " +
                        "0x${rewrite.address.toString(16)}, found 0x${found.toString(16)}. " +
                        "Use an unmodified APK matching the selected patch's declared compatibility."
            )
        }

        w(data, offset, rewrite.width, rewrite.replacement)
    }

    lib.writeBytes(data)

    println("[native] patched ${target.path}")
}

/**
 * A 64-bit `INIT_ARRAY` is filled at load time from R_AARCH64_RELATIVE relocations, so the
 * constructor is replaced through the addend of the relocation that fills its slot.
 */
private fun redirectConstructor(data: ByteArray, segments: List<Segment>, target: LibraryPatch) {
    val slot = target.constructorSlot!!
    val expected = target.constructorExpected!!
    val replacement = target.constructorReplacement!!

    val dynamic = segments.firstOrNull { it.type == PT_DYNAMIC }
        ?: throw PatchException("${target.path} has no PT_DYNAMIC segment")

    var rela = -1L
    var relaSize = 0L
    var relaEntrySize = 24L

    var offset = dynamic.offset.toInt()
    val end = offset + dynamic.fileSize.toInt()
    while (offset < end) {
        val tag = u(data, offset, 8)
        if (tag == DT_NULL) break

        val value = u(data, offset + 8, 8)
        when (tag) {
            DT_RELA -> rela = value
            DT_RELASZ -> relaSize = value
            DT_RELAENT -> relaEntrySize = value
        }
        offset += 16
    }

    if (rela < 0 || relaSize <= 0) {
        throw PatchException("${target.path} has no relocation table")
    }

    var found = false
    var entry = rela
    while (entry < rela + relaSize) {
        if (u(data, entry.toInt(), 8) == slot) {
            val addendOffset = (entry + 16).toInt()

            if (u(data, addendOffset, 8) != expected) {
                throw PatchException("${target.path}: INIT_ARRAY slot is not the expected constructor")
            }

            w(data, addendOffset, 8, replacement)
            found = true
        }
        entry += relaEntrySize
    }

    if (!found) throw PatchException("${target.path}: could not find the constructor slot")
}

private class Segment(val type: Long, val offset: Long, val vaddr: Long, val fileSize: Long)

/**
 * Turns every constructor of the library into `bx lr`.
 *
 * The list comes from the library itself: `DT_INIT_ARRAY` holds the addresses the loader calls,
 * so no offset has to be guessed and no prologue has to be assumed. The library is still
 * identified by [LibraryPatch.guardAddress], which is checked before this runs.
 */
private fun disableConstructors(
    data: ByteArray,
    segments: List<Segment>,
    is64Bit: Boolean,
    target: LibraryPatch,
) {
    val dynamic = segments.firstOrNull { it.type == PT_DYNAMIC }
        ?: throw PatchException("${target.path} has no PT_DYNAMIC segment")

    // The dynamic table is an array of (tag, value) pairs; both halves are pointer-sized.
    val fieldWidth = if (is64Bit) 8 else 4
    val entryWidth = fieldWidth * 2

    var initArray = -1L
    var initArraySize = -1L

    var offset = dynamic.offset.toInt()
    val end = offset + dynamic.fileSize.toInt()
    while (offset < end) {
        val tag = u(data, offset, fieldWidth)
        if (tag == DT_NULL) break

        val value = u(data, offset + fieldWidth, fieldWidth)
        when (tag) {
            DT_INIT_ARRAY -> initArray = value
            DT_INIT_ARRAYSZ -> initArraySize = value
        }
        offset += entryWidth
    }

    if (initArray < 0 || initArraySize <= 0) {
        throw PatchException("${target.path} declares no INIT_ARRAY")
    }

    val array = segments.offsetOf(initArray)
    val count = (initArraySize / 4).toInt()

    for (index in 0 until count) {
        // The slot holds a Thumb address: the low bit selects the instruction set, not the byte.
        val entry = u(data, array + index * 4, 4) and 0xFFFFFFFEL
        w(data, segments.offsetOf(entry), 2, BX_LR_16)
    }

    println("[native] disabled $count constructors in ${target.path}")
}

private fun elfIs64Bit(data: ByteArray, name: String): Boolean {
    if (data.size < 64 ||
        data[0] != 0x7F.toByte() || data[1] != 'E'.code.toByte() ||
        data[2] != 'L'.code.toByte() || data[3] != 'F'.code.toByte()
    ) {
        throw PatchException("$name is not an ELF file")
    }
    if (data[5].toInt() != 1) throw PatchException("$name is not little-endian")

    return when (data[4].toInt()) {
        1 -> false
        2 -> true
        else -> throw PatchException("$name is neither a 32-bit nor a 64-bit ELF file")
    }
}

private fun segments(data: ByteArray, is64Bit: Boolean): List<Segment> {
    val headerOffset: Long
    val headerSize: Long
    val headerCount: Long

    if (is64Bit) {
        headerOffset = u(data, 0x20, 8)
        headerSize = u(data, 0x36, 2)
        headerCount = u(data, 0x38, 2)
    } else {
        headerOffset = u(data, 0x1C, 4)
        headerSize = u(data, 0x2A, 2)
        headerCount = u(data, 0x2C, 2)
    }

    return (0 until headerCount).map { index ->
        val offset = (headerOffset + index * headerSize).toInt()

        if (is64Bit) {
            Segment(
                type = u(data, offset, 4),
                offset = u(data, offset + 8, 8),
                vaddr = u(data, offset + 16, 8),
                fileSize = u(data, offset + 32, 8),
            )
        } else {
            Segment(
                type = u(data, offset, 4),
                offset = u(data, offset + 4, 4),
                vaddr = u(data, offset + 8, 4),
                fileSize = u(data, offset + 16, 4),
            )
        }
    }
}

private fun List<Segment>.offsetOf(vaddr: Long): Int {
    val segment = firstOrNull { it.type == PT_LOAD && vaddr >= it.vaddr && vaddr < it.vaddr + it.fileSize }
        ?: throw PatchException("0x${vaddr.toString(16)} is not inside a loadable segment")

    return (segment.offset + (vaddr - segment.vaddr)).toInt()
}

private fun u(data: ByteArray, offset: Int, width: Int): Long {
    var value = 0L

    for (byte in 0 until width) {
        value = value or ((data[offset + byte].toLong() and 0xFF) shl (8 * byte))
    }

    return value
}

private fun w(data: ByteArray, offset: Int, width: Int, value: Long) {
    for (byte in 0 until width) {
        data[offset + byte] = ((value shr (8 * byte)) and 0xFF).toByte()
    }
}

private fun u16(data: ByteArray, offset: Int) = u(data, offset, 2)

// ELF constants.
private const val PT_LOAD = 1L
private const val PT_DYNAMIC = 2L
private const val DT_NULL = 0L
private const val DT_RELA = 7L
private const val DT_RELASZ = 8L
private const val DT_RELAENT = 9L
private const val DT_INIT_ARRAY = 25L
private const val DT_INIT_ARRAYSZ = 27L

/**
 * The 3.9.0 build (versionCode 435).
 *
 * Its anti-tamper changed in two ways, and both are handled here. The verification routine is
 * still planted with traps, but the trap payload now lives at the *target* of the branch it takes
 * when it decides the APK was modified: patching the trap itself makes the branch fall through into
 * its own jump table and the process dies with `SIGSEGV` at `0x0`, so the *calls* into the routine
 * are replaced instead and the traps are left alone. The punishment - destroying a mutex other
 * threads are already holding - also runs from the library constructors, and on the 32-bit build
 * every constructor has to be disabled before the app is able to start.
 */
@Suppress("unused")
val nativeEngine39Patch = resourcePatch(
    name = "Unlock native engine (3.9)",
    description = "Patches the 3.9 libraries so the engine runs on a re-signed APK: the " +
            "constructors that carry the anti-tamper are turned into no-ops, the calls into its " +
            "verification routine are removed, and the mutex the routine destroys is left alone so " +
            "the threads that share it keep running.",
    default = true,
) {
    compatibleWith(TVQUICKACTIONS_3_9)
    dependsOn(unlockPremiumPatch)

    execute {
        val patched = listOf(ARM64_39, ARM32_39, ARM32_39_SUPPORT).filter { target ->
            val lib = get(target.path)
            if (lib.isFile) {
                patchLibrary(lib, target)
                true
            } else {
                false
            }
        }

        if (patched.isEmpty()) {
            throw PatchException("The APK has no libd.so or no liba.so for the ARM ABIs.")
        }
    }
}

/** 64-bit: both anti-tamper constructors return at once, and the four verify calls become nops. */
private val ARM64_39 = LibraryPatch(
    path = "lib/arm64-v8a/libd.so",
    machine = 0xB7,
    guardAddress = 0x68F434,
    guardWidth = 4,
    guardExpected = 0xA9BA7BFDL,
    rewrites = listOf(
        Rewrite(0x68F434, 4, 0xA9BA7BFDL, 0xD65F03C0L),
        Rewrite(0x6D7FD0, 4, 0xA9BA7BFDL, 0xD65F03C0L),
        Rewrite(0x6D9118, 4, 0x940038D9L, NOP_64),
        Rewrite(0x8493EC, 4, 0x97FA7824L, NOP_64),
        Rewrite(0x871514, 4, 0x97F9D7DAL, NOP_64),
        Rewrite(0x871654, 4, 0x97F9D78AL, NOP_64),
    ),
)

/**
 * 32-bit `libd`. All ten constructors are disabled: on this build the punishment is carried out by
 * a constructor, and a single one left enabled is enough to abort the app.
 */
private val ARM32_39 = LibraryPatch(
    path = "lib/armeabi-v7a/libd.so",
    machine = 0x28,
    guardAddress = 0x359BC0,
    guardWidth = 2,
    guardExpected = 0xB5F0L,
    disableAllConstructors = true,
    rewrites = listOf(
        // pthread_mutex_destroy: the stub returns instead of destroying.
        Rewrite(0x7C78A0, 4, 0xE28FC600L, 0xE3A00000L),
        Rewrite(0x7C78A4, 4, 0xE28CCA4AL, 0xE12FFF1EL),
        Rewrite(0x7C78A8, 4, 0xE5BCFDC8L, 0xE1A00000L),
        // every call into it, including the ones inside std::mutex::~mutex
        Rewrite(0x6470F0, 4, 0xEB0601EAL, 0xE1A00000L),
        Rewrite(0x712EC8, 4, 0xEB02D274L, 0xE1A00000L),
        Rewrite(0x771A22, 4, 0xEF3EF055L, 0xBF00BF00L),
        Rewrite(0x771AB4, 4, 0xEEF4F055L, 0xBF00BF00L),
        Rewrite(0x771ADA, 4, 0xEEE2F055L, 0xBF00BF00L),
        // dlclose: an unloaded library runs the destructors of its statics, which destroys mutexes
        Rewrite(0x7B5D40, 4, 0xE28FC600L, 0xE3A00000L),
        Rewrite(0x7B5D44, 4, 0xE28CCA58L, 0xE12FFF1EL),
        Rewrite(0x7B5D48, 4, 0xE5BCF250L, 0xE1A00000L),
    ),
)

/** 32-bit `liba`: the same destroy/dlclose treatment for the engine library. */
private val ARM32_39_SUPPORT = LibraryPatch(
    path = "lib/armeabi-v7a/liba.so",
    machine = 0x28,
    guardAddress = 0x8EFF20,
    guardWidth = 4,
    guardExpected = 0xE28FC600L,
    disableAllConstructors = true,
    rewrites = listOf(
        Rewrite(0x8EFF20, 4, 0xE28FC600L, 0xE3A00000L),
        Rewrite(0x8EFF24, 4, 0xE28CCA49L, 0xE12FFF1EL),
        Rewrite(0x8EFF28, 4, 0xE5BCF1C0L, 0xE1A00000L),
        Rewrite(0x7D7B9C, 4, 0xEB0460DFL, 0xE1A00000L),
        Rewrite(0x89E646, 4, 0xEC6CF051L, 0xBF00BF00L),
        Rewrite(0x89E6D8, 4, 0xEC22F051L, 0xBF00BF00L),
        Rewrite(0x89E6FE, 4, 0xEC10F051L, 0xBF00BF00L),
        Rewrite(0x8E2BD0, 4, 0xE28FC600L, 0xE3A00000L),
        Rewrite(0x8E2BD4, 4, 0xE28CCA53L, 0xE12FFF1EL),
        Rewrite(0x8E2BD8, 4, 0xE5BCF03CL, 0xE1A00000L),
        // The engine loads this very library at run time with System.load(path) from inside its
        // start-up coroutine, and a constructor there kills the process before the call returns.
        // Every constructor therefore returns at once (disableAllConstructors), listed from the
        // library's own INIT_ARRAY: their prologues are not all the same, so pinning one of them
        // refused a library that was in fact correct. Without this the ADB server dies before it
        // ever creates its listening socket.
        // nativeControl() is a status message: it looks a callback up by name and aborts the whole
        // runtime when the lookup fails (JNI "mid == null"). Returning at the entry removes the
        // abort without touching the input path. nativeDispatch/nativeCursor/nativeRender are the
        // input path and must stay untouched - disabling them makes the engine send nothing.
        Rewrite(0x2795BC, 2, 0xB5F0L, BX_LR_16),
    ),
)
