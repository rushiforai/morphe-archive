/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-11-30.
 * Modified by dmitrcher, 2026-12-01.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-26.
 * Modified by lavinhoque33, 2026-11-20.
 * Modified by lavinhoque33, 2026-11-19.
 * Modified by lavinhoque33, 2026-11-18.
 * Modified by lavinhoque33, 2026-11-07.
 * Modified by lavinhoque33, 2026-11-10
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.os.SystemClock;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import app.morphe.extension.music.patches.misc.requests.MusicBrowseRequest;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.StringRef;
import app.morphe.extension.shared.utils.Utils;

/** Downloads a playlist or album, keeping interrupted Stream downloads available to resume. */
public final class PlaylistDownloads {
    private static final ConcurrentHashMap<String, Run> active = new ConcurrentHashMap<>();
    private static final ThreadLocal<Run> worker = new ThreadLocal<>();
    private static final BooleanSupplier NOT_STOPPED = () -> false;
    private static volatile long streamEpoch;

    private static final class Run {
        final DownloadMode mode;
        final boolean automatic;
        final long startedAt = SystemClock.elapsedRealtime();
        DownloadKeepAlive.Hold hold;
        DownloadNetwork network;
        StreamTransfers.Job task;
        boolean replace;
        boolean repair;
        boolean madeProgress;
        boolean interrupted;
        // Read and written under MUTATION. Removal, unlike Pause, never permits deferred completion.
        boolean paused;
        boolean videoPass;
        volatile boolean removed;

        Run(DownloadMode mode, boolean automatic) {
            this.mode = mode;
            this.automatic = automatic;
        }

        boolean cancelled() {
            return removed || hold.timedOut();
        }

        void recordInterruption() {
            if (automatic) {
                interrupted = hold.timedOut() || Thread.currentThread().isInterrupted()
                        || network.connectionInterrupted();
            }
        }
    }

    private PlaylistDownloads() {}

    /** The native button and its overlay use the same action. */
    static void onDownloadButton(String playlistId) {
        HeaderDownloadState.Tap tap = tapOf(playlistId, LocalDownloadManager.downloadMode().streamCopy());
        Logger.printDebug(() -> "PlaylistDownloads: header Download of " + playlistId + ", tap=" + tap);
        switch (tap) {
            case PAUSE -> PlaylistPause.requestPause(playlistId);
            case RESUME -> resume(playlistId);
            case MANAGE -> StreamSheet.source(playlistId);
            case IN_PROGRESS -> Utils.showToastShort(str("morphe_music_downloads_already_running"));
            case DOWNLOAD -> enqueue(playlistId);
        }
    }

    /** What a tap on the Download button of the list does; the header shows the same state. */
    static HeaderDownloadState.Tap tapOf(String playlistId, boolean streamCopy) {
        boolean saved = DownloadedMarkers.isSourceDownloaded(playlistId);
        boolean retained = streamCopy && !saved && DownloadedMarkers.isStreamSourceRetained(playlistId);
        return HeaderDownloadState.tapOf(streamCopy, saved, isStreamRunning(playlistId), retained,
                isRunning(playlistId));
    }

    /** Whether any list is being downloaded. */
    static boolean anyRunning() {
        return !active.isEmpty();
    }

    /** Whether a download of the list is running. */
    static boolean isRunning(@Nullable String playlistId) {
        return playlistId != null && active.containsKey(playlistId);
    }

    /** Under MUTATION: the video pass owns completion, and explicit removal always wins. */
    static boolean acceptsIndividualCompletion(String id) {
        Run run = active.get(id);
        return run == null || !run.videoPass && (!run.removed || run.paused);
    }

    /** Whether a Stream download of the list is running and was not removed. */
    static boolean isStreamRunning(@Nullable String playlistId) {
        Run run = playlistId == null ? null : active.get(playlistId);
        return run != null && run.mode.streamCopy() && !run.removed;
    }

    /** Whether any Stream download of a list is running and was not removed. */
    static boolean anyStreamRunning() {
        for (Run run : active.values()) {
            if (run.mode.streamCopy() && !run.removed) return true;
        }
        return false;
    }

