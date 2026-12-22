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
    private static final long RANDOM_ROW_ID = 0x7261_6c6c_0002L;
    private static final long RANDOM_NSFW_ROW_ID = 0x7261_6c6c_0003L;

    private static Object row;
    private static Object randomRow;
    private static Object randomNsfwRow;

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
        row = createRow(ROW_ID, "redditpatch_sidebar_rall", "feed_tab_all_title", "icon_all");
        return row;
    }

    private static Object randomRow() throws Exception {
        if (randomRow != null) return randomRow;
        randomRow = createRow(RANDOM_ROW_ID, "redditpatch_sidebar_random", null, "icon_dice");
        return randomRow;
    }

    private static Object randomNsfwRow() throws Exception {
        if (randomNsfwRow != null) return randomNsfwRow;
        randomNsfwRow = createRow(RANDOM_NSFW_ROW_ID, "redditpatch_sidebar_randnsfw", null, "icon_nsfw");
        return randomNsfwRow;
    }

    /** A row with our title string (or Reddit's {@code fallbackTitle}) and Reddit's {@code icon}, or r/all's icon. */
    private static Object createRow(long id, String title, String fallbackTitle, String icon) throws Exception {
        Context ctx = RAllFeedHelper.appContext();
        if (ctx == null) return null;
        int titleId = resource(ctx, title, "string");
        if (titleId == 0 && fallbackTitle != null) titleId = resource(ctx, fallbackTitle, "string");
        int iconId = resource(ctx, icon, "drawable");
        if (iconId == 0) iconId = resource(ctx, "icon_all", "drawable");
        if (titleId == 0 || iconId == 0) return null;
        return createRow(id, titleId, iconId);
    }

    /** Looks a resource up by name; a cloned app keeps Reddit's original resource package. */
    private static int resource(Context ctx, String name, String type) {
        int id = ctx.getResources().getIdentifier(name, type, ctx.getPackageName());
        if (id == 0) id = ctx.getResources().getIdentifier(name, type, "com.reddit.frontpage");
        return id;
    }

    /** The drawer's new item list, with the r/all, r/random and r/randnsfw rows first when they are switched on. */
    public static List<?> addRow(List<?> items) {
        if (items == null) return null;
        List<?> result = items;
        try {
            List<Object> rows = new ArrayList<>(3);
            Object r = RAllFeedHelper.isSidebarRowEnabled() ? row() : null;
            if (r != null && !items.contains(r)) rows.add(r);
            Object random = RAllFeedHelper.isSidebarRandomEnabled() ? randomRow() : null;
            if (random != null && !items.contains(random)) rows.add(random);
            Object randomNsfw = RAllFeedHelper.isSidebarRandomEnabled() && RAllFeedHelper.isRandomNsfwEnabled()
                ? randomNsfwRow() : null;
            if (randomNsfw != null && !items.contains(randomNsfw)) rows.add(randomNsfw);
            if (!rows.isEmpty()) {
                List<Object> withRows = new ArrayList<>(items.size() + rows.size());
                withRows.addAll(rows);
                withRows.addAll(items);
                result = withRows;
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllSidebar", t);
        }
        return result;
    }

    /**
     * True when the tapped item in the drawer's {@code items} is one of our rows; r/all is then opened and Reddit's
     * own handling is skipped.
     */
    public static boolean onItemClick(List<?> items, int position) {
        try {
            if (items == null || position < 0 || position >= items.size()) return false;
            Object tapped = items.get(position);
            if (tapped == null) return false;
            if (tapped == row) {
                RAllFeedHelper.openFromSidebar();
                return true;
            }
            if (tapped == randomRow) {
                RAllFeedHelper.openRandomFromSidebar(false);
                return true;
            }
            if (tapped == randomNsfwRow) {
                RAllFeedHelper.openRandomFromSidebar(true);
                return true;
            }
            return false;
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllSidebar", t);
            return false;
        }
    }
}
