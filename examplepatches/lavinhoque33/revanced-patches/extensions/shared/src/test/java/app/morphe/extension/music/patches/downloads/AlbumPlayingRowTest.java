/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.music.patches.downloads.AlbumPlayingRow.NONE;
import static app.morphe.extension.music.patches.downloads.AlbumTrackNumbers.UNKNOWN;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

public class AlbumPlayingRowTest {
    private static final List<String> TRACKS = List.of("fiFulIBZ8M0", "BP2Cf2Shx4g", "tracktrack3", "tracktrack4");
    private static final UnaryOperator<String> NO_ALIASES = UnaryOperator.identity();

    private static int[] numbers(int... values) {
        return values;
    }

    private static boolean agrees(int[] numbers, int playingNumber) {
        int place = AlbumPlayingRow.lonePlace(numbers, numbers.length);
        return AlbumPlayingRow.agrees(numbers, numbers.length, place, playingNumber);
    }

    @Test public void theRowWithoutANumberIsTheOneOnlyRowWithoutOne() {
        assertEquals(0, AlbumPlayingRow.lonePlace(numbers(UNKNOWN, 2, 3), 3));
        assertEquals(2, AlbumPlayingRow.lonePlace(numbers(4, 5, UNKNOWN), 3));
        assertEquals(NONE, AlbumPlayingRow.lonePlace(numbers(1, 2, 3), 3));
        assertEquals(NONE, AlbumPlayingRow.lonePlace(numbers(UNKNOWN, 2, UNKNOWN), 3));
        // Entries beyond the count are leftovers of an earlier scan.
        assertEquals(NONE, AlbumPlayingRow.lonePlace(numbers(1, 2, UNKNOWN), 2));
    }

    @Test public void theActiveRowIsResolvedWhenTheOrderOfTheRowsAndThePlaybackNameTheSameTrack() {
        assertTrue(agrees(numbers(UNKNOWN, 2, 3, 4), 1));
        assertTrue(agrees(numbers(1, UNKNOWN, 3, 4), 2));
        assertTrue(agrees(numbers(1, 2, 3, UNKNOWN), 4));
        // A scrolled page: the rows start anywhere.
        assertTrue(agrees(numbers(6, UNKNOWN, 8), 7));
    }

    @Test public void theBadgeFollowsPlaybackFromOneRowToTheNext() {
        // Track 1 plays, then track 2 plays: the indicator, and so the unnumbered row, moves down by one.
        assertTrue(agrees(numbers(UNKNOWN, 2, 3), 1));
        assertFalse(agrees(numbers(UNKNOWN, 2, 3), 2));

        assertTrue(agrees(numbers(1, UNKNOWN, 3), 2));
        assertFalse(agrees(numbers(1, UNKNOWN, 3), 1));
    }

    @Test public void aPlayingTrackThatIsNotTheRowAtThatPlaceLeavesTheRowUnmarked() {
        // The row without a number is track 2 by its place, but track 4 plays: it is not the playing row.
        assertFalse(agrees(numbers(1, UNKNOWN, 3, 4), 4));
        assertFalse(agrees(numbers(UNKNOWN, 2, 3), UNKNOWN));
    }

    @Test public void moreThanOneRowWithoutANumberIsAmbiguous() {
        int[] numbers = numbers(UNKNOWN, 2, UNKNOWN);

        assertEquals(NONE, AlbumPlayingRow.lonePlace(numbers, numbers.length));
        assertFalse(AlbumPlayingRow.agrees(numbers, numbers.length, 0, 1));
        assertFalse(AlbumPlayingRow.agrees(numbers, numbers.length, 2, 3));
    }

    @Test public void rowsThatDoNotFollowEachOtherAreRejected() {
        assertFalse(agrees(numbers(1, UNKNOWN, 4), 2));
        assertFalse(agrees(numbers(3, 2, UNKNOWN), 1));
        assertFalse(agrees(numbers(1, 1, UNKNOWN), 3));
    }