    /** The mode of an active run takes priority over a setting changed since it started. */
    static boolean showsStreamProgress(String playlistId) {
        Run run = active.get(playlistId);
        return run != null ? run.mode.streamCopy() : LocalDownloadManager.downloadMode().streamCopy();
    }

    static void resume(String playlistId) {
        enqueueManual(playlistId, true);
    }

    enum ResumeStart { STARTED, WIFI_UNAVAILABLE, NOT_PENDING, ALREADY_RUNNING, MODE_CHANGED, STORAGE_DENIED }

    static ResumeStart resumeAutomatically(String playlistId) {
        return enqueue(playlistId, LocalDownloadManager.downloadMode(), true, true, streamEpoch, true, false, false);
    }

    /** Called under the source mutation lock; an explicit Remove must win over an outstanding worker. */
    static void onSourceRemoved(String playlistId) {
        if (stopStreamRun(playlistId, false)) Logger.printInfo(() -> "PlaylistDownloads: removed active " + playlistId);
    }

    /** Called under the source mutation lock; the saved tracks are kept when the worker stops. */
    static void onPaused(String playlistId) {
        if (stopStreamRun(playlistId, true)) Logger.printInfo(() -> "PlaylistDownloads: paused active " + playlistId);
    }

    private static boolean stopStreamRun(String playlistId, boolean paused) {
        Run run = active.get(playlistId);
        if (run == null || !run.mode.streamCopy()) return false;

        run.paused = paused;
        run.task.stopped = true;
        run.removed = true;
        DownloadNetwork.wakeWaiters();
        return true;
    }

    /** Called under the source mutation lock, before bulk clearing the Stream store. */
    static void cancelStreamRuns() {
        streamEpoch++;
        for (Run run : active.values()) {
            if (run.mode.streamCopy()) {
                run.paused = false;
                run.removed = true;
            }
        }
        DownloadNetwork.wakeWaiters();
    }

    static BooleanSupplier stopSignal() {
        Run run = worker.get();
        if (run != null) return run::cancelled;

        BooleanSupplier sync = PlaylistSync.stopSignal();
        return sync == null ? NOT_STOPPED : sync;
    }

    static boolean quietTransfer() {
        Run run = worker.get();
        return run == null ? PlaylistSync.transferring() : run.automatic;
    }

    static <T> T publishMedia(Callable<T> write) throws Exception {
        Run run = worker.get();
        if (run == null) return PlaylistSync.publishMedia(write);

        synchronized (PlaylistSync.MUTATION) {
            if (run.cancelled()) throw new IOException("Playlist download stopped");
            return write.call();
        }
    }

    public static void enqueue(String playlistId) {
        enqueueManual(playlistId, false);
    }

    private static void enqueueManual(String id, boolean resume) {
        start(id, resume, false);
    }

    static void repair(String id) {
        start(id, false, false, true);
    }

    static void start(String id, boolean resume, boolean replace) {
        start(id, resume, replace, replace);
    }

    private static void start(String id, boolean resume, boolean replace, boolean repair) {
        DownloadMode mode = LocalDownloadManager.downloadMode();
        long epoch = streamEpoch;
        if (!mode.streamCopy()) {
            if (!repair && !resume) enqueue(id, mode, false, false, epoch, false, false, false);
            return;
        }
        StreamSheet.network(wifi -> Utils.runOnBackgroundThread(() ->
                enqueue(id, mode, resume, false, epoch, wifi, replace, repair)));
    }

