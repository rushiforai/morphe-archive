package io.github.jordanwoodson.extension.shared.twitch;

import android.os.Handler;
import android.text.Editable;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.TextView;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * The emote picker's backspace (issue 108). Twitch's button in the picker's bottom bar deletes one character per
 * tap, and an emote is its whole code.
 *
 * <p>Hold backspace: with its switch on, holding the button repeats
 * Twitch's own click, as a keyboard's backspace repeats, until the finger lifts or leaves the button. Each
 * repeat is the button's click, so whatever Twitch's listener deletes from (chat, whispers, a cheer message) is
 * what gets shorter. A tap stays a tap, and with the switch off the touch listener only watches.
 *
 * <p>Delete whole emotes: the chat and whisper message fields get the button's delete as a key event, which now
 * passes through here. When the word before the cursor is an emote's name, the word goes, with the space after it;
 * anything else is Twitch's own delete of one character. The names are the ones the picker has listed (every entry
 * it makes, Twitch's and the providers', carries its code) and those of the providers' emotes for typed text.
 */
@SuppressWarnings("unused")
public final class TwitchEmoteBackspace {
    static final String KEY = "emotes_picker_hold_delete";
    static final String WHOLE_KEY = "emotes_picker_delete_whole";
    /** Between repeated deletes: about 16 characters a second. */
    static final long REPEAT_MS = 60;
    /** The same while whole emotes go: four a second, so that a hold can still be stopped at the right one. */
    static final long WHOLE_REPEAT_MS = 250;
    /** A hold that never ends (a lost release) stops by itself. */
    static final int MAX_REPEATS = 500;
    private static final int MAX_NAMES = 50_000;

    /** Every emote code the picker has listed since the start. */
    private static final Set<String> NAMES = ConcurrentHashMap.newKeySet();
    /** The last delete took a whole emote (main thread). */
    private static boolean tookWhole;

    private TwitchEmoteBackspace() { }

    /** Injection point: the emote picker's view delegate has found its backspace button. */
    public static void attach(View button) {
        try {
            if (button == null) return;
            Hold hold = new Hold(button);
            button.setOnTouchListener(hold);
            button.addOnAttachStateChangeListener(hold);
        } catch (RuntimeException e) {
            Logger.w("emote picker backspace", e);
        }
    }

    /** Injection point: the picker made an entry for the emote [code]. Kept with the switch off too, for when it goes on. */
    public static void listed(String code) {
        if (code != null && !code.isEmpty() && NAMES.size() < MAX_NAMES) NAMES.add(code);
    }

    /** Injection point, in place of Twitch's call: the picker's backspace sends [event] to a message field. */
    public static boolean delete(View field, KeyEvent event) {
        tookWhole = false;
        try {
            if (Settings.isEnabled(WHOLE_KEY) && field instanceof TextView && field.isEnabled()) {
                tookWhole = deleteEmote((TextView) field);
            }
        } catch (RuntimeException e) {
            Logger.w("emote picker backspace", e);
        }
        return tookWhole || field.dispatchKeyEvent(event);
    }

    /** Deletes the emote name that ends at the cursor, or one space before it. False when there is none. */
    private static boolean deleteEmote(TextView field) {
        CharSequence text = field.getText();
        int cursor = field.getSelectionEnd();
        if (!(text instanceof Editable) || cursor <= 0 || cursor != field.getSelectionStart()) return false;
        int end = text.charAt(cursor - 1) == ' ' ? cursor - 1 : cursor;
        // The cursor inside a longer word: that word isn't the emote.
        if (end == cursor && cursor < text.length() && !Character.isWhitespace(text.charAt(cursor))) return false;
        int start = end;
        while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) start--;
        if (start == end) return false;
        String word = text.subSequence(start, end).toString();
        if (!NAMES.contains(word) && !TwitchEmotes.knows(word)) return false;
        ((Editable) text).delete(start, cursor);
        return true;
    }

    static final class Hold implements View.OnTouchListener, View.OnAttachStateChangeListener, Runnable {
        private final View button;
        private Handler handler;
        private boolean held;
        private int repeats;

        Hold(View button) {
            this.button = button;
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            try {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        stop();
                        if (Settings.isEnabled(KEY)) {
                            held = true;
                            handler().postDelayed(this, ViewConfiguration.getLongPressTimeout());
                        }
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (held && !inside(view, event)) stop();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        stop();
                        break;
                    default:
                        break;
                }
            } catch (RuntimeException e) {
                Logger.w("emote picker backspace", e);
            }
            // Never consumed: the button's own press, ripple and click go on as Twitch set them up.
            return false;
        }

        @Override
        public void run() {
            if (!held) return;
            if (!Settings.isEnabled(KEY) || !button.isEnabled() || button.getVisibility() != View.VISIBLE
                    || repeats >= MAX_REPEATS) {
                stop();
                return;
            }
            // From the first repeat on the release is no click of its own: View clicks on release only while pressed.
            if (repeats++ == 0) button.setPressed(false);
            button.performClick();
            if (held) handler().postDelayed(this, tookWhole ? WHOLE_REPEAT_MS : REPEAT_MS);
        }

        private void stop() {
            held = false;
            repeats = 0;
            if (handler != null) handler.removeCallbacks(this);
        }

        private Handler handler() {
            if (handler == null) handler = Guarded.handler("emote backspace");
            return handler;
        }

        private static boolean inside(View view, MotionEvent event) {
            int slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
            float x = event.getX();
            float y = event.getY();
            return x >= -slop && y >= -slop && x < view.getWidth() + slop && y < view.getHeight() + slop;
        }

        @Override
        public void onViewAttachedToWindow(View view) {
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            stop();
        }
    }
}
