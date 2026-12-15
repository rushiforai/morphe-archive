package app.mapsvoice.extension.livecard.nowplaying.youtubemusic;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The lyrics YouTube Music itself shows for a song (its Lyrics tab), looked up by Maps for the Now playing card when
 * Morphe's "Third-party lyrics" has none (or isn't in YouTube Music). They come from YouTube Music's own web service,
 * the way YouTube Music's website gets them:
 * <ol>
 * <li>the song's video id: the media id YouTube Music gives its player, else the first song a YouTube Music search
 * for the title and artist finds;</li>
 * <li>its "next" page names the song's lyrics page (MUSIC_PAGE_TYPE_TRACK_LYRICS);</li>
 * <li>that page has the lyrics: timed (one line at a time, with its start) or plain text.</li>
 * </ol>
 * Only the title, artist and video id are sent, to music.youtube.com. Lookups run on their own thread;
 * the answer for the song shown last is kept.
 */
public final class YouTubeLyrics {
    private static final String TAG = "MapsNowPlaying";
    private static final String BASE = "https://music.youtube.com/youtubei/v1/";
    /** YouTube Music website's public key (the same one its web pages send). */
    private static final String KEY = "AIzaSyC9XL3ZjWddXya6X74dJoCTL-WEYFDNX30";
    private static final String WEB = "WEB_REMIX", WEB_VERSION = "1.20260914.01.00";
    private static final String ANDROID = "ANDROID_MUSIC", ANDROID_VERSION = "7.21.50";
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
            + "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    /** After a failed lookup (no connection, say), wait this long before trying the same song again. */
    private static final long RETRY_MS = 30_000;

    /** Lyrics for one song; lines == null: YouTube Music has none. */
    public static final class Result {
        public final String key;
        public final String[] lines;
        public final long[] times;
        public final boolean synced;

        Result(String key, String[] lines, long[] times, boolean synced) {
            this.key = key;
            this.lines = lines;
            this.times = times;
            this.synced = synced;
        }

