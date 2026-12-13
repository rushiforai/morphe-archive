/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/X0rPerChatLockPatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Per-Chat Biometric Vault Lock

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureUsesPermission
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rPerChatLockPatch = patch(
    name = "X0R Per-chat biometric vault lock",
    description = "Locks individual private conversations behind an opaque privacy curtain requiring biometric or device PIN verification before displaying messages. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch, markChatsReadLocallyPatch)
    extendWith(EXTENSION_FILE)

    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.ensureUsesPermission("android.permission.USE_BIOMETRIC")
        }
        markMessengerFeatureApplied(MessengerFeatureId.X0R_PER_CHAT_LOCK)
    }
}
