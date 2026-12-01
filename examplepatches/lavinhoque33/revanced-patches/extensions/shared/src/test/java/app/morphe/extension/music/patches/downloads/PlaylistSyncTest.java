/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-11-26.
 * Written by lavinhoque33, 2026-11-17.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

public class PlaylistSyncTest {
    private static final String PLAYLIST = "PLtest";
    private static final String FIRST = "firstSongId";
    private static final String SECOND = "secondTrack";
    private static final String THIRD = "thirdSongId";
    private static final String REPLAY_MIX = "RDTMAKtest";
    private static final String UNAVAILABLE = PlaylistPage.UNAVAILABLE;

    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    @Test public void commitsNativeContinuationsInOrderWithDuplicatesAndUnavailableRows() throws Exception {
        byte[] initial = firstPage(PLAYLIST, "next", row(FIRST), unavailable());
        byte[] later = continuation(null, row(SECOND), row(FIRST));
        var snapshot = PlaylistSyncPage.fetch(PLAYLIST, token -> token == null ? initial : later);
        assertEquals(List.of(FIRST, UNAVAILABLE, SECOND, FIRST), snapshot.tracks());
        byte[] renderer = snapshot.browseBytes();
        assertTrue(PlaylistSyncPage.matchesComplete(PLAYLIST, renderer, snapshot.tracks()));
        assertFalse(PlaylistSyncPage.matchesComplete(PLAYLIST, renderer, List.of(FIRST, UNAVAILABLE)));
        assertFalse(OfflineBrowsePagesLogic.isContinuation(renderer));
        assertEquals(4, OfflineBrowsePagesLogic.frameworkUpdatesSize(renderer));
    }

    @Test public void rejectsForeignTruncatedAndRepeatedPages() {
        byte[] initial = firstPage(PLAYLIST, "next", row(FIRST));
        byte[] later = continuation(null, row(SECOND));
        assertThrows(IOException.class, () -> PlaylistSyncPage.fetch(PLAYLIST, token -> firstPage("PLother", null)));
        assertThrows(IOException.class, () -> PlaylistSyncPage.fetch(PLAYLIST, token ->
                token == null ? initial : Arrays.copyOf(later, later.length - 1)));
        assertThrows(IOException.class, () -> PlaylistSyncPage.fetch(PLAYLIST, token ->
                token == null ? initial : continuation("next", row(SECOND))));
        assertThrows(IOException.class, () -> PlaylistSyncPage.fetch(PLAYLIST, token ->
                token == null ? initial : firstPage(PLAYLIST, null, row(SECOND))));
    }

    @Test public void aReplayMixEndsAtAContinuationThatHoldsNothing() throws Exception {
        byte[] initial = firstPage(REPLAY_MIX, "phantom", row(FIRST, REPLAY_MIX), row(SECOND, REPLAY_MIX));
        for (byte[] empty : List.of(nothingLeft(), continuation(null))) {
            var snapshot = PlaylistSyncPage.fetch(REPLAY_MIX, token -> token == null ? initial : empty);
            assertEquals(List.of(FIRST, SECOND), snapshot.tracks());

            byte[] renderer = snapshot.browseBytes();
            assertTrue(PlaylistSyncPage.matchesComplete(REPLAY_MIX, renderer, snapshot.tracks()));
            assertFalse(OfflineBrowsePagesLogic.isContinuation(renderer));
        }
    }

    @Test public void anotherPlaylistStillRefusesAContinuationThatHoldsNothing() {
        byte[] initial = firstPage(PLAYLIST, "next", row(FIRST));
        for (byte[] empty : List.of(nothingLeft(), continuation(null))) {
            assertThrows(IOException.class, () -> PlaylistSyncPage.fetch(PLAYLIST, token ->
                    token == null ? initial : empty));
        }
    }

