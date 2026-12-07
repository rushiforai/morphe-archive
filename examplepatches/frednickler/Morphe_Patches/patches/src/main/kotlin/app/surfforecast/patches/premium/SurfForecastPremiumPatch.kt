package app.surfforecast.patches.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.cloneMutable
import app.shared.extractNativeLibsPatch
import app.surfforecast.patches.shared.Constants.COMPATIBILITY_SURF_FORECAST

/**
 * **Surf-Forecast — Pro & Ad-Free Unlock (`com.snowfore.surfforecast.com` v3.0.2)**
 *
 * Swellnet is built on React Native (Hermes bytecode) and checks in-app subscription entitlements
 * via RevenueCat (`react-native-purchases` 10.5.0 -> `RNPurchasesModule` -> `CommonKt` -> `CustomerInfoFactory`).
 * This patch intercepts all three Java/Kotlin layers of the RevenueCat stack:
 *
 * 1. **Core JSON Layer (`CustomerInfoFactory`)**:
 *    Ensures `request_date`, `subscriber.first_seen`, `subscriber.original_app_user_id`,
 *    `subscriber.non_subscriptions`, `subscriber.entitlements`, and `subscriber.subscriptions`
 *    are all populated with active `"Swellnet Pro"` / `"swellnet_pro"` entitlements expiring
 *    in `2099-01-01T00:00:00Z` before `CustomerInfoFactory` parses them.
 * 2. **Hybrid Common Layer (`CommonKt`)**:
 *    Short-circuits `getCustomerInfo`, `restorePurchases`, `logIn` (returning `{customerInfo, created}`),
 *    `logOut`, `syncPurchases`, `getOfferings`, `syncAttributesAndOfferingsIfNeeded`,
 *    `getCurrentOfferingForPlacement`, `canMakePayments`, `purchasePackage`, `purchaseProduct`,
 *    and `purchaseSubscriptionOption`.
 * 3. **React Native Module Layer (`RNPurchasesModule`)**:
 *    Converts synthesized Java `HashMap` payloads into React Native `WritableMap` using
 *    RevenueCat's own `RNPurchasesConverters.convertMapToWriteableMap(...)` (matching
 *    `RNPurchasesModule.java`) and resolves JS `Promise`s directly on `getCustomerInfo`,
 *    `restorePurchases`, `syncPurchasesForResult`, `logIn`, `logOut`, `getOfferings`,
 *    `getCurrentOfferingForPlacement`, `purchasePackage`, `purchaseProduct`, and
 *    `purchaseSubscriptionOption`.
 *
 * See `apps/surfforecast/README.md` for architecture notes and version-update instructions.
 */
