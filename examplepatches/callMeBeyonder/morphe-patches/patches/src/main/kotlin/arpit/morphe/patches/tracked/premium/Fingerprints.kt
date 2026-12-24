package arpit.morphe.patches.tracked.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches RevenueCat's hybrid-common `CustomerInfo` -> JS map converter.
 *
 * Tracked's subscription gates live in its Hermes JavaScript bundle and read the
 * `CustomerInfo` map that RevenueCat's React Native bridge hands to JS
 * (`customerInfo.entitlements.active`). This method converts the native `CustomerInfo`
 * (`Lro4;`) to that map, and every `getCustomerInfo` / customer-info-update / purchase /
 * restore path converges on it:
 * `RNPurchasesModule.getCustomerInfo` / `onReceived` -> `fdm.g` -> `Lb84` coroutine ->
 * `Lu9;` -> this method, plus the direct call sites in `vm4` and `zxe`.
 *
 * RevenueCat core/hybrid-common classes are R8-renamed in this build (`Lfdm;`, `Lro4;`,
 * `Lb6n;`), so the fingerprint deliberately avoids those names and instead anchors on the
 * stable public map-key contract that the JS layer expects. Verified against
 * `smali/classes2/fdm.smali:4890`:
 *
 * ```
 * .method public static final f(Lro4;)Ljava/util/Map;
 *     .registers 56
 *     ...
 *     const-string v10, "all"                          # :5067
 *     ...
 *     const-string v11, "active"                       # :5203
 *     ...
 *     const-string v12, "verification"                 # :5228
 *     ...
 *     const-string v8, "entitlements"                  # :5257
 *     ...
 *     const-string v8, "activeSubscriptions"           # :5298
 *     ...
 *     const-string v8, "allPurchasedProductIdentifiers" # :5339
 * ```
 *
 * `"allPurchasedProductIdentifiers"` occurs in exactly one method across all three DEX
 * files, so the ordered filters match this converter uniquely. The access flags are
 * exactly `public static final` from smali; the single parameter is `"L"` because `ro4`
 * is an obfuscated class name.
 */
object CustomerInfoToJsMapFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = listOf(
        string("all"),
        string("active"),
        string("verification"),
        string("entitlements"),
        string("activeSubscriptions"),
        string("allPurchasedProductIdentifiers"),
    ),
)