        /** The last line that has started at [position] (ms), or -1. */
        public int indexAt(long position) {
            int index = -1;
            if (times == null) return index;
            for (int i = 0; i < times.length; i++) {
                if (times[i] >= 0 && times[i] <= position) index = i;
            }
            return index;
        }
    }

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final java.util.concurrent.ExecutorService worker =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "MapsNowPlayingLyrics");
                t.setDaemon(true);
                return t;
            });
    private static String wanted;
    private static Result result;
    private static long failedAt;

    private YouTubeLyrics() {
    }

    /**
     * The lyrics for this song if they are known (lines null: none), else null, and they are looked up: [done] runs
     * on the main thread when they are.
     */
    public static Result get(String title, String artist, String mediaId, Runnable done) {
        if (TextUtils.isEmpty(title)) return null;
        final String key = title + '\n' + (artist == null ? "" : artist) + '\n' + (mediaId == null ? "" : mediaId);
        if (key.equals(wanted)) {
            if (result != null && key.equals(result.key)) return result;
            if (failedAt == 0 || SystemClock.uptimeMillis() - failedAt < RETRY_MS) return null;   // looking, or wait
        }
        wanted = key;
        result = null;
        failedAt = 0;
        worker.execute(() -> {
            Result found;
            try {
                found = lookUp(key, title, artist, mediaId);
                Log.i(TAG, found.lines == null ? "YouTube Music has no lyrics for this song"
                        : "YouTube Music's lyrics: " + found.lines.length + " lines" + (found.synced ? ", timed" : ""));
            } catch (Throwable error) {
                Log.w(TAG, "YouTube Music's lyrics: lookup failed (" + error + ")");
                found = null;
            }
            final Result answer = found;
            main.post(() -> {
                if (!key.equals(wanted)) return;   // another song since
                if (answer == null) failedAt = SystemClock.uptimeMillis();
                else result = answer;
                if (answer != null) done.run();
            });
        });
        return null;
    }

    private static Result lookUp(String key, String title, String artist, String mediaId) throws Exception {
        String videoId = mediaId != null && VIDEO_ID.matcher(mediaId).matches() ? mediaId : search(title, artist);
        if (videoId == null) return new Result(key, null, null, false);
        String page = lyricsPage(videoId);
        if (page == null) return new Result(key, null, null, false);
        Result plain = lyrics(key, page, WEB, WEB_VERSION);
        if (plain != null && plain.synced) return plain;
        Result timed = lyrics(key, page, ANDROID, ANDROID_VERSION);   // the app's client gets timed lyrics more often
        if (timed != null && (timed.synced || plain == null)) return timed;
        return plain != null ? plain : new Result(key, null, null, false);
    }

    /** The first song a YouTube Music search for the title and artist finds. */
    private static String search(String title, String artist) throws Exception {
        JSONObject body = body(WEB, WEB_VERSION);
        body.put("query", TextUtils.isEmpty(artist) ? title : title + " " + artist);
        JSONObject response = post("search", body, WEB_VERSION);
        String song = firstSong(response, 0);
        return song != null ? song : firstVideo(response, 0);
    }

    /** The video id of the first song row (musicResponsiveListItemRenderer) in [node]. */
    private static String firstSong(Object node, int depth) {
        if (depth > 40) return null;
        if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            JSONObject row = o.optJSONObject("musicResponsiveListItemRenderer");
            if (row != null) {
                JSONObject data = row.optJSONObject("playlistItemData");
                String id = data == null ? null : data.optString("videoId", null);
                if (id != null && VIDEO_ID.matcher(id).matches()) return id;
            }
            JSONArray names = o.names();
            for (int i = 0; names != null && i < names.length(); i++) {
                String id = firstSong(o.opt(names.optString(i)), depth + 1);
                if (id != null) return id;
            }
        } else if (node instanceof JSONArray) {
            JSONArray a = (JSONArray) node;
            for (int i = 0; i < a.length(); i++) {
                String id = firstSong(a.opt(i), depth + 1);
                if (id != null) return id;
            }
        }
        return null;
    }

    /** The first watchEndpoint's video id in [node]. */
    private static String firstVideo(Object node, int depth) {
        if (depth > 40) return null;
        if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            JSONObject watch = o.optJSONObject("watchEndpoint");
            String id = watch == null ? null : watch.optString("videoId", null);
            if (id != null && VIDEO_ID.matcher(id).matches()) return id;
            JSONArray names = o.names();
            for (int i = 0; names != null && i < names.length(); i++) {
                id = firstVideo(o.opt(names.optString(i)), depth + 1);
                if (id != null) return id;
            }
        } else if (node instanceof JSONArray) {
            JSONArray a = (JSONArray) node;
            for (int i = 0; i < a.length(); i++) {
                String id = firstVideo(a.opt(i), depth + 1);
                if (id != null) return id;
            }
        }
        return null;
    }

    /** The browse id of the song's lyrics page, from its "next" page's tabs; null if it has none. */
    private static String lyricsPage(String videoId) throws Exception {
        JSONObject body = body(WEB, WEB_VERSION);
        body.put("videoId", videoId);
        body.put("playlistId", "RDAMVM" + videoId);
        JSONObject response = post("next", body, WEB_VERSION);
        Object results = path(response, "contents", "singleColumnMusicWatchNextResultsRenderer", "tabbedRenderer",
                "watchNextTabbedResultsRenderer");
        JSONArray tabs = results instanceof JSONObject ? ((JSONObject) results).optJSONArray("tabs") : null;
        for (int i = 0; tabs != null && i < tabs.length(); i++) {
            Object endpoint = path(tabs.optJSONObject(i), "tabRenderer", "endpoint", "browseEndpoint");
            if (!(endpoint instanceof JSONObject)) continue;
            Object config = path((JSONObject) endpoint, "browseEndpointContextSupportedConfigs",
                    "browseEndpointContextMusicConfig");
            if (config instanceof JSONObject
                    && "MUSIC_PAGE_TYPE_TRACK_LYRICS".equals(((JSONObject) config).optString("pageType"))) {
                String id = ((JSONObject) endpoint).optString("browseId", "");
                return id.isEmpty() ? null : id;
            }
        }
        return null;
    }

    /** The lyrics on the lyrics page, as [client] gets it; null if it has none. */
    private static Result lyrics(String key, String page, String client, String version) {
        try {
            JSONObject body = body(client, version);
            body.put("browseId", page);
            JSONObject response = post("browse", body, version);
            // Timed: contents.elementRenderer...timedLyricsModel.lyricsData.timedLyricsData[{lyricLine, cueRange}].
            Object data = path(response, "contents", "elementRenderer", "newElement", "type", "componentType", "model",
                    "timedLyricsModel", "lyricsData");
            JSONArray timed = data instanceof JSONObject ? ((JSONObject) data).optJSONArray("timedLyricsData") : null;
            if (timed != null && timed.length() > 0) {
                List<String> lines = new ArrayList<>();
                List<Long> times = new ArrayList<>();
                boolean anyTime = false;
                for (int i = 0; i < timed.length(); i++) {
                    JSONObject entry = timed.optJSONObject(i);
                    if (entry == null) continue;
                    String text = entry.optString("lyricLine", "").trim();
                    if (text.isEmpty()) continue;
                    long start = -1;
                    JSONObject cue = entry.optJSONObject("cueRange");
                    if (cue != null) {
                        try {
                            start = Long.parseLong(cue.optString("startTimeMilliseconds", "-1"));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    anyTime |= start >= 0;
                    lines.add(text);
                    times.add(start);
                }
                if (!lines.isEmpty()) {
                    long[] t = new long[times.size()];
                    for (int i = 0; i < t.length; i++) t[i] = anyTime ? times.get(i) : -1;
                    return new Result(key, lines.toArray(new String[0]), t, anyTime);
                }
            }
            // Plain: contents.sectionListRenderer.contents[].musicDescriptionShelfRenderer.description.runs[].text.
            Object sections = path(response, "contents", "sectionListRenderer");
            JSONArray list = sections instanceof JSONObject ? ((JSONObject) sections).optJSONArray("contents") : null;
            for (int i = 0; list != null && i < list.length(); i++) {
                Object runs = path(list.optJSONObject(i), "musicDescriptionShelfRenderer", "description");
                JSONArray parts = runs instanceof JSONObject ? ((JSONObject) runs).optJSONArray("runs") : null;
                if (parts == null) continue;
                StringBuilder text = new StringBuilder();
                for (int r = 0; r < parts.length(); r++) {
                    JSONObject run = parts.optJSONObject(r);
                    if (run != null) text.append(run.optString("text", ""));
                }
                List<String> lines = new ArrayList<>();
                for (String line : text.toString().split("\r?\n")) lines.add(line.trim());
                while (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) lines.remove(lines.size() - 1);
                while (!lines.isEmpty() && lines.get(0).isEmpty()) lines.remove(0);
                if (lines.isEmpty()) continue;
                long[] t = new long[lines.size()];
                java.util.Arrays.fill(t, -1);
                return new Result(key, lines.toArray(new String[0]), t, false);
            }
        } catch (Throwable error) {
            Log.i(TAG, "YouTube Music's lyrics (" + client + "): " + error);
        }
        return null;
    }

    private static Object path(JSONObject from, String... keys) {
        Object at = from;
        for (String key : keys) {
            if (!(at instanceof JSONObject)) return null;
            at = ((JSONObject) at).opt(key);
        }
        return at;
    }

    private static JSONObject body(String client, String version) throws Exception {
        JSONObject c = new JSONObject();
        c.put("clientName", client);
        c.put("clientVersion", version);
        c.put("hl", "en");
        JSONObject context = new JSONObject();
        context.put("client", c);
        context.put("user", new JSONObject());
        JSONObject body = new JSONObject();
        body.put("context", context);
        return body;
    }

    private static JSONObject post(String endpoint, JSONObject body, String version) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(BASE + endpoint + "?key=" + KEY + "&alt=json")
                .openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(5_000);
            connection.setReadTimeout(8_000);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("X-YouTube-Client-Version", version);
            connection.setRequestProperty("Origin", "https://music.youtube.com");
            connection.setRequestProperty("Cookie", "SOCS=CAI");   // no cookie consent page
            connection.setDoOutput(true);
            byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream out = connection.getOutputStream()) {
                out.write(bytes);
            }
            int code = connection.getResponseCode();
            if (code != 200) throw new java.io.IOException(endpoint + ": HTTP " + code);
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream all = new ByteArrayOutputStream();
                byte[] buffer = new byte[16 * 1024];
                for (int n; (n = in.read(buffer)) > 0; ) all.write(buffer, 0, n);
                return new JSONObject(all.toString("UTF-8"));
            }
        } finally {
            connection.disconnect();
        }
    }
}
