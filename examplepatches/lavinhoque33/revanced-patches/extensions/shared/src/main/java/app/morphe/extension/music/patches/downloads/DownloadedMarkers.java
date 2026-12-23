/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-11-30.
 * Modified by lavinhoque33, 2026-11-27.
 * Modified by lavinhoque33, 2026-11-26.
 * Modified by lavinhoque33, 2026-11-19.
 * Modified by lavinhoque33, 2026-11-18.
 * Modified by lavinhoque33, 2026-11-17.
 * Modified by lavinhoque33, 2026-11-13
 * Written by lavinhoque33, 2026-11-07.
 * Modified by lavinhoque33, 2026-11-10
 */
package app.morphe.extension.music.patches.downloads;

import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import com.google.protobuf.MessageLite;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Green checks for stream copies of Play downloads locally: a small check at the end of a song row or a completed
 * playlist card in Downloads and in the Library (a list row, or a card of the grid view), and one on the Download
 * button of a completed playlist or album page. A song that was only saved as a local file has no stream copy and
 * no check. The checks use an in-memory {@link DownloadedRegistry}: nothing is read from disk or MediaStore while a
 * row or header binds.
 */
@SuppressWarnings("unused")
public final class DownloadedMarkers {
    private static final String TRACKS_PREFERENCES = "rvx_native_playlist_tracks";
    /** A pending list is true, or names a qualifying individual copy if its active worker still owns completion. */
    private static final String PENDING_PREFERENCES = "rvx_playlist_downloads_pending";
    private static final long REVALIDATE_INTERVAL_MILLIS = 5_000;

    private static final DownloadedRegistry registry = new DownloadedRegistry();
    private static final long LOAD_RETRY_MILLIS = 30_000;
    private static final AtomicBoolean loadStarted = new AtomicBoolean();
    /** When the last load failed, so the next try waits; 0 when none failed. */
    private static volatile long loadFailedAt;
    private static final CoalescedRunner refresh = new CoalescedRunner(Utils::runOnMainThread,
            DownloadedMarkers::refreshViews);
    private static final AtomicBoolean revalidating = new AtomicBoolean();
    private static volatile boolean loaded;
    private static boolean recoveredPending; // Under PlaylistSync.MUTATION.
    private static volatile long lastRevalidation;
    private static final DownloadedRowLog rowLog = new DownloadedRowLog();

    // Main thread only. Values hold weak references: a value must never keep its key's view tree alive.
    private static final Map<View, RowState> rows = new WeakHashMap<>();
    private static final Map<ViewGroup, DownloadedHeaders.State> headers = new WeakHashMap<>();

    /** What is known of a list row's view; the model is only weakly held, the row's view tree owns the check. */
    static final class RowState {
        static final RowState NOT_A_ROW = new RowState("none");

        /** The end slot of the row's layout, see {@link RowEndCheck#slotKind}. */
        final String kind;
        @Nullable WeakReference<Object> model;
        /** Null for other rows or until decoded; empty for an ineligible Downloads playlist card. */
        @Nullable String playlistSourceId;
        /** The playlist is a row of the Library page that carries no marker of ours: it is checked there only. */
        boolean libraryRow;
        final RowEndCheck end = new RowEndCheck();
        @Nullable WeakReference<View> songMenu;
        String lastOutcome = "";

        RowState(String kind) {
            this.kind = kind;
        }
    }

    private DownloadedMarkers() {}

    static boolean enabled() {
        return StreamSwap.supported() && Settings.DOWNLOADED_CHECKMARKS.get();
    }

    /** Starts the background load of the stream copy ids, if it has not started. */
    static void warmUp() {
        ensureLoaded();
    }

    /** The in-memory stream copies once they are loaded, otherwise null. No I/O. */
    @Nullable
    static DownloadedRegistry loadedRegistry() {
        return loaded ? registry : null;
    }

    static boolean isSourceDownloaded(@Nullable String sourceId) {
        return loaded && HeaderDownloadState.isSaved(registry.isSourceDownloaded(sourceId),
                PlaylistDownloads.isRunning(sourceId));
    }

