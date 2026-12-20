/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.settings.BaseSettings.DEBUG;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import app.morphe.extension.music.patches.crossfade.CrossfadeEngine.NextAvailability;
import app.morphe.extension.shared.utils.Logger;

/** Shares the native automatic queue boundary with crossfade, without changing the manual Next action. */
public final class StreamShuffleBoundary {
    /** Implemented by the native local queue model, not the selector decorator. */
    public interface Model {
        /** The committed playlist ID, or null outside its primary lane. */
        @Nullable String rvxShufflePlaylistId();
        /** The same committed ID without the cursor check, for admission diagnostics only. */
        @Nullable String rvxShuffleCommittedPlaylistId();
        boolean rvxShuffleEnabled();
        /** The native AUTONAV selector, including the primary queue and native repeat rules. */
        boolean rvxShuffleHasAutomaticNext();
    }

    /** Implemented by the native local queue model to read the playlist of a restored queue. */
    public interface RestoredPlaylist {
        /**
         * Parses the saved Watch Next response and returns its playlist panel, or null if it has none.
         * Fails on bytes that are not a complete response.
         */
        @Nullable Object rvxParseRestoredPlaylist(byte[] response) throws Exception;

        /** Commits the panel returned by {@link #rvxParseRestoredPlaylist}, or clears the playlist for null. */
        void rvxCommitRestoredPlaylist(@Nullable Object panel);
    }

    private static final AtomicInteger admissionLogsRemaining = new AtomicInteger(32);
    private static final AtomicBoolean restoreFailureLogged = new AtomicBoolean();
    private static final AtomicInteger localShuffleLogsRemaining = new AtomicInteger(24);
    private static final ThreadLocal<Boolean> crossfadeProbe = new ThreadLocal<>();

    private StreamShuffleBoundary() {}

    /**
     * Called by native queue restoration after it has replaced the queue contents. Never throws: stock restoration
     * continues unchanged and the restored queue is only left without a remembered shuffle playlist.
     */
    public static void restoreShufflePlaylist(Object model, @Nullable byte[] savedResponse) {
        try {
            if (!(model instanceof RestoredPlaylist queue)) return;

            queue.rvxCommitRestoredPlaylist(parseRestoredPlaylist(queue, savedResponse));
        } catch (Exception ex) {
            reportRestoreFailure(ex);
        }
    }

    @Nullable
    private static Object parseRestoredPlaylist(RestoredPlaylist queue, @Nullable byte[] savedResponse) {
        if (savedResponse == null || savedResponse.length == 0) return null;

        try {
            return queue.rvxParseRestoredPlaylist(savedResponse);
        } catch (Exception ex) {
            reportRestoreFailure(ex);
            return null;
        }
    }

    private static void reportRestoreFailure(Exception ex) {
        if (restoreFailureLogged.compareAndSet(false, true)) {
            Logger.printException(() -> "Restored shuffle playlist skipped", ex);
        } else {
            Logger.printDebug(() -> "Restored shuffle playlist skipped", ex);
        }
    }

    /** Called only for a completion the native queue has identified as automatic radio. */
    public static boolean keepAutomaticRadioInSecondaryLane(Object model) {
        return automaticRadioRestricted(model, false);
    }

    /** Called at stock automatic radio admission. No source I/O or queue mutation. */
    public static boolean restrictRadio(Object model) {
        boolean log = DEBUG.get() && admissionLogsRemaining.get() > 0 && crossfadeProbe.get() == null
                && takeLog(admissionLogsRemaining);
        return automaticRadioRestricted(model, log);
    }

    private static boolean automaticRadioRestricted(Object model, boolean log) {
        if (!(model instanceof Model queue)) return false;
        boolean shuffled = queue.rvxShuffleEnabled();
        if (!shuffled && !log) return false;

        String primaryId = queue.rvxShufflePlaylistId();
        String sourceId = namedSourceId(primaryId);
        DownloadedRegistry registry = sourceId != null || log ? DownloadedMarkers.loadedRegistry() : null;
        boolean saved = registry != null && sourceId != null && ownsSavedPlaylist(registry, sourceId);
        boolean restrict = shuffled && saved;

        if (log) {
            String committedId = primaryId != null ? primaryId : queue.rvxShuffleCommittedPlaylistId();
            String committedSource = primaryId == null ? namedSourceId(committedId) : null;
            boolean savedSource = saved || registry != null && committedSource != null
                    && ownsSavedPlaylist(registry, committedSource);
            Logger.printDebug(() -> "Auto radio admission: shuffled=" + shuffled
                    + " playlist=" + playlistForLog(committedId) + " primary=" + (primaryId != null)
                    + " registryReady=" + (registry != null) + " savedSource=" + savedSource
                    + " restricted=" + restrict);
        }
        return restrict;
    }

