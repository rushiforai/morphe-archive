package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.shared.MusicLibrary;
import app.voidhack.extension.applemusic.shared.LibraryFailure;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Field;
import static app.voidhack.extension.applemusic.shared.MusicReflection.call;
import static app.voidhack.extension.applemusic.shared.MusicReflection.text;

final class SmartPlaylistLibrary implements SmartRules.Metadata {
    private static final Pattern CATALOG_ID = Pattern.compile("[1-9][0-9]{0,18}");
    private final Map<String, Track> byKey = new HashMap<>();
    private final Map<Object, Integer> years = new IdentityHashMap<>();
    private final Map<Object, String> composers = new IdentityHashMap<>();
    private final Map<Long, Object> albums = new HashMap<>();

    // A full Library can contain thousands of songs. Look up each zero-argument getter
    // directly instead of enumerating every public method on every call.
    private static Object get(Object song, String name) throws ReflectiveOperationException {
        return song.getClass().getMethod(name).invoke(song);
    }

    private static String string(Object song, String name) throws ReflectiveOperationException {
        Object value = get(song, name);
        return value == null ? "" : value.toString();
    }

    static Map<Long, String> sources(MusicLibrary music) throws ReflectiveOperationException {
        Map<Long, String> names = new LinkedHashMap<>();
        for (Object playlist : music.playlists()) {
            music.checkCancelled();
            if (playlist == null || Boolean.TRUE.equals(call(playlist, "isFolder"))) continue;
            long pid = (Long) call(playlist, "getPersistentId");
            String title = text(playlist, "getTitle").trim();
            if (pid != 0 && !title.isEmpty()) names.put(pid, title);
        }
        return names;
    }

    static final class Track {
        final Object song;
        final String key;
        final long persistentId;
        final boolean playable;

        String label(String getter) {
            try {
                return string(song, getter);
            } catch (ReflectiveOperationException unavailable) {
                return "";
            }
        }

        private Track(Object song, String key, long persistentId) throws ReflectiveOperationException {
            this.song = song;
            this.key = key;
            this.persistentId = persistentId;
            playable = Boolean.TRUE.equals(get(song, "isAvailable"))
                    && Boolean.TRUE.equals(get(song, "isPlayableContent"));
        }
    }

    static List<Track> allSongs(MusicLibrary music, AtomicBoolean stop) throws ReflectiveOperationException {
        SmartPlaylistLibrary index = new SmartPlaylistLibrary();
        List<String> keys = index.keys(music.songs(), false, stop);
        List<Track> tracks = new ArrayList<>(index.byKey.size());
        for (String key : keys) {
            Track track = index.byKey.remove(key);
            if (track != null) tracks.add(track);
        }
        return tracks;
    }

    static List<Track> read(SmartPlaylist rule, AtomicBoolean stop, long seed)
            throws IOException, ReflectiveOperationException {
        return read(rule, stop, seed, true);
    }

    static List<Track> readUnsorted(SmartPlaylist rule, AtomicBoolean stop, long seed)
            throws IOException, ReflectiveOperationException {
        return read(rule, stop, seed, false);
    }

    static Set<Field> requiredFields(SmartPlaylist rule) {
        Set<Field> fields = rule.snapshot == null
                ? SmartRules.requiredFields(rule.filter(), rule.limit) : EnumSet.noneOf(Field.class);
        if (rule.sort != null && rule.sort.field.requiredMetadataField() != null) {
            fields.add(rule.sort.field.requiredMetadataField());
        }
        return fields;
    }

    static List<Track> read(SmartPlaylist rule, AtomicBoolean stop, long seed, boolean applyDisplaySort)
            throws IOException, ReflectiveOperationException {
        SmartPlaylistLibrary index = new SmartPlaylistLibrary();
        Set<Field> fields = requiredFields(rule);
        MusicLibrary music = new MusicLibrary(stop, index.metadataReader(fields));
        int revision = (Integer) call(music.nativeLibrary, "libraryRevisionNumber");
        Map<Long, Boolean> inputs = new LinkedHashMap<>();
        SmartPlaylist.references(rule.filter(), inputs);
        Map<Long, String> names = inputs.isEmpty() ? Collections.emptyMap() : sources(music);
        Map<Long, List<String>> sources = new LinkedHashMap<>();
        for (Map.Entry<Long, Boolean> entry : inputs.entrySet()) {
            long pid = entry.getKey();
            if (!names.containsKey(pid)) {
                if (rule.snapshot == null) throw new LibraryFailure("missing");
                continue;
            }
            if (rule.snapshot != null && !entry.getValue()) continue;
            sources.put(pid, index.keys(music.playlistSongs(pid), !entry.getValue(), stop));
        }
        List<String> library = rule.snapshot != null || SmartPlaylist.needsLibrary(rule.filter())
                ? index.keys(music.songs(), false, stop) : Collections.emptyList();
        if (fields.contains(Field.GENRE) || fields.contains(Field.YEAR)) index.readAlbums(music, fields);
        if (revision != (Integer) call(music.nativeLibrary, "libraryRevisionNumber")) {
            throw new LibraryFailure("changed");
        }
        music.checkCancelled();
        return index.resolve(rule, library, sources, seed, applyDisplaySort);
    }

