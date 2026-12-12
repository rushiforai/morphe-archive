package arpit.morphe.patches.stamina.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import arpit.morphe.patches.stamina.shared.Constants.COMPATIBILITY_STAMINA
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/**
 * Entitlement identifier configured in the app's RevenueCat dashboard.
 *
 * Runtime-pinned (not guessed): launching the genuine Play build on device
 * logs `[RC offerings] fetched { currentId: 'pro', allOfferingIds: ['pro'] }`
 * and the JS subscription helper derives `proExpires` from this entitlement,
 * so the entitlement gated by the app's own screens is `pro`.
 */
private const val PREMIUM_ENTITLEMENT = "pro"

/**
 * Product identifiers of the real `pro` offering, runtime-pinned from the same
 * genuine-app logcat capture:
 * `[RC offerings] current offering packages { offeringId: 'pro', productIds:
 * ['pro:pro-monthly', 'pro:pro-yearly'] }` (offering-prefixed package list).
 * Metadata only: the patch reports the entitlement as active, it does not
 * grant either product.
 */
private const val PREMIUM_PRODUCT_MONTHLY = "pro-monthly"
private const val PREMIUM_PRODUCT_YEARLY = "pro-yearly"

/** Name of the synthetic helper injected into the obfuscated map converter. */
private const val INJECT_HELPER = "morpheInjectPro"

/**
 * Builds `private static synthetic morpheInjectPro(java.util.Map)` on the
 * obfuscated `CustomerInfo -> Map` converter.
 *
 * The helper only touches `java.util.Map` / `java.util.HashMap` /
 * `java.util.Collection`; it does not construct `WritableNativeMap` /
 * `WritableNativeArray`. The map mutated here is converted by RevenueCat's own
 * bridge path — building native maps inside `getCustomerInfo(Promise)` hung
 * on device in the BeStronger v1 attempt (same RN shape).
 *
 * Shape written into `entitlements.active` and `entitlements.all` under the
 * `pro` key: `identifier`, `isActive`, `willRenew`, `isSandbox`,
 * `productIdentifier`, `store`, `periodType`, `ownershipType`,
 * `verification`, and a far-future `expirationDate`. Both offering products
 * are additionally added to `activeSubscriptions` and
 * `allPurchasedProductIdentifiers`, and to `subscriptionsByProductIdentifier`
 * when it is a Map, covering JS gates keyed on either the entitlement or the
 * subscription lists. Those collections are **copied and replaced** in the
 * top-level map, never mutated in place: on device (1.24.2) the converter's
 * subscription collections are read-only (`uf3`, a Kotlin read-only
 * collection) and an in-place `Collection.add` crashes with
 * `UnsupportedOperationException`.
 *
 * Registers (`.registers 12`, one parameter in `p0`):
 * - `v0` = fake entitlement info map (preserved for the whole helper)
 * - `v1`/`v2` = fetched objects/maps, then scratch
 * - `v3` = `instance-of` result / key scratch
 * - `v4`/`v5` = key/value scratch while building the fake map
 */
