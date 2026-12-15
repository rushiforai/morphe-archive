/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.fcensor;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;

/**
 * One album with every track that has replacement audio, for the F_ckCensor tab.
 *
 * <p>The list itself only has ids for most tracks, so titles, artists and covers come from the
 * catalog once and are kept in a cache file. The album has two volumes: tracks the catalog no
 * longer plays, and tracks it plays in a changed version.
 *
 * <p>The search needs the same details, also with the tab switched off, so they are filled in the
 * background some time after the app's start; see {@link #fillQuietly()}.
 */
final class FcensorCatalog {
    /** Just below the one-track albums, so {@link FcensorApi} cuts it from requests like them. */
    static final long ALBUM_ID = Fcensor.SYNTHETIC_ALBUM_BASE - 1;

    private static final String TRACKS_URL = "https://api.music.yandex.net/tracks";
    private static final String CACHE_FILE = "nyandex-fcensor-tracks.json";
    private static final int CHUNK = 250;
    private static final long STALE_MS = 7L * 24 * 60 * 60 * 1000;
    /** Between the requests of a fill that nobody waits for. */
    private static final long PAUSE_MS = 2000;
    /** How long a background fill waits for an unmetered network before any network will do. */
    private static final long UNMETERED_WAIT_MS = 24L * 60 * 60 * 1000;
    private static final String PREFERENCES = "nyandex-fcensor";
    private static final String WAITING_SINCE_KEY = "details_waiting_since";
    private static final String[] TRACK_FIELDS = {
            "title", "version", "coverUri", "durationMs", "contentWarning",
    };
    private static final String[] ALBUM_FIELDS = {"id", "title", "coverUri", "year"};

    /** Track id to the catalog's details, cut down to the fields the album needs. */
    private static final Map<String, JSONObject> DETAILS = new ConcurrentHashMap<>();
    /** Guards only the cache file's first read: a search must not wait for a fill. */
    private static final Object CACHE_LOCK = new Object();
    private static boolean cacheRead;
    private static volatile int revision;
    /** The last built album's track ids to their normalized title, version, artists and album title. */
    private static volatile Map<String, String> searchTexts = Collections.emptyMap();
    /** When all details were last loaded, or 0 if that never came to an end. */
    private static volatile long fetchedAt;

    /** Guards the three fields below. */
    private static final Object FILL_LOCK = new Object();
    private static FutureTask<Boolean> fill;
    /** Whether somebody waits for the current fill, so it makes no pauses. */
    private static boolean hurry;
    /** A background fill failed: the next one is for the app's next start. */
    private static boolean gaveUp;

    /** Track DTOs of the built album: their data is complete, so the track hook skips them. */
    private static final Set<Object> PREPARED = Collections.newSetFromMap(new IdentityHashMap<>());

    private FcensorCatalog() {
    }

    /** Whether there are any details. Reads the cache file on the first call, never the network. */
    static boolean ready() {
        readCache();
        return !DETAILS.isEmpty();
    }

    /** Whether the album can be shown as it is: all details were loaded once. */
    static boolean complete() {
        readCache();
        return fetchedAt != 0;
    }

    /** Changes whenever the details do. */
    static int revision() {
        return revision;
    }

    /** The saved details of a track, or null; {@code removed} is whether the catalog plays it. */
    static JSONObject details(String id) {
        return DETAILS.get(id);
    }

    /** The API's track object made from the saved details and the list, or null without a title. */
    static JSONObject track(String id) throws Exception {
        Entry entry = entry(id);
        return entry != null ? entry.track : null;
    }

    static Map<String, String> searchTexts() {
        return searchTexts;
    }

    /**
     * Fills the details in the background when they are missing, old, or lack new tracks of the
     * list. Blocks until that is done, so it is only for the list's own thread. After an error it
     * does nothing until the app's next start.
     *
     * @return Whether to call this again soon: it waits for a (better) network.
     */
    static boolean fillQuietly() {
        synchronized (FILL_LOCK) {
            if (gaveUp) return false;
        }
        if (!Fcensor.enabled()) return false;
        readCache();
        if (wanted().isEmpty()) return false;
        if (!networkReady()) return true;
        boolean filled = false;
        try {
            filled = fill(false).get();
        } catch (Throwable t) {
            Log.w(Fcensor.TAG, "Cannot fill the track details", t);
        }
        synchronized (FILL_LOCK) {
            gaveUp = !filled;
        }
        return false;
    }