    /** Whether a playlist in a list shows the check: all of it is stream copies, never device files. */
    static boolean isStreamPlaylistSaved(@Nullable String sourceId) {
        return sourceId != null && !sourceId.isEmpty() && !NativeDownloads.deviceLibrary()
                && OfflineCopyStore.source(sourceId) != null && isSourceDownloaded(sourceId);
    }

    /** False when no Library playlist can have a check: the checks are off or no stream copy exists. */
    static boolean mayCheckLibraryPlaylists() {
        return enabled() && !NativeDownloads.deviceLibrary()
                && (StreamTransfers.busy() || !loaded || registry.hasTracks());
    }

    static boolean isPlaylistPending(String sourceId) {
        return registry.isPending(sourceId);
    }

    static boolean isStreamSourceRetained(String sourceId) {
        if (registry.isPending(sourceId)) return true;
        OfflineSourceStore.Source source = OfflineCopyStore.source(sourceId);
        return source != null && OfflineCopyStore.ownsStreamSource(source);
    }

    static boolean canResumeStreamSource(String sourceId) {
        return isStreamSourceRetained(sourceId)
                && (registry.isPending(sourceId) || !registry.isSourceDownloaded(sourceId));
    }

    /** The automatic worker can start on cold launch, before the header registry is loaded. */
    static boolean hasPendingDownload(String sourceId) {
        return pendingPreferences().contains(sourceId);
    }

    @Nullable
    static PlaylistTransfer.Progress playlistProgress(String sourceId) {
        if (!canResumeStreamSource(sourceId)) return null;

        List<String> tracks = registry.sourceTracks(sourceId);
        if (tracks == null) return null;

        PlaylistTransfer.Progress progress = PlaylistTransfer.progress(tracks, id -> {
            String copyId = registry.canonicalId(id);
            return registry.hasOwnCopy(copyId) && OfflineCopyStore.has(copyId);
        });
        return progress.total() > 0 ? progress : null;
    }

    /** Injection point: the final bind of every list row presenter, with its root view and its model. */
    public static void onRowBound(View view, Object model) {
        try {
            RowState state = rows.get(view);
            if (state != null && state.songMenu != null) {
                View old = state.songMenu.get();
                if (old != null) RowEndIndicators.visibility(old, false);
            }
            if (!enabled() && !LibraryLanding.hasSongRows()) {
                if (state != null && state != RowState.NOT_A_ROW) {
                    StreamIndicators.hide(view);
                    state.model = null;
                    state.playlistSourceId = null;
                    state.libraryRow = false;
                    state.end.hide();
                }
                return;
            }

            if (state == null) {
                String kind = RowEndCheck.slotKind(view);
                state = kind == null ? RowState.NOT_A_ROW : new RowState(kind);
                rows.put(view, state);
                if (kind == null) rowLog.notASongRow(view.getClass().getSimpleName());
            }
            if (state == RowState.NOT_A_ROW) return;

            if (LibraryLanding.hasSongRows()) {
                String song = DownloadsPageLogic.songId(DownloadedModels.serialize(model));
                if (song != null) bindSongMenu(view, state, song);
            }
            state.model = new WeakReference<>(model);
            state.playlistSourceId = null;
            state.libraryRow = false;
            ensureLoaded();
            applyRow(view, state);
            if (state.playlistSourceId != null && !state.playlistSourceId.isEmpty()) revalidateLater();
        } catch (Exception ex) {
            Logger.printException(() -> "Could not mark a downloaded row", ex);
        }
    }

    /** Injection point: the final bind of the grid card presenter, with its root view and its model. */
    public static void onCardBound(View card, Object model) {
        try {
            if (mayCheckLibraryPlaylists()) ensureLoaded();
            LibraryCardChecks.onBound(card, model);
        } catch (Exception ex) {
            Logger.printException(() -> "Could not mark a downloaded card", ex);
        }
    }

