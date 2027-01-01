package app.hushmessenger.extension;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;

/**
 * Select all for Messenger's newer Delete messages (#207). On accounts that get it, holding a message and tapping Delete
 * puts a circle on every message with a Delete (n) button under them, and the Unsend dialog Pick more hangs off never
 * shows. With Unsend several messages on, a Select all chip sits above that button while you pick. It ticks every
 * message the chat has loaded through the same call a circle tap makes, so Delete (n) counts them and Messenger's own
 * sheet deletes them. With them all ticked it reads Unselect all and unticks them. Scrolling up in the chat first loads
 * older messages into it.
 *
 * <p>The patch hands {@link #picked} every call a circle tap or Delete makes, before Messenger acts on it, and
 * {@link #bulkDelete} every event the Delete bar gets, before the bar does. It fills {@link #pick} and {@link #pickId}
 * with this build's circle tap and message id read.
 */
public final class UnsendPicking {
    static final String KEY = UnsendMore.KEY;
    static final String NOTHING = "unsend_more_nothing";
    /** The events Messenger's Delete bar gets when picking starts or a circle is tapped, and when picking ends. */
    static final String ENTER = "EnterBulkDeleteEvent";
    static final String EXIT = "ExitBulkDeleteEvent";

    private UnsendPicking() { }

    /** Messenger's circle tap, which the tests stand in for. */
    interface Picker {
        void tick(Object picker, Object key, Object sink, Object message, boolean on);
    }

    static Picker picker = (who, key, sink, message, on) -> pick(who, key, sink, message, on ? 1 : 0);

    /** A picking mode message's id, or null for anything else. The tests stand in for it. */
    interface Ids {
        String idOf(Object value);
    }

    static Ids ids = UnsendPicking::pickId;

    /** The last call a circle tap or Delete made: who picks, the chat, where the count goes, and the message. */
    static final class Picking {
        final WeakReference<Object> picker, key, sink, message;

        Picking(Object picker, Object key, Object sink, Object message) {
            this.picker = new WeakReference<>(picker);
            this.key = new WeakReference<>(key);
            this.sink = new WeakReference<>(sink);
            this.message = new WeakReference<>(message);
        }
    }

    static Picking last;
    static Chip chip;
    /** While Select all ticks messages, its own calls keep the message the user picked as the one to look for. */
    static boolean ticking;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** From the top of Messenger's circle tap and Delete: who picks, the chat, where the count goes, the message. Never throws. */
    public static void picked(Object picker, Object key, Object sink, Object message) {
        try {
            if (!Settings.enabled(KEY)) return;
            Picking before = last;
            Object held = ticking && before != null ? before.message.get() : message;
            last = new Picking(picker, key, sink, held);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't keep the message you picked", error);
        }
    }

    /** From the top of the Delete bar's event handler: the bar, its three arguments and the event. Never throws. */
    public static void bulkDelete(Object bar, Object capabilities, Object host, Object holder, Object event) {
        try {
            if (event == null) return;
            String name = event.getClass().getName();
            if (name.endsWith(EXIT)) {
                onMain(UnsendPicking::ended);
                return;
            }
            if (!name.endsWith(ENTER) || !Settings.enabled(KEY)) return;
            View root = rootOf(bar);
            if (root == null) return;
            int count = countOf(event);
            onMain(() -> counted(root, count));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't follow Delete messages", error);
        }
    }

    /** Filled in by the patch: Messenger's circle tap on [message], ticking it when [on] isn't 0. */
    static void pick(Object picker, Object key, Object sink, Object message, int on) { }

    /** Filled in by the patch: [value]'s id when it's one of the picking mode's messages, else null. */
    static String pickId(Object value) { return null; }

    /** [value]'s picking mode id, or null when it isn't a message or its id can't be read. */
    private static String idOf(Object value) {
        try {
            return ids.idOf(value);
        } catch (RuntimeException unreadable) {
            return null;
        }
    }

