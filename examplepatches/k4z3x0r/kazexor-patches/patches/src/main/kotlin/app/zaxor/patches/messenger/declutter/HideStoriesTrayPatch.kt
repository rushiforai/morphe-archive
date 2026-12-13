/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideStoriesTrayPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureStoryRingHooked
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.injectRuntimeGuard
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

private const val FRIENDS_INBOX_KS =
    "com.facebook.messaging.friendsinboxunit.plugins.inboxunit.FriendsInboxUnitKillSwitch"

internal object FriendsInboxTrayFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf(FRIENDS_INBOX_KS),
)

@Suppress("unused")
val hideStoriesTrayPatch = bytecodePatch(
    name = "Hide stories and notes tray",
    description = "Hides the horizontal Stories and Notes tray at the top of the Chats inbox. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_STORIES_TRAY)
        val gated = hookPluginGates(MessengerFeatureId.HIDE_STORIES_TRAY, setOf(FRIENDS_INBOX_KS), required = false)
        if (gated == 0) {
            val m = FriendsInboxTrayFingerprint.methodOrNull
                ?: throw PatchException("Messenger hideStoriesTray: Could not find FriendsInboxUnitKillSwitch gate")
            m.injectRuntimeGuard("shouldHideStoriesTray", "const/4 v0, 0x0\nreturn v0")
        }
        ensureStoryRingHooked()
    }
}