@Suppress("unused")
val surfForecastPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Surf-Forecast Pro features (12-day & hourly forecasts, unlimited breaks, alerts) and removes ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SURF_FORECAST)

    dependsOn(extractNativeLibsPatch)

    execute {
        // -------------------------------------------------------------------
        // Layer 1: CustomerInfoFactory JSON mutation
        // -------------------------------------------------------------------
        CustomerInfoFactoryBuildFingerprint.method.addInstructionsWithLabels(
            0,
            """
            move-object/from16 v2, p1
            ${buildCustomerInfoJsonMutationSmali("v2")}
            """.trimIndent()
        )

        BuildHttpResultFingerprint.method.addInstructionsWithLabels(
            0,
            """
            invoke-virtual {p1}, Lcom/revenuecat/purchases/common/networking/HTTPResult;->getBody()Lorg/json/JSONObject;
            move-result-object v2
            ${buildCustomerInfoJsonMutationSmali("v2")}
            """.trimIndent()
        )

        // -------------------------------------------------------------------
        // Layer 2: CommonKt static bridge overrides
        // -------------------------------------------------------------------
        patchExpandedMethod(GetCustomerInfoBridgeFingerprint) { buildFakeCustomerInfoOnResultSmali("p0") }
        patchExpandedMethod(RestorePurchasesBridgeFingerprint) { buildFakeCustomerInfoOnResultSmali("p0") }
        patchExpandedMethod(LogInBridgeFingerprint) { buildFakeLogInOnResultSmali("p1") }
        patchExpandedMethod(LogOutBridgeFingerprint) { buildFakeCustomerInfoOnResultSmali("p0") }
        patchExpandedMethod(SyncPurchasesBridgeFingerprint) { buildFakeCustomerInfoOnResultSmali("p0") }

        patchExpandedMethod(GetOfferingsBridgeFingerprint) { buildFakeOfferingsOnResultSmali("p0") }
        patchExpandedMethod(SyncAttributesBridgeFingerprint) { buildFakeOfferingsOnResultSmali("p0") }
        patchExpandedMethod(GetCurrentOfferingForPlacementBridgeFingerprint) {
            buildFakeCurrentOfferingForPlacementSmali("p1")
        }

        patchExpandedMethod(CanMakePaymentsBridgeFingerprint) {
            """
            sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            move-object/from16 v1, p2
            invoke-interface {v1, v0}, Lcom/revenuecat/purchases/hybridcommon/OnResultAny;->onReceived(Ljava/lang/Object;)V
            return-void
            """.trimIndent()
        }

        // Static methods: parameter registers start at p0, so the last parameter (OnResult) is p{size - 1}.
        patchExpandedMethod(PurchasePackageBridgeFingerprint) { method ->
            buildFakePurchaseResultOnResultSmali("p${method.parameters.size - 1}")
        }
        patchExpandedMethod(PurchaseProductBridgeFingerprint) { method ->
            buildFakePurchaseResultOnResultSmali("p${method.parameters.size - 1}")
        }
        patchExpandedMethod(PurchaseSubscriptionOptionBridgeFingerprint) { method ->
            buildFakePurchaseResultOnResultSmali("p${method.parameters.size - 1}")
        }

        // -------------------------------------------------------------------
        // Layer 3: RNPurchasesModule direct React Native Promise resolution
        // Instance methods: p0 = `this`, so the trailing Promise parameter is p{size}.
        // -------------------------------------------------------------------
        patchExpandedMethod(RNPurchasesGetCustomerInfoFingerprint, logMatch = true) { method ->
            buildFakePromiseCustomerInfoSmali("p${method.parameters.size}")
        }
        patchExpandedMethod(RNPurchasesRestorePurchasesFingerprint, logMatch = true) { method ->
            buildFakePromiseCustomerInfoSmali("p${method.parameters.size}")
        }
        patchExpandedMethod(RNPurchasesSyncPurchasesForResultFingerprint, logMatch = true) { method ->
            buildFakePromiseCustomerInfoSmali("p${method.parameters.size}")
        }
        patchExpandedMethod(RNPurchasesLogOutFingerprint, logMatch = true) { method ->
            buildFakePromiseCustomerInfoSmali("p${method.parameters.size}")
        }
        patchExpandedMethod(RNPurchasesLogInFingerprint, logMatch = true) { method ->
            buildFakePromiseLogInSmali("p${method.parameters.size}")
        }
        patchExpandedMethod(RNPurchasesGetOfferingsFingerprint, logMatch = true) { method ->
            buildFakePromiseOfferingsSmali("p${method.parameters.size}")
        }
        patchExpandedMethod(RNPurchasesGetCurrentOfferingForPlacementFingerprint, logMatch = true) { method ->
            buildFakePromiseCurrentOfferingSmali("p${method.parameters.size}")
        }
        patchExpandedMethod(RNPurchasesPurchasePackageFingerprint, logMatch = true) { method ->
            buildFakePromisePurchaseResultSmali("p${method.parameters.size}")
        }
        patchExpandedMethod(RNPurchasesPurchaseProductFingerprint, logMatch = true) { method ->
            buildFakePromisePurchaseResultSmali("p${method.parameters.size}")
        }
        patchExpandedMethod(RNPurchasesPurchaseSubscriptionOptionFingerprint, logMatch = true) { method ->
            buildFakePromisePurchaseResultSmali("p${method.parameters.size}")
        }
    }
}

