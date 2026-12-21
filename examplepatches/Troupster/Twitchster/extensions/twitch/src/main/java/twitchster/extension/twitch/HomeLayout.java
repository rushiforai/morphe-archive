package twitchster.extension.twitch;

import android.app.Activity;
import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Twitch's home shows the followed channels as a permanent side panel when the window is at
 * least 1024dp wide (bool following_drawer_use_sidebar), which a large phone reaches in
 * landscape. Below that width the same list is a drawer opened from the navigation rail.
 * Answering "false" for that one resource keeps the drawer at every width.
 */
@SuppressWarnings("unused")
public final class HomeLayout {

    private HomeLayout() {
    }

    /** Injection point: replaces Resources.getBoolean(int) in the home activity. */
    public static boolean getBoolean(Resources resources, int id) {
        boolean value = resources.getBoolean(id);
        try {
            if (value && Settings.on(Settings.HIDE_SIDEBAR) && "following_drawer_use_sidebar".equals(resources.getResourceEntryName(id))) {
                Diagnostics.sidebarAnswers.incrementAndGet();
                return false;
            }
        } catch (Throwable ignored) {
        }
        return value;
    }

    /**
     * Injection point: grid units (of 6) one live channel takes on the Following page, from
     * the width of the window as it is now: the chosen number to a row from 840dp, at most
     * three from 600dp, one below.
     * Twitch's own rule reads a window size it does not always refresh after a rotation.
     */
    public static int liveSpan() {
        try {
            Activity activity = Tweaks.current.get();
            Resources resources = activity != null ? activity.getResources() : Resources.getSystem();
            int width = resources.getConfiguration().screenWidthDp;
            int columns = width >= 840 ? Settings.columns() : width >= 600 ? Math.min(Settings.columns(), 3) : 1;
            int span = columns >= 6 ? 1 : columns == 3 ? 2 : columns == 2 ? 3 : 6;
            Diagnostics.liveSpans.incrementAndGet();
            Diagnostics.lastSpan = span;
            return span;
        } catch (Throwable t) {
            return 6;
        }
    }

    /** Injection point: whether the Following list is built from large cards; [twitch] is its own choice. */
    public static boolean largeCards(boolean twitch) {
        Diagnostics.largeCards.incrementAndGet();
        return twitch || Settings.on(Settings.LARGE_CARDS);
    }

    /** Injection point: whether to answer "no" when Twitch asks if this device gets its newer screens. */
    public static boolean classicHome() {
        return Settings.on(Settings.CLASSIC_HOME);
    }

    /**
     * Injection point: the saved sort order of the Following tab as Twitch reads it at start,
     * the name of one of its sort methods ("Recommended" or "ViewerCount").
     */
    public static String sortMethod(String stored) {
        return Settings.on(Settings.SORT_VIEWERS) ? "ViewerCount" : stored;
    }

    // Twitch's spacing rule for grids works out an item's column from its place in the whole
    // list, as if nothing came before the first card. On the Following tab the "Live Now"
    // title comes first, so every card is taken for one column further right and the last
    // card of a row for the first of the next: it gets that column's margins and sits out of
    // line. The two methods below hand the rule the place it should have asked about.

    /** Injection point: whether the item is in the first row of cards. */
    public static boolean gridFirstRow(View list, int position, int columns, boolean twitch) {
        try {
            if (columns <= 1 || !isFollowingList(list)) return twitch;
            return position >= 1 && position <= columns;
        } catch (Throwable t) {
            return twitch;
        }
    }

    /** Injection point: a place in the list that has the item's real column, and row one or later. */
    public static int gridPosition(View item, View list, int position, int columns) {
        try {
            if (columns <= 1 || !isFollowingList(list)) return position;
            int column = column(item, columns);
            if (column < 0) column = Math.max(position - 1, 0) % columns;
            return column + (position > columns ? columns : 0);
        } catch (Throwable t) {
            return position;
        }
    }

    private static boolean isFollowingList(View list) {
        int id = Tweaks.id(list.getContext(), "following_list_recycler_view");
        return id != 0 && list.getId() == id;
    }

    private static volatile Class<?> spanParamsClass;
    private static volatile Field[] spanFields;

    /**
     * The column the grid gave the item, from its layout params: the grid's own params class
     * declares two numbers, where the item starts (in units) and how many units it takes.
     * Their names are obfuscated; the one equal to the known width is the width. -1 if unsure.
     */
    private static int column(View item, int columns) throws IllegalAccessException {
        if (6 % columns != 0) return -1;
        int size = 6 / columns;
        ViewGroup.LayoutParams params = item.getLayoutParams();
        if (params == null) return -1;
        Field[] fields = spanFields;
        if (spanParamsClass != params.getClass() || fields == null) {
            java.util.List<Field> numbers = new java.util.ArrayList<>();
            for (Field field : params.getClass().getDeclaredFields()) {
                if (field.getType() == int.class && !Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    numbers.add(field);
                }
            }
            fields = numbers.toArray(new Field[0]);
            spanFields = fields;
            spanParamsClass = params.getClass();
        }
        if (fields.length != 2) return -1;
        int a = fields[0].getInt(params), b = fields[1].getInt(params);
        int start;
        if (a == size && b != size) start = b;
        else if (b == size && a != size) start = a;
        else if (a == size) start = size;
        else return -1;
        return start >= 0 && start % size == 0 && start < 6 ? start / size : -1;
    }
}
