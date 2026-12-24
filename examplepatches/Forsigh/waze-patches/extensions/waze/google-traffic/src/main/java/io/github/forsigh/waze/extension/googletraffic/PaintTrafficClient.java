/*
 * Ported from ShindouAris/morphe-patches (GPLv3), dev v1.18.0-dev.4 (4f2513c), and the
 * Waze Mod upstream traffic sync commit 3fb2764. Modified for Forsigh Patches' 5.30 port.
 */
package io.github.forsigh.waze.extension.googletraffic;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Experimental, unauthenticated Paint client. Protocol and style IDs can change. */
public final class PaintTrafficClient {
    interface Metrics {
        void record(int tiles, int bytes, long networkMicros, long decodeMicros);
    }
    private static final String ENDPOINT = "https://www.google.com/maps/vt/proto?bpb=";
    private static final String MAPS_PACKAGE_VERSION = "com.google.android.apps.maps/1068892333";
    private static final String MAPS_BUNDLED_CRONET = "158.0.8127.36";
    private static final int MAX_RESPONSE = 1024 * 1024;
    private static final int MAX_BATCH = 16;

    private PaintTrafficClient() {}

    static String mapsUserAgent(String release, String locale, String model, String build) {
        StringBuilder agent = new StringBuilder(MAPS_PACKAGE_VERSION)
                .append(" (Linux; U; Android ").append(release).append("; ").append(locale);
        if (!model.isEmpty()) agent.append("; ").append(model);
        if (!build.isEmpty()) agent.append("; Build/").append(build);
        return agent.append("; Cronet/").append(MAPS_BUNDLED_CRONET).append(')').toString();
    }

    static List<List<TrafficTileDecoder.Line>> fetch(List<ViewportTiles.Tile> tiles, String userAgent,
            Metrics metrics) throws IOException {
        return fetch(tiles, userAgent, true, metrics);
    }

