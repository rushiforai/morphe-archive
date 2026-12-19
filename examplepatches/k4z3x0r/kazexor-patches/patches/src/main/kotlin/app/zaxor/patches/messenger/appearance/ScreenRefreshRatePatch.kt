/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/ScreenRefreshRatePatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val screenRefreshRatePatch = bytecodePatch(
    name = "Messenger 120Hz display refresh lock",
    description = "Requests your chosen display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows with zero extra DEX hooks. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        // Applied automatically inside MessengerRuntime.applyActivityPolicies via ActivityLifecycleCallbacks
        markMessengerFeatureApplied(MessengerFeatureId.SCREEN_REFRESH_RATE)
    }
}
