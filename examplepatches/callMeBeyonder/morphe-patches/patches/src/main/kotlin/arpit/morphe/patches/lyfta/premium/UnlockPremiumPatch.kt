package arpit.morphe.patches.lyfta.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.lyfta.pairip.pairIpSideloadBypass
import arpit.morphe.patches.lyfta.shared.Constants.COMPATIBILITY_LYFTA
import arpit.morphe.util.requireRootMount
import arpit.morphe.util.requireSideload

/**
 * Unlocks Lyfta Premium.
 *
 * Lyfta keeps its subscription state in the `"SUBSCRIPTION"` SharedPreferences key and reads
 * it through a single local access-state getter (`com.lyfta.util.helpers.Utils.localAccessState`
 * in the 1.599 reference). In 1.628 R8 renamed that class to `Lvad;` and the method to
 * `t0()Ljava/lang/String;` (`classes/vad.smali:6430-6444`), so the reference patch's
 * `definingClass`/`name` fingerprint no longer matches. [LocalAccessStateFingerprint] avoids
 * both obfuscated names and matches the getter by its signature, the persisted `"SUBSCRIPTION"`
 * key and the trailing `return-object`.
 *
 * All premium gates funnel through this getter:
 * - `Lvad;->l0()Z` (`isPremium`, 6 call sites) compares its result with `"premium"`;
 * - `Lz46;->x(Lvad;Ljava/lang/String;)Z` (47 call sites) compares its result with
 *   `"premium"` (44 direct checks, 2 against a PairIP VM-relocated holder string, 1 against
 *   `"free"`);
 * - 10 direct `t0()` callers compare it inline.
 *
 * `"premium"` is the app's own premium value: `gi2.SUBSCRIPTION_PREMIUM = "premium"`
 * (`subscription_states` also defines `SUBSCRIPTION_EXPIRED = "free"` and
 * `SUBSCRIPTION_NEW_USER = "new_user"`). Prepending `returnEarly("premium")` therefore makes
 * every premium check pass and the `"free"` checks fail; writes of other values no longer
 * affect reads because every read path goes through it. (`rc9.c` still reads the preference
 * key directly for the paywall/offer flow, which can show offers but does not gate features.)
 *
 * Root + mount deployment only: Lyfta 1.628 is protected by PairIP Variant C (full DEX VM
 * in `libpairipcore.so` with 22 encrypted assets, signature check and Play license check).
 * With this patch the genuine Play-signed APK stays installed underneath and the patched
 * build is mounted over it, so PairIP's signature/license checks and its DEX VM keep
 * working and must not be touched. A re-signed sideload would need a full depairip bypass
 * (including restoring the 1,339 VM-relocated string fields across 32 holder classes from
 * a capture of the genuine 1.628 build); no such capture exists yet, so this patch
 * deliberately has no PairIP dependency and is only offered for root + MOUNT installs.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium (Root)",
    description = "Unlocks all premium features by forcing the local subscription " +
        "access state to \"premium\". Requires root and mount: the patched build must " +
        "be mounted over the genuine Play-signed install; a re-signed sideload is not " +
        "supported because Lyfta 1.628 is protected by PairIP Variant C.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LYFTA)

    availability(requireRootMount)

    // Deliberately no PairIP dependency: under root + mount the genuine Play-signed
    // install stays underneath, so PairIP's checks and VM keep running untouched.
    execute {
        LocalAccessStateFingerprint.method.returnEarly("premium")
    }
}

/**
 * Unlocks all Lyfta premium features on a normal re-signed sideload (no root).
 *
 * Same local access-state override as [unlockPremiumPatch], plus the full PairIP
 * bypass: PairIP's VM is disabled, its captured string literals (1,339 across 32
 * holder classes) and virtualized lifecycle methods (20 stubs) are restored from
 * the genuine 1.628 build capture, and the signature/licence checks are
 * neutralized, so the re-signed APK runs without the Play-provisioned keystore
 * key or a mount overlay.
 *
 * Not available for MOUNT installs: there the genuine Play-signed APK stays
 * installed and [unlockPremiumPatch] must be used instead.
 */
@Suppress("unused")
val unlockPremiumSideloadPatch = bytecodePatch(
    name = "Unlock Premium (Sideload)",
    description = "Unlocks all premium features on a normal re-signed sideload (no root) " +
        "by disabling PairIP, restoring the 1,339 VM-relocated strings and the 20 " +
        "virtualized method stubs from the captured 1.628 build, and forcing the local " +
        "subscription access state to \"premium\". Not for root + mount installs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LYFTA)

    availability(requireSideload)

    execute {
        pairIpSideloadBypass()
        LocalAccessStateFingerprint.method.returnEarly("premium")
    }
}
