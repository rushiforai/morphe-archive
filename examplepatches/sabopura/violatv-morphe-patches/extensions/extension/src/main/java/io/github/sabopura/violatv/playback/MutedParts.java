package io.github.sabopura.violatv.playback;

import android.content.Context;
import android.os.SystemClock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature P3. Twitch mutes the parts of a video where copyrighted music played (three minutes at a time), and the
 * Android app neither marks nor skips them: the viewer sits through silence or seeks by hand. While the switch is on,
 * a video on screen is asked for its muted parts once (GQL's muteInfo, without the account), and when it plays into
 * one, it jumps to the part's end through the video presenter's own seek, with a short note.
 *
 * Only playing into a part skips it: a viewer who seeks into one on purpose (its start too) hears it out, and a part
 * that runs to the video's end is left (a jump there would end the video). Playing into a part is told by the place:
 * from the last tick it moved on no further than the time since, at the video's speed, could take it.
 *
 * Nothing is skipped while the video's place is put back after its stream broke off (D23, keep the place), so the two
 * never undo each other; and while the sleep timer waits for the video's end, a part near the end is left, so the timer
 * still pauses the video before Twitch moves on to the next one.
 */
final class MutedParts {
    private static final int FEATURE = Features.PLAYBACK_SKIP_MUTED;
    static final String QUERY = "query($id: ID!) { video(id: $id) { muteInfo { mutedSegmentConnection { nodes { duration offset } } } } }";
    /** A video that opens this close after a part's start (its first tick) plays into it. */
    static final long ENTER_MILLIS = 3_000;
    /** How much further than the time since the last tick, at the video's speed, the place may move and still play on. */
    static final long SLACK_MILLIS = 1_500;
    /** A part ending this close to the video's end is left alone. */
    static final long END_MILLIS = 2_000;
    /** While the sleep timer waits for the video's end, this much of it at 1x is left after a part, or the part plays. */
    static final long TIMER_END_MILLIS = 10_000;
    /** Parts closer than this are one (Twitch splits a long mute into three-minute pieces). */
    static final long JOIN_MILLIS = 1_000;
    /** At most this many parts are read for a video, and none past this length. */
    static final int MOST = 500;
    static final long LONGEST_MILLIS = 7L * 24 * 60 * 60 * 1000;
    /** Video ids are numbers (GQL's, without Twitch's "v"). */
    private static final int LONGEST_ID = 20;
    /** How long a video whose parts could not be asked for waits before it is asked again. */
    static final long RETRY_MILLIS = 60_000;
    private static final int KEPT = 16;
    /** The muted parts of the videos asked for, by video id, the oldest let go first. */
    static final Map<String, List<long[]>> KNOWN = Collections.synchronizedMap(new LinkedHashMap<String, List<long[]>>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, List<long[]>> eldest) {
            return size() > KEPT;
        }
    });
    /** The video being asked for, and when the last ask failed (0 for none). */
    private static String asking;
    private static String failedVideo;
    private static long failedAt;
    /**
     * The video and its place at the last tick (FRESH before its first, UNKNOWN after a place put back), when that
     * tick was, and the start of the part last skipped or left to play.
     */
    static final long FRESH = -1;
    static final long UNKNOWN = -2;
    private static String video;
    private static long last = FRESH;
    private static long lastAt;
    private static long handled = -1;

    private MutedParts() {
    }

    /** Each tick of the player on screen: a video playing into a muted part jumps past it. */
    static void tick(Object player, Context context) {
        try {
            if (!on()) {
                forget();
                return;
            }
            String id = videoId(player);
            Object media = OnScreen.media(player);
            if (id == null || media == null || OnScreen.live(player)) return;
            if (!id.equals(video)) {
                video = id;
                last = FRESH;
                handled = -1;
            }
            List<long[]> parts = KNOWN.get(id);
            if (parts == null) {
                ask(id);
                return;
            }
            if (PlayerEvents.applied(Features.PLAYBACK_KEEP_PLACE) && KeepPlace.puttingBack()) {
                // The video's place is being put back: where it plays now is not where it played into.
                last = UNKNOWN;
                return;
            }
            long position = PlayerEvents.positionOf(media);
            long previous = last;
            long now = SystemClock.elapsedRealtime();
            long since = now - lastAt;
            last = position;
            lastAt = now;
            if (!"PLAYING".equals(String.valueOf(PlayerEvents.stateOf(media)))) return;
            long[] part = partAt(parts, position);
            if (part == null) {
                handled = -1;
                return;
            }
            if (part[0] == handled) return;
            handled = part[0];
            Float rate = PlayerEvents.rateOf(player);
            float speed = rate == null || rate <= 0 ? 1f : rate;
            if (!playedInto(part, previous, position, since, speed)) return;
            long end = Sleep.endsVideo(player) ? Math.max(END_MILLIS, (long) (TIMER_END_MILLIS * speed)) : END_MILLIS;
            if (part[1] >= PlayerEvents.durationOf(media) - end) return;
            last = part[1];
            seekTo(player, (int) part[1]);
            Notice.show(context, "Skipped a muted part (" + VodChapters.time((int) (part[1] - part[0])) + ")",
                    "ミュートされた区間（" + VodChapters.time((int) (part[1] - part[0])) + "）を飛ばしました");
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Whether the video played into [part] (at [position] now): it opened just after its start ([previous] FRESH), or
     * from before its start it moved on no further than [since] at [speed] could take it (a seek jumps further).
     */
    static boolean playedInto(long[] part, long previous, long position, long since, float speed) {
        if (previous == FRESH) return position - part[0] <= ENTER_MILLIS;
        return previous >= 0 && previous < part[0] && position - previous <= since * speed + SLACK_MILLIS;
    }

    /** Asks for [id]'s parts, unless it is being asked for or failed a moment ago. */
    static void ask(String id) {
        if (id.equals(asking) || id.equals(failedVideo) && SystemClock.elapsedRealtime() - failedAt < RETRY_MILLIS) return;
        asking = id;
        Gql.ask(FEATURE, QUERY, "id", id, MutedParts::read, parts -> {
            // An answer for a video left meanwhile keeps its parts, and leaves the ask of the one on screen waiting.
            if (id.equals(asking)) asking = null;
            KNOWN.put(id, parts);
        }, () -> {
            if (id.equals(asking)) asking = null;
            failedVideo = id;
            failedAt = SystemClock.elapsedRealtime();
        });
    }

    /** The part [position] is in, as {start, end} in milliseconds, or null. */
    static long[] partAt(List<long[]> parts, long position) {
        for (long[] part : parts) {
            if (position >= part[0] && position < part[1]) return part;
        }
        return null;
    }

    /** The muted parts in GQL's answer, in order and joined where they touch; null when the answer has no video. */
    static List<long[]> read(JSONObject data) {
        JSONObject video = data.optJSONObject("video");
        if (video == null) return null;
        JSONObject info = video.optJSONObject("muteInfo");
        JSONObject connection = info == null ? null : info.optJSONObject("mutedSegmentConnection");
        JSONArray nodes = connection == null ? null : connection.optJSONArray("nodes");
        List<long[]> parts = new ArrayList<>();
        for (int i = 0; nodes != null && i < Math.min(nodes.length(), MOST); i++) {
            JSONObject node = nodes.optJSONObject(i);
            if (node == null) continue;
            // In seconds; checked before they become milliseconds, so a huge number can't wrap round.
            long start = node.optLong("offset", -1);
            long length = node.optLong("duration", 0);
            if (start < 0 || length <= 0 || start > LONGEST_MILLIS / 1000 || length > LONGEST_MILLIS / 1000 - start) continue;
            parts.add(new long[]{start * 1000, (start + length) * 1000});
        }
        parts.sort((a, b) -> Long.compare(a[0], b[0]));
        List<long[]> joined = new ArrayList<>();
        for (long[] part : parts) {
            long[] before = joined.isEmpty() ? null : joined.get(joined.size() - 1);
            if (before != null && part[0] <= before[1] + JOIN_MILLIS) before[1] = Math.max(before[1], part[1]);
            else joined.add(part);
        }
        return joined;
    }

    /** The GQL id of the video [presenter] holds, or null: a live stream's or a clip's presenter, or none yet. */
    static String videoId(Object presenter) {
        try {
            Object held = videoOf(presenter);
            String id = held == null ? null : VodChapters.plainId(idOf(held));
            return id != null && !id.isEmpty() && id.length() <= LONGEST_ID && digits(id) ? id : null;
        } catch (ClassCastException notAVideo) {
            return null;
        }
    }

    private static boolean digits(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) < '0' || text.charAt(i) > '9') return false;
        }
        return true;
    }

    private static void forget() {
        video = null;
        last = FRESH;
        handled = -1;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of a video presenter's video (a cast that fails for another presenter). */
    static Object videoOf(Object presenter) {
        return null;
    }

    /** A bridge: the patch fills this with VodModel.getId(). */
    static String idOf(Object video) {
        return null;
    }

    /** A bridge: the patch fills this with the video presenter's seekTo(milliseconds). */
    static void seekTo(Object presenter, int millis) {
    }
}
