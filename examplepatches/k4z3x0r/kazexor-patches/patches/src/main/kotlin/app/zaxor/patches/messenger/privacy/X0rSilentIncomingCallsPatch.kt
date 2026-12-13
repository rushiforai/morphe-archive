/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/X0rSilentIncomingCallsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Silent Incoming Call Shield (shares NotificationManagerCompat hook)

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.conversations.smartAutoReplyPatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rSilentIncomingCallsPatch = patch(
    name = "X0R Silent incoming call shield",
    description = "Silences incoming call ringing, vibration, and full-screen interruptions while preserving a quiet call notification. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch, smartAutoReplyPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SILENT_INCOMING_CALLS)
    }
}