    @Test public void aReplayMixStillRefusesAContinuationWithRowsOrTokensOutOfPlace() {
        byte[] initial = firstPage(REPLAY_MIX, "phantom", row(FIRST, REPLAY_MIX));
        byte[] rowsElsewhere = new ProtoWriter().message(14, wrap(5, row(SECOND, REPLAY_MIX))).toByteArray();
        byte[] tokenElsewhere = new ProtoWriter().message(14, wrap(52_047_593,
                new ProtoWriter().string(1, "more").toByteArray())).toByteArray();
        byte[] truncated = Arrays.copyOf(nothingLeft(), nothingLeft().length - 1);
        for (byte[] answer : List.of(rowsElsewhere, tokenElsewhere, truncated, firstPage(REPLAY_MIX, null,
                row(SECOND, REPLAY_MIX)))) {
            assertThrows(IOException.class, () -> PlaylistSyncPage.fetch(REPLAY_MIX, token ->
                    token == null ? initial : answer));
        }
    }

    @Test public void aReplayMixKeepsItsKnownTracksWhenItsContinuationCannotBeRead() throws Exception {
        byte[] initial = firstPage(REPLAY_MIX, "phantom", row(FIRST, REPLAY_MIX), row(SECOND, REPLAY_MIX));
        var snapshot = PlaylistSyncPage.fetch(REPLAY_MIX, token -> token == null ? initial : resentPage(),
                List.of(FIRST, SECOND));
        assertEquals(List.of(FIRST, SECOND), snapshot.tracks());

        byte[] renderer = snapshot.browseBytes();
        assertTrue(PlaylistSyncPage.matchesComplete(REPLAY_MIX, renderer, snapshot.tracks()));
        assertFalse(OfflineBrowsePagesLogic.isContinuation(renderer));
    }

    @Test public void aReplayMixKeepsTheTracksOfEveryPageBeforeTheContinuationThatCannotBeRead() throws Exception {
        byte[] initial = firstPage(REPLAY_MIX, "second", row(FIRST, REPLAY_MIX));
        byte[] second = continuation("third", row(SECOND, REPLAY_MIX));
        PlaylistSyncPage.Browse browse = token -> token == null ? initial : "second".equals(token) ? second
                : resentPage();
        assertEquals(List.of(FIRST, SECOND),
                PlaylistSyncPage.fetch(REPLAY_MIX, browse, List.of(FIRST, SECOND)).tracks());
        assertThrows(IOException.class, () -> PlaylistSyncPage.fetch(REPLAY_MIX, browse, List.of(FIRST)));
    }

    @Test public void aReplayMixRefusesAContinuationItCannotReadWhenTheKnownTracksDiffer() {
        byte[] initial = firstPage(REPLAY_MIX, "phantom", row(FIRST, REPLAY_MIX), row(SECOND, REPLAY_MIX));
        for (List<String> known : List.of(List.of(FIRST), List.of(SECOND, FIRST), List.of(FIRST, SECOND, THIRD),
                List.<String>of())) {
            assertThrows(IOException.class, () -> PlaylistSyncPage.fetch(REPLAY_MIX,
                    token -> token == null ? initial : resentPage(), known));
        }
    }

    @Test public void anotherPlaylistRefusesAContinuationItCannotReadEvenWhenItsTracksAreKnown() {
        byte[] initial = firstPage(PLAYLIST, "next", row(FIRST), row(SECOND));
        assertThrows(IOException.class, () -> PlaylistSyncPage.fetch(PLAYLIST,
                token -> token == null ? initial : resentPage(), List.of(FIRST, SECOND)));
    }

    @Test public void anIdentifiedEmptyShelfCanRemoveTheLastTrackWithoutLosingItsSavedRevision() throws Exception {
        var snapshot = PlaylistSyncPage.fetch(PLAYLIST, token -> firstPage(PLAYLIST, null));
        assertTrue(snapshot.tracks().isEmpty());

        File manifest = temporary.newFile("sources.json");
        OfflineSourceStore store = new OfflineSourceStore(manifest);
        store.remember(PLAYLIST, new SourceHeader("Original", "", ""), List.of(FIRST), 1, true);
        File page = store.stageBrowsePage(snapshot.browseBytes());
        assertTrue(store.replacePlaylist(store.get(PLAYLIST), snapshot.tracks(), new SourceHeader("Renamed", "", ""),
                page, 1, () -> true));
        store.retainWithCopies(Set.of(), Set.of());

        OfflineSourceStore restarted = new OfflineSourceStore(manifest);
        restarted.ensureLoaded();
        assertEquals("Renamed", restarted.get(PLAYLIST).title());
        assertTrue(restarted.get(PLAYLIST).videoIds().isEmpty());
        assertArrayEquals(snapshot.browseBytes(), restarted.readBrowsePage(PLAYLIST));
    }

