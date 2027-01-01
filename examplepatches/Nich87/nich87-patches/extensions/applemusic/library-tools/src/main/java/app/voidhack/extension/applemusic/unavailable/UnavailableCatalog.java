package app.voidhack.extension.applemusic.unavailable;

import app.voidhack.extension.applemusic.shared.AmpCatalog;
import app.voidhack.extension.applemusic.shared.CatalogRateLimit;
import app.voidhack.extension.applemusic.shared.LibraryArtwork;
import app.voidhack.extension.applemusic.shared.LibraryDaap;
import app.voidhack.extension.applemusic.shared.LibraryDiagnostics;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntConsumer;

public final class UnavailableCatalog {
    private static final String AMP_BASE = "https://amp-api.music.apple.com";
    private static final int EQUIVALENTS_BATCH_SIZE = 50;
    private static final int ISRC_BATCH_SIZE = 25;

    interface Request {
        byte[] get(String operation, String url, CatalogRateLimit limits) throws IOException;
    }

    private final AtomicBoolean cancelled;
    private final Request request;
    private AmpCatalog amp;
    final CatalogRateLimit limits;

    UnavailableCatalog(AtomicBoolean cancelled) {
        this(cancelled, new CatalogRateLimit(cancelled), null);
    }

    UnavailableCatalog(AtomicBoolean cancelled, CatalogRateLimit limits, Request request) {
        this.limits = limits;
        this.cancelled = cancelled;
        this.request = request;
    }

    void beginScan() {
        amp = null;
        limits.beginScan();
    }

    static final class StorefrontInfo {
        final String storefront;
        final String language;

        StorefrontInfo(AmpCatalog.StorefrontInfo info) {
            storefront = info.storefront;
            language = info.language;
        }
    }

    StorefrontInfo resolveStorefront() throws IOException {
        return new StorefrontInfo(AmpCatalog.parseStorefrontResponse(
                ampGet("storefront", AMP_BASE + "/v1/me/storefront")));
    }

    static StorefrontInfo parseStorefrontResponse(JSONObject root, Locale deviceLocale) {
        return new StorefrontInfo(AmpCatalog.parseStorefrontResponse(root, deviceLocale));
    }

