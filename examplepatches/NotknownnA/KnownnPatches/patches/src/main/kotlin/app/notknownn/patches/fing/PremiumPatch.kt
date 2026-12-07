package app.notknownn.patches.fing

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.notknownn.patches.fing.Constants.COMPATIBILITY_FING

@Suppress("unused")
val fingPremiumPatch = patch(
    name = "Enable premium",
    description = "Unlocks premium tools and removes the scan limit.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FING)

    execute {
        // jk/a.h(I)Z - master per-feature gate. Prepending the return short-circuits every
        // branch and covers i() plus the direct h() callers (sl/a, sl/c, ServiceActivity.b1).
        FeaturePermissionFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // jk/a.d()Lrk/n; - report the local tier as PREMIUM (rk/n.c).
        PremiumTierFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lrk/n;->c:Lrk/n;
                return-object v0
            """
        )

        // jk/a.g(II)J - scan-credit/limit value. Returns 0x8ac (2220) rather than Long.MAX_VALUE:
        // the timeline max_days consumer does long-to-int, which would truncate MAX to about a day.
        ScanCreditLimitFingerprint.method.addInstructions(
            0,
            """
                const-wide/16 v0, 0x8ac
                return-wide v0
            """
        )

        // an/b0.f()Z - local GMS purchase entitlement check.
        GmsPremiumFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // ServiceActivity.V0()Z - direct premium checks (scan-credit increment skip and paywall).
        PremiumAccessorFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
    }
}
