package app.voidhack.extension.applemusic.library;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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

import static app.voidhack.extension.applemusic.library.MusicReflection.call;
import static app.voidhack.extension.applemusic.library.MusicReflection.create;
import static app.voidhack.extension.applemusic.library.MusicReflection.invoke;

public final class UnavailableCatalog {
    private static final String AMP_BASE = "https://amp-api.music.apple.com";
    private static final String DATA = "com.apple.android.mediaservices.javanative.common.Data$DataPtr";
    private static final String VECTOR = "com.apple.android.mediaservices.javanative.common.StringVector$StringVectorNative";
    private static final int EQUIVALENTS_BATCH_SIZE = 50;
    private static final int ISRC_BATCH_SIZE = 25;
    private static final int DEFAULT_TIMEOUT_SECONDS = 25;

    private final AtomicBoolean cancelled;
    private volatile String devToken;
    private volatile String musicUserToken;

    UnavailableCatalog(AtomicBoolean cancelled) {
        this.cancelled = cancelled;
    }

    static final class StorefrontInfo {
        final String storefront;
        final String language;

        StorefrontInfo(String storefront, String language) {
            this.storefront = storefront;
            this.language = language;
        }
    }

    StorefrontInfo resolveStorefront() throws IOException {
        checkCancelled();
        ensureAuthTokens(false);
        byte[] body = ampGet("storefront", AMP_BASE + "/v1/me/storefront");
        try {
            return parseStorefrontResponse(new JSONObject(new String(body, StandardCharsets.UTF_8)), Locale.getDefault());
        } catch (JSONException exception) {
            LibraryDaap.Failure failure = new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL,
                    "storefront:json=" + causeName(exception));
            failure.initCause(exception);
            throw failure;
        }
    }

    static StorefrontInfo parseStorefrontResponse(JSONObject root, Locale deviceLocale) {
        String storefront = "jp";
        String defaultLang = "";
        List<String> supported = new ArrayList<>();
        JSONArray data = root.optJSONArray("data");
        if (data != null && data.length() > 0) {
            JSONObject entry = data.optJSONObject(0);
            if (entry != null) {
                String id = entry.optString("id", "").trim().toLowerCase(Locale.ROOT);
                if (id.matches("[a-z]{2}")) storefront = id;
                JSONObject attr = entry.optJSONObject("attributes");
                if (attr != null) {
                    defaultLang = attr.optString("defaultLanguageTag", "").trim();
                    JSONArray tags = attr.optJSONArray("supportedLanguageTags");
                    if (tags != null) {
                        for (int i = 0; i < tags.length(); i++) {
                            String tag = tags.optString(i, "").trim();
                            if (!tag.isEmpty()) supported.add(tag);
                        }
                    }
                }
            }
        }
        String language = chooseLanguage(deviceLocale, defaultLang, supported);
        return new StorefrontInfo(storefront, language);
    }

    private static String chooseLanguage(Locale locale, String defaultLang, List<String> supported) {
        if (locale != null && !supported.isEmpty()) {
            String exact = locale.toLanguageTag();
            for (String tag : supported) {
                if (tag.equalsIgnoreCase(exact)) return tag;
            }
            String langOnly = locale.getLanguage();
            for (String tag : supported) {
                if (tag.equalsIgnoreCase(langOnly) || tag.toLowerCase(Locale.ROOT).startsWith(langOnly.toLowerCase(Locale.ROOT) + "-")) {
                    return tag;
                }
            }
        }
        if (!defaultLang.isEmpty()) return defaultLang;
        return locale != null && "ja".equals(locale.getLanguage()) ? "ja" : "en-US";
    }

    Map<String, List<UnavailableModels.ReplacementOption>> fetchEquivalents(
            String storefront, String language, Set<String> catalogIds, boolean musicVideo,
            IntConsumer progress) throws IOException {
        Map<String, List<UnavailableModels.ReplacementOption>> result = new LinkedHashMap<>();
        List<String> validIds = new ArrayList<>();
        for (String id : catalogIds) {
            if (id != null && id.matches("[1-9][0-9]{0,18}")) validIds.add(id);
        }
        if (validIds.isEmpty()) return result;
        String resource = musicVideo ? "music-videos" : "songs";
        String langQuery = encodeQueryParam(language);
        for (int start = 0; start < validIds.size(); start += EQUIVALENTS_BATCH_SIZE) {
            checkCancelled();
            List<String> batch = validIds.subList(start, Math.min(start + EQUIVALENTS_BATCH_SIZE, validIds.size()));
            String url = AMP_BASE + "/v1/catalog/" + storefront + "/" + resource
                    + "?filter%5Bequivalents%5D=" + String.join(",", batch)
                    + (langQuery.isEmpty() ? "" : "&l=" + langQuery);
            byte[] body;
            try {
                body = ampGet("equivalents", url);
            } catch (LibraryDaap.Failure failure) {
                if (failure.kind == LibraryDaap.Kind.HTTP && failure.status == 404) {
                    if (progress != null) progress.accept(Math.min(start + EQUIVALENTS_BATCH_SIZE, validIds.size()));
                    continue;
                }
                throw failure;
            }
            try {
                Map<String, List<UnavailableModels.ReplacementOption>> parsed = parseEquivalentsResponse(
                        new JSONObject(new String(body, StandardCharsets.UTF_8)), musicVideo);
                for (Map.Entry<String, List<UnavailableModels.ReplacementOption>> entry : parsed.entrySet()) {
                    result.computeIfAbsent(entry.getKey(), k -> new ArrayList<>()).addAll(entry.getValue());
                }
            } catch (JSONException exception) {
                LibraryDaap.Failure failure = new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL,
                        "equivalents:json=" + causeName(exception));
                failure.initCause(exception);
                throw failure;
            }
            if (progress != null) progress.accept(Math.min(start + EQUIVALENTS_BATCH_SIZE, validIds.size()));
        }
        return result;
    }

    Map<String, List<UnavailableModels.ReplacementOption>> fetchByIsrc(
            String storefront, String language, Set<String> isrcs, boolean musicVideo,
            IntConsumer progress) throws IOException {
        Map<String, List<UnavailableModels.ReplacementOption>> result = new LinkedHashMap<>();
        List<String> valid = new ArrayList<>();
        for (String isrc : isrcs) {
            if (isrc != null && isrc.matches("[A-Za-z0-9]{8,16}")) valid.add(isrc);
        }
        if (valid.isEmpty()) return result;
        String resource = musicVideo ? "music-videos" : "songs";
        String langQuery = encodeQueryParam(language);
        for (int start = 0; start < valid.size(); start += ISRC_BATCH_SIZE) {
            checkCancelled();
            List<String> batch = valid.subList(start, Math.min(start + ISRC_BATCH_SIZE, valid.size()));
            String url = AMP_BASE + "/v1/catalog/" + storefront + "/" + resource
                    + "?filter%5Bisrc%5D=" + String.join(",", batch)
                    + (langQuery.isEmpty() ? "" : "&l=" + langQuery);
            byte[] body;
            try {
                body = ampGet("isrc", url);
            } catch (LibraryDaap.Failure failure) {
                if (failure.kind == LibraryDaap.Kind.HTTP && failure.status == 404) {
                    if (progress != null) progress.accept(Math.min(start + ISRC_BATCH_SIZE, valid.size()));
                    continue;
                }
                throw failure;
            }
            try {
                Map<String, List<UnavailableModels.ReplacementOption>> parsed = parseIsrcResponse(
                        new JSONObject(new String(body, StandardCharsets.UTF_8)), musicVideo);
                for (Map.Entry<String, List<UnavailableModels.ReplacementOption>> entry : parsed.entrySet()) {
                    result.computeIfAbsent(entry.getKey(), k -> new ArrayList<>()).addAll(entry.getValue());
                }
            } catch (JSONException exception) {
                LibraryDaap.Failure failure = new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL,
                        "isrc:json=" + causeName(exception));
                failure.initCause(exception);
                throw failure;
            }
            if (progress != null) progress.accept(Math.min(start + ISRC_BATCH_SIZE, valid.size()));
        }
        return result;
    }

    List<UnavailableModels.ReplacementOption> searchCatalog(
            String storefront, String language, UnavailableModels.UnavailableTrack track) throws IOException {
        checkCancelled();
        String title = track.title.trim();
        String artist = track.artist.trim();
        if (title.isEmpty()) return Collections.emptyList();
        String primaryTerm = artist.isEmpty() ? title : title + " " + artist;
        List<UnavailableModels.ReplacementOption> results = executeSearch(storefront, language, primaryTerm, track.musicVideo);
        if (results.isEmpty() && !artist.isEmpty()) {
            results = executeSearch(storefront, language, title, track.musicVideo);
        }
        return results;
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
                    "search:json=" + causeName(exception));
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
        validateAmpUrl(url);
        ensureAuthTokens(false);
        boolean refreshedToken = false;
        for (int attempt = 0; ; attempt++) {
            checkCancelled();
            List<String> headerKeys = new ArrayList<>();
            List<String> headerValues = new ArrayList<>();
            headerKeys.add("Authorization");
            headerValues.add("Bearer " + devToken);
            if (musicUserToken != null && !musicUserToken.isEmpty()) {
                headerKeys.add("Media-User-Token");
                headerValues.add(musicUserToken);
            }
            headerKeys.add("Accept-Language");
            headerValues.add(Locale.getDefault().toLanguageTag());
            headerKeys.add("Cache-Control");
            headerValues.add("no-cache");
            try (MusicReflection.Handle data = new MusicReflection.Handle(invoke(DATA, "create", new byte[0], 0, true));
                 MusicReflection.Handle keys = new MusicReflection.Handle(create(VECTOR, (Object) headerKeys.toArray(new String[0])));
                 MusicReflection.Handle values = new MusicReflection.Handle(create(VECTOR, (Object) headerValues.toArray(new String[0])));
                 MusicReflection.Handle response = new MusicReflection.Handle(call(create(LibraryDaap.TRANSPORT),
                         "a", "GET", url, "", data.value, keys.value, values.value, DEFAULT_TIMEOUT_SECONDS, false))) {
                int status = (Integer) call(response.value, "getHttpStatusCode");
                if (status == 401 && !refreshedToken) {
                    refreshedToken = true;
                    ensureAuthTokens(true);
                    continue;
                }
                if (LibraryDaap.shouldRetry(operation, "GET", status, attempt)) {
                    LibraryDaap.pause(cancelled, LibraryDaap.retryBackoffMs(operation, attempt), true);
                    continue;
                }
                if (status != 200) {
                    throw new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, status, operation);
                }
                try (MusicReflection.Handle responseBody = new MusicReflection.Handle(call(response.value, "getBodyResponse"))) {
                    Object content = responseBody.get();
                    if (content == null) throw new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL, operation + ":null_body");
                    long size = (Long) call(content, "getLength");
                    if (size <= 0 || size > DaapCodec.MAX_BODY) {
                        throw new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL, operation + ":body_size=" + size);
                    }
                    byte[] bytes = (byte[]) call(content, "toBytes");
                    if (bytes == null || bytes.length != size) {
                        throw new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL, operation + ":read_mismatch");
                    }
                    checkCancelled();
                    return bytes;
                }
            } catch (ReflectiveOperationException exception) {
                LibraryDaap.Failure failure = new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL,
                        operation + ":reflect=" + causeName(exception));
                failure.initCause(exception);
                throw failure;
            }
        }
    }

    private synchronized void ensureAuthTokens(boolean forceRefresh) throws IOException {
        if (!forceRefresh && devToken != null && !devToken.isEmpty()) return;
        String cachedDev = null;
        String cachedMut = null;
        try {
            Object prefs = resolveMediaApiSharedPreferences();
            if (prefs != null) {
                try {
                    Object mutValue = call(prefs, "getMusicUserToken");
                    if (mutValue instanceof String && !((String) mutValue).isEmpty()) {
                        cachedMut = (String) mutValue;
                    }
                } catch (ReflectiveOperationException ignored) {}
                if (!forceRefresh) {
                    cachedDev = readStringPref(prefs, "musicAndroid");
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {}

        if (cachedDev == null || cachedDev.isEmpty()) {
            cachedDev = fetchDeveloperTokenFromBag();
        }
        if (cachedDev == null || cachedDev.isEmpty()) {
            throw new LibraryDaap.Failure(LibraryDaap.Kind.IDENTITY, "auth:missing_dev_token");
        }
        this.devToken = cachedDev;
        this.musicUserToken = cachedMut;
    }

    private static Object resolveMediaApiSharedPreferences() throws ReflectiveOperationException {
        Class<?> holder = Class.forName("com.apple.android.music.mediaapi.repository.MediaApiRepositoryHolder");
        Field companionField = holder.getField("Companion");
        Object companion = companionField.get(null);
        if (companion == null) return null;
        for (Method method : companion.getClass().getMethods()) {
            if (method.getParameterCount() == 0 && method.getName().startsWith("getMediaApiSharedPreferences")) {
                return method.invoke(companion);
            }
        }
        return null;
    }

    private static String readStringPref(Object prefs, String key) {
        if (prefs == null) return null;
        for (Method method : prefs.getClass().getMethods()) {
            if (method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == String.class
                    && method.getReturnType() == String.class
                    && !"getMusicUserToken".equals(method.getName())) {
                try {
                    Object value = method.invoke(prefs, key);
                    if (value instanceof String && !((String) value).isEmpty()) {
                        return (String) value;
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {}
            }
        }
        return null;
    }

    private String fetchDeveloperTokenFromBag() throws IOException {
        try {
            Object library = MusicLibrary.sharedLibrary();
            if (library == null) return null;
            Object bag = library.getClass().getField("z").get(library);
            String tokenServiceUrl = (String) call(bag, "call", "sf-api-token-service-url");
            if (tokenServiceUrl == null || tokenServiceUrl.isEmpty()) return null;
            String sep = tokenServiceUrl.contains("?") ? "&" : "?";
            String fullUrl = tokenServiceUrl + sep + "clientId=musicAndroid&version=1";
            validateTokenServiceUrl(fullUrl);
            try (MusicReflection.Handle data = new MusicReflection.Handle(invoke(DATA, "create", new byte[0], 0, true));
                 MusicReflection.Handle keys = new MusicReflection.Handle(create(VECTOR, (Object) new String[]{"Cache-Control"}));
                 MusicReflection.Handle values = new MusicReflection.Handle(create(VECTOR, (Object) new String[]{"no-cache"}));
                 MusicReflection.Handle response = new MusicReflection.Handle(call(create(LibraryDaap.TRANSPORT),
                         "a", "GET", fullUrl, "", data.value, keys.value, values.value, DEFAULT_TIMEOUT_SECONDS, false))) {
                int status = (Integer) call(response.value, "getHttpStatusCode");
                if (status != 200) return null;
                try (MusicReflection.Handle responseBody = new MusicReflection.Handle(call(response.value, "getBodyResponse"))) {
                    Object content = responseBody.get();
                    if (content == null) return null;
                    byte[] bytes = (byte[]) call(content, "toBytes");
                    if (bytes == null || bytes.length == 0) return null;
                    JSONObject obj = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
                    String token = obj.optString("token", "").trim();
                    return token.isEmpty() ? null : token;
                }
            }
        } catch (JSONException ignored) {
            return null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    static String artworkAuthority(String packageName) {
        return packageName + ".provider.ArtworkProvider";
    }

    public static boolean isArtworkAuthority(String packageName, String authority) {
        return artworkAuthority(packageName).equals(authority) || artworkAuthority("com.apple.android.music").equals(authority);
    }

    public static String normalizeArtworkUrl(String rawUrl, int sizePx) {
        return normalizeArtworkUrl(rawUrl, sizePx, 600);
    }

    static String normalizeArtworkUrl(String rawUrl, int sizePx, int maxSize) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return "";
        String url = rawUrl.trim();
        if (url.startsWith("http://")) {
            url = "https://" + url.substring("http://".length());
        }
        String size = Integer.toString(Math.max(40, Math.min(sizePx, maxSize)));
        url = url.replace("{w}", size)
                .replace("{h}", size)
                .replace("{f}", "jpg")
                .replace("{c}", "bb");
        int slash = url.lastIndexOf('/');
        if (slash >= 0 && slash + 1 < url.length()) {
            String tail = url.substring(slash + 1);
            String resizedTail = tail.replaceFirst("[0-9]+x[0-9]+", size + "x" + size);
            url = url.substring(0, slash + 1) + resizedTail;
        }
        return isAllowedArtworkUrl(url) ? url : "";
    }

    static boolean isAllowedArtworkUrl(String value) {
        if (value == null || value.isEmpty()) return false;
        try {
            URI uri = new URI(value);
            String host = uri.getHost();
            return "https".equals(uri.getScheme()) && uri.getUserInfo() == null && host != null
                    && (host.equals("mzstatic.com") || host.endsWith(".mzstatic.com"));
        } catch (URISyntaxException exception) {
            return false;
        }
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

    private static void validateAmpUrl(String value) throws IOException {
        try {
            URI uri = new URI(value);
            if (!"https".equals(uri.getScheme()) || uri.getUserInfo() != null || uri.getFragment() != null
                    || (uri.getPort() != -1 && uri.getPort() != 443)
                    || !"amp-api.music.apple.com".equals(uri.getHost())) {
                throw new LibraryDaap.Failure(LibraryDaap.Kind.INVALID_URL);
            }
        } catch (URISyntaxException exception) {
            throw new LibraryDaap.Failure(LibraryDaap.Kind.INVALID_URL);
        }
    }

    private static void validateTokenServiceUrl(String value) throws IOException {
        try {
            URI uri = new URI(value);
            String host = uri.getHost();
            if (!"https".equals(uri.getScheme()) || uri.getUserInfo() != null || uri.getFragment() != null
                    || (uri.getPort() != -1 && uri.getPort() != 443)
                    || host == null || !(host.endsWith(".apple.com") || host.equals("apple.com"))) {
                throw new LibraryDaap.Failure(LibraryDaap.Kind.INVALID_URL);
            }
        } catch (URISyntaxException exception) {
            throw new LibraryDaap.Failure(LibraryDaap.Kind.INVALID_URL);
        }
    }

    private static String encodeQueryParam(String value) throws IOException {
        if (value == null || value.isEmpty()) return "";
        return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
    }

    private static String causeName(Throwable error) {
        if (error == null) return "unknown";
        String simple = error.getClass().getSimpleName();
        return simple.isEmpty() ? error.getClass().getName() : simple;
    }

    private void checkCancelled() {
        if ((cancelled != null && cancelled.get()) || Thread.currentThread().isInterrupted()) {
            throw new CancellationException();
        }
    }
}
