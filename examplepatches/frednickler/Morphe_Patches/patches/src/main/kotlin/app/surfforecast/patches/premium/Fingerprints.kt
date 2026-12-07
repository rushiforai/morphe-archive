package app.surfforecast.patches.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// ---------------------------------------------------------------------------
// Layer 1 — RevenueCat Core SDK JSON Deserialization (CustomerInfoFactory)
//
// Mutates raw RevenueCat HTTP/JSON subscriber payloads before the SDK parses
// them into a `CustomerInfo` object, guaranteeing that both cached and fresh
// network responses include active "Surf-Forecast Pro" entitlements.
// ---------------------------------------------------------------------------

/**
 * Matches `com.revenuecat.purchases.common.CustomerInfoFactory.buildCustomerInfo(HTTPResult)`.
 */
object BuildHttpResultFingerprint : Fingerprint(
    returnType = "Lcom/revenuecat/purchases/CustomerInfo;",
    parameters = listOf(
        "Lcom/revenuecat/purchases/common/networking/HTTPResult;"
    )
)

/**
 * Matches `com.revenuecat.purchases.common.CustomerInfoFactory.buildCustomerInfo(JSONObject, Date, VerificationResult, CustomerInfoOriginalSource, boolean)`.
 */
object CustomerInfoFactoryBuildFingerprint : Fingerprint(
    returnType = "Lcom/revenuecat/purchases/CustomerInfo;",
    parameters = listOf(
        "Lorg/json/JSONObject;",
        "Ljava/util/Date;",
        "Lcom/revenuecat/purchases/VerificationResult;",
        "Lcom/revenuecat/purchases/CustomerInfoOriginalSource;",
        "Z"
    )
)

// ---------------------------------------------------------------------------
// Layer 2 — RevenueCat Hybrid Common Bridge (`CommonKt`)
//
// Intercepts static Kotlin entry points invoked by React Native / hybrid SDKs
// so every entitlement, offering, and purchase query resolves immediately
// offline with active Surf-Forecast Pro data.
// ---------------------------------------------------------------------------

/** Matches `CommonKt.getCustomerInfo(OnResult)`. */
object GetCustomerInfoBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "getCustomerInfo" }
)

/** Matches `CommonKt.restorePurchases(OnResult)`. */
object RestorePurchasesBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "restorePurchases" }
)

/** Matches `CommonKt.logIn(String appUserId, OnResult)`. */
object LogInBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "logIn" }
)

/** Matches `CommonKt.logOut(OnResult)`. */
object LogOutBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "logOut" }
)

/** Matches `CommonKt.syncPurchases(OnResult)`. */
object SyncPurchasesBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "syncPurchases" }
)

/** Matches `CommonKt.syncAttributesAndOfferingsIfNeeded(OnResult)`. */
object SyncAttributesBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "syncAttributesAndOfferingsIfNeeded" }
)

/** Matches `CommonKt.getOfferings(OnResult)`. */
object GetOfferingsBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "getOfferings" }
)

/** Matches `CommonKt.getCurrentOfferingForPlacement(String placementId, OnNullableResult)`. */
object GetCurrentOfferingForPlacementBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/revenuecat/purchases/hybridcommon/OnNullableResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "getCurrentOfferingForPlacement" }
)

/** Matches `CommonKt.canMakePayments(Context, List, OnResultAny)`. */
object CanMakePaymentsBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/util/List;",
        "Lcom/revenuecat/purchases/hybridcommon/OnResultAny;"
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "canMakePayments" }
)

/** Matches `CommonKt.purchasePackage(..., OnResult)`. */
object PurchasePackageBridgeFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.name == "purchasePackage" &&
            method.parameters.lastOrNull()?.type == "Lcom/revenuecat/purchases/hybridcommon/OnResult;"
    }
)

/** Matches `CommonKt.purchaseProduct(..., OnResult)`. */
object PurchaseProductBridgeFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.name == "purchaseProduct" &&
            method.parameters.lastOrNull()?.type == "Lcom/revenuecat/purchases/hybridcommon/OnResult;"
    }
)

/** Matches `CommonKt.purchaseSubscriptionOption(..., OnResult)`. */
object PurchaseSubscriptionOptionBridgeFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.name == "purchaseSubscriptionOption" &&
            method.parameters.lastOrNull()?.type == "Lcom/revenuecat/purchases/hybridcommon/OnResult;"
    }
)

// ---------------------------------------------------------------------------
// Layer 3 — React Native Module (`RNPurchasesModule`)
//
// Directly resolves React Native `Promise` objects with `WritableMap`
// payloads converted via `RNPurchasesConverters.convertMapToWriteableMap(...)`,
// bypassing any `CommonKt` / `Purchases.getSharedInstance()` network calls.
// ---------------------------------------------------------------------------

/** Matches `RNPurchasesModule.getCustomerInfo(Promise)`. */
object RNPurchasesGetCustomerInfoFingerprint : Fingerprint(
    returnType = "V",
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    custom = { method, _ -> method.name == "getCustomerInfo" }
)

/** Matches `RNPurchasesModule.restorePurchases(Promise)`. */
object RNPurchasesRestorePurchasesFingerprint : Fingerprint(
    returnType = "V",
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    custom = { method, _ -> method.name == "restorePurchases" }
)

/** Matches `RNPurchasesModule.syncPurchasesForResult(Promise)`. */
object RNPurchasesSyncPurchasesForResultFingerprint : Fingerprint(
    returnType = "V",
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    custom = { method, _ -> method.name == "syncPurchasesForResult" }
)

/** Matches `RNPurchasesModule.logIn(String, Promise)`. */
object RNPurchasesLogInFingerprint : Fingerprint(
    returnType = "V",
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    custom = { method, _ -> method.name == "logIn" }
)

/** Matches `RNPurchasesModule.logOut(Promise)`. */
object RNPurchasesLogOutFingerprint : Fingerprint(
    returnType = "V",
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    custom = { method, _ -> method.name == "logOut" }
)

/** Matches `RNPurchasesModule.getOfferings(Promise)`. */
object RNPurchasesGetOfferingsFingerprint : Fingerprint(
    returnType = "V",
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    custom = { method, _ -> method.name == "getOfferings" }
)

/** Matches `RNPurchasesModule.getCurrentOfferingForPlacement(String, Promise)`. */
object RNPurchasesGetCurrentOfferingForPlacementFingerprint : Fingerprint(
    returnType = "V",
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    custom = { method, _ -> method.name == "getCurrentOfferingForPlacement" }
)

/** Matches `RNPurchasesModule.purchasePackage(..., Promise)`. */
object RNPurchasesPurchasePackageFingerprint : Fingerprint(
    returnType = "V",
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    custom = { method, _ -> method.name == "purchasePackage" }
)

/** Matches `RNPurchasesModule.purchaseProduct(..., Promise)`. */
object RNPurchasesPurchaseProductFingerprint : Fingerprint(
    returnType = "V",
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    custom = { method, _ -> method.name == "purchaseProduct" }
)

/** Matches `RNPurchasesModule.purchaseSubscriptionOption(..., Promise)`. */
object RNPurchasesPurchaseSubscriptionOptionFingerprint : Fingerprint(
    returnType = "V",
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    custom = { method, _ -> method.name == "purchaseSubscriptionOption" }
)