    /** Injection point: the header of a playlist or album page, after its elements were added to the container. */
    public static void onHeaderBound(ViewGroup container, Object model) {
        try {
            DownloadedHeaders.State state = headers.get(container);
            if (state == null) {
                state = new DownloadedHeaders.State();
                headers.put(container, state);
            }
            boolean checks = enabled();
            boolean supported = StreamSwap.supported();
            state.sourceIds = supported && model instanceof MessageLite lite
                    ? HeaderPlaylistId.findAll(lite.toByteArray()) : Collections.emptyList();
            state.host = new WeakReference<>(null);
            state.progress.bind(container, state.sourceIds);
            if (!state.sourceIds.isEmpty()) {
                ensureLoaded();
                revalidateLater();
                if (checks) {
                    for (String sourceId : state.sourceIds) OfflineCopyStore.captureHeaderLater(sourceId);
                }
            }
            DownloadedAlbumRows.onBound(container, state.albumRows);
            DownloadedHeaders.apply(container, state);
        } catch (Exception ex) {
            Logger.printException(() -> "Could not mark a downloaded playlist", ex);
        }
    }

    private static void bindSongMenu(View row, RowState state, String id) {
        View menu = state.songMenu == null ? null : state.songMenu.get();
        if (menu == null || menu.getParent() == null) {
            var icon = new android.widget.TextView(row.getContext());
            icon.setText("\u22EE");
            icon.setGravity(android.view.Gravity.CENTER);
            icon.setTextSize(22);
            icon.setTextColor(app.morphe.extension.shared.utils.BaseThemeUtils.getAppForegroundColor());
            if (!RowEndIndicators.add(row, icon, 40)) return;
            state.songMenu = new WeakReference<>(icon);
            menu = icon;
        }
        menu.setContentDescription(app.morphe.extension.shared.utils.StringRef.str("morphe_music_transfer_manage"));
        menu.setOnClickListener(v -> StreamSheet.song(id));
        RowEndIndicators.visibility(menu, true);
    }

    private static void applyRow(View view, RowState state) {
        StreamIndicators.hide(view);
        Object model = state.model == null ? null : state.model.get();
        byte[] bytes;
        String id = null;
        String reason;
        if (!enabled()) {
            reason = "setting-off";
        } else if (state.playlistSourceId != null) {
            applyPlaylistCard(view, state);
            return;
        } else if (model == null) {
            reason = "model-gone";
        } else if (!registry.hasTracks() && !StreamTransfers.busy() && !StreamTransfers.hasSingles()
                && (loaded || !(DownloadsPage.hasBuilt() || LibraryLanding.hasBuilt()))) {
            reason = "registry-empty";
        } else if ((bytes = DownloadedModels.serialize(model)) == null) {
            reason = "model-has-no-proto";
        } else {
            state.playlistSourceId = DownloadsPageLogic.playlistCardSourceId(bytes);
            if (state.playlistSourceId == null) {
                // A playlist row the server sent has no marker of ours; it is never a song, whatever its play
                // button holds, and it is checked on the Library page only.
                state.playlistSourceId = LibraryPlaylistId.of(bytes);
                state.libraryRow = state.playlistSourceId != null;
            }
            if (state.playlistSourceId != null) {
                applyPlaylistCard(view, state);
                return;
            }

            if (StreamTransfers.busy() || StreamTransfers.hasSingles()) {
                for (String candidate : DownloadedRegistry.candidateIds(bytes, 3)) {
                    if (StreamIndicators.bind(view, null, candidate, false)) {
                        state.end.hide();
                        return;
                    }
                }
            }
            id = registry.findDownloaded(bytes);
            if (id == null) id = registry.findDownloadedLoose(bytes);
            reason = id == null ? "id-not-downloaded" : "downloaded";
        }

        showRowCheck(view, state, id, reason);
    }

    private static void applyPlaylistCard(View view, RowState state) {
        String id = state.playlistSourceId;
        if (StreamIndicators.bind(view, null, id, true)) {
            state.end.hide();
            return;
        }
        boolean saved = isStreamPlaylistSaved(id)
                && (!state.libraryRow || LibraryPageScope.contains(view, () -> reapplyRow(view)));
        showRowCheck(view, state, saved ? id : null, saved ? "playlist-downloaded" : "playlist-not-downloaded");
    }

