package app.ghostknow.patches.atvtools

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_ATVTOOLS
import java.io.File

private const val LIB_A = "lib/arm64-v8a/liba.so"

private const val SHT_RELA = 4
private const val R_AARCH64_RELATIVE = 1027L

/**
 * The static initializer entry points that `liba.so` registers through
 * `R_AARCH64_RELATIVE` relocations into `.init_array`. Any other value means
 * the library shape changed and the patch must fail fast.
 */
private val EXPECTED_INIT_ADDENDS = setOf(
    0xbcdd84L, 0xbce3b8L, 0x718e1cL, 0x7759acL, 0x785b5cL, 0x78ac10L,
    0x78eb14L, 0x79070cL, 0x7922ccL, 0x795e10L, 0x7a4fa0L, 0x8d5f68L,
)

/**
 * Fix the startup crash of re-signed builds.
 *
 * atvTools talks to its Android TV / wireless devices through the embedded
 * adb native library `liba.so`. That library runs thirteen static
 * initializers (`.init_array`, filled by `R_AARCH64_RELATIVE` relocations)
 * when it is loaded. On builds re-signed with anything other than the Play
 * release certificate, one of those initializers fails (it logs
 * `Adb: Failed: 13`) and then kills the process from native code while
 * `System.loadLibrary` is still running, so no Java-level handler can catch
 * it; the app dies at startup or on the first ADB use.
 *
 * The patch clears the relocation type and addend of those relocations
 * inside the stored library, so the `.init_array` slots stay NULL and the
 * linker skips them instead of calling the library base (whose ELF header
 * would execute as code). The library's JNI entry points
 * (`Java_k0_a_nativeActions`) are ordinary exported symbols and keep
 * working, which is all the app needs; the state the skipped initializers
 * would have prepared is set up lazily by the first call instead.
 *
 * Every relocation site is verified against the expected initializer
 * addresses of the 1.3.2 build before it is cleared, so patching a different
 * build fails fast with a clear error instead of silently doing nothing.
 */
@Suppress("unused")
val fixStartupCrashPatch = patch(
    name = "Fix startup crash",
    description = "Disables the static initializers of the embedded adb native library (liba.so): on re-signed builds one of them fails and kills the process from native code during library load; the JNI entry points stay available.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ATVTOOLS)
    execute {
        disableLibaStaticInit()
    }
}

private fun disableLibaStaticInit() {
    if (LIB_A !in listApkEntries("lib/")) {
        throw PatchException(
            "atvTools: $LIB_A was not found in the app. " +
                "This patch expects the arm64-v8a build of the app.",
        )
    }

    val file: File = resourceFile(LIB_A)
    val bytes = file.readBytes()

    val shoff = readU64(bytes, 0x28).toInt()
    val shentsize = readU16(bytes, 0x3A)
    val shnum = readU16(bytes, 0x3C)
    val shstrndx = readU16(bytes, 0x3E)
    if (shoff <= 0 || shentsize < 64 || shnum <= 0 || shstrndx >= shnum) {
        throw PatchException("atvTools: $LIB_A is not a 64-bit ELF with section headers.")
    }
    val strOff = readU64(bytes, shoff + shstrndx * shentsize + 24).toInt()

    var initAddr = -1L
    var initSize = -1L
    val relaSections = mutableListOf<Pair<Long, Long>>()
    for (index in 0 until shnum) {
        val header = shoff + index * shentsize
        val name = readCString(bytes, strOff + readU32(bytes, header).toInt())
        val type = readU32(bytes, header + 4).toLong()
        val addr = readU64(bytes, header + 16)
        val offset = readU64(bytes, header + 24)
        val size = readU64(bytes, header + 32)
        if (name == ".init_array" && initAddr < 0) {
            initAddr = addr
            initSize = size
        } else if (type == SHT_RELA.toLong() && size > 0) {
            relaSections += offset to size
        }
    }
    if (initAddr < 0 || initSize <= 0) {
        throw PatchException("atvTools: no .init_array section in $LIB_A.")
    }
    if (initSize != 13 * 8L) {
        throw PatchException(
            "atvTools: unexpected .init_array size ($initSize bytes) in $LIB_A; " +
                "this patch supports atvTools 1.3.2 (versionCode 49).",
        )
    }

    var zeroed = 0
    for ((relaOffset, relaSize) in relaSections) {
        var entry = relaOffset
        val end = relaOffset + relaSize - 24
        while (entry <= end) {
            val roff = readU64(bytes, entry.toInt())
            val rinfo = readU64(bytes, (entry + 8).toInt())
            val radd = readU64(bytes, (entry + 16).toInt())
            if (roff >= initAddr && roff < initAddr + initSize &&
                (rinfo and 0xFFFFFFFFL) == R_AARCH64_RELATIVE && radd != 0L
            ) {
                if (radd !in EXPECTED_INIT_ADDENDS) {
                    throw PatchException(
                        "atvTools: unexpected initializer address " +
                            "0x${radd.toString(16)} at init_array slot; " +
                            "this patch supports atvTools 1.3.2 (versionCode 49).",
                    )
                }
                // Clear the relocation type as well as its addend: the slot
                // stays NULL and the linker skips it instead of calling the
                // library base (whose ELF header would execute as code).
                for (byte in 0 until 8) bytes[(entry + 8 + byte).toInt()] = 0
                for (byte in 0 until 8) bytes[(entry + 16 + byte).toInt()] = 0
                zeroed++
            }
            entry += 24
        }
    }
    if (zeroed != EXPECTED_INIT_ADDENDS.size) {
        throw PatchException(
            "atvTools: expected to clear ${EXPECTED_INIT_ADDENDS.size} initializer " +
                "relocations in $LIB_A but cleared $zeroed; " +
                "this patch supports atvTools 1.3.2 (versionCode 49).",
        )
    }

    file.writeBytes(bytes)
}

private fun readU16(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xFF) or (bytes[offset + 1].toInt() shl 8)

private fun readCString(bytes: ByteArray, offset: Int): String {
    var end = offset
    while (end < bytes.size && bytes[end] != 0.toByte()) end++
    return String(bytes, offset, end - offset, Charsets.US_ASCII)
}

private fun readU32(bytes: ByteArray, offset: Int): Long =
    (bytes[offset].toLong() and 0xFF) or
        ((bytes[offset + 1].toLong() and 0xFF) shl 8) or
        ((bytes[offset + 2].toLong() and 0xFF) shl 16) or
        ((bytes[offset + 3].toLong() and 0xFF) shl 24)

private fun readU64(bytes: ByteArray, offset: Int): Long {
    var value = 0L
    for (shift in 0 until 64 step 8) {
        value = value or ((bytes[offset + shift / 8].toLong() and 0xFF) shl shift)
    }
    return value
}