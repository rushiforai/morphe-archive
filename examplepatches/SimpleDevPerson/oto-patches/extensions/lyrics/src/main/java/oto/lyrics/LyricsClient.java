package oto.lyrics;

import android.text.Html;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

final class LyricsClient {
    private static final String PAX = "https://lyrics.paxsenix.org/";
    private static final int TIMEOUT = 5000;
    private static final int MAX_BYTES = 2 << 20;
    private static final JSONArray NO_ROWS = new JSONArray();
    private static final JSONObject NO_OBJECT = new JSONObject();
    private static final Pattern GENIUS_DIV = Pattern.compile("</?div\\b[^>]*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern GENIUS_CONTAINER = Pattern.compile("\\bdata-lyrics-container=\"true\"",
            Pattern.CASE_INSENSITIVE);

    static final class Track {
        final String title;
        final String artist;
        final String album;
        final long millis;

        Track(String title, String artist, String album, long millis) {
            this.title = title.trim();
            this.artist = artist.trim();
            this.album = album == null ? "" : album.trim();
            this.millis = Math.max(0, millis);
        }

        String query() {
            return (title + " " + artist).trim();
        }

        String seconds() {
            return millis == 0 ? "" : Long.toString(Math.round(millis / 1000.0));
        }
    }

    static final class Result {
        final LyricsOrder.Source source;
        final String text;

        Result(LyricsOrder.Source source, String text) {
            this.source = source;
            this.text = text;
        }
    }

    private long deadline;
    private String appleId;

    Result search(List<LyricsOrder.Source> sources, Track track) {
        deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(65);
        if (track.title.isEmpty()) return null;
        for (LyricsOrder.Source source : sources) {
            if (Thread.currentThread().isInterrupted() || timeLeft() <= 0) break;
            try {
                String lyrics = LyricsFormats.normalize(fetch(source, track));
                if (!lyrics.isEmpty()) return new Result(source, lyrics);
            } catch (Exception unavailable) {
                // A failed endpoint must not prevent the next provider from checking the track.
            }
        }
        return null;
    }

    private String fetch(LyricsOrder.Source source, Track track) throws Exception {
        switch (source) {
            case APPLE: return apple(track, false);
            case ZARZ: return apple(track, true);
            case LRC_RED: return lrcRed(track);
            case LYRICS_PLUS: return lyricsPlus(track, "");
            case LRCLIB: return lrclib(track);
            case NETEASE: return netease(track);
            case MUSIXMATCH: return lyricsPlus(track, "musixmatch-word,musixmatch");
            case QQ:
                String synced = lyricsPlus(track, "qq");
                return synced.isEmpty() ? qq(track) : synced;
            case SPOTIFY: return lyricsPlus(track, "spotify");
            case DEEZER: return lyricsPlus(track, "deezer");
            case YOUTUBE: return youtube(track);
            case KUGOU: return kugou(track);
            case GENIUS: return genius(track);
            case BETTER:
                return object(json(get("https://lyrics-api.boidu.dev/getLyrics",
                        "s", track.title, "a", track.artist, "d", track.seconds()))).optString("ttml");
            default: throw new AssertionError(source);
        }
    }

    private String lrclib(Track track) throws Exception {
        JSONObject exact = object(json(get("https://lrclib.net/api/get", "track_name", track.title,
                "artist_name", track.artist, "album_name", track.album, "duration", track.seconds())));
        String lyrics = firstText(exact, "syncedLyrics", "plainLyrics");
        if (!lyrics.isEmpty()) return lyrics;
        JSONArray rows = array(json(get("https://lrclib.net/api/search", "track_name", track.title,
                "artist_name", track.artist)));
        JSONObject song = find(rows, track, "trackName", "artistName", "duration", 1, "albumName");
        return firstText(song, "syncedLyrics", "plainLyrics");
    }

    private String apple(Track track, boolean zarz) throws Exception {
        if (appleId == null) {
            JSONObject reply = object(json(get("https://itunes.apple.com/search", "term", track.query(),
                    "entity", "song", "limit", "25", "country", "US")));
            JSONObject song = find(array(reply.opt("results")), track, "trackName", "artistName",
                    "trackTimeMillis", 0.001, "collectionName");
            appleId = song.optString("trackId");
        }
        if (appleId.isEmpty()) return "";
        return proxy(zarz
                ? get("https://api.zarz.moe/apple-music/lyrics", "id", appleId, "v", "1")
                : get(PAX + "apple-music/lyrics", "id", appleId));
    }

    private String lrcRed(Track track) throws Exception {
        JSONObject reply = object(json(get("https://lrc.red/search.json", "q", track.query())));
        JSONObject hit = find(array(reply.opt("hits")), track, "title", "artist", "duration", 1, "");
        String id = hit.optString("isrc").toUpperCase(Locale.ROOT);
        return id.matches("[A-Z0-9]{12}") ? get("https://lrc.red/s/" + id + ".ttml") : "";
    }

    private String lyricsPlus(Track track, String requested) throws Exception {
        for (String endpoint : new String[]{"https://lyricsplus.prjktla.my.id/v2/lyrics/get",
                "https://lyricsplus.binimum.org/v2/lyrics/get"}) {
            try {
                JSONObject reply = object(json(get(endpoint, "title", track.title, "artist", track.artist,
                        "duration", track.seconds(), "source", requested)));
                String origin = key(object(reply.opt("metadata")).optString("source"));
                if (!requested.isEmpty() && !lyricsPlusMatches(requested, origin)) continue;
                String text = timedLines(array(reply.opt("lyrics")), "time", "duration", "syllabus");
                if (!text.isEmpty()) return text;
            } catch (Exception unavailable) {
                if (Thread.currentThread().isInterrupted()) throw unavailable;
            }
        }
        return "";
    }

    private static boolean lyricsPlusMatches(String requested, String origin) {
        return "qq".equals(requested) ? origin.startsWith("qq")
                : origin.startsWith(requested.split("[,-]", 2)[0]);
    }

    private String netease(Track track) throws Exception {
        String base = "https://music.163.com/api/";
        JSONObject reply = object(json(get(base + "search/get", "s", track.query(), "offset", "0",
                "limit", "12", "type", "1")));
        JSONArray songs = array(object(reply.opt("result")).opt("songs"));
        JSONObject song = find(songs, track, "name", "artists", "duration", 0.001, "");
        String id = song.optString("id");
        if (id.isEmpty()) return "";
        JSONObject payload = object(json(get(base + "song/lyric", "id", id, "lv", "-1", "kv", "-1", "yv", "-1")));
        String words = LyricsFormats.yrc(object(payload.opt("yrc")).optString("lyric"));
        return words.isEmpty() ? object(payload.opt("lrc")).optString("lyric") : words;
    }

    private String youtube(Track track) throws Exception {
        JSONObject search = youtubeRequest("search", new JSONObject().put("query", track.query())
                .put("params", "EgWKAQIIAWoKEAkQBRAKEAMQBA%3D%3D"));
        List<JSONObject> renderers = new ArrayList<>();
        collect(search, "musicResponsiveListItemRenderer", renderers, 18, 30);
        JSONArray songs = new JSONArray();
        for (JSONObject item : renderers) {
            String id = object(item.opt("playlistItemData")).optString("videoId");
            if (!id.matches("[A-Za-z0-9_-]{11}")) continue;
            JSONArray columns = array(item.opt("flexColumns"));
            JSONArray title = column(columns, 0);
            JSONArray subtitle = column(columns, 1);
            if (title.length() == 0 || subtitle.length() == 0) continue;
            String length = "";
            StringBuilder performers = new StringBuilder(object(subtitle.opt(0)).optString("text"));
            for (int i = 1; i < subtitle.length(); i++) {
                JSONObject run = object(subtitle.opt(i));
                String value = run.optString("text");
                if (value.matches("\\d{1,2}:\\d{2}(?::\\d{2})?")) length = value;
                JSONObject browse = object(object(run.opt("navigationEndpoint")).opt("browseEndpoint"));
                if (browse.optString("browseId").startsWith("UC") && !value.isEmpty()) performers.append(' ').append(value);
            }
            songs.put(new JSONObject().put("title", object(title.opt(0)).optString("text"))
                    .put("artist", performers.toString()).put("duration", length).put("id", id));
        }
        String id = find(songs, track, "title", "artist", "duration", 1, "").optString("id");
        if (id.isEmpty()) return "";
        JSONObject next = youtubeRequest("next", new JSONObject().put("videoId", id));
        List<JSONObject> tabs = new ArrayList<>();
        collect(next, "tabRenderer", tabs, 18, 12);
        for (JSONObject tab : tabs) {
            JSONObject browse = object(object(tab.opt("endpoint")).opt("browseEndpoint"));
            String browseId = browse.optString("browseId");
            if (!"Lyrics".equalsIgnoreCase(tab.optString("title")) || browseId.isEmpty()) continue;
            JSONObject payload = new JSONObject().put("browseId", browseId);
            if (browse.has("params")) payload.put("params", browse.optString("params"));
            List<JSONObject> sheets = new ArrayList<>();
            collect(youtubeRequest("browse", payload), "musicDescriptionShelfRenderer", sheets, 18, 5);
            for (JSONObject sheet : sheets) {
                JSONArray runs = array(object(sheet.opt("description")).opt("runs"));
                StringBuilder lyrics = new StringBuilder();
                for (int i = 0; i < runs.length(); i++) lyrics.append(object(runs.opt(i)).optString("text"));
                if (lyrics.length() > 0) return lyrics.toString();
            }
        }
        return "";
    }

