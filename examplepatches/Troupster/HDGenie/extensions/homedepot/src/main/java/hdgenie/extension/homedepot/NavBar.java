package hdgenie.extension.homedepot;

import android.util.Log;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Removes tabs from the app's bottom bar.
 *
 * The app's classes are matched by name, so nothing here is compiled against the app.
 */
@SuppressWarnings("unused")
public final class NavBar {
    private static final String TAG = "HDGenie";

    /** Destinations of the tabs that are removed: Shop, the account tab (Pro Xtra) and Store Mode. */
    private static final String[] REMOVED = {"$Shop", "$Account", "$StoreMode"};

    private static boolean logged;

    private NavBar() {
    }

    /**
     * Injection point: every return of BottomNavConfig.getBottomNavItems.
     *
     * @param items the tabs, as BottomNavItem objects
     * @return the tabs without the removed ones, or the list unchanged when that would leave none
     */
    public static List<Object> keepTabs(List<Object> items) {
        try {
            if (items == null) return null;
            List<Object> kept = new ArrayList<>(items.size());
            for (Object item : items) {
                if (!isRemoved(item)) kept.add(item);
            }
            return kept.isEmpty() ? items : kept;
        } catch (Throwable t) {
            if (!logged) {
                logged = true;
                Log.w(TAG, "Could not filter the bottom bar", t);
            }
            return items;
        }
    }

    private static boolean isRemoved(Object item) throws Exception {
        if (item == null) return false;
        Method getDestination = item.getClass().getMethod("getDestination");
        Object destination = getDestination.invoke(item);
        if (destination == null) return false;
        String name = destination.getClass().getName();
        for (String suffix : REMOVED) {
            if (name.endsWith(suffix)) return true;
        }
        return false;
    }
}
