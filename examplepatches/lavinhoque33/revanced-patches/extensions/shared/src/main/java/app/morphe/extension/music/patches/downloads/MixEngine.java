/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The mixes made from the downloads: each one is an ordered list of song ids chosen from what is already stored. A
 * mix never downloads and never asks the network; it knows a song by what its copy recorded (artist, album, length,
 * the day it was stored), by the downloaded playlists and albums that hold it, and by the plays the listening history
 * counted, when the user turned that on.
 */
final class MixEngine {
    /** The songs of a mix when nothing else sizes it. */
    static final int DEFAULT_SONGS = 50;
    /** A mix is a queue the app builds song by song while online, so it stays short enough to build. */
    static final int MAX_SONGS = 100;
    /** How many songs pass before an artist returns, while another artist can be taken. */
    static final int ARTIST_GAP = 2;
    static final long DAY_MS = 86_400_000L;
    static final long FORGOTTEN_AFTER_MS = 60 * DAY_MS;
    static final long FRESH_AFTER_MS = 7 * DAY_MS;
    static final int FAVORITE_PLAYS = 3;
    /** How far a road trip mix may end from the asked length. */
    static final long TRIP_SLACK_MS = 90_000L;

    private static final int SHARED_ARTIST = 4;
    private static final int SHARED_ALBUM = 2;
    private static final int SHARED_LIST = 2;
    private static final int SHARED_LISTS_COUNTED = 3;
    /** A comma, an ampersand, or feat/ft as a word of its own: "Feather" and "Daft Punk" are not split. */
    private static final Pattern ARTIST_SEPARATOR = Pattern.compile("\\s*(?:,|&|\\b(?:feat|ft)\\b\\.?)\\s*",
            Pattern.CASE_INSENSITIVE);

    /** A downloaded song. {@code album} is empty when unknown; {@code lists} are the downloaded lists that hold it. */
    record Song(String id, String title, String artist, String album, long durationMs, long storedAt,
                Set<String> lists) {}

    /** The plays the listening history counted for a song. */
    record Play(int count, long lastPlayedAt) {
        static final Play NONE = new Play(0, 0);
    }

    /** An artist of the downloads, for a list to choose from. */
    record Artist(String key, String name, int songs) {}

    private MixEngine() {}

    /** The artists a song credits, lower case: "A, B & C feat. D" names four. */
    static List<String> artistsOf(String artist) {
        List<String> names = new ArrayList<>(2);
        for (String part : ARTIST_SEPARATOR.split(artist)) {
            String name = part.trim().toLowerCase(Locale.ROOT);
            if (!name.isEmpty() && !names.contains(name)) names.add(name);
        }
        return names;
    }

    /** The first artist a song credits, or empty when it credits none. */
    static String leadArtist(String artist) {
        List<String> names = artistsOf(artist);
        return names.isEmpty() ? "" : names.get(0);
    }

