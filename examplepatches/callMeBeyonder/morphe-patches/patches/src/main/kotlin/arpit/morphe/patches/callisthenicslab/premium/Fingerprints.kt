package arpit.morphe.patches.callisthenicslab.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `qc.d.N(Lv8/u;)Ljava/util/Map;` — the `CustomerInfo -> Map` converter of
 * the `purchases_flutter` (RevenueCat) plugin.
 *
 * Every `CustomerInfo` that reaches Dart is serialised by this one method: it is
 * called from `getCustomerInfo`, `purchasePackage`, `restorePurchases`, `logIn`,
 * the cached-or-fetched fetch path and the `Purchases-CustomerInfoUpdated` event.
 * The plugin's Dart side then builds `CustomerInfo.fromJson` from the returned map.
 *
 * RevenueCat's core is R8-renamed, so the class (`Lqc/d;`) and method (`N`) names
 * are meaningless. The fingerprint therefore anchors on the JSON schema the plugin
 * shares with Dart:
 * - `allPurchasedProductIdentifiers` (smali line 615) and
 *   `latestExpirationDateMillis` (smali line 669) each occur exactly once in the
 *   entire DEX, and only inside this method;
 * - `entitlements` (smali line 575) pins the map to the `CustomerInfo` payload.
 *
 * The three strings are listed in instruction order. Shape filters use the exact
 * descriptors: `public static final`, one `Lv8/u;` parameter, `Ljava/util/Map;`
 * return. The class and method names are deliberately not pinned, because a future
 * RevenueCat bump renames them but keeps the schema.
 *
 * Verified against `smali/classes/qc/d.smali:387`:
 *
 * ```
 * .method public static final N(Lv8/u;)Ljava/util/Map;
 *     .registers 57
 *     ...
 *     :cond_4de
 *     new-instance v0, Lpb/k;
 *     const-string v1, "subscriptionsByProductIdentifier"
 *     invoke-direct {v0, v1, v7}, Lpb/k;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
 *     ...
 *     filled-new-array/range {v11 .. v30}, [Lpb/k;
 *     move-result-object v0
 *     invoke-static {v0}, Lqb/y;->E([Lpb/k;)Ljava/util/Map;
 *     move-result-object v0
 *     return-object v0          # line 1701, the only return-object, last instruction
 * .end method
 * ```
 */
object CustomerInfoToMapFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/util/Map;",
    parameters = listOf("Lv8/u;"),
    strings = listOf(
        "entitlements",
        "allPurchasedProductIdentifiers",
        "latestExpirationDateMillis",
    ),
)
