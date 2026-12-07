package hdgenie.extension.homedepot;

import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Reorders the components of The Home Depot's item page.
 *
 * The app's classes are matched by name, so nothing here is compiled against the app.
 */
@SuppressWarnings("unused")
public final class ItemPage {
    private static final String TAG = "HDGenie";

    /** The "Product Details" card: Internet #, Model # and Store SKU #. */
    private static final String PRODUCT_DETAILS =
            "com.thehomedepot.kmpgraphql.api.model.SDUIComponent$ProductDetails";

    /** The grey placeholder drawn for each section while the page loads. */
    private static final String LOADING_SHIMMER =
            "com.thehomedepot.kmpgraphql.api.model.SDUIComponent$PipLoadingShimmer";

    private static volatile Class<?> detailsClass;
    private static boolean logged;

    private ItemPage() {
    }

    /**
     * Injection point: start of the SDUIComponent.Page constructor.
     *
     * @param children the page's components, in the order they are drawn
     * @return the same components with the Product Details card first, or the list unchanged
     *         when it has no such card or the card is already first
     */
    public static List<Object> detailsFirst(List<Object> children) {
        try {
            if (children == null) return null;
            int size = children.size();
            int at = -1;
            for (int i = 0; i < size; i++) {
                if (isDetails(children.get(i))) {
                    at = i;
                    break;
                }
            }
            if (at <= 0) return children;

            // The app's list may be read-only, so a new one is built.
            List<Object> reordered = new ArrayList<>(size);
            reordered.add(children.get(at));
            for (int i = 0; i < size; i++) {
                if (i != at) reordered.add(children.get(i));
            }
            return reordered;
        } catch (Throwable t) {
            if (!logged) {
                logged = true;
                Log.w(TAG, "Item page left in its original order", t);
            }
            return children;
        }
    }

    private static boolean isDetails(Object component) {
        if (component == null) return false;
        Class<?> type = component.getClass();
        if (type == detailsClass) return true;
        String name = type.getName();
        if (PRODUCT_DETAILS.equals(name)) {
            detailsClass = type;
            return true;
        }
        // The card's placeholder moves too, so the page does not jump when it finishes loading.
        return LOADING_SHIMMER.equals(name) && component.toString().contains("PRODUCT_DETAILS");
    }
}
