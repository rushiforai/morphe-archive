package io.github.sabopura.violatv.playback;

import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D4. While a live stream plays, Twitch's player gets the stream's ID3 metadata every few
 * seconds, and its IVS player knows how far behind the broadcast it plays. While the switch is on,
 * the live player's viewer count is followed by that delay, read every second, in the count's own
 * type; when Twitch writes a new count, the delay follows it again. The count sits in a row with Twitch's buttons on
 * its right: the delay is said in fewer letters ("  2.1s") where the whole one would reach them, and not at all where
 * that would too. RowRoom decides that for the delay and for how long the stream usually runs (after the time, on the
 * count's other side, which gives way first) together.
 */
public final class Latency {
    private static final int FEATURE = Features.PLAYBACK_LATENCY;
    static final long TICK_MILLIS = 1000;
    /** The delay the row keeps room for while the player hasn't said it yet (its digits are measured at their widest). */
    static final long UNKNOWN_MILLIS = 9_900;
    /** The player that last got live metadata: the one playing live. */
    private static volatile WeakReference<Object> live = new WeakReference<>(null);
    /**
     * Each viewer count followed, with its follower: held weakly, as the follower holds its count and the count holds
     * it (its listener), so the table never keeps a closed stream's count (QA 1.1.0, Q13d).
     */
    private static final Map<TextView, WeakReference<Follow>> FOLLOWED = new WeakHashMap<>();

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
            if (view instanceof TextView && on()) {
                Follow follow = new Follow((TextView) view, new Handler(Looper.getMainLooper()));
                FOLLOWED.put((TextView) view, new WeakReference<>(follow));
                follow.start();
            }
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

    /** The same in fewer letters, for a row with little room. */
    static String brief(long millis, boolean japanese) {
        if (millis <= 0) return "";
        String seconds = String.format(Locale.ROOT, "%.1f", millis / 1000.0);
        return japanese ? "  " + seconds + " 秒" : "  " + seconds + "s";
    }

    /**
     * What the delay after the count [stats] may say, the whole way and the brief one (RowRoom picks), or null while
     * it isn't followed: a delay not known yet keeps the room of one.
     */
    static String[] offered(TextView stats) {
        Follow follow = follower(stats);
        if (follow == null || !on()) return null;
        long millis = delay();
        if (millis <= 0) millis = UNKNOWN_MILLIS;
        return new String[] {suffix(millis, follow.japanese), brief(millis, follow.japanese)};
    }

    /** Twitch's own text in the count [stats], without the delay. */
    static String countOf(TextView stats) {
        Follow follow = follower(stats);
        return String.valueOf(follow == null ? stats.getText() : follow.count);
    }

    /** The follower of the count [stats], or null while it isn't followed. */
    static Follow follower(TextView stats) {
        WeakReference<Follow> follow = FOLLOWED.get(stats);
        return follow == null ? null : follow.get();
    }

    /**
     * Twitch's text [text] as kept to write back with the delay: with its styling (its spans) when it has any, so the
     * delay never takes Twitch's look of the count away (QA 1.1.0, Q6-R1-32); a copy, as an Editable changes on.
     */
    static CharSequence kept(CharSequence text) {
        if (text instanceof Spanned) {
            Object[] spans = ((Spanned) text).getSpans(0, text.length(), Object.class);
            if (spans != null && spans.length > 0) return new SpannedString(text);
        }
        return String.valueOf(text);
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
        final boolean japanese = "ja".equals(Locale.getDefault().getLanguage());
        /** Twitch's own text, without the delay, with its styling. */
        CharSequence count;
        private String shown = "";
        private boolean writing;

        Follow(TextView view, Handler handler) {
            this.view = view;
            this.handler = handler;
            count = kept(view.getText());
        }

        void start() {
            view.addTextChangedListener(this);
            view.addOnAttachStateChangeListener(this);
            if (view.isAttachedToWindow()) handler.post(this);
        }

        @Override
        public void run() {
            try {
                write(on() ? fitting(delay()) : "");
                if (view.isAttachedToWindow()) handler.postDelayed(this, TICK_MILLIS);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
                try {
                    write("");
                } catch (Throwable alsoFailed) {
                    // The feature is stopped already; Twitch's count goes on.
                }
            }
        }

        /** The way to say [millis] of delay that RowRoom leaves room for (the whole one before the row is laid out). */
        String fitting(long millis) {
            int way = RowRoom.delay(view);
            if (way == RowRoom.NONE) return "";
            return way == RowRoom.BRIEF ? brief(millis, japanese) : suffix(millis, japanese);
        }

        private void write(String next) {
            if (next.equals(shown)) return;
            shown = next;
            writing = true;
            try {
                view.setText(count instanceof Spanned ? new SpannableStringBuilder(count).append(next) : count + next);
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
            count = kept(text);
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