    static List<List<TrafficTileDecoder.Line>> fetch(List<ViewportTiles.Tile> tiles, String userAgent,
            boolean drawGreenTraffic, Metrics metrics) throws IOException {
        if (tiles.isEmpty() || tiles.size() > MAX_BATCH) throw new IOException("Invalid batch size");
        ByteArrayOutputStream request = new ByteArrayOutputStream();
        for (ViewportTiles.Tile tile : tiles) {
            ByteArrayOutputStream coordinates = new ByteArrayOutputStream();
            integer(coordinates, 1, tile.zoom);
            integer(coordinates, 2, tile.x);
            integer(coordinates, 3, tile.y);
            ByteArrayOutputStream region = new ByteArrayOutputStream();
            message(region, 1, coordinates.toByteArray());
            message(request, 1, region.toByteArray());
        }
        ByteArrayOutputStream layer = new ByteArrayOutputStream();
        integer(layer, 1, 2);
        text(layer, 2, "traffic");
        integer(layer, 3, 999999);
        parameter(layer, "incidents", "1");
        parameter(layer, "suspected_closures", "1");
        parameter(layer, "cl", "mv");
        message(request, 2, layer.toByteArray());
        ByteArrayOutputStream context = new ByteArrayOutputStream();
        text(context, 2, "en");
        ByteArrayOutputStream option = new ByteArrayOutputStream();
        integer(option, 1, 47);
        message(context, 12, option.toByteArray());
        message(request, 3, context.toByteArray());
        integer(request, 4, 1);
        ByteArrayOutputStream capabilities = new ByteArrayOutputStream();
        int[][] flags = {{1,12},{2,2},{7,1},{28,6},{32,1},{39,1},{41,1},
                {43,1},{45,1},{50,1},{60,1}};
        for (int[] flag : flags) integer(capabilities, flag[0], flag[1]);
        ByteArrayOutputStream nested = new ByteArrayOutputStream();
        integer(nested, 1, 1);
        message(capabilities, 67, nested.toByteArray());
        message(request, 6, capabilities.toByteArray());
        String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(request.toByteArray());
        HttpURLConnection connection = (HttpURLConnection) new URL(ENDPOINT + encoded).openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        connection.setRequestProperty("User-Agent", userAgent);
        connection.setInstanceFollowRedirects(false);
        try {
            long networkStart = System.nanoTime();
            int status = connection.getResponseCode();
            if (status != 200) throw new IOException("Paint HTTP " + status);
            byte[] body;
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[8192];
                int read;
                while ((read = input.read(chunk)) != -1) {
                    if (read > MAX_RESPONSE - buffer.size()) throw new IOException("Response too large");
                    buffer.write(chunk, 0, read);
                }
                body = buffer.toByteArray();
            }
            long decodeStart = System.nanoTime();
            Reader response = new Reader(body);
            List<List<TrafficTileDecoder.Line>> result = new ArrayList<>();
            while (response.more()) {
                int tag = response.number();
                if (tag == 10) {
                    if (result.size() >= tiles.size()) throw new IOException("Extra tile");
                    byte[] envelope = response.bytes();
                    Reader fields = new Reader(envelope);
                    byte[] payload = null;
                    while (fields.more()) {
                        int key = fields.number();
                        if (key == 26) payload = fields.bytes();
                        else fields.skip(key & 7);
                    }
                    if (payload == null) throw new IOException("Missing tile body");
                    ViewportTiles.Tile tile = tiles.get(result.size());
                    result.add(TrafficLineGeometry.simplify(TrafficTileDecoder.decode(payload, tile.zoom, tile.x, tile.y,
                        drawGreenTraffic)));
                } else response.skip(tag & 7);
            }
            if (result.size() != tiles.size()) throw new IOException("Incomplete tile batch");
            metrics.record(tiles.size(), body.length, (decodeStart - networkStart) / 1000,
                    (System.nanoTime() - decodeStart) / 1000);
            return result;
        } finally {
            connection.disconnect();
        }
    }

    private static void parameter(ByteArrayOutputStream out, String key, String value) {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        text(data, 1, key);
        text(data, 2, value);
        message(out, 4, data.toByteArray());
    }
    private static void text(ByteArrayOutputStream out, int field, String value) {
        message(out, field, value.getBytes(StandardCharsets.UTF_8));
    }
    private static void integer(ByteArrayOutputStream out, int field, int value) {
        varint(out, field << 3);
        varint(out, value);
    }
    private static void message(ByteArrayOutputStream out, int field, byte[] value) {
        varint(out, (field << 3) | 2);
        varint(out, value.length);
        out.write(value, 0, value.length);
    }
    private static void varint(ByteArrayOutputStream out, int value) {
        while ((value & ~127) != 0) {
            out.write((value & 127) | 128);
            value >>>= 7;
        }
        out.write(value);
    }
    private static final class Reader {
        final byte[] data;
        int offset;
        Reader(byte[] data) { this.data = data; }
        boolean more() { return offset < data.length; }
        int number() throws IOException {
            long result = 0;
            for (int shift = 0; shift < 35; shift += 7) {
                if (!more()) throw new IOException("Truncated protobuf");
                int b = data[offset++] & 255;
                result |= (long) (b & 127) << shift;
                if ((b & 128) == 0) {
                    if (result > Integer.MAX_VALUE) throw new IOException("Integer overflow");
                    return (int) result;
                }
            }
            throw new IOException("Invalid varint");
        }
        byte[] bytes() throws IOException {
            int count = number();
            if (count > data.length - offset) throw new IOException("Truncated protobuf");
            byte[] result = java.util.Arrays.copyOfRange(data, offset, offset + count);
            offset += count;
            return result;
        }
        void skip(int wire) throws IOException {
            if (wire == 0) {
                for (int i = 0; i < 10; i++) {
                    if (!more()) throw new IOException("Truncated protobuf");
                    if ((data[offset++] & 128) == 0) return;
                }
                throw new IOException("Invalid varint");
            }
            int n = wire == 2 ? number() : wire == 1 ? 8 : wire == 5 ? 4 : -1;
            if (n < 0 || n > data.length - offset) throw new IOException("Invalid protobuf field");
            offset += n;
        }
    }
}

