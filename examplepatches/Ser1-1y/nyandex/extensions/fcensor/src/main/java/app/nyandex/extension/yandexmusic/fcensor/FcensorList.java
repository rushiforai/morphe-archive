/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.fcensor;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses the F_ckCensor list ({@code list_v2.json}) into the maps the patch needs:
 * track id to replacement audio URL, track id to replacement title, and track id to the
 * metadata a track removed from the catalog needs (title, artists, cover, duration, album).
 *
 * <p>The audio part mirrors {@code parseListV2} of the desktop addon: sources have
 * {@code tracksStorages}, a storage has a {@code urlTemplate} with a single {@code %%}
 * placeholder and either an explicit {@code tracks} map or a {@code trackIds} array.
 * Later sources are checked first for storages, earlier sources win for metadata.
 */
final class FcensorList {
    /** The list format version this parser understands; see {@code COMPAT_VERSION} in the addon. */
    private static final String COMPAT_VERSION = "2.0.0";

    private static final Pattern VERSION_CONSTRAINT =
            Pattern.compile("^(>=|<=|!=|[><=^~])?\\s*(\\d+(?:\\.\\d+)*)$");

    private FcensorList() {
    }

    static final class Parsed {
        final Map<String, String> replacements;
        final Map<String, String> titles;
        /** Track id to a JSON object merged into the API track, see {@link #trackMetadata}. */
        final Map<String, String> metadata;
        /** Id of an album that exists only in the list to its API-shaped JSON with track ids. */
        final Map<String, String> albums;
        /**
         * Artist id to the releases the list adds to the artist's pages:
         * {@code {"tracks": [{"id", "index"?}], "albums": [...]}}, tracks in display order.
         */
        final Map<String, String> artists;
        /** Track id to the URL of the list's own lyrics for it, an {@code .lrc} or a text file. */
        final Map<String, String> lyrics;

        Parsed(Map<String, String> replacements, Map<String, String> titles,
               Map<String, String> metadata, Map<String, String> albums,
               Map<String, String> artists, Map<String, String> lyrics) {
            this.replacements = replacements;
            this.titles = titles;
            this.metadata = metadata;
            this.albums = albums;
            this.artists = artists;
            this.lyrics = lyrics;
        }
    }