    private static void reapplyRow(View view) {
        RowState state = rows.get(view);
        if (state != null && state != RowState.NOT_A_ROW) applyRow(view, state);
    }

    private static void showRowCheck(View view, RowState state, @Nullable String id, String reason) {
        String outcome;
        if (id == null) {
            state.end.hide();
            outcome = "hidden";
        } else {
            outcome = state.end.show(view);
        }
        rowLog.decided(state, reason, id, outcome);
    }

    /** Called after both the media and a matching offline playback response have been published. */
    static void onStreamCopyKept(String videoId) {
        if (registry.add(videoId)) refreshLater();
        else refresh.request();
    }

    /** Called under MUTATION when a single download commits a music-video alias for its song. */
    static void onAlias(String alias, String songId) {
        registry.addAlias(alias, songId);
        onIndividualStreamCopyKept(songId, alias);
        refreshLater();
    }

    /** Called under MUTATION after a single's media and response (or its alias) are committed. */
    static void onIndividualStreamCopyKept(String copyId, @Nullable String alias) {
        var pending = pendingPreferences();
        Set<String> sources = pending.getAll().keySet();
        if (sources.isEmpty()) return;

        OfflineCopyStore.loadSources();
        var canonical = PlaylistDownloads.streamCopyIds();
        if (alias != null && !copyId.equals(canonical.apply(alias))) return;

        for (String id : sources) {
            if (!PlaylistDownloads.acceptsIndividualCompletion(id)) continue;

            OfflineSourceStore.Source source = pendingStreamSource(id);
            if (source == null || alias != null && !source.videoIds().contains(alias)) continue;

            Set<String> complete = completedCopies(source, canonical, copyId::equals);
            if (complete.isEmpty()) continue;

            if (PlaylistDownloads.isRunning(id)) {
                // The worker still owns the list (and may still be saving videos). Retain the evidence across
                // process death, but let the worker resolve it only after releasing its run.
                if (!pending.edit().putString(id, copyId).commit()) {
                    Logger.printWarn(() -> "Could not defer completion of " + id);
                }
            } else {
                finishIndividuallyCompletedSource(source, complete);
            }
        }
    }

    /** The owner is gone. A cancelled/deleted list or a paused video pass must not call this. Under MUTATION. */
    static void finishDeferredPlaylist(String id) {
        var pending = pendingPreferences();
        if (!pending.contains(id) || !(pending.getAll().get(id) instanceof String copyId)) return;

        OfflineSourceStore.Source source = pendingStreamSource(id);
        if (source == null) return;

        Set<String> complete = completedCopies(source, PlaylistDownloads.streamCopyIds(), copyId::equals);
        if (!complete.isEmpty()) finishIndividuallyCompletedSource(source, complete);
    }

    /** Reconciles on local storage before cold auto-resume selection, including pending records from older builds. */
    static void recoverIndividuallyCompletedSources() {
        synchronized (PlaylistSync.MUTATION) {
            if (recoveredPending) return;

            var pending = pendingPreferences().getAll();
            if (!pending.isEmpty()) {
                OfflineCopyStore.loadSources();
                var canonical = PlaylistDownloads.streamCopyIds();
                Set<String> individuals = RawAudioStore.individualIds();
                for (var entry : pending.entrySet()) {
                    String id = entry.getKey();
                    if (PlaylistDownloads.isRunning(id)) continue;

                    OfflineSourceStore.Source source = pendingStreamSource(id);
                    if (source == null) continue;

                    String deferred = entry.getValue() instanceof String copyId ? copyId : null;
                    Set<String> complete = PlaylistTransfer.recoverIndividualCompletion(source.videoIds(),
                            canonical, PlaylistPause.isPaused(id), deferred,
                            track -> individuallySavedAfter(track, individuals, source.updatedAt()),
                            PlaylistDownloads::offlineReady);
                    if (!complete.isEmpty()) finishIndividuallyCompletedSource(source, complete);
                }
            }
            recoveredPending = true;
        }
    }