    /** The artists of the downloads, the one with the most songs first. */
    static List<Artist> artists(List<Song> songs) {
        Map<String, String> names = new LinkedHashMap<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Song song : songs) {
            String[] shown = ARTIST_SEPARATOR.split(song.artist());
            for (String part : shown) {
                String name = part.trim();
                String key = name.toLowerCase(Locale.ROOT);
                if (key.isEmpty()) continue;
                names.putIfAbsent(key, name);
                counts.merge(key, 1, Integer::sum);
            }
        }
        List<Artist> artists = new ArrayList<>(names.size());
        for (Map.Entry<String, String> name : names.entrySet()) {
            artists.add(new Artist(name.getKey(), name.getValue(), counts.get(name.getKey())));
        }
        artists.sort(Comparator.comparingInt(Artist::songs).reversed()
                .thenComparing(Artist::name, String.CASE_INSENSITIVE_ORDER));
        return artists;
    }

    /**
     * Offline radio: the seed first, then the songs that share something with it (an artist, the album, a downloaded
     * list), the closer the likelier to come early, then the rest of the downloads. Artists are spread out.
     */
    static List<String> radio(List<Song> songs, String seedId, Random random, int limit) {
        Song seed = null;
        for (Song song : songs) {
            if (song.id().equals(seedId)) seed = song;
        }
        if (seed == null) return List.of();

        Set<String> seedArtists = new HashSet<>(artistsOf(seed.artist()));
        String seedAlbum = seed.album().trim().toLowerCase(Locale.ROOT);
        List<Song> related = new ArrayList<>();
        List<Song> rest = new ArrayList<>();
        Map<String, Double> keys = new HashMap<>();
        for (Song song : songs) {
            if (song.id().equals(seedId)) continue;

            int weight = relation(seed, seedArtists, seedAlbum, song);
            if (weight == 0) {
                rest.add(song);
            } else {
                // A weighted shuffle: the larger the weight, the likelier the key is near 1.
                keys.put(song.id(), Math.pow(random.nextDouble(), 1.0 / weight));
                related.add(song);
            }
        }
        related.sort(Comparator.comparingDouble((Song song) -> keys.get(song.id())).reversed());
        Collections.shuffle(rest, random);
        related.addAll(rest);
        return ids(spread(related, limit, seed));
    }

    private static int relation(Song seed, Set<String> seedArtists, String seedAlbum, Song song) {
        int weight = 0;
        for (String artist : artistsOf(song.artist())) {
            if (seedArtists.contains(artist)) {
                weight += SHARED_ARTIST;
                break;
            }
        }
        if (!seedAlbum.isEmpty() && seedAlbum.equals(song.album().trim().toLowerCase(Locale.ROOT))) {
            weight += SHARED_ALBUM;
        }
        int lists = 0;
        for (String list : song.lists()) {
            if (seed.lists().contains(list)) lists++;
        }
        return weight + SHARED_LIST * Math.min(lists, SHARED_LISTS_COUNTED);
    }

    /** The songs in a random order with the artists spread out. */
    static List<String> rotation(List<Song> songs, Random random, int limit) {
        List<Song> shuffled = new ArrayList<>(songs);
        Collections.shuffle(shuffled, random);
        return ids(spread(shuffled, limit, null));
    }

    /** The songs not played for a week, the ones never played included. With no history that is every song. */
    static List<Song> fresh(List<Song> songs, Map<String, Play> plays, long now) {
        List<Song> result = new ArrayList<>();
        for (Song song : songs) {
            Play play = plays.get(song.id());
            if (play == null || play.lastPlayedAt() <= now - FRESH_AFTER_MS) result.add(song);
        }
        return result;
    }

    static List<Song> neverPlayed(List<Song> songs, Map<String, Play> plays) {
        List<Song> result = new ArrayList<>();
        for (Song song : songs) {
            Play play = plays.get(song.id());
            if (play == null || play.count() == 0) result.add(song);
        }
        return result;
    }

    /** The songs played often and not for two months. */
    static List<Song> forgotten(List<Song> songs, Map<String, Play> plays, long now) {
        List<Song> result = new ArrayList<>();
        for (Song song : songs) {
            Play play = plays.get(song.id());
            boolean favorite = play != null && play.count() >= FAVORITE_PLAYS;
            if (favorite && play.lastPlayedAt() <= now - FORGOTTEN_AFTER_MS) result.add(song);
        }
        return result;
    }

    /** The forgotten favorites, the most played first, artists spread out. */
    static List<String> forgottenMix(List<Song> songs, Map<String, Play> plays, long now, Random random, int limit) {
        List<Song> favorites = forgotten(songs, plays, now);
        Collections.shuffle(favorites, random);
        favorites.sort(Comparator.comparingInt((Song song) -> playsOf(plays, song).count()).reversed());
        return ids(spread(favorites, limit, null));
    }

    /** The songs that credit the artist. */
    static List<Song> byArtist(List<Song> songs, String artistKey) {
        List<Song> result = new ArrayList<>();
        for (Song song : songs) {
            if (artistsOf(song.artist()).contains(artistKey)) result.add(song);
        }
        return result;
    }

    /** An artist's songs, the least played first: the deeper cuts before the usual ones. */
    static List<String> rediscover(List<Song> songs, String artistKey, Map<String, Play> plays, Random random,
                                   int limit) {
        List<Song> theirs = byArtist(songs, artistKey);
        Collections.shuffle(theirs, random);
        theirs.sort(Comparator.comparingInt(song -> playsOf(plays, song).count()));
        return ids(theirs.subList(0, Math.min(limit, theirs.size())));
    }

    /**
     * Whole albums in a random order, each with its tracks in order. An album is never cut: the mix ends with the
     * album that reaches the limit.
     */
    static List<String> albumShuffle(List<List<String>> albums, Random random, int limit) {
        List<List<String>> shuffled = new ArrayList<>(albums);
        Collections.shuffle(shuffled, random);
        List<String> result = new ArrayList<>();
        Set<String> taken = new HashSet<>();
        for (List<String> album : shuffled) {
            if (result.size() >= limit) break;
            for (String id : album) {
                if (taken.add(id)) result.add(id);
            }
        }
        return result;
    }

    /**
     * A mix about as long as the trip: songs are taken in a random order, artists spread out, as long as they fit.
     * A song of unknown length cannot be fitted and is left out.
     */
    static List<String> roadTrip(List<Song> songs, long targetMs, Random random) {
        List<Song> timed = new ArrayList<>();
        for (Song song : songs) {
            if (song.durationMs() > 0) timed.add(song);
        }
        Collections.shuffle(timed, random);

        List<String> result = new ArrayList<>();
        long total = 0;
        for (Song song : spread(timed, timed.size(), null)) {
            if (result.size() >= MAX_SONGS || total >= targetMs - TRIP_SLACK_MS) break;
            if (total + song.durationMs() > targetMs + TRIP_SLACK_MS) continue;
            result.add(song.id());
            total += song.durationMs();
        }
        return result;
    }

    static long durationOf(List<Song> songs) {
        long total = 0;
        for (Song song : songs) total += song.durationMs();
        return total;
    }

    static Play playsOf(Map<String, Play> plays, Song song) {
        Play play = plays.get(song.id());
        return play == null ? Play.NONE : play;
    }

    /**
     * Takes up to {@code limit} songs in the given order of preference, passing over a song whose first artist was
     * heard within the last {@link #ARTIST_GAP} songs while a song of another artist is left. {@code first}, when
     * given, opens the result and is not one of {@code ordered}.
     */
    static List<Song> spread(List<Song> ordered, int limit, @Nullable Song first) {
        int count = ordered.size();
        String[] leads = new String[count];
        for (int i = 0; i < count; i++) leads[i] = leadArtist(ordered.get(i).artist());

        List<Song> result = new ArrayList<>(Math.min(limit, count + 1));
        ArrayDeque<String> recent = new ArrayDeque<>(ARTIST_GAP + 1);
        if (first != null && limit > 0) {
            result.add(first);
            recent.addLast(leadArtist(first.artist()));
        }

        boolean[] used = new boolean[count];
        int start = 0;
        while (result.size() < limit) {
            while (start < count && used[start]) start++;
            if (start == count) break;

            int pick = start;
            for (int i = start; i < count; i++) {
                if (!used[i] && (leads[i].isEmpty() || !recent.contains(leads[i]))) {
                    pick = i;
                    break;
                }
            }
            used[pick] = true;
            result.add(ordered.get(pick));
            recent.addLast(leads[pick]);
            if (recent.size() > ARTIST_GAP) recent.removeFirst();
        }
        return result;
    }

    static List<String> ids(List<Song> songs) {
        List<String> ids = new ArrayList<>(songs.size());
        for (Song song : songs) ids.add(song.id());
        return ids;
    }
}
