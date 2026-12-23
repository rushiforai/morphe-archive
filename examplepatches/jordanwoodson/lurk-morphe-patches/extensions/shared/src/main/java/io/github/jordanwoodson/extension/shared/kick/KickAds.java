package io.github.jordanwoodson.extension.shared.kick;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Mute live ads (experimental). While Kick's player reports an ad break, the player is muted and the video
 * covered with black and a small "Ad break"; both are restored when the break's time is up, the break ends or another
 * stream loads. The ad itself still plays: it is part of the stream. Two signals start a break, neither of which a
 * signed-out session received (docs/kick.md): an SCTE-35 splice insert in the stream, which Media3 hands to the player's
 * listener as timed metadata (onMetadata, added to Kick's listener), and the ads of the MediaTailor session Kick's
 * player keeps through Datazoom. With the switch off nothing starts; a break already running still ends, and ends
 * at the next ad signal or unmute once the switch is turned off, so Lurk never leaves a player muted or covered.
 */
@SuppressWarnings("unused")
public final class KickAds {
    static final String KEY = "mute_live_ads";
    /** The length of an ad when its signal doesn't give one. */
    static final long DEFAULT_MS = 30_000;
    /** The longest a break is kept without a new signal, as on Twitch. */
    static final long MAX_MS = 240_000;
    /** Extra time after an ad's length: its signal can come a little before the ad plays. */
    static final long SLACK_MS = 2_000;
    /** How long the cover waits after a MediaTailor ad ends, for the next ad of the same break. */
    static final long POD_GAP_MS = 1_500;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** How long after a change of mute on two threads at once the player is checked again. */
    static final long SETTLE_MS = 250;
    /** Breaks by Kick player view. Written on the main thread, read by muteRequest on any. */
    private static final Map<View, Break> BREAKS = Collections.synchronizedMap(new WeakHashMap<>());
    /**
     * The mute state Kick last asked each player for: what the end of a break restores. By player and not by view:
     * React Native can set a player's mute before or after a view gets the player, and a view changes players.
     */
    private static final Map<Object, Boolean> REQUESTED = Collections.synchronizedMap(new WeakHashMap<>());
    /** The kinds of metadata already logged, so IVS's per-segment ID3 frames don't flood the log. */
    private static final Set<String> SEEN = new HashSet<>();
    private static final Pattern COMMAND = Pattern.compile("\"cmd\":\"([^\"]*)\"");
    /** While Lurk itself calls a player's setMuted: the thread it does so on, so muteRequest lets that call through. */
    private static volatile Thread applying;

    private KickAds() {
    }

    private static final class Break {
        final WeakReference<View> view;
        /** The player this break muted, and the only one its end gives sound back to. */
        final WeakReference<Object> player;
        final Drawable foreground;
        final Runnable timeout;

        Break(View view, Object player) {
            this.view = new WeakReference<>(view);
            this.player = new WeakReference<>(player);
            foreground = view.getForeground();
            timeout = () -> {
                View current = this.view.get();
                if (current != null && BREAKS.get(current) == this) end(current, "its time is up");
            };
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Injection points

    /**
     * Injection point: Player.Listener.onMetadata(Metadata), which Lurk adds to Kick's player listener, with the view
     * the player is on, on the main thread. An SCTE-35 splice insert out of the network starts a break for its break
     * duration and its return ends it; other metadata is logged (Debug logging) so a real ad marker can be recognised.
     */
    public static void onMetadata(View view, Object metadata) {
        if (view == null || metadata == null) return;
        try {
            Class<?> type = metadata.getClass();
            int length = (Integer) type.getMethod("length").invoke(metadata);
            for (int i = 0; i < length; i++) {
                Object entry = type.getMethod("get", int.class).invoke(metadata, i);
                if (entry == null) continue;
                if (!isSpliceInsert(entry)) {
                    if (enabled()) logOnce(entry);
                    continue;
                }
                Class<?> splice = entry.getClass();
                if (splice.getField("spliceEventCancelIndicator").getBoolean(entry)) continue;
                if (splice.getField("outOfNetworkIndicator").getBoolean(entry)) {
                    if (!enabled()) {
                        post(() -> end(view, "Mute live ads was turned off"));
                        continue;
                    }
                    long duration = splice.getField("breakDurationUs").getLong(entry);
                    long breakMs = duration > 0 && duration != KickStats.TIME_UNSET ? duration / 1000 : DEFAULT_MS;
                    post(() -> start(view, breakMs, "SCTE-35 splice insert"));
                } else {
                    post(() -> end(view, "the SCTE-35 break returned"));
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.d("ads: metadata: " + e);
        }
    }

    /**
     * Injection point: the start of DatazoomMonitor.emitMediaTailorAdEvent, where the player's Datazoom monitor hands
     * an ad event to its views, with the view the player is on (none while it is on no view) and Kick's
     * MediaTailorAdEventPayload. Only a MediaTailor session sends these, and Kick only makes one when its playback
     * response has a tracking URL and Datazoom is running. The monitor sends an adEnd itself when a session goes
     * during an ad.
     */
    public static void onMediaTailorEvent(View view, Object event) {
        if (view == null || event == null) return;
        String name = adEventName(event);
        if (!enabled()) {
            // Turned off during a break: whatever the ad reports next gives sound and video back.
            post(() -> end(view, "Mute live ads was turned off"));
            return;
        }
        if ("adStart".equals(name)) {
            Double seconds = adEventSeconds(event);
            // A length over the longest break is still a length: it gets the longest break, not the default.
            long length = seconds != null && seconds > 0 && !seconds.isInfinite()
                    ? Math.round(Math.min(seconds, MAX_MS / 1000.0) * 1000) : DEFAULT_MS;
            post(() -> start(view, length, "MediaTailor ad"));
        } else if ("adEnd".equals(name)) {
            post(() -> endSoon(view));
        }
    }

    /**
     * Injection point: the start of the player's prepare() (a new stream, or the same one again) and close(). Another
     * stream, or none, ends the break on the view the player is on.
     */
    public static void onPlayerLoad(Object player) {
        if (player == null) return;
        View view = playerView(player);
        if (view != null) onLoad(view);
    }

    /** Injection point: the start of the player view's setVideoPlayer(VideoPlayer): its player changes. */
    public static void onLoad(View view) {
        if (view != null) post(() -> end(view, "another stream loads"));
    }

    /**
     * Injection point: the start of the player's setMuted(boolean), which React Native calls with the mute Kick wants,
     * on the JavaScript thread (Kick's player view calls it on the main thread). Remembered, also for a player that is
     * on no view yet, so the end of a break restores it; during a break the player stays muted.
     */
    public static boolean muteRequest(Object player, boolean muted) {
        if (player == null || applying == Thread.currentThread()) return muted;
        REQUESTED.put(player, muted);
        View view = muted ? null : viewInBreak(player);
        if (view == null) return muted;
        if (!enabled()) {
            post(() -> end(view, "Mute live ads was turned off"));
            return muted;
        }
        // The break can end on the main thread before the player has this answer: settle() puts that right.
        if (Looper.myLooper() != Looper.getMainLooper()) settleSoon(player);
        Logger.d("ads: kept the player muted until the break is over");
        return true;
    }

    // ---------------------------------------------------------------------------------------------
    // Breaks, on the main thread

    private static void start(View view, long length, String source) {
        if (!enabled()) return;
        Break current = BREAKS.get(view);
        if (current == null) {
            Object player = viewPlayer(view);
            if (player == null) return;
            // Kick doesn't set the mute of every player, and what it set before Lurk's hook ran isn't known.
            if (!REQUESTED.containsKey(player)) REQUESTED.put(player, muted(player));
            current = new Break(view, player);
            BREAKS.put(view, current);
            view.setForeground(new AdCover(view));
            apply(player, true);
            settleSoon(player);
            Logger.i("ads: " + source + ": muted and covered the player");
        } else {
            Logger.d("ads: " + source + " during the break");
        }
        MAIN.removeCallbacks(current.timeout);
        MAIN.postDelayed(current.timeout, Math.min(length, MAX_MS) + SLACK_MS);
    }

    private static void endSoon(View view) {
        Break current = BREAKS.get(view);
        if (current == null) return;
        MAIN.removeCallbacks(current.timeout);
        MAIN.postDelayed(current.timeout, POD_GAP_MS);
    }

    private static void end(View view, String why) {
        Break ended = BREAKS.remove(view);
        if (ended == null) return;
        MAIN.removeCallbacks(ended.timeout);
        if (view.getForeground() instanceof AdCover) view.setForeground(ended.foreground);
        Object player = ended.player.get();
        if (player != null) {
            apply(player, Boolean.TRUE.equals(REQUESTED.get(player)));
            settleSoon(player);
        }
        Logger.i("ads: the break is over (" + why + "): sound and video back");
    }

    /** The view covered for a break that muted this player, or null. */
    private static View viewInBreak(Object player) {
        synchronized (BREAKS) {
            for (Break each : BREAKS.values()) if (each.player.get() == player) return each.view.get();
        }
        return null;
    }

    private static void settleSoon(Object player) {
        MAIN.postDelayed(() -> settle(player), SETTLE_MS);
    }

    /**
     * Sets the mute the player should have by now, which changes nothing when it already has it. Kick's
     * setMuted on the JavaScript thread and the start or end of a break on this one can cross, and the later write
     * would otherwise leave an ad audible, or the stream silent after it.
     */
    private static void settle(Object player) {
        Boolean requested = REQUESTED.get(player);
        if (viewInBreak(player) != null) apply(player, true);
        else if (requested != null) apply(player, requested);
    }

    /** The player's own setMuted, so React Native's state follows. */
    private static void apply(Object player, boolean muted) {
        applying = Thread.currentThread();
        try {
            setMuted(player, muted);
        } catch (RuntimeException e) {
            Logger.w("ads: couldn't " + (muted ? "mute" : "unmute") + " the player", e);
        } finally {
            applying = null;
        }
    }

    private static void post(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) action.run();
        else MAIN.post(action);
    }

    /**
     * Logs a kind of metadata that isn't an ad the first time it arrives (Debug logging): Amazon IVS puts ID3 frames
     * in every segment, so only a new kind (its class, ID3 frame ID and description, and the command of IVS's segment
     * metadata) is worth a line.
     */
    private static void logOnce(Object entry) {
        String text = String.valueOf(entry);
        int values = text.indexOf("values=");
        String kind = entry.getClass().getSimpleName() + " " + (values > 0 ? text.substring(0, values) : text);
        Matcher command = COMMAND.matcher(text);
        if (command.find()) kind += " cmd=" + command.group(1);
        synchronized (SEEN) {
            if (SEEN.size() >= 200 || !SEEN.add(kind)) return;
        }
        Logger.d("ads: " + entry.getClass().getSimpleName() + " metadata, not an ad: " + text);
    }

    /** Media3's SCTE-35 SpliceInsertCommand, by the public name Kick's copy of Media3 keeps. */
    private static boolean isSpliceInsert(Object entry) {
        try {
            return Class.forName("androidx.media3.extractor.metadata.scte35.SpliceInsertCommand", false,
                    entry.getClass().getClassLoader()).isInstance(entry);
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static boolean enabled() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    // ---------------------------------------------------------------------------------------------
    // Bridges, filled in at patch time.

    /** ((VideoPlayer) player).getCurrentVideoView(): the player view the player is on, or null. */
    private static View playerView(Object player) {
        return null;
    }

    /** ((VideoView) view).getVideoPlayer(): the player on the view, or null. */
    private static Object viewPlayer(View view) {
        return null;
    }

    /** ((VideoPlayer) player).getMuted(). */
    private static boolean muted(Object player) {
        return false;
    }

    /** ((VideoPlayer) player).setMuted(muted). */
    private static void setMuted(Object player, boolean muted) {
    }

    /** ((MediaTailorAdEventPayload) event).getType(). */
    private static String adEventName(Object event) {
        return null;
    }

    /** ((MediaTailorAdEventPayload) event).getDuration(), in seconds. */
    private static Double adEventSeconds(Object event) {
        return null;
    }

    /** Opaque black with a small "Ad break" in the middle. */
    private static final class AdCover extends Drawable {
        private final Paint fill = new Paint();
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);

        AdCover(View view) {
            fill.setColor(Color.BLACK);
            label.setColor(0x99FFFFFF);
            label.setTextAlign(Paint.Align.CENTER);
            label.setTypeface(Typeface.DEFAULT_BOLD);
            label.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 14,
                    view.getResources().getDisplayMetrics()));
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            canvas.drawRect(bounds, fill);
            float baseline = bounds.exactCenterY() - (label.descent() + label.ascent()) / 2;
            canvas.drawText(Strings.t("Ad break"), bounds.exactCenterX(), baseline, label);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }
}
