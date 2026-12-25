/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.buglog;

import java.util.HashMap;
import java.util.Map;

/**
 * Every Zaxor patch, so each bug-log line names the patch it came from. The id is the patch
 * name in kebab-case ("Keep recalled messages" is {@code keep-recalled-messages}); the Bug log
 * patch fails the build when an applied patch has no constant here, so add one with every new patch.
 *
 * <p>{@code owners} lists the extension code that belongs to the patch, relative to
 * {@code app.zaxor.extension.zalo}: {@code "pkg."} for a package, {@code "pkg.Class"} for a
 * class (and its nested classes), {@code "pkg.Class#method"} for one method of a class several
 * patches share. Crash attribution uses it to name the patch whose extension code was on the stack;
 * anything unlisted is {@link #CORE}.
 */
public enum Patch {
    /** Shared code: settings page, UI helpers, Zalo environment lookups, the update checker, the bug log itself. */
    CORE("core", "settings.", "ui.", "shared.", "update."),
    AMOLED_DARK_THEME("amoled-dark-theme", "appearance.AmoledTheme"),
    BUG_LOG("bug-log", "buglog."),
    CALL_RECORDING("call-recording", "call."),
    CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES("chat-heads-instead-of-android-bubbles", "chat.ChatHeadAction"),
    CLONE_PACKAGE("clone-package"),
    CUSTOM_ACCENT_COLOR("custom-accent-color", "appearance.AccentColor", "appearance.AccentPalette",
        "appearance.AccentArsc", "appearance.AccentColorPage"),
    CUSTOM_APP_ICON("custom-app-icon", "appearance.CustomIcon", "appearance.AppIconPage"),
    CUSTOM_FONT("custom-font", "appearance.CustomFont", "appearance.NativeFontObserver"),
    CUSTOM_SOUNDS("custom-sounds", "sound."),
    CUSTOMIZE_NAVIGATION_TABS("customize-navigation-tabs", "navigation.NavigationTabs", "navigation.NavigationTabsPage"),
    FIX_VIDEO_CALL_VOLUME("fix-video-call-volume", "call.VideoCallAudioFix"),
    DRIVE_BACKUP_VIA_MICROG("drive-backup-via-microg", "backup."),
    GOOGLE_MAPS_VIA_MICROG("google-maps-via-microg", "backup.MapsMicroG", "backup.MapsLocationSource"),
    HIDE_BUSINESS_BOX_IN_MESSAGES("hide-business-box-in-messages", "messages.MessagesTab#isBusinessBoxHidden"),
    HIDE_MEDIA_BOX_IN_MESSAGES("hide-media-box-in-messages", "messages.MessagesTab#isMediaBoxHidden"),
    HIDE_OA_ACCOUNTS_IN_MESSAGES("hide-oa-accounts-in-messages", "messages.OfficialAccounts"),
    HIDE_ADS_IN_MESSAGES("hide-ads-in-messages", "messages.MessagesTab#isMessageAdsHidden"),
    HIDE_DELIVERY_RECEIPTS("hide-delivery-receipts", "chat.ChatOptions#isDeliveryReceiptsHidden"),
    HIDE_FEED_ADS("hide-feed-ads", "feed.FeedAds"),
    HIDE_READ_RECEIPTS("hide-read-receipts", "chat.ChatOptions#isReadReceiptsHidden",
        "chat.ChatOptions#isQuickSeenToggleShown", "chat.ChatOptions#toggleReadReceiptsHidden", "chat.MarkAsRead"),
    HIDE_TEXT_TYPING("hide-text-typing", "chat.ChatOptions#isTypingHidden",
        "chat.ChatOptions#isVoiceRecordingHidden", "chat.ChatOptions#shouldHideTypingEvent"),
    HIDE_ZALO_VIDEO_ADS("hide-zalo-video-ads", "video.VideoAds"),
    LIQUID_GLASS_NAVIGATION_BAR("liquid-glass-navigation-bar", "navigation.LiquidGlassNav", "navigation.DockGlassStretch", "navigation.liquidglass."),
    MARK_AS_READ_FROM_NOTIFICATIONS("mark-as-read-from-notifications", "chat.NotificationMarkAsRead"),
    MESSAGE_INPUT_LINES("message-input-lines", "chat.MessageInputLines"),
    MUTE_ALL_NOTIFICATIONS("mute-all-notifications", "chat.MuteMentionAll"),
    NATIVE_SIGNATURE_FIX("native-signature-fix"),
    OPEN_LINKS_IN_EXTERNAL_BROWSER("open-links-in-external-browser", "chat.ExternalLinks", "chat.UrlCleaner"),
    PASSCODE_RELOCK_GRACE("passcode-relock-grace", "passcode."),
    RICH_TEXT_FORMATTING("rich-text-formatting", "chat.richtext.", "chat.ChatOptions#isRichTextEnabled",
        "chat.ZaloSlashSnippets", "chat.ZaloSlashSnippetBar"),
    SAVE_MEDIA("save-media", "media."),
    SEND_PHOTOS_IN_ORIGINAL_QUALITY("send-photos-in-original-quality",
        "chat.ChatOptions#normalizePhotoQualityMode",
        "chat.ChatOptions#photoQualityMode",
        "chat.ChatOptions#setPhotoQualityMode",
        "chat.ChatOptions#isOriginalPhotoQualityEnabled",
        "chat.ChatOptions#isOriginalOrHdPhotoEnabled",
        "chat.ChatOptions#isHdPhotoDefaultEnabled",
        "chat.ChatOptions#preferOriginalPhotoFlag",
        "chat.ChatOptions#preferHdPhotoFlag",
        "chat.ChatOptions#shouldForceOriginalCameraPhoto",
        "chat.ChatOptions#shouldForceHdCameraPhoto",
        "chat.ChatOptions#shouldForceOriginalClipboardPhoto",
        "chat.ChatOptions#shouldForceHdClipboardPhoto"),
    UNLIMITED_QUICK_MESSAGES("unlimited-quick-messages", "quickmessage."),
    VIEW_ONLINE_STATUS_PRIVATELY("view-online-status-privately", "chat.OnlineStatus"),
    CHAT_FILE_KEEPER("chat-file-keeper", "vault.", "media.ChatFileKeeper"),
    HIDE_STORY_VIEWS("hide-story-views", "extras.ZaxorExtras#isStoryViewsHidden"),
    FORCE_HIGHEST_VIDEO_QUALITY("force-highest-video-quality",
        "extras.ZaxorExtras#isHighVideoQualityForced",
        "extras.ZaxorExtras#isVideoSkipReencodeEnabled",
        "extras.ZaxorExtras#videoMaxSizeLimitBytes",
        "extras.ZaxorExtras#videoMaxSizeLimitString",
        "extras.ZaxorExtras#videoBitrateCap",
        "extras.ZaxorExtras#videoLimitsMbps",
        "extras.ZaxorExtras#normalizeVideoLimit",
        "extras.ZaxorExtras#outgoingBitrate",
        "extras.ZaxorExtras#limitOutgoingRate",
        "extras.ZaxorExtras#meteredNetwork",
        "extras.ZaxorExtras#configureVideoQuality",
        "extras.ZaxorExtras#videoPresetOverride",
        "extras.ZaxorExtras#applyHighVideoQuality"),
    HIDE_CALL_ENDED_TOAST("hide-call-ended-toast", "extras.ZaxorExtras#isCallEndedToastHidden"),
    KEEP_EXPIRED_MEDIA_ACCESSIBLE("keep-expired-media-accessible"),
    REMOVE_MEDIA_BACKUP_AGE_LIMIT("remove-media-backup-age-limit"),
    FILTER_PROMO_NOTIFICATIONS("filter-promo-notifications", "extras.ZaxorExtras#isPromoNotificationsFiltered"),
    DISABLE_TELEMETRY_AD_ID("disable-telemetry-ad-id",
        "extras.ZaxorExtras#zeroAdvertisingIdInfo"),
    CHANGE_PHOTOS_PICKER_PACKAGE("change-photos-picker-package"),
    ENABLE_STRANGER_NOTIFICATIONS("enable-stranger-notifications", "extras.ZaxorExtras#isStrangerNotificationsEnabled"),
    HIDE_ZSTYLE_AND_ZBUSINESS("hide-zstyle-and-zbusiness", "extras.ZaxorExtras#isZStyleBusinessHidden",
        "extras.ZaxorExtras#shouldHideZStyleConversation", "extras.ZaxorExtras#filterPersonalPromotions",
        "extras.ZaxorExtras#shouldHidePersonalRowTag",
        "extras.ZaxorExtras#isMeQrWalletHidden", "extras.ZaxorExtras#isMeZCloudHidden",
        "extras.ZaxorExtras#isMeBusinessToolsHidden"),
    DISABLE_SPONSORED_AND_OFFLINE_ADS("disable-sponsored-and-offline-ads"),
    BYPASS_DRIVE_CONTACTS_PERMISSION("bypass-drive-contacts-permission"),
    CONFIGURABLE_BACKUP_INTERVAL("configurable-backup-interval", "extras.ZaxorExtras#overrideBackupInterval"),
    CHAT_AVATAR_COMET("chat-avatar-comet", "ui.ChatAvatarComet"),
    CONVERSATION_GLASS_MENU("conversation-glass-menu", "navigation.ConversationGlass"),
    SEARCH_RECENT_CONTACTS_GRID("search-recent-contacts-grid", "navigation.SearchRecentContactsGrid"),
    READ_ONLY_CHATS("read-only-chats", "chat.ReadOnlyChats"),
    INBOX_FILTER_CHIPS("inbox-filter-chips", "messages.InboxFilter", "messages.InboxTabDock", "messages.ChatTags"),
    HIDE_ZALO_UPDATE_PROMPTS("hide-zalo-update-prompts", "extras.ZaxorExtras#isZaloUpdatePromptsHidden"),
    CONFIRM_BEFORE_CALL("confirm-before-call", "call.CallConfirmation"),
    NOTIFICATION_HISTORY("notification-history", "messages.NotificationHistory", "messages.NotificationHistoryPage"),
    MESSAGE_SHIELD("message-shield", "ui.MessageShield"),
    EXACT_MESSAGE_TIMESTAMPS("exact-message-timestamps", "chat.ExactTimestamps"),
    KEEP_SCREEN_ON_IN_CHAT("keep-screen-on-in-chat", "chat.ChatOptions#isKeepScreenOnEnabled",
        "chat.ChatOptions#applyKeepScreenOn"),
    CONFIRM_BEFORE_SENDING_STICKERS("confirm-before-sending-stickers", "chat.StickerSendGuard"),
    HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES("hide-friend-suggestions-in-messages",
        "messages.MessagesTab#isFriendSuggestionsHidden"),
    HIDE_STICKER_SUGGESTIONS("hide-sticker-suggestions", "extras.ZaxorExtras#isStickerSuggestionsHidden"),
    HIDE_VIDEO_SECTION_IN_TIMELINE("hide-video-section-in-timeline", "extras.ZaxorExtras#isFeedVideoSectionHidden"),
    NOTIFICATION_BURST_COOLDOWN("notification-burst-cooldown", "messages.NotificationCooldown"),
    AUTO_HIDE_KEYBOARD_ON_SCROLL("auto-hide-keyboard-on-scroll",
        "chat.ChatOptions#isAutoHideKeyboardEnabled", "chat.ChatOptions#onChatListTouch"),
    HIDE_PREVIEW_IN_RECENTS("hide-preview-in-recents", "ui.RecentsPrivacy"),
    SELECTABLE_PARTIAL_TEXT_COPY("selectable-partial-text-copy", "chat.PartialTextCopy"),
    DISABLE_TIMELINE_VIDEO_AUTOPLAY("disable-timeline-video-autoplay", "extras.ZaxorExtras#isVideoAutoplayDisabled"),
    DISABLE_ANIMATED_STICKER_AUTOPLAY("disable-animated-sticker-autoplay", "extras.ZaxorExtras#isStickerAutoPlayDisabled"),
    HIDE_STORIES_BAR("hide-stories-bar", "extras.ZaxorExtras#isStoriesHidden"),
    HIDE_BIRTHDAY_HUB("hide-birthday-hub", "extras.ZaxorExtras#isBirthdayHubHidden"),
    HIDE_CHAT_TOOLTIPS("hide-chat-tooltips", "extras.ZaxorExtras#isChatTooltipsHidden"),
    BLOCK_RATING_PROMPTS("block-rating-prompts",
        "extras.ZaxorExtras#isRatingPromptsBlocked",
        "extras.ZaxorExtras#filterRatingPromptFlag"),
    CLEAN_GLOBAL_SEARCH("clean-global-search",
        "extras.ZaxorExtras#isGlobalSearchCleaned",
        "extras.ZaxorExtras#filterSearchIntFlag",
        "extras.ZaxorExtras#filterSearchTrendingJson"),
    HIDE_ZCLOUD_PROMPTS("hide-zcloud-prompts", "extras.ZaxorExtras#isZCloudPromptsHidden"),
    DISABLE_CHAT_EFFECTS("disable-chat-effects",
        "extras.ZaxorExtras#isChatEffectsDisabled",
        "extras.ZaxorExtras#filterGifAutoPlayFlag"),
    HIDE_TIMELINE_ZVIDEO_TAB("hide-timeline-zvideo-tab",
        "extras.ZaxorExtras#isTimelineZVideoTabHidden",
        "extras.ZaxorExtras#filterTimelineZVideoInt",
        "extras.ZaxorExtras#filterTimelineZVideoBool"),
    HIDE_CHAT_LIST_CALL_BUTTON("hide-chat-list-call-button",
        "extras.ZaxorExtras#isChatListCallButtonHidden",
        "extras.ZaxorExtras#filterChatListCallButton"),
    EXPAND_MULTI_SELECT_LIMIT("expand-multi-select-limit",
        "extras.ZaxorExtras#isMultiSelectLimitExpanded",
        "extras.ZaxorExtras#expandMultiSelectMessages",
        "extras.ZaxorExtras#expandMaxPhotoChatSend",
        "extras.ZaxorExtras#expandLimit"),
    BOOST_CALL_VOLUME("boost-call-volume",
        "extras.ZaxorExtras#isCallVolumeBoostUnlocked",
        "extras.ZaxorExtras#boostCallVolumeFlag"),
    CUSTOM_CHAT_TEXT_COLOR("custom-chat-text-color",
        "appearance.ChatTextColor", "appearance.ChatTextColorPage", "settings.TextBubbleLayout"),
    HIGH_QUALITY_VOICE_MESSAGES("high-quality-voice-messages",
        "extras.ZaxorExtras#isHighQualityVoiceEnabled",
        "extras.ZaxorExtras#overrideVoiceBitRate",
        "extras.ZaxorExtras#overrideVoiceSampleRate"),
    DISABLE_BUILT_IN_DOH("disable-built-in-doh",
        "extras.ZaxorExtras#isBuiltInDohDisabled"),
    UNLOCK_CHAT_LABELS("unlock-chat-labels",
        "extras.ZaxorExtras#isChatLabelsUnlocked",
        "extras.ZaxorExtras#unlockChatLabelFilterMode",
        "extras.ZaxorExtras#unlockChatLabelFlag"),
    ENABLE_GROUP_NICKNAMES("enable-group-nicknames",
        "extras.ZaxorExtras#isGroupNicknamesEnabled"),
    RESTORE_PROFILE_MUSIC("restore-profile-music",
        "extras.ZaxorExtras#isProfileMusicRestored",
        "extras.ZaxorExtras#restoreProfileMusicEnable",
        "extras.ZaxorExtras#restoreProfileMusicForceRbt"),
    CUSTOM_APP_FONT_SCALE("custom-app-font-scale",
        "extras.ZaxorExtras#normalizeAppFontScalePercent",
        "extras.ZaxorExtras#customAppFontScaleForPercent",
        "extras.ZaxorExtras#customAppFontScaleOrZero"),
    BLOCK_BACKGROUND_TRACKERS("block-background-trackers",
        "extras.ZaxorExtras#isBackgroundTrackersBlocked",
        "extras.ZaxorExtras#filterBackgroundTrackerFlag"),
    DISABLE_AUTO_SHARE_PROFILE_UPDATES("disable-auto-share-profile-updates",
        "extras.ZaxorExtras#isAutoShareProfileDisabled",
        "extras.ZaxorExtras#filterAutoShareProfileFlag"),
    DISABLE_TIMELINE_PRECACHE_AND_RELOAD("disable-timeline-precache-and-reload",
        "extras.ZaxorExtras#isTimelinePrecacheReloadDisabled",
        "extras.ZaxorExtras#filterTimelinePrecacheFlag"),
    ENHANCE_VIDEO_CALLS("enhance-video-calls",
        "call.VideoCallBeautyFilter",
        "extras.ZaxorExtras#isVideoCallsEnhanced",
        "extras.ZaxorExtras#enableVideoCallFeature",
        "extras.ZaxorExtras#enableVideoCallFilterV2",
        "extras.ZaxorExtras#disableCallRbtFinishBanner"),
    UNLOCK_MY_CLOUD_HIDE_AND_PINNING("unlock-my-cloud-hide-and-pinning",
        "extras.ZaxorExtras#isMyCloudHideAndPinningUnlocked",
        "extras.ZaxorExtras#unlockMyCloudHideAndPinFlag",
        "extras.ZaxorExtras#unlockMyCloudMaxPinOther"),
    ENABLE_E2EE_EVERYWHERE("enable-e2ee-everywhere",
        "extras.ZaxorExtras#isE2eeEverywhereEnabled",
        "extras.ZaxorExtras#overrideE2eeGate"),
    SHARE_HIDDEN_STICKER_PACKS("share-hidden-sticker-packs",
        "extras.ZaxorExtras#isShareHiddenStickerPacksEnabled",
        "extras.ZaxorExtras#filterHiddenStickerPackFlag"),
    ONE_TAP_GHOST_MODE("one-tap-ghost-mode", "chat.GhostMode"),
    FORCE_HIGH_REFRESH_RATE("force-high-refresh-rate", "ui.HighRefreshRate"),
    NOTIFICATION_PRIVACY_SHIELD("notification-privacy-shield", "messages.NotificationPrivacyShield"),
    CUSTOM_CHAT_WALLPAPER("custom-chat-wallpaper",
        "appearance.ChatWallpaper", "appearance.ChatWallpaperPage"),
    BLOCK_ZALO_TRACKING_ENDPOINTS("block-zalo-tracking-endpoints",
        "extras.ZaxorExtras#isZaloTrackingEndpointsBlocked",
        "extras.ZaxorExtras#isBlockedServiceName",
        "extras.ZaxorExtras#shouldBlockZaloService",
        "extras.ZaxorExtras#isBlockedApiUrl",
        "extras.ZaxorExtras#filterZaloApiUrl"),
    HOLD_STORIES_AT_END("hold-stories-at-end",
        "extras.ZaxorExtras#isHoldStoriesAtEndEnabled"),
    RESTORE_DEV_TOOLS_MENU("restore-dev-tools-menu",
        "extras.ZaxorExtras#isDevToolsMenuRestored",
        "extras.ZaxorExtras#applyDevToolsMenu"),
    HIDE_DISCOVERY_RED_DOTS("hide-discovery-red-dots",
        "extras.ZaxorExtras#isDiscoveryRedDotsHidden",
        "extras.ZaxorExtras#hideDiscoveryBadgeDot",
        "extras.ZaxorExtras#hideTabBadgeDotIfEnabled"),
    QUICK_RENAME_IN_CHAT_HEADER("quick-rename-in-chat-header",
        "chat.ChatQuickRename",
        "extras.ZaxorExtras#isQuickRenameInChatHeaderEnabled"),
    MINIMAL_TOP_BAR("minimal-top-bar",
        "extras.ZaxorExtras#isTopBarQrHidden",
        "extras.ZaxorExtras#isTopBarPlusHidden",
        "extras.ZaxorExtras#bakedTopBarQrFields",
        "extras.ZaxorExtras#bakedTopBarPlusFields",
        "extras.ZaxorExtras#rememberMinimalTopBarTarget",
        "extras.ZaxorExtras#applyMinimalTopBarPending",
        "extras.ZaxorExtras#applyMinimalTopBar"),
    BIOMETRIC_APP_LOCK("biometric-app-lock",
        "passcode.BiometricLock"),
    NOTIFICATION_RULES("notification-rules",
        "messages.NotificationRules", "messages.NotificationRulesPage"),
    CLEAN_CHAT_LIST("clean-chat-list",
        "messages.CleanChatList"),
    INSTANT_DELETE_EFFECT("instant-delete-effect",
        "chat.InstantDeleteEffect"),
    CHAT_SCREEN_GLASS("chat-screen-glass",
        "navigation.ChatScreenGlass", "navigation.SearchScreenGlass", "navigation.ChatBubbleGlass", "navigation.UnreadGlow"),
    REACTION_CONTROLS("reaction-controls",
        "chat.ReactionControls", "chat.EmojiReactionDialog"),
    RESTORE_GOOGLE_DRIVE_BACKUP("restore-google-drive-backup",
        "extras.ZaxorExtras#isRestoreGoogleDriveBackupEnabled",
        "extras.ZaxorExtras#resolveRestoreGoogleDriveBackupDefault"),
    CUSTOM_DISAPPEARING_TTL("custom-disappearing-ttl",
        "extras.ZaxorExtras#normalizeCustomTtlSeconds",
        "extras.ZaxorExtras#customDisappearingTtlMs",
        "extras.ZaxorExtras#customDisappearingTtlSeconds",
        "extras.ZaxorExtras#overrideDisappearingTtlMs"),
    CHANGE_APP_NAME("change-app-name"),
    FAST_NOTIFICATIONS("fast-notifications",
        "messages.FastNotifications", "messages.FastPushKeepAliveService"),
    STRIP_PHOTO_EXIF("strip-photo-exif", "media.ExifStripper"),
    INLINE_MESSAGE_TRANSLATOR("inline-message-translator", "chat.MessageTranslator"),
    VOICE_NOTE_TOOLS("voice-note-tools", "media.VoiceNoteTools", "media.VoiceTranscriptTool", "media.VoiceTranscriptApi33"),
    MESSAGE_BOOKMARKS("message-bookmarks", "chat.MessageBookmarks"),
    CONTACT_NOTES("contact-notes", "chat.ContactNotes"),
    SAVE_STICKER_GIF("save-sticker-gif", "media.StickerSaver"),
    SMART_AUTO_REPLY("smart-auto-reply", "messages.SmartAutoReply"),
    OFFLINE_CHAT_EXPORTER("offline-chat-exporter", "chat.ChatExporter"),
    CONFIRM_SEND_GUARD("confirm-send-guard", "chat.ConfirmSendGuard"),
    PER_CONTACT_SOUNDS("per-contact-sounds", "sound.PerContactSounds"),
    LOCAL_MESSAGE_REMINDERS("local-message-reminders", "chat.MessageReminders", "chat.ReminderReceiver"),
    MEDIA_INFO("media-info", "media.MediaInfoInspector"),
    CHAT_FOCUS_READER("chat-focus-reader", "ui.ChatFocusReader"),
    WALL_COMMENT_GOOGLE_PHOTOS_PICKER("wall-comment-google-photos-picker", "social.WallCommentPhotoPicker"),
    CONFIRM_UNFRIEND_LEAVE_GROUP("confirm-unfriend-leave-group",
        "chat.WaveVZaloSuite#isConfirmUnfriendLeaveEnabled",
        "chat.WaveVZaloSuite#isDestructiveRelationshipAction",
        "chat.WaveVZaloSuite#shouldInterceptDestructiveAction"),
    AUTO_SAVE_CHAT_DRAFTS("auto-save-chat-drafts",
        "chat.WaveVZaloSuite#isAutoSaveDraftsEnabled",
        "chat.WaveVZaloSuite#resolveDraftConversationKey",
        "chat.WaveVZaloSuite#saveDraft",
        "chat.WaveVZaloSuite#getDraft",
        "chat.WaveVZaloSuite#clearDraft"),
    CLEAN_TEXT_QUICK_COPY("clean-text-quick-copy",
        "chat.WaveVZaloSuite#isCleanTextCopyEnabled",
        "chat.WaveVZaloSuite#cleanCopiedChatText",
        "chat.WaveVZaloSuite#isSensitiveClipboardText",
        "chat.WaveVZaloSuite#copyCleanTextToClipboard"),
    QUICK_JUMP_PINNED_MESSAGES("quick-jump-pinned-messages",
        "chat.WaveVZaloSuite#isQuickJumpPinnedEnabled",
        "chat.WaveVZaloSuite#isPinnedBannerCandidate"),
    COMPACT_STICKER_PICKER_BAR("compact-sticker-picker-bar",
        "chat.WaveVZaloSuite#isCompactStickerBarEnabled",
        "chat.WaveVZaloSuite#computeCompactTrayHeightPx"),
    CALL_NETWORK_QUALITY_HUD("call-network-quality-hud",
        "chat.WaveVZaloSuite#isCallNetworkHudEnabled",
        "chat.WaveVZaloSuite#classifyCallNetworkLabel"),
    CHAT_MEDIA_CACHE_BREAKDOWN("chat-media-cache-breakdown",
        "chat.AutoCacheJanitor",
        "chat.WaveVZaloSuite#isCacheBreakdownEnabled",
        "chat.WaveVZaloSuite#computeCacheBreakdown",
        "chat.WaveVZaloSuite#formatByteSize",
        "chat.WaveVZaloSuite#formatCacheSummary"),
    HIGH_CONTRAST_CHAT_TIMESTAMPS("high-contrast-chat-timestamps",
        "chat.WaveVZaloSuite#isHighContrastTimestampsEnabled",
        "chat.WaveVZaloSuite#isTimestampCandidate"),
    MINI_CHAT_BOUNDS_ROTATION_GUARD("mini-chat-bounds-rotation-guard",
        "chat.WaveVZaloSuite#isMiniChatBoundsGuardEnabled",
        "chat.WaveVZaloSuite#clampOverlayCoordinates"),
    PHISHING_AND_PUNYCODE_LINK_GUARD("phishing-and-punycode-link-guard", "chat.PhishingLinkGuard"),
    CHAT_ENTITY_EXTRACTOR("chat-entity-extractor", "chat.ChatEntityExtractor"),
    ON_DEVICE_IMAGE_OCR("on-device-image-ocr", "media.ImageOcrTool"),
    OLED_NIGHT_DIMMER("oled-night-dimmer", "ui.OledNightDimmer"),
    RECALLED_MESSAGE_VAULT("recalled-message-vault",
        "chat.ZaloRecalledMessageKeeper", "chat.ZaloRecalledVaultStore", "chat.ZaloRecalledVaultStudio"),
    CHAT_PEEK_PREVIEW("chat-peek-preview", "chat.ChatPeekPreview", "chat.StealthUnreadDigest"),
    PROTECTED_CHAT_FREEDOM("protected-chat-freedom", "chat.ProtectedChatFreedom"),
    SHARE_SHEET_PINNED_CHATS("share-sheet-pinned-chats", "chat.ShareSheetPinnedChats"),
    DUAL_PANE_FOLDABLE_LAYOUT("dual-pane-foldable-layout", "ui.DualPaneFoldableLayout"),
    COMPACT_INBOX_LAYOUT("compact-inbox-layout", "messages.CompactInboxLayout"),
    HIDE_QUICK_MEDIA_BUTTONS("hide-quick-media-buttons", "chat.MinimalMediaButtons"),
    HIDDEN_ZALO_FEATURES("hidden-zalo-features", "extras.ZaloRemoteConfig"),
    IMPROVE_CAMERA_CAPTURE_QUALITY("improve-camera-capture-quality", "media.CameraQualityEngine"),
    DELETE_ALL_CHAT_MEDIA("delete-all-chat-media", "media.ChatMediaPurger"),
    SCHEDULED_MESSAGES("scheduled-messages", "chat.ZaloScheduledMessages"),
    CALL_AUTOMATION("call-automation", "call.ZaloCallAutomation"),
    VOICE_NOTE_DSP("voice-note-dsp", "voice.ZaloVoiceDspStudio"),
    MEDIA_AUTO_PURGE("media-auto-purge", "media.ZaloMediaAutoPurge"),
    HIDDEN_CHAT_SHIELD("hidden-chat-shield", "passcode.ZaloHiddenChatShield"),
    ACCESSIBLE_SHARE_ACTIONS("accessible-share-actions"),
    COMPACT_CLOSE_FRIEND_BIRTHDAY_CARDS("compact-close-friend-birthday-cards"),
    QUIET_REACTION_PICKER("quiet-reaction-picker"),
    READABLE_CHAT_RESUME_BUTTON("readable-chat-resume-button"),
    READABLE_MENTION_JUMP_BUTTONS("readable-mention-jump-buttons"),
    READABLE_PHOTO_SELECTION_COUNT("readable-photo-selection-count", "media.SelectedPhotoReview");

