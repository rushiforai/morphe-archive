package app.hushmessenger.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Forward several messages (#398). Holding a message and tapping Forward lists the messages the open chat has loaded,
 * anyone's, with the one you held already ticked and a Select all button. Forward then opens Messenger's own forward
 * screen for each ticked one in turn, oldest first: the next one opens when you come back to the chat from the last,
 * whether you sent it or backed out. You pick who gets each one and tap Send yourself, so nothing goes out on its own.
 * With only the held message loaded, or with the switch off, Forward works as it always did.
 */
public final class ForwardSeveral {
    static final String KEY = "forward_several";
    static final String TITLE = "forward_several_title";
    static final String GO = "forward_several_go";
    static final String STEP = "forward_several_step";
    static final String STOPPED = "forward_several_stopped";

    /** How long the forward screen gets to come up before the rest are left alone. */
    static final long OPEN_MS = 10_000;
    /** The pause between coming back to the chat and the next forward screen, so the last one has finished closing. */
    static final long GAP_MS = 600;

    private ForwardSeveral() { }

    /** What the patch's stubs read and make. Tests swap it. */
    interface Reader {
        Object messageOf(Object event);
        String idOf(Object message);
        Object eventFor(Object held, Object message);
        boolean isMessage(Object value);
        long sentAt(Object message);
    }

    static Reader reader = new Reader() {
        @Override public Object messageOf(Object event) { return ForwardSeveral.message(event); }
        @Override public String idOf(Object message) { return ForwardSeveral.messageId(message); }
        @Override public Object eventFor(Object held, Object message) { return ForwardSeveral.event(held, message); }
        @Override public boolean isMessage(Object value) { return ForwardSeveral.isMessage(value); }
        @Override public long sentAt(Object message) { return ForwardSeveral.sentAt(message); }
    };

    /** Messenger's forward screen for one event. Tests swap it. */
    interface Opener {
        void launch(Forward forward, Object event);
    }

    static Opener opener = (forward, event) -> {
        opening = true;
        try {
            open(forward.context, forward.session, forward.chat, forward.adapter, event);
        } finally {
            opening = false;
        }
    };

    /** True while the extension itself opens a forward screen, so the hook lets that one through. Main thread only. */
    static boolean opening;

    /** The batch that's forwarding now, or null. Only touched on the main thread. */
    static Batch running;

    private static Application watched;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // --- Hook. ---

    /**
     * The chat's Forward for [event], with what Messenger's opener got. With the switch on and other messages loaded,
     * shows the picker and answers non-zero, so the opener stops; zero lets Messenger's own forward go on. Never throws.
     */
    public static int forward(Object context, Object session, Object chat, Object adapter, Object event) {
        try {
            if (opening || running != null || !Settings.enabled(KEY) || !(context instanceof Context)) return 0;
            Activity activity = ChatJump.activity((Context) context);
            Object held = reader.messageOf(event);
            String heldId = held == null ? null : reader.idOf(held);
            if (activity == null || heldId == null || Looper.myLooper() != Looper.getMainLooper()) return 0;
            List<Pick> picks = picks(activity.getWindow().getDecorView(), held, heldId);
            android.util.Log.i("HushMessenger", "forward_several: picker lists " + picks.size() + " messages");
            if (picks.size() < 2) return 0;
            show(new Forward(context, session, chat, adapter, event, heldId), activity, picks);
            return 1;
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't list the chat's messages", error);
            return 0;
        }
    }

    // --- The stubs the patch fills in. ---

    /** Messenger's forward screen opener, called with what it got for the chat's own Forward and an [event] of ours. */
    static void open(Object context, Object session, Object chat, Object adapter, Object event) { }

    /** The forward event [held] would be for [message] instead of its own. */
    static Object event(Object held, Object message) { return null; }

    /** The message a forward event is for. */
    static Object message(Object event) { return null; }

    /** [message]'s id. */
    static String messageId(Object message) { return null; }

    /** Whether [value] is one of the chat list's messages. */
    static boolean isMessage(Object value) { return false; }

    /** When [message] was sent, or 0 when it doesn't say. */
    static long sentAt(Object message) { return 0; }

    // --- The picker. ---

    /** What Messenger's opener got for the Forward that was tapped. */
    static final class Forward {
        final Object context;
        final Object session;
        final Object chat;
        final Object adapter;
        final Object event;
        final String heldId;

        Forward(Object context, Object session, Object chat, Object adapter, Object event, String heldId) {
            this.context = context;
            this.session = session;
            this.chat = chat;
            this.adapter = adapter;
            this.event = event;
            this.heldId = heldId;
        }
    }

    /** One line in the picker. */
    static final class Pick {
        final Object message;
        final String id;
        final String text;
        final long sentAt;

        Pick(Object message, String id, String text, long sentAt) {
            this.message = message;
            this.id = id;
            this.text = text;
            this.sentAt = sentAt;
        }
    }

    /**
     * The messages the picker offers: every message the chat list under [root] holds, the held one always among them, at
     * most UnsendMore.LIMIT. Oldest first when every one says when it was sent, else in the list's order.
     */
    static List<Pick> picks(View root, Object held, String heldId) {
        Map<String, Pick> found = new LinkedHashMap<>();
        StringBuilder seen = new StringBuilder();
        List<Object> listed;
        UnsendMore.trace = seen;
        try {
            listed = UnsendMore.chatItems(root, reader::isMessage, message -> heldId.equals(reader.idOf(message)));
        } finally {
            UnsendMore.trace = null;
        }
        // Not even the held message: the search missed the chat's list, which a chat with one message never does (#398).
        if (listed.isEmpty()) Settings.searchMissed(KEY, "Forward found no messages next to " + held.getClass().getName() + ": " + seen);
        for (Object message : listed) {
            String id = reader.idOf(message);
            if (id == null || found.containsKey(id)) continue;
            found.put(id, new Pick(message, id, text(message), reader.sentAt(message)));
            if (found.size() >= UnsendMore.LIMIT) break;
        }
        if (!found.containsKey(heldId)) found.put(heldId, new Pick(held, heldId, text(held), reader.sentAt(held)));
        List<Pick> picks = new ArrayList<>(found.values());
        boolean timed = true;
        for (Pick pick : picks) timed &= pick.sentAt > 0;
        if (timed) picks.sort((a, b) -> Long.compare(a.sentAt, b.sentAt));
        return picks;
    }

    /** The first words a message model holds in a field of its own declared as text, or null when it holds none. */
    static String text(Object message) {
        if (message == null) return null;
        for (Class<?> type = message.getClass(); type != null && !ChatJump.platform(type.getName()); type = type.getSuperclass()) {
            Field[] fields;
            try {
                fields = type.getDeclaredFields();
            } catch (LinkageError | RuntimeException missing) {
                return null;
            }
            for (Field field : fields) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != CharSequence.class) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(message);
                    if (value != null && !value.toString().trim().isEmpty()) return value.toString();
                } catch (IllegalAccessException | RuntimeException unreadable) {
                    // One field that won't read doesn't stop the search.
                }
            }
        }
        return null;
    }

    private static String line(String text, SettingsText words) {
        if (text == null || text.trim().isEmpty()) return words.get(UnsendMore.NO_TEXT);
        String flat = text.trim().replaceAll("\\s+", " ");
        return flat.length() <= UnsendMore.LINE ? flat : flat.substring(0, UnsendMore.LINE - 3) + "...";
    }

    static void show(Forward forward, Activity activity, List<Pick> picks) {
        SettingsText words = new SettingsText(activity);
        CharSequence[] lines = new CharSequence[picks.size()];
        boolean[] ticked = new boolean[picks.size()];
        for (int i = 0; i < picks.size(); i++) {
            lines[i] = line(picks.get(i).text, words);
            ticked[i] = forward.heldId.equals(picks.get(i).id);
        }
        AlertDialog[] shown = new AlertDialog[1];
        AlertDialog picker = new AlertDialog.Builder(activity)
            .setTitle(words.get(TITLE))
            .setMultiChoiceItems(lines, ticked, (unused, which, on) -> {
                ticked[which] = on;
                refresh(shown[0], ticked, words);
            })
            .setPositiveButton(words.get(GO), (unused, which) -> {
                List<Pick> chosen = new ArrayList<>();
                for (int i = 0; i < picks.size(); i++) if (ticked[i]) chosen.add(picks.get(i));
                if (!chosen.isEmpty()) start(forward, activity, chosen);
            })
            .setNegativeButton(android.R.string.cancel, null)
            .setNeutralButton(words.get(UnsendMore.ALL), null)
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
        if (all != null) all.setText(words.get(allTicked(ticked) ? UnsendMore.NONE : UnsendMore.ALL));
    }

    // --- The batch. ---

    /** Where a batch is: waiting for a forward screen to come up, away in it, or back in the chat. */
    enum Phase { OPENING, AWAY, BACK }

    static final class Batch {
        final Forward forward;
        final Activity chat;
        final List<Pick> picks;
        int next;
        Phase phase = Phase.BACK;
        final Runnable expired = () -> expired(this);
        final Runnable again = () -> step(this);

        Batch(Forward forward, Activity chat, List<Pick> picks) {
            this.forward = forward;
            this.chat = chat;
            this.picks = picks;
        }
    }

    /** Starts forwarding [picks], one forward screen at a time. A batch already running is left to finish first. */
    static void start(Forward forward, Activity chat, List<Pick> picks) {
        if (running != null) return;
        watch(chat);
        Batch batch = new Batch(forward, chat, new ArrayList<>(picks));
        running = batch;
        step(batch);
    }

    private static void step(Batch batch) {
        if (running != batch) return;
        if (batch.next >= batch.picks.size() || batch.chat.isFinishing() || batch.chat.isDestroyed()) {
            end(batch, false);
            return;
        }
        Pick pick = batch.picks.get(batch.next++);
        int total = batch.picks.size();
        if (total > 1) {
            SettingsText words = new SettingsText(batch.chat);
            Toast.makeText(batch.chat, words.get(STEP, batch.next, total), Toast.LENGTH_SHORT).show();
        }
        batch.phase = Phase.OPENING;
        MAIN.postDelayed(batch.expired, OPEN_MS);
        try {
            Object event = batch.forward.heldId.equals(pick.id) ? batch.forward.event : reader.eventFor(batch.forward.event, pick.message);
            if (event == null) throw new IllegalStateException("no forward event");
            opener.launch(batch.forward, event);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't open the forward screen", error);
            end(batch, true);
        }
    }

    /** The chat's screen went to the background: the forward screen came up over it. */
    static void paused(Activity activity) {
        Batch batch = running;
        if (batch == null || batch.chat != activity || batch.phase != Phase.OPENING) return;
        batch.phase = Phase.AWAY;
        MAIN.removeCallbacks(batch.expired);
    }

    /** The chat's screen is back: the forward screen closed, so the next one opens after a moment. */
    static void resumed(Activity activity) {
        Batch batch = running;
        if (batch == null || batch.chat != activity || batch.phase != Phase.AWAY) return;
        batch.phase = Phase.BACK;
        MAIN.postDelayed(batch.again, GAP_MS);
    }

    /** The chat's screen is gone, so there's nothing left to come back to. */
    static void destroyed(Activity activity) {
        Batch batch = running;
        if (batch != null && batch.chat == activity) end(batch, false);
    }

    private static void expired(Batch batch) {
        if (running == batch && batch.phase == Phase.OPENING) end(batch, true);
    }

    private static void end(Batch batch, boolean stopped) {
        if (running == batch) running = null;
        MAIN.removeCallbacks(batch.expired);
        MAIN.removeCallbacks(batch.again);
        if (!stopped) return;
        SettingsText words = new SettingsText(batch.chat);
        Toast.makeText(batch.chat, words.get(STOPPED, batch.next, batch.picks.size()), Toast.LENGTH_SHORT).show();
    }

    private static void watch(Activity activity) {
        Application app = activity.getApplication();
        if (app == null || app == watched) return;
        watched = app;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle saved) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityResumed(Activity a) { resumed(a); }
            @Override public void onActivityPaused(Activity a) { paused(a); }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle state) { }
            @Override public void onActivityDestroyed(Activity a) { destroyed(a); }
        });
    }

    /** For tests: forget the batch and the watched app. */
    static void resetForTests() {
        if (running != null) {
            MAIN.removeCallbacks(running.expired);
            MAIN.removeCallbacks(running.again);
        }
        running = null;
        opening = false;
        watched = null;
    }
}
