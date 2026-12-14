/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/MessengerWaveIPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave I: Tab Navigation & Layout Studio (3 curated suites covering 14 Hub toggles)

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureStoryRingHooked
import app.zaxor.patches.messenger.shared.ensureTabConfigHooked
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

private val CLASSIC_EMOJI_GATES = setOf(
    "com.facebook.messaging.emoji.plugins.expression.EmojiExpressionKillSwitch",
    "com.facebook.messaging.suggestedkeyboard.plugins.core.SuggestedkeyboardCoreKillSwitch",
)

@Suppress("unused")
val x0rBottomNavTabLayoutStudioPatch = bytecodePatch(
    name = "Bottom navigation tab layout studio",
    description = "Unlocks granular live switches in Messenger Aurora Hub to hide Notifications/People tabs or reveal Instants, Menu, People, and Settings bottom tabs. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_NOTIFICATIONS_TAB)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_PEOPLE_TAB)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOW_INSTANTS_TAB)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOW_MENU_TAB)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOW_PEOPLE_TAB)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOW_SETTINGS_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger x0rBottomNavTabLayoutStudio: Could not locate MessengerTabConfigurationCreator")
        }
    }
}

@Suppress("unused")
val x0rStoriesAvatarGeometryStudioPatch = bytecodePatch(
    name = "Stories & avatar geometry studio",
    description = "Bundles slim Story ring strokes, compact Stories & Notes tray height, squircle contact avatars, ghost action buttons, and custom tab icon tinting. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_THIN_STORY_RINGS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SMALLER_STORIES_ROW)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SQUARE_PROFILE_AVATARS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_INVISIBLE_BUTTONS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CUSTOM_TAB_ICONS)
        if (!ensureStoryRingHooked()) {
            throw PatchException("Messenger x0rStoriesAvatarGeometryStudio: Could not locate Story ring mount spec")
        }
    }
}

@Suppress("unused")
val x0rClassicEmojiCaptionStudioPatch = bytecodePatch(
    name = "Classic emoji drawer & caption studio",
    description = "Restores the classic emoji drawer layout, pins emoji search to the Emoji tab, and supports placing photo captions above media. [Toggle in Settings: Live/Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CAPTION_ABOVE_PHOTO)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CLASSIC_EMOJI_DRAWER)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_KEEP_EMOJI_SEARCH_TAB)
        hookPluginGates(MessengerFeatureId.X0R_CLASSIC_EMOJI_DRAWER, CLASSIC_EMOJI_GATES, required = false)
    }
}
