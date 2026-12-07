package app.geotrivia.patches.privacy

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val BUNDLE_SIZE = 21_067_908
private const val SHA1_SIZE = 20

// GoogleMobileAdsProvider in Geotrivia 3.3.1.
// adsEnabled = isReady && !hasPro. Replacing the Not with a Mov keeps
// adsEnabled = isReady, so ads stay enabled even while local Pro is active.
private const val ADS_ENABLED_NOT_OFFSET = 0x0129A525

/**
 * Keeps the local Pro entitlement but enables the ad stack, so the rewarded
 * archive video can load. This intentionally gives up the "no ads" part of
 * Pro; banners and interstitials may also appear.
 *
 * Combine it with the "Ad privacy: auto-decline consent" patch to keep the
 * ad requests non-personalized.
 */
@Suppress("unused")
val proWithRewardedAdsPatch = patch(
    name = "Pro + rewarded ads",
    description = "Keeps local Pro but enables ads so rewarded archive videos can load. " +
        "Banners and interstitials may appear. Combine with the ad privacy patch for non-personalized ads.",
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

        // Not r10, r5 -> Mov r10, r8
        val oldValue = byteArrayOf(0x0B, 0x0A, 0x05)
        val newValue = byteArrayOf(0x08, 0x0A, 0x08)
        val current = bytes.copyOfRange(ADS_ENABLED_NOT_OFFSET, ADS_ENABLED_NOT_OFFSET + oldValue.size)
        if (!current.contentEquals(oldValue)) {
            throw PatchException(
                "Unexpected GoogleMobileAdsProvider bytes: " + current.toHex() +
                    " (expected " + oldValue.toHex() + ").",
            )
        }

        newValue.copyInto(bytes, ADS_ENABLED_NOT_OFFSET)
        val newHash = digest.digest(bytes.copyOfRange(0, bytes.size - SHA1_SIZE))
        newHash.copyInto(bytes, bytes.size - SHA1_SIZE)

        bundle.writeBytes(bytes)
    }
}

private fun ByteArray.toHex() = joinToString(" ") { "%02X".format(it) }
