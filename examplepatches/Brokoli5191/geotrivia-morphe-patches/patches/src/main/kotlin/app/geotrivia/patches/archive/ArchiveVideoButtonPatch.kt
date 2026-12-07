package app.geotrivia.patches.archive

import app.geotrivia.patches.pro.unlockProPatch
import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"

// Hermes function #43020 ("ArchiveAccessAction") in Geotrivia 3.3.1.
private const val ARCHIVE_ACCESS_ACTION_OFFSET = 0x01295287

private const val BUNDLE_SIZE = 21_067_908
private const val SHA1_SIZE = 20

private class BundleBytePatch(
    val relativeOffset: Int,
    val oldValue: ByteArray,
    val newValue: ByteArray,
    val description: String,
)

private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

private val patchTable = listOf(
    // "subscription.unlock_pro" -> "archive.watch_video" (free/non-Pro state)
    BundleBytePatch(
        0xFA,
        bytes(0x7D, 0x65),
        bytes(0x69, 0x6B),
        "archive free button label",
    ),
    // "common.retry" -> "archive.watch_video" (local Pro state)
    BundleBytePatch(
        0x105,
        bytes(0xE6, 0x7C),
        bytes(0x69, 0x6B),
        "archive Pro button label",
    ),
    // "archive.pro_benefits" -> "" (no undertext on the watch-video button)
    BundleBytePatch(
        0x11A,
        bytes(0xE9, 0x36),
        bytes(0x31, 0xA1),
        "archive free button empty caption",
    ),
    // "subscription.errors.access_sync" -> "" (no undertext)
    BundleBytePatch(
        0x125,
        bytes(0x6C, 0x40),
        bytes(0x31, 0xA1),
        "archive Pro button empty caption",
    ),
    // The secondary rewarded-video button is redundant once the primary
    // button is the video action. LoadConstUInt8 r7, 0 replaces the
    // original Mov r7, r28 and keeps both paths on the same UI.
    BundleBytePatch(
        0x188,
        bytes(0x08, 0x07, 0x1C),
        bytes(0x6E, 0x07, 0x00),
        "archive secondary button visibility",
    ),
    // Seed the main button with the existing watchVideo closure (#43021)
    // instead of the requestAccess closure (#43023).
    BundleBytePatch(
        0x6AE,
        bytes(0x0F, 0xA8),
        bytes(0x0D, 0xA8),
        "archive main button onPress",
    ),
    // "subscription.errors.access_sync_title" -> "" (no undertext)
    BundleBytePatch(
        0x87C,
        bytes(0x6D, 0x40),
        bytes(0x31, 0xA1),
        "archive unlock empty caption",
    ),
    // Crown icon -> Play icon in the non-offer action.
    BundleBytePatch(
        0x79D,
        bytes(0xE4, 0xA2),
        bytes(0xFB, 0xA7),
        "archive non-offer unlock icon",
    ),
    // Crown icon -> Play icon for the offer action.
    BundleBytePatch(
        0x8EA,
        bytes(0xE4, 0xA2),
        bytes(0xFB, 0xA7),
        "archive offer unlock icon",
    ),
)

/**
 * When the local Pro patch is active but the account has no server-side archive
 * proof, the archive action currently turns into a "Pro access unavailable"
 * retry button and hides the rewarded-video action.
 *
 * This patch keeps the existing rewarded-video flow, but makes that flow the
 * primary large archive button in that state. It does not fake an ad completion
 * or a server response: a real rewarded video still has to be completed.
 *
 * The offsets are verified against the 3.3.1 Hermes bundle before changing
 * anything, so an unexpected app build fails cleanly instead of producing a
 * corrupt bundle.
 */
@Suppress("unused")
val archiveVideoButtonPatch = patch(
    name = "Restore archive video button",
    description = "Makes the normal rewarded-video unlock action the primary archive button when " +
        "server archive access is unavailable. Does not fake ad completion; a real video is still required.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    // Only meaningful together with the local Pro state.
    dependsOn(unlockProPatch)

    execute {
        // The default (copy = true) makes the patcher extract the asset before reading it.
        val bundle = resourceFile(BUNDLE_PATH)
        val original = bundle.readBytes()

        if (original.size != BUNDLE_SIZE) {
            throw PatchException(
                "Unexpected index.android.bundle size: ${original.size}. " +
                    "This patch is only verified for Geotrivia 3.3.1.",
            )
        }

        val digest = MessageDigest.getInstance("SHA-1")
        val originalHash = digest.digest(original.copyOfRange(0, original.size - SHA1_SIZE))
        val storedHash = original.copyOfRange(original.size - SHA1_SIZE, original.size)
        if (!originalHash.contentEquals(storedHash)) {
            throw PatchException("The Geotrivia 3.3.1 Hermes bundle has an unexpected SHA-1 hash.")
        }

        patchTable.forEach { patch ->
            val absoluteOffset = ARCHIVE_ACCESS_ACTION_OFFSET + patch.relativeOffset
            val current = original.copyOfRange(absoluteOffset, absoluteOffset + patch.oldValue.size)
            if (!current.contentEquals(patch.oldValue)) {
                throw PatchException(
                    "Unexpected ${patch.description} bytes at 0x${absoluteOffset.toString(16)}: " +
                        current.toHex() + " (expected " + patch.oldValue.toHex() + ").",
                )
            }
            patch.newValue.copyInto(original, absoluteOffset)
        }

        val newHash = digest.digest(original.copyOfRange(0, original.size - SHA1_SIZE))
        newHash.copyInto(original, original.size - SHA1_SIZE)

        bundle.writeBytes(original)
    }
}

private fun ByteArray.toHex() = joinToString(" ") { "%02X".format(it) }
