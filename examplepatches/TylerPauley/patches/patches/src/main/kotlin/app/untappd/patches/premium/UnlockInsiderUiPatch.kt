package app.untappd.patches.premium

import app.morphe.patcher.patch.patch
import app.untappd.patches.shared.Constants
import app.untappd.patches.shared.HermesBundle

/**
 * Untappd Insiders is the app's subscription tier (`user.is_supporter == 1`). The
 * canonical client state is computed in the Hermes function `useCurrentUser`:
 *
 *   r8 = (user.is_supporter === 1)
 *
 * Flipping that single `StrictEq` opcode to `StrictNeq` makes normal accounts
 * (`is_supporter == 0`) report `isSupporter = true` everywhere `useCurrentUser` is
 * consumed. That unlocks the client-side Insider UI: Insider-only app icons and flairs,
 * saved check-in drafts, the ad-free flag used by the ad components, and suppresses
 * Insider-only upsell branches in those screens.
 *
 * This is NOT a purchase forgery. Entitlements the server validates on each request
 * (account-level Insider status, direct `is_supporter` checks in a few isolated screens,
 * and real-money perks) can still be refused by Untappd's backend. The bundle is pinned
 * and the hot-updater URL is disabled so OTA updates cannot overwrite the bytecode edit.
 */
@Suppress("unused")
val unlockInsiderUiPatch = patch(
    name = "Unlock Insider UI",
    description = "Treats the account as an Insider in the client-side user state (app icons, flairs, saved check-in drafts, ad-free UI). Server-validated perks remain gated.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_UNTAPPD)

    execute {
        HermesBundle.editBundle { bytes ->
            HermesBundle.unlockInsiderUi(bytes)
            HermesBundle.disableOtaUpdates(bytes)
        }
    }
}
