package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.MethodTarget
import app.reseam.patch.method
import app.reseam.patch.methods

/** The popup in each of the responses that can hold one. */
internal val popupResponses: List<MethodTarget> =
    listOf(HOME_RESPONSE, FIXED_HOME_RESPONSE, BUSINESS_HOME_RESPONSE, IN_APP_RESPONSE)
        .map { methodOf(it, "getInAppResponse") }

/** Netmera is the push provider. Opening a notification takes a different path and still works. */
internal val netmeraPopups =
    methodsOf("com.netmera.PushManager", "handlePopup", "handleInAppMessage") +
        methodsOf("com.netmera.NetmeraExecutor", "showPopupIfHasAny", "showInAppMessageIfHasAny")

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
    }

internal const val PUSH = "com.netmera.NetmeraPushObject"
internal val notifyNotification = methodOf("com.netmera.NMNotificationHelper", "notifyNotification")

/** The notifications that "Bildirimlerim" lists. */
internal val inboxNotifications = methodOf("com.netmera.NetmeraInbox", "pushObjects")

/** The categories whose unread notifications the account menu counts. */
internal val unreadCategories = methodOf("com.netmera.data.NMInboxStatusCountFilter", "getCategoryList")

/** Shows messages that were sent around Vodafone's push service. */
internal val showFirebaseNotification =
    methodOf("com.google.firebase.messaging.DisplayNotification", "showNotification")
