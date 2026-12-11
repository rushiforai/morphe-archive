/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloFlagshipSuites.kt
// Kotlin / Morphe Patcher 2.x / Curated 20-Patch Flagship Zalo X0R Suite (consolidated from 141 micro-patches, zero feature loss)

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

@Suppress("unused")
val vietnamAntiScamSecurityShieldPatch = patch(
    name = "Vietnam Anti-Scam & Security Shield",
    description = "[11 Features] • Anti-Phishing Shield (Punycode/IDN/VNeID/VN-Bank lookalikes, SSRF-safe HEAD preview) • Interactive Link Redirect Sandbox & Tracker Stripper • Lossless EXIF/GPS Photo Scrubber • Privacy Mosaic & CCCD Anti-Fraud Watermark Studio • Local Offline AES-256-GCM (.kxv) Vault + Decoy PIN • Biometric App & Per-Chat Lock • Passcode Relock Delay • Recents Thumbnail Shield • 1-Tap Message Privacy Blur • Lockscreen Notification Stealth • All live-toggleable in Aurora v5.1",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        phishingLinkGuardPatch,
        stripPhotoExifPatch,
        biometricAppLockPatch,
        passcodeRelockGracePatch,
        hideInRecentsPatch,
        messageShieldPatch,
        notificationPrivacyShieldPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val ghostModeStealthPrivacySuitePatch = patch(
    name = "Ghost Mode, Anti-Recall & Stealth Privacy Suite",
    description = "[10 Features] • Master 1-Tap Ghost Mode (6 shields) • Anti-Recall Keeper & Local Recalled Message History Vault (auto-ON on install, live-toggleable, inline badge + TXT/JSON export) • Hide Read Receipts (+ on-demand Mark as Read btn) • Hide Delivery Receipts • Hide Typing Indicator • Hide Voice-Recording Indicator • Anonymous Story Views • Private Online Presence • Per-Chat Read-Only Composer Lock • Custom Disappearing TTL (10s–7d) & E2EE Everywhere",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        oneTapGhostModePatch,
        recalledMessageVaultPatch,
        hideReadReceiptsPatch,
        hideDeliveryReceiptsPatch,
        hideTextTypingPatch,
        hideStoryViewsPatch,
        viewOnlineStatusPrivatelyPatch,
        readOnlyChatsPatch,
        customDisappearingTtlPatch,
        enableE2eeEverywherePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val adFreeZeroTelemetryShieldPatch = patch(
    name = "Ad-Free & Zero-Telemetry Shield",
    description = "[10 Features] • Hide Inbox ZInstant Ads • Hide Timeline Sponsored Cards • Disable Story/Community/Adtima Offline Ads • Hide ZVideo Feed Ads • Clean Global Search OA Promos • Block Rating & Update Nags • Strip Ad ID & Firebase Crashlytics • Block Background Trackers • Block QoS Telemetry Endpoints • Bypass Built-In DoH for Private DNS / AdGuard",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        disableSponsoredAdsPatch,
        hideMessageAdsPatch,
        hideFeedAdsPatch,
        hideZaloVideoAdsPatch,
        disableTelemetryPatch,
        blockZaloTrackingEndpointsPatch,
        blockBackgroundTrackersPatch,
        cleanGlobalSearchPatch,
        disableBuiltInDohPatch,
        blockRatingPromptsPatch,
        hideUpdatePromptsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val accidentalTapSafetyGuardsPatch = patch(
    name = "Accidental-Tap Safety Guards",
    description = "[5 Features] • Confirm Before Voice/Video/Group Call • Per-Chat Confirm Send Guard (60s grace unlock for work groups) • Double-Tap Sticker Send Guard • Two-Tap Unfriend & Leave-Group Protection • Hide Accidental Call-Back Buttons in Chat List",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        confirmBeforeCallPatch,
        confirmSendGuardPatch,
        confirmStickerSendPatch,
        confirmUnfriendLeaveGroupPatch,
        hideChatListCallButtonPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val offlineVietQrOcrEntityStudioPatch = patch(
    name = "Offline VietQR, OCR & Entity Studio",
    description = "[7 Features] • Offline Live Scannable VietQR Invoice Card PNG Renderer & 1-Tap Zalo Share (45+ VN NAPAS Banks, CRC-16, Saved Default STK) • Group Bill Splitter + Scannable VietQR Card • Multi-Photo Watermarked A4 PDF Binder (Scan & CCCD Stamp) • 1-Tap Zero-Permission Calendar Meeting Extractor (Meet/Zoom/VN dates) • On-Device Image OCR & QR Scanner • Chat Entity Extractor (VN Bank STK -> 1-Tap Live VietQR, Phones, Courier Tracking, Links) • Live Media Info Inspector (EXIF/GPS, HD Verdict)",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        imageOcrPatch,
        chatEntityExtractorPatch,
        mediaInfoPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val personalCrmNotesChatExporterPatch = patch(
    name = "Personal CRM, Notes & Chat Exporter",
    description = "[12 Features] • Searchable Per-Contact Notes Vault • Offline Group Focus Digest & VN Money Tally (150k/1tr5/links/actions) • Unlimited Local Message Bookmarks • Per-Chat Local Message Reminders • Liquid Glass Inbox Filter Chips & Custom Chat Tags • Comm4Work Chat Labels • My Cloud PIN Hide & 10-Chat Pinning • Group Nicknames • Quick Chat Header Rename • Offline HTML/TXT Chat History Exporter • Auto-Save Chat Drafts • Zero Cloud Sync",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        contactNotesPatch,
        messageBookmarksPatch,
        localMessageReminderPatch,
        inboxFilterChipsPatch,
        unlockChatLabelsPatch,
        unlockMyCloudHideAndPinningPatch,
        enableGroupNicknamesPatch,
        quickRenameInChatHeaderPatch,
        offlineChatExporterPatch,
        autoSaveChatDraftsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val fastPushSmartNotificationEnginePatch = patch(
    name = "Fast Push & Smart Notification Engine",
    description = "[10 Features] • Non-Root Fast Push Accelerator (rate-budgeted FCM WakeLock, 15s reconnect cap, Keep-Alive) • Work-Hours Quiet Schedule & VIP Bypass (overnight + weekends, calls immune) • Vietnamese Diacritic-Insensitive Notification Rules • 500-Entry Notification History Log • Burst Notification Cooldown • Quick Mark-Read Action • Promo OA Mute • Stranger Alert Filter • Group @All Silence • Custom & Per-Contact Ringtones",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        fastNotificationsPatch,
        notificationRulesPatch,
        notificationHistoryPatch,
        notificationCooldownPatch,
        notificationMarkAsReadPatch,
        filterPromoNotificationsPatch,
        enableStrangerNotificationsPatch,
        muteAllNotificationsPatch,
        customSoundsPatch,
        perContactSoundPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val prismGlassVisualThemeStudioPatch = patch(
    name = "PrismGlass AGSL & Visual Theme Studio",
    description = "[10 Features] • Clean-Room PrismGlass Cauchy-Dispersion AGSL (Nav Dock, Chat Screen & Context Menu) • Dynamic Accent Colors & Header Gradient • 5-Target Chat Text & Bubble Color Studio • Custom Chat Wallpaper Studio • Custom Typeface & App Font Scale (89%–160%) • Animated Avatar Comet • WCAG High-Contrast Timestamps • Zero-Overlay OLED Night Dimmer & Warm Filter • 90/120/144Hz High Refresh Rate Lock • Live Aurora v5.0 Theme Sync",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        liquidGlassNavigationBarPatch,
        chatScreenGlassPatch,
        conversationGlassMenuPatch,
        customAccentColorPatch,
        customChatTextColorPatch,
        customChatWallpaperPatch,
        customFontPatch,
        customAppFontScalePatch,
        chatAvatarCometPatch,
        highContrastChatTimestampsPatch,
        oledNightDimmerPatch,
        forceHighRefreshRatePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val inboxTimelineNavigationDeclutterPatch = patch(
    name = "Inbox, Timeline & Navigation Declutter",
    description = "[14 Features] • Hide & Reorder Bottom Navigation Tabs • Minimal Top Bar • Per-Chat Inbox Privacy Declutter • Hide Media Box, Business Box & OA Messages • Hide zStyle, zCloud & Birthday Banners • Hide Stories, ZVideo & Friend Suggestions • Hide Tooltips & Discovery Red Dots • Disable Timeline Video Autoplay & Background Precache • Hold Stories at End • Disable Auto-Share Profile Edits • 5x2 Recent Contacts Grid • Chat Focus Reader • Restore Profile MP3 Music",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        customizeNavigationTabsPatch,
        minimalTopBarPatch,
        cleanChatListPatch,
        hideMediaBoxPatch,
        hideBusinessBoxPatch,
        hideOfficialAccountsPatch,
        hideZStyleBusinessPatch,
        hideFriendSuggestionsPatch,
        hideChatTooltipsPatch,
        hideZCloudPromptsPatch,
        hideBirthdayHubPatch,
        hideDiscoveryRedDotsPatch,
        hideStoriesBarPatch,
        hideFeedVideoSectionPatch,
        hideTimelineZVideoTabPatch,
        disableVideoAutoplayPatch,
        disableTimelinePrecacheAndReloadPatch,
        disableAutoShareProfilePatch,
        holdStoryAtEndPatch,
        searchRecentContactsGridPatch,
        chatFocusReaderPatch,
        restoreProfileMusicPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val pureJavaCallStudioHudPatch = patch(
    name = "Pure-Java Call Studio & Quality HUD",
    description = "[7 Features] • 100% Pure-Java 1:1 & Group Voice/Video Call Recorder (AAC/Opus/H.264/HEVC, zero native JNI hooks) • Live Wi-Fi/4G/5G Call Network Quality HUD • Native Call Volume Boost • Video Call Rotation & Beauty Unlock • Call-Ended Toast Suppressor • Floating Mini Chat Heads (Touch-Safe) • Foldable & Rotation Bounds Guard",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        callRecordingPatch,
        callNetworkQualityHudPatch,
        boostCallVolumePatch,
        enhanceVideoCallsPatch,
        hideCallEndedToastPatch,
        chatHeadsPatch,
        miniChatBoundsRotationGuardPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val proMediaVoiceStickerStudioPatch = patch(
    name = "Pro Media, Voice & Sticker Studio",
    description = "[10 Features] • Lossless Full-Resolution Photo Sender • Uncompressed 1080p/60fps Video Uploads • 1-Tap Avatar/Cover/Story/ZVideo/HLS Saver • Expired Media Access Preservation • 44.1kHz Studio Voice Notes • Persistent Voice Playback Speed & .m4a Downloader • Sticker & GIF Saver • Hidden Sticker Pack Sharing • Anti-Autoplay & Compact Sticker Tray • 4-Surface Wall/Comment Google Photos Picker",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        sendPhotoAsFilePatch,
        forceHighestVideoQualityPatch,
        saveMediaPatch,
        keepExpiredMediaPatch,
        voiceNoteToolsPatch,
        highQualityVoiceMessagesPatch,
        saveStickerPatch,
        shareHiddenStickerPacksPatch,
        disableAutoPlayStickersPatch,
        hideStickerSuggestionsPatch,
        compactStickerPickerBarPatch,
        wallCommentGooglePhotosPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val powerComposerTranslatorAutoReplyPatch = patch(
    name = "Power Composer, Translator & Auto-Reply",
    description = "[15 Features] • Markdown & Rich Text Toolbar (Aa) • Inline Vietnamese Money & Math Calculator in Chat Box (=150k*3+30k, =1tr5/4, =500k-15% + 1-Tap VietQR) • Inline 8-Language Message Translator • Schedule-Linked Context Auto-Reply Profiles (Driving/After-Work/Meeting/Weekend + VIP Skip) • Uncapped Quick-Reply Templates • Expandable Composer Height • External Browser Link Routing • Partial Substring & Zero-Width-Free Copy • Exact HH:mm:ss Timestamps • Auto-Hide Keyboard • Keep Screen Awake • 200-Msg / 100-Photo Multi-Select • Pinned-Message Jump • Custom Reactions • Thanos Delete",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        richTextFormattingPatch,
        unlimitedQuickMessagesPatch,
        messageInputLinesPatch,
        openLinksExternallyPatch,
        copyMessagePartPatch,
        cleanTextQuickCopyPatch,
        exactTimestampsPatch,
        autoHideKeyboardPatch,
        keepScreenOnInChatPatch,
        expandMultiSelectLimitPatch,
        quickJumpPinnedMessagesPatch,
        disableChatEffectsPatch,
        reactionControlsPatch,
        instantDeleteEffectPatch,
        inlineMessageTranslatorPatch,
        smartAutoReplyPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val microGDriveBackupMapsSuitePatch = patch(
    name = "MicroG Drive, Backup & Maps Suite",
    description = "[6 Features] • Restore Hidden Google Drive Backup UI • MicroG-RE OAuth Consent Recovery & Drive Token Bridge • Bypass Drive Contacts Permission • Configurable 1/3/6/12h Backup Intervals • Remove Cloud Media Backup Age Cutoff • Leak-Safe MicroG Dynamite Google Maps Location Bridge",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        restoreGoogleDriveBackupPatch,
        driveBackupMicroGPatch,
        bypassDriveContactsPermissionPatch,
        configurableBackupIntervalPatch,
        removeBackupMediaLimitPatch,
        googleMapsMicroGPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}
