package app.voidhack.extension.applemusic.discord;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.util.regex.Pattern;

import static app.voidhack.extension.applemusic.library.UnavailableCatalog.normalizeArtworkUrl;

/** Only exact public catalog results and their private cache entries can create artwork. */
final class DiscordArtwork {
    private static final Pattern STORE_ID = Pattern.compile("[1-9][0-9]{0,18}");

    final String storeId;
    final String url;

    private DiscordArtwork(String storeId, String url) {
        this.storeId = storeId;
        this.url = url;
    }

    static String storeId(String mediaId, long persistentId) {
        if (mediaId == null || !STORE_ID.matcher(mediaId).matches()) return null;
        try {
            return Long.parseLong(mediaId) == persistentId ? null : mediaId;
        } catch (NumberFormatException overflow) {
            return null;
        }
    }

    interface Lookup {
        JSONObject get(String country, String id) throws IOException, JSONException, InterruptedException;
    }

    static DiscordArtwork lookup(Lookup lookup, String country, String id)
            throws IOException, JSONException, InterruptedException {
        if (storeId(id, 0) == null || country == null || !country.matches("[a-z]{2}")) return null;
        JSONObject match = exactTrack(lookup.get(country, id), id);
        if (match == null && !"us".equals(country)) match = exactTrack(lookup.get("us", id), id);
        return match == null ? null : verified(id, match.opt("artworkUrl100"));
    }

    private static JSONObject exactTrack(JSONObject response, String id) throws JSONException {
        JSONArray results = response.getJSONArray("results");
        for (int i = 0; i < results.length(); i++) {
            JSONObject item = results.optJSONObject(i);
            if (item == null || !"track".equals(item.opt("wrapperType"))) continue;
            Object kind = item.opt("kind");
            if (!"song".equals(kind) && !"music-video".equals(kind)) continue;
            Object trackId = item.opt("trackId");
            if ((trackId instanceof Integer || trackId instanceof Long) && trackId.toString().equals(id)) return item;
        }
        return null;
    }

    static DiscordArtwork fromCache(String id, JSONObject entry) {
        return verified(id, entry.opt("url"));
    }

    private static DiscordArtwork verified(String id, Object value) {
        if (!(value instanceof String)) return null;
        String raw = (String) value;
        if (raw.length() > 300 || !raw.startsWith("https://") || !raw.equals(raw.trim())) return null;
        String url = normalizeArtworkUrl(raw, 512);
        if (url.isEmpty() || url.length() > 300) return null;
        // normalizeArtworkUrl checks the HTTPS scheme, mzstatic.com host and user info.
        URI uri = URI.create(url);
        if (!uri.getHost().equals(uri.getRawAuthority()) || uri.getRawQuery() != null || uri.getRawFragment() != null
                || !uri.getRawPath().matches(".*/512x512[^/]*")) return null;
        return new DiscordArtwork(id, url);
    }
}
