package app.template.patches.hutch.ads


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.HUTCH_COMPATIBILITY
import app.template.patches.shared.HERMES_BUNDLE_PATH
import app.template.patches.shared.hermesApply

/**
 * Hutch has **no third-party ad SDK** (verified: no gms/ads, AppLovin, Meta, Unity…
 * classes in any dex). Its ads are server-driven and rendered by the React-Native
 * `AdsBanner` component from data fetched over HTTPS:
 *
 *  - `getAdsData` → route **`scapp/adverts/getAdvertData`** → the home-screen banner
 *    carousel (`AdsBanner`, registered in the components map and rendered with
 *    `data = <response array>`; the screen skips rendering when the array is empty);
 *  - `getPopUpBannerData` → route **`scapp/dashboard/getAppPopupMessage`** → the popup
 *    banner (its fetch logs `PopUp Banner error:` on failure).
 *
 * So the chokepoint is the **API route**, not a view: renaming the route string makes
 * the request 404, the existing error handlers swallow it (`ads error:` / `PopUp Banner
 * error:`), the state stays empty, and `AdsBanner` is skipped by its own `length > idx`
 * guard. There is no UI crash path.
 *
 * Hermes bytecode only allows **same-length** byte edits (string-table offsets must not
 * move), so each route gets its last character changed. Patterns are required to be
 * present exactly once (fail-closed), and the bundle's SHA-1 trailer is recomputed.
 */
internal val HUTCH_BLOCKED_AD_ROUTES = listOf(
    // home-screen ad banner feed (27 chars) → same-length READ endpoint 'getCmsOffers'.
    // Rerouting (not 404ing) matters: the ad thunks' catch calls handleNetworkError,
    // which shows a danger banner for any failed request — a 200 with a non-array body
    // keeps the carousel empty AND silent.
    "scapp/adverts/getAdvertData" to "scapp/cmsOffer/getCmsOffers",
    // popup banner message (34 chars) → same-length READ endpoint 'loadComplainPageData'.
    "scapp/dashboard/getAppPopupMessage" to "scapp/support/loadComplainPageData",
)

@Suppress("unused")
val hutchRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Blocks Hutch's server-driven ads (the home banner carousel and the popup " +
        "banner) by breaking their API routes in the Hermes bundle, so ad data is never " +
        "fetched and the ad components render nothing. Hutch bundles no ad SDK; this covers " +
        "the app's own ad delivery.",
    default = true,
) {
    compatibleWith(HUTCH_COMPATIBILITY)

    execute {
        hermesApply(
            HUTCH_BLOCKED_AD_ROUTES.map { (from, to) ->
                from.toByteArray(Charsets.UTF_8) to to.toByteArray(Charsets.UTF_8)
            }.toSet(),
            "$HERMES_BUNDLE_PATH (Hutch ad routes)",
        )
        patchLog(
            "Hutch Remove ads: blocked ${HUTCH_BLOCKED_AD_ROUTES.size} ad route(s) " +
                "in the Hermes bundle.",
        )
    }
}
