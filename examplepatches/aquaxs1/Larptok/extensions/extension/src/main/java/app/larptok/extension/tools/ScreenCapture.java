package app.larptok.extension.tools;

import android.view.Window;
import android.view.WindowManager;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;

/**
 * Screenshots and screen recordings of every TikTok screen: TikTok's window flag writes pass
 * through here, and the secure flag (black screenshots) is dropped while the switch is on.
 */
public final class ScreenCapture {
    public static final String KEY = "allow_screenshots";
    private static final int SECURE = WindowManager.LayoutParams.FLAG_SECURE;
    private static volatile boolean logged;

    private ScreenCapture() {
    }

    public static boolean allowed() {
        return LarptokSettings.get(KEY, false);
    }

    private static boolean drop(int flags) {
        if ((flags & SECURE) == 0 || !allowed()) return false;
        if (!logged) {
            logged = true;
            LarptokLog.i("Allow screenshots: dropped TikTok's secure flag");
        }
        return true;
    }

    public static void addFlags(Window window, int flags) {
        if (drop(flags)) flags &= ~SECURE;
        window.addFlags(flags);
    }

    public static void setFlags(Window window, int flags, int mask) {
        if (drop(flags)) flags &= ~SECURE;
        window.setFlags(flags, mask);
    }

    public static void setAttributes(Window window, WindowManager.LayoutParams attributes) {
        if (attributes != null && drop(attributes.flags)) {
            WindowManager.LayoutParams copy = new WindowManager.LayoutParams();
            copy.copyFrom(attributes);
            copy.flags &= ~SECURE;
            attributes = copy;
        }
        window.setAttributes(attributes);
    }

    public static void setLayoutFlags(WindowManager.LayoutParams attributes, int flags) {
        if (drop(flags)) flags &= ~SECURE;
        attributes.flags = flags;
    }
}
