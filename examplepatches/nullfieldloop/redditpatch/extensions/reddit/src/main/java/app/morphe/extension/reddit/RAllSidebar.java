/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.content.Context;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Adds an "r/all" row to the top of Reddit's sidebar (the community drawer), so r/all can be opened whether or not
 * Home shows its feed tabs. The "Add/restore r/all in sidebar" patch calls {@link #addRow} as the drawer rebuilds its item list and
 * {@link #onItemClick} when an item is tapped.
 */
public final class RAllSidebar {
    private RAllSidebar() {}

    /** Distinct from the ids Reddit gives its own sidebar rows. */
    private static final long ROW_ID = 0x7261_6c6c_0001L;

    private static Object row;

    /** Reddit's sidebar row class (GenericItemUiModel); the patch fills in its name for this Reddit build. */
    static String rowClass() {
        return "rkl";
    }

    /** The class of the row's last constructor argument, its item type; filled in by the patch. */
    static String rowItemTypeClass() {
        return "com.reddit.screens.drawer.community.GenericPredefinedUiModelType";
    }

    /** GenericItemUiModel(id, titleResId, iconResId, isFavorite = null, isLoading = false, tintItem = true, type = null). */
    private static Object createRow(long id, int titleResId, int iconResId) throws Exception {
        ClassLoader cl = RAllSidebar.class.getClassLoader();
        Class<?> cls = Class.forName(rowClass(), false, cl);
        Class<?> type = Class.forName(rowItemTypeClass(), false, cl);
        Constructor<?> ctor = cls.getDeclaredConstructor(
            long.class, int.class, int.class, Boolean.class, boolean.class, boolean.class, type);
        ctor.setAccessible(true);
        return ctor.newInstance(id, titleResId, iconResId, null, false, true, null);
    }

    private static Object row() throws Exception {
        if (row != null) return row;
        Context ctx = RAllFeedHelper.appContext();
        if (ctx == null) return null;
        int title = resource(ctx, "redditpatch_sidebar_rall", "string");
        if (title == 0) title = resource(ctx, "feed_tab_all_title", "string");
        int icon = resource(ctx, "icon_all", "drawable");
        if (title == 0 || icon == 0) return null;
        row = createRow(ROW_ID, title, icon);
        return row;
    }

    /** Looks a resource up by name; a cloned app keeps Reddit's original resource package. */
    private static int resource(Context ctx, String name, String type) {
        int id = ctx.getResources().getIdentifier(name, type, ctx.getPackageName());
        if (id == 0) id = ctx.getResources().getIdentifier(name, type, "com.reddit.frontpage");
        return id;
    }

    /** The drawer's new item list, with the r/all row first when the option is on. */
    public static List<?> addRow(List<?> items) {
        List<?> result = items;
        try {
            Object r = RAllFeedHelper.isSidebarRowEnabled() && items != null ? row() : null;
            if (r != null && !items.contains(r)) {
                List<Object> withRow = new ArrayList<>(items.size() + 1);
                withRow.add(r);
                withRow.addAll(items);
                result = withRow;
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllSidebar", t);
        }
        return result;
    }

    /**
     * True when the tapped item in the drawer's {@code items} is the r/all row; r/all is then opened and Reddit's own
     * handling is skipped.
     */
    public static boolean onItemClick(List<?> items, int position) {
        try {
            Object r = row;
            if (r == null || items == null || position < 0 || position >= items.size() || items.get(position) != r) {
                return false;
            }
            RAllFeedHelper.openFromSidebar();
            return true;
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllSidebar", t);
            return false;
        }
    }
}
