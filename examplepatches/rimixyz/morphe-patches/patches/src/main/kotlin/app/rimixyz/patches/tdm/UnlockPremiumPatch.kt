package app.rimixyz.patches.tdm

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_TDM
import app.rimixyz.patches.shared.verifyTarget

/**
 * Grants the local premium state of TDM 2.2.4 without a purchase.
 *
 * The only paid product is the subscription `premium_no_ads`. The app
 * decides premium locally in `rf.l.m()Z` (signed server token `prem`,
 * SharedPreferences fallback `PREMIUM_ADS_REMOVED`/`PREMIUM_EXPIRY_MS`,
 * 72h grace on both paths) and derives "ads on" as
 * `rf.l.a()Z = !m() && dd.j.b() <= now`, where `dd.j.b()` is the token's
 * `adf` (ad-free-until) timestamp.
 *
 * Two hooks, both local and offline-safe:
 * 1. `rf.l.m` always returns true — confirmed readers purge banner/native
 *    ads (MainActivity.onResume) and take the premium branch
 *    (AdFreeRewardActivity).
 * 2. `dd.j.b` always returns a far-future timestamp (2100-01-01) — the
 *    ads-on check stays false and the ad-free ring stays full.
 *
 * No token, receipt or server response is fabricated: the patch never
 * calls the Play Billing flow, the verify endpoint
 * (`/subscription/verify.php`) or the entitlement token endpoint, so the
 * signed-token validation (ECDSA P-256, install-bound `iid`) is simply
 * bypassed at the decision point. Effect holds offline.
 *
 * Runtime-validated unpatched vs patched (2026-12-07):
 * the gold crown on the home header, `Active subscription` /
 * `Manage subscription` on SubscriptionActivity (instead of the plan
 * list) and `You are subscribed — the app is already ad-free` on
 * AdFreeRewardActivity (instead of the 0-of-2 steps), plus the log line
 * `[BANNER_PREMIUM] Removing loaded banner for premium user`. The server
 * token still reads premiumUntil=0/adFreeUntil=0 — the hooks bypass it
 * locally, as designed.
 *
 * No PairIP in this build (0 pairip strings, no libpairipcore.so, plain
 * `com.tdm.manager.App` application class, readable DEX).
 *
 * Evidence: REA/JADX static analysis of the exact bundle plus runtime
 * validation of the unpatched app:
 * `Entitlement: token ok premiumUntil=0 adFreeUntil=0`, billing setup
 * code 3 (billing service unavailable), Ads ready in NativeAdHelper logs.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the local premium state (permanent ad-free, no subscription required).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TDM)

    execute {
        verifyTarget(COMPATIBILITY_TDM)

        // Premium arbiter: always subscribed.
        PremiumGateFingerprint.method.returnEarly(true)

        // Ad-free expiry: 2100-01-01T00:00:00Z — far future, no overflow
        // in the `adf - now` / `* 1000` ring math (AdFreeRewardActivity).
        AdFreeUntilFingerprint.method.returnEarly(4102444800000L)
    }
}
