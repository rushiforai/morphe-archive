package app.aqua.extension.zalo.settings;

import android.view.View;

/**
 * Entry points that add Aqua settings toggles inline inside Zalo's settings screen.
 * Each patch calls the attach method for its feature; the inline section renders whatever was attached.
 */
@SuppressWarnings("unused")
public final class AquaSettings {
    private AquaSettings() { }

    public static void attachDriveBackup(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_DRIVE_BACKUP);
    }

    public static void attachOnlineStatus(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_ONLINE_STATUS);
    }

    public static void attachReaction(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_REACTION);
    }

    public static void attachReadReceipts(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_READ_RECEIPTS);
    }

    public static void attachConversationProtection(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_CONVERSATION_PROTECTION);
    }

    public static void attachRecalledMessages(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_RECALLED_MESSAGES);
    }

    public static void attachFeedAds(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_FEED_ADS);
    }

    public static void attachMessageAds(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_MESSAGE_ADS);
    }

    public static void attachVideoAds(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_VIDEO_ADS);
    }

    public static void attachLiquidGlassNavBar(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_LIQUID_GLASS_NAV_BAR);
    }

    public static void attachOriginalPhotos(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_ORIGINAL_PHOTOS);
    }

    public static void attachTypingIndicator(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_TYPING_INDICATOR);
    }

    public static void attachCallConfirmation(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_CALL_CONFIRMATION);
    }

    public static void attachHideTabs(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_HIDE_TABS);
    }

    public static void attachDisableUpdatePopups(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_DISABLE_UPDATE_POPUPS);
    }

    public static void attachPatchUpdates(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_PATCH_UPDATES);
    }

    public static void attachChatPreview(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_CHAT_PREVIEW);
    }

    public static void attachZCloud(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_ZCLOUD);
    }

    public static void attachZStyle(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_ZSTYLE);
    }

    public static void attachFoldableTwoColumn(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_FOLDABLE_TWO_COLUMN);
    }

    public static void attachAppIcon(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_APP_ICON);
    }

    public static void attachCallRecording(View root, View anchor) {
        AquaSettingsPage.attach(root, anchor, AquaSettingsPage.FEATURE_CALL_RECORDING);
    }
}
