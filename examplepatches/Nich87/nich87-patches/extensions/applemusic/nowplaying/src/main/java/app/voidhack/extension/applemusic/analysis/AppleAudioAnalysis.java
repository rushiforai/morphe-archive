package app.voidhack.extension.applemusic.analysis;

import app.voidhack.extension.applemusic.shared.LibraryDaap;
import app.voidhack.extension.applemusic.shared.AmpCatalog;
import app.voidhack.extension.applemusic.shared.AmpCatalog.ReplacementOption;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Looks up audio analysis for catalog and library tracks. */
public final class AppleAudioAnalysis {
    private static final String BASE = "https://amp-api.music.apple.com/v1/catalog/";

    private static final Pattern CATALOG_ID = Pattern.compile("[1-9][0-9]{0,18}");
    private static final Pattern CREDIT_SEPARATOR = Pattern.compile(
            "\\s*(?:[&,;]|\\s+(?:feat(?:uring)?|ft|with|x)\\.?\\s+|\\((?:feat(?:uring)?|ft|with)\\.?\\s+)\\s*");

    private AppleAudioAnalysis() {}

    public static boolean isCatalogId(String mediaId) {
        return mediaId != null && CATALOG_ID.matcher(mediaId).matches();
    }

    public static String recordingKey(String mediaId, String title, String artist, long durationMs) {
        return (mediaId == null ? "" : mediaId) + "\n" + title + "\n" + artist + "\n" + durationMs;
    }

    private static String normalize(String value) {
        if (value == null) return "";
        return Normalizer.normalize(value, Normalizer.Form.NFKC).trim()
                .toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    static boolean sameTitle(String expected, String candidate) {
        String title = normalize(expected);
        return !title.isEmpty() && title.equals(normalize(candidate));
    }

    // Compare whole artist names. A shared word in two unrelated names is insufficient.
    static boolean sameArtist(String expected, String candidate) {
        String left = normalize(expected), right = normalize(candidate);
        if (left.isEmpty() || right.isEmpty()) return false;
        if (left.equals(right)) return true;
        String[] a = CREDIT_SEPARATOR.split(left);
        String[] b = CREDIT_SEPARATOR.split(right);
        if (a.length == 0 || b.length == 0 || a[0].isEmpty() || !a[0].equals(b[0])) return false;
        if (a.length == 1 || b.length == 1) return true;
        if (a.length != b.length) return false;
        for (int i = 1; i < a.length; i++) {
            if (!a[i].replaceFirst("\\)$", "").equals(b[i].replaceFirst("\\)$", ""))) return false;
        }
        return true;
    }

    /** Returns Apple's BPM, key and beat data, or null if unavailable. */
    public static JSONObject analysis(String mediaId, String title, String artist, long durationMs)
            throws IOException, JSONException {
        if (!isCatalogId(mediaId) && (durationMs <= 0 || normalize(title).isEmpty() || normalize(artist).isEmpty())) return null;
        AmpCatalog catalog = new AmpCatalog(new AtomicBoolean());
        // Keep the storefront local to the request so a change of account cannot leave a stale region.
        String base = BASE + catalog.resolveStorefront().storefront;
        return lookup(catalog::ampGet, base, mediaId, title, artist, durationMs);
    }

    interface Request {
        byte[] get(String operation, String url) throws IOException;
    }

    static JSONObject lookup(Request request, String base, String id, String title, String artist, long durationMs)
            throws IOException, JSONException {
        JSONObject root;
        try {
            if (!isCatalogId(id)) {
                String term = URLEncoder.encode(title + " " + artist, "UTF-8");
                JSONObject results = parse(request.get("search", base + "/search?types=songs&limit=10&term=" + term));
                id = matchingId(results, title, artist, durationMs);
                if (id == null) return null;
            }
            root = parse(request.get("audio_analysis", base + "/songs/" + id + "?include=audio-analysis"));
        } catch (LibraryDaap.Failure failure) {
            if (failure.kind != LibraryDaap.Kind.HTTP || failure.status != 404) throw failure;
            return null;
        }
        JSONObject song = first(root);
        JSONObject relationships = song == null ? null : song.optJSONObject("relationships");
        JSONObject analysis = first(relationships == null ? null : relationships.optJSONObject("audio-analysis"));
        return analysis == null ? null : analysis.optJSONObject("attributes");
    }

    public static boolean isTransient(Exception error) {
        if (!(error instanceof LibraryDaap.Failure)) return error instanceof IOException;
        LibraryDaap.Failure failure = (LibraryDaap.Failure) error;
        int status = failure.status;
        // UnavailableCatalog.ampGet already retries HTTP 429 and 503 with exponential backoff.
        return failure.kind == LibraryDaap.Kind.HTTP
                && status != 429 && status != 503
                && (status <= 0 || status == 408 || status >= 500);
    }

    private static JSONObject first(JSONObject parent) {
        JSONArray data = parent == null ? null : parent.optJSONArray("data");
        return data == null ? null : data.optJSONObject(0);
    }

    // Require matching credits and a duration within three seconds.
    static String matchingId(JSONObject results, String title, String artist, long durationMs) {
        if (durationMs <= 0) return null;
        String bestId = null;
        String expected = normalize(artist);
        boolean bestExact = false;
        long bestDelta = Long.MAX_VALUE;
        for (ReplacementOption song : AmpCatalog.parseSearchResponse(results, false)) {
            if (song.durationMs <= 0) continue;
            long delta = Math.abs(song.durationMs - durationMs);
            if (delta > 3000 || !sameTitle(title, song.title) || !sameArtist(artist, song.artist)) continue;
            boolean exact = expected.equals(normalize(song.artist));
            if (exact != bestExact ? exact : delta < bestDelta) {
                bestId = song.catalogId;
                bestExact = exact;
                bestDelta = delta;
            }
        }
        return bestId;
    }

    private static JSONObject parse(byte[] body) throws JSONException {
        return new JSONObject(new String(body, StandardCharsets.UTF_8));
    }
}
