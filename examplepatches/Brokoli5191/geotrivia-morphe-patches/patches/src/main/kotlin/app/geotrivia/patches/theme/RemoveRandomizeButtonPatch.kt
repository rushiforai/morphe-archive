package app.geotrivia.patches.theme

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val BUNDLE_SIZE = 21_067_908
private const val SHA1_SIZE = 20

// DailyArchiveActionRow in Geotrivia 3.3.1.
// The array literal ['random', 'archive'] is turned into ['archive'], so only
// the archive action is rendered. The row style lets the single button fill
// the available width.
private const val ARRAY_INSTRUCTION_OFFSET = 0x01297C18
private const val ARRAY_BUFFER_OFFSET = 0x00DD46CD

/**
 * Removes the randomize action from the game action row and leaves the
 * archive action as the single button. The archive button expands into the
 * freed space.
 */
@Suppress("unused")
val removeRandomizeButtonPatch = patch(
    name = "Remove randomize button",
    description = "Removes the randomize button from game action rows. " +
        "The archive button expands into the freed space.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        val bundle = resourceFile(BUNDLE_PATH)
        val bytes = bundle.readBytes()

        if (bytes.size != BUNDLE_SIZE) {
            throw PatchException(
                "Unexpected index.android.bundle size: ${bytes.size}. " +
                    "This patch is only verified for Geotrivia 3.3.1.",
            )
        }

        val digest = MessageDigest.getInstance("SHA-1")
        val storedHash = bytes.copyOfRange(bytes.size - SHA1_SIZE, bytes.size)
        val currentHash = digest.digest(bytes.copyOfRange(0, bytes.size - SHA1_SIZE))
        if (!currentHash.contentEquals(storedHash)) {
            throw PatchException("The Geotrivia 3.3.1 Hermes bundle has an unexpected SHA-1 hash.")
        }

        // NewArrayWithBufferLong size/capacity 2 -> 1
        val oldInstruction = byteArrayOf(0x06, 0x06, 0x02, 0x00, 0x02, 0x00)
        val newInstruction = byteArrayOf(0x06, 0x06, 0x01, 0x00, 0x01, 0x00)
        val instruction = bytes.copyOfRange(
            ARRAY_INSTRUCTION_OFFSET,
            ARRAY_INSTRUCTION_OFFSET + oldInstruction.size,
        )
        if (!instruction.contentEquals(oldInstruction)) {
            throw PatchException("Unexpected DailyArchiveActionRow array instruction bytes.")
        }
        newInstruction.copyInto(bytes, ARRAY_INSTRUCTION_OFFSET)

        // First serialized array string: "random" -> "archive"
        val oldArray = byteArrayOf(0x95.toByte(), 0xA5.toByte(), 0x93.toByte(), 0xA5.toByte())
        val newArray = byteArrayOf(0x93.toByte(), 0xA5.toByte(), 0x93.toByte(), 0xA5.toByte())
        val array = bytes.copyOfRange(ARRAY_BUFFER_OFFSET, ARRAY_BUFFER_OFFSET + oldArray.size)
        if (!array.contentEquals(oldArray)) {
            throw PatchException("Unexpected DailyArchiveActionRow array buffer bytes.")
        }
        newArray.copyInto(bytes, ARRAY_BUFFER_OFFSET)

        val newHash = digest.digest(bytes.copyOfRange(0, bytes.size - SHA1_SIZE))
        newHash.copyInto(bytes, bytes.size - SHA1_SIZE)

        bundle.writeBytes(bytes)
    }
}