// ---------------------------------------------------------------------------
// Constants & Smali Payload Builders
// ---------------------------------------------------------------------------

private const val PRIMARY_ENTITLEMENT = "membership"
private const val PRODUCT_ID = "surf_pro_annual"
private const val PREPAID_PRODUCT_ID = "surf_pro_monthly"
private const val TX_ID = "surfforecast_tx_001"
private const val PURCHASE_ISO = "2024-01-01T00:00:00Z"
private const val PURCHASE_MILLIS = "1704067200000.0"
private const val EXPIRATION_ISO = "2099-01-01T00:00:00Z"
private const val EXPIRATION_MILLIS = "4070908800000.0"

/**
 * Entitlement keys populated across `entitlements.all` and `entitlements.active`.
 * Surf-Forecast's `toMembershipStatus` checks `customerInfo.entitlements.active["membership"]`.
 */
private val ENTITLEMENT_ALIASES = listOf(
    "membership",
    "surf_pro",
    "pro",
)

/**
 * Valid Swellnet product identifiers matching `_getFormattedInAppPurchases` parser format:
 * `<brand>_<plan>_<price>_<period>` where `<plan> == "pro"` and `<period> in {1w,1m,2m,3m,6m,1y}`.
 */
private val SUBSCRIPTION_ALIASES = listOf(
    PRODUCT_ID,
)

/**
 * Clones a matched method with +12 scratch local registers (`v0..v11`), replaces it in its
 * defining class, and prepends the Smali instructions returned by [smaliProvider].
 */
private fun BytecodePatchContext.patchExpandedMethod(
    fingerprint: Fingerprint,
    additionalRegisters: Int = 12,
    logMatch: Boolean = false,
    smaliProvider: (com.android.tools.smali.dexlib2.iface.Method) -> String,
) {
    val original = fingerprint.method
    if (logMatch) {
        println(
            "[Surf-Forecast] Matched ${original.definingClass}#${original.name} " +
                "(params=${original.parameters.size})"
        )
    }
    val expanded = original.cloneMutable(additionalRegisters = additionalRegisters)
    fingerprint.classDef.methods.apply {
        remove(original)
        add(expanded)
    }
    expanded.addInstructionsWithLabels(0, smaliProvider(original))
}

/**
 * Generates Smali that mutates a `org.json.JSONObject` held in [bodyReg] in place,
 * ensuring all required `CustomerInfoFactory` keys (`request_date`, `subscriber.first_seen`,
 * `subscriber.non_subscriptions`, `subscriber.entitlements`, `subscriber.subscriptions`) exist.
 */
