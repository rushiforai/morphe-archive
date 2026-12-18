package app.aqua.extension.facebook.privacy;

import android.app.Activity;
import android.view.Window;
import android.view.WindowManager;

import app.aqua.extension.facebook.settings.FacebookPrefs;
import app.aqua.extension.facebook.shared.FacebookEnv;

/**
 * Privacy & security bypass helpers for Facebook:
 * - Anonymous Story viewing (blocks StorySeenReceiptsSeenTimeUpdateMutation)
 * - Profile Picture Guard & FLAG_SECURE removal so screenshots/screen recording always work.
 */
@SuppressWarnings("unused")
public final class FacebookPrivacy {
    private FacebookPrivacy() { }

    public static boolean shouldBlockStorySeen() {
        return FacebookPrefs.bool(
            FacebookPrefs.ANONYMOUS_STORY_VIEW,
            FacebookPrefs.DEFAULT_ANONYMOUS_STORY_VIEW
        );
    }

    public static boolean shouldHoldStory(Object trigger) {
        if (!FacebookPrefs.bool(FacebookPrefs.STORY_HOLD, FacebookPrefs.DEFAULT_STORY_HOLD)) {
            return false;
        }
        if (!(trigger instanceof Enum)) return false;
        String name = ((Enum<?>) trigger).name();
        return "AUTO_ADVANCE".equals(name) || "AUTO_LOOP".equals(name);
    }

    public static boolean shouldBypassProfileGuard() {
        return FacebookPrefs.bool(
            FacebookPrefs.ALLOW_SCREENSHOTS,
            FacebookPrefs.DEFAULT_ALLOW_SCREENSHOTS
        );
    }

    public static boolean shouldAllowScreenshots() {
        return FacebookPrefs.bool(
            FacebookPrefs.ALLOW_SCREENSHOTS,
            FacebookPrefs.DEFAULT_ALLOW_SCREENSHOTS
        );
    }

    public static int stripSecureFlag(int flags) {
        if (!shouldAllowScreenshots()) return flags;
        return flags & ~WindowManager.LayoutParams.FLAG_SECURE;
    }

    public static void clearFlagSecure(Activity activity) {
        if (activity == null || !shouldAllowScreenshots()) return;
        try {
            Window window = activity.getWindow();
            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        } catch (Throwable ignored) {
            // Non-fatal.
        }
    }

    /** Called live when the user toggles the switch in Aqua Settings. */
    public static void refresh(Activity activity) {
        Activity target = activity != null ? activity : FacebookEnv.currentActivity();
        clearFlagSecure(target);
    }
}
