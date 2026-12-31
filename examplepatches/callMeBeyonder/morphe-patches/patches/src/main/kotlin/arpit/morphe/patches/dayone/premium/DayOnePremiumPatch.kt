package arpit.morphe.patches.dayone.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.dayone.shared.Constants.COMPATIBILITY_DAYONE

/**
 * Unlocks Day One Premium.
 *
 * Day One runs its own entitlement model (no RevenueCat/Adapty/Qonversion, no ad SDK).
 * Every client-side premium gate reads one of three sources, all patched here:
 *
 * 1. **Tier** — `SyncAccountInfo.User.FeatureBundle.getSubscriptionType()` maps the
 *    server `bundleName` (`basic`/`free`/`silver`/`gold`/`plus`/`premium`/
 *    `grandfathered`) to `SubscriptionType`. Forced to `GOLD`, this opens every
 *    `e.a() == SubscriptionType.GOLD` gate (`ck10`, `t0`, `t9o`/`StartSheetItem`,
 *    `bja`, `mks`, `cne`, `sjo`, ...), makes `FeatureRepository.p()` and
 *    `SyncConfig.g()` true, and makes `SubscriptionStatusUseCase` report
 *    `Entitlement("gold")` to Superwall.
 * 2. **Per-feature entitlements** — the `Feature` value class constructor
 *    `(n7g, long limit, boolean isEnabled, boolean canUpgrade, String hint)` is
 *    executed with `limit = 0x7FFFFFFF` (Int.MAX_VALUE), `isEnabled = true`,
 *    `canUpgrade = false`. The limit is a `long`, but consumers narrow it to `int`
 *    (`MediaLimitManager` reads it as `(int) jC`), so `Long.MAX_VALUE` becomes `-1`
 *    and renders "up to -1" limits; `0x7FFFFFFF` stays positive at both widths.
 *    Every `Feature` instance comes through this constructor (DB mapper `o6g.a`,
 *    defaults `z6g.m`, copy `w4g.a`), so attachments (photo/video/audio/PDF/drawing,
 *    unlimited count), entry content size, journal limit, shared journals, sync/backup
 *    and AI entitlements (`z6g.x(n7g.*)`) all observe enabled + unlimited.
 * 3. **Remote feature flags** — `FeatureFlag.e()` is forced to `true`, so every
 *    `m5g.d/c/f(u4g)` check is true. This turns on the `AI_*` flags (`AI_FEATURES`,
 *    `AI_ENTRY_SUMMARY`, `AI_IMAGE_GENERATION`, `AI_GO_DEEPER`, `AI_DAILY_CHAT`, ...),
 *    `SUPERWALL_GRANULAR_ENTITLEMENTS` (per-feature Superwall entitlements) and every
 *    other flag Day One gates UI/features on.
 * 4. **Pre-login tier** — `AppPrefsWrapper.a()` (the cached `"premium_account"` read)
 *    is forced to `GOLD`, covering the no-account state where no `FeatureBundle`
 *    exists yet and source 1 never runs.
 *
 * With these four overrides the app pushes `SubscriptionStatus.Active({"gold"} ∪
 * {all enabled feature names})` to Superwall on the next account/purchase/config
 * event, so its paywall rules skip as `UserIsSubscribed` and the premium action runs.
 *
 * Deliberately not patched:
 * - `getBundleName()` — only analytics (`ce0.d`) and the server user-sync upload read
 *   it; falsifying it would send a bogus plan name to the server;
 * - `ActiveSubscription*` / `"active_subscriptions_cache"` — management UI display
 *   only, not a gate;
 * - Play Billing, Stripe and Superwall internals — the app overwrites Superwall's
 *   subscription status from its own local state on every account/purchase event, so
 *   the SDK's store does not need to be touched.
 *
 * Limitations: Day One's server-side entitlement is unchanged (the account stays
 * Basic server-side), and the AI/sync endpoints are authenticated server calls — if
 * the server independently enforces the free account's plan, those calls can still be
 * refused even though every client gate is open. Turning on every `u4g` flag also
 * enables off-by-default Labs flags (`JOURNAL_COLLECTIONS`, `SEMANTIC_SEARCH`,
 * `UI_SKIN`, `FAMILY_PLAN`, ...), which may surface unfinished UI or extra endpoints.
 * All fingerprints are anchored on stable strings/models and fail loudly if a future
 * version renames the targets.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Day One Premium",
    description = "Unlocks the client-side Day One Premium gates: sets the subscription " +
        "tier to Gold, enables every feature entitlement with unlimited limits, turns on " +
        "every remote feature flag (including AI/Labs flags and per-feature Superwall " +
        "entitlements), and unlocks the pre-login tier. Day One's server-issued " +
        "entitlement is unchanged, so features the server validates per account (AI " +
        "summaries, daily chat, sync/backup) may still be refused for a free account.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DAYONE)

    execute {
        // 1. Tier source: FeatureBundle.getSubscriptionType() -> GOLD.
        // `.registers 2` -> v0 is a free local (p0 is `this`); early return makes the
        // server bundleName switch dead.
        FeatureBundleGetSubscriptionTypeFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;->GOLD:Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;
                return-object v0
            """,
        )

        // 2. Feature entitlements: `Feature` value-class constructor.
        // `.registers 7` and all 7 registers are parameters (p0=this, p1=n7g,
        // p2/p3=long limit, p4=isEnabled, p5=canUpgrade, p6=hint), so overwriting the
        // parameter registers at entry needs no register-count change. The original
        // `iput-*` stores then persist the forced values.
        // Limit is 0x7FFFFFFF (Int.MAX_VALUE), NOT Long.MAX_VALUE: MediaLimitManager
        // narrows the long with `(int)`, so 0x7FFFFFFFFFFFFFFF would read as -1.
        FeatureValueCtorFingerprint.method.addInstructions(
            0,
            """
                const-wide p2, 0x7FFFFFFFL
                const/4 p4, 0x1
                const/4 p5, 0x0
            """,
        )

        // 3. Remote feature flags: FeatureFlag.e() -> true.
        // `.registers 2` -> v0 is a free local (p0 is `this`).
        FeatureFlagEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // 4. Pre-login tier: AppPrefsWrapper.a() -> GOLD.
        // `.registers 3`, static, no parameters -> v0 is a free local.
        CurrentSubscriptionTypeFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;->GOLD:Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;
                return-object v0
            """,
        )
    }
}
