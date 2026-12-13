/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.fcensor;

import android.content.Context;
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
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * One album with every track that has replacement audio, for the F_ckCensor tab.
 *
 * <p>The list itself only has ids for most tracks, so titles, artists and covers come from the
 * catalog once and are kept in a cache file. The album has two volumes: tracks the catalog no
 * longer plays, and tracks it plays in a changed version.
 */
final class FcensorCatalog {
    /** Just below the one-track albums, so {@link FcensorApi} cuts it from requests like them. */
    static final long ALBUM_ID = Fcensor.SYNTHETIC_ALBUM_BASE - 1;

    private static final String TRACKS_URL = "https://api.music.yandex.net/tracks";
    private static final String CACHE_FILE = "nyandex-fcensor-tracks.json";
    private static final int CHUNK = 250;
    private static final long STALE_MS = 7L * 24 * 60 * 60 * 1000;
    private static final String[] TRACK_FIELDS = {
            "title", "version", "coverUri", "durationMs", "contentWarning",
    };
    private static final String[] ALBUM_FIELDS = {"id", "title", "coverUri", "year"};

    /** Track id to the catalog's details, cut down to the fields the album needs. */
    private static final Map<String, JSONObject> DETAILS = new ConcurrentHashMap<>();
    private static boolean cacheRead;
    private static long fetchedAt;

    /** Track DTOs of the built album: their data is complete, so the track hook skips them. */
    private static final Set<Object> PREPARED = Collections.newSetFromMap(new IdentityHashMap<>());

    private FcensorCatalog() {
    }

    /** Whether the album can be shown without asking the catalog first. */
    static synchronized boolean ready() {
        readCache();
        return !DETAILS.isEmpty();
    }

    /**
     * Gets the details the cache does not have, or all of them when the cache is old.
     * Blocks on the network. Returns whether the album can be shown.
     */
    static synchronized boolean load() {
        readCache();
        boolean stale = System.currentTimeMillis() - fetchedAt > STALE_MS;
        List<String> ids = new ArrayList<>();
        for (String id : Fcensor.replacedTracks()) {
            if (inCatalog(id) && (stale || !DETAILS.containsKey(id))) ids.add(id);
        }
        if (ids.isEmpty()) return !DETAILS.isEmpty();

        boolean complete = true;
        boolean changed = false;
        for (int start = 0; start < ids.size(); start += CHUNK) {
            List<String> chunk = ids.subList(start, Math.min(ids.size(), start + CHUNK));
            try {
                JSONArray tracks = request(chunk);
                for (int i = 0; i < tracks.length(); i++) {
                    JSONObject track = tracks.optJSONObject(i);
                    if (track == null || !track.has("id")) continue;
                    DETAILS.put(track.getString("id"), details(track));
                    changed = true;
                }
                // The catalog knows nothing about the others: remember that, do not ask again.
                for (String id : chunk) {
                    if (!DETAILS.containsKey(id)) DETAILS.put(id, new JSONObject());
                }
            } catch (Throwable t) {
                Log.w(Fcensor.TAG, "Cannot get track details", t);
                complete = false;
                break;
            }
        }
        if (complete && stale) fetchedAt = System.currentTimeMillis();
        if (changed) writeCache();
        return !DETAILS.isEmpty();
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
        synchronized (FcensorCatalog.class) {
            readCache();
        }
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
        }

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
        if (cacheRead || app == null) return;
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
        } catch (Throwable t) {
            Log.w(Fcensor.TAG, "Cannot read the track details cache", t);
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