    private static void onMain(Runnable step) {
        Runnable guarded = () -> {
            try {
                step.run();
            } catch (Throwable error) {
                Settings.hookFailed(KEY, "Can't show Select all", error);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) guarded.run();
        else MAIN.post(guarded);
    }

    /** The chat's view the Delete bar keeps. */
    static View rootOf(Object bar) {
        if (bar == null) return null;
        for (Object value : UnsendMore.fieldValues(bar, new HashMap<>())) if (value instanceof View) return (View) value;
        return null;
    }

    /** How many messages an Enter event says are ticked: its one int, or -1. */
    static int countOf(Object event) {
        Integer count = null;
        for (Field field : event.getClass().getDeclaredFields()) {
            if (field.getType() != int.class || Modifier.isStatic(field.getModifiers())) continue;
            if (count != null) return -1;
            try {
                field.setAccessible(true);
                count = field.getInt(event);
            } catch (IllegalAccessException | RuntimeException unreadable) {
                return -1;
            }
        }
        return count == null ? -1 : count;
    }

    /** Picking started or a circle was tapped in the chat under [root], with [count] ticked now. */
    static void counted(View root, int count) {
        Chip shown = chip;
        if (shown != null && shown.root != root) {
            shown.hide();
            shown = null;
        }
        if (shown == null) {
            shown = new Chip(root);
            chip = shown.show() ? shown : null;
            if (chip == null) return;
        }
        shown.counted(count);
    }

    /** Picking ended: the chip goes and nothing picked is kept. */
    static void ended() {
        Chip shown = chip;
        chip = null;
        last = null;
        if (shown != null) shown.hide();
    }

    /**
     * Ticks, or with [on] false unticks, every message the chat under [root] has loaded, from the list that holds the
     * message last picked. Returns how many it reached.
     */
    static int tickAll(View root, boolean on) {
        Picking at = last;
        if (at == null) {
            Settings.searchMissed(KEY, "Select all found no message picked yet");
            return 0;
        }
        Object who = at.picker.get(), key = at.key.get(), sink = at.sink.get(), held = at.message.get();
        if (who == null || sink == null || held == null) {
            Settings.searchMissed(KEY, "Select all lost the picked message (picker " + (who != null)
                + ", sink " + (sink != null) + ", message " + (held != null) + ")");
            return 0;
        }
        String heldId = idOf(held);
        StringBuilder seen = new StringBuilder();
        List<Object> messages;
        UnsendMore.trace = seen;
        try {
            messages = UnsendMore.chatItems(root.getRootView(), value -> idOf(value) != null,
                value -> value == held || (heldId != null && heldId.equals(idOf(value))));
        } finally {
            UnsendMore.trace = null;
        }
        if (messages.isEmpty()) {
            Settings.searchMissed(KEY, "Select all found no messages next to " + held.getClass().getName()
                + (heldId == null ? " (no id)" : "") + ": " + seen);
        }
        IdentityHashMap<Object, Boolean> done = new IdentityHashMap<>();
        ticking = true;
        try {
            for (Object message : messages) if (done.put(message, true) == null) picker.tick(who, key, sink, message, on);
        } finally {
            ticking = false;
        }
        return done.size();
    }

    /** The Select all chip over the chat while picking, end side, just above the Delete bar. */
    static final class Chip implements ViewTreeObserver.OnGlobalLayoutListener, View.OnAttachStateChangeListener {
        final View root;
        ViewGroup content;
        TextView button;
        /** Whether the last tap ticked them all, and the most the count reached since, which a lower count undoes. */
        boolean all;
        int most;

        Chip(View root) {
            this.root = root;
        }

        boolean show() {
            View found = root.getRootView().findViewById(android.R.id.content);
            if (!(found instanceof FrameLayout)) return false;
            content = (ViewGroup) found;
            Context context = root.getContext();
            SettingsUi ui = new SettingsUi(context, MaterialYouTheme.chatIsLight());
            button = new TextView(context);
            button.setTextColor(ui.text);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            button.setGravity(Gravity.CENTER);
            button.setSingleLine(true);
            button.setMinHeight(ui.dp(40));
            button.setPadding(ui.dp(16), 0, ui.dp(16), 0);
            button.setBackground(ui.interactive(ui.surface, ui.line, ui.dp(20)));
            button.setElevation(ui.dp(3));
            InvisibleButtons.ownView(button);
            button.setOnClickListener(tapped -> {
                try {
                    tap();
                } catch (Throwable error) {
                    Settings.hookFailed(KEY, "Can't select every message", error);
                }
            });
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
            params.setMarginEnd(ui.dp(12));
            params.bottomMargin = ui.dp(72);
            content.addView(button, params);
            content.getViewTreeObserver().addOnGlobalLayoutListener(this);
            root.addOnAttachStateChangeListener(this);
            label();
            return true;
        }

        void hide() {
            if (content == null) return;
            content.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            root.removeOnAttachStateChangeListener(this);
            // A detach of the chat reaches here while the window walks content's children, so the chip leaves after it.
            ChatJump.takeOut(content, button);
            content = null;
        }

        void counted(int count) {
            if (all && count >= 0 && count < most) all = false;
            if (count > most) most = count;
            label();
        }

        /** Set before the ticks go out, so the counts they bring back only ever raise [most]. */
        void tap() {
            boolean on = !all;
            all = on;
            most = 0;
            if (tickAll(root, on) == 0) {
                all = !on;
                Toast.makeText(root.getContext(), new SettingsText(root.getContext()).get(NOTHING), Toast.LENGTH_SHORT).show();
            }
            label();
        }

        private void label() {
            if (button == null) return;
            String text = new SettingsText(button.getContext()).get(all ? UnsendMore.NONE : UnsendMore.ALL);
            button.setText(text);
            button.setContentDescription(text);
        }

        /** A chat left without picking ending takes the chip with it. */
        @Override public void onGlobalLayout() {
            if (chip == this && !root.isShown()) ended();
        }

        @Override public void onViewAttachedToWindow(View view) { }

        @Override public void onViewDetachedFromWindow(View view) {
            if (chip == this) ended();
        }
    }
}