    private static ResumeStart enqueue(String playlistId, DownloadMode mode, boolean resume, boolean automatic,
                                       long requestedEpoch, boolean wifiOnly, boolean replace,
                                       boolean repair) {
        if (mode == DownloadMode.OFF || (automatic && !mode.streamCopy())) return ResumeStart.MODE_CHANGED;
        if (mode.localFiles() && !NativeDownloads.ensureStoragePermission()) return ResumeStart.STORAGE_DENIED;

        Run run;
        synchronized (PlaylistSync.MUTATION) {
            if (mode.streamCopy() && requestedEpoch != streamEpoch) return ResumeStart.NOT_PENDING;
            if (resume && !DownloadRetryPlan.canResume(mode.streamCopy(), automatic
                    ? DownloadedMarkers.hasPendingDownload(playlistId)
                    : DownloadedMarkers.canResumeStreamSource(playlistId))) {
                return ResumeStart.NOT_PENDING;
            }
            if (automatic && PlaylistPause.blocksAutomaticResume(playlistId)) return ResumeStart.NOT_PENDING;
            if (automatic && DownloadNetwork.eligibleWifi() == null) return ResumeStart.WIFI_UNAVAILABLE;

            run = new Run(mode, automatic);
            if (active.putIfAbsent(playlistId, run) != null) {
                if (!automatic) Utils.showToastShort(str("morphe_music_downloads_already_running"));
                return ResumeStart.ALREADY_RUNNING;
            }
            if (!automatic && mode.streamCopy() && !Utils.isInternetReachable()) {
                active.remove(playlistId, run);
                Utils.showToastShort(str("morphe_music_playlist_download_connect"));
                return ResumeStart.WIFI_UNAVAILABLE;
            }

            OfflineSourceStore.Source source = resume ? OfflineCopyStore.source(playlistId) : null;
            run.hold = DownloadKeepAlive.acquire("playlist:" + playlistId, source == null ? null : source.title());
            if (mode.streamCopy()) {
                if (!automatic) PlaylistPause.clear(playlistId);
                run.network = new DownloadNetwork(wifiOnly, run::cancelled, run.hold);
                run.task = StreamTransfers.register(run.hold, false, false);
                run.replace = replace || resume && StreamTransfers.options().getBoolean("replace:" + playlistId, false);
                run.repair = repair || run.replace;
            }
        }

        if (mode.streamCopy()) DownloadedMarkers.onPlaylistActivityChanged();
        if (automatic) Logger.printInfo(() -> "PlaylistDownloads: auto-resume " + playlistId);
        else {
            if (resume) Logger.printInfo(() -> "PlaylistDownloads: manual resume " + playlistId);
            Utils.showToastShort(str("morphe_music_playlist_download_started"));
        }

        DownloadQuality quality = Settings.DOWNLOAD_QUALITY.get();
        VideoDownloadQuality videoQuality = Settings.VIDEO_DOWNLOAD_QUALITY.get();
        Utils.runOnBackgroundThread(() -> downloadPlaylist(playlistId, run, quality, videoQuality));
        return ResumeStart.STARTED;
    }

