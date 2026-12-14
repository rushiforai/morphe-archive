/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt
// Kotlin / Morphe Patcher / 29 Atomic Clean-Room Instagram Privacy, Stealth, Popup & Notification patches

package app.zaxor.patches.instagram.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SECURITY
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramTigonFilterHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramHideLiveViewerPresencePatch = bytecodePatch(
    name = "Instagram Hide Live Viewer Presence",
    description = "Suppresses outbound Live join and viewer heartbeat pings without disturbing live video playback. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_LIVE_VIEWER_PRESENCE)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramHideInstantsReadReceiptsPatch = bytecodePatch(
    name = "Instagram Hide Instants Read Receipts",
    description = "Prevents outbound seen receipts when viewing Instants media. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_INSTANTS_READ_RECEIPTS)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramHideDmMediaSeenReceiptsPatch = bytecodePatch(
    name = "Instagram Hide DM Media Seen Receipts",
    description = "Prevents opened/viewed receipts on Direct Message photos and videos. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_DM_MEDIA_SEEN_RECEIPTS)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramLocalOnlineActivityLedgerPatch = bytecodePatch(
    name = "Instagram Local Online Activity Ledger",
    description = "Records passive local online presence observations on-device without extra network calls. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.LOCAL_ONLINE_ACTIVITY_LEDGER)
    }
}

@Suppress("unused")
val instagramShowContactLastActivePatch = bytecodePatch(
    name = "Instagram Show Contact Last Active Time",
    description = "Displays locally recorded last-active timestamps for DM contacts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SHOW_CONTACT_LAST_ACTIVE)
    }
}

@Suppress("unused")
val instagramBlockReelsWatchHistoryPatch = bytecodePatch(
    name = "Instagram Block Reels Watch History Pings",
    description = "Blocks outbound Reels watch-history logging endpoints at the Tigon layer. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_REELS_WATCH_HISTORY)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramBlockFeedViewHistoryPatch = bytecodePatch(
    name = "Instagram Block Feed View History Pings",
    description = "Blocks outbound Home Feed seen-state telemetry endpoints. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_FEED_VIEW_HISTORY)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramBlockBlendVisitReportingPatch = bytecodePatch(
    name = "Instagram Block Blend Visit Reporting",
    description = "Prevents reporting visits to shared Blend feeds. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_BLEND_VISIT_REPORTING)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramMarkDmReadAfterReplyPatch = bytecodePatch(
    name = "Instagram Mark DM Read Only After Reply",
    description = "Holds DM read receipts until you send a reply in that conversation. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MARK_DM_READ_AFTER_REPLY)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramManualDmReadButtonPatch = bytecodePatch(
    name = "Instagram Manual DM Read Button Mode",
    description = "Requires an explicit manual action before sending DM read receipts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MANUAL_DM_READ_BUTTON)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramGhostModeLikeBlockerPatch = bytecodePatch(
    name = "Instagram Ghost Mode Like Blocker",
    description = "Blocks accidental likes while Ghost Mode is active. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_MODE_LIKE_BLOCKER)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramGhostModeReplyBlockerPatch = bytecodePatch(
    name = "Instagram Ghost Mode Reply Blocker",
    description = "Blocks accidental story replies while Ghost Mode is active. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_MODE_REPLY_BLOCKER)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramGhostModePostBlockerPatch = bytecodePatch(
    name = "Instagram Ghost Mode Post Blocker",
    description = "Blocks accidental publishing actions while Ghost Mode is active. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_MODE_POST_BLOCKER)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramSuppressBuildExpiredNagPatch = bytecodePatch(
    name = "Instagram Suppress Build Expired Nag",
    description = "Suppresses build-expiration warning popups on older or patched builds. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SUPPRESS_BUILD_EXPIRED_NAG)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramSuppressSnoozeWarningPatch = bytecodePatch(
    name = "Instagram Suppress Snooze Warning Banner",
    description = "Removes snooze and nag warning banners across Instagram. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SUPPRESS_SNOOZE_WARNING)
    }
}

