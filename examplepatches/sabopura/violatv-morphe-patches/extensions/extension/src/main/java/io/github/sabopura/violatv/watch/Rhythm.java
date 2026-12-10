package io.github.sabopura.violatv.watch;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.json.JSONArray;
import org.json.JSONObject;

import io.github.sabopura.violatv.ads.StitchedAds;

/**
 * A channel's rhythm, from its past streams kept as videos (Twitch's public GQL, without the account): when it went
 * live now, if it is, and when each of its last MOST streams started and how long it ran. From these:
 * - its usual length, the middle of its finished streams' lengths (FEWEST at least),
 * - its usual start on a day of the week, in the phone's time zone: the middle of that weekday's starts, when two or
 *   more of them and at least half fall within an hour of it (a channel that starts anywhere has none). Only a day's
 *   first stream counts, and a stream that began soon after the last one ended (a dropped connection) is that one's.
 * Nothing of it leaves the phone. A channel that keeps no videos has no rhythm, and only its time live shows.
 */
public final class Rhythm {
    public static final String QUERY = "query($login:String!){user(login:$login){stream{createdAt} "
            + "videos(first:30,type:ARCHIVE,sort:TIME){edges{node{createdAt lengthSeconds}}}}}";
    /** About 4 kilobytes for 30 videos. */
    static final int MOST_BYTES = 64 * 1024;
    static final int MOST = 30;
    static final int FEWEST = 3;
    static final long LONGEST_SECONDS = 48L * 60 * 60;
    /** A video that started this close before the live stream is that stream's own, still being recorded. */
    static final long SAME_STREAM_MILLIS = 15 * 60_000;
    /** How far a start may be from the middle of its weekday's and still count as the usual one. */
    static final int NEAR_MINUTES = 60;
    /** A stream that began this soon after the last one ended goes on from it (the connection dropped). */
    static final long RESUMED_MILLIS = 30 * 60_000;

    /** When the stream on now started, or 0 when the channel is offline. */
    public final long live;
    final long[] starts;
    final int[] lengths;

    Rhythm(long live, long[] starts, int[] lengths) {
        this.live = live;
        this.starts = starts;
        this.lengths = lengths;
    }

    /** Channel [login]'s rhythm now, or null when the network or the answer fails. */
    static Rhythm ask(String login) {
        try {
            JSONObject body = new JSONObject().put("query", QUERY).put("variables", new JSONObject().put("login", login));
            return read(new JSONObject(StitchedAds.fetchText(StitchedAds.GQL, body.toString(), MOST_BYTES)).getJSONObject("data"));
        } catch (Exception unanswered) {
            return null;
        }
    }

    /** The rhythm in GQL's "data", or null for a channel that is gone. A broken or impossible video is skipped. */
    public static Rhythm read(JSONObject data) {
        JSONObject user = data.optJSONObject("user");
        if (user == null) return null;
        JSONObject stream = user.optJSONObject("stream");
        long live = stream == null ? 0 : Math.max(0, time(stream.optString("createdAt")));
        JSONObject videos = user.optJSONObject("videos");
        JSONArray edges = videos == null ? null : videos.optJSONArray("edges");
        List<long[]> past = new ArrayList<>();
        for (int i = 0; edges != null && i < edges.length() && past.size() < MOST; i++) {
            JSONObject edge = edges.optJSONObject(i);
            JSONObject node = edge == null ? null : edge.optJSONObject("node");
            if (node == null) continue;
            long start = time(node.optString("createdAt"));
            long seconds = node.optLong("lengthSeconds", -1);
            if (start > 0 && seconds > 0 && seconds <= LONGEST_SECONDS) past.add(new long[] {start, seconds});
        }
        long[] starts = new long[past.size()];
        int[] lengths = new int[past.size()];
        for (int i = 0; i < past.size(); i++) {
            starts[i] = past.get(i)[0];
            lengths[i] = (int) past.get(i)[1];
        }
        return new Rhythm(live, starts, lengths);
    }

