package semicoloncolonel.mobilestream.extension.cbsnews;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Collapses CBS News's sticky banner and the space it reserves. The banner
 * sits in a fixed-height box, sticky_banner_layout, inside each screen's
 * layout, so with no ad loaded the box leaves an empty band above the bottom
 * navigation. The whole sticky_banner_layout is found through the activity and
 * hidden, for every copy a screen holds.
 *
 * startAdRequest runs before the screen is attached to the window, and the
 * section tabs (World, Politics, and so on) attach their own copy of the box
 * later, without a new ad request. So the first call also listens to the
 * activity's layout passes and hides any copy that appears afterward.
 */
@SuppressWarnings("unused")
public final class StickyBannerHider {
    private static final String TAG = "MSP-CBSNews";

    /** Decor views that already have the layout listener. */
    private static final Map<View, Boolean> LISTENING =
            Collections.synchronizedMap(new WeakHashMap<>());

    private StickyBannerHider() {
    }

    /** Injection point: StickyBannerAds.startAdRequest, with its activity and banner view. */
    public static void hide(Activity activity, View banner) {
        if (banner != null) banner.setVisibility(View.GONE);
        if (activity == null || activity.getWindow() == null) return;
        final View root = activity.getWindow().getDecorView();
        final int layoutId = activity.getResources().getIdentifier(
                "sticky_banner_layout", "id", activity.getPackageName());
        if (root == null || layoutId == 0) return;
        Log.i(TAG, "sticky banner hide requested");
        hideAll(root, layoutId);
        // The screen is often not attached yet when startAdRequest runs, so
        // hide again after the next layout pass, and add the listener once the
        // decor view is attached (a listener added before that can be dropped).
        root.post(() -> {
            hideAll(root, layoutId);
            listen(root, layoutId);
        });
        root.postDelayed(() -> {
            hideAll(root, layoutId);
            listen(root, layoutId);
        }, 400);
    }

    private static void listen(final View root, final int layoutId) {
        if (!root.isAttachedToWindow() || LISTENING.containsKey(root)) return;
        LISTENING.put(root, Boolean.TRUE);
        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> hideAll(root, layoutId));
    }

    private static void hideAll(View view, int layoutId) {
        if (view == null || view.getVisibility() == View.GONE) return;
        if (view.getId() == layoutId) {
            view.setVisibility(View.GONE);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                hideAll(group.getChildAt(i), layoutId);
            }
        }
    }
}
