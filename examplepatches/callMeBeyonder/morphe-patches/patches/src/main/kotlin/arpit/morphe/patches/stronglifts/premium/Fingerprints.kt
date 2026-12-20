package arpit.morphe.patches.stronglifts.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `DeveloperSettings.applyTo(PurchaseStatus)`.
 *
 * 4.4.2 moved the entitlement model to `PurchaseStatus`. `PurchaseStatus$Companion.resolve`
 * builds the status from the RevenueCat `CustomerInfo`, then passes it through this method
 * and returns the result. The shipped body is a debug no-op (`return-object p1`); forcing
 * it to a Pro status therefore covers every `resolve()` caller (sign-in sync, purchase
 * activation, app entry routing, ...) from a single choke point.
 *
 * The method name and the "status" parameter check are R8-stable Kotlin debug strings;
 * `applyTo` itself is not obfuscated. The signature makes the match unique.
 */
object DeveloperSettingsApplyToFingerprint : Fingerprint(
    name = "applyTo",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/stronglifts/app/stronglifts3/purchases/PurchaseStatus;",
    parameters = listOf("Lcom/stronglifts/app/stronglifts3/purchases/PurchaseStatus;"),
    strings = listOf("status")
)

/**
 * Matches `PremiumStatusRepoImpl.status()`.
 *
 * The second entitlement choke point. `status()` is called by `cachedStatus()`,
 * `refresh()` and `hasActiveSubscription()`. It returns `null` when `ownerId()` is null
 * or when the RevenueCat `CustomerInfo` state is null; `WorkoutStartGate.canStart` then
 * throws "Unable to load subscription status". `DeveloperSettings.applyTo` cannot cover
 * those early returns (it only runs inside `PurchaseStatus$Companion.resolve`), so this
 * method is forced as well.
 *
 * Anchored on the exact signature plus the body calls to `ownerId()` and
 * `getCustomerInfoUserId()`; the abstract interface declaration matches none of them.
 */
object PremiumStatusRepoStatusFingerprint : Fingerprint(
    name = "status",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Lcom/stronglifts/app/stronglifts3/purchases/PurchaseStatus;",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/stronglifts/app/stronglifts3/repos/premium_status/PremiumStatusRepoImpl;",
            name = "ownerId",
            parameters = listOf(),
            returnType = "Ljava/lang/String;"
        ),
        methodCall(
            name = "getCustomerInfoUserId",
            parameters = listOf(),
            returnType = "Ljava/lang/String;"
        )
    )
)

/**
 * Matches `PremiumStatusRepoImpl.refresh(Continuation)`.
 *
 * `refresh()` is the suspend counterpart of `status()` and has its own
 * `ownerId() == null` early return *before* it delegates to `status()`, so forcing
 * `status()` alone leaves that path returning `null`. Consumers then throw
 * "Unable to load subscription status." (`GoProViewModel.canFinish`) or
 * "Unable to load purchase history. Please retry." (`AppEntryRouter`).
 *
 * Anchored on the exact signature plus the ordered body calls
 * `ownerId() → getCustomerInfoFreshOrCached(Continuation) → status()`; `cachedStatus()`
 * uses `getCustomerInfoCached` instead and therefore does not match.
 */
object PremiumStatusRepoRefreshFingerprint : Fingerprint(
    name = "refresh",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/Continuation;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/stronglifts/app/stronglifts3/repos/premium_status/PremiumStatusRepoImpl;",
            name = "ownerId",
            parameters = listOf(),
            returnType = "Ljava/lang/String;"
        ),
        methodCall(
            definingClass = "Lcom/stronglifts/app/stronglifts3/purchases/RevenueCatRepository;",
            name = "getCustomerInfoFreshOrCached",
            parameters = listOf("Lkotlin/coroutines/Continuation;"),
            returnType = "Ljava/lang/Object;"
        ),
        methodCall(
            definingClass = "Lcom/stronglifts/app/stronglifts3/repos/premium_status/PremiumStatusRepoImpl;",
            name = "status",
            parameters = listOf(),
            returnType = "Lcom/stronglifts/app/stronglifts3/purchases/PurchaseStatus;"
        )
    )
)
