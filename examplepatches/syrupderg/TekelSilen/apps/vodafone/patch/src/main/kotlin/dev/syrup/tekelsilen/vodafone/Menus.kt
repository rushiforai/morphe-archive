package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import dev.syrup.tekelsilen.extension.bindings.Filters

// Bottom bar

private const val TRAY = "com.vodafone.selfservis.core.ui.components.tray.TrayComponent"
private const val TRAY_MODEL = "com.vodafone.selfservis.core.ui.components.tray.model.TrayModel"

/** Inflates the bottom bar, with or without TOBi depending on the boolean. */
private val setUpTray =
    method("setUpTray") {
        strings("bottomSheet1", "tabItem1")
        returns(Type.Void)
        paramCount(4)
        param(1, LIST)
        param(2, Type.Boolean)
        param(3, Type.String)
    }

/** Runs after the tabs of the bottom bar were filled. */
private val tabsReady =
    method("tabsReady") {
        inClass(klass(TRAY))
        strings("tabItem2", "tabItem3", "tabItem4")
        returns(Type.Void)
        params()
    }

val removeAssistantButton = patch(PatchStrings.removeAssistantButton) {
    description(PatchStrings.removeAssistantButtonDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("hide_tobi")
        // The app has its own bottom bar layout without TOBi.
        setUpTray.before { whenOn("hide_tobi") { param(2).assign(bool(false)) } }
    }
}

val hideAdvantagesTab = patch(PatchStrings.hideAdvantagesTab) {
    description(PatchStrings.hideAdvantagesTabDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("hide_advantages")
        val items = klass(TRAY).fieldOfType(LIST)
        val model = klass(TRAY).fieldOfType(TRAY_MODEL)
        tabsReady.before { Filters.hideAdvantagesTab(thisObject.field(items), thisObject.field(model)) }
    }
}

val hideDigitalServices = patch(PatchStrings.hideDigitalServices) {
    description(PatchStrings.hideDigitalServicesDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("hide_digital_services")
        methodOf("com.vodafone.selfservis.core.ui.components.tray.model.BottomNavigationItem", "getSubItems")
            .after { returnValue(Filters.trayItems(result)) }
    }
}

// TOBi

/** Full screen overlay that holds nothing but the draggable TOBi icon. */
private const val FLOATING_ASSISTANT = "com.vodafone.selfservis.core.tobi.ui.mva12.TobiContainerCustomView"

/** Adds the floating TOBi icon to the given activity. */
private val addFloatingAssistant =
    method("addFloatingAssistant") {
        strings("tobiPageName", "tobi_sp_")
        returns(Type.Void)
        paramCount(3)
        param(1, Type.Int)
        param(2, Type.String)
    }

val hideFloatingAssistant = patch(PatchStrings.hideFloatingAssistant) {
    description(PatchStrings.hideFloatingAssistantDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("hide_tobi")
        addFloatingAssistant.disable("hide_tobi")
        // The shop adds the icon on its own and needs it to exist, so there it is only hidden.
        keepGone(FLOATING_ASSISTANT, "hide_tobi")
        methodOf(FLOATING_ASSISTANT, "<init>").after { whenOn("hide_tobi") { thisObject.hide(this) } }
    }
}

private const val NOTIFY_COUNT = "com.vodafone.selfservis.core.model.data.api.NotifyCount"

/** Opens the TOBi assistant from the home screen. Only used to find the class of the home screen. */
private val openAssistant =
    method("openAssistant") {
        strings("_hide_new_")
        returns(Type.Void)
        paramCount(4)
        param(1, NOTIFY_COUNT)
        param(2, "kotlin.jvm.functions.Function0")
        param(3, Type.Int)
    }

/** Handles a new message of TOBi: shows it in the bubble, or opens TOBi right away. */
private val showAssistantMessage =
    method("showAssistantMessage") {
        inClass(classTarget("home") { openAssistant.method.classDef })
        returns(Type.Void)
        params(NOTIFY_COUNT)
    }

val hideAssistantBubble = patch(PatchStrings.hideAssistantBubble) {
    description(PatchStrings.hideAssistantBubbleDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("hide_tobi")
        showAssistantMessage.disable("hide_tobi")
    }
}

// App icon

private val setShortcuts = method("setShortcuts") { strings("shortcut1", "shortcut2", "shortcut3", "shortcut4") }

val cleanShortcuts = patch(PatchStrings.cleanShortcuts) {
    description(PatchStrings.cleanShortcutsDescription)
    compatibleWith(VODAFONE)

    execute {
        offerSwitch("clean_shortcuts")
        setShortcuts.point { invokeVirtual { name("setDynamicShortcuts") } }
            .captureArgumentAs("shortcuts", 1)
            .before { capture("shortcuts").assign(Filters.shortcuts(capture("shortcuts"))) }
    }
}
