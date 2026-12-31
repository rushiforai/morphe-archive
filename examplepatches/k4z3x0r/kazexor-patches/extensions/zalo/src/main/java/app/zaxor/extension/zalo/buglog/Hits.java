/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.buglog;

/**
 * Hook breadcrumbs. The Bug log patch inserts {@code invoke-static {}, Hits->camelCaseId()V} at the
 * start of every Zalo method a patch hooks; a call with no arguments needs no free register, so it
 * cannot clobber Zalo's. Each logs {@code I/<id>/Hook hook fired} once per process, which tells the
 * developer whether a patch's hook ran at all. One method per {@link Patch} except {@link Patch#CORE};
 * the name is the id in camelCase ({@code hide-read-receipts} is {@code hideReadReceipts}).
 */
public final class Hits {
    private Hits() { }

    public static void amoledDarkTheme() {
        ZaxorLog.hit(Patch.AMOLED_DARK_THEME);
    }

    public static void bugLog() {
        ZaxorLog.hit(Patch.BUG_LOG);
    }

    public static void callRecording() {
        ZaxorLog.hit(Patch.CALL_RECORDING);
    }

    public static void chatHeadsInsteadOfAndroidBubbles() {
        ZaxorLog.hit(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES);
    }

    public static void clonePackage() {
        ZaxorLog.hit(Patch.CLONE_PACKAGE);
    }

    public static void customAccentColor() {
        ZaxorLog.hit(Patch.CUSTOM_ACCENT_COLOR);
    }

    public static void customAppIcon() {
        ZaxorLog.hit(Patch.CUSTOM_APP_ICON);
    }

    public static void customFont() {
        ZaxorLog.hit(Patch.CUSTOM_FONT);
    }

    public static void customSounds() {
        ZaxorLog.hit(Patch.CUSTOM_SOUNDS);
    }

    public static void customizeNavigationTabs() {
        ZaxorLog.hit(Patch.CUSTOMIZE_NAVIGATION_TABS);
    }

    public static void fixVideoCallVolume() {
        ZaxorLog.hit(Patch.FIX_VIDEO_CALL_VOLUME);
    }

    public static void driveBackupViaMicrog() {
        ZaxorLog.hit(Patch.DRIVE_BACKUP_VIA_MICROG);
    }

    public static void googleMapsViaMicrog() {
        ZaxorLog.hit(Patch.GOOGLE_MAPS_VIA_MICROG);
    }

    public static void hideBusinessBoxInMessages() {
        ZaxorLog.hit(Patch.HIDE_BUSINESS_BOX_IN_MESSAGES);
    }

    public static void hideMediaBoxInMessages() {
        ZaxorLog.hit(Patch.HIDE_MEDIA_BOX_IN_MESSAGES);
    }

