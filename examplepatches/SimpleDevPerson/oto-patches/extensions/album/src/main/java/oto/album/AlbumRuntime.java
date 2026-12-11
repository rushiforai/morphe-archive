package oto.album;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.piyush.music.models.DetailSection;
import com.piyush.music.models.SectionType;
import com.piyush.music.models.Song;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.io.IOException;
import org.json.JSONException;

public final class AlbumRuntime {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService MATCH = Executors.newSingleThreadExecutor();
    private static final ExecutorService LOOKUP = Executors.newSingleThreadExecutor();
    private static final Map<Object, Page> PAGES = new IdentityHashMap<>();
    private static final Map<Tracklist.Credit, List<Tracklist.CatalogTrack>> CATALOG = new LinkedHashMap<>(16, .75f, true);
    private static final Set<Tracklist.Credit> IN_FLIGHT = new HashSet<>();
    private static final Map<Tracklist.Credit, Long> NEXT_LOOKUP = new LinkedHashMap<>();
    private static final int CATALOG_SIZE = 64;
    private static SharedPreferences disk;

    private AlbumRuntime() {}

    public static void attach(Object fragment, Object adapter, List<?> rows, boolean downloadMetadata) {
        detach(fragment);
        try {
            Class<?> type = fragment.getClass();
            Bundle args = (Bundle) type.getMethod("getArguments").invoke(fragment);
            if (args == null) return;
            String album = args.getString("albumName"), artist = args.getString("albumArtistName");
            Tracklist.Credit key = new Tracklist.Credit(album, artist);
            if (!key.valid()) return;
            Field albumSongs = type.getField("a\u031c");
            List<?> original = (List<?>) albumSongs.get(fragment);
            ArrayList<Song> songs = new ArrayList<>(original.size());
            for (Object song : original) songs.add((Song) song);
            if (songs.isEmpty()) return;
            Page page = new Page(fragment, adapter, key, rows, songs, albumSongs);
            PAGES.put(fragment, page);
            if (disk == null) {
                Context context = (Context) type.getMethod("requireContext").invoke(fragment);
                disk = context.getApplicationContext().getSharedPreferences("oto_album_tracklists", Context.MODE_PRIVATE);
            }
            List<Tracklist.CatalogTrack> catalog = CATALOG.get(key);
            Log.d("OtoAlbumTracks", "Album aperto, tracce locali: " + songs.size() + ", tracklist in cache: " + (catalog != null));
            if (catalog != null) page.update(catalog);
            else checkCache(page, album, artist, downloadMetadata);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Oto's original local rows have already been submitted.
            Log.w("OtoAlbumTracks", "Collegamento alla scheda album: " + ignored.getClass().getSimpleName());
        }
    }

    public static void detach(Object fragment) {
        Page page = PAGES.remove(fragment);
        if (page != null) page.closed = true;
    }

    static void publish(String title, String artist, List<Tracklist.CatalogTrack> incoming) {
        Tracklist.Credit key = new Tracklist.Credit(title, artist);
        if (!key.valid()) return;
        List<Tracklist.CatalogTrack> tracks = new ArrayList<>(incoming.size());
        for (Tracklist.CatalogTrack track : incoming) {
            tracks.add(Tracklist.normalize(track.artist).isEmpty()
                    ? new Tracklist.CatalogTrack(track.title, artist, track.disc, track.number, track.duration) : track);
        }
        MAIN.post(() -> save(key, tracks));
    }

    private static void save(Tracklist.Credit key, List<Tracklist.CatalogTrack> tracks) {
        store(key, tracks);
        SharedPreferences preferences = disk;
        if (preferences != null) MATCH.execute(() -> TracklistCache.write(preferences, key, tracks, CATALOG_SIZE));
    }

    private static void store(Tracklist.Credit key, List<Tracklist.CatalogTrack> tracks) {
        CATALOG.put(key, tracks);
        if (CATALOG.size() > CATALOG_SIZE) CATALOG.remove(CATALOG.keySet().iterator().next());
        for (Page page : PAGES.values()) {
            if (page.key.equals(key)) page.update(tracks);
        }
    }

