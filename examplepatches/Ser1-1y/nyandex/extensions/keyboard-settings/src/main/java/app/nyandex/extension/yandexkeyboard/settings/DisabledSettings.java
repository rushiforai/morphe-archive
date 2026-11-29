/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexkeyboard.settings;

import android.app.Application;
import android.content.Context;
import android.content.res.Resources;
import android.widget.Toast;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Settings of features that a patch switched off. The patch fills {@link #titleNames()} and
 * {@link #routeNames()} with the string resource names of the disabled rows and the blocked screens,
 * and makes the keyboard's settings rows ask {@link #isDisabledTitle(String)} before they are drawn.
 */
@SuppressWarnings("unused")
public final class DisabledSettings {
    private static final String MESSAGE = "Отключено патчем";

    /**
     * Whether the settings row being composed right now is disabled. Set by the patched row at its
     * entry and read a few instructions later, on the UI thread, when it builds its root modifier.
     */
    public static boolean lastDisabled;

    private static volatile Set<String> titles;
    private static volatile Set<String> routes;

    private DisabledSettings() {
    }

    /** Replaced by the patch: comma-separated string resource names of disabled setting titles. */
    private static String titleNames() {
        return "";
    }

    /** Replaced by the patch: comma-separated navigation routes of disabled screens. */
    private static String routeNames() {
        return "";
    }

    public static boolean isDisabledTitle(String title) {
        if (title == null) return false;
        Set<String> set = titles;
        if (set == null) {
            set = resolveTitles();
            titles = set;
        }
        return set.contains(title);
    }

    public static boolean isBlockedRoute(String route) {
        if (route == null) return false;
        Set<String> set = routes;
        if (set == null) {
            set = new HashSet<>(Arrays.asList(routeNames().split(",")));
            set.remove("");
            routes = set;
        }
        for (String blocked : set) {
            if (route.equals(blocked) || route.startsWith(blocked + "/") || route.startsWith(blocked + "?")) {
                return true;
            }
        }
        return false;
    }

    public static void toast() {
        Context context = context();
        if (context != null) Toast.makeText(context, MESSAGE, Toast.LENGTH_SHORT).show();
    }

    /** A click callback that only shows the toast. The patch adds the app's callback interfaces. */
    public static Object callback() {
        return new Callback();
    }

    private static Set<String> resolveTitles() {
        Set<String> set = new HashSet<>();
        Context context = context();
        if (context == null) return set;
        Resources resources = context.getResources();
        for (String name : titleNames().split(",")) {
            if (name.isEmpty()) continue;
            int id = resources.getIdentifier(name, "string", context.getPackageName());
            if (id != 0) set.add(resources.getString(id));
        }
        return set;
    }

    private static Context context() {
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            return (Application) application;
        } catch (Exception e) {
            return null;
        }
    }

    /** {@code invoke()} for actions and {@code invoke(Object)} for switches. */
    public static final class Callback {
        public Object invoke() {
            toast();
            return null;
        }

        public Object invoke(Object value) {
            toast();
            return null;
        }
    }
}