    @Test public void maskingOneTrackPreservesTheOtherOccurrencesAndElementsUpdates() throws Exception {
        byte[] first = firstPage(PLAYLIST, null, row(FIRST), row(SECOND), row(FIRST));
        byte[] page = PlaylistSyncPage.fetch(PLAYLIST, token -> first).browseBytes();

        byte[] masked = PlaylistSyncPage.maskUnavailable(page, FIRST::equals);

        assertEquals(2, OfflineBrowsePagesLogic.occurrences(masked, FIRST.getBytes(StandardCharsets.UTF_8)));
        assertEquals(0, OfflineBrowsePagesLogic.occurrences(masked, SECOND.getBytes(StandardCharsets.UTF_8)));
        assertEquals(OfflineBrowsePagesLogic.frameworkUpdatesSize(page),
                OfflineBrowsePagesLogic.frameworkUpdatesSize(masked));
    }

    @Test public void onlyAnExactCompleteLegacyPageCanBeCommittedAsGenuine() throws Exception {
        List<String> ordered = List.of(FIRST, UNAVAILABLE, SECOND, FIRST);
        byte[] partial = firstPage(PLAYLIST, "next", row(FIRST), unavailable());
        byte[] exact = firstPage(PLAYLIST, null, row(FIRST), unavailable(), row(SECOND), row(FIRST));
        assertNull(PlaylistSyncPage.completeLegacy(PLAYLIST, partial, ordered));
        assertNull(PlaylistSyncPage.completeLegacy(PLAYLIST, exact, List.of(SECOND, UNAVAILABLE, FIRST, FIRST)));
        assertNull(PlaylistSyncPage.completeLegacy(PLAYLIST, exact, List.of(FIRST, UNAVAILABLE, SECOND)));
        assertNull(PlaylistSyncPage.completeLegacy(PLAYLIST, Arrays.copyOf(exact, exact.length - 1), ordered));
        assertTrue(PlaylistSyncPage.matchesComplete(PLAYLIST, PlaylistSyncPage.completeLegacy(PLAYLIST, exact, ordered),
                ordered));
    }

    @Test public void matchingLegacyPrefixKeepsItsNativeHeaderAndMenusAndAddsOnlyMissingRows() throws Exception {
        byte[] header = "saved native header".getBytes(StandardCharsets.UTF_8);
        byte[] menu = "saved native menu".getBytes(StandardCharsets.UTF_8);
        byte[] first = wrap(161_429_595, new ProtoWriter().message(5, OnlineWatchCommand.build(FIRST, PLAYLIST, 0))
                .message(9, menu).toByteArray());
        byte[] partial = firstPage(PLAYLIST, "next", first);
        partial = new ProtoWriter().raw(partial, 0, partial.length).message(13, header).toByteArray();
        List<String> saved = List.of(FIRST, UNAVAILABLE, SECOND, FIRST);
        var missing = new ArrayList<Integer>();

        byte[] repaired = PlaylistSyncPage.repairLegacy(PLAYLIST, partial, saved, position -> {
            missing.add(position);
            String track = saved.get(position);
            var metadata = PlaylistPage.isAvailable(track)
                    ? new OfflineBrowsePagesLogic.TrackMetadata(track, "Artist", 0, null) : null;
            return OfflineBrowsePagesLogic.fallbackRow(PLAYLIST, position, track, metadata, "Unavailable");
        });

        assertEquals(List.of(1, 2, 3), missing);
        assertTrue(PlaylistSyncPage.matchesComplete(PLAYLIST, repaired, saved));
        assertEquals(1, OfflineBrowsePagesLogic.occurrences(repaired, header));
        assertEquals(1, OfflineBrowsePagesLogic.occurrences(repaired, menu));
        assertEquals(2, OfflineBrowsePagesLogic.frameworkUpdatesSize(repaired));
        assertEquals(0, OfflineBrowsePagesLogic.occurrences(repaired, "next".getBytes(StandardCharsets.UTF_8)));
        assertNull(PlaylistSyncPage.repairLegacy(PLAYLIST, partial, List.of(SECOND, FIRST), position -> {
            throw new AssertionError("A mismatched prefix must not be spliced onto the saved queue");
        }));
    }

    @Test public void initialSnapshotCanBeCapturedAndReopenedWithoutAnotherNativeVisit() throws Exception {
        File manifest = temporary.newFile("sources.json");
        OfflineSourceStore store = new OfflineSourceStore(manifest);
        List<String> downloaded = List.of(FIRST, UNAVAILABLE, SECOND, FIRST);
        store.remember(PLAYLIST, new SourceHeader("Playlist", "Artist", ""), downloaded, 1, true);
        byte[] first = firstPage(PLAYLIST, "next", row(FIRST), unavailable());
        byte[] rest = continuation(null, row(SECOND), row(FIRST));
        PlaylistSyncPage.Snapshot captured = PlaylistSyncPage.fetch(PLAYLIST, token -> token == null ? first : rest);
        assertEquals(downloaded, captured.tracks());
        File page = store.stageBrowsePage(captured.browseBytes());
        assertTrue(store.replacePlaylist(store.get(PLAYLIST), downloaded, page, 1, () -> true));

        OfflineSourceStore restarted = new OfflineSourceStore(manifest);
        restarted.ensureLoaded();
        assertTrue(PlaylistSyncPage.matchesComplete(PLAYLIST, restarted.readBrowsePage(PLAYLIST), downloaded));
    }

    @Test public void onlyNewIdsCanTriggerTransfersAndAliasesReuseAnOwnedCopy() {
        List<String> previous = List.of(FIRST, UNAVAILABLE, SECOND);
        assertEquals(Set.of(), PlaylistSyncPlan.additions(previous, List.of(SECOND, FIRST, FIRST)));
        assertEquals(Set.of(THIRD), PlaylistSyncPlan.additions(previous, List.of(THIRD, THIRD, UNAVAILABLE, FIRST)));
        assertEquals(SECOND, OfflineCopyStore.copyId(THIRD, Set.of(SECOND), Map.of(THIRD, SECOND)));
        assertEquals(THIRD, OfflineCopyStore.copyId(THIRD, Set.of(SECOND, THIRD), Map.of(THIRD, SECOND)));
    }

    @Test public void savedTapUsesTheSelectedOccurrenceAfterUnavailableRows() {
        List<String> full = List.of(FIRST, UNAVAILABLE, SECOND, THIRD);
        List<OfflineWatchNext.Item> queue = List.of(item(FIRST), item(SECOND), item(FIRST));
        UnaryOperator<String> aliases = id -> THIRD.equals(id) ? FIRST : id;
        assertEquals(2, PlaylistSyncPlan.readyIndex(full, queue, FIRST, 3, aliases));
        assertEquals(1, PlaylistSyncPlan.readyIndex(full, queue, SECOND, 2, aliases));
        assertEquals(0, PlaylistSyncPlan.readyIndex(full, queue, FIRST, 2, aliases));
    }

    @Test public void previousRendererAndQueueSurviveCancellationAndColdReload() throws Exception {
        File manifest = temporary.newFile("sources.json");
        OfflineSourceStore store = new OfflineSourceStore(manifest);
        store.remember(PLAYLIST, null, List.of(FIRST), 1);
        byte[] first = firstPage(PLAYLIST, null, row(FIRST));
        assertTrue(store.replacePlaylist(store.get(PLAYLIST), List.of(FIRST), store.stageBrowsePage(first),
                2, () -> true));
        File staged = store.stageBrowsePage(firstPage(PLAYLIST, null, row(SECOND), row(FIRST)));
        assertFalse(store.replacePlaylist(store.get(PLAYLIST), List.of(SECOND, FIRST), staged, 3, () -> false));

        OfflineSourceStore reloaded = new OfflineSourceStore(manifest);
        reloaded.ensureLoaded();
        assertEquals(List.of(FIRST), reloaded.get(PLAYLIST).videoIds());
        assertArrayEquals(first, reloaded.readBrowsePage(PLAYLIST));
        assertFalse(staged.exists());
    }

