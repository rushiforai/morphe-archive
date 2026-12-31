package app.morphe.extension.chmate;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.concurrent.FutureTask;
import org.json.JSONObject;

/** Shared, bounded public metadata cache for tweet text and existing media extraction. */
final class XPostMetadata {
    static final String MEDIA_FALLBACK = "xMediaFallbackEnabled";
    private enum Kind { OFFICIAL, PREVIEW, MEDIA }
    private static final LinkedHashMap<String, Entry> CACHE = new LinkedHashMap<>();
    private static XPostDiskCache disk;
    private static long generation;
    private static XPostDiskCache disk() {
        android.content.Context context = Haiagaru.applicationContextForExtension();
        if (disk == null && context != null) disk = new XPostDiskCache(new java.io.File(context.getCacheDir(), "haiagaru-x-posts"));
        return disk;
    }
    static void clear() {
        synchronized (CACHE) {
            ++generation;
            CACHE.clear();
            XPostDiskCache current = disk();
            if (current != null) current.clear();
        }
    }
    static String fetchPreview(String id) throws Exception {
        if (id == null || !id.matches("[0-9]{1,25}")) return null;
        XPostDiskCache cache; long ticket;
        synchronized (CACHE) { cache = disk(); ticket = generation; }
        if (cache != null) {
            String stored = cache.read(id, System.currentTimeMillis());
            if (usablePreview(id, stored)) return stored;
        }
        String json = fetch(id, Kind.PREVIEW);
        if (json != null && cache != null) synchronized (CACHE) {
            // Clearing while a request is in flight must not resurrect deleted disk entries.
            if (ticket == generation) cache.write(id, json, System.currentTimeMillis());
        }
        return json;
    }
    private static final class Entry {
        final FutureTask<String> task;
        volatile long expires = Long.MAX_VALUE;
        Entry(String id, Kind kind) { task = new FutureTask<>(() -> {
            try {
                String json = null;
                if (kind == Kind.PREVIEW) {
                    try { json = downloadOEmbed(id); }
                    catch (Exception unavailable) {
                        // Fall through to syndication if the official embed endpoint is unavailable.
                    }
                }
                if (kind == Kind.OFFICIAL) {
                    json = download(id);
                } else if (json == null) {
                    try { json = fetch(id, Kind.OFFICIAL); }
                    catch (Exception unavailable) {
                        if (kind != Kind.MEDIA) throw unavailable;
                    }
                    if (json == null && kind == Kind.MEDIA && fallbackEnabled()) json = downloadFxMedia(id);
                }
                if (kind == Kind.PREVIEW && !usablePreview(id, json)) json = null;
                expires = android.os.SystemClock.elapsedRealtime() + (json == null ? 8_000 : 900_000);
                return json;
            } catch (Exception error) {
                expires = android.os.SystemClock.elapsedRealtime() + 8_000;
                throw error;
            }
        }); }
    }

    static String fetch(String id) throws Exception {
        return fetch(id, fallbackEnabled() ? Kind.MEDIA : Kind.OFFICIAL);
    }

    static boolean fallbackEnabled() {
        return FeatureSwitches.enabled(MEDIA_FALLBACK, true);
    }

    private static boolean usablePreview(String id, String json) {
        try { return json != null && XPostPreview.parse(json, id) != null; }
        catch (Exception invalid) { return false; }
    }

    private static String fetch(String id, Kind kind) throws Exception {
        if (id == null || !id.matches("[0-9]{1,25}")) return null;
        String key = kind.name() + ":" + id;
        Entry entry;
        synchronized (CACHE) {
            entry = CACHE.get(key);
            long now = android.os.SystemClock.elapsedRealtime();
            if (entry != null && entry.task.isDone() && now >= entry.expires) {
                CACHE.remove(key);
                entry = null;
            }
            if (entry == null) {
                if (CACHE.size() >= 128) {
                    String remove = null;
                    for (java.util.Map.Entry<String, Entry> candidate : CACHE.entrySet()) {
                        if (candidate.getValue().task.isDone()) { remove = candidate.getKey(); break; }
                    }
                    if (remove == null) return null;
                    CACHE.remove(remove);
                }
                entry = new Entry(id, kind);
                CACHE.put(key, entry);
            }
        }
        // Only the first worker runs this task. Others share the same response.
        entry.task.run();
        try {
            return entry.task.get();
        } catch (Exception error) {
            throw error;
        }
    }