    void fetchBatches(String storefront, String language, Set<String> keys, boolean musicVideo,
                      boolean byIsrc, Map<String, List<UnavailableModels.ReplacementOption>> completed,
                      IntConsumer progress) throws IOException {
        List<String> pending = new ArrayList<>(keys);
        String operation = byIsrc ? "isrc" : "equivalents";
        int batchSize = byIsrc ? ISRC_BATCH_SIZE : EQUIVALENTS_BATCH_SIZE;
        String resource = musicVideo ? "music-videos" : "songs";
        String langQuery = encodeQueryParam(language);
        for (int start = 0; start < pending.size(); start += batchSize) {
            checkCancelled();
            List<String> batch = pending.subList(start, Math.min(start + batchSize, pending.size()));
            String url = AMP_BASE + "/v1/catalog/" + storefront + "/" + resource
                    + "?filter%5B" + operation + "%5D=" + String.join(",", batch)
                    + (langQuery.isEmpty() ? "" : "&l=" + langQuery);
            Map<String, List<UnavailableModels.ReplacementOption>> parsed;
            try {
                byte[] body = ampGet(operation, url);
                JSONObject root = new JSONObject(new String(body, StandardCharsets.UTF_8));
                parsed = byIsrc ? parseIsrcResponse(root, musicVideo) : parseEquivalentsResponse(root, musicVideo);
            } catch (LibraryDaap.Failure failure) {
                if (failure.kind != LibraryDaap.Kind.HTTP || failure.status != 404) throw failure;
                parsed = Collections.emptyMap();
            } catch (JSONException exception) {
                LibraryDaap.Failure failure = new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL,
                        operation + ":json=" + LibraryDiagnostics.causeName(exception));
                failure.initCause(exception);
                throw failure;
            }
            for (String key : batch) completed.put(key, parsed.getOrDefault(key, Collections.emptyList()));
            progress.accept(start + batch.size());
        }
    }

    List<UnavailableModels.ReplacementOption> searchCatalog(
            UnavailableModels.ScanCheckpoint state, UnavailableModels.UnavailableTrack track) throws IOException {
        checkCancelled();
        String title = track.title.trim();
        String artist = track.artist.trim();
        if (title.isEmpty()) return Collections.emptyList();
        if (!artist.isEmpty() && !state.titleOnlyPendingPids.contains(track.persistentId)) {
            List<UnavailableModels.ReplacementOption> hits = executeSearch(
                    state.storefront, state.language, title + " " + artist, track.musicVideo);
            if (!hits.isEmpty()) return hits;
            state.titleOnlyPendingPids.add(track.persistentId);
        }
        checkCancelled();
        return executeSearch(state.storefront, state.language, title, track.musicVideo);
    }

    private List<UnavailableModels.ReplacementOption> executeSearch(
            String storefront, String language, String term, boolean musicVideo) throws IOException {
        String resource = musicVideo ? "music-videos" : "songs";
        String langQuery = encodeQueryParam(language);
        String url = AMP_BASE + "/v1/catalog/" + storefront + "/search?types=" + resource
                + "&limit=10"
                + (langQuery.isEmpty() ? "" : "&l=" + langQuery)
                + "&term=" + encodeQueryParam(term);
        byte[] body;
        try {
            body = ampGet("search", url);
        } catch (LibraryDaap.Failure failure) {
            if (failure.kind == LibraryDaap.Kind.HTTP && failure.status == 404) {
                return Collections.emptyList();
            }
            throw failure;
        }
        try {
            return parseSearchResponse(new JSONObject(new String(body, StandardCharsets.UTF_8)), musicVideo);
        } catch (JSONException exception) {
            LibraryDaap.Failure failure = new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL,
                    "search:json=" + LibraryDiagnostics.causeName(exception));
            failure.initCause(exception);
            throw failure;
        }
    }

    static Map<String, List<UnavailableModels.ReplacementOption>> parseEquivalentsResponse(
            JSONObject root, boolean musicVideo) {
        Map<String, UnavailableModels.ReplacementOption> byId = parseTrackDataArray(
                root.optJSONArray("data"), musicVideo, UnavailableModels.MatchSource.EQUIVALENT);
        Map<String, List<UnavailableModels.ReplacementOption>> mapping = new LinkedHashMap<>();
        JSONObject meta = root.optJSONObject("meta");
        JSONObject filters = meta == null ? null : meta.optJSONObject("filters");
        JSONObject equivalents = filters == null ? null : filters.optJSONObject("equivalents");
        if (equivalents == null) return mapping;
        java.util.Iterator<String> keys = equivalents.keys();
        while (keys.hasNext()) {
            String originalId = keys.next();
            JSONArray refs = equivalents.optJSONArray(originalId);
            if (refs == null) continue;
            List<UnavailableModels.ReplacementOption> matched = new ArrayList<>();
            Set<String> seen = new LinkedHashSet<>();
            for (int i = 0; i < refs.length(); i++) {
                JSONObject ref = refs.optJSONObject(i);
                if (ref == null) continue;
                String mappedId = ref.optString("id", "").trim();
                UnavailableModels.ReplacementOption option = byId.get(mappedId);
                if (option != null && seen.add(mappedId)) {
                    matched.add(option);
                }
            }
            if (!matched.isEmpty()) mapping.put(originalId, matched);
        }
        return mapping;
    }

    static Map<String, List<UnavailableModels.ReplacementOption>> parseIsrcResponse(
            JSONObject root, boolean musicVideo) {
        Map<String, UnavailableModels.ReplacementOption> byId = parseTrackDataArray(
                root.optJSONArray("data"), musicVideo, UnavailableModels.MatchSource.ISRC);
        Map<String, List<UnavailableModels.ReplacementOption>> mapping = new LinkedHashMap<>();
        JSONObject meta = root.optJSONObject("meta");
        JSONObject filters = meta == null ? null : meta.optJSONObject("filters");
        JSONObject isrcs = filters == null ? null : filters.optJSONObject("isrc");
        if (isrcs != null) {
            java.util.Iterator<String> keys = isrcs.keys();
            while (keys.hasNext()) {
                String isrc = keys.next();
                JSONArray refs = isrcs.optJSONArray(isrc);
                if (refs == null) continue;
                List<UnavailableModels.ReplacementOption> matched = new ArrayList<>();
                Set<String> seen = new LinkedHashSet<>();
                for (int i = 0; i < refs.length(); i++) {
                    JSONObject ref = refs.optJSONObject(i);
                    if (ref == null) continue;
                    String mappedId = ref.optString("id", "").trim();
                    UnavailableModels.ReplacementOption option = byId.get(mappedId);
                    if (option != null && seen.add(mappedId)) {
                        matched.add(option);
                    }
                }
                if (!matched.isEmpty()) mapping.put(isrc, matched);
            }
        }
        // Also index directly by option.isrc if meta.filters.isrc was omitted.
        if (mapping.isEmpty()) {
            for (UnavailableModels.ReplacementOption option : byId.values()) {
                if (!option.isrc.isEmpty()) {
                    mapping.computeIfAbsent(option.isrc, k -> new ArrayList<>()).add(option);
                }
            }
        }
        return mapping;
    }

    static List<UnavailableModels.ReplacementOption> parseSearchResponse(JSONObject root, boolean musicVideo) {
        JSONObject results = root.optJSONObject("results");
        if (results == null) return Collections.emptyList();
        JSONObject bucket = results.optJSONObject(musicVideo ? "music-videos" : "songs");
        if (bucket == null) return Collections.emptyList();
        Map<String, UnavailableModels.ReplacementOption> byId = parseTrackDataArray(
                bucket.optJSONArray("data"), musicVideo, UnavailableModels.MatchSource.SEARCH);
        return new ArrayList<>(byId.values());
    }

    private static Map<String, UnavailableModels.ReplacementOption> parseTrackDataArray(
            JSONArray data, boolean musicVideo, UnavailableModels.MatchSource source) {
        Map<String, UnavailableModels.ReplacementOption> out = new LinkedHashMap<>();
        if (data == null) return out;
        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.optJSONObject(i);
            UnavailableModels.ReplacementOption option = parseTrackItem(item, musicVideo, source);
            if (option != null) out.put(option.catalogId, option);
        }
        return out;
    }

    static UnavailableModels.ReplacementOption parseTrackItem(
            JSONObject item, boolean musicVideo, UnavailableModels.MatchSource source) {
        if (item == null) return null;
        String id = item.optString("id", "").trim();
        if (!id.matches("[1-9][0-9]{0,18}")) return null;
        JSONObject attr = item.optJSONObject("attributes");
        if (attr == null) return null;
        // Playability gate: AMP catalog items without playParams cannot be streamed/added as playable items.
        JSONObject playParams = attr.optJSONObject("playParams");
        if (playParams == null || playParams.optString("id", "").trim().isEmpty()) return null;
        String name = attr.optString("name", "").trim();
        if (name.isEmpty()) return null;
        String artist = attr.optString("artistName", "").trim();
        String album = attr.optString("albumName", "").trim();
        String isrc = attr.optString("isrc", "").trim();
        long durationMs = attr.optLong("durationInMillis", 0L);
        String releaseDate = attr.optString("releaseDate", "").trim();
        int trackNumber = attr.optInt("trackNumber", 0);
        int discNumber = attr.optInt("discNumber", 0);
        JSONObject artwork = attr.optJSONObject("artwork");
        String artworkUrl = artwork == null ? "" : artwork.optString("url", "").trim();
        String previewUrl = extractPreviewUrl(attr.optJSONArray("previews"));
        return new UnavailableModels.ReplacementOption(id, name, artist, album, isrc, durationMs,
                releaseDate, trackNumber, discNumber, artworkUrl, previewUrl, musicVideo, source, false, 0);
    }

    private static String extractPreviewUrl(JSONArray previews) {
        if (previews == null || previews.length() == 0) return "";
        String fallbackHls = "";
        for (int i = 0; i < previews.length(); i++) {
            JSONObject entry = previews.optJSONObject(i);
            if (entry == null) continue;
            String url = entry.optString("url", "").trim();
            if (isAllowedPreviewUrl(url)) return url;
            String hls = entry.optString("hlsUrl", "").trim();
            if (fallbackHls.isEmpty() && isAllowedPreviewUrl(hls)) fallbackHls = hls;
        }
        return fallbackHls;
    }

    byte[] ampGet(String operation, String url) throws IOException {
        if (request != null) return request.get(operation, url, limits);
        if (amp == null) amp = new AmpCatalog(cancelled);
        return amp.ampGet(operation, url, limits);
    }

    public static boolean isArtworkAuthority(String packageName, String authority) {
        return LibraryArtwork.isArtworkAuthority(packageName, authority);
    }

    public static String normalizeArtworkUrl(String rawUrl, int sizePx) {
        return LibraryArtwork.normalizeArtworkUrl(rawUrl, sizePx);
    }

    static String normalizeArtworkUrl(String rawUrl, int sizePx, int maxSize) {
        return LibraryArtwork.normalizeArtworkUrl(rawUrl, sizePx, maxSize);
    }

    static boolean isAllowedArtworkUrl(String value) {
        return LibraryArtwork.isAllowedArtworkUrl(value);
    }

    static boolean isAllowedPreviewUrl(String value) {
        if (value == null || value.isEmpty()) return false;
        try {
            URI uri = new URI(value);
            String host = uri.getHost();
            return "https".equals(uri.getScheme()) && uri.getUserInfo() == null && uri.getFragment() == null
                    && host != null
                    && (host.endsWith(".apple.com") || host.equals("apple.com")
                    || host.endsWith(".mzstatic.com") || host.equals("mzstatic.com"));
        } catch (URISyntaxException exception) {
            return false;
        }
    }

    private static String encodeQueryParam(String value) throws IOException {
        if (value == null || value.isEmpty()) return "";
        return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
    }

    private void checkCancelled() {
        if ((cancelled != null && cancelled.get()) || Thread.currentThread().isInterrupted()) {
            throw new CancellationException();
        }
    }
}