private fun buildCustomerInfoJsonMutationSmali(bodyReg: String): String = """
    if-eqz $bodyReg, :morphe_skip

    # Ensure root "request_date" exists (CustomerInfoFactory.buildCustomerInfo requires it)
    const-string v0, "request_date"
    invoke-virtual {$bodyReg, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
    move-result v1
    if-nez v1, :morphe_has_req_date
    const-string v1, "$PURCHASE_ISO"
    invoke-virtual {$bodyReg, v0, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    :morphe_has_req_date
    # Ensure root "subscriber" JSONObject exists
    const-string v0, "subscriber"
    invoke-virtual {$bodyReg, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v0
    if-nez v0, :morphe_has_sub_root

    new-instance v0, Lorg/json/JSONObject;
    invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
    const-string v3, "subscriber"
    invoke-virtual {$bodyReg, v3, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    :morphe_has_sub_root
    # Ensure subscriber.first_seen exists
    const-string v3, "first_seen"
    invoke-virtual {v0, v3}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
    move-result v1
    if-nez v1, :morphe_has_first_seen
    const-string v1, "$PURCHASE_ISO"
    invoke-virtual {v0, v3, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    :morphe_has_first_seen
    # Ensure subscriber.original_app_user_id exists
    const-string v3, "original_app_user_id"
    invoke-virtual {v0, v3}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
    move-result v1
    if-nez v1, :morphe_has_orig_uid
    const-string v1, "swellnet_user"
    invoke-virtual {v0, v3, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    :morphe_has_orig_uid
    # Ensure subscriber.non_subscriptions exists (CustomerInfoFactory calls getJSONObject("non_subscriptions"))
    const-string v3, "non_subscriptions"
    invoke-virtual {v0, v3}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v1
    if-nez v1, :morphe_has_non_subs
    new-instance v1, Lorg/json/JSONObject;
    invoke-direct {v1}, Lorg/json/JSONObject;-><init>()V
    invoke-virtual {v0, v3, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    :morphe_has_non_subs
    const-string v3, "is_sandbox"
    const/4 v1, 0x0
    invoke-virtual {v0, v3, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    # Ensure subscriber.entitlements exists and populate active entitlement aliases
    const-string v3, "entitlements"
    invoke-virtual {v0, v3}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v3
    if-nez v3, :morphe_has_ent

    new-instance v3, Lorg/json/JSONObject;
    invoke-direct {v3}, Lorg/json/JSONObject;-><init>()V
    const-string v4, "entitlements"
    invoke-virtual {v0, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    :morphe_has_ent
    new-instance v4, Lorg/json/JSONObject;
    invoke-direct {v4}, Lorg/json/JSONObject;-><init>()V

    const-string v5, "expires_date"
    const-string v1, "$EXPIRATION_ISO"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "product_identifier"
    const-string v1, "$PRODUCT_ID"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "purchase_date"
    const-string v1, "$PURCHASE_ISO"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "$PRIMARY_ENTITLEMENT"
    invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "surf_pro"
    invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "pro"
    invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "premium"
    invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    # Ensure subscriber.subscriptions exists and populate swellnet_pro_yearly entry
    const-string v3, "subscriptions"
    invoke-virtual {v0, v3}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
    move-result-object v3
    if-nez v3, :morphe_has_sub

    new-instance v3, Lorg/json/JSONObject;
    invoke-direct {v3}, Lorg/json/JSONObject;-><init>()V
    const-string v4, "subscriptions"
    invoke-virtual {v0, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    :morphe_has_sub
    new-instance v4, Lorg/json/JSONObject;
    invoke-direct {v4}, Lorg/json/JSONObject;-><init>()V

    const-string v5, "expires_date"
    const-string v1, "$EXPIRATION_ISO"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "purchase_date"
    const-string v1, "$PURCHASE_ISO"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "original_purchase_date"
    const-string v1, "$PURCHASE_ISO"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "store"
    const-string v1, "play_store"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "ownership_type"
    const-string v1, "PURCHASED"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "period_type"
    const-string v1, "normal"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "store_transaction_id"
    const-string v1, "$TX_ID"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "product_plan_identifier"
    const-string v1, "$PRODUCT_ID"
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "is_sandbox"
    const/4 v1, 0x0
    invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    const-string v5, "$PRODUCT_ID"
    invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    const-string v5, "$PREPAID_PRODUCT_ID"
    invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    # Ensure root active_entitlements JSONArray contains "Swellnet Pro" and "pro"
    const-string v3, "active_entitlements"
    invoke-virtual {$bodyReg, v3}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;
    move-result-object v3
    if-nez v3, :morphe_has_active

    new-instance v3, Lorg/json/JSONArray;
    invoke-direct {v3}, Lorg/json/JSONArray;-><init>()V
    const-string v4, "active_entitlements"
    invoke-virtual {$bodyReg, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    :morphe_has_active
    const-string v4, "$PRIMARY_ENTITLEMENT"
    invoke-virtual {v3, v4}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    const-string v4, "pro"
    invoke-virtual {v3, v4}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    :morphe_skip
    nop
""".trimIndent()

/**
 * Generates shared Smali constructing a full RevenueCat `CustomerInfo` `HashMap` in register `v5`,
 * matching all 20 keys produced by `CustomerInfoMapperKt.map(CustomerInfo)` and all 20 keys
 * produced by `EntitlementInfoMapperKt.map(EntitlementInfo)`.
 *
 * Uses local registers `v0..v9` (requires >= 10 local registers).
 */
