package app.southstar21.extension.instagram.liquidglass;

import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowInsets;

import java.util.Locale;

/**
 * How the Reels tab last sat against the bar and the screen, for bug reports: phones leave
 * different room under the page (the gesture hint, other makers' systems), and a report about a
 * band under the reels could never say which.
 */
public final class BarSizes {
    private static final long EVERY_MS = 1000;
    private static long notedAt;
    private static String reels;

    private BarSizes() {
    }

    /** Called before each frame while the Reels tab shows with the bar. */
    static void note(View bar) {
        long now = SystemClock.uptimeMillis();
        if (now - notedAt < EVERY_MS) return;
        notedAt = now;
        try {
            View root = bar.getRootView();
            int id = bar.getResources().getIdentifier("swipeable_tab_view_pager", "id", "com.instagram.android");
            View page = id == 0 ? null : root.findViewById(id);
            int[] at = new int[2];
            int gap = -1;
            if (page != null) {
                page.getLocationInWindow(at);
                gap = root.getHeight() - at[1] - page.getHeight();
            }
            int navigation = -1;
            WindowInsets insets = root.getRootWindowInsets();
            if (insets != null) {
                navigation = Build.VERSION.SDK_INT >= 30
                        ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom : insets.getSystemWindowInsetBottom();
            }
            reels = words(bar.getHeight(), gap, navigation, root.getWidth(), root.getHeight());
        } catch (Throwable ignored) {
            // A report without the sizes.
        }
    }

    /** "bar 186, page ends 39 above the bottom, navigation 63, window 1440 x 3120"; -1 is unknown. */
    static String words(int bar, int gap, int navigation, int width, int height) {
        return String.format(Locale.ROOT, "bar %d, page ends %s above the bottom, navigation %s, window %d x %d",
                bar, gap == -1 ? "?" : String.valueOf(gap), navigation == -1 ? "?" : String.valueOf(navigation), width, height);
    }

    /** The sizes in pixels as Reels last showed in this session, or null if it didn't. */
    public static String reels() {
        return reels;
    }
}
