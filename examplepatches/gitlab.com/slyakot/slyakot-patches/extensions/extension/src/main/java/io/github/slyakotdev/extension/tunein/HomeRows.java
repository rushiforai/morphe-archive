package io.github.slyakotdev.extension.tunein;

import android.content.SharedPreferences;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Removes the rows picked under "Hide Home rows". The server decides which rows exist, so the
 * list of choices is built from the rows that each Home tab loaded last.
 */
@SuppressWarnings("unused")
public final class HomeRows {
    private static final String TAG = "SlyakotTuneInRows";
    static final String KEY_HIDDEN = "slyakot_hidden_home_rows";
    // Followed by the tab's fragment tag: "f0" for the first tab, "f1" for the next...
    private static final String KEY_SEEN = "slyakot_home_rows_";
    private static final int MAX_TABS = 12;

    private static final String UNTITLED = "Banners (rows without a title)";
    // The rest of this title is the last station, so all of these count as one row.
    private static final String BECAUSE = "because you";
    private static final String BECAUSE_LABEL = "Because you listened to…";

    // HomeFragment, which holds the Home tabs, in 43.0.1 and 40.0.
    private static final List<String> HOME_FRAGMENTS =
            Arrays.asList("tunein.ui.fragments.home.HomeFragment", "Jt.h");

    private static String homeTab; // The tab being loaded, or null outside Home.

    private HomeRows() {
    }

    /** Called on the main thread with the page's fragment, right before {@link #filter}. */
    public static void setPage(Object fragment) {
        homeTab = null;
        try {
            Object parent = TuneInBootstrap.callMethod(fragment, "getParentFragment", new Class<?>[0]);
            if (parent != null && HOME_FRAGMENTS.contains(parent.getClass().getName())) {
                homeTab = (String) TuneInBootstrap.callMethod(fragment, "getTag", new Class<?>[0]);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Could not identify the page", t);
        }
    }

    public static List<?> filter(List<?> rows) {
        if (homeTab == null || rows == null || rows.isEmpty()) {
            return rows;
        }
        try {
            SharedPreferences prefs = TuneInSettings.prefs();
            Set<String> hidden = prefs.getStringSet(KEY_HIDDEN, Collections.emptySet());
            Set<String> seen = new LinkedHashSet<>();
            List<Object> visible = new ArrayList<>(rows.size());
            for (Object row : rows) {
                String name = nameOf(row);
                seen.add(name);
                if (!hidden.contains(name)) {
                    visible.add(row);
                }
            }
            remember(prefs, homeTab, seen);
            return visible;
        } catch (Throwable t) {
            Log.e(TAG, "Could not filter the Home rows", t);
            return rows;
        }
    }

    /** The choices of the "Hide Home rows" list, which are also its saved values. */
    public static CharSequence[] choices() {
        Set<String> names = new LinkedHashSet<>();
        try {
            SharedPreferences prefs = TuneInSettings.prefs();
            // Hidden rows stay listed, so they can always be shown again.
            names.addAll(prefs.getStringSet(KEY_HIDDEN, Collections.emptySet()));
            for (int tab = 0; tab < MAX_TABS; tab++) {
                String saved = prefs.getString(KEY_SEEN + "f" + tab, "");
                if (!saved.isEmpty()) {
                    names.addAll(Arrays.asList(saved.split("\n")));
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Could not list the Home rows", t);
        }
        return names.toArray(new CharSequence[0]);
    }

    private static void remember(SharedPreferences prefs, String tab, Set<String> names) {
        String saved = String.join("\n", names);
        if (!saved.equals(prefs.getString(KEY_SEEN + tab, ""))) {
            prefs.edit().putString(KEY_SEEN + tab, saved).apply();
        }
    }

    private static String nameOf(Object row) throws Exception {
        String title;
        try {
            title = (String) row.getClass().getMethod("getTitle").invoke(row);
        } catch (NoSuchMethodException e) {
            // 43.0.1: the public title field of the base row class (Lr2c;).
            title = (String) row.getClass().getField("e").get(row);
        }
        title = title == null ? "" : title.replace('\n', ' ').trim();
        if (title.isEmpty()) {
            return UNTITLED;
        }
        return title.toLowerCase(Locale.ROOT).startsWith(BECAUSE) ? BECAUSE_LABEL : title;
    }
}
