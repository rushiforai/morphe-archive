/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.view.View;

/**
 * Entry points that add the Zaxor Settings row to Zalo's own settings screens.
 * Each patch calls the attach method for its feature; the page groups whatever was attached.
 */
public final class ZaxorSettings {
    private ZaxorSettings() { }

    public static void attachTyping(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_TYPING);
    }

    public static void attachReadReceipts(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_READ_RECEIPTS);
    }

    public static void attachDeliveryReceipts(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_DELIVERY_RECEIPTS);
    }

    public static void attachRichText(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_RICH_TEXT);
    }

    public static void attachMessageInputLines(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_MESSAGE_INPUT_LINES);
    }

    public static void attachMediaBox(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_MEDIA_BOX);
    }

    public static void attachBusinessBox(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_BUSINESS_BOX);
    }

    public static void attachOAMessages(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_OA_MESSAGES);
    }

    public static void attachMuteMentionAll(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_MUTE_MENTION_ALL);
    }

    public static void attachMessageAds(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_MESSAGE_ADS);
    }

    public static void attachFeedAds(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_FEED_ADS);
    }

    public static void attachVideoAds(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_VIDEO_ADS);
    }

    public static void attachOnlineStatus(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_ONLINE_STATUS);
    }

    public static void attachNavigationTabs(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_NAVIGATION_TABS);
    }

    public static void attachLiquidGlassNav(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_LIQUID_GLASS_NAV);
    }

    public static void attachCustomFont(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_CUSTOM_FONT);
    }

    public static void attachAppIcon(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_APP_ICON);
    }

    public static void attachAccentColor(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_ACCENT_COLOR);
    }

    public static void attachCustomSounds(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_CUSTOM_SOUNDS);
    }

    public static void attachCallRecording(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_CALL_RECORDING);
    }

    public static void attachCallBackground(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_CALL_BACKGROUND);
    }

    public static void attachBugLog(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_BUG_LOG);
    }

    public static void attachZVault(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_ZVAULT);
    }

    public static void attachStoryViews(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_STORY_VIEWS);
    }

    public static void attachHighVideoQuality(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_HIGH_VIDEO_QUALITY);
    }

    public static void attachHideCallEndedToast(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_HIDE_CALL_ENDED_TOAST);
    }

    public static void attachFilterPromoNotifications(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_FILTER_PROMO_NOTIFICATIONS);
    }

    public static void attachStrangerNotifications(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_STRANGER_NOTIFICATIONS);
    }

    public static void attachZStyleBusiness(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_ZSTYLE_BUSINESS);
    }

    public static void attachBackupInterval(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_BACKUP_INTERVAL);
    }

    public static void attachAvatarComet(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_AVATAR_COMET);
    }

    public static void attachSearchContactsGrid(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_SEARCH_CONTACTS_GRID);
    }

    public static void attachReadOnlyChats(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_READ_ONLY_CHATS);
    }

    public static void attachInboxFilterChips(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_INBOX_FILTER_CHIPS);
    }

    public static void attachHideUpdatePrompts(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_HIDE_UPDATE_PROMPTS);
    }

    public static void attachConfirmBeforeCall(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_CONFIRM_BEFORE_CALL);
    }

    public static void attachCleanTrackingUrls(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_CLEAN_TRACKING_URLS);
    }

    public static void attachNotificationHistory(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_NOTIFICATION_HISTORY);
    }

    public static void attachMessageShield(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_MESSAGE_SHIELD);
    }

    public static void attachExactTimestamps(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_EXACT_TIMESTAMPS);
    }

    public static void attachKeepScreenOnInChat(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_KEEP_SCREEN_ON_IN_CHAT);
    }

    public static void attachConfirmStickerSend(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_CONFIRM_STICKER_SEND);
    }

    public static void attachFriendSuggestions(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_FRIEND_SUGGESTIONS);
    }

    public static void attachStickerSuggestions(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_STICKER_SUGGESTIONS);
    }

    public static void attachFeedVideoSection(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_FEED_VIDEO_SECTION);
    }

    public static void attachOriginalPhotos(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_ORIGINAL_PHOTOS);
    }

    public static void attachNotificationCooldown(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_NOTIFICATION_COOLDOWN);
    }

    public static void attachAutoHideKeyboard(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_AUTO_HIDE_KEYBOARD);
    }

    public static void attachHideInRecents(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_HIDE_IN_RECENTS);
    }

    public static void attachPartialTextCopy(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_PARTIAL_TEXT_COPY);
    }

    public static void attachDisableVideoAutoplay(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_DISABLE_VIDEO_AUTOPLAY);
    }

    public static void attachDisableAutoPlayStickers(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_DISABLE_AUTOPLAY_STICKERS);
    }

    public static void attachHideStories(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_HIDE_STORIES);
    }

    public static void attachHideBirthdayHub(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_HIDE_BIRTHDAY_HUB);
    }

    public static void attachHideChatTooltips(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_HIDE_CHAT_TOOLTIPS);
    }

    public static void attachBlockRatingPrompts(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_BLOCK_RATING_PROMPTS);
    }

    public static void attachCleanGlobalSearch(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CLEAN_GLOBAL_SEARCH);
    }

    public static void attachHideZCloudPrompts(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_HIDE_ZCLOUD_PROMPTS);
    }

    public static void attachDisableChatEffects(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_DISABLE_CHAT_EFFECTS);
    }

    public static void attachHideTimelineZVideoTab(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_HIDE_TIMELINE_ZVIDEO_TAB);
    }

    public static void attachHideChatListCallButton(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_HIDE_CHAT_LIST_CALL_BUTTON);
    }

    public static void attachExpandMultiSelectLimit(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_EXPAND_MULTI_SELECT_LIMIT);
    }

    public static void attachBoostCallVolume(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_BOOST_CALL_VOLUME);
    }

    public static void attachCustomChatTextColor(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CUSTOM_CHAT_TEXT_COLOR);
    }

    public static void attachHighQualityVoice(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_HIGH_QUALITY_VOICE);
    }

    public static void attachDisableBuiltInDoh(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_DISABLE_BUILT_IN_DOH);
    }

    public static void attachUnlockChatLabels(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_UNLOCK_CHAT_LABELS);
    }

    public static void attachEnableGroupNicknames(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_ENABLE_GROUP_NICKNAMES);
    }

    public static void attachRestoreProfileMusic(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_RESTORE_PROFILE_MUSIC);
    }

    public static void attachCustomAppFontScale(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CUSTOM_APP_FONT_SCALE);
    }

    public static void attachBlockBackgroundTrackers(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_BLOCK_BACKGROUND_TRACKERS);
    }

    public static void attachDisableAutoShareProfile(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_DISABLE_AUTO_SHARE_PROFILE);
    }

    public static void attachDisableTimelinePrecacheReload(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_DISABLE_TIMELINE_PRECACHE_RELOAD);
    }

    public static void attachEnhanceVideoCalls(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_ENHANCE_VIDEO_CALLS);
    }

    public static void attachUnlockMyCloudPinning(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_UNLOCK_MY_CLOUD_PINNING);
    }

    public static void attachEnableE2eeEverywhere(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_ENABLE_E2EE_EVERYWHERE);
    }

    public static void attachShareHiddenStickerPacks(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_SHARE_HIDDEN_STICKER_PACKS);
    }

    public static void attachOneTapGhostMode(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_ONE_TAP_GHOST_MODE);
    }

    public static void attachForceHighRefreshRate(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_FORCE_HIGH_REFRESH_RATE);
    }

    public static void attachNotificationPrivacyShield(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_NOTIFICATION_PRIVACY_SHIELD);
    }

    public static void attachCustomChatWallpaper(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CUSTOM_CHAT_WALLPAPER);
    }

    public static void attachBlockZaloTrackingEndpoints(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_BLOCK_ZALO_TRACKING_ENDPOINTS);
    }

    public static void attachHoldStoriesAtEnd(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_HOLD_STORIES_AT_END);
    }

    public static void attachRestoreDevToolsMenu(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_RESTORE_DEV_TOOLS_MENU);
    }

    public static void attachHideDiscoveryRedDots(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_HIDE_DISCOVERY_RED_DOTS);
    }

    public static void attachQuickRenameInChatHeader(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_QUICK_RENAME_IN_CHAT_HEADER);
    }

    public static void attachMinimalTopBar(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_MINIMAL_TOP_BAR);
    }

    public static void attachBiometricAppLock(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_BIOMETRIC_APP_LOCK);
    }

    public static void attachNotificationRules(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_NOTIFICATION_RULES);
    }

    public static void attachCleanChatList(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CLEAN_CHAT_LIST);
    }

    public static void attachInstantDeleteEffect(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_INSTANT_DELETE_EFFECT);
    }

    public static void attachChatScreenGlass(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CHAT_SCREEN_GLASS);
    }

    public static void attachReactionControls(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_REACTION_CONTROLS);
    }

    public static void attachRestoreGoogleDriveBackup(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_RESTORE_GOOGLE_DRIVE_BACKUP);
    }

    public static void attachCustomDisappearingTtl(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CUSTOM_DISAPPEARING_TTL);
    }

    public static void attachFastNotifications(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_FAST_NOTIFICATIONS);
    }

    public static void attachStripPhotoExif(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_STRIP_PHOTO_EXIF);
    }

    public static void attachInlineTranslator(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_INLINE_TRANSLATOR);
    }

    public static void attachCustomLocationPicker(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CUSTOM_LOCATION_PICKER);
    }

    public static void attachCustomSystemMessagePill(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_CUSTOM_SYSTEM_MESSAGE_PILL);
    }

    public static void attachGroupNotifsByConversation(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_GROUP_NOTIFS_BY_CONVERSATION);
    }

    public static void attachInboxTypingIndicator(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_INBOX_TYPING_INDICATOR);
    }

    public static void attachCallAudioRouteGuard(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_CALL_AUDIO_ROUTE_GUARD);
    }

    public static void attachComposerIconArranger(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_COMPOSER_ICON_ARRANGER);
    }

    public static void attachSmartwatchCallNotice(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_SMARTWATCH_CALL_NOTICE);
    }

    public static void attachVoiceNoteTools(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_VOICE_NOTE_TOOLS);
    }

    public static void attachMessageBookmarks(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_MESSAGE_BOOKMARKS);
    }

    public static void attachContactNotes(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CONTACT_NOTES);
    }

    public static void attachSaveSticker(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_SAVE_STICKER_GIF);
    }

    public static void attachSmartAutoReply(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_SMART_AUTO_REPLY);
    }

    public static void attachOfflineChatExporter(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_OFFLINE_CHAT_EXPORTER);
    }

    public static void attachConfirmSendGuard(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CONFIRM_SEND_GUARD);
    }

    public static void attachPerContactSounds(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_PER_CONTACT_SOUNDS);
    }

    public static void attachLocalMessageReminders(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_LOCAL_MESSAGE_REMINDERS);
    }

    public static void attachMediaInfo(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_MEDIA_INFO);
    }

    public static void attachChatFocusReader(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CHAT_FOCUS_READER);
    }

    public static void attachWallCommentGooglePhotos(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_WALL_COMMENT_GOOGLE_PHOTOS);
    }

    public static void attachConfirmUnfriendLeave(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CONFIRM_UNFRIEND_LEAVE);
    }

    public static void attachAutoSaveChatDrafts(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_AUTO_SAVE_CHAT_DRAFTS);
    }

    public static void attachCleanTextQuickCopy(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CLEAN_TEXT_QUICK_COPY);
    }

    public static void attachQuickJumpPinned(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_QUICK_JUMP_PINNED);
    }

    public static void attachCompactStickerBar(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_COMPACT_STICKER_BAR);
    }

    public static void attachCallNetworkHud(View root, View anchor) {
        ZaxorSettingsPage.attach2(root, anchor, ZaxorSettingsPage.FEATURE2_CALL_NETWORK_HUD);
    }

    public static void attachChatMediaCacheBreakdown(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_CHAT_MEDIA_CACHE_BREAKDOWN);
    }

    public static void attachHighContrastTimestamps(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_HIGH_CONTRAST_TIMESTAMPS);
    }

    public static void attachMiniChatBoundsGuard(View root, View anchor) {
        ZaxorSettingsPage.attach(root, anchor, ZaxorSettingsPage.FEATURE_MINICHAT_BOUNDS_GUARD);
    }

    public static void attachPhishingLinkGuard(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_PHISHING_LINK_GUARD);
    }

    public static void attachChatEntityExtractor(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_CHAT_ENTITY_EXTRACTOR);
    }

    public static void attachImageOcr(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_IMAGE_OCR);
    }

    public static void attachOledNightDimmer(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_OLED_NIGHT_DIMMER);
    }

    public static void attachRecalledMessageVault(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_RECALLED_MESSAGE_VAULT);
    }

    public static void attachChatHeads(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_CHAT_HEADS);
    }

    public static void attachGoogleMapsMicroG(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_GOOGLE_MAPS_MICROG);
    }

    public static void attachChatPeekPreview(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_CHAT_PEEK_PREVIEW);
    }

    public static void attachProtectedChatFreedom(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_PROTECTED_CHAT_FREEDOM);
    }

    public static void attachShareSheetPinned(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_SHARE_SHEET_PINNED);
    }

    public static void attachDualPaneFoldable(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_DUAL_PANE_FOLDABLE);
    }

    public static void attachCompactInboxLayout(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_COMPACT_INBOX_LAYOUT);
    }

    public static void attachHideQuickMediaButtons(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_HIDE_QUICK_MEDIA_BUTTONS);
    }

    public static void attachHiddenZaloFeatures(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_HIDDEN_ZALO_FEATURES);
    }

    public static void attachVisibleProfileImageExport(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_VISIBLE_PROFILE_IMAGE_EXPORT);
    }

    public static void attachWatchAudio(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_WATCH_AUDIO);
    }

    public static void attachConversationStyle(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_CONVERSATION_STYLE);
    }

    public static void attachImproveCameraQuality(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_IMPROVE_CAMERA_QUALITY);
    }

    public static void attachChatFileKeeper(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_CHAT_FILE_KEEPER);
    }

    public static void attachDeleteAllChatMedia(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_DELETE_ALL_CHAT_MEDIA);
    }

    public static void attachScheduledMessages(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_SCHEDULED_MESSAGES);
    }

    public static void attachCallAutomation(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_CALL_AUTOMATION);
    }

    public static void attachVoiceNoteDsp(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_VOICE_NOTE_DSP);
    }

    public static void attachMediaAutoPurge(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_MEDIA_AUTO_PURGE);
    }

    public static void attachHiddenChatShield(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_HIDDEN_CHAT_SHIELD);
    }

    public static void attachInstallApkFromChat(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_INSTALL_APK_FROM_CHAT);
    }

    public static void attachOpenDocumentsInApp(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_OPEN_DOCUMENTS_IN_APP);
    }

    public static void attachSendLongTextAsFile(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_SEND_LONG_TEXT_AS_FILE);
    }

    public static void attachHighlightChats(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_HIGHLIGHT_CHATS);
    }

    public static void attachFakeGroupRole(View root, View anchor) {
        ZaxorSettingsPage.attach3(root, anchor, ZaxorSettingsPage.FEATURE3_FAKE_GROUP_ROLE);
    }
}
