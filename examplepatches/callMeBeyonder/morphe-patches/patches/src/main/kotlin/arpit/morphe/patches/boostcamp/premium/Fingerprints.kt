package arpit.morphe.patches.boostcamp.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `EntitlementInfosMapperKt.map(EntitlementInfos)` of RevenueCat's
 * `hybridcommon` module — the single conversion step between the native
 * `CustomerInfo` object and the map handed to the React Native bridge.
 *
 * Boostcamp is a React Native app, so the JavaScript bundle never touches the
 * native `EntitlementInfos` object directly: `CustomerInfoMapperKt.map(customerInfo)`
 * builds the bridge payload and delegates the entitlement subtree to this method,
 * whose result is exposed to JS as `customerInfo.entitlements`. Returning a
 * synthetic map here is therefore enough for every `entitlements.active[...]`
 * check performed by the bundle, and it avoids having to rewrite the paywall
 * presenters or the native `EntitlementInfos` getters.
 *
 * The RevenueCat SDK keeps its class and method names in release builds (only the
 * host app is minified), so this fingerprint is name-stable across app versions.
 * The `definition` filters are intentionally left empty: the class is small, and
 * the exact parameter/return types already pin the method.
 */
object EntitlementsMapperFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/mappers/EntitlementInfosMapperKt;",
    name = "map",
    parameters = listOf("Lcom/revenuecat/purchases/EntitlementInfos;"),
    returnType = "Ljava/util/Map;",
)

/**
 * Matches the obfuscated `CustomerInfo -> java.util.Map` converter used by Boostcamp 273.
 *
 * In 273 R8 renamed and inlined RevenueCat's `hybridcommon` mappers, so
 * [EntitlementsMapperFingerprint] no longer exists. The customer-info converter
 * (`LF/c;->y(LMg/u;)Ljava/util/Map;` in 273) still exposes the same bridge schema keys, and
 * its `return-object` holds the complete map handed to React Native. The slot for
 * `entitlements` is overwritten there by [morpheInjectEntitlements].
 *
 * The fingerprint anchors on the bridge contract strings in their source order rather than on
 * the obfuscated class or method name. Verified against 273 `classes2.dex`:
 * `.method public static final y(LMg/u;)Ljava/util/Map;` with `.registers 57`.
 */
object CustomerInfoMapperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/util/Map;",
    filters = listOf(
        string("entitlements"),
        string("activeSubscriptions"),
        string("allPurchasedProductIdentifiers"),
    ),
)