    static Parsed parse(String text) {
        try {
            JSONObject root = new JSONObject(text);
            JSONArray sources = root.optJSONArray("sources");
            if (sources == null) {
                return null;
            }

            Map<String, String> titles = new LinkedHashMap<>();
            Map<String, JSONObject> trackMeta = new LinkedHashMap<>();
            Map<String, String> lyrics = new LinkedHashMap<>();
            Map<String, JSONObject> albumMeta = new LinkedHashMap<>();
            // Track id to the album whose track list holds it, with its place there.
            Map<String, JSONObject> trackAlbums = new LinkedHashMap<>();
            // Artist id to explicit insertions, and to the popularity order of its tracks.
            Map<String, JSONObject> insertions = new LinkedHashMap<>();
            Map<String, JSONArray> popular = new LinkedHashMap<>();
            // The addon merges metadata with "first source wins": a later source cannot add a
            // title for a track the earlier source already described.
            Set<String> seenTracks = new HashSet<>();
            // The addon prepends every source's storages, so the last source is checked first.
            List<JSONObject> storages = new ArrayList<>();

            for (int i = 0; i < sources.length(); i++) {
                JSONObject source = sources.optJSONObject(i);
                if (source == null || !sourceSupported(source)) {
                    continue;
                }

                JSONObject tracks = source.optJSONObject("tracks");
                if (tracks != null) {
                    for (Iterator<String> it = tracks.keys(); it.hasNext(); ) {
                        String trackId = it.next();
                        JSONObject meta = tracks.optJSONObject(trackId);
                        if (meta == null || !seenTracks.add(trackId)) {
                            continue;
                        }
                        String title = optString(meta, "title");
                        if (title != null && !title.isEmpty()) {
                            titles.put(trackId, title);
                        }
                        trackMeta.put(trackId, meta);
                        JSONObject fc = meta.optJSONObject("__fckCensor");
                        String lyricsUrl = httpsify(fc != null ? optString(fc, "lyrics") : null);
                        if (lyricsUrl != null) {
                            lyrics.put(trackId, lyricsUrl);
                        }
                    }
                }

                JSONObject albums = source.optJSONObject("albums");
                if (albums != null) {
                    for (Iterator<String> it = albums.keys(); it.hasNext(); ) {
                        String albumId = it.next();
                        JSONObject album = albums.optJSONObject(albumId);
                        if (album == null || albumMeta.containsKey(albumId)) {
                            continue;
                        }
                        albumMeta.put(albumId, album);
                        collectAlbumTracks(albumId, album, trackAlbums);
                    }
                }

                JSONObject explicit = source.optJSONObject("artistsInsertions");
                if (explicit != null) {
                    for (Iterator<String> it = explicit.keys(); it.hasNext(); ) {
                        String artistId = it.next();
                        JSONObject entry = explicit.optJSONObject(artistId);
                        if (entry != null && !insertions.containsKey(artistId)) {
                            insertions.put(artistId, entry);
                        }
                    }
                }
                JSONObject artists = source.optJSONObject("artists");
                if (artists != null) {
                    for (Iterator<String> it = artists.keys(); it.hasNext(); ) {
                        String artistId = it.next();
                        JSONObject artist = artists.optJSONObject(artistId);
                        JSONObject fc = artist != null ? artist.optJSONObject("__fckCensor") : null;
                        JSONArray order = fc != null ? fc.optJSONArray("popular") : null;
                        if (order != null && !popular.containsKey(artistId)) {
                            popular.put(artistId, order);
                        }
                    }
                }

                JSONArray sourceStorages = source.optJSONArray("tracksStorages");
                if (sourceStorages == null) {
                    continue;
                }
                List<JSONObject> current = new ArrayList<>();
                for (int j = 0; j < sourceStorages.length(); j++) {
                    JSONObject storage = sourceStorages.optJSONObject(j);
                    if (storage != null) {
                        current.add(storage);
                    }
                }
                storages.addAll(0, current);
            }

            Map<String, String> replacements = new LinkedHashMap<>();
            Map<String, Long> durations = new LinkedHashMap<>();
            for (JSONObject storage : storages) {
                parseStorage(storage, replacements);
                collectDurations(storage, durations);
            }

            Map<String, String> metadata = new LinkedHashMap<>();
            Set<String> ids = new HashSet<>(trackMeta.keySet());
            ids.addAll(replacements.keySet());
            for (String trackId : ids) {
                JSONObject merged = trackMetadata(
                        trackId, trackMeta.get(trackId), durations.get(trackId),
                        trackAlbums.get(trackId), albumMeta);
                if (merged != null) {
                    metadata.put(trackId, merged.toString());
                }
            }

            Map<String, String> listAlbums = new LinkedHashMap<>();
            for (Map.Entry<String, JSONObject> entry : albumMeta.entrySet()) {
                JSONObject album = listAlbum(entry.getKey(), entry.getValue());
                if (album != null) {
                    listAlbums.put(entry.getKey(), album.toString());
                }
            }

            Map<String, String> artistReleases =
                    artistReleases(insertions, popular, trackMeta, albumMeta);

            return new Parsed(
                    Collections.unmodifiableMap(replacements),
                    Collections.unmodifiableMap(titles),
                    Collections.unmodifiableMap(metadata),
                    Collections.unmodifiableMap(listAlbums),
                    Collections.unmodifiableMap(artistReleases),
                    Collections.unmodifiableMap(lyrics));
        } catch (Throwable t) {
            Log.w(Fcensor.TAG, "Cannot parse the replacement list", t);
            return null;
        }
    }

