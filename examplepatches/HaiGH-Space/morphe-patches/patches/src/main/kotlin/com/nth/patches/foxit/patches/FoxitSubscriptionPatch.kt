package com.nth.patches.foxit.patches

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.foxit.fingerprints.AppFoxitAccountIsFreeFingerprint
import com.nth.patches.foxit.fingerprints.AppFoxitAccountIsProFingerprint
import com.nth.patches.foxit.fingerprints.AppFoxitAccountIsSubscribedFingerprint
import com.nth.patches.foxit.fingerprints.UserInfoTagFingerprint
import com.nth.patches.foxit.shared.FoxitConstants.COMPATIBILITY_FOXIT

@Suppress("unused")
val foxitSubscriptionPatch = patch(
    name = "Unlock Foxit PDF Editor+",
    description = "Unlocks Foxit PDF Editor+ Pro features (AI is not include).",
    default = true
) {
    compatibleWith(COMPATIBILITY_FOXIT)

    execute {
        // 1. Force AppFoxitAccount.f2() to return true (isSubscribed / VIP active)
        AppFoxitAccountIsSubscribedFingerprint.method.returnEarly(true)

        // 2. Force AppFoxitAccount.q2() to return false (isFree -> false)
        AppFoxitAccountIsFreeFingerprint.method.returnEarly(false)

        // 3. Force AppFoxitAccount.s2() to return true (isPro -> true)
        AppFoxitAccountIsProFingerprint.method.returnEarly(true)

        // 4. Force y1.a.u() to return "VIP" instead of "Free"
        UserInfoTagFingerprint.method.returnEarly("VIP")
    }
}
