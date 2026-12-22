package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import dev.syrup.tekelsilen.extension.bindings.Filters
import dev.syrup.tekelsilen.extension.bindings.Views
import dev.syrup.tekelsilen.vodafone.settings.MenuSettings
import dev.syrup.tekelsilen.vodafone.settings.OtherSettings
import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings

private val hideTobiSection = section(VodafoneStrings.sectionOther, OtherSettings.hideTobi)

val removeAssistantButton = patch(PatchStrings.removeAssistantButton) {
    description(PatchStrings.removeAssistantButtonDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, hideTobiSection)

    execute {
        // The app has its own bottom bar layout without TOBi.
        gate(OtherSettings.hideTobi) { setUpTray.before { paramOfType(Type.Boolean).assign(bool(false)) } }
        log.info("TOBi: ${setUpTray.descriptor} inflates the bottom bar without TOBi.")
    }
}

val hideAdvantagesTab = patch(PatchStrings.hideAdvantagesTab) {
    description(PatchStrings.hideAdvantagesTabDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionMenus, MenuSettings.hideAdvantages))

    execute {
        val items = klass(TRAY).fieldOfType(LIST)
        val model = klass(TRAY).fieldOfType(TRAY_MODEL)
        gate(MenuSettings.hideAdvantages) {
            tabsReady.before { Filters.hideAdvantagesTab(thisObject.field(items), thisObject.field(model)) }
        }
        log.info("Bottom bar: ${tabsReady.descriptor} hides the Avantajlar tab.")
    }
}

val hideDigitalServices = patch(PatchStrings.hideDigitalServices) {
    description(PatchStrings.hideDigitalServicesDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionMenus, MenuSettings.hideDigitalServices))

    execute {
        val subItems = methodOf("com.vodafone.selfservis.core.ui.components.tray.model.BottomNavigationItem", "getSubItems")
        gate(MenuSettings.hideDigitalServices) { subItems.after { returnValue(Filters.trayItems(result)) } }
        log.info("Bottom bar: ${subItems.descriptor} leaves out Dijital servisler.")
    }
}

val hideFloatingAssistant = patch(PatchStrings.hideFloatingAssistant) {
    description(PatchStrings.hideFloatingAssistantDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, hideTobiSection)

    execute {
        gate(OtherSettings.hideTobi) { addFloatingAssistant.alwaysReturn() }
        log.info("TOBi: ${addFloatingAssistant.descriptor} adds no floating icon.")
        // The shop adds the icon on its own and needs it to exist, so there it is only hidden.
        keepGone(FLOATING_ASSISTANT, OtherSettings.hideTobi)
        gate(OtherSettings.hideTobi) { methodOf(FLOATING_ASSISTANT, "<init>").after { Views.hide(thisObject) } }
    }
}

val hideAssistantBubble = patch(PatchStrings.hideAssistantBubble) {
    description(PatchStrings.hideAssistantBubbleDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, hideTobiSection)

    execute {
        gate(OtherSettings.hideTobi) { showAssistantMessage.alwaysReturn() }
        log.info("TOBi: ${showAssistantMessage.descriptor} shows no messages.")
    }
}

val cleanShortcuts = patch(PatchStrings.cleanShortcuts) {
    description(PatchStrings.cleanShortcutsDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionMenus, MenuSettings.cleanShortcuts))

    execute {
        // The list goes straight to Android's ShortcutManager, which a patch can not hook, so the call is the target.
        gate(MenuSettings.cleanShortcuts) {
            setShortcuts.point { invokeVirtual { name("setDynamicShortcuts") } }
                .captureArgumentAs("shortcuts", 1)
                .before { capture("shortcuts").assign(Filters.shortcuts(capture("shortcuts"))) }
        }
        log.info("Shortcuts: ${setShortcuts.descriptor} leaves out Eğlence and Bana ne var?.")
    }
}
