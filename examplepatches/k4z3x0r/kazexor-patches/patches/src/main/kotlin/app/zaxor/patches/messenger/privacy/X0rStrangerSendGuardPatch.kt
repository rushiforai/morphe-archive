/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/X0rStrangerSendGuardPatch.kt
// Kotlin / Morphe Patcher 2.7 / Stranger First-Send Confirmation Guard

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rStrangerSendGuardPatch = patch(
    name = "Stranger first-send confirmation guard",
    description = "Guards the first outgoing message to non-friend contacts behind an explicit confirmation step to prevent accidental sends. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_STRANGER_SEND_GUARD)
    }
}
