package app.lowmist.patches.telegramx.names

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.menu.addMenuItem
import app.lowmist.patches.telegramx.misc.menu.menuHookPatch
import app.lowmist.patches.telegramx.misc.settings.addId
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.addStrings
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val customNamesPatch = patch(
    name = "Custom channel names",
    description = "Adds an option to the menu of channels and groups to give them another name that only you see."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch,
        menuHookPatch
    )

    execute {
        addId("lowmist_custom_name")
        addStrings(
            "lowmist_custom_name" to "Custom name",
            "lowmist_custom_name_message" to "Only you see this name. It is saved on this device.",
            "lowmist_custom_name_remove" to "Remove",
            "lowmist_custom_names_search" to "Search channels and groups",
            "lowmist_custom_names_empty" to "No channels or groups found",
            "lowmist_channel" to "Channel",
            "lowmist_group" to "Group"
        )
        addSetting(
            key = "lowmist_custom_names",
            title = "Custom names",
            summary = "Give channels and groups another name that only you see"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/names/CustomNamesPatch;")
        addMenuItem("$EXTENSION_PACKAGE/names/CustomNameMenuItem;")
    }
}
