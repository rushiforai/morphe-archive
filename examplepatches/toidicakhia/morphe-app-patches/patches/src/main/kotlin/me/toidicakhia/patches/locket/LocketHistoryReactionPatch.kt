package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val PATCH_NAME = "Fix reactions in History"

/** Unused MaterialCommunityIcons glyph name, stored as an identifier. */
private const val UNUSED_STRING = "propeller-3"
private const val FROM_MEMORY_KEY = "from_memory"

/**
 * Hermes bytecode of the anonymous send generator inside
 * `ReactionSelectorWithEmojiPicker`, the reaction bar used by the History
 * screen. The function builds the Firebase `reactToMoment` payload:
 *
 *   LoadParam r5, 1          ; moment
 *   LoadParam r4, 2          ; reaction
 *   LoadParam r1, 3          ; intensity (press duration mapped to 0.0..1.0)
 *   ...
 *   PutNewOwnById r2, r5, "owner_uid"
 *   PutNewOwnById r2, r4, "reaction"
 *   PutNewOwnById r2, r1, "intensity"
 *
 * Moments opened from History are past moments ("memory recap"), so the
 * request must carry `from_memory: true` (the iOS client and both published
 * SDKs send it). Without the flag the server treats the reaction as a live
 * reaction to a moment that is no longer current and the reaction is not
 * registered for the recipient, even though the request returns status 200.
 *
 * The server accepts a missing `intensity`, and the History animation still
 * receives the original press-duration value from the caller. This patch
 * therefore keeps `owner_uid` intact, replaces the unused intensity load with
 * `true`, and rewrites the `intensity` key on this one instruction to
 * `from_memory`. `from_memory` is absent from the Android string table, so an
 * unused 11-byte identifier (a MaterialCommunityIcons glyph name that is only
 * present in the icon map) is repurposed in place; this keeps every Hermes
 * string offset and the bundle layout unchanged.
 */
private val HISTORY_SEND_PATTERN =
    "36050503b84002054789".hexToByteArray()

/** `LoadParam r1, 3`, 0x1d bytes before the owner_uid pair. */
private val HISTORY_INTENSITY_LOAD = "6c0103".hexToByteArray()

/** `PutNewOwnById r2, r1, "intensity"`, 0x0f bytes after the owner_uid pair. */
private val HISTORY_INTENSITY_STORE = "400201d1f1".hexToByteArray()

/** `LoadConstTrue r1; AsyncBreakCheck` (the 3-byte intensity load slot). */
private val HISTORY_FROM_MEMORY_LOAD = "780162".hexToByteArray()

/**
 * Records a reaction under History with the expected `from_memory` marker.
 * Live reactions (catch-up, poll and chat) are untouched.
 */
@Suppress("unused")
val locketHistoryReactionPatch = resourcePatch(
    name = PATCH_NAME,
    description = "Fixes tapping the reaction icons under History. The History send path " +
        "builds a reactToMoment payload without from_memory, so the server treats the past " +
        "moment as a live one and the reaction is not registered for the recipient. Rewrites " +
        "only the History send generator to send from_memory: true, matching the iOS client " +
        "and the published SDKs.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val ownerUidOffset = bytecode.indexOfSequence(HISTORY_SEND_PATTERN)
        if (ownerUidOffset == -1) {
            throw PatchException(
                "Could not locate the History reaction send function in $HERMES_BUNDLE_PATH."
            )
        }
        if (bytecode.indexOfSequence(HISTORY_SEND_PATTERN, ownerUidOffset + 1) != -1) {
            throw PatchException(
                "The History reaction send function is not unique in $HERMES_BUNDLE_PATH."
            )
        }

        val intensityLoadOffset = ownerUidOffset - 0x1d
        val intensityStoreOffset = ownerUidOffset + 0x0f
        if (intensityLoadOffset < 0 ||
            !bytecode.copyOfRange(
                intensityLoadOffset,
                intensityLoadOffset + HISTORY_INTENSITY_LOAD.size
            ).contentEquals(HISTORY_INTENSITY_LOAD)
        ) {
            throw PatchException(
                "Could not locate the History intensity load in $HERMES_BUNDLE_PATH."
            )
        }
        if (!bytecode.copyOfRange(
                intensityStoreOffset,
                intensityStoreOffset + HISTORY_INTENSITY_STORE.size
            ).contentEquals(HISTORY_INTENSITY_STORE)
        ) {
            throw PatchException(
                "Could not locate the History intensity store in $HERMES_BUNDLE_PATH."
            )
        }

        val fromMemoryId = bytecode.repurposeHermesString(
            expected = UNUSED_STRING,
            replacement = FROM_MEMORY_KEY,
            label = "the unused History reaction string",
            requireIdentifier = true
        )
        if (fromMemoryId > 0xFFFF) {
            throw PatchException(
                "The from_memory string ID $fromMemoryId does not fit in PutNewOwnById."
            )
        }

        HISTORY_FROM_MEMORY_LOAD.copyInto(bytecode, intensityLoadOffset)

        val fromMemoryStore = byteArrayOf(
            0x40, // PutNewOwnById
            0x02, // r2, the payload object
            0x01, // r1, now true
            (fromMemoryId and 0xFF).toByte(),
            ((fromMemoryId ushr 8) and 0xFF).toByte()
        )
        fromMemoryStore.copyInto(bytecode, intensityStoreOffset)

        bytecode.rehashHermes()
        bundle.writeBytes(bytecode)
    }
}

private fun String.hexToByteArray(): ByteArray =
    chunked(2).map { it.toInt(16).toByte() }.toByteArray()
