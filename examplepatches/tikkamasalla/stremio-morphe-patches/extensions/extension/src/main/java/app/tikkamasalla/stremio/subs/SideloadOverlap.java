package app.tikkamasalla.stremio.subs;

import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Keeps overlapping cues of a sideloaded subtitle file (SRT) alive in Stremio's built-in player.
 *
 * <p>Stremio loads addon subtitles through SingleSampleMediaSource (Media3 leaves
 * parseSubtitlesDuringExtraction off and nothing here turns it on), so the whole file is decoded by
 * DelegatingSubtitleDecoder, which calls SubtitleParser.parseToLegacySubtitle and builds a
 * {@code CuesWithTimingSubtitle}. That constructor keeps one cue list per event time and, when a cue
 * starts before the previous one ended (or two cues start together), logs "Truncating unsupported
 * overlapping cues" and replaces the earlier cue: the viewer sees only the later line, and the
 * SubOverlap stack never gets two cues to merge.
 *
 * <p>Hook: the constructor's argument list passes through {@link #expandLegacyCues} first. The list
 * is cut into consecutive slices in which every cue alive in that stretch is present, so the
 * constructor sees no overlap and each event carries the full set of live cues (earliest start
 * first, the order the merging cue resolver uses). {@code SubtitleView.setCues} then receives both
 * cues and SdhAvoid.cleanCues merges them with SubOverlap (on Exo-engine builds; see
 * SubOverlap.exoEngine). A list without overlap comes back as the same instance. Where the
 * Media3 extractor class is renamed or absent (or on any failure) the list passes through untouched.
 */
public final class SideloadOverlap {
    private static final String TAG = "SubOverlap";
    private static final String TIMING_CLASS = "androidx.media3.extractor.text.CuesWithTiming";
    /** Media3 C.TIME_UNSET. */
    static final long TIME_UNSET = Long.MIN_VALUE + 1;

    private SideloadOverlap() {
    }

    /** One stretch of the split: [startUs, startUs + durUs) and the input entries alive in it, ascending by start. */
    static final class Slice {
        final long startUs;
        final long durUs;
        final int[] members;

        Slice(long startUs, long durUs, int[] members) {
            this.startUs = startUs;
            this.durUs = durUs;
            this.members = members;
        }
    }

    /**
     * Pure split. Null (caller keeps the list as it is) when there are fewer than two entries, any
     * duration is unset or negative, or no entry starts before an earlier one ended. Zero-length
     * entries are never visible and never part of a slice. Slices come out in time order; members
     * keep (start, input index) order, so ties stay in file order.
     */
    static List<Slice> slices(long[] startUs, long[] durUs) {
        if (startUs == null || durUs == null || startUs.length != durUs.length || startUs.length < 2) return null;
        int n = startUs.length;
        for (int i = 0; i < n; i++) {
            if (durUs[i] == TIME_UNSET || durUs[i] < 0 || startUs[i] == TIME_UNSET) return null;
        }
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        final long[] s = startUs;
        Arrays.sort(order, (a, b) -> s[a] != s[b] ? Long.compare(s[a], s[b]) : Integer.compare(a, b));
        boolean overlap = false;
        long maxEnd = Long.MIN_VALUE;
        for (int k = 0; k < n; k++) {
            int e = order[k];
            if (durUs[e] == 0) continue;
            if (maxEnd != Long.MIN_VALUE && startUs[e] < maxEnd) overlap = true;
            maxEnd = Math.max(maxEnd, startUs[e] + durUs[e]);
        }
        if (!overlap) return null;

        long[] bounds = new long[2 * n];
        int bc = 0;
        for (int i = 0; i < n; i++) {
            if (durUs[i] == 0) continue;
            bounds[bc++] = startUs[i];
            bounds[bc++] = startUs[i] + durUs[i];
        }
        Arrays.sort(bounds, 0, bc);
        int u = 0;
        for (int i = 0; i < bc; i++) {
            if (u == 0 || bounds[i] != bounds[u - 1]) bounds[u++] = bounds[i];
        }

        List<Slice> out = new ArrayList<Slice>();
        List<Integer> active = new ArrayList<Integer>();
        int next = 0;
        for (int b = 0; b + 1 < u; b++) {
            long at = bounds[b];
            for (int a = active.size() - 1; a >= 0; a--) {
                int e = active.get(a);
                if (startUs[e] + durUs[e] <= at) active.remove(a);
            }
            while (next < n && startUs[order[next]] <= at) {
                int e = order[next++];
                if (durUs[e] > 0) active.add(e);
            }
            if (active.isEmpty()) continue;
            int[] members = new int[active.size()];
            for (int a = 0; a < members.length; a++) members[a] = active.get(a);
            out.add(new Slice(at, bounds[b + 1] - at, members));
        }
        return out;
    }

    /**
     * Constructor hook of CuesWithTimingSubtitle (see the class comment). Same list back when nothing
     * overlaps, when the Media3 extractor class is absent (renamed builds), off Exo-engine builds,
     * or on any failure.
     */
    @SuppressWarnings("rawtypes")
    public static List expandLegacyCues(List timings) {
        try {
            if (timings == null || timings.size() < 2 || !SubOverlap.exoEngine()) return timings;
            Class<?> type = Class.forName(TIMING_CLASS, false, SideloadOverlap.class.getClassLoader());
            return expandWith(timings, type);
        } catch (Throwable error) {
            return timings;
        }
    }

    /** {@link #expandLegacyCues} against a given CuesWithTiming-shaped class (cues, startTimeUs, durationUs; ctor (List, long, long)). */
    @SuppressWarnings({"rawtypes", "unchecked"})
    static List expandWith(List timings, Class<?> type) {
        try {
            int n = timings.size();
            Field cuesField = type.getField("cues");
            Field startField = type.getField("startTimeUs");
            Field durField = type.getField("durationUs");
            Constructor<?> ctor = type.getConstructor(List.class, long.class, long.class);
            long[] start = new long[n];
            long[] dur = new long[n];
            for (int i = 0; i < n; i++) {
                Object item = timings.get(i);
                if (item == null || !type.isInstance(item)) return timings;
                start[i] = startField.getLong(item);
                dur[i] = durField.getLong(item);
            }
            List<Slice> parts = slices(start, dur);
            if (parts == null) return timings;
            List out = new ArrayList(parts.size());
            for (Slice part : parts) {
                if (part.members.length == 1) {
                    int only = part.members[0];
                    if (start[only] == part.startUs && dur[only] == part.durUs) {
                        out.add(timings.get(only)); // untouched stretch: the original object
                        continue;
                    }
                }
                List cues = new ArrayList();
                for (int member : part.members) cues.addAll((List) cuesField.get(timings.get(member)));
                out.add(ctor.newInstance(cues, part.startUs, part.durUs));
            }
            Log.i(TAG, "sideloaded overlap kept: " + n + " cues -> " + out.size() + " events");
            return out;
        } catch (Throwable error) {
            return timings;
        }
    }
}
