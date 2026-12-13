/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/MessengerWaveHPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave H: Deep Privacy, Anti-Clutter & Power Controls (137 -> 148)

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.conversations.x0rQuickMacrosPatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_TRACKING
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE13_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rHideActiveNowBarPatch = bytecodePatch(
    name = "X0R Hide Active Now green-dot carousel",
    description = "Hides the horizontal Active Now online friends bar while optionally keeping Stories intact. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_ACTIVE_NOW_BAR)
    }
}

@Suppress("unused")
val x0rHideChannelSuggestionsPatch = bytecodePatch(
    name = "X0R Hide Broadcast Channel & Community suggestions",
    description = "Removes unsolicited Broadcast Channel and Community recommendation cards from inbox and search. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_CHANNEL_SUGGESTIONS)
    }
}

@Suppress("unused")
val x0rHideMarketplaceThreadsPatch = bytecodePatch(
    name = "X0R Hide Marketplace inbox banners",
    description = "Hides Marketplace commerce folder banners and promotional cards cluttering the main inbox. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_MARKETPLACE_THREADS)
    }
}

@Suppress("unused")
val x0rDisableLinkPreviewsPatch = bytecodePatch(
    name = "X0R Disable rich URL link previews",
    description = "Prevents generating or fetching rich link preview cards in chats to save mobile data and prevent preview-fetcher IP/metadata leaks. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_DISABLE_LINK_PREVIEWS)
    }
}

@Suppress("unused")
val x0rDisableAutoPlayGifsPatch = bytecodePatch(
    name = "X0R Disable auto-playing GIFs & animated stickers",
    description = "Stops GIFs and animated sticker loops from playing automatically in chats to save battery and reduce distraction. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_DISABLE_AUTO_PLAY_GIFS)
    }
}

@Suppress("unused")
val x0rCopyWithoutFormattingPatch = bytecodePatch(
    name = "X0R Clean copy (Strip invisible trackers & formatting)",
    description = "Automatically strips invisible zero-width tracking characters (ZWSP/BOM) and tracking URL parameters when copying text from Messenger. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_COPY_WITHOUT_FORMATTING)
    }
}

@Suppress("unused")
val x0rIncognitoKeyboardPatch = bytecodePatch(
    name = "X0R Incognito keyboard (No keyboard learning)",
    description = "Sets Android's IME_FLAG_NO_PERSONALIZED_LEARNING on Messenger's chat composer so Gboard and Samsung Keyboard never learn or cache your private chat words. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch, x0rQuickMacrosPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_INCOGNITO_KEYBOARD)
    }
}

@Suppress("unused")
val x0rPreventAccidentalVoiceRecordPatch = bytecodePatch(
    name = "X0R Prevent accidental pocket voice recordings",
    description = "Guards the composer microphone trigger against brief accidental brushes so you never send 1-second pocket audio clips. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_PREVENT_ACCIDENTAL_VOICE_RECORD)
    }
}

@Suppress("unused")
val x0rKeepScreenOnInChatPatch = bytecodePatch(
    name = "X0R Keep screen awake while reading chats",
    description = "Applies FLAG_KEEP_SCREEN_ON while reading long conversations or documents inside Messenger and releases it automatically on exit. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_KEEP_SCREEN_ON_IN_CHAT)

        mutableClassDefByOrNull(MAIN_ACTIVITY_CLASS)?.methods
            ?.firstOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }
            ?.addInstructions(
                0,
                "invoke-static {p0}, $WAVE13_CLASS->onActivityWindowPolished(Landroid/app/Activity;)V",
            )
    }
}

@Suppress("unused")
val x0rBlockAdAttributionLinksPatch = bytecodePatch(
    name = "X0R Strip Meta ad-attribution parameters",
    description = "Removes extended Meta ad-attribution query parameters (mibextid, sfnsn, fb_source, fb_action_ids, __cft__, __tn__, ref) from outbound links. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_BLOCK_AD_ATTRIBUTION_LINKS)
    }
}

@Suppress("unused")
val x0rVaultAutoPrunePolicyPatch = bytecodePatch(
    name = "X0R Vault retention & auto-prune policy",
    description = "Configures automatic retention hygiene (Forever / 30 days / 90 days) for your local Recalled Message Vault via a Liquid Glass sheet. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_VAULT_AUTO_PRUNE_POLICY)
    }
}

@Suppress("unused")
val x0rSessionDiagnosticsDashboardPatch = bytecodePatch(
    name = "X0R Live system diagnostics cockpit (Zero PII)",
    description = "Adds a Liquid Glass diagnostics dashboard displaying live applied patch count, heap memory, Vault stats, and 1-tap redacted report copy. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SESSION_DIAGNOSTICS_DASHBOARD)
    }
}
