package app.untappd.patches.ui

import app.morphe.patcher.patch.patch
import app.untappd.patches.shared.Constants
import app.untappd.patches.shared.HermesBundle

/**
 * The React Native bundle registers a `DevSettingsModal` screen and wraps its entry
 * points in a `DevSettingsGate` that only renders for beta builds (`IS_BETA`) or super
 * admins. The gate is a single Hermes bytecode function (`DevSettingsGate`):
 *
 *   r4 = IS_BETA
 *   if (r4) goto render
 *   r4 = isSuperAdmin
 *
 * Replacing `r4 = isSuperAdmin` with `r4 = true` makes the gate always render, revealing
 * the hidden Dev Settings entry in Settings (Map location override, Clear shop store
 * persist data, Reset Discover/personalization onboarding, Show Fake Promos/Badges,
 * Screenshot test tools, RevenueCat paywall preview, and the AppLovin MAX debugger).
 *
 * This requires the built-in JS bundle, so the hot-updater URL is pointed at a dead
 * worker while this patch is applied.
 */
@Suppress("unused")
val showDevSettingsPatch = patch(
    name = "Show hidden dev settings",
    description = "Reveals the hidden Dev Settings screen in Settings, including location override, promo/badge test toggles and onboarding resets.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_UNTAPPD)

    execute {
        HermesBundle.editBundle { bytes ->
            HermesBundle.alwaysShowDevSettings(bytes)
            HermesBundle.disableOtaUpdates(bytes)
        }
    }
}
