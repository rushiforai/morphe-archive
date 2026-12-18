package app.aqua.extension.messenger.settings;

import android.app.Activity;
import android.view.ViewGroup;

/**
 * Static entry points called by patched Messenger Settings activity so every enabled patch
 * registers its options into the single Aqua Settings page.
 */
@SuppressWarnings("unused")
public final class MessengerSettings {
    private MessengerSettings() { }

    public static void attachReadReceipts(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_READ_RECEIPTS);
    }

    public static void attachTypingIndicator(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_TYPING_INDICATOR);
    }

    public static void attachAnonymousStory(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_ANONYMOUS_STORY);
    }

    public static void attachScreenshotDetection(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_SCREENSHOT_DETECTION);
    }

    public static void attachAllowScreenshots(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_ALLOW_SCREENSHOTS);
    }

    public static void attachKeepUnsent(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_KEEP_UNSENT);
    }

    public static void attachAppearOffline(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_APPEAR_OFFLINE);
    }

    public static void attachHoldStories(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_HOLD_STORIES);
    }

    public static void attachOriginalVideo(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_ORIGINAL_VIDEO);
    }

    public static void attachInboxAds(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_INBOX_ADS);
    }

    public static void attachHideMetaAi(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_HIDE_META_AI);
    }

    public static void attachHideTrayAndTabs(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_HIDE_TRAY_AND_TABS);
    }

    public static void attachPreviewChat(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_PREVIEW_CHAT);
    }

    public static void attachBiggerPreview(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_BIGGER_PREVIEW);
    }

    public static void attachConfirmCall(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_CONFIRM_CALL);
    }

    public static void attachExternalBrowser(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_EXTERNAL_BROWSER);
    }

    public static void attachDisableUpdates(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_DISABLE_UPDATES);
    }

    public static void attachPatchUpdates(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_PATCH_UPDATES);
    }

    public static void attachLiquidGlass(Activity activity, ViewGroup container) {
        MessengerSettingsPage.attach(activity, container, MessengerSettingsPage.FEATURE_LIQUID_GLASS);
    }
}
