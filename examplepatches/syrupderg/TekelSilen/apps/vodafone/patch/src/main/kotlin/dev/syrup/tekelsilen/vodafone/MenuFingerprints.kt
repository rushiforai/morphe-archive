package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.Type
import app.reseam.patch.klass
import app.reseam.patch.method

internal const val TRAY = "com.vodafone.selfservis.core.ui.components.tray.TrayComponent"
internal const val TRAY_MODEL = "com.vodafone.selfservis.core.ui.components.tray.model.TrayModel"

/** Inflates the bottom bar, with or without TOBi depending on its boolean. A bottom sheet logs the same names. */
internal val setUpTray =
    method("setUpTray") {
        strings("bottomSheet1", "tabItem1")
        hasParam(LIST)
    }

/** Runs after the tabs of the bottom bar were filled. The method that fills them takes the list. */
internal val tabsReady =
    method("tabsReady") {
        inClass(klass(TRAY))
        strings("tabItem2", "tabItem3", "tabItem4")
        params()
    }

/** Full screen overlay that holds nothing but the draggable TOBi icon. */
internal const val FLOATING_ASSISTANT = "com.vodafone.selfservis.core.tobi.ui.mva12.TobiContainerCustomView"

/** Adds the floating TOBi icon to the given activity. The shop's own copy takes no page number. */
internal val addFloatingAssistant =
    method("addFloatingAssistant") {
        strings("tobiPageName", "tobi_sp_")
        hasParam(Type.Int)
    }

/** Handles a new message of TOBi: shows it in the bubble, or opens TOBi right away. */
internal val showAssistantMessage =
    method("showAssistantMessage") {
        inClass(homeScreen)
        params(NOTIFY_COUNT)
    }

/** Publishes the shortcuts of the app icon. */
internal val setShortcuts = method("setShortcuts") { strings("shortcut1", "shortcut2", "shortcut3", "shortcut4") }
