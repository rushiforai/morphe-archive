/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.androidauto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.patches.androidauto.AndroidAutoLocalSearchMatcher.Found;
import app.morphe.extension.music.patches.androidauto.AndroidAutoLocalSearchMatcher.Playlist;
import app.morphe.extension.music.patches.androidauto.AndroidAutoLocalSearchMatcher.Song;

public class AndroidAutoLocalSearchMatcherTest {
    @Test public void foldingRemovesCaseAccentsPunctuationAndApostrophes() {
        assertEquals("beyonce deja vu", AndroidAutoLocalSearchMatcher.fold("Beyonc\u00E9 \u2013 D\u00E9j\u00E0 Vu!"));
        assertEquals("dont stop me now", AndroidAutoLocalSearchMatcher.fold("Don\u2019t  Stop, Me Now"));
        assertEquals("soren aero strasse", AndroidAutoLocalSearchMatcher.fold("S\u00F8ren \u00C6r\u00F8 Stra\u00DFe"));
        assertEquals("", AndroidAutoLocalSearchMatcher.fold(" ?! "));
    }

    @Test public void queryFindsSongsByTitleOrArtistWithoutCaseOrAccents() {
        List<Song<String>> songs = List.of(song("lev", "Levitating", "Dua Lipa"),
                song("hou", "Houdini", "Dua Lipa"), song("dej", "D\u00E9j\u00E0 Vu", "Olivia Rodrigo"));

        assertEquals(List.of("hou", "lev"), handles(AndroidAutoLocalSearchMatcher.search("dua LIPA", songs,
                List.of()).songs(), true));
        assertEquals(List.of("dej"), handles(AndroidAutoLocalSearchMatcher.search("deja", songs, List.of())
                .songs(), false));
        assertEquals(List.of("lev"), handles(AndroidAutoLocalSearchMatcher.search("LEVITATING", songs, List.of())
                .songs(), false));
        assertEquals(List.of("dej"), handles(AndroidAutoLocalSearchMatcher.search("olivia vu", songs, List.of())
                .songs(), false));
    }

    @Test public void everyWordOfTheQueryMustBeFound() {
        List<Song<String>> songs = List.of(song("hou", "Houdini", "Dua Lipa"), song("lev", "Levitating", "Dua Lipa"));

        assertEquals(List.of("hou"), handles(AndroidAutoLocalSearchMatcher.search("dua houdini", songs, List.of())
                .songs(), false));
        assertTrue(AndroidAutoLocalSearchMatcher.search("dua zzz", songs, List.of()).songs().isEmpty());
        assertTrue(AndroidAutoLocalSearchMatcher.search("  ", songs, List.of()).songs().isEmpty());
    }

    @Test public void exactTitleThenTitleStartThenTitleWordsThenArtistThenAnyPart() {
        List<Song<String>> songs = List.of(
                song("anywhere", "Antilevitating", "Nobody"),
                song("artist", "Song", "Levitating Band"),
                song("word", "Cold Levitating Night", "Nobody"),
                song("start", "Levitating (Remix)", "Nobody"),
                song("exact", "Levitating", "Dua Lipa"));

        assertEquals(List.of("exact", "start", "word", "artist", "anywhere"),
                handles(AndroidAutoLocalSearchMatcher.search("levitating", songs, List.of()).songs(), false));
    }

    @Test public void equalMatchesKeepTheOrderTheyWereListedIn() {
        List<Song<String>> songs = List.of(song("b", "Beta", "Dua Lipa"), song("a", "Alpha", "Dua Lipa"));

        assertEquals(List.of("b", "a"), handles(AndroidAutoLocalSearchMatcher.search("dua", songs, List.of())
                .songs(), false));
    }

    @Test public void aSongHeldByTwoPlaylistsIsOneRowAndBothPlaylistsAreFound() {
        List<Song<String>> songs = List.of(
                new Song<>("first", "list-a", "Levitating", "Dua Lipa"),
                new Song<>("second", "list-b", "Levitating", "Dua Lipa"),
                new Song<>("other", "list-c", "Levitating (Live)", "Dua Lipa"),
                new Song<>("none", "list-d", "Houdini", "Dua Lipa"));
        List<Playlist<String>> playlists = List.of(playlist("list-d", "Dance"), playlist("list-c", "Live"),
                playlist("list-b", "Favorites"), playlist("list-a", "Gym"));

        Found<String> found = AndroidAutoLocalSearchMatcher.search("levitating", songs, playlists);

        assertEquals(List.of("first", "other"), handles(found.songs(), false));
        assertEquals(List.of("list-a", "list-b", "list-c"), playlistIds(found));
    }

    @Test public void playlistsWhoseTitleMatchesComeFirstAndAtMostFiveAreReturned() {
        List<Playlist<String>> playlists = new ArrayList<>();
        for (int index = 0; index < 4; index++) playlists.add(playlist("by-song-" + index, "Mix " + index));
        playlists.add(playlist("by-title", "Dua Lipa Radio"));
        playlists.add(playlist("by-title-two", "Best of Dua"));
        List<Song<String>> songs = new ArrayList<>();
        for (int index = 0; index < 4; index++) {
            songs.add(new Song<>("s" + index, "by-song-" + index, "Song " + index, "Dua Lipa"));
        }

        Found<String> found = AndroidAutoLocalSearchMatcher.search("dua", songs, playlists);

        assertEquals(List.of("by-title", "by-title-two", "by-song-0", "by-song-1", "by-song-2"), playlistIds(found));
    }

    @Test public void atMostFiftySongsAreReturned() {
        List<Song<String>> songs = new ArrayList<>();
        for (int index = 0; index < 80; index++) songs.add(song("s" + index, "Track " + index, "Artist"));

        assertEquals(50, AndroidAutoLocalSearchMatcher.search("track", songs, List.of()).songs().size());
    }

    private static Song<String> song(String handle, String title, String artist) {
        return new Song<>(handle, "list", title, artist);
    }

    private static Playlist<String> playlist(String id, String title) {
        return new Playlist<>(id, id, title);
    }

    private static List<String> handles(List<Song<String>> songs, boolean sorted) {
        List<String> handles = new ArrayList<>();
        for (Song<String> song : songs) handles.add(song.handle());
        if (sorted) handles.sort(String::compareTo);
        return handles;
    }

    private static List<String> playlistIds(Found<String> found) {
        List<String> ids = new ArrayList<>();
        for (Playlist<String> playlist : found.playlists()) ids.add(playlist.id());
        return ids;
    }
}
