package arpit.morphe.patches.bestronger.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `HybridRnIap.getAvailablePurchases(NitroAvailablePurchasesOptions)`, the
 * react-native-iap (NitroIap) entry point that hands Play Billing purchases to
 * JavaScript.
 *
 * This is the patch's class anchor: the injected helper is added to this class and
 * called from the coroutine below. It is NOT itself patched. Verified against
 * `smali/classes2/com/margelo/nitro/iap/HybridRnIap.smali:1787`:
 *
 * ```
 * .method public getAvailablePurchases(Lcom/margelo/nitro/iap/NitroAvailablePurchasesOptions;)Lcom/margelo/nitro/core/Promise;
 *     .registers 5
 *     sget-object v0, Lcom/margelo/nitro/core/Promise;->Companion:Lcom/margelo/nitro/core/Promise$Companion;
 *     new-instance v1, Lcom/margelo/nitro/iap/HybridRnIap$getAvailablePurchases$1;
 *     ...
 *     invoke-static {v0, v2, v1, p1, v2}, Lcom/margelo/nitro/core/Promise$Companion;->async$default(...)Lcom/margelo/nitro/core/Promise;
 *     move-result-object p1
 *     return-object p1
 * .end method
 * ```
 *
 * The method carries exactly `PUBLIC` (the class is `public final`, the method is
 * not). Both filters are un-obfuscated SDK names and occur once in the app:
 * `new-instance HybridRnIap$getAvailablePurchases$1` at line 1803 and
 * `invoke-static Promise$Companion.async$default` at line 1811.
 */
object GetAvailablePurchasesFingerprint : Fingerprint(
    definingClass = "Lcom/margelo/nitro/iap/HybridRnIap;",
    name = "getAvailablePurchases",
    returnType = "Lcom/margelo/nitro/core/Promise;",
    parameters = listOf("Lcom/margelo/nitro/iap/NitroAvailablePurchasesOptions;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
    filters = listOf(
        newInstance("Lcom/margelo/nitro/iap/HybridRnIap\$getAvailablePurchases\$1;"),
        methodCall(
            definingClass = "Lcom/margelo/nitro/core/Promise\$Companion;",
            name = "async\$default",
        ),
    ),
)

/**
 * Matches `HybridRnIap$getAvailablePurchases$1.invokeSuspend(Object)`, the coroutine
 * that awaits the Play Billing query and maps every `Purchase` through the SDK's own
 * `convertToNitroPurchase`. This is the primary patch seam: the `check-cast`
 * receiving the query result is where the synthetic purchase is injected.
 *
 * Verified against
 * `smali/classes2/com/margelo/nitro/iap/HybridRnIap$getAvailablePurchases$1.smali:137`:
 *
 * ```
 * .method public final invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;
 *     .registers 13
 *     ...
 *     const-string v2, "inapp"                                      # 144
 *     ...
 *     invoke-static {p1}, ...HybridRnIap;->access$getBillingClient$p(...)LL3/e;  # 226
 *     ...
 *     const-string p1, "subs"                                       # 252
 *     ...
 *     invoke-static {v0, v2}, ...HybridRnIap;->access$convertToNitroPurchase(...)  # 395
 * ```
 *
 * Exactly `PUBLIC` and `FINAL`. The filters are in smali instruction order and are
 * unique: `access$convertToNitroPurchase` is invoked from this method only, and no
 * other method contains the ordered sequence `"inapp"` -> billing client ->
 * `"subs"`. The generated `$1` class name is deliberately not part of the
 * fingerprint.
 */
object GetAvailablePurchasesCoroutineFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("inapp"),
        methodCall(
            definingClass = "Lcom/margelo/nitro/iap/HybridRnIap;",
            name = "access\$getBillingClient\$p",
        ),
        string("subs"),
        methodCall(
            definingClass = "Lcom/margelo/nitro/iap/HybridRnIap;",
            name = "access\$convertToNitroPurchase",
        ),
    ),
)

/**
 * Matches the Play Billing callback
 * `HybridRnIap$getAvailablePurchases$1$result$1$1.onQueryPurchasesResponse(BillingResult, List)`.
 *
 * It resumes the coroutine with the purchases on a successful billing result, or with
 * an `Exception` otherwise. The patch short-circuits the error path so a billing
 * failure on a re-signed build does not abort the flow.
 *
 * Verified against
 * `smali/classes2/com/margelo/nitro/iap/HybridRnIap$getAvailablePurchases$1$result$1$1.smali:55`:
 *
 * ```
 * .method public final onQueryPurchasesResponse(LL3/j;Ljava/util/List;)V
 *     .registers 5
 *     const-string v0, "billingResult"                              # 67
 *     const-string v0, "purchases"                                  # 71
 *     iget v0, p1, LL3/j;->a:I
 *     if-nez v0, :cond_14
 *     iget-object p1, p0, ...->$continuation:Lgd/l;
 *     invoke-interface {p1, p2}, LMc/c;->resumeWith(Ljava/lang/Object;)V  # 81
 *     ...
 *     invoke-static {v1, p1}, ...HybridRnIap;->access$getBillingErrorMessage(...)  # 95
 * ```
 *
 * Exactly `PUBLIC` and `FINAL`. The obfuscated billing types are not used as
 * parameters in the fingerprint; `"purchases"` occurs exactly once in the app and the
 * ordered filters pin the method.
 */
object GetAvailablePurchasesCallbackFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("billingResult"),
        string("purchases"),
        methodCall(name = "resumeWith"),
        methodCall(
            definingClass = "Lcom/margelo/nitro/iap/HybridRnIap;",
            name = "access\$getBillingErrorMessage",
        ),
    ),
)
