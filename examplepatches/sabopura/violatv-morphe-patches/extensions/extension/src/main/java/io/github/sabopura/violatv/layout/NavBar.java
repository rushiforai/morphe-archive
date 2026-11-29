package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Method;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G7. The main screen's bottom bar (Material's BottomNavigationView) shows a label under each
 * tab and a Create button. While the switch is on, the chosen parts go after each layout: the labels
 * (the bar's own "unlabeled" mode), the Create button, or both.
 */
public final class NavBar {
    private static final int FEATURE = Features.INTERFACE_NAV_BAR;
    /** Material's mode for a bar without labels. */
    static final int UNLABELED = 2;

    private NavBar() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, NavBar::tidy);
    }

    static void tidy(Activity activity, View decor) {
        try {
            if (!on()) return;
            View bar = barIn(decor);
            if (bar == null) return;
            if (Settings.checked(Features.CHECK_INTERFACE_NAV_BAR_LABELS)) unlabel(bar);
            if (Settings.checked(Features.CHECK_INTERFACE_NAV_BAR_CREATE)) {
                int item = id(activity, "viewer_bottom_nav_create_placeholder");
                Menu menu = menuOf(bar);
                MenuItem create = menu == null || item == 0 ? null : menu.findItem(item);
                if (create != null && create.isVisible()) create.setVisible(false);
                int button = id(activity, "custom_create_bottom_nav_button");
                View custom = button == 0 ? null : decor.findViewById(button);
                if (custom != null && custom.getVisibility() != View.GONE) custom.setVisibility(View.GONE);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The bottom bar in [view], found by its class name (Material keeps it), or null. */
    static View barIn(View view) {
        if (view.getClass().getName().endsWith("BottomNavigationView")) return view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = barIn(group.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    /** Material's public setLabelVisibilityMode, on a superclass R8 renamed. */
    static void unlabel(View bar) throws ReflectiveOperationException {
        Method mode = bar.getClass().getMethod("getLabelVisibilityMode");
        if ((Integer) mode.invoke(bar) != UNLABELED) bar.getClass().getMethod("setLabelVisibilityMode", int.class).invoke(bar, UNLABELED);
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
