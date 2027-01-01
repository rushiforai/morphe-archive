package app.template.extension.zalo.settings;

import android.view.View;

/**
 * Entry points that add the Nezumi's Settings row to Zalo's own settings screens.
 * Each patch calls the attach method for its feature; the page groups whatever was attached.
 */
public final class NezumiSettings {
    private NezumiSettings() { }

    public static void attachReaction(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_REACTION);
    }

    public static void attachTyping(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_TYPING);
    }

    public static void attachReadReceipts(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_READ_RECEIPTS);
    }

    public static void attachDeliveryReceipts(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_DELIVERY_RECEIPTS);
    }

    public static void attachConversationProtection(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CONVERSATION_PROTECTION);
    }

    public static void attachRichText(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_RICH_TEXT);
    }

    public static void attachMessageInputLines(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_MESSAGE_INPUT_LINES);
    }

    public static void attachCollapseComposerButtons(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_COLLAPSE_COMPOSER);
    }

    public static void attachSendLongTextAsFile(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_SEND_LONG_TEXT_AS_FILE);
    }

    public static void attachConfirmBeforeCalling(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CONFIRM_BEFORE_CALLING);
    }

    public static void attachCallLiveUpdates(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CALL_LIVE_UPDATES);
    }

    public static void attachGroupNotificationsByConversation(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_GROUP_NOTIFICATIONS);
    }

    public static void attachMediaBox(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_MEDIA_BOX);
    }

    public static void attachBusinessBox(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_BUSINESS_BOX);
    }

    public static void attachMeTabPromotions(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_ME_TAB);
    }

    public static void attachOAMessages(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_OA_MESSAGES);
    }

    public static void attachMuteMentionAll(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_MUTE_MENTION_ALL);
    }

    public static void attachNotificationKeywordFilter(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_NOTIFICATION_KEYWORD_FILTER);
    }

    public static void attachMessageAds(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_MESSAGE_ADS);
    }

    public static void attachFeedAds(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_FEED_ADS);
    }

    public static void attachFeedZaloVideo(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_FEED_ZALO_VIDEO);
    }

    /** Whether this APK was patched with the settings feature of {@code attachMethodName}. */
    public static boolean isApplied(String attachMethodName) {
        return (SearchIndex.appliedMask() & featureOf(attachMethodName)) != 0;
    }

    public static void attachVideoAds(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_VIDEO_ADS);
    }

    public static void attachRecalledMessages(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_RECALLED_MESSAGES);
    }

    public static void attachOnlineStatus(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_ONLINE_STATUS);
    }

    public static void attachNavigationTabs(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_NAVIGATION_TABS);
    }

    public static void attachConversationLabels(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CONVERSATION_LABELS);
    }

    public static void attachLiquidGlassNav(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_LIQUID_GLASS_NAV);
    }

    public static void attachModernUi(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_MODERN_UI);
    }

    public static void attachCustomFont(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CUSTOM_FONT);
    }

    public static void attachAppIcon(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_APP_ICON);
    }

    public static void attachAccentColor(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_ACCENT_COLOR);
    }

    public static void attachCustomSounds(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CUSTOM_SOUNDS);
    }

    public static void attachCallRecording(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CALL_RECORDING);
    }

    public static void attachCallBackground(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CALL_BACKGROUND);
    }

    public static void attachAutoSkinFilter(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_AUTO_SKIN_FILTER);
    }

    public static void attachCameraCapture(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CAMERA_CAPTURE);
    }

    public static void attachBugLog(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_BUG_LOG);
    }

    public static void attachBackupFrequency(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_BACKUP_FREQUENCY);
    }

    public static void attachCollapseChatHeaderButtons(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_COLLAPSE_CHAT_HEADER);
    }

    public static void attachLockedChats(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_LOCKED_CHATS);
    }

    public static void attachAutoReplies(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_AUTO_REPLIES);
    }

    public static void attachHideUpdatePrompts(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_UPDATE_PROMPTS);
    }

    public static void attachViewStoriesAnonymously(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_ANONYMOUS_STORIES);
    }

    public static void attachHighQualityVoice(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_HIGH_QUALITY_VOICE);
    }

    public static void attachRemovePhotoMetadata(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_PHOTO_METADATA);
    }

    public static void attachSendVideosInHighQuality(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_VIDEO_QUALITY);
    }

    public static void attachTranslateWithGoogle(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_TRANSLATE);
    }

    public static void attachScheduleMessages(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_SCHEDULE);
    }

    public static void attachBlockTelemetry(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_TELEMETRY);
    }

    public static void attachBlockBackgroundTrackers(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_BACKGROUND_TRACKERS);
    }

    public static void attachRetryExpiredMedia(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_RETRY_EXPIRED_MEDIA);
    }

    public static void attachHideTabRedDots(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_TAB_DOTS);
    }

    public static void attachHideRatingPrompts(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_RATING_PROMPTS);
    }

    public static void attachHideSearchPromotions(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_SEARCH_PROMOTIONS);
    }

    public static void attachHideFriendSuggestions(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_FRIEND_SUGGESTIONS);
    }

    public static void attachHideChatTips(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CHAT_TIPS);
    }

    public static void attachHideKeyboardOnScroll(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_KEYBOARD_ON_SCROLL);
    }

    public static void attachCompactMiniChat(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_COMPACT_MINI_CHAT);
    }

    public static void attachZVault(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_ZVAULT);
    }

    /**
     * Feature bit of an attach method, by name (e.g. {@code "attachReaction"}); 0 for an unknown name.
     * The patch bakes the applied attach names into {@link NezumiBuildInfo#appliedFeatures()} and the
     * search index maps them back here, so the bits live only in this extension.
     */
    public static long featureOf(String attachMethodName) {
        if (attachMethodName == null) return 0;
        switch (attachMethodName) {
            case "attachReaction": return NezumiSettingsPage.FEATURE_REACTION;
            case "attachTyping": return NezumiSettingsPage.FEATURE_TYPING;
            case "attachReadReceipts": return NezumiSettingsPage.FEATURE_READ_RECEIPTS;
            case "attachDeliveryReceipts": return NezumiSettingsPage.FEATURE_DELIVERY_RECEIPTS;
            case "attachConversationProtection": return NezumiSettingsPage.FEATURE_CONVERSATION_PROTECTION;
            case "attachRichText": return NezumiSettingsPage.FEATURE_RICH_TEXT;
            case "attachMessageInputLines": return NezumiSettingsPage.FEATURE_MESSAGE_INPUT_LINES;
            case "attachCollapseComposerButtons": return NezumiSettingsPage.FEATURE_COLLAPSE_COMPOSER;
            case "attachSendLongTextAsFile": return NezumiSettingsPage.FEATURE_SEND_LONG_TEXT_AS_FILE;
            case "attachConfirmBeforeCalling": return NezumiSettingsPage.FEATURE_CONFIRM_BEFORE_CALLING;
            case "attachCallLiveUpdates": return NezumiSettingsPage.FEATURE_CALL_LIVE_UPDATES;
            case "attachGroupNotificationsByConversation": return NezumiSettingsPage.FEATURE_GROUP_NOTIFICATIONS;
            case "attachMediaBox": return NezumiSettingsPage.FEATURE_MEDIA_BOX;
            case "attachBusinessBox": return NezumiSettingsPage.FEATURE_BUSINESS_BOX;
            case "attachMeTabPromotions": return NezumiSettingsPage.FEATURE_ME_TAB;
            case "attachOAMessages": return NezumiSettingsPage.FEATURE_OA_MESSAGES;
            case "attachMuteMentionAll": return NezumiSettingsPage.FEATURE_MUTE_MENTION_ALL;
            case "attachNotificationKeywordFilter": return NezumiSettingsPage.FEATURE_NOTIFICATION_KEYWORD_FILTER;
            case "attachMessageAds": return NezumiSettingsPage.FEATURE_MESSAGE_ADS;
            case "attachFeedAds": return NezumiSettingsPage.FEATURE_FEED_ADS;
            case "attachFeedZaloVideo": return NezumiSettingsPage.FEATURE_FEED_ZALO_VIDEO;
            case "attachVideoAds": return NezumiSettingsPage.FEATURE_VIDEO_ADS;
            case "attachRecalledMessages": return NezumiSettingsPage.FEATURE_RECALLED_MESSAGES;
            case "attachOnlineStatus": return NezumiSettingsPage.FEATURE_ONLINE_STATUS;
            case "attachNavigationTabs": return NezumiSettingsPage.FEATURE_NAVIGATION_TABS;
            case "attachConversationLabels": return NezumiSettingsPage.FEATURE_CONVERSATION_LABELS;
            case "attachLiquidGlassNav": return NezumiSettingsPage.FEATURE_LIQUID_GLASS_NAV;
            case "attachModernUi": return NezumiSettingsPage.FEATURE_MODERN_UI;
            case "attachCustomFont": return NezumiSettingsPage.FEATURE_CUSTOM_FONT;
            case "attachAppIcon": return NezumiSettingsPage.FEATURE_APP_ICON;
            case "attachAccentColor": return NezumiSettingsPage.FEATURE_ACCENT_COLOR;
            case "attachCustomSounds": return NezumiSettingsPage.FEATURE_CUSTOM_SOUNDS;
            case "attachCallRecording": return NezumiSettingsPage.FEATURE_CALL_RECORDING;
            case "attachCallBackground": return NezumiSettingsPage.FEATURE_CALL_BACKGROUND;
            case "attachAutoSkinFilter": return NezumiSettingsPage.FEATURE_AUTO_SKIN_FILTER;
            case "attachCameraCapture": return NezumiSettingsPage.FEATURE_CAMERA_CAPTURE;
            case "attachBugLog": return NezumiSettingsPage.FEATURE_BUG_LOG;
            case "attachAutoReplies": return NezumiSettingsPage.FEATURE_AUTO_REPLIES;
            case "attachBackupFrequency": return NezumiSettingsPage.FEATURE_BACKUP_FREQUENCY;
            case "attachCollapseChatHeaderButtons": return NezumiSettingsPage.FEATURE_COLLAPSE_CHAT_HEADER;
            case "attachLockedChats": return NezumiSettingsPage.FEATURE_LOCKED_CHATS;
            case "attachHideUpdatePrompts": return NezumiSettingsPage.FEATURE_UPDATE_PROMPTS;
            case "attachViewStoriesAnonymously": return NezumiSettingsPage.FEATURE_ANONYMOUS_STORIES;
            case "attachHighQualityVoice": return NezumiSettingsPage.FEATURE_HIGH_QUALITY_VOICE;
            case "attachRemovePhotoMetadata": return NezumiSettingsPage.FEATURE_PHOTO_METADATA;
            case "attachSendVideosInHighQuality": return NezumiSettingsPage.FEATURE_VIDEO_QUALITY;
            case "attachTranslateWithGoogle": return NezumiSettingsPage.FEATURE_TRANSLATE;
            case "attachScheduleMessages": return NezumiSettingsPage.FEATURE_SCHEDULE;
            case "attachBlockTelemetry": return NezumiSettingsPage.FEATURE_TELEMETRY;
            case "attachBlockBackgroundTrackers": return NezumiSettingsPage.FEATURE_BACKGROUND_TRACKERS;
            case "attachRetryExpiredMedia": return NezumiSettingsPage.FEATURE_RETRY_EXPIRED_MEDIA;
            case "attachHideTabRedDots": return NezumiSettingsPage.FEATURE_TAB_DOTS;
            case "attachHideRatingPrompts": return NezumiSettingsPage.FEATURE_RATING_PROMPTS;
            case "attachHideSearchPromotions": return NezumiSettingsPage.FEATURE_SEARCH_PROMOTIONS;
            case "attachHideFriendSuggestions": return NezumiSettingsPage.FEATURE_FRIEND_SUGGESTIONS;
            case "attachHideChatTips": return NezumiSettingsPage.FEATURE_CHAT_TIPS;
            case "attachHideKeyboardOnScroll": return NezumiSettingsPage.FEATURE_KEYBOARD_ON_SCROLL;
            case "attachCompactMiniChat": return NezumiSettingsPage.FEATURE_COMPACT_MINI_CHAT;
            case "attachZVault": return NezumiSettingsPage.FEATURE_ZVAULT;
            default: return 0;
        }
    }
}
