/*
 * Ported from ShindouAris/morphe-patches (GPLv3), dev v1.18.0-dev.4 (4f2513c), and the
 * Waze Mod upstream traffic sync commit 3fb2764. Modified for Forsigh Patches' 5.30 port.
 */
package io.github.forsigh.waze.extension.googletraffic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class TrafficLineGeometry {
    private static final double TOLERANCE_SQUARED = Math.pow(1_000_000.0 / 112_000, 2);
    private static final int WINDOW_SEGMENTS = 32;
    private static final int MAX_JOINED_COORDINATES = 128;
    private static final int AMBIGUOUS = -1;

    private TrafficLineGeometry() {}

    /**
     * Join unambiguous ends of same-style lines in their original direction. A fork, crossed
     * endpoint or long chain stays split, and dashed closures keep their original dash breaks.
     */
    static List<TrafficTileDecoder.Line> joinConnected(List<TrafficTileDecoder.Line> lines, int style) {
        if (lines.size() < 2 || style == TrafficMapContent.DASHED_CLOSURE) return lines;
        Map<Long, Integer> starts = new HashMap<>();
        Map<Long, Integer> ends = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            int[] points = lines.get(i).coordinates;
            starts.merge(endpoint(points, 0), i, (a, b) -> AMBIGUOUS);
            ends.merge(endpoint(points, points.length - 2), i, (a, b) -> AMBIGUOUS);
        }
        List<TrafficTileDecoder.Line> result = new ArrayList<>(lines.size());
        boolean[] emitted = new boolean[lines.size()];
        for (int i = 0; i < lines.size(); i++) {
            if (emitted[i]) continue;
            int[] original = lines.get(i).coordinates;
            int head = i;
            int headSize = original.length;
            while (headSize < MAX_JOINED_COORDINATES) {
                int[] points = lines.get(head).coordinates;
                long start = endpoint(points, 0);
                int prior = ends.getOrDefault(start, AMBIGUOUS);
                if (prior < 0 || prior == i || emitted[prior] || starts.get(start) != head) break;
                int previousSize = lines.get(prior).coordinates.length - 2;
                if (headSize + previousSize > MAX_JOINED_COORDINATES) break;
                head = prior;
                headSize += previousSize;
            }

            int last = head;
            int[] points = lines.get(head).coordinates;
            int[] joined = null;
            int length = points.length;
            emitted[head] = true;
            while (length < MAX_JOINED_COORDINATES) {
                long end = endpoint(points, points.length - 2);
                int next = starts.getOrDefault(end, AMBIGUOUS);
                if (next < 0 || emitted[next] || ends.get(end) != last) break;
                int[] following = lines.get(next).coordinates;
                int added = following.length - 2;
                if (length + added > MAX_JOINED_COORDINATES) break;
                if (joined == null) joined = Arrays.copyOf(points, MAX_JOINED_COORDINATES);
                System.arraycopy(following, 2, joined, length, added);
                length += added;
                emitted[next] = true;
                last = next;
                points = following;
            }
            if (joined == null) result.add(lines.get(head));
            else result.add(new TrafficTileDecoder.Line(lines.get(head).style, Arrays.copyOf(joined, length)));
        }
        return result;
    }

    private static long endpoint(int[] points, int i) {
        return ((long) points[i] << 32) | (points[i + 1] & 0xffffffffL);
    }

    static List<TrafficTileDecoder.Line> simplify(List<TrafficTileDecoder.Line> lines) {
        List<TrafficTileDecoder.Line> changed = null;
        for (int i = 0; i < lines.size(); i++) {
            TrafficTileDecoder.Line original = lines.get(i);
            TrafficTileDecoder.Line line = simplify(original);
            if (line == original) continue;
            if (changed == null) changed = new ArrayList<>(lines);
            changed.set(i, line);
        }
        return changed == null ? lines : changed;
    }

    private static TrafficTileDecoder.Line simplify(TrafficTileDecoder.Line line) {
        int style = TrafficMapContent.style(line.style);
        int[] points = line.coordinates;
        int count = points.length / 2;
        if (style < 0 || style == TrafficMapContent.DASHED_CLOSURE || count < 3
                || (points[0] == points[points.length - 2] && points[1] == points[points.length - 1])) {
            return line;
        }
        for (int i = 3; i < points.length; i += 2) {
            if (Math.abs((long) points[i] - points[i - 2]) >= 180_000_000) return line;
        }

        boolean[] removed = new boolean[count];
        int discarded = 0;
        for (int start = 0; start < count - 1; start += WINDOW_SEGMENTS) {
            int end = Math.min(start + WINDOW_SEGMENTS, count - 1);
            discarded += simplifyRange(points, start, end, removed);
        }
        if (discarded == 0) return line;

        int[] coordinates = new int[(count - discarded) * 2];
        int destination = 0;
        for (int i = 0; i < count; i++) {
            if (removed[i]) continue;
            coordinates[destination++] = points[i * 2];
            coordinates[destination++] = points[i * 2 + 1];
        }
        return new TrafficTileDecoder.Line(line.style, coordinates);
    }

    private static int simplifyRange(int[] points, int start, int end, boolean[] removed) {
        double lat = points[start * 2];
        double lon = points[start * 2 + 1];
        double dLat = points[end * 2] - lat;
        double dLon = points[end * 2 + 1] - lon;
        double lengthSquared = dLat * dLat + dLon * dLon;
        if (lengthSquared == 0 || Math.abs(dLon) >= 180_000_000) return 0;

        double furthest = TOLERANCE_SQUARED;
        int keep = -1;
        for (int i = start + 1; i < end; i++) {
            double offsetLat = points[i * 2] - lat;
            double offsetLon = points[i * 2 + 1] - lon;
            double fraction = Math.max(0, Math.min(1, (offsetLat * dLat + offsetLon * dLon) / lengthSquared));
            double latError = offsetLat - fraction * dLat;
            double lonError = offsetLon - fraction * dLon;
            double distanceSquared = latError * latError + lonError * lonError;
            if (distanceSquared > furthest) {
                furthest = distanceSquared;
                keep = i;
            }
        }
        if (keep >= 0) {
            return simplifyRange(points, start, keep, removed) + simplifyRange(points, keep, end, removed);
        }
        for (int i = start + 1; i < end; i++) removed[i] = true;
        return end - start - 1;
    }
}

