/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramWave4ChatAndCallPatches.kt
// Kotlin / Morphe Patcher / 6 Clean-Room Instagram Chat-Only, Preview, Call Recorder, GIFs & DM UI patches

package app.zaxor.patches.instagram.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramChatOnlyMinimalistPatch = bytecodePatch(
    name = "Instagram Chat-Only Minimalist Mode",
    description = "Transforms Instagram into a focused Direct Messages client by hiding Feed, Explore, and Reels surfaces on demand. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CHAT_ONLY_MINIMALIST)
    }
}

@Suppress("unused")
val instagramLongPressChatPreviewerPatch = bytecodePatch(
    name = "Instagram Long-Press Chat Previewer",
    description = "Previews Direct Message thread snippets locally without entering the room or firing outbound seen receipts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.LONG_PRESS_CHAT_PREVIEWER)
    }
}

@Suppress("unused")
val instagramLocalVoiceCallRecorderPatch = bytecodePatch(
    name = "Instagram Local Voice Call Recorder",
    description = "Adds an on-device scoped-storage call audio recorder bridge saving cleanly into Recordings/InstagramX0R with an explicit active indicator. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.LOCAL_VOICE_CALL_RECORDER)
    }
}

@Suppress("unused")
val instagramKeyboardGifsPrimaryGeneralPatch = bytecodePatch(
    name = "Instagram Keyboard GIFs & Primary-General Inbox",
    description = "Enables system keyboard GIF insertion in DM composers and unlocks Primary/General inbox tab separation for personal accounts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.KEYBOARD_GIFS_PRIMARY_GENERAL)
    }
}

@Suppress("unused")
val instagramDmScrollAnchorGalleryPatch = bytecodePatch(
    name = "Instagram DM Scroll Anchor & Media Swipe Gallery",
    description = "Preserves DM scroll position across tab switches, adds local chat history search/export tools, and enables swipe-through galleries for shared chat media. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DM_SCROLL_ANCHOR_GALLERY)
    }
}

@Suppress("unused")
val instagramChatBubblesComposerUiPatch = bytecodePatch(
    name = "Instagram Chat Bubbles & Composer Customizer",
    description = "Customizes DM chat bubbles, centered thread titles, compact Active Now strip, composer plus/action buttons, one-time badges, and chat link copying. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CHAT_BUBBLES_COMPOSER_UI)
    }
}
