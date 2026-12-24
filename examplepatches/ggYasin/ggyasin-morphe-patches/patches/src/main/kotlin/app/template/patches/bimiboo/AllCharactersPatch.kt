package app.template.patches.bimiboo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.rawResourcePatch
import java.security.MessageDigest
import java.util.logging.Logger

/** Google Play 3.45 / 1353, ARM64. Do not copy offsets to another build. */
private val compatibility = Compatibility(
    name = "BimiBoo Puzzles",
    packageName = "com.bimiboo.puzzles",
    apkFileType = ApkFileType.XAPK_REQUIRED,
    targets = listOf(AppTarget(
        version = "3.45",
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1353),
    )),
)

private const val LIBRARY = "lib/arm64-v8a/libil2cpp.so"
private const val ORIGINAL_SIZE = 49_760_104
private const val ORIGINAL_SHA256 = "265da23bfc6882af7cee69a6146d53ffb40c9be9f6a941c1c61377d1d91954d7"
private val branchOffsets = intArrayOf(0x200161C, 0x2001A48)
private val originalBranch = byteArrayOf(0x20, 0x01, 0x00, 0x36) // each gate: tbz w0,#0,remaining_tests
private val patchedBranch = byteArrayOf(0x1f, 0x20, 0x03, 0xd5.toByte()) // nop

private fun ByteArray.sha256(): String = MessageDigest.getInstance("SHA-256").digest(this)
    .joinToString("") { "%02x".format(it.toInt() and 0xff) }

/** Fail closed if anything besides these two audited edits differs from Play. */
private fun patchLibrary(bytes: ByteArray): ByteArray {
    if (bytes.size != ORIGINAL_SIZE) throw PatchException("Unsupported BimiBoo ARM64 library size: ${bytes.size}")
    val normalized = bytes.copyOf()
    for (offset in branchOffsets) {
        val current = bytes.copyOfRange(offset, offset + 4)
        if (!current.contentEquals(originalBranch) && !current.contentEquals(patchedBranch)) {
            throw PatchException("Unexpected character/pack branch at 0x${offset.toString(16)}")
        }
        originalBranch.copyInto(normalized, offset)
    }
    if (normalized.sha256() != ORIGINAL_SHA256) {
        throw PatchException("Unknown BimiBoo native image; expected the audited Play 3.45/1353 ARM64 build")
    }
    for (offset in branchOffsets) patchedBranch.copyInto(bytes, offset)
    return bytes
}

/**
 * IsPackOpen controls the menu's pack lock; IsCharacterOpen controls the
 * in-scene blocker. In each, fall through after the existing free/special
 * check to its original `mov w0, #1` and normal epilogue. Both generated
 * initialization paths are preserved; purchase and restore methods are not edited.
 */
@Suppress("unused")
val allBimiBooCharactersPatch = rawResourcePatch(
    name = "Play all BimiBoo Puzzles characters",
    description = "Open the menu packs and character blockers in BimiBoo Puzzles 3.45 ARM64; " +
        "does not modify purchases, subscriptions, or the restore flow.",
    default = false,
) {
    compatibleWith(compatibility)
    execute {
        val library = this[LIBRARY]
        if (!library.isFile) throw PatchException("Missing ARM64 Unity split; use the complete APKS/XAPK")
        val patched = patchLibrary(library.readBytes())
        library.writeBytes(patched)
        check(library.readBytes().contentEquals(patched)) { "BimiBoo native write failed" }
        Logger.getLogger("PatchLabBimiBoo").info("Patched 3.45 ARM64 libil2cpp.so SHA-256: ${patched.sha256()}")
    }
}
