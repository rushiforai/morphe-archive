package app.brokenn.patches.bluetoothwidget.ui

import app.brokenn.patches.bluetoothwidget.shared.Constants.COMPATIBILITY_BLUETOOTH_WIDGET
import app.brokenn.patches.bluetoothwidget.shared.DRAWER_MENU
import app.brokenn.patches.bluetoothwidget.shared.hideDrawerItems
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val cleanUpSidebarPatch = resourcePatch(
    name = "Clean up sidebar",
    description = "Hides the app wizard, Facebook, feedback and rate this app entries in the sidebar.",
) {
    compatibleWith(COMPATIBILITY_BLUETOOTH_WIDGET)

    execute {
        document(DRAWER_MENU).use { menu ->
            menu.hideDrawerItems("nav_appWizard", "nav_facebook", "nav_feedback", "nav_rating")
        }
    }
}