    /** GQL's time ("2026-11-29T03:30:05Z", with or without fractions of a second) in milliseconds, or -1. */
    static long time(String text) {
        if (text == null || text.length() < 19) return -1;
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));
            format.setLenient(false);
            return format.parse(text.substring(0, 19)).getTime();
        } catch (Exception unreadable) {
            return -1;
        }
    }

    /** The usual length in minutes, from the streams before the one on now; -1 with fewer than FEWEST. */
    public int usualMinutes() {
        List<Integer> finished = new ArrayList<>();
        for (int i = 0; i < starts.length; i++) {
            if (live == 0 || starts[i] < live - SAME_STREAM_MILLIS) finished.add(lengths[i] / 60);
        }
        if (finished.size() < FEWEST) return -1;
        finished.sort(null);
        return finished.get(finished.size() / 2);
    }

    /**
     * The usual start on [day]'s day of the week, in [day]'s time zone: {minute of the day, how many starts it is
     * from}, or null when that weekday has no usual time.
     */
    int[] usualStart(Calendar day) {
        Calendar at = (Calendar) day.clone();
        int weekday = day.get(Calendar.DAY_OF_WEEK);
        List<Integer> minutes = new ArrayList<>();
        for (long start : firstStarts(at)) {
            at.setTimeInMillis(start);
            if (at.get(Calendar.DAY_OF_WEEK) == weekday) minutes.add(at.get(Calendar.HOUR_OF_DAY) * 60 + at.get(Calendar.MINUTE));
        }
        if (minutes.size() < 2) return null;
        minutes.sort(null);
        int middle = minutes.get(minutes.size() / 2);
        List<Integer> near = new ArrayList<>();
        for (int minute : minutes) if (Math.abs(minute - middle) <= NEAR_MINUTES) near.add(minute);
        if (near.size() < 2 || near.size() * 2 < minutes.size()) return null;
        return new int[] {near.get(near.size() / 2), near.size()};
    }

    /** The starts that began a day's streaming in [zone]'s time zone, oldest first: a day's first, not resuming the last one. */
    List<Long> firstStarts(Calendar zone) {
        Integer[] order = new Integer[starts.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (one, other) -> Long.compare(starts[one], starts[other]));
        List<Long> first = new ArrayList<>();
        String lastDay = null;
        long lastEnd = Long.MIN_VALUE;
        for (int i : order) {
            zone.setTimeInMillis(starts[i]);
            String date = zone.get(Calendar.YEAR) + "-" + zone.get(Calendar.DAY_OF_YEAR);
            boolean resumed = lastEnd != Long.MIN_VALUE && starts[i] - lastEnd < RESUMED_MILLIS;
            lastEnd = Math.max(lastEnd, starts[i] + lengths[i] * 1000L);
            if (resumed || date.equals(lastDay)) continue;
            lastDay = date;
            first.add(starts[i]);
        }
        return first;
    }

    /**
     * What goes after Twitch's time live while the stream is live at [now]: how long the channel usually streams, or
     * that this one runs longer than usual; null without a usual length. [narrow] says it in fewer letters
     * ("· ~4.5h", "・ 長め"), for a screen where the long one would reach the buttons on the right.
     */
    public String after(long now, boolean japanese, boolean narrow) {
        int usual = usualMinutes();
        if (usual < 0) return null;
        int on = (int) Math.max(0, (now - live) / 60_000);
        if (on > usual + 15) {
            if (narrow) return japanese ? " ・ 長め" : " · longer";
            return japanese ? " ・ いつもより長め" : " · longer than usual";
        }
        if (narrow) return (japanese ? " ・ いつも " : " · ~") + shortSpan(roughly(usual), japanese);
        return (japanese ? " ・ いつもは " : " · usually ") + span(roughly(usual), japanese);
    }

    /** [minutes], a multiple of half an hour, in few letters: "4.5h" or "4.5 時間", "3h", "30m". */
    static String shortSpan(int minutes, boolean japanese) {
        if (minutes < 60) return minutes + (japanese ? " 分" : "m");
        String hours = minutes % 60 == 0 ? String.valueOf(minutes / 60) : minutes / 60 + ".5";
        return hours + (japanese ? " 時間" : "h");
    }

    /** [minutes] to the nearest half hour, half an hour at least. */
    static int roughly(int minutes) {
        return Math.max(30, Math.round(minutes / 30f) * 30);
    }

    /** "2 時間 10 分" or "2h 10m"; "45 分" or "45m" under an hour; "3 時間" or "3h" on the hour. */
    public static String span(int minutes, boolean japanese) {
        int hours = minutes / 60;
        int rest = minutes % 60;
        if (hours == 0) return rest + (japanese ? " 分" : "m");
        String text = hours + (japanese ? " 時間" : "h");
        return rest == 0 ? text : text + (japanese ? " " + rest + " 分" : " " + rest + "m");
    }

    /** The rhythm as the job keeps it between runs (in this app only), with when it was asked. */
    String write(long asked) throws Exception {
        JSONArray past = new JSONArray();
        for (int i = 0; i < starts.length; i++) past.put(new JSONArray().put(starts[i]).put(lengths[i]));
        return new JSONObject().put("asked", asked).put("past", past).toString();
    }

    /** A kept rhythm (without the live stream, which a look asks anew) and when it was asked, or null for an unreadable one. */
    static Object[] restore(String kept) {
        try {
            JSONObject stored = new JSONObject(kept);
            JSONArray past = stored.getJSONArray("past");
            int count = Math.min(past.length(), MOST);
            long[] starts = new long[count];
            int[] lengths = new int[count];
            for (int i = 0; i < count; i++) {
                starts[i] = past.getJSONArray(i).getLong(0);
                lengths[i] = past.getJSONArray(i).getInt(1);
            }
            return new Object[] {new Rhythm(0, starts, lengths), stored.getLong("asked")};
        } catch (Exception unreadable) {
            return null;
        }
    }
}
