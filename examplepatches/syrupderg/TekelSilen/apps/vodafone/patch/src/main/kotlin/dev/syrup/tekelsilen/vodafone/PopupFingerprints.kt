package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.method
import app.reseam.patch.methods

/** Opens the full screen web popup on top of any screen. */
internal val showInAppPopup =
    method("showInAppPopup") {
        strings("InAppPopUpFragment")
        hasParam("com.vodafone.selfservis.core.analytics.tealium.model.GetInAppItems")
    }

/** Opens the "rate us" sheet after every few app launches. */
internal val showRateUs = method("showRateUs") { strings("rateUsAppOpenLastDate", "isMarketDirection") }

/** Turns the categories into the tabs of "Bildirimlerim". One copy opens the page, the other returns to it. */
internal val showNotificationTabs =
    methods("showNotificationTabs") {
        strings("categoryPreferenceList")
        name("onSuccess")
    }
