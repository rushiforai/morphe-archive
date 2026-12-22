package arpit.morphe.patches.tovo.premium

import app.morphe.patcher.Fingerprint

/**
 * Matches `SubscriptionStatus.isActive()` of Superwall's Play Billing store.
 *
 * Superwall keeps the whole subscription state in one sealed `SubscriptionStatus` (`Active` /
 * `Inactive` / `Unknown`) and exposes exactly one predicate over it:
 *
 * ```smali
 * .method public final isActive()Z
 *     instance-of p0, p0, Lcom/superwall/sdk/models/entitlements/SubscriptionStatus$Active;
 *     return p0
 * .end method
 * ```
 *
 * Tovo reads Pro nowhere else. Every gate funnels through the app's own `isPro` predicate, which
 * is `Superwall.getInstance().subscriptionStatus.value.isActive()` — no entitlement id is ever
 * looked up, so forcing this one method is enough for all of them.
 *
 * The SDK is shipped with its class and method names intact (only the host app is R8'd), so the
 * descriptor alone pins the method; the return type and empty parameter list keep the shape
 * verified in case a future Superwall version overloads it.
 */
object SubscriptionStatusIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/superwall/sdk/models/entitlements/SubscriptionStatus;",
    name = "isActive",
    parameters = emptyList(),
    returnType = "Z",
)

/**
 * Matches Tovo's paywall helper — the app's only `Superwall.register` call site.
 *
 * Gating through this helper works differently from the `isPro` predicate: the app does not check
 * Pro itself, it hands Superwall a `feature` lambda and lets the SDK decide, so an empty
 * entitlement set means the SDK always answers "not entitled" and the paywall opens. That is
 * exactly what happened for the garage/`keep_look_pro`, `add_car`, `map_look`, `drive_history`,
 * `pro_badge` placements while the predicate patch was live.
 *
 * Shape (from 2.0.3, `defpackage/pz4.j`):
 *
 * ```smali
 * .method public static j(Ljava/lang/String;Ljava/util/Map;Lef2;)V   # (placement, params, feature)
 *     ...
 *     const-string v1, "pro_lock_hit"        # analytics call when the gate is hit
 *     invoke-static {v1, v0}, Lya;->g(Ljava/lang/String;Ljava/util/Map;)V
 *     ...
 *     invoke-static {companion, placement, params, handler, feature}, PublicPresentationKt;->register(...)
 * ```
 *
 * The class and method names are R8 output, so the anchor is the `pro_lock_hit` string constant
 * plus the void return: it survives renaming and only ever appears in this helper. The callback
 * parameter type is read from the matched method, so the obfuscated `Function0` descriptor is not
 * hardcoded.
 */
object PaywallHelperFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("pro_lock_hit"),
)

/**
 * Matches the app's real Pro predicate — the server-driven flag, not the Superwall one.
 *
 * Tovo keeps its own copy of the entitlement that its backend hands out (`pro.serverForever` /
 * `pro.serverUntil` in SharedPreferences) and reads it here:
 *
 * ```smali
 * .method public static b()Z                        # defpackage/t46
 *     const-string v0, "pro.serverForever"
 *     const-string v0, "pro.serverUntil"
 * ```
 *
 * The app-level predicate is `pz4.g()`, and it is `c81.a() || t46.b()`; `c81.a()` reads a lazy
 * `Boolean` that nothing in the APK ever writes, so it is always `false` and every client-side
 * gate is decided by this method alone. Forcing `SubscriptionStatus.isActive()` does not reach it,
 * which is why the Superwall-only patch left features locked.
 *
 * Anchored on the two preference keys plus the boolean return, so R8 renaming does not matter.
 */
object ServerProFlagFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("pro.serverForever"),
)

/**
 * Matches the writer that publishes the server Pro state — `t46.c(boolean, Long, Long)`.
 *
 * The reactive surfaces (Pro badge, garage, stats) collect a `MutableStateFlow<Boolean>` created in
 * `t46`'s static initialiser; only this method sets its value, and the app never emits `true` for
 * an account without a server entitlement. Patching the flag getter alone leaves that flow `false`,
 * so the UI still renders locked; the writer is forced to store `true` on every sync, which also
 * persists `pro.serverForever` in SharedPreferences.
 *
 * Same preference keys as the getter, distinguished by the void return.
 */
object ServerProSyncFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("pro.serverEndedAt"),
)

/**
 * Matches `fi6.c(Context)` — the one place the app reads its stats cache back from
 * `SharedPreferences` and deserializes it into `ServerStats`.
 *
 * Pinned by name rather than by a string constant: the `stats.cache.` literal lives in the
 * separate key builder `fi6.d`, so a string anchor never sees this method. The patch targets
 * exactly 2.0.3 and the descriptor is part of the class the stats screens call, so a rename here
 * means the patch should stop rather than guess.
 */
object StatsCacheLoadFingerprint : Fingerprint(
    definingClass = "Lj17;",
    name = "d",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

/**
 * `ak6.j(ni6, ni6, ServerStats, Z, yq0, I)` draws the six Statistiche cards. Its boolean selects the
 * locked variant of every card, and the value arrives from the screen's Pro state, not from the
 * payload's `locked` list — forcing the payload alone still left the lock row on screen.
 */
object StatsSectionsFingerprint : Fingerprint(
    definingClass = "Ly27;",
    name = "j",
    returnType = "V",
    parameters = listOf(
        "Lr17;",
        "Lr17;",
        "Lcom/worldexia/convoy/main/ServerStats;",
        "Z",
        "Lvy0;",
        "I",
    ),
)

/**
 * Matches `fi6.a(mi6, ix0)` — the coroutine that fetches the stats from the backend and publishes
 * them into `fi6`'s state. Its result replaces whatever the cache load put there, so the seeded
 * payload only survives if this merge is neutralised.
 */
object StatsNetworkMergeFingerprint : Fingerprint(
    definingClass = "Lj17;",
    name = "a",
    parameters = listOf("Lq17;", "Ln51;"),
    returnType = "Ljava/lang/Object;",
)

/**
 * Matches `pz.emit(Object, hx0)` — the collector that wipes `fi6`'s stats state and drops the
 * cached JSON whenever it runs. It fires right after startup, so even the seeded payload is gone
 * before the Statistiche screen composes.
 */
object StatsStateResetFingerprint : Fingerprint(
    definingClass = "Lq06;",
    name = "emit",
    parameters = listOf("Ljava/lang/Object;", "Lm51;"),
    returnType = "Ljava/lang/Object;",
)

/**
 * Matches `fi6.h(mi6)` — the accessor every stats card reads through. It only returns the stored
 * `ServerStats` when its `from` equals the first day of the requested period, and hands back an
 * all-zero copy otherwise; that comparison is what kept the six dashboards empty.
 */
object StatsForPeriodFingerprint : Fingerprint(
    definingClass = "Lj17;",
    name = "j",
    parameters = listOf("Lq17;"),
    returnType = "Lcom/worldexia/convoy/main/ServerStats;",
)
