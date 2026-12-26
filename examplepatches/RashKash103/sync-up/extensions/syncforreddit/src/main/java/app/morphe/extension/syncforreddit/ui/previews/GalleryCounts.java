package app.morphe.extension.syncforreddit.ui.previews;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * How many pictures each gallery holds, and how long each GIF and RedGifs runs, noted as Reddit's
 * listings go past, for the media badge to say. Sync keeps a duration only for a video Reddit
 * hosts (`media.reddit_video`), and keeps nothing of a gallery but its first picture. A RedGifs or
 * Gfycat post carries its duration in `preview.reddit_video_preview`; a GIF Reddit hosts carries
 * none, only the MP4 Reddit made of it, whose first few kilobytes say how long it runs, so that
 * address is noted to be asked when the badge is drawn. Nothing is rewritten here, and an answer
 * holding none of these is handed on without being parsed.
 */
public final class GalleryCounts extends PatchedditInterceptor {
    private static final int KEEP = 2000;

    private static final Map<String, Integer> COUNTS = new LinkedHashMap<String, Integer>(256,
            0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
            return size() > KEEP;
        }
    };

    private static final Map<String, Integer> SECONDS = new LinkedHashMap<String, Integer>(256,
            0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
            return size() > KEEP;
        }
    };

    private static final Map<String, String> MP4S = new LinkedHashMap<String, String>(256,
            0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > KEEP;
        }
    };

    /** @return How many seconds the post with this id runs, or 0 where not known. */
    public static int seconds(String id) {
        synchronized (SECONDS) {
            Integer seconds = SECONDS.get(id);
            return seconds == null ? 0 : seconds;
        }
    }

    /** @return The MP4 of a GIF whose length is still to be read, or null; asked for once. */
    @androidx.annotation.Nullable
    static String takeMp4(String id) {
        synchronized (MP4S) {
            return MP4S.remove(id);
        }
    }

    /**
     * Reads how long an MP4 runs from its first few kilobytes, where Reddit puts the header that
     * says so, and keeps it. Off the drawing thread only.
     *
     * @return The whole seconds, at least 1, or 0 where it could not be read.
     */
    static int readSeconds(String id, String address) {
        java.net.HttpURLConnection connection = null;
        try {
            connection = (java.net.HttpURLConnection) new java.net.URL(address).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("Range", "bytes=0-8191");
            int code = connection.getResponseCode();
            if (code != 200 && code != 206) return 0;
            byte[] head = new byte[8192];
            int read = 0;
            try (java.io.InputStream in = connection.getInputStream()) {
                for (int got; read < head.length && (got = in.read(head, read, head.length - read)) > 0; ) {
                    read += got;
                }
            }
            double length = mp4Length(head, read);
            if (length <= 0) return 0;
            int seconds = Math.max(1, (int) Math.round(length));
            synchronized (SECONDS) {
                SECONDS.put(id, seconds);
            }
            return seconds;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "gallery counts: could not read a GIF's length: " + ex);
            return 0;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /** How long an MP4 runs, from the `mvhd` box inside `moov`, or 0 where it is not there. */
    static double mp4Length(byte[] b, int length) {
        int at = 0;
        while (at + 8 <= length) {
            long size = u32(b, at);
            String type = new String(b, at + 4, 4, java.nio.charset.StandardCharsets.ISO_8859_1);
            if (type.equals("moov")) {
                for (int i = at + 8; i + 8 <= length; i++) {
                    if (b[i] == 'm' && b[i + 1] == 'v' && b[i + 2] == 'h' && b[i + 3] == 'd') {
                        int version = b[i + 4];
                        long scale;
                        long duration;
                        if (version == 0 && i + 24 <= length) {
                            scale = u32(b, i + 16);
                            duration = u32(b, i + 20);
                        } else if (version == 1 && i + 36 <= length) {
                            scale = u32(b, i + 24);
                            duration = (u32(b, i + 28) << 32) | u32(b, i + 32);
                        } else {
                            return 0;
                        }
                        return scale <= 0 ? 0 : (double) duration / scale;
                    }
                }
                return 0;
            }
            if (size < 8) return 0;
            at += size;
        }
        return 0;
    }

    private static long u32(byte[] b, int at) {
        return ((b[at] & 0xFFL) << 24) | ((b[at + 1] & 0xFFL) << 16)
                | ((b[at + 2] & 0xFFL) << 8) | (b[at + 3] & 0xFFL);
    }

    /** @return How many pictures the gallery with this post id holds, or 0 where not known. */
    public static int of(String id) {
        synchronized (COUNTS) {
            Integer count = COUNTS.get(id);
            return count == null ? 0 : count;
        }
    }

    @Override
    public boolean isPatchIncluded() {
        return MediaBadges.isPatchIncluded();
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!request.url().host().endsWith("reddit.com")
                || MediaBadges.SYNC.equals(MediaBadges.style())
                || !app.morphe.extension.syncforreddit.settings.SyncUpSettings.flag(
                        MediaBadges.DETAILS, true)) {
            return chain.proceed(request);
        }
        Response response = chain.proceed(request);
        ResponseBody body = response.body();
        if (!response.isSuccessful() || body == null) return response;
        MediaType type = body.contentType();
        if (type != null && !type.subtype().contains("json")) return response;
        String text = body.string();
        response.close();
        if (text.contains("\"gallery_data\"") || text.contains("\"reddit_video_preview\"")
                || text.contains("\"mp4\"")) {
            try {
                note(text);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "gallery counts: could not read a listing: " + ex);
            }
        }
        return response.newBuilder().request(request)
                .body(ResponseBody.create(text, type)).build();
    }

    /** A RedGifs or Gfycat post's duration, or a GIF's MP4 to read it from later. */
    private static void noteLength(JSONObject post, String id) {
        JSONObject preview = post.optJSONObject("preview");
        if (preview == null) return;
        JSONObject moving = preview.optJSONObject("reddit_video_preview");
        int seconds = moving == null ? 0 : moving.optInt("duration", 0);
        if (seconds > 0) {
            synchronized (SECONDS) {
                SECONDS.put(id, seconds);
            }
            return;
        }
        JSONObject media = post.optJSONObject("media");
        if (media != null && media.has("reddit_video")) return;
        JSONArray images = preview.optJSONArray("images");
        JSONObject first = images == null ? null : images.optJSONObject(0);
        JSONObject variants = first == null ? null : first.optJSONObject("variants");
        JSONObject mp4 = variants == null ? null : variants.optJSONObject("mp4");
        JSONObject source = mp4 == null ? null : mp4.optJSONObject("source");
        String address = source == null ? "" : source.optString("url", "");
        if (!address.startsWith("https://")) return;
        synchronized (SECONDS) {
            if (SECONDS.containsKey(id)) return;
        }
        synchronized (MP4S) {
            // Sync never asks for the text raw, so the address arrives escaped.
            MP4S.put(id, address.replace("&amp;", "&"));
        }
    }

    static void note(String text) throws Exception {
        Object root = text.trim().startsWith("[") ? new JSONArray(text) : new JSONObject(text);
        walk(root, 0);
    }

    private static void walk(Object node, int depth) {
        if (depth > 12) return;
        if (node instanceof JSONArray) {
            JSONArray array = (JSONArray) node;
            for (int at = 0; at < array.length(); at++) walk(array.opt(at), depth + 1);
            return;
        }
        if (!(node instanceof JSONObject)) return;
        JSONObject object = (JSONObject) node;
        JSONObject gallery = object.optJSONObject("gallery_data");
        String id = object.optString("id", "");
        if (gallery != null && !id.isEmpty()) {
            JSONArray items = gallery.optJSONArray("items");
            if (items != null) {
                synchronized (COUNTS) {
                    COUNTS.put(id, items.length());
                }
            }
        }
        if (!id.isEmpty()) noteLength(object, id);
        JSONObject data = object.optJSONObject("data");
        if (data != null) walk(data, depth + 1);
        JSONArray children = object.optJSONArray("children");
        if (children != null) walk(children, depth + 1);
    }
}
