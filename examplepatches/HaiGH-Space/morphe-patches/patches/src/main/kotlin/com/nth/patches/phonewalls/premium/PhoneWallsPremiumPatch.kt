package com.nth.patches.phonewalls.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.phonewalls.shared.PhoneWallsConstants.COMPATIBILITY_PHONEWALLS
import com.nth.patches.shared.misc.pairip.licensecheck.removePairipProtectionPatch

@Suppress("unused")
val phoneWallsPremiumPatch = patch(
    name = "Unlock PhoneWalls Premium Lifetime",
    description = "Unlocks Lifetime Premium access at the root BillingEntitlementPrefs store, blocks server/billing resets, unlocks all wallpapers and depth styles, and removes PairIP protection in PhoneWalls.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PHONEWALLS)
    dependsOn(removePairipProtectionPatch)

    execute {
        // 1. Seed the single source of truth: SharedPreferences("BillingEntitlementPrefs", 0)
        //    All 45+ direct readers across AdManager, Brand Kit, FlipCardPicker, and Billing UI read from here.
        PhoneWallsBillingPrefsGetterFingerprint.method.addInstructions(
            0,
            """
                const-string t0, "BillingEntitlementPrefs"
                const/4 t1, 0x0
                invoke-virtual {p0, t0, t1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
                move-result-object t0
                invoke-interface {t0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object t1
                const-string t2, "isPurchased"
                const/4 t3, 0x1
                invoke-interface {t1, t2, t3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object t1
                const-string t2, "isSubscribed"
                const/4 t3, 0x0
                invoke-interface {t1, t2, t3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object t1
                const-string t2, "billing_last_known_premium"
                const/4 t3, 0x1
                invoke-interface {t1, t2, t3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object t1
                invoke-interface {t1}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                return-object t0
            """.trimIndent()
        )

        // 2. Block all root writers that can overwrite or clear BillingEntitlementPrefs back to false
        PhoneWallsConfirmEntitlementFingerprint.method.returnEarly()
        PhoneWallsFallbackEntitlementFingerprint.method.returnEarly()
        PhoneWallsApplySnapshotFingerprint.method.returnEarly()
        PhoneWallsClearEntitlementFingerprint.method.returnEarly()

        // 3. Always record billing_last_known_premium = true
        PhoneWallsUpdateLastKnownPremiumFingerprint.method.addInstructions(
            0,
            "const/4 p1, 0x1"
        )

        // 4. Keep Jahir Frames preferences manager pro check returning true as a safeguard
        PhoneWallsIsProFingerprint.method.returnEarly(true)

        // 5. Unlock Wallpaper & DepthStyle model badges / flags
        PhoneWallsWallpaperGetLockFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent()
        )
        PhoneWallsWallpaperGetWatchAdFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent()
        )
        PhoneWallsWallpaperGetDownloadableFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent()
        )
        PhoneWallsDepthStyleGetProFingerprint.method.returnEarly(false)
        PhoneWallsDepthStyleGetFreeAccessFingerprint.method.returnEarly(true)
        PhoneWallsDepthStyleGetWatchAdFingerprint.method.returnEarly(false)
    }
}
