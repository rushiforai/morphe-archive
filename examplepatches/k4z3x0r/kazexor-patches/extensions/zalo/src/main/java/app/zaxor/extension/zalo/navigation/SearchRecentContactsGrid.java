/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/** Displays up to 10 recent searched contacts in a 5x2 grid inside Global Search V3. */
public final class SearchRecentContactsGrid {
    private static final String TAG = "SearchRecentContactsGrid";
    static final int COLUMNS = 5;
    static final int MAX_CONTACTS = COLUMNS * 2;
    private static final WeakHashMap<Object, Boolean> GRID_ADAPTERS = new WeakHashMap<>();

    private SearchRecentContactsGrid() { }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.SEARCH_RECENT_CONTACTS_GRID, true);
    }

    public static void install(View recycler, Object decoration, Object adapter) {
        if (recycler == null) return;
        ClassLoader loader = recycler.getClass().getClassLoader();
        try {
            if (!isEnabled(recycler.getContext())) {
                restoreDecoration(recycler, decoration, loader);
                return;
            }
            Class<?> managerType = Class.forName("androidx.recyclerview.widget.k", false, loader);
            Class<?> gridType = Class.forName("androidx.recyclerview.widget.GridLayoutManager", false, loader);
            Object grid = gridType.getConstructor(int.class, int.class).newInstance(COLUMNS, 1);
            recycler.getClass().getMethod("setLayoutManager", managerType).invoke(recycler, grid);
            if (adapter != null) GRID_ADAPTERS.put(adapter, Boolean.TRUE);
            recycler.setNestedScrollingEnabled(false);
            recycler.setOverScrollMode(View.OVER_SCROLL_NEVER);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.SEARCH_RECENT_CONTACTS_GRID, TAG, "grid layout install failed, restoring stock", failure);
            try {
                restoreDecoration(recycler, decoration, loader);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
        }
    }

    private static void restoreDecoration(View recycler, Object decoration, ClassLoader loader)
            throws ReflectiveOperationException {
        if (decoration == null) return;
        Class<?> decorationType = Class.forName("androidx.recyclerview.widget.h", false, loader);
        recycler.getClass().getMethod("C", decorationType).invoke(recycler, decoration);
    }

    public static int contactLimit(int original) {
        Context context = ZaloEnv.appContext(Patch.SEARCH_RECENT_CONTACTS_GRID);
        return context != null && isEnabled(context) ? MAX_CONTACTS : original;
    }

    public static List<?> firstTen(List<?> contacts) {
        if (contacts == null || contacts.size() <= MAX_CONTACTS) return contacts;
        Context context = ZaloEnv.appContext(Patch.SEARCH_RECENT_CONTACTS_GRID);
        if (context == null || !isEnabled(context)) return contacts;
        return new ArrayList<>(contacts.subList(0, MAX_CONTACTS));
    }

    public static void fitTile(Object adapter, View tile) {
        if (adapter == null || tile == null || !GRID_ADAPTERS.containsKey(adapter)) return;
        try {
            float density = tile.getResources().getDisplayMetrics().density;
            ViewGroup.LayoutParams cell = tile.getLayoutParams();
            if (cell != null) {
                cell.width = ViewGroup.LayoutParams.MATCH_PARENT;
                cell.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                tile.setMinimumHeight(Math.max(tile.getMinimumHeight(), Math.round(82f * density)));
                tile.setLayoutParams(cell);
            }
            View avatar = findByIdName(tile, "avatarImg");
            if (avatar != null && avatar.getLayoutParams() != null) {
                ViewGroup.LayoutParams bounds = avatar.getLayoutParams();
                bounds.width = bounds.height = Math.round(42f * density);
                avatar.setLayoutParams(bounds);
            }
            View label = findByIdName(tile, "nameTxt");
            if (label instanceof TextView) {
                TextView name = (TextView) label;
                ViewGroup.LayoutParams textBounds = name.getLayoutParams();
                if (textBounds != null) {
                    textBounds.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    name.setLayoutParams(textBounds);
                }
                name.setMaxLines(2);
                name.setEllipsize(TextUtils.TruncateAt.END);
            }
        } catch (RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.SEARCH_RECENT_CONTACTS_GRID, TAG, "fitTile failed", failure);
        }
    }

    private static View findByIdName(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }
}