    /** Reads the compact cache written by {@link Fcensor}; no version checks, it is already parsed. */
    static Parsed parseCache(String text) {
        try {
            JSONObject root = new JSONObject(text);
            return new Parsed(
                    Collections.unmodifiableMap(stringMap(root.optJSONObject("replacements"))),
                    Collections.unmodifiableMap(stringMap(root.optJSONObject("titles"))),
                    Collections.unmodifiableMap(stringMap(root.optJSONObject("metadata"))),
                    Collections.unmodifiableMap(stringMap(root.optJSONObject("albums"))),
                    Collections.unmodifiableMap(stringMap(root.optJSONObject("artists"))),
                    Collections.unmodifiableMap(stringMap(root.optJSONObject("lyrics"))));
        } catch (Throwable t) {
            Log.w(Fcensor.TAG, "Cannot read the replacement list cache", t);
            return null;
        }
    }

    /**
     * The API-shaped fields the list knows for a track, in the form of the API's track object:
     * title, artists and cover from the track entry, the duration from the track or its storage,
     * and the album whose track list includes it. Null when there is nothing to add.
     */
    private static JSONObject trackMetadata(String trackId, JSONObject meta, Long duration,
                                            JSONObject placement, Map<String, JSONObject> albums)
            throws Exception {
        JSONObject result = new JSONObject();
        if (meta != null) {
            copy(meta, "title", result);
            copy(meta, "coverUri", result);
            JSONArray artists = meta.optJSONArray("artists");
            if (artists != null && artists.length() > 0) {
                result.put("artists", artists);
            }
            Object metaDuration = meta.opt("durationMs");
            if (metaDuration instanceof Number) {
                duration = ((Number) metaDuration).longValue();
            }
        }
        if (duration != null && duration > 0) {
            result.put("durationMs", duration);
        }
        if (placement != null) {
            String albumId = placement.getString("id");
            JSONObject album = albums.get(albumId);
            JSONObject apiAlbum = new JSONObject();
            apiAlbum.put("id", Long.parseLong(albumId));
            apiAlbum.put("available", true);
            if (album != null) {
                copy(album, "title", apiAlbum);
                copy(album, "coverUri", apiAlbum);
                putYear(album, apiAlbum);
                JSONArray artists = album.optJSONArray("artists");
                if (artists != null && artists.length() > 0) {
                    apiAlbum.put("artists", artists);
                    if (!result.has("artists")) {
                        result.put("artists", artists);
                    }
                }
                if (!result.has("coverUri")) {
                    copy(album, "coverUri", result);
                }
            }
            apiAlbum.put("trackPosition", placement.getJSONObject("trackPosition"));
            result.put("albums", new JSONArray().put(apiAlbum));
        }
        return result.length() == 0 ? null : result;
    }

    /** The first album id the list uses for albums that are not in the catalog. */
    private static final long LIST_ALBUM_BASE = 2_000_000_000L;

    /**
     * An album of the list's own (an id from {@link #LIST_ALBUM_BASE}, so the catalog does not
     * have it) in the API's album shape, with its volumes as track id lists. Null otherwise.
     */
    private static JSONObject listAlbum(String albumId, JSONObject album) throws Exception {
        if (!isNumber(albumId) || albumId.length() > 18 || Long.parseLong(albumId) < LIST_ALBUM_BASE) {
            return null;
        }
        JSONArray volumes = album.optJSONArray("volumes");
        if (volumes == null) {
            return null;
        }
        JSONObject result = new JSONObject();
        result.put("id", albumId);
        copy(album, "title", result);
        copy(album, "coverUri", result);
        putYear(album, result);
        JSONArray artists = album.optJSONArray("artists");
        if (artists != null) {
            result.put("artists", artists);
        }
        JSONArray ids = new JSONArray();
        for (int v = 0; v < volumes.length(); v++) {
            JSONArray volume = volumes.optJSONArray(v);
            JSONArray volumeIds = new JSONArray();
            if (volume != null) {
                for (int i = 0; i < volume.length(); i++) {
                    Object item = volume.opt(i);
                    Object id = volumeItemId(item);
                    if (id != null && id != JSONObject.NULL) {
                        volumeIds.put(String.valueOf(id));
                    }
                }
            }
            ids.put(volumeIds);
        }
        result.put("trackIds", ids);
        return result;
    }

