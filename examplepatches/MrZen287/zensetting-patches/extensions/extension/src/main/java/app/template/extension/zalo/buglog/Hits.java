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

    public static void amoledDarkTheme() {
        ZenLog.hit(Patch.AMOLED_DARK_THEME);
    }

    public static void bugLog() {
        ZenLog.hit(Patch.BUG_LOG);
    }

    public static void bypassConversationProtection() {
        ZenLog.hit(Patch.BYPASS_CONVERSATION_PROTECTION);
    }

    public static void callRecording() {
        ZenLog.hit(Patch.CALL_RECORDING);
    }

    public static void chatHeadsInsteadOfAndroidBubbles() {
        ZenLog.hit(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES);
    }

    public static void chatReactionPicker() {
        ZenLog.hit(Patch.CHAT_REACTION_PICKER);
    }

    public static void clonePackage() {
        ZenLog.hit(Patch.CLONE_PACKAGE);
    }

    public static void customAppIcon() {
        ZenLog.hit(Patch.CUSTOM_APP_ICON);
    }

    public static void customFont() {
        ZenLog.hit(Patch.CUSTOM_FONT);
    }

    public static void customSounds() {
        ZenLog.hit(Patch.CUSTOM_SOUNDS);
    }

    public static void driveBackupViaMicrog() {
        ZenLog.hit(Patch.DRIVE_BACKUP_VIA_MICROG);
    }

    public static void hideBusinessBoxInMessages() {
        ZenLog.hit(Patch.HIDE_BUSINESS_BOX_IN_MESSAGES);
    }

    public static void hideDiscoveryTab() {
        ZenLog.hit(Patch.HIDE_DISCOVERY_TAB);
    }

    public static void hideMediaBoxInMessages() {
        ZenLog.hit(Patch.HIDE_MEDIA_BOX_IN_MESSAGES);
    }

    public static void hideOaAccountsInMessages() {
        ZenLog.hit(Patch.HIDE_OA_ACCOUNTS_IN_MESSAGES);
    }

    public static void hideAdsInMessages() {
        ZenLog.hit(Patch.HIDE_ADS_IN_MESSAGES);
    }

    public static void hideDeliveryReceipts() {
        ZenLog.hit(Patch.HIDE_DELIVERY_RECEIPTS);
    }

    public static void hideFeedAds() {
        ZenLog.hit(Patch.HIDE_FEED_ADS);
    }

    public static void hideReadReceipts() {
        ZenLog.hit(Patch.HIDE_READ_RECEIPTS);
    }

    public static void hideTextTyping() {
        ZenLog.hit(Patch.HIDE_TEXT_TYPING);
    }

    public static void keepRecalledMessages() {
        ZenLog.hit(Patch.KEEP_RECALLED_MESSAGES);
    }

    public static void zenNavigationBar() {
        ZenLog.hit(Patch.ZEN_NAVIGATION_BAR);
    }

    public static void markAsReadFromNotifications() {
        ZenLog.hit(Patch.MARK_AS_READ_FROM_NOTIFICATIONS);
    }

    // [Antigravity 2026-12-06] Message input lines breadcrumb
    public static void messageInputLines() {
        ZenLog.hit(Patch.MESSAGE_INPUT_LINES);
    }

    public static void nativeSignatureFix() {
        ZenLog.hit(Patch.NATIVE_SIGNATURE_FIX);
    }

    public static void openLinksInExternalBrowser() {
        ZenLog.hit(Patch.OPEN_LINKS_IN_EXTERNAL_BROWSER);
    }

    public static void richTextFormatting() {
        ZenLog.hit(Patch.RICH_TEXT_FORMATTING);
    }

    public static void saveMedia() {
        ZenLog.hit(Patch.SAVE_MEDIA);
    }

    public static void sendPhotosInOriginalQuality() {
        ZenLog.hit(Patch.SEND_PHOTOS_IN_ORIGINAL_QUALITY);
    }

    public static void unlimitedQuickMessages() {
        ZenLog.hit(Patch.UNLIMITED_QUICK_MESSAGES);
    }

    public static void viewOnlineStatusPrivately() {
        ZenLog.hit(Patch.VIEW_ONLINE_STATUS_PRIVATELY);
    }
    public static void muteAllNotifications() { ZenLog.hit(Patch.MUTE_ALL_NOTIFICATIONS); }
    public static void hideZaloVideoAds() { ZenLog.hit(Patch.HIDE_ZALO_VIDEO_ADS); }
    public static void quickRenameInChatHeader() { ZenLog.hit(Patch.QUICK_RENAME_IN_CHAT_HEADER); }
    public static void enableGroupNicknames() { ZenLog.hit(Patch.ENABLE_GROUP_NICKNAMES); }
    public static void highQualityVoiceMessages() { ZenLog.hit(Patch.HIGH_QUALITY_VOICE_MESSAGES); }
    public static void expandMultiSelectLimit() { ZenLog.hit(Patch.EXPAND_MULTI_SELECT_LIMIT); }
    public static void cleanZaloClutter() { ZenLog.hit(Patch.CLEAN_ZALO_CLUTTER); }
    public static void blockBackgroundTrackers() { ZenLog.hit(Patch.BLOCK_BACKGROUND_TRACKERS); }
    public static void blockZaloTrackingEndpoints() { ZenLog.hit(Patch.BLOCK_ZALO_TRACKING_ENDPOINTS); }
    public static void notificationCooldown() { ZenLog.hit(Patch.NOTIFICATION_COOLDOWN); }
    public static void liquidGlassNavigationBar() { ZenLog.hit(Patch.LIQUID_GLASS_NAVIGATION_BAR); }
}
