/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloFlagshipSuites.kt
// Kotlin / Morphe Patcher 2.x / Modular 61-Patch Zalo X0R Studio & Feature Catalog (132 internal modules + 7 standalone, zero feature loss)

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

private val mapsApiKeyOption = stringOption(
    key = "mapsApiKey",
    default = null,
    title = "Custom Google Maps API key",
    description = "Optional Google Maps SDK API key to inject into com.google.android.geo.API_KEY in AndroidManifest.xml (enables Maps directly without MicroG).",
    required = false,
)

// =========================================================================
// 1. VIETNAM ANTI-SCAM, VAULT & SECURITY SHIELDS (4)
// =========================================================================

@Suppress("unused")
val zaloPhishingLinkSandboxPatch = patch(
    name = "Punycode Anti-Phishing & Link Redirect Sandbox",
    description = "Detects Punycode/IDN/VNeID/VN-Bank lookalike scam links with SSRF-safe HEAD preview, interactive redirect chain sandbox, and URL tracker stripping.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        phishingLinkGuardPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloExifCccdVaultPatch = patch(
    name = "EXIF Scrubber, CCCD Mosaic & Local .kxv Vault",
    description = "Losslessly strips GPS/camera EXIF from shared photos, adds Privacy Mosaic & CCCD Anti-Fraud Watermark Studio, and unlocks the Local Offline AES-256-GCM (.kxv) Vault with Decoy PIN.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        stripPhotoExifPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloBiometricRelockGuardPatch = patch(
    name = "Biometric App Lock & Relock Grace Timer",
    description = "Secures Zalo & private chats with fail-closed biometric/PIN authentication and configurable background relock grace intervals.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        biometricAppLockPatch,
        passcodeRelockGracePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloRecentsBlurNotifShieldPatch = patch(
    name = "Recents Shield, Message Blur & Lockscreen Redactor",
    description = "Blanks Zalo previews in Android Recents, adds 1-tap shoulder-surfing Message Privacy Blur, redacts lockscreen previews, and adds opt-in Protected Chat capture & copy freedom.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        hideInRecentsPatch,
        messageShieldPatch,
        notificationPrivacyShieldPatch,
        protectedChatFreedomPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 2. GHOST MODE, ANTI-RECALL & STEALTH PRIVACY (5)
// =========================================================================

@Suppress("unused")
val zaloMasterGhostModePresencePatch = patch(
    name = "1-Tap Master Ghost Mode & Private Presence",
    description = "Activates 1-Tap Master Ghost Mode (6 stealth shields), views stories anonymously, and browses contacts' online status privately.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        oneTapGhostModePatch,
        hideStoryViewsPatch,
        viewOnlineStatusPrivatelyPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloAntiRecallVaultKeeperPatch = patch(
    name = "Anti-Recall Keeper & Recalled Message Vault",
    description = "Keeps incoming recalled messages visible in-place with clean inline badges and archives them in a local searchable Recalled Message Vault with TXT/JSON export.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        recalledMessageVaultPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloStealthReceiptTypingShieldsPatch = patch(
    name = "Stealth Read, Delivery & Typing Receipt Shields",
    description = "Suppresses outbound Read/Delivery/Typing receipts with quick Hide-Seen & Mark-Read buttons plus Read-Only Peek & Pop chat preview.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        hideReadReceiptsPatch,
        hideDeliveryReceiptsPatch,
        hideTextTypingPatch,
        chatPeekPreviewPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloReadOnlyChatLockPatch = patch(
    name = "Per-Chat Read-Only Composer Lock",
    description = "Locks the message input box on chosen announcement or work chats so you can read safely without accidental replies.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        readOnlyChatsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloCustomTtlE2eeEverywherePatch = patch(
    name = "Custom Disappearing Message TTL & E2EE Everywhere",
    description = "Unlocks flexible disappearing message timers (10s–7d) and enables End-to-End Encryption controls across supported chats.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        customDisappearingTtlPatch,
        enableE2eeEverywherePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 3. AD-FREE & ZERO-TELEMETRY SHIELDS (3)
// =========================================================================

@Suppress("unused")
val zaloAdFreeInboxFeedZVideoPatch = patch(
    name = "Ad-Free Inbox, Timeline, Stories & ZVideo Blocker",
    description = "Removes inbox ZInstant ads, timeline sponsored cards, Story/Community/Adtima offline ads, ZVideo ads, rolled-media/reaction promos, mutual-feed surveys, and fixed notification-restriction nag banners.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("07 · Ads & Telemetry")
    dependsOn(
        nativeSignaturePatch,
        disableSponsoredAdsPatch,
        hideMessageAdsPatch,
        hideFeedAdsPatch,
        hideZaloVideoAdsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloZeroTelemetryTrackersBlockerPatch = patch(
    name = "Zero-Telemetry, Background Trackers & QoS Blocker",
    description = "Strips Advertising ID & Firebase Crashlytics, silences background GPS/WebView/MainTab/Timeline/QoS trackers and ZaloSDK preload wakeups, and blocks Zalo QoS tracking endpoints.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("07 · Ads & Telemetry")
    dependsOn(
        nativeSignaturePatch,
        disableTelemetryPatch,
        blockZaloTrackingEndpointsPatch,
        blockBackgroundTrackersPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloCleanSearchPrivateDnsNagsPatch = patch(
    name = "Clean Search, Private DNS & Block Update/Rating Nags",
    description = "Removes OA promos from global search, bypasses built-in DoH so Android Private DNS / AdGuard work, and blocks rating & update popups.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("07 · Ads & Telemetry")
    dependsOn(
        nativeSignaturePatch,
        cleanGlobalSearchPatch,
        disableBuiltInDohPatch,
        blockRatingPromptsPatch,
        hideUpdatePromptsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 4. ACCIDENTAL-TAP SAFETY GUARDS (2)
// =========================================================================

@Suppress("unused")
val zaloConfirmCallHideListButtonPatch = patch(
    name = "Confirm Before Call & Hide Chat-List Call Button",
    description = "Adds a confirmation prompt before starting voice/video/group calls and hides accidental call-back buttons in the chat list.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        confirmBeforeCallPatch,
        hideChatListCallButtonPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloConfirmSendStickerLeaveGuardsPatch = patch(
    name = "Confirm Send, Sticker Send & Unfriend/Leave Guards",
    description = "Adds per-chat Confirm Send guard (with 60s grace unlock), double-tap Sticker send protection, and two-tap Unfriend / Leave-Group safety.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        confirmSendGuardPatch,
        confirmStickerSendPatch,
        confirmUnfriendLeaveGroupPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 5. OFFLINE VIETQR, OCR & ENTITY STUDIO (3)
// =========================================================================

@Suppress("unused")
val zaloOfflineImageOcrQrScannerPatch = patch(
    name = "On-Device Image OCR & Offline QR Scanner",
    description = "Extracts Vietnamese/English text and scans QR / VietQR codes directly from chat images with zero cloud upload.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        imageOcrPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloVietQrBillSplitterEntityStudioPatch = patch(
    name = "Offline VietQR Invoice, Bill Splitter & Entity Studio",
    description = "Generates scannable VietQR Invoice PNG cards (45+ VN NAPAS banks, CRC-16), Group Bill Splitter, Multi-Photo A4 PDF Binder, Zero-Perm Calendar Meeting Extractor, and Chat Entity Extractor (VN STK/Phones/Couriers).",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        chatEntityExtractorPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloLiveMediaInfoInspectorPatch = patch(
    name = "Live Media Info Inspector (EXIF, GPS & HD Verdict)",
    description = "Inspects resolution, file size, compression quality, EXIF camera metadata, and GPS risk directly on chat photos and videos.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        mediaInfoPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 6. PERSONAL CRM, NOTES, FILTER CHIPS & EXPORTER (5)
// =========================================================================

@Suppress("unused")
val zaloContactNotesBookmarksVaultPatch = patch(
    name = "Per-Contact Notes Vault & Message Bookmarks",
    description = "Stores searchable offline CRM notes per contact, Group Focus Digest & VN Money Tally, and unlimited local message bookmarks.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        contactNotesPatch,
        messageBookmarksPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloLocalRemindersAutoDraftsPatch = patch(
    name = "Local Message Reminders & Auto-Save Chat Drafts",
    description = "Schedules per-chat local follow-up reminders with zero cloud sync and automatically preserves unsent composer drafts.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        localMessageReminderPatch,
        autoSaveChatDraftsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloGlassInboxChipsWorkLabelsPatch = patch(
    name = "Glass Inbox Filter Chips, Tags & Work Labels",
    description = "Adds Liquid Glass inbox filter chips, custom color chat tags, and unlocks Comm4Work chat classification labels.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        inboxFilterChipsPatch,
        unlockChatLabelsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloMyCloudPinningNicknamesPatch = patch(
    name = "My Cloud PIN Hide, 10-Chat Pinning & Group Nicknames",
    description = "Unlocks My Cloud PIN protection, raises pinned-chat limit to 10, pins favorite chats at top of Share/Forward sheet, enables group nicknames, and adds quick chat header rename.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        unlockMyCloudHideAndPinningPatch,
        enableGroupNicknamesPatch,
        quickRenameInChatHeaderPatch,
        shareSheetPinnedPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloOfflineChatHistoryExporterPatch = patch(
    name = "Offline HTML/TXT Chat History Exporter",
    description = "Exports complete Zalo conversation transcripts cleanly to offline HTML and plain-text archives via Android SAF.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        offlineChatExporterPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 7. FAST PUSH & SMART NOTIFICATION ENGINE (4)
// =========================================================================

@Suppress("unused")
val zaloFastPushAcceleratorPatch = patch(
    name = "Non-Root Fast Push Accelerator & Keep-Alive",
    description = "Eliminates delayed Zalo messages on aggressive OEM ROMs with rate-budgeted FCM WakeLock, 15s reconnect cap, and clean Keep-Alive.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("06 · Notifications")
    dependsOn(
        nativeSignaturePatch,
        fastNotificationsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloSmartNotifRulesHistoryCooldownPatch = patch(
    name = "VN Notification Rules, Quiet Schedule, History & Cooldown",
    description = "Adds Work-Hours Quiet Schedule with VIP/call bypass, Vietnamese diacritic-insensitive alert rules, Group @All mute, 500-entry notification log, and burst cooldown.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("06 · Notifications")
    dependsOn(
        nativeSignaturePatch,
        notificationRulesPatch,
        muteAllNotificationsPatch,
        notificationHistoryPatch,
        notificationCooldownPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloNotifQuickReadPromoStrangerPatch = patch(
    name = "Notification Quick Mark-Read, Promo & Stranger Filter",
    description = "Adds 1-tap Mark as Read directly on notifications, silences OA promo blasts, and controls stranger message alerts.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("06 · Notifications")
    dependsOn(
        nativeSignaturePatch,
        notificationMarkAsReadPatch,
        filterPromoNotificationsPatch,
        enableStrangerNotificationsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloCustomPerContactRingtonesPatch = patch(
    name = "Custom & Per-Contact Notification Ringtones",
    description = "Sets custom global alert sounds and distinct per-contact notification tones so you recognize VIP messages instantly.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("06 · Notifications")
    dependsOn(
        nativeSignaturePatch,
        customSoundsPatch,
        perContactSoundPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 8. PRISMGLASS AGSL & VISUAL THEME STUDIO (5)
// =========================================================================

@Suppress("unused")
val zaloPrismGlassAgslChromePatch = patch(
    name = "PrismGlass AGSL Nav Dock, Chat & Context Menu",
    description = "Renders clean-room Cauchy-dispersion PrismGlass refractive glass across the navigation dock, chat chrome, and conversation context menus, plus an opt-in Full-Bleed iOS 26 Floating Glass mode with live scrolling behind Search, Filter & Dock.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("04 · Appearance")
    dependsOn(
        nativeSignaturePatch,
        liquidGlassNavigationBarPatch,
        chatScreenGlassPatch,
        conversationGlassMenuPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloAccentTextColorAvatarCometPatch = patch(
    name = "Dynamic Accent Colors, Bubble Text & Avatar Comet",
    description = "Personalizes header gradients, dynamic accent themes, 5-target chat text & bubble colors, and animated avatar comet rings.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("04 · Appearance")
    dependsOn(
        nativeSignaturePatch,
        customAccentColorPatch,
        customChatTextColorPatch,
        chatAvatarCometPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloWallpaperContrastTimestampsPatch = patch(
    name = "Custom Chat Wallpaper & High-Contrast Timestamps",
    description = "Applies custom per-chat wallpapers with legible WCAG AAA high-contrast message timestamps.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("04 · Appearance")
    dependsOn(
        nativeSignaturePatch,
        customChatWallpaperPatch,
        highContrastChatTimestampsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloCustomTypefaceFontScalePatch = patch(
    name = "Custom Typeface & App Font Scale (89%–160%)",
    description = "Loads custom .ttf/.otf typefaces across Zalo and fine-tunes global interface typography scaling from 89% to 160%.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("04 · Appearance")
    dependsOn(
        nativeSignaturePatch,
        customFontPatch,
        customAppFontScalePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloOledNightDimmer120HzPatch = patch(
    name = "OLED Night Comfort Dimmer & 120Hz Refresh Lock",
    description = "Adds a zero-overlay OLED night comfort & warm amber dimmer plus 90/120/144Hz high refresh rate lock for silky scrolling.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("04 · Appearance")
    dependsOn(
        nativeSignaturePatch,
        oledNightDimmerPatch,
        forceHighRefreshRatePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 9. INBOX, TIMELINE & NAVIGATION DECLUTTER (5)
// =========================================================================

@Suppress("unused")
val zaloNavTabsMinimalTopBarPatch = patch(
    name = "Bottom Navigation Customizer & Minimal Top Bar",
    description = "Hides and reorders Zalo bottom navigation tabs and streamlines the top bar for a cleaner workspace.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("05 · Layout & Declutter")
    dependsOn(
        nativeSignaturePatch,
        customizeNavigationTabsPatch,
        minimalTopBarPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloInboxBoxesOaDeclutterPatch = patch(
    name = "Inbox Declutter (Hide Media, Business & OA Boxes)",
    description = "Adds per-chat inbox privacy declutter, local chat highlight flags, compact inbox row layout, per-OA VN Bank/EVN allowlist, and hides Media, Business, OA & zStyle boxes.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("05 · Layout & Declutter")
    dependsOn(
        nativeSignaturePatch,
        cleanChatListPatch,
        compactInboxLayoutPatch,
        hideMediaBoxPatch,
        hideBusinessBoxPatch,
        hideOfficialAccountsPatch,
        hideZStyleBusinessPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloHideBannersTooltipsRedDotsPatch = patch(
    name = "Hide zCloud, Birthday, Friend Cards, Tooltips & Dots",
    description = "Strips friend recommendation cards, chat onboarding tooltips, zCloud upsell prompts, Birthday Hub banners, and Discovery red dots.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("05 · Layout & Declutter")
    dependsOn(
        nativeSignaturePatch,
        hideFriendSuggestionsPatch,
        hideChatTooltipsPatch,
        hideZCloudPromptsPatch,
        hideBirthdayHubPatch,
        hideDiscoveryRedDotsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloTimelineStoriesZVideoControlPatch = patch(
    name = "Timeline Declutter (Stories, ZVideo, Autoplay & Precache)",
    description = "Hides Stories bar, Feed Video section & ZVideo tab, disables video autoplay and background precache reload, holds stories at end, and stops auto-sharing profile updates.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("05 · Layout & Declutter")
    dependsOn(
        nativeSignaturePatch,
        hideStoriesBarPatch,
        hideFeedVideoSectionPatch,
        hideTimelineZVideoTabPatch,
        disableVideoAutoplayPatch,
        disableTimelinePrecacheAndReloadPatch,
        disableAutoShareProfilePatch,
        holdStoryAtEndPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloContactsGridFocusReaderMusicPatch = patch(
    name = "5x2 Contacts Grid, Focus Reader & Profile MP3 Music",
    description = "Expands search recent contacts to a dense 5x2 grid, adds distraction-free Chat Focus Reader mode, and restores Profile MP3 Music.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("05 · Layout & Declutter")
    dependsOn(
        nativeSignaturePatch,
        searchRecentContactsGridPatch,
        chatFocusReaderPatch,
        restoreProfileMusicPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 10. PURE-JAVA CALL STUDIO & FLOATING CHAT HEADS (4)
// =========================================================================

@Suppress("unused")
val zaloPureJavaCallRecorderPatch = patch(
    name = "Pure-Java 1:1 & Group Voice/Video Call Recorder",
    description = "Records 1:1 and group voice/video calls cleanly in AAC/Opus/H.264/HEVC using 100% pure-Java MediaMuxer, plus per-contact Call Recordings history in the Messages long-press menu & Chat Info filtered by incoming/outgoing direction and time-of-day slots.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        callRecordingPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloCallNetworkHudVolumeBoostPatch = patch(
    name = "Live Call Network Quality HUD & Call Volume Boost",
    description = "Displays real-time Wi-Fi/4G/5G call signal/latency HUD during calls and boosts voice call earpiece/speaker volume cleanly.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        callNetworkQualityHudPatch,
        boostCallVolumePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloVideoCallEnhancementsToastPatch = patch(
    name = "Video Call Rotation, Beauty & Hide Ended Toast",
    description = "Unlocks smooth landscape video-call rotation, adds a clean-room GPU Bilateral Video Call Beauty Studio (6 presets, 5 live sliders, replaces Zalo's blotchy native blur for preview & outgoing video), and silences intrusive Call-Ended toast banners.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        enhanceVideoCallsPatch,
        hideCallEndedToastPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloFloatingChatHeadsBoundsGuardPatch = patch(
    name = "Floating Mini Chat Heads & Foldable Bounds Guard",
    description = "Enables touch-safe floating Mini Chat Heads, smart screen-edge clamping across rotations, and opt-in adaptive Dual-Pane split Messages layout on foldables & tablets.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        chatHeadsPatch,
        miniChatBoundsRotationGuardPatch,
        dualPaneFoldablePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 11. PRO MEDIA, VOICE & STICKER STUDIO (5)
// =========================================================================

@Suppress("unused")
val zaloLosslessPhotoVideoUploadPatch = patch(
    name = "Lossless Full-Res Photos & 1080p/60fps Video Upload",
    description = "Sends photos in uncompressed original resolution and forces maximum 1080p/60fps video upload bitrate.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        sendPhotoAsFilePatch,
        forceHighestVideoQualityPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloMediaStorySaverExpiredAccessPatch = patch(
    name = "1-Tap Media, Story, ZVideo Saver & Expired Access",
    description = "Adds 1-tap avatar, cover, Story, ZVideo, and HLS media downloads and keeps locally cached expired media accessible.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        saveMediaPatch,
        keepExpiredMediaPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloStudioVoiceNotesSpeedSaverPatch = patch(
    name = "44.1kHz Studio Voice Notes, Speed & .m4a Saver",
    description = "Upgrades voice messages to crisp 44.1kHz studio audio with persistent playback speed control and 1-tap .m4a audio export.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        voiceNoteToolsPatch,
        highQualityVoiceMessagesPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloStickerGifSaverCompactTrayPatch = patch(
    name = "Sticker/GIF Saver, Hidden Packs & Compact Tray",
    description = "Saves stickers & GIFs, shares hidden sticker packs, disables sticker autoplay & suggestion clutter, and compacts the sticker tray.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        saveStickerPatch,
        shareHiddenStickerPacksPatch,
        disableAutoPlayStickersPatch,
        hideStickerSuggestionsPatch,
        compactStickerPickerBarPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloWallCommentGooglePhotosPatch = patch(
    name = "4-Surface Wall & Comment Google Photos Picker",
    description = "Enables picking images directly from Google Photos across QuickCommentView, FeedDetailsView, ImageCommentView, and UpdateStatusView.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        wallCommentGooglePhotosPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 12. POWER COMPOSER, TRANSLATOR & AUTO-REPLY (5)
// =========================================================================

@Suppress("unused")
val zaloRichComposerVnCalculatorPatch = patch(
    name = "Rich Text Toolbar, Inline VN Calculator & Quick Replies",
    description = "Adds Markdown/Rich Text toolbar (Aa), inline Vietnamese money/math calculator (=150k*3+30k + 1-tap VietQR), uncapped quick replies, and expandable input lines.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        richTextFormattingPatch,
        unlimitedQuickMessagesPatch,
        messageInputLinesPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloInlineTranslatorSmartAutoReplyPatch = patch(
    name = "Inline 8-Language Chat Translator & Smart Auto-Reply",
    description = "Translates chat messages inline across 8 languages and runs schedule-linked auto-reply profiles (Driving/After-Work/Meeting/Weekend + VIP skip).",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        inlineMessageTranslatorPatch,
        smartAutoReplyPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloExternalLinksCopyTimestampsPatch = patch(
    name = "External Browser Links, Substring Copy & Exact Time",
    description = "Opens chat links in your default external browser, unlocks partial substring & zero-width-free text copy, and displays exact HH:mm:ss timestamps.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        openLinksExternallyPatch,
        copyMessagePartPatch,
        cleanTextQuickCopyPatch,
        exactTimestampsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloChatErgonomicsMultiSelectPinPatch = patch(
    name = "Chat Ergonomics (Auto-Hide KB, Awake, 200-Select, Pin Jump)",
    description = "Auto-hides keyboard on scroll, keeps screen awake in chat, expands multi-select to 200 messages / 100 photos, and adds 1-tap pinned-message jump.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        autoHideKeyboardPatch,
        keepScreenOnInChatPatch,
        expandMultiSelectLimitPatch,
        quickJumpPinnedMessagesPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloCustomReactionsThanosDeletePatch = patch(
    name = "Custom Reactions, Thanos Delete & Disable Chat FX",
    description = "Unlocks custom & native expanded chat reaction emojis, hides quick media heart/forward icons (opt-in), adds Thanos snap instant-delete animations, and disables distracting chat effects.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        disableChatEffectsPatch,
        reactionControlsPatch,
        minimalMediaButtonsPatch,
        instantDeleteEffectPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 13. MICROG DRIVE BACKUP & MAPS BRIDGE (3)
// =========================================================================

@Suppress("unused")
val zaloMicroGDriveBackupOAuthPatch = patch(
    name = "MicroG-RE Google Drive Backup & OAuth Recovery",
    description = "Restores the hidden Google Drive backup UI, bridges Drive tokens & OAuth consent cleanly through MicroG-RE, and bypasses Drive Contacts permission nags.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("08 · Backup & System")
    dependsOn(
        nativeSignaturePatch,
        restoreGoogleDriveBackupPatch,
        driveBackupMicroGPatch,
        bypassDriveContactsPermissionPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloBackupIntervalUnlimitedMediaAgePatch = patch(
    name = "Configurable Backup Intervals & Unlimited Media Age",
    description = "Unlocks 1h/3h/6h/12h native Drive backup intervals and removes cloud media backup age cutoffs.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("08 · Backup & System")
    dependsOn(
        nativeSignaturePatch,
        configurableBackupIntervalPatch,
        removeBackupMediaLimitPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloMicroGMapsLocationBridgePatch = patch(
    name = "MicroG Dynamite Google Maps Location Bridge",
    description = "Routes Zalo's in-app location sharing map cleanly through 16KB-page-size crash-safe MicroG Dynamite Google Maps or an optional custom Google Maps API key (no MicroG required).",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("08 · Backup & System")
    dependsOn(
        nativeSignaturePatch,
        googleMapsMicroGPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
    mapsApiKeyOption()
    execute {
        val customKey = mapsApiKeyOption.value?.trim().orEmpty()
        if (customKey.isNotEmpty()) {
            ZaloPolicyKernel.applyManifestPrivacyPolicy(
                permissionsToStrip = emptySet(),
                metaData = mapOf("com.google.android.geo.API_KEY" to customKey),
            )
            bakeStringStub(MAPS_MICROG, "bakedMapsKeyMode", "custom")
        }
    }
}

// =========================================================================
// 14. HIDDEN ZALO CLIENT FEATURES LAB (1)
// =========================================================================

@Suppress("unused")
val zaloHiddenFeaturesLabPatch = patch(
    name = "Hidden Zalo Client Features Lab (Undo, HTTP/3, CameraX, PDF)",
    description = "Adds 7 opt-in live toggles unlocking 40 verified hidden Zalo client flags: 10s Undo Delete, Floating Date, Realtime Inbox Preview, In-Chat Audio Player, MiniApp PDF, Native View Origin, HTTP/3 (QUIC), Modern CameraX, MediaPipe Face FX, Story Beauty, Friend Cleanup, E2EE Incognito, Clone Group, Account Data Export, Native TTS/STT (incl. E2EE), AI Vision OCR, CallStyle, and JPEG XL/HEIC.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("10 · Experimental Labs")
    dependsOn(
        nativeSignaturePatch,
        hiddenZaloFeaturesPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}