    /**
     * Starts a fill, or joins the one that runs: there is never a second one beside it.
     *
     * @param now Whether somebody waits for it. It then makes no more pauses.
     * @return Whether all wanted details were loaded.
     */
    static Future<Boolean> fill(boolean now) {
        synchronized (FILL_LOCK) {
            if (fill == null || fill.isDone()) {
                hurry = now;
                fill = new FutureTask<>(FcensorCatalog::load);
                Thread thread = new Thread(fill, "nyandex-fcensor-details");
                thread.setDaemon(true);
                if (!now) thread.setPriority(Thread.MIN_PRIORITY);
                thread.start();
            } else if (now) {
                hurry = true;
                FILL_LOCK.notifyAll();
            }
            return fill;
        }
    }

    /** A pause between two requests. Returns false if the fill is not wanted any more. */
    private static boolean pause() throws InterruptedException {
        synchronized (FILL_LOCK) {
            if (!hurry) FILL_LOCK.wait(PAUSE_MS);
            return hurry || Fcensor.enabled();
        }
    }

    /** A clock that was set back must not keep old details for ever. */
    private static boolean stale() {
        long age = System.currentTimeMillis() - fetchedAt;
        return fetchedAt != 0 && (age > STALE_MS || age < 0);
    }

    /** The tracks to ask for: all when the details are old, else the ones without details. */
    private static List<String> wanted() {
        boolean stale = stale();
        List<String> ids = new ArrayList<>();
        for (String id : Fcensor.replacedTracks()) {
            if (inCatalog(id) && (stale || !DETAILS.containsKey(id))) ids.add(id);
        }
        return ids;
    }

    /** Only {@link #fill} runs this. What was loaded before an error is kept. */
    private static boolean load() throws InterruptedException {
        readCache();
        boolean all = fetchedAt == 0 || stale();
        List<String> ids = wanted();
        boolean complete = true;
        boolean changed = false;
        for (int start = 0; start < ids.size(); start += CHUNK) {
            if (start > 0 && !pause()) {
                complete = false;
                break;
            }
            List<String> chunk = ids.subList(start, Math.min(ids.size(), start + CHUNK));
            try {
                JSONArray tracks = request(chunk);
                for (int i = 0; i < tracks.length(); i++) {
                    JSONObject track = tracks.optJSONObject(i);
                    if (track == null || !track.has("id")) continue;
                    DETAILS.put(track.getString("id"), details(track));
                }
                // The catalog knows nothing about the others: remember that, do not ask again.
                for (String id : chunk) {
                    if (!DETAILS.containsKey(id)) DETAILS.put(id, new JSONObject());
                }
                changed = true;
            } catch (Throwable t) {
                Log.w(Fcensor.TAG, "Cannot get track details", t);
                complete = false;
                break;
            }
        }
        if (complete && all && !DETAILS.isEmpty()) {
            fetchedAt = System.currentTimeMillis();
            changed = true;
        }
        if (changed) {
            revision++;
            writeCache();
        }
        if (complete) forgetWaiting();
        return complete;
    }

    /**
     * Whether a background fill may use the current network. It waits for an unmetered one, but
     * only for a day: with mobile data alone the details would never come.
     */
    private static boolean networkReady() {
        Context app = Fcensor.context();
        if (app == null) return false;
        try {
            ConnectivityManager manager =
                    (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager == null) return true;
            if (manager.getActiveNetwork() == null) return false;
            if (!manager.isActiveNetworkMetered()) return true;
            SharedPreferences preferences = app.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            long now = System.currentTimeMillis();
            long since = preferences.getLong(WAITING_SINCE_KEY, 0);
            if (since == 0 || since > now) {
                preferences.edit().putLong(WAITING_SINCE_KEY, now).apply();
                return false;
            }
            return now - since >= UNMETERED_WAIT_MS;
        } catch (Throwable t) {
            Log.w(Fcensor.TAG, "Cannot check the network", t);
            return true;
        }
    }

    private static void forgetWaiting() {
        Context app = Fcensor.context();
        if (app == null) return;
        app.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().remove(WAITING_SINCE_KEY).apply();
    }

    /** Ids the list made up for tracks that never were in the catalog are longer. */
    private static boolean inCatalog(String id) {
        if (id.isEmpty() || id.length() > 10) return false;
        for (int i = 0; i < id.length(); i++) {
            if (id.charAt(i) < '0' || id.charAt(i) > '9') return false;
        }
        return true;
    }

