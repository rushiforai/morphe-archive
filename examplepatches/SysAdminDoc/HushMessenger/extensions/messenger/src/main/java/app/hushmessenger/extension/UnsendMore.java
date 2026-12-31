package app.hushmessenger.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Unsend several messages (#207). The confirm dialog Messenger shows for Unsend gets a third button, Pick more, which
 * lists your messages from the ones the open chat has loaded, encrypted chats included, with the one you held already
 * ticked and a Select all button. Unsend then unsends the ticked ones one after another through the same call the
 * dialog's own Unsend button makes, each one waiting for Messenger's answer to the last, and a toast says how many went.
 * Only messages Messenger's own can-unsend check would let you unsend are listed. Scrolling up in the chat first loads
 * older ones into the list.
 */
public final class UnsendMore {
    static final String KEY = "unsend_more";
    static final String BUTTON = "unsend_more_button";
    static final String TITLE = "unsend_more_title";
    static final String ALL = "unsend_more_all";
    static final String NONE = "unsend_more_none";
    static final String GO = "unsend_more_go";
    static final String NO_TEXT = "unsend_more_no_text";
    static final String DONE = "unsend_more_done";
    static final String STOPPED = "unsend_more_stopped";

    static final String DIALOG = "com.facebook.messaging.deletemessage.ui.UnsendMessageDialogFragment";
    static final String MESSAGE = "com.facebook.messaging.model.messages.Message";
    static final String THREAD_KEY = "com.facebook.messaging.model.threadkey.ThreadKey";
    private static final String SHOWN_DIALOG = "android.app.Dialog";

    /** The most messages the picker lists. */
    static final int LIMIT = 500;
    /** How long one unsend gets to answer before the rest are left alone. */
    static final long WAIT_MS = 30_000;
    /** The pause between one unsend's answer and the next unsend, so Messenger's own bookkeeping for the last is done. */
    static final long GAP_MS = 400;
    /**
     * How far the search for the chat's list goes from its view, and how much it reads, all of it on the main thread.
     * The list's adapter is read first: 591 keeps the rows in its binder, two objects down, and the view's own objects
     * used up the whole budget before the search got there (#429, #398).
     */
    static final int LIST_DEPTH = 4;
    static final int LIST_OBJECTS = 1500;
    /**
     * How far into one list item the search for its message goes, and how much of it it reads. 591's chat rows keep
     * their message four objects down (holder, render info, row component, row model), past the three 0.35.0 went to,
     * next to the holder's component tree with dozens of fields of its own, which a search going level by level read
     * all of first (#429, #398).
     */
    static final int ITEM_DEPTH = 5;
    static final int ITEM_OBJECTS = 800;
    /** The longest one list may be to be read at all, and the time the whole search gets. */
    static final int MOST_ITEMS = 5000;
    static final long SEARCH_NANOS = 600_000_000L;
    /** How many items of one class may show no message before the class's nearest-message path stops being looked for. */
    private static final int PATH_TRIES = 3;
    /**
     * Set by a caller on the main thread for one search: what the search reached, in counts and class names only, for
     * that caller's log line when it finds nothing. Null otherwise.
     */
    static StringBuilder trace;
    /** How many of a collection's items the trace checks for a message of the kind at all. */
    private static final int TRACED_ITEMS = 6;
    /** The most characters of a message one picker line shows. */
    static final int LINE = 80;

    private UnsendMore() { }

    /** What the patch's stubs read off a message. Tests swap it. */
    interface Reader {
        String idOf(Object message);
        String textOf(Object message);
        /** The sender's user id when Messenger's can-unsend check lets the message through, or null. */
        String senderOf(Object message);
    }

    static Reader reader = new Reader() {
        @Override public String idOf(Object message) { return UnsendMore.messageId(message); }
        @Override public String textOf(Object message) { return UnsendMore.text(message); }
        @Override public String senderOf(Object message) { return UnsendMore.sender(message); }
    };

    /** Messenger's unsend for one message. Tests swap it. */
    interface Unsender {
        void send(Object dialog, Context context, Object message);
    }

    static Unsender unsender = (dialog, context, message) -> unsend(dialog, context, message);

    /** The batch that's unsending now, or null. Only touched on the main thread. */
    static Batch running;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // --- Hooks. ---

    /** The Unsend dialog's middle button label, or null for no button: any other dialog, or the switch off. Never throws. */
    public static String label(Object dialog) {
        try {
            if (!isUnsendDialog(dialog) || !Settings.enabled(KEY)) return null;
            Context context = Settings.appContext;
            return context == null ? SettingsText.ENGLISH.get(BUTTON) : new SettingsText(context).get(BUTTON);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't label Pick more", error);
            return null;
        }
    }

    /**
     * The confirm dialog's middle button was tapped. For the Unsend dialog with the switch on, opens the picker and
     * answers true. Messenger's own handler does nothing for it either way. Never throws.
     */
    public static boolean picked(Object dialog) {
        try {
            if (!isUnsendDialog(dialog) || !Settings.enabled(KEY)) return false;
            Object pressed = StrangerSend.held(dialog, MESSAGE);
            Activity activity = activityOf(dialog);
            if (pressed == null || activity == null) {
                Settings.hookFailed(KEY, "Can't find the message or its chat", new IllegalStateException("no message or activity"));
                return false;
            }
            show(dialog, activity, picks(activity.getWindow().getDecorView(), pressed));
            return true;
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't list your messages", error);
            return false;
        }
    }

    /** An unsend answered, from any thread: [worked] non-zero when it went through. Only a batch's own unsend counts. */
    public static void finished(Object callback, int worked) {
        try {
            MAIN.post(() -> answered(worked != 0));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't hear back from an unsend", error);
        }
    }

    // --- The stubs the patch fills in. ---

    /** Messenger's unsend for [message], with the account, controller and flags the Unsend [dialog] holds. */
    static void unsend(Object dialog, Object context, Object message) { }

    /** The id Messenger's unsend sends for [message]. */
    static String messageId(Object message) { return null; }

    /** [message]'s text, or null when it has none. */
    static String text(Object message) { return null; }

    /** The id of [message]'s sender when Messenger's can-unsend check lets it through, or null. */
    static String sender(Object message) { return null; }

    // --- The picker. ---

    /** One line in the picker. */
    static final class Pick {
        final Object message;
        final String id;
        final String line;
        final boolean pressed;

        Pick(Object message, String id, String line, boolean pressed) {
            this.message = message;
            this.id = id;
            this.line = line;
            this.pressed = pressed;
        }
    }

    static boolean isUnsendDialog(Object dialog) {
        return dialog != null && DIALOG.equals(dialog.getClass().getName());
    }

    /**
     * The messages the picker offers, in the chat list's order: the one you held, and each other one in the list from the
     * same sender in the same chat that Messenger's check would let you unsend. The one you held is always there.
     */
    static List<Pick> picks(View root, Object pressed) throws IllegalAccessException {
        String pressedId = reader.idOf(pressed);
        String me = reader.senderOf(pressed);
        Object chat = StrangerSend.held(pressed, THREAD_KEY);
        Map<String, Pick> found = new LinkedHashMap<>();
        if (pressedId != null) {
            for (Object message : chatMessages(root, pressedId)) {
                String id = reader.idOf(message);
                if (id == null || found.containsKey(id)) continue;
                boolean held = id.equals(pressedId);
                if (!held && (me == null || !me.equals(reader.senderOf(message)))) continue;
                if (!held && chat != null && !chat.equals(StrangerSend.held(message, THREAD_KEY))) continue;
                found.put(id, new Pick(message, id, reader.textOf(message), held));
                if (found.size() >= LIMIT) break;
            }
        }
        List<Pick> picks = new ArrayList<>(found.values());
        if (pressedId == null || !found.containsKey(pressedId)) picks.add(0, new Pick(pressed, pressedId, reader.textOf(pressed), true));
        return picks;
    }

    private static String line(String text, SettingsText words) {
        if (text == null || text.trim().isEmpty()) return words.get(NO_TEXT);
        String flat = text.trim().replaceAll("\\s+", " ");
        return flat.length() <= LINE ? flat : flat.substring(0, LINE - 3) + "...";
    }

    static void show(Object dialog, Activity activity, List<Pick> picks) {
        SettingsText words = new SettingsText(activity);
        CharSequence[] lines = new CharSequence[picks.size()];
        boolean[] ticked = new boolean[picks.size()];
        for (int i = 0; i < picks.size(); i++) {
            lines[i] = line(picks.get(i).line, words);
            ticked[i] = picks.get(i).pressed;
        }
        AlertDialog[] shown = new AlertDialog[1];
        AlertDialog picker = new AlertDialog.Builder(activity)
            .setTitle(words.get(TITLE))
            .setMultiChoiceItems(lines, ticked, (unused, which, on) -> {
                ticked[which] = on;
                refresh(shown[0], ticked, words);
            })
            .setPositiveButton(words.get(GO), (unused, which) -> {
                List<Object> chosen = new ArrayList<>();
                for (int i = 0; i < picks.size(); i++) if (ticked[i]) chosen.add(picks.get(i).message);
                if (!chosen.isEmpty()) start(dialog, activity, chosen);
            })
            .setNegativeButton(android.R.string.cancel, null)
            .setNeutralButton(words.get(ALL), null)
            .create();
        shown[0] = picker;
        // The Select all button changes the ticks instead of closing the picker.
        picker.setOnShowListener(unused -> {
            Button all = picker.getButton(DialogInterface.BUTTON_NEUTRAL);
            if (all != null) all.setOnClickListener(view -> {
                boolean every = allTicked(ticked);
                ListView list = picker.getListView();
                for (int i = 0; i < ticked.length; i++) {
                    ticked[i] = !every;
                    if (list != null) list.setItemChecked(i, !every);
                }
                refresh(picker, ticked, words);
            });
            refresh(picker, ticked, words);
        });
        ChatJump.showOverChat(picker, activity);
    }

    private static boolean allTicked(boolean[] ticked) {
        for (boolean on : ticked) if (!on) return false;
        return true;
    }

    private static void refresh(AlertDialog picker, boolean[] ticked, SettingsText words) {
        if (picker == null) return;
        boolean any = false;
        for (boolean on : ticked) any |= on;
        Button go = picker.getButton(DialogInterface.BUTTON_POSITIVE);
        if (go != null) go.setEnabled(any);
        Button all = picker.getButton(DialogInterface.BUTTON_NEUTRAL);
        if (all != null) all.setText(words.get(allTicked(ticked) ? NONE : ALL));
    }

    // --- The batch. ---

    static final class Batch {
        final Object dialog;
        final Context context;
        final List<Object> messages;
        int next;
        int unsent;
        boolean waiting;
        final Runnable expired = () -> expired(this);

        Batch(Object dialog, Context context, List<Object> messages) {
            this.dialog = dialog;
            this.context = context;
            this.messages = messages;
        }
    }

    /** Starts unsending [messages], one at a time. A batch already running is left to finish first. */
    static void start(Object dialog, Context context, List<Object> messages) {
        if (running != null) return;
        Batch batch = new Batch(dialog, context, new ArrayList<>(messages));
        running = batch;
        step(batch);
    }

    private static void step(Batch batch) {
        if (running != batch) return;
        if (batch.next >= batch.messages.size()) {
            end(batch, false);
            return;
        }
        Object message = batch.messages.get(batch.next++);
        batch.waiting = true;
        MAIN.postDelayed(batch.expired, WAIT_MS);
        try {
            unsender.send(batch.dialog, batch.context, message);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't unsend a message", error);
            end(batch, true);
        }
    }

    private static void answered(boolean worked) {
        Batch batch = running;
        if (batch == null || !batch.waiting) return;
        batch.waiting = false;
        MAIN.removeCallbacks(batch.expired);
        if (!worked) {
            end(batch, true);
            return;
        }
        batch.unsent++;
        MAIN.postDelayed(() -> step(batch), GAP_MS);
    }

    private static void expired(Batch batch) {
        if (running == batch && batch.waiting) end(batch, true);
    }

    private static void end(Batch batch, boolean stopped) {
        if (running == batch) running = null;
        MAIN.removeCallbacks(batch.expired);
        SettingsText words = new SettingsText(batch.context);
        Toast.makeText(batch.context, words.get(stopped ? STOPPED : DONE, batch.unsent, batch.messages.size()), Toast.LENGTH_SHORT).show();
    }

    // --- Finding the chat's messages. ---

    /** The Activity a fragment is shown in: its dialog's, or one it or what it holds keeps. */
    static Activity activityOf(Object fragment) throws IllegalAccessException {
        Object shown = StrangerSend.held(fragment, SHOWN_DIALOG);
        if (shown instanceof Dialog) {
            Activity activity = ChatJump.activity(((Dialog) shown).getContext());
            if (activity != null) return activity;
        }
        Map<Class<?>, Field[]> cache = new HashMap<>();
        for (Object value : fieldValues(fragment, cache)) {
            if (value instanceof Activity) return (Activity) value;
        }
        for (Object value : fieldValues(fragment, cache)) {
            if (value == null || !walkable(value)) continue;
            for (Object held : fieldValues(value, cache)) if (held instanceof Activity) return (Activity) held;
        }
        return null;
    }

    /**
     * The messages of the chat list under [root] that holds [pressedId]'s message, in the list's order, or none. A chat
     * list is a RecyclerView, and the list its adapter shows is the longest one reachable from it whose items lead to
     * that message. Each item's message is where the held message's item keeps its own, or else the nearest one.
     */
    static List<Object> chatMessages(View root, String pressedId) {
        return chatItems(root, UnsendMore::isMessage, message -> pressedId.equals(reader.idOf(message)));
    }

    /**
     * The [kind] of item a chat list under [root] shows, in the list's order, from the list whose items lead to one
     * [first] takes, or none. The longest such list wins. Unsend several messages and Delete messages' Select all both
     * read the chat this way.
     */
    static List<Object> chatItems(View root, Kind kind, Wanted first) {
        long until = System.nanoTime() + SEARCH_NANOS;
        Map<Class<?>, Field[]> cache = new HashMap<>();
        List<Object> best = Collections.emptyList();
        StringBuilder seen = trace;
        List<View> lists = lists(root);
        if (seen != null) seen.append(lists.size()).append(" list(s)");
        for (View list : lists) {
            Object adapter = adapterOf(list, cache);
            List<Object[]> found = collections(list, adapter, cache, until);
            if (seen != null) {
                seen.append("; ").append(list.getClass().getName()).append(": ").append(found.size()).append(" collection(s)");
                if (adapter != null) seen.append(", adapter ").append(adapter.getClass().getName()).append(" of ").append(itemCount(adapter));
            }
            for (Object[] items : found) {
                List<Object> messages = messagesIn(items, kind, first, cache, until);
                if (messages != null && messages.size() > best.size()) best = messages;
                if (seen != null) traced(seen, items, messages, kind, cache, until);
            }
        }
        if (seen != null && System.nanoTime() >= until) seen.append("; out of time");
        return best;
    }

    /** One collection in the trace: its size, its first item's class, and how many of its first items reach any message. */
    private static void traced(StringBuilder seen, Object[] items, List<Object> messages, Kind kind, Map<Class<?>, Field[]> cache, long until) {
        if (items.length < 2 || seen.length() > 1500) return;
        Object firstItem = null;
        for (Object item : items) {
            if (item != null) {
                firstItem = item;
                break;
            }
        }
        int reach = 0, checked = 0;
        for (Object item : items) {
            if (item == null) continue;
            if (checked++ >= TRACED_ITEMS) break;
            if (kind.is(item) || (System.nanoTime() < until && nearest(item, kind, cache) != null)) reach++;
        }
        seen.append(", ").append(items.length).append(" of ").append(firstItem == null ? "nothing" : firstItem.getClass().getName())
            .append(" (").append(reach).append(" of ").append(Math.min(checked, TRACED_ITEMS)).append(" reach a message")
            .append(messages == null ? "" : ", " + messages.size() + " led by the picked one").append(")");
    }

    private static List<View> lists(View root) {
        List<View> found = new ArrayList<>();
        ArrayDeque<View> todo = new ArrayDeque<>();
        if (root != null) todo.add(root);
        while (!todo.isEmpty()) {
            View view = todo.poll();
            if (!view.isShown()) continue;
            if (ChatJump.isList(view.getClass())) found.add(view);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) todo.add(group.getChildAt(i));
            }
        }
        return found;
    }

    /**
     * Every collection and array reachable from [list]'s own fields, without going into views or collections, the ones
     * behind its [adapter] (one of those fields, or null) first.
     */
    private static List<Object[]> collections(View list, Object adapter, Map<Class<?>, Field[]> cache, long until) {
        List<Object[]> found = new ArrayList<>();
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        ArrayDeque<Object> todo = new ArrayDeque<>();
        ArrayDeque<Integer> depths = new ArrayDeque<>();
        seen.put(list, true);
        if (adapter != null) {
            seen.put(adapter, true);
            todo.add(adapter);
            depths.add(1);
        }
        todo.add(list);
        depths.add(0);
        while (!todo.isEmpty() && seen.size() < LIST_OBJECTS && System.nanoTime() < until) {
            Object object = todo.poll();
            int depth = depths.poll();
            for (Object value : fieldValues(object, cache)) {
                if (value == null || seen.put(value, true) != null) continue;
                Object[] items = items(value);
                if (items != null) {
                    if (items.length > 0 && items.length <= MOST_ITEMS) found.add(items);
                } else if (depth + 1 < LIST_DEPTH && walkable(value)) {
                    todo.add(value);
                    depths.add(depth + 1);
                }
            }
        }
        return found;
    }

    /**
     * The adapter among [list]'s own fields, or null: the one object with an item count and a view type per position.
     * Messenger renames RecyclerView's own classes and fields but keeps those two methods' names.
     */
    private static Object adapterOf(View list, Map<Class<?>, Field[]> cache) {
        for (Object value : fieldValues(list, cache)) {
            if (value != null && isAdapter(value.getClass())) return value;
        }
        return null;
    }

    private static boolean isAdapter(Class<?> type) {
        try {
            return type.getMethod("getItemCount").getReturnType() == int.class
                && type.getMethod("getItemViewType", int.class).getReturnType() == int.class;
        } catch (NoSuchMethodException | LinkageError | RuntimeException no) {
            return false;
        }
    }

    /** For the trace: how many rows [adapter] says the list has, or -1. */
    private static int itemCount(Object adapter) {
        try {
            Method count = adapter.getClass().getMethod("getItemCount");
            count.setAccessible(true);
            return (Integer) count.invoke(adapter);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException unreadable) {
            return -1;
        }
    }

    /** A collection's or an array's items, or null for anything else. A collection Messenger is changing gives none. */
    private static Object[] items(Object value) {
        try {
            if (value instanceof Collection) return ((Collection<?>) value).toArray();
            if (value instanceof Object[]) return ((Object[]) value).clone();
        } catch (RuntimeException changing) {
            return new Object[0];
        }
        return null;
    }

    /** [items]' messages of [kind] when one of them leads to one [first] takes, else null. */
    private static List<Object> messagesIn(Object[] items, Kind kind, Wanted first, Map<Class<?>, Field[]> cache, long until) {
        Nearest nearest = new Nearest(kind, cache);
        Object start = heldItem(items, first, nearest, until);
        List<Field> path = start == null ? null : pathTo(start, kind, first, cache);
        Class<?> pathFrom = start == null ? null : start.getClass();
        for (int i = 0; path == null && i < items.length; i++) {
            if (System.nanoTime() >= until) return null;
            Object item = items[i];
            List<Field> found = item == null ? null : pathTo(item, kind, first, cache);
            if (found != null) {
                path = found;
                pathFrom = item.getClass();
            }
        }
        if (path == null) return null;
        List<Object> messages = new ArrayList<>();
        IdentityHashMap<Object, Boolean> listed = new IdentityHashMap<>();
        for (Object item : items) {
            if (item == null) continue;
            Object message = item.getClass() == pathFrom ? along(item, kind, path, cache, until) : NOT_ALONG;
            if (message == NOT_ALONG) {
                message = nearest.of(item);
                if (message == null && System.nanoTime() < until) message = nearest(item, kind, cache);
            }
            if (message != null && listed.put(message, true) == null) messages.add(message);
        }
        return messages;
    }

    /** What along() gives for an item the path doesn't go into at all. */
    private static final Object NOT_ALONG = new Object();

    /**
     * [item]'s message along [path], else the nearest one below the last object the path reached in it, else null, or
     * NOT_ALONG when the path's first field doesn't read. 591 rows of one holder class hold components of several
     * classes (a text, a photo, a date line), so the held row's path stops at another row's component, and the search
     * goes on from there and never back up through what all the rows share (#429, #398).
     */
    private static Object along(Object item, Kind kind, List<Field> path, Map<Class<?>, Field[]> cache, long until) {
        Object value = item;
        int went = 0;
        for (Field field : path) {
            Object next = read(value, field);
            if (next == null) break;
            value = next;
            went++;
        }
        if (kind.is(value)) return value;
        if (went == 0) return NOT_ALONG;
        if (System.nanoTime() >= until) return null;
        Step found = search(value, kind, cache, message -> true, ITEM_DEPTH - went);
        return found == null ? null : found.value;
    }

    /** [field] of [value], or null when it isn't [value]'s or doesn't read. */
    private static Object read(Object value, Field field) {
        if (value == null || !field.getDeclaringClass().isInstance(value)) return null;
        try {
            return field.get(value);
        } catch (IllegalAccessException | RuntimeException unreadable) {
            return null;
        }
    }

    /**
     * The first of [items] whose nearest message is one [first] takes, reading each class's path to its nearest message
     * once and following it for the rest of the class, so a long list costs one deep search per class, not per item.
     */
    private static Object heldItem(Object[] items, Wanted first, Nearest nearest, long until) {
        for (Object item : items) {
            if (item == null) continue;
            if (System.nanoTime() >= until) return null;
            Object message = nearest.of(item);
            if (message != null && first.is(message)) return item;
        }
        return null;
    }

    /** Each item class's fields to its nearest message, found from the first few items of the class that have one. */
    private static final class Nearest {
        final Kind kind;
        final Map<Class<?>, Field[]> cache;
        final Map<Class<?>, List<Field>> paths = new HashMap<>();
        final Map<Class<?>, Integer> misses = new HashMap<>();

        Nearest(Kind kind, Map<Class<?>, Field[]> cache) {
            this.kind = kind;
            this.cache = cache;
        }

        /** [item]'s message along its class's path, or null. */
        Object of(Object item) {
            Class<?> type = item.getClass();
            List<Field> path = paths.get(type);
            if (path == null) {
                int missed = misses.getOrDefault(type, 0);
                if (missed >= PATH_TRIES) return null;
                path = pathTo(item, kind, message -> true, cache);
                if (path == null) {
                    misses.put(type, missed + 1);
                    return null;
                }
                paths.put(type, path);
            }
            return follow(item, kind, path);
        }
    }

    /** The fields from [item] to the message of [kind] that [first] takes (none when the item is it), or null. */
    private static List<Field> pathTo(Object item, Kind kind, Wanted first, Map<Class<?>, Field[]> cache) {
        Step found = search(item, kind, cache, first);
        if (found == null) return null;
        List<Field> path = new ArrayList<>();
        for (Step at = found; at.via != null; at = at.from) path.add(0, at.via);
        return path;
    }

    private static Object nearest(Object item, Kind kind, Map<Class<?>, Field[]> cache) {
        Step found = search(item, kind, cache, message -> true);
        return found == null ? null : found.value;
    }

    private static Object follow(Object item, Kind kind, List<Field> path) {
        Object value = item;
        for (Field field : path) {
            value = read(value, field);
            if (value == null) return null;
        }
        return kind.is(value) ? value : null;
    }

    /** Which objects a chat list's search stops at. */
    interface Kind {
        boolean is(Object value);
    }

    interface Wanted {
        boolean is(Object message);
    }

    /**
     * One object a search reached, with the field and object it came through, and its cost: every object the objects
     * on its way led to, so one reached through narrow objects comes before one behind a wide one.
     */
    private static final class Step {
        final Object value;
        final Step from;
        final Field via;
        final int depth;
        final int cost;
        final int order;

        Step(Object value, Step from, Field via, int depth, int cost, int order) {
            this.value = value;
            this.from = from;
            this.via = via;
            this.depth = depth;
            this.cost = cost;
            this.order = order;
        }
    }

    private static final Comparator<Step> CHEAPEST = (a, b) -> a.cost != b.cost ? Integer.compare(a.cost, b.cost) : Integer.compare(a.order, b.order);

    private static Step search(Object item, Kind kind, Map<Class<?>, Field[]> cache, Wanted wanted) {
        return search(item, kind, cache, wanted, ITEM_DEPTH);
    }

    /**
     * The nearest message of [kind] in [item] that [wanted] takes, at most [depth] objects down, not going into messages,
     * views or collections. Nearest is cheapest: a 591 row's holder keeps its message behind a render info of two fields,
     * next to a component tree of dozens, and level by level the search read the whole tree before the render info's
     * component and ran out (#429, #398).
     */
    private static Step search(Object item, Kind kind, Map<Class<?>, Field[]> cache, Wanted wanted, int depth) {
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        PriorityQueue<Step> todo = new PriorityQueue<>(16, CHEAPEST);
        List<Object> values = new ArrayList<>();
        List<Field> vias = new ArrayList<>();
        int order = 0;
        seen.put(item, true);
        todo.add(new Step(item, null, null, 0, 0, order++));
        while (!todo.isEmpty() && seen.size() <= ITEM_OBJECTS) {
            Step step = todo.poll();
            if (kind.is(step.value)) {
                if (wanted.is(step.value)) return step;
                continue;
            }
            if (step.depth >= depth || items(step.value) != null) continue;
            values.clear();
            vias.clear();
            for (Field field : readable(step.value.getClass(), cache)) {
                Object value;
                try {
                    value = field.get(step.value);
                } catch (IllegalAccessException | RuntimeException unreadable) {
                    continue;
                }
                if (value == null || !walkable(value) || seen.put(value, true) != null) continue;
                values.add(value);
                vias.add(field);
            }
            int cost = step.cost + values.size();
            for (int i = 0; i < values.size(); i++) todo.add(new Step(values.get(i), step, vias.get(i), step.depth + 1, cost, order++));
        }
        return null;
    }

    static boolean isMessage(Object value) {
        return value != null && MESSAGE.equals(value.getClass().getName());
    }

    private static boolean walkable(Object value) {
        return !(value instanceof CharSequence || value instanceof Number || value instanceof Boolean || value instanceof Character
            || value instanceof Class || value instanceof Enum || value instanceof Context || value instanceof Thread
            || value instanceof View || value instanceof Handler || value instanceof Looper || value instanceof Field);
    }

    static List<Object> fieldValues(Object object, Map<Class<?>, Field[]> cache) {
        List<Object> values = new ArrayList<>();
        for (Field field : readable(object.getClass(), cache)) {
            try {
                values.add(field.get(object));
            } catch (IllegalAccessException | RuntimeException unreadable) {
                // One field that won't read doesn't stop the search.
            }
        }
        return values;
    }

    /** [type]'s own reference fields and its superclasses', up to the platform's classes. */
    private static Field[] readable(Class<?> type, Map<Class<?>, Field[]> cache) {
        Field[] known = cache.get(type);
        if (known != null) return known;
        List<Field> kept = new ArrayList<>();
        for (Class<?> at = type; at != null && !ChatJump.platform(at.getName()); at = at.getSuperclass()) {
            try {
                for (Field field : at.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                    field.setAccessible(true);
                    kept.add(field);
                }
            } catch (LinkageError | RuntimeException missing) {
                // A class whose field types aren't all loadable has nothing to give.
            }
        }
        Field[] fields = kept.toArray(new Field[0]);
        cache.put(type, fields);
        return fields;
    }

    /** For tests: the lines [picks] would show, in order. */
    static List<String> lines(List<Pick> picks, SettingsText words) {
        String[] lines = new String[picks.size()];
        for (int i = 0; i < picks.size(); i++) lines[i] = line(picks.get(i).line, words);
        return Arrays.asList(lines);
    }
}
