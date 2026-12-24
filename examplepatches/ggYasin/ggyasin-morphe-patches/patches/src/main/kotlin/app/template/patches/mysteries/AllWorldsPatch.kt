package app.template.patches.mysteries

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.rawResourcePatch
import java.security.MessageDigest
import java.util.logging.Logger

private val mysteriesCompatibility = Compatibility(
    name = "BimiBoo Mysteries",
    packageName = "com.bimiboo.mysteries",
    apkFileType = ApkFileType.XAPK_REQUIRED,
    targets = listOf(AppTarget(
        version = "2.92",
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1347),
    )),
)

private const val LIBRARY = "lib/arm64-v8a/libil2cpp.so"
private const val SIZE = 48_701_064
private const val ORIGINAL_SHA256 = "a0d1d312dd17b222bc407500e3dc893c94fb0ecc0dab1dd64c5b550fcb382fc2"
private const val OFFSET = 0x1393278
private val stockBranch = byteArrayOf(0x60, 0x00, 0x00, 0x36)
private val openBranch = byteArrayOf(0x1f, 0x20, 0x03, 0xd5.toByte())

private fun ByteArray.sha256() = MessageDigest.getInstance("SHA-256").digest(this)
    .joinToString("") { "%02x".format(it.toInt() and 0xff) }

/** Validate the entire audited image before mutating; known output is idempotent. */
private fun patchMysteriesLibrary(bytes: ByteArray): ByteArray {
    if (bytes.size != SIZE) throw PatchException("Unsupported Mysteries ARM64 library size: ${bytes.size}")
    val current = bytes.copyOfRange(OFFSET, OFFSET + 4)
    if (!current.contentEquals(stockBranch) && !current.contentEquals(openBranch)) {
        throw PatchException("Unknown Mysteries world-state instruction at 0x1393278")
    }
    val normalized = bytes.copyOf()
    stockBranch.copyInto(normalized, OFFSET)
    if (normalized.sha256() != ORIGINAL_SHA256) {
        throw PatchException("Unknown Mysteries native image; expected verified 2.92/1347 ARM64")
    }
    openBranch.copyInto(bytes, OFFSET)
    return bytes
}

/**
 * This app-specific gate returns PurchaseState.Opened=0, not Boolean true.
 * Preserve its initialization and existing app-status call; NOP the TBZ so it
 * reaches its original `mov w0,wzr` and normal epilogue for every world.
 * Menu locks, GetOpenedPacks and the gallery's play/paywall decision share it.
 */
@Suppress("unused")
val allMysteriesWorldsPatch = rawResourcePatch(
    name = "Play all BimiBoo Mysteries worlds",
    description = "Opens all ten worlds at the shared 2.92 ARM64 world-state gate. " +
        "Does not modify store purchases, subscriptions or level progress.",
    default = false,
) {
    compatibleWith(mysteriesCompatibility)
    execute {
        val library = this[LIBRARY]
        if (!library.isFile) throw PatchException("Missing Mysteries ARM64 split; use the complete APKS/XAPK")
        val expected = patchMysteriesLibrary(library.readBytes())
        library.writeBytes(expected)
        if (!library.readBytes().contentEquals(expected)) throw PatchException("Mysteries native write failed")
        Logger.getLogger("PatchLabMysteries").info("Patched 2.92 ARM64 SHA-256: ${expected.sha256()}")
    }
}
