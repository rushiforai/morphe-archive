/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/TranslucentChatBarsPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMsysChatViewCreatedHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val translucentChatBarsPatch = bytecodePatch(
    name = "Translucent blurred chat bars",
    description = "Upgrades the in-chat header and floating composer into live GPU-refractive iOS 27.3 RC Liquid Glass on Android 12+ with multi-layer specular frosted glass fallback on Android 8-11. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.TRANSLUCENT_CHAT_BARS)
        if (!ensureMsysChatViewCreatedHooked()) {
            throw PatchException("Messenger translucentChatBars: Could not hook MsysThreadViewFragment.onViewCreated")
        }
    }
}
