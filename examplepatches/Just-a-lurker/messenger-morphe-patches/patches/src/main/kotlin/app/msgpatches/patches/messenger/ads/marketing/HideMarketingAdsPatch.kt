package app.msgpatches.patches.messenger.ads.marketing

import app.morphe.patcher.patch.bytecodePatch
import app.msgpatches.patches.messenger.shared.disablePluginGates
import app.msgpatches.patches.shared.Constants.COMPATIBILITY_MESSENGER

private const val PATCH = "Hide business and marketing ads"

@Suppress("unused")
val hideMarketingAdsPatch = bytecodePatch(
    name = PATCH,
    description = "Disables Messenger marketing messages, business marketing messaging, Click-to-Messenger " +
        "ad context banners, and professional-mode ad creation entry points.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)

    execute {
        disablePluginGates(
            PATCH,
            "com.facebook.messaging.business.marketingmessaging.plugins.BusinessMarketingmessagingKillSwitch",
            "com.facebook.messaging.business.plugins.marketingmessaging.BusinessMarketingmessagingKillSwitch",
            "com.facebook.messaging.marketingmessages.plugins.MarketingmessagesKillSwitch",
            "com.facebook.messaging.business.ads.plugins.core.BusinessAdsCoreKillSwitch",
            "com.facebook.messaging.nativepagereply.plugins.adscontextprovider.AdsContextProviderKillSwitch",
            "messaging.nativepagereply.adscontextprovider.AdsContextProviderKillSwitch",
            "com.facebook.messaging.navigation.plugins.promodeadscreationfolder.NavigationPromodeadscreationfolderKillSwitch",
            "messaging.navigation.promodeadscreationfolder.NavigationPromodeadscreationfolderKillSwitch",
        )
    }
}
