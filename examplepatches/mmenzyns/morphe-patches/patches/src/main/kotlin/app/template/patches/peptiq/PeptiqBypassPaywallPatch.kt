package app.template.patches.peptiq

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_PEPTIQ

/**
 * Skips PeptIQ's paywall by patching the Hermes bytecode bundle.
 *
 * PeptIQ (com.krischase.peptiq) is a React Native / Expo app whose premium status
 * and onboarding paywall are decided in JavaScript (Hermes bytecode in
 * `assets/index.android.bundle`). A DEX-level patch cannot reach that logic, so
 * this patch edits the bundle directly: it rewrites the bytecode of the functions
 * that gate the paywall and the premium features, so the app never pushes the
 * onboarding paywall screens and the premium gates always pass.
 *
 * The patched functions (bytecode offsets are for PeptIQ 1.0.88):
 *   - selectEntitlementStatus        -> always returns "premium"
 *   - selectEntitlementStatusFromStore -> always returns "premium"
 *   - isFeatureLocked                -> always returns false (nothing locked)
 *   - canAccess                      -> always returns true
 *   - canAddPeptide                  -> always returns true
 *   - canAddProtocol                 -> always returns true
 *   - navigateAfterAuthMonetization  -> isPremium read forced to true
 *   - preparePostAuthMonetizationGate -> always returns false (no paywall)
 *   - isActiveUserActivityStatus     -> always returns true (server status active)
 *   - applyRevenueCatCustomerInfo    -> jumps to the premium branch
 *   - isAuthOnboardingGateExemptRoute -> always returns true (skip onboarding)
 *
 * Before each write the original bytes are verified, so the patch fails loudly
 * if it is applied to a different app version instead of corrupting the bundle.
 */
@Suppress("unused")
val peptiqBypassPaywallPatch = rawResourcePatch(
    name = "PeptIQ Bypass Paywall",
    description = "Skips PeptIQ's onboarding paywall and premium gates by patching the Hermes bundle.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PEPTIQ)
    dependsOn(peptiqDisableUpdatesPatch)

    execute {
        val bundle = get("assets/index.android.bundle")
        val data = bundle.readBytes()

        BUNDLE_PATCHES.forEach { patch ->
            require(data.size >= patch.offset + patch.replacement.size) {
                "PeptIQ: bundle is too small for patch at offset 0x${patch.offset.toString(16)}"
            }

            val actual = data.copyOfRange(patch.offset, patch.offset + patch.replacement.size)
            if (!actual.contentEquals(patch.original)) {
                throw PatchException(
                    "PeptIQ: bundle bytes do not match at offset 0x${patch.offset.toString(16)} " +
                        "(expected ${patch.original.hex()} but found ${actual.hex()}). " +
                        "The APK is probably a different version than 1.0.88."
                )
            }

            patch.replacement.copyInto(data, patch.offset)
        }

        bundle.writeBytes(data)
    }
}

private data class BundlePatch(
    val offset: Int,
    val original: ByteArray,
    val replacement: ByteArray,
)

private fun hexToBytes(s: String): ByteArray =
    s.trim().split(" ").map { it.toInt(16).toByte() }.toByteArray()

private fun ByteArray.hex(): String =
    joinToString(" ") { "%02x".format(it) }

private val BUNDLE_PATCHES = listOf(
    // selectEntitlementStatus -> LoadConstString 'premium' + Ret
    BundlePatch(
        offset = 0x00a0685e,
        original = hexToBytes("89 00 01 45 01 00"),
        replacement = hexToBytes("90 00 d6 61 76 00"),
    ),
    // selectEntitlementStatusFromStore -> LoadConstString 'premium' + Ret
    BundlePatch(
        offset = 0x00a068c4,
        original = hexToBytes("89 02 01 45 09 02"),
        replacement = hexToBytes("90 02 d6 61 76 02"),
    ),
    // isFeatureLocked -> LoadConstFalse + Ret
    BundlePatch(
        offset = 0x00f0961b,
        original = hexToBytes("34 01 00 3b"),
        replacement = hexToBytes("96 00 76 00"),
    ),
    // canAccess -> LoadConstTrue + Ret
    BundlePatch(
        offset = 0x00f09678,
        original = hexToBytes("34 01 00 3b"),
        replacement = hexToBytes("95 00 76 00"),
    ),
    // canAddPeptide -> LoadConstTrue + Ret
    BundlePatch(
        offset = 0x00f09724,
        original = hexToBytes("34 04 00 3b"),
        replacement = hexToBytes("95 01 76 01"),
    ),
    // canAddProtocol -> LoadConstTrue + Ret
    BundlePatch(
        offset = 0x00f097da,
        original = hexToBytes("34 03 00 3b"),
        replacement = hexToBytes("95 00 76 00"),
    ),
    // navigateAfterAuthMonetization isPremium read -> three times LoadConstTrue
    BundlePatch(
        offset = 0x00ba11f8,
        original = hexToBytes("45 08 07 02 4b ef"),
        replacement = hexToBytes("95 08 95 08 95 08"),
    ),
    // preparePostAuthMonetizationGate -> LoadConstFalse + Ret
    BundlePatch(
        offset = 0x00ba10d1,
        original = hexToBytes("34 03 00 3b"),
        replacement = hexToBytes("96 03 76 03"),
    ),
    // isActiveUserActivityStatus -> LoadConstTrue + Ret
    BundlePatch(
        offset = 0x0092f5d9,
        original = hexToBytes("89 05 01 94"),
        replacement = hexToBytes("95 03 76 03"),
    ),
    // applyRevenueCatCustomerInfo -> unconditional Jmp to the premium branch
    BundlePatch(
        offset = 0x00f09233,
        original = hexToBytes("96 02"),
        replacement = hexToBytes("ae 04"),
    ),
    // isAuthOnboardingGateExemptRoute -> LoadConstTrue + Ret
    BundlePatch(
        offset = 0x0098fa44,
        original = hexToBytes("89 03 01 5e"),
        replacement = hexToBytes("95 00 76 00"),
    ),
)
