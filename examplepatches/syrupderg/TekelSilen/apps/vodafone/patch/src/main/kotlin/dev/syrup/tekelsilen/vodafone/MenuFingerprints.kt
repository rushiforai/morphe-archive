package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.Type
import app.reseam.patch.fieldOfType
import app.reseam.patch.klass
import app.reseam.patch.method

private const val TRAY = "com.vodafone.selfservis.core.ui.components.tray.TrayComponent"
private const val TRAY_MODEL = "com.vodafone.selfservis.core.ui.components.tray.model"

/** Inflates the bottom bar, with or without TOBi depending on its boolean. A bottom sheet logs the same names. */
internal val setUpTray =
    method("setUpTray") {
        strings("bottomSheet1")
        hasParam(LIST)
    }

/** Runs after the tabs of the bottom bar were filled. The method that fills them takes the list. */
internal val tabsReady =
    method("tabsReady") {
        inClass(klass(TRAY))
        strings("tabItem2")
        params()
    }

/** The entries of the bottom bar, and the views that show them. */
internal val trayItems = klass(TRAY).fieldOfType(LIST)
internal val trayModel = klass(TRAY).fieldOfType("$TRAY_MODEL.TrayModel")

/** The entries of the sheet that a tab of the bottom bar opens. */
internal val traySubItems = methodOf("$TRAY_MODEL.BottomNavigationItem", "getSubItems")

/** Full screen overlay that holds nothing but the draggable TOBi icon. */
internal const val FLOATING_ASSISTANT = "com.vodafone.selfservis.core.tobi.ui.mva12.TobiContainerCustomView"
internal val createFloatingAssistant = methodOf(FLOATING_ASSISTANT, "<init>")

/** Adds the floating TOBi icon to the given activity. The shop's own copy takes no page number. */
internal val addFloatingAssistant =
    method("addFloatingAssistant") {
        strings("tobi_sp_")
        hasParam(Type.Int)
    }

/** Handles a new message of TOBi: shows it in the bubble, or opens TOBi right away. */
internal val showAssistantMessage =
    method("showAssistantMessage") {
        inClass(homeScreen)
        params(NOTIFY_COUNT)
    }
