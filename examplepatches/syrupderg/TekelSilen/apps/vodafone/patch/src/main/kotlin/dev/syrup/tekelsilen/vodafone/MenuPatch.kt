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
        gate(MenuSettings.hideAdvantages) {
            tabsReady.before { Filters.hideAdvantagesTab(thisObject.field(trayItems), thisObject.field(trayModel)) }
        }
        log.info("Bottom bar: ${tabsReady.descriptor} hides the Avantajlar tab.")
    }
}

val hideDigitalServices = patch(PatchStrings.hideDigitalServices) {
    description(PatchStrings.hideDigitalServicesDescription)
    compatibleWith(VODAFONE)
    settings(vodafoneSettings, section(VodafoneStrings.sectionMenus, MenuSettings.hideDigitalServices))

    execute {
        gate(MenuSettings.hideDigitalServices) { traySubItems.after { returnValue(Filters.trayItems(result)) } }
        log.info("Bottom bar: ${traySubItems.descriptor} leaves out Dijital servisler.")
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
        gate(OtherSettings.hideTobi) { createFloatingAssistant.after { Views.hide(thisObject) } }
        log.info("TOBi: ${createFloatingAssistant.descriptor} starts hidden in the shop.")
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
        // The extension checks the setting itself.
        val calls =
            bytecode.redirectCalls("android.content.pm.ShortcutManager", "setDynamicShortcuts", Filters.setDynamicShortcuts)
        check(calls > 0) { "The app publishes no shortcuts" }
        log.info("Shortcuts: setDynamicShortcuts leaves out Eğlence and Bana ne var? ($calls redirected).")
    }
}
