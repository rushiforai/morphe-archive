/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.ref.WeakReference;

/** Restores the Stars list's Compose state when its fragment is recreated. */
public final class StarredScroll {
    private static WeakReference<Object> owner = new WeakReference<>(null);
    private static final ThreadLocal<Object> composition = new ThreadLocal<>();
    private static Object state;
    private static String route;
    private static int savedIndex;
    private static int savedOffset;
    private static boolean saved;
    private static boolean pending;
    private static final Handler main = new Handler(Looper.getMainLooper());

    private StarredScroll() {
    }

    /** Identifies the composition whose list state is read immediately after this call. */
    public static void owner(Object value) {
        composition.set(value);
    }

    /** Saves the visible position before opening a repository. */
    public static synchronized void save() {
        Object current = state;
        if (current == null) return;
        try {
            Object position = current.getClass().getField("e").get(current);
            savedIndex = value(position, "b");
            savedOffset = value(position, "c");
            saved = true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("FakhStarredScroll", "Save", error);
        }
    }

    /** Returns the same list state on recomposition and restores its position for the same Stars route. */
    public static synchronized Object restore(Object fresh) {
        Object current = composition.get();
        composition.remove();
        try {
            if (owner.get() == current && state != null) return state;
            Object fragment = fieldOfType(current, "com.github.android.starredreposandlists.StarredRepositoriesAndListsFragment");
            Object model = fragment.getClass().getMethod("A3").invoke(fragment);
            String nextRoute = fieldOfType(model,
                    "com.github.android.starredreposandlists.navigation.StarredReposAndListsRoute").toString();
            Object next = fresh;
            pending = false;
            if (saved && nextRoute.equals(route)) {
                next = fresh.getClass().getConstructor(int.class, int.class).newInstance(savedIndex, savedOffset);
                pending = true;
            }
            saved = false;
            owner = new WeakReference<>(current);
            state = next;
            route = nextRoute;
            return next;
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("FakhStarredScroll", "Restore", error);
            return fresh;
        }
    }

    /** Reapplies the position once the list has enough items after loading. */
    public static synchronized void layout(Object current, Object layout) {
        if (!pending || current != state) return;
        try {
            if (layout.getClass().getField("o").getInt(layout) <= savedIndex) return;
            pending = false;
            int index = savedIndex;
            int offset = savedOffset;
            main.post(() -> {
                synchronized (StarredScroll.class) {
                    if (current != state) return;
                    try {
                        Object position = current.getClass().getField("e").get(current);
                        position.getClass().getMethod("a", int.class, int.class).invoke(position, index, offset);
                        position.getClass().getField("e").set(position, null);
                        Object remeasure = current.getClass().getField("l").get(current);
                        if (remeasure != null) remeasure.getClass().getMethod("l").invoke(remeasure);
                    } catch (ReflectiveOperationException | RuntimeException error) {
                        Log.w("FakhStarredScroll", "Scroll", error);
                    }
                }
            });
        } catch (ReflectiveOperationException | RuntimeException error) {
            pending = false;
            Log.w("FakhStarredScroll", "Layout", error);
        }
    }

    /** Reads the first field of the requested type. */
    private static Object fieldOfType(Object object, String type) throws ReflectiveOperationException {
        for (Field field : object.getClass().getDeclaredFields()) {
            if (field.getType().getName().equals(type)) {
                field.setAccessible(true);
                return field.get(object);
            }
        }
        throw new NoSuchFieldException(type);
    }

    /** Reads an integer from one of the list position's observable values. */
    private static int value(Object position, String field) throws ReflectiveOperationException {
        Object value = position.getClass().getField(field).get(position);
        return (Integer) value.getClass().getMethod("s").invoke(value);
    }
}