    private JSONObject youtubeRequest(String path, JSONObject payload) throws Exception {
        JSONObject client = new JSONObject().put("clientName", "WEB_REMIX")
                .put("clientVersion", "1.20261125.01.00").put("hl", "en");
        payload.put("context", new JSONObject().put("client", client));
        return object(json(request("https://music.youtube.com/youtubei/v1/" + path + "?prettyPrint=false", payload)));
    }

    private static JSONArray column(JSONArray columns, int index) {
        JSONObject column = object(object(columns.opt(index)).opt("musicResponsiveListItemFlexColumnRenderer"));
        return array(object(column.opt("text")).opt("runs"));
    }

    private static void collect(Object node, String key, List<JSONObject> matches, int depth, int limit) {
        if (node == null || depth == 0 || matches.size() >= limit) return;
        if (node instanceof JSONObject) {
            JSONObject object = (JSONObject) node;
            JSONObject match = object.optJSONObject(key);
            if (match != null) matches.add(match);
            java.util.Iterator<String> keys = object.keys();
            while (keys.hasNext() && matches.size() < limit) {
                collect(object.opt(keys.next()), key, matches, depth - 1, limit);
            }
        } else if (node instanceof JSONArray) {
            JSONArray array = (JSONArray) node;
            for (int i = 0; i < array.length() && matches.size() < limit; i++) {
                collect(array.opt(i), key, matches, depth - 1, limit);
            }
        }
    }

    private String qq(Track track) throws Exception {
        JSONObject reply = object(json(get("https://c.y.qq.com/splcloud/fcgi-bin/smartbox_new.fcg",
                "format", "json", "key", track.query())));
        JSONArray songs = array(object(object(reply.opt("data")).opt("song")).opt("itemlist"));
        JSONObject song = find(songs, track, "name", "singer", "", 1, "");
        String mid = song.optString("mid");
        if (mid.isEmpty()) return "";
        JSONObject detail = object(json(get("https://c.y.qq.com/v8/fcg-bin/fcg_play_single_song.fcg",
                "format", "json", "songmid", mid)));
        JSONObject properties = object(array(detail.opt("data")).opt(0));
        if (!durationMatches(track, properties.optDouble("interval"))) return "";
        JSONObject payload = object(json(get("https://c.y.qq.com/lyric/fcgi-bin/fcg_query_lyric_new.fcg",
                "format", "json", "platform", "yqq.json", "needNewCode", "0", "songmid", mid,
                "songid", song.optString("id"))));
        return decodeBase64(payload.optString("lyric"));
    }

    private String kugou(Track track) throws Exception {
        JSONObject reply = object(json(get("https://lyrics.kugou.com/search", "ver", "1", "man", "yes",
                "client", "pc", "keyword", track.artist + " - " + track.title, "duration", Long.toString(track.millis))));
        JSONObject song = find(array(reply.opt("candidates")), track, "song", "singer", "duration", 0.001, "");
        String id = song.optString("id");
        if (id.isEmpty()) return "";
        JSONObject payload = object(json(get("https://lyrics.kugou.com/download", "ver", "1", "client", "pc",
                "id", id, "accesskey", song.optString("accesskey"), "fmt", "lrc", "charset", "utf8")));
        return decodeBase64(payload.optString("content"));
    }

