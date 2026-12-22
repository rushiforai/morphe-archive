package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import app.reseam.patch.settings.whenEnabled
import dev.syrup.tekelsilen.extension.bindings.Filters
import dev.syrup.tekelsilen.vodafone.settings.AdSettings
import dev.syrup.tekelsilen.vodafone.settings.OtherSettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings

/** Netmera is the push provider. Opening a notification takes a different path and still works. */
private val netmeraPopups =
    listOf(
        "com.netmera.PushManager" to "handlePopup",
        "com.netmera.PushManager" to "handleInAppMessage",
        "com.netmera.NetmeraExecutor" to "showPopupIfHasAny",
        "com.netmera.NetmeraExecutor" to "showInAppMessageIfHasAny",
    )

val disablePopups = patch(PatchStrings.disablePopups) {
    description(PatchStrings.disablePopupsDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionAds, AdSettings.disablePopups))

    execute {
        val setting = AdSettings.disablePopups
        // The dialog class itself is left alone, because the shop also uses it for its own pages.
        listOf(HOME_RESPONSE, FIXED_HOME_RESPONSE, BUSINESS_HOME_RESPONSE, IN_APP_RESPONSE)
            .forEach { returnNull(it, "getInAppResponse", setting = setting) }
        gate(setting) {
            // The generic popup listener forwards null to this method, which would crash on it.
            showInAppPopup.alwaysReturn()
            log.info("Popups: ${showInAppPopup.descriptor} shows nothing.")
            showRateUs.alwaysReturn()
            log.info("Popups: ${showRateUs.descriptor} never asks for a rating.")
            netmeraPopups.forEach { (owner, name) ->
                val target = methodOf(owner, name)
                target.alwaysReturn()
                log.info("Popups: ${target.descriptor} shows nothing.")
            }
        }
    }
}

val limitNotifications = patch(PatchStrings.limitNotifications) {
    description(PatchStrings.limitNotificationsDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionOther, OtherSettings.tariffNotifications))

    execute {
        val setting = OtherSettings.tariffNotifications
        // The extension checks the setting itself, so that it can keep the tariff notifications.
        val notify = methodOf("com.netmera.NMNotificationHelper", "notifyNotification")
        notify.before { whenFalse(Filters.isTariffNotification(param(0))) { returnVoid() } }
        log.info("Notifications: ${notify.descriptor} only shows tariff notifications.")

        val inbox = methodOf("com.netmera.NetmeraInbox", "pushObjects")
        inbox.after { returnValue(Filters.tariffNotifications(result)) }
        log.info("Notifications: ${inbox.descriptor} only lists tariff notifications.")

        val tabs = showNotificationTabs.all
        check(tabs.size == 2) { "Expected two methods that show the notification tabs, found ${tabs.size}" }
        showNotificationTabs.forEach {
            before { param(0).assign(Filters.tariffCategory(param(0))) }
            log.info("Notifications: $descriptor only shows the tariff category.")
        }

        gate(setting) {
            // Messages sent around Vodafone's push service have no category at all.
            val firebase = methodOf("com.google.firebase.messaging.DisplayNotification", "showNotification")
            firebase.alwaysReturn()
            log.info("Notifications: ${firebase.descriptor} shows nothing.")
        }

        // The number of unread notifications in the account menu.
        val unread = methodOf("com.netmera.data.NMInboxStatusCountFilter", "getCategoryList")
        unread.before { whenEnabled(setting) { returnValue(Filters.tariffCategoryIds()) } }
        log.info("Notifications: ${unread.descriptor} only counts the tariff category.")
    }
}
