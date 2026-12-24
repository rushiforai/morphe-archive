package arpit.morphe.patches.tracked.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.addInstructionsAtControlFlowLabel
import arpit.morphe.patches.tracked.shared.Constants.COMPATIBILITY_TRACKED

/** RevenueCat entitlement identifier configured for Tracked Pro. */
private const val PRO_ENTITLEMENT = "Pro"

/** Play Store product id reported as the source of the active entitlement. */
private const val PRO_PRODUCT_ID = "com.tracked.mobile.subscription.pro.annual.v5.11999"

/** Far-future expiry so no surface renders the synthetic entitlement as lapsed. */
private const val EXPIRATION_DATE = "2099-12-31T23:59:59.000Z"

/**
 * Unlocks Tracked Pro.
 *
 * Tracked is a React Native app: premium gating is JavaScript in its Hermes v99 bundle,
 * and the Android Java layer only contains the RevenueCat React Native bridge (the
 * native `purchases-android` / `hybrid-common` classes are R8-renamed). The JS tier
 * resolver reads the `CustomerInfo` map produced by the hybrid-common converter matched
 * by [CustomerInfoToJsMapFingerprint]:
 *
 * - `getRevenueCatTier()` returns `'pro'` as soon as
 *   `customerInfo.entitlements.active` contains a `Pro` (or `pro`) key;
 * - `mergeProEntitlementTier()` / `resolveSubscriptionTier()` keep at least that tier
 *   even when the server `pro-entitlement` payload is empty, because the server tier only
 *   ever raises the result;
 * - `hasActiveStoreProEntitlement()` / `usePaywallOfferings` / `AlreadyActive` read the
 *   same active map entry, including its `expirationDate` and `willRenew` fields;
 * - `getCachedProStatus()` / `isProSubscriptionActive()` / `getVerifiedProStatus()` and
 *   every component comparing the tier string to `'pro'` / `'pro_plus'` follow.
 *
 * The patch injects a synthetic active `Pro` entry into the real active
 * `LinkedHashMap` right before the method builds the `Kotlin.Pair("active", activeMap)`
 * entry. The original loops and the real customer's entries are left untouched, so
 * existing entitlements still merge in.
 *
 * The injected map mirrors the field shape produced by the native entitlement mapper
 * `Lb6n;->m(Lq07;)Ljava/util/Map;` (`smali/classes2/b6n.smali:15137`):
 * `identifier`, `isActive`, `willRenew`, `periodType`, `expirationDate`, `store`,
 * `productIdentifier`, `isSandbox`. `AlreadyActive` renders `expirationDate` and
 * `willRenew`; the JS tier readers only check key presence.
 *
 * Register layout at the injection point (`:cond_96`, before the `new-instance
 * Lkotlin/Pair;` at `fdm.smali:5199`) is verified against 8.6.3:
 * - `v12` holds the active `LinkedHashMap`;
 * - `v13` is next written at `fdm.smali:5364`, `v14` at `:5388` and `v15` is the high
 *   half of the `v14/v15` wide pair written at `:5422`, so all three are dead here.
 *
 * Deliberately not patched: `entitlements.all`, `activeSubscriptions`, the account's
 * real RevenueCat state, Play Billing / purchase / restore flows, and the native
 * paywall/customer-center surfaces. The backend still holds a non-paying account, so
 * server-authorised features (AI quotas, meal-photo results, coaching/roadmap/training
 * group entitlements, server receipt checks) are unchanged.
 *
 * Requires the `Disable PairIP license check` patch to launch on a re-signed build; this
 * patch itself is independent of it and does not depend on it.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Tracked Pro by reporting an active `Pro` RevenueCat " +
        "entitlement to the app's JavaScript layer, unlocking the paid UI and client-side " +
        "pro feature gates. Limitation: the account's real server-side entitlement, " +
        "Play Billing, RevenueCat's native paywall and server-validated features " +
        "(such as AI features and meal-photo results) remain unchanged and may still " +
        "require a paid subscription. Requires the PairIP patch to launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRACKED)

    execute {
        val mapper = CustomerInfoToJsMapFingerprint.method

        // Second filter is the `const-string "active"` instruction whose preceding
        // `new-instance v10, Lkotlin/Pair;` wraps v12 as the active map.
        val activeIndex = CustomerInfoToJsMapFingerprint.instructionMatches[1].index

        // 8.6.3 declares `.registers 56`; the injected block writes v13 (synthetic entry
        // map), v14 (key) and v15 (value) while reading v12 (active map). Fail loudly
        // instead of emitting invalid smali if a future build shrinks the frame.
        val registerCount = mapper.implementation?.registerCount ?: 0
        check(registerCount >= 16 && activeIndex >= 1) {
            "CustomerInfo -> Map converter does not match the 8.6.3 layout " +
                "(registers=$registerCount, activeIndex=$activeIndex)."
        }

        // The `:cond_96` branch target sits on the `new-instance v10, Lkotlin/Pair;`
        // instruction at `activeIndex - 1`. Inserting at the control-flow label keeps
        // the branch target on the injected block, so the empty-entitlement path (the
        // free account walking `if-eqz` to `:cond_96`) executes the injection too.
        mapper.addInstructionsAtControlFlowLabel(
            activeIndex - 1,
            """
                new-instance v13, Ljava/util/LinkedHashMap;
                invoke-direct {v13}, Ljava/util/LinkedHashMap;-><init>()V

                const-string v14, "identifier"
                const-string v15, "$PRO_ENTITLEMENT"
                invoke-interface {v13, v14, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v14, "isActive"
                sget-object v15, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {v13, v14, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v14, "willRenew"
                sget-object v15, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {v13, v14, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v14, "periodType"
                const-string v15, "NORMAL"
                invoke-interface {v13, v14, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v14, "expirationDate"
                const-string v15, "$EXPIRATION_DATE"
                invoke-interface {v13, v14, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v14, "store"
                const-string v15, "PLAY_STORE"
                invoke-interface {v13, v14, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v14, "productIdentifier"
                const-string v15, "$PRO_PRODUCT_ID"
                invoke-interface {v13, v14, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v14, "isSandbox"
                sget-object v15, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-interface {v13, v14, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v14, "$PRO_ENTITLEMENT"
                invoke-interface {v12, v14, v13}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            """.trimIndent(),
        )
    }
}