    private static void downloadPlaylist(String playlistId, Run run, DownloadQuality quality,
                                         VideoDownloadQuality videoQuality) {
        worker.set(run);
        try (StreamTransfers.Job job = run.task; DownloadKeepAlive.Hold hold = run.hold) {
            if (job != null) job.start(run::cancelled);
            if (run.cancelled()) {
                run.recordInterruption();
                return;
            }
            if (run.mode.localFiles()) NativeDownloads.migrateLegacy();

            if (run.repair) {
                var saved = OfflineCopyStore.source(playlistId);
                if (saved == null) throw new IOException("Download was removed");
                var description = new SourceHeader(saved.title(), saved.subtitle(), saved.thumbnailUrl());
                List<String> tracks = saved.videoIds();
                var available = PlaylistPage.available(tracks);
                downloadStream(playlistId, new DownloadHeader(description, null, null), tracks, available,
                        tracks.size() - available.size(), quality, videoQuality, run);
                return;
            }
            String browseId = "VL" + playlistId;
            JSONObject first = browse(run, browseId, null);
            DownloadHeader resolved = run.network == null ? header(playlistId, first)
                    : run.network.transfer(() -> header(playlistId, first));
            SourceHeader header = resolved.header();
            if (!header.hasTitle()) throw new IOException("Playlist title is unavailable");
            hold.progress(header.title(), -1, str("morphe_music_downloads_starting"));

            List<String> tracks = PlaylistPage.readPlaylist(run.mode.streamCopy() ? playlistId : null,
                    DownloadsPageLogic.isAlbum(playlistId), first, token -> browse(run, browseId, token));
            List<String> available = PlaylistPage.available(tracks);
            int skipped = tracks.size() - available.size();
            if (available.isEmpty()) throw new IOException("Playlist contains no downloadable tracks");
            if (skipped > 0) Logger.printDebug(() -> "PlaylistDownloads: " + playlistId + " skips " + skipped
                    + " unavailable of " + tracks.size() + " tracks");

            if (run.mode.streamCopy()) {
                downloadStream(playlistId, resolved, tracks, available, skipped, quality, videoQuality, run);
            } else {
                downloadDeviceFiles(playlistId, header.title(), available, skipped, quality, run,
                        AlbumFileTracks.batch(browseId, first));
            }
        } catch (Exception ex) {
            if (run.removed) return;
            if (ex instanceof InterruptedException) Thread.currentThread().interrupt();

            Logger.printWarn(() -> "PlaylistDownloads: list " + playlistId + " stopped", ex);
            run.recordInterruption();
            if (!DownloadRetryPlan.reportFailure(run.automatic, run.interrupted)) return;

            LocalDownloadManager.awaitNotificationSlot();
            if (run.removed) return;

            String failed = str("morphe_music_playlist_download_failed", PlaylistText.failureReason(ex));
            LocalDownloadManager.showDownloadNotification(run.hold.key(), run.hold.title(), 0, false, failed);
            if (!run.automatic) Utils.showToastLong(failed);
        } finally {
            worker.remove();
            synchronized (PlaylistSync.MUTATION) {
                boolean allowDeferred = !run.removed || run.paused && !run.videoPass;
                active.remove(playlistId, run);
                if (allowDeferred) {
                    DownloadedMarkers.finishDeferredPlaylist(playlistId);
                }
            }
            if (run.mode.streamCopy()) DownloadedMarkers.onPlaylistFinished();
            if (run.mode.localFiles()) NativePlaylistStore.refreshUnsortedLater();
            if (run.automatic) {
                PlaylistSync.resumeFinished(
                        playlistId, run.startedAt, run.madeProgress, run.interrupted, run.removed);
            } else if (run.mode.streamCopy() && !run.removed && DownloadedMarkers.hasPendingDownload(playlistId)) {
                PlaylistSync.manualTransferPending();
            }
        }
    }

    private static JSONObject browse(Run run, String browseId, @Nullable String continuation) throws Exception {
        Callable<JSONObject> request = () -> MusicBrowseRequest.browse(Utils.getContext(), browseId, continuation, null);
        return run.network == null ? request.call() : run.network.transfer(request);
    }

    private static void downloadDeviceFiles(String playlistId, String title, List<String> tracks,
                                            int skipped, DownloadQuality quality, Run run,
                                            AlbumFileTracks albumTracks) throws Exception {
        List<Long> mediaIds = new ArrayList<>(tracks.size());
        LocalDownloadManager.Saved onlyNewFile = null;
        int newFiles = 0;
        for (int index = 0; index < tracks.size(); index++) {
            if (DownloadKeepAlive.supported() || LocalDownloadManager.canPostProgress()) {
                run.hold.progress(title, index * 100 / tracks.size(),
                        str("morphe_music_playlist_download_progress", index + 1, tracks.size()));
            }
            LocalDownloadManager.Saved saved = LocalDownloadManager.downloadDeviceFile(tracks.get(index), quality,
                    albumTracks);
            if (saved.downloaded()) {
                newFiles++;
                onlyNewFile = newFiles == 1 ? saved : null;
            }
            mediaIds.add(NativeAudioStore.mediaId(saved.nativeTrack()));
        }
        if (!run.hold.finish()) throw new IOException("Playlist download stopped");
        NativePlaylistStore.save(playlistId, title, mediaIds);
        reportComplete(run, playlistId, title, completionText(run.mode, 0, tracks.size(), skipped,
                VideoCopyDownloader.Outcome.NONE), onlyNewFile);
    }

