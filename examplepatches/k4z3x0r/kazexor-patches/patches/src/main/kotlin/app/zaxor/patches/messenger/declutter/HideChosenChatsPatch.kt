/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideChosenChatsPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureChatLongPressMenuHooked
import app.zaxor.patches.messenger.shared.ensureInboxThreadListFilterHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val hideChosenChatsPatch = bytecodePatch(
    name = "Hide chosen chats from list",
    description = "Lets you hide selected conversations from the main inbox list and unhide them anytime inside the Messenger Aurora Vault. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_CHOSEN_CHATS)
        val okList = ensureInboxThreadListFilterHooked()
        val okMenu = ensureChatLongPressMenuHooked()
        if (!okList || !okMenu) {
            throw PatchException("Messenger hideChosenChats: Hook incomplete (list=$okList, menu=$okMenu)")
        }
    }
}
