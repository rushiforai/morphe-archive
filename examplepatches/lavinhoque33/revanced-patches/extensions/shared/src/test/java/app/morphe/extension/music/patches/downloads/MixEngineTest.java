/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import app.morphe.extension.music.patches.downloads.MixEngine.Play;
import app.morphe.extension.music.patches.downloads.MixEngine.Song;

public class MixEngineTest {
    private static final long NOW = 1_800_000_000_000L;

    private static Song song(String id, String artist) {
        return new Song(id, id, artist, "", 200_000, 0, Set.of());
    }

    private static Song song(String id, String artist, String album, long durationMs, String... lists) {
        return new Song(id, id, artist, album, durationMs, 0, Set.of(lists));
    }

    private static Play played(int count, int daysAgo) {
        return new Play(count, NOW - daysAgo * MixEngine.DAY_MS);
    }

    /** Thirty songs of ten artists, three each. */
    private static List<Song> library() {
        List<Song> songs = new ArrayList<>();
        for (int i = 0; i < 30; i++) songs.add(song("s" + i, "Artist " + i % 10));
        return songs;
    }

    // region artists

    @Test public void aCreditNamesEveryArtistOnce() {
        assertEquals(List.of("a", "b", "c", "d"), MixEngine.artistsOf("A, B & C feat. D"));
        assertEquals(List.of("a", "b"), MixEngine.artistsOf("A ft B, a"));
        assertEquals(List.of(), MixEngine.artistsOf(""));
        assertEquals("", MixEngine.leadArtist(""));
    }

    @Test public void aNameThatStartsLikeFeatIsNotSplit() {
        assertEquals(List.of("feather", "ftampa", "daft punk"), MixEngine.artistsOf("Feather & Ftampa, Daft Punk"));
    }

    @Test public void theArtistsListStartsWithTheOneWhoHasTheMostSongs() {
        List<MixEngine.Artist> artists = MixEngine.artists(List.of(song("1", "Beta"), song("2", "Alpha feat. Beta"),
                song("3", "beta"), song("4", "")));

        assertEquals(List.of(new MixEngine.Artist("beta", "Beta", 3), new MixEngine.Artist("alpha", "Alpha", 1)),
                artists);
    }

    // endregion

    // region radio

    @Test public void theRadioStartsWithItsSeedAndRepeatsNoSong() {
        for (int seed = 0; seed < 20; seed++) {
            List<String> radio = MixEngine.radio(library(), "s5", new Random(seed), 20);

            assertEquals(20, radio.size());
            assertEquals("s5", radio.get(0));
            assertEquals(20, new HashSet<>(radio).size());
        }
    }

    @Test public void theRadioPlaysWhatSharesAListAnAlbumOrAnArtistBeforeTheRest() {
        List<Song> songs = new ArrayList<>();
        songs.add(song("seed", "Seed", "Album", 200_000, "PLroad"));
        songs.add(song("list", "One", "", 200_000, "PLroad"));
        songs.add(song("album", "Two", "album", 200_000));
        songs.add(song("guest", "Three feat. seed", "", 200_000));
        for (int i = 0; i < 6; i++) songs.add(song("other" + i, "Other " + i, "Else", 200_000, "PLelse"));

        for (int seed = 0; seed < 20; seed++) {
            List<String> radio = MixEngine.radio(songs, "seed", new Random(seed), 50);

            assertEquals(10, radio.size());
            assertEquals(Set.of("list", "album", "guest"), new HashSet<>(radio.subList(1, 4)));
        }
    }

    @Test public void theRadioKeepsTwoSongsBetweenTheSongsOfAnArtistWhileItCan() {
        List<Song> songs = new ArrayList<>();
        for (int i = 0; i < 5; i++) songs.add(song("a" + i, "A"));
        for (int i = 0; i < 4; i++) {
            songs.add(song("b" + i, "B"));
            songs.add(song("c" + i, "C"));
        }

        for (int seed = 0; seed < 20; seed++) {
            List<String> radio = MixEngine.radio(songs, "a0", new Random(seed), 50);

            assertEquals(13, radio.size());
            for (int i = 2; i < radio.size(); i++) {
                Set<Character> window = new HashSet<>(List.of(radio.get(i).charAt(0), radio.get(i - 1).charAt(0),
                        radio.get(i - 2).charAt(0)));
                assertEquals(radio.toString(), 3, window.size());
            }
        }
    }

