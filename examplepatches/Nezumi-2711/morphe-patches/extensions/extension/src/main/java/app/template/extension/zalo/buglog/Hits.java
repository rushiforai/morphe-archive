package app.template.extension.zalo.buglog;

/**
 * Hook breadcrumbs. The Bug log patch inserts {@code invoke-static {}, Hits->camelCaseId()V} at the
 * start of every Zalo method a patch hooks; a call with no arguments needs no free register, so it
 * cannot clobber Zalo's. Each logs {@code I/<id>/Hook hook fired} once per process, which tells the
 * developer whether a patch's hook ran at all. One method per {@link Patch} except {@link Patch#CORE};
 * the name is the id in camelCase ({@code keep-recalled-messages} is {@code keepRecalledMessages}).
 */
public final class Hits {
    private Hits() { }

    public static void autoSkinSmoothingInVideoCalls() {
        NezumiLog.hit(Patch.AUTO_SKIN_SMOOTHING_IN_VIDEO_CALLS);
    }

    public static void amoledDarkTheme() {
        NezumiLog.hit(Patch.AMOLED_DARK_THEME);
    }

    public static void backupFrequency() {
        NezumiLog.hit(Patch.BACKUP_FREQUENCY);
    }

    public static void bugLog() {
        NezumiLog.hit(Patch.BUG_LOG);
    }

    public static void blockTelemetry() {
        NezumiLog.hit(Patch.BLOCK_TELEMETRY);
    }

    public static void blockBackgroundTrackers() {
        NezumiLog.hit(Patch.BLOCK_BACKGROUND_TRACKERS);
    }

    public static void bypassConversationProtection() {
        NezumiLog.hit(Patch.BYPASS_CONVERSATION_PROTECTION);
    }

    public static void callRecording() {
        NezumiLog.hit(Patch.CALL_RECORDING);
    }

    public static void chatHeadsInsteadOfAndroidBubbles() {
        NezumiLog.hit(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES);
    }

    public static void customReactions() {
        NezumiLog.hit(Patch.CUSTOM_REACTIONS);
    }

    public static void clonePackage() {
        NezumiLog.hit(Patch.CLONE_PACKAGE);
    }

    public static void customAccentColor() {
        NezumiLog.hit(Patch.CUSTOM_ACCENT_COLOR);
    }

    public static void customAppIconAndName() {
        NezumiLog.hit(Patch.CUSTOM_APP_ICON_AND_NAME);
    }

    public static void customFont() {
        NezumiLog.hit(Patch.CUSTOM_FONT);
    }

    public static void customSounds() {
        NezumiLog.hit(Patch.CUSTOM_SOUNDS);
    }

    public static void customizeNavigationTabs() {
        NezumiLog.hit(Patch.CUSTOMIZE_NAVIGATION_TABS);
    }

    public static void fixVideoCallVolume() {
        NezumiLog.hit(Patch.FIX_VIDEO_CALL_VOLUME);
    }

    public static void hideBusinessBoxInMessages() {
        NezumiLog.hit(Patch.HIDE_BUSINESS_BOX_IN_MESSAGES);
    }

    public static void hideMeTabPromotions() {
        NezumiLog.hit(Patch.HIDE_ME_TAB_PROMOTIONS);
    }

    public static void hideMediaBoxInMessages() {
        NezumiLog.hit(Patch.HIDE_MEDIA_BOX_IN_MESSAGES);
    }

