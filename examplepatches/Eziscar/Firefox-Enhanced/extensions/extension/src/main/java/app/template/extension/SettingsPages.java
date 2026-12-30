package app.template.extension;

import android.view.View;
import android.view.ViewTreeObserver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.WeakHashMap;

/**
 * "Address bar" and "Navigation" pages. Each is Firefox's own Customize screen opened again,
 * showing only its groups, so that Firefox's code for those settings keeps working.
 */
public final class SettingsPages {
    private SettingsPages() {}

    private static final List<String> ADDRESS = Arrays.asList(
            "pref_key_customization_category_toolbar", "fxmods_cat_tabstrip",
            "pref_key_tab_strip_location", "fxmods_cat_address");
    private static final List<String> NAVIGATION = Arrays.asList(
            "pref_key_customization_category_toolbar_layout",
            "pref_key_customization_category_toolbar_shortcut",
            "fxmods_cat_nav", "fxmods_cat_gestures");

    private static String pending = "";
    private static final WeakHashMap<Object, String> PAGES = new WeakHashMap<>();

    /** True if the tapped row opens one of the two pages. */
    public static boolean click(Object fragment, Object preference) {
        Object key = Reflect.call(preference, "getKey");
        if (!"fxmods_page_address".equals(key) && !"fxmods_page_nav".equals(key)) return false;
        pending = "fxmods_page_nav".equals(key) ? "Navigation" : "Address bar";
        return true;
    }

    public static void attach(Object fragment, View view) {
        if (!PAGES.containsKey(fragment)) {
            PAGES.put(fragment, pending);
            // These two open without Firefox's own slide, so move them in here.
            if (!pending.isEmpty()) Motion.enter(view);
            pending = "";
        }
        // Firefox fills this screen in over time, and shows groups again as settings change.
        // The listener sits on the whole window, so take it off when this screen goes.
        ViewTreeObserver.OnPreDrawListener watch = () -> !hide(fragment);
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.getViewTreeObserver().addOnPreDrawListener(watch);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(watch);
            }
        });
        if (view.isAttachedToWindow()) view.getViewTreeObserver().addOnPreDrawListener(watch);
    }

    public static String title(Object fragment, String usual) {
        String page = PAGES.get(fragment);
        return page == null || page.isEmpty() ? usual : page;
    }

    /** Hides what belongs on another page. True if anything changed. */
    private static boolean hide(Object fragment) {
        String page = PAGES.get(fragment);
        Object screen = screen(fragment);
        if (page == null || screen == null) return false;
        boolean changed = false;
        for (Object row : children(screen)) {
            String key = String.valueOf(Reflect.call(row, "getKey"));
            boolean wanted = page.isEmpty()
                    ? !ADDRESS.contains(key) && !NAVIGATION.contains(key)
                    : (page.equals("Navigation") ? NAVIGATION : ADDRESS).contains(key);
            if (wanted || !Boolean.TRUE.equals(Reflect.call(row, "isVisible"))) continue;
            try {
                row.getClass().getMethod("setVisible", boolean.class).invoke(row, false);
                changed = true;
            } catch (Exception ignored) {
                // The group then stays visible.
            }
        }
        return changed;
    }

    private static Object screen(Object fragment) {
        String type = "androidx.preference.PreferenceScreen";
        Object screen = Reflect.field(fragment, type);
        if (screen != null) return screen;
        // Otherwise it is held by the preference manager, whose class name is shortened.
        for (Class<?> c = fragment.getClass(); c != null; c = c.getSuperclass()) {
            for (java.lang.reflect.Field field : c.getDeclaredFields()) {
                if (!field.getType().getName().startsWith("androidx.preference.")) continue;
                try {
                    field.setAccessible(true);
                    Object manager = field.get(fragment);
                    Object found = manager == null ? null : Reflect.field(manager, type);
                    if (found != null) return found;
                } catch (Exception ignored) {
                    // Try the next field.
                }
            }
        }
        return null;
    }

    private static List<?> children(Object screen) {
        Object list = Reflect.field(screen, "java.util.ArrayList");
        return list == null ? new ArrayList<>() : new ArrayList<>((List<?>) list);
    }
}
