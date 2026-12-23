package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import app.reseam.patch.settings.whenEnabled
import dev.syrup.tekelsilen.extension.bindings.Filters
import dev.syrup.tekelsilen.vodafone.settings.AdSettings
import dev.syrup.tekelsilen.vodafone.settings.OtherSettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings

val disablePopups = patch(PatchStrings.disablePopups) {
    description(PatchStrings.disablePopupsDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionAds, AdSettings.disablePopups))

    execute {
        val setting = AdSettings.disablePopups
        // The dialog class itself is left alone, because the shop also uses it for its own pages.
        returnNull(popupResponses, setting)
        gate(setting) {
            // The generic popup listener forwards null to this method, which would crash on it.
            showInAppPopup.alwaysReturn()
            log.info("Popups: ${showInAppPopup.descriptor} shows nothing.")
            showRateUs.alwaysReturn()
            log.info("Popups: ${showRateUs.descriptor} never asks for a rating.")
            netmeraPopups.forEach {
                it.alwaysReturn()
                log.info("Popups: ${it.descriptor} shows nothing.")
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
        notifyNotification.before { whenFalse(Filters.isTariffNotification(paramOfType(PUSH))) { returnVoid() } }
        log.info("Notifications: ${notifyNotification.descriptor} only shows tariff notifications.")

        inboxNotifications.after { returnValue(Filters.tariffNotifications(result)) }
        log.info("Notifications: ${inboxNotifications.descriptor} only lists tariff notifications.")

        val tabs = showNotificationTabs.all
        check(tabs.size == 2) { "Expected two methods that show the notification tabs, found ${tabs.size}" }
        showNotificationTabs.forEach {
            before { paramOfType(LIST).assign(Filters.tariffCategory(paramOfType(LIST))) }
            log.info("Notifications: $descriptor only shows the tariff category.")
        }

        gate(setting) {
            // Messages sent around Vodafone's push service have no category at all.
            showFirebaseNotification.alwaysReturn()
            log.info("Notifications: ${showFirebaseNotification.descriptor} shows nothing.")
        }

        // The number of unread notifications in the account menu.
        unreadCategories.before { whenEnabled(setting) { returnValue(Filters.tariffCategoryIds()) } }
        log.info("Notifications: ${unreadCategories.descriptor} only counts the tariff category.")
    }
}
