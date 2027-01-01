package app.voidhack.extension.applemusic.recommendations;

import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.shared.MusicLibrary;
import app.voidhack.extension.applemusic.shared.AmpCatalog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

import static app.voidhack.extension.applemusic.shared.MusicReflection.binding;
import static app.voidhack.extension.applemusic.shared.MusicReflection.call;
import static app.voidhack.extension.applemusic.shared.MusicReflection.create;
import static app.voidhack.extension.applemusic.shared.MusicReflection.invoke;
import static app.voidhack.extension.applemusic.shared.MusicReflection.text;

final class RecommendationHistory {
    private static final Pattern CATALOG_ID = Pattern.compile("[1-9][0-9]{0,18}");
    // Apple converts a missing native date (zero seconds since 2001) to this Date.
    private static final long APPLE_EPOCH_MILLIS = 978307200000L;

    private RecommendationHistory() {}

    static String load(AtomicBoolean cancelled, ListeningProfile profile)
            throws IOException, ReflectiveOperationException {
        if (cancelled.get()) throw new CancellationException();
        List<Track> tracks = new ArrayList<>();
        MusicLibrary library = null;
        try {
            library = new MusicLibrary(cancelled);
            library.forEachHistorySong(song -> addSong(tracks, song, true));
        } catch (IOException | ReflectiveOperationException ignored) {
            // Apple can supply recent tracks even before the local library is ready.
        }
        if (library != null) fillAlbumGenres(library, tracks);
        if (tracks.isEmpty() || tracks.stream().anyMatch(track -> track.genre.isEmpty() || track.artist.isEmpty())) {
            try {
                byte[] bytes = new AmpCatalog(cancelled).ampGet("recent_tracks", RecentPlayback.url(false, 0));
                mergeRecent(tracks, new JSONObject(new String(bytes, StandardCharsets.UTF_8)).getJSONArray("data"));
            } catch (IOException | JSONException failure) {
                if (library == null) throw new IOException("recent_tracks", failure);
            }
        }
        if (tracks.isEmpty() && library != null) {
            for (Object song : library.songs()) {
                library.checkCancelled();
                addSong(tracks, song, false);
            }
            fillAlbumGenres(library, tracks);
        }
        for (Track track : tracks) {
            if (cancelled.get()) throw new CancellationException();
            profile.add(track.id, track.artist, track.title, track.genre, track.plays, track.lastPlayed);
        }
        if (library != null) {
            try {
                Object bag = library.library.getClass().getField("z").get(library.library);
                Object country = call(bag, "call", "countryCode");
                if (country instanceof String && ((String) country).matches("[a-zA-Z]{2}")) return (String) country;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // The store bag may not be populated before sign-in.
            }
        }
        return Locale.getDefault().getCountry();
    }

    private static void addSong(List<Track> tracks, Object song, boolean history)
            throws ReflectiveOperationException {
        if (song == null || !"com.apple.android.music.model.Song".equals(song.getClass().getName())) return;
        Date date = (Date) call(song, "getDatePlayed");
        long lastPlayed = date != null && date.getTime() > APPLE_EPOCH_MILLIS ? date.getTime() : 0;
        // Each history row represents one play, even when the song has no library counters.
        long plays = history ? 1 : (Long) call(song, "getPlayCount");
        if (plays <= 0 && lastPlayed == 0) return;
        String artist = text(song, "getArtistName").trim();
        String id = text(song, "getSubscriptionStoreId").trim();
        if (!CATALOG_ID.matcher(id).matches()) id = "";
        long album = (Long) call(song, "getCollectionPersistentId");
        tracks.add(new Track(id, artist, text(song, "getTitle"), album, Math.max(1, plays), lastPlayed));
    }

    private static void fillAlbumGenres(MusicLibrary library, List<Track> tracks) {
        Map<Long, String> genres = new HashMap<>();
        for (Track track : tracks) {
            if (track.album != 0) genres.put(track.album, "");
        }
        if (genres.isEmpty()) return;
        try {
            Object params = call(create(binding("N6.a$b", "mw$b")), "a");
            try (MusicReflection.Handle nativeParams = new MusicReflection.Handle(call(params, "i"));
                 MusicReflection.Handle results = new MusicReflection.Handle(
                         call(library.nativeLibrary, "queryAlbumsFromLibrary", nativeParams.value))) {
                Object result = results.get();
                int count = (Integer) call(result, "numOfItems");
                for (Map.Entry<Long, String> entry : genres.entrySet()) {
                    library.checkCancelled();
                    int index = (Integer) call(result, "indexAtPersistentID", entry.getKey());
                    if (index < 0 || index >= count) continue;
                    try (MusicReflection.Handle entity = new MusicReflection.Handle(call(result, "getItemAtIdx", index))) {
                        Object album = invoke(MusicLibrary.ENTITY_CONVERTER, "b", entity.value);
                        if (album != null) entry.setValue(text(album, "getGenreName").trim());
                    }
                }
            }
        } catch (ReflectiveOperationException ignored) {
            // Album metadata is optional. Keep every play already collected.
        }
        for (Track track : tracks) track.genre = genres.getOrDefault(track.album, "");
    }

    private static void mergeRecent(List<Track> tracks, JSONArray data) {
        Map<String, List<Track>> local = new HashMap<>();
        for (Track track : tracks) {
            if (!track.id.isEmpty()) local.computeIfAbsent(track.id, id -> new ArrayList<>()).add(track);
        }
        for (int i = 0; i < data.length(); i++) {
            JSONObject song = data.optJSONObject(i);
            if (song == null || !"songs".equals(song.optString("type"))) continue;
            String id = song.optString("id");
            JSONObject attrs = song.optJSONObject("attributes");
            if (!CATALOG_ID.matcher(id).matches() || attrs == null) continue;
            JSONArray genres = attrs.optJSONArray("genreNames");
            String genre = genres == null || genres.isNull(0) ? "" : genres.optString(0).trim();
            String artist = attrs.isNull("artistName") ? "" : attrs.optString("artistName").trim();
            List<Track> matches = local.get(id);
            if (matches != null) {
                for (Track track : matches) {
                    if (track.genre.isEmpty()) track.genre = genre;
                    if (track.artist.isEmpty()) track.artist = artist;
                }
                continue;
            }
            Track track = new Track(id, artist, attrs.optString("name", ""), 0, 1, 0);
            track.genre = genre;
            tracks.add(track);
        }
    }

    private static final class Track {
        final String id, title;
        final long album, plays, lastPlayed;
        String artist;
        String genre = "";

        Track(String id, String artist, String title, long album, long plays, long lastPlayed) {
            this.id = id;
            this.title = title;
            this.artist = artist;
            this.album = album;
            this.plays = plays;
            this.lastPlayed = lastPlayed;
        }
    }
}
