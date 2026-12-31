/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloFlagshipSuites.kt
// Kotlin / Morphe Patcher 2.x / Modular 50-Patch Zalo Studio & Feature Catalog (43 Flagship Suites + 7 Standalone, 135 internal modules, zero feature loss)

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

internal val mapsApiKeyOption = stringOption(
    key = "mapsApiKey",
    default = null,
    title = "Custom Google Maps API key",
    description = "Optional Google Maps SDK API key to inject into com.google.android.geo.API_KEY in AndroidManifest.xml (enables Maps directly without MicroG).",
    required = false,
)

// =========================================================================
// 01 · SECURITY, STEALTH & PRIVACY (8)
// =========================================================================

@Suppress("unused")
val zaloPhishingLinkSandboxPatch = patch(
    name = "Punycode Anti-Phishing & Link Redirect Sandbox",
    description = "Detects Punycode/IDN/VNeID/VN-Bank lookalike scam links with SSRF-safe HEAD preview, interactive redirect chain sandbox, and URL tracker stripping.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        // URL analysis and warning UI do not alter signing checks.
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
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        // The upload hook also exposes the local studios; no signing dependency.
        stripPhotoExifPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloBiometricAppLockPatch = patch(
    name = "Biometric Chat & App Lock",
    description = "Secures Zalo & private chats with fail-closed biometric/PIN authentication.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        biometricAppLockPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloPasscodeRelockGracePatch = patch(
    name = "Passcode Relock Grace Timer",
    description = "Configures background relock grace intervals before re-prompting for biometric/PIN lock.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        // Keep the stock authentication and signing paths untouched.
        passcodeRelockGracePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloRecentsBlurNotifShieldPatch = patch(
    name = "Recents Shield, Message Blur & Lockscreen Redactor",
    description = "Blanks Zalo previews in Android Recents, adds 1-tap shoulder-surfing Message Privacy Blur, and redacts lockscreen previews.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        // All three controls use local view, lifecycle and notification hooks.
        hideInRecentsPatch,
        messageShieldPatch,
        notificationPrivacyShieldPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloProtectedChatFreedomPatch = patch(
    name = "Protected Chat Screenshot & Copy Freedom",
    description = "Adds opt-in screenshot, screen recording, forwarding, and copy freedom in protected conversations.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        protectedChatFreedomPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloMasterGhostStealthReceiptsPatch = patch(
    name = "1-Tap Master Ghost Mode & Stealth Receipts",
    description = "Activates 1-Tap Master Ghost Mode (6 stealth shields) and suppresses Read/Delivery/Typing receipts with per-chat stealth overrides.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        oneTapGhostModePatch,
        hideReadReceiptsPatch,
        hideDeliveryReceiptsPatch,
        hideTextTypingPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloStealthStoryOnlinePeekPatch = patch(
    name = "Stealth Story Viewer, Online Status & Peek",
    description = "Views stories & online status privately and adds Read-Only Peek & Pop chat preview without triggering read receipts.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        hideStoryViewsPatch,
        viewOnlineStatusPrivatelyPatch,
        chatPeekPreviewPatch,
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
val zaloReadOnlyTtlE2eePatch = patch(
    name = "Read-Only Composer Lock, Custom TTL & E2EE",
    description = "Locks the message input box on chosen announcement/work chats, unlocks flexible disappearing message timers (10s–7d), and enables End-to-End Encryption controls across supported chats.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        readOnlyChatsPatch,
        customDisappearingTtlPatch,
        enableE2eeEverywherePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloConfirmCallSendStickerGuardsPatch = patch(
    name = "Call, Send & Sticker Confirmation Guards",
    description = "Prevents accidental taps with confirmation prompts before calling or sending messages/media/stickers (with 60s grace unlock), and hides chat-list call buttons.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        confirmBeforeCallPatch,
        hideChatListCallButtonPatch,
        confirmSendGuardPatch,
        confirmStickerSendPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloConfirmUnfriendLeaveGuardPatch = patch(
    name = "Unfriend & Group Leave Protection",
    description = "Adds two-tap confirmation protection before unfriending a contact or leaving a group.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        confirmUnfriendLeaveGroupPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloHiddenChatShieldSuitePatch = patch(
    name = "Stealth Hidden Chat Search & Biometric Shield",
    description = "Authenticate before opening bookmarks. Hide locked conversations in recent suggestions, contact results and compact message results.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("01 · Security & Privacy")
    dependsOn(
        nativeSignaturePatch,
        hiddenChatShieldPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 02 · CALLS, CAMERA & MEDIA STUDIO (7)
// =========================================================================

@Suppress("unused")
val zaloPureJavaCallRecorderPatch = patch(
    name = "Pure-Java 1:1 & Group Voice/Video Call Recorder",
    description = "Records 1:1 and group voice/video calls cleanly in AAC/Opus/H.264/HEVC using 100% pure-Java MediaMuxer, plus per-contact Call Recordings history in the Messages long-press menu & Chat Info filtered by direction and time.",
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
val zaloVideoCallBeautyVolumeHudPatch = patch(
    name = "Video Call Beauty, Rotation, Volume Boost & HUD",
    description = "Adds GPU Bilateral Video Call Beauty Studio (6 presets, 5 sliders), smooth landscape rotation, live Wi-Fi/4G/5G call network quality HUD, earpiece/speaker volume boost, and silences Call-Ended toasts.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        enhanceVideoCallsPatch,
        hideCallEndedToastPatch,
        callNetworkQualityHudPatch,
        boostCallVolumePatch,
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

@Suppress("unused")
val zaloProCameraVideoCapturePatch = patch(
    name = "Pro Camera & 1080p Video Capture",
    description = "Upgrades Camera2/CameraX capture JPEG quality (95%/100% Pro Lossless) and unlocks 1080p/60fps video uploads.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        // Capture and transcode hooks do not depend on signing changes.
        improveCameraQualityPatch,
        forceHighestVideoQualityPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloLosslessPhotosWallPickerPatch = patch(
    name = "Lossless Original Photos & Wall Picker",
    description = "Sends uncompressed full-resolution photos and enables 4-surface Wall/Comment Google Photos picking.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        sendPhotoAsFilePatch,
        wallCommentGooglePhotosPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloMediaStorySaverPatch = patch(
    name = "1-Tap Media, Story Saver & Expired Media",
    description = "Adds 1-tap avatar, cover, Story, ZVideo, and HLS media downloads and keeps expired media accessible.",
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
val zaloFileKeeperMediaPurgePatch = patch(
    name = "Chat File Keeper & Bulk Media Purge",
    description = "Auto-archives chat documents in Chat File Keeper and adds 1-tap per-chat Delete All Media.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        chatFileKeeperPatch,
        installApkFilesPatch,
        openDocumentsInAppPatch,
        deleteAllChatMediaPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloCallAutomationSuitePatch = patch(
    name = "Per-Contact Call Auto-Record & Auto-Mute",
    description = "Confirm recording by contact. Optionally request mute after connection for listed foreground voice or video calls. Initial audio may be heard.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        callAutomationPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloVoiceNoteDspSuitePatch = patch(
    name = "Voice Note Mic Gain & Noise Gate DSP",
    description = "Trim downloaded voice notes, adjust gain, gate quiet samples and preview a 16 kHz AAC copy before saving. Does not process the live microphone.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        // Editing a downloaded copy does not require a signature or diagnostic patch.
        voiceNoteDspPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloStudioVoiceNotesSpeedSaverPatch = patch(
    name = "44.1kHz Studio Voice Notes, Speed & .m4a Saver",
    description = "Upgrades voice messages to crisp 44.1kHz studio audio with persistent playback speed control, on-device voice-to-text transcript, and 1-tap .m4a audio export.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        // Voice settings, playback and message actions do not require signature changes.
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

// =========================================================================
// 03 · STUDIOS, CRM & PRODUCTIVITY (10)
// =========================================================================

@Suppress("unused")
val zaloOfflineOcrQrMediaInspectorPatch = patch(
    name = "On-Device Image OCR, QR Scanner & Media Inspector",
    description = "Extracts Vietnamese/English text and scans QR/VietQR codes offline from chat images, and inspects resolution, file size, EXIF camera metadata, and GPS risk live on photos & videos.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        imageOcrPatch,
        mediaInfoPatch,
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
val zaloCrmNotesBookmarksRemindersDraftsPatch = patch(
    name = "CRM Contact Notes, Bookmarks, Reminders & Drafts",
    description = "Stores searchable offline CRM notes per contact, Group Focus Digest & VN Money Tally, unlimited local message bookmarks, per-chat local follow-up reminders, and auto-saved composer drafts.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        contactNotesPatch,
        messageBookmarksPatch,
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
val zaloMyCloudPinningPatch = patch(
    name = "My Cloud PIN Lock, 10-Chat & Share Pinning",
    description = "Unlocks My Cloud PIN protection, raises pinned-chat limit to 10, and pins favorite chats at top of Share/Forward sheet.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        unlockMyCloudHideAndPinningPatch,
        shareSheetPinnedPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloGroupNicknamesQuickRenamePatch = patch(
    name = "Group Member Nicknames & Quick Header Rename",
    description = "Enables custom group member nicknames and adds 1-tap quick contact rename in the chat header.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        enableGroupNicknamesPatch,
        fakeGroupRolePatch,
        quickRenameInChatHeaderPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloScheduledMessagesSuitePatch = patch(
    name = "Scheduled Message Queue & Birthday Auto-Sender",
    description = "Type /hen followed by text to schedule a local draft once, daily or yearly. Review with /hen in the same chat and send manually.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        scheduledMessagesPatch,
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
        sendLongTextAsFilePatch,
        unlimitedQuickMessagesPatch,
        messageInputLinesPatch,
        composerIconArrangerPatch,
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
val zaloChatErgonomicsMultiSelectPatch = patch(
    name = "Chat Ergonomics, Multi-Select & Pin Jump",
    description = "Auto-hides keyboard on scroll, expands input lines & multi-select to 200/100, keeps screen awake, and adds 1-tap pin jump.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        autoHideKeyboardPatch,
        messageInputLinesPatch,
        keepScreenOnInChatPatch,
        expandMultiSelectLimitPatch,
        quickJumpPinnedMessagesPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloExternalLinksCopyExactTimePatch = patch(
    name = "External Link Opener, Partial Copy & Exact Time",
    description = "Opens links in external browser, unlocks partial substring & zero-width-free copy, and shows exact HH:mm:ss timestamps.",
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
// 04 · APPEARANCE & PRISMGLASS STUDIO (4)
// =========================================================================

@Suppress("unused")
val zaloPrismGlassAgslChromePatch = patch(
    name = "PrismGlass AGSL Nav Dock, Chat & Context Menu",
    description = "Renders Cauchy-dispersion PrismGlass refractive glass across the navigation dock, chat chrome, and conversation context menus, plus an opt-in Full-Bleed iOS 26 Floating Glass mode.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("04 · Appearance & Layout")
    dependsOn(
        // Scope the suite to the shared visual components.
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
    category("04 · Appearance & Layout")
    dependsOn(
        nativeSignaturePatch,
        customAccentColorPatch,
        customChatTextColorPatch,
        chatAvatarCometPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloWallpaperTypefaceScaleTimestampsPatch = patch(
    name = "Custom Wallpaper, Typeface, Font Scale & Timestamps",
    description = "Applies custom per-chat wallpapers with WCAG AAA high-contrast timestamps, loads custom .ttf/.otf typefaces, and fine-tunes global font scaling from 89% to 160%.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("04 · Appearance & Layout")
    dependsOn(
        nativeSignaturePatch,
        customChatWallpaperPatch,
        highContrastChatTimestampsPatch,
        customFontPatch,
        customAppFontScalePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloOledNightDimmer120HzPatch = patch(
    name = "OLED Night Comfort Dimmer & 120Hz Refresh Lock",
    description = "Adds a touch-through OLED night and warm amber dimmer, plus a preferred refresh rate up to the display's supported maximum.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("04 · Appearance & Layout")
    dependsOn(
        // Both hooks use Android activity lifecycles; no native patch is required.
        oledNightDimmerPatch,
        forceHighRefreshRatePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 05 · LAYOUT & DECLUTTER (4)
// =========================================================================

@Suppress("unused")
val zaloNavTabsMinimalTopBarPatch = patch(
    name = "Bottom Navigation Customizer & Minimal Top Bar",
    description = "Hides and reorders Zalo bottom navigation tabs and streamlines the top bar for a cleaner workspace.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("04 · Appearance & Layout")
    dependsOn(
        // The tab builder and top bar integration are independent of native patches.
        customizeNavigationTabsPatch,
        minimalTopBarPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloInboxBoxesOaDeclutterPatch = patch(
    name = "Inbox Privacy Declutter & Compact Layout",
    description = "Adds per-chat inbox privacy declutter, local chat highlight flags, compact inbox row layout, and hides Media & Business boxes.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("04 · Appearance & Layout")
    dependsOn(
        cleanChatListPatch,
        compactInboxLayoutPatch,
        highlightChatsPatch,
        hideMediaBoxPatch,
        hideBusinessBoxPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
    execute { bindInboxRefresh() }
}

@Suppress("unused")
val zaloOfficialAccountsZStyleBlockerPatch = patch(
    name = "Official Accounts & zStyle Blocker",
    description = "Hides Official Accounts & zStyle boxes from Messages with per-OA VN Bank/EVN allowlist support.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("04 · Appearance & Layout")
    dependsOn(
        nativeSignaturePatch,
        hideOfficialAccountsPatch,
        hideZStyleBusinessPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloTimelineStoriesZCloudClutterPatch = patch(
    name = "Timeline, Stories, zCloud & UI Clutter Blocker",
    description = "Hides Stories bar, Feed Video & ZVideo tab, disables video autoplay & precache reload, holds stories at end, stops auto-sharing profile updates, and strips friend cards, tooltips, zCloud prompts, Birthday Hub & Discovery dots.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("04 · Appearance & Layout")
    dependsOn(
        nativeSignaturePatch,
        hideFriendSuggestionsPatch,
        hideChatTooltipsPatch,
        hideZCloudPromptsPatch,
        hideBirthdayHubPatch,
        hideDiscoveryRedDotsPatch,
        hideOnlineDotsPatch,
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
    category("04 · Appearance & Layout")
    dependsOn(
        nativeSignaturePatch,
        searchRecentContactsGridPatch,
        chatFocusReaderPatch,
        restoreProfileMusicPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 06 · FAST PUSH & SMART NOTIFICATIONS (4)
// =========================================================================

@Suppress("unused")
val zaloFastPushAcceleratorPatch = patch(
    name = "Non-Root Fast Push Accelerator & Keep-Alive",
    description = "Optional FCM wake budget, bounded reconnect delay, and a separately controlled Keep-Alive service.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("05 · Notifications")
    dependsOn(
        // The app lifecycle, FCM and reconnect hooks do not require a signing dependency.
        fastNotificationsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloSmartNotifRulesAtAllMutePatch = patch(
    name = "VN Notification Keyword Rules & @All Mute",
    description = "Adds Work-Hours Quiet Schedule with VIP/call bypass, Vietnamese diacritic-insensitive alert rules, and Group @All mute.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("05 · Notifications")
    dependsOn(
        // Uses the stock notification gates and shared ChatInfo row bridge.
        notificationRulesPatch,
        muteAllNotificationsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloNotifCooldownHistoryPatch = patch(
    name = "Notification Burst Cooldown & History Log",
    description = "Adds 500-entry offline notification history log and burst cooldown throttling.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("05 · Notifications")
    dependsOn(
        // Shares only the account-validated notification poster and Settings hooks.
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
    category("05 · Notifications")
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
    description = "Sets custom global alert sounds and distinct per-contact notification tones with Android 8+ channel sound-reset protection.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("05 · Notifications")
    dependsOn(
        // The ringtone, notification and menu hooks do not require a signing dependency.
        customSoundsPatch,
        perContactSoundPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 07 · ADS & ZERO-TELEMETRY SHIELDS (3)
// =========================================================================

@Suppress("unused")
val zaloAdFreeInboxFeedZVideoPatch = patch(
    name = "Ad-Free Inbox, Timeline, Stories & ZVideo Blocker",
    description = "Removes inbox ZInstant ads, timeline sponsored cards, Story/Community/Adtima offline ads, ZVideo ads, rolled-media/reaction promos, mutual-feed surveys, and fixed notification-restriction nag banners.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("06 · Ads, Telemetry & System")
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
    category("06 · Ads, Telemetry & System")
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
    category("06 · Ads, Telemetry & System")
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
// 08 · BACKUP & MICROG SYSTEM (2)
// =========================================================================

@Suppress("unused")
val zaloMicroGDriveBackupIntervalsPatch = patch(
    name = "MicroG-RE Drive Backup, OAuth, Intervals & Media Age",
    description = "Restores Google Drive backup UI, bridges Drive tokens & OAuth consent cleanly through MicroG-RE, bypasses Drive Contacts permission nags, unlocks 1h/3h/6h/12h intervals, and removes cloud media age cutoffs.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("06 · Ads, Telemetry & System")
    dependsOn(
        nativeSignaturePatch,
        restoreGoogleDriveBackupPatch,
        driveBackupMicroGPatch,
        bypassDriveContactsPermissionPatch,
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
    category("06 · Ads, Telemetry & System")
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

@Suppress("unused")
val zaloMediaAutoPurgeSuitePatch = patch(
    name = "Smart Media & Cache Auto-Purge",
    description = "Review old internal cache files and their size before confirming deletion. No unattended deletion.",
    default = true,
) {
    compatibleWith(ZALO_AUDITED_RESOURCE_COMPATIBILITY)
    category("06 · Ads, Telemetry & System")
    dependsOn(
        mediaAutoPurgePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

// =========================================================================
// 10 · EXPERIMENTAL LABS (1)
// =========================================================================

@Suppress("unused")
val zaloHiddenFeaturesLabPatch = patch(
    name = "Hidden Zalo Client Features Lab (Undo, HTTP/3, CameraX, PDF)",
    description = "Adds opt-in controls for partial quotes, pinned messages, GIF search, voice messages, media search, profile shortcuts and one-tap build information alongside the existing client labs. Some features require Zalo services or downloaded modules.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("08 · Experimental Labs")
    dependsOn(
        nativeSignaturePatch,
        bugLogPatch,
        hiddenZaloFeaturesPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloCustomLocationPickerPatch = patch(
    name = "Custom Location Picker (Map, Search & Coordinates)",
    description = "Adds 'Send custom location' inside Zalo's chat location sheet with interactive map pinning, address search, coordinate/URL parsing, and recent pins.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        customLocationPickerPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloConversationNotifAndTypingPatch = patch(
    name = "Per-Conversation Notifications & Inbox Typing",
    description = "Separates message notifications into per-conversation stacks and displays live typing indicators directly on inbox conversation rows.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        conversationNotifGroupingPatch,
        inboxTypingIndicatorPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloSmartwatchCallAndAudioGuardPatch = patch(
    name = "Smartwatch Call Notice & Bluetooth Audio Guard",
    description = "Enhances incoming call notifications with clean caller identity for smartwatches and blocks automatic Bluetooth audio route hijacking during speakerphone calls.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("02 · Calls & Media")
    dependsOn(
        nativeSignaturePatch,
        smartwatchCallNoticePatch,
        callAudioRouteGuardPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val zaloCustomSystemMessagePillPatch = patch(
    name = "Custom System Message Pill",
    description = "Customizes in-chat group system event pills (member joined, approved, left, kicked) per group with {name}/{mention}/{group_name}/{member_count}/{inviter} templates, avatars/icons/banners, custom colors & corner radius, burst batching, delay, and live preview studio.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    category("03 · Studios & Productivity")
    dependsOn(
        nativeSignaturePatch,
        customSystemMessagePillPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}