    @Test public void oneArtistAloneStillFillsTheRadio() {
        List<Song> songs = List.of(song("a", "A"), song("b", "A"), song("c", "A"));

        assertEquals(Set.of("a", "b", "c"), new HashSet<>(MixEngine.radio(songs, "b", new Random(1), 50)));
    }

    @Test public void theRadioOfAnUnknownSongOrOfNoRoomIsEmptyAndOfALoneSongIsThatSong() {
        assertEquals(List.of(), MixEngine.radio(library(), "gone", new Random(1), 20));
        assertEquals(List.of(), MixEngine.radio(List.of(), "s1", new Random(1), 20));
        assertEquals(List.of(), MixEngine.radio(library(), "s1", new Random(1), 0));
        assertEquals(List.of("s1"), MixEngine.radio(library(), "s1", new Random(1), 1));
        assertEquals(List.of("only"), MixEngine.radio(List.of(song("only", "A")), "only", new Random(1), 20));
    }

    // endregion

    // region history

    @Test public void freshRotationLeavesOutWhatPlayedThisWeek() {
        List<Song> songs = List.of(song("recent", "A"), song("old", "B"), song("never", "C"));
        Map<String, Play> plays = Map.of("recent", played(1, 3), "old", played(1, 8));

        assertEquals(List.of("old", "never"), MixEngine.ids(MixEngine.fresh(songs, plays, NOW)));
        assertEquals(List.of("recent", "old", "never"), MixEngine.ids(MixEngine.fresh(songs, Map.of(), NOW)));
    }

    @Test public void neverPlayedIsWhatHasNoPlay() {
        List<Song> songs = List.of(song("heard", "A"), song("new", "B"));

        assertEquals(List.of("new"), MixEngine.ids(MixEngine.neverPlayed(songs, Map.of("heard", played(1, 0)))));
    }

    @Test public void aForgottenFavoritePlayedOftenAndNotForTwoMonths() {
        List<Song> songs = List.of(song("favorite", "A"), song("rare", "B"), song("current", "C"),
                song("never", "D"));
        Map<String, Play> plays = Map.of("favorite", played(3, 60), "rare", played(2, 200),
                "current", played(9, 59));

        assertEquals(List.of("favorite"), MixEngine.ids(MixEngine.forgotten(songs, plays, NOW)));
    }

    @Test public void forgottenFavoritesStartWithTheMostPlayed() {
        List<Song> songs = List.of(song("three", "A"), song("nine", "B"), song("five", "C"));
        Map<String, Play> plays = Map.of("three", played(3, 90), "nine", played(9, 90), "five", played(5, 90));

        for (int seed = 0; seed < 10; seed++) {
            assertEquals(List.of("nine", "five", "three"),
                    MixEngine.forgottenMix(songs, plays, NOW, new Random(seed), 50));
        }
    }

    @Test public void rediscoveringAnArtistStartsWithTheirLeastPlayedSongs() {
        List<Song> songs = List.of(song("hit", "Ann"), song("deep", "Ann"), song("guest", "Bob feat. Ann"),
                song("other", "Bob"));
        Map<String, Play> plays = Map.of("hit", played(20, 1), "guest", played(4, 1));

        for (int seed = 0; seed < 10; seed++) {
            assertEquals(List.of("deep", "guest", "hit"),
                    MixEngine.rediscover(songs, "ann", plays, new Random(seed), 50));
        }
        assertEquals(List.of("deep"), MixEngine.rediscover(songs, "ann", plays, new Random(1), 1));
        assertEquals(List.of(), MixEngine.rediscover(songs, "nobody", plays, new Random(1), 50));
    }

    // endregion

    // region rotation, albums and trips

