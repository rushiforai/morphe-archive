package app.voidhack.extension.applemusic.canvas;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONObject;

final class SpotifyCanvasClient {
    static volatile String clientToken;
    private static volatile long blockedUntil;

    /** Trả về URL mp4, hoặc null nếu không khớp bài hay bài không có Canvas. */
    static String find(String token, String title, String artist, long durationMs) throws IOException, org.json.JSONException {
        if (System.currentTimeMillis() < blockedUntil)
            throw new IOException("Spotify rate limit, retry in " + (blockedUntil - System.currentTimeMillis()) / 1000 + " s");
        JSONObject vars = new JSONObject().put("searchTerm", title + " " + artist).put("offset", 0)
            .put("limit", 10).put("numberOfTopResults", 5)
            .put("includeAudiobooks", false).put("includePreReleases", false);
        JSONObject query = new JSONObject().put("operationName", "searchTracks").put("variables", vars)
            .put("extensions", new JSONObject().put("persistedQuery", new JSONObject().put("version", 1)
                .put("sha256Hash", "bc1ca2fcd0ba1013a0fc88e6cc4f190af501851e3dafd3e1ef85840297694428")));
        byte[] res = http("https://api-partner.spotify.com/pathfinder/v1/query", token,
            query.toString().getBytes(StandardCharsets.UTF_8), "application/json");
        JSONObject root = new JSONObject(new String(res, StandardCharsets.UTF_8));
        if (!root.has("data")) throw new IOException("search: " + root.optString("errors", "no data"));
        JSONArray items = root.getJSONObject("data").getJSONObject("searchV2")
            .getJSONObject("tracksV2").getJSONArray("items");
        for (int i = 0; i < items.length(); i++) {
            JSONObject t = items.getJSONObject(i).getJSONObject("item").getJSONObject("data");
            String name = t.getJSONObject("artists").getJSONArray("items")
                .getJSONObject(0).getJSONObject("profile").getString("name");
            JSONObject length = t.optJSONObject("duration");
            boolean sameArtist = artist.toLowerCase().contains(name.toLowerCase());
            boolean sameLength = durationMs <= 0 || length == null
                || Math.abs(length.optLong("totalMilliseconds") - durationMs) < 4000;
            // Không biết thời lượng (tải trước bài kế) thì bắt buộc trùng tên.
            if (durationMs <= 0 && !title.equalsIgnoreCase(t.optString("name"))) continue;
            if (sameArtist && sameLength) return canvas(token, "spotify:track:" + t.getString("id"));
        }
        return null;
    }

    private static String canvas(String token, String uri) throws IOException {
        byte[] u = uri.getBytes(StandardCharsets.UTF_8);
        // protobuf: request { entities(1) { entity_uri(1) } }
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(0x0A); body.write(u.length + 2);
        body.write(0x0A); body.write(u.length);
        body.write(u);
        byte[] res = http("https://spclient.wg.spotify.com/canvaz-cache/v0/canvases", token, body.toByteArray(), "application/x-protobuf");
        // response { canvases(1) { url(2) } }
        for (byte[] c : fields(res, 1))
            for (byte[] v : fields(c, 2)) {
                String s = new String(v, StandardCharsets.UTF_8);
                if (s.startsWith("https://") && s.endsWith(".mp4")) return s;
            }
        return null;
    }

    private static java.util.List<byte[]> fields(byte[] b, int wanted) {
        java.util.List<byte[]> out = new java.util.ArrayList<>();
        int[] p = {0};
        while (p[0] < b.length) {
            long tag = varint(b, p);
            int type = (int) (tag & 7);
            if (type == 0) varint(b, p);
            else if (type == 1) p[0] += 8;
            else if (type == 5) p[0] += 4;
            else if (type == 2) {
                int len = (int) varint(b, p);
                if (len < 0 || len > b.length - p[0]) break;
                if (tag >>> 3 == wanted) out.add(java.util.Arrays.copyOfRange(b, p[0], p[0] + len));
                p[0] += len;
            } else break;
        }
        return out;
    }

    private static long varint(byte[] b, int[] p) {
        long r = 0;
        for (int s = 0; p[0] < b.length && s < 64; s += 7) {
            byte x = b[p[0]++];
            r |= (long) (x & 0x7F) << s;
            if (x >= 0) break;
        }
        return r;
    }

    private static byte[] http(String url, String token, byte[] body, String contentType) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setRequestProperty("Authorization", "Bearer " + token);
        boolean search = url.contains("pathfinder");
        if (search) {
            c.setRequestProperty("App-platform", "WebPlayer");
            c.setRequestProperty("Accept", "application/json");
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36");
            if (clientToken != null) c.setRequestProperty("Client-Token", clientToken);
        } else {
            c.setRequestProperty("Accept", "application/protobuf");
            c.setRequestProperty("User-Agent", "Spotify/9.0.34.593 iOS/18.4 (iPhone15,3)");
        }
        if (body != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", contentType);
            try (OutputStream o = c.getOutputStream()) { o.write(body); }
        }
        try {
            int code = c.getResponseCode();
            if (code == 429) {
                long wait = Math.max(c.getHeaderFieldInt("Retry-After", 60), 30);
                blockedUntil = System.currentTimeMillis() + wait * 1000;
            }
            if (code != 200) throw new IOException((search ? "search" : "canvas") + " HTTP " + code);
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
                return out.toByteArray();
            }
        } finally {
            c.disconnect();
        }
    }
}
