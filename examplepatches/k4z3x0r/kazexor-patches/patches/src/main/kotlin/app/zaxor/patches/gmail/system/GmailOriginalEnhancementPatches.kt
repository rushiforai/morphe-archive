/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/gmail/system/GmailOriginalEnhancementPatches.kt
// Kotlin / Morphe Patcher 2.7 / Original KazeXor non-root privacy, inbox & display comfort patches for Gmail X0R

package app.zaxor.patches.gmail.system

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.gmail.settings.gmailSettingsMenuPatch
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_INBOX
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_PRIVACY
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_SYSTEM
import app.zaxor.patches.gmail.shared.GmailConstants.COMPATIBILITY_GMAIL
import app.zaxor.patches.gmail.shared.GmailConstants.EXTENSION_MPE
import app.zaxor.patches.gmail.shared.GmailFeatureId
import app.zaxor.patches.gmail.shared.markGmailFeatureApplied

@Suppress("unused")
val gmailHideMeetChatTabsPatch = bytecodePatch(
    name = "Hide bottom Meet & Chat tabs",
    description = "Original X0R live-toggleable option hiding Gmail's bottom Chat, Spaces, and Meet navigation bar for a clean Mail-focused inbox.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_INBOX)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.HIDE_MEET_CHAT_TABS)
    }
}

@Suppress("unused")
val gmailBiometricAppLockPatch = bytecodePatch(
    name = "Biometric & PIN mail lock",
    description = "Original X0R non-root local BiometricPrompt and Android Device-Credential lock for Gmail with configurable grace period (excluded from JSON backups).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_PRIVACY)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val gmailPrivacyRecentsShieldPatch = bytecodePatch(
    name = "Privacy recents shield",
    description = "Original X0R live-toggleable FLAG_SECURE privacy shield hiding sensitive Gmail messages in Android Recents and screenshots.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_PRIVACY)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.PRIVACY_RECENTS_SHIELD)
    }
}

@Suppress("unused")
val gmailConfirmSendDeletePatch = bytecodePatch(
    name = "Confirm before Send & Delete",
    description = "Original X0R live-toggleable confirmation guard preventing accidental email sends or conversation deletions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_PRIVACY)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.CONFIRM_SEND_DELETE)
    }
}

@Suppress("unused")
val gmailDisplayComfortAndPillPatch = bytecodePatch(
    name = "Display comfort & Floating X0R pill",
    description = "Original X0R OLED warm eye-comfort dimmer, Keep Screen Awake, 120Hz+ preferred refresh rate, non-blocking draggable X0R launcher pill, and CrashGuard Safe Mode diagnostics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_SYSTEM)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.DISPLAY_COMFORT)
        markGmailFeatureApplied(GmailFeatureId.FLOATING_PILL_AND_DIAG)
    }
}
