package app.fyfix.patches.vphoneos.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.fyfix.patches.vphoneos.shared.Constants.COMPATIBILITY_VPHONEOS
import app.fyfix.patches.vphoneos.shared.Constants.COMPATIBILITY_VPHONEOS_TITAN

/**
 * `Lcom/vphonegaga/titan/user/User;->isVip()Z` — the single client-side VIP gate.
 *
 * The app consults it before loading ads (`ADHelper$*.onLoad`), before starting
 * an extra instance (`VPhoneManager.startInstance`, `HomePage*Holder`) and for
 * the accelerated/personal centre features (`PersonalCenterPresenter
 * .shouldSpeedUp`). It is a plain getter over the `User.isVip` field that is
 * populated from the account server, so forcing it to `true` unlocks every
 * local VIP check without touching the purchase flow.
 */
internal object IsVipFingerprint : Fingerprint(
    definingClass = "Lcom/vphonegaga/titan/user/User;",
    name = "isVip",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val unlockVipPatch = bytecodePatch(
    name = "Unlock VPhoneOS VIP",
    description = "Unlocks the VIP state the app checks before loading ads, " +
        "starting extra instances and enabling the accelerated personal-centre " +
        "features, so the client treats the account as a VIP.",
    default = true,
) {
    // Both the Play build and the "website version" share the same code namespace.
    compatibleWith(COMPATIBILITY_VPHONEOS, COMPATIBILITY_VPHONEOS_TITAN)

    execute {
        IsVipFingerprint.method.returnEarly(true)
    }
}
