package app.template.extension;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import android.content.res.Configuration;
import android.graphics.Color;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;

import java.util.WeakHashMap;

/** Transparent system bars across the app. Only image-led redesigned pages use the top inset as artwork space. */
public final class TransparentStatusBar {
    private static boolean installed;
    private static final WeakHashMap<Activity, Boolean> observed = new WeakHashMap<>();
    private static final WeakHashMap<Window, Boolean> gestureLayout = new WeakHashMap<>();
    private TransparentStatusBar() {}

    public static void install(Application application) {
        try {
            CrashLog.install(application);
            if (installed) return;
            installed = true;
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle state) { CrashLog.install(application); prepare(a); }
                @Override public void onActivityResumed(Activity a) { CrashLog.install(application); prepare(a); }
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {}
                @Override public void onActivityDestroyed(Activity a) { observed.remove(a); }
            });
        } catch (Throwable ignored) {}
    }

    private static void prepare(final Activity activity) {
        try {
            final Window window = activity.getWindow();
            if (window == null) return;
            final View decor = window.getDecorView();
            final String name = activity.getClass().getName();
            // Preserve native immersive modes and SDK/external activity layout behavior.
            final boolean layout = name.startsWith("com.shabakaty.cinemana.")
                    && !name.endsWith("VideoPlayerActivity") && !name.endsWith("SplashActivity");
            applyWindow(window, decor, layout);
            FloatingNavigation.install(activity);
            if (observed.put(activity, Boolean.TRUE) != null) return;
            decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                View content;
                int baseTop, addedTop, baseBottom, addedBottom;
                @Override public boolean onPreDraw() {
                    try {
                        applyWindow(window, decor, layout);
                        if (!layout) return true;
                        View next = activity.findViewById(android.R.id.content);
                        if (next == null) return true;
                        if (next != content) {
                            content = next; baseTop = content.getPaddingTop(); addedTop = 0;
                            baseBottom = content.getPaddingBottom(); addedBottom = 0;
                        } else if (content.getPaddingTop() != baseTop + addedTop) {
                            // Preserve padding changes made by the app itself.
                            baseTop = content.getPaddingTop(); addedTop = 0;
                        }
                        if (content.getPaddingBottom() != baseBottom + addedBottom) {
                            baseBottom = content.getPaddingBottom(); addedBottom = 0;
                        }
                        int inset = statusInset(activity, decor);
                        int[] xy = new int[2];
                        content.getLocationOnScreen(xy);
                        int safe = Math.max(0, inset - Math.max(0, xy[1]) - baseTop);
                        if (edgeArtwork(activity, content)) safe = 0;
                        int wanted = baseTop + safe;
                        int bottom = Boolean.TRUE.equals(gestureLayout.get(window))
                            && !FloatingNavigation.hasFloatingCapsule(content)
                            ? Math.max(0, navigationOverlap(content) - baseBottom) : 0;
                        int wantBottom = baseBottom + bottom;
                        if (content.getPaddingTop() != wanted || content.getPaddingBottom() != wantBottom) {
                            addedTop = safe; addedBottom = bottom;
                            content.setPadding(content.getPaddingLeft(), wanted,
                                    content.getPaddingRight(), wantBottom);
                            return false; // re-layout once before drawing; no covered toolbar
                        }
                        addedTop = safe; addedBottom = bottom;
                    } catch (Throwable ignored) {}
                    return true;
                }
            });
        } catch (Throwable ignored) {}
    }

    static void applyWindow(Window w, View decor, boolean layout) {
        int flags = w.getAttributes().flags;
        if ((flags & WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS) != 0)
            w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        if ((flags & WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION) != 0)
            w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        if ((flags & WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS) == 0)
            w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        if (w.getStatusBarColor() != Color.TRANSPARENT) w.setStatusBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29 && w.isStatusBarContrastEnforced())
            w.setStatusBarContrastEnforced(false);
        // Clear any system tint/scrim; extend normal content in gesture mode only.
        if (w.getNavigationBarColor() != Color.TRANSPARENT)
            w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 28 && w.getNavigationBarDividerColor() != Color.TRANSPARENT)
            w.setNavigationBarDividerColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29 && w.isNavigationBarContrastEnforced())
            w.setNavigationBarContrastEnforced(false);
        if (layout) {
            int current = decor.getSystemUiVisibility();
            int wanted = current | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsets insets = decor.getRootWindowInsets();
                if (insets != null) {
                    boolean gesture = gestureBottom(insets) > 0 && !insets.isVisible(WindowInsets.Type.ime());
                    int bit = View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
                    if (gesture && (current & bit) == 0) {
                        wanted |= bit;
                        gestureLayout.put(w, Boolean.TRUE);
                    } else if (!gesture && Boolean.TRUE.equals(gestureLayout.remove(w))) {
                        wanted &= ~bit;
                    }
                }
            }
            // Preserve native icon colors and visibility; never hide the gesture handle.
            if (wanted != current) decor.setSystemUiVisibility(wanted);
        }
    }

    private static int gestureBottom(WindowInsets insets) {
        if (Build.VERSION.SDK_INT < 30 || insets == null) return 0;
        android.graphics.Insets nav = insets.getInsets(WindowInsets.Type.navigationBars());
        return nav.left == 0 && nav.right == 0 &&
            insets.getInsets(WindowInsets.Type.tappableElement()).bottom == 0 ? nav.bottom : 0;
    }

    static int navigationOverlap(View view) {
        if (Build.VERSION.SDK_INT < 30 || view == null) return 0;
        View root = view.getRootView();
        WindowInsets insets = root.getRootWindowInsets();
        int bottom = gestureBottom(insets);
        if (bottom <= 0 || insets.isVisible(WindowInsets.Type.ime()) ||
            (root.getSystemUiVisibility() & View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION) == 0) return 0;
        int[] r = new int[2], v = new int[2];
        root.getLocationOnScreen(r); view.getLocationOnScreen(v);
        return Math.max(0, Math.min(bottom, v[1] + view.getHeight() - (r[1] + root.getHeight() - bottom)));
    }

    private static int statusInset(Activity a, View decor) {
        if ((a.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) != 0
                || (decor.getSystemUiVisibility() & View.SYSTEM_UI_FLAG_FULLSCREEN) != 0) return 0;
        if (Build.VERSION.SDK_INT >= 23) {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets != null) {
                if (Build.VERSION.SDK_INT >= 30) return insets.getInsets(WindowInsets.Type.statusBars()).top;
                return insets.getSystemWindowInsetTop();
            }
        }
        int id = a.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id == 0 ? 0 : a.getResources().getDimensionPixelSize(id);
    }

    private static boolean edgeArtwork(Activity a, View content) {
        Configuration c = a.getResources().getConfiguration();
        if (c.smallestScreenWidthDp < 600) return false;
        View details = named(content, "video_info_root");
        if (details != null && details.isShown()) {
            // Only the modified landscape details page has no actionable top toolbar.
            return c.orientation == Configuration.ORIENTATION_LANDSCAPE
                    && DetailsFrame.isFlat(named(details, "root_scroll_view"));
        }
        View home = named(content, "home_fragment_root_constraints");
        if (home == null || !home.isShown()) return false;
        // Only allow artwork under the bar after the banner's native toolbar was collapsed.
        View bar = named(content, "main_app_bar");
        return bar != null && bar.getVisibility() != View.VISIBLE
                && bar.getLayoutParams() != null && bar.getLayoutParams().height == 0;
    }

    private static View named(View content, String name) {
        int id = content.getResources().getIdentifier(name, "id", content.getContext().getPackageName());
        return id == 0 ? null : content.findViewById(id);
    }
}
