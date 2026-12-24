package semicoloncolonel.mobilestream.extension.walmart;

import android.util.Log;
import android.view.View;
import android.view.ViewParent;

/**
 * Collapses the deals banner on a Walmart deals list.
 *
 * Adapted from Mlkem's Walmart Canada patches (GPL-3.0), ChecklistTools.hidePromotionHolder:
 * https://github.com/Mlkem/Morphe/blob/f12eeb8/extensions/canada/src/main/java/app/canada/walmart/ChecklistTools.java
 * Changed for Walmart US: the banner is found through its own view binding,
 * which both the list row and the empty-list message use.
 */
@SuppressWarnings("unused")
public final class ListDealsBanner {
    private static final String TAG = "MSP-Walmart";

    private ListDealsBanner() {
    }

    /**
     * Injection point: the start of ListsDealsBottomBannerBinding.bind. For the
     * list row, [view] is the banner itself. For the empty-list message, it is
     * the whole message, so only the banner inside it is collapsed: the parent
     * of the banner's background container is the banner's own root in both cases.
     */
    public static void hide(View view) {
        try {
            View container = WalmartViews.byName(view, "list_deals_bottom_banner_background_container");
            if (container == null) return;
            ViewParent banner = container.getParent();
            WalmartViews.collapse(banner instanceof View ? (View) banner : container);
        } catch (Throwable t) {
            Log.w(TAG, "could not hide the list deals banner: " + t);
        }
    }
}
