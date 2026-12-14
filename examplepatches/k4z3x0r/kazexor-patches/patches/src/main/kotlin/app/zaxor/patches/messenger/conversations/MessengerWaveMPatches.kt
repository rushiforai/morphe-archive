/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/MessengerWaveMPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave M: Everyday Power Utilities & Anti-Scam (10 patches)

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_TRACKING
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rSenderFolderOrganizerPatch = bytecodePatch(
    name = "Sender-folder media organizer",
    description = "Automatically saves downloaded photos and videos into per-sender subfolders under Download/Zaxor/Messenger for instant lookup. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SENDER_FOLDER_ORGANIZER)
    }
}

@Suppress("unused")
val x0rUnreadDigestStudioPatch = bytecodePatch(
    name = "Unread mentions & links digest",
    description = "Extracts @mentions, web URLs, and monetary amounts from long unread group threads into a concise Liquid Glass digest. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_UNREAD_DIGEST_STUDIO)
    }
}

@Suppress("unused")
val x0rMultiPhotoPdfBundlerPatch = bytecodePatch(
    name = "Multi-photo to PDF bundler",
    description = "Combines multiple receipt or document photos into a single crisp on-device PDF file before sharing into Messenger. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_MULTI_PHOTO_PDF_BUNDLER)
    }
}

@Suppress("unused")
val x0rAutoCacheHygienePatch = bytecodePatch(
    name = "Auto media cache hygiene",
    description = "Reclaims gigabytes of stale temporary Messenger media cache older than 7 days while preserving login sessions and preferences. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_AUTO_CACHE_HYGIENE)
    }
}

@Suppress("unused")
val x0rCustomLocationPinPatch = bytecodePatch(
    name = "Custom location pin share",
    description = "Creates clean shareable map pin links for any chosen meetup coordinates without exposing your real home GPS. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CUSTOM_LOCATION_PIN)
    }
}

@Suppress("unused")
val x0rAntiScamDetectorPatch = bytecodePatch(
    name = "Anti-scam & spam message detector",
    description = "Detects common offline scam, fake courier, and phishing patterns in incoming messages and flags them with a high-visibility warning. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_ANTI_SCAM_DETECTOR)
    }
}

@Suppress("unused")
val x0rDriveTtsReaderPatch = bytecodePatch(
    name = "Hands-free drive TTS reader",
    description = "Reads incoming messages aloud through Bluetooth headsets using Android Text-to-Speech while driving or riding. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_DRIVE_TTS_READER)
    }
}

@Suppress("unused")
val x0rCallDurationLedgerPatch = bytecodePatch(
    name = "Local call duration ledger",
    description = "Maintains a private on-device call log recording Messenger caller names, exact HH:mm:ss timestamps, missed status, and duration. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CALL_DURATION_LEDGER)
    }
}

@Suppress("unused")
val x0rSmartTextFormatterPatch = bytecodePatch(
    name = "Smart text formatter & splitter",
    description = "Formats numbered bullet lists and cleanly splits overly long text messages into readable chunks before sending. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SMART_TEXT_FORMATTER)
    }
}

@Suppress("unused")
val x0rScrollAnchorLockPatch = bytecodePatch(
    name = "Scroll-position anchor lock",
    description = "Keeps your current reading position anchored when browsing older chat history so incoming messages never yank you back to the bottom. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SCROLL_ANCHOR_LOCK)
    }
}

@Suppress("unused")
val x0rGmsCorePushRoutingPatch = bytecodePatch(
    name = "MicroG & GmsCore push routing",
    description = "Routes Messenger push notifications cleanly through MicroG / GmsCore on Huawei and de-Googled devices without Google Play Services. [Packaging option]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val gmsPackage by app.morphe.patcher.patch.stringOption(
        key = "gmsPackage",
        default = "app.revanced.android.gms",
        title = "GmsCore / MicroG package name",
        description = "Target MicroG or GmsCore package name for FCM push routing on de-Googled devices.",
    )

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_GMSCORE_PUSH_ROUTING)
        val pkg = gmsPackage?.trim().orEmpty()
        if (pkg.isNotEmpty()) {
            app.zaxor.patches.messenger.shared.applyMessengerDefault("msg_x0r_gmscore_pkg", pkg)
        }
    }
}

@Suppress("unused")
val x0rGalleryToComposerBridgePatch = bytecodePatch(
    name = "Direct Gallery-to-Composer bridge",
    description = "Injects photos and videos chosen from your external Gallery app straight into the active conversation composer without extra forwarding steps. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch, app.zaxor.patches.messenger.media.fixPhotosPickerPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_GALLERY_TO_COMPOSER_BRIDGE)
    }
}
