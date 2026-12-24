package semicoloncolonel.mobilestream.extension.walmart;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

/**
 * The Hide the Shop tab option of Shopping list tools.
 *
 * Adapted from R2bEEaton's walmart-morphe, WalmartRemoveShop (GPL-3.0):
 * https://github.com/R2bEEaton/walmart-morphe/blob/25ea2dd/extensions/extension/src/main/java/app/template/extension/extension/WalmartRemoveShop.java
 * Changed: the tab stays in Walmart's tab map and only its button is hidden,
 * so links into Shop still open, and the tab enum is found by name.
 */
@SuppressWarnings("unused")
public final class ShopTab {
    private static final String TAG = "MSP-Walmart";

    private ShopTab() {
    }

    /**
     * Injection point: the end of the bottom bar setup, which takes the
     * RootActivity first. Hides the Shop button. The bar spaces the remaining
     * buttons evenly, so no gap is left.
     */
    public static void hideButton(Activity activity) {
        try {
            View bar = WalmartViews.byName(activity.getWindow().getDecorView(),
                    "living_design_bottom_navigation_view");
            int shop = WalmartViews.id(activity, "navigation_tab_1");
            if (bar == null || shop == 0) return;
            Menu menu = (Menu) bar.getClass().getMethod("getMenu").invoke(bar);
            MenuItem item = menu == null ? null : menu.findItem(shop);
            if (item != null) item.setVisible(false);
        } catch (Throwable t) {
            Log.w(TAG, "could not hide the Shop tab: " + t);
        }
    }

    /** Whether the current call to the first-tab method was given a tab to open. */
    private static volatile boolean tabRequested;

    /**
     * Injection point: the start of the RootActivity method that picks the first
     * tab, (Bundle, String). The method reuses its parameter registers, so the
     * tab a link asks for is noted here, before it is overwritten.
     */
    public static void noteRequest(String requested) {
        tabRequested = requested != null;
    }

    /**
     * Injection point: every return of the same method. When the app would open
     * on Shop, it opens on My Items instead. A tab that a link asks for is kept.
     * The tab enum's names are minified, so each tab is known by the button ID
     * it holds.
     */
    public static Object startTab(Object tab) {
        try {
            if (tabRequested || !(tab instanceof Enum)) return tab;
            Context app = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            int shop = WalmartViews.id(app, "navigation_tab_1");
            int myItems = WalmartViews.id(app, "navigation_tab_2");
            if (shop == 0 || myItems == 0 || !holds(tab, shop)) return tab;
            for (Object other : ((Enum<?>) tab).getDeclaringClass().getEnumConstants()) {
                if (holds(other, myItems)) return other;
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not change the first tab: " + t);
        }
        return tab;
    }

    /** Whether one of [tab]'s int fields is [id]. */
    private static boolean holds(Object tab, int id) throws IllegalAccessException {
        for (java.lang.reflect.Field field : tab.getClass().getDeclaredFields()) {
            if (field.getType() != int.class || java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            if (field.getInt(tab) == id) return true;
        }
        return false;
    }
}
