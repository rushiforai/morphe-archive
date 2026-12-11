package app.ghostknow.patches.mytvsuper

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_MYTVSUPER

/**
 * Disable all client-side ads in myTV SUPER.
 *
 * The app gates every ad decision through UserSubscriptionManager.isFreeAdUser(),
 * which returns BossUserAccount.getAdFree() — a field set from the Boss API response.
 * Paying subscribers get adFree=true; free/guest accounts get adFree=false.
 *
 * isFreeAdUser() feeds into RemoteConfigAdManager.needCallAd():
 *
 *   isFreeAdUser() == false → needCallAd = true  → show ad
 *   isFreeAdUser() == true  → check VasAdConfig  → ads skipped for all types:
 *                                                   preroll, midroll, postroll,
 *                                                   liveroll, L-shape, GIS, keyup
 *
 * Forcing the reader to always return true makes every client-side ad check a no-op.
 *
 * Note: server-side content access (paid channels, VOD) is enforced by the
 * Authorization token. This patch removes ads only; it does not unlock paid content.
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Removes all client-side ads by reporting the account as a subscriber everywhere the app checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYTVSUPER)
    execute {
        IsFreeAdUserFingerprint.method.returnEarly(true)
    }
}