private fun buildInjectProHelper(classType: String): MutableMethod {
    val method = MutableMethod(
        ImmutableMethod(
            classType,
            INJECT_HELPER,
            listOf(ImmutableMethodParameter("Ljava/util/Map;", null, "customerInfo")),
            "V",
            AccessFlags.PRIVATE.value or
                AccessFlags.STATIC.value or
                AccessFlags.SYNTHETIC.value,
            null,
            null,
            MutableMethodImplementation(12),
        )
    )

    method.addInstructions(
        0,
        """
            new-instance v0, Ljava/util/HashMap;
            invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

            const-string v4, "identifier"
            const-string v5, "$PREMIUM_ENTITLEMENT"
            invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v4, "isActive"
            sget-object v5, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v4, "willRenew"
            sget-object v5, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v4, "isSandbox"
            sget-object v5, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v4, "productIdentifier"
            const-string v5, "$PREMIUM_PRODUCT_YEARLY"
            invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v4, "store"
            const-string v5, "PLAY_STORE"
            invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v4, "periodType"
            const-string v5, "NORMAL"
            invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v4, "ownershipType"
            const-string v5, "PURCHASED"
            invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v4, "verification"
            const-string v5, "VERIFIED"
            invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v4, "expirationDate"
            const-string v5, "2099-01-01T00:00:00Z"
            invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v1, "entitlements"
            invoke-interface {p0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v1

            instance-of v2, v1, Ljava/util/Map;
            if-eqz v2, :no_entitlements

            check-cast v1, Ljava/util/Map;

            const-string v2, "active"
            invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v2

            instance-of v3, v2, Ljava/util/Map;
            if-eqz v3, :no_active

            check-cast v2, Ljava/util/Map;
            const-string v3, "$PREMIUM_ENTITLEMENT"
            invoke-interface {v2, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            :no_active
            const-string v2, "all"
            invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v2

            instance-of v3, v2, Ljava/util/Map;
            if-eqz v3, :no_all

            check-cast v2, Ljava/util/Map;
            const-string v3, "$PREMIUM_ENTITLEMENT"
            invoke-interface {v2, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            :no_all
            :no_entitlements
            const-string v1, "activeSubscriptions"
            invoke-interface {p0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v1

            instance-of v2, v1, Ljava/util/Map;
            if-nez v2, :as_is_map_copy

            instance-of v2, v1, Ljava/util/Collection;
            if-eqz v2, :as_new_list

            new-instance v2, Ljava/util/ArrayList;
            invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V
            check-cast v1, Ljava/util/Collection;
            invoke-interface {v2, v1}, Ljava/util/Collection;->addAll(Ljava/util/Collection;)Z
            const-string v1, "$PREMIUM_PRODUCT_MONTHLY"
            invoke-interface {v2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
            const-string v1, "$PREMIUM_PRODUCT_YEARLY"
            invoke-interface {v2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
            const-string v1, "activeSubscriptions"
            invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            goto :no_active_subscriptions

            :as_is_map_copy
            new-instance v2, Ljava/util/HashMap;
            invoke-direct {v2, v1}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V
            const-string v1, "$PREMIUM_PRODUCT_MONTHLY"
            invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v1, "$PREMIUM_PRODUCT_YEARLY"
            invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v1, "activeSubscriptions"
            invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            goto :no_active_subscriptions

            :as_new_list
            new-instance v2, Ljava/util/ArrayList;
            invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V
            const-string v1, "$PREMIUM_PRODUCT_MONTHLY"
            invoke-interface {v2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
            const-string v1, "$PREMIUM_PRODUCT_YEARLY"
            invoke-interface {v2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
            const-string v1, "activeSubscriptions"
            invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            :no_active_subscriptions
            const-string v1, "allPurchasedProductIdentifiers"
            invoke-interface {p0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v1

            instance-of v2, v1, Ljava/util/Map;
            if-nez v2, :ap_is_map_copy

            instance-of v2, v1, Ljava/util/Collection;
            if-eqz v2, :ap_new_list

            new-instance v2, Ljava/util/ArrayList;
            invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V
            check-cast v1, Ljava/util/Collection;
            invoke-interface {v2, v1}, Ljava/util/Collection;->addAll(Ljava/util/Collection;)Z
            const-string v1, "$PREMIUM_PRODUCT_MONTHLY"
            invoke-interface {v2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
            const-string v1, "$PREMIUM_PRODUCT_YEARLY"
            invoke-interface {v2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
            const-string v1, "allPurchasedProductIdentifiers"
            invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            goto :no_all_purchased

            :ap_is_map_copy
            new-instance v2, Ljava/util/HashMap;
            invoke-direct {v2, v1}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V
            const-string v1, "$PREMIUM_PRODUCT_MONTHLY"
            invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v1, "$PREMIUM_PRODUCT_YEARLY"
            invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v1, "allPurchasedProductIdentifiers"
            invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            goto :no_all_purchased

            :ap_new_list
            new-instance v2, Ljava/util/ArrayList;
            invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V
            const-string v1, "$PREMIUM_PRODUCT_MONTHLY"
            invoke-interface {v2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
            const-string v1, "$PREMIUM_PRODUCT_YEARLY"
            invoke-interface {v2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
            const-string v1, "allPurchasedProductIdentifiers"
            invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            :no_all_purchased
            const-string v1, "subscriptionsByProductIdentifier"
            invoke-interface {p0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v1

            instance-of v2, v1, Ljava/util/Map;
            if-eqz v2, :no_subscriptions_by_product

            new-instance v2, Ljava/util/HashMap;
            invoke-direct {v2, v1}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V
            const-string v3, "$PREMIUM_PRODUCT_MONTHLY"
            invoke-interface {v2, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v3, "$PREMIUM_PRODUCT_YEARLY"
            invoke-interface {v2, v3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            const-string v1, "subscriptionsByProductIdentifier"
            invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            :no_subscriptions_by_product
            return-void
        """,
    )

    return method
}