    @Nullable
    private static OfflineSourceStore.Source pendingStreamSource(String id) {
        OfflineSourceStore.Source source = OfflineCopyStore.source(id);
        return source != null && source.explicitStream() ? source : null;
    }

    private static boolean individuallySavedAfter(String id, Set<String> individuals, long startedAt) {
        if (!individuals.contains(id)) return false;

        RawAudioFiles.Entry copy = RawAudioStore.find(id);
        return copy != null && copy.fileModified() > startedAt;
    }

    private static Set<String> completedCopies(OfflineSourceStore.Source source, UnaryOperator<String> canonical,
                                                Predicate<String> individual) {
        return PlaylistTransfer.completedByIndividual(source.videoIds(), canonical, individual,
                PlaylistDownloads::offlineReady);
    }

    private static void finishIndividuallyCompletedSource(OfflineSourceStore.Source source, Set<String> copies) {
        String id = source.id();
        var tracks = trackPreferences();
        String encoded = DownloadedRegistry.encode(source.videoIds());
        // The source index is authoritative even if the original worker was stopped before writing its marker list.
        if (!encoded.equals(tracks.getString(id, null)) && !tracks.edit().putString(id, encoded).commit()) {
            Logger.printWarn(() -> "Could not remember the completed tracks of " + id);
            return;
        }

        registry.putSource(id, source.videoIds());
        registry.addAll(copies);
        try {
            onPlaylistCompleted(id);
            Logger.printInfo(() -> "PlaylistDownloads: completed from individual download " + id);
            PlaylistSync.individualTransferCompleted(id);
            OfflineReplay.refreshSavedSource(id);
        } catch (IOException ex) {
            Logger.printWarn(() -> "Could not complete the pending download of " + id, ex);
        }
    }

    /** Called when a track's stream copy was deleted. */
    static void onStreamCopyRemoved(String videoId) {
        if (registry.remove(videoId)) refreshLater();
    }

    /** Called when every stream copy was deleted: no row or header keeps its check. */
    static void onStreamCopiesCleared() {
        registry.clear();
        refreshLater();
    }

    /**
     * Called when the download of a whole playlist or album with stream copies starts: the list is remembered at once,
     * with its tracks, as not finished. The songs it holds are then not loose whatever happens to the download, and
     * it has no check until {@link #onPlaylistCompleted}; a download that is cut off leaves it pending across
     * restarts. The offline store also keeps the header
     * ({@code title}, subtitle, cover url) the download resolved, for the offline lists.
     */
    static void onPlaylistStarted(String sourceId, List<String> videoIds, SourceHeader header) throws Exception {
        var pending = pendingPreferences();
        if (!pending.contains(sourceId) && !pending.edit().putBoolean(sourceId, true).commit()) {
            throw new IOException("Could not remember that a playlist download started");
        }
        OfflineCopyStore.rememberSource(sourceId, header, videoIds, true);
        registry.start(sourceId, videoIds);
        if (!trackPreferences().edit().putString(sourceId, DownloadedRegistry.encode(videoIds)).commit()) {
            throw new IOException("Could not remember the tracks of a playlist download");
        }
        refreshLater();
    }

    /** Clears pending only after every required track is offline-ready. The caller holds the source mutation lock. */
    static void onPlaylistCompleted(String sourceId) throws IOException {
        var pending = pendingPreferences();
        Object evidence = pending.contains(sourceId) ? pending.getAll().get(sourceId) : null;
        if (evidence != null && !pending.edit().remove(sourceId).commit()) {
            var restore = pending.edit();
            if (evidence instanceof String copyId) restore.putString(sourceId, copyId);
            else restore.putBoolean(sourceId, true);
            restore.apply();
            throw new IOException("Could not remember that a playlist download ended");
        }
        registry.finish(sourceId);
        PlaylistPause.clear(sourceId);
        refreshLater();
    }

    /** Refreshes the header when the run starts, stops, or makes a retained track playable offline. */
    static void onPlaylistActivityChanged() {
        refresh.request();
    }

    static void onPlaylistFinished() {
        refreshLater();
    }

