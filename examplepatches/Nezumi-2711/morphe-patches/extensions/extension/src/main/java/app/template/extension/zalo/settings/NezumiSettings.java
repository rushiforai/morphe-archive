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

    public static void attachMediaBox(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_MEDIA_BOX);
    }

    public static void attachBusinessBox(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_BUSINESS_BOX);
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

    public static void attachConversationFolders(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_CONVERSATION_FOLDERS);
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

    public static void attachBugLog(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_BUG_LOG);
    }

    public static void attachBackupFrequency(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_BACKUP_FREQUENCY);
    }

    public static void attachLockedChats(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_LOCKED_CHATS);
    }

    public static void attachZVault(View root, View anchor) {
        NezumiSettingsPage.attach(root, anchor, NezumiSettingsPage.FEATURE_ZVAULT);
    }
}
