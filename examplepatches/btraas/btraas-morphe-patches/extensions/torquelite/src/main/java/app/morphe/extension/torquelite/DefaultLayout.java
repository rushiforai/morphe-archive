package app.morphe.extension.torquelite;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.graphics.Insets;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.WindowInsets;
import android.view.WindowMetrics;

import java.lang.ref.WeakReference;

/**
 * Places the dials of the default layout on the screen.
 * <p>
 * The default layout is written for a 320 by 480 screen, one page per 320 across. Each page is
 * stretched over the whole screen, so with edge to edge the dials reach under the camera cutout,
 * the rounded corners and the system bars. They go in the safe area instead, and the dashboard
 * still draws to the edges.
 * <p>
 * The positions come from the size of the window, not the dashboard: Torque Lite makes the layout
 * before the dashboard is first drawn, when its size is still 0, which put every dial at 0, 0.
 */
@SuppressWarnings("unused")
public final class DefaultLayout {
    private static final float DESIGN_WIDTH = 320f;
    private static final float DESIGN_HEIGHT = 480f;
    /** The height of the dashboard's top bar, which the dials stay under. */
    private static final int BAR_HEIGHT_DP = 24;

    private static WeakReference<Activity> mainScreen = new WeakReference<>(null);
    private static int designX, designY;

    private DefaultLayout() {
    }

    static void onMainCreated(Activity activity) {
        mainScreen = new WeakReference<>(activity);
    }

    /** Injection point. The position in the 320 by 480 design of the next dial added. */
    public static void place(int x, int y) {
        designX = x;
        designY = y;
    }

    /** Injection point. Where the dial goes across, given where Torque would put it. */
    public static int x(int pixels) {
        Area area = area();
        if (area == null) return pixels;
        int page = Math.floorDiv(designX, (int) DESIGN_WIDTH);
        float inPage = designX - page * DESIGN_WIDTH;
        return Math.round(page * area.width + area.left + inPage * (area.width - area.left - area.right) / DESIGN_WIDTH);
    }

    /** Injection point. Where the dial goes down, given where Torque would put it. */
    public static int y(int pixels) {
        Area area = area();
        if (area == null) return pixels;
        return Math.round(area.top + designY * (area.height - area.top - area.bottom) / DESIGN_HEIGHT);
    }

    private static final class Area {
        int width, height, left, top, right, bottom;
    }

    private static Area area() {
        try {
            Activity activity = mainScreen.get();
            if (activity == null) return null;
            Area area = new Area();
            if (Build.VERSION.SDK_INT >= 30) {
                WindowMetrics metrics = activity.getWindowManager().getCurrentWindowMetrics();
                area.width = metrics.getBounds().width();
                area.height = metrics.getBounds().height();
                ApplicationInfo info = activity.getApplicationInfo();
                if (Build.VERSION.SDK_INT >= 35 && info.targetSdkVersion >= 35) {
                    // Edge to edge. The status bar is hidden over the dashboard, so count it anyway.
                    Insets safe = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    float density = activity.getResources().getDisplayMetrics().density;
                    area.left = safe.left;
                    area.top = Math.max(safe.top, Math.round(BAR_HEIGHT_DP * density));
                    area.right = safe.right;
                    area.bottom = safe.bottom;
                }
            } else {
                DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
                area.width = metrics.widthPixels;
                area.height = metrics.heightPixels;
            }
            return area.width > 0 && area.height > 0 ? area : null;
        } catch (Exception ex) {
            return null;
        }
    }
}
