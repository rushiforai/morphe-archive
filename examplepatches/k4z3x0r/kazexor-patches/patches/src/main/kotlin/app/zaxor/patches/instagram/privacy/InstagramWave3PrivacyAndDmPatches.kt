/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramWave3PrivacyAndDmPatches.kt
// Kotlin / Morphe Patcher / 10 Clean-Room Instagram Privacy, Stealth & DM Power Suite patches

package app.zaxor.patches.instagram.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SECURITY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramFlagSecureUnlockHook
import app.zaxor.patches.instagram.shared.ensureInstagramTigonFilterHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramAnonymousLiveInstantsPatch = bytecodePatch(
    name = "Instagram Anonymous Live & Instants Shield",
    description = "Optionally suppresses outbound Live join presence pings and Instants seen receipts without disturbing live video streams. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.ANONYMOUS_LIVE_INSTANTS)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramStealthActiveStatusPatch = bytecodePatch(
    name = "Instagram Stealth Active Status & Online Ledger",
    description = "Suppresses outbound active-now presence heartbeats while recording passive local last-seen observations on-device. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STEALTH_ACTIVE_STATUS)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramWatchFeedHistoryBlockerPatch = bytecodePatch(
    name = "Instagram Watch & Feed History Blocker",
    description = "Blocks outbound Reels watch-history, Feed view-history, and Blend visit telemetry pings at the Tigon request layer. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.WATCH_FEED_HISTORY_BLOCKER)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramManualPostReplySeenPatch = bytecodePatch(
    name = "Instagram Manual & Post-Reply Read Receipts",
    description = "Holds Direct Message read receipts until you explicitly tap Mark Read or send a reply in that thread. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MANUAL_POST_REPLY_SEEN)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramGhostModeActionLockPatch = bytecodePatch(
    name = "Instagram Ghost Mode Accidental Action Lock",
    description = "Blocks accidental likes, story replies, and publishing actions while Ghost Mode is armed so stealth browsing never leaks activity. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_MODE_ACTION_LOCK)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramAllowScreenshotsUnlockPatch = bytecodePatch(
    name = "Instagram Screenshot & Flag-Secure Unlocker",
    description = "Clears WindowManager FLAG_SECURE restrictions on foreground Instagram screens when enabled so screenshots remain unrestricted. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.ALLOW_SCREENSHOTS_UNLOCK)
        ensureInstagramFlagSecureUnlockHook()
    }
}

@Suppress("unused")
val instagramInboxLockHiddenThreadsPatch = bytecodePatch(
    name = "Instagram Inbox-Only Lock & Hidden Threads Vault",
    description = "Locks Direct Message inbox screens independently from the feed and hides private thread entries behind a local secret trigger. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.INBOX_LOCK_HIDDEN_THREADS)
    }
}

@Suppress("unused")
val instagramDmVoiceAndMediaSaverPatch = bytecodePatch(
    name = "Instagram DM Voice Note Speed & Media Saver",
    description = "Adds 1.25x-2.0x DM voice-note playback speed presets, voice message saving, and direct DM photo/video archival into scoped storage. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DM_VOICE_AND_MEDIA_SAVER)
    }
}

@Suppress("unused")
val instagramDmMacrosAndBookmarksPatch = bytecodePatch(
    name = "Instagram DM Quick-Reply Macros & Message Bookmarks",
    description = "Provides offline /slash quick-reply macro expansion, unlimited local chat pinning, and 1-tap DM message bookmarking inside Aurora Hub. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DM_MACROS_AND_BOOKMARKS)
    }
}

@Suppress("unused")
val instagramDmAntiPhishCallBlockerPatch = bytecodePatch(
    name = "Instagram DM Anti-Phishing & Call Blocker Shield",
    description = "Guards against suspicious/shortened DM links, blocks unwanted Instagram VoIP calls, and prevents accidental swipe-up Vanish Mode activation. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DM_ANTIPHISH_CALL_BLOCKER)
        ensureInstagramTigonFilterHook()
    }
}
