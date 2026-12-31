package app.hushmessenger.extension;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Two touches to a chat's message box (#224). Hide the keyboard after you send closes the on-screen keyboard once a
 * message goes from the box, and Thicker cursor in the message box draws the box's cursor wider, in Messenger's blue or
 * the Material You accent.
 *
 * Neither has a hook of its own. The chat fragment's view handover tells Send with Enter's focus watch a chat opened,
 * and the watch hands this class the chat's box as it takes the focus. The chat box's send dispatcher, which Hide read
 * receipts' reply hook already follows, says when a message went. Off, Pause and safe mode leave the keyboard where it
 * is and give the box Messenger's own cursor back the next time it takes the focus.
 */
public final class ComposerBox {
    static final String KEYBOARD = "hide_keyboard_on_send";
    static final String CURSOR = "thick_cursor";
    /** The cursor's width in dp. Android's own is 2. */
    static final float CURSOR_WIDTH = 3f;
    /** The box that last took the focus in a chat, the one a message goes from. */
    private static volatile WeakReference<TextView> box = new WeakReference<>(null);
    /** Messenger's own cursor for each box that has ours, to give back when the switch goes off. */
    private static final Map<TextView, Drawable> stock = Collections.synchronizedMap(new WeakHashMap<>());

    private ComposerBox() {}

    /** Forgets the box and the cursors, for the tests. */
    static void resetForTests() {
        box = new WeakReference<>(null);
        stock.clear();
    }

    /** Whether either switch needs the chat's box handed over. */
    static boolean watching() {
        return Settings.wouldUse(KEYBOARD) || Settings.wouldUse(CURSOR);
    }

    /** From Send with Enter's focus watch: [field], the message box of an open chat, took the focus. */
    static void focused(TextView field) {
        if (field == null) return;
        box = new WeakReference<>(field);
        try {
            cursor(field);
        } catch (Throwable error) {
            Settings.hookFailed(CURSOR, "Can't draw the message box's cursor", error);
        }
    }

    /** Gives [field] the thicker cursor while the switch is on, and Messenger's own back once it isn't. */
    private static void cursor(TextView field) {
        if (Build.VERSION.SDK_INT < 29) return;
        if (Settings.enabled(CURSOR)) {
            if (!stock.containsKey(field)) stock.put(field, field.getTextCursorDrawable());
            field.setTextCursorDrawable(thick(field.getContext()));
        } else if (stock.containsKey(field)) {
            field.setTextCursorDrawable(stock.remove(field));
        }
    }

    /** A rounded bar [CURSOR_WIDTH] dp wide in the accent. The box sets its height to the line's. */
    static GradientDrawable thick(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable bar = new GradientDrawable();
        bar.setShape(GradientDrawable.RECTANGLE);
        bar.setColor(ChatDialogs.accent());
        bar.setCornerRadius(CURSOR_WIDTH * density / 2f);
        bar.setSize(Math.max(1, Math.round(CURSOR_WIDTH * density)), -1);
        return bar;
    }

    /**
     * From the chat box's send dispatcher, right after a message went. The keyboard closes once the dispatch is done,
     * for the box the message went from while it's still on screen.
     */
    static void messageSent() {
        try {
            TextView field = box.get();
            if (field == null || !Settings.enabled(KEYBOARD)) return;
            field.post(() -> hide(field));
        } catch (Throwable error) {
            Settings.hookFailed(KEYBOARD, "Can't hide the keyboard", error);
        }
    }

    private static void hide(TextView field) {
        try {
            if (!field.isAttachedToWindow()) return;
            InputMethodManager keyboard = (InputMethodManager) field.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (keyboard != null) keyboard.hideSoftInputFromWindow(field.getWindowToken(), 0);
        } catch (Throwable error) {
            Settings.hookFailed(KEYBOARD, "Can't hide the keyboard", error);
        }
    }
}
