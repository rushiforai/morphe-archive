package com.nth.patches.wish.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.wish.fingerprints.BaseCHUserInfoIsVipFingerprint
import com.nth.patches.wish.fingerprints.GoogleHandleIsVipFingerprint
import com.nth.patches.wish.fingerprints.GoogleUserEntityGetUserTypeFingerprint
import com.nth.patches.wish.fingerprints.RevenueCatEntitlementInfoIsActiveFingerprint
import com.nth.patches.wish.fingerprints.RevenueCatEntitlementInfosGetActiveFingerprint
import com.nth.patches.wish.fingerprints.ServerUserBaseInfoGetExpirationTimeFingerprint
import com.nth.patches.wish.fingerprints.ServerUserBaseInfoGetServerUserTypeCodeFingerprint
import com.nth.patches.wish.fingerprints.ServerUserTypeGetCodeFingerprint
import com.nth.patches.wish.fingerprints.ServerUserTypeIsVipFingerprint
import com.nth.patches.wish.fingerprints.UserEntityGetUserTypeFingerprint
import com.nth.patches.wish.fingerprints.UserEntityIsVipFingerprint
import com.nth.patches.wish.shared.WishConstants.COMPATIBILITY_WISH

@Suppress("unused")
val wishPremiumPatch = patch(
    name = "Unlock Wish Permanent VIP",
    description = "Unlocks Permanent VIP features and bypasses free limits for Wish - Habit Tracker & Todo List. (Backup cloud is not work, Local backup is work well)",
    default = true
) {
    compatibleWith(COMPATIBILITY_WISH)

    execute {
        // 1. Core global VIP check: GoogleHandle.b() -> always return true
        GoogleHandleIsVipFingerprint.method.returnEarly(true)

        // 2. Local User entities: return VIP status and Permanent VIP type ("P")
        UserEntityIsVipFingerprint.method.returnEarly(true)
        UserEntityGetUserTypeFingerprint.method.returnEarly("P")
        GoogleUserEntityGetUserTypeFingerprint.method.returnEarly("P")

        // 3. ServerUserType & DTOs
        ServerUserTypeIsVipFingerprint.method.returnEarly(true)
        ServerUserTypeGetCodeFingerprint.method.returnEarly("P")
        BaseCHUserInfoIsVipFingerprint.method.returnEarly(true)
        ServerUserBaseInfoGetServerUserTypeCodeFingerprint.method.returnEarly("P")
        ServerUserBaseInfoGetExpirationTimeFingerprint.method.returnEarly(9999999999999L)

        // 4. RevenueCat SDK entitlements
        RevenueCatEntitlementInfoIsActiveFingerprint.method.returnEarly(true)

        // Force EntitlementInfos.getActive() to return all entitlements (this.all)
        RevenueCatEntitlementInfosGetActiveFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/revenuecat/purchases/EntitlementInfos;->all:Ljava/util/Map;
                return-object v0
            """.trimIndent()
        )
    }
}
