package app.hushmessenger.extension;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Facebook's servers refuse a pin past the account's cap whatever the app sends (three on one account, five on another),
 * so a pin past it, or on a chat Messenger doesn't offer Pin for, stays on this phone. Each read of the chat list marks
 * those rows as pinned and moves them up under the server's pins, in the order they were pinned. Off, Pause and safe
 * mode put the list back as Messenger had it and keep the saved pins for later. Sort by latest message, the switch under
 * it, sorts all the pinned chats by the time the chat list shows for them, without touching the saved order (#422).
 */
public final class LocalPins {
    static final String KEY = Settings.PINNED_CHATS;
    /** The switch under Pin more chats that sorts the pinned chats newest first. */
    static final String SORT = "pinned_chats_by_activity";
    static final String SAVED = "local_pins_";
    private static final long RELOAD_MILLIS = 2000;

    /** Null until a patched build's route is read, and always null in a build that didn't prove one. */
    static Route route;
    /** Null until an account's saved pins are read. Another account's keys match none of this one's rows. */
    private static LinkedHashSet<String> pins;
    private static String savedUnder;
    /** Until when "no account yet" stands, so the chat list's draws don't each list the database folder. */
    private static long noAccountUntil;
    /** Chats whose Pin row is there only because of this class: their pin can't go to the server. */
    private static final Set<String> offered = new HashSet<>();
    /** Rows this class marked. Identity only: a chat row's hash reads the flag being changed. */
    private static final List<WeakReference<Object>> marked = new ArrayList<>();
    /** Messenger keeps a handful of list suppliers, so a list with identity checks is enough. */
    private static final List<WeakReference<Object>> suppliers = new ArrayList<>();
    /** Suppliers already reloaded for a saved pin, see {@link #arrange}. */
    private static final List<WeakReference<Object>> reloaded = new ArrayList<>();

    private LocalPins() {}

    static synchronized void resetForTests() {
        route = null;
        pins = null;
        savedUnder = null;
        noAccountUntil = 0;
        offered.clear();
        marked.clear();
        suppliers.clear();
        reloaded.clear();
    }

    /**
     * The patched items read calls this with its supplier, on whichever thread is reading. Messenger's first list after a
     * cold start has no flag on its own pins until something reloads it, which would leave saved pins above them, so the
     * first read that finds a saved pin reloads the list once. A list whose pins sort reloads once for the same reason.
     */
    public static void arrange(Object supplier) {
        try {
            Route target = route();
            if (target == null || supplier == null) return;
            synchronized (LocalPins.class) {
                remember(suppliers, supplier);
                Set<String> saved = saved();
                boolean on = (!saved.isEmpty() || sortWanted(target)) && Settings.enabled(KEY);
                Set<String> showing = on && !saved.isEmpty() ? saved : Collections.<String>emptySet();
                // #422: the sort also answers to its own switch alone, so it works with Pin more chats off and the pin
                // limit stock. Only Pin more chats being on counts as the control running.
                boolean sorting = sortWanted(target) && (on || Settings.installed.contains(KEY) && Settings.running());
                settle(target, supplier, showing);
                if ((!showing.isEmpty() || sorting) && reorder(target, supplier, showing, sorting) && remember(reloaded, supplier)) {
                    new Handler(Looper.getMainLooper()).postDelayed(() -> subscribe(target, supplier), RELOAD_MILLIS);
                }
            }
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't arrange pinned chats", error);
        }
    }

    /**
     * Takes the mark off the rows in [supplier]'s list that are no longer pinned here. A marked row the list no longer
     * holds keeps it for now: the chat list's drawn row still points at it, and an unpin reloads fresh rows, so clearing
     * it would make the drawn row compare equal to the new one and the pin mark would stay on screen.
     */
    private static void settle(Route target, Object supplier, Set<String> showing) throws ReflectiveOperationException {
        List<?> rows = (List<?>) target.list.get(supplier);
        for (Iterator<WeakReference<Object>> it = marked.iterator(); it.hasNext(); ) {
            Object row = it.next().get();
            if (row == null) {
                it.remove();
            } else if (!showing.contains(target.key(row)) && holds(rows, row)) {
                target.flag.setBoolean(row, false);
                it.remove();
            }
        }
    }

    /** Whether [rows] holds this very [row]. Identity only: a chat row's equals reads the flag. */
    private static boolean holds(List<?> rows, Object row) {
        if (rows == null) return false;
        for (Object held : rows) if (held == row) return true;
        return false;
    }

    /** Whether the switch under Pin more chats asks for the sort, on a build whose route names the chat list's time. */
    private static boolean sortWanted(Route target) {
        return target.time != null && Settings.preferences != null && Settings.preferences.getBoolean(SORT, false);
    }

    /** True when a saved pin is on the list, or the pins sort. */
    private static boolean reorder(Route target, Object supplier, Set<String> showing, boolean sorting) throws ReflectiveOperationException {
        List<?> rows = (List<?>) target.list.get(supplier);
        if (rows == null || rows.isEmpty()) return false;
        List<Object> ordered = showing.isEmpty() ? null : underServerPins(target, rows, showing);
        if (ordered == null && !sorting) return false;
        if (ordered == null) ordered = new ArrayList<>(rows);
        if (sorting) newestFirst(target, ordered);
        if (!sameRows(ordered, rows)) target.list.set(supplier, target.copyOf(ordered));
        return true;
    }

    /** The saved pins marked and moved up under the server's, in the order they were pinned, or null when none is on the list. */
    private static List<Object> underServerPins(Route target, List<?> rows, Set<String> showing) throws ReflectiveOperationException {
        List<Object> server = new ArrayList<>();
        List<Object> rest = new ArrayList<>();
        List<Object> local = new ArrayList<>();
        for (Object row : rows) {
            if (!target.summary.isInstance(row)) {
                rest.add(row);
            } else if (showing.contains(target.key(row))) {
                local.add(row);
                if (!target.flag.getBoolean(row)) {
                    target.flag.setBoolean(row, true);
                    marked.add(new WeakReference<>(row));
                }
            } else if (target.flag.getBoolean(row) || target.otherFlag.getBoolean(row)) {
                server.add(row);
            } else {
                rest.add(row);
            }
        }
        if (local.isEmpty()) return null;
        List<String> order = new ArrayList<>(showing);
        List<Object> sorted = new ArrayList<>(local);
        Collections.sort(sorted, (a, b) -> {
            try {
                return order.indexOf(target.key(a)) - order.indexOf(target.key(b));
            } catch (IllegalAccessException error) {
                throw new IllegalStateException(error);
            }
        });
        List<Object> ordered = new ArrayList<>(rows.size());
        ordered.addAll(server);
        ordered.addAll(sorted);
        ordered.addAll(rest);
        return ordered;
    }

    /**
     * Puts the pinned rows, Messenger's and the ones marked here, in the order of the time the chat list shows for them,
     * newest first, in the places pinned rows already hold. A row with no time (zero or less) goes after the ones that
     * have one, rows with the same time keep their order, and every other row stays where it is.
     */
    private static void newestFirst(Route target, List<Object> rows) throws IllegalAccessException {
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            Object row = rows.get(i);
            if (target.summary.isInstance(row) && (target.flag.getBoolean(row) || target.otherFlag.getBoolean(row))) slots.add(i);
        }
        if (slots.size() < 2) return;
        Object[] pinned = new Object[slots.size()];
        long[] time = new long[slots.size()];
        Integer[] order = new Integer[slots.size()];
        for (int k = 0; k < pinned.length; k++) {
            pinned[k] = rows.get(slots.get(k));
            time[k] = Math.max(0, target.time.getLong(pinned[k]));
            order[k] = k;
        }
        // A stable sort, so equal times keep the order they came in.
        Arrays.sort(order, (a, b) -> Long.compare(time[b], time[a]));
        for (int k = 0; k < pinned.length; k++) rows.set(slots.get(k), pinned[order[k]]);
    }

    /** Whether both lists hold the very same rows in the same order. Identity only: a chat row's equals reads the flag. */
    private static boolean sameRows(List<?> a, List<?> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (a.get(i) != b.get(i)) return false;
        return true;
    }

    /** A chat menu's Pin row asks this with Messenger's own answer. */
    public static boolean pinRow(boolean stock, Object summary) {
        try {
            Route target = route();
            if (target == null || !target.summary.isInstance(summary) || !Settings.wouldUse(KEY)) return stock;
            String key = target.key(summary);
            synchronized (LocalPins.class) {
                if (asked().contains(key)) return false;
                if (stock) {
                    offered.remove(key);
                    return true;
                }
                if (target.flag.getBoolean(summary) || target.otherFlag.getBoolean(summary)) return false;
                offered.add(key);
            }
            Settings.enabled(KEY);
            return true;
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't check a chat's Pin row", error);
            return stock;
        }
    }

    /** A chat menu's Unpin row asks this with Messenger's own answer. */
    public static boolean unpinRow(boolean stock, Object summary) {
        try {
            Route target = route();
            if (stock || target == null || !target.summary.isInstance(summary) || !Settings.wouldUse(KEY)) return stock;
            String key = target.key(summary);
            synchronized (LocalPins.class) {
                return asked().contains(key);
            }
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't check a chat's Unpin row", error);
            return stock;
        }
    }

    /** Messenger's pin call asks this first. True means the chat was kept here and the call stops. */
    public static boolean pinning(Object threadKey) {
        try {
            Route target = route();
            if (target == null || threadKey == null || !Settings.enabled(KEY)) return false;
            String key = String.valueOf(threadKey);
            synchronized (LocalPins.class) {
                if (!offered.remove(key)) return false;
            }
            return keep(target, key);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't pin this chat", error);
            return false;
        }
    }

    /** Messenger's own count found the account's pins full. True means the chat was kept here, with no dialog. */
    public static boolean pinFull(Object threadKey) {
        try {
            Route target = route();
            if (target == null || threadKey == null || !Settings.enabled(KEY)) return false;
            return keep(target, String.valueOf(threadKey));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't pin this chat", error);
            return false;
        }
    }

    /** Messenger's unpin call asks this first. True means the chat was pinned here and the call stops. */
    public static boolean unpinning(Object threadKey) {
        try {
            Route target = route();
            if (target == null || threadKey == null || !Settings.enabled(KEY)) return false;
            synchronized (LocalPins.class) {
                if (!asked().remove(String.valueOf(threadKey))) return false;
                save();
            }
            changed(target, "local_pin_removed");
            return true;
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't unpin this chat", error);
            return false;
        }
    }

    private static boolean keep(Route target, String key) throws Throwable {
        synchronized (LocalPins.class) {
            asked();
            if (savedUnder == null) return false;
            pins.add(key);
            save();
        }
        changed(target, "local_pin_kept");
        return true;
    }

    /** Runs the list's own subscribe again, which reads it back through {@link #arrange}, and says what happened. */
    private static void changed(Route target, String message) {
        List<Object> live = new ArrayList<>();
        synchronized (LocalPins.class) {
            for (Iterator<WeakReference<Object>> it = suppliers.iterator(); it.hasNext(); ) {
                Object supplier = it.next().get();
                if (supplier == null) it.remove();
                else live.add(supplier);
            }
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            for (Object supplier : live) subscribe(target, supplier);
            Context context = Settings.appContext;
            if (context != null) Toast.makeText(context, new SettingsText(context).get(message), Toast.LENGTH_SHORT).show();
        });
    }

    private static void subscribe(Route target, Object supplier) {
        try {
            InboxRefresh.Route.of(target.refresh, supplier.getClass()).subscribe(supplier);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't refresh the chat list", error);
        }
    }

    /** False when this supplier was already there. */
    private static boolean remember(List<WeakReference<Object>> seen, Object supplier) {
        for (Iterator<WeakReference<Object>> it = seen.iterator(); it.hasNext(); ) {
            Object known = it.next().get();
            if (known == null) it.remove();
            else if (known == supplier) return false;
        }
        seen.add(new WeakReference<>(supplier));
        return true;
    }

    /** The pins for a chat menu or a tap. Someone acting on a chat asks for the account at once; the pause is for draws. */
    private static Set<String> asked() {
        noAccountUntil = 0;
        return saved();
    }

    /** A restored backup wrote the pins straight to the preferences, so the account's pins are read again next time. */
    static synchronized void forget() {
        pins = null;
        savedUnder = null;
        noAccountUntil = 0;
    }

    /** This account's pins in the order they were pinned. Empty, and not kept, until the account can be told, which is asked at most every RELOAD_MILLIS. */
    private static Set<String> saved() {
        if (pins != null) return pins;
        long now = android.os.SystemClock.uptimeMillis();
        if (now < noAccountUntil) return new LinkedHashSet<>();
        Context context = Settings.appContext;
        String user = context == null ? null : LocalSearchStore.currentUser(context.getDatabasePath(KEY).getParentFile());
        if (user == null || Settings.preferences == null) {
            noAccountUntil = now + RELOAD_MILLIS;
            return new LinkedHashSet<>();
        }
        LinkedHashSet<String> read = new LinkedHashSet<>();
        String text = Settings.preferences.getString(SAVED + user, "");
        for (String key : text.split("\n")) if (!key.isEmpty()) read.add(key);
        savedUnder = user;
        pins = read;
        return read;
    }

    private static void save() {
        if (savedUnder != null) Settings.preferences.edit().putString(SAVED + savedUnder, String.join("\n", pins)).apply();
    }

    private static Route route() throws ReflectiveOperationException {
        if (route != null) return route;
        String text = HostScreens.pinnedChatRoute();
        if (text == null || text.isEmpty()) return null;
        route = Route.of(text, LocalPins.class.getClassLoader());
        return route;
    }

    /**
     * What the patch proved, "key|flag|otherFlag|list|subscribe|listed|time", with each field as "Lowner;->name:type".
     * A route from before the chat list's time was proved has no time part, and its pins don't sort.
     */
    static final class Route {
        final Class<?> summary;
        final Field key;
        final Field flag;
        final Field otherFlag;
        final Field list;
        final String refresh;
        /** The summary's last activity as the chat list shows it, or null when the route doesn't name it. */
        final Field time;
        private final Method copyOf;

        private Route(Field key, Field flag, Field otherFlag, Field list, String refresh, Field time) throws NoSuchMethodException {
            this.summary = key.getDeclaringClass();
            this.key = key;
            this.flag = flag;
            this.otherFlag = otherFlag;
            this.list = list;
            this.refresh = refresh;
            this.time = time;
            this.copyOf = list.getType().getMethod("copyOf", Collection.class);
        }

        static Route of(String text, ClassLoader loader) throws ReflectiveOperationException {
            String[] parts = text.split("\\|", -1);
            if (parts.length != 6 && parts.length != 7) throw new IllegalStateException("The pinned chat route has the wrong shape");
            Field key = field(parts[0], loader);
            Field time = parts.length == 7 ? field(parts[6], loader) : null;
            if (time != null && (time.getType() != long.class || time.getDeclaringClass() != key.getDeclaringClass()))
                throw new IllegalStateException("The pinned chat route's time isn't the chat's own long");
            return new Route(key, field(parts[1], loader), field(parts[2], loader), field(parts[3], loader),
                parts[4] + "|" + parts[5], time);
        }

        private static Field field(String reference, ClassLoader loader) throws ReflectiveOperationException {
            int arrow = reference.indexOf(";->");
            int colon = reference.indexOf(':', arrow);
            if (!reference.startsWith("L") || arrow < 0 || colon < 0) throw new IllegalStateException("The pinned chat route has the wrong shape");
            String owner = reference.substring(1, arrow).replace('/', '.');
            Field field = Class.forName(owner, false, loader).getDeclaredField(reference.substring(arrow + 3, colon));
            field.setAccessible(true);
            return field;
        }

        String key(Object row) throws IllegalAccessException {
            return String.valueOf(key.get(row));
        }

        Object copyOf(List<Object> rows) throws ReflectiveOperationException {
            try {
                return copyOf.invoke(null, rows);
            } catch (InvocationTargetException error) {
                if (error.getCause() instanceof RuntimeException) throw (RuntimeException) error.getCause();
                throw error;
            }
        }
    }
}
