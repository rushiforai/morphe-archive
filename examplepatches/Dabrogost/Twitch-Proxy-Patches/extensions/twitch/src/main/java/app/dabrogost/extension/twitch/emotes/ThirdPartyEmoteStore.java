package app.dabrogost.extension.twitch.emotes;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

/**
 * Thread-safe emote registry and background fetcher for 7TV, BetterTTV (BTTV), and FrankerFaceZ (FFZ)
 * global and per-channel emote sets.
 */
public final class ThirdPartyEmoteStore {
    private static final long GLOBAL_TTL_MS = 30L * 60_000L;
    private static final long CHANNEL_TTL_MS = 15L * 60_000L;
    private static final long ERROR_RETRY_TTL_MS = 5_000L;
    private static final int FETCH_TIMEOUT_MS = 10_000;
    private static final int MAX_API_BYTES = 16 * 1024 * 1024;
    private static final int SEVENTV_FLAG_ZERO_WIDTH = 256;

    private static final Set<String> BTTV_ZERO_WIDTH_CODES = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    "SoSnowy", "IceCold", "SantaHat", "TopHat",
                    "ReinDeer", "CandyCane", "cvMask", "cvHazmat"
            ))
    );

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "morphe-3p-emotes");
        t.setDaemon(true);
        return t;
    });
    private static final ExecutorService PROVIDER_EXECUTOR = new ThreadPoolExecutor(
            0,
            12,
            30L,
            TimeUnit.SECONDS,
            new SynchronousQueue<>(),
            r -> {
                Thread t = new Thread(r, "morphe-3p-fetch");
                t.setDaemon(true);
                return t;
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    private static final ConcurrentHashMap<ThirdPartyEmote.Provider, CachedSet> GLOBAL_SETS =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, CachedChannelSets> CHANNEL_SETS =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, ThirdPartyEmote> BY_SYNTHETIC_ID =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Future<?>> IN_FLIGHT =
            new ConcurrentHashMap<>();

    private ThirdPartyEmoteStore() {
    }

    public static final class CachedSet {
        public final List<ThirdPartyEmote> emotes;
        public final long fetchedAtMs;
        public final boolean hadError;

        CachedSet(List<ThirdPartyEmote> emotes, long fetchedAtMs) {
            this(emotes, fetchedAtMs, false);
        }

        CachedSet(List<ThirdPartyEmote> emotes, long fetchedAtMs, boolean hadError) {
            this.emotes = emotes;
            this.fetchedAtMs = fetchedAtMs;
            this.hadError = hadError;
        }

        boolean isExpired(long ttlMs) {
            long effectiveTtl = hadError ? Math.min(ttlMs, ERROR_RETRY_TTL_MS) : ttlMs;
            return System.currentTimeMillis() - fetchedAtMs > effectiveTtl;
        }
    }

    public static final class CachedChannelSets {
        public final List<ThirdPartyEmote> sevenTv;
        public final List<ThirdPartyEmote> bttv;
        public final List<ThirdPartyEmote> ffz;
        public final long fetchedAtMs;
        public final boolean hadError;

        CachedChannelSets(
                List<ThirdPartyEmote> sevenTv,
                List<ThirdPartyEmote> bttv,
                List<ThirdPartyEmote> ffz,
                long fetchedAtMs
        ) {
            this(sevenTv, bttv, ffz, fetchedAtMs, false);
        }

        CachedChannelSets(
                List<ThirdPartyEmote> sevenTv,
                List<ThirdPartyEmote> bttv,
                List<ThirdPartyEmote> ffz,
                long fetchedAtMs,
                boolean hadError
        ) {
            this.sevenTv = sevenTv;
            this.bttv = bttv;
            this.ffz = ffz;
            this.fetchedAtMs = fetchedAtMs;
            this.hadError = hadError;
        }

        boolean isExpired() {
            long effectiveTtl = hadError ? ERROR_RETRY_TTL_MS : CHANNEL_TTL_MS;
            return System.currentTimeMillis() - fetchedAtMs > effectiveTtl;
        }
    }

    public static void prefetchGlobalsAsync() {
        ThirdPartyEmoteConfig.Snapshot cfg = ThirdPartyEmoteConfig.Snapshot.live();
        if (!cfg.enabled) {
            return;
        }
        if (cfg.sevenTv) {
            ensureGlobalFetch(ThirdPartyEmote.Provider.SEVENTV);
        }
        if (cfg.bttv) {
            ensureGlobalFetch(ThirdPartyEmote.Provider.BTTV);
        }
        if (cfg.ffz) {
            ensureGlobalFetch(ThirdPartyEmote.Provider.FFZ);
        }
    }

    public static void prefetchChannelAsync(String channelId) {
        if (channelId == null || channelId.isEmpty()) {
            return;
        }
        prefetchGlobalsAsync();
        ensureChannelFetch(channelId);
    }

    /**
     * Triggers global + channel fetches if missing/expired and waits up to {@code maxWaitMs} so
     * initial Emote Picker / Chat History loads include third-party emotes on the first pass.
     */
    public static void awaitChannelReady(String channelId, long maxWaitMs) {
        ThirdPartyEmoteConfig.Snapshot cfg = ThirdPartyEmoteConfig.Snapshot.live();
        if (!cfg.enabled) {
            return;
        }
        List<Future<?>> pending = new ArrayList<>(4);
        if (cfg.sevenTv) {
            Future<?> f = ensureGlobalFetch(ThirdPartyEmote.Provider.SEVENTV, true);
            if (f != null) pending.add(f);
        }
        if (cfg.bttv) {
            Future<?> f = ensureGlobalFetch(ThirdPartyEmote.Provider.BTTV, true);
            if (f != null) pending.add(f);
        }
        if (cfg.ffz) {
            Future<?> f = ensureGlobalFetch(ThirdPartyEmote.Provider.FFZ, true);
            if (f != null) pending.add(f);
        }
        if (channelId != null && !channelId.isEmpty()) {
            Future<?> f = ensureChannelFetch(channelId);
            if (f != null) pending.add(f);
        }
        if (pending.isEmpty() || maxWaitMs <= 0) {
            return;
        }
        long deadline = System.currentTimeMillis() + maxWaitMs;
        for (Future<?> future : pending) {
            long remaining = deadline - System.currentTimeMillis();
            if (remaining <= 0) {
                break;
            }
            try {
                future.get(remaining, TimeUnit.MILLISECONDS);
            } catch (Throwable ignored) {
                // Fail open: whatever sets arrived in time are already indexed.
            }
        }
    }

    public static void clearAndRefreshGlobals() {
        GLOBAL_SETS.clear();
        CHANNEL_SETS.clear();
        BY_SYNTHETIC_ID.clear();
        prefetchGlobalsAsync();
    }

    public static int getLoadedEmoteCount() {
        return BY_SYNTHETIC_ID.size();
    }

    public static int getLoadedChannelCount() {
        return CHANNEL_SETS.size();
    }

    /**
     * Returns the merged emote map (code -> emote) for {@code channelId} respecting provider
     * toggles and standard precedence: 7TV Channel > BTTV Channel > FFZ Channel > 7TV Global >
     * BTTV Global > FFZ Global.
     */
    public static Map<String, ThirdPartyEmote> getChannelEmoteMap(
            String channelId,
            ThirdPartyEmoteConfig.Snapshot cfg
    ) {
        if (cfg == null || !cfg.enabled) {
            return Collections.emptyMap();
        }
        LinkedHashMap<String, ThirdPartyEmote> map = new LinkedHashMap<>();
        // Put lower priority first so higher priority overwrites colliding codes cleanly.
        if (cfg.ffz) {
            putAll(map, getGlobalEmotes(ThirdPartyEmote.Provider.FFZ));
        }
        if (cfg.bttv) {
            putAll(map, getGlobalEmotes(ThirdPartyEmote.Provider.BTTV));
        }
        if (cfg.sevenTv) {
            putAll(map, getGlobalEmotes(ThirdPartyEmote.Provider.SEVENTV));
        }
        CachedChannelSets ch = channelId != null ? CHANNEL_SETS.get(channelId) : null;
        if (ch != null) {
            if (cfg.ffz) {
                putAll(map, ch.ffz);
            }
            if (cfg.bttv) {
                putAll(map, ch.bttv);
            }
            if (cfg.sevenTv) {
                putAll(map, ch.sevenTv);
            }
        }
        return map;
    }

    public static List<ThirdPartyEmote> getGlobalEmotes(ThirdPartyEmote.Provider provider) {
        CachedSet cached = GLOBAL_SETS.get(provider);
        return cached != null ? cached.emotes : Collections.emptyList();
    }

    public static List<ThirdPartyEmote> getChannelEmotes(
            String channelId,
            ThirdPartyEmote.Provider provider
    ) {
        if (channelId == null) {
            return Collections.emptyList();
        }
        CachedChannelSets cached = CHANNEL_SETS.get(channelId);
        if (cached == null) {
            return Collections.emptyList();
        }
        switch (provider) {
            case SEVENTV:
                return cached.sevenTv;
            case BTTV:
                return cached.bttv;
            case FFZ:
                return cached.ffz;
            default:
                return Collections.emptyList();
        }
    }

    public static ThirdPartyEmote getBySyntheticId(String syntheticId) {
        if (syntheticId == null || syntheticId.isEmpty()) {
            return null;
        }
        ThirdPartyEmote direct = BY_SYNTHETIC_ID.get(syntheticId);
        if (direct != null) {
            return direct;
        }
        return reconstructFallbackEmote(syntheticId);
    }

    /** Registers emotes directly (used by unit tests and fetchers). */
    public static void indexEmotes(List<ThirdPartyEmote> emotes) {
        if (emotes == null) {
            return;
        }
        for (ThirdPartyEmote emote : emotes) {
            if (emote != null) {
                BY_SYNTHETIC_ID.put(emote.syntheticId, emote);
            }
        }
    }

    private static void putAll(Map<String, ThirdPartyEmote> out, List<ThirdPartyEmote> list) {
        if (list == null) {
            return;
        }
        for (ThirdPartyEmote e : list) {
            if (e != null && e.code != null && !e.code.isEmpty()) {
                out.put(e.code, e);
            }
        }
    }

    private static Future<?> ensureGlobalFetch(ThirdPartyEmote.Provider provider) {
        return ensureGlobalFetch(provider, false);
    }

    private static Future<?> ensureGlobalFetch(ThirdPartyEmote.Provider provider, boolean retryErrorsNow) {
        CachedSet existing = GLOBAL_SETS.get(provider);
        if (existing != null
                && !existing.isExpired(GLOBAL_TTL_MS)
                && !(retryErrorsNow && existing.hadError)) {
            return null;
        }
        final String key = "global:" + provider.prefix;
        Future<?> inFlight = IN_FLIGHT.get(key);
        if (inFlight != null && !inFlight.isDone()) {
            return inFlight;
        }
        Future<?> submitted = EXECUTOR.submit(() -> {
            try {
                List<ThirdPartyEmote> loaded = fetchGlobalProvider(provider);
                boolean hadError = loaded == null;
                List<ThirdPartyEmote> safe = loaded != null ? loaded : Collections.emptyList();
                GLOBAL_SETS.put(provider, new CachedSet(safe, System.currentTimeMillis(), hadError));
                indexEmotes(safe);
                Log.i(ThirdPartyEmoteConfig.TAG,
                        "Loaded global " + provider.displayName + " emotes: " + safe.size()
                                + (hadError ? " (retryable error)" : ""));
            } catch (Throwable t) {
                Log.w(ThirdPartyEmoteConfig.TAG, "Failed fetching global " + provider.displayName + " emotes", t);
            } finally {
                IN_FLIGHT.remove(key);
            }
        });
        IN_FLIGHT.put(key, submitted);
        return submitted;
    }

    private static Future<?> ensureChannelFetch(String channelId) {
        CachedChannelSets existing = CHANNEL_SETS.get(channelId);
        if (existing != null && !existing.isExpired()) {
            return null;
        }
        final String key = "ch:" + channelId;
        Future<?> inFlight = IN_FLIGHT.get(key);
        if (inFlight != null && !inFlight.isDone()) {
            return inFlight;
        }
        Future<?> submitted = EXECUTOR.submit(() -> {
            try {
                ThirdPartyEmoteConfig.Snapshot cfg = ThirdPartyEmoteConfig.Snapshot.live();
                Future<List<ThirdPartyEmote>> stvFuture = cfg.sevenTv
                        ? PROVIDER_EXECUTOR.submit(() -> fetchSevenTvChannel(channelId))
                        : null;
                Future<List<ThirdPartyEmote>> bttvFuture = cfg.bttv
                        ? PROVIDER_EXECUTOR.submit(() -> fetchBttvChannel(channelId))
                        : null;
                Future<List<ThirdPartyEmote>> ffzFuture = cfg.ffz
                        ? PROVIDER_EXECUTOR.submit(() -> fetchFfzChannel(channelId))
                        : null;

                List<ThirdPartyEmote> stvRaw = awaitProviderFuture(stvFuture);
                List<ThirdPartyEmote> bttvRaw = awaitProviderFuture(bttvFuture);
                List<ThirdPartyEmote> ffzRaw = awaitProviderFuture(ffzFuture);

                boolean hadError = (cfg.sevenTv && stvRaw == null)
                        || (cfg.bttv && bttvRaw == null)
                        || (cfg.ffz && ffzRaw == null);
                List<ThirdPartyEmote> stv = stvRaw != null ? stvRaw : Collections.emptyList();
                List<ThirdPartyEmote> bttv = bttvRaw != null ? bttvRaw : Collections.emptyList();
                List<ThirdPartyEmote> ffz = ffzRaw != null ? ffzRaw : Collections.emptyList();

                CHANNEL_SETS.put(channelId, new CachedChannelSets(
                        stv, bttv, ffz, System.currentTimeMillis(), hadError));
                indexEmotes(stv);
                indexEmotes(bttv);
                indexEmotes(ffz);
                Log.i(ThirdPartyEmoteConfig.TAG,
                        "Loaded channel " + channelId + " emotes: 7TV=" + stv.size()
                                + " BTTV=" + bttv.size() + " FFZ=" + ffz.size()
                                + (hadError ? " (partial/retryable)" : ""));
                if (!hadError || !stv.isEmpty() || !bttv.isEmpty() || !ffz.isEmpty()) {
                    retryFailedGlobalsAsync(cfg);
                }
            } catch (Throwable t) {
                Log.w(ThirdPartyEmoteConfig.TAG, "Failed fetching channel emotes for " + channelId, t);
            } finally {
                IN_FLIGHT.remove(key);
            }
        });
        IN_FLIGHT.put(key, submitted);
        return submitted;
    }

    private static void retryFailedGlobalsAsync(ThirdPartyEmoteConfig.Snapshot cfg) {
        if (cfg == null || !cfg.enabled) {
            return;
        }
        if (cfg.sevenTv) {
            CachedSet existing = GLOBAL_SETS.get(ThirdPartyEmote.Provider.SEVENTV);
            if (existing != null && existing.hadError) {
                ensureGlobalFetch(ThirdPartyEmote.Provider.SEVENTV, true);
            }
        }
        if (cfg.bttv) {
            CachedSet existing = GLOBAL_SETS.get(ThirdPartyEmote.Provider.BTTV);
            if (existing != null && existing.hadError) {
                ensureGlobalFetch(ThirdPartyEmote.Provider.BTTV, true);
            }
        }
        if (cfg.ffz) {
            CachedSet existing = GLOBAL_SETS.get(ThirdPartyEmote.Provider.FFZ);
            if (existing != null && existing.hadError) {
                ensureGlobalFetch(ThirdPartyEmote.Provider.FFZ, true);
            }
        }
    }

    private static List<ThirdPartyEmote> awaitProviderFuture(Future<List<ThirdPartyEmote>> future) {
        if (future == null) {
            return Collections.emptyList();
        }
        try {
            return future.get(FETCH_TIMEOUT_MS + 2_000L, TimeUnit.MILLISECONDS);
        } catch (Throwable t) {
            return null;
        }
    }

    private static List<ThirdPartyEmote> fetchGlobalProvider(ThirdPartyEmote.Provider provider) {
        switch (provider) {
            case SEVENTV: {
                HttpResult r = httpGetTextWithStatus("https://7tv.io/v3/emote-sets/global");
                return r.ok ? parseSevenTvEmoteSet(r.text, ThirdPartyEmote.Scope.GLOBAL)
                        : (r.notFound ? Collections.emptyList() : null);
            }
            case BTTV: {
                HttpResult r = httpGetTextWithStatus("https://api.betterttv.net/3/cached/emotes/global");
                return r.ok ? parseBttvGlobalList(r.text)
                        : (r.notFound ? Collections.emptyList() : null);
            }
            case FFZ: {
                HttpResult r = httpGetTextWithStatus("https://api.frankerfacez.com/v1/set/global");
                return r.ok ? parseFfzGlobalSets(r.text)
                        : (r.notFound ? Collections.emptyList() : null);
            }
            default:
                return Collections.emptyList();
        }
    }

    private static List<ThirdPartyEmote> fetchSevenTvChannel(String channelId) {
        HttpResult r = httpGetTextWithStatus("https://7tv.io/v3/users/twitch/" + channelId);
        return r.ok ? parseSevenTvUser(r.text) : (r.notFound ? Collections.emptyList() : null);
    }

    private static List<ThirdPartyEmote> fetchBttvChannel(String channelId) {
        HttpResult r = httpGetTextWithStatus("https://api.betterttv.net/3/cached/users/twitch/" + channelId);
        return r.ok ? parseBttvUser(r.text) : (r.notFound ? Collections.emptyList() : null);
    }

    private static List<ThirdPartyEmote> fetchFfzChannel(String channelId) {
        HttpResult r = httpGetTextWithStatus("https://api.frankerfacez.com/v1/room/id/" + channelId);
        return r.ok ? parseFfzRoom(r.text) : (r.notFound ? Collections.emptyList() : null);
    }

    private static final class HttpResult {
        final boolean ok;
        final boolean notFound;
        final String text;

        HttpResult(boolean ok, boolean notFound, String text) {
            this.ok = ok;
            this.notFound = notFound;
            this.text = text;
        }
    }

    // -------------------------------------------------------------------------
    // Pure JSON parsers (unit-tested directly)
    // -------------------------------------------------------------------------

    public static List<ThirdPartyEmote> parseSevenTvUser(String json) {
        try {
            JSONObject root = new JSONObject(json);
            JSONObject emoteSet = root.optJSONObject("emote_set");
            if (emoteSet == null) {
                return Collections.emptyList();
            }
            return parseSevenTvEmoteArray(emoteSet.optJSONArray("emotes"), ThirdPartyEmote.Scope.CHANNEL);
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    public static List<ThirdPartyEmote> parseSevenTvEmoteSet(String json, ThirdPartyEmote.Scope scope) {
        try {
            JSONObject root = new JSONObject(json);
            return parseSevenTvEmoteArray(root.optJSONArray("emotes"), scope);
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static List<ThirdPartyEmote> parseSevenTvEmoteArray(
            JSONArray array,
            ThirdPartyEmote.Scope scope
    ) {
        if (array == null || array.length() == 0) {
            return Collections.emptyList();
        }
        List<ThirdPartyEmote> out = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) continue;
            String id = item.optString("id", "");
            String code = item.optString("name", "");
            if (id.isEmpty() || code.isEmpty()) continue;

            int activeFlags = item.optInt("flags", 0);
            JSONObject data = item.optJSONObject("data");
            boolean animated = data != null && data.optBoolean("animated", false);
            int dataFlags = data != null ? data.optInt("flags", 0) : 0;
            boolean zeroWidth = ((activeFlags & SEVENTV_FLAG_ZERO_WIDTH) != 0)
                    || ((dataFlags & SEVENTV_FLAG_ZERO_WIDTH) != 0);

            String author = null;
            if (data != null) {
                JSONObject owner = data.optJSONObject("owner");
                if (owner != null) {
                    author = owner.optString("display_name", owner.optString("username", null));
                }
            }

            String hostBase = "https://cdn.7tv.app/emote/" + id;
            int width = 0;
            int height = 0;
            String gif1 = null, gif2 = null, gif3 = null;
            String webp1 = null, webp2 = null, webp3 = null;
            String png1 = null, png2 = null, png3 = null;

            if (data != null) {
                JSONObject host = data.optJSONObject("host");
                if (host != null) {
                    String rawUrl = host.optString("url", "");
                    if (!rawUrl.isEmpty()) {
                        hostBase = normalizeHttps(rawUrl);
                    }
                    JSONArray files = host.optJSONArray("files");
                    if (files != null) {
                        for (int f = 0; f < files.length(); f++) {
                            JSONObject file = files.optJSONObject(f);
                            if (file == null) continue;
                            String fname = file.optString("name", "");
                            String format = file.optString("format", "").toUpperCase(Locale.ROOT);
                            if (fname.startsWith("2x") && width == 0) {
                                width = file.optInt("width", 0);
                                height = file.optInt("height", 0);
                            } else if (fname.startsWith("1x") && width == 0) {
                                width = file.optInt("width", 0);
                                height = file.optInt("height", 0);
                            }
                            String full = hostBase + "/" + fname;
                            if ("GIF".equals(format) || fname.endsWith(".gif")) {
                                if (fname.startsWith("1x")) gif1 = full;
                                else if (fname.startsWith("2x")) gif2 = full;
                                else if (fname.startsWith("3x") || fname.startsWith("4x")) {
                                    if (gif3 == null || fname.startsWith("3x")) gif3 = full;
                                }
                            } else if ("PNG".equals(format) || fname.endsWith(".png")) {
                                if (fname.startsWith("1x")) png1 = full;
                                else if (fname.startsWith("2x")) png2 = full;
                                else if (fname.startsWith("3x") || fname.startsWith("4x")) {
                                    if (png3 == null || fname.startsWith("3x")) png3 = full;
                                }
                            } else if ("WEBP".equals(format) || fname.endsWith(".webp")) {
                                if (fname.startsWith("1x")) webp1 = full;
                                else if (fname.startsWith("2x")) webp2 = full;
                                else if (fname.startsWith("3x") || fname.startsWith("4x")) {
                                    if (webp3 == null || fname.startsWith("3x")) webp3 = full;
                                }
                            }
                        }
                    }
                }
            }

            // Prefer GIF for animated emotes (natively animated by Fresco GifImageDecoder & Glide).
            // 7TV v3 `files[]` often lists only WEBP/AVIF even though `cdn.7tv.app/.../2x.gif`
            // serves HTTP 200 animated GIF89a; EmoteImageCache falls back to static/WEBP on 404.
            String a1 = animated ? firstNonNull(gif1, hostBase + "/1x.gif", webp1) : null;
            String a2 = animated ? firstNonNull(gif2, hostBase + "/2x.gif", webp2) : null;
            String a3 = animated ? firstNonNull(gif3, hostBase + "/3x.gif", webp3) : null;
            String s1 = firstNonNull(png1, webp1, hostBase + "/1x.webp");
            String s2 = firstNonNull(png2, webp2, hostBase + "/2x.webp");
            String s3 = firstNonNull(png3, webp3, hostBase + "/3x.webp");

            out.add(new ThirdPartyEmote(
                    ThirdPartyEmote.Provider.SEVENTV,
                    scope,
                    id,
                    code,
                    animated,
                    zeroWidth,
                    author,
                    width,
                    height,
                    a1, a2, a3,
                    s1, s2, s3
            ));
        }
        return out;
    }

    public static List<ThirdPartyEmote> parseBttvGlobalList(String json) {
        try {
            JSONArray array = new JSONArray(json);
            return parseBttvArray(array, ThirdPartyEmote.Scope.GLOBAL);
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    public static List<ThirdPartyEmote> parseBttvUser(String json) {
        try {
            JSONObject root = new JSONObject(json);
            List<ThirdPartyEmote> out = new ArrayList<>();
            out.addAll(parseBttvArray(root.optJSONArray("channelEmotes"), ThirdPartyEmote.Scope.CHANNEL));
            out.addAll(parseBttvArray(root.optJSONArray("sharedEmotes"), ThirdPartyEmote.Scope.CHANNEL));
            return out;
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static List<ThirdPartyEmote> parseBttvArray(JSONArray array, ThirdPartyEmote.Scope scope) {
        if (array == null || array.length() == 0) {
            return Collections.emptyList();
        }
        List<ThirdPartyEmote> out = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) continue;
            String id = item.optString("id", "");
            String code = item.optString("code", "");
            if (id.isEmpty() || code.isEmpty()) continue;

            String imageType = item.optString("imageType", "png");
            boolean animated = "gif".equalsIgnoreCase(imageType) || item.optBoolean("animated", false);
            boolean zeroWidth = BTTV_ZERO_WIDTH_CODES.contains(code);

            String author = null;
            JSONObject user = item.optJSONObject("user");
            if (user != null) {
                author = user.optString("displayName", user.optString("name", null));
            }
            String base = "https://cdn.betterttv.net/emote/" + id;
            String a1 = animated ? base + "/1x.gif" : null;
            String a2 = animated ? base + "/2x.gif" : null;
            String a3 = animated ? base + "/3x.gif" : null;
            String ext = animated ? ".gif" : ".png";
            String s1 = base + "/1x" + ext;
            String s2 = base + "/2x" + ext;
            String s3 = base + "/3x" + ext;

            out.add(new ThirdPartyEmote(
                    ThirdPartyEmote.Provider.BTTV,
                    scope,
                    id,
                    code,
                    animated,
                    zeroWidth,
                    author,
                    item.optInt("width", 0),
                    item.optInt("height", 0),
                    a1, a2, a3,
                    s1, s2, s3
            ));
        }
        return out;
    }

    public static List<ThirdPartyEmote> parseFfzGlobalSets(String json) {
        try {
            JSONObject root = new JSONObject(json);
            JSONArray defaultSets = root.optJSONArray("default_sets");
            JSONObject sets = root.optJSONObject("sets");
            if (sets == null) {
                return Collections.emptyList();
            }
            List<ThirdPartyEmote> out = new ArrayList<>();
            if (defaultSets != null && defaultSets.length() > 0) {
                for (int i = 0; i < defaultSets.length(); i++) {
                    String setId = String.valueOf(defaultSets.opt(i));
                    JSONObject setObj = sets.optJSONObject(setId);
                    if (setObj != null) {
                        out.addAll(parseFfzEmoticons(setObj.optJSONArray("emoticons"), ThirdPartyEmote.Scope.GLOBAL));
                    }
                }
            } else {
                Iterator<String> keys = sets.keys();
                while (keys.hasNext()) {
                    JSONObject setObj = sets.optJSONObject(keys.next());
                    if (setObj != null) {
                        out.addAll(parseFfzEmoticons(setObj.optJSONArray("emoticons"), ThirdPartyEmote.Scope.GLOBAL));
                    }
                }
            }
            return out;
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    public static List<ThirdPartyEmote> parseFfzRoom(String json) {
        try {
            JSONObject root = new JSONObject(json);
            JSONObject sets = root.optJSONObject("sets");
            if (sets == null) {
                return Collections.emptyList();
            }
            List<ThirdPartyEmote> out = new ArrayList<>();
            Iterator<String> keys = sets.keys();
            while (keys.hasNext()) {
                JSONObject setObj = sets.optJSONObject(keys.next());
                if (setObj != null) {
                    out.addAll(parseFfzEmoticons(setObj.optJSONArray("emoticons"), ThirdPartyEmote.Scope.CHANNEL));
                }
            }
            return out;
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static List<ThirdPartyEmote> parseFfzEmoticons(
            JSONArray array,
            ThirdPartyEmote.Scope scope
    ) {
        if (array == null || array.length() == 0) {
            return Collections.emptyList();
        }
        List<ThirdPartyEmote> out = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) continue;
            long idNum = item.optLong("id", -1L);
            String id = idNum > 0 ? String.valueOf(idNum) : item.optString("id", "");
            String code = item.optString("name", "");
            if (id.isEmpty() || code.isEmpty()) continue;

            JSONObject animatedMap = item.optJSONObject("animated");
            boolean animated = animatedMap != null && animatedMap.length() > 0;
            boolean modifier = item.optBoolean("modifier", false);
            int modifierFlags = item.optInt("modifier_flags", 0);
            boolean zeroWidth = modifier && ((modifierFlags & 1) != 0);

            String author = null;
            JSONObject owner = item.optJSONObject("owner");
            if (owner != null) {
                author = owner.optString("display_name", owner.optString("name", null));
            }
            JSONObject urls = item.optJSONObject("urls");
            String s1 = normalizeHttps(urls != null ? urls.optString("1", "") : "");
            String s2 = normalizeHttps(urls != null ? urls.optString("2", "") : "");
            String s3 = normalizeHttps(urls != null ? urls.optString("4", "") : "");
            if (s1.isEmpty() && s2.isEmpty() && s3.isEmpty()) {
                s1 = "https://cdn.frankerfacez.com/emote/" + id + "/1";
                s2 = "https://cdn.frankerfacez.com/emote/" + id + "/2";
                s3 = "https://cdn.frankerfacez.com/emote/" + id + "/4";
            }
            String a1 = animated ? normalizeHttps(animatedMap.optString("1", "")) : null;
            String a2 = animated ? normalizeHttps(animatedMap.optString("2", "")) : null;
            String a3 = animated ? normalizeHttps(animatedMap.optString("4", "")) : null;

            out.add(new ThirdPartyEmote(
                    ThirdPartyEmote.Provider.FFZ,
                    scope,
                    id,
                    code,
                    animated,
                    zeroWidth,
                    author,
                    item.optInt("width", 0),
                    item.optInt("height", 0),
                    emptyToNull(a1), emptyToNull(a2), emptyToNull(a3),
                    emptyToNull(s1), emptyToNull(s2), emptyToNull(s3)
            ));
        }
        return out;
    }

    private static ThirdPartyEmote reconstructFallbackEmote(String syntheticId) {
        if (!syntheticId.startsWith(ThirdPartyEmote.SYNTHETIC_PREFIX)) {
            return null;
        }
        String rest = syntheticId.substring(ThirdPartyEmote.SYNTHETIC_PREFIX.length());
        int sep = rest.indexOf('_');
        if (sep <= 0 || sep + 1 >= rest.length()) {
            return null;
        }
        ThirdPartyEmote.Provider provider = ThirdPartyEmote.Provider.fromPrefix(rest.substring(0, sep));
        String rawId = rest.substring(sep + 1);
        if (provider == null || rawId.isEmpty()) {
            return null;
        }
        switch (provider) {
            case SEVENTV: {
                String base = "https://cdn.7tv.app/emote/" + rawId;
                return new ThirdPartyEmote(provider, ThirdPartyEmote.Scope.GLOBAL, rawId, rawId,
                        true, false, null, 0, 0,
                        base + "/1x.gif", base + "/2x.gif", base + "/3x.gif",
                        base + "/1x.webp", base + "/2x.webp", base + "/3x.webp");
            }
            case BTTV: {
                String base = "https://cdn.betterttv.net/emote/" + rawId;
                return new ThirdPartyEmote(provider, ThirdPartyEmote.Scope.GLOBAL, rawId, rawId,
                        true, false, null, 0, 0,
                        base + "/1x.gif", base + "/2x.gif", base + "/3x.gif",
                        base + "/1x.png", base + "/2x.png", base + "/3x.png");
            }
            case FFZ: {
                String base = "https://cdn.frankerfacez.com/emote/" + rawId;
                return new ThirdPartyEmote(provider, ThirdPartyEmote.Scope.GLOBAL, rawId, rawId,
                        false, false, null, 0, 0,
                        null, null, null,
                        base + "/1", base + "/2", base + "/4");
            }
            default:
                return null;
        }
    }

    private static String normalizeHttps(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        if (raw.startsWith("//")) {
            return "https:" + raw;
        }
        if (raw.startsWith("http://")) {
            return "https://" + raw.substring("http://".length());
        }
        return raw;
    }

    private static String firstNonNull(String a, String b, String c) {
        if (a != null && !a.isEmpty()) return a;
        if (b != null && !b.isEmpty()) return b;
        return c;
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isEmpty()) ? null : s;
    }

    static String httpGetText(String urlString) {
        HttpResult result = httpGetTextWithStatus(urlString);
        return result.ok ? result.text : null;
    }

    private static HttpResult httpGetTextWithStatus(String urlString) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(FETCH_TIMEOUT_MS);
            conn.setReadTimeout(FETCH_TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json, */*");
            conn.setRequestProperty("Accept-Encoding", "gzip");
            conn.setRequestProperty("User-Agent", "MorpheTwitchEmotes/1.0");
            int code = conn.getResponseCode();
            if (code == 404) {
                return new HttpResult(false, true, null);
            }
            if (code < 200 || code >= 300) {
                Log.w(ThirdPartyEmoteConfig.TAG, "HTTP " + code + " fetching " + urlString);
                return new HttpResult(false, false, null);
            }
            String encoding = conn.getContentEncoding();
            try (InputStream rawIn = conn.getInputStream();
                 InputStream in = "gzip".equalsIgnoreCase(encoding)
                         ? new GZIPInputStream(rawIn)
                         : rawIn;
                 ByteArrayOutputStream out = new ByteArrayOutputStream(16384)) {
                byte[] buf = new byte[16384];
                int total = 0;
                int read;
                while ((read = in.read(buf)) != -1) {
                    total += read;
                    if (total > MAX_API_BYTES) {
                        Log.w(ThirdPartyEmoteConfig.TAG,
                                "Response exceeded " + MAX_API_BYTES + " bytes for " + urlString);
                        return new HttpResult(false, false, null);
                    }
                    out.write(buf, 0, read);
                }
                return new HttpResult(true, false, new String(out.toByteArray(), StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            Log.w(ThirdPartyEmoteConfig.TAG, "IO error fetching " + urlString + ": " + e.getMessage());
            return new HttpResult(false, false, null);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    static byte[] httpGetBytes(String urlString) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(FETCH_TIMEOUT_MS);
            conn.setReadTimeout(FETCH_TIMEOUT_MS);
            conn.setRequestProperty("Accept", "*/*");
            conn.setRequestProperty("User-Agent", "MorpheTwitchEmotes/1.0");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return null;
            }
            try (InputStream in = conn.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream(8192)) {
                byte[] buf = new byte[8192];
                int total = 0;
                int read;
                while ((read = in.read(buf)) != -1) {
                    total += read;
                    if (total > MAX_API_BYTES) {
                        return null;
                    }
                    out.write(buf, 0, read);
                }
                return out.toByteArray();
            }
        } catch (IOException ignored) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
