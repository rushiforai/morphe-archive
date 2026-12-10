package app.template.extension.zalo.settings;

import android.view.View;

/**
 * Entry points that add the Zen's Settings row to Zalo's own settings screens.
 * Each patch calls the attach method for its feature; the page groups whatever was attached.
 */
public final class ZenSettings {
    private ZenSettings() { }

    public static void attachProSetting(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_ZELDRIS);
    }

    public static void attachReaction(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_REACTION);
    }

    public static void attachTyping(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_TYPING);
    }

    public static void attachReadReceipts(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_READ_RECEIPTS);
    }

    public static void attachDeliveryReceipts(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_DELIVERY_RECEIPTS);
    }

    public static void attachConversationProtection(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_CONVERSATION_PROTECTION);
    }

    public static void attachRichText(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_RICH_TEXT);
    }

    public static void attachMediaBox(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_MEDIA_BOX);
    }

    public static void attachBusinessBox(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_BUSINESS_BOX);
    }

    public static void attachOAMessages(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_OA_MESSAGES);
    }

    public static void attachMessageAds(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_MESSAGE_ADS);
    }

    public static void attachFeedAds(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_FEED_ADS);
    }

    public static void attachRecalledMessages(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_RECALLED_MESSAGES);
    }

    public static void attachOnlineStatus(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_ONLINE_STATUS);
    }

    public static void attachDiscovery(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_DISCOVERY);
    }

    public static void attachNavigationBar(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_NAVIGATION_BAR);
    }

    public static void attachLiquidGlassNav(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_LIQUID_GLASS_NAV);
    }

    public static void attachCustomFont(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_CUSTOM_FONT);
    }

    public static void attachAppIcon(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_APP_ICON);
    }

    public static void attachCustomSounds(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_CUSTOM_SOUNDS);
    }

    public static void attachConversationFolders(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_CONVERSATION_FOLDERS);
    }

    public static void attachAvatarComet(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_AVATAR_COMET);
    }

    public static void attachCallRecording(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_CALL_RECORDING);
    }

    public static void attachCallBackground(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_CALL_BACKGROUND);
    }

    public static void attachBugLog(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_BUG_LOG);
    }

    public static void attachNotificationCooldown(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_NOTIFICATION_COOLDOWN);
    }

    public static void attachQuickRename(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_QUICK_RENAME);
    }

    public static void attachGroupNicknames(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_GROUP_NICKNAMES);
    }

    public static void attachHighQualityVoice(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_HIGH_QUALITY_VOICE);
    }

    public static void attachExpandMultiSelect(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_EXPAND_MULTI_SELECT);
    }

    public static void attachCleanClutter(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_CLEAN_CLUTTER);
    }

    public static void attachBlockBackgroundTrackers(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_BLOCK_TRACKERS);
    }

    public static void attachBlockZaloTrackingEndpoints(View root, View anchor) {
        ZenSettingsPage.attach(root, anchor, ZenSettingsPage.FEATURE_BLOCK_TRACKING_ENDPOINTS);
    }
}
