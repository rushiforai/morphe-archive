/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/MessengerWaveLPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave L: Smart Productivity & Media Powerhouse (11 patches)

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rVoiceNoteTranscriberPatch = bytecodePatch(
    name = "Voice note offline transcriber",
    description = "Adds an on-device voice-to-text helper inside Messenger Aurora so you can read voice messages silently during meetings or classes. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_VOICE_NOTE_TRANSCRIBER)
    }
}

@Suppress("unused")
val x0rSmart24MbVideoCompressorPatch = bytecodePatch(
    name = "Smart 24MB video compressor",
    description = "Calculates optimal video bitrates to compress large 4K clips cleanly beneath Messenger's 24MB upload ceiling while preserving crisp detail. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SMART_24MB_VIDEO_COMPRESSOR)
    }
}

@Suppress("unused")
val x0rBankParcelExtractorPatch = bytecodePatch(
    name = "Smart bank & parcel extractor",
    description = "Automatically detects bank account numbers and courier parcel tracking IDs in chat messages for effortless one-tap copying. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_BANK_PARCEL_EXTRACTOR)
    }
}

@Suppress("unused")
val x0rDecoyPinPanicModePatch = bytecodePatch(
    name = "Decoy PIN panic vault mode",
    description = "Lets you configure a secondary decoy PIN on App Lock that opens Messenger in a clean facade while hiding sensitive threads and the Recalled Vault. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_DECOY_PIN_PANIC_MODE)
    }
}

@Suppress("unused")
val x0rSmartInboxFilterPatch = bytecodePatch(
    name = "Liquid Glass smart inbox filter",
    description = "Adds a clean quick-filter bar for viewing Unread, Group, VIP, or Pinned conversations without Meta's cluttered inbox subtabs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SMART_INBOX_FILTER)
    }
}

@Suppress("unused")
val x0rStickerFloodCollapserPatch = bytecodePatch(
    name = "Group sticker flood collapser",
    description = "Collapses consecutive bursts of spam stickers in busy group chats so important messages never get buried. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_STICKER_FLOOD_COLLAPSER)
    }
}

@Suppress("unused")
val x0rLateNightSendGuardPatch = bytecodePatch(
    name = "Late-night send confirmation guard",
    description = "Guards outgoing messages during configurable late-night hours (default 23:00-06:00) behind an extra confirmation step. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_LATE_NIGHT_SEND_GUARD)
    }
}

@Suppress("unused")
val x0rCellularMediaSaverPatch = bytecodePatch(
    name = "Cellular media preload saver",
    description = "Detects metered 4G/5G cellular connections and pauses background high-resolution media preloading to conserve mobile data. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CELLULAR_MEDIA_SAVER)
    }
}

@Suppress("unused")
val x0rLiveComposerTranslatorPatch = bytecodePatch(
    name = "Live outgoing composer translator",
    description = "Translates your typed message directly inside the chat composer before sending so you can converse seamlessly across languages. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_LIVE_COMPOSER_TRANSLATOR)
    }
}

@Suppress("unused")
val x0rWrongChatSendGuardPatch = bytecodePatch(
    name = "Wrong-chat send warning guard",
    description = "Highlights sensitive work or family group chats with a warning accent and prompts before sending photos or files. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_WRONG_CHAT_SEND_GUARD)
    }
}

@Suppress("unused")
val x0rVoiceAudioRouteLockPatch = bytecodePatch(
    name = "Voice audio route lock",
    description = "Locks voice note playback to your chosen audio route (earpiece or speaker) to stop Messenger from suddenly switching to loudspeaker in public. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_VOICE_AUDIO_ROUTE_LOCK)
    }
}
