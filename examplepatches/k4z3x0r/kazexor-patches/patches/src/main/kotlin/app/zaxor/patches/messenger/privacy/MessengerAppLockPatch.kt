/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/MessengerAppLockPatch.kt
// Kotlin / Morphe Patcher 2.7 / 100% non-root BiometricPrompt + FLAG_SECURE App Lock for Messenger X0R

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
val messengerAppLockPatch = patch(
    name = "Biometric & PIN app lock",
    description = "Adds an opt-in non-root BiometricPrompt & device-PIN lock with a fail-closed FLAG_SECURE shield that automatically re-locks after backgrounding (immune to Master Pause). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.ensureUsesPermission("android.permission.USE_BIOMETRIC")
        }
        markMessengerFeatureApplied(MessengerFeatureId.MESSENGER_APP_LOCK)
    }
}
