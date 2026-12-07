package io.github.sabopura.violatv.ads;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import org.json.JSONObject;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Totals;
import io.github.sabopura.violatv.core.Trace;

/**
 * Feature A2. An ad that is part of the stream (one feature A1 could not avoid) is announced to the
 * player by a cue in the playlist, and Twitch shows its own ad bar (the countdown, Learn more) over the
 * video while it plays. While the switch is on, the player's sound goes off from the cue until the stream
 * is back (or the ads' own length has passed), and the ad bar's area turns black, so the ad is neither
 * seen nor heard. The ad still plays for its length: Twitch counts it as watched, as it would.
 */
public final class StreamAds {
    private static final int FEATURE = Features.ADS_COVER;
    static final String STITCHED = "twitch-stitched-ad";
    static final String SOURCE = "twitch-stream-source";
    /** The React Native player's playback, whose cues come as text. */
    static final String RN_SLOT = "com.twitchrn.player.PlaybackSlot";
    /** The longest a break is taken to last, as Twitch's longest breaks; then the sound comes back anyway. */
    static final long LONGEST_MILLIS = 240_000;
    /** Added to a break's length, so the sound doesn't come back on the ad's last second. */
    static final long SLACK_MILLIS = 5_000;
    /** Players whose sound ViolaTV turned off for a break. */
    private static final Map<Object, Break> BREAKS = Collections.synchronizedMap(new WeakHashMap<>());
    /** Ad bars ViolaTV turned black, with the background each had. */
    private static final Map<View, Drawable> COVERED = new WeakHashMap<>();
    private static Handler main;
    /** Players whose break is on a channel the viewer supports (A8), until when at most; their ads and ad bar stay as Twitch's. */
    private static final Map<Object, Long> ASIDE = Collections.synchronizedMap(new WeakHashMap<>());

    /** A break on one player: whether its sound was off before, and what turns it back on in time. */
    static final class Break {
        final boolean wasMuted;
        final Runnable timeout;

        Break(boolean wasMuted, Runnable timeout) {
            this.wasMuted = wasMuted;
            this.timeout = timeout;
        }
    }

    private StreamAds() {
    }