    private static JSONObject details(JSONObject track) throws Exception {
        JSONObject result = new JSONObject();
        for (String name : TRACK_FIELDS) {
            if (track.has(name)) result.put(name, track.get(name));
        }
        result.put("removed", track.has("error") || !track.optBoolean("available", false));
        JSONArray artists = new JSONArray();
        JSONArray source = track.optJSONArray("artists");
        for (int i = 0; source != null && i < source.length(); i++) {
            JSONObject artist = source.getJSONObject(i);
            artists.put(new JSONObject().put("id", artist.opt("id")).put("name", artist.optString("name")));
        }
        if (artists.length() > 0) result.put("artists", artists);
        JSONArray albums = track.optJSONArray("albums");
        JSONObject album = albums != null ? albums.optJSONObject(0) : null;
        if (album != null) {
            JSONObject kept = new JSONObject();
            for (String name : ALBUM_FIELDS) {
                if (album.has(name)) kept.put(name, album.get(name));
            }
            result.put("albums", new JSONArray().put(kept));
        }
        return result;
    }

    private static JSONArray request(List<String> ids) throws Exception {
        byte[] body = ("track-ids=" + URLEncoder.encode(String.join(",", ids), "UTF-8"))
                .getBytes(StandardCharsets.UTF_8);
        HttpURLConnection connection = (HttpURLConnection) new URL(TRACKS_URL).openConnection();
        try {
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(15000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) throw new java.io.IOException("HTTP " + status);
            try (InputStream input = new BufferedInputStream(connection.getInputStream())) {
                return new JSONObject(Fcensor.readAll(input)).getJSONArray("result");
            }
        } finally {
            connection.disconnect();
        }
    }

    private static final class Entry {
        final JSONObject track;
        final boolean removed;
        final String artist;
        final String title;

        Entry(JSONObject track, boolean removed, String artist, String title) {
            this.track = track;
            this.removed = removed;
            this.artist = artist;
            this.title = title;
        }
    }

    /** The album in the API's album shape, or null when no track has a title yet. */
    static JSONObject album() throws Exception {
        readCache();
        List<Entry> entries = new ArrayList<>();
        for (String id : Fcensor.replacedTracks()) {
            Entry entry = entry(id);
            if (entry != null) entries.add(entry);
        }
        if (entries.isEmpty()) return null;

        Collator collator = Collator.getInstance(new Locale("ru"));
        Collections.sort(entries, (left, right) -> {
            if (left.removed != right.removed) return left.removed ? -1 : 1;
            int byArtist = collator.compare(left.artist, right.artist);
            return byArtist != 0 ? byArtist : collator.compare(left.title, right.title);
        });

        JSONArray volumes = new JSONArray();
        JSONArray volume = null;
        boolean volumeRemoved = false;
        int removedCount = 0;
        Map<String, String> texts = new HashMap<>();
        for (Entry entry : entries) {
            if (volume == null || volumeRemoved != entry.removed) {
                volume = new JSONArray();
                volumes.put(volume);
                volumeRemoved = entry.removed;
            }
            if (entry.removed) removedCount++;
            JSONObject position = new JSONObject()
                    .put("volume", volumes.length()).put("index", volume.length() + 1);
            JSONArray albums = entry.track.getJSONArray("albums");
            albums.getJSONObject(0).put("trackPosition", position);
            volume.put(entry.track);
            texts.put(entry.track.getString("id"), searchText(entry.track));
        }
        searchTexts = texts;

        JSONObject album = new JSONObject();
        album.put("id", String.valueOf(ALBUM_ID));
        album.put("title", "Удалённые и изменённые");
        album.put("type", "compilation");
        album.put("metaType", "music");
        album.put("available", true);
        album.put("availableForPremiumUsers", true);
        album.put("trackCount", entries.size());
        album.put("description", "Удалено: " + removedCount + ", изменено: " + (entries.size() - removedCount));
        album.put("artists", new JSONArray().put(new JSONObject()
                .put("id", 171).put("name", "F_ckCensor").put("various", true)));
        for (Entry entry : entries) {
            if (entry.track.has("coverUri")) {
                album.put("coverUri", entry.track.get("coverUri"));
                break;
            }
        }
        album.put("volumes", volumes);
        return album;
    }