    /**
     * What the list adds to each artist's pages, like {@code postProcessMeta} of the desktop
     * addon: the explicit insertions, then every track and album whose artists the list gives
     * (an album without artists takes the most common artists of its tracks), unless its
     * insertion index is null. Tracks are ordered by the artist's popularity order first.
     */
    private static Map<String, String> artistReleases(
            Map<String, JSONObject> explicit, Map<String, JSONArray> popular,
            Map<String, JSONObject> tracks, Map<String, JSONObject> albums) throws Exception {
        Map<String, JSONArray> trackLists = new LinkedHashMap<>();
        Map<String, JSONArray> albumLists = new LinkedHashMap<>();
        for (Map.Entry<String, JSONObject> entry : explicit.entrySet()) {
            appendReleases(entry.getValue().optJSONArray("tracks"), entry.getKey(), trackLists);
            appendReleases(entry.getValue().optJSONArray("albums"), entry.getKey(), albumLists);
        }
        addReleases(tracks, trackLists, null);
        addReleases(albums, albumLists, tracks);

        Map<String, String> result = new LinkedHashMap<>();
        Set<String> artistIds = new HashSet<>(trackLists.keySet());
        artistIds.addAll(albumLists.keySet());
        for (String artistId : artistIds) {
            JSONObject releases = new JSONObject();
            JSONArray trackList = trackLists.get(artistId);
            if (trackList != null) {
                releases.put("tracks", byPopularity(trackList, popular.get(artistId)));
            }
            JSONArray albumList = albumLists.get(artistId);
            if (albumList != null) {
                releases.put("albums", albumList);
            }
            result.put(artistId, releases.toString());
        }
        return result;
    }

