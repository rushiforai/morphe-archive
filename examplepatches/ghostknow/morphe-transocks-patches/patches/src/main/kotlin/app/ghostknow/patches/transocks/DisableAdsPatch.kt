package app.ghostknow.patches.transocks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patcher.util.returnEarly
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_TRANSOCKS

/**
 * Disable all client-side ads.
 *
 * The app keeps the VIP flag in three places, and since 4.4.6 the newer UI
 * layers read from two of them that the old patch missed:
 *
 *  1. AppPreferences.isVip() — the SharedPreferences boolean "isVip", read by
 *     every ad gate, isNeedUseAdLogic and the splash/restart ads.
 *  2. AppCache.isVip(): java.lang.Boolean — an in-memory cache written from
 *     the API responses. Newer gates read through it instead of the
 *     preference: the router control page's "非VIP" dialog (and its 续费
 *     button), the line-selection dialog, the auto-VIP-line toast and the
 *     isVIP connection-log field.
 *  3. GetMiscInfoResponse.getExpired() / LoginResponse.getExpired() — the API
 *     models. The UI compares getExpired() directly against Boolean.FALSE
 *     (account tier banner, 到期日 labels) and UserRepository persists
 *     setVip(!expired) from the models.
 *
 * Forcing all readers to VIP makes every client-side ad check a no-op and
 * renders the account as VIP everywhere.
 *
 * Note: server-side VIP line access is enforced by the Authorization token.
 * This patch removes ads and client-side VIP gates only; it does not unlock
 * paid proxy lines (connecting to one still returns MEMBERSHIP_EXPIRED).
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Removes all client-side ads and VIP dialogs by reporting the account as VIP everywhere the app checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRANSOCKS)
    execute {
        // Gate 1: the preference reader — every ad gate and isNeedUseAdLogic.
        IsVipFingerprint.method.returnEarly(true)

        // Gate 2: the in-memory cache reader — router/line dialogs and UI gates.
        // The cached Boolean may hold FALSE even for VIP accounts, so force TRUE.
        AppCacheIsVipFingerprint.method.returnBoxedBooleanEarly(true)

        // Gate 3: the API model getters, read directly by the account and
        // router UI, and persisted back into the cache by UserRepository.
        // "not expired" == VIP for both models.
        GetMiscInfoExpiredFingerprint.method.returnBoxedBooleanEarly(false)
        LoginResponseExpiredFingerprint.method.returnEarly(false)
        LoginResponseIsVipFingerprint.method.returnEarly(true)
    }
}