/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.music.patches.crossfade.CrossfadeEngine.NextAvailability.AVAILABLE;
import static app.morphe.extension.music.patches.crossfade.CrossfadeEngine.NextAvailability.UNAVAILABLE;
import static app.morphe.extension.music.patches.crossfade.CrossfadeEngine.NextAvailability.UNKNOWN;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

import app.morphe.extension.music.patches.crossfade.CrossfadeEngine.NextAvailability;

public final class StreamShuffleBoundaryTest {
    private static final String SAVED = "PLrvxMirrorTest";
    private static final String FIRST = "shapeSong00";
    private static final String LAST = "blindSong00";
    private static final List<String> TRACKS = List.of(FIRST, LAST);
    private static final List<String> LONG_PLAYLIST = List.of(
            FIRST, "track000002", "track000003", "track000004", "track000005",
            "track000006", "track000007", LAST);
    private static final String RECOMMENDATION = "radioSong00";

    private static final class Queue implements StreamShuffleBoundary.Model, OfflineQueueActions.Queue {
        final List<String> primary = new ArrayList<>(TRACKS);
        String playlistId = SAVED;
        int cursor;
        boolean shuffle = true;
        boolean repeat;
        boolean inRadio;
        Runnable duringSelection = () -> {};

        @Override public String rvxShufflePlaylistId() { return inRadio ? null : playlistId; }
        @Override public String rvxShuffleCommittedPlaylistId() { return playlistId; }
        @Override public boolean rvxShuffleEnabled() { return shuffle; }

        @Override public int rvxOfflineCursor() { return cursor; }
        @Override public int rvxOfflineSize() { return primary.size(); }
        @Override public Object rvxOfflineItem(int index) { return primary.get(index); }
        @Override public String rvxOfflineVideoId(Object occurrence) { return (String) occurrence; }

        @Override public boolean rvxShuffleHasAutomaticNext() {
            duringSelection.run();
            return cursor + 1 < primary.size() || repeat;
        }
    }

    private static DownloadedRegistry savedPlaylist() {
        DownloadedRegistry registry = new DownloadedRegistry();
        registry.putSource(SAVED, TRACKS);
        registry.addAll(TRACKS);
        return registry;
    }

    private static NextAvailability automatic(Queue queue, DownloadedRegistry registry) {
        return StreamShuffleBoundary.automaticAvailability(() -> queue, registry::isSourceDownloaded);
    }

    private static Queue middleOf(List<String> tracks) {
        Queue queue = new Queue();
        queue.primary.clear();
        queue.primary.addAll(tracks);
        queue.cursor = tracks.size() / 2;
        queue.shuffle = false;
        return queue;
    }

    private static boolean localShuffle(Queue queue, List<String> expected) {
        return StreamShuffleBoundary.primaryLaneMatches(
                queue, queue.rvxOfflineCursor(), queue.rvxOfflineSize(), expected, UnaryOperator.identity());
    }

    @Test public void ordinaryShuffleFromTheMiddleChoosesLocalOnlyForACompletePrimaryLane() {
        Queue queue = middleOf(LONG_PLAYLIST);
        assertTrue(localShuffle(queue, LONG_PLAYLIST));

        // A foreign suggestion in place of a member is not a complete lane even if the row count is unchanged.
        queue.primary.set(6, RECOMMENDATION);
        assertFalse(localShuffle(queue, LONG_PLAYLIST));

        queue.primary.remove(6);
        assertFalse(localShuffle(queue, LONG_PLAYLIST));
    }

    @Test public void localShuffleRequiresVerifiedMembershipAndAPrimaryCursor() {
        Queue queue = middleOf(LONG_PLAYLIST);
        assertFalse(localShuffle(queue, null));

        assertTrue(localShuffle(queue, LONG_PLAYLIST));
        queue.cursor = -1;
        assertFalse(localShuffle(queue, LONG_PLAYLIST));
        queue.cursor = LONG_PLAYLIST.size();
        assertFalse(localShuffle(queue, LONG_PLAYLIST));
    }

    @Test public void aReorderedPrimaryMatchesMappedCounterpartsAndAliasesButStillCountsDuplicates() {
        String pairedVideo = "videoPair00";
        String alias = "aliasSong00";
        List<String> expected = new ArrayList<>(LONG_PLAYLIST);
        expected.add(FIRST);
        Queue queue = middleOf(expected);
        queue.primary.set(0, pairedVideo);
        queue.primary.set(8, alias);
        Collections.swap(queue.primary, 1, 2);
        Map<String, String> equivalents = Map.of(pairedVideo, FIRST, alias, FIRST);
        UnaryOperator<String> canonical = id -> equivalents.getOrDefault(id, id);

        assertTrue(StreamShuffleBoundary.primaryLaneMatches(queue, queue.cursor, queue.primary.size(),
                expected, canonical));
        queue.primary.set(8, LAST);
        assertFalse(StreamShuffleBoundary.primaryLaneMatches(queue, queue.cursor, queue.primary.size(),
                expected, canonical));
    }

    private record Occurrence(String videoId) {}

    private record UndoQueue(List<Occurrence> primary) implements OfflineQueueActions.Queue {
        @Override public int rvxOfflineCursor() { return 0; }
        @Override public int rvxOfflineSize() { return primary.size(); }
        @Override public Object rvxOfflineItem(int index) { return primary.get(index); }
        @Override public String rvxOfflineVideoId(Object occurrence) { return ((Occurrence) occurrence).videoId(); }
    }

    @Test public void undoDoesNotResurrectTheRemovedOccurrenceOfADuplicate() {
        Occurrence removed = new Occurrence(FIRST);
        Occurrence surviving = new Occurrence(FIRST);
        Occurrence middle = new Occurrence(LAST);
        Occurrence inserted = new Occurrence("track000002");
        List<Object> baseline = new ArrayList<>(List.of(removed, middle, surviving, inserted));

        StreamShuffleBoundary.reconcileLocalShuffleUndo(new UndoQueue(List.of(surviving, inserted, middle)), baseline);

        assertEquals(3, baseline.size());
        assertSame(middle, baseline.get(0));
        assertSame(surviving, baseline.get(1));
        assertSame(inserted, baseline.get(2));
    }

    @Test public void undoRetainsLiveReplacementsEvenIfPrimarySizeHasNotChanged() {
        Occurrence original = new Occurrence(FIRST);
        Occurrence sameVideoReplacement = new Occurrence(FIRST);
        Occurrence removed = new Occurrence("track000002");
        Occurrence stable = new Occurrence(LAST);
        Occurrence unmappedInsertion = new Occurrence("track000003");
        List<Object> baseline = new ArrayList<>(List.of(original, removed, stable));

        StreamShuffleBoundary.reconcileLocalShuffleUndo(
                new UndoQueue(List.of(unmappedInsertion, stable, sameVideoReplacement)), baseline);

        assertEquals(3, baseline.size());
        assertSame(stable, baseline.get(0));
        assertSame(unmappedInsertion, baseline.get(1));
        assertSame(sameVideoReplacement, baseline.get(2));
    }

    @Test public void crossfadeUsesNativePrimarySuccessorBeforeStoppingAtExhaustion() {
        Queue queue = new Queue();
        DownloadedRegistry registry = savedPlaylist();

        assertEquals(AVAILABLE, automatic(queue, registry));
        queue.cursor = 1;
        assertEquals(UNAVAILABLE, automatic(queue, registry));

        queue.repeat = true;
        assertEquals(AVAILABLE, automatic(queue, registry));
        queue.repeat = false;
        queue.primary.add("smartShuffleSuggestion");
        assertEquals(AVAILABLE, automatic(queue, registry));
        queue.cursor = 2;
        assertEquals(UNAVAILABLE, automatic(queue, registry));
    }

    @Test public void unrelatedAndRadioListsDoNotInheritScopeFromIdenticalTracks() {
        Queue queue = new Queue();
        queue.cursor = 1;
        DownloadedRegistry registry = savedPlaylist();

        for (String id : List.of("PLsomeoneElsesQueue", "RDAMPL" + SAVED, "PPSV" + SAVED, "PPSVrvx:songs")) {
            queue.playlistId = id;
            assertEquals(id, UNKNOWN, automatic(queue, registry));
        }
    }

    @Test public void nativeAndSyntheticIdsResolveToTheExactNamedSavedSource() {
        Queue queue = new Queue();
        queue.cursor = 1;
        DownloadedRegistry registry = savedPlaylist();

        String album = "OLAK5uy_rvxAlbum";
        registry.putSource(album, TRACKS);
        for (String id : List.of(SAVED, "VL" + SAVED, "PPSVrvx:" + SAVED, album, "PPSVrvx:" + album)) {
            queue.playlistId = id;
            assertEquals(id, UNAVAILABLE, automatic(queue, registry));
        }
    }

    @Test public void admissionLogShowsNamedPlaylistsButNotPageAccountOrRadioIdentifiers() {
        for (String id : List.of(SAVED, "VL" + SAVED, "PPSVrvx:" + SAVED, "OLAK5uy_rvxAlbum")) {
            assertEquals(id, StreamShuffleBoundary.playlistForLog(id));
        }
        for (String id : List.of("MPREb_privatePage", "PPSVrvx:MPREb_privatePage", "UCprivateAccount", FIRST)) {
            assertEquals("other", StreamShuffleBoundary.playlistForLog(id));
        }
        assertEquals("radio", StreamShuffleBoundary.playlistForLog("RDAMPL" + SAVED));
        assertEquals("none", StreamShuffleBoundary.playlistForLog(null));
    }

    @Test public void shuffleOffExplicitRadioAndRemovedSourcesLeaveAutomaticBehaviorToStock() {
        Queue queue = new Queue();
        queue.cursor = 1;
        DownloadedRegistry registry = savedPlaylist();
        assertEquals(UNAVAILABLE, automatic(queue, registry));

        queue.shuffle = false;
        assertEquals(UNKNOWN, automatic(queue, registry));
        queue.shuffle = true;
        queue.inRadio = true;
        assertEquals(UNKNOWN, automatic(queue, registry));
        queue.inRadio = false;
        registry.removeSource(SAVED);
        assertEquals(UNKNOWN, automatic(queue, registry));
    }

    @Test public void aKnownButIncompleteDownloadDoesNotDisableAutomaticAdvance() {
        Queue queue = new Queue();
        queue.cursor = 1;
        DownloadedRegistry registry = savedPlaylist();

        registry.remove(LAST);
        assertEquals(UNKNOWN, automatic(queue, registry));

        registry.add(LAST);
        assertEquals(UNAVAILABLE, automatic(queue, registry));
    }

    @Test public void aSelectionFromARetiredModelCannotDisableCrossfadeForItsReplacement() {
        Queue oldQueue = new Queue();
        oldQueue.cursor = 1;
        Queue replacement = new Queue();
        Queue[] live = { oldQueue };
        oldQueue.duringSelection = () -> live[0] = replacement;
        DownloadedRegistry registry = savedPlaylist();

        assertEquals(UNKNOWN,
                StreamShuffleBoundary.automaticAvailability(() -> live[0], registry::isSourceDownloaded));
        assertEquals(AVAILABLE, automatic(replacement, registry));
    }
}
