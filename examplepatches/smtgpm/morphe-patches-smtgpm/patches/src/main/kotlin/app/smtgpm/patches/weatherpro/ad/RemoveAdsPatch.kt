/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.weatherpro.ad

import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.shared.enableWebBlocking
import app.smtgpm.patches.shared.manifestPrivacyPatch
import app.smtgpm.patches.shared.webBlockerPatch
import app.smtgpm.patches.weatherpro.shared.APPLICATION_STARTER
import app.smtgpm.patches.weatherpro.shared.Constants.COMPATIBILITY_WEATHERPRO
import app.smtgpm.patches.weatherpro.shared.Constants.PACKAGE_NAME
import app.smtgpm.patches.weatherpro.shared.USER_SETTINGS
import app.smtgpm.patches.weatherpro.shared.returnEarly

/**
 * WeatherPro shows a Google AdMob banner under the home screen, AdMob and Taboola cards between
 * the weather cards, and Google's consent form (UMP) for the ads. The app checks
 * UserSettings.getIsAdsFreeUser (the "ads free" purchase) before each of them, so that getter
 * returns true; the premium features stay locked. Taboola, which the app starts for everyone, is
 * not started; the provider that starts AdMob with the process is removed.
 */
@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the banner and the ad cards, and the consent form that comes with them.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERPRO)

    dependsOn(
        manifestPrivacyPatch(
            PACKAGE_NAME,
            components = setOf("com.google.android.gms.ads.MobileAdsInitProvider"),
        ),
        webBlockerPatch,
    )

    execute {
        returnEarly(USER_SETTINGS, "getIsAdsFreeUser", value = true)
        returnEarly(APPLICATION_STARTER, "initTaboola")
        enableWebBlocking("blockAds")
    }
}
