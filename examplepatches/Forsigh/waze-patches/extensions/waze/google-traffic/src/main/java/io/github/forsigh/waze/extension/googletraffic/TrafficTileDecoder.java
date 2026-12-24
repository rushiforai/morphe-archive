/*
 * Ported from ShindouAris/morphe-patches (GPLv3), dev v1.18.0-dev.4 (4f2513c), and the
 * Waze Mod upstream traffic sync commit 3fb2764. Modified for Forsigh Patches' 5.30 port.
 */
package io.github.forsigh.waze.extension.googletraffic;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public final class TrafficTileDecoder {
    private static final int MAX_BYTES = 1 << 20;
    private static final int MAX_VERTICES = 100000;

    public static final class Line {
        public final int style;
        // Alternating latitude and longitude in microdegrees.
        public final int[] coordinates;

        Line(int style, int[] coordinates) {
            this.style = style;
            this.coordinates = coordinates;
        }
    }

    private TrafficTileDecoder() {}

    public static List<Line> decode(byte[] payload, int zoom, int tileX, int tileY)
            throws IOException {
        return decode(payload, zoom, tileX, tileY, true);
    }

    static List<Line> decode(byte[] payload, int zoom, int tileX, int tileY, boolean drawGreenTraffic)
            throws IOException {
        if (payload == null || payload.length == 0 || payload.length > MAX_BYTES
                || zoom < 0 || zoom > 22 || tileX < 0 || tileY < 0
                || tileX >= (1 << zoom) || tileY >= (1 << zoom)) {
            throw new IOException("Invalid tile input");
        }
        byte[] encoded = payload.clone();
        for (int i = 0; i < encoded.length; i++) encoded[i] ^= 95;
        byte[] raw = inflate(encoded);
        Reader tile = new Reader(raw);
        byte[] header = null, encoding = null, lines = null;
        while (tile.next()) {
            if (tile.field == 1 && tile.wire == 2) header = tile.bytes();
            else if (tile.field == 2 && tile.wire == 2) encoding = tile.bytes();
            else if (tile.field == 7 && tile.wire == 2) lines = tile.bytes();
            else tile.skip();
        }
        if (header == null || encoding == null) throw new IOException("Missing tile header");
        int[] h = scalarFields(header, 3);
        int[] e = scalarFields(encoding, 2);
        if (h[0] != zoom || h[1] != tileX || h[2] != tileY || e[0] != 3 || e[1] != 2) {
            throw new IOException("Tile header or encoding mismatch");
        }
        if (lines == null) return Collections.emptyList();
        List<Line> result = new ArrayList<>();
        Reader ops = new Reader(lines);
        while (ops.next()) {
            if (ops.field == 1 && ops.wire == 2) decodeOp(ops.bytes(), zoom, tileX, tileY, drawGreenTraffic, result);
            else ops.skip();
        }
        return Collections.unmodifiableList(result);
    }

    private static void decodeOp(byte[] raw, int zoom, int tileX, int tileY, boolean drawGreenTraffic, List<Line> output)
            throws IOException {
        Reader op = new Reader(raw);
        byte[] packed = null, breaks = null;
        int style = -1;
        while (op.next()) {
            if (op.field == 1 && op.wire == 2) packed = op.bytes();
            else if (op.field == 2 && op.wire == 2) breaks = op.bytes();
            else if (op.field == 11 && op.wire == 0) style = op.integer();
            else op.skip();
        }
        if (packed == null || style < 0) throw new IOException("Invalid line operation");
        if (!drawGreenTraffic && TrafficMapContent.style(style) == TrafficMapContent.GREEN) return;
        Reader coords = new Reader(packed);
        List<Integer> points = new ArrayList<>();
        long x = 0, y = 0;
        while (coords.remaining()) {
            long dx = coords.varint();
            if (!coords.remaining()) throw new IOException("Odd coordinate count");
            long dy = coords.varint();
            x += (dx >>> 1) ^ -(dx & 1);
            y += (dy >>> 1) ^ -(dy & 1);
            if (points.size() / 2 >= MAX_VERTICES || x < -1048576 || x > 1048576
                    || y < -1048576 || y > 1048576) throw new IOException("Invalid vertices");
            double scale = 1 << zoom;
            double lon = (tileX + x / 1024.0) / scale * 360 - 180;
            double lat = Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * (tileY + y / 1024.0) / scale))));
            points.add((int) Math.floor(lat * 1000000 + 0.5));
            points.add((int) Math.floor(lon * 1000000 + 0.5));
        }
        int count = points.size() / 2;
        Reader ends = new Reader(breaks == null ? new byte[0] : breaks);
        int start = 0;
        while (ends.remaining()) {
            int end = ends.integer();
            addLine(points, start, end, count, style, output);
            start = end;
        }
        addLine(points, start, count, count, style, output);
    }

    private static void addLine(List<Integer> points, int start, int end, int count,
                                int style, List<Line> output) throws IOException {
        if (end < start || end > count) throw new IOException("Invalid line break");
        if (end - start < 2) return;
        int[] line = new int[(end - start) * 2];
        for (int i = 0; i < line.length; i++) line[i] = points.get(start * 2 + i);
        output.add(new Line(style, line));
    }

    private static int[] scalarFields(byte[] raw, int count) throws IOException {
        int[] values = new int[count];
        java.util.Arrays.fill(values, -1);
        Reader reader = new Reader(raw);
        while (reader.next()) {
            if (reader.field >= 1 && reader.field <= count && reader.wire == 0) {
                values[reader.field - 1] = reader.integer();
            } else reader.skip();
        }
        return values;
    }

    private static byte[] inflate(byte[] input) throws IOException {
        Inflater inflater = new Inflater(true);
        try {
            inflater.setInput(input);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            while (!inflater.finished()) {
                int n = inflater.inflate(buffer);
                if (n == 0) throw new IOException("Incomplete compressed tile");
                if (out.size() > MAX_BYTES - n) throw new IOException("Tile too large");
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        } catch (DataFormatException e) {
            throw new IOException("Invalid compressed tile", e);
        } finally {
            inflater.end();
        }
    }

    private static final class Reader {
        final byte[] data;
        int offset, field, wire;
        Reader(byte[] data) { this.data = data; }
        boolean remaining() { return offset < data.length; }
        long varint() throws IOException {
            long value = 0;
            for (int shift = 0; shift < 64; shift += 7) {
                if (!remaining()) throw new IOException("Truncated varint");
                int b = data[offset++] & 255;
                if (shift == 63 && (b & 254) != 0) throw new IOException("Varint overflow");
                value |= (long) (b & 127) << shift;
                if ((b & 128) == 0) return value;
            }
            throw new IOException("Varint overflow");
        }
        int integer() throws IOException {
            long value = varint();
            if (value < 0 || value > Integer.MAX_VALUE) throw new IOException("Integer overflow");
            return (int) value;
        }
        boolean next() throws IOException {
            if (!remaining()) return false;
            long tag = varint();
            if (tag <= 0 || (tag >>> 3) > Integer.MAX_VALUE) throw new IOException("Invalid tag");
            field = (int) (tag >>> 3);
            wire = (int) (tag & 7);
            return true;
        }
        byte[] bytes() throws IOException {
            int length = integer();
            if (length > data.length - offset) throw new IOException("Truncated field");
            byte[] result = java.util.Arrays.copyOfRange(data, offset, offset + length);
            offset += length;
            return result;
        }
        void skip() throws IOException {
            if (wire == 0) varint();
            else if (wire == 2) { int n = integer(); advance(n); }
            else if (wire == 1) advance(8);
            else if (wire == 5) advance(4);
            else throw new IOException("Unsupported wire type");
        }
        void advance(int n) throws IOException {
            if (n < 0 || n > data.length - offset) throw new IOException("Truncated field");
            offset += n;
        }
    }
}

