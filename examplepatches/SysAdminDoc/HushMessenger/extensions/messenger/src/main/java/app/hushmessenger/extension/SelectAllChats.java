package app.hushmessenger.extension;

import android.content.Context;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * Select all chats (#207). Messenger's Select chats lets you tap chats one by one, and its top bar then offers Delete,
 * Archive and Hide for the ones you picked. This adds a Select all button to that bar.
 *
 * <p>Each time the chat list redraws while you pick, Messenger's selection broadcast hands {@link #seen} the selection
 * state, the chats it loaded and the names it keeps them under. The bar asks {@link #label} and {@link #icon} for the
 * button while it builds its buttons, and its tap handler hands a tap on the button to {@link #tapped}, which adds every
 * loaded chat's thread key to the selection and has Messenger redraw, the same two steps a tap on one chat takes. With
 * every chat picked already, the button reads Unselect all and clears the selection instead. Messenger itself picks a
 * whole community folder the same way.
 */
public final class SelectAllChats {
    static final String KEY = "select_all_chats";
    /** The button's id in the bar, which its tap comes back with. The patch builds the button under the same name. */
    static final String BUTTON_ID = "HushSelectAllButton";
    static final String SELECT_ALL = "select_all_chats_all";
    static final String UNSELECT_ALL = "select_all_chats_none";

    private static WeakReference<Object> state = new WeakReference<>(null);
    private static WeakReference<Object> threads = new WeakReference<>(null);
    /** The selection field, the redraw call, the picking flag and a chat's thread key field, from the patch. */
    private static String[] names = new String[0];

    private SelectAllChats() { }

    /** From the selection broadcast while you pick: the selection state, the loaded chats, and their names. Never throws. */
    public static void seen(Object selection, Object chats, String fieldNames) {
        try {
            if (selection == null || chats == null || fieldNames == null) return;
            String[] split = fieldNames.split(",");
            if (split.length != 4) return;
            synchronized (SelectAllChats.class) {
                state = new WeakReference<>(selection);
                threads = new WeakReference<>(chats);
                names = split;
            }
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't read the chats you're picking", error);
        }
    }

    /**
     * From the bar while it builds its buttons, with what it was handed for the chats you picked: the button's label,
     * or null for no button. There's one only while you pick chats with the switch on. Never throws.
     */
    public static String label(Object config) {
        try {
            if (config == null || !Settings.enabled(KEY)) return null;
            Picking now = picking();
            if (now == null) return null;
            Context context = Settings.appContext;
            String id = now.everyChat() ? UNSELECT_ALL : SELECT_ALL;
            return (context == null ? new SettingsText(Locale.ENGLISH) : new SettingsText(context)).get(id);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't add the Select all button", error);
            return null;
        }
    }

    /** The button's icon, Messenger's filled check once every chat is picked and its empty one until then. Never throws. */
    public static Object icon(Object some, Object every) {
        try {
            Picking now = picking();
            return now != null && now.everyChat() ? every : some;
        } catch (Throwable error) {
            return some;
        }
    }

    /** From the bar's tap handler with the tapped button's id. True when it was the Select all button. Never throws. */
    public static boolean tapped(String id) {
        if (!BUTTON_ID.equals(id)) return false;
        try {
            Picking now = picking();
            if (now != null) now.toggle();
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't select all chats", error);
        }
        return true;
    }

    /** What's being picked right now, or null when you aren't picking chats. */
    private static Picking picking() throws ReflectiveOperationException {
        Object held;
        Object chats;
        String[] known;
        synchronized (SelectAllChats.class) {
            held = state.get();
            chats = threads.get();
            known = names;
        }
        if (held == null || !(chats instanceof List) || known.length != 4) return null;
        Field mode = field(held.getClass(), known[2]);
        if (mode.getType() != boolean.class || !mode.getBoolean(held)) return null;
        Object picked = field(held.getClass(), known[0]).get(held);
        if (!(picked instanceof Collection)) return null;
        Method redraw = redraw(held.getClass(), known[1]);
        List<Object> keys = new ArrayList<>();
        Field key = null;
        for (Object chat : (List<?>) chats) {
            if (chat == null) continue;
            if (key == null || !key.getDeclaringClass().isInstance(chat)) key = field(chat.getClass(), known[3]);
            Object value = key.get(chat);
            if (value != null && !keys.contains(value)) keys.add(value);
        }
        @SuppressWarnings("unchecked")
        Collection<Object> selection = (Collection<Object>) picked;
        return new Picking(held, selection, redraw, keys);
    }

    /** The selection, the chats loaded in the list, and the call that redraws both. */
    private static final class Picking {
        final Object state;
        final Collection<Object> selection;
        final Method redraw;
        final List<Object> keys;

        Picking(Object state, Collection<Object> selection, Method redraw, List<Object> keys) {
            this.state = state;
            this.selection = selection;
            this.redraw = redraw;
            this.keys = keys;
        }

        /** Whether every loaded chat is picked. An empty list never counts, so the button starts as Select all. */
        boolean everyChat() {
            return !keys.isEmpty() && selection.containsAll(keys);
        }

        /** Picks every loaded chat, or with every one picked already, clears the selection. Then Messenger redraws. */
        void toggle() throws ReflectiveOperationException {
            if (everyChat()) {
                selection.clear();
            } else {
                for (Object key : keys) {
                    if (!selection.contains(key)) selection.add(key);
                }
            }
            redraw.invoke(null, state);
        }
    }

    /** The instance field called [name] on [type] or a class it extends. */
    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> at = type; at != null && at != Object.class; at = at.getSuperclass()) {
            for (Field found : at.getDeclaredFields()) {
                if (found.getName().equals(name) && !Modifier.isStatic(found.getModifiers())) {
                    found.setAccessible(true);
                    return found;
                }
            }
        }
        throw new NoSuchFieldException(type.getName() + "." + name);
    }

    /** The state's static redraw call, taking the state alone. */
    private static Method redraw(Class<?> type, String name) throws NoSuchMethodException {
        for (Method found : type.getDeclaredMethods()) {
            Class<?>[] takes = found.getParameterTypes();
            if (found.getName().equals(name) && Modifier.isStatic(found.getModifiers()) && takes.length == 1 && takes[0] == type
                && found.getReturnType() == void.class) {
                found.setAccessible(true);
                return found;
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    static synchronized void resetForTests() {
        state = new WeakReference<>(null);
        threads = new WeakReference<>(null);
        names = new String[0];
    }
}
