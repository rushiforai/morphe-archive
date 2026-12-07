package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G7. The main screen's bottom bar (Material's BottomNavigationView) shows a label under each
 * tab and a Create button. While the switch is on, the chosen parts go after each layout: the labels
 * (the bar's own "unlabeled" mode), the Create button, or both. What ViolaTV changed is remembered, and once a part is
 * unticked, the switch is off or the feature fails, the next look puts back each change still in place: the bar's
 * label mode, the Create tab of its menu, and Create's own button (see NamedViews). The bar lives as long as the main
 * screen, so without this they stayed as ViolaTV left them until the app restarted (Q2b, 2026-12-01). Screens call in
 * on the main thread only.
 */
public final class NavBar {
    private static final int FEATURE = Features.INTERFACE_NAV_BAR;
    /** Material's mode for a bar without labels. */
    static final int UNLABELED = 2;
    /** Create's own button beside the bar, by its resource name. */
    static final NamedViews CREATE_BUTTON = new NamedViews("custom_create_bottom_nav_button");
    /** The bars ViolaTV unlabeled, with the mode each had. */
    private static final Map<View, Integer> UNLABELED_BARS = new WeakHashMap<>();
    /** The Create tabs ViolaTV hid. */
    private static final Map<MenuItem, Boolean> HIDDEN_TABS = new WeakHashMap<>();

    private NavBar() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, NavBar::tidy);
    }

    static void tidy(Activity activity, View decor) {
        try {
            boolean on = on();
            boolean labels = on && Settings.checked(Features.CHECK_INTERFACE_NAV_BAR_LABELS);
            boolean create = on && Settings.checked(Features.CHECK_INTERFACE_NAV_BAR_CREATE);
            if (!labels) relabel();
            if (!create) showTabs();
            CREATE_BUTTON.look(activity, decor, create);
            if (!labels && !create) return;
            View bar = barIn(decor);
            if (bar == null) return;
            if (labels) unlabel(bar);
            if (create) {
                int item = id(activity, "viewer_bottom_nav_create_placeholder");
                Menu menu = menuOf(bar);
                MenuItem tab = menu == null || item == 0 ? null : menu.findItem(item);
                if (tab != null && tab.isVisible()) {
                    HIDDEN_TABS.put(tab, Boolean.TRUE);
                    tab.setVisible(false);
                }
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            relabel();
            showTabs();
            CREATE_BUTTON.putBack();
        }
    }

    /** The bottom bar in [view], found by its class name (Material keeps it), or null; none in what is gone. */
    static View barIn(View view) {
        if (view.getVisibility() == View.GONE) return null;
        if (view.getClass().getName().endsWith("BottomNavigationView")) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = barIn(group.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    /** Material's public setLabelVisibilityMode, on a superclass R8 renamed; remembers the mode the bar had. */
    static void unlabel(View bar) throws ReflectiveOperationException {
        int mode = (Integer) bar.getClass().getMethod("getLabelVisibilityMode").invoke(bar);
        if (mode == UNLABELED) return;
        UNLABELED_BARS.put(bar, mode);
        bar.getClass().getMethod("setLabelVisibilityMode", int.class).invoke(bar, UNLABELED);
    }

    /** Gives each bar ViolaTV unlabeled, still unlabeled, the mode it had; a bar that throws is let go. */
    static void relabel() {
        if (UNLABELED_BARS.isEmpty()) return;
        for (Iterator<Map.Entry<View, Integer>> bars = UNLABELED_BARS.entrySet().iterator(); bars.hasNext(); ) {
            Map.Entry<View, Integer> entry = bars.next();
            View bar = entry.getKey();
            try {
                if ((Integer) bar.getClass().getMethod("getLabelVisibilityMode").invoke(bar) == UNLABELED) {
                    bar.getClass().getMethod("setLabelVisibilityMode", int.class).invoke(bar, entry.getValue());
                }
            } catch (Throwable ignored) {
                // A bar that throws is one ViolaTV can no longer reach.
            } finally {
                bars.remove();
            }
        }
    }

    /** Shows each Create tab ViolaTV hid that is still hidden; a tab that throws is let go. */
    static void showTabs() {
        if (HIDDEN_TABS.isEmpty()) return;
        for (Iterator<MenuItem> tabs = HIDDEN_TABS.keySet().iterator(); tabs.hasNext(); ) {
            MenuItem tab = tabs.next();
            try {
                if (!tab.isVisible()) tab.setVisible(true);
            } catch (Throwable ignored) {
                // A tab that throws is one ViolaTV can no longer reach.
            } finally {
                tabs.remove();
            }
        }
    }

    static Menu menuOf(View bar) throws ReflectiveOperationException {
        return (Menu) bar.getClass().getMethod("getMenu").invoke(bar);
    }

    static int id(Activity activity, String name) {
        return activity.getResources().getIdentifier(name, "id", activity.getPackageName());
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
