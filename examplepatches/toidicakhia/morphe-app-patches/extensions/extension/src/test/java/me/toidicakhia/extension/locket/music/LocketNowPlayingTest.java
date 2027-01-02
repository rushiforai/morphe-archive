/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.music;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Arrays;
import java.util.Collections;
import me.toidicakhia.extension.locket.music.LocketMediaListenerService.Candidate;
import org.junit.jupiter.api.Test;

class LocketNowPlayingTest {

    @Test
    void choosesPlayingControllerOverPausedAndSkipsOwnPackage() {
        Candidate paused = new Candidate("com.zing.mp3", "Song A", "Artist A", "Album A", "", false, 1);
        Candidate playing = new Candidate("com.google.android.apps.youtube.music", "Song B", "Artist B", "", "", true, 3);
        Candidate own = new Candidate("com.locket.Locket", "Own", "Own", "", "", true, 3);
        Candidate empty = new Candidate("com.nct", "", "", "", "", true, 3);

        Candidate chosen = LocketMediaListenerService.chooseCandidate(
                Arrays.asList(paused, playing, own, empty), "com.locket.Locket");
        assertSame(playing, chosen);
        assertNull(LocketMediaListenerService.chooseCandidate(
                Arrays.asList(own, empty), "com.locket.Locket"));
        assertNull(LocketMediaListenerService.chooseCandidate(Collections.emptyList(), "com.locket.Locket"));
        assertNull(LocketMediaListenerService.chooseCandidate(null, "com.locket.Locket"));
    }

    @Test
    void trackKeyChangesWithSongArtistAlbumAndPlayState() {
        LocketNowPlaying.Track first = new LocketNowPlaying.Track(
                "com.google.android.apps.youtube.music", "Song", "Artist", "Album", "https://art", true);
        LocketNowPlaying.Track same = new LocketNowPlaying.Track(
                "com.google.android.apps.youtube.music", "Song", "Artist", "Album", "https://art", true);
        LocketNowPlaying.Track next = new LocketNowPlaying.Track(
                "com.google.android.apps.youtube.music", "Song 2", "Artist", "Album", "https://art", true);
        LocketNowPlaying.Track paused = new LocketNowPlaying.Track(
                "com.google.android.apps.youtube.music", "Song", "Artist", "Album", "https://art", false);

        assertEquals(first.key(), same.key());
        assertNotEquals(first.key(), next.key());
        assertNotEquals(first.key(), paused.key());
    }

    @Test
    void trackSanitizesNullFields() {
        LocketNowPlaying.Track track = new LocketNowPlaying.Track(null, null, null, null, null, true);
        assertEquals("", track.packageName);
        assertEquals("", track.title);
        assertEquals("", track.artist);
        assertEquals("", track.album);
        assertEquals("", track.artUri);
    }
}