@Suppress("unused")
val instagramBlockCrashDiagnosticsPatch = bytecodePatch(
    name = "Instagram Block Crash & Diagnostics Uploads",
    description = "Stops background crash dumps and mobile diagnostic telemetry uploads. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_CRASH_DIAGNOSTICS)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramSuppressBgWakeupSyncsPatch = bytecodePatch(
    name = "Instagram Suppress Background Wake-Up Syncs",
    description = "Reduces idle battery drain by suppressing background sync wake-ups. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SUPPRESS_BG_WAKEUP_SYNCS)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramSkipContactsLocationPromptsPatch = bytecodePatch(
    name = "Instagram Skip Contacts & Location Prompts",
    description = "Automatically suppresses recurring contacts and location permission nags. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SKIP_CONTACTS_LOCATION_PROMPTS)
    }
}

@Suppress("unused")
val instagramSkipAdDataReminderPatch = bytecodePatch(
    name = "Instagram Skip Ad Data Consent Reminder",
    description = "Suppresses ad-data personalization reminder dialogs. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SKIP_AD_DATA_REMINDER)
    }
}

@Suppress("unused")
val instagramHideCommunityStandardsBannerPatch = bytecodePatch(
    name = "Instagram Hide Community Standards Banner",
    description = "Hides repetitive Community Standards reminder banners above comments. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_COMMUNITY_STANDARDS_BANNER)
    }
}

@Suppress("unused")
val instagramHideAppRatingPromptPatch = bytecodePatch(
    name = "Instagram Hide App Store Rating Prompt",
    description = "Prevents in-app Play Store rating prompts from interrupting browsing. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_APP_RATING_PROMPT)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramHideNotificationPromptsPatch = bytecodePatch(
    name = "Instagram Hide Push Notification Prompts",
    description = "Hides recurring turn-on-notifications prompts inside the feed and inbox. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_NOTIFICATION_PROMPTS)
    }
}

@Suppress("unused")
val instagramHideInstagramPlusUpsellsPatch = bytecodePatch(
    name = "Instagram Hide Instagram Plus Upsells",
    description = "Removes Instagram Plus and Meta Verified subscription upsell cards. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_INSTAGRAM_PLUS_UPSELLS)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramBlockIncomingVoipCallsPatch = bytecodePatch(
    name = "Instagram Block Incoming VoIP Calls",
    description = "Blocks incoming Instagram audio and video call signaling requests. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_INCOMING_VOIP_CALLS)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramBlockVanishModeSwipePatch = bytecodePatch(
    name = "Instagram Block Vanish Mode Swipe-Up",
    description = "Prevents accidentally triggering disappearing messages when swiping up in DMs. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_VANISH_MODE_SWIPE)
    }
}

@Suppress("unused")
val instagramDmPhishingLinkGuardPatch = bytecodePatch(
    name = "Instagram DM Phishing Link Warning Guard",
    description = "Inspects DM URLs for shorteners, punycode, IP-literals, and lookalike phishing domains. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DM_PHISHING_LINK_GUARD)
    }
}

@Suppress("unused")
val instagramMaskNotificationPreviewPatch = bytecodePatch(
    name = "Instagram Mask Notification Preview Text",
    description = "Masks sender names and message snippets on lock-screen notifications. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MASK_NOTIFICATION_PREVIEW)
    }
}

@Suppress("unused")
val instagramSmartQuietNotificationHoursPatch = bytecodePatch(
    name = "Instagram Smart Quiet Notification Hours",
    description = "Silences non-urgent Instagram notifications during user-selected quiet hours. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SMART_QUIET_NOTIFICATION_HOURS)
    }
}

@Suppress("unused")
val instagramForceGroupedNotificationsPatch = bytecodePatch(
    name = "Instagram Force Grouped Android Notifications",
    description = "Groups Instagram alerts cleanly into a single expandable Android notification channel. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FORCE_GROUPED_NOTIFICATIONS)
    }
}
