/*
 * Ported from ShindouAris/morphe-patches (GPLv3), dev v1.18.0-dev.4 (4f2513c), and the
 * Waze Mod upstream traffic sync commit 3fb2764. Modified for Forsigh Patches' 5.30 port.
 */
package io.github.forsigh.waze.extension.googletraffic;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class TrafficMapContent {
    static final int GREEN = 11;
    private static final int AMBER = 2;
    private static final int LIGHT_RED = 4;
    static final int DASHED_CLOSURE = 8;
    private static final int TRAFFIC_ID_BASE = 0x40000000;
    private static final int ID_MASK = 0x3fffffff;
    private static final int MAX_RENDER_LINES = 2048;
    private static final int MAX_RENDER_VERTICES = 16384;
    private static final int MAX_GREEN_LINES = MAX_RENDER_LINES;
    private static final int[] STYLE_PRIORITY = {DASHED_CLOSURE, LIGHT_RED, AMBER, GREEN};
    private static final byte[] ALL_ZOOMS = allZooms();

    private TrafficMapContent() {}

    public static byte[] encode(List<TrafficTileDecoder.Line> lines) {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        Set<Integer> ids = new HashSet<>();
        List<TrafficTileDecoder.Line> green = linesOfStyle(lines, GREEN);
        int greenLimit = Math.min(MAX_GREEN_LINES, green.size());
        int vertexCount = 0;
        for (int priority : STYLE_PRIORITY) {
            List<TrafficTileDecoder.Line> candidates = priority == GREEN ? green : linesOfStyle(lines, priority);
            int greenCount = 0;
            for (TrafficTileDecoder.Line line : candidates) {
                if (ids.size() >= MAX_RENDER_LINES || (priority == GREEN && greenCount >= greenLimit)) break;
                int count = line.coordinates.length / 2;
                if (count > MAX_RENDER_VERTICES - vertexCount) continue;
                int hash = (31 * Arrays.hashCode(line.coordinates) + priority) & ID_MASK;
                while (!ids.add(TRAFFIC_ID_BASE | hash)) hash = (hash + 1) & ID_MASK;
                // The PRIMARY variants draw the wide traffic stroke over the road; the SECONDARY
                // variants are road-width strokes and look like thin lines on the map.
                writeLine(result, line.coordinates, TRAFFIC_ID_BASE | hash, priority);
                vertexCount += count;
                if (priority == GREEN) greenCount++;
            }
        }
        return result.toByteArray();
    }

    // The stock traffic view model creates a separate drawable for each line.
    // Spend the limited budget on nearby roads, including a small margin for pans.
    static final class Window {
        final double lat, lon, height, width;

        Window(double south, double west, double north, double east) {
            lat = (south + north) * 0.5;
            lon = (west + east) * 0.5;
            height = north - south;
            width = east - west;
        }

        double distance(int[] points) {
            double left = Double.MAX_VALUE, bottom = left, right = -left, top = -left;
            for (int i = 0; i < points.length; i += 2) {
                double y = (points[i] * 1e-6 - lat) / height;
                double x = ViewportTiles.wrapLongitude(points[i + 1] * 1e-6 - lon) / width;
                left = Math.min(left, x);
                right = Math.max(right, x);
                bottom = Math.min(bottom, y);
                top = Math.max(top, y);
            }
            return Math.max(0, Math.max(Math.max(left, -right), Math.max(bottom, -top)));
        }
    }

    private static final class Candidate {
        final int[] points;
        final int density;
        final double score;
        Candidate(int[] points, int density, double distance) {
            this.points = points;
            this.density = density;
            this.score = distance + (density == 5 ? 0.10 : density == 1 ? 0.04 : 0);
        }
    }

    static byte[] encodeFlow(List<TrafficTileDecoder.Line> lines, Window window) {
        List<Candidate> candidates = new ArrayList<>();
        // Road closures remain Waze's responsibility. No route times or incidents are supplied.
        for (int style : new int[]{LIGHT_RED, AMBER, GREEN}) {
            for (TrafficTileDecoder.Line line : linesOfStyle(lines, style)) {
                double distance = window.distance(line.coordinates);
                if (distance <= 0.65)
                    candidates.add(new Candidate(line.coordinates, style == GREEN ? 5 :
                            style == AMBER ? 1 : 2, distance));
            }
        }
        candidates.sort((a, b) -> Double.compare(a.score, b.score));
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        Set<Integer> ids = new HashSet<>();
        int green = 0, vertices = 0;
        for (Candidate line : candidates) {
            if (ids.size() >= 192) break;
            if (line.density == 5 && green >= MAX_GREEN_LINES) continue;
            int count = line.points.length / 2;
            if (count > MAX_RENDER_VERTICES - vertices) continue;
            int id = TRAFFIC_ID_BASE | ((31 * Arrays.hashCode(line.points) + line.density) & ID_MASK);
            if (!ids.add(id)) continue;
            // Little-endian records, with coordinates in Waze's x/y order.
            word(result, id);
            word(result, line.density);
            word(result, count);
            for (int i = 0; i < line.points.length; i += 2) {
                word(result, line.points[i + 1]);
                word(result, line.points[i]);
            }
            vertices += count;
            if (line.density == 5) green++;
        }
        return result.toByteArray();
    }

    private static List<TrafficTileDecoder.Line> linesOfStyle(List<TrafficTileDecoder.Line> lines, int style) {
        List<TrafficTileDecoder.Line> matches = new ArrayList<>();
        for (TrafficTileDecoder.Line line : lines) {
            if (line.coordinates.length >= 4 && style(line.style) == style) matches.add(line);
        }
        return TrafficLineGeometry.joinConnected(matches, style);
    }

    private static void writeLine(ByteArrayOutputStream result, int[] coordinates, int id, int style) {
        ByteArrayOutputStream polyline = new ByteArrayOutputStream();
        integer(polyline, 1, id);
        for (int i = 0; i < coordinates.length; i += 2) {
            int latitude = coordinates[i], longitude = coordinates[i + 1];
            messageHeader(polyline, 3, 2 + varintSize(latitude) + varintSize(longitude));
            integer(polyline, 1, latitude);
            integer(polyline, 2, longitude);
        }
        ByteArrayOutputStream extended = new ByteArrayOutputStream();
        message(extended, 1, polyline.toByteArray());
        integer(extended, 2, style);
        message(extended, 3, ALL_ZOOMS);
        message(extended, 4, ("wazemod-traffic-" + Integer.toHexString(id)).getBytes(StandardCharsets.UTF_8));
        message(result, 4, extended.toByteArray());
    }

    private static byte[] allZooms() {
        ByteArrayOutputStream range = new ByteArrayOutputStream();
        // Negative zero keeps the stock zoom range and marks these lines for the optional ARM64 mesh cache.
        fixedFloat(range, 1, -0.0f);
        fixedFloat(range, 2, 1f);
        return range.toByteArray();
    }

    private static void fixedFloat(ByteArrayOutputStream out, int field, float value) {
        varint(out, (field << 3) | 5);
        word(out, Float.floatToIntBits(value));
    }

    private static void word(ByteArrayOutputStream out, int bits) {
        for (int shift = 0; shift < 32; shift += 8) out.write(bits >>> shift);
    }

    static byte[] withOverlay(byte[] stock, byte[] traffic) {
        if (traffic.length == 0) return stock;
        byte[] content = new byte[traffic.length + stock.length];
        System.arraycopy(traffic, 0, content, 0, traffic.length);
        System.arraycopy(stock, 0, content, traffic.length, stock.length);
        return content;
    }

    static int style(int source) {
        switch (source) {
            case 963: case 970: case 978: case 985: case 993:
            case 1000: case 1008: case 1015: case 1023: case 1030: return GREEN;
            case 964: case 971: case 979: case 986: case 994:
            case 1001: case 1009: case 1016: case 1024: case 1031: return AMBER;
            case 965: case 972: case 980: case 987: case 995:
            case 1002: case 1010: case 1017: case 1025: case 1032: return LIGHT_RED;
            case 966: case 973: case 981: case 988: case 996:
            case 1003: case 1011: case 1018: case 1026: case 1033: return LIGHT_RED;
            case 967: case 974: case 982: case 989: case 997:
            case 1004: case 1012: case 1019: case 1027: case 1034: return DASHED_CLOSURE;
            default: return -1;
        }
    }

    private static void integer(ByteArrayOutputStream out, int field, long value) {
        varint(out, field << 3);
        varint(out, value);
    }
    private static void message(ByteArrayOutputStream out, int field, byte[] value) {
        messageHeader(out, field, value.length);
        out.write(value, 0, value.length);
    }
    private static void messageHeader(ByteArrayOutputStream out, int field, int length) {
        varint(out, (field << 3) | 2);
        varint(out, length);
    }
    private static int varintSize(long value) {
        return Math.max(1, (70 - Long.numberOfLeadingZeros(value)) / 7);
    }
    private static void varint(ByteArrayOutputStream out, long value) {
        while ((value & ~127L) != 0) {
            out.write(((int) value & 127) | 128);
            value >>>= 7;
        }
        out.write((int) value);
    }
}

