/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import app.morphe.extension.music.patches.downloads.MixEngine.Play;
import app.morphe.extension.music.patches.downloads.MixEngine.Song;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * What the mixes are made from, read from the stores of the stream downloads, and what the mixes keep: the smart
 * mixes the user saved and the order of the mix started last, which a restarted app needs to show its queue again.
 */
final class MixLibrary {
    private static final String PREFERENCES = "rvx_mixes";
    private static final String RULES = "rules";
    private static final String QUEUE = "queue";
    private static final String QUEUE_TITLE = "queue_title";

    /**
     * The downloads at one moment. {@code songs} are in the order of the songs lists, {@code albums} are the track
     * lists of the downloaded albums cut to the songs that can play, {@code lists} names every downloaded playlist
     * and album that holds one of the songs, {@code plays} is empty while the listening history is off, and
     * {@code storedPlays} counts the songs the history holds plays of, on or off.
     */
    record Snapshot(List<Song> songs, List<List<String>> albums, Map<String, String> lists,
                    Map<String, Play> plays, int storedPlays) {
        @Nullable
        Song song(String id) {
            for (Song song : songs) {
                if (song.id().equals(id)) return song;
            }
            return null;
        }
    }

    private MixLibrary() {}

    /** Reads the downloads. Off the main thread. */
    static Snapshot load() {
        Utils.verifyOffMainThread();
        List<OfflineWatchNext.Item> items = OfflineReplay.queueOf(OfflineReplay.MIX);
        Map<String, List<String>> tracks;
        synchronized (PlaylistSync.MUTATION) {
            tracks = OfflineCopyStore.copyTrackLists();
        }
        Map<String, Long> storedAt = new HashMap<>();
        for (OfflineCopyMetadata copy : OfflineCopyStore.copiesWithData()) {
            storedAt.put(copy.videoId(), copy.storedAt());
        }

        Map<String, String> titles = new LinkedHashMap<>();
        Set<String> albums = new HashSet<>();
        for (OfflineSourceStore.Source source : OfflineCopyStore.sources()) {
            titles.put(source.id(), source.title());
            if (source.kind() == OfflineSourceStore.Kind.ALBUM) albums.add(source.id());
        }
        return snapshot(items, tracks, storedAt, titles, albums, MixHistory.plays(), MixHistory.stored());
    }

    /**
     * @param items    The downloaded songs that can play.
     * @param tracks   The song ids of every downloaded list, by list id.
     * @param storedAt When each copy was stored, by song id.
     * @param titles   The title of every downloaded list that still has a copy, by list id; empty while unknown.
     * @param albums   The ids of the lists that are albums.
     */
    static Snapshot snapshot(List<OfflineWatchNext.Item> items, Map<String, List<String>> tracks,
                             Map<String, Long> storedAt, Map<String, String> titles, Set<String> albums,
                             Map<String, Play> plays, int storedPlays) {
        Set<String> playable = new HashSet<>();
        for (OfflineWatchNext.Item item : items) playable.add(item.videoId());

        Map<String, Set<String>> listsOf = new HashMap<>();
        Map<String, String> albumOf = new HashMap<>();
        Map<String, String> lists = new LinkedHashMap<>();
        List<List<String>> albumTracks = new ArrayList<>();
        Set<List<String>> heldAlbums = new HashSet<>();
        for (Map.Entry<String, String> list : titles.entrySet()) {
            String listId = list.getKey();
            boolean album = albums.contains(listId);
            List<String> held = new ArrayList<>();
            for (String id : tracks.getOrDefault(listId, List.of())) {
                if (!playable.contains(id) || held.contains(id)) continue;
                held.add(id);
                listsOf.computeIfAbsent(id, key -> new HashSet<>()).add(listId);
                if (album && !list.getValue().isEmpty()) albumOf.putIfAbsent(id, list.getValue());
            }
            if (held.isEmpty()) continue;
            // An album is remembered under its page and under its audio playlist: one of the two is enough.
            boolean twin = album && !heldAlbums.add(held);
            if (!list.getValue().isEmpty() && !twin) lists.put(listId, list.getValue());
            if (album && held.size() > 1 && !twin) albumTracks.add(held);
        }

        List<Song> songs = new ArrayList<>(items.size());
        for (OfflineWatchNext.Item item : items) {
            String id = item.videoId();
            String album = item.album().isEmpty() ? albumOf.getOrDefault(id, "") : item.album();
            songs.add(new Song(id, item.title(), item.artist(), album, item.durationMs(),
                    storedAt.getOrDefault(id, 0L), listsOf.getOrDefault(id, Set.of())));
        }
        return new Snapshot(songs, albumTracks, lists, plays, storedPlays);
    }

    /** Starts the offline radio of a downloaded song, from any thread. */
    static void startRadio(String songId) {
        Utils.runOnBackgroundThread(() -> {
            try {
                Snapshot library = load();
                Song seed = library.song(OfflineReplay.canonicalCopyId(songId));
                List<String> order = seed == null ? List.<String>of()
                        : MixEngine.radio(library.songs(), seed.id(), new Random(), MixEngine.DEFAULT_SONGS);
                String title = seed == null ? "" : str("morphe_music_mixes_radio_of", seed.title());
                Utils.runOnMainThread(() -> play(title, order));
            } catch (Exception ex) {
                Logger.printException(() -> "MixLibrary: could not start the radio of " + songId, ex);
            }
        });
    }

    /** Starts the mix and says why when it cannot. On the main thread. */
    static boolean play(String title, List<String> order) {
        if (order.isEmpty()) {
            Utils.showToastShort(str("morphe_music_mixes_empty"));
            return false;
        }
        if (OfflineReplay.playMix(title, order)) return true;

        Utils.showToastShort(str("morphe_music_offline_library_not_ready"));
        return false;
    }

    static List<MixRule> rules() {
        return MixRule.decode(store().getString(RULES, null));
    }

    static void saveRules(List<MixRule> rules) {
        try {
            store().edit().putString(RULES, MixRule.encode(rules)).apply();
        } catch (JSONException ex) {
            Logger.printException(() -> "MixLibrary: could not save the smart mixes", ex);
        }
    }

    static void rememberQueue(String title, List<String> order) {
        store().edit().putString(QUEUE, String.join(",", order)).putString(QUEUE_TITLE, title).apply();
    }

    /** The order of the mix started last, or none. */
    static List<String> lastQueue() {
        String queue = store().getString(QUEUE, "");
        return queue.isEmpty() ? List.of() : List.of(queue.split(","));
    }

    static String lastTitle() {
        return store().getString(QUEUE_TITLE, "");
    }

    private static SharedPreferences store() {
        return Utils.getContext().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
