package app.template.patches.lumenate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_LUMENATE

/**
 * Unlocks Lumenate Premium (entitlement id `"unlocked"`) for version 7.4.0.
 *
 * Prefer first-party gates over rewriting RevenueCat:
 * 1. [IsSubscriberFingerprint] — `SubscriptionManager` always reports subscribed and
 *    persists the SharedPreferences offline fallback as premium.
 * 2. [SetFullAppAccessFingerprint] — every `setFullAppAccess` / listener write forces
 *    `Lumenate.t = true` (and updates LiveData observers).
 * 3. [ProcessedCustomerInfoSubscribedFingerprint] — `ProcessedCustomerInfo.subscribed`
 *    always returns true if any path still constructs a free-tier result.
 * 4. [PremiumLiveDataInitFingerprint] — initial LiveData value is true so UI does not
 *    briefly treat the user as free before callbacks.
 * 5. [LumenateOnCreateFingerprint] — set `Lumenate.t` at Application start so Activity
 *    snapshots (Guide Begin lock, favourite overlays) see premium immediately.
 * 6. UI belts: Guide Begin click, session-landing favourite lock wiring, unlock snackbar.
 *
 * Leaves Nova hardware, journey progression, account/network, and real Play Billing
 * purchase flows untouched except for the entitlement result used for access checks.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Lumenate Premium without a subscription.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LUMENATE)

    execute {
        // Always treat CustomerInfo as an active "unlocked" subscriber.
        // p0 = this (companion), p1 = CustomerInfo, p2 = SharedPreferences
        IsSubscriberFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                const-string v1, "unlocked"
                sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

                invoke-interface {p2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v3
                const-string v4, "errorRetrievalBoolean"
                invoke-interface {v3, v4, v0}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v3
                invoke-interface {v3}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V

                invoke-interface {p2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v3
                const-string v4, "errorRetrievalStatus"
                invoke-interface {v3, v4, v1}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v3
                invoke-interface {v3}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V

                invoke-interface {p2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v3
                const-string v4, "errorRetrievalRenewal"
                invoke-interface {v3, v4, v0}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v3
                invoke-interface {v3}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V

                new-instance v3, Lcom/lumenate/lumenate/subscription/o0;
                invoke-direct {v3, v0, v1, v2}, Lcom/lumenate/lumenate/subscription/o0;-><init>(ZLjava/lang/String;Ljava/lang/Boolean;)V
                return-object v3
            """,
        )

        // Force the boolean premium argument (p1) before the original body runs.
        SetFullAppAccessFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
            """,
        )

        ProcessedCustomerInfoSubscribedFingerprint.method.returnEarly(true)

        // new J(Boolean.TRUE) instead of Boolean.FALSE (7.4.0 uses lifecycle.J)
        PremiumLiveDataInitFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Landroidx/lifecycle/J;
                sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-direct {v0, v1}, Landroidx/lifecycle/J;-><init>(Ljava/lang/Object;)V
                return-object v0
            """,
        )

        // Eager premium flag before any Activity onCreate snapshots Lumenate.t.
        LumenateOnCreateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                sput-boolean v0, Lcom/lumenate/lumenate/Lumenate;->t:Z
            """,
        )

        // Guide Begin: always take the OpenAIFlow path (never Paywall).
        GuideBeginClickFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x1
            """,
        )

        // Free-tier favourite/download lock → wire premium handlers instead.
        SessionLandingLockFavoritesFingerprint.method.addInstructions(
            0,
            """
                invoke-direct {p0}, Lcom/lumenate/lumenate/landing/LandingActivity;->K1()V
                return-void
            """,
        )

        UnlockDownloadSnackbarFingerprint.method.returnEarly()
    }
}