/**
 * Unlocks Stamina Pro.
 *
 * Stamina is a React Native (Expo) app; its premium gate is computed in the
 * Hermes JS bundle from RevenueCat's `CustomerInfo` (`getCustomerInfo()`),
 * which funnels through the native bridge's obfuscated `CustomerInfo -> Map`
 * converter (`Lat0.invokeSuspend`, mode-1 branch). The app owns no premium
 * check in DEX, and Metro/Hermes cannot be patched from DEX — so the working
 * seam is the converter itself:
 *
 * 1. `morpheInjectPro(Map)` is added to the converter and called immediately
 *    before the mode-1 branch's `return-object` of the finished map (located
 *    durably via the `subscriptionsByProductIdentifier` string match followed
 *    by the `Llq6;->e0` map builder call — never via a raw index into this
 *    53-register mega-method). The helper adds an active `pro` entitlement to
 *    `entitlements.active`/`entitlements.all` and both `pro` products to the
 *    subscription collections. RevenueCat's own bridge conversion then
 *    produces the `WritableNativeMap` exactly as for a real entitlement, and
 *    because the fake is injected natively it survives Expo OTA JS updates
 *    (updated JS still trusts the native bridge result).
 * 2. `syncPurchases()` is no-opped so a Play Billing rejection on a re-signed
 *    build cannot fail the JS premium check before it reads `CustomerInfo`.
 *
 * `getCustomerInfo(Promise)` is deliberately not patched (native-map hang
 * precedent on the native modules thread), and no `EntitlementInfo.isActive`
 * forcing is attempted — those methods do not exist in this R8 build.
 *
 * Entitlement/product identifiers are runtime-pinned from the genuine app's
 * own logcat (`currentId: 'pro'`, `productIds: ['pro:pro-monthly',
 * 'pro:pro-yearly']`), not read from the Hermes string table (which contains
 * no `"premium"` literal and no isolable entitlement id).
 *
 * Deliberately left alone: RevenueCat's server-side entitlement and native
 * paywall UI read the real account state; any Stamina backend enforcement of
 * premium features is likewise unaffected — this patch only changes what the
 * app's JavaScript trusts locally. Purchase/restore flows are untouched, so
 * buying under a re-signed key still cannot complete.
 */
@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Stamina Pro",
    description = "Unlocks Stamina Pro by injecting an active `pro` RevenueCat entitlement " +
        "into the `CustomerInfo` map the React Native bridge already builds, and by " +
        "no-opping the purchase sync that can fail on a re-signed build. RevenueCat's " +
        "native paywall UI and the account's real server-side entitlement are left untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STAMINA)

    execute {
        val converterClass = StaminaCustomerInfoMapFingerprint.classDef
        val mapBuilder = StaminaCustomerInfoMapFingerprint.method
        val instructions = mapBuilder.instructions

        check(converterClass.methods.none { it.name == INJECT_HELPER }) {
            "Converter ${converterClass.type} already has a $INJECT_HELPER method; " +
                "refusing to add a duplicate (version-pinned 1.24.2 patch)."
        }

        // Anchor on the `subscriptionsByProductIdentifier` string (last
        // fingerprint filter, inside the mode-1 converter branch) and take the
        // first `return-object` after it. That is the finished CustomerInfo
        // map returned right after `Llq6;->e0([Lkotlin/Pair;)` builds it —
        // not the `Unit` return of switch case 0 further down the method.
        val subStringIndex = StaminaCustomerInfoMapFingerprint.instructionMatches.last().index
        val returnIndex = instructions.withIndex().firstOrNull { (index, instruction) ->
            index > subStringIndex && instruction.opcode == Opcode.RETURN_OBJECT
        }?.index
        check(returnIndex != null) {
            "No return-object found after the subscriptionsByProductIdentifier " +
                "string in ${converterClass.type}->invokeSuspend " +
                "(version-pinned 1.24.2 patch)."
        }
        val returnInstructionIndex: Int = returnIndex

        val hasMapBuilderCall = instructions
            .subList(subStringIndex, returnInstructionIndex)
            .any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference
                reference is MethodReference &&
                    reference.definingClass == "Llq6;" &&
                    reference.name == "e0"
            }
        check(hasMapBuilderCall) {
            "No Llq6;->e0([Lkotlin/Pair;) call between the " +
                "subscriptionsByProductIdentifier string and its return-object in " +
                "${converterClass.type}->invokeSuspend (version-pinned 1.24.2 patch)."
        }

        val returnRegister =
            mapBuilder.getInstruction<OneRegisterInstruction>(returnInstructionIndex).registerA
        check(returnRegister == 0) {
            "CustomerInfo map converter returns v$returnRegister at the anchored " +
                "return; expected v0, the finished map (version-pinned 1.24.2 patch)."
        }

        converterClass.methods.add(buildInjectProHelper(converterClass.type))

        mapBuilder.addInstructions(
            returnInstructionIndex,
            "invoke-static {v0}, ${converterClass.type}->$INJECT_HELPER(Ljava/util/Map;)V",
        )

        // `syncPurchases()` is `public` with no parameters; a bare `return-void`
        // keeps the JS `await Purchases.syncPurchases()` resolving immediately.
        RNPurchasesSyncPurchasesFingerprint.method.addInstructions(0, "return-void")
    }
}
