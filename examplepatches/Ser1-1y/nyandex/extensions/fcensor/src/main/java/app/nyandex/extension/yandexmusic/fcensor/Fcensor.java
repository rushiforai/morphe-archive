/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.fcensor;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import android.widget.ImageView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Called from the patched app.
 *
 * <p>{@link #install} runs at the start of {@code YMApplication.onCreate}: it loads the compact
 * cache synchronously and refreshes the full list from GitHub in the background.
 * {@link #fileInfo} replaces the download-info response of a track from the list
 * with a raw, unencrypted MP3; {@link #title} replaces a censored track title and
 * {@link #unblock} lets the app play a track that is blocked in the catalog.
 *
 * <p>The replacement list is the same {@code list_v2.json} the desktop F_ckCensor addon uses.
 * The full list is parsed once per refresh; the cache keeps the last successful result so
 * replacements work before the network answers and when it is unavailable.
 */
@SuppressWarnings("unused")
public final class Fcensor {
    static final String TAG = "NyandexFcensor";
    private static final String LIST_URL =
            "https://raw.githubusercontent.com/fcensor-data/FkCensorData/refs/heads/main/list_v2.json";
    private static final String USER_AGENT =
            "Nyandex/1.0 (Yandex Music F_ckCensor replacements; https://github.com/Ser1-1y/nyandex)";
    private static final String CACHE_FILE = "nyandex-fcensor.json";
    private static final long REFRESH_MS = 6L * 60 * 60 * 1000;
    private static final long RETRY_MS = 5L * 60 * 1000;
    /** From a refresh of the list to the background fill of the track details. */
    private static final long QUIET_MS = 60L * 1000;
    /** How often a fill that waits for a network looks for one. */
    private static final long NETWORK_CHECK_MS = 15L * 60 * 1000;
    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 10000;

    /** The replacement audio is always a plain MP3; the app does not need a key for it. */
    private static final String REPLACEMENT_QUALITY = "hq";
    private static final String REPLACEMENT_CODEC = "mp3";
    private static final int REPLACEMENT_BITRATE = 320;

    /** The id of the Roskomnadzor block disclaimer, the same one the desktop addon removes. */
    private static final String RKN_DISCLAIMER = "65256e7f0ec8594f3459e3fa";

    private static final AtomicBoolean STARTED = new AtomicBoolean();

    /** The Nyandex settings, shared with the settings page; see {@code NyandexSettings}. */
    private static final String PREFERENCES = "nyandex";
    private static final String ENABLED_KEY = "fcensor_enabled";
    private static final String BADGE_KEY = "fcensor_badge";

    /** The name of the badge the patch adds to the app's track-marking enum. */
    private static final String BADGE_NAME = "Fcensor";
    private static final String BADGE_DRAWABLE = "nyandex_fcensor_16";

    private static volatile Map<String, String> replacements = Collections.emptyMap();
    private static volatile Map<String, String> titles = Collections.emptyMap();
    static volatile Map<String, String> metadata = Collections.emptyMap();
    static volatile Map<String, String> albums = Collections.emptyMap();
    static volatile Map<String, String> artists = Collections.emptyMap();
    private static volatile Map<String, String> lyrics = Collections.emptyMap();
    private static volatile boolean loadedOnce;
    private static volatile Context context;
    private static volatile String fileInfoClassName;
    private static volatile Class<?> fileInfoClass;
    private static volatile Object unsafe;
    private static volatile Method unsafeAllocate;
    private static volatile Object availabilityOk;
    private static volatile int badgeIcon;
    private static volatile Object gson;
    private static volatile Method gsonToJson;
    private static volatile Method gsonFromJson;

    private Fcensor() {
    }

    /** Starts the background refresh. Safe to call more than once. */
    public static void install(Context applicationContext, String dtoClassName) {
        if (applicationContext == null) {
            return;
        }
        Context app = applicationContext.getApplicationContext();
        context = app != null ? app : applicationContext;
        if (dtoClassName != null && !dtoClassName.isEmpty()) {
            fileInfoClassName = dtoClassName;
        }
        if (!STARTED.compareAndSet(false, true)) {
            return;
        }

        readCache();
        Thread thread = new Thread(Fcensor::refreshLoop, "nyandex-fcensor");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * A response object for the replacement audio of the track, or null when the track is
     * not in the list. The patched repository feeds it to the app's own response-to-download-info
     * converter, so quality, codec and the "no key" marker stay in the app's format.
     *
     * <p>The response class is renamed between app builds, so its name comes from the patch and
     * the object is built reflectively. The class has no constructor in some builds (Gson
     * creates it through {@code Unsafe}), hence the two creation paths.
     */
    public static Object fileInfo(String trackId) {
        if (trackId == null || !enabled()) {
            return null;
        }

        String url = replacements.get(trackId);
        if (url == null) {
            return null;
        }
        try {
            return buildFileInfo(url);
        } catch (Throwable t) {
            Log.w(TAG, "Cannot build the file-info response for " + trackId, t);
            return null;
        }
    }

    /** The replacement title of the track, or [current] when the list has none. */
    public static String title(String trackId, String current) {
        if (trackId == null || !enabled()) {
            return current;
        }
        String replacement = titles.get(trackId);
        return replacement != null ? replacement : current;
    }

    private static boolean setting(String key) {
        Context app = context;
        if (app == null) {
            return true;
        }
        try {
            return app.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(key, true);
        } catch (Throwable t) {
            return true;
        }
    }

    static Context context() {
        return context;
    }

    /** Ids of every track with replacement audio. */
    static java.util.Set<String> replacedTracks() {
        return replacements.keySet();
    }

    static boolean enabled() {
        return setting(ENABLED_KEY);
    }

    /** Whether a track-marking value is the F_ckCensor badge the patch added. */
    private static boolean isBadge(Object marking) {
        return marking instanceof Enum && BADGE_NAME.equals(((Enum<?>) marking).name());
    }

    /** The drawable of the badge, added to the app's resources by the patch. */
    private static int badgeIcon() {
        int id = badgeIcon;
        if (id != 0) {
            return id;
        }
        Context app = context;
        if (app == null) {
            return 0;
        }
        id = app.getResources().getIdentifier(BADGE_DRAWABLE, "drawable", app.getPackageName());
        badgeIcon = id;
        return id;
    }

    /** The drawable for a marking: the badge for the F_ckCensor value, else the app's own. */
    public static int markingIcon(Object marking, int original) {
        if (!isBadge(marking)) {
            return original;
        }
        int icon = badgeIcon();
        return icon != 0 ? icon : original;
    }

    /** The legacy marking image view: shows the badge and returns true, or leaves it to the app. */
    public static boolean markingView(Object view, Object marking) {
        if (!isBadge(marking) || !(view instanceof ImageView)) {
            return false;
        }
        int icon = badgeIcon();
        if (icon == 0) {
            return false;
        }
        ((ImageView) view).setImageResource(icon);
        return true;
    }

    /**
     * The URL of the list's own lyrics for the track (an {@code .lrc} file or plain text), or
     * null. Called by the LRCLIB lyrics extension, which prefers these lyrics: they belong to the
     * replacement audio.
     */
    public static String lyricsUrl(String trackId) {
        if (trackId == null || !enabled()) {
            return null;
        }
        return lyrics.get(trackId);
    }

    /** Whether the track gets the badge: it has replacement audio and the badge is switched on. */
    public static boolean showBadge(String trackId) {
        return trackId != null && replacements.containsKey(trackId) && enabled() && setting(BADGE_KEY);
    }

    /**
     * Makes a blocked track from the list playable, like the desktop addon does.
     *
     * <p>The app shows the Roskomnadzor dialog instead of playing a track whose availability is
     * not {@code OK} or which carries the RKN disclaimer, so the file-info hook would never run.
     * The availability enum keeps its constant names (the model writes them to parcels), and the
     * disclaimer is a plain string list; both are found by shape, not by obfuscated names.
     */
    public static void unblock(String trackId, Object track) {
        if (trackId == null || track == null || !replacements.containsKey(trackId) || !enabled()) {
            return;
        }
        try {
            Class<?> type = track.getClass();
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> fieldType = field.getType();
                if (fieldType.isEnum()) {
                    Object ok = okConstant(fieldType);
                    if (ok == null) {
                        continue;
                    }
                    field.setAccessible(true);
                    field.set(track, ok);
                } else if (fieldType == List.class) {
                    field.setAccessible(true);
                    Object value = field.get(track);
                    if (value instanceof List && containsRknDisclaimer((List<?>) value)) {
                        field.set(track, withoutRknDisclaimer((List<?>) value));
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Cannot unblock " + trackId, t);
        }
    }

    /**
     * The API track object with the list's data merged in, or the same object.
     *
     * <p>Called at the start of the app's {@code TrackDto -> track} mapper. A track removed from
     * the catalog comes from the API with an {@code error} and without a title, artists or album,
     * and the app shows "track not found" for it. Like the desktop addon, the list's title,
     * artists, cover, duration and album are merged into it, and a track with a replacement is
     * marked available. Gson round-trips the object, so the DTO's obfuscated field and method
     * names do not matter: only its {@code @SerializedName} JSON names do.
     */
    public static Object trackDto(Object dto) {
        // The patched mapper uses the result as its argument: never turn a DTO into null.
        if (dto == null || !enabled() || FcensorCatalog.takePrepared(dto)) {
            return dto;
        }
        try {
            String trackId = dtoId(dto);
            if (trackId == null) {
                return dto;
            }
            String extra = metadata.get(trackId);
            boolean replaced = replacements.containsKey(trackId);
            if (extra == null && !replaced) {
                return dto;
            }

            JSONObject json = new JSONObject(gsonToJson(dto));
            if (extra != null) {
                JSONObject values = new JSONObject(extra);
                for (Iterator<String> it = values.keys(); it.hasNext(); ) {
                    String name = it.next();
                    if (name.equals("durationMs") && json.optLong("durationMs") > 0) {
                        continue;
                    }
                    if (name.equals("albums")) {
                        JSONArray albums = json.optJSONArray("albums");
                        if (albums != null && albums.length() > 0) {
                            continue;
                        }
                    }
                    json.put(name, values.get(name));
                }
            }
            if (replaced) {
                JSONArray currentAlbums = json.optJSONArray("albums");
                if (currentAlbums == null || currentAlbums.length() == 0) {
                    json.put("albums", new JSONArray().put(syntheticAlbumStub(trackId, json)));
                }
                if (json.has("error")) {
                    Log.d(TAG, "Restored removed track " + trackId);
                }
                json.put("available", true);
                json.remove("error");
                JSONArray disclaimers = json.optJSONArray("disclaimers");
                if (disclaimers != null) {
                    JSONArray kept = new JSONArray();
                    for (int i = 0; i < disclaimers.length(); i++) {
                        String disclaimer = disclaimers.optString(i);
                        if (!disclaimer.contains(RKN_DISCLAIMER)) {
                            kept.put(disclaimers.get(i));
                        }
                    }
                    json.put("disclaimers", kept);
                }
            }
            Object result = gsonFromJson(json.toString(), dto.getClass());
            return result != null ? result : dto;
        } catch (Throwable t) {
            Log.w(TAG, "Cannot merge the list into a track", t);
            return dto;
        }
    }

    /**
     * Albums that are not in the catalog: the list's own albums and one album per removed track
     * that has none (the app opens a track only inside an album). Ids of the second kind are
     * {@link #SYNTHETIC_ALBUM_BASE} plus the track id.
     */
    static final long SYNTHETIC_ALBUM_BASE = 3_000_000_000_000_000L;

    /**
     * The API album object for an album only the list knows, built as the given DTO class,
     * or null to let the app request the album. Called at the start of the app's album
     * repository methods, so the request for an album the catalog does not have is never sent.
     */
    public static Object albumDto(String albumId, Class<?> type) {
        if (albumId == null || type == null || !enabled()) {
            return null;
        }
        try {
            JSONObject album = albumJson(albumId);
            if (album == null) {
                return null;
            }
            Object result = gsonFromJson(album.toString(), type);
            if (result != null && album.optLong("id") == FcensorCatalog.ALBUM_ID) {
                FcensorCatalog.prepared(result);
            }
            return result;
        } catch (Throwable t) {
            Log.w(TAG, "Cannot build album " + albumId, t);
            return null;
        }
    }

    static JSONObject albumJson(String albumId) throws Exception {
        String listAlbum = albums.get(albumId);
        if (listAlbum != null) {
            JSONObject source = new JSONObject(listAlbum);
            JSONArray ids = source.optJSONArray("trackIds");
            source.remove("trackIds");
            JSONObject album = baseAlbum(albumId, source);
            JSONArray volumes = new JSONArray();
            int count = 0;
            for (int v = 0; ids != null && v < ids.length(); v++) {
                JSONArray volumeIds = ids.optJSONArray(v);
                JSONArray volume = new JSONArray();
                for (int i = 0; volumeIds != null && i < volumeIds.length(); i++) {
                    JSONObject position = new JSONObject().put("volume", v + 1).put("index", i + 1);
                    volume.put(listTrack(volumeIds.getString(i), album, position));
                    count++;
                }
                volumes.put(volume);
            }
            album.put("trackCount", count);
            album.put("volumes", volumes);
            return album;
        }

        long id;
        try {
            id = Long.parseLong(albumId);
        } catch (NumberFormatException e) {
            return null;
        }
        if (id == FcensorCatalog.ALBUM_ID) {
            return FcensorCatalog.album();
        }
        if (id <= SYNTHETIC_ALBUM_BASE) {
            return null;
        }
        String trackId = String.valueOf(id - SYNTHETIC_ALBUM_BASE);
        if (!replacements.containsKey(trackId)) {
            return null;
        }
        JSONObject track = listTrack(trackId, null, null);
        JSONObject album = syntheticAlbumStub(trackId, track);
        album.remove("trackPosition");
        album.put("trackCount", 1);
        JSONObject position = new JSONObject().put("volume", 1).put("index", 1);
        album.put("volumes", new JSONArray().put(new JSONArray().put(listTrack(trackId, album, position))));
        return album;
    }

    private static JSONObject baseAlbum(String albumId, JSONObject source) throws Exception {
        JSONObject album = new JSONObject(source.toString());
        album.put("id", albumId);
        album.put("available", true);
        album.put("availableForPremiumUsers", true);
        album.put("type", "album");
        album.put("metaType", "music");
        if (!album.has("title")) {
            album.put("title", "");
        }
        return album;
    }

    /** A track of a list album in the API's track shape, built from the list's metadata. */
    static JSONObject listTrack(String trackId, JSONObject album, JSONObject position)
            throws Exception {
        String extra = metadata.get(trackId);
        JSONObject track = extra != null ? new JSONObject(extra) : new JSONObject();
        track.put("id", trackId);
        track.put("realId", trackId);
        if (!track.has("title")) {
            String title = titles.get(trackId);
            track.put("title", title != null ? title : "");
        }
        track.put("available", replacements.containsKey(trackId));
        track.put("type", "music");
        if (album != null) {
            JSONObject stub = new JSONObject();
            for (String name : new String[]{"id", "title", "coverUri", "artists", "year", "type", "metaType"}) {
                if (album.has(name)) {
                    stub.put(name, album.get(name));
                }
            }
            stub.put("available", true);
            stub.put("trackPosition", position);
            track.put("albums", new JSONArray().put(stub));
            if (!track.has("coverUri") && album.has("coverUri")) {
                track.put("coverUri", album.get("coverUri"));
            }
        }
        return track;
    }

    /** The one-track album of a removed track without an album, in the API's album shape. */
    static JSONObject syntheticAlbumStub(String trackId, JSONObject track) throws Exception {
        JSONObject album = new JSONObject();
        album.put("id", String.valueOf(SYNTHETIC_ALBUM_BASE + Long.parseLong(trackId)));
        album.put("title", track.optString("title", ""));
        album.put("type", "single");
        album.put("metaType", "music");
        album.put("available", true);
        album.put("availableForPremiumUsers", true);
        if (track.has("coverUri")) {
            album.put("coverUri", track.get("coverUri"));
        }
        JSONArray artists = track.optJSONArray("artists");
        if (artists != null) {
            album.put("artists", artists);
        }
        album.put("trackPosition", new JSONObject().put("volume", 1).put("index", 1));
        return album;
    }

    /** The {@code id} JSON field of the DTO, by its JSON name (see {@link FcensorApi#jsonFieldOf}). */
    static String dtoId(Object dto) throws Exception {
        Field field = FcensorApi.jsonFieldOf(dto.getClass(), "id");
        Object value = field != null ? field.get(dto) : null;
        return value != null ? String.valueOf(value) : null;
    }

    /**
     * Gson is not renamed in the app but its methods are; {@code toJson(Object)} and
     * {@code fromJson(String, Type)} are the only methods with these parameter types.
     */
    private static void prepareGson() throws Exception {
        if (gson != null) {
            return;
        }
        Class<?> gsonClass = Class.forName("com.google.gson.Gson");
        Method toJson = null;
        Method fromJson = null;
        for (Method method : gsonClass.getDeclaredMethods()) {
            if (Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (method.getReturnType() == String.class && parameters.length == 1 &&
                    parameters[0] == Object.class) {
                toJson = method;
            } else if (method.getReturnType() == Object.class && parameters.length == 2 &&
                    parameters[0] == String.class && parameters[1] == Type.class) {
                fromJson = method;
            }
        }
        if (toJson == null || fromJson == null) {
            throw new IllegalStateException("Gson methods were not found");
        }
        toJson.setAccessible(true);
        fromJson.setAccessible(true);
        gsonToJson = toJson;
        gsonFromJson = fromJson;
        gson = gsonClass.getDeclaredConstructor().newInstance();
    }

    static String gsonToJson(Object value) throws Exception {
        prepareGson();
        return (String) gsonToJson.invoke(gson, value);
    }

    static Object gsonFromJson(String json, Type type) throws Exception {
        prepareGson();
        return gsonFromJson.invoke(gson, json, type);
    }

    /** Parse with a given Gson instance, such as the app's own, which knows its polymorphic DTOs. */
    static Object gsonFromJson(Object instance, String json, Type type) throws Exception {
        prepareGson();
        return gsonFromJson.invoke(instance, json, type);
    }

    /** {@code OK} of the availability enum: the one with OK and NOT_AVAILABLE constants. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object okConstant(Class<?> enumType) {
        Object cached = availabilityOk;
        if (cached != null && cached.getClass() == enumType) {
            return cached;
        }
        boolean ok = false;
        boolean notAvailable = false;
        for (Object constant : enumType.getEnumConstants()) {
            String name = ((Enum) constant).name();
            ok |= name.equals("OK");
            notAvailable |= name.equals("NOT_AVAILABLE");
        }
        if (!ok || !notAvailable) {
            return null;
        }
        Object value = Enum.valueOf((Class<Enum>) enumType, "OK");
        availabilityOk = value;
        return value;
    }

    private static boolean containsRknDisclaimer(List<?> list) {
        for (Object item : list) {
            if (item instanceof String && ((String) item).contains(RKN_DISCLAIMER)) {
                return true;
            }
        }
        return false;
    }

    private static List<Object> withoutRknDisclaimer(List<?> list) {
        List<Object> result = new ArrayList<>(list.size());
        for (Object item : list) {
            if (!(item instanceof String && ((String) item).contains(RKN_DISCLAIMER))) {
                result.add(item);
            }
        }
        return result;
    }

    private static Object buildFileInfo(String url) throws Exception {
        String className = fileInfoClassName;
        if (className == null) {
            throw new IllegalStateException("The file-info response class is not known");
        }
        Class<?> type = fileInfoClass;
        if (type == null || !type.getName().equals(className)) {
            type = Class.forName(className, false, Fcensor.class.getClassLoader());
            fileInfoClass = type;
        }

        Object response = instantiate(type, url);
        applyValues(type, response, url);
        return response;
    }

    /** Uses the real constructor when the build has one, otherwise Gson's Unsafe allocation. */
    private static Object instantiate(Class<?> type, String url) throws Exception {
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 7 &&
                    parameters[0] == String.class && parameters[1] == String.class &&
                    parameters[2] == Integer.class && parameters[3] == String.class &&
                    parameters[4] == Boolean.class && parameters[5] == List.class) {
                constructor.setAccessible(true);
                return constructor.newInstance(
                        REPLACEMENT_QUALITY,
                        REPLACEMENT_CODEC,
                        REPLACEMENT_BITRATE,
                        "",
                        Boolean.FALSE,
                        Collections.singletonList(url),
                        null);
            }
        }
        return allocate(type);
    }

    private static Object allocate(Class<?> type) throws Exception {
        Method method = unsafeAllocate;
        Object instance = unsafe;
        if (method == null) {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field field = unsafeClass.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            instance = field.get(null);
            method = unsafeClass.getMethod("allocateInstance", Class.class);
            unsafe = instance;
            unsafeAllocate = method;
        }
        return method.invoke(instance, type);
    }

    /**
     * Fills the response fields by their {@code @SerializedName} names: the field names
     * themselves are obfuscated in some builds, while the JSON names stay the same.
     *
     * <p>An empty key plus the patched converter's "no key allowed" flag produces the app's
     * NoKey marker: the player downloads the URL as plain audio instead of decrypting it.
     */
    @SuppressWarnings("unchecked")
    private static void applyValues(Class<?> type, Object response, String url) throws Exception {
        Class<? extends Annotation> annotationClass = (Class<? extends Annotation>) Class.forName(
                "com.google.gson.annotations.SerializedName");
        Method annotationValue = annotationClass.getMethod("value");

        Map<String, Object> values = new HashMap<>();
        values.put("quality", REPLACEMENT_QUALITY);
        values.put("codec", REPLACEMENT_CODEC);
        values.put("bitrate", REPLACEMENT_BITRATE);
        values.put("key", "");
        values.put("gain", Boolean.FALSE);
        values.put("urls", Collections.singletonList(url));

        int applied = 0;
        for (Field field : type.getDeclaredFields()) {
            Annotation annotation = field.getAnnotation(annotationClass);
            if (annotation == null) {
                continue;
            }
            String name = (String) annotationValue.invoke(annotation);
            if (!values.containsKey(name)) {
                continue;
            }
            field.setAccessible(true);
            field.set(response, values.get(name));
            applied++;
        }
        if (applied < values.size()) {
            throw new IllegalStateException(
                    "Only " + applied + " of " + values.size() + " response fields were set");
        }
    }

    private static void refreshLoop() {
        while (true) {
            boolean ok = false;
            try {
                ok = refresh();
            } catch (Throwable t) {
                Log.w(TAG, "Replacement list refresh failed", t);
            }
            try {
                long due = SystemClock.elapsedRealtime() + (ok ? REFRESH_MS : RETRY_MS);
                // The app's start is over by then. A failed refresh may still have the cached list.
                Thread.sleep(QUIET_MS);
                boolean waiting = fillDetails();
                long left;
                while ((left = due - SystemClock.elapsedRealtime()) > 0) {
                    Thread.sleep(waiting ? Math.min(left, NETWORK_CHECK_MS) : left);
                    if (waiting) waiting = fillDetails();
                }
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    /** Returns whether the fill waits for a network. An error in it must not end the refreshes. */
    private static boolean fillDetails() {
        try {
            return FcensorCatalog.fillQuietly();
        } catch (Throwable t) {
            Log.w(TAG, "Cannot fill the track details", t);
            return false;
        }
    }

    /** Only the refresh thread calls this, one attempt at a time. */
    private static boolean refresh() {
        String body = httpGet(LIST_URL);
        if (body == null) {
            return false;
        }
        FcensorList.Parsed parsed = FcensorList.parse(body);
        if (parsed == null) {
            return false;
        }
        if (parsed.replacements.isEmpty() && parsed.titles.isEmpty()) {
            // An empty list instead of a non-empty one is almost certainly a format change.
            return loadedOnce;
        }

        replacements = parsed.replacements;
        titles = parsed.titles;
        metadata = parsed.metadata;
        albums = parsed.albums;
        artists = parsed.artists;
        lyrics = parsed.lyrics;
        loadedOnce = true;
        writeCache(parsed);
        Log.i(TAG, "Loaded " + parsed.replacements.size() + " tracks, "
                + parsed.titles.size() + " titles");
        return true;
    }

    static String httpGet(String address) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("Accept", "application/json");
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                Log.w(TAG, "List request returned HTTP " + status);
                return null;
            }
            try (InputStream input = new BufferedInputStream(connection.getInputStream())) {
                return readAll(input);
            }
        } catch (Throwable t) {
            Log.w(TAG, "List request failed", t);
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    static String readAll(InputStream input) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream(256 * 1024);
        byte[] buffer = new byte[16 * 1024];
        int read;
        while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
        return output.toString(StandardCharsets.UTF_8.name());
    }

    private static void readCache() {
        Context app = context;
        if (app == null) {
            return;
        }
        File file = new File(app.getFilesDir(), CACHE_FILE);
        if (!file.isFile()) {
            return;
        }
        try (InputStream input = new BufferedInputStream(new FileInputStream(file))) {
            FcensorList.Parsed parsed = FcensorList.parseCache(readAll(input));
            if (parsed == null) {
                return;
            }
            if (!parsed.replacements.isEmpty()) {
                replacements = parsed.replacements;
            }
            if (!parsed.titles.isEmpty()) {
                titles = parsed.titles;
            }
            if (!parsed.metadata.isEmpty()) {
                metadata = parsed.metadata;
            }
            if (!parsed.albums.isEmpty()) {
                albums = parsed.albums;
            }
            if (!parsed.artists.isEmpty()) {
                artists = parsed.artists;
            }
            if (!parsed.lyrics.isEmpty()) {
                lyrics = parsed.lyrics;
            }
            loadedOnce = !parsed.replacements.isEmpty();
        } catch (Throwable t) {
            Log.w(TAG, "Cannot read the replacement list cache", t);
        }
    }

    private static void writeCache(FcensorList.Parsed parsed) {
        Context app = context;
        if (app == null) {
            return;
        }
        File file = new File(app.getFilesDir(), CACHE_FILE);
        File temporary = new File(app.getFilesDir(), CACHE_FILE + ".tmp");
        try {
            JSONObject root = new JSONObject();
            root.put("v", 2);
            root.put("replacements", new JSONObject(parsed.replacements));
            root.put("titles", new JSONObject(parsed.titles));
            root.put("metadata", new JSONObject(parsed.metadata));
            root.put("albums", new JSONObject(parsed.albums));
            root.put("artists", new JSONObject(parsed.artists));
            root.put("lyrics", new JSONObject(parsed.lyrics));
            try (OutputStreamWriter writer = new OutputStreamWriter(
                    new FileOutputStream(temporary), StandardCharsets.UTF_8)) {
                writer.write(root.toString());
            }
            if (!temporary.renameTo(file)) {
                // Some file systems refuse to rename over an existing file.
                if (!file.delete() || !temporary.renameTo(file)) {
                    temporary.delete();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Cannot write the replacement list cache", t);
            temporary.delete();
        }
    }
}
