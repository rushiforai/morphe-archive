/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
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
    "com.facebook.messaging.business.pagereviewupsell.plugins.BusinessPagereviewupsellKillSwitch",
    "com.facebook.messaging.business.plugins.quickpromotion.BusinessQuickpromotionKillSwitch",
)

@Suppress("unused")
val hideInboxPromotionsPatch = bytecodePatch(
    name = "Strip inbox promo banners",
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
    name = "Strip in-thread sponsor promos",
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
