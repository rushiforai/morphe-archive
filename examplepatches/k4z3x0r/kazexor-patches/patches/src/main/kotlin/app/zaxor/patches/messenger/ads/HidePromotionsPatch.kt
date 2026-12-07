// patches/src/main/kotlin/app/zaxor/patches/messenger/ads/HidePromotionsPatch.kt
package app.zaxor.patches.messenger.ads

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_ADS_AI
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

private val INBOX_PROMO_GATES = setOf(
    "com.facebook.messaging.quickpromotion.plugins.threadlist.QuickpromotionThreadlistKillSwitch",
    "com.facebook.messaging.quickpromotion.plugins.threadlistmsys.QuickpromotionThreadlistmsysKillSwitch",
)

private val CHAT_PROMO_GATES = setOf(
    "com.facebook.messaging.quickpromotion.plugins.threadview.QuickpromotionThreadviewKillSwitch",
    "com.facebook.messaging.quickpromotion.plugins.threadviewmsys.QuickpromotionThreadviewmsysKillSwitch",
)

private val EVENT_PROMO_GATES = setOf(
    "com.facebook.messaging.events.plugins.qp.EventsQpKillSwitch",
)

@Suppress("unused")
val hideInboxPromotionsPatch = bytecodePatch(
    name = "Hide inbox promotions",
    description = "Hides QuickPromotion banners in your Messenger thread list. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_INBOX_PROMOTIONS)
        hookPluginGates(MessengerFeatureId.HIDE_INBOX_PROMOTIONS, INBOX_PROMO_GATES, required = true)
    }
}

@Suppress("unused")
val hideChatPromotionsPatch = bytecodePatch(
    name = "Hide chat promotions",
    description = "Hides QuickPromotion banners inside open conversations. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_CHAT_PROMOTIONS)
        hookPluginGates(MessengerFeatureId.HIDE_CHAT_PROMOTIONS, CHAT_PROMO_GATES, required = true)
    }
}

@Suppress("unused")
val hideEventPromotionsPatch = bytecodePatch(
    name = "Hide event promotions",
    description = "Hides Meta event promotion cards and upsell prompts. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_EVENT_PROMOTIONS)
        hookPluginGates(MessengerFeatureId.HIDE_EVENT_PROMOTIONS, EVENT_PROMO_GATES, required = true)
    }
}