    private static String searchText(JSONObject track) {
        StringBuilder text = new StringBuilder(track.optString("title"))
                .append(' ').append(track.optString("version"));
        JSONArray artists = track.optJSONArray("artists");
        for (int i = 0; artists != null && i < artists.length(); i++) {
            JSONObject artist = artists.optJSONObject(i);
            if (artist != null) text.append(' ').append(artist.optString("name"));
        }
        JSONArray albums = track.optJSONArray("albums");
        JSONObject album = albums != null ? albums.optJSONObject(0) : null;
        if (album != null) text.append(' ').append(album.optString("title"));
        return FcensorSearch.normalize(text.toString());
    }

    /** A complete API track: the catalog's details with the list's own data on top. */
    private static Entry entry(String id) throws Exception {
        JSONObject details = DETAILS.get(id);
        JSONObject track = new JSONObject(details != null ? details.toString() : "{}");
        boolean removed = details == null || details.length() == 0 || details.optBoolean("removed");
        track.remove("removed");

        JSONObject own = Fcensor.listTrack(id, null, null);
        for (Iterator<String> it = own.keys(); it.hasNext(); ) {
            String name = it.next();
            boolean keep = name.equals("durationMs") || name.equals("albums")
                    || (name.equals("title") && own.optString("title").isEmpty());
            if (keep && track.has(name)) continue;
            track.put(name, own.get(name));
        }
        String title = track.optString("title");
        if (title.isEmpty()) return null;
        track.put("available", true);
        track.put("availableForPremiumUsers", true);

        JSONArray albums = track.optJSONArray("albums");
        if (albums == null || albums.length() == 0) {
            track.put("albums", new JSONArray().put(Fcensor.syntheticAlbumStub(id, track)));
        } else {
            albums.getJSONObject(0).put("available", true);
        }
        JSONArray artists = track.optJSONArray("artists");
        JSONObject first = artists != null ? artists.optJSONObject(0) : null;
        return new Entry(track, removed, first != null ? first.optString("name") : "", title);
    }

    /** Remembers the album's track DTOs, so {@link Fcensor#trackDto} does not merge them again. */
    static void prepared(Object album) throws Exception {
        java.lang.reflect.Field field = FcensorApi.jsonFieldOf(album.getClass(), "volumes");
        Object volumes = field != null ? field.get(album) : null;
        if (!(volumes instanceof List)) return;
        synchronized (PREPARED) {
            PREPARED.clear();
            for (Object volume : (List<?>) volumes) {
                if (volume instanceof List) PREPARED.addAll((List<?>) volume);
            }
        }
    }

    static boolean takePrepared(Object dto) {
        synchronized (PREPARED) {
            return !PREPARED.isEmpty() && PREPARED.remove(dto);
        }
    }

    private static void readCache() {
        Context app = Fcensor.context();
        if (app == null) return;
        synchronized (CACHE_LOCK) {
            if (cacheRead) return;
            cacheRead = true;
            File file = new File(app.getFilesDir(), CACHE_FILE);
            if (!file.isFile()) return;
            try (InputStream input = new BufferedInputStream(new FileInputStream(file))) {
                JSONObject root = new JSONObject(Fcensor.readAll(input));
                JSONObject tracks = root.getJSONObject("tracks");
                for (Iterator<String> it = tracks.keys(); it.hasNext(); ) {
                    String id = it.next();
                    DETAILS.put(id, tracks.getJSONObject(id));
                }
                fetchedAt = root.optLong("fetchedAt");
                revision++;
            } catch (Throwable t) {
                Log.w(Fcensor.TAG, "Cannot read the track details cache", t);
            }
        }
    }

    private static void writeCache() {
        Context app = Fcensor.context();
        if (app == null) return;
        File file = new File(app.getFilesDir(), CACHE_FILE);
        File temporary = new File(app.getFilesDir(), CACHE_FILE + ".tmp");
        try {
            JSONObject tracks = new JSONObject();
            for (Map.Entry<String, JSONObject> entry : DETAILS.entrySet()) {
                tracks.put(entry.getKey(), entry.getValue());
            }
            JSONObject root = new JSONObject().put("fetchedAt", fetchedAt).put("tracks", tracks);
            try (OutputStream output = new FileOutputStream(temporary)) {
                output.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (!temporary.renameTo(file)) temporary.delete();
        } catch (Throwable t) {
            Log.w(Fcensor.TAG, "Cannot write the track details cache", t);
            temporary.delete();
        }
    }
}
