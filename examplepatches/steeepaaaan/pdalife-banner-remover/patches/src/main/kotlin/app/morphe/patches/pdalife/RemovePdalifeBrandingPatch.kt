package app.morphe.patches.pdalife

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import java.io.File
import kotlin.jvm.JvmField
import kotlin.math.min

/**
 * Remove the PDALIFE banner and toast injected by pdalife.com into its modded APKs.
 *
 * PATCH STRATEGY (surgical, keeps the app working):
 *   - lib/arm64-v8a/libPDALIFE.so is left COMPLETELY intact except for NOP-ing
 *     the hook-installer function entries. JNI_OnLoad runs fully, so RegisterNatives
 *     registers all native methods (including com.android.support.Main.tst()) and
 *     the app does not crash.
 *   - assets/PDALIFE.conf and assets/PDALIFE.bin are left COMPLETELY intact. Valid
 *     config means the PDALIFE background thread does not crash with JNI errors.
 *   - Hook-installer functions (mprotect+memcpy inline hook installation) have their
 *     entry replaced with ARM64 `ret`, so inline banner/toast hooks are never installed.
 *   - Hook installer entry points are identified per-game by matching the .so file size
 *     (unique per game) against a table of known offsets.
 *
 * TARGETED PATCH: Declared compatibleWith() for Slime Rancher 1.1.1103, Subnautica
 * 1.22.83811, World of Goo 2 1.0.29878322, and Don't Starve Pocket 1.19.22. Morphe
 * Manager will only offer it for these packages. To add another pdalife mod, see
 * docs/guide.md.
 *
 * Nothing in the mods' own single-player modifications is touched.
 */
@Suppress("DEPRECATION")
@JvmField
val removePdalifeBrandingPatch: Patch<ResourcePatchContext> = resourcePatch(
    name = "Remove PDALIFE banner and toast",
    description = "Targeted patch: NOPs the mprotect-based hook-installer functions in libPDALIFE.so so PDALIFE inline hooks are never installed — no banner, no toast. Keeps JNI_OnLoad intact (RegisterNatives registers all native methods, no crash) and keeps PDALIFE config assets intact. Hook installer offsets are matched per-game via .so file size.",
    default = false
) {
    compatibleWith(
        Compatibility(
            name = "Slime Rancher",
            packageName = "com.playdigious.slimerancher",
            apkFileType = ApkFileType.APK,
            targets = listOf(AppTarget(version = "1.1.1103"))
        )
    )
    compatibleWith(
        Compatibility(
            name = "Subnautica",
            packageName = "com.unknownworlds.subnautica",
            apkFileType = ApkFileType.APK,
            targets = listOf(AppTarget(version = "1.22.83811"))
        )
    )
    compatibleWith(
        Compatibility(
            name = "World of Goo 2",
            packageName = "com.twodboy.wog2",
            apkFileType = ApkFileType.APK,
            targets = listOf(AppTarget(version = "1.0.29878322"))
        )
    )
    compatibleWith(
        Compatibility(
            name = "Don't Starve Pocket",
            packageName = "com.kleientertainment.doNotStarvePocket",
            apkFileType = ApkFileType.APK,
            targets = listOf(AppTarget(version = "1.19.22"))
        )
    )

    execute {
        val soPath = "lib/arm64-v8a/libPDALIFE.so"
        val confPath = "assets/PDALIFE.conf"
        val binPath = "assets/PDALIFE.bin"

        // --- 1. Fingerprint ---
        val soFile: File = try {
            this[soPath]
        } catch (_: Exception) {
            throw PatchException("Missing $soPath — not a PDALIFE-modded APK")
        }
        val soBytes = soFile.readBytes()
        if (!containsBytes(soBytes, "JNI_OnLoad".toByteArray(Charsets.UTF_8))) {
            throw PatchException("libPDALIFE.so does not export JNI_OnLoad — not the PDALIFE injector")
        }
        if (!containsBytes(soBytes, "A64HookFunction".toByteArray(Charsets.UTF_8))) {
            throw PatchException("libPDALIFE.so does not import A64HookFunction — not the PDALIFE injector")
        }
        try { this[confPath] } catch (_: Exception) {
            throw PatchException("Missing $confPath — not a PDALIFE-modded APK")
        }
        try { this[binPath] } catch (_: Exception) {
            throw PatchException("Missing $binPath — not a PDALIFE-modded APK")
        }

        // --- 2. Identify game by .so file size (unique per game) ---
        val hookAddrs = HOOK_INSTALLER_OFFSETS[soBytes.size]
            ?: throw PatchException("Unknown .so size ${soBytes.size} — cannot determine hook installer offsets")

        // --- 3. NOP hook-installer function entries ---
        val retBytes = byteArrayOf(0xc0.toByte(), 0x03.toByte(), 0x5f.toByte(), 0xd6.toByte())
        for (vaddr in hookAddrs) {
            // vaddr == file offset (first PT_LOAD maps 0x0 -> 0x0 in all known .so files)
            val fileOffset = vaddr.toInt()
            if (fileOffset + 4 > soBytes.size) {
                throw PatchException("Hook installer at 0x${vaddr.toString(16).padStart(8, '0')} extends beyond end of $soPath")
            }
            // Verify this is a function prologue (sub sp, sp, #imm) before NOP-ing
            val instr = readU32(soBytes, fileOffset)
            if ((instr and 0xFFC003FF.toInt()) != 0xD1000000.toInt()) {
                throw PatchException("Hook installer at 0x${vaddr.toString(16).padStart(8, '0')} is not a function prologue — offset mismatch")
            }
            for (j in retBytes.indices) {
                soBytes[fileOffset + j] = retBytes[j]
            }
        }
        soFile.writeBytes(soBytes)
    }
}

