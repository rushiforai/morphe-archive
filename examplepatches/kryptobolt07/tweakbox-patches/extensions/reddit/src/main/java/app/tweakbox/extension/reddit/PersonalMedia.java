package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

/** Strip transient parameters and project Reddit previews for the offline cache. */
final class PersonalMedia {
    private PersonalMedia() {}

    private static final String[] MEDIA_HOSTS = {"redd.it", "redditmedia.com", "redditstatic.com"};

    // ---- URLs -------------------------------------------------------------------------------------------------------

    static String host(String link) {
        if (link == null) return "";
        int start = link.indexOf("://") + 3;
        if (start < 3) return "";
        int end = link.length();
        for (char stop : new char[]{'/', '?', '#'}) {
            int at = link.indexOf(stop, start);
            if (at >= 0 && at < end) end = at;
        }
        String value = link.substring(start, end).toLowerCase(Locale.ROOT);
        int port = value.indexOf(':');
        if (port >= 0) value = value.substring(0, port);
        return value.startsWith("www.") ? value.substring(4) : value;
    }

    static boolean mediaHost(String host) {
        for (String suffix : MEDIA_HOSTS) {
            if (host.equals(suffix) || host.endsWith("." + suffix)) return true;
        }
        return false;
    }

    /** An unsigned URL safe to keep: Reddit media loses its signature query, previews become their i.redd.it image. */
    static String mediaUrl(String raw) {
        if (raw == null) return null;
        String value = raw.trim().replace("&amp;", "&");
        if (!value.startsWith("https://") && !value.startsWith("http://")) return null;
        String host = host(value);
        if (!mediaHost(host)) return value;
        int cut = value.length();
        for (char stop : new char[]{'?', '#'}) {
            int at = value.indexOf(stop);
            if (at >= 0 && at < cut) cut = at;
        }
        value = value.substring(0, cut);
        if (host.equals("preview.redd.it")) {
            return value.replaceFirst("^https?://preview\\.redd\\.it/", "https://i.redd.it/");
        }
        return value;
    }

    static String mediaPathId(String raw) {
        if (raw == null) return null;
        String value = raw.trim().replace("&amp;", "&");
        int start = value.indexOf("://");
        if (start < 0) return null;
        int hostEnd = value.indexOf('/', start + 3);
        if (hostEnd < 0) return null;
        int end = value.length();
        for (char stop : new char[]{'?', '#'}) {
            int at = value.indexOf(stop, hostEnd);
            if (at >= 0 && at < end) end = at;
        }
        String path = value.substring(hostEnd + 1, end);
        int slash = path.indexOf('/');
        String id = slash < 0 ? path : path.substring(0, slash);
        return id.matches("[A-Za-z0-9]{3,40}") ? id : null;
    }

    static String prefix(String value) {
        if (value == null) return "";
        String text = value.trim();
        return text.length() > 2 && (text.startsWith("r/") || text.startsWith("u/")) ? text.substring(2) : text;
    }

    static String cleanColor(String raw) {
        String hex = ActivityCards.validHex(raw);
        return hex == null ? null : hex.toUpperCase(Locale.ROOT);
    }

    // ---- Sanitising archive records ---------------------------------------------------------------------------------

    /** Deep copy with any strings under media fields canonicalised (signatures/expiry query removed). */
    static Object sanitized(Object value, String key) throws JSONException {
        if (value instanceof JSONObject) {
            JSONObject source = (JSONObject) value;
            JSONObject copy = new JSONObject();
            java.util.Iterator<String> keys = source.keys();
            while (keys.hasNext()) {
                String name = keys.next();
                if (name.equals("trackingContext") || name.equals("telemetry") || name.equals("analytics")) continue;
                copy.put(name, sanitized(source.opt(name), name));
            }
            return copy;
        }
        if (value instanceof JSONArray) {
            JSONArray source = (JSONArray) value;
            JSONArray copy = new JSONArray();
            for (int i = 0; i < source.length(); i++) copy.put(sanitized(source.opt(i), key));
            return copy;
        }
        if (value instanceof String && (key.equals("url") || key.equals("u") || key.equals("gif")
                || key.equals("icon") || key.equals("iconPath") || key.equals("path") || key.equals("thumbnail")
                || key.equals("community_icon") || key.equals("icon_img") || key.equals("avatar"))) {
            String url = mediaUrl((String) value);
            return url == null ? JSONObject.NULL : url;
        }
        return value == null ? JSONObject.NULL : value;
    }

    static void copy(JSONObject from, JSONObject to, String... keys) throws JSONException {
        for (String key : keys) {
            if (from.has(key) && !from.isNull(key)) to.put(key, sanitized(from.opt(key), key));
        }
    }


    static JSONObject sourceSize(String url, int width, int height) throws JSONException {
        if (url == null) return null;
        return new JSONObject().put("url", url).put("width", Math.max(1, width)).put("height", Math.max(1, height));
    }

    static void addPreview(JSONObject meta, String url, int width, int height) throws JSONException {
        if (url == null) return;
        JSONObject source = sourceSize(url, width, height);
        meta.put("preview", new JSONObject().put("images", new JSONArray().put(new JSONObject()
                .put("source", source)
                .put("resolutions", new JSONArray().put(source)))));
        meta.put("thumbnail", url);
        meta.put("thumbnail_width", Math.max(1, width));
        meta.put("thumbnail_height", Math.max(1, height));
    }

    static void addVideo(JSONObject meta, String mediaPath, int width, int height, int duration,
                                 boolean gif) throws JSONException {
        String id = mediaPathId(mediaPath);
        if (id == null) return;
        String base = "https://v.redd.it/" + id;
        JSONObject video = new JSONObject()
                .put("dash_url", base + "/DASHPlaylist.mpd")
                .put("hls_url", base + "/HLSPlaylist.m3u8")
                .put("width", Math.max(1, width))
                .put("height", Math.max(1, height))
                .put("duration", Math.max(0, duration))
                .put("is_gif", gif);
        meta.put("secure_media", new JSONObject().put("reddit_video", video));
        meta.put("url", base);
        meta.put("domain", "v.redd.it");
        meta.put("post_hint", "rich:video");
    }
}
