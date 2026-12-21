package app.southstar21.extension.youtubemusic.home;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Hide Home background: Home's top is plain black instead of the colored picture YouTube Music
 * puts behind the top bar and the chips (taken from your recommendations, under a dark fade).
 * <p>
 * It's one view, background_image_container, which YouTube Music shows on Home only. It's
 * hidden after each layout pass, as YouTube Music shows it again when Home is built again.
 */
@SuppressWarnings("unused")
public final class HomeBackgroundPatch {
    private static WeakReference<Activity> installedOn = new WeakReference<>(null);
    private static boolean layoutPending = true;
    private static int backgroundId;
    /** The views this hid and the visibility each had. */
    private static final Map<View, Integer> hidden = new WeakHashMap<>();

    private HomeBackgroundPatch() {
    }

    /** The patch makes this return true. */
    public static boolean isIncluded() {
        return false;
    }

    /** Called by YouTubeMusicHooks whenever the main activity gains or loses focus. */
    public static void onMainActivityReady(Activity activity) {
        try {
            if (installedOn.get() == activity) return;
            installedOn = new WeakReference<>(activity);
            backgroundId = Res.id(activity, "background_image_container");
            if (backgroundId == 0) return;
            ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
            observer.addOnGlobalLayoutListener(() -> layoutPending = true);
            // Before the frame is drawn, so the picture never flashes up for a frame. Without a
            // layout only the copies already hidden are looked at: YouTube Music can show one
            // again without one (from invisible, nothing needs laying out).
            observer.addOnPreDrawListener(() -> {
                if (layoutPending) {
                    layoutPending = false;
                    apply(activity);
                } else {
                    hideAgain();
                }
                return true;
            });
            apply(activity);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Hide Home background", t);
        }
    }

    /** The setting changed: hides the picture, or shows it again. */
    public static void refresh() {
        Activity activity = installedOn.get();
        if (activity == null || !isIncluded()) return;
        if (Settings.hideHomeBackground()) {
            apply(activity);
            return;
        }
        for (Map.Entry<View, Integer> entry : hidden.entrySet()) {
            View view = entry.getKey();
            if (view != null && view.getVisibility() == View.INVISIBLE) view.setVisibility(entry.getValue());
        }
        hidden.clear();
    }

    private static void apply(Activity activity) {
        try {
            if (!isIncluded() || !Settings.hideHomeBackground()) return;
            hideAll(activity.getWindow().getDecorView());
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Hide Home background", t);
        }
    }

    /** The copies this hid that YouTube Music showed again. */
    private static void hideAgain() {
        try {
            if (hidden.isEmpty() || !isIncluded() || !Settings.hideHomeBackground()) return;
            for (View view : hidden.keySet()) {
                if (view != null && view.getVisibility() == View.VISIBLE) view.setVisibility(View.INVISIBLE);
            }
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Hide Home background", t);
        }
    }

    /** Every copy (each Home page built keeps its own); lists are skipped, it's never in one. */
    private static void hideAll(View view) {
        if (view.getId() == backgroundId) {
            int visibility = view.getVisibility();
            if (visibility == View.VISIBLE) {
                hidden.put(view, visibility);
                // Invisible, not gone: the page below is laid out against it.
                view.setVisibility(View.INVISIBLE);
            }
            return;
        }
        if (view instanceof ViewGroup && !view.getClass().getName().endsWith("RecyclerView")) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) hideAll(group.getChildAt(i));
        }
    }
}
