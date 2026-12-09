package arpit.morphe.patches.kbmh.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `vc.c.a(LGb/r;)Ljava/util/Map;` — the `EntitlementInfos -> Map` converter of the
 * `purchases_flutter` (RevenueCat) hybrid-common bridge.
 *
 * Every `EntitlementInfos` object that reaches Dart is serialised by this method, which
 * builds the `{"all": …, "active": …, "verification": …}` map consumed by
 * `package:purchases_flutter/models/entitlement_infos_wrapper.dart`. It is called both
 * directly and from the `CustomerInfo` converter ([CustomerInfoToMapFingerprint]).
 *
 * RevenueCat's hybrid-common module is R8-renamed together with the app, so the class
 * (`Lvc/c;`) and method (`a`) names are meaningless. The fingerprint therefore anchors on
 * the JSON schema shared with the Dart plugin: the three top-level keys are part of the
 * bridge contract and cannot be renamed, and they occur in this exact order.
 *
 * At the return point the `all` map is the first `new-instance Ljava/util/LinkedHashMap;`
 * built from `EntitlementInfos.c()` and the `active` map is the second one built from
 * `EntitlementInfos.b()`. Both are mutable maps owned by this method, so a late `put` is
 * safe.
 *
 * Verified against `smali/classes5/vc.1/c.smali:7` (`.registers 7`):
 *
 * ```
 * .method public static final a(LGb/r;)Ljava/util/Map;
 *     ...
 *     :cond_52                                   # :174  (all map in v4)
 *     const-string v0, "all"                     # :175
 *     invoke-static {v0, v4}, Lqf/v;->a(Ljava/lang/Object;Ljava/lang/Object;)Lqf/q;
 *     ...
 *     :cond_a1                                   # :333  (active map in v3)
 *     const-string v1, "active"                  # :334
 *     ...
 *     const-string v2, "verification"            # :362
 *     ...
 *     filled-new-array {v0, v1, p0}, [Lqf/q;
 *     invoke-static {p0}, Lrf/T;->m([Lqf/q;)Ljava/util/Map;
 *     move-result-object p0
 *     return-object p0                           # :390, the only return-object
 * ```
 */
object EntitlementInfosToMapFingerprint : Fingerprint(
    // Exact smali bitmask: `public static final`.
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/util/Map;",
    parameters = listOf("LGb/r;"),
    filters = listOf(
        string("all"),
        string("active"),
        string("verification"),
    ),
)

/**
 * Matches `vc.a.a(LGb/f;)Ljava/util/Map;` — the `CustomerInfo -> Map` converter of the
 * `purchases_flutter` (RevenueCat) hybrid-common bridge.
 *
 * It feeds every Dart-side call that returns customer info (`getCustomerInfo`, `purchase`,
 * `restorePurchases`, `logIn` and the `CustomerInfoUpdated` event). `activeSubscriptions` is
 * built from `CustomerInfo.d()` through `Lrf/E;->W0(Iterable)Ljava/util/List;`, which returns
 * Kotlin's immutable empty/singleton list for zero or one element, so the injector rebuilds
 * the list instead of mutating it.
 *
 * The fingerprint anchors on the three schema keys, which are the bridge contract with the
 * Dart plugin and appear in this exact order. Verified against
 * `smali/classes5/vc.1/a.smali:7` (`.registers 24`):
 *
 * ```
 * .method public static final a(LGb/f;)Ljava/util/Map;
 *     ...
 *     invoke-virtual {v1}, LGb/f;->k()LGb/r;
 *     invoke-static {v0}, Lvc/c;->a(LGb/r;)Ljava/util/Map;
 *     const-string v2, "entitlements"                        # :40
 *     ...
 *     invoke-virtual {v1}, LGb/f;->d()Ljava/util/Set;
 *     invoke-static {v0}, Lrf/E;->W0(Ljava/lang/Iterable;)Ljava/util/List;
 *     move-result-object v0
 *     const-string v2, "activeSubscriptions"                 # :72
 *     ...
 *     const-string v2, "allPurchasedProductIdentifiers"      # :104
 *     ...
 *     invoke-static {v0}, Lrf/T;->m([Lqf/q;)Ljava/util/Map;
 *     move-result-object v0
 *     return-object v0                                       # :1341, the only return-object
 * ```
 */
object CustomerInfoToMapFingerprint : Fingerprint(
    // Exact smali bitmask: `public static final`.
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/util/Map;",
    parameters = listOf("LGb/f;"),
    filters = listOf(
        string("entitlements"),
        string("activeSubscriptions"),
        string("allPurchasedProductIdentifiers"),
    ),
)
