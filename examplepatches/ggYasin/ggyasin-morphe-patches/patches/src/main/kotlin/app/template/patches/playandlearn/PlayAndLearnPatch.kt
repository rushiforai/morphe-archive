package app.template.patches.playandlearn

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.rawResourcePatch
import java.security.MessageDigest
import java.util.logging.Logger

private val playAndLearnCompatibility = Compatibility(
    name = "BimiBoo Play and Learn",
    packageName = "com.bimiboo.playandlearn",
    apkFileType = ApkFileType.XAPK_REQUIRED,
    targets = listOf(AppTarget(
        version = "1.135",
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 1281),
    )),
)

private const val LIBRARY = "lib/arm64-v8a/libil2cpp.so"
private const val SIZE = 101_312_928
private const val ORIGINAL_SHA256 = "e4b454ee32967bb67e04fbe36c52c2792fd4f174e401f6922970c7ad7a127e54"

private data class LocalGate(val offset: Int, val original: ByteArray, val open: ByteArray)
private fun bytes(hex: String): ByteArray = hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

// File offsets, derived from ELF PT_LOAD; never substitute IL2CPP virtual addresses.
private val localGates = listOf(
    // MainMenuStateSwitcher.iz.MoveNext: all-button open presentation; retain ownership query.
    LocalGate(0x28e7dbc, bytes("400b0036"), bytes("1f2003d5")),
    // MainMenuGameButton.cpy: existing scene launch instead of the paywall path.
    LocalGate(0x28d7c40, bytes("20050036"), bytes("29000014")),
    // Counting.TurnOffColliders.biu: enable the component's colliders, including callbacks.
    LocalGate(0x28a423c, bytes("f303012a"), bytes("33008052")),
    // MainMenuStateSwitcher.cyq: keep the owned-style camera path consistent with menu.
    LocalGate(0x28e631c, bytes("a0040036"), bytes("1f2003d5")),
    // Per-scene BuyFullVersionController.Start: open-style setup disables blocker Image.
    LocalGate(0x2887394, bytes("a0040036"), bytes("1f2003d5")),
    // Bimiboo.Paywall.ClickBlocker.dtp: recheck takes dtq (disable Image), not ze (paywall).
    LocalGate(0x2951a94, bytes("a0000036"), bytes("1f2003d5")),
)

private fun ByteArray.sha256Hex() = MessageDigest.getInstance("SHA-256").digest(this)
    .joinToString("") { "%02x".format(it.toInt() and 0xff) }

private fun patchPlayAndLearnLibrary(bytes: ByteArray): ByteArray {
    if (bytes.size != SIZE) throw PatchException("Unsupported PlayAndLearn ARM64 library size: ${bytes.size}")
    val normalized = bytes.copyOf()
    for (gate in localGates) {
        val current = bytes.copyOfRange(gate.offset, gate.offset + gate.original.size)
        if (!current.contentEquals(gate.original) && !current.contentEquals(gate.open)) {
            throw PatchException("Unknown PlayAndLearn local gate at 0x${gate.offset.toString(16)}")
        }
        gate.original.copyInto(normalized, gate.offset)
    }
    if (normalized.sha256Hex() != ORIGINAL_SHA256) {
        throw PatchException("Unknown PlayAndLearn native image; expected verified 1.135/1281 ARM64")
    }
    for (gate in localGates) gate.open.copyInto(bytes, gate.offset)
    return bytes
}

/** Local menu, scene setup, overlay tap, collider and camera edits; no global ownership rule. */
@Suppress("unused")
val allPlayAndLearnButtonsPatch = rawResourcePatch(
    name = "Play all PlayAndLearn counting-game main-menu buttons",
    description = "Routes the 1.135 ARM64 menu and click to existing open activity paths, " +
        "disables the in-scene paywall blocker Image, enables local input and preserves camera navigation. " +
        "Does not modify store receipts, subscription ownership or install missing scenes.",
    default = false,
) {
    compatibleWith(playAndLearnCompatibility)
    execute {
        val library = this[LIBRARY]
        if (!library.isFile) throw PatchException("Missing PlayAndLearn ARM64 split; use complete APKS/XAPK")
        val expected = patchPlayAndLearnLibrary(library.readBytes())
        library.writeBytes(expected)
        if (!library.readBytes().contentEquals(expected)) throw PatchException("PlayAndLearn native write failed")
        Logger.getLogger("PatchLabPlayAndLearn").info("Patched 1.135 ARM64 SHA-256: ${expected.sha256Hex()}")
    }
}