private fun buildCustomerInfoMapInV5Smali(): String {
    val entPuts = ENTITLEMENT_ALIASES.joinToString("\n\n") { key ->
        """
        const-string v0, "$key"
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        """.trimIndent()
    }

    val subAdds = SUBSCRIPTION_ALIASES.joinToString("\n\n") { key ->
        """
        const-string v0, "$key"
        invoke-virtual {v4, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        """.trimIndent()
    }

    val subMapPuts = SUBSCRIPTION_ALIASES.joinToString("\n\n") { key ->
        """
        const-string v0, "$key"
        invoke-virtual {v6, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        """.trimIndent()
    }

    val expDatePuts = SUBSCRIPTION_ALIASES.joinToString("\n") { key ->
        """
        const-string v0, "$key"
        invoke-virtual {v9, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        """.trimIndent()
    }

    return """
        # 1. Single EntitlementInfo map (v1) matching EntitlementInfoMapperKt.map
        new-instance v1, Ljava/util/HashMap;
        invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

        const-string v0, "identifier"
        const-string v2, "$PRIMARY_ENTITLEMENT"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "isActive"
        sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "willRenew"
        sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "periodType"
        const-string v2, "NORMAL"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "latestPurchaseDate"
        const-string v2, "$PURCHASE_ISO"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "latestPurchaseDateMillis"
        const-wide v10, $PURCHASE_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v2
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "originalPurchaseDate"
        const-string v2, "$PURCHASE_ISO"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "originalPurchaseDateMillis"
        const-wide v10, $PURCHASE_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v2
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "expirationDate"
        const-string v2, "$EXPIRATION_ISO"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "expirationDateMillis"
        const-wide v10, $EXPIRATION_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v2
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "store"
        const-string v2, "PLAY_STORE"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "productIdentifier"
        const-string v2, "$PRODUCT_ID"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "productPlanIdentifier"
        const-string v2, "$PRODUCT_ID"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "isSandbox"
        sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "unsubscribeDetectedAt"
        const/4 v2, 0x0
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "unsubscribeDetectedAtMillis"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "billingIssueDetectedAt"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "billingIssueDetectedAtMillis"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "ownershipType"
        const-string v2, "PURCHASED"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "verification"
        const-string v2, "VERIFIED"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        # 2. Entitlements lookup map (v2) populated with all common alias keys
        new-instance v2, Ljava/util/HashMap;
        invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

        $entPuts

        # 3. EntitlementInfos wrapper (v3) with both "all" and "active"
        new-instance v3, Ljava/util/HashMap;
        invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

        const-string v0, "all"
        invoke-virtual {v3, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "active"
        invoke-virtual {v3, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "verification"
        const-string v2, "VERIFIED"
        invoke-virtual {v3, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        # 4. Active subscription identifier list (v4)
        new-instance v4, Ljava/util/ArrayList;
        invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

        $subAdds

        # 5. SubscriptionInfo detail map (v2)
        new-instance v2, Ljava/util/HashMap;
        invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

        const-string v0, "productIdentifier"
        const-string v1, "$PRODUCT_ID"
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "purchaseDate"
        const-string v1, "$PURCHASE_ISO"
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "purchaseDateMillis"
        const-wide v10, $PURCHASE_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v1
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "originalPurchaseDate"
        const-string v1, "$PURCHASE_ISO"
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "originalPurchaseDateMillis"
        const-wide v10, $PURCHASE_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v1
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "expirationDate"
        const-string v1, "$EXPIRATION_ISO"
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "expirationDateMillis"
        const-wide v10, $EXPIRATION_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v1
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "store"
        const-string v1, "PLAY_STORE"
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "isSandbox"
        sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "ownershipType"
        const-string v1, "PURCHASED"
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "periodType"
        const-string v1, "NORMAL"
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "storeTransactionId"
        const-string v1, "$TX_ID"
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        # 6. subscriptionsByProductIdentifier map (v6)
        new-instance v6, Ljava/util/HashMap;
        invoke-direct {v6}, Ljava/util/HashMap;-><init>()V

        $subMapPuts

        # 7. Root CustomerInfo map (v5) matching all 20 keys from CustomerInfoMapperKt.map
        new-instance v5, Ljava/util/HashMap;
        invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

        const-string v0, "entitlements"
        invoke-virtual {v5, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "activeSubscriptions"
        invoke-virtual {v5, v0, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "allPurchasedProductIdentifiers"
        invoke-virtual {v5, v0, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "subscriptionsByProductIdentifier"
        invoke-virtual {v5, v0, v6}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "latestExpirationDate"
        const-string v1, "$EXPIRATION_ISO"
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "latestExpirationDateMillis"
        const-wide v10, $EXPIRATION_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v1
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "firstSeen"
        const-string v1, "$PURCHASE_ISO"
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "firstSeenMillis"
        const-wide v10, $PURCHASE_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v1
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "originalAppUserId"
        const-string v1, "swellnet_user"
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "requestDate"
        const-string v1, "$PURCHASE_ISO"
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "requestDateMillis"
        const-wide v10, $PURCHASE_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v1
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "originalApplicationVersion"
        const/4 v1, 0x0
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "managementURL"
        const-string v1, "https://swellnet.com"
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "originalPurchaseDate"
        const-string v1, "$PURCHASE_ISO"
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "originalPurchaseDateMillis"
        const-wide v10, $PURCHASE_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v1
        invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        # allExpirationDates / allExpirationDatesMillis
        new-instance v9, Ljava/util/HashMap;
        invoke-direct {v9}, Ljava/util/HashMap;-><init>()V
        const-string v1, "$EXPIRATION_ISO"
        $expDatePuts
        const-string v0, "allExpirationDates"
        invoke-virtual {v5, v0, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        new-instance v9, Ljava/util/HashMap;
        invoke-direct {v9}, Ljava/util/HashMap;-><init>()V
        const-wide v10, $EXPIRATION_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v1
        $expDatePuts
        const-string v0, "allExpirationDatesMillis"
        invoke-virtual {v5, v0, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        # allPurchaseDates / allPurchaseDatesMillis
        new-instance v9, Ljava/util/HashMap;
        invoke-direct {v9}, Ljava/util/HashMap;-><init>()V
        const-string v1, "$PURCHASE_ISO"
        $expDatePuts
        const-string v0, "allPurchaseDates"
        invoke-virtual {v5, v0, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        new-instance v9, Ljava/util/HashMap;
        invoke-direct {v9}, Ljava/util/HashMap;-><init>()V
        const-wide v10, $PURCHASE_MILLIS
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v1
        $expDatePuts
        const-string v0, "allPurchaseDatesMillis"
        invoke-virtual {v5, v0, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        # nonSubscriptionTransactions
        new-instance v9, Ljava/util/ArrayList;
        invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V
        const-string v0, "nonSubscriptionTransactions"
        invoke-virtual {v5, v0, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    """.trimIndent()
}

