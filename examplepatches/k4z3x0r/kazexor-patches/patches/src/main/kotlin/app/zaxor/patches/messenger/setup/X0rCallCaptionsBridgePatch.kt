/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/X0rCallCaptionsBridgePatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Live Call Subtitles & Car/MicroG Compatibility Bridge

package app.zaxor.patches.messenger.setup

import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rCallCaptionsBridgePatch = patch(
    name = "Live call subtitles & Android Auto bridge",
    description = "Provides an on-device live subtitle overlay for calls plus Android Auto and MicroG/GmsCore compatibility flags. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CALL_CAPTIONS_BRIDGE)
    }
}
