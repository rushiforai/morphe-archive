package app.geotrivia.patches.theme

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val BUNDLE_SIZE = 21_067_908
private const val SHA1_SIZE = 20

// The two dark-theme background strings in Geotrivia 3.3.1.
private val AMOLED_OFFSETS = intArrayOf(1_876_160, 4_161_552)

/**
 * Replaces the dark-theme background color #202020 with pure black.
 * Surfaces, cards and text keep their existing colors.
 */
@Suppress("unused")
val amoledDarkBackgroundPatch = patch(
    name = "AMOLED dark background",
    description = "Changes the dark-mode canvas background to pure black. " +
        "Only the background is changed; cards, text and accents keep their colors.",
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

        val oldValue = "#202020".toByteArray(Charsets.US_ASCII)
        val newValue = "#000000".toByteArray(Charsets.US_ASCII)
        AMOLED_OFFSETS.forEach { offset ->
            val current = bytes.copyOfRange(offset, offset + oldValue.size)
            if (!current.contentEquals(oldValue)) {
                throw PatchException(
                    "Unexpected AMOLED color bytes at 0x${offset.toString(16)}: " +
                        current.toString(Charsets.US_ASCII),
                )
            }
            newValue.copyInto(bytes, offset)
        }

        val newHash = digest.digest(bytes.copyOfRange(0, bytes.size - SHA1_SIZE))
        newHash.copyInto(bytes, bytes.size - SHA1_SIZE)

        bundle.writeBytes(bytes)
    }
}
