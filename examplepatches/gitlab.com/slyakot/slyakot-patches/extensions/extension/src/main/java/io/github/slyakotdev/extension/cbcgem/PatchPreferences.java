package io.github.slyakotdev.extension.cbcgem;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** What the user chose in {@link PatchSettings}. */
final class PatchPreferences {
    static final String SHOW_CAROUSEL = "show_carousel";
    static final String OPEN_MY_GEM = "open_my_gem";
    static final String REWIND = "rewind_seconds";
    static final String FORWARD = "forward_seconds";
    private static final String HIDDEN_ROWS = "hidden_rows";

    private PatchPreferences() {
    }

    static Context context() {
        try {
            return (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static SharedPreferences preferences() {
        return context().getSharedPreferences("slyakot_patch_settings", Context.MODE_PRIVATE);
    }

    static boolean isOn(String key) {
        return preferences().getBoolean(key, false);
    }

    static void set(String key, boolean on) {
        preferences().edit().putBoolean(key, on).apply();
    }

    static int number(String key, int fallback) {
        return preferences().getInt(key, fallback);
    }

    static void set(String key, int number) {
        preferences().edit().putInt(key, number).apply();
    }

    /** Titles of the home screen rows to leave out. */
    static Set<String> hiddenRows() {
        // The returned set belongs to the preferences and must not be changed.
        return new LinkedHashSet<>(preferences().getStringSet(HIDDEN_ROWS, Collections.<String>emptySet()));
    }

    static void setRowHidden(String title, boolean hidden) {
        Set<String> rows = hiddenRows();
        if (hidden) {
            rows.add(title);
        } else {
            rows.remove(title);
        }
        preferences().edit().putStringSet(HIDDEN_ROWS, rows).apply();
    }
}