    private static void appendReleases(JSONArray items, String artistId, Map<String, JSONArray> lists)
            throws Exception {
        if (items == null) {
            return;
        }
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            Object id = item != null ? item.opt("releaseId") : null;
            if (id == null || id == JSONObject.NULL) {
                continue;
            }
            JSONObject release = new JSONObject().put("id", String.valueOf(id));
            if (item.opt("index") instanceof Number) {
                release.put("index", item.get("index"));
            }
            addRelease(lists, artistId, release);
        }
    }

    private static void addReleases(Map<String, JSONObject> entries, Map<String, JSONArray> lists,
                                    Map<String, JSONObject> tracks) throws Exception {
        for (Map.Entry<String, JSONObject> entry : entries.entrySet()) {
            JSONObject value = entry.getValue();
            JSONObject fc = value.optJSONObject("__fckCensor");
            if (fc != null && fc.has("insertionIndex") && fc.isNull("insertionIndex")) {
                continue;
            }
            JSONArray artists = value.optJSONArray("artists");
            if ((artists == null || artists.length() == 0) && tracks != null) {
                artists = commonTrackArtists(value, tracks);
            }
            if (artists == null) {
                continue;
            }
            for (int i = 0; i < artists.length(); i++) {
                JSONObject artist = artists.optJSONObject(i);
                String artistId = artist != null ? optString(artist, "id") : null;
                if (artistId == null || artistId.isEmpty()) {
                    continue;
                }
                JSONObject release = new JSONObject().put("id", entry.getKey());
                if (fc != null && fc.opt("insertionIndex") instanceof Number) {
                    release.put("index", fc.get("insertionIndex"));
                }
                addRelease(lists, artistId, release);
            }
        }
    }

    private static void addRelease(Map<String, JSONArray> lists, String artistId, JSONObject release) {
        JSONArray list = lists.get(artistId);
        if (list == null) {
            list = new JSONArray();
            lists.put(artistId, list);
        }
        String id = release.optString("id");
        for (int i = 0; i < list.length(); i++) {
            if (id.equals(list.optJSONObject(i).optString("id"))) {
                return;
            }
        }
        list.put(release);
    }

    /** The artists most of an album's tracks share, for albums the list gives no artists. */
    private static JSONArray commonTrackArtists(JSONObject album, Map<String, JSONObject> tracks) {
        JSONArray volumes = album.optJSONArray("volumes");
        if (volumes == null) {
            return null;
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, JSONArray> byKey = new LinkedHashMap<>();
        for (int v = 0; v < volumes.length(); v++) {
            JSONArray volume = volumes.optJSONArray(v);
            for (int i = 0; volume != null && i < volume.length(); i++) {
                Object item = volume.opt(i);
                Object id = volumeItemId(item);
                JSONObject track = id != null ? tracks.get(String.valueOf(id)) : null;
                JSONArray artists = track != null ? track.optJSONArray("artists") : null;
                if (artists == null || artists.length() == 0) {
                    continue;
                }
                StringBuilder key = new StringBuilder();
                for (int a = 0; a < artists.length(); a++) {
                    JSONObject artist = artists.optJSONObject(a);
                    key.append(artist != null ? artist.opt("id") : "").append(',');
                }
                String k = key.toString();
                counts.put(k, counts.containsKey(k) ? counts.get(k) + 1 : 1);
                byKey.put(k, artists);
            }
        }
        String best = null;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (best == null || entry.getValue() > counts.get(best)) {
                best = entry.getKey();
            }
        }
        return best != null ? byKey.get(best) : null;
    }

    /** The artist's popular tracks first, in that order; the rest keep the list's order. */
    private static JSONArray byPopularity(JSONArray releases, JSONArray order) throws Exception {
        if (order == null || order.length() == 0) {
            return releases;
        }
        Map<String, Integer> rank = new HashMap<>();
        for (int i = 0; i < order.length(); i++) {
            String id = String.valueOf(order.opt(i));
            if (!rank.containsKey(id)) rank.put(id, i);
        }
        List<JSONObject> sorted = new ArrayList<>();
        for (int i = 0; i < releases.length(); i++) {
            sorted.add(releases.getJSONObject(i));
        }
        // A stable sort keeps the list's order among tracks of the same rank.
        Collections.sort(sorted, (a, b) -> Integer.compare(
                rankOf(rank, a.optString("id")), rankOf(rank, b.optString("id"))));
        JSONArray result = new JSONArray();
        for (JSONObject item : sorted) {
            result.put(item);
        }
        return result;
    }

    private static int rankOf(Map<String, Integer> rank, String id) {
        Integer value = rank.get(id);
        return value != null ? value : Integer.MAX_VALUE;
    }

    /** The track id of an album volume entry: a plain id or an object with an id. */
    private static Object volumeItemId(Object item) {
        Object id = item instanceof JSONObject ? ((JSONObject) item).opt("id") : item;
        return id == JSONObject.NULL ? null : id;
    }

    /** The API's album has a year; the list has a release date, which the DTO cannot parse. */
    private static void putYear(JSONObject from, JSONObject to) throws Exception {
        String date = optString(from, "releaseDate");
        if (date != null && date.length() >= 4 && isNumber(date.substring(0, 4))) {
            to.put("year", date.substring(0, 4));
        }
    }

    /** Album volumes list the album's tracks; positions are counted from one, like the API. */
    private static void collectAlbumTracks(String albumId, JSONObject album,
                                           Map<String, JSONObject> result) throws Exception {
        if (!isNumber(albumId) || albumId.length() > 18) {
            return;
        }
        JSONArray volumes = album.optJSONArray("volumes");
        if (volumes == null) {
            return;
        }
        for (int v = 0; v < volumes.length(); v++) {
            JSONArray volume = volumes.optJSONArray(v);
            if (volume == null) {
                continue;
            }
            for (int i = 0; i < volume.length(); i++) {
                Object item = volume.opt(i);
                Object id = volumeItemId(item);
                if (id == null || id == JSONObject.NULL) {
                    continue;
                }
                String trackId = String.valueOf(id);
                if (result.containsKey(trackId)) {
                    continue;
                }
                JSONObject position = new JSONObject();
                position.put("volume", v + 1);
                position.put("index", i + 1);
                JSONObject placement = new JSONObject();
                placement.put("id", albumId);
                placement.put("trackPosition", position);
                result.put(trackId, placement);
            }
        }
    }

    /** Storage entries may carry the duration of the replacement file. */
    private static void collectDurations(JSONObject storage, Map<String, Long> result) {
        JSONArray ids = storage.optJSONArray("trackIds");
        if (ids == null) {
            return;
        }
        for (int i = 0; i < ids.length(); i++) {
            JSONObject item = ids.optJSONObject(i);
            if (item == null) {
                continue;
            }
            Object id = item.opt("id");
            Object duration = item.opt("durationMs");
            if (id != null && id != JSONObject.NULL && duration instanceof Number) {
                String trackId = String.valueOf(id);
                if (!result.containsKey(trackId)) {
                    result.put(trackId, ((Number) duration).longValue());
                }
            }
        }
    }

    private static void copy(JSONObject from, String name, JSONObject to) throws Exception {
        String value = optString(from, name);
        if (value != null && !value.isEmpty()) {
            to.put(name, value);
        }
    }

    private static boolean isNumber(String value) {
        if (value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static void parseStorage(JSONObject storage, Map<String, String> result) {
        String template = optString(storage, "urlTemplate");

        JSONObject explicit = storage.optJSONObject("tracks");
        if (explicit != null) {
            for (Iterator<String> it = explicit.keys(); it.hasNext(); ) {
                String trackId = it.next();
                if (result.containsKey(trackId)) {
                    continue;
                }
                Object value = explicit.opt(trackId);
                if (value == null || value == JSONObject.NULL) {
                    continue;
                }
                String raw;
                Object version = null;
                if (value instanceof JSONObject) {
                    JSONObject object = (JSONObject) value;
                    raw = fromTemplate(template, object.opt("url"));
                    version = object.opt("v");
                } else {
                    raw = fromTemplate(template, value);
                }
                String url = httpsify(withV(raw, version));
                if (url != null) {
                    result.put(trackId, url);
                }
            }
        }

        if (template == null || template.isEmpty()) {
            return;
        }
        JSONArray ids = storage.optJSONArray("trackIds");
        if (ids == null) {
            return;
        }
        for (int i = 0; i < ids.length(); i++) {
            Object item = ids.opt(i);
            if (item == null || item == JSONObject.NULL) {
                continue;
            }
            String trackId;
            Object version = null;
            if (item instanceof JSONObject) {
                JSONObject object = (JSONObject) item;
                Object id = object.opt("id");
                if (id == null || id == JSONObject.NULL) {
                    continue;
                }
                trackId = String.valueOf(id);
                version = object.opt("v");
            } else {
                trackId = String.valueOf(item);
            }
            if (result.containsKey(trackId)) {
                continue;
            }
            String url = httpsify(withV(template.replace("%%", trackId), version));
            if (url != null) {
                result.put(trackId, url);
            }
        }
    }

    /** A number or a path is substituted into the template; a full URL is used as is. */
    private static String fromTemplate(String template, Object raw) {
        if (raw == null || raw == JSONObject.NULL) {
            return null;
        }
        if (raw instanceof Number) {
            return template == null ? null : template.replace("%%", String.valueOf(raw));
        }
        String value = String.valueOf(raw);
        if (value.isEmpty()) {
            return null;
        }
        if (!value.contains("://")) {
            return template == null ? null : template.replace("%%", value);
        }
        return value;
    }

    private static String httpsify(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        return url.contains("://") ? url : "https://" + url;
    }

    /** The file version makes a new file at the same path look new to the player cache. */
    private static String withV(String url, Object version) {
        if (url == null || url.isEmpty() || version == null || version == JSONObject.NULL) {
            return url;
        }
        String value = String.valueOf(version);
        if (value.isEmpty()) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + "v=" + encode(value);
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String optString(JSONObject object, String name) {
        Object value = object.opt(name);
        if (value == null || value == JSONObject.NULL) {
            return null;
        }
        return String.valueOf(value);
    }

    private static Map<String, String> stringMap(JSONObject object) {
        Map<String, String> map = new LinkedHashMap<>();
        if (object == null) {
            return map;
        }
        for (Iterator<String> it = object.keys(); it.hasNext(); ) {
            String key = it.next();
            String value = optString(object, key);
            if (value != null) {
                map.put(key, value);
            }
        }
        return map;
    }

    private static boolean sourceSupported(JSONObject source) {
        Object supported = source.opt("supportedVersions");
        if (supported == null || supported == JSONObject.NULL) {
            return true;
        }

        List<String> constraints = new ArrayList<>();
        if (supported instanceof JSONArray) {
            JSONArray array = (JSONArray) supported;
            for (int i = 0; i < array.length(); i++) {
                constraints.add(String.valueOf(array.opt(i)));
            }
        } else {
            String value = String.valueOf(supported);
            if (value.isEmpty()) {
                return true;
            }
            Collections.addAll(constraints, value.split("&"));
        }

        for (String constraint : constraints) {
            if (!versionSatisfies(COMPAT_VERSION, constraint)) {
                return false;
            }
        }
        return true;
    }

    /** Same semantics as {@code version-utils.ts} in the FckCensor addon. */
    private static boolean versionSatisfies(String actual, String constraint) {
        Matcher matcher = VERSION_CONSTRAINT.matcher(String.valueOf(constraint).trim());
        String op = matcher.matches() ? matcher.group(1) : null;
        String version = matcher.matches() ? matcher.group(2) : "0.0.0";
        if (op == null) {
            op = ">=";
        }
        int cmp = compareVersions(actual, version);
        switch (op) {
            case ">":
                return cmp > 0;
            case ">=":
                return cmp >= 0;
            case "<":
                return cmp < 0;
            case "<=":
                return cmp <= 0;
            case "=":
                return cmp == 0;
            case "!=":
                return cmp != 0;
            case "^":
            case "~": {
                if (cmp < 0) {
                    return false;
                }
                String[] parts = version.split("\\.");
                int major = parts.length > 0 ? number(parts[0]) : 0;
                int minor = parts.length > 1 ? number(parts[1]) : 0;
                int patch = parts.length > 2 ? number(parts[2]) : 0;
                String upper;
                if ("^".equals(op)) {
                    if (major > 0 || parts.length == 1) {
                        upper = (major + 1) + ".0.0";
                    } else if (minor > 0 || parts.length == 2) {
                        upper = "0." + (minor + 1) + ".0";
                    } else {
                        upper = "0.0." + (patch + 1);
                    }
                } else {
                    upper = parts.length == 1 ? (major + 1) + ".0.0" : major + "." + (minor + 1) + ".0";
                }
                return compareVersions(actual, upper) < 0;
            }
            default:
                return false;
        }
    }

    private static int compareVersions(String left, String right) {
        String[] a = left.split("\\.");
        String[] b = right.split("\\.");
        int count = Math.max(a.length, b.length);
        for (int i = 0; i < count; i++) {
            int na = i < a.length ? number(a[i]) : 0;
            int nb = i < b.length ? number(b[i]) : 0;
            if (na != nb) {
                return na < nb ? -1 : 1;
            }
        }
        return 0;
    }

    private static int number(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