    public static void hideOaAccountsInMessages() {
        ZaxorLog.hit(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
    }

    public static void hideAdsInMessages() {
        ZaxorLog.hit(Patch.HIDE_ADS_IN_MESSAGES);
    }

    public static void hideDeliveryReceipts() {
        ZaxorLog.hit(Patch.HIDE_DELIVERY_RECEIPTS);
    }

    public static void hideFeedAds() {
        ZaxorLog.hit(Patch.HIDE_FEED_ADS);
    }

    public static void customLocationPicker() {
        ZaxorLog.hit(Patch.CUSTOM_LOCATION_PICKER);
    }

    public static void customSystemMessagePill() {
        ZaxorLog.hit(Patch.CUSTOM_SYSTEM_MESSAGE_PILL);
    }

    public static void groupNotificationsByConversation() {
        ZaxorLog.hit(Patch.GROUP_NOTIFICATIONS_BY_CONVERSATION);
    }

    public static void inboxTypingIndicator() {
        ZaxorLog.hit(Patch.INBOX_TYPING_INDICATOR);
    }

    public static void callAudioRouteGuard() {
        ZaxorLog.hit(Patch.CALL_AUDIO_ROUTE_GUARD);
    }

    public static void smartwatchCallNotice() {
        ZaxorLog.hit(Patch.SMARTWATCH_CALL_NOTICE);
    }

    public static void hideReadReceipts() {
        ZaxorLog.hit(Patch.HIDE_READ_RECEIPTS);
    }

    public static void hideTextTyping() {
        ZaxorLog.hit(Patch.HIDE_TEXT_TYPING);
    }

    public static void hideZaloVideoAds() {
        ZaxorLog.hit(Patch.HIDE_ZALO_VIDEO_ADS);
    }

    public static void liquidGlassNavigationBar() {
        ZaxorLog.hit(Patch.LIQUID_GLASS_NAVIGATION_BAR);
    }

    public static void markAsReadFromNotifications() {
        ZaxorLog.hit(Patch.MARK_AS_READ_FROM_NOTIFICATIONS);
    }

    public static void messageInputLines() {
        ZaxorLog.hit(Patch.MESSAGE_INPUT_LINES);
    }

    public static void muteAllNotifications() {
        ZaxorLog.hit(Patch.MUTE_ALL_NOTIFICATIONS);
    }

    public static void nativeSignatureFix() {
        ZaxorLog.hit(Patch.NATIVE_SIGNATURE_FIX);
    }

    public static void openLinksInExternalBrowser() {
        ZaxorLog.hit(Patch.OPEN_LINKS_IN_EXTERNAL_BROWSER);
    }

    public static void passcodeRelockGrace() {
        ZaxorLog.hit(Patch.PASSCODE_RELOCK_GRACE);
    }

    public static void richTextFormatting() {
        ZaxorLog.hit(Patch.RICH_TEXT_FORMATTING);
    }

    public static void saveMedia() {
        ZaxorLog.hit(Patch.SAVE_MEDIA);
    }

    public static void sendPhotosInOriginalQuality() {
        ZaxorLog.hit(Patch.SEND_PHOTOS_IN_ORIGINAL_QUALITY);
    }

    public static void unlimitedQuickMessages() {
        ZaxorLog.hit(Patch.UNLIMITED_QUICK_MESSAGES);
    }

    public static void viewOnlineStatusPrivately() {
        ZaxorLog.hit(Patch.VIEW_ONLINE_STATUS_PRIVATELY);
    }

    public static void chatFileKeeper() {
        ZaxorLog.hit(Patch.CHAT_FILE_KEEPER);
    }

    public static void hideStoryViews() {
        ZaxorLog.hit(Patch.HIDE_STORY_VIEWS);
    }

    public static void forceHighestVideoQuality() {
        ZaxorLog.hit(Patch.FORCE_HIGHEST_VIDEO_QUALITY);
    }

    public static void hideCallEndedToast() {
        ZaxorLog.hit(Patch.HIDE_CALL_ENDED_TOAST);
    }

    public static void keepExpiredMediaAccessible() {
        ZaxorLog.hit(Patch.KEEP_EXPIRED_MEDIA_ACCESSIBLE);
    }

    public static void removeMediaBackupAgeLimit() {
        ZaxorLog.hit(Patch.REMOVE_MEDIA_BACKUP_AGE_LIMIT);
    }

    public static void filterPromoNotifications() {
        ZaxorLog.hit(Patch.FILTER_PROMO_NOTIFICATIONS);
    }

    public static void disableTelemetryAdId() {
        ZaxorLog.hit(Patch.DISABLE_TELEMETRY_AD_ID);
    }

    public static void changePhotosPickerPackage() {
        ZaxorLog.hit(Patch.CHANGE_PHOTOS_PICKER_PACKAGE);
    }

    public static void enableStrangerNotifications() {
        ZaxorLog.hit(Patch.ENABLE_STRANGER_NOTIFICATIONS);
    }

    public static void hideZstyleAndZbusiness() {
        ZaxorLog.hit(Patch.HIDE_ZSTYLE_AND_ZBUSINESS);
    }

    public static void disableSponsoredAndOfflineAds() {
        ZaxorLog.hit(Patch.DISABLE_SPONSORED_AND_OFFLINE_ADS);
    }

    public static void bypassDriveContactsPermission() {
        ZaxorLog.hit(Patch.BYPASS_DRIVE_CONTACTS_PERMISSION);
    }

    public static void configurableBackupInterval() {
        ZaxorLog.hit(Patch.CONFIGURABLE_BACKUP_INTERVAL);
    }

    public static void chatAvatarComet() {
        ZaxorLog.hit(Patch.CHAT_AVATAR_COMET);
    }

    public static void conversationGlassMenu() {
        ZaxorLog.hit(Patch.CONVERSATION_GLASS_MENU);
    }

    public static void searchRecentContactsGrid() {
        ZaxorLog.hit(Patch.SEARCH_RECENT_CONTACTS_GRID);
    }

    public static void readOnlyChats() {
        ZaxorLog.hit(Patch.READ_ONLY_CHATS);
    }

    public static void inboxFilterChips() {
        ZaxorLog.hit(Patch.INBOX_FILTER_CHIPS);
    }

    public static void hideZaloUpdatePrompts() {
        ZaxorLog.hit(Patch.HIDE_ZALO_UPDATE_PROMPTS);
    }

    public static void confirmBeforeCall() {
        ZaxorLog.hit(Patch.CONFIRM_BEFORE_CALL);
    }

    public static void notificationHistory() {
        ZaxorLog.hit(Patch.NOTIFICATION_HISTORY);
    }

    public static void messageShield() {
        ZaxorLog.hit(Patch.MESSAGE_SHIELD);
    }

    public static void exactMessageTimestamps() {
        ZaxorLog.hit(Patch.EXACT_MESSAGE_TIMESTAMPS);
    }

    public static void keepScreenOnInChat() {
        ZaxorLog.hit(Patch.KEEP_SCREEN_ON_IN_CHAT);
    }

    public static void confirmBeforeSendingStickers() {
        ZaxorLog.hit(Patch.CONFIRM_BEFORE_SENDING_STICKERS);
    }

    public static void hideFriendSuggestionsInMessages() {
        ZaxorLog.hit(Patch.HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES);
    }

    public static void hideStickerSuggestions() {
        ZaxorLog.hit(Patch.HIDE_STICKER_SUGGESTIONS);
    }

    public static void hideVideoSectionInTimeline() {
        ZaxorLog.hit(Patch.HIDE_VIDEO_SECTION_IN_TIMELINE);
    }

    public static void notificationBurstCooldown() {
        ZaxorLog.hit(Patch.NOTIFICATION_BURST_COOLDOWN);
    }

    public static void autoHideKeyboardOnScroll() {
        ZaxorLog.hit(Patch.AUTO_HIDE_KEYBOARD_ON_SCROLL);
    }

    public static void hidePreviewInRecents() {
        ZaxorLog.hit(Patch.HIDE_PREVIEW_IN_RECENTS);
    }

    public static void selectablePartialTextCopy() {
        ZaxorLog.hit(Patch.SELECTABLE_PARTIAL_TEXT_COPY);
    }

    public static void disableTimelineVideoAutoplay() {
        ZaxorLog.hit(Patch.DISABLE_TIMELINE_VIDEO_AUTOPLAY);
    }

    public static void disableAnimatedStickerAutoplay() {
        ZaxorLog.hit(Patch.DISABLE_ANIMATED_STICKER_AUTOPLAY);
    }

    public static void hideStoriesBar() {
        ZaxorLog.hit(Patch.HIDE_STORIES_BAR);
    }

    public static void hideBirthdayHub() {
        ZaxorLog.hit(Patch.HIDE_BIRTHDAY_HUB);
    }

    public static void hideChatTooltips() {
        ZaxorLog.hit(Patch.HIDE_CHAT_TOOLTIPS);
    }

    public static void blockRatingPrompts() {
        ZaxorLog.hit(Patch.BLOCK_RATING_PROMPTS);
    }

    public static void cleanGlobalSearch() {
        ZaxorLog.hit(Patch.CLEAN_GLOBAL_SEARCH);
    }

    public static void hideZcloudPrompts() {
        ZaxorLog.hit(Patch.HIDE_ZCLOUD_PROMPTS);
    }

    public static void disableChatEffects() {
        ZaxorLog.hit(Patch.DISABLE_CHAT_EFFECTS);
    }

    public static void hideTimelineZvideoTab() {
        ZaxorLog.hit(Patch.HIDE_TIMELINE_ZVIDEO_TAB);
    }

    public static void hideChatListCallButton() {
        ZaxorLog.hit(Patch.HIDE_CHAT_LIST_CALL_BUTTON);
    }

    public static void expandMultiSelectLimit() {
        ZaxorLog.hit(Patch.EXPAND_MULTI_SELECT_LIMIT);
    }

    public static void boostCallVolume() {
        ZaxorLog.hit(Patch.BOOST_CALL_VOLUME);
    }

    public static void customChatTextColor() {
        ZaxorLog.hit(Patch.CUSTOM_CHAT_TEXT_COLOR);
    }

    public static void highQualityVoiceMessages() {
        ZaxorLog.hit(Patch.HIGH_QUALITY_VOICE_MESSAGES);
    }

    public static void disableBuiltInDoh() {
        ZaxorLog.hit(Patch.DISABLE_BUILT_IN_DOH);
    }

    public static void unlockChatLabels() {
        ZaxorLog.hit(Patch.UNLOCK_CHAT_LABELS);
    }

    public static void enableGroupNicknames() {
        ZaxorLog.hit(Patch.ENABLE_GROUP_NICKNAMES);
    }

    public static void restoreProfileMusic() {
        ZaxorLog.hit(Patch.RESTORE_PROFILE_MUSIC);
    }

    public static void customAppFontScale() {
        ZaxorLog.hit(Patch.CUSTOM_APP_FONT_SCALE);
    }

    public static void blockBackgroundTrackers() {
        ZaxorLog.hit(Patch.BLOCK_BACKGROUND_TRACKERS);
    }

    public static void disableAutoShareProfileUpdates() {
        ZaxorLog.hit(Patch.DISABLE_AUTO_SHARE_PROFILE_UPDATES);
    }

    public static void disableTimelinePrecacheAndReload() {
        ZaxorLog.hit(Patch.DISABLE_TIMELINE_PRECACHE_AND_RELOAD);
    }

    public static void enhanceVideoCalls() {
        ZaxorLog.hit(Patch.ENHANCE_VIDEO_CALLS);
    }

    public static void unlockMyCloudHideAndPinning() {
        ZaxorLog.hit(Patch.UNLOCK_MY_CLOUD_HIDE_AND_PINNING);
    }

    public static void enableE2eeEverywhere() {
        ZaxorLog.hit(Patch.ENABLE_E2EE_EVERYWHERE);
    }

    public static void shareHiddenStickerPacks() {
        ZaxorLog.hit(Patch.SHARE_HIDDEN_STICKER_PACKS);
    }

    public static void oneTapGhostMode() {
        ZaxorLog.hit(Patch.ONE_TAP_GHOST_MODE);
    }

    public static void forceHighRefreshRate() {
        ZaxorLog.hit(Patch.FORCE_HIGH_REFRESH_RATE);
    }

    public static void notificationPrivacyShield() {
        ZaxorLog.hit(Patch.NOTIFICATION_PRIVACY_SHIELD);
    }

    public static void customChatWallpaper() {
        ZaxorLog.hit(Patch.CUSTOM_CHAT_WALLPAPER);
    }

    public static void blockZaloTrackingEndpoints() {
        ZaxorLog.hit(Patch.BLOCK_ZALO_TRACKING_ENDPOINTS);
    }

    public static void holdStoriesAtEnd() {
        ZaxorLog.hit(Patch.HOLD_STORIES_AT_END);
    }

    public static void restoreDevToolsMenu() {
        ZaxorLog.hit(Patch.RESTORE_DEV_TOOLS_MENU);
    }

    public static void hideOnlineDots() {
        ZaxorLog.hit(Patch.HIDE_ONLINE_DOTS);
    }

    public static void hideDiscoveryRedDots() {
        ZaxorLog.hit(Patch.HIDE_DISCOVERY_RED_DOTS);
    }

    public static void quickRenameInChatHeader() {
        ZaxorLog.hit(Patch.QUICK_RENAME_IN_CHAT_HEADER);
    }

    public static void minimalTopBar() {
        ZaxorLog.hit(Patch.MINIMAL_TOP_BAR);
    }

    public static void biometricAppLock() {
        ZaxorLog.hit(Patch.BIOMETRIC_APP_LOCK);
    }

    public static void notificationRules() {
        ZaxorLog.hit(Patch.NOTIFICATION_RULES);
    }

    public static void cleanChatList() {
        ZaxorLog.hit(Patch.CLEAN_CHAT_LIST);
    }

    public static void instantDeleteEffect() {
        ZaxorLog.hit(Patch.INSTANT_DELETE_EFFECT);
    }

    public static void chatScreenGlass() {
        ZaxorLog.hit(Patch.CHAT_SCREEN_GLASS);
    }

    public static void reactionControls() {
        ZaxorLog.hit(Patch.REACTION_CONTROLS);
    }

    public static void restoreGoogleDriveBackup() {
        ZaxorLog.hit(Patch.RESTORE_GOOGLE_DRIVE_BACKUP);
    }

    public static void customDisappearingTtl() {
        ZaxorLog.hit(Patch.CUSTOM_DISAPPEARING_TTL);
    }

    public static void changeAppName() {
        ZaxorLog.hit(Patch.CHANGE_APP_NAME);
    }

    public static void personalMapsSdkCredential() {
        ZaxorLog.hit(Patch.PERSONAL_MAPS_SDK_CREDENTIAL);
    }

    public static void visibleProfileImageExport() {
        ZaxorLog.hit(Patch.VISIBLE_PROFILE_IMAGE_EXPORT);
    }

    public static void fastNotifications() {
        ZaxorLog.hit(Patch.FAST_NOTIFICATIONS);
    }

    public static void stripPhotoExif() {
        ZaxorLog.hit(Patch.STRIP_PHOTO_EXIF);
    }

    public static void inlineMessageTranslator() {
        ZaxorLog.hit(Patch.INLINE_MESSAGE_TRANSLATOR);
    }

    public static void voiceNoteTools() {
        ZaxorLog.hit(Patch.VOICE_NOTE_TOOLS);
    }

    public static void messageBookmarks() {
        ZaxorLog.hit(Patch.MESSAGE_BOOKMARKS);
    }

    public static void contactNotes() {
        ZaxorLog.hit(Patch.CONTACT_NOTES);
    }

    public static void saveStickerGif() {
        ZaxorLog.hit(Patch.SAVE_STICKER_GIF);
    }

    public static void smartAutoReply() {
        ZaxorLog.hit(Patch.SMART_AUTO_REPLY);
    }

    public static void offlineChatExporter() {
        ZaxorLog.hit(Patch.OFFLINE_CHAT_EXPORTER);
    }

    public static void confirmSendGuard() {
        ZaxorLog.hit(Patch.CONFIRM_SEND_GUARD);
    }

    public static void perContactSounds() {
        ZaxorLog.hit(Patch.PER_CONTACT_SOUNDS);
    }

    public static void localMessageReminders() {
        ZaxorLog.hit(Patch.LOCAL_MESSAGE_REMINDERS);
    }

    public static void mediaInfo() {
        ZaxorLog.hit(Patch.MEDIA_INFO);
    }

    public static void chatFocusReader() {
        ZaxorLog.hit(Patch.CHAT_FOCUS_READER);
    }

    public static void wallCommentGooglePhotosPicker() {
        ZaxorLog.hit(Patch.WALL_COMMENT_GOOGLE_PHOTOS_PICKER);
    }

    public static void confirmUnfriendLeaveGroup() {
        ZaxorLog.hit(Patch.CONFIRM_UNFRIEND_LEAVE_GROUP);
    }

    public static void autoSaveChatDrafts() {
        ZaxorLog.hit(Patch.AUTO_SAVE_CHAT_DRAFTS);
    }

    public static void cleanTextQuickCopy() {
        ZaxorLog.hit(Patch.CLEAN_TEXT_QUICK_COPY);
    }

    public static void quickJumpPinnedMessages() {
        ZaxorLog.hit(Patch.QUICK_JUMP_PINNED_MESSAGES);
    }

    public static void compactStickerPickerBar() {
        ZaxorLog.hit(Patch.COMPACT_STICKER_PICKER_BAR);
    }

    public static void callNetworkQualityHud() {
        ZaxorLog.hit(Patch.CALL_NETWORK_QUALITY_HUD);
    }

    public static void chatMediaCacheBreakdown() {
        ZaxorLog.hit(Patch.CHAT_MEDIA_CACHE_BREAKDOWN);
    }

    public static void highContrastChatTimestamps() {
        ZaxorLog.hit(Patch.HIGH_CONTRAST_CHAT_TIMESTAMPS);
    }

    public static void miniChatBoundsRotationGuard() {
        ZaxorLog.hit(Patch.MINI_CHAT_BOUNDS_ROTATION_GUARD);
    }

    public static void phishingAndPunycodeLinkGuard() {
        ZaxorLog.hit(Patch.PHISHING_AND_PUNYCODE_LINK_GUARD);
    }

    public static void chatEntityExtractor() {
        ZaxorLog.hit(Patch.CHAT_ENTITY_EXTRACTOR);
    }

    public static void onDeviceImageOcr() {
        ZaxorLog.hit(Patch.ON_DEVICE_IMAGE_OCR);
    }

    public static void oledNightDimmer() {
        ZaxorLog.hit(Patch.OLED_NIGHT_DIMMER);
    }

    public static void recalledMessageVault() {
        ZaxorLog.hit(Patch.RECALLED_MESSAGE_VAULT);
    }

    public static void chatPeekPreview() {
        ZaxorLog.hit(Patch.CHAT_PEEK_PREVIEW);
    }

    public static void protectedChatFreedom() {
        ZaxorLog.hit(Patch.PROTECTED_CHAT_FREEDOM);
    }

    public static void shareSheetPinnedChats() {
        ZaxorLog.hit(Patch.SHARE_SHEET_PINNED_CHATS);
    }

    public static void dualPaneFoldableLayout() {
        ZaxorLog.hit(Patch.DUAL_PANE_FOLDABLE_LAYOUT);
    }

    public static void compactInboxLayout() {
        ZaxorLog.hit(Patch.COMPACT_INBOX_LAYOUT);
    }

    public static void highlightedChatFilter() {
        ZaxorLog.hit(Patch.HIGHLIGHTED_CHAT_FILTER);
    }

    public static void localOaTimedMute() {
        ZaxorLog.hit(Patch.LOCAL_OA_TIMED_MUTE);
    }

    public static void composerIconArranger() {
        ZaxorLog.hit(Patch.COMPOSER_ICON_ARRANGER);
    }

    public static void hideQuickMediaButtons() {
        ZaxorLog.hit(Patch.HIDE_QUICK_MEDIA_BUTTONS);
    }

    public static void hiddenZaloFeatures() {
        ZaxorLog.hit(Patch.HIDDEN_ZALO_FEATURES);
    }

    public static void improveCameraCaptureQuality() {
        ZaxorLog.hit(Patch.IMPROVE_CAMERA_CAPTURE_QUALITY);
    }

    public static void deleteAllChatMedia() {
        ZaxorLog.hit(Patch.DELETE_ALL_CHAT_MEDIA);
    }

    public static void scheduledMessages() {
        ZaxorLog.hit(Patch.SCHEDULED_MESSAGES);
    }

    public static void callAutomation() {
        ZaxorLog.hit(Patch.CALL_AUTOMATION);
    }

    public static void voiceNoteDsp() {
        ZaxorLog.hit(Patch.VOICE_NOTE_DSP);
    }

    public static void mediaAutoPurge() {
        ZaxorLog.hit(Patch.MEDIA_AUTO_PURGE);
    }

    public static void hiddenChatShield() {
        ZaxorLog.hit(Patch.HIDDEN_CHAT_SHIELD);
    }

    public static void accessibleShareActions() {
        ZaxorLog.hit(Patch.ACCESSIBLE_SHARE_ACTIONS);
    }

    public static void compactCloseFriendBirthdayCards() {
        ZaxorLog.hit(Patch.COMPACT_CLOSE_FRIEND_BIRTHDAY_CARDS);
    }

    public static void quietReactionPicker() {
        ZaxorLog.hit(Patch.QUIET_REACTION_PICKER);
    }

    public static void readableChatResumeButton() {
        ZaxorLog.hit(Patch.READABLE_CHAT_RESUME_BUTTON);
    }

    public static void readableMentionJumpButtons() {
        ZaxorLog.hit(Patch.READABLE_MENTION_JUMP_BUTTONS);
    }

    public static void readablePhotoSelectionCount() {
        ZaxorLog.hit(Patch.READABLE_PHOTO_SELECTION_COUNT);
    }

    public static void installApkFilesFromChats() {
        ZaxorLog.hit(Patch.INSTALL_APK_FILES_FROM_CHATS);
    }

    public static void openDocumentsInApp() {
        ZaxorLog.hit(Patch.OPEN_DOCUMENTS_IN_APP);
    }

    public static void sendLongTextAsFile() {
        ZaxorLog.hit(Patch.SEND_LONG_TEXT_AS_FILE);
    }

    public static void highlightChats() {
        ZaxorLog.hit(Patch.HIGHLIGHT_CHATS);
    }

    public static void fakeGroupRole() {
        ZaxorLog.hit(Patch.FAKE_GROUP_ROLE);
    }
}
