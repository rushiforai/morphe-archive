package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ActivityFilters.*;

import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

final class ProfileSort {
    private ProfileSort() {}

    /** Reddit's sorts for a profile's posts and comments, and the time ranges of the last two. */
    private static final String[] SORTS = {"NEW", "HOT", "TOP", "CONTROVERSIAL"};
    private static final String[] RANGES = {"HOUR", "DAY", "WEEK", "MONTH", "YEAR", "ALL"};

    /** Oldest reads a profile's archived rows, so it needs profile recovery and the archive. */
    static boolean oldestOffered() {
        return ExtraFeatures.archive() && ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES);
    }

    static boolean oldest(State state) { return state.oldestFirst && oldestOffered(); }

    static String sortName(String sort) {
        String name = sort.toLowerCase(Locale.ROOT);
        return redditStr("label_sort_" + name, name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1));
    }

    static String rangeName(String range) {
        switch (range == null ? "ALL" : range) {
            case "HOUR": return redditStr("label_past_hour", "Past hour");
            case "DAY": return str("filter_date_day", "Past 24 hours");
            case "WEEK": return str("filter_date_week", "Past week");
            case "MONTH": return str("filter_date_month", "Past month");
            case "YEAR": return str("filter_date_year", "Past year");
            default: return redditStr("label_all_time", "All time");
        }
    }

    /** What the Sort button says: the sort that is on, with its time range. */
    static String sortLabel(State state) {
        if (oldest(state)) return str("filter_oldest", "Oldest");
        String name = sortName(state.sort == null ? "NEW" : state.sort);
        return state.ranged() && state.range != null ? name + " \u00b7 " + rangeName(state.range) : name;
    }

    static String sortIcon(State state) {
        return oldest(state) ? "icon_archive"
                : "icon_" + (state.sort == null ? "new" : state.sort.toLowerCase(Locale.ROOT));
    }

    /** The Sort sheet of the Comments tab, laid out as Reddit's own on Posts. */
    static List<Object> sortMenus(State state, int rootId, int titleRes, Object style) {
        List<Object> menus = new ArrayList<>();
        ArrayList<Object> items = new ArrayList<>();
        String now = oldest(state) ? "" : state.sort == null ? "NEW" : state.sort;
        for (int i = 0; i < SORTS.length; i++) {
            String sort = SORTS[i];
            boolean on = sort.equals(now), ranged = i >= 2;
            int menu = MENU_SORT_RANGES + (i - 2) * 0x100;
            items.add(row(MENU_SORT + 1 + i, sortName(sort), "icon_" + sort.toLowerCase(Locale.ROOT),
                    ranged ? Integer.valueOf(menu) : null, on, on && ranged ? rangeName(state.range) : null));
            if (!ranged) continue;
            ArrayList<Object> ranges = new ArrayList<>();
            for (int j = 0; j < RANGES.length; j++) {
                ranges.add(choice(menu + 1 + j, MENU_SORT + 1 + i, rangeName(RANGES[j]),
                        on && RANGES[j].equals(state.range), "icon_radio_button"));
            }
            int title = redditStringId("label_sort_" + sort.toLowerCase(Locale.ROOT), stringId("filter_sort", titleRes));
            menus.add(newMenu(menu, title, Integer.valueOf(rootId), Collections.singletonList(
                    newGroup(GROUP_SUBMENU_BASE + 11 + i, null, style, ranges))));
        }
        if (oldestOffered()) {
            items.add(row(ITEM_SORT_OLDEST, str("filter_oldest", "Oldest"), "icon_archive", null, state.oldestFirst,
                    str("filter_archive_tag", "Archive")));
        }
        menus.add(0, newMenu(rootId, stringId("filter_sort", titleRes), null, Collections.singletonList(
                newGroup(GROUP_FILTERS, null, style, items))));
        return menus;
    }

    /** Takes a tap on one of {@link #sortMenus}'s rows. */
    static boolean selectSort(int itemId, State state) {
        int plain = itemId - MENU_SORT - 1;
        if (plain == 0 || plain == 1) {
            state.sort = SORTS[plain];
            state.range = null;
            state.oldestFirst = false;
            return true;
        }
        for (int i = 2; i < SORTS.length; i++) {
            int range = itemId - (MENU_SORT_RANGES + (i - 2) * 0x100) - 1;
            if (range < 0 || range >= RANGES.length) continue;
            state.sort = SORTS[i];
            state.range = RANGES[range];
            state.oldestFirst = false;
            return true;
        }
        return false;
    }

    /**
     * Gives a profile feed request the sort its button shows. Comments takes ours; Posts keeps Reddit's, which this
     * records, and gets its time range back after a reload of ours left it out. True when {@code vars} changed.
     */
    static boolean applySort(String op, JSONObject vars) {
        boolean comments = ProfileRecovery.COMMENTS.equals(op);
        if (!comments && !ActivityRecovery.POSTS.equals(op)) return false;
        String name = ActivityRecovery.name(op, vars);
        if (name == null || vars.optString("after").startsWith(ProfileRecovery.CURSOR)) return false;
        try {
            if (comments) {
                State state = forFeed(name, false, true);
                if (state == null || state.sort == null) return false;
                vars.put("sort", state.sort).put("range", state.ranged() ? state.range : JSONObject.NULL);
                return true;
            }
            if (!ExtraFeatures.read(ExtraFeatures.FEED_FILTERS)) return false;
            State state = getOrCreate(scopeKey(name, false));
            String sort = vars.isNull("sort") ? null : vars.optString("sort").toUpperCase(Locale.ROOT);
            if (state.resent && state.ranged() && state.sort.equals(sort)) {
                vars.put("time", state.range == null ? JSONObject.NULL : state.range);
                return true;
            }
            if (!vars.isNull("after")) return false;
            String range = vars.isNull("time") ? null : vars.optString("time").toUpperCase(Locale.ROOT);
            boolean same = java.util.Objects.equals(sort, state.sort) && java.util.Objects.equals(range, state.range);
            state.resent = false;
            state.sort = sort;
            state.range = range;
            if (!same) FilterPills.changed();
        } catch (org.json.JSONException unreadable) {
            android.util.Log.w("TweakboxRecover", "Feed sort unavailable", unreadable);
        }
        return false;
    }
}
