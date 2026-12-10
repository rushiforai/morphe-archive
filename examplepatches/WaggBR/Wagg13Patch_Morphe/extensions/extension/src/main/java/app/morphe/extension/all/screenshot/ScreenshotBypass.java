package app.morphe.extension.all.screenshot;

import android.view.SurfaceView;
import android.view.Window;
import android.view.WindowManager;

/**
 * Helpers called by the "Bypass screenshot restrictions" patch. Each method has the signature of
 * the framework call it replaces, with the receiver as the first parameter.
 */
@SuppressWarnings("unused")
public final class ScreenshotBypass {
    private static final int NOT_SECURE = ~WindowManager.LayoutParams.FLAG_SECURE;

    private ScreenshotBypass() {}

    public static void addFlags(Window window, int flags) {
        window.addFlags(flags & NOT_SECURE);
    }

    public static void setFlags(Window window, int flags, int mask) {
        window.setFlags(flags & NOT_SECURE, mask & NOT_SECURE);
    }

    /** Applied to the value stored into WindowManager.LayoutParams.flags. */
    public static int maskFlags(int flags) {
        return flags & NOT_SECURE;
    }

    public static void setSecure(SurfaceView view, boolean secure) {
        view.setSecure(false);
    }
}
