// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketOverlayFallback.java
// Java / Android API 26+ / Native fallback for getMomentOverlayData (Weather & Location) on re-signed APKs

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Intercepts {@code getMomentOverlayData} calls arriving on
 * {@code ReactNativeFirebaseFunctionsModule.httpsCallable} / {@code httpsCallableFromUrl}
 * and fulfills {@code weather}, {@code search_locations}, and {@code location_by_id} requests
 * using free, keyless public weather and geocoding APIs so Weather and Location overlays work
 * reliably on re-signed APKs where Play Integrity / Firebase App Check rejects requests.
 *
 * <p>Uses cached reflection against React Native's {@code Arguments}, {@code ReadableMap},
 * {@code WritableMap}, {@code WritableArray}, and {@code Promise} so the extension compiles
 * cleanly against pure {@code android.jar}.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketOverlayFallback {

    private static final String FUNCTION_NAME = "getMomentOverlayData";
    private static final String USER_AGENT = "LocketPatches/1.0 (https://github.com/RyuuseiAkira/locket-patches)";
    private static final String PLACE_ID_PREFIX = "locket_osm:";
    private static final int CONNECT_TIMEOUT_MS = 3_500;
    private static final int READ_TIMEOUT_MS = 4_500;
    private static final int MAX_HTTP_BODY_BYTES = 512 * 1024;
    private static final long WEATHER_CACHE_TTL_MS = 10L * 60L * 1000L;
    private static final long WEATHER_STALE_TTL_MS = 60L * 60L * 1000L;
    private static final int MAX_WEATHER_CACHE = 128;
    private static final int MAX_LOCATION_CACHE = 256;
    private static final long NOMINATIM_MIN_INTERVAL_MS = 1_100L;

    private static final ThreadPoolExecutor EXECUTOR = createBoundedExecutor("LocketOverlayFallback", 2, 4, 32);
    private static final ThreadPoolExecutor SEARCH_EXECUTOR = createBoundedExecutor("LocketOverlaySearch", 1, 2, 16);
    private static final AtomicInteger latestSearchSeq = new AtomicInteger(0);
    private static final Object NOMINATIM_LOCK = new Object();
    private static long lastNominatimCallMonoMs;

    private static final ConcurrentHashMap<String, CachedWeather> WEATHER_CACHE = new ConcurrentHashMap<>();
    private static final Set<String> IN_FLIGHT_WEATHER = ConcurrentHashMap.newKeySet();
    private static final Object PLACE_CACHE_LOCK = new Object();
    private static final LinkedHashMap<String, PlaceRecord> PLACE_CACHE =
            new LinkedHashMap<String, PlaceRecord>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, PlaceRecord> eldest) {
                    return size() > MAX_LOCATION_CACHE;
                }
            };

    private static final class CancellableTask implements Runnable {
        private final Runnable body;
        private final Runnable onDropped;

        CancellableTask(Runnable body, Runnable onDropped) {
            this.body = body;
            this.onDropped = onDropped;
        }

        @Override
        public void run() {
            body.run();
        }

        void drop() {
            if (onDropped != null) {
                try {
                    onDropped.run();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static ThreadPoolExecutor createBoundedExecutor(
            final String threadName,
            int corePoolSize,
            int maxPoolSize,
            int queueCapacity
    ) {
        RejectedExecutionHandler dropOldestCleanly = new RejectedExecutionHandler() {
            @Override
            public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                if (!executor.isShutdown()) {
                    Runnable dropped = executor.getQueue().poll();
                    if (dropped instanceof CancellableTask) {
                        ((CancellableTask) dropped).drop();
                    }
                    if (executor.getQueue().offer(r)) {
                        return;
                    }
                }
                if (r instanceof CancellableTask) {
                    ((CancellableTask) r).drop();
                }
            }
        };
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                30L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(queueCapacity),
                new ThreadFactory() {
                    @Override
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, threadName);
                        t.setDaemon(true);
                        return t;
                    }
                },
                dropOldestCleanly
        );
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    // Cached React Native bridge reflection handles.
    private static volatile boolean reflectionReady;
    private static Method mToHashMap;
    private static Method mCreateMap;
    private static Method mCreateArray;
    private static Method mPutString;
    private static Method mPutDouble;
    private static Method mPutInt;
    private static Method mPutBoolean;
    private static Method mPutMap;
    private static Method mPutArray;
    private static Method mPutNull;
    private static Method mPushMap;
    private static Method mResolve;
    private static Method mReject;

    // Cached expo.modules.location.records.ReverseGeocodeResponse setter handles.
    private static volatile Method mRgSetName;
    private static volatile Method mRgSetCity;
    private static volatile Method mRgSetDistrict;
    private static volatile Method mRgSetSubregion;
    private static volatile Method mRgSetRegion;
    private static volatile Method mRgSetCountry;
    private static volatile Method mRgSetStreet;
    private static volatile Method mRgSetStreetNumber;
    private static volatile Method mRgSetPostalCode;
    private static volatile Method mRgSetFormattedAddress;
    private static volatile Method mRgSetIsoCountryCode;
    private static volatile Method mRgSetTimezone;

    private LocketOverlayFallback() {
    }

    public static void clearWeatherCache() {
        WEATHER_CACHE.clear();
    }

    private static boolean isWeatherSpoofActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SPOOF_WEATHER_ENABLED);
    }

    private static boolean isLocationSpoofActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SPOOF_LOCATION_ENABLED);
    }

    /**
     * Normalizes either snake_case settings values ({@code clear}, {@code partly_cloudy},
     * {@code cloudy}, {@code rain}, {@code heavy_rain}, {@code thunderstorm}, {@code snow},
     * {@code heavy_snow}, {@code fog}) or Apple WeatherKit PascalCase codes into WeatherKit
     * {@code condition_code} strings expected by Locket's Weather sticker renderer.
     */
    public static String normalizeSpoofConditionCode(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "Clear";
        }
        String key = raw.trim().toLowerCase(Locale.US);
        if ("clear".equals(key)) {
            return "Clear";
        }
        if ("partly_cloudy".equals(key) || "partlycloudy".equals(key)) {
            return "PartlyCloudy";
        }
        if ("mostly_clear".equals(key) || "mostlyclear".equals(key)) {
            return "MostlyClear";
        }
        if ("mostly_cloudy".equals(key) || "mostlycloudy".equals(key)) {
            return "MostlyCloudy";
        }
        if ("cloudy".equals(key)) {
            return "Cloudy";
        }
        if ("drizzle".equals(key)) {
            return "Drizzle";
        }
        if ("rain".equals(key)) {
            return "Rain";
        }
        if ("heavy_rain".equals(key) || "heavyrain".equals(key)) {
            return "HeavyRain";
        }
        if ("thunderstorm".equals(key) || "thunderstorms".equals(key)) {
            return "Thunderstorms";
        }
        if ("strong_storms".equals(key) || "strongstorms".equals(key)) {
            return "StrongStorms";
        }
        if ("snow".equals(key)) {
            return "Snow";
        }
        if ("heavy_snow".equals(key) || "heavysnow".equals(key)) {
            return "HeavySnow";
        }
        if ("fog".equals(key) || "foggy".equals(key)) {
            return "Foggy";
        }
        return raw.trim();
    }

    /** Pure-JVM synthetic weather snapshot builder for Weather Spoofer (unit-tested directly). */
    static WeatherSnapshot buildSpoofedWeatherSnapshot(int tempC, String conditionCode, boolean daylight) {
        String safeCode = normalizeSpoofConditionCode(conditionCode);
        double clampedTemp = Math.max(-30, Math.min(50, tempC));
        double cloud = "Clear".equals(safeCode) ? 0.05d
                : ("PartlyCloudy".equals(safeCode) ? 0.40d : 0.88d);
        double precip = (safeCode.contains("Rain") || safeCode.contains("Storm") || safeCode.contains("Snow"))
                ? 2.5d
                : 0.0d;
        return new WeatherSnapshot(
                "Spoofer",
                formatIsoUtcNow(),
                safeCode,
                daylight,
                clampedTemp,
                clampedTemp,
                computeDewPointC(clampedTemp, 55.0d),
                cloud,
                0.55d,
                precip,
                1013.25d,
                "steady",
                daylight ? 4.0d : 0.0d,
                10000.0d,
                180.0d,
                12.0d,
                8.0d
        );
    }

    /**
     * Hooked at instruction 0 of {@code ReactNativeFirebaseFunctionsModule.httpsCallable} and
     * {@code httpsCallableFromUrl}. Returns {@code true} when this fallback handles and resolves
     * (or rejects) the React Native {@code Promise}; {@code false} to continue stock execution.
     */
    public static boolean tryHandleCallable(String nameOrUrl, Object wrapperObj, Object promiseObj) {
        if (!isTargetCallable(nameOrUrl) || wrapperObj == null || promiseObj == null) {
            return false;
        }
        if (!ensureReflection()) {
            return false;
        }
        final Map<?, ?> payload;
        try {
            Object rawMap = mToHashMap.invoke(wrapperObj);
            if (!(rawMap instanceof Map)) {
                return false;
            }
            Object inner = ((Map<?, ?>) rawMap).get("data");
            if (!(inner instanceof Map)) {
                return false;
            }
            payload = (Map<?, ?>) inner;
        } catch (Throwable t) {
            if (!LocketPatchesSettings.isPaused()) {
                LocketPatchesLogger.warn("OverlayFallback", "Failed to read callable payload: " + t.getMessage());
            }
            return false;
        }

        final boolean paused = LocketPatchesSettings.isPaused();
        final String requestType = asString(payload.get("request_type"));
        if ("music".equals(requestType)) {
            if (paused) {
                rejectPromise(promiseObj, "STOCK_FALLBACK", "Paused");
                return true;
            }
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.MUSIC_CAPTION_SPOOFER)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.MUSIC_CAPTION_SPOOFER)) {
                rejectPromise(promiseObj, "STOCK_FALLBACK", "Now Playing integration inactive");
                return true;
            }
            final String existingProvider = asString(payload.get("provider"));
            final String source = asString(payload.get("source"));
            EXECUTOR.execute(new CancellableTask(
                    () -> handleMusicRequest(existingProvider, source, promiseObj),
                    () -> rejectPromise(promiseObj, "CANCELLED", "Music request dropped due to queue pressure")
            ));
            return true;
        }
        if (paused) {
            return false;
        }

        boolean fallbackOn = LocketPatchesSettings.isApplied(LocketPatchFeature.FIX_WEATHER_LOCATION_OVERLAYS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.FIX_WEATHER_LOCATION_OVERLAYS);
        boolean weatherSpoofOn = isWeatherSpoofActive();
        boolean locationSpoofOn = isLocationSpoofActive();
        if (!fallbackOn && !weatherSpoofOn && !locationSpoofOn) {
            return false;
        }
        if ("weather".equals(requestType)) {
            if (!fallbackOn && !weatherSpoofOn) {
                return false;
            }
            final Double lat = extractNestedDouble(payload, "user_location", "latitude");
            final Double lon = extractNestedDouble(payload, "user_location", "longitude");
            if ((lat == null || lon == null) && !weatherSpoofOn) {
                return false;
            }
            final double effLat = lat != null ? lat.doubleValue() : 0.0d;
            final double effLon = lon != null ? lon.doubleValue() : 0.0d;
            EXECUTOR.execute(new CancellableTask(
                    () -> handleWeatherRequest(effLat, effLon, promiseObj),
                    () -> rejectPromise(promiseObj, "CANCELLED", "Weather request dropped due to queue pressure")
            ));
            return true;
        }
        if ("search_locations".equals(requestType)) {
            if (!fallbackOn && !locationSpoofOn) {
                return false;
            }
            final String query = asString(payload.get("query"));
            if (query == null || query.trim().isEmpty()) {
                return false;
            }
            final Double lat = extractNestedDouble(payload, "user_location", "latitude");
            final Double lon = extractNestedDouble(payload, "user_location", "longitude");
            final String language = asString(payload.get("language"));
            final int seq = latestSearchSeq.incrementAndGet();
            SEARCH_EXECUTOR.execute(new CancellableTask(
                    () -> handleSearchLocations(query.trim(), lat, lon, language, seq, promiseObj),
                    () -> rejectPromise(promiseObj, "CANCELLED", "Superseded location search")
            ));
            return true;
        }
        if ("location_by_id".equals(requestType)) {
            if (!fallbackOn && !locationSpoofOn) {
                return false;
            }
            final String id = asString(payload.get("id"));
            if (id == null || id.isEmpty()) {
                return false;
            }
            SEARCH_EXECUTOR.execute(new CancellableTask(
                    () -> handleLocationById(id, promiseObj),
                    () -> rejectPromise(promiseObj, "CANCELLED", "Location lookup dropped due to queue pressure")
            ));
            return true;
        }
        return false;
    }

    private static boolean isTargetCallable(String nameOrUrl) {
        if (nameOrUrl == null) {
            return false;
        }
        return FUNCTION_NAME.equals(nameOrUrl) || nameOrUrl.endsWith("/" + FUNCTION_NAME);
    }

    /**
     * Hooked right before {@code return-void} in {@code expo.modules.location.records.ReverseGeocodeResponse.<init>(Address)}.
     * When Location Spoofing is enabled, rewrites geocoded address fields in-place (and scrubs
     * real street/postal/ISO country/timezone fields) so Locket's live camera Location overlay pill
     * displays the custom spoofed place immediately without requiring a manual search.
     */
    public static void onReverseGeocodeResponseCreated(Object responseObj) {
        if (responseObj == null || LocketPatchesSettings.isPaused() || !isLocationSpoofActive()) {
            return;
        }
        String spoofName = LocketPatchesSettings.getExtraString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME, "Tokyo").trim();
        if (spoofName.isEmpty()) {
            return;
        }
        String spoofSub = LocketPatchesSettings.getExtraString(
                LocketOverlaySpooferDialog.PREF_SPOOF_LOC_SUBTITLE, "Shibuya, Japan").trim();
        applySpoofedReverseGeocodeFields(responseObj, spoofName, spoofSub);
    }

    static boolean applySpoofedReverseGeocodeFields(Object responseObj, String spoofName, String spoofSub) {
        if (responseObj == null || spoofName == null || spoofName.trim().isEmpty()) {
            return false;
        }
        String cleanName = spoofName.trim();
        String cleanSub = spoofSub == null ? "" : spoofSub.trim();
        String regionVal = null;
        String countryVal = null;
        if (!cleanSub.isEmpty()) {
            int comma = cleanSub.indexOf(',');
            if (comma > 0) {
                regionVal = cleanSub.substring(0, comma).trim();
                String tail = cleanSub.substring(comma + 1).trim();
                if (!tail.isEmpty()) {
                    countryVal = tail;
                }
            } else {
                regionVal = cleanSub;
            }
        }
        String formatted = cleanSub.isEmpty() ? cleanName : (cleanName + ", " + cleanSub);
        try {
            Class<?> cls = responseObj.getClass();
            Method setName = mRgSetName;
            if (setName == null || setName.getDeclaringClass() != cls) {
                setName = cls.getMethod("setName", String.class);
                mRgSetCity = cls.getMethod("setCity", String.class);
                mRgSetDistrict = cls.getMethod("setDistrict", String.class);
                mRgSetSubregion = cls.getMethod("setSubregion", String.class);
                mRgSetRegion = cls.getMethod("setRegion", String.class);
                mRgSetCountry = cls.getMethod("setCountry", String.class);
                mRgSetStreet = cls.getMethod("setStreet", String.class);
                mRgSetStreetNumber = cls.getMethod("setStreetNumber", String.class);
                mRgSetPostalCode = cls.getMethod("setPostalCode", String.class);
                mRgSetFormattedAddress = cls.getMethod("setFormattedAddress", String.class);
                mRgSetIsoCountryCode = tryFindStringSetter(cls, "setIsoCountryCode");
                mRgSetTimezone = tryFindStringSetter(cls, "setTimezone");
                mRgSetName = setName;
            }
            setName.invoke(responseObj, cleanName);
            mRgSetCity.invoke(responseObj, cleanName);
            mRgSetDistrict.invoke(responseObj, cleanName);
            // Keep subregion equal to cleanName so Locket's primary Location chip (`subregion, region`)
            // renders e.g. "Tokyo, Shibuya" or "Đà Lạt, Lâm Đồng" without duplicating the province.
            mRgSetSubregion.invoke(responseObj, cleanName);
            mRgSetRegion.invoke(responseObj, regionVal);
            mRgSetCountry.invoke(responseObj, countryVal);
            mRgSetStreet.invoke(responseObj, new Object[]{null});
            mRgSetStreetNumber.invoke(responseObj, new Object[]{null});
            mRgSetPostalCode.invoke(responseObj, new Object[]{null});
            mRgSetFormattedAddress.invoke(responseObj, formatted);
            Method setIso = mRgSetIsoCountryCode;
            if (setIso != null) {
                setIso.invoke(responseObj, new Object[]{null});
            }
            Method setTz = mRgSetTimezone;
            if (setTz != null) {
                setTz.invoke(responseObj, new Object[]{null});
            }
            LocketPatchesLogger.debug("OverlayFallback", "Spoofed reverseGeocode (len=" + cleanName.length() + ")");
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.debug("OverlayFallback", "ReverseGeocode spoof skipped: " + t.getMessage());
            return false;
        }
    }

    private static Method tryFindStringSetter(Class<?> cls, String name) {
        try {
            return cls.getMethod(name, String.class);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Live Now Playing Music (YouTube Music / Universal MediaSession + Custom Studio)
    // -------------------------------------------------------------------------

    private static void handleMusicRequest(String existingProvider, String source, Object promiseObj) {
        final boolean isRefresh = !"tap".equals(source);
        final boolean hasStockProvider = existingProvider != null && !existingProvider.trim().isEmpty();
        try {
            boolean autoSync = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.MUSIC_AUTO_SYNC_LIVE);
            Activity act = LocketPatchesEntry.getCurrentActivity();
            Context ctx = act != null ? act : LocketPatchesSettings.getAppContext();

            if (autoSync) {
                LocketLiveMusicReader.LiveTrack live = LocketLiveMusicReader.detectAndEnrichLiveTrack(ctx);
                if (live != null) {
                    Object map = buildMusicCaptionMap(
                            live.title,
                            live.artist,
                            live.coverUrl,
                            live.openUrl,
                            live.isAppleMusic,
                            live.previewUrl
                    );
                    mResolve.invoke(promiseObj, map);
                    LocketPatchesLogger.info("OverlayFallback",
                            "Resolved live Now Playing [platform=" + live.platform
                                    + ", preview=" + (live.previewUrl != null) + "]");
                    return;
                }
            }

            if (LocketMusicSpooferDialog.hasCustomTrack()) {
                resolveCustomSpoofedTrack(promiseObj);
                return;
            }

            if (hasStockProvider) {
                rejectPromise(promiseObj, "STOCK_PROVIDER", "No live session; fall back to connected provider");
                return;
            }

            if (autoSync && ctx != null && !LocketMediaListenerService.isPermissionGranted(ctx) && act != null) {
                LocketLiveMusicReader.showPermissionOrChoiceSheet(
                        act,
                        () -> rejectPromise(promiseObj, "STOCK_PICKER", "User chose stock music provider"),
                        () -> EXECUTOR.execute(new CancellableTask(
                                () -> {
                                    try {
                                        resolveCustomSpoofedTrack(promiseObj);
                                    } catch (Throwable ex) {
                                        settleMusicNoChange(promiseObj, isRefresh);
                                    }
                                },
                                () -> settleMusicNoChange(promiseObj, isRefresh)
                        )),
                        () -> settleMusicNoChange(promiseObj, isRefresh)
                );
                return;
            }

            if (ctx != null && !LocketAppLock.isLocked()) {
                final Context toastCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
                new Handler(Looper.getMainLooper()).post(() -> {
                    try {
                        Toast.makeText(
                                toastCtx,
                                "No music playing — start a song in YouTube Music / Spotify and tap again",
                                Toast.LENGTH_SHORT
                        ).show();
                    } catch (Throwable ignored) {
                    }
                });
            }
            settleMusicNoChange(promiseObj, isRefresh);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("OverlayFallback", "Music request failed: " + t.getMessage());
            rejectPromise(promiseObj, "MUSIC_ERROR", String.valueOf(t.getMessage()));
        }
    }

    private static void resolveCustomSpoofedTrack(Object promiseObj) throws Exception {
        String title = LocketMusicSpooferDialog.getTitle();
        String artist = LocketMusicSpooferDialog.getArtist();
        String cover = LocketMusicSpooferDialog.getArtUrl();
        String provider = LocketMusicSpooferDialog.getProvider();
        boolean isApple = LocketLiveMusicReader.PLATFORM_APPLE_MUSIC.equals(provider);
        String openUrl = LocketLiveMusicReader.buildPlatformSearchUrl(provider, title, artist);
        Object map = buildMusicCaptionMap(title, artist, cover, openUrl, isApple, null);
        mResolve.invoke(promiseObj, map);
        LocketPatchesLogger.info("OverlayFallback", "Resolved custom spoofed track [provider=" + provider + "]");
    }

    private static void settleMusicNoChange(Object promiseObj, boolean isRefresh) {
        if (isRefresh) {
            rejectPromise(promiseObj, "NO_CHANGE", "Keep existing music card");
        } else {
            try {
                if (mResolve != null) {
                    mResolve.invoke(promiseObj, new Object[]{null});
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static Object buildMusicCaptionMap(
            String title,
            String artist,
            String coverUrl,
            String openUrl,
            boolean isAppleMusic,
            String previewUrl
    ) throws Exception {
        Object map = mCreateMap.invoke(null);
        mPutString.invoke(map, "song_title", title);
        mPutString.invoke(map, "artist", artist);
        mPutString.invoke(map, "icon_url", coverUrl != null ? coverUrl : "");
        mPutString.invoke(map, "spotify_url", openUrl);
        if (isAppleMusic) {
            mPutString.invoke(map, "apple_music_url", openUrl);
        }
        if (previewUrl != null && !previewUrl.isEmpty()) {
            mPutString.invoke(map, "preview_url", previewUrl);
        }
        return map;
    }

    // -------------------------------------------------------------------------
    // Weather (3-tier free failover: Open-Meteo -> MET Norway -> wttr.in + SWR)
    // -------------------------------------------------------------------------

    private static void handleWeatherRequest(double lat, double lon, Object promiseObj) {
        try {
            WeatherSnapshot snapshot;
            if (isWeatherSpoofActive()) {
                int spoofTemp = LocketPatchesSettings.getOptionInt(LocketPatchOption.SPOOF_WEATHER_TEMP_C);
                String spoofCond = LocketPatchesSettings.getOptionString(LocketPatchOption.SPOOF_WEATHER_CONDITION);
                boolean spoofDay = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SPOOF_WEATHER_DAYLIGHT);
                snapshot = buildSpoofedWeatherSnapshot(spoofTemp, spoofCond, spoofDay);
            } else {
                final String cacheKey = Math.round(lat * 100.0d) + "," + Math.round(lon * 100.0d);
                long now = System.currentTimeMillis();
                CachedWeather cached = WEATHER_CACHE.get(cacheKey);
                if (cached != null && (now - cached.fetchedAtMs) < WEATHER_CACHE_TTL_MS) {
                    snapshot = cached.snapshot;
                } else if (cached != null && (now - cached.fetchedAtMs) < WEATHER_STALE_TTL_MS) {
                    // Instant stale-while-revalidate (<1 ms) with per-key in-flight deduplication.
                    snapshot = cached.snapshot;
                    if (IN_FLIGHT_WEATHER.add(cacheKey)) {
                        EXECUTOR.execute(new CancellableTask(
                                () -> {
                                    try {
                                        WeatherSnapshot fresh = fetchWeatherWithFailover(lat, lon);
                                        if (fresh != null) {
                                            long ts = System.currentTimeMillis();
                                            evictWeatherCacheIfNeeded(ts);
                                            WEATHER_CACHE.put(cacheKey, new CachedWeather(fresh, ts));
                                        }
                                    } finally {
                                        IN_FLIGHT_WEATHER.remove(cacheKey);
                                    }
                                },
                                () -> IN_FLIGHT_WEATHER.remove(cacheKey)
                        ));
                    }
                } else {
                    snapshot = fetchWeatherWithFailover(lat, lon);
                    if (snapshot == null) {
                        rejectPromise(promiseObj, "UNAVAILABLE", "All weather fallback providers failed");
                        return;
                    }
                    evictWeatherCacheIfNeeded(now);
                    WEATHER_CACHE.put(cacheKey, new CachedWeather(snapshot, now));
                }
            }
            Object rnResponse = buildWeatherResponse(snapshot);
            mResolve.invoke(promiseObj, rnResponse);
            LocketPatchesLogger.info(
                    "OverlayFallback",
                    String.format(
                            Locale.US,
                            "Weather OK via %s: %.1fC %s daylight=%b cloud=%.2f",
                            snapshot.provider,
                            snapshot.temperatureC,
                            snapshot.conditionCode,
                            snapshot.daylight,
                            snapshot.cloudCover
                    )
            );
        } catch (Throwable t) {
            LocketPatchesLogger.warn("OverlayFallback", "Weather fallback error: " + t.getMessage());
            rejectPromise(promiseObj, "INTERNAL", "Weather fallback error: " + t.getMessage());
        }
    }

    private static void evictWeatherCacheIfNeeded(long nowMs) {
        if (WEATHER_CACHE.size() < MAX_WEATHER_CACHE) {
            return;
        }
        for (Map.Entry<String, CachedWeather> entry : WEATHER_CACHE.entrySet()) {
            CachedWeather cw = entry.getValue();
            if (cw == null || (nowMs - cw.fetchedAtMs) >= WEATHER_STALE_TTL_MS) {
                WEATHER_CACHE.remove(entry.getKey());
            }
        }
        while (WEATHER_CACHE.size() >= MAX_WEATHER_CACHE) {
            String oldestKey = null;
            long oldestTs = Long.MAX_VALUE;
            for (Map.Entry<String, CachedWeather> entry : WEATHER_CACHE.entrySet()) {
                CachedWeather cw = entry.getValue();
                long ts = cw != null ? cw.fetchedAtMs : 0L;
                if (ts < oldestTs) {
                    oldestTs = ts;
                    oldestKey = entry.getKey();
                }
            }
            if (oldestKey == null) {
                WEATHER_CACHE.clear();
                break;
            }
            WEATHER_CACHE.remove(oldestKey);
        }
    }

    private static WeatherSnapshot fetchWeatherWithFailover(double lat, double lon) {
        // Open-Meteo has the lowest SEA/global latency; failover cleanly to MET Norway then wttr.in.
        WeatherSnapshot snap = tryFetchOpenMeteo(lat, lon);
        if (snap != null) {
            return snap;
        }
        snap = tryFetchMetNorway(lat, lon);
        if (snap != null) {
            return snap;
        }
        return tryFetchWttrIn(lat, lon);
    }

    private static WeatherSnapshot tryFetchMetNorway(double lat, double lon) {
        try {
            String url = String.format(
                    Locale.US,
                    "https://api.met.no/weatherapi/locationforecast/2.0/compact?lat=%.2f&lon=%.2f",
                    lat,
                    lon
            );
            String body = httpGet(url);
            if (body == null) {
                return null;
            }
            JSONObject root = new JSONObject(body);
            JSONArray series = root.getJSONObject("properties").getJSONArray("timeseries");
            if (series.length() == 0) {
                return null;
            }

            long targetMs = System.currentTimeMillis() + 30L * 60L * 1000L;
            JSONObject best = series.getJSONObject(0);
            for (int i = 0; i < series.length() && i < 6; i++) {
                JSONObject item = series.getJSONObject(i);
                long ts = parseIsoUtcMillis(item.optString("time", ""));
                if (ts > 0L && ts <= targetMs) {
                    best = item;
                } else if (ts > targetMs) {
                    break;
                }
            }

            String asOf = best.optString("time", formatIsoUtcNow());
            JSONObject data = best.getJSONObject("data");
            JSONObject instant = data.getJSONObject("instant").getJSONObject("details");

            double tempC = instant.getDouble("air_temperature");
            double cloudPct = instant.optDouble("cloud_area_fraction", 50.0d);
            double cloudCover = clamp01(cloudPct / 100.0d);
            double rhPct = instant.optDouble("relative_humidity", 60.0d);
            double humidity = clamp01(rhPct / 100.0d);
            double pressure = instant.optDouble("air_pressure_at_sea_level", 1013.25d);
            double windDir = instant.optDouble("wind_from_direction", 0.0d);
            double windSpeedKmh = instant.optDouble("wind_speed", 0.0d) * 3.6d;

            String symbol = "";
            double precip = 0.0d;
            JSONObject next1h = data.optJSONObject("next_1_hours");
            if (next1h != null) {
                JSONObject summary = next1h.optJSONObject("summary");
                if (summary != null) {
                    symbol = summary.optString("symbol_code", "");
                }
                JSONObject details = next1h.optJSONObject("details");
                if (details != null) {
                    precip = details.optDouble("precipitation_amount", 0.0d);
                }
            }
            if (symbol.isEmpty()) {
                JSONObject next6h = data.optJSONObject("next_6_hours");
                if (next6h != null) {
                    JSONObject summary = next6h.optJSONObject("summary");
                    if (summary != null) {
                        symbol = summary.optString("symbol_code", "");
                    }
                }
            }

            boolean daylight;
            if (symbol.endsWith("_day")) {
                daylight = true;
            } else if (symbol.endsWith("_night")) {
                daylight = false;
            } else {
                daylight = isDaylightHeuristic(lon, System.currentTimeMillis());
            }

            String conditionCode = mapMetNoSymbol(symbol, cloudCover);
            double dewPoint = computeDewPointC(tempC, rhPct);

            return new WeatherSnapshot(
                    "MET.no",
                    asOf,
                    conditionCode,
                    daylight,
                    tempC,
                    tempC,
                    dewPoint,
                    cloudCover,
                    humidity,
                    precip,
                    pressure,
                    "steady",
                    daylight ? 3.0d : 0.0d,
                    10000.0d,
                    windDir,
                    windSpeedKmh * 1.25d,
                    windSpeedKmh
            );
        } catch (Throwable t) {
            LocketPatchesLogger.debug("OverlayFallback", "MET.no failed: " + t.getMessage());
            return null;
        }
    }

    private static WeatherSnapshot tryFetchWttrIn(double lat, double lon) {
        try {
            String url = String.format(Locale.US, "https://wttr.in/%.2f,%.2f?format=j1", lat, lon);
            String body = httpGet(url);
            if (body == null) {
                return null;
            }
            JSONObject root = new JSONObject(body);
            JSONArray ccArr = root.getJSONArray("current_condition");
            if (ccArr.length() == 0) {
                return null;
            }
            JSONObject cc = ccArr.getJSONObject(0);
            double tempC = parseDoubleSafe(cc.optString("temp_C", ""), Double.NaN);
            if (Double.isNaN(tempC)) {
                return null;
            }
            double feelsC = parseDoubleSafe(cc.optString("FeelsLikeC", ""), tempC);
            double cloudPct = parseDoubleSafe(cc.optString("cloudcover", ""), 50.0d);
            double cloudCover = clamp01(cloudPct / 100.0d);
            double rhPct = parseDoubleSafe(cc.optString("humidity", ""), 60.0d);
            double humidity = clamp01(rhPct / 100.0d);
            double pressure = parseDoubleSafe(cc.optString("pressure", ""), 1013.25d);
            double precip = parseDoubleSafe(cc.optString("precipMM", ""), 0.0d);
            double uv = parseDoubleSafe(cc.optString("uvIndex", ""), 0.0d);
            double visMeters = parseDoubleSafe(cc.optString("visibility", ""), 10.0d) * 1000.0d;
            double windDir = parseDoubleSafe(cc.optString("winddirDegree", ""), 0.0d);
            double windSpeed = parseDoubleSafe(cc.optString("windspeedKmph", ""), 0.0d);
            int wwoCode = (int) parseDoubleSafe(cc.optString("weatherCode", ""), 113.0d);

            boolean daylight = isDaylightHeuristic(lon, System.currentTimeMillis());
            String conditionCode = mapWwoCode(wwoCode, cloudCover);
            double dewPoint = computeDewPointC(tempC, rhPct);

            return new WeatherSnapshot(
                    "wttr.in",
                    formatIsoUtcNow(),
                    conditionCode,
                    daylight,
                    tempC,
                    feelsC,
                    dewPoint,
                    cloudCover,
                    humidity,
                    precip,
                    pressure,
                    "steady",
                    uv,
                    visMeters,
                    windDir,
                    windSpeed * 1.25d,
                    windSpeed
            );
        } catch (Throwable t) {
            LocketPatchesLogger.debug("OverlayFallback", "wttr.in failed: " + t.getMessage());
            return null;
        }
    }

    private static WeatherSnapshot tryFetchOpenMeteo(double lat, double lon) {
        try {
            String url = String.format(
                    Locale.US,
                    "https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f"
                            + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,"
                            + "is_day,precipitation,weather_code,cloud_cover,surface_pressure,"
                            + "wind_speed_10m,wind_direction_10m,wind_gusts_10m&timezone=GMT",
                    lat,
                    lon
            );
            String body = httpGet(url);
            if (body == null) {
                return null;
            }
            JSONObject root = new JSONObject(body);
            JSONObject cur = root.getJSONObject("current");
            double tempC = cur.getDouble("temperature_2m");
            double feelsC = cur.optDouble("apparent_temperature", tempC);
            double rhPct = cur.optDouble("relative_humidity_2m", 60.0d);
            double cloudPct = cur.optDouble("cloud_cover", 50.0d);
            double cloudCover = clamp01(cloudPct / 100.0d);
            boolean daylight = cur.optInt("is_day", 1) == 1;
            int wmoCode = cur.optInt("weather_code", 0);
            double precip = cur.optDouble("precipitation", 0.0d);
            double pressure = cur.optDouble("surface_pressure", 1013.25d);
            double windSpeed = cur.optDouble("wind_speed_10m", 0.0d);
            double windDir = cur.optDouble("wind_direction_10m", 0.0d);
            double windGust = cur.optDouble("wind_gusts_10m", windSpeed);

            return new WeatherSnapshot(
                    "Open-Meteo",
                    formatIsoUtcNow(),
                    mapWmoCode(wmoCode, cloudCover),
                    daylight,
                    tempC,
                    feelsC,
                    computeDewPointC(tempC, rhPct),
                    cloudCover,
                    clamp01(rhPct / 100.0d),
                    precip,
                    pressure,
                    "steady",
                    daylight ? 3.0d : 0.0d,
                    10000.0d,
                    windDir,
                    windGust,
                    windSpeed
            );
        } catch (Throwable t) {
            LocketPatchesLogger.debug("OverlayFallback", "Open-Meteo failed: " + t.getMessage());
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Location search (2-tier free failover: OSM Photon -> OSM Nominatim)
    // -------------------------------------------------------------------------

    private static void handleSearchLocations(
            String query,
            Double lat,
            Double lon,
            String language,
            int seq,
            Object promiseObj
    ) {
        try {
            List<PlaceRecord> places = new ArrayList<>();
            boolean spoofingLocation = isLocationSpoofActive();
            if (spoofingLocation) {
                String spoofName = LocketPatchesSettings
                        .getExtraString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME, "")
                        .trim();
                String spoofSub = LocketPatchesSettings
                        .getExtraString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_SUBTITLE, "")
                        .trim();
                if (spoofName.isEmpty()) {
                    spoofName = "Tokyo";
                    if (spoofSub.isEmpty()) {
                        spoofSub = "Shibuya, Japan";
                    }
                }
                double sLat = 35.6762d;
                double sLon = 139.6503d;
                PlaceRecord custom = new PlaceRecord(
                        buildPlaceId(sLat, sLon, spoofName),
                        sLat,
                        sLon,
                        spoofName,
                        spoofSub.isEmpty() ? null : spoofSub
                );
                places.add(custom);
            }
            if (seq != latestSearchSeq.get()) {
                rejectPromise(promiseObj, "CANCELLED", "Superseded location search");
                return;
            }
            Double searchLat = spoofingLocation ? null : lat;
            Double searchLon = spoofingLocation ? null : lon;
            List<PlaceRecord> realPlaces = trySearchPhoton(query, searchLat, searchLon);
            if ((realPlaces == null || realPlaces.isEmpty()) && seq == latestSearchSeq.get()) {
                realPlaces = trySearchNominatimRateLimited(query, language, seq);
            }
            if (realPlaces != null) {
                places.addAll(realPlaces);
            }
            synchronized (PLACE_CACHE_LOCK) {
                for (PlaceRecord place : places) {
                    PLACE_CACHE.put(place.id, place);
                }
            }
            Object rnResponse = buildLocationsSearchResponse(places);
            mResolve.invoke(promiseObj, rnResponse);
            LocketPatchesLogger.info("OverlayFallback",
                    "Location search OK (len=" + (query == null ? 0 : query.length()) + "): " + places.size() + " hits");
        } catch (Throwable t) {
            LocketPatchesLogger.warn("OverlayFallback", "Location search error: " + t.getMessage());
            rejectPromise(promiseObj, "INTERNAL", "Location search fallback error: " + t.getMessage());
        }
    }

    private static void handleLocationById(String id, Object promiseObj) {
        try {
            PlaceRecord place;
            synchronized (PLACE_CACHE_LOCK) {
                place = PLACE_CACHE.get(id);
            }
            if (place == null) {
                place = parseFallbackPlaceId(id);
            }
            if (place == null) {
                rejectPromise(promiseObj, "NOT_FOUND", "Cached location not found: " + id);
                return;
            }
            Object rnResponse = buildLocationByIdResponse(place);
            mResolve.invoke(promiseObj, rnResponse);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("OverlayFallback", "Location-by-id error: " + t.getMessage());
            rejectPromise(promiseObj, "INTERNAL", "Location lookup error: " + t.getMessage());
        }
    }

    private static List<PlaceRecord> trySearchPhoton(String query, Double lat, Double lon) {
        try {
            StringBuilder url = new StringBuilder("https://photon.komoot.io/api/?q=");
            url.append(URLEncoder.encode(query, "UTF-8")).append("&limit=10");
            if (lat != null && lon != null) {
                url.append(String.format(Locale.US, "&lat=%.2f&lon=%.2f", lat, lon));
            }
            String body = httpGet(url.toString());
            if (body == null) {
                return null;
            }
            JSONObject root = new JSONObject(body);
            JSONArray features = root.optJSONArray("features");
            if (features == null) {
                return null;
            }
            List<PlaceRecord> results = new ArrayList<>();
            for (int i = 0; i < features.length(); i++) {
                JSONObject feat = features.optJSONObject(i);
                if (feat == null) {
                    continue;
                }
                JSONObject props = feat.optJSONObject("properties");
                JSONObject geom = feat.optJSONObject("geometry");
                if (props == null || geom == null) {
                    continue;
                }
                JSONArray coords = geom.optJSONArray("coordinates");
                if (coords == null || coords.length() < 2) {
                    continue;
                }
                double pLon = coords.optDouble(0, 0.0d);
                double pLat = coords.optDouble(1, 0.0d);
                String name = firstNonEmpty(
                        props.optString("name", ""),
                        props.optString("street", ""),
                        props.optString("city", ""),
                        props.optString("state", "")
                );
                if (name.isEmpty()) {
                    continue;
                }
                String subtitle = joinNonEmpty(
                        ", ",
                        props.optString("district", ""),
                        props.optString("city", ""),
                        props.optString("state", ""),
                        props.optString("country", "")
                );
                if (subtitle.equals(name)) {
                    subtitle = props.optString("country", "");
                }
                String id = buildPlaceId(pLat, pLon, name);
                results.add(new PlaceRecord(id, pLat, pLon, name, subtitle.isEmpty() ? null : subtitle));
            }
            return results;
        } catch (Throwable t) {
            LocketPatchesLogger.debug("OverlayFallback", "Photon failed: " + t.getMessage());
            return null;
        }
    }

    private static List<PlaceRecord> trySearchNominatimRateLimited(String query, String language, int seq) {
        synchronized (NOMINATIM_LOCK) {
            if (seq != latestSearchSeq.get()) {
                return null;
            }
            long nowMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime());
            if (lastNominatimCallMonoMs != 0L) {
                long waitMs = NOMINATIM_MIN_INTERVAL_MS - (nowMs - lastNominatimCallMonoMs);
                if (waitMs > 0L) {
                    try {
                        Thread.sleep(waitMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return null;
                    }
                }
            }
            if (seq != latestSearchSeq.get()) {
                return null;
            }
            lastNominatimCallMonoMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime());
            return trySearchNominatim(query, language);
        }
    }

    private static List<PlaceRecord> trySearchNominatim(String query, String language) {
        try {
            StringBuilder url = new StringBuilder("https://nominatim.openstreetmap.org/search?q=");
            url.append(URLEncoder.encode(query, "UTF-8")).append("&format=jsonv2&limit=10");
            if (language != null && !language.isEmpty()) {
                url.append("&accept-language=").append(URLEncoder.encode(language, "UTF-8"));
            }
            String body = httpGet(url.toString());
            if (body == null) {
                return null;
            }
            JSONArray arr = new JSONArray(body);
            List<PlaceRecord> results = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject item = arr.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                double pLat = parseDoubleSafe(item.optString("lat", ""), Double.NaN);
                double pLon = parseDoubleSafe(item.optString("lon", ""), Double.NaN);
                if (Double.isNaN(pLat) || Double.isNaN(pLon)) {
                    continue;
                }
                String name = firstNonEmpty(item.optString("name", ""), item.optString("display_name", ""));
                if (name.isEmpty()) {
                    continue;
                }
                String display = item.optString("display_name", "");
                String subtitle = display.startsWith(name + ", ")
                        ? display.substring(name.length() + 2)
                        : (display.equals(name) ? null : display);
                String id = buildPlaceId(pLat, pLon, name);
                results.add(new PlaceRecord(id, pLat, pLon, name, subtitle));
            }
            return results;
        } catch (Throwable t) {
            LocketPatchesLogger.debug("OverlayFallback", "Nominatim failed: " + t.getMessage());
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Condition code mappers (tested directly by unit tests)
    // -------------------------------------------------------------------------

    /** Maps a MET Norway {@code symbol_code} into an Apple WeatherKit {@code condition_code}. */
    public static String mapMetNoSymbol(String symbolCode, double cloudCover) {
        if (symbolCode == null || symbolCode.isEmpty()) {
            return conditionFromCloudCover(cloudCover);
        }
        String base = symbolCode.toLowerCase(Locale.US);
        int underscore = base.indexOf('_');
        if (underscore > 0) {
            base = base.substring(0, underscore);
        }
        if (base.contains("thunder")) {
            return base.contains("heavy") ? "StrongStorms" : "Thunderstorms";
        }
        if (base.contains("sleet")) {
            return "Sleet";
        }
        if (base.contains("heavysnow")) {
            return "HeavySnow";
        }
        if (base.contains("lightsnow")) {
            return "Flurries";
        }
        if (base.contains("snow")) {
            return "Snow";
        }
        if (base.contains("heavyrain")) {
            return "HeavyRain";
        }
        if (base.contains("lightrain")) {
            return "Drizzle";
        }
        if (base.contains("rain")) {
            return "Rain";
        }
        if ("fog".equals(base)) {
            return "Foggy";
        }
        if ("clearsky".equals(base)) {
            return "Clear";
        }
        if ("fair".equals(base)) {
            return "MostlyClear";
        }
        if ("partlycloudy".equals(base)) {
            return cloudCover >= 0.65d ? "MostlyCloudy" : "PartlyCloudy";
        }
        if ("cloudy".equals(base)) {
            return "Cloudy";
        }
        return conditionFromCloudCover(cloudCover);
    }

    /** Maps a WorldWeatherOnline ({@code wttr.in}) numeric code into an Apple WeatherKit {@code condition_code}. */
    public static String mapWwoCode(int wwoCode, double cloudCover) {
        switch (wwoCode) {
            case 113:
                return "Clear";
            case 116:
                return cloudCover >= 0.65d ? "MostlyCloudy" : "PartlyCloudy";
            case 119:
            case 122:
                return "Cloudy";
            case 143:
            case 248:
            case 260:
                return "Foggy";
            case 176:
            case 263:
            case 266:
            case 293:
            case 296:
            case 353:
                return "Drizzle";
            case 185:
            case 281:
            case 284:
                return "FreezingDrizzle";
            case 311:
            case 314:
                return "FreezingRain";
            case 299:
            case 302:
            case 356:
                return "Rain";
            case 305:
            case 308:
            case 359:
                return "HeavyRain";
            case 200:
            case 386:
            case 389:
            case 392:
            case 395:
                return "Thunderstorms";
            case 182:
            case 317:
            case 320:
            case 362:
            case 365:
                return "Sleet";
            case 350:
            case 374:
            case 377:
                return "Hail";
            case 179:
            case 323:
            case 326:
            case 368:
                return "Flurries";
            case 329:
            case 332:
            case 371:
                return "Snow";
            case 227:
            case 230:
            case 335:
            case 338:
                return "HeavySnow";
            default:
                return conditionFromCloudCover(cloudCover);
        }
    }

    /** Maps a WMO weather interpretation code (Open-Meteo) into an Apple WeatherKit {@code condition_code}. */
    public static String mapWmoCode(int wmoCode, double cloudCover) {
        switch (wmoCode) {
            case 0:
                return "Clear";
            case 1:
                return "MostlyClear";
            case 2:
                return "PartlyCloudy";
            case 3:
                return cloudCover >= 0.85d ? "Cloudy" : "MostlyCloudy";
            case 45:
            case 48:
                return "Foggy";
            case 51:
            case 53:
            case 55:
                return "Drizzle";
            case 56:
            case 57:
                return "FreezingDrizzle";
            case 61:
            case 63:
            case 80:
            case 81:
                return "Rain";
            case 65:
            case 82:
                return "HeavyRain";
            case 66:
            case 67:
                return "FreezingRain";
            case 71:
            case 85:
                return "Flurries";
            case 73:
            case 77:
                return "Snow";
            case 75:
            case 86:
                return "HeavySnow";
            case 95:
                return "Thunderstorms";
            case 96:
            case 99:
                return "StrongStorms";
            default:
                return conditionFromCloudCover(cloudCover);
        }
    }

    /** Approximates dew point (degrees Celsius) using the Magnus formula. */
    public static double computeDewPointC(double tempC, double rhPct) {
        double rh = Math.max(1.0d, Math.min(100.0d, rhPct));
        double alpha = Math.log(rh / 100.0d) + (17.625d * tempC) / (243.04d + tempC);
        return (243.04d * alpha) / (17.625d - alpha);
    }

    /** Solar-hour fallback heuristic (06:00..18:00 local solar time). */
    public static boolean isDaylightHeuristic(double lon, long utcMillis) {
        double utcHours = ((utcMillis % 86_400_000L) / 3_600_000.0d);
        double solarHour = (utcHours + (lon / 15.0d) + 24.0d) % 24.0d;
        return solarHour >= 6.0d && solarHour < 18.0d;
    }

    private static String conditionFromCloudCover(double cloudCover) {
        if (cloudCover < 0.15d) {
            return "Clear";
        }
        if (cloudCover < 0.35d) {
            return "MostlyClear";
        }
        if (cloudCover < 0.65d) {
            return "PartlyCloudy";
        }
        if (cloudCover < 0.85d) {
            return "MostlyCloudy";
        }
        return "Cloudy";
    }

    // -------------------------------------------------------------------------
    // React Native WritableMap / WritableArray builders
    // -------------------------------------------------------------------------

    private static Object buildWeatherResponse(WeatherSnapshot s) throws Exception {
        Object weather = mCreateMap.invoke(null);
        mPutString.invoke(weather, "as_of", s.asOf);
        mPutDouble.invoke(weather, "cloud_cover", s.cloudCover);
        mPutDouble.invoke(weather, "cloud_cover_low_alt_pct", s.cloudCover);
        mPutDouble.invoke(weather, "cloud_cover_mid_alt_pct", s.cloudCover);
        mPutDouble.invoke(weather, "cloud_cover_high_alt_pct", s.cloudCover);
        mPutString.invoke(weather, "condition_code", s.conditionCode);
        mPutBoolean.invoke(weather, "daylight", s.daylight);
        mPutDouble.invoke(weather, "humidity", s.humidity);
        mPutDouble.invoke(weather, "precipitation_intensity", s.precipitationIntensity);
        mPutDouble.invoke(weather, "pressure", s.pressure);
        mPutString.invoke(weather, "pressure_trend", s.pressureTrend);
        mPutDouble.invoke(weather, "temperature", s.temperatureC);
        mPutDouble.invoke(weather, "temperature_apparent", s.temperatureApparentC);
        mPutDouble.invoke(weather, "temperature_dew_point", s.temperatureDewPointC);
        mPutDouble.invoke(weather, "uv_index", s.uvIndex);
        mPutDouble.invoke(weather, "visibility", s.visibility);
        mPutDouble.invoke(weather, "wind_direction", s.windDirection);
        mPutDouble.invoke(weather, "wind_gust", s.windGust);
        mPutDouble.invoke(weather, "wind_speed", s.windSpeed);

        Object innerData = mCreateMap.invoke(null);
        mPutString.invoke(innerData, "type", "weather");
        mPutMap.invoke(innerData, "weather", weather);

        return wrapCallableResponse(innerData);
    }

    private static Object buildLocationsSearchResponse(List<PlaceRecord> places) throws Exception {
        Object arr = mCreateArray.invoke(null);
        for (PlaceRecord place : places) {
            Object item = mCreateMap.invoke(null);
            mPutString.invoke(item, "id", place.id);
            mPutString.invoke(item, "name", place.name);
            if (place.subtitle != null && !place.subtitle.isEmpty()) {
                mPutString.invoke(item, "subtitle", place.subtitle);
            }
            mPutNull.invoke(item, "poi_category");
            mPushMap.invoke(arr, item);
        }

        Object innerData = mCreateMap.invoke(null);
        mPutString.invoke(innerData, "type", "locations");
        mPutArray.invoke(innerData, "locations", arr);

        return wrapCallableResponse(innerData);
    }

    private static Object buildLocationByIdResponse(PlaceRecord place) throws Exception {
        Object loc = mCreateMap.invoke(null);
        mPutString.invoke(loc, "id", place.id);
        mPutDouble.invoke(loc, "latitude", place.latitude);
        mPutDouble.invoke(loc, "longitude", place.longitude);
        mPutString.invoke(loc, "name", place.name);
        if (place.subtitle != null && !place.subtitle.isEmpty()) {
            mPutString.invoke(loc, "subtitle", place.subtitle);
        }
        mPutNull.invoke(loc, "poi_category");

        Object innerData = mCreateMap.invoke(null);
        mPutString.invoke(innerData, "type", "location");
        mPutMap.invoke(innerData, "location", loc);

        return wrapCallableResponse(innerData);
    }

    private static Object wrapCallableResponse(Object innerData) throws Exception {
        Object outerData = mCreateMap.invoke(null);
        mPutInt.invoke(outerData, "status", 200);
        mPutMap.invoke(outerData, "data", innerData);

        Object root = mCreateMap.invoke(null);
        mPutMap.invoke(root, "data", outerData);
        return root;
    }

    private static void rejectPromise(Object promiseObj, String code, String message) {
        try {
            if (mReject != null) {
                mReject.invoke(promiseObj, code, message);
            }
        } catch (Throwable ignored) {
            // Best-effort promise rejection.
        }
    }

    // -------------------------------------------------------------------------
    // HTTP, reflection & parsing utilities
    // -------------------------------------------------------------------------

    private static String httpGet(String urlStr) throws Exception {
        if (urlStr == null || !urlStr.startsWith("https://")) {
            return null;
        }
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setRequestProperty("Accept", "application/json");
            int status = conn.getResponseCode();
            if (status < 200 || status >= 300) {
                return null;
            }
            long contentLength = conn.getContentLengthLong();
            if (contentLength > (long) MAX_HTTP_BODY_BYTES) {
                LocketPatchesLogger.warn("OverlayFallback", "HTTP response Content-Length exceeded 512KB cap");
                return null;
            }
            InputStream stream = conn.getInputStream();
            if (stream == null) {
                return null;
            }
            try (InputStream in = stream) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream(2048);
                byte[] buf = new byte[8192];
                int total = 0;
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (n == 0) {
                        continue;
                    }
                    total += n;
                    if (total > MAX_HTTP_BODY_BYTES) {
                        LocketPatchesLogger.warn("OverlayFallback", "HTTP response exceeded 512KB byte cap");
                        return null;
                    }
                    baos.write(buf, 0, n);
                }
                return new String(baos.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static boolean ensureReflection() {
        if (reflectionReady) {
            return true;
        }
        synchronized (LocketOverlayFallback.class) {
            if (reflectionReady) {
                return true;
            }
            try {
                Class<?> cArguments = Class.forName("com.facebook.react.bridge.Arguments");
                Class<?> cReadableMap = Class.forName("com.facebook.react.bridge.ReadableMap");
                Class<?> cReadableArray = Class.forName("com.facebook.react.bridge.ReadableArray");
                Class<?> cWritableMap = Class.forName("com.facebook.react.bridge.WritableMap");
                Class<?> cWritableArray = Class.forName("com.facebook.react.bridge.WritableArray");
                Class<?> cPromise = Class.forName("com.facebook.react.bridge.Promise");

                mToHashMap = cReadableMap.getMethod("toHashMap");
                mCreateMap = cArguments.getMethod("createMap");
                mCreateArray = cArguments.getMethod("createArray");
                mPutString = cWritableMap.getMethod("putString", String.class, String.class);
                mPutDouble = cWritableMap.getMethod("putDouble", String.class, double.class);
                mPutInt = cWritableMap.getMethod("putInt", String.class, int.class);
                mPutBoolean = cWritableMap.getMethod("putBoolean", String.class, boolean.class);
                mPutMap = cWritableMap.getMethod("putMap", String.class, cReadableMap);
                mPutArray = cWritableMap.getMethod("putArray", String.class, cReadableArray);
                mPutNull = cWritableMap.getMethod("putNull", String.class);
                mPushMap = cWritableArray.getMethod("pushMap", cReadableMap);
                mResolve = cPromise.getMethod("resolve", Object.class);
                mReject = cPromise.getMethod("reject", String.class, String.class);
                reflectionReady = true;
                return true;
            } catch (Throwable t) {
                LocketPatchesLogger.warn("OverlayFallback", "RN bridge reflection init failed: " + t.getMessage());
                return false;
            }
        }
    }

    private static String asString(Object value) {
        return value instanceof String ? (String) value : null;
    }

    private static Double extractNestedDouble(Map<?, ?> root, String mapKey, String numKey) {
        Object sub = root.get(mapKey);
        if (!(sub instanceof Map)) {
            return null;
        }
        Object num = ((Map<?, ?>) sub).get(numKey);
        if (num instanceof Number) {
            return ((Number) num).doubleValue();
        }
        return null;
    }

    private static double parseDoubleSafe(String raw, double fallback) {
        if (raw == null || raw.isEmpty()) {
            return fallback;
        }
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static double clamp01(double value) {
        return Math.max(0.0d, Math.min(1.0d, value));
    }

    static long parseIsoUtcMillis(String iso) {
        if (iso == null || iso.isEmpty()) {
            return 0L;
        }
        String trimmed = iso.trim();
        try {
            return Instant.parse(trimmed).toEpochMilli();
        } catch (Throwable ignored) {
        }
        try {
            return OffsetDateTime.parse(trimmed).toInstant().toEpochMilli();
        } catch (Throwable ignored) {
        }
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date parsed = fmt.parse(trimmed);
            return parsed != null ? parsed.getTime() : 0L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static String formatIsoUtcNow() {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        return fmt.format(new Date());
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return "";
    }

    private static String joinNonEmpty(String sep, String... values) {
        StringBuilder sb = new StringBuilder();
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                if (sb.length() > 0) {
                    sb.append(sep);
                }
                sb.append(v.trim());
            }
        }
        return sb.toString();
    }

    private static String buildPlaceId(double lat, double lon, String name) {
        return String.format(Locale.US, "%s%.5f,%.5f:%s", PLACE_ID_PREFIX, lat, lon, name);
    }

    private static PlaceRecord parseFallbackPlaceId(String id) {
        if (id == null || !id.startsWith(PLACE_ID_PREFIX)) {
            return null;
        }
        String rest = id.substring(PLACE_ID_PREFIX.length());
        int colon = rest.indexOf(':');
        if (colon <= 0) {
            return null;
        }
        String coords = rest.substring(0, colon);
        String name = rest.substring(colon + 1);
        int comma = coords.indexOf(',');
        if (comma <= 0 || name.isEmpty()) {
            return null;
        }
        double lat = parseDoubleSafe(coords.substring(0, comma), Double.NaN);
        double lon = parseDoubleSafe(coords.substring(comma + 1), Double.NaN);
        if (Double.isNaN(lat) || Double.isNaN(lon)) {
            return null;
        }
        return new PlaceRecord(id, lat, lon, name, null);
    }

    private static final class CachedWeather {
        final WeatherSnapshot snapshot;
        final long fetchedAtMs;

        CachedWeather(WeatherSnapshot snapshot, long fetchedAtMs) {
            this.snapshot = snapshot;
            this.fetchedAtMs = fetchedAtMs;
        }
    }

    static final class WeatherSnapshot {
        final String provider;
        final String asOf;
        final String conditionCode;
        final boolean daylight;
        final double temperatureC;
        final double temperatureApparentC;
        final double temperatureDewPointC;
        final double cloudCover;
        final double humidity;
        final double precipitationIntensity;
        final double pressure;
        final String pressureTrend;
        final double uvIndex;
        final double visibility;
        final double windDirection;
        final double windGust;
        final double windSpeed;

        WeatherSnapshot(
                String provider,
                String asOf,
                String conditionCode,
                boolean daylight,
                double temperatureC,
                double temperatureApparentC,
                double temperatureDewPointC,
                double cloudCover,
                double humidity,
                double precipitationIntensity,
                double pressure,
                String pressureTrend,
                double uvIndex,
                double visibility,
                double windDirection,
                double windGust,
                double windSpeed
        ) {
            this.provider = provider;
            this.asOf = asOf;
            this.conditionCode = conditionCode;
            this.daylight = daylight;
            this.temperatureC = temperatureC;
            this.temperatureApparentC = temperatureApparentC;
            this.temperatureDewPointC = temperatureDewPointC;
            this.cloudCover = cloudCover;
            this.humidity = humidity;
            this.precipitationIntensity = precipitationIntensity;
            this.pressure = pressure;
            this.pressureTrend = pressureTrend;
            this.uvIndex = uvIndex;
            this.visibility = visibility;
            this.windDirection = windDirection;
            this.windGust = windGust;
            this.windSpeed = windSpeed;
        }
    }

    private static final class PlaceRecord {
        final String id;
        final double latitude;
        final double longitude;
        final String name;
        final String subtitle;

        PlaceRecord(String id, double latitude, double longitude, String name, String subtitle) {
            this.id = id;
            this.latitude = latitude;
            this.longitude = longitude;
            this.name = name;
            this.subtitle = subtitle;
        }
    }
}
