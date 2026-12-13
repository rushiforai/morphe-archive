package app.rimixyz.patches.sleepcycle

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_SLEEPCYCLE
import app.rimixyz.patches.shared.verifyTarget

/**
 * Unlocks the local premium state checked by Sleep Cycle 4.26.48.
 *
 * The account arbiter (Lp4;, "Account") decides premium from the persisted
 * package (SleepSecurePackage, or the PREMIUM_PACKAGE_OVERRIDE debug value)
 * and from the feature sets synced from the server (AccessRights /
 * AccessRightsRich). Because the server sync (SyncManager.X) rewrites those
 * preferences on every sync, the patch forces the local getters instead of
 * fabricating a purchase: the premium arbiter always reports premium, the
 * rich and set-based feature checks always grant access, and the free-user
 * check always reports false. The real purchase and receipt-upload flow
 * stays untouched; no purchase token or receipt is fabricated. There is no
 * PairIP in this build (no pairip classes, no libpairipcore.so), so the
 * re-signed APK needs no license bypass.
 *
 * Static evidence on the exact 4.26.48 base.apk: getter bodies, the sync
 * setter (package_id, features, features_rich, trial), preference keys, and
 * caller traces (17 nodes for the arbiter, 41 references for the rich
 * check). Not yet verified on a real device: starts on the dev branch.
 */
@Suppress("unused")
val unlockPremiumInSleepCyclePatch = patch(
    name = "Unlock premium",
    description = "Unlocks all premium features locally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SLEEPCYCLE)

    execute {
        verifyTarget(COMPATIBILITY_SLEEPCYCLE)

        // Premium arbiter: always report a premium package.
        PremiumArbiterFingerprint.method.returnEarly(true)

        // Rich feature check over the synced rich access list.
        RichAccessFingerprint.method.returnEarly(true)

        // Set-based feature check (server set, receipt accesses, trial package).
        FeatureSetFingerprint.method.returnEarly(true)

        // Free-user UI paths stay hidden.
        FreeUserFingerprint.method.returnEarly(false)
    }
}
