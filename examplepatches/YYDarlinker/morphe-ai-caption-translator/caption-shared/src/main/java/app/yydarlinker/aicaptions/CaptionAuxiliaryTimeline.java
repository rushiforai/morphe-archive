package app.yydarlinker.aicaptions;

import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

/** An immutable index over the parser's raw cue intervals, including overlapping authored cues. */
public final class CaptionAuxiliaryTimeline {
    public record TimedText(long startMs, long endMs, String text) {}

    public static CaptionAuxiliaryTimeline of(List<TimedText> timedText) {
        List<CaptionDocument.Cue> cues = new ArrayList<>(timedText.size());
        for (TimedText cue : timedText)
            cues.add(new CaptionDocument.Cue(cue.startMs, cue.endMs, cue.text));
        return new CaptionAuxiliaryTimeline(cues);
    }

    private final CaptionDocument.Cue[] cues;
    private final long[] latestEnd;
    private final long[] boundaries;
    private final int leaves;

    CaptionAuxiliaryTimeline(List<CaptionDocument.Cue> raw) {
        cues = raw.stream().sorted(Comparator.comparingLong(cue -> cue.startMs))
                .toArray(CaptionDocument.Cue[]::new);
        leaves = Integer.highestOneBit(Math.max(1, cues.length - 1)) << 1;
        latestEnd = new long[leaves * 2];
        boundaries = new long[cues.length * 2];
        for (int i = 0; i < cues.length; i++) {
            latestEnd[leaves + i] = cues[i].endMs;
            boundaries[2 * i] = cues[i].startMs;
            boundaries[2 * i + 1] = cues[i].endMs;
        }
        Arrays.sort(boundaries);
        for (int i = leaves - 1; i > 0; i--)
            latestEnd[i] = Math.max(latestEnd[2 * i], latestEnd[2 * i + 1]);
    }

    public List<TimedText> timedText() {
        var result = new ArrayList<TimedText>(cues.length);
        for (var cue : cues) result.add(new TimedText(cue.startMs, cue.endMs, cue.text));
        return List.copyOf(result);
    }

    /** Select the most recently started active cue. A gap yields an empty sample. */
    public String at(long time) {
        int lo = 0, hi = cues.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (cues[mid].startMs <= time) lo = mid + 1;
            else hi = mid;
        }
        if (lo == 0) return "";
        int index = activeBefore(1, 0, leaves, lo, time);
        return index < 0 ? "" : cues[index].text;
    }

    public long nextBoundary(long time) {
        int lo = 0, hi = boundaries.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (boundaries[mid] <= time) lo = mid + 1;
            else hi = mid;
        }
        return lo == boundaries.length ? -1 : boundaries[lo];
    }

    private int activeBefore(int node, int start, int end, int limit, long time) {
        if (start >= limit || latestEnd[node] <= time) return -1;
        if (end - start == 1) return start;
        int mid = (start + end) >>> 1;
        int later = activeBefore(2 * node + 1, mid, end, limit, time);
        return later >= 0 ? later : activeBefore(2 * node, start, mid, limit, time);
    }
}