    @Test public void aRowAloneIsNeverGivenANumber() {
        assertFalse(agrees(numbers(UNKNOWN), 1));
        assertFalse(AlbumPlayingRow.agrees(numbers(1, UNKNOWN), 2, 0, 1));
        assertFalse(AlbumPlayingRow.agrees(numbers(1, 2, 3), 3, 1, 2));
        assertFalse(AlbumPlayingRow.agrees(numbers(UNKNOWN, 2), 2, 5, 1));
        assertFalse(AlbumPlayingRow.agrees(numbers(UNKNOWN, 2), 2, -1, 1));
    }

    @Test public void theTrackItselfIsPlaying() {
        assertEquals(1, AlbumPlayingRow.playingNumber(TRACKS, "fiFulIBZ8M0", Map.of(), NO_ALIASES));
        assertEquals(4, AlbumPlayingRow.playingNumber(TRACKS, "tracktrack4", Map.of(), NO_ALIASES));
    }

    @Test public void aSavedMusicVideoMapsBackToTheTrackOfItsAlbum() {
        Map<String, String> pairs = Map.of("cwLRQn61oUY", "fiFulIBZ8M0", "4o0VzTsA4g8", "BP2Cf2Shx4g");

        assertEquals(1, AlbumPlayingRow.playingNumber(TRACKS, "cwLRQn61oUY", pairs, NO_ALIASES));
        assertEquals(2, AlbumPlayingRow.playingNumber(TRACKS, "4o0VzTsA4g8", pairs, NO_ALIASES));
    }

    @Test public void anAliasOfTheTrackThatHasTheStreamCopyIsThatTrack() {
        UnaryOperator<String> aliases = id -> id.equals("aliasalias1") ? "tracktrack3" : id;

        assertEquals(3, AlbumPlayingRow.playingNumber(TRACKS, "aliasalias1", Map.of(), aliases));
        assertEquals(3, AlbumPlayingRow.playingNumber(TRACKS, "cwLRQn61oUY", Map.of("cwLRQn61oUY", "aliasalias1"),
                aliases));
    }

    @Test public void aVideoThatIsNoTrackOfTheAlbumNamesNoRow() {
        assertEquals(UNKNOWN, AlbumPlayingRow.playingNumber(TRACKS, "unrelated_id", Map.of(), NO_ALIASES));
        assertEquals(UNKNOWN, AlbumPlayingRow.playingNumber(TRACKS, "cwLRQn61oUY", Map.of(), NO_ALIASES));
        assertEquals(UNKNOWN, AlbumPlayingRow.playingNumber(TRACKS, "", Map.of(), NO_ALIASES));
        assertEquals(UNKNOWN, AlbumPlayingRow.playingNumber(TRACKS, null, Map.of(), NO_ALIASES));
        assertEquals(UNKNOWN, AlbumPlayingRow.playingNumber(List.of(), "fiFulIBZ8M0", Map.of(), NO_ALIASES));
    }

    @Test public void aVideoThatTwoTracksClaimOrAListedTwiceIsAmbiguous() {
        // The playing id is track 2 itself, and its saved pair says it belongs to track 1.
        assertEquals(UNKNOWN, AlbumPlayingRow.playingNumber(TRACKS, "BP2Cf2Shx4g",
                Map.of("BP2Cf2Shx4g", "fiFulIBZ8M0"), NO_ALIASES));

        List<String> twice = List.of("fiFulIBZ8M0", "BP2Cf2Shx4g", "fiFulIBZ8M0");
        assertEquals(UNKNOWN, AlbumPlayingRow.playingNumber(twice, "fiFulIBZ8M0", Map.of(), NO_ALIASES));
        assertEquals(UNKNOWN, AlbumPlayingRow.playingNumber(twice, "cwLRQn61oUY",
                Map.of("cwLRQn61oUY", "fiFulIBZ8M0"), NO_ALIASES));
    }

    @Test public void thePlayingVideoOfTheAlbumAndTheOrderOfTheRowsTogetherResolveTheRow() {
        Map<String, String> pairs = Map.of("cwLRQn61oUY", "fiFulIBZ8M0");
        int playing = AlbumPlayingRow.playingNumber(TRACKS, "cwLRQn61oUY", pairs, NO_ALIASES);

        assertTrue(agrees(numbers(UNKNOWN, 2, 3, 4), playing));
        assertFalse(agrees(numbers(1, UNKNOWN, 3, 4), playing));
    }
}