    /** Hook (SkipIf at the entry of the player's cue handler, which never skips): an ad starts, or the stream is back. */
    public static boolean cue(Object player, JSONObject cue) {
        try {
            if (on()) heard(player, cue);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    static void heard(Object player, JSONObject cue) {
        String kind = cue.optString("CLASS");
        if (STITCHED.equals(kind)) {
            long millis = breakMillis(cue);
            if (Support.watchesPlayer(media(player))) {
                Long before = ASIDE.put(player, System.currentTimeMillis() + millis);
                if (before == null || before < System.currentTimeMillis()) {
                    Log.i(Guard.TAG, "an ad break on a channel you support: it plays as Twitch's");
                    Trace.note(FEATURE, "an ad break on a channel you support: it plays as Twitch's");
                }
                // The channel may have been added during the break: what was turned off comes back.
                post(() -> end(player));
                return;
            }
            ASIDE.remove(player);
            post(() -> begin(player, millis));
        } else if (SOURCE.equals(kind) && "live".equals(cue.optString("X-TV-TWITCH-STREAM-SOURCE"))) {
            ASIDE.remove(player);
            post(() -> end(player));
        }
    }

    /**
     * Hook (SkipIf at the entry of the React Native player's ad cue router, which never skips): the same cues
     * as the native player's, as JSON text. That player (when the native player feature is off) has no ad bar
     * of Twitch's Android screens, so its video view is covered instead.
     */
    public static boolean rnCue(Object slot, String cue) {
        try {
            if (on() && cue != null && cue.contains("\"CLASS\"")) heard(slot, new JSONObject(cue));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** Hook (SkipIf at the entry of the player's load, which never skips): a new stream ends any break. */
    public static boolean loading(Object player) {
        try {
            ASIDE.remove(player);
            post(() -> end(player));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** How long the break the [cue] starts lasts at most: this ad and the ones after it in the break, plus slack. */
    static long breakMillis(JSONObject cue) {
        double each = cue.optDouble("DURATION", 30);
        int length = cue.optInt("X-TV-TWITCH-AD-POD-LENGTH", 1);
        int position = cue.optInt("X-TV-TWITCH-AD-POD-POSITION", 0);
        double seconds = Math.max(1, length - position) * each;
        return Math.min(Math.round(seconds * 1000), LONGEST_MILLIS) + SLACK_MILLIS;
    }

    /** On the main thread: [player]'s sound goes off until the break ends, or until [millis] have passed. */
    static void begin(Object player, long millis) {
        Break known = BREAKS.get(player);
        boolean wasMuted;
        if (known != null) {
            main().removeCallbacks(known.timeout);
            wasMuted = known.wasMuted;
        } else {
            Object media = media(player);
            if (media == null) {
                Trace.note(FEATURE, "an ad break, but no sound to turn off in " + player.getClass().getName());
                return;
            }
            Totals.add(Totals.ADS_COVERED);
            wasMuted = isMuted(media);
            if (!wasMuted) setMuted(media, true);
            View video = rnVideo(player);
            if (video != null) video.setForeground(new ColorDrawable(Color.BLACK));
            Trace.note(FEATURE, "an ad break of " + millis / 1000 + " s at most: sound off" + (wasMuted ? " (it was off)" : "") + (video != null ? ", video covered" : ""));
        }
        // Run by the main thread's queue, outside the hook's catch: it catches for itself (QA 1.1.0, R3-18).
        Runnable timeout = () -> {
            try {
                end(player);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        };
        BREAKS.put(player, new Break(wasMuted, timeout));
        main().postDelayed(timeout, millis);
    }

    /** On the main thread: [player]'s break is over; its sound comes back as it was. */
    static void end(Object player) {
        Break over = BREAKS.remove(player);
        if (over == null) return;
        main().removeCallbacks(over.timeout);
        Object media = media(player);
        if (!over.wasMuted && media != null) setMuted(media, false);
        View video = rnVideo(player);
        if (video != null) video.setForeground(null);
    }

    /** The IVS player of [player]: the native player's through its bridge, the React Native one's through its custody. */
    static Object media(Object player) {
        if (!RN_SLOT.equals(player.getClass().getName())) return mediaOf(player);
        Object custody = rnField(player, "playerCustody");
        return custody == null ? null : playerOf(custody);
    }

    /** The React Native player's video view (a FrameLayout of Twitch's), or null for the native player. */
    static View rnVideo(Object player) {
        if (!RN_SLOT.equals(player.getClass().getName())) return null;
        Object edge = rnField(player, "edge");
        return edge instanceof View ? (View) edge : null;
    }

    /** A private field of the React Native player (its names are kept, and the patch checks them), or null. */
    static Object rnField(Object owner, String name) {
        try {
            java.lang.reflect.Field field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException changed) {
            return null;
        }
    }

    /** Hook (SkipIf at the entry of the ad bar's render, which never skips): black while an ad plays. */
    public static boolean bar(Object bar, Object state) {
        try {
            View root = rootOf(bar);
            boolean playing;
            try {
                playing = on() && countdownOf(state) != null && !aside();
            } catch (ClassCastException notPlaying) {
                playing = false;
            }
            cover(root, playing);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /**
     * Whether the ad bar stays as Twitch's: a break on a channel the viewer supports is on, and no break is covered.
     * (The bar doesn't tell its player; the players that pass these hooks are the one on screen and few others.)
     */
    static boolean aside() {
        if (!Support.on() || !BREAKS.isEmpty()) return false;
        long now = System.currentTimeMillis();
        synchronized (ASIDE) {
            for (Long until : ASIDE.values()) {
                if (until != null && until >= now) return true;
            }
        }
        return false;
    }

    /** Whether some player's break is covered now (for A9). */
    static boolean covering() {
        return !BREAKS.isEmpty();
    }

    /** Turns [root] black while [playing], and gives it back its own background after. */
    static void cover(View root, boolean playing) {
        if (root == null) return;
        if (playing && !COVERED.containsKey(root)) {
            COVERED.put(root, root.getBackground());
            root.setBackgroundColor(Color.BLACK);
        } else if (!playing && COVERED.containsKey(root)) {
            root.setBackground(COVERED.remove(root));
        }
    }

    static void post(Runnable work) {
        main().post(() -> {
            try {
                work.run();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        });
    }

    static synchronized Handler main() {
        if (main == null) main = new Handler(Looper.getMainLooper());
        return main;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of the player's IVS player. */
    static Object mediaOf(Object player) {
        return null;
    }

    /** A bridge: the patch fills this with the React Native player's custody's getPlayer(). */
    static Object playerOf(Object custody) {
        return null;
    }

    /** A bridge: the patch fills this with the IVS player's isMuted(). */
    static boolean isMuted(Object media) {
        return false;
    }

    /** A bridge: the patch fills this with the IVS player's setMuted(boolean). */
    static void setMuted(Object media, boolean muted) {
    }

    /** A bridge: the patch fills this with a read of a view's root (the ad bar's area). */
    static View rootOf(Object bar) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the "an ad plays" state's countdown (a cast that fails for other states). */
    static Object countdownOf(Object state) {
        return null;
    }
}