    private static boolean takeLog(AtomicInteger budget) {
        int remaining = budget.get();
        return remaining > 0 && budget.compareAndSet(remaining, remaining - 1);
    }

    /**
     * Ordinary Shuffle On may use stock local shuffle only if the primary lane already holds the complete list.
     * Native calls this before publishing the new shuffle mode.
     */
    public static boolean shouldShuffleLocally(Object model) {
        // The model can implement Queue before its optional rvxOfflineVideoId bridge has been installed.
        if (!OfflineQueueActions.supported()) return false;
        if (!(model instanceof Model identity) || !(model instanceof OfflineQueueActions.Queue queue)) return false;

        boolean log = DEBUG.get() && takeLog(localShuffleLogsRemaining);
        DownloadedRegistry registry = DownloadedMarkers.loadedRegistry();
        if (registry == null && !log) return false;

        String playlistId = identity.rvxShufflePlaylistId();
        String sourceId = namedSourceId(playlistId);
        List<String> expected = registry == null || sourceId == null ? null
                : registry.sourceTracks(savedPlaylist(registry, sourceId));
        if (expected == null && !log) return false;

        int size = queue.rvxOfflineSize();
        int cursor = queue.rvxOfflineCursor();
        boolean local = primaryLaneMatches(queue, cursor, size, expected, id -> {
            String song = VideoCopyStore.songIfLoaded(id);
            return registry.canonicalId(song == null ? id : song);
        });
        if (log) {
            String committedId = playlistId != null ? playlistId : identity.rvxShuffleCommittedPlaylistId();
            List<String> remembered = registry == null || expected != null ? expected : registry.sourceTracks(sourceId);
            Logger.printDebug(() -> "Ordinary Shuffle On: playlist=" + playlistForLog(committedId)
                    + " laneSize=" + size + " cursor=" + cursor + " cursorInBounds=" + (cursor >= 0 && cursor < size)
                    + " expectedSize=" + (remembered == null ? -1 : remembered.size())
                    + " registryReady=" + (registry != null) + " savedSource=" + (expected != null)
                    + " local=" + local);
        }
        return local;
    }

    static boolean primaryLaneMatches(OfflineQueueActions.Queue queue, int cursor, int size,
                                      @Nullable List<String> expected, UnaryOperator<String> canonical) {
        if (expected == null || cursor < 0 || cursor >= size || size > expected.size()) return false;

        // The usual native lane is still in saved order, so avoid allocating an occurrence map unless it differs.
        int index = 0;
        for (String id : expected) {
            if (!PlaylistPage.isAvailable(id)) continue;
            if (index >= size) return false;
            String actual = primaryVideoId(queue, index);
            if (actual == null) return false;
            if (!id.equals(actual) && !canonical.apply(id).equals(canonical.apply(actual))) {
                return samePrimaryOccurrences(queue, size, expected, canonical);
            }
            index++;
        }
        return index == size;
    }

    private static boolean samePrimaryOccurrences(OfflineQueueActions.Queue queue, int size, List<String> expected,
                                                   UnaryOperator<String> canonical) {
        Map<String, Integer> remaining = new HashMap<>();
        for (String id : expected) {
            if (PlaylistPage.isAvailable(id)) remaining.merge(canonical.apply(id), 1, Integer::sum);
        }
        for (int index = 0; index < size; index++) {
            String actual = primaryVideoId(queue, index);
            if (actual == null) return false;
            String id = canonical.apply(actual);
            Integer count = remaining.get(id);
            if (count == null) return false;
            if (count == 1) remaining.remove(id);
            else remaining.put(id, count - 1);
        }
        return remaining.isEmpty();
    }

    /** Stock mirrors insertions into its Undo baseline, but removed or replaced occurrences can remain there. */
    public static void reconcileLocalShuffleUndo(Object model, List<Object> baseline) {
        if (!(model instanceof OfflineQueueActions.Queue queue)) return;

        int size = queue.rvxOfflineSize();
        Map<Object, Integer> live = new IdentityHashMap<>();
        for (int index = 0; index < size; index++) live.merge(queue.rvxOfflineItem(index), 1, Integer::sum);

        // Keep the original order of surviving occurrences. A same-video duplicate may be a different row.
        baseline.removeIf(row -> !consumeOccurrence(live, row));
        if (live.isEmpty()) return;

        // A replacement need not update the baseline. Keep unmatched live rows in their current relative order.
        for (int index = 0; index < size; index++) {
            Object row = queue.rvxOfflineItem(index);
            if (consumeOccurrence(live, row)) baseline.add(row);
        }
    }

