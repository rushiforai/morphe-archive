package app.variablenine.archive.core;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * The entry "Removed" in the menu a community's list of posts is sorted with, and what
 * somebody chose there.
 *
 * <p>The app is changed in two places for it, by the patch "Subreddit archive"
 * (SortMenuHook.kt): where the menu is built, the list of its entries is handed to
 * {@link #opened} first, and where a choice is made, the chosen entry is handed to
 * {@link #chosen}. The app knows a fixed set of orders and comes to a stop on one it
 * does not know, so the new entry is no new order: it is a second entry for "New" with
 * another label, and the app goes on to load the list sorted by New. That it was this
 * entry that was chosen is remembered here, and the request that follows is answered
 * with nothing but what is gone ({@code gql/Community}).</p>
 *
 * <p>Both methods are called from the app's own code on its main thread. Whatever goes
 * wrong in them stays in them: the menu is then the app's own.</p>
 */
public final class SortMenu {

    /** Names under which the app has the word "Removed". The first one it has is used. */
    private static final String[] LABELS = {
            "credit_bar_moderation_removed", "post_status_removed", "queue_type_option_removed",
    };

    /** The picture of the order "Hidden" in the app's list of what somebody has seen. */
    private static final String ICON = "rdt_icon_history_sort_hidden";

    /** How long a choice waits for the request it leads to. */
    private static final long FRESH_NS = TimeUnit.SECONDS.toNanos(20);

    /** No more lists than this are remembered. */
    private static final int LISTS_MAX = 64;

    /** What the app has under a name. Tests answer in its place. */
    interface Names {
        /** @return the id of a text that says "Removed", or 0 */
        int label(Context context, int like);

        /** @return a picture for the entry, as the app's menu wants it, or null for none */
        Integer icon(Context context, Integer like);
    }

    static volatile Names names = new FromTheApp();
    static volatile long freshNs = FRESH_NS;

    /** The entry that was put into a menu last. */
    private static volatile Object entry;

    private static final Object LOCK = new Object();
    /** The lists that are read with nothing but what is gone. */
    private static final Set<String> GONE_ONLY = new HashSet<>();
    /** 0: nothing was chosen lately. 1: the entry "Removed". 2: another entry. */
    private static int choice;
    private static long choiceAt;

    private SortMenu() {
    }

    /** For tests. */
    static void reset() {
        synchronized (LOCK) {
            GONE_ONLY.clear();
            choice = 0;
        }
        entry = null;
        names = new FromTheApp();
        freshNs = FRESH_NS;
    }

    /**
     * Called by the app before it reads the entries of a sort menu it is about to show.
     *
     * @param options the entries, which the app goes on to read from this same list
     */
    public static void opened(Context context, List<Object> options) {
        try {
            if (!Features.community() || !Switches.on(Switches.Switch.COMMUNITY_REMOVED) || options == null) return;
            // A community's menu is the one that offers "Best". Other lists have no such entry.
            int byNew = -1;
            boolean community = false;
            for (int i = 0; i < options.size(); i++) {
                Object option = options.get(i);
                if (option == null) return;
                String order = String.valueOf(member(option, Object.class));
                if ("new".equals(order)) {
                    if (byNew >= 0) return;
                    byNew = i;
                } else if ("best".equals(order)) {
                    community = true;
                }
            }
            if (byNew < 0 || !community) return;
            Object made = like(context, options.get(byNew));
            if (made == null) return;
            options.add(byNew + 1, made);
            entry = made;
        } catch (Throwable t) {
            Log.w("sort menu left as it is", t);
        }
    }

    /** Called by the app with the entry somebody chose in a sort menu. */
    public static void chosen(Object option) {
        try {
            Object ours = entry;
            boolean gone = ours != null && option != null && (option == ours || option.equals(ours));
            synchronized (LOCK) {
                choice = gone ? 1 : 2;
                choiceAt = System.nanoTime();
            }
        } catch (Throwable t) {
            Log.w("choice not understood", t);
        }
    }

    /**
     * The first page of a community's list is asked for.
     *
     * @param list  what tells this list from every other
     * @param byNew whether it is sorted by New and not narrowed down
     * @return whether it is read with nothing but what is gone
     */
    public static boolean firstPage(String list, boolean byNew) {
        synchronized (LOCK) {
            int said = choice;
            choice = 0;
            if (said != 0 && System.nanoTime() - choiceAt > freshNs) said = 0;
            if (!byNew || said == 2) {
                GONE_ONLY.remove(list);
            } else if (said == 1) {
                if (GONE_ONLY.size() >= LISTS_MAX) GONE_ONLY.clear();
                GONE_ONLY.add(list);
            }
            return GONE_ONLY.contains(list);
        }
    }

    /**
     * An entry like the one for "New", under the label "Removed".
     *
     * <p>The app's class for an entry has other names in every version. What it is made
     * of is found by kind: a picture and a text by their ids, the order as any object,
     * whether a span of time goes with it, and a text for screen readers.</p>
     *
     * @return null where this app's entries are not made that way
     */
    private static Object like(Context context, Object byNew) throws Exception {
        Constructor<?> maker = null;
        for (Constructor<?> constructor : byNew.getClass().getDeclaredConstructors()) {
            Class<?>[] takes = constructor.getParameterTypes();
            if (takes.length != 5 || takes[0] != Integer.class || takes[1] != int.class
                    || takes[2] != Object.class || takes[3].isPrimitive() || takes[4] != Integer.class) {
                continue;
            }
            if (maker != null) return null;
            maker = constructor;
        }
        if (maker == null) return null;

        Object label = member(byNew, int.class);
        Object order = member(byNew, Object.class);
        Object span = member(byNew, maker.getParameterTypes()[3]);
        if (!(label instanceof Integer) || order == null || span == null) return null;

        int removed = names.label(context, (Integer) label);
        if (removed == 0) return null;
        Integer icon = names.icon(context, iconOf(byNew));

        maker.setAccessible(true);
        return maker.newInstance(icon, removed, order, span, null);
    }

    /** The one member of an entry that is of a kind. Null: it has none, or more than one. */
    private static Object member(Object option, Class<?> kind) throws Exception {
        Field found = null;
        for (Field field : option.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != kind) continue;
            if (found != null) return null;
            found = field;
        }
        if (found == null) return null;
        found.setAccessible(true);
        return found.get(option);
    }

    /**
     * The picture of an entry. It is one of two numbers the entry keeps, so it is read
     * from what the entry says about itself, where it stands under its name.
     */
    private static Integer iconOf(Object option) {
        String said = String.valueOf(option);
        String name = "iconAttrResId=";
        int from = said.indexOf(name);
        if (from < 0) return null;
        from += name.length();
        int to = from;
        while (to < said.length() && Character.isDigit(said.charAt(to))) to++;
        if (to == from || to - from > 10) return null;
        try {
            long value = Long.parseLong(said.substring(from, to));
            return value > 0 && value <= Integer.MAX_VALUE ? (int) value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static final class FromTheApp implements Names {

        @Override
        public int label(Context context, int like) {
            if (context == null) return 0;
            Resources resources = context.getResources();
            // Under the name the app's resources were built with, which is not the name
            // of the app once another patch has renamed it.
            String owner = resources.getResourcePackageName(like);
            for (String name : LABELS) {
                int id = resources.getIdentifier(name, "string", owner);
                if (id != 0) return id;
            }
            return 0;
        }

        @Override
        public Integer icon(Context context, Integer like) {
            try {
                if (like == null) return null;
                Resources resources = context.getResources();
                int id = resources.getIdentifier(ICON, "attr", resources.getResourcePackageName(like));
                // The menu looks the picture up in the look of the screen, and stops the
                // app where it finds none. So that is looked up here first.
                if (id != 0 && drawn(context, id)) return id;
            } catch (Throwable t) {
                Log.w("no picture of its own", t);
            }
            return like;
        }

        private static boolean drawn(Context context, int attribute) {
            TypedArray values = context.getTheme().obtainStyledAttributes(new int[]{attribute});
            try {
                return values.getResourceId(0, 0) != 0;
            } finally {
                values.recycle();
            }
        }
    }
}
