/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/2528
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-26.
 * Modified by lavinhoque33, 2026-11-20.
 * Modified by lavinhoque33, 2026-11-19.
 *
 * Modified by lavinhoque33, 2026-11-18.
 * Modified by lavinhoque33, 2026-11-07.
 * Modified by lavinhoque33, 2026-11-10
 * Modified by lavinhoque33, 2026-11-17.
 */

package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;

import app.morphe.extension.music.patches.lyrics.DownloadLyricsSync;
import app.morphe.extension.music.patches.spoof.SpoofVideoStreamsPatch;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.music.shared.VideoInformation;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.VideoDetails;
import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.spoof.ClientType;
import app.morphe.extension.shared.spoof.requests.StreamOrDetailsDataRequest;

/** Downloads the already resolved InnerTube audio stream without leaving YouTube Music. */
public final class LocalDownloadManager {

    private static final String DOWNLOAD_CHANNEL = "morphe_audio_downloads";
    private static final String USER_AGENT =
            "com.google.android.youtube/19.47.53 (Linux; U; Android 14) gzip";

    /**
     * Ranges are fetched in parallel, which is what makes a download finish in seconds.
     * Short files are still split into this many equal ranges.
     */
    private static final int SEGMENT_COUNT = 4;
    // googlevideo throttles any single range response
    // above ~10 MiB (16 MiB ranges ran at ~3 MB/s), so ranges are bounded and handed out from a queue.
    private static final long MAX_RANGE_SIZE = 8L * 1024 * 1024;
    private static final int MAX_CONNECTIONS = 6;
    private static final int BUFFER_SIZE = 64 * 1024;

    /**
     * The system silently drops notifications posted faster than a few per second, which used to
     * leave stale progress on screen after the download had finished. Updates are spaced out.
     */
    private static final long NOTIFICATION_INTERVAL_MILLISECONDS = 1000;
    private static final AtomicLong lastNotificationTime = new AtomicLong();

    private static final int CONNECT_TIMEOUT_MILLISECONDS = 15_000;
    private static final int READ_TIMEOUT_MILLISECONDS = 30_000;

    /** A range that makes no progress this many times in a row is treated as stalled. */
    private static final int MAX_STALLED_ATTEMPTS = 4;

    private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{1,20}");

    // song and playlist requests share one result for each active media download.
    private static final ConcurrentHashMap<String, FutureTask<Saved>> ACTIVE_DOWNLOADS = new ConcurrentHashMap<>();
    private static volatile long streamEpoch;
    private static final ThreadLocal<Long> singleStreamEpoch = new ThreadLocal<>();

    private static volatile String currentTitle;
    private static volatile String currentArtist;

