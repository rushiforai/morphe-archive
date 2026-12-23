package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/**
 * Centralized lifecycle helper for decorView overlays tagged with "f4t_*" and transient popups.
 * Ensures back-press dismissal and teardown cleanup across Activity/page transitions.
 */
final class HarpyOverlays {

    private static final String TAG_PREFIX = "f4t_";
    private static final String POST_DIALOG_TAG = "f4t_post_tweet_dialog";
    private static final String TOAST_TAG = "f4t_toast";

    /**
     * Root overlay container allowing HarpyDialog / HarpyBottomSheet / HarpyToast to participate
     * cleanly in Back-key interception and page teardown.
     */
    static final class OverlayFrame extends FrameLayout {
        boolean cancelable = true;
        boolean isToast;
        Runnable dismissAction;

        OverlayFrame(Context context) {
            super(context);
        }
    }

    private HarpyOverlays() { }

    /** Dismisses the active popup menu or topmost f4t_* decor overlay, if any. */
    static boolean dismissTop(Activity activity) {
        if (HarpyMenu.dismissActive() || RetweetPopup.dismissActive()) {
            return true;
        }
        if (activity == null || activity.getWindow() == null) return false;
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return false;
            ViewGroup group = (ViewGroup) decor;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View child = group.getChildAt(i);
                Object tag = child.getTag();
                if (child instanceof OverlayFrame) {
                    OverlayFrame frame = (OverlayFrame) child;
                    if (frame.isToast) continue;
                    if (!frame.cancelable) return true;
                    if (frame.dismissAction != null) {
                        frame.dismissAction.run();
                    } else {
                        group.removeView(child);
                    }
                    return true;
                }
                if (tag instanceof String && ((String) tag).startsWith(TAG_PREFIX)) {
                    if (TOAST_TAG.equals(tag)) continue;
                    if (POST_DIALOG_TAG.equals(tag)) {
                        // Posting in progress: keep dialog on screen and swallow back press.
                        return true;
                    }
                    group.removeView(child);
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** Removes all f4t_* decor overlays and active popups during page switch or teardown. */
    static void dismissAll(Activity activity, boolean includePostDialog) {
        HarpyMenu.dismissActive();
        RetweetPopup.dismissActive();
        if (activity == null || activity.getWindow() == null) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup group = (ViewGroup) decor;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View child = group.getChildAt(i);
                Object tag = child.getTag();
                if (child instanceof OverlayFrame) {
                    OverlayFrame frame = (OverlayFrame) child;
                    if (!includePostDialog && !frame.cancelable) continue;
                    group.removeViewAt(i);
                    continue;
                }
                if (tag instanceof String && ((String) tag).startsWith(TAG_PREFIX)) {
                    if (!includePostDialog && POST_DIALOG_TAG.equals(tag)) {
                        continue;
                    }
                    group.removeViewAt(i);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Removes a specific tagged overlay if still attached to the activity decorView. */
    static void dismissByTag(Activity activity, String tag) {
        if (activity == null || tag == null || activity.getWindow() == null) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup group = (ViewGroup) decor;
            View existing = group.findViewWithTag(tag);
            if (existing != null) {
                group.removeView(existing);
            }
        } catch (Throwable ignored) {
        }
    }
}
