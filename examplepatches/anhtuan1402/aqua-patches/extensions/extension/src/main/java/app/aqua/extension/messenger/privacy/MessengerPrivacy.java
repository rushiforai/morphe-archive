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

    public static boolean availableToOthers(boolean available) {
        if (!available) return false;
        return !MessengerPrefs.bool(
            MessengerPrefs.APPEAR_OFFLINE,
            MessengerPrefs.DEFAULT_APPEAR_OFFLINE
        );
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object presenceToOthers(Object status) {
        if (!(status instanceof Enum) || !"ACTIVE".equals(((Enum<?>) status).name())) return status;
        if (availableToOthers(true)) return status;
        try {
            return Enum.valueOf((Class) ((Enum<?>) status).getDeclaringClass(), "IDLE");
        } catch (IllegalArgumentException ignored) {
            return status;
        }
    }

    public static boolean holdStoryAtEnd() {
        return MessengerPrefs.bool(
            MessengerPrefs.HOLD_STORIES,
            MessengerPrefs.DEFAULT_HOLD_STORIES
        );
    }

    private static final long ORIGINAL_VIDEO_MAX_BYTES = 25L * 1024L * 1024L;

    public static int videoPassthrough(int comparison, long bytes) {
        if (comparison < 0 || bytes <= 0 || bytes > ORIGINAL_VIDEO_MAX_BYTES) return comparison;
        return MessengerPrefs.bool(
            MessengerPrefs.ORIGINAL_VIDEO,
            MessengerPrefs.DEFAULT_ORIGINAL_VIDEO
        ) ? -1 : comparison;
    }
}