    private static void downloadStream(String playlistId, DownloadHeader resolved, List<String> tracks,
                                       List<String> available, int skipped, DownloadQuality quality,
                                       VideoDownloadQuality videoQuality, Run run)
            throws Exception {
        SourceHeader header = resolved.header();
        OfflineSourceStore.Source source;
        synchronized (PlaylistSync.MUTATION) {
            if (run.removed) return;
            var previous = run.repair || !DownloadedMarkers.isStreamSourceRetained(playlistId) ? List.<String>of()
                    : OfflineCopyStore.copyTrackLists().getOrDefault(playlistId, List.of());
            DownloadedMarkers.onPlaylistStarted(playlistId, tracks, header);
            if (!previous.isEmpty()) PlaylistSync.reconcileCopies(playlistId, previous, tracks, false);
            if (run.replace) StreamTransfers.options().edit().putBoolean("replace:" + playlistId, true).apply();
            rememberAlbumMapping(resolved, playlistId);
            source = OfflineCopyStore.source(playlistId);
        }
        if (source != null && !run.repair) {
            saveAlbumPage(resolved, source);
            PlaylistSync.captureDownload(source, run.automatic, run::cancelled);
        }

        UnaryOperator<String> canonical = streamCopyIds();
        if (run.replace) {
            var owned = CopyOwnership.removing(playlistId, OfflineCopyStore.copyTrackLists(),
                    RawAudioStore.individualIds(), RawAudioStore.copyIds());
            run.task.replaceAudio = new HashSet<>(owned.deleteCopies());
            run.task.replaceVideo = new HashSet<>(run.task.replaceAudio);
            run.task.replaceVideo.addAll(owned.deleteVideos());
        }
        Predicate<String> ready = id -> !run.task.replaceAudio.contains(id) && offlineReady(id);
        Set<String> failures = new HashSet<>();
        String title = header.title();
        var progress = new PlaylistTransfer.ProgressCounter(available, canonical, ready);
        PlaylistTransfer.Progress initial = progress.snapshot();
        showProgress(run, title, initial);
        PlaylistTransfer.Outcome transfer = PlaylistTransfer.fill(available, canonical, ready,
                () -> !run.network.stopped(),
                id -> {
                    boolean saved = run.network.transfer(() -> {
                        run.task.replace = run.task.replaceAudio.contains(id);
                        try {
                            if (run.task.replace) {
                                return LocalDownloadManager.download(id, DownloadMode.STREAM_COPY, quality)
                                        .downloaded();
                            }
                            return ensureStreamTrack(id, quality);
                        } finally {
                            run.task.replace = false;
                        }
                    });
                    progress.saved(id);
                    if (DownloadKeepAlive.supported() || LocalDownloadManager.canPostProgress()) {
                        showProgress(run, title, progress.snapshot());
                    }
                    return saved;
                }, (id, ex) -> {
                    if (run.removed) return;
                    failures.add(id);
                    Logger.printDebug(() -> "PlaylistDownloads: list=" + playlistId + " track=" + id + " failed", ex);
                });
        synchronized (PlaylistSync.MUTATION) {
            if (run.removed) return;
            run.videoPass = transfer.allReady() && !run.network.stopped();
        }

        VideoCopyDownloader.Outcome videos = run.videoPass && !run.network.stopped()
                ? VideoCopyDownloader.ensure(playlistId, title, available, quality, videoQuality, canonical,
                        run.network, run.hold)
                : VideoCopyDownloader.Outcome.NONE;
        boolean connected = transfer.allReady() && !run.network.stopped() && run.network.awaitTransferConnection();

        PlaylistTransfer.Progress result;
        boolean completed;
        synchronized (PlaylistSync.MUTATION) {
            if (run.removed) return;
            // A song or all copies may have been explicitly deleted during the transfers.
            result = playlistProgress(available, streamCopyIds(), PlaylistDownloads::offlineReady);
            run.madeProgress = result.ready() > initial.ready();
            completed = result.complete() && connected && !run.network.stopped() && run.hold.finish();
            if (completed) {
                DownloadedMarkers.onPlaylistCompleted(playlistId);
                var options = StreamTransfers.options().edit().remove("replace:" + playlistId);
                if (!run.repair) options.putLong("sync:" + playlistId, System.currentTimeMillis());
                if (run.videoPass) options.putInt("videos:" + playlistId, videos.failed());
                options.apply();
            }
        }
        if (completed) {
            String text = run.replace && !failures.isEmpty()
                    ? str("morphe_music_transfer_unchanged", failures.size())
                    : completionText(run.mode, transfer.downloaded(), result.total(), skipped, videos);
            reportComplete(run, playlistId, title, text, null);
        } else {
            int failed = 0;
            for (String id : available) if (failures.contains(canonical.apply(id))) failed++;
            reportPartial(run, playlistId, title, result, Math.min(failed, result.total() - result.ready()));
        }
    }