    /** Called when a downloaded playlist or album was removed: its track list and its header check go. */
    static void onSourceRemoved(String sourceId) {
        registry.removeSource(sourceId);
        PlaylistPause.clear(sourceId);
        boolean tracksRemoved = trackPreferences().edit().remove(sourceId).commit();
        boolean pendingRemoved = pendingPreferences().edit().remove(sourceId).commit();
        if (!tracksRemoved || !pendingRemoved) {
            Logger.printException(() -> "Could not forget the tracks of a removed playlist");
        }
        refreshLater();
    }

    static boolean completedStreamSource(OfflineSourceStore.Source source) {
        String id = source.id();
        return trackPreferences().contains(id) && !pendingPreferences().contains(id)
                && (source.explicitStream() || !NativePlaylistStore.savedPlaylists().containsKey(id));
    }

    static void onPlaylistSynced(String id, List<String> tracks) {
        registry.putSource(id, tracks);
        if (!trackPreferences().edit().putString(id, DownloadedRegistry.encode(tracks)).commit()) {
            Logger.printException(() -> "Could not update the playlist marker for " + id);
        }
        refreshLater();
    }

    static void forgetStreamSources() {
        SharedPreferences tracks = trackPreferences();
        for (String id : tracks.getAll().keySet()) registry.removeSource(id);
        PlaylistPause.clearAll();
        boolean pendingCleared = pendingPreferences().edit().clear().commit();
        if (!tracks.edit().clear().commit() || !pendingCleared) {
            Logger.printException(() -> "Could not forget the removed stream playlists");
        }
    }

    private static SharedPreferences pendingPreferences() {
        return Utils.getContext().getSharedPreferences(PENDING_PREFERENCES, 0);
    }

    static Set<String> pendingPlaylistIds() {
        return pendingPreferences().getAll().keySet();
    }

    private static SharedPreferences trackPreferences() {
        return Utils.getContext().getSharedPreferences(TRACKS_PREFERENCES, 0);
    }

    /**
     * The track lists of every playlist and album remembered as downloaded, in track order, including those saved
     * before the offline store existed. Reads the preferences: a worker thread only.
     */
    static Map<String, List<String>> savedTrackLists() {
        Map<String, List<String>> saved = new HashMap<>();
        for (Map.Entry<String, ?> entry : trackPreferences().getAll().entrySet()) {
            if (entry.getValue() instanceof String encoded) {
                saved.put(entry.getKey(), DownloadedRegistry.decode(encoded));
            }
        }
        return saved;
    }

    private static void rememberSource(String sourceId, List<String> videoIds, @Nullable SourceHeader header,
                                       boolean explicitStream) throws Exception {
        registry.putSource(sourceId, videoIds);
        if (!trackPreferences().edit().putString(sourceId, DownloadedRegistry.encode(videoIds)).commit()) {
            Logger.printException(() -> "Could not remember the tracks of a downloaded playlist");
        }
        OfflineCopyStore.rememberSource(sourceId, header, videoIds, explicitStream);
    }

    /** Fills the registry once, in the background. Until then no check is shown. */
    private static void ensureLoaded() {
        long failedAt = loadFailedAt;
        if (failedAt != 0 && SystemClock.elapsedRealtime() - failedAt < LOAD_RETRY_MILLIS) return;
        if (!loadStarted.compareAndSet(false, true)) return;

        Utils.submitOnBackgroundThread(() -> {
            try {
                recoverIndividuallyCompletedSources();
                registry.addAll(OfflineCopyStore.readyIds());
                synchronized (PlaylistSync.MUTATION) {
                    registry.setAliases(RawAudioStore.aliases());
                    Map<String, List<String>> saved = savedTrackLists();
                    Set<String> pending = pendingPlaylistIds();
                    OfflineCopyStore.overlaySourceTrackLists(saved, pending);
                    saved.forEach(registry::putSource);
                    registry.setPending(pending);
                }
                OfflineCopyStore.loadPlaybackData();
                Map<String, Long> nativePlaylists = NativePlaylistStore.loadSavedSources();
                loaded = true;
                refreshLater();

                recoverEarlierPlaylists(nativePlaylists);
                rescanStreamCopies();
            } catch (Exception ex) {
                Logger.printException(() -> "Could not load the downloaded songs", ex);
            } finally {
                // A load that did not finish is tried again, after a while, instead of never.
                if (!loaded) {
                    loadFailedAt = SystemClock.elapsedRealtime();
                    loadStarted.set(false);
                }
            }
            return null;
        });
    }