    private static boolean consumeOccurrence(Map<Object, Integer> remaining, Object row) {
        Integer count = remaining.get(row);
        if (count == null) return false;
        if (count == 1) remaining.remove(row);
        else remaining.put(row, count - 1);
        return true;
    }

    @Nullable
    private static String primaryVideoId(OfflineQueueActions.Queue queue, int index) {
        Object row = queue.rvxOfflineItem(index);
        return row == null ? null : queue.rvxOfflineVideoId(row);
    }

    /** UNKNOWN leaves crossfade's stock MediaSession availability check in charge. */
    public static NextAvailability automaticAvailability() {
        if (!DEBUG.get() || admissionLogsRemaining.get() == 0) {
            return automaticAvailability(PlayerFallback::localQueue, StreamShuffleBoundary::ownsSavedPlaylist);
        }

        // Crossfade polls the same selector before the actual queue admission; don't spend the log budget on polls.
        crossfadeProbe.set(Boolean.TRUE);
        try {
            return automaticAvailability(PlayerFallback::localQueue, StreamShuffleBoundary::ownsSavedPlaylist);
        } finally {
            crossfadeProbe.remove();
        }
    }

    static NextAvailability automaticAvailability(Supplier<Object> liveQueue, Predicate<String> savedSource) {
        if (!(liveQueue.get() instanceof Model queue)) return NextAvailability.UNKNOWN;

        String playlistId = scopedPlaylist(queue, savedSource);
        if (playlistId == null) return NextAvailability.UNKNOWN;

        boolean hasNext = queue.rvxShuffleHasAutomaticNext();
        if (liveQueue.get() != queue || !playlistId.equals(queue.rvxShufflePlaylistId()) || !queue.rvxShuffleEnabled()) {
            return NextAvailability.UNKNOWN;
        }
        return hasNext ? NextAvailability.AVAILABLE : NextAvailability.UNAVAILABLE;
    }

    @Nullable
    private static String scopedPlaylist(Model queue, Predicate<String> savedSource) {
        if (!queue.rvxShuffleEnabled()) return null;

        String playlistId = queue.rvxShufflePlaylistId();
        String sourceId = namedSourceId(playlistId);
        return sourceId != null && savedSource.test(sourceId) ? playlistId : null;
    }

    @Nullable
    private static String namedSourceId(@Nullable String playlistId) {
        if (playlistId == null) return null;

        String sourceId = OfflineReplayLogic.sourceOf(playlistId);
        if (sourceId == null) sourceId = OfflineReplayLogic.sourceOfBrowseId(playlistId);
        boolean named = OfflineReplayLogic.isShufflePlaylistId(sourceId)
                || OfflineBrowsePagesLogic.isAlbumPage(sourceId);
        return named ? sourceId : null;
    }

    static String playlistForLog(@Nullable String playlistId) {
        if (playlistId == null) return "none";
        if (playlistId.startsWith("RD") || playlistId.startsWith("VLRD")) return "radio";

        String sourceId = namedSourceId(playlistId);
        return sourceId != null && (sourceId.startsWith("PL") || sourceId.startsWith("OLAK5uy_"))
                ? playlistId : "other";
    }

    private static boolean ownsSavedPlaylist(String sourceId) {
        DownloadedRegistry registry = DownloadedMarkers.loadedRegistry();
        return registry != null && ownsSavedPlaylist(registry, sourceId);
    }

    private static boolean ownsSavedPlaylist(DownloadedRegistry registry, String sourceId) {
        return savedPlaylist(registry, sourceId) != null;
    }

    @Nullable
    private static String savedPlaylist(DownloadedRegistry registry, String sourceId) {
        if (ownsSavedSource(registry, sourceId)) return sourceId;

        // Album page IDs and audio playlist IDs may differ. Only the verified saved page mapping may join them.
        if (OfflineBrowsePagesLogic.isAlbumPage(sourceId)) {
            String playlistId = OfflineBrowsePages.sourceOf(sourceId);
            return !sourceId.equals(playlistId) && ownsSavedSource(registry, playlistId) ? playlistId : null;
        }
        String albumPage = OfflineBrowsePages.albumPageIfLoaded(sourceId);
        return albumPage != null && ownsSavedSource(registry, albumPage) ? albumPage : null;
    }

    private static boolean ownsSavedSource(DownloadedRegistry registry, String sourceId) {
        OfflineSourceStore.Source source = OfflineCopyStore.source(sourceId);
        if ((source == null || !source.explicitStream()) && NativePlaylistStore.hasSavedSource(sourceId)) return false;
        return registry.isSourceDownloaded(sourceId);
    }
}
