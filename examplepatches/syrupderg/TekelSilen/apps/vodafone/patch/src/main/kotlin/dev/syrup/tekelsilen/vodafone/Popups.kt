package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.dex.typeRef
import dev.syrup.tekelsilen.extension.bindings.Filters

/** Opens the full screen web popup on top of any screen. */
private val showInAppPopup =
    method("showInAppPopup") {
        strings("InAppPopUpFragment")
        returns(Type.Void)
        params("com.vodafone.selfservis.core.analytics.tealium.model.GetInAppItems")
    }

/** Opens the "rate us" sheet after every few app launches. */
private val showRateUs =
    method("showRateUs") {
        strings("rateUsAppOpenLastDate", "isMarketDirection")
        returns(Type.Void)
    }

val disablePopups = patch(PatchStrings.disablePopups) {
    description(PatchStrings.disablePopupsDescription)
    compatibleWith(VODAFONE)

    execute {
        val switch = "disable_popups"
        offerSwitch(switch)
        // The dialog class itself is left alone, because the shop also uses it for its own pages.
        listOf(HOME_RESPONSE, FIXED_HOME_RESPONSE, BUSINESS_HOME_RESPONSE, IN_APP_RESPONSE)
            .forEach { returnNull(it, "getInAppResponse", switch = switch) }
        // The generic popup listener forwards null to this method, which would crash on it.
        showInAppPopup.disable(switch)
        showRateUs.disable(switch)
        // Netmera is the push provider. Opening a notification takes a different path and still works.
        methodOf("com.netmera.PushManager", "handlePopup").disable(switch)
        methodOf("com.netmera.PushManager", "handleInAppMessage").disable(switch)
        methodOf("com.netmera.NetmeraExecutor", "showPopupIfHasAny").disable(switch)
        methodOf("com.netmera.NetmeraExecutor", "showInAppMessageIfHasAny").disable(switch)
    }
}

private const val NOTIFICATION_TAB = "Lcom/vodafone/selfservis/feature/squad/care/model/notification/NotificationTab;"

/** Turns the categories into the tabs of "Bildirimlerim". One copy opens the page, the other returns to it. */
private val showNotificationTabs =
    methods("showNotificationTabs") {
        strings("categoryPreferenceList")
        returns(Type.Void)
        params(LIST)
        custom { name == "onSuccess" && instructions.any { it.typeRef == NOTIFICATION_TAB } }
    }

val limitNotifications = patch(PatchStrings.limitNotifications) {
    description(PatchStrings.limitNotificationsDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("tariff_notifications")
        methodOf("com.netmera.NMNotificationHelper", "notifyNotification").before {
            whenFalse(Filters.isTariffNotification(param(0))) { returnVoid() }
        }
        // Messages sent around Vodafone's push service have no category at all.
        methodOf("com.google.firebase.messaging.DisplayNotification", "showNotification").disable("tariff_notifications")
        methodOf("com.netmera.NetmeraInbox", "pushObjects").after { returnValue(Filters.tariffNotifications(result)) }

        var pages = 0
        showNotificationTabs.forEach {
            before { param(0).assign(Filters.tariffCategory(param(0))) }
            pages++
        }
        check(pages == 2) { "Expected two methods that show the notification tabs, found $pages" }

        // The number of unread notifications in the account menu.
        methodOf("com.netmera.data.NMInboxStatusCountFilter", "getCategoryList").before {
            whenOn("tariff_notifications") { returnValue(Filters.tariffCategoryIds()) }
        }
    }
}