// Known hook-installer offsets per game, keyed by .so file size (unique per game).
// Offsets are virtual addresses (= file offsets, since PT_LOAD maps 0x0 -> 0x0).
private val HOOK_INSTALLER_OFFSETS: Map<Int, List<Int>> = mapOf(
    // Slime Rancher 1.1.1103 — libPDALIFE.so = 1087480 bytes
    1087480 to listOf(0x8bb9c, 0x8bfbc),
    // Don't Starve Pocket 1.19.22 — libPDALIFE.so = 1087528 bytes
    1087528 to listOf(0x8bbd4, 0x8bff4, 0x8d0a0),
    // World of Goo 2 1.0.29878322 — libPDALIFE.so = 1081448 bytes
    1081448 to listOf(0x8b624),
    // Subnautica 1.22.83811 — libPDALIFE.so = 1088744 bytes
    1088744 to listOf(0x8c09c, 0x8c4bc, 0x8d568),
)

/** Read the .note.gnu.build-id from an ELF64 shared object by scanning for the
 *  note header pattern (namesz=4, descsz=20, type=3, name="GNU\0"). */
private fun findBuildId(so: ByteArray): String? {
    if (so.size < 64) return null
    if (so[0] != 0x7f.toByte() || so[1] != 'E'.toByte() ||
        so[2] != 'L'.toByte() || so[3] != 'F'.toByte()) return null
    if (so[4] != 2.toByte()) return null // ELF64

    // Scan for .note.gnu.build-id note header:
    // namesz(4)=4, descsz(4)=20, type(4)=3, name(4)="GNU\0", desc(20)=build ID
    for (i in 0 until so.size - 20) {
        val namesz = readU32(so, i)
        val descsz = readU32(so, i + 4)
        val noteType = readU32(so, i + 8)
        if (namesz == 4 && descsz == 20 && noteType == 3) {
            val nameOffset = i + 12
            if (nameOffset + 4 > so.size) continue
            if (so[nameOffset] != 0x47.toByte() || // 'G'
                so[nameOffset + 1] != 0x4E.toByte() || // 'N'
                so[nameOffset + 2] != 0x55.toByte() || // 'U'
                so[nameOffset + 3] != 0x00.toByte()) continue // '\0'
            val descOffset = nameOffset + 4
            if (descOffset + 20 > so.size) continue
            val buildIdBytes = so.copyOfRange(descOffset, descOffset + 20)
            return buildIdBytes.joinToString("") { "%02x".format(it.toInt() and 0xFF) }
        }
    }
    return null
}

/** Map a virtual address to a file offset via PT_LOAD headers. */
private fun vaddrToFileOffset(so: ByteArray, vaddr: Long): Int? {
    if (so.size < 64) return null
    if (so[0] != 0x7f.toByte() || so[1] != 'E'.toByte() ||
        so[2] != 'L'.toByte() || so[3] != 'F'.toByte()) return null
    if (so[4] != 2.toByte()) return null

    val e_phoff = readU64(so, 0x20)
    val e_phentsize = readU16(so, 0x36).toInt()
    val e_phnum = readU16(so, 0x38).toInt()
    if (e_phoff == 0L || e_phoff > so.size.toLong() || e_phentsize == 0) return null

    val maxPhnum = ((so.size - e_phoff) / e_phentsize).toInt()
    var i = 0
    val phnum = min(e_phnum, maxPhnum)
    while (i < phnum) {
        val ph = e_phoff + i.toLong() * e_phentsize
        if (ph + 56 > so.size.toLong()) break
        if (readU32(so, ph.toInt()) == 1) { // PT_LOAD
            val p_offset = readU64(so, (ph + 8).toInt())
            val p_vaddr = readU64(so, (ph + 16).toInt())
            val p_memsz = readU64(so, (ph + 32).toInt())
            if (p_vaddr <= vaddr && vaddr < p_vaddr + p_memsz) {
                return (p_offset + (vaddr - p_vaddr)).toInt()
            }
        }
        i++
    }
    return null
}

private fun readU16(data: ByteArray, off: Int): Int =
    (data[off].toInt() and 0xFF) or ((data[off + 1].toInt() and 0xFF) shl 8)

private fun readU32(data: ByteArray, off: Int): Int =
    (data[off].toInt() and 0xFF) or
        (data[off + 1].toInt() and 0xFF) shl 8 or
        (data[off + 2].toInt() and 0xFF) shl 16 or
        (data[off + 3].toInt() and 0xFF) shl 24

private fun readU64(data: ByteArray, off: Int): Long =
    (readU32(data, off).toLong() and 0xFFFFFFFFL) or
        ((readU32(data, off + 4).toLong() and 0xFFFFFFFFL) shl 32)

private fun containsBytes(haystack: ByteArray, needle: ByteArray): Boolean {
    if (needle.isEmpty() || haystack.size < needle.size) return false
    outer@ for (i in 0 until haystack.size - needle.size + 1) {
        for (j in needle.indices) {
            if (haystack[i + j] != needle[j]) continue@outer
        }
        return true
    }
    return false
}