    private String genius(Track track) throws Exception {
        JSONObject reply = object(json(get("https://genius.com/api/search/songs", "q", track.query(),
                "per_page", "8")));
        JSONArray songs = new JSONArray();
        JSONArray sections = array(object(reply.opt("response")).opt("sections"));
        for (int i = 0; i < sections.length(); i++) {
            JSONArray hits = array(object(sections.opt(i)).opt("hits"));
            for (int j = 0; j < hits.length(); j++) songs.put(object(object(hits.opt(j)).opt("result")));
        }
        JSONObject song = find(songs, track, "title", "artist_names", "", 1, "");
        String route = song.optString("path");
        if (!route.matches("/[^/?#]+-lyrics")) return "";
        String page = get("https://genius.com" + route);
        Matcher tags = GENIUS_DIV.matcher(page);
        StringBuilder text = new StringBuilder();
        int depth = 0;
        int start = 0;
        while (tags.find()) {
            String tag = tags.group();
            if (depth == 0) {
                if (!GENIUS_CONTAINER.matcher(tag).find()) continue;
                depth = 1;
                start = tags.end();
            } else if (tag.startsWith("</")) {
                if (--depth == 0) {
                    if (text.length() > 0) text.append("<br>");
                    text.append(page, start, tags.start());
                }
            } else {
                depth++;
            }
        }
        return Html.fromHtml(text.toString(), Html.FROM_HTML_MODE_LEGACY).toString();
    }

    private static String proxy(String raw) throws Exception {
        raw = raw.trim();
        if (raw.isEmpty()) return "";
        char first = raw.charAt(0);
        if (first != '"' && first != '{' && first != '[') return raw;
        if (first == '[' && raw.matches("(?s)^\\s*\\[\\d{1,3}:.*")) return raw;
        Object parsed = json(raw);
        if (parsed instanceof String) return (String) parsed;
        JSONObject reply = object(parsed);
        if ((reply.has("error") && !reply.isNull("error")) || !reply.optBoolean("success", true)) return "";
        String ttml = firstText(reply, "ttmlContent", "ttmlcontent", "ttml");
        if (!ttml.isEmpty()) return ttml;
        JSONArray lines = array(reply.has("content") ? reply.opt("content") : reply.opt("lyrics"));
        String timed = timedLines(lines, "timestamp", "endtime", "text");
        if (!timed.isEmpty()) return timed;
        return firstText(reply, "elrc", "lrc", "lyrics", "lyric", "lyrics_text", "plain_lyrics", "plain");
    }

