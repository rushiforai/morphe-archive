package app.lowmist.patches.telegramx.ads

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.addTdlibInterceptor
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.patch.patch

@Suppress("unused")
val removeSponsoredMessagesPatch = patch(
    name = "Remove Telegram X sponsored messages",
    description = "Removes sponsored messages, search results and video ads, and the channel a proxy adds to the chat list."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch
    )

    execute {
        addSetting(
            key = "lowmist_hide_sponsored_messages",
            title = "Hide sponsored messages",
            summary = "Ads in channels, search results and videos are not requested"
        )
        addSetting(
            key = "lowmist_hide_proxy_sponsor",
            title = "Hide proxy sponsor",
            summary = "Hides the channel that a proxy adds to the top of the chat list"
        )
        addTdlibInterceptor("$EXTENSION_PACKAGE/ads/SponsoredMessagesPatch;")
    }
}
