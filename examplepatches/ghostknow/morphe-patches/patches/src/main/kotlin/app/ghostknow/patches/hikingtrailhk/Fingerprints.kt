package app.ghostknow.patches.hikingtrailhk

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * HikingTrailHK premium / paid-version detection.
 *
 * The app stores purchase state in the billing manager `Lqu0;` (held as the
 * `O` field of the global app-state singleton `Lj51;`, i.e.
 * `MyApplication.h`). Two boolean fields track the two products:
 *
 *   Lqu0;->g  Z   one-time purchase ("product.one_time_purchase")
 *   Lqu0;->h  Z   annual ad-free subscription ("subscription.annually.ad_free")
 *
 * Both gate methods are byte-identical and compute `return g || h`:
 *
 *     iget-boolean v0, p0, Lqu0;->g Z
 *     if-nez v0, :return_true
 *     iget-boolean v1, p0, Lqu0;->h Z
 *     if-nez v1, :return_true
 *     const/4 v1, 0
 *     return v1
 *     :return_true
 *     const/4 v1, 1
 *     return v1
 *
 * - `Lqu0;->b()Z` gates premium features (menu items, trail-list item limits,
 *   background sync).
 * - `Lqu0;->c()Z` gates interstitial ads and the "ad-free subscription" prompt.
 *
 * Forcing both to return `true` makes the app behave as the paid version
 * regardless of whether Google Play Billing has confirmed a purchase.
 */
internal object IsPremiumFingerprint : Fingerprint(
    definingClass = "Lqu0;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)

/**
 * The ad-free / subscription prompt gate: `Lqu0;->c()Z`, identical to [IsPremiumFingerprint]
 * but reached from the ad-display and subscription-prompt code paths.
 */
internal object IsPremiumAdFreeFingerprint : Fingerprint(
    definingClass = "Lqu0;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)