    @Test public void aRotationIsCutToItsLimitAndRepeatsNoSong() {
        List<String> rotation = MixEngine.rotation(library(), new Random(3), 12);

        assertEquals(12, rotation.size());
        assertEquals(12, new HashSet<>(rotation).size());
        assertEquals(30, MixEngine.rotation(library(), new Random(3), 50).size());
        assertEquals(List.of(), MixEngine.rotation(List.of(), new Random(3), 50));
    }

    @Test public void albumShuffleKeepsEveryAlbumWholeAndInOrder() {
        List<List<String>> albums = List.of(List.of("a1", "a2", "a3"), List.of("b1", "b2"),
                List.of("c1", "c2", "c3", "c4"));

        for (int seed = 0; seed < 20; seed++) {
            List<String> all = MixEngine.albumShuffle(albums, new Random(seed), 50);
            assertEquals(9, all.size());
            assertAlbumsWhole(albums, all);

            // The album that reaches the limit is finished, and none is started after it.
            List<String> cut = MixEngine.albumShuffle(albums, new Random(seed), 4);
            assertAlbumsWhole(albums, cut);
            assertTrue(cut.toString(), cut.size() >= 4 && cut.size() <= 7);
        }
    }

    @Test public void aTrackOfTwoAlbumsPlaysOnce() {
        List<String> mix = MixEngine.albumShuffle(List.of(List.of("x", "a"), List.of("x", "b")), new Random(1), 50);

        assertEquals(3, mix.size());
        assertEquals(Set.of("x", "a", "b"), new HashSet<>(mix));
    }

    private static void assertAlbumsWhole(List<List<String>> albums, List<String> mix) {
        int at = 0;
        while (at < mix.size()) {
            String first = mix.get(at);
            List<String> album = albums.stream().filter(tracks -> tracks.get(0).equals(first)).findFirst()
                    .orElseThrow(() -> new AssertionError(first + " does not open an album in " + mix));
            assertEquals(album, mix.subList(at, Math.min(mix.size(), at + album.size())));
            at += album.size();
        }
    }

    @Test public void aRoadTripIsAsLongAsAskedOrAsCloseAsTheSongsAllow() {
        List<Song> songs = new ArrayList<>();
        for (int i = 0; i < 60; i++) songs.add(song("t" + i, "Artist " + i % 7, "", 180_000 + i % 5 * 30_000));
        songs.add(song("unknown", "Artist 0", "", 0));
        long target = 60 * 60_000L;

        for (int seed = 0; seed < 30; seed++) {
            List<String> trip = MixEngine.roadTrip(songs, target, new Random(seed));

            assertFalse(trip.contains("unknown"));
            assertEquals(trip.size(), new HashSet<>(trip).size());
            long total = 0;
            for (Song song : songs) {
                if (trip.contains(song.id())) total += song.durationMs();
            }
            assertTrue("seed " + seed + ": " + total, total <= target + MixEngine.TRIP_SLACK_MS);
            if (total < target - MixEngine.TRIP_SLACK_MS) {
                // It ends short only when no song that was left out would still fit.
                for (Song song : songs) {
                    boolean fits = song.durationMs() > 0 && total + song.durationMs() <= target
                            + MixEngine.TRIP_SLACK_MS;
                    assertFalse("seed " + seed + " left out " + song.id(), fits && !trip.contains(song.id()));
                }
            }
        }
    }

    @Test public void aRoadTripShorterThanEverySongOrLongerThanTheLibrary() {
        List<Song> songs = List.of(song("a", "A", "", 240_000), song("b", "B", "", 300_000));

        assertEquals(List.of(), MixEngine.roadTrip(songs, 60_000, new Random(1)));
        assertEquals(Set.of("a", "b"), new HashSet<>(MixEngine.roadTrip(songs, 3_600_000, new Random(1))));
        assertEquals(List.of(), MixEngine.roadTrip(List.of(), 3_600_000, new Random(1)));
    }

    @Test public void aRoadTripNeverGrowsPastTheLongestQueue() {
        List<Song> songs = new ArrayList<>();
        for (int i = 0; i < 300; i++) songs.add(song("t" + i, "Artist " + i, "", 60_000));

        assertEquals(MixEngine.MAX_SONGS, MixEngine.roadTrip(songs, 240 * 60_000L, new Random(1)).size());
    }

    // endregion
}
