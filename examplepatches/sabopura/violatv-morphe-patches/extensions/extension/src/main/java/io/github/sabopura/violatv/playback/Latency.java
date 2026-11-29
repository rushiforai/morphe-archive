package io.github.sabopura.violatv.playback;

import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Locale;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D4. While a live stream plays, Twitch's player gets the stream's ID3 metadata every few
 * seconds, and its IVS player knows how far behind the broadcast it plays. While the switch is on,
 * the live player's viewer count is followed by that delay, read every second, in the count's own
 * type; when Twitch writes a new count, the delay follows it again.
 */
public final class Latency {
    private static final int FEATURE = Features.PLAYBACK_LATENCY;
    static final long TICK_MILLIS = 1000;
    /** The player that last got live metadata: the one playing live. */
    private static volatile WeakReference<Object> live = new WeakReference<>(null);

    private Latency() {
    }

    /** Hook (SkipIf at the entry of the player's ID3 metadata, which never skips): keeps [player]. */
    public static boolean metadata(Object player) {
        try {
            if (on()) live = new WeakReference<>(player);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** Hook (ReplaceResult where the live controls take the viewer count's view): follows it with the delay. */
    public static View stats(View view) {
        try {
            if (view instanceof TextView && on()) new Follow((TextView) view, new Handler(Looper.getMainLooper())).start();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return view;
    }

    /** What follows the count for [millis] of delay; nothing while the delay is unknown. */
    static String suffix(long millis, boolean japanese) {
        if (millis <= 0) return "";
        String seconds = String.format(Locale.ROOT, "%.1f", millis / 1000.0);
        return japanese ? "  遅延 " + seconds + " 秒" : "  " + seconds + "s delay";
    }

    /** The live player's delay in milliseconds, or -1 when no player is playing live. */
    static long delay() {
        Object player = live.get();
        return player == null ? -1 : latencyOf(player);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** Keeps the delay after one viewer count while it is on screen. */
    static final class Follow implements Runnable, TextWatcher, View.OnAttachStateChangeListener {
        private final TextView view;
        private final Handler handler;
        private final boolean japanese = "ja".equals(Locale.getDefault().getLanguage());
        /** Twitch's own text, without the delay. */
        private String count;
        private String shown = "";
        private boolean writing;

        Follow(TextView view, Handler handler) {
            this.view = view;
            this.handler = handler;
            count = String.valueOf(view.getText());
        }

        void start() {
            view.addTextChangedListener(this);
            view.addOnAttachStateChangeListener(this);
            if (view.isAttachedToWindow()) handler.post(this);
        }

        @Override
        public void run() {
            try {
                write(on() ? suffix(delay(), japanese) : "");
                if (view.isAttachedToWindow()) handler.postDelayed(this, TICK_MILLIS);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
                write("");
            }
        }

        private void write(String next) {
            if (next.equals(shown)) return;
            shown = next;
            writing = true;
            try {
                view.setText(count + next);
            } finally {
                writing = false;
            }
        }

        @Override
        public void beforeTextChanged(CharSequence text, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence text, int start, int before, int count) {
        }

        /** Twitch wrote a new count: keep it, and follow it with the delay again at once. */
        @Override
        public void afterTextChanged(Editable text) {
            if (writing) return;
            count = String.valueOf(text);
            shown = "";
            handler.removeCallbacks(this);
            handler.post(this);
        }

        @Override
        public void onViewAttachedToWindow(View attached) {
            handler.removeCallbacks(this);
            handler.post(this);
        }

        @Override
        public void onViewDetachedFromWindow(View detached) {
            handler.removeCallbacks(this);
        }
    }

    /** A bridge: the patch fills this with a call of the player's live latency read. */
    static long latencyOf(Object player) {
        return -1;
    }
}
