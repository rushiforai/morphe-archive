package io.github.sabopura.violatv.playback;

import android.content.res.Configuration;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Chronometer;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.LongSupplier;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.watch.Rhythm;

/**
 * Feature H6 (how long the stream usually runs). Twitch's live controls already show how long the stream has been
 * live, in a Chronometer ("stream_uptime_label") whose base Twitch sets to the stream's start and whose format it
 * never sets. While the switch is on, that format gets how long the channel's streams usually run after the time
 * ("1:01:46 · usually 4h 30m"), or that this one runs longer than usual, so it shows wherever Twitch shows the time.
 * Twitch gives the time a width that fits it alone, so while the text is longer the width follows it. The time and the
 * viewers beside it (stream_stats_text, longer with exact counts or the delay) must stay clear of the buttons on the
 * right, so the text is the longest that leaves them room (RowRoom decides it together with the delay's): the long
 * one, the same in fewer letters ("1:01:46 · ~3h"), or none (Twitch's time alone). Before the controls are first laid
 * out, a narrow screen (under NARROW_DP wide at the phone's font size, as a portrait phone of 360dp) takes the short one.
 * The rhythm comes from Twitch's public GQL without the account (Rhythm), asked once per player and channel and kept
 * for KEEP_MILLIS per channel; a channel without three past streams kept as videos adds nothing.
 *
 * The live presenter is the one kind of player presenter holding a stream (the bridge's cast fails for a video's or a
 * clip's), so videos and clips add nothing. Each Chronometer is remembered with the format and width it had, and given them back
 * when the switch is off, the stream on screen has no rhythm, another channel comes on (until its rhythm comes), or the
 * feature fails, as long as the format is still ViolaTV's (the width while it is still the one ViolaTV set).
 */
final class StreamRhythm {
    private static final int FEATURE = Features.PLAYBACK_STREAM_RHYTHM;
    static final String UPTIME = "stream_uptime_label";
    /** The viewers' count beside the time (with the delay, when Latency shows it). */
    static final String STATS = "stream_stats_text";
    static final long KEEP_MILLIS = 10 * 60_000;
    /** Wait before asking again after a failed request, so an offline connection isn't hammered every tick. */
    static final long RETRY_MILLIS = 60_000;
    static LongSupplier clock = SystemClock::uptimeMillis;
    /**
     * Narrower than this (in dp at the phone's font size), the short text: the long Japanese one left 53dp before the
     * buttons on a 411dp screen, so about none on a 360dp one.
     */
    static final int NARROW_DP = 400;
    /** The player, channel and uptime asked for last, and the channel being asked. */
    private static WeakReference<Object> askedFor = new WeakReference<>(null);
    private static String askedChannel;
    private static long askedAt;
    private static String asking;
    /** The last answer, its channel and when (uptime) it came. */
    private static Rhythm known;
    private static String knownChannel;
    private static long knownAt;
    /** The Chronometers whose format ViolaTV set: Twitch's format before (null for none), and ViolaTV's. */
    private static final Map<Chronometer, String[]> CHANGED = new WeakHashMap<>();
    /**
     * Twitch's width and widest of each, which fit the time alone: the width, the widest in pixels and the widest in
     * letters (ems; -1 for none). The longer text gets its own while it shows.
     */
    private static final Map<Chronometer, int[]> WIDTH = new WeakHashMap<>();
    /** What each time may have after it now, the long text and the short (for RowRoom). */
    private static final Map<Chronometer, String[]> OFFERED = new WeakHashMap<>();

    private StreamRhythm() {
    }

    /** The player on screen, as it takes its view and at each tick: the usual length after Twitch's time live. */
    static void tick(Object player, View shown) {
        try {
            String channel = on() ? channelOf(player) : null;
            Chronometer uptime = channel == null ? null : uptime(shown);
            if (uptime == null) {
                giveBack();
                return;
            }
            long now = System.currentTimeMillis();
            long elapsed = clock.getAsLong();
            if (channel.equals(knownChannel) && elapsed - knownAt < KEEP_MILLIS) {
                show(uptime, known, now);
                return;
            }
            // Another channel's rhythm says nothing of this one: Twitch's own time until this one's comes.
            if (!channel.equals(knownChannel)) giveBack();
            else show(uptime, known, now);
            boolean waited = askedFor.get() == player && channel.equals(askedChannel) && elapsed - askedAt < RETRY_MILLIS;
            if (waited || channel.equals(asking)) return;
            asking = channel;
            askedFor = new WeakReference<>(player);
            askedChannel = channel;
            askedAt = elapsed;
            Gql.ask(FEATURE, Rhythm.QUERY, "login", channel, Rhythm::read, rhythm -> {
                asking = null;
                known = rhythm;
                knownChannel = channel;
                knownAt = clock.getAsLong();
            }, () -> asking = null);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            try {
                giveBack();
            } catch (Throwable alsoFailed) {
                // The feature is stopped already; Twitch's screen goes on.
            }
        }
    }

