/*
 * Original work by semicoloncolonel (https://github.com/semicoloncolonel):
 * finding that Disney+ caps phones at 720p by the device class at sign-in,
 * signing in as an Android TV while the app stays a phone, the phone
 * navigation rebuild, and the offline license fallback.
 * If you port or adapt this patch, please credit semicoloncolonel.
 */
package semicoloncolonel.mobilestream.extension.disney.misc;

import android.util.Log;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Keeps the phone navigation bar if Disney+ sends the TV one to a phone that
 * "Force highest quality" signs in as an Android TV. A fallback: the server sent
 * the phone bar in testing.
 *
 * Disney's explore API picks the navigation from the device class of the
 * sign-in. A TV sign-in gets a flat bar: Search, Home, Live, Watchlist,
 * Movies, Series, Originals, Settings. A phone gets Home (with Movies, Series,
 * and Originals as chips under it), Live, Verts, Search, Settings. This moves
 * the TV items into the phone layout before the app builds its menu. Items are
 * matched by their deeplink ID, which does not change with the language.
 */
@SuppressWarnings("unused")
public final class DisneyPhoneNav {
    private static final String TAG = "MSP-DISNEY";
    private static final Pattern KEY = Pattern.compile("(?:deeplinkId|slug)=([A-Za-z0-9_-]+)");

    private DisneyPhoneNav() {
    }

    /** Children of GlobalNav, reordered into the phone layout. */
    public static List<Object> reshape(List<Object> children) {
        if (children == null) {
            return null;
        }
        try {
            Object home = null;
            Object search = null;
            Object settings = null;
            List<Object> moved = new ArrayList<>();
            List<Object> rest = new ArrayList<>();
            for (Object child : children) {
                String type = child == null ? "" : child.getClass().getSimpleName();
                String key = "SubNav".equals(type) ? "" : key(child);
                if (home == null && "SubNav".equals(type)) {
                    home = child;
                } else if ("movies".equals(key) || "series".equals(key) || "originals".equals(key)) {
                    moved.add(child);
                } else if ("watchlist".equals(key)) {
                    // The phone app opens the watchlist from the profile menu.
                } else if ("search-view".equals(key)) {
                    search = child;
                } else if ("settings".equals(key)) {
                    settings = child;
                } else {
                    rest.add(child);
                }
            }
            // Not the TV layout, or no Home to put the items under: leave it.
            if (home == null || moved.isEmpty() || !addChildren(home, moved)) {
                return children;
            }
            List<Object> result = new ArrayList<>();
            result.add(home);
            result.addAll(rest);
            if (search != null) {
                result.add(search);
            }
            if (settings != null) {
                result.add(settings);
            }
            Log.i(TAG, "phone navigation: " + result.size() + " items");
            return result;
        } catch (Throwable t) {
            Log.w(TAG, "navigation reshape failed: " + t);
            return children;
        }
    }

    /** The deeplink ID or system slug of a nav item's action. */
    private static String key(Object item) {
        String text = String.valueOf(item);
        int action = text.indexOf("action=");
        if (action < 0) {
            return "";
        }
        Matcher matcher = KEY.matcher(text);
        return matcher.find(action) ? matcher.group(1) : "";
    }

    /** Appends items to the SubNav's children list (its only List field). */
    @SuppressWarnings("unchecked")
    private static boolean addChildren(Object subNav, List<Object> items) throws Exception {
        for (Field field : subNav.getClass().getDeclaredFields()) {
            if (field.getType() != List.class) {
                continue;
            }
            field.setAccessible(true);
            Object current = field.get(subNav);
            List<Object> merged = new ArrayList<>();
            if (current instanceof List) {
                merged.addAll((List<Object>) current);
            }
            merged.addAll(items);
            field.set(subNav, merged);
            return true;
        }
        return false;
    }
}