    /**
     * Records the album page the download proved for its playlist, before any track is transferred. Best effort:
     * {@link #saveAlbumPage} records it too, but only for a source with no saved page yet, so this early write stays;
     * a failure here (no pages directory, a full disk) must not abort the media download.
     */
    private static void rememberAlbumMapping(DownloadHeader resolved, String playlistId) {
        String pageId = resolved.albumPage();
        if (pageId == null) return;

        try {
            OfflineBrowsePages.rememberAlbumPage(pageId, playlistId);
        } catch (Exception ex) {
            Logger.printDebug(() -> "AlbumOpen: could not record " + pageId + " for " + playlistId
                    + ", the download goes on", ex);
        }
    }

    /** The page that proved the album mapping is kept with it, so the album opens as its own page at once. */
    private static void saveAlbumPage(DownloadHeader resolved, OfflineSourceStore.Source source) {
        String pageId = resolved.albumPage();
        byte[] page = resolved.albumPageBytes();
        if (pageId == null || page == null) return;

        try {
            int written = OfflineBrowsePages.rememberAlbum(pageId, source.id(), page);
            Logger.printDebug(() -> "AlbumOpen: saved " + pageId + " for " + source.id() + " bytes=" + written);
        } catch (Exception ex) {
            Logger.printDebug(() -> "AlbumOpen: could not save " + pageId + " for " + source.id(), ex);
        }
    }

    static UnaryOperator<String> streamCopyIds() {
        Set<String> own = RawAudioStore.copyIds();
        var aliases = RawAudioStore.aliases();
        return id -> {
            String copyId = OfflineCopyStore.copyId(id, own, aliases);
            return !id.equals(copyId) && RawAudioStore.find(copyId) == null ? id : copyId;
        };
    }

    private static PlaylistTransfer.Progress playlistProgress(List<String> tracks, UnaryOperator<String> canonical,
                                                               Predicate<String> ready) {
        var readyCopies = new HashMap<String, Boolean>();
        return PlaylistTransfer.progress(tracks, id -> readyCopies.computeIfAbsent(canonical.apply(id), ready::test));
    }

    static boolean offlineReady(String copyId) {
        return OfflineCopyStore.metadataOf(copyId) != null && RawAudioStore.find(copyId) != null;
    }

    private static void showProgress(Run run, String title, PlaylistTransfer.Progress progress) {
        run.hold.progress(title, progress.ready() * 100 / progress.total(), progressText(progress, false));
    }

    private static boolean ensureStreamTrack(String id, DownloadQuality quality) throws Exception {
        return PlaylistTransfer.prepare(id, key -> RawAudioStore.find(key) != null,
                key -> OfflineCopyStore.metadataOf(key) != null,
                key -> LocalDownloadManager.download(key, DownloadMode.STREAM_COPY, quality).downloaded(),
                key -> OfflineBackfill.fetchAndStore(key, true));
    }

    static String progressText(PlaylistTransfer.Progress progress, boolean resume) {
        return str(resume ? "morphe_music_playlist_resume" : "morphe_music_playlist_ready",
                progress.ready(), progress.total());
    }

