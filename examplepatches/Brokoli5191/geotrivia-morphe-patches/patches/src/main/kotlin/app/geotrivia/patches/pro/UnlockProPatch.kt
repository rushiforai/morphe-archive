package app.geotrivia.patches.pro

import app.geotrivia.patches.pairip.disablePairIpPatch
import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val BUNDLE_SIZE = 21_067_908
private const val SHA1_SIZE = 20

// useRevenueCat in Geotrivia 3.3.1 builds its context object and copies the
// hasPro flag from environment slot 63. Guest sessions do not get a
// RevenueCat CustomerInfo, so the native entitlement hook alone leaves
// hasPro false. Loading true here makes the local Pro state independent of
// the RevenueCat session.
private const val HAS_PRO_FLAG_OFFSET = 0x0120CC71

// SettingsScreen in Geotrivia 3.3.1. The logged-in subscription group
// renders the "Geotrivia Pro" row and the "Restore purchases" row. Making
// the branch unconditional skips that whole group.
private const val SETTINGS_SUBSCRIPTION_OFFSET = 0x0140262F

/**
 * Makes the app report an active local "Geotrivia Pro" state:
 *
 * - hasPro is true even for guest sessions without RevenueCat data
 * - ads are disabled by GoogleMobileAdsProvider
 * - the paywall/purchase CTA switches to the Pro state
 *
 * The archive is server-authoritative. This patch intentionally does not
 * fake ad rewards or server responses, so archived daily games can still be
 * rejected by the backend.
 */
@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Geotrivia Pro (client-side)",
    description = "Unlocks the local Pro entitlement: removes ads and the Pro purchase prompt. " +
        "Archive access is server-side and is NOT bypassed; archived puzzles still need a " +
        "real Pro subscription or the normal ad unlock.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    // A patched APK cannot start without the PairIP bypass, so select it too.
    dependsOn(disablePairIpPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // NewObject r0
        // LoadFromEnvironment r2, r1, 63
        // PutNewOwnById r0, r2, "hasPro"
        // ->
        // NewObject r0
        // LoadConstTrue r2
        // Jmp +2                 (skip to PutNewOwnById)
        // PutNewOwnById r0, r2, "hasPro"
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

        val oldHasPro = byteArrayOf(0x2E, 0x02, 0x01, 0x3F)
        val newHasPro = byteArrayOf(0x78, 0x02, 0x8E.toByte(), 0x02)
        val currentHasPro = bytes.copyOfRange(
            HAS_PRO_FLAG_OFFSET,
            HAS_PRO_FLAG_OFFSET + oldHasPro.size,
        )
        if (!currentHasPro.contentEquals(oldHasPro)) {
            throw PatchException("Unexpected useRevenueCat hasPro bytecode.")
        }
        newHasPro.copyInto(bytes, HAS_PRO_FLAG_OFFSET)

        // JmpFalseLong r20, +487 -> JmpLong +487 (skip the subscription group)
        val oldSubscription = byteArrayOf(
            0x93.toByte(), 0xE7.toByte(), 0x01, 0x00, 0x00, 0x14,
        )
        val newSubscription = byteArrayOf(
            0x8F.toByte(), 0xE7.toByte(), 0x01, 0x00, 0x00, 0x00,
        )
        val currentSubscription = bytes.copyOfRange(
            SETTINGS_SUBSCRIPTION_OFFSET,
            SETTINGS_SUBSCRIPTION_OFFSET + oldSubscription.size,
        )
        if (!currentSubscription.contentEquals(oldSubscription)) {
            throw PatchException("Unexpected SettingsScreen subscription bytecode.")
        }
        newSubscription.copyInto(bytes, SETTINGS_SUBSCRIPTION_OFFSET)

        val newHash = digest.digest(bytes.copyOfRange(0, bytes.size - SHA1_SIZE))
        newHash.copyInto(bytes, bytes.size - SHA1_SIZE)

        bundle.writeBytes(bytes)

        // EntitlementInfosMapperKt.map ends with:
        //   move-result-object p0
        //   return-object p0
        // Insert before the return so p0 already holds the mapped entitlements.
        EntitlementInfosMapperFingerprint.method.apply {
            val returnIndex = implementation!!.instructions.count() - 1
            addInstructions(
                returnIndex,
                """
                    invoke-static {p0}, Lapp/geotrivia/extension/ProPatch;->unlock(Ljava/util/Map;)Ljava/util/Map;
                    move-result-object p0
                """,
            )
        }
    }
}
