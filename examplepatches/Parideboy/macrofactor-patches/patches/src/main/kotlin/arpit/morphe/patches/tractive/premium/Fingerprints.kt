package arpit.morphe.patches.tractive.premium

import app.morphe.patcher.Fingerprint

/**
 * Matches `Subscription$Status$Companion.fromValue(String)` — the only place the DB's
 * `subscription.status` string is turned into the sealed `Subscription.SubscriptionStatus`
 * the whole UI gates on.
 *
 * The app keeps the entitlement in its Room database (`subscription` table, written from the
 * backend sync) and reads it back through `calculateDetailedSubscriptionState(...)`, which starts
 * with this lookup:
 *
 * ```smali
 * .method public final fromValue(Ljava/lang/String;)L.../Subscription$Status;
 *     invoke-static {}, L.../Subscription$Status;->getEntries()Lobfuscated/n57;
 *     ... iterate, compare value ...
 * ```
 *
 * Every premium surface (`instanceof SubscriptionStatus.Active`, `isPaused`, the plan badge, the
 * live-tracking, history, fence and radar controllers) reads that sealed state, so forcing this
 * one lookup to `ACTIVE` covers all of them: `calculateDetailedSubscriptionState` then reaches its
 * `ACTIVE + no pause + no dunning` branch and returns `Active(validTo, validFrom)`.
 *
 * The class and method names survive R8 because the class is referenced by Kotlin's own metadata;
 * the descriptor is stated in full so a reshaped method fails the patch instead of silently
 * matching something else.
 */
object SubscriptionStatusFromValueFingerprint : Fingerprint(
    definingClass =
    "Lcom/tractive/android/common/data/models/subscription/Subscription\$Status\$Companion;",
    name = "fromValue",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Lcom/tractive/android/common/data/models/subscription/Subscription\$Status;",
)

/**
 * Matches `Subscription$PlanType$Companion.fromValue(String)`.
 *
 * A second, independent gate: a handful of call sites compare the plan itself
 * (`plan_type_used` → `PlanType.PREMIUM`) rather than the status, which is how the app tells BASIC
 * from PREMIUM subscribers. Forcing the lookup to `PREMIUM` makes those sites treat the account as
 * the top plan.
 */
object SubscriptionPlanTypeFromValueFingerprint : Fingerprint(
    definingClass =
    "Lcom/tractive/android/common/data/models/subscription/Subscription\$PlanType\$Companion;",
    name = "fromValue",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Lcom/tractive/android/common/data/models/subscription/Subscription\$PlanType;",
)

/**
 * Matches the Room row mapper that derives `SubscriptionData.isPremiumUser`.
 *
 * The aggregate flag is computed in SQL, not from the subscription rows the app already holds:
 * `ix` observes
 *
 * ```sql
 * (SELECT COUNT(*) FROM subscription
 *   WHERE subscription.plan_type_used = 'PREMIUM' AND subscription.status = 'ACTIVE')
 *   AS number_of_premium_subscriptions
 * ```
 *
 * and the cursor mapper turns it into a boolean with a single `> 0` branch. Anchored on the column
 * name, which appears in exactly one method (`obfuscated/zge`, the shared `switch`-driven cursor
 * mapper), so the R8-renamed class name is not spelled out beyond the defining class.
 */
object PremiumSubscriptionCountFingerprint : Fingerprint(
    definingClass = "Lobfuscated/zge;",
    strings = listOf("number_of_premium_subscriptions"),
)
