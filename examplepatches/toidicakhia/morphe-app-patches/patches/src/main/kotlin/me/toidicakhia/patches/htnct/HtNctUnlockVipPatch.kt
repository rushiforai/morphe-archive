package me.toidicakhia.patches.htnct

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY

private const val VIP_EXPIRY = "2099-12-31"

@Suppress("unused")
val htNctUnlockVipPatch = bytecodePatch(
    name = "Unlock VIP",
    description = "Unlocks paid VIP and base VIP features and reports a far-future VIP expiry.",
    default = true
) {
    compatibleWith(HTNCT_COMPATIBILITY)

    execute {
        // Premium gates read these f90 flags on every VIP check.
        HtNctVipBaseFlagFingerprint.matchSingle().method.returnEarly(true)
        HtNctVipPayFlagFingerprint.matchSingle().method.returnEarly(true)
        HtNctVipOverallFlagFingerprint.matchSingle().method.returnEarly(true)
        HtNctVipExpiryFingerprint.matchSingle().method.returnEarly(VIP_EXPIRY)

        // UserObject getters feed n06's preference sync and account UI. Keep
        // the in-memory user flags and expiry strings consistent with f90.
        listOf(
            HtNctUserVipGetIsVipFingerprint,
            HtNctUserVipGetIsVipAliasFingerprint,
            HtNctUserVipGetIsBaseVipFingerprint,
            HtNctUserVipGetIsBaseVipAliasFingerprint,
            HtNctUserVipGetIsPayVipFingerprint,
            HtNctUserVipGetIsPayVipAliasFingerprint
        ).forEach { fingerprint ->
            fingerprint.matchSingle().method.returnEarly(true)
        }

        listOf(
            HtNctUserVipExpireFingerprint,
            HtNctUserVipExpireAliasFingerprint,
            HtNctUserBaseVipTimeFingerprint,
            HtNctUserBaseVipTimeAliasFingerprint,
            HtNctUserPayVipTimeFingerprint,
            HtNctUserPayVipTimeAliasFingerprint,
            HtNctUserVipExpireEffectiveFingerprint
        ).forEach { fingerprint ->
            fingerprint.matchSingle().method.returnEarly(VIP_EXPIRY)
        }
    }
}