    @Test public void removedOrReplacedSourceCannotBeResurrectedByOldWork() throws Exception {
        OfflineSourceStore store = new OfflineSourceStore(temporary.newFile("sources.json"));
        store.remember(PLAYLIST, null, List.of(FIRST), 1);
        var previous = store.get(PLAYLIST);
        File staged = store.stageBrowsePage(firstPage(PLAYLIST, null, row(SECOND)));
        store.remove(PLAYLIST);
        assertFalse(store.replacePlaylist(previous, List.of(SECOND), staged, 3, () -> true));
        assertNull(store.get(PLAYLIST));

        store.remember(PLAYLIST, null, List.of(THIRD), 4);
        assertFalse(store.replacePlaylist(previous, List.of(SECOND), staged, 5, () -> true));
        assertEquals(List.of(THIRD), store.get(PLAYLIST).videoIds());
        store.clear();
        assertFalse(staged.exists());
    }

    @Test public void explicitRemovalHonorsSharedPendingAndIndividualOwnership() {
        var sources = Map.of(PLAYLIST, List.of(FIRST, SECOND, THIRD), "pending", List.of(FIRST));
        var removal = CopyOwnership.removing(PLAYLIST, sources, Set.of(SECOND), Set.of(FIRST, SECOND, THIRD));
        assertEquals(List.of(THIRD), removal.deleteCopies());
        assertEquals(List.of(SECOND), removal.deleteVideos());
        assertEquals(List.of(FIRST, SECOND), removal.kept());
    }

    @Test public void onlyValidatedUnmeteredInternetWifiIsEligible() {
        assertTrue(PlaylistSyncPlan.wifiEligible(true, true, true, true));
        assertFalse(PlaylistSyncPlan.wifiEligible(false, true, true, true));
        assertFalse(PlaylistSyncPlan.wifiEligible(true, false, true, true));
        assertFalse(PlaylistSyncPlan.wifiEligible(true, true, false, true));
        assertFalse(PlaylistSyncPlan.wifiEligible(true, true, true, false));
    }

    private static OfflineWatchNext.Item item(String id) {
        return new OfflineWatchNext.Item(id, "Song", "Artist", "", 1000, null);
    }

    private static byte[] firstPage(String id, String token, byte[]... rows) {
        byte[] section = wrap(49_399_797, wrap(1, wrap(175_617_300, shelf(id, token, rows))));
        byte[] contents = wrap(58_173_949, wrap(1, wrap(58_174_010, wrap(4, section))));
        return new ProtoWriter().message(9, contents).message(777, new byte[]{8, 1}).toByteArray();
    }

    private static byte[] continuation(String token, byte[]... rows) {
        return new ProtoWriter().message(10, wrap(175_617_300, shelf(null, token, rows)))
                .message(777, new byte[]{16, 1}).toByteArray();
    }

    private static byte[] shelf(String id, String token, byte[]... rows) {
        ProtoWriter shelf = new ProtoWriter();
        if (id != null) shelf.string(1, id);
        for (byte[] row : rows) shelf.message(3, row);
        if (token != null) shelf.message(10, wrap(52_047_593, new ProtoWriter().string(1, token).toByteArray()));
        return shelf.toByteArray();
    }

    private static byte[] row(String id) {
        return row(id, PLAYLIST);
    }

    private static byte[] row(String id, String playlist) {
        return wrap(161_429_595, wrap(5, OnlineWatchCommand.build(id, playlist, 0)));
    }

    /** What a continuation with no list in it looks like: a response context and nothing else. */
    private static byte[] nothingLeft() {
        return new ProtoWriter().message(1, new ProtoWriter().string(6, "context").toByteArray()).toByteArray();
    }

    /** A continuation that answers with a whole first page again, which is not a playlist shelf continuation. */
    private static byte[] resentPage() {
        return firstPage(REPLAY_MIX, null, row(FIRST, REPLAY_MIX), row(SECOND, REPLAY_MIX));
    }

    private static byte[] unavailable() {
        return wrap(161_429_595, new ProtoWriter().message(3, new byte[0])
                .message(12, new ProtoWriter().string(1, "set video ID").toByteArray()).toByteArray());
    }

    private static byte[] wrap(int field, byte[] bytes) {
        return new ProtoWriter().message(field, bytes).toByteArray();
    }
}
