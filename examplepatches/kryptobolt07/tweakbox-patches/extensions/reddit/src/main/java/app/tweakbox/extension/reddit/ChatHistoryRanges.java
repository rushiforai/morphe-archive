package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Disjoint inclusive ranges of positions accounted for in one Matrix stream. Each range knows when its first and last
 * message were sent, so a search can tell how far back it has looked. Zero means the time is unknown.
 */
final class ChatHistoryRanges {
    static final class Span {
        final long start, end, first, last;

        private Span(long start, long end, long first, long last) {
            this.start = start;
            this.end = end;
            this.first = first;
            this.last = last;
        }
    }

    private final TreeMap<Long, Span> ranges = new TreeMap<>();

    void add(long start, long end) { add(start, end, 0, 0); }

    void add(ChatHistoryRanges other) {
        for (Span span : other.ranges.values()) add(span.start, span.end, span.first, span.last);
    }

    boolean covers(ChatHistoryRanges other) {
        for (Span span : other.ranges.values()) {
            Span here = at(span.start);
            if (here == null || here.end < span.end) return false;
        }
        return true;
    }

    /** The newest known part, or null. */
    Span newest() { return ranges.isEmpty() ? null : ranges.lastEntry().getValue(); }

    void add(long start, long end, long first, long last) {
        if (start < 0 || start > end || end == Long.MAX_VALUE) return;
        Span merged = new Span(start, end, first, last);
        Map.Entry<Long, Span> left = ranges.floorEntry(start);
        if (left != null && left.getValue().end >= start - 1) merged = join(left.getValue(), merged);
        Map.Entry<Long, Span> next = ranges.ceilingEntry(start);
        while (next != null && next.getKey() <= merged.end + 1) {
            merged = join(merged, next.getValue());
            ranges.remove(next.getKey());
            next = ranges.ceilingEntry(start);
        }
        ranges.put(merged.start, merged);
    }

    /** {@code a} starts first. The outer edges keep their own times. */
    private static Span join(Span a, Span b) {
        long first = a.start == b.start && a.first == 0 ? b.first : a.first;
        Span top = b.end > a.end || (b.end == a.end && a.last == 0) ? b : a;
        return new Span(a.start, top.end, first, top.last);
    }

    Span at(long value) {
        Map.Entry<Long, Span> known = ranges.floorEntry(value);
        return known != null && known.getValue().end >= value ? known.getValue() : null;
    }

    Span below(long value) {
        Map.Entry<Long, Span> known = ranges.floorEntry(value);
        return known == null ? null : known.getValue();
    }

    /** Give up everything up to and including {@code position}. What remains below the cut is older than {@code time}. */
    void cut(long position, long time) {
        List<Span> affected = new ArrayList<>(ranges.headMap(position, true).values());
        for (Span span : affected) {
            ranges.remove(span.start);
            if (span.end > position) ranges.put(position + 1, new Span(position + 1, span.end, time, span.last));
        }
    }

    String encode() {
        StringBuilder out = new StringBuilder();
        for (Span range : ranges.values()) {
            if (out.length() != 0) out.append(',');
            out.append(range.start).append(':').append(range.end);
            if (range.first != 0 || range.last != 0) out.append(':').append(range.first).append(':').append(range.last);
        }
        return out.toString();
    }

    void restore(String encoded) {
        if (encoded.isEmpty()) return;
        for (String span : encoded.split(",")) {
            String[] part = span.split(":");
            add(Long.parseLong(part[0]), Long.parseLong(part[1]),
                    part.length > 3 ? Long.parseLong(part[2]) : 0, part.length > 3 ? Long.parseLong(part[3]) : 0);
        }
    }
}
