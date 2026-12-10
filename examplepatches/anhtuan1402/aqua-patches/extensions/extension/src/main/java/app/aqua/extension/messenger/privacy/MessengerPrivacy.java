package app.aqua.extension.messenger.privacy;

import app.aqua.extension.messenger.settings.MessengerPrefs;

/** Runtime toggles for Messenger Privacy patches (all live-evaluated from SharedPreferences). */
@SuppressWarnings("unused")
public final class MessengerPrivacy {
    private MessengerPrivacy() { }

    public static boolean hideReadReceipts() {
        return MessengerPrefs.bool(
            MessengerPrefs.HIDE_READ_RECEIPTS,
            MessengerPrefs.DEFAULT_HIDE_READ_RECEIPTS
        );
    }

    public static boolean hideTypingIndicator() {
        return MessengerPrefs.bool(
            MessengerPrefs.HIDE_TYPING_INDICATOR,
            MessengerPrefs.DEFAULT_HIDE_TYPING_INDICATOR
        );
    }

    public static boolean anonymousStoryView() {
        return MessengerPrefs.bool(
            MessengerPrefs.ANONYMOUS_STORY_VIEW,
            MessengerPrefs.DEFAULT_ANONYMOUS_STORY_VIEW
        );
    }

    public static boolean disableScreenshotDetection() {
        return MessengerPrefs.bool(
            MessengerPrefs.DISABLE_SCREENSHOT_DETECTION,
            MessengerPrefs.DEFAULT_DISABLE_SCREENSHOT_DETECTION
        );
    }
}