    public static void onSetMetadata(android.media.MediaMetadata metadata) {
        if (metadata == null) return;
        currentTitle = metadata.getString(android.media.MediaMetadata.METADATA_KEY_TITLE);
        currentArtist = metadata.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST);
    }

    private LocalDownloadManager() {
    }

    /** One mode for every download, with stream copies only where their playback hooks are supported. */
    static DownloadMode downloadMode() {
        return DownloadMode.of(Settings.DOWNLOAD_METHOD.get(), StreamSwap.supported());
    }

    /** True when the global method makes a song Download ours rather than stock or external. */
    public static boolean interceptsSongs() {
        return downloadMode() != DownloadMode.OFF;
    }

    /** True when the same global method makes an album or playlist header Download ours. */
    public static boolean interceptsPlaylists() {
        return downloadMode() != DownloadMode.OFF;
    }

    /** Who handles the Download of the player button; it has its own external downloader switch. */
    public static SongDownloadRoute playerButtonRoute() {
        return SongDownloadRoute.of(Settings.DOWNLOAD_METHOD.get(), StreamSwap.supported(),
                Settings.EXTERNAL_DOWNLOADER_ACTION_BUTTON.get());
    }

    /** Who handles the Download of a song menu; it has its own external downloader switch. */
    public static SongDownloadRoute menuRoute() {
        return SongDownloadRoute.of(Settings.DOWNLOAD_METHOD.get(), StreamSwap.supported(),
                Settings.EXTERNAL_DOWNLOADER_FLYOUT_MENU.get());
    }

    /** The final indexed MediaStore URI, with a MIME type only when this request published that file. */
    record Saved(@Nullable Uri nativeTrack, boolean downloaded, @Nullable String publishedMimeType) {
    }

    /**
     * The Download of a song (menu or player button) on the main thread. A song with a stream copy, or a music video
     * saved as its song, offers Remove instead, so no copy is ever made twice; any other song is downloaded.
     */
    public static void onDownloadTap(String videoId) {
        if (downloadMode().streamCopy()) {
            var task = StreamTransfers.track(videoId);
            if (task != null) {
                if (task.single) Utils.runOnBackgroundThread(() -> StreamTransfers.pause(videoId));
                else PlaylistPause.requestPause(task.id);
                return;
            }
            if (StreamTransfers.singles().contains(videoId)) {
                resumeSingle(videoId, false);
                return;
            }
        }
        String songId = savedCopyOf(videoId);
        if (songId != null) {
            StreamSheet.single(songId);
            return;
        }
        enqueue(videoId);
    }

    public static String actionLabel(String id) {
        if (downloadMode().streamCopy()) {
            if (StreamTransfers.track(id) != null) return str("morphe_music_downloads_pause");
            if (StreamTransfers.singles().contains(id)) return str("morphe_music_downloads_resume");
        }
        return savedCopyOf(id) == null ? null : str("morphe_music_transfer_manage");
    }

    /** The id the stream copy of the song or video is stored under, or null when it has none. */
    @Nullable
    private static String savedCopyOf(String videoId) {
        if (app.morphe.extension.music.patches.flyout.SongMenus.isOpenFor(videoId)) return videoId;
        if (!downloadMode().streamCopy()) return null;

        DownloadedMarkers.warmUp();
        DownloadedRegistry registry = DownloadedMarkers.loadedRegistry();
        if (registry == null) return null;

        // The video copy of a song is played as its music video, which is the id the player then shows.
        String songId = registry.canonicalId(VideoCopyStore.pairsIfLoaded().getOrDefault(videoId, videoId));
        return registry.hasOwnCopy(songId) ? songId : null;
    }

    static void cancelStreamDownloads() {
        streamEpoch++;
        DownloadNetwork.wakeWaiters();
    }

    static void resumeSingle(String id, boolean automatic) {
        if (!downloadMode().streamCopy() || !StreamTransfers.singles().contains(id)) return;
        String value = StreamTransfers.singles().getString(id, "");
        if (value.isEmpty()) return;
        boolean replace = Character.isLowerCase(value.charAt(0));
        if (automatic) enqueue(id, true, replace);
        else StreamSheet.network(wifi -> enqueue(id, wifi, replace));
    }

    /** Must be called from the main thread. Resolution and downloading happen in background. */
    public static void enqueue(String videoId) {
        if (!downloadMode().streamCopy()) enqueue(videoId, false, false);
        else StreamSheet.network(wifiOnly -> enqueue(videoId, wifiOnly, false));
    }

    static void replace(String id) {
        StreamSheet.network(wifi -> enqueue(id, wifi, true));
    }

    private static void enqueue(String videoId, boolean wifiOnly, boolean replace) {
        DownloadMode mode = downloadMode();
        DownloadQuality quality = Settings.DOWNLOAD_QUALITY.get();
        if (mode == DownloadMode.OFF) return;
        if (!VIDEO_ID.matcher(videoId).matches()) {
            Utils.showToastShort(str("morphe_music_downloads_unknown_track"));
            return;
        }
        if (mode.localFiles() && !NativeDownloads.ensureStoragePermission()) return;
        if (ACTIVE_DOWNLOADS.containsKey(videoId) || mode.streamCopy() && StreamTransfers.single(videoId) != null) {
            Utils.showToastShort(str("morphe_music_downloads_already_running"));
            return;
        }
        String title = videoId.equals(VideoInformation.getVideoId()) ? currentTitle : videoId;
        DownloadKeepAlive.Hold hold = DownloadKeepAlive.acquire(videoId, title);
        StreamTransfers.Job task = mode.streamCopy() ? StreamTransfers.register(hold, true, replace) : null;
        if (mode.streamCopy() && task == null) {
            hold.close();
            return;
        }
        if (task != null) {
            PlaylistPause.dismiss(videoId);
        }
        long requestedEpoch = streamEpoch;
        Utils.submitOnBackgroundThread(() -> {
            try (task; hold) {
                if (task != null) task.start(() -> requestedEpoch != streamEpoch || hold.timedOut());
                if (mode.streamCopy()) {
                    singleStreamEpoch.set(requestedEpoch);
                    if (requestedEpoch != streamEpoch) return null;
                }
                if (mode.localFiles()) NativeDownloads.migrateLegacy();
                String known = mode.streamCopy() ? RawAudioStore.aliases().getOrDefault(videoId, videoId) : videoId;
                boolean alreadySaved = mode.streamCopy() ? !replace && keepIndividual(known, requestedEpoch)
                        : plan(known, mode) == DownloadMode.Work.SKIP;
                if (alreadySaved) {
                    if (task != null) task.finished = true;
                    Utils.showToastShort(str(mode.localFiles()
                            ? "morphe_music_downloads_already_saved" : "morphe_music_downloads_stream_already_saved"));
                    return null;
                }
                Utils.showToastShort(str("morphe_music_downloads_started"));
                if (mode.streamCopy()) {
                    boolean canRepair = !OfflineCopyStore.has(known) && RawAudioStore.find(known) != null;
                    new DownloadNetwork(wifiOnly, () -> task.stopped || hold.timedOut()
                            || requestedEpoch != streamEpoch, hold)
                            .transfer(() -> {
                                if (!canRepair || !repairSingle(known, requestedEpoch)) {
                                    downloadSingle(videoId, mode, quality, hold);
                                }
                                return null;
                            });
                    task.finished = true;
                } else if (!downloadSingle(videoId, mode, quality, hold).downloaded()) {
                    Utils.showToastShort(str("morphe_music_downloads_already_saved"));
                    return null;
                }
                Utils.showToastShort(str(mode.localFiles()
                        ? "morphe_music_downloads_complete" : "morphe_music_downloads_stream_complete"));
                if (mode.localFiles()) NativePlaylistStore.refreshUnsortedLater(); // list the new single.
            } catch (Exception ex) {
                if (task != null && (task.stopped || requestedEpoch != streamEpoch)) return null;
                Logger.printException(() -> "Local audio download failed: " + videoId, ex);
                awaitNotificationSlot();
                showDownloadNotification(videoId, hold.title(), 0, false,
                        str("morphe_music_downloads_failed_reason", PlaylistText.failureReason(ex)));
                Utils.showToastShort(str("morphe_music_downloads_failed_reason", PlaylistText.failureReason(ex)));
            } finally {
                singleStreamEpoch.remove();
            }
            return null;
        });
    }

    private static boolean repairSingle(String id, long epoch) throws IOException {
        OfflineBackfill.fetchAndStore(id, true);
        synchronized (PlaylistSync.MUTATION) {
            if (!keepIndividual(id, epoch)) return false;

            DownloadedMarkers.onIndividualStreamCopyKept(id, null);
            return true;
        }
    }

    private static boolean keepIndividual(String id, long epoch) throws IOException {
        synchronized (PlaylistSync.MUTATION) {
            if (epoch != streamEpoch) throw new IOException("Stream download was canceled");
            return streamCopyExists(id) && RawAudioStore.markIndividual(id);
        }
    }

    /**
     * What a request for one track is: a track of a playlist or album download, a song the user downloaded itself,
     * or the song found for a music video the user downloaded.
     */
    private enum Request {
        LIST_TRACK, SINGLE, SONG_OF_VIDEO;

        /** The user asked for this song itself, so a playlist removal keeps its copy. */
        boolean individual() {
            return this != LIST_TRACK;
        }

        /** A music video may be redirected to its song. */
        boolean mayRedirect() {
            return this == SINGLE;
        }
    }

    /** A stream copy of a music video is not wanted: its song is, and this is the song's id. */
    private static final class SongRedirect extends Exception {
        final String songId;

        SongRedirect(String songId) {
            super("The song of the music video is " + songId);
            this.songId = songId;
        }
    }

    /**
     * Saves one song the user chose. A music video becomes its song: the copy is the song's audio under the song's
     * id, and the video's id is recorded as the same song, so a tap on either finds it. A video that has no song
     * found is saved as it is, under its own id, and that is logged.
     */
    private static Saved downloadSingle(String videoId, DownloadMode mode, DownloadQuality quality,
                                        DownloadKeepAlive.Hold hold) throws Exception {
        String savedId = videoId;
        Saved saved;
        try {
            saved = download(videoId, mode, quality, Request.SINGLE, hold,
                    mode.localFiles() ? AlbumFileTracks.single() : null);
        } catch (SongRedirect redirect) {
            savedId = redirect.songId;
            Logger.printInfo(() -> "Single download: v=" + videoId + " is saved as the song " + redirect.songId);
            saved = download(savedId, mode, quality, Request.SONG_OF_VIDEO, hold, null);
            synchronized (PlaylistSync.MUTATION) {
                if (singleStreamEpoch.get() == streamEpoch) RawAudioStore.addAlias(savedId, videoId);
            }
        }
        if (mode.streamCopy()) app.morphe.extension.music.patches.flyout.SongMenus.remember(savedId);
        return saved;
    }

    /** What the track still needs in this mode. Asks only the stores the mode cares about. */
    static DownloadMode.Work plan(String videoId, DownloadMode mode) {
        return mode.plan(() -> NativeAudioStore.find(videoId) != null, () -> streamCopyExists(videoId));
    }

    private static boolean streamCopyExists(String videoId) {
        try {
            return OfflineCopyStore.metadataOf(videoId) != null && RawAudioStore.find(videoId) != null;
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not check the stream copy: " + videoId, ex);
            return false;
        }
    }

    /** Brings one track to what the mode asks for: its local file or its stream copy. Returns at once when done. */
    static Saved download(String videoId, DownloadMode mode, DownloadQuality quality) throws Exception {
        return download(videoId, mode, quality, Request.LIST_TRACK, null, null);
    }

    static Saved downloadDeviceFile(String videoId, DownloadQuality quality, AlbumFileTracks albumTracks)
            throws Exception {
        return download(videoId, DownloadMode.LOCAL_FILES, quality, Request.LIST_TRACK, null, albumTracks);
    }

    private static Saved download(String videoId, DownloadMode mode, DownloadQuality quality, Request request,
                                  @Nullable DownloadKeepAlive.Hold hold, @Nullable AlbumFileTracks albumTracks)
            throws Exception {
        Utils.verifyOffMainThread();
        if (!VIDEO_ID.matcher(videoId).matches()) throw new IOException("Invalid video id");
        boolean playing = videoId.equals(VideoInformation.getVideoId());
        String title = playing ? currentTitle : null;
        String artist = playing ? currentArtist : null;

        while (true) {
            if (workFor(videoId, mode, request) == DownloadMode.Work.SKIP) return saved(videoId, mode, false);

            FutureTask<Saved> task = new FutureTask<>(
                    () -> downloadBlocking(videoId, mode, quality, request, title, artist, hold, albumTracks));
            FutureTask<Saved> existing = ACTIVE_DOWNLOADS.putIfAbsent(videoId, task);
            if (existing == null) {
                try {
                    task.run();
                    return task.get();
                } catch (ExecutionException ex) {
                    if (ex.getCause() instanceof Exception cause) throw cause;
                    throw ex;
                } finally {
                    ACTIVE_DOWNLOADS.remove(videoId, task);
                }
            }

            // Another request owns this track. Its mode may differ, so look again when it is done.
            try {
                existing.get();
            } catch (ExecutionException ex) {
                if (ex.getCause() instanceof Exception cause) throw cause;
                throw ex;
            }
        }
    }

    private static DownloadMode.Work workFor(String id, DownloadMode mode, Request request) throws IOException {
        if (mode.streamCopy() && StreamTransfers.replacing()) return DownloadMode.Work.STREAM_COPY;
        if (mode.streamCopy() && request.individual()) {
            return keepIndividual(id, singleStreamEpoch.get()) ? DownloadMode.Work.SKIP : DownloadMode.Work.STREAM_COPY;
        }
        return plan(id, mode);
    }

    private static Saved saved(String videoId, DownloadMode mode, boolean downloaded) throws IOException {
        if (!mode.localFiles()) return new Saved(null, downloaded, null);

        Uri uri = NativeAudioStore.find(videoId);
        if (uri == null) throw new IOException("The downloaded audio is not available: " + videoId);
        return new Saved(uri, downloaded, null);
    }

    // the stream is downloaded to a private temporary file; then it is published with embedded tags as a local
    // file, since Music's device-files library reads metadata only from the file, or moved to the stream copy.
    private static Saved downloadBlocking(String videoId, DownloadMode mode, DownloadQuality quality, Request request,
                                         String title, String artist, @Nullable DownloadKeepAlive.Hold hold,
                                         @Nullable AlbumFileTracks albumTracks)
            throws Exception {
        NativeAudioStore.Destination destination = null;
        File temporary = null;
        Long epoch = singleStreamEpoch.get();
        StreamTransfers.Job job = StreamTransfers.current();
        BooleanSupplier stopped = hold == null ? PlaylistDownloads.stopSignal()
                : () -> hold.timedOut() || job != null && job.stopped || epoch != null && epoch != streamEpoch;
        // Device-file batches report only at list level, including on older Music versions without keep-alive.
        boolean report = (hold != null || !mode.localFiles() && !DownloadKeepAlive.supported())
                && !PlaylistDownloads.quietTransfer();
        try {
            // A competing request may have finished the track between the lookup and single-flight ownership.
            DownloadMode.Work work = workFor(videoId, mode, request);
            if (work == DownloadMode.Work.SKIP) return saved(videoId, mode, false);

            checkStopped(stopped);
            DownloadCandidates<ResolvedStream> candidates = streamsFor(
                    videoId, !work.writesLocalFile(), quality, stopped);
            ResolvedStream resolved = candidates.next();
            checkStopped(stopped);
            if (resolved == null) throw new IOException("Audio stream unavailable");
            if (request.mayRedirect() && work.keepsStreamCopy() && !StreamTransfers.replacing()) {
                String songId = songOfVideo(videoId, resolved.details());
                if (songId != null) throw new SongRedirect(songId);
            }
            AudioTagger.Tags tags = TrackMetadata.resolve(videoId, title, artist, resolved.details(), albumTracks);
            title = tags.title;
            if (hold != null) {
                hold.progress(title, 0, str("morphe_music_downloads_starting"));
            } else if (report) {
                awaitNotificationSlot();
                showDownloadNotification(videoId, title, 0, true, str("morphe_music_downloads_starting"));
            }
            Format format;
            while (true) {
                Format selected = resolved.format();
                format = selected;
                Logger.printDebug(() -> "Download quality: v=" + videoId + " requested=" + quality
                        + " itag=" + selected.getItag() + " mime=" + selected.getMimeType()
                        + " averageBitrate=" + selected.getAverageBitrate());
                if (job != null && !VideoCopyLogic.hasRoomFor(Utils.getContext().getFilesDir().getUsableSpace(),
                        format.getContentLength())) throw new IOException(str("morphe_music_transfer_space"));
                temporary = job != null && job.single && format.getLastModified() > 0 && format.getContentLength() > 0
                        ? job.partial(videoId, format.getItag(), format.getContentLength(), format.getLastModified())
                        : File.createTempFile("rvx-audio-", ".part", Utils.getContext().getCacheDir());
                try {
                    // Keep the existing bounded parallel range/resume downloader.
                    downloadWithResume(videoId, title, format.getUrl(),
                            new NativeAudioStore.Destination(null, temporary, format.getMimeType()),
                            format.getContentLength(), hold, stopped, report);
                    break;
                } catch (ForbiddenException ex) {
                    temporary.delete();
                    temporary = null;
                    resolved = candidates.next();
                    checkStopped(stopped);
                    if (resolved == null) throw ex;
                }
            }

            checkStopped(stopped);
            Uri uri = null;
            String publishedMimeType = null;
            if (work.writesLocalFile()) {
                // Pending MediaStore files are hidden from native Library until the full audio has been indexed.
                destination = NativeAudioStore.create(videoId, AudioTagger.outputMimeType(format.getMimeType()),
                        tags.title, tags.artist);
                try (FileOutputStream output = destination.openOutput()) {
                    AudioTagger.write(temporary, format.getMimeType(), output, tags);
                }
                uri = NativeAudioStore.finish(videoId, destination);
                publishedMimeType = destination.mimeType();
                destination = null;
            } else if (work.keepsStreamCopy()) {
                Format savedFormat = format;
                ResolvedStream selected = resolved;
                RawAudioFiles.Prepared copy = RawAudioStore.prepare(videoId, temporary, format, request.individual());
                if (copy == null) throw new IOException("Could not prepare the stream copy");

                synchronized (PlaylistSync.MUTATION) {
                    PlaylistDownloads.publishMedia(() -> {
                        checkStopped(stopped);
                        if (StreamTransfers.replacing()) {
                            if (!request.individual() && RawAudioStore.individualIds().contains(videoId)) return false;
                            RawAudioStore.replace(copy, () -> OfflineCopyStore.storeDownloaded(
                                    videoId, savedFormat, selected.details(), tags));
                        } else {
                            if (!RawAudioStore.retain(copy)) throw new IOException("Could not keep the stream copy");
                            OfflineCopyStore.storeDownloaded(videoId, savedFormat, selected.details(), tags);
                        }
                        DownloadSegments.onStored(videoId);
                        DownloadLyricsSync.onCopyStored(videoId, tags.title, tags.artist,
                                OfflineCopyStore.durationMs(savedFormat, selected.details()));
                        if (request.individual()) {
                            DownloadedMarkers.onIndividualStreamCopyKept(videoId, null);
                            if (job != null) job.finished = true;
                        }
                        return true;
                    });
                }
            }
            if (hold != null) {
                if (!hold.finish()) throw new IOException("Download stopped");
                hold.close();
            }
            Saved saved = new Saved(uri, true, publishedMimeType);
            if (report) {
                awaitNotificationSlot();
                showDownloadNotification(hold == null ? videoId : hold.key(), title, 100, false, str(mode.localFiles()
                        ? "morphe_music_downloads_complete" : "morphe_music_downloads_stream_complete"), saved);
            }
            return saved;
        } catch (SongRedirect redirect) {
            throw redirect;
        } catch (Exception ex) {
            if (hold == null && report) {
                awaitNotificationSlot();
                showDownloadNotification(videoId, title, 0, false,
                        str("morphe_music_downloads_failed_reason", PlaylistText.failureReason(ex)));
            }
            throw ex;
        } finally {
            if (destination != null) NativeAudioStore.abort(destination);
            if (temporary != null && (job == null || !job.single
                    || temporary.getParentFile().equals(Utils.getContext().getCacheDir()))) temporary.delete();
        }
    }

    private record ResolvedStream(Format format, VideoDetails details) {
    }

    /**
     * The song to save instead of this music video, or null to save the video's own audio under its own id (a
     * song, or a video with no song found, which is logged).
     */
    @Nullable
    private static String songOfVideo(String videoId, VideoDetails details) {
        boolean playerSaysVideo = SongIdResolver.isMusicVideo(details.hasMusicVideoType(),
                details.getMusicVideoType());
        SongIdResolver.Video video = new SongIdResolver.Video(videoId, details.getTitle(),
                details.getOwnerChannelName(), details.getLengthSeconds());
        String songId = SongIdLookup.songOf(video, playerSaysVideo);
        Logger.printDebug(() -> "Single download: v=" + videoId + " playerType="
                + (details.hasMusicVideoType() ? details.getMusicVideoType() : "none") + " song=" + songId);
        return songId == null || songId.equals(videoId) ? null : songId;
    }

    /** The server refused the stream's url itself, so another client's url may still work. */
    private static final class ForbiddenException extends IllegalStateException {
        ForbiddenException(String message) {
            super(message);
        }
    }

    /** A client's other formats remain candidates after its first URL is rejected; no client is asked once stopped. */
    private static DownloadCandidates<ResolvedStream> streamsFor(
            String videoId, boolean playableCopyOnly, DownloadQuality quality, BooleanSupplier stopped) {
        Iterator<ClientType> clients = StreamOrDetailsDataRequest.buildClientOrder(
                SpoofVideoStreamsPatch.getAvailableClients(),
                Settings.SPOOF_VIDEO_STREAMS_CLIENT_TYPE.get()).iterator();
        return new DownloadCandidates<>(new Iterator<>() {
            @Override
            public boolean hasNext() {
                return clients.hasNext();
            }

            @Override
            public List<ResolvedStream> next() {
                ClientType client = clients.next();
                StreamOrDetailsDataRequest request = StreamOrDetailsDataRequest.fetchRequestForDownload(
                        videoId, List.of(client), client);
                return parseStreams(videoId, request, playableCopyOnly);
            }
        }, ResolvedStream::format, quality, stopped);
    }

    /** @return Whether a progress update may be posted without the system dropping it. */
    static boolean canPostProgress() {
        long now = System.currentTimeMillis();
        long previous = lastNotificationTime.get();
        return now - previous >= NOTIFICATION_INTERVAL_MILLISECONDS
                && lastNotificationTime.compareAndSet(previous, now);
    }

    /**
     * Waits for the next slot, so a notification that matters is never the one being dropped.
     * The loop sleeps exactly as long as the slot is away, and repeats only if another thread
     * took the slot first. Must be called off the main thread.
     */
    static void awaitNotificationSlot() {
        while (true) {
            long now = System.currentTimeMillis();
            long previous = lastNotificationTime.get();
            long remaining = NOTIFICATION_INTERVAL_MILLISECONDS - (now - previous);

            if (remaining <= 0) {
                if (lastNotificationTime.compareAndSet(previous, now)) return;
                continue;
            }

            try {
                //noinspection BusyWait
                Thread.sleep(remaining);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }


    // The video copy download reuses the same bounded downloader.
    private static void checkStopped(BooleanSupplier stopped) throws IOException {
        if (stopped.getAsBoolean()) throw new IOException("Download stopped");
    }

    static void downloadWithResume(String videoId, String title, String url,
                                   NativeAudioStore.Destination temporary, long expectedLength) throws Exception {
        boolean report = !DownloadKeepAlive.supported() && !PlaylistDownloads.quietTransfer();
        downloadWithResume(videoId, title, url, temporary, expectedLength, null, PlaylistDownloads.stopSignal(),
                report);
    }

    private static void downloadWithResume(String videoId, String title, String url,
                                           NativeAudioStore.Destination temporary, long expectedLength,
                                           @Nullable DownloadKeepAlive.Hold hold, BooleanSupplier stopped,
                                           boolean report)
            throws Exception {
        checkStopped(stopped);
        if (expectedLength <= 0) expectedLength = probeContentLength(url);
        final long totalLength = expectedLength;

        StreamTransfers.Job job = StreamTransfers.current();
        try {
            if (totalLength <= 0) {
                AtomicLong bytes = new AtomicLong();
                if (job != null) job.begin(videoId, bytes, -1);
                downloadUnknownLength(url, temporary, stopped, bytes, job != null || PlaylistSync.transferring());
            } else {
                downloadInParallel(videoId, title, url, temporary, totalLength, hold, stopped, report);
            }
        } finally {
            if (job != null) job.end();
        }

        if (totalLength > 0) {
            long actualLength = temporary.size();
            if (actualLength != totalLength) {
                throw new IllegalStateException("Incomplete audio file: " + actualLength + "/" + totalLength);
            }
        }
    }

    // bounded ranges are handed out from a shared queue to a
    // capped worker pool; the first failure stops every connection immediately.
    private static void downloadInParallel(String videoId, String title, String url,
                                           NativeAudioStore.Destination temporary, long totalLength,
                                           @Nullable DownloadKeepAlive.Hold hold, BooleanSupplier stopped,
                                           boolean report)
            throws Exception {
        StreamTransfers.Job job = StreamTransfers.current();
        boolean durable = job != null && job.single && temporary.file() != null
                && !temporary.file().getParentFile().equals(Utils.getContext().getCacheDir());
        // Shorter durable ranges bound the amount lost if Android kills the process between commits.
        long maximum = durable ? 512 * 1024L : MAX_RANGE_SIZE;
        long rangeSize = Math.min(maximum, (totalLength + SEGMENT_COUNT - 1) / SEGMENT_COUNT);
        RangeCheckpoint checkpoint = durable ? new RangeCheckpoint(temporary.file(), totalLength, rangeSize) : null;
        temporary.setLength(totalLength);
        AtomicLong downloaded = new AtomicLong(checkpoint == null ? 0 : checkpoint.ready());
        if (checkpoint != null) Logger.printDebug(() -> "Stream download: verified " + checkpoint.ready()
                + " of " + totalLength + " bytes for " + videoId);
        if (job != null) job.begin(videoId, downloaded, totalLength);
        ProgressCallback progress = bytes -> {
            if (job != null || !report || !canPostProgress()) return;
            int percent = (int) Math.min(99, bytes * 100 / totalLength);
            String text = str("morphe_music_downloads_progress", percent);
            if (hold != null) hold.progress(title, percent, text);
            else showDownloadNotification(videoId, title, percent, true, text);
        };

        long rangeCount = (totalLength + rangeSize - 1) / rangeSize;
        int workers = (int) Math.min(MAX_CONNECTIONS, rangeCount);
        Requester.ConnectionProvider route = Requester.scopedConnection();
        RangeQueue queue = new RangeQueue(url, temporary, totalLength, rangeSize, downloaded, progress, route,
                stopped, checkpoint, job != null || PlaylistSync.transferring());

        // Android's ExecutorService is not AutoCloseable, so it is shut down in the finally below.
        //noinspection resource
        ExecutorService executor = Executors.newFixedThreadPool(workers);
        ExecutorCompletionService<Void> completion = new ExecutorCompletionService<>(executor);

        try {
            for (int index = 0; index < workers; index++) {
                completion.submit(route == null ? queue::work : () -> Requester.withConnection(route, queue::work));
            }

            for (int index = 0; index < workers; index++) {
                try {
                    completion.take().get();
                } catch (ExecutionException ex) {
                    if (ex.getCause() instanceof Exception cause) throw cause;
                    throw ex;
                }
            }
        } finally {
            try {
                queue.stop();
            } finally {
                // No worker may still write to the file once this returns.
                shutdownRangeWorkers(executor);
            }
        }
    }

    private static void shutdownRangeWorkers(ExecutorService executor) {
        // stop() has closed the connections. Interrupting a durable worker can close its channel mid-checkpoint.
        executor.shutdown();
        boolean interrupted = false;
        while (!executor.isTerminated()) {
            try {
                executor.awaitTermination(1, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                interrupted = true;
            }
        }
        if (interrupted) Thread.currentThread().interrupt();
    }

    private interface ProgressCallback {
        void update(long bytes);
    }

    /** Hands out consecutive ranges of one file to the workers that download them. */
    private static final class RangeQueue {
        private final String url;
        private final NativeAudioStore.Destination destination;
        private final long totalLength;
        private final long rangeSize;
        private final AtomicLong downloaded;
        private final ProgressCallback progress;
        private final Requester.ConnectionProvider route;
        private final BooleanSupplier transferStopped;
        private final RangeCheckpoint checkpoint;
        private final boolean stream;
        private final AtomicLong nextStart = new AtomicLong();
        private final Set<HttpURLConnection> connections = ConcurrentHashMap.newKeySet();
        private volatile boolean stopped;

        RangeQueue(String url, NativeAudioStore.Destination destination, long totalLength, long rangeSize,
                   AtomicLong downloaded, ProgressCallback progress, @Nullable Requester.ConnectionProvider route,
                   BooleanSupplier transferStopped, RangeCheckpoint checkpoint, boolean stream) {
            this.checkpoint = checkpoint;
            this.stream = stream;
            this.url = url;
            this.destination = destination;
            this.totalLength = totalLength;
            this.rangeSize = rangeSize;
            this.downloaded = downloaded;
            this.progress = progress;
            this.route = route;
            this.transferStopped = transferStopped;
        }

        /** Aborts every connection, so blocked reads fail at once instead of timing out. */
        void stop() {
            stopped = true;
            for (HttpURLConnection connection : connections) disconnectRange(connection);
        }

        Void work() throws Exception {
            // each worker owns a seekable provider
            // descriptor; writes retain the existing reusable byte buffer without an extra copy.
            try (FileOutputStream output = destination.openOutput()) {
                FileChannel channel = output.getChannel();
                byte[] buffer = new byte[BUFFER_SIZE];
                while (true) {
                    long start = nextStart.getAndAdd(rangeSize);
                    if (start >= totalLength) return null;

                    long position = checkpoint == null ? start : checkpoint.start(start);
                    long end = Math.min(totalLength, start + rangeSize);
                    if (position == end) continue;
                    channel.position(position);
                    try {
                        downloadRange(position, end - 1, output, channel, buffer);
                    } finally {
                        if (checkpoint != null) checkpoint.save(start, channel.position(), channel);
                    }
                }
            }
        }

        private void checkStopped() {
            if (stopped || transferStopped.getAsBoolean() || (route != null && route.cancelled())) {
                throw new CancellationException("Download stopped");
            }
        }

        private void downloadRange(long start, long end, FileOutputStream output,
                                   FileChannel channel, byte[] buffer) throws Exception {
            long position = start;
            int failures = 0;

            while (position <= end) {
                checkStopped();
                long before = position;
                HttpURLConnection connection = openAudioConnection(url, position, end);
                boolean reusable = false;
                IOException interrupted = null;
                connections.add(connection);

                try {
                    checkStopped();
                    int responseCode = connection.getResponseCode();
                    if (responseCode == HttpURLConnection.HTTP_FORBIDDEN) {
                        throw new ForbiddenException("Range request returned HTTP 403");
                    }
                    if (responseCode != HttpURLConnection.HTTP_PARTIAL) {
                        throw new IllegalStateException("Range request returned HTTP " + responseCode);
                    }

                    try (InputStream input = connection.getInputStream()) {
                        channel.position(position);

                        while (position <= end) {
                            int read = readBuffer(input, buffer,
                                    (int) Math.min(buffer.length, end - position + 1));
                            if (read == 0) break;

                            output.write(buffer, 0, read);
                            position += read;
                            progress.update(downloaded.addAndGet(read));
                        }

                        // Reading up to the end lets Android keep the connection for the next range.
                        reusable = position > end && input.read() < 0;
                    }
                } catch (IOException ex) {
                    checkStopped();
                    interrupted = ex;
                    Logger.printDebug(() -> "Audio range interrupted", ex);
                } finally {
                    connections.remove(connection);
                    if (!reusable) disconnectRange(connection);
                }

                failures = position > before ? 0 : failures + 1;
                if (failures >= MAX_STALLED_ATTEMPTS) {
                    throw new IllegalStateException("Download range stalled at " + position, interrupted);
                }
            }
        }

        // Android returns small socket reads, so fill the
        // buffer before each file write instead of writing every few KiB.
        private int readBuffer(InputStream input, byte[] buffer, int length) throws IOException {
            int filled = 0;
            while (filled < length) {
                checkStopped();
                int permitted = stream && StreamTransfers.limit > 0
                        ? StreamTransfers.budget.permit(length - filled, this::checkStopped) : length - filled;
                int read = input.read(buffer, filled, permitted);
                if (read < 0) break;
                filled += read;
                if (stream && StreamTransfers.limit > 0) break;
            }
            return filled;
        }
    }

    private static void disconnectRange(HttpURLConnection connection) {
        try {
            connection.disconnect();
        } catch (RuntimeException ex) {
            // A transport cleanup failure must not mask the download failure or skip other connections.
            Logger.printDebug(() -> "Could not disconnect audio range", ex);
        }
    }

    // Package-private: the video copy downloader asks for its stream length.
    static long probeContentLength(String url) {
        HttpURLConnection connection = null;
        try {
            connection = openAudioConnection(url, 0, 0);
            if (connection.getResponseCode() != HttpURLConnection.HTTP_PARTIAL) return -1;

            String contentRange = connection.getHeaderField("Content-Range");
            if (contentRange == null) return -1;

            int slash = contentRange.lastIndexOf('/');
            return slash < 0 ? -1 : Long.parseLong(contentRange.substring(slash + 1));
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not probe audio length", ex);
            return -1;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static HttpURLConnection openAudioConnection(String url, long start, long end) throws IOException {
        HttpURLConnection connection = Requester.openConnection(new URL(url));
        connection.setConnectTimeout(CONNECT_TIMEOUT_MILLISECONDS);
        connection.setReadTimeout(READ_TIMEOUT_MILLISECONDS);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", USER_AGENT);
        // The signed media URL needs no Referer. Keep the range GET eligible for cross-origin CDN redirects.
        connection.setRequestProperty("Range", "bytes=" + start + "-" + end);
        return connection;
    }

    private static void downloadUnknownLength(String url, NativeAudioStore.Destination destination,
                                              BooleanSupplier stopped, AtomicLong bytes, boolean stream)
            throws Exception {
        HttpURLConnection connection = Requester.openConnection(url);
        connection.setConnectTimeout(CONNECT_TIMEOUT_MILLISECONDS);
        connection.setReadTimeout(READ_TIMEOUT_MILLISECONDS);
        connection.setRequestProperty("User-Agent", USER_AGENT);

        try {
            if (connection.getResponseCode() == HttpURLConnection.HTTP_FORBIDDEN) {
                throw new ForbiddenException("HTTP 403");
            }
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("HTTP " + connection.getResponseCode());
            }

            try (InputStream input = connection.getInputStream();
                 FileOutputStream output = destination.openOutput()) {
                byte[] buffer = new byte[BUFFER_SIZE];
                int read;
                Requester.ConnectionProvider route = Requester.scopedConnection();
                while (true) {
                    int count = stream && StreamTransfers.limit > 0
                            ? StreamTransfers.budget.permit(buffer.length, () -> {
                                if (stopped.getAsBoolean()) throw new CancellationException();
                            }) : buffer.length;
                    read = input.read(buffer, 0, count);
                    if (read == -1) break;
                    checkStopped(stopped);
                    if (route != null && route.cancelled()) throw new IOException("Download cancelled");
                    output.write(buffer, 0, read);
                    bytes.addAndGet(read);
                }
            }
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Segments report progress from their own threads, and {@code notify} is a oneway binder
     * call whose order only holds per sending thread. Posting every update from the main thread
     * stops late progress from replacing the completed state on screen.
     */
    static void showDownloadNotification(String key, String title, int progress,
                                         boolean ongoing, String text) {
        showDownloadNotification(key, title, progress, ongoing, text, null);
    }

    static void showDownloadNotification(String key, String title, int progress, boolean ongoing, String text,
                                         @Nullable Saved publishedFile) {
        Utils.runOnMainThread(() -> postDownloadNotification(key, title, progress, ongoing, text, publishedFile));
    }

    @SuppressLint("NotificationPermission") // The unmodified Music manifest declares POST_NOTIFICATIONS.
    private static void postDownloadNotification(String key, String title, int progress,
                                                 boolean ongoing, String text, @Nullable Saved publishedFile) {
        Context context = Utils.getContext();
        NotificationManager manager = notificationManager(context);
        if (manager == null || !manager.areNotificationsEnabled()) return;

        try {
            Notification notification = buildDownloadNotification(context, title, progress, ongoing, text,
                    publishedFile);
            if (ongoing || StreamTransfers.singles().contains(key) && progress != 100) {
                notification = ongoing ? PlaylistPause.addPauseAction(context, notification, key, title, progress)
                        : PlaylistPause.retry(context, notification, key, title);
            }
            manager.notify(key.hashCode(), notification);
        } catch (RuntimeException failure) {
            Logger.printWarn(() -> "Music download notification unavailable", failure);
        }
    }

    @Nullable
    static NotificationManager notificationManager(Context context) {
        return (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
    }

    static Notification buildDownloadNotification(Context context, @Nullable String title, int progress,
                                                  boolean ongoing, String text) {
        return buildDownloadNotification(context, title, progress, ongoing, text, null);
    }

    @SuppressWarnings("deprecation") // Older Android releases do not have channels.
    private static Notification buildDownloadNotification(Context context, @Nullable String title, int progress,
                                                          boolean ongoing, String text,
                                                          @Nullable Saved publishedFile) {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager manager = notificationManager(context);
            if (manager != null) {
                manager.createNotificationChannel(new NotificationChannel(DOWNLOAD_CHANNEL,
                        str("morphe_music_downloads_notification_channel"),
                        NotificationManager.IMPORTANCE_LOW));
            }
            builder = new Notification.Builder(context, DOWNLOAD_CHANNEL);
        } else {
            builder = new Notification.Builder(context);
        }

        builder.setSmallIcon(ongoing
                        ? android.R.drawable.stat_sys_download
                        : android.R.drawable.stat_sys_download_done)
                .setContentTitle(title == null || title.isBlank() ? "YouTube Music" : title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setOngoing(ongoing)
                .setOnlyAlertOnce(true);

        if (ongoing) {
            builder.setProgress(100, Math.max(0, progress), progress < 0);
            if (text.contains("/s")) builder.setSubText(text);
        }
        else if (publishedFile != null && publishedFile.publishedMimeType() != null) {
            PendingIntent open = openFile(context, publishedFile.nativeTrack(), publishedFile.publishedMimeType());
            builder.setContentIntent(open).setAutoCancel(true)
                    .addAction(new Notification.Action.Builder(null, str("morphe_music_downloads_open_file"),
                            open).build());
        }
        return builder.build();
    }

    private static PendingIntent openFile(Context context, Uri uri, String mimeType) {
        Intent view = new Intent(Intent.ACTION_VIEW).setDataAndType(uri, mimeType)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        view.setClipData(ClipData.newRawUri(null, uri));
        // The data URI is part of PendingIntent identity, so a later save cannot replace this file's target.
        return PendingIntent.getActivity(context, 0, view, PendingIntent.FLAG_IMMUTABLE);
    }

    private static List<ResolvedStream> parseStreams(String videoId, StreamOrDetailsDataRequest request,
                                                    boolean playableCopyOnly) {
        StreamOrDetailsDataRequest.StreamData stream = request.getStream();
        if (stream == null) {
            Logger.printDebug(() -> "No stream data resolved for " + videoId);
            return List.of();
        }

        try {
            PlayerResponse response = PlayerResponse.parseFrom(stream.streamingData());
            if (!videoId.equals(response.getVideoDetails().getVideoId())) return List.of();
            List<ResolvedStream> formats = new ArrayList<>();
            for (Format format : DownloadFormats.audioFormats(response, playableCopyOnly)) {
                formats.add(new ResolvedStream(format, response.getVideoDetails()));
            }
            return formats;
        } catch (Exception ex) {
            Logger.printException(() -> "Could not parse audio formats: " + videoId, ex);
            return List.of();
        }
    }
}
