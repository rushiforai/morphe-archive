package app.voidhack.extension.applemusic.shared;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;

/** Shared Apple catalog access used by independent feature extensions. */
public final class AmpCatalog {
    private static final String AMP_BASE = "https://amp-api.music.apple.com";
    private static final String DATA = "com.apple.android.mediaservices.javanative.common.Data$DataPtr";
    private static final String VECTOR = "com.apple.android.mediaservices.javanative.common.StringVector$StringVectorNative";
    private static final int DEFAULT_TIMEOUT_SECONDS = 25;
    private final AtomicBoolean cancelled;
    private volatile String devToken;
    private volatile String musicUserToken;

    public AmpCatalog(AtomicBoolean cancelled) { this.cancelled = cancelled == null ? new AtomicBoolean() : cancelled; }

    public StorefrontInfo resolveStorefront() throws IOException {
        checkCancelled();
        return parseStorefrontResponse(ampGet("storefront", AMP_BASE + "/v1/me/storefront"));
    }

    public static StorefrontInfo parseStorefrontResponse(byte[] body) throws IOException {
        try {
            return parseStorefrontResponse(new JSONObject(new String(body, StandardCharsets.UTF_8)), Locale.getDefault());
        } catch (JSONException exception) {
            LibraryDaap.Failure failure = new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL,
                    "storefront:json=" + LibraryDiagnostics.causeName(exception));
            failure.initCause(exception);
            throw failure;
        }
    }

    public byte[] ampGet(String operation, String url) throws IOException {
        return ampGet(operation, url, null);
    }

    public byte[] ampGet(String operation, String url, CatalogRateLimit limits) throws IOException {
        validateAmpUrl(url);
        ensureAuthTokens(false);
        boolean refreshedToken = false;
        for (int attempt = 0; ; attempt++) {
            checkCancelled();
            try {
                if (limits == null) return getOnce(operation, url, false);
                return limits.execute(operation, () -> getOnce(operation, url, true));
            } catch (LibraryDaap.Failure failure) {
                if (failure.kind != LibraryDaap.Kind.HTTP) throw failure;
                if (failure.status == 401 && !refreshedToken) {
                    refreshedToken = true;
                    ensureAuthTokens(true);
                    continue;
                }
                if (!LibraryDaap.shouldRetry(operation, "GET", failure.status, attempt)) throw failure;
                LibraryDaap.pause(cancelled, LibraryDaap.retryBackoffMs(operation, attempt), true);
            }
        }
    }

    private byte[] getOnce(String operation, String url, boolean readRetryAfter) throws IOException {
        List<String> keys = new ArrayList<>();
        List<String> values = new ArrayList<>();
        keys.add("Authorization"); values.add("Bearer " + devToken);
        if (musicUserToken != null && !musicUserToken.isEmpty()) {
            keys.add("Media-User-Token"); values.add(musicUserToken);
        }
        keys.add("Accept-Language"); values.add(Locale.getDefault().toLanguageTag());
        keys.add("Cache-Control"); values.add("no-cache");
        try (MusicReflection.Handle data = new MusicReflection.Handle(MusicReflection.invoke(DATA, "create", new byte[0], 0, true));
             MusicReflection.Handle headerKeys = new MusicReflection.Handle(MusicReflection.create(VECTOR, (Object) keys.toArray(new String[0])));
             MusicReflection.Handle headerValues = new MusicReflection.Handle(MusicReflection.create(VECTOR, (Object) values.toArray(new String[0])));
             MusicReflection.Handle response = new MusicReflection.Handle(MusicReflection.call(MusicReflection.create(LibraryDaap.TRANSPORT),
                     "a", "GET", url, "", data.value, headerKeys.value, headerValues.value, DEFAULT_TIMEOUT_SECONDS, false))) {
            int status = (Integer) MusicReflection.call(response.value, "getHttpStatusCode");
            if (status != 200) {
                throw new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, status, operation,
                        status == 429 && readRetryAfter ? retryAfter(response.value) : null);
            }
            try (MusicReflection.Handle body = new MusicReflection.Handle(MusicReflection.call(response.value, "getBodyResponse"))) {
                Object content = body.get();
                if (content == null) throw new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL, operation + ":null_body");
                long size = (Long) MusicReflection.call(content, "getLength");
                if (size <= 0 || size > DaapCodec.MAX_BODY) {
                    throw new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL, operation + ":body_size=" + size);
                }
                byte[] bytes = (byte[]) MusicReflection.call(content, "toBytes");
                if (bytes == null || bytes.length != size) {
                    throw new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL, operation + ":read_mismatch");
                }
                checkCancelled();
                return bytes;
            }
        } catch (ReflectiveOperationException exception) {
            LibraryDaap.Failure failure = new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL,
                    operation + ":reflect=" + LibraryDiagnostics.causeName(exception));
            failure.initCause(exception);
            throw failure;
        }
    }

    static String retryAfter(Object response) {
        if (response == null) return null;
        try (MusicReflection.Handle keys = headerVector(response, "getHeadersKeys");
             MusicReflection.Handle values = headerVector(response, "getHeadersValues")) {
            if (keys == null || values == null) return null;
            long size = (Long) MusicReflection.call(keys.value, "size");
            if (size != (Long) MusicReflection.call(values.value, "size")) return null;
            for (long i = 0; i < size; i++) {
                if ("Retry-After".equalsIgnoreCase((String) MusicReflection.call(keys.value, "get", i))) {
                    return (String) MusicReflection.call(values.value, "get", i);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return null;
    }

    private static MusicReflection.Handle headerVector(Object response, String method)
            throws ReflectiveOperationException {
        Object vector = MusicReflection.call(response, method);
        return vector == null ? null : new MusicReflection.Handle(vector);
    }

    public static StorefrontInfo parseStorefrontResponse(JSONObject root, Locale deviceLocale) {
        String storefront = "jp";
        String defaultLanguage = "";
        List<String> supported = new ArrayList<>();
        JSONArray data = root == null ? null : root.optJSONArray("data");
        JSONObject entry = data == null || data.length() == 0 ? null : data.optJSONObject(0);
        if (entry != null) {
            String id = entry.optString("id", "").trim().toLowerCase(Locale.ROOT);
            if (id.matches("[a-z]{2}")) storefront = id;
            JSONObject attributes = entry.optJSONObject("attributes");
            if (attributes != null) {
                defaultLanguage = attributes.optString("defaultLanguageTag", "").trim();
                JSONArray tags = attributes.optJSONArray("supportedLanguageTags");
                if (tags != null) for (int i = 0; i < tags.length(); i++) {
                    String tag = tags.optString(i, "").trim();
                    if (!tag.isEmpty()) supported.add(tag);
                }
            }
        }
        return new StorefrontInfo(storefront, chooseLanguage(deviceLocale, defaultLanguage, supported));
    }

    private static String chooseLanguage(Locale locale, String defaultLanguage, List<String> supported) {
        if (locale != null && !supported.isEmpty()) {
            String exact = locale.toLanguageTag();
            for (String tag : supported) if (tag.equalsIgnoreCase(exact)) return tag;
            String language = locale.getLanguage();
            for (String tag : supported) {
                if (tag.equalsIgnoreCase(language)
                        || tag.toLowerCase(Locale.ROOT).startsWith(language.toLowerCase(Locale.ROOT) + "-")) return tag;
            }
        }
        if (defaultLanguage != null && !defaultLanguage.isEmpty()) return defaultLanguage;
        return locale != null && "ja".equals(locale.getLanguage()) ? "ja" : "en-US";
    }

    private static void validateAmpUrl(String value) throws IOException {
        try {
            URI uri = new URI(value);
            if (!"https".equals(uri.getScheme()) || uri.getUserInfo() != null || uri.getFragment() != null
                    || (uri.getPort() != -1 && uri.getPort() != 443)
                    || !"amp-api.music.apple.com".equals(uri.getHost())
                    || uri.getPath() == null || !uri.getPath().startsWith("/")) {
                throw new LibraryDaap.Failure(LibraryDaap.Kind.INVALID_URL);
            }
        } catch (URISyntaxException exception) {
            throw new LibraryDaap.Failure(LibraryDaap.Kind.INVALID_URL);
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
                    Object value = MusicReflection.call(prefs, "getMusicUserToken");
                    if (value instanceof String && !((String) value).isEmpty()) cachedMut = (String) value;
                } catch (ReflectiveOperationException ignored) { }
                if (!forceRefresh) cachedDev = readStringPref(prefs, "musicAndroid");
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        if (cachedDev == null || cachedDev.isEmpty()) cachedDev = fetchDeveloperTokenFromBag();
        if (cachedDev == null || cachedDev.isEmpty()) {
            throw new LibraryDaap.Failure(LibraryDaap.Kind.IDENTITY, "auth:missing_dev_token");
        }
        devToken = cachedDev;
        musicUserToken = cachedMut;
    }

    private static Object resolveMediaApiSharedPreferences() throws ReflectiveOperationException {
        Class<?> holder = Class.forName("com.apple.android.music.mediaapi.repository.MediaApiRepositoryHolder");
        Object companion = holder.getField("Companion").get(null);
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
            if (method.getParameterCount() == 1 && method.getParameterTypes()[0] == String.class
                    && method.getReturnType() == String.class && !"getMusicUserToken".equals(method.getName())) {
                try {
                    Object value = method.invoke(prefs, key);
                    if (value instanceof String && !((String) value).isEmpty()) return (String) value;
                } catch (ReflectiveOperationException | RuntimeException ignored) { }
            }
        }
        return null;
    }

    static void validateTokenServiceUrl(String value) throws IOException {
        if (value == null) throw new LibraryDaap.Failure(LibraryDaap.Kind.INVALID_URL);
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

    public static String fetchDeveloperTokenFromBag() throws IOException {
        try {
            Object library = MusicLibrary.sharedLibrary();
            if (library == null) return null;
            Object bag = library.getClass().getField("z").get(library);
            String service = (String) MusicReflection.call(bag, "call", "sf-api-token-service-url");
            if (service == null || service.isEmpty()) return null;
            String full = service + (service.contains("?") ? "&" : "?") + "clientId=musicAndroid&version=1";
            validateTokenServiceUrl(full);
            try (MusicReflection.Handle data = new MusicReflection.Handle(MusicReflection.invoke(DATA, "create", new byte[0], 0, true));
                 MusicReflection.Handle keys = new MusicReflection.Handle(MusicReflection.create(VECTOR, (Object) new String[]{"Cache-Control"}));
                 MusicReflection.Handle values = new MusicReflection.Handle(MusicReflection.create(VECTOR, (Object) new String[]{"no-cache"}));
                 MusicReflection.Handle response = new MusicReflection.Handle(MusicReflection.call(MusicReflection.create(LibraryDaap.TRANSPORT),
                         "a", "GET", full, "", data.value, keys.value, values.value, DEFAULT_TIMEOUT_SECONDS, false))) {
                if ((Integer) MusicReflection.call(response.value, "getHttpStatusCode") != 200) return null;
                try (MusicReflection.Handle body = new MusicReflection.Handle(MusicReflection.call(response.value, "getBodyResponse"))) {
                    Object content = body.get();
                    if (content == null) return null;
                    byte[] bytes = (byte[]) MusicReflection.call(content, "toBytes");
                    if (bytes == null || bytes.length == 0) return null;
                    String token = new JSONObject(new String(bytes, StandardCharsets.UTF_8)).optString("token", "").trim();
                    return token.isEmpty() ? null : token;
                }
            }
        } catch (JSONException | ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    public static List<ReplacementOption> parseSearchResponse(JSONObject root, boolean musicVideo) {
        if (root == null) return Collections.emptyList();
        JSONObject results = root.optJSONObject("results");
        JSONObject bucket = results == null ? null : results.optJSONObject(musicVideo ? "music-videos" : "songs");
        JSONArray data = bucket == null ? null : bucket.optJSONArray("data");
        if (data == null) return Collections.emptyList();
        List<ReplacementOption> out = new ArrayList<>();
        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.optJSONObject(i);
            if (item == null) continue;
            String id = item.optString("id", "").trim();
            JSONObject attr = item.optJSONObject("attributes");
            if (!id.matches("[1-9][0-9]{0,18}") || attr == null) continue;
            JSONObject play = attr.optJSONObject("playParams");
            if (play == null || play.optString("id", "").trim().isEmpty()) continue;
            String title = attr.optString("name", "").trim();
            if (title.isEmpty()) continue;
            JSONObject artwork = attr.optJSONObject("artwork");
            out.add(new ReplacementOption(id, title, attr.optString("artistName", "").trim(),
                    attr.optString("albumName", "").trim(), attr.optLong("durationInMillis", 0L),
                    artwork == null ? "" : artwork.optString("url", "").trim()));
        }
        return out;
    }

    public static JSONObject itunesLookup(String country, String id)
            throws IOException, JSONException, InterruptedException {
        String safeCountry = country == null || !country.matches("[a-zA-Z]{2}") ? "us" : country.toLowerCase(Locale.ROOT);
        if (id == null || !id.matches("[1-9][0-9]{0,18}")) throw new IOException("invalid_itunes_id");
        return new PublicCatalogHttp("").get("https://itunes.apple.com/lookup?country=" + safeCountry
                + "&id=" + URLEncoder.encode(id, "UTF-8"));
    }

    public static String normalizeArtworkUrl(String raw, int sizePx) { return LibraryArtwork.normalizeArtworkUrl(raw, sizePx); }
    public static String normalizeArtworkUrl(String raw, int sizePx, int maxSize) {
        return LibraryArtwork.normalizeArtworkUrl(raw, sizePx, maxSize);
    }
    private void checkCancelled() { if (cancelled.get() || Thread.currentThread().isInterrupted()) throw new CancellationException(); }

    public static final class StorefrontInfo {
        public final String storefront;
        public final String language;
        public StorefrontInfo(String storefront, String language) { this.storefront = storefront; this.language = language; }
    }

    public static final class ReplacementOption {
        public final String catalogId, title, artist, album, artworkUrl;
        public final long durationMs;
        public ReplacementOption(String catalogId, String title, String artist, String album, long durationMs, String artworkUrl) {
            this.catalogId = catalogId; this.title = title; this.artist = artist; this.album = album;
            this.durationMs = durationMs; this.artworkUrl = artworkUrl;
        }
    }
}
