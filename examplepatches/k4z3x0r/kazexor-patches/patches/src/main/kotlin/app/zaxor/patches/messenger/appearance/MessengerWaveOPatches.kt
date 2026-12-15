/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/MessengerWaveOPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave O: FULL APEX iOS 27.3 RC + Daily Utility Suite (6 curated patches covering 12 Hub toggles -> 200 total Messenger patches)

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.conversations.smartAutoReplyPatch
import app.zaxor.patches.messenger.privacy.x0rIosCallIslandPatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_TRACKING
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rIosDynamicIslandLiveSuitePatch = bytecodePatch(
    name = "iOS 27 Dynamic Island Live Activity suite",
    description = "Adds a live ticking MM:SS ongoing-call island pill while multitasking plus an incoming Message Dynamic Island with inline RemoteInput ghost quick reply. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch, x0rIosCallIslandPatch, smartAutoReplyPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_IOS_ONGOING_CALL_PILL)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_IOS_MESSAGE_ISLAND)
    }
}

@Suppress("unused")
val x0rIosLiquidGlassBubblesSuitePatch = bytecodePatch(
    name = "iOS 27 Liquid Glass bubbles & reactions",
    description = "Upgrades chat message bubbles, long-press emoji reaction trays, inbox Story rings, and iOS 27 Taptic micro-haptics with translucent optical Liquid Glass polish. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_LIQUID_GLASS_CHAT_BUBBLES)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_LIQUID_GLASS_REACTION_PILL)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_AURORA_STORY_RINGS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_IOS_TAPTIC_HAPTICS)
    }
}

@Suppress("unused")
val x0rIosGlassPinRecallGuardPatch = bytecodePatch(
    name = "iOS 27 Liquid Glass PIN & recall guard",
    description = "Provides a translucent circular iPhone-style Liquid Glass passcode keypad plus a local countdown reminder to unsend sensitive messages. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_IOS_GLASS_PIN_LOCK)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SENSITIVE_RECALL_TIMER)
    }
}

@Suppress("unused")
val x0rSmartCallGroupNoiseShieldPatch = bytecodePatch(
    name = "Smart call & group noise shield",
    description = "Combines VIP keyword-only group alert filtering, stranger/spam call shielding, and automatic Bluetooth/gaming busy replies via individual Hub switches. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch, smartAutoReplyPatch, x0rIosCallIslandPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_VIP_GROUP_KEYWORD_FILTER)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_STRANGER_CALL_SHIELD)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_DRIVING_GAMING_RESPONDER)
    }
}

@Suppress("unused")
val x0rCrossAppRefPinPatch = bytecodePatch(
    name = "Cross-app floating reference pin",
    description = "Pins clipboard text (bank accounts, addresses, order IDs) into a draggable Liquid Glass mini-card floating over other apps with 1-tap copy. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CROSS_APP_REF_PIN)
    }
}

@Suppress("unused")
val x0rStorageChatInsightsPatch = bytecodePatch(
    name = "On-device storage & chat insights",
    description = "Runs a 100% offline local scan breaking down cached photos, videos, voice notes, and temporary files with zero telemetry. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_STORAGE_CHAT_INSIGHTS)
    }
}