    private static void checkCache(Page page, String album, String artist, boolean downloadMetadata) {
        SharedPreferences preferences = disk;
        MATCH.execute(() -> {
            List<Tracklist.CatalogTrack> cached = TracklistCache.read(preferences, page.key);
            MAIN.post(() -> {
                if (page.closed || CATALOG.containsKey(page.key)) return;
                if (!cached.isEmpty()) store(page.key, cached);
                else if (downloadMetadata) lookupIfMissing(page, album, artist);
            });
        });
    }

    private static void lookupIfMissing(Page page, String album, String artist) {
        long now = SystemClock.elapsedRealtime();
        if (NEXT_LOOKUP.getOrDefault(page.key, 0L) > now || !IN_FLIGHT.add(page.key)) return;
        LOOKUP.execute(() -> {
            List<Tracklist.CatalogTrack> tracks = Collections.emptyList();
            try {
                tracks = lookup(page.songs, album, artist);
            } finally {
                List<Tracklist.CatalogTrack> result = tracks;
                MAIN.post(() -> {
                    IN_FLIGHT.remove(page.key);
                    if (CATALOG.containsKey(page.key)) return;
                    if (!result.isEmpty()) {
                        save(page.key, result);
                    } else {
                        NEXT_LOOKUP.put(page.key, SystemClock.elapsedRealtime() + 30_000);
                        if (NEXT_LOOKUP.size() > CATALOG_SIZE) {
                            NEXT_LOOKUP.remove(NEXT_LOOKUP.keySet().iterator().next());
                        }
                    }
                });
            }
        });
    }