    static final String EXTENSION_PACKAGE = "app.zaxor.extension.zalo.";

    public final String id;
    private final String[] owners;

    Patch(String id, String... owners) {
        this.id = id;
        this.owners = owners;
    }

    private static volatile Map<String, Patch> ownerIndex;

    /** The patch with this id, or null. */
    static Patch byId(String id) {
        for (Patch patch : values()) {
            if (patch.id.equals(id)) return patch;
        }
        return null;
    }

    /**
     * The patch owning extension code at {@code className.methodName}, or null when the class is
     * not extension code. Unlisted extension code is {@link #CORE}.
     */
    static Patch ownerOf(String className, String methodName) {
        if (className == null) return null;
        if (className.startsWith("app.zaxor.aurora.")) return CORE;
        if (!className.startsWith(EXTENSION_PACKAGE)) return null;
        Map<String, Patch> index = ownerIndex;
        if (index == null) {
            index = new HashMap<>();
            for (Patch patch : values()) {
                for (String owner : patch.owners) index.put(owner, patch);
            }
            ownerIndex = index;
        }
        String relative = className.substring(EXTENSION_PACKAGE.length());
        int nested = relative.indexOf('$');
        String outer = nested >= 0 ? relative.substring(0, nested) : relative;
        if (methodName != null) {
            Patch byMethod = index.get(outer + '#' + methodName);
            if (byMethod != null) return byMethod;
        }
        Patch byClass = index.get(outer);
        if (byClass != null) return byClass;
        for (int dot = outer.lastIndexOf('.'); dot > 0; dot = outer.lastIndexOf('.', dot - 1)) {
            Patch byPackage = index.get(outer.substring(0, dot + 1));
            if (byPackage != null) return byPackage;
        }
        return CORE;
    }
}