    /**
     * Playlists downloaded before the track lists were remembered: read their tracks back from the native
     * playlist database. A playlist with a track the app did not download keeps no check, and neither does one
     * whose tracks have no stream copy: a remembered playlist is checked through the stream copies of its tracks.
     */
    private static void recoverEarlierPlaylists(Map<String, Long> nativePlaylists) {
        boolean recovered = false;
        Map<Long, List<Long>> nativeTracks = null;
        Map<Long, String> videoIdByMediaId = null;
        for (Map.Entry<String, Long> saved : nativePlaylists.entrySet()) {
            if (registry.hasSource(saved.getKey())) continue;

            if (nativeTracks == null) {
                nativeTracks = NativePlaylistStore.readPlaylistTracks();
                videoIdByMediaId = NativeAudioStore.videoIdsByMediaId();
            }
            List<Long> mediaIds = nativeTracks.get(saved.getValue());
            List<String> videoIds = mediaIds == null ? null
                    : DownloadedRegistry.resolveTracks(mediaIds, videoIdByMediaId);
            if (videoIds != null) {
                synchronized (PlaylistSync.MUTATION) {
                    try {
                        if (!registry.hasSource(saved.getKey())) {
                            rememberSource(saved.getKey(), videoIds, null, false);
                            recovered = true;
                        }
                    } catch (Exception ex) {
                        Logger.printException(() -> "Could not recover the tracks of a downloaded playlist", ex);
                    }
                }
            }
        }
        if (recovered) refreshLater();
    }

    /** Checks in the background that the stream copies still exist; at most once in a while. */
    private static void revalidateLater() {
        long now = System.currentTimeMillis();
        if (!loaded || now - lastRevalidation < REVALIDATE_INTERVAL_MILLIS
                || !revalidating.compareAndSet(false, true)) return;

        lastRevalidation = now;
        Utils.submitOnBackgroundThread(() -> {
            try {
                rescanStreamCopies();
            } finally {
                revalidating.set(false);
            }
            return null;
        });
    }

    /**
     * Forgets the stream copies that vanished from the store (copies tied to a deleted local file, a cleanup).
     * The known set is taken before the scan, so a copy kept while the scan runs is never forgotten.
     */
    static void rescanStreamCopies() {
        Set<String> knownBefore = registry.snapshot();
        Set<String> present = OfflineCopyStore.readyIds();

        boolean changed;
        synchronized (PlaylistSync.MUTATION) {
            changed = registry.revalidate(knownBefore, present, RawAudioStore.aliases());
        }
        // Binding playlist rows while scrolling starts this check. A page reload resets the scroll position.
        if (changed) refreshLater();
    }

    /** Re-evaluates every known row and header on the main thread; requests made while queued are merged. */
    private static void refreshLater() {
        refresh.request();
        DownloadsPage.onCopiesChanged();
        app.morphe.extension.music.patches.androidauto.AndroidAutoPatch.onPlaylistsChanged();
    }

    private static void refreshViews() {
        for (Map.Entry<View, RowState> row : new ArrayList<>(rows.entrySet())) {
            View view = row.getKey();
            if (view == null || row.getValue() == RowState.NOT_A_ROW) continue;

            try {
                applyRow(view, row.getValue());
            } catch (Exception ex) {
                Logger.printException(() -> "Could not refresh a downloaded row", ex);
            }
        }
        LibraryCardChecks.refreshAll();
        for (Map.Entry<ViewGroup, DownloadedHeaders.State> header : new ArrayList<>(headers.entrySet())) {
            ViewGroup container = header.getKey();
            if (container != null) DownloadedHeaders.apply(container, header.getValue());
        }
    }
}
