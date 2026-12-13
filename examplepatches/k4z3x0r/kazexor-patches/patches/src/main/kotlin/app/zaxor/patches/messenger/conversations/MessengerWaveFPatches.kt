/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/MessengerWaveFPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave F 3 Practical Flagship Patches (127 -> 129)

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.media.originalPhotoQualityPatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rPhotoWatermarkPatch = bytecodePatch(
    name = "X0R Pre-send photo anti-fraud watermark",
    description = "Stamps a customizable diagonal anti-theft / ID-verification watermark directly onto outgoing photos before send via a Liquid Glass Studio. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch, originalPhotoQualityPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_PHOTO_WATERMARK)
    }
}

@Suppress("unused")
val x0rSensitiveLeakGuardPatch = bytecodePatch(
    name = "X0R Sensitive data leak guard (CCCD / Card / OTP)",
    description = "Detects payment card numbers (Luhn verified), 12-digit Vietnam CCCD IDs, and bank OTP codes offline in the chat composer before sending, with 1-tap redaction. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch, x0rQuickMacrosPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SENSITIVE_LEAK_GUARD)
    }
}

@Suppress("unused")
val x0rVaultHtmlExporterPatch = bytecodePatch(
    name = "X0R Vault HTML evidence exporter (Print PDF)",
    description = "Exports your Recalled Message Vault into a styled, XSS-safe, print-ready A4 .html evidence dossier under Download/Zaxor/Messenger/Exports/. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_VAULT_HTML_EXPORTER)
    }
}