    private static String download(String id) throws Exception {
        String json = downloadJson("https://cdn.syndication.twimg.com/tweet-result?id=" + id
                + "&lang=ja&token=" + XEmbedToken.forPost(id));
        return json != null && id.equals(new JSONObject(json).optString("id_str")) ? json : null;
    }

    /** Only public post IDs are sent to FxTwitter, and only when official media lookup fails. */
    private static String downloadFxMedia(String id) throws Exception {
        String json = downloadJson("https://api.fxtwitter.com/status/" + id);
        return json == null ? null : XMediaAttachments.fromFxJson(json, id);
    }

    private static String downloadJson(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(8_000);
            connection.setReadTimeout(8_000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 Haiagaru");
            connection.setRequestProperty("Accept", "application/json");
            connection.setUseCaches(false);
            if (connection.getResponseCode() != 200) return null;
            try (InputStream input = AppTrafficUsage.counting(Haiagaru.applicationContextForExtension(),"x_posts",connection.getInputStream());
                 ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                long deadline = android.os.SystemClock.elapsedRealtime() + 20_000;
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (bytes.size() + count > 512_000
                            || android.os.SystemClock.elapsedRealtime() > deadline) return null;
                    bytes.write(buffer, 0, count);
                }
                return bytes.toString("UTF-8");
            }
        } finally { connection.disconnect(); }
    }

    /** X's public oEmbed endpoint is tried first; tweet-result is the fallback. */
    private static String downloadOEmbed(String id) throws Exception {
        String postUrl = java.net.URLEncoder.encode("https://x.com/i/status/" + id, "UTF-8");
        HttpURLConnection connection = (HttpURLConnection) new URL(
                "https://publish.twitter.com/oembed?url=" + postUrl + "&omit_script=1&dnt=true").openConnection();
        try {
            connection.setConnectTimeout(8_000);
            connection.setReadTimeout(8_000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 Haiagaru");
            connection.setRequestProperty("Accept", "application/json");
            connection.setUseCaches(false);
            if (connection.getResponseCode() != 200) return null;
            try (InputStream input = AppTrafficUsage.counting(Haiagaru.applicationContextForExtension(), "x_posts",
                    connection.getInputStream()); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                long deadline = android.os.SystemClock.elapsedRealtime() + 20_000;
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (bytes.size() + count > 512_000
                            || android.os.SystemClock.elapsedRealtime() > deadline) return null;
                    bytes.write(buffer, 0, count);
                }
                JSONObject embed = new JSONObject(bytes.toString("UTF-8"));
                String html = embed.optString("html", "");
                java.util.regex.Matcher paragraph = java.util.regex.Pattern
                        .compile("(?is)<p\\b[^>]*>(.*?)</p>").matcher(html);
                if (!paragraph.find()) return null;
                String text = android.text.Html.fromHtml(paragraph.group(1)).toString()
                        .replace('\u00a0', ' ').trim();
                String handle = handle(embed.optString("author_url", ""));
                String author = embed.optString("author_name", "").trim();
                if (text.isEmpty() || handle.isEmpty() || author.isEmpty()) return null;
                return new JSONObject().put("id_str", id).put("text", text)
                        .put("user", new JSONObject().put("name", author).put("screen_name", handle)).toString();
            }
        } finally { connection.disconnect(); }
    }

    private static String handle(String authorUrl) {
        try {
            java.net.URI uri = java.net.URI.create(authorUrl);
            String host = uri.getHost();
            if (host == null || !(host.equalsIgnoreCase("x.com") || host.equalsIgnoreCase("twitter.com"))) return "";
            String path = uri.getPath();
            if (path == null) return "";
            String value = path.replaceFirst("^/", "").replaceFirst("/$", "");
            return value.matches("[A-Za-z0-9_]{1,50}") ? value : "";
        } catch (IllegalArgumentException ignored) { return ""; }
    }
}