    List<String> keys(List<Object> songs, boolean exclusion, AtomicBoolean stop)
            throws ReflectiveOperationException {
        List<String> keys = new ArrayList<>(songs.size());
        for (Object song : songs) {
            if (stop.get()) throw new CancellationException();
            if (song == null) continue;
            long pid = (Long) get(song, "getPersistentId");
            String catalogId = string(song, "getSubscriptionStoreId").trim();
            String key = CATALOG_ID.matcher(catalogId).matches() ? catalogId : pid != 0 ? "pid:" + pid : "";
            if (key.isEmpty()) continue;
            keys.add(key);
            if (exclusion) continue;
            // Keep membership independent from availability. A later playlist may
            // contain a playable copy of a track already seen in an earlier list.
            Track known = byKey.get(key);
            if (known == null || !known.playable) byKey.put(key, new Track(song, key, pid));
        }
        return keys;
    }

    List<Track> resolve(SmartPlaylist rule, List<String> library, Map<Long, List<String>> sources) {
        return resolve(rule, library, sources, 0, true);
    }

    List<Track> resolve(SmartPlaylist rule, List<String> library, Map<Long, List<String>> sources,
                        long seed, boolean applyDisplaySort) {
        List<String> order = rule.select(library, sources, this, seed);
        if (applyDisplaySort && rule.sort != null) {
            List<String> surviving = new ArrayList<>(order.size());
            for (String key : order) if (byKey.containsKey(key)) surviving.add(key);
            order = SmartPlaylist.sortTracks(surviving, rule.sort, this);
        }
        List<Track> result = new ArrayList<>(order.size());
        for (String key : order) {
            Track track = byKey.get(key);
            if (track != null) result.add(track);
        }
        return result;
    }

    // Apple's Song converter copies composer only for showComposerAsArtist, and year only
    // for music videos. Read the same SVItem properties while its handle is still valid.
    MusicLibrary.ItemVisitor metadataReader(Set<Field> fields) {
        boolean year = fields.contains(Field.YEAR), composer = fields.contains(Field.COMPOSER);
        if (!year && !composer) return null;
        return (song, entity) -> {
            if (year) {
                int value = (Integer) call(entity, "get32BitNumericProperty", 209);
                if (value > 0) years.put(song, value);
            }
            if (composer) {
                // The converter takes ownership of the returned DataPtr and releases it.
                Object data = call(entity, "getDataProperty", 805);
                if (data != null) {
                    String name = (String) MusicReflection.invoke(MusicLibrary.ENTITY_CONVERTER, "m", data);
                    if (name != null && !name.isEmpty()) composers.put(song, name);
                }
            }
        };
    }

    // Songs returned by the library converter can lack the year and genre exposed on their album.
    private void readAlbums(MusicLibrary music, Set<Field> fields) throws ReflectiveOperationException {
        Set<Long> ids = new HashSet<>();
        for (Track track : byKey.values()) {
            if (!fields.contains(Field.GENRE) && years.containsKey(track.song)) continue;
            long id = (Long) get(track.song, "getCollectionPersistentId");
            if (id != 0) ids.add(id);
        }
        if (ids.isEmpty()) return;
        Object params = call(MusicReflection.create(MusicReflection.binding("N6.a$b", "mw$b")), "a");
        try (MusicReflection.Handle query = new MusicReflection.Handle(call(params, "i"));
             MusicReflection.Handle response = new MusicReflection.Handle(
                     call(music.nativeLibrary, "queryAlbumsFromLibrary", query.value))) {
            Object result = response.get();
            int count = (Integer) call(result, "numOfItems");
            for (long id : ids) {
                music.checkCancelled();
                int index = (Integer) call(result, "indexAtPersistentID", id);
                if (index < 0 || index >= count) continue;
                try (MusicReflection.Handle entity = new MusicReflection.Handle(call(result, "getItemAtIdx", index))) {
                    albums.put(id, MusicReflection.invoke(MusicLibrary.ENTITY_CONVERTER, "b", entity.value));
                }
            }
        }
    }

    private Object album(Object song, String getter) throws ReflectiveOperationException {
        Object album = albums.get((Long) get(song, "getCollectionPersistentId"));
        return album == null ? null : get(album, getter);
    }

    @Override public Object value(String key, Field field) {
        Object song = byKey.get(key).song;
        try {
            switch (field) {
                case TITLE: return get(song, "getTitle");
                case ARTIST: return get(song, "getArtistName");
                case ALBUM: return get(song, "getCollectionName");
                case COMPOSER:
                    String composer = composers.get(song);
                    return composer != null ? composer : get(song, "getComposerName");
                case GENRE: return album(song, "getGenreName");
                case YEAR:
                    Integer itemYear = years.get(song);
                    if (itemYear != null) return itemYear.longValue();
                    Object raw = get(song, "getReleaseYear");
                    if (raw == null || raw.toString().isEmpty() || "0".equals(raw.toString())) {
                        raw = album(song, "getReleasedYear");
                    }
                    if (raw == null) return null;
                    long year = Long.parseLong(raw.toString());
                    return year > 0 ? year : null;
                case PLAYS: return get(song, "getPlayCount");
                case DURATION:
                    long duration = (Long) get(song, "getPlaybackDuration");
                    return duration > 0 ? duration : null;
                case ADDED:
                case PLAYED:
                    Date date = (Date) get(song, field == Field.ADDED ? "getDateAdded" : "getDatePlayed");
                    return date != null && date.getTime() > 978307200000L ? date.getTime() : null;
                case FAVORITE: return Integer.valueOf(2).equals(get(song, "getLikeState"));
                case DOWNLOADED: return get(song, "isDownloaded");
                case EXPLICIT: return get(song, "isExplicit");
                default: throw new IllegalArgumentException(field.name());
            }
        } catch (ReflectiveOperationException | NumberFormatException unavailable) {
            return null;
        }
    }

    @Override public long bytes(String key) {
        try {
            return (Long) get(byKey.get(key).song, "getFileSize");
        } catch (ReflectiveOperationException unavailable) {
            return 0;
        }
    }
}
