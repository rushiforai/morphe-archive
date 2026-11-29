package io.github.jordanwoodson.extension.shared.twitch;

import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Hold to delete in the emote picker (issue 108). Twitch's backspace button in the picker's bottom bar deletes
 * one character per tap, and an emote is its whole code. With the switch on, holding the button repeats
 * Twitch's own click, as a keyboard's backspace repeats, until the finger lifts or leaves the button. Each
 * repeat is the button's click, so whatever Twitch's listener deletes from (chat, whispers, a cheer message) is
 * what gets shorter. A tap stays a tap, and with the switch off the touch listener only watches.
 */
@SuppressWarnings("unused")
public final class TwitchEmoteBackspace {
    static final String KEY = "emotes_picker_hold_delete";
    /** Between repeated deletes: about 16 characters a second. */
    static final long REPEAT_MS = 60;
    /** A hold that never ends (a lost release) stops by itself. */
    static final int MAX_REPEATS = 500;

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
            if (held) handler().postDelayed(this, REPEAT_MS);
        }

        private void stop() {
            held = false;
            repeats = 0;
            if (handler != null) handler.removeCallbacks(this);
        }

        private Handler handler() {
            if (handler == null) handler = new Handler(Looper.getMainLooper());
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
