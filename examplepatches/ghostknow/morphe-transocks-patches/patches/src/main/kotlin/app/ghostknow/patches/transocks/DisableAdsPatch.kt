package app.ghostknow.patches.transocks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_TRANSOCKS

/**
 * Disable all client-side ads.
 *
 * The app stores VIP status as a SharedPreferences boolean, key "isVip", written from
 * the login/refresh API response (LoginResponse.expired == false) and read back through
 * AppPreferences.isVip(). Every ad gate in the app queries this one method:
 *
 *  - isNeedUseAdLogic AtomicBoolean (set to !isVip() after each user-info refresh)
 *  - fullscreen interstitial ads after connecting to a free line
 *  - splash / restart open ads in MainActivity
 *  - in-feed banner ads throughout the app
 *  - the VIP badge and line-selector UI
 *
 * Forcing the reader to always return true makes every client-side ad check a no-op.
 *
 * Note: server-side VIP line access is enforced by the Authorization token. This patch
 * removes ads only; it does not unlock paid proxy lines.
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Removes all client-side ads by reporting the account as VIP everywhere the app checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRANSOCKS)
    execute {
        // The single gateway for every ad decision in the app.
        IsVipFingerprint.method.returnEarly(true)
    }
}
