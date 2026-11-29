package semicoloncolonel.mobilestream.extension.cbsnews;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

/**
 * Collapses CBS News's sticky banner and the space it reserves. The banner
 * sits in a fixed-height box, sticky_banner_layout, inside each screen's
 * layout, so with no ad loaded the box leaves an empty band above the bottom
 * navigation. The whole sticky_banner_layout is found through the activity and
 * hidden, for every copy a screen holds. startAdRequest runs before the screen
 * is attached to the window, so the hide is also posted to run again after the
 * next layout pass, when the box is in the view tree.
 */
@SuppressWarnings("unused")
public final class StickyBannerHider {
    private static final String TAG = "MSP-CBSNews";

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
        // hide again after the next layout pass, and once more shortly after.
        root.post(() -> hideAll(root, layoutId));
        root.postDelayed(() -> hideAll(root, layoutId), 400);
    }

    private static void hideAll(View view, int layoutId) {
        if (view == null) return;
        if (view.getId() == layoutId) {
            if (view.getVisibility() != View.GONE) view.setVisibility(View.GONE);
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
