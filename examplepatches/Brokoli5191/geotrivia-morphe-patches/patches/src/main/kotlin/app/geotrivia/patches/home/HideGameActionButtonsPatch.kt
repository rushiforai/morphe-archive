package app.geotrivia.patches.home

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val BUNDLE_SIZE = 21_067_908
private const val SHA1_SIZE = 20

// DailyArchiveActionRow in Geotrivia 3.3.1 renders the randomize/archive
// buttons below each game tile on the home screen.
private const val ACTION_ROW_OFFSET = 0x01297AA2

/**
 * Removes the complete action row below every game tile on the home screen.
 * The game cards remain, but the randomize and archive buttons are hidden.
 */
@Suppress("unused")
val hideGameActionButtonsPatch = patch(
    name = "Hide game action buttons",
    description = "Removes the randomize and archive buttons below each game tile on the home " +
        "screen. The game cards remain playable. Disabled by default.",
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

        // CreateEnvironment r4 / LoadParam r0, 1
        // ->
        // LoadConstNull r0 / Ret r0
        val oldPrologue = byteArrayOf(0x32, 0x04, 0x6C, 0x00)
        val newPrologue = byteArrayOf(0x77, 0x00, 0x5C, 0x00)
        val current = bytes.copyOfRange(
            ACTION_ROW_OFFSET,
            ACTION_ROW_OFFSET + oldPrologue.size,
        )
        if (!current.contentEquals(oldPrologue)) {
            throw PatchException("Unexpected DailyArchiveActionRow bytecode.")
        }
        newPrologue.copyInto(bytes, ACTION_ROW_OFFSET)

        val newHash = digest.digest(bytes.copyOfRange(0, bytes.size - SHA1_SIZE))
        newHash.copyInto(bytes, bytes.size - SHA1_SIZE)

        bundle.writeBytes(bytes)
    }
}