    private static void reportComplete(Run run, String playlistId, String title, String text,
                                       @Nullable LocalDownloadManager.Saved onlyNewFile) {
        if (run.task != null) run.task.finished = true;
        run.hold.close();
        LocalDownloadManager.awaitNotificationSlot();
        if (run.removed) return;

        Logger.printInfo(() -> "PlaylistDownloads: completed " + playlistId);
        LocalDownloadManager.showDownloadNotification("playlist:" + playlistId, title, 100, false, text, onlyNewFile);
        if (!run.automatic) Utils.showToastShort(text);
    }

    private static void reportPartial(Run run, String playlistId, String title, PlaylistTransfer.Progress progress,
                                      int failed) {
        String text = failed == 0 ? progressText(progress, true)
                : str("morphe_music_playlist_partial_failed", progress.ready(), progress.total(), failed);
        Logger.printInfo(() -> "PlaylistDownloads: pending " + playlistId + " ready=" + progress.ready()
                + " total=" + progress.total() + " failed=" + failed);
        run.hold.close();
        run.recordInterruption();
        if (!DownloadRetryPlan.reportFailure(run.automatic, run.interrupted)) return;

        LocalDownloadManager.awaitNotificationSlot();
        if (run.removed) return;

        LocalDownloadManager.showDownloadNotification("playlist:" + playlistId, title, 0, false, text);
        if (!run.automatic) Utils.showToastLong(text);
    }

    /** The text of a finished playlist download, in the app's language ({@link PlaylistText#completion}). */
    static String completionText(DownloadMode mode, int downloaded, int total, int skipped,
                                 VideoCopyDownloader.Outcome videos) {
        return PlaylistText.completion(mode, downloaded, total, skipped, videos, StringRef::str);
    }

    /** The header of a playlist or album, read off the network. For use on a worker thread. */
    static SourceHeader fetchHeader(String playlistId) throws Exception {
        return header(playlistId, MusicBrowseRequest.browse(Utils.getContext(), "VL" + playlistId, null, null))
                .header();
    }

    /** The page of an album that was proven to be the album's, with the native first page that proved it. */
    private record DownloadHeader(SourceHeader header, @Nullable String albumPage, @Nullable byte[] albumPageBytes) {}

    private static DownloadHeader header(String playlistId, JSONObject response) throws Exception {
        SourceHeader header = SourceHeader.read(response);
        if (!DownloadsPageLogic.isAlbum(playlistId)) return new DownloadHeader(header, null, null);

        try {
            DownloadHeader album = albumHeader(playlistId, response);
            if (album.albumPage() != null) {
                return album.header().hasTitle() ? album
                        : new DownloadHeader(header, album.albumPage(), album.albumPageBytes());
            }
        } catch (Exception failure) {
            if (!header.hasTitle() || failure instanceof InterruptedException) throw failure;
            Logger.printDebug(() -> "PlaylistDownloads: no verified album page for " + playlistId, failure);
        }
        return new DownloadHeader(header, null, null);
    }

    /**
     * Album playlists (OLAK…) have no header in their playlist response. Their track rows link to the album page
     * instead; the header of that page is used only for the page whose native response names this playlist as
     * the owner of its primary Play button, see {@link AlbumPageResolver}.
     */
    private static DownloadHeader albumHeader(String playlistId, JSONObject response) throws Exception {
        AlbumPageResolver.Resolved album = AlbumPageResolver.resolveOnline(playlistId, response);
        if (album == null) {
            Logger.printDebug(() -> "AlbumOpen: no album page proved for " + playlistId + " among "
                    + AlbumPageResolver.candidates(response));
            return new DownloadHeader(SourceHeader.EMPTY, null, null);
        }

        Logger.printDebug(() -> "AlbumOpen: " + album.pageId() + " proven as the album page of " + playlistId);
        JSONObject page = MusicBrowseRequest.browse(Utils.getContext(), album.pageId(), null, null);
        return new DownloadHeader(SourceHeader.read(page), album.pageId(), album.page());
    }
}