    /**
     * Shows after [uptime] the one of [rhythm]'s texts RowRoom leaves room for, or Twitch's time alone. While RowRoom
     * leaves no room, what the rhythm offers stays offered: the row keeps counting it, so it doesn't take the room back
     * at the next tick only to give it up again.
     */
    static void show(Chronometer uptime, Rhythm rhythm, long now) {
        String after = rhythm.live > 0 ? fitting(uptime, rhythm, now) : null;
        if (after != null) {
            put(uptime, "%s" + after);
            return;
        }
        String[] offered = rhythm.live > 0 ? OFFERED.get(uptime) : null;
        giveBack();
        if (offered != null) OFFERED.put(uptime, offered);
    }

    /** The one of [rhythm]'s texts RowRoom leaves room for after [uptime], or null for none. */
    static String fitting(Chronometer uptime, Rhythm rhythm, long now) {
        boolean japanese = Notice.japanese();
        String full = rhythm.after(now, japanese, false);
        if (full == null) {
            OFFERED.remove(uptime);
            return null;
        }
        String brief = rhythm.after(now, japanese, true);
        OFFERED.put(uptime, new String[] {full, brief});
        int way = RowRoom.rhythm(uptime);
        if (way < 0) return narrow(uptime) ? brief : full;
        return way == RowRoom.WHOLE ? full : way == RowRoom.BRIEF ? brief : null;
    }

    /** What [uptime] may have after it now (the long text and the short), or null for nothing. */
    static String[] offered(Chronometer uptime) {
        return on() ? OFFERED.get(uptime) : null;
    }

    /** Whether [view]'s screen is narrow for the long text, at the phone's font size. */
    static boolean narrow(View view) {
        Configuration screen = view.getResources().getConfiguration();
        return screen.screenWidthDp / Math.max(1f, screen.fontScale) < NARROW_DP;
    }

    /** Twitch's time live under [shown]'s window, or null (the controls not made yet, or another screen). */
    static Chronometer uptime(View shown) {
        View root = shown.getRootView();
        View found = root == null ? null : root.findViewById(PlayerEvents.id(shown, UPTIME));
        return found instanceof Chronometer ? (Chronometer) found : null;
    }

    /** Sets [format] on [uptime], keeping Twitch's own the first time. */
    static void put(Chronometer uptime, String format) {
        String[] kept = CHANGED.get(uptime);
        if (kept != null && format.equals(kept[1])) return;
        CHANGED.put(uptime, new String[] {kept == null ? uptime.getFormat() : kept[0], format});
        uptime.setFormat(format);
        ViewGroup.LayoutParams place = uptime.getLayoutParams();
        if (place == null || WIDTH.containsKey(uptime)) return;
        WIDTH.put(uptime, new int[] {place.width, uptime.getMaxWidth(), uptime.getMaxEms()});
        uptime.setMaxWidth(Integer.MAX_VALUE);
        place.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        uptime.setLayoutParams(place);
    }

    /** Gives each changed Chronometer Twitch's format back, unless Twitch set another meanwhile. */
    static void giveBack() {
        OFFERED.clear();
        for (Map.Entry<Chronometer, String[]> changed : CHANGED.entrySet()) {
            Chronometer uptime = changed.getKey();
            if (changed.getValue()[1].equals(uptime.getFormat())) uptime.setFormat(changed.getValue()[0]);
        }
        CHANGED.clear();
        for (Map.Entry<Chronometer, int[]> width : WIDTH.entrySet()) {
            Chronometer uptime = width.getKey();
            if (uptime.getMaxWidth() == Integer.MAX_VALUE) {
                // Twitch's layout gives it a width in letters (android:ems), which a width in pixels replaced.
                if (width.getValue()[1] >= 0) uptime.setMaxWidth(width.getValue()[1]);
                else if (width.getValue()[2] >= 0) uptime.setMaxEms(width.getValue()[2]);
            }
            ViewGroup.LayoutParams place = uptime.getLayoutParams();
            if (place == null || place.width != ViewGroup.LayoutParams.WRAP_CONTENT) continue;
            place.width = width.getValue()[0];
            uptime.setLayoutParams(place);
        }
        WIDTH.clear();
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** The live channel (its login, lower case) [presenter] holds, or null: a video's or a clip's, or none yet. */
    static String channelOf(Object presenter) {
        try {
            Object stream = streamOf(presenter);
            String name = stream == null ? null : streamChannel(stream);
            return name == null || name.isEmpty() ? null : name.toLowerCase(Locale.ROOT);
        } catch (ClassCastException notLive) {
            return null;
        }
    }

    /** A bridge: the patch fills this with a read of the live presenter's stream (a cast that fails for another presenter). */
    static Object streamOf(Object presenter) {
        return null;
    }

    /** A bridge: the patch fills this with the stream model's channel name. */
    static String streamChannel(Object stream) {
        return null;
    }
}