    public static void hideOaAccountsInMessages() {
        NezumiLog.hit(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
    }

    public static void hideAdsInMessages() {
        NezumiLog.hit(Patch.HIDE_ADS_IN_MESSAGES);
    }

    public static void hideDeliveryReceipts() {
        NezumiLog.hit(Patch.HIDE_DELIVERY_RECEIPTS);
    }

    public static void hideFeedAds() {
        NezumiLog.hit(Patch.HIDE_FEED_ADS);
    }

    public static void hideZaloVideoInFeed() {
        NezumiLog.hit(Patch.HIDE_ZALO_VIDEO_IN_FEED);
    }

    public static void hideReadReceipts() {
        NezumiLog.hit(Patch.HIDE_READ_RECEIPTS);
    }

    public static void hideTextTyping() {
        NezumiLog.hit(Patch.HIDE_TEXT_TYPING);
    }

    public static void hideZaloVideoAds() {
        NezumiLog.hit(Patch.HIDE_ZALO_VIDEO_ADS);
    }

    public static void keepRecalledMessages() {
        NezumiLog.hit(Patch.KEEP_RECALLED_MESSAGES);
    }

    public static void liquidGlassNavigationBar() {
        NezumiLog.hit(Patch.LIQUID_GLASS_NAVIGATION_BAR);
    }

    public static void modernUi() {
        NezumiLog.hit(Patch.MODERN_UI);
    }

    public static void markAsReadFromNotifications() {
        NezumiLog.hit(Patch.MARK_AS_READ_FROM_NOTIFICATIONS);
    }

    public static void collapseComposerButtons() {
        NezumiLog.hit(Patch.COLLAPSE_COMPOSER_BUTTONS);
    }

    public static void messageInputLines() {
        NezumiLog.hit(Patch.MESSAGE_INPUT_LINES);
    }

    public static void sendLongTextAsFile() {
        NezumiLog.hit(Patch.SEND_LONG_TEXT_AS_FILE);
    }

    public static void confirmBeforeCalling() {
        NezumiLog.hit(Patch.CONFIRM_BEFORE_CALLING);
    }

    public static void groupNotificationsByConversation() {
        NezumiLog.hit(Patch.GROUP_NOTIFICATIONS_BY_CONVERSATION);
    }

    public static void showCallsInLiveUpdates() {
        NezumiLog.hit(Patch.SHOW_CALLS_IN_LIVE_UPDATES);
    }

    public static void highQualityVoiceMessages() {
        NezumiLog.hit(Patch.HIGH_QUALITY_VOICE_MESSAGES);
    }

    public static void removePhotoMetadata() {
        NezumiLog.hit(Patch.REMOVE_PHOTO_METADATA);
    }

    public static void sendVideosInHighQuality() {
        NezumiLog.hit(Patch.SEND_VIDEOS_IN_HIGH_QUALITY);
    }

    public static void viewStoriesAnonymously() {
        NezumiLog.hit(Patch.VIEW_STORIES_ANONYMOUSLY);
    }

    public static void hideUpdatePrompts() {
        NezumiLog.hit(Patch.HIDE_UPDATE_PROMPTS);
    }

    public static void retryExpiredMedia() {
        NezumiLog.hit(Patch.RETRY_EXPIRED_MEDIA);
    }

    public static void hideTabRedDots() {
        NezumiLog.hit(Patch.HIDE_TAB_RED_DOTS);
    }

    public static void hideRatingPrompts() {
        NezumiLog.hit(Patch.HIDE_RATING_PROMPTS);
    }

    public static void hideSearchPromotions() {
        NezumiLog.hit(Patch.HIDE_SEARCH_PROMOTIONS);
    }

    public static void hideFriendSuggestionsInMessages() {
        NezumiLog.hit(Patch.HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES);
    }

    public static void hideChatTips() {
        NezumiLog.hit(Patch.HIDE_CHAT_TIPS);
    }

    public static void hideKeyboardOnScroll() {
        NezumiLog.hit(Patch.HIDE_KEYBOARD_ON_SCROLL);
    }

    public static void readOnlyChats() {
        NezumiLog.hit(Patch.READ_ONLY_CHATS);
    }

    public static void muteAllNotifications() {
        NezumiLog.hit(Patch.MUTE_ALL_NOTIFICATIONS);
    }

    public static void nativeSignatureFix() {
        NezumiLog.hit(Patch.NATIVE_SIGNATURE_FIX);
    }

    public static void notificationKeywordFilter() {
        NezumiLog.hit(Patch.NOTIFICATION_KEYWORD_FILTER);
    }

    public static void openLinksInExternalBrowser() {
        NezumiLog.hit(Patch.OPEN_LINKS_IN_EXTERNAL_BROWSER);
    }

    public static void passcodeRelockGrace() {
        NezumiLog.hit(Patch.PASSCODE_RELOCK_GRACE);
    }

    public static void replaceGoogleServicesViaMicrog() {
        NezumiLog.hit(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG);
    }

    public static void richTextFormatting() {
        NezumiLog.hit(Patch.RICH_TEXT_FORMATTING);
    }

    public static void saveMedia() {
        NezumiLog.hit(Patch.SAVE_MEDIA);
    }

    public static void sendPhotosInOriginalQuality() {
        NezumiLog.hit(Patch.SEND_PHOTOS_IN_ORIGINAL_QUALITY);
    }

    public static void improveCameraCaptureQuality() {
        NezumiLog.hit(Patch.IMPROVE_CAMERA_CAPTURE_QUALITY);
    }

    public static void customAutoReplies() {
        NezumiLog.hit(Patch.CUSTOM_AUTO_REPLIES);
    }

    public static void unlimitedQuickMessages() {
        NezumiLog.hit(Patch.UNLIMITED_QUICK_MESSAGES);
    }

    public static void viewOnlineStatusPrivately() {
        NezumiLog.hit(Patch.VIEW_ONLINE_STATUS_PRIVATELY);
    }

    public static void chatFileKeeper() {
        NezumiLog.hit(Patch.CHAT_FILE_KEEPER);
    }

    public static void shareSheetPinnedChats() {
        NezumiLog.hit(Patch.SHARE_SHEET_PINNED_CHATS);
    }

    public static void lockChats() {
        NezumiLog.hit(Patch.LOCK_CHATS);
    }

    public static void exportChatHistory() {
        NezumiLog.hit(Patch.EXPORT_CHAT_HISTORY);
    }

    public static void conversationLabels() {
        NezumiLog.hit(Patch.CONVERSATION_LABELS);
    }

    public static void customGalleryPicker() {
        NezumiLog.hit(Patch.CUSTOM_GALLERY_PICKER);
    }

    public static void deleteAllMedia() {
        NezumiLog.hit(Patch.DELETE_ALL_MEDIA);
    }

    public static void openDocumentsInApp() {
        NezumiLog.hit(Patch.OPEN_DOCUMENTS_IN_APP);
    }

    public static void collapseChatHeaderButtons() {
        NezumiLog.hit(Patch.COLLAPSE_CHAT_HEADER_BUTTONS);
    }

    public static void conversationNotes() {
        NezumiLog.hit(Patch.CONVERSATION_NOTES);
    }

    public static void translateMessagesWithGoogle() {
        NezumiLog.hit(Patch.TRANSLATE_MESSAGES_WITH_GOOGLE);
    }

    public static void scheduleMessages() {
        NezumiLog.hit(Patch.SCHEDULE_MESSAGES);
    }

    public static void installApkFilesFromChats() {
        NezumiLog.hit(Patch.INSTALL_APK_FILES_FROM_CHATS);
    }
}
