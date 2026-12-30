package app.template.extension.scores365;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide main tabs" for 365Scores. The dashboard's menu builder (MainDashboardActivity, the method
 * that logs "getMenuItems") hands its list of {@code com.scores365.entitys.BottomNavigationMenuItem}
 * to {@link #filterMainTabs(ArrayList)} before returning it; an item whose tab is switched off is left
 * out, so the bottom bar is built without it. Scores (and More) have no switch: one tab always stays.
 *
 * <p>An item only carries its tab's menu id ({@code id}, a resource id), so the patch writes the tab
 * enum's name-to-id table into {@link #table()}. Two more hooks keep a hidden tab from being opened:
 * {@link #visibleTab(Object)} when the dashboard restores its last tab (or its default landing tab,
 * or a promotion's tab), and {@link #selectableId(int)} for a dashboard deep link; both send the
 * dashboard down its stock Scores path instead.
 *
 * <p>Every entry point fails open (returns its input) on any error.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class MainTabs {
    static final String NEWS = "scores365.hide_main_tab_news";
    static final String FOLLOWING = "scores365.hide_main_tab_following";
    static final String PICKS = "scores365.hide_main_tab_picks";
    static final String BETTING = "scores365.hide_main_tab_betting";
    static final String PROMOTIONS = "scores365.hide_main_tab_promotions";

    static final String SCORES = "SCORES";

    private static volatile Map<Integer, String> names;
    private static volatile Field idField;

    private MainTabs() { }

    /**
     * The tab enum's "NAME=id;NAME=id" table, or "" when unpatched. Rewritten at patch time to
     * {@code return "<table>"}; keep it a plain static String getter without overloads.
     */
    public static String table() {
        return "";
    }

    /** The switch of a tab enum constant, or null for a tab that always stays (Scores, More, unknown). */
    static String featureOf(String tab) {
        if (tab == null) return null;
        switch (tab) {
            case "MEDIA": return NEWS;
            case "FOLLOWING": return FOLLOWING;
            case "PICKS": return PICKS;
            case "BETTING_FIFTH_BTN": return BETTING;
            case "FIFTH_BTN":
            case "SPECIAL":
            case "SPECIAL_FIFTH": return PROMOTIONS;
            default: return null;
        }
    }

    /** Parses {@link #table()}: menu id to enum name. Malformed entries are skipped. */
    static Map<Integer, String> parse(String table) {
        Map<Integer, String> result = new HashMap<>();
        if (table == null || table.isEmpty()) return result;
        for (String entry : table.split(";")) {
            int eq = entry.indexOf('=');
            if (eq <= 0 || eq == entry.length() - 1) continue;
            try {
                result.put(Integer.valueOf(entry.substring(eq + 1).trim()), entry.substring(0, eq).trim());
            } catch (NumberFormatException ignored) {
                // Skip it: an unknown id stays visible.
            }
        }
        return Collections.unmodifiableMap(result);
    }

    private static Map<Integer, String> names() {
        Map<Integer, String> map = names;
        if (map == null) {
            map = parse(table());
            names = map;
        }
        return map;
    }

    private static boolean hidden(String tab) {
        String feature = featureOf(tab);
        return feature != null && HevalSettings.isEnabled(feature);
    }

    /** Shows the failure on the row of every tab that is switched off: those tabs are still there. */
    static void reportFailure(Throwable failure) {
        for (String feature : new String[] {NEWS, FOLLOWING, PICKS, BETTING, PROMOTIONS}) {
            if (HevalSettings.isEnabled(feature)) HevalSettings.reportFailure(feature, failure);
        }
    }

    private static int idOf(Object item) throws ReflectiveOperationException {
        Field field = idField;
        if (field == null || field.getDeclaringClass() != item.getClass()) {
            field = item.getClass().getDeclaredField("id");
            field.setAccessible(true);
            idField = field;
        }
        return field.getInt(item);
    }

    /** Patched into each return of the menu builder: the items without the hidden tabs. */
    public static ArrayList filterMainTabs(ArrayList items) {
        if (items == null) return null;
        try {
            Map<Integer, String> ids = names();
            if (ids.isEmpty()) return items;
            Iterator iterator = items.iterator();
            while (iterator.hasNext()) {
                Object item = iterator.next();
                if (item == null || items.size() <= 1) continue;
                if (hidden(ids.get(idOf(item)))) iterator.remove();
            }
        } catch (Throwable failure) {
            reportFailure(failure);
        }
        return items;
    }

    /**
     * Patched in where the dashboard applies its selected tab: a hidden tab reads as "none", so the
     * dashboard takes its stock path for no saved tab and opens Scores.
     */
    public static Object visibleTab(Object tab) {
        try {
            if (tab instanceof Enum && hidden(((Enum<?>) tab).name())) return null;
        } catch (Throwable failure) {
            reportFailure(failure);
        }
        return tab;
    }

    /** Patched into the dashboard deep link: a hidden tab's menu id becomes the Scores id. */
    public static int selectableId(int id) {
        try {
            Map<Integer, String> ids = names();
            if (hidden(ids.get(id))) {
                for (Map.Entry<Integer, String> entry : ids.entrySet()) {
                    if (SCORES.equals(entry.getValue())) return entry.getKey();
                }
            }
        } catch (Throwable failure) {
            reportFailure(failure);
        }
        return id;
    }
}