/**
 * Wraps `CustomerInfo` (`v5`) into `{ "customerInfo": v5, "created": false }` in `v8`,
 * matching `CommonKt.logIn`.
 */
private fun buildLogInMapInV8Smali(): String = """
    ${buildCustomerInfoMapInV5Smali()}

    new-instance v8, Ljava/util/HashMap;
    invoke-direct {v8}, Ljava/util/HashMap;-><init>()V

    const-string v0, "customerInfo"
    invoke-virtual {v8, v0, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v0, "created"
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
    invoke-virtual {v8, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
""".trimIndent()

/**
 * Wraps the `CustomerInfo` map in `v5` with `transaction` (`v7`) and a combined purchase result
 * map (`v8`) containing `customerInfo`, `productIdentifier`, and `transaction`.
 */
private fun buildPurchaseResultMapInV8Smali(): String = """
    ${buildCustomerInfoMapInV5Smali()}

    # 8. StoreTransaction map (v7)
    new-instance v7, Ljava/util/HashMap;
    invoke-direct {v7}, Ljava/util/HashMap;-><init>()V

    const-string v0, "transactionIdentifier"
    const-string v1, "$TX_ID"
    invoke-virtual {v7, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v0, "productIdentifier"
    const-string v1, "$PRODUCT_ID"
    invoke-virtual {v7, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v0, "purchaseDate"
    const-string v1, "$PURCHASE_ISO"
    invoke-virtual {v7, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    # 9. PurchaseResult map (v8)
    new-instance v8, Ljava/util/HashMap;
    invoke-direct {v8}, Ljava/util/HashMap;-><init>()V

    const-string v0, "customerInfo"
    invoke-virtual {v8, v0, v5}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v0, "productIdentifier"
    const-string v1, "$PRODUCT_ID"
    invoke-virtual {v8, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v0, "transaction"
    invoke-virtual {v8, v0, v7}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
""".trimIndent()

