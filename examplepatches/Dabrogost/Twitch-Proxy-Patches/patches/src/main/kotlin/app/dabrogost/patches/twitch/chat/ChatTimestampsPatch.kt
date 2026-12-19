package app.dabrogost.patches.twitch.chat

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

private const val HERMES_MAGIC = 0x1f1903c103bc1fc6L
private const val HERMES_MODERN_HEADER_SIZE = 128
private const val OP_GET_BY_ID: Byte = 0x45
private const val OP_STORE_TO_ENV: Byte = 0x37
private const val OP_LOAD_CONST_TRUE: Byte = 0x95.toByte()

@Suppress("unused")
val chatTimestampsPatch = resourcePatch(
    name = "Chat timestamps",
    description = "Enables Twitch's native chat message timestamps (respecting your device's 12h/24h clock) in live chat and chat history.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)

    execute {
        patchRnChatShowTimestamps(get("assets/index.android.bundle", copy = true))
    }
}

/**
 * Dynamically resolves the Hermes string-table indices for `pointsImageURL`, `showTimestamps`,
 * and `showAutoModActions` inside Twitch's React Native bundle (`assets/index.android.bundle`),
 * locates the single prop-destructuring sequence in `ChatMessageListBody`/`ChatMessageListInner`:
 *
 * ```
 *   GetById            rPts, rProps, _, "pointsImageURL"      (6 bytes)
 *   StoreToEnvironment rEnv, _, rPts                          (4 bytes)
 *   GetById            rTs,  rProps, _, "showTimestamps"      (6 bytes)  <-- patched
 *   StoreToEnvironment rEnv, _, rTs                           (4 bytes)
 *   GetById            rAm,  rProps, _, "showAutoModActions"  (6 bytes)
 * ```
 *
 * and replaces the 6-byte `GetById rTs, rProps, _, "showTimestamps"` instruction in-place with
 * three 2-byte `LoadConstTrue rTs` instructions (exact 6-byte length, zero offset shifts), then
 * refreshes the trailing 20-byte SHA-1 footer.
 */
private fun patchRnChatShowTimestamps(bundle: File) {
    if (!bundle.isFile) {
        throw PatchException("Could not find Twitch's React Native bundle")
    }
    val data = bundle.readBytes()
    if (data.size < HERMES_MODERN_HEADER_SIZE + 20) {
        throw PatchException("React Native bundle is unexpectedly small (${data.size} bytes)")
    }

    val bb = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
    val magic = bb.getLong(0)
    if (magic != HERMES_MAGIC) {
        throw PatchException("Unsupported React Native bundle magic: 0x${magic.toString(16)}")
    }
    val version = bb.getInt(8)
    if (version < 97) {
        throw PatchException("Expected modern Hermes bytecode (v97+), found v$version")
    }

    val fnCount = bb.getInt(32 + 2 * 4)
    val strKindCount = bb.getInt(32 + 3 * 4)
    val idCount = bb.getInt(32 + 4 * 4)
    val strCount = bb.getInt(32 + 5 * 4)
    val overflowStrCount = bb.getInt(32 + 6 * 4)

    fun align4(v: Int): Int = (v + 3) and 3.inv()

    var pos = align4(HERMES_MODERN_HEADER_SIZE)
    pos = align4(pos + fnCount * 12)
    pos = align4(pos + strKindCount * 4)
    pos = align4(pos + idCount * 4)
    val smallStrOff = pos
    pos = align4(pos + strCount * 4)
    val overflowStrOff = pos
    pos = align4(pos + overflowStrCount * 8)
    val strStorageOff = pos

    if (strStorageOff <= 0 || strStorageOff >= data.size - 20) {
        throw PatchException("Failed parsing Hermes string table layout (strStorageOff=$strStorageOff)")
    }

    var pointsId = -1
    var showTimestampsId = -1
    var showAutoModId = -1

    for (sid in 0 until strCount) {
        val entry = bb.getInt(smallStrOff + sid * 4)
        if ((entry and 1) != 0) continue // Skip UTF-16 entries
        var off = (entry ushr 1) and 0x7FFFFF
        var len = (entry ushr 24) and 0xFF
        if (len == 0xFF) {
            val ovfIdx = off
            off = bb.getInt(overflowStrOff + ovfIdx * 8)
            len = bb.getInt(overflowStrOff + ovfIdx * 8 + 4)
        }
        if (len != 14 && len != 18) continue
        val absOff = strStorageOff + off
        if (absOff < 0 || absOff + len > data.size - 20) continue
        val text = String(data, absOff, len, Charsets.US_ASCII)
        when (text) {
            "pointsImageURL" -> pointsId = sid
            "showTimestamps" -> showTimestampsId = sid
            "showAutoModActions" -> showAutoModId = sid
        }
        if (pointsId >= 0 && showTimestampsId >= 0 && showAutoModId >= 0) break
    }

    if (pointsId < 0 || showTimestampsId < 0 || showAutoModId < 0) {
        throw PatchException(
            "Could not resolve Hermes chat timestamp string IDs " +
                "(pointsImageURL=$pointsId, showTimestamps=$showTimestampsId, showAutoModActions=$showAutoModId)",
        )
    }

    val ptsLo = (pointsId and 0xFF).toByte()
    val ptsHi = ((pointsId ushr 8) and 0xFF).toByte()
    val tsLo = (showTimestampsId and 0xFF).toByte()
    val tsHi = ((showTimestampsId ushr 8) and 0xFF).toByte()
    val amLo = (showAutoModId and 0xFF).toByte()
    val amHi = ((showAutoModId ushr 8) and 0xFF).toByte()

    val hits = mutableListOf<Pair<Int, Byte>>()
    val scanLimit = data.size - 20 - 26
    var i = strStorageOff
    while (i <= scanLimit) {
        if (data[i] == OP_GET_BY_ID &&
            data[i + 4] == ptsLo && data[i + 5] == ptsHi &&
            data[i + 6] == OP_STORE_TO_ENV &&
            data[i + 9] == data[i + 1] &&
            data[i + 10] == OP_GET_BY_ID &&
            data[i + 12] == data[i + 2] &&
            data[i + 14] == tsLo && data[i + 15] == tsHi &&
            data[i + 16] == OP_STORE_TO_ENV &&
            data[i + 17] == data[i + 7] &&
            data[i + 19] == data[i + 11] &&
            data[i + 20] == OP_GET_BY_ID &&
            data[i + 22] == data[i + 2] &&
            data[i + 24] == amLo && data[i + 25] == amHi
        ) {
            hits += (i + 10) to data[i + 11]
            i += 26
        } else {
            i++
        }
    }

    if (hits.size != 1) {
        throw PatchException(
            "Expected exactly 1 ChatMessageList showTimestamps bytecode match in assets/index.android.bundle, found ${hits.size}",
        )
    }

    val (targetOff, regTs) = hits[0]
    data[targetOff] = OP_LOAD_CONST_TRUE
    data[targetOff + 1] = regTs
    data[targetOff + 2] = OP_LOAD_CONST_TRUE
    data[targetOff + 3] = regTs
    data[targetOff + 4] = OP_LOAD_CONST_TRUE
    data[targetOff + 5] = regTs

    val hashOffset = data.size - 20
    MessageDigest.getInstance("SHA-1").digest(data.copyOfRange(0, hashOffset))
        .copyInto(data, hashOffset)
    bundle.writeBytes(data)
}