    private static String timedLines(JSONArray rows, String timeKey, String endKey, String wordsKey) {
        List<LyricsFormats.Line> lines = new ArrayList<>();
        StringBuilder lineLyrics = new StringBuilder();
        boolean hasWords = false;
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = object(rows.opt(i));
            long start = row.optLong(timeKey, -1);
            long end = row.optLong(endKey, row.optLong("endTime", -1));
            if ("duration".equals(endKey) && end >= 0) end += start;
            List<LyricsFormats.Word> words = new ArrayList<>();
            JSONArray tokens = array(row.opt(wordsKey));
            StringBuilder plain = new StringBuilder();
            for (int j = 0; j < tokens.length(); j++) {
                JSONObject token = object(tokens.opt(j));
                String text = token.optString("text");
                if (text.isEmpty() || token.optBoolean("isBackground", false)) continue;
                if ("timestamp".equals(timeKey) && !token.optBoolean("part")) text += " ";
                long wordStart = token.optLong(timeKey, -1);
                long wordEnd = token.optLong(endKey, token.optLong("endTime", -1));
                if ("duration".equals(endKey) && wordEnd >= 0) wordEnd += wordStart;
                plain.append(text);
                if (wordStart >= 0) words.add(new LyricsFormats.Word(wordStart, wordEnd, text));
            }
            if (plain.length() == 0 && row.opt("text") instanceof String) plain.append(row.optString("text"));
            String text = plain.toString().trim();
            if (text.isEmpty()) continue;
            if (lineLyrics.length() > 0) lineLyrics.append('\n');
            if (start >= 0) {
                lineLyrics.append(LyricsFormats.lrc(start));
                if (words.size() > 1) hasWords = true;
                if (words.size() < 2) words = Collections.singletonList(new LyricsFormats.Word(start, end, text));
                lines.add(new LyricsFormats.Line(start, end, words));
            }
            lineLyrics.append(text);
        }
        return hasWords ? LyricsFormats.ttml(lines) : lineLyrics.toString();
    }

    private static JSONObject find(JSONArray songs, Track track, String titleKey, String artistKey,
                                   String durationKey, double durationScale, String albumKey) {
        String title = key(track.title);
        String artist = key(track.artist);
        String album = key(track.album);
        double best = Double.POSITIVE_INFINITY;
        JSONObject match = NO_OBJECT;
        for (int i = 0; i < songs.length(); i++) {
            JSONObject song = object(songs.opt(i));
            String candidate = key(song.optString(titleKey));
            String performer = key(name(song.opt(artistKey)).replaceFirst("(?i)\\s+-\\s+topic$", ""));
            if (!candidate.equals(title) && !("author".equals(artistKey)
                    && (candidate.equals(artist + " " + title) || candidate.equals(title + " " + artist)))) continue;
            if (!artist.isEmpty() && !performer.equals(artist) && !(" " + performer + " ").contains(" " + artist + " ")
                    && !("author".equals(artistKey) && !candidate.equals(title))) continue;
            double duration = duration(song.opt(durationKey)) * durationScale;
            if (!durationMatches(track, duration)) continue;
            double distance = track.millis > 0 && duration > 0 ? Math.abs(track.millis / 1000.0 - duration) : 10;
            if (!album.isEmpty() && album.equals(key(name(song.opt(albumKey))))) distance -= 4;
            if (distance < best) {
                best = distance;
                match = song;
            }
        }
        return match;
    }

    private static boolean durationMatches(Track track, double duration) {
        return !Double.isFinite(duration) || duration <= 0 || track.millis == 0
                || Math.abs(track.millis / 1000.0 - duration) <= 7;
    }

    private static double duration(Object input) {
        if (input instanceof Number) return ((Number) input).doubleValue();
        if (!(input instanceof String)) return 0;
        try {
            double seconds = 0;
            for (String part : ((String) input).split(":")) seconds = seconds * 60 + Double.parseDouble(part);
            return seconds;
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static String key(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFKD).toLowerCase(Locale.ROOT)
                .replaceAll("\\p{M}+", "").replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    private static String name(Object value) {
        if (value instanceof String) return (String) value;
        if (value instanceof JSONObject) return firstText((JSONObject) value, "name", "title");
        if (!(value instanceof JSONArray)) return "";
        JSONArray artists = (JSONArray) value;
        List<String> names = new ArrayList<>();
        for (int i = 0; i < artists.length(); i++) names.add(name(artists.opt(i)));
        return String.join(" ", names);
    }

    private static String firstText(JSONObject object, String... fields) {
        for (String field : fields) {
            Object value = object.opt(field);
            if (value instanceof String && !((String) value).trim().isEmpty()) return (String) value;
        }
        return "";
    }

    private static String decodeBase64(String value) {
        return value.trim().isEmpty() || value.startsWith("[") ? value
                : new String(Base64.decode(value, Base64.DEFAULT), StandardCharsets.UTF_8);
    }

    private static Object json(String raw) throws Exception {
        return raw.trim().isEmpty() ? null : new JSONTokener(raw).nextValue();
    }

    private static JSONArray array(Object value) {
        return value instanceof JSONArray ? (JSONArray) value : NO_ROWS;
    }

    private static JSONObject object(Object value) {
        return value instanceof JSONObject ? (JSONObject) value : NO_OBJECT;
    }

    private int timeLeft() {
        return (int) TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime());
    }

    private String get(String endpoint, String... parameters) throws IOException {
        StringBuilder url = new StringBuilder(endpoint);
        boolean first = true;
        for (int i = 0; i < parameters.length; i += 2) {
            if (parameters[i + 1].isEmpty()) continue;
            url.append(first ? '?' : '&').append(parameters[i]).append('=')
                    .append(URLEncoder.encode(parameters[i + 1], "UTF-8"));
            first = false;
        }
        return request(url.toString(), null);
    }

    private String request(String url, JSONObject payload) throws IOException {
        int timeout = Math.min(TIMEOUT, timeLeft());
        if (timeout <= 0 || Thread.currentThread().isInterrupted()) throw new IOException("Lyrics lookup ended");
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(timeout);
        connection.setReadTimeout(timeout);
        connection.setRequestProperty("User-Agent", "Oto-Patches/Lyrics");
        if (url.startsWith("https://c.y.qq.com/")) connection.setRequestProperty("Referer", "https://y.qq.com/");
        try {
            if (payload != null) {
                byte[] data = payload.toString().getBytes(StandardCharsets.UTF_8);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);
                connection.setFixedLengthStreamingMode(data.length);
                try (java.io.OutputStream output = connection.getOutputStream()) {
                    output.write(data);
                }
            }
            int status = connection.getResponseCode();
            if (status == 404 || status == 401) return "";
            if (status != 200) throw new IOException("Lyrics request returned HTTP " + status);
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream data = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int size; (size = input.read(buffer)) != -1;) {
                    if (Thread.currentThread().isInterrupted() || timeLeft() <= 0 || data.size() + size > MAX_BYTES) {
                        throw new IOException("Lyrics response exceeded search limits");
                    }
                    data.write(buffer, 0, size);
                }
                return new String(data.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }
}
