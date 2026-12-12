package arpit.morphe.patches.stamina.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches the `CustomerInfo -> java.util.Map` converter behind the React Native
 * bridge (mode-1 branch of the obfuscated coroutine converter).
 *
 * **This anchor is version-pinned to Stamina 1.24.2 (41) and must be re-derived
 * on every app update.** RevenueCat's core is R8-renamed in this build — there
 * is no `CustomerInfo`/`EntitlementInfo`/`Purchases` descriptor in either DEX
 * (`CustomerInfo` is `Lub2;`, `EntitlementInfo` is `Lrcb;`, the converter is
 * `Lat0;`). The names are accepted here only because the fingerprint is
 * declared for exactly one version and is validated by the ordered schema
 * string filters below, which are the durable anchor.
 *
 * Verified against `smali/classes2/at0.smali:2512`:
 *
 * ```
 * .method public final invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;
 *     .registers 53
 * ```
 *
 * The mode-1 branch (`:pswitch_204`, `:3588`) builds the full `CustomerInfo`
 * map and returns it at `:cond_6db` (`:6150`) immediately after
 * `invoke-static {v0}, Llq6;->e0([Lkotlin/Pair;)Ljava/util/Map;`. The
 * `subscriptionsByProductIdentifier` string filter (last match) anchors that
 * return; the patch asserts the `Llq6;->e0` call precedes it and that the
 * returned register is the finished map. The only other `return-object`
 * (`:6172`) returns `Unit` for switch case 0 and must not be touched.
 */
object StaminaCustomerInfoMapFingerprint : Fingerprint(
    definingClass = "Lat0;",
    name = "invokeSuspend",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("entitlements"),
        string("activeSubscriptions"),
        string("allPurchasedProductIdentifiers"),
        string("latestExpirationDateMillis"),
        string("originalAppUserId"),
        string("subscriptionsByProductIdentifier"),
    ),
)

/**
 * Matches the RN bridge method behind `Purchases.syncPurchases()`.
 *
 * Verified against
 * `smali/classes2/com/revenuecat/purchases/react/RNPurchasesModule.smali:60460`:
 *
 * ```
 * .method public syncPurchases()V
 *     .registers 2
 * ```
 *
 * The method is public with no parameters, so its access flags are exactly
 * `PUBLIC` — `FINAL` is not present in the smali and must not be listed.
 */
object RNPurchasesSyncPurchasesFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/react/RNPurchasesModule;",
    name = "syncPurchases",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)