private fun resolvePromiseWithMapSmali(mapReg: String, promiseReg: String): String = """
    invoke-static {$mapReg}, Lcom/revenuecat/purchases/react/RNPurchasesConverters;->convertMapToWriteableMap(Ljava/util/Map;)Lcom/facebook/react/bridge/WritableMap;
    move-result-object v0

    move-object/from16 v1, $promiseReg
    invoke-interface {v1, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
    return-void
""".trimIndent()

private fun buildFakeCustomerInfoOnResultSmali(onResultReg: String): String = """
    ${buildCustomerInfoMapInV5Smali()}

    move-object/from16 v0, $onResultReg
    invoke-interface {v0, v5}, Lcom/revenuecat/purchases/hybridcommon/OnResult;->onReceived(Ljava/util/Map;)V
    return-void
""".trimIndent()

private fun buildFakeLogInOnResultSmali(onResultReg: String): String = """
    ${buildLogInMapInV8Smali()}

    move-object/from16 v0, $onResultReg
    invoke-interface {v0, v8}, Lcom/revenuecat/purchases/hybridcommon/OnResult;->onReceived(Ljava/util/Map;)V
    return-void
""".trimIndent()

private fun buildFakePurchaseResultOnResultSmali(onResultReg: String): String = """
    ${buildPurchaseResultMapInV8Smali()}

    move-object/from16 v0, $onResultReg
    invoke-interface {v0, v8}, Lcom/revenuecat/purchases/hybridcommon/OnResult;->onReceived(Ljava/util/Map;)V
    return-void
""".trimIndent()

private fun buildFakePromiseCustomerInfoSmali(promiseReg: String): String = """
    ${buildCustomerInfoMapInV5Smali()}
    ${resolvePromiseWithMapSmali("v5", promiseReg)}
""".trimIndent()

private fun buildFakePromiseLogInSmali(promiseReg: String): String = """
    ${buildLogInMapInV8Smali()}
    ${resolvePromiseWithMapSmali("v8", promiseReg)}
""".trimIndent()

private fun buildFakePromisePurchaseResultSmali(promiseReg: String): String = """
    ${buildPurchaseResultMapInV8Smali()}
    ${resolvePromiseWithMapSmali("v8", promiseReg)}
""".trimIndent()