    private static List<Tracklist.CatalogTrack> lookup(List<Song> songs, String album, String artist) {
        Song first = songs.get(0);
        int trackTotal = first.getTrackTotal();
        if (songs.stream().anyMatch(song -> song.getDiscNumber() > 1)) trackTotal = 0;
        List<Tracklist.LocalTrack> local = new ArrayList<>(songs.size());
        for (Song song : songs) local.add(model(song));
        try {
            List<Tracklist.CatalogTrack> tracks = MusicBrainz.find(album, artist, first.getYear(), trackTotal,
                    local, Thread.currentThread()::isInterrupted);
            Log.d("OtoAlbumTracks", "Tracce ricevute da MusicBrainz: " + tracks.size());
            return tracks;
        } catch (MusicBrainz.HttpError error) {
            Log.w("OtoAlbumTracks", "Catalogo MusicBrainz non disponibile: HTTP " + error.status);
        } catch (IOException | JSONException error) {
            Log.w("OtoAlbumTracks", "Catalogo MusicBrainz non disponibile: " + error.getClass().getSimpleName());
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
        return Collections.emptyList();
    }

    // Keep album-scoped actions, including editing and deletion, scoped to the real album.
    public static List<?> albumMenuSongs(Object fragment, List<?> playable, MenuItem action) {
        Page page = PAGES.get(fragment);
        if (page == null) return playable;
        switch (action.getItemId()) {
            case 0x7f0a04cf: // play
            case 0x7f0a05bb: // shuffle
            case 0x7f0a04d3: // play_next
            case 0x7f0a0083: // add_to_playing_queue
            case 0x7f0a0084: // add_to_playlist
                return playable;
            default:
                return page.songs;
        }
    }

    public static String trackNumber(Object adapter, Object row, String original) {
        for (Page page : PAGES.values()) {
            if (page.adapter != adapter) continue;
            Integer number = page.singleNumbers.get(row);
            return number == null ? original : number.toString();
        }
        return original;
    }

    private static List<?> library(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> repository = Class.forName("j߬", false, loader);
        Object singleton = repository.getField("a\u030d").get(null);
        if (singleton == null) return Collections.emptyList();
        Object liveData = repository.getField("a\u0308").get(singleton);
        Object snapshot = liveData.getClass().getMethod("a\u0316").invoke(liveData);
        return snapshot instanceof List<?> ? (List<?>) snapshot : Collections.emptyList();
    }

    private static Tracklist.LocalTrack model(Song song) {
        return new Tracklist.LocalTrack(song.getId(), song.getTitle(), song.getArtistName(), song.getDiscNumber(),
                song.getTrackNumber(), song.getDuration());
    }

    private static final class Page {
        final Object fragment, adapter;
        final Tracklist.Credit key;
        final List<?> rows;
        final List<Song> songs;
        final Field playback;
        final Method submit;
        Map<Object, Integer> singleNumbers = new IdentityHashMap<>();
        volatile boolean closed;
        int revision;

        Page(Object fragment, Object adapter, Tracklist.Credit key, List<?> rows, List<Song> songs, Field playback)
                throws ReflectiveOperationException {
            this.fragment = fragment;
            this.adapter = adapter;
            this.key = key;
            this.rows = rows;
            this.songs = songs;
            this.playback = playback;
            this.submit = adapter.getClass().getMethod("a\u0327", List.class, Runnable.class);
        }

        void update(List<Tracklist.CatalogTrack> catalog) {
            int current = ++revision;
            MATCH.execute(() -> {
                if (closed) return;
                try {
                    Result result = match(catalog);
                    MAIN.post(() -> {
                        if (!closed && revision == current) apply(result);
                    });
                } catch (RuntimeException ignored) {
                    // This page can continue to show Oto's native list.
                    Log.w("OtoAlbumTracks", "Lettura della libreria: " + ignored.getClass().getSimpleName());
                }
            });
        }

        private Result match(List<Tracklist.CatalogTrack> catalog) {
            List<Tracklist.LocalTrack> album = new ArrayList<>(songs.size());
            Map<Long, Integer> indices = new HashMap<>();
            for (Song song : songs) {
                indices.putIfAbsent(song.getId(), album.size());
                album.add(model(song));
            }
            Map<Long, Song> localFiles = new HashMap<>();
            List<Tracklist.Addition> additions = Tracklist.additions(catalog, album,
                    titles -> findLocalFiles(titles, indices, localFiles));
            Log.d("OtoAlbumTracks", "Righe da aggiungere: " + additions.size());
            if (additions.isEmpty()) return new Result(rows, songs);
            return merge(additions, indices, localFiles);
        }

        private List<Tracklist.LocalTrack> findLocalFiles(Set<String> titles, Map<Long, Integer> indices,
                                                          Map<Long, Song> localFiles) {
            List<?> snapshot;
            try {
                snapshot = library(fragment.getClass().getClassLoader());
            } catch (ReflectiveOperationException error) {
                Log.w("OtoAlbumTracks", "Lettura della libreria: " + error.getClass().getSimpleName());
                return Collections.emptyList();
            }
            List<Tracklist.LocalTrack> localTracks = new ArrayList<>();
            for (Object row : snapshot) {
                if (closed) break;
                if (!(row instanceof Song)) continue;
                Song song = (Song) row;
                if (indices.containsKey(song.getId()) || song.isDeleted()) continue;
                if (!titles.contains(Tracklist.normalize(song.getTitle()))) continue;
                if (localFiles.putIfAbsent(song.getId(), song) == null) localTracks.add(model(song));
            }
            return localTracks;
        }

        private Result merge(List<Tracklist.Addition> additions, Map<Long, Integer> indices, Map<Long, Song> localFiles) {
            Result result = new Result();
            Map<Integer, List<Object>> insert = new HashMap<>();
            Map<Integer, List<Song>> play = new HashMap<>();
            for (Tracklist.Addition addition : additions) {
                Object row;
                if (addition.local == null) {
                    row = new Missing(addition.track);
                } else {
                    Song local = localFiles.get(addition.local.id);
                    row = new DetailSection.SongSection(local);
                    result.numbers.put(row, addition.track.number);
                    play.computeIfAbsent(addition.before, ignored -> new ArrayList<>()).add(local);
                }
                insert.computeIfAbsent(addition.before, ignored -> new ArrayList<>()).add(row);
            }
            List<Object> merged = new ArrayList<>();
            Set<Integer> displayed = new HashSet<>();
            int afterTracks = -1;
            for (Object row : rows) {
                if (row instanceof DetailSection.SongSection) {
                    Song song = ((DetailSection.SongSection) row).getSong();
                    Integer index = indices.get(song.getId());
                    if (index != null) {
                        displayed.add(index);
                        List<Object> pending = insert.remove(index);
                        if (pending != null) merged.addAll(pending);
                    }
                    merged.add(row);
                    afterTracks = merged.size();
                } else {
                    merged.add(row);
                }
            }
            List<Object> tail = new ArrayList<>();
            for (int i = 0; i <= songs.size(); i++) {
                List<Object> remaining = insert.get(i);
                if (remaining != null) tail.addAll(remaining);
                List<Song> pending = play.get(i);
                if (pending != null) result.playable.addAll(pending);
                if (i < songs.size()) {
                    Song song = songs.get(i);
                    result.playable.add(song);
                    if (!displayed.contains(i)) tail.add(new DetailSection.SongSection(song));
                }
            }
            if (afterTracks >= 0) merged.addAll(afterTracks, tail);
            result.rows.addAll(merged);
            return result;
        }

        private void apply(Result result) {
            try {
                playback.set(fragment, result.playable);
                singleNumbers = result.numbers;
                submit.invoke(adapter, result.rows, null);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Preserve the local album if the native adapter cannot apply the result.
                Log.w("OtoAlbumTracks", "Aggiornamento della lista: " + ignored.getClass().getSimpleName());
                try { playback.set(fragment, songs); }
                catch (IllegalAccessException ignoredAgain) {}
                singleNumbers.clear();
            }
        }
    }

    private static final class Result {
        final List<Object> rows = new ArrayList<>();
        final List<Song> playable = new ArrayList<>();
        final Map<Object, Integer> numbers = new IdentityHashMap<>();

        Result() {}
        Result(List<?> rows, List<Song> songs) {
            this.rows.addAll(rows);
            playable.addAll(songs);
        }
    }

    public static final class Missing extends DetailSection {
        private final Tracklist.CatalogTrack track;

        Missing(Tracklist.CatalogTrack track) {
            super(SectionType.DiscSeparator, null);
            this.track = track;
        }
    }

    public static View missingView(ViewGroup parent) {
        View row = LayoutInflater.from(parent.getContext()).inflate(0x7f0d00c7, parent, false);
        row.findViewById(0x7f0a0339).setVisibility(View.GONE);
        row.findViewById(0x7f0a03e9).setVisibility(View.INVISIBLE);
        row.setAlpha(.68f);
        return row;
    }

    public static void bindMissing(View view, Object row) {
        Tracklist.CatalogTrack track = ((Missing) row).track;
        view.setOnClickListener(clicked -> MissingTrackLinks.open(clicked, track));
        TextView number = view.findViewById(0x7f0a06c3);
        TextView title = view.findViewById(0x7f0a06a6);
        String unavailable = view.getResources().getConfiguration().getLocales().get(0).getLanguage().equals("it")
                ? "Non disponibile" : "Unavailable";
        number.setText(Integer.toString(track.number));
        title.setContentDescription(track.title + ", " + track.artist + ", " + unavailable);
        try {
            title.getClass().getMethod("a\u0312", CharSequence.class, CharSequence.class, String.class)
                    .invoke(title, track.title, track.artist, unavailable);
        } catch (ReflectiveOperationException error) {
            Log.w("OtoAlbumTracks", "Titolo della traccia: " + error.getClass().getSimpleName());
        }
    }
}