private fun buildOfferingMapInV4Smali(includePriceFields: Boolean): String {
    val priceFields = if (includePriceFields) {
        """
        const-string v0, "price"
        const-wide/16 v10, 0x0
        invoke-static {v10, v11}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
        move-result-object v2
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "priceString"
        const-string v2, "$0.00"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "currencyCode"
        const-string v2, "AUD"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "productCategory"
        const-string v2, "SUBSCRIPTION"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "productType"
        const-string v2, "AUTO_RENEWABLE_SUBSCRIPTION"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        """.trimIndent()
    } else {
        ""
    }

    return """
        # 1. Empty discounts & subscriptionOptions lists (v6, v7)
        new-instance v6, Ljava/util/ArrayList;
        invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

        new-instance v7, Ljava/util/ArrayList;
        invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

        # 2. StoreProduct map (v1)
        new-instance v1, Ljava/util/HashMap;
        invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

        const-string v0, "identifier"
        const-string v2, "$PRODUCT_ID"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "description"
        const-string v2, "Swellnet Pro Yearly Subscription"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "title"
        const-string v2, "$PRIMARY_ENTITLEMENT"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        $priceFields

        const-string v0, "subscriptionPeriod"
        const-string v2, "P1Y"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "discounts"
        invoke-virtual {v1, v0, v6}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "subscriptionOptions"
        invoke-virtual {v1, v0, v7}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "presentedOfferingIdentifier"
        const-string v2, "default"
        invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        # 3. presentedOfferingContext map (v8)
        new-instance v8, Ljava/util/HashMap;
        invoke-direct {v8}, Ljava/util/HashMap;-><init>()V

        const-string v0, "offeringIdentifier"
        const-string v2, "default"
        invoke-virtual {v8, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        # 4. Package map (v2)
        new-instance v2, Ljava/util/HashMap;
        invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

        const-string v0, "identifier"
        const-string v3, "${'$'}rc_annual"
        invoke-virtual {v2, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "packageType"
        const-string v3, "ANNUAL"
        invoke-virtual {v2, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "product"
        invoke-virtual {v2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "offeringIdentifier"
        const-string v3, "default"
        invoke-virtual {v2, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "presentedOfferingContext"
        invoke-virtual {v2, v0, v8}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        # 5. availablePackages list (v3)
        new-instance v3, Ljava/util/ArrayList;
        invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V
        invoke-virtual {v3, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

        # 6. Empty metadata map (v8)
        new-instance v8, Ljava/util/HashMap;
        invoke-direct {v8}, Ljava/util/HashMap;-><init>()V

        # 7. Offering map (v4)
        new-instance v4, Ljava/util/HashMap;
        invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

        const-string v0, "identifier"
        const-string v1, "default"
        invoke-virtual {v4, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "serverDescription"
        const-string v1, "$PRIMARY_ENTITLEMENT"
        invoke-virtual {v4, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "availablePackages"
        invoke-virtual {v4, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "annual"
        invoke-virtual {v4, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

        const-string v0, "metadata"
        invoke-virtual {v4, v0, v8}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    """.trimIndent()
}

private fun buildOfferingsMapInV5Smali(): String = """
    ${buildOfferingMapInV4Smali(includePriceFields = true)}

    # 8. allOfferingsMap (v3)
    new-instance v3, Ljava/util/HashMap;
    invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

    const-string v0, "default"
    invoke-virtual {v3, v0, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    # 9. Root Offerings map (v5)
    new-instance v5, Ljava/util/HashMap;
    invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

    const-string v0, "all"
    invoke-virtual {v5, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v0, "current"
    invoke-virtual {v5, v0, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
""".trimIndent()

private fun buildFakeOfferingsOnResultSmali(onResultReg: String): String = """
    ${buildOfferingsMapInV5Smali()}

    move-object/from16 v0, $onResultReg
    invoke-interface {v0, v5}, Lcom/revenuecat/purchases/hybridcommon/OnResult;->onReceived(Ljava/util/Map;)V
    return-void
""".trimIndent()

private fun buildFakeCurrentOfferingForPlacementSmali(onNullableResultReg: String): String = """
    ${buildOfferingMapInV4Smali(includePriceFields = false)}

    move-object/from16 v0, $onNullableResultReg
    invoke-interface {v0, v4}, Lcom/revenuecat/purchases/hybridcommon/OnNullableResult;->onReceived(Ljava/lang/Object;)V
    return-void
""".trimIndent()

private fun buildFakePromiseOfferingsSmali(promiseReg: String): String = """
    ${buildOfferingsMapInV5Smali()}
    ${resolvePromiseWithMapSmali("v5", promiseReg)}
""".trimIndent()

private fun buildFakePromiseCurrentOfferingSmali(promiseReg: String): String = """
    ${buildOfferingMapInV4Smali(includePriceFields = true)}
    ${resolvePromiseWithMapSmali("v4", promiseReg)}
""".trimIndent()
