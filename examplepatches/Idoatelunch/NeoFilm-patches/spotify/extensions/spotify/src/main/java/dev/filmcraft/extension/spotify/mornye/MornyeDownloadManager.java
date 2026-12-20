package dev.filmcraft.extension.spotify.mornye;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Coordinates the Mornye native download engine, persistent download queue,
 * progress polling, cancellation, retries, metadata tagging, and MediaStore publication.
 */
public final class MornyeDownloadManager {
    public static final String MORNYE_COMPAT_VERSION = "5.5.5";
    private static final String TAG = "FilmCraftMornye";
    private static final String QUEUE_FILE = "filmcraft_mornye_queue.json";
    private static final String CHANNEL_ID = "filmcraft_mornye_downloads";
    private static final int NOTIFICATION_ID = 73104;

    private static volatile MornyeDownloadManager instance;

    private final Context appContext;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<MornyeModels.DownloadJob> jobs = new ArrayList<>();
    private final Set<String> cancelledIds = ConcurrentHashMap.newKeySet();
    private final Set<String> verifiedRetryKeys = ConcurrentHashMap.newKeySet();
    private final java.util.Map<String, Set<String>> verificationWaiters = new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<Runnable> listeners = new CopyOnWriteArrayList<>();
    private final ExecutorService controlExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "FilmCraftMornye-Ctrl");
        t.setDaemon(true);
        return t;
    });
    private volatile ExecutorService workerExecutor;
    private volatile int workerConcurrency = 0;

    private final AtomicBoolean engineInitialized = new AtomicBoolean(false);
    private final Object initLock = new Object();
    private final AtomicBoolean polling = new AtomicBoolean(false);
    private final AtomicBoolean notifyPending = new AtomicBoolean(false);
    private final java.util.Map<String, long[]> speedSamples = new java.util.HashMap<>();
    private volatile String lastEngineError = "";

    private MornyeDownloadManager(Context ctx) {
        this.appContext = ctx.getApplicationContext();
        loadQueue();
        cleanupOrphanStaging();
        MornyeDownloadService.ensureChannel(appContext);
    }

    public static MornyeDownloadManager get(Context ctx) {
        MornyeDownloadManager local = instance;
        if (local == null) {
            synchronized (MornyeDownloadManager.class) {
                local = instance;
                if (local == null) {
                    local = new MornyeDownloadManager(ctx);
                    instance = local;
                }
            }
        }
        return local;
    }

    public Context context() {
        return appContext;
    }

    public void addListener(Runnable listener) {
        if (listener != null) listeners.addIfAbsent(listener);
    }

    public void removeListener(Runnable listener) {
        if (listener != null) listeners.remove(listener);
    }

    private void notifyListeners() {
        if (!notifyPending.compareAndSet(false, true)) return;
        mainHandler.postDelayed(() -> {
            notifyPending.set(false);
            for (Runnable r : listeners) {
                try {
                    r.run();
                } catch (Throwable ignored) {
                }
            }
        }, 120);
    }

    public File stagingDir() {
        File dir = new File(appContext.getFilesDir(), "mornye_staging");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    public File sourcesDir() {
        File dir = new File(appContext.getNoBackupFilesDir(), "mornye/sources");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    public File dataDir() {
        File dir = new File(appContext.getNoBackupFilesDir(), "mornye/data");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    public File repoCacheDir() {
        File dir = new File(appContext.getCacheDir(), "mornye/repo_cache");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    public String getLastEngineError() {
        return lastEngineError;
    }

    public boolean ensureEngineInitialized() {
        if (engineInitialized.get()) return true;
        synchronized (initLock) {
            if (engineInitialized.get()) return true;
            try {
                File sources = sourcesDir().getCanonicalFile();
                File data = dataDir().getCanonicalFile();
                File cache = repoCacheDir().getCanonicalFile();
                File staging = stagingDir().getCanonicalFile();
                String key = MornyeConfig.getOrCreateMasterKey(appContext);
                String allowedJson = new JSONArray().put(staging.getAbsolutePath()).toString();
                String raw = MornyeNative.init(
                        sources.getAbsolutePath(),
                        data.getAbsolutePath(),
                        cache.getAbsolutePath(),
                        key,
                        MORNYE_COMPAT_VERSION,
                        allowedJson,
                        MornyeConfig.isAllowPrivateNetwork(appContext),
                        MornyeConfig.isAllowHttpFallback(appContext)
                );
                JSONObject res = new JSONObject(raw);
                if (!res.optBoolean("ok", false)) {
                    lastEngineError = res.optString("error", "Unknown Mornye init error");
                    Log.e(TAG, "Mornye init failed: " + lastEngineError);
                    return false;
                }
                List<String> regs = MornyeConfig.getRegistryUrls(appContext);
                if (!regs.isEmpty()) {
                    MornyeNative.setRegistryUrls(MornyeConfig.writeStringList(regs));
                }
                List<String> prio = MornyeConfig.getProviderPriority(appContext);
                if (!prio.isEmpty()) {
                    MornyeNative.setProviderPriority("download", MornyeConfig.writeStringList(prio));
                }
                lastEngineError = "";
                engineInitialized.set(true);
                Log.i(TAG, "Mornye Rust backend initialized cleanly");
                return true;
            } catch (Throwable t) {
                lastEngineError = t.getClass().getSimpleName() + ": " + t.getMessage();
                Log.e(TAG, "Mornye engine initialization exception", t);
                return false;
            }
        }
    }

    public void syncEngineSettings() {
        controlExecutor.execute(() -> {
            if (!ensureEngineInitialized()) return;
            MornyeNative.setNetworkOptions(
                    MornyeConfig.isAllowPrivateNetwork(appContext),
                    MornyeConfig.isAllowHttpFallback(appContext)
            );
            MornyeNative.setRegistryUrls(MornyeConfig.writeStringList(MornyeConfig.getRegistryUrls(appContext)));
            List<String> prio = MornyeConfig.getProviderPriority(appContext);
            if (!prio.isEmpty()) {
                MornyeNative.setProviderPriority("download", MornyeConfig.writeStringList(prio));
            }
        });
    }

    public List<MornyeModels.DownloadJob> snapshotJobs() {
        synchronized (jobs) {
            return new ArrayList<>(jobs);
        }
    }

    public void enqueueTrack(MornyeModels.TrackSpec track, boolean showToast) {
        if (track == null) return;
        MornyeModels.DownloadJob job = new MornyeModels.DownloadJob(track);
        synchronized (jobs) {
            if (!track.spotifyUri.isEmpty()) {
                for (MornyeModels.DownloadJob existing : jobs) {
                    if (existing.isActive() && track.spotifyUri.equals(existing.track.spotifyUri)) {
                        if (showToast) toast("Already queued: " + track.displayTitle());
                        return;
                    }
                }
            }
            jobs.add(0, job);
            saveQueueLocked();
        }
        Log.i(TAG, "Queued track " + track.spotifyUri + " (" + track.displayTitle() + ")");
        if (showToast) toast("Queued with Mornye: " + track.displayTitle());
        notifyListeners();
        submitJob(job);
    }

    private int enqueueBatch(List<MornyeModels.TrackSpec> tracks) {
        if (tracks == null || tracks.isEmpty()) return 0;
        List<MornyeModels.DownloadJob> added = new ArrayList<>(tracks.size());
        synchronized (jobs) {
            java.util.Set<String> activeUris = new java.util.HashSet<>();
            for (MornyeModels.DownloadJob existing : jobs) {
                if (existing.isActive() && !existing.track.spotifyUri.isEmpty()) {
                    activeUris.add(existing.track.spotifyUri);
                }
            }
            for (int i = tracks.size() - 1; i >= 0; i--) {
                MornyeModels.TrackSpec track = tracks.get(i);
                if (track == null) continue;
                if (!track.spotifyUri.isEmpty() && !activeUris.add(track.spotifyUri)) {
                    continue;
                }
                MornyeModels.DownloadJob job = new MornyeModels.DownloadJob(track);
                jobs.add(0, job);
                added.add(job);
            }
            if (!added.isEmpty()) {
                saveQueueLocked();
            }
        }
        if (added.isEmpty()) return 0;
        // Preserve playlist/album order when submitting to the worker pool.
        java.util.Collections.reverse(added);
        notifyListeners();
        startPoller();
        ExecutorService exec = ensureWorkerExecutor();
        for (MornyeModels.DownloadJob job : added) {
            exec.execute(() -> runJob(job));
        }
        return added.size();
    }

    public void enqueueAlbum(String albumUri) {
        Log.i(TAG, "Loading album tracks for " + albumUri);
        toast("Loading album tracks...");
        controlExecutor.execute(() -> {
            try {
                List<MornyeModels.TrackSpec> tracks = SpotifyMetadataBridge.resolveAlbumTracks(albumUri);
                int queued = enqueueBatch(tracks);
                Log.i(TAG, "Queued " + queued + "/" + tracks.size() + " album tracks for " + albumUri);
                toast("Queued " + queued + " album tracks with Mornye");
            } catch (Throwable t) {
                toast("Album download failed: " + t.getMessage());
                Log.w(TAG, "enqueueAlbum failed for " + albumUri, t);
            }
        });
    }

    public void enqueuePlaylist(String playlistUri) {
        Log.i(TAG, "Loading playlist tracks for " + playlistUri);
        toast("Loading playlist tracks...");
        controlExecutor.execute(() -> {
            try {
                SpotifyMetadataBridge.PlaylistResult result = SpotifyMetadataBridge.resolvePlaylistTracks(playlistUri);
                int queued = enqueueBatch(result.tracks);
                Log.i(TAG, "Queued " + queued + "/" + result.tracks.size() + " playlist tracks for "
                        + playlistUri + " (dupSkipped=" + result.duplicatesSkipped
                        + ", unavailSkipped=" + result.unavailableSkipped + ")");
                StringBuilder msg = new StringBuilder("Queued ")
                        .append(queued)
                        .append(" playlist tracks");
                if (result.duplicatesSkipped > 0) {
                    msg.append(" (").append(result.duplicatesSkipped).append(" dup skipped)");
                }
                if (result.unavailableSkipped > 0) {
                    msg.append(" (").append(result.unavailableSkipped).append(" unavailable skipped)");
                }
                toast(msg.toString());
            } catch (Throwable t) {
                toast("Playlist download failed: " + t.getMessage());
                Log.w(TAG, "enqueuePlaylist failed for " + playlistUri, t);
            }
        });
    }

    public void cancel(String jobId) {
        cancelledIds.add(jobId);
        synchronized (jobs) {
            for (MornyeModels.DownloadJob j : jobs) {
                if (j.id.equals(jobId) && j.isActive()) {
                    j.status = MornyeModels.Status.CANCELLED;
                    j.stage = "cancelled";
                    j.updatedAt = System.currentTimeMillis();
                }
            }
            saveQueueLocked();
        }
        controlExecutor.execute(() -> {
            if (engineInitialized.get()) {
                MornyeNative.cancelDownload(jobId);
            }
        });
        notifyListeners();
        updateNotification();
    }

    public void cancelAll() {
        List<String> ids = new ArrayList<>();
        synchronized (jobs) {
            for (MornyeModels.DownloadJob j : jobs) {
                if (j.isActive()) {
                    ids.add(j.id);
                    cancelledIds.add(j.id);
                    j.status = MornyeModels.Status.CANCELLED;
                    j.stage = "cancelled";
                    j.updatedAt = System.currentTimeMillis();
                }
            }
            saveQueueLocked();
        }
        controlExecutor.execute(() -> {
            if (engineInitialized.get()) {
                for (String id : ids) MornyeNative.cancelDownload(id);
            }
        });
        notifyListeners();
        updateNotification();
    }

    public void retry(String jobId) {
        retryInternal(jobId, true);
    }

    public void markVerifiedAndRetry(String jobId, String service) {
        if (service != null && !service.trim().isEmpty()) {
            verifiedRetryKeys.add(retryKey(jobId, service));
        }
        retryInternal(jobId, false);
    }

    private void retryInternal(String jobId, boolean clearVerificationGuard) {
        if (clearVerificationGuard) {
            clearVerificationRetryKeys(jobId);
        }
        MornyeModels.DownloadJob target = null;
        synchronized (jobs) {
            for (MornyeModels.DownloadJob j : jobs) {
                if (j.id.equals(jobId) && !j.isActive()) {
                    j.status = MornyeModels.Status.QUEUED;
                    j.progress = 0;
                    j.bytesReceived = 0;
                    j.bytesTotal = 0;
                    j.speedMbps = 0;
                    j.error = "";
                    j.errorType = "";
                    j.stage = "queued";
                    j.retries++;
                    j.updatedAt = System.currentTimeMillis();
                    target = j;
                    break;
                }
            }
            saveQueueLocked();
        }
        cancelledIds.remove(jobId);
        if (target != null) {
            final MornyeModels.DownloadJob job = target;
            notifyListeners();
            controlExecutor.execute(() -> {
                if (engineInitialized.get()) MornyeNative.resetDownloadCancel(jobId);
                submitJob(job);
            });
        }
    }

    private void clearVerificationRetryKeys(String jobId) {
        String prefix = jobId + "::";
        verifiedRetryKeys.removeIf(k -> k.startsWith(prefix));
    }

    private static String retryKey(String jobId, String service) {
        return jobId + "::" + service.trim().toLowerCase(Locale.US);
    }

    public void clearCompleted() {
        synchronized (jobs) {
            Iterator<MornyeModels.DownloadJob> it = jobs.iterator();
            while (it.hasNext()) {
                MornyeModels.DownloadJob j = it.next();
                if (!j.isActive()) it.remove();
            }
            saveQueueLocked();
        }
        notifyListeners();
        updateNotification();
    }

    private synchronized ExecutorService ensureWorkerExecutor() {
        int desired = MornyeConfig.getMaxConcurrency(appContext);
        if (workerExecutor == null || workerConcurrency != desired || workerExecutor.isShutdown()) {
            if (workerExecutor != null) {
                workerExecutor.shutdown();
            }
            workerConcurrency = desired;
            workerExecutor = Executors.newFixedThreadPool(desired, r -> {
                Thread t = new Thread(r, "FilmCraftMornye-DL");
                t.setDaemon(true);
                return t;
            });
        }
        return workerExecutor;
    }

    private void submitJob(MornyeModels.DownloadJob job) {
        startPoller();
        ensureWorkerExecutor().execute(() -> runJob(job));
    }

    private void runJob(MornyeModels.DownloadJob job) {
        try {
            if (cancelledIds.contains(job.id) || job.status == MornyeModels.Status.CANCELLED) {
                cancelledIds.remove(job.id);
                return;
            }
            setStatus(job, MornyeModels.Status.PREPARING, "initializing_engine");
            if (!ensureEngineInitialized()) {
                failJob(job, lastEngineError.isEmpty() ? "Mornye engine failed to initialize" : lastEngineError);
                return;
            }

            if (cancelledIds.contains(job.id)) {
                markCancelled(job);
                return;
            }

            // Enrich metadata via Spotify's internal router if available.
            if (job.track.isrc.isEmpty() || job.track.title.isEmpty() || job.track.durationMs <= 0) {
                setStatus(job, MornyeModels.Status.PREPARING, "resolving_metadata");
                SpotifyMetadataBridge.enrichTrack(job.track);
            }

            String relDir = computeTargetRelativeDir(job.track);
            String desiredFormat = MornyeConfig.getOutputFormat(appContext);
            String desiredExt = "auto".equals(desiredFormat) ? "" : "." + desiredFormat;

            // Quick duplicate check when format is explicitly known.
            if (MornyeConfig.isSkipDuplicates(appContext) && !desiredExt.isEmpty()) {
                String expectedName = buildDisplayFilename(job.track, desiredExt);
                String existing = MediaStorePublisher.findExisting(appContext, relDir, expectedName);
                if (existing != null) {
                    job.outputPath = existing;
                    job.progress = 1.0;
                    job.stage = "already_exists";
                    job.status = MornyeModels.Status.SKIPPED;
                    job.updatedAt = System.currentTimeMillis();
                    persistAndNotify();
                    return;
                }
            }

            File jobStage = new File(stagingDir(), job.id);
            if (!jobStage.isDirectory()) jobStage.mkdirs();

            JSONObject req = new JSONObject();
            req.put("item_id", job.id);
            req.put("use_extensions", true);
            req.put("use_fallback", MornyeConfig.isUseFallback(appContext));
            String preferred = MornyeConfig.getPreferredService(appContext);
            if (!preferred.isEmpty()) req.put("service", preferred);
            req.put("source", "spotify");
            req.put("spotify_id", job.track.bestId());
            req.put("isrc", job.track.isrc);
            req.put("track_name", job.track.title);
            req.put("artist_name", job.track.artist);
            req.put("album_name", job.track.album);
            req.put("album_artist", job.track.albumArtist);
            req.put("cover_url", job.track.coverUrl);
            req.put("release_date", job.track.releaseDate);
            req.put("duration_ms", job.track.durationMs);
            req.put("track_number", job.track.trackNumber);
            req.put("disc_number", job.track.discNumber);
            req.put("total_tracks", job.track.totalTracks);
            req.put("total_discs", job.track.totalDiscs);
            req.put("explicit", job.track.explicit);
            req.put("output_dir", jobStage.getCanonicalPath());
            req.put("album_folder_template", "");
            req.put("filename_format", MornyeConfig.getFilenameTemplate(appContext));
            req.put("quality", MornyeConfig.getQuality(appContext));
            if (!desiredExt.isEmpty()) req.put("output_ext", desiredExt);
            req.put("embed_metadata", MornyeConfig.isEmbedMetadata(appContext));
            req.put("embed_lyrics", MornyeConfig.isEmbedLyrics(appContext));
            req.put("cover_max_dimension", 1400);

            setStatus(job, MornyeModels.Status.DOWNLOADING, "downloading");
            String rawResp = MornyeNative.downloadByStrategy(req.toString());
            if (cancelledIds.contains(job.id)) {
                cleanupDir(jobStage);
                markCancelled(job);
                return;
            }

            JSONObject resp = new JSONObject(rawResp);
            if (!resp.optBoolean("success", false)) {
                cleanupDir(jobStage);
                String errType = resp.optString("error_type", "");
                String err = resp.optString("error", resp.optString("message", "Download failed"));
                String service = resp.optString("service", "");
                if (!service.isEmpty()) job.service = service;
                if ("verification_required".equalsIgnoreCase(errType)) {
                    String verifyService = !service.isEmpty() ? service : MornyeConfig.getPreferredService(appContext);
                    handleVerificationRequired(job, verifyService, err);
                    return;
                }
                failJob(job, err, errType);
                return;
            }

            String stagedPath = resp.optString("file_path", "");
            File stagedFile = new File(stagedPath);
            if (!stagedFile.isFile() || stagedFile.length() == 0) {
                cleanupDir(jobStage);
                failJob(job, "Provider reported success but output file is missing");
                return;
            }

            job.service = resp.optString("service", job.service);
            setStatus(job, MornyeModels.Status.FINALIZING, "finalizing_media");

            // Fill missing track fields returned by provider.
            if (job.track.title.isEmpty()) job.track.title = resp.optString("title", job.track.title);
            if (job.track.artist.isEmpty()) job.track.artist = resp.optString("artist", job.track.artist);
            if (job.track.album.isEmpty()) job.track.album = resp.optString("album", job.track.album);
            if (job.track.albumArtist.isEmpty()) job.track.albumArtist = resp.optString("album_artist", job.track.albumArtist);
            if (job.track.isrc.isEmpty()) job.track.isrc = resp.optString("isrc", job.track.isrc);
            if (job.track.releaseDate.isEmpty()) job.track.releaseDate = resp.optString("release_date", job.track.releaseDate);
            if (job.track.coverUrl.isEmpty()) job.track.coverUrl = resp.optString("cover_url", job.track.coverUrl);

            // Decrypt/remux provider CENC or FLAC-in-MP4 streams (matching Mornye's
            // NativeFinalizerDecrypt / NativeFinalizerContainer contract).
            JSONObject decObj = resp.optJSONObject("decryption");
            String decKey = decObj != null ? decObj.optString("key", "").trim() : "";
            if (decKey.isEmpty()) {
                decKey = resp.optString("decryption_key", "").trim();
            }
            boolean remuxed = false;
            String actualExt = extensionOf(stagedFile.getName(), desiredExt.isEmpty() ? ".flac" : desiredExt);
            String finalizeRaw = MornyeNative.finalizeMedia(
                    stagedFile.getCanonicalPath(),
                    jobStage.getCanonicalPath(),
                    decKey
            );
            JSONObject finalizeObj = new JSONObject(finalizeRaw);
            if (!finalizeObj.optBoolean("ok", false)) {
                cleanupDir(jobStage);
                failJob(job, finalizeObj.optString("error", "Media finalization failed"));
                return;
            }
            JSONObject finalizeData = finalizeObj.optJSONObject("data");
            if (finalizeData != null) {
                String action = finalizeData.optString("action", "unchanged");
                String finalPath = finalizeData.optString("file_path", "");
                String finalExt = finalizeData.optString("extension", "");
                if (!"unchanged".equals(action) && !finalPath.isEmpty()) {
                    File finalized = new File(finalPath);
                    if (!finalized.isFile() || finalized.length() == 0) {
                        cleanupDir(jobStage);
                        failJob(job, "Finalized audio file is missing or empty");
                        return;
                    }
                    if (!finalized.getCanonicalPath().equals(stagedFile.getCanonicalPath())) {
                        stagedFile.delete();
                    }
                    stagedFile = finalized;
                    if (!finalExt.isEmpty()) actualExt = finalExt;
                    remuxed = true;
                    Log.i(TAG, "Finalized downloaded media (action=" + action
                            + ", codec=" + finalizeData.optString("codec", "")
                            + ", ext=" + actualExt + ")");
                }
            }

            setStatus(job, MornyeModels.Status.FINALIZING, "tagging_and_saving");

            // Mornye's download_by_strategy embeds FLAC metadata + cover only when the
            // provider itself returned .flac. Re-tag non-FLAC containers AND any file
            // remuxed to .flac by finalizeMedia (e.g. fMP4 dfLa -> native FLAC).
            if (MornyeConfig.isEmbedMetadata(appContext) && (!".flac".equalsIgnoreCase(actualExt) || remuxed)) {
                try {
                    JSONObject tagMeta = new JSONObject();
                    if (!job.track.title.isEmpty()) tagMeta.put("title", job.track.title);
                    if (!job.track.artist.isEmpty()) tagMeta.put("artist", job.track.artist);
                    if (!job.track.album.isEmpty()) tagMeta.put("album", job.track.album);
                    if (!job.track.albumArtist.isEmpty()) tagMeta.put("album_artist", job.track.albumArtist);
                    if (!job.track.releaseDate.isEmpty()) tagMeta.put("date", job.track.releaseDate);
                    if (!job.track.isrc.isEmpty()) tagMeta.put("isrc", job.track.isrc);
                    if (job.track.trackNumber > 0) tagMeta.put("track_number", String.valueOf(job.track.trackNumber));
                    if (job.track.totalTracks > 0) tagMeta.put("track_total", String.valueOf(job.track.totalTracks));
                    if (job.track.discNumber > 0) tagMeta.put("disc_number", String.valueOf(job.track.discNumber));
                    if (job.track.totalDiscs > 0) tagMeta.put("disc_total", String.valueOf(job.track.totalDiscs));
                    if (!job.track.coverUrl.isEmpty()) {
                        File coverFile = downloadCoverToStaging(job.track.coverUrl, jobStage);
                        if (coverFile != null) {
                            tagMeta.put("cover_path", coverFile.getCanonicalPath());
                        }
                    }
                    String tagRes = MornyeNative.editFileMetadata(stagedFile.getCanonicalPath(), tagMeta.toString());
                    JSONObject tagObj = new JSONObject(tagRes);
                    String method = tagObj.optString("method", "");
                    if ("ffmpeg".equals(method)) {
                        Log.w(TAG, "Native tagger declined " + actualExt + "; FFmpeg fallback is not bundled on-device");
                    } else {
                        Log.i(TAG, "Non-FLAC tag result (" + actualExt + "): " + tagRes);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Non-FLAC metadata embedding skipped", t);
                }
            }

            String displayName = buildDisplayFilename(job.track, actualExt);
            long finalBytes = stagedFile.length();
            String published = MediaStorePublisher.publish(
                    appContext,
                    stagedFile,
                    relDir,
                    displayName,
                    job.track,
                    !MornyeConfig.isSkipDuplicates(appContext)
            );
            cleanupDir(jobStage);

            // Ensure Spotify's Local Files source is enabled (once) and trigger an immediate rescan.
            if (!MornyeConfig.isLocalFilesAutoEnabled(appContext)) {
                SpotifyMetadataBridge.ensureLocalFilesDefaultEnabled(appContext);
            } else {
                SpotifyMetadataBridge.notifyLocalFilesSources();
            }
            if (!MornyeAppHooks.hasAudioReadPermission(appContext)) {
                MornyeAppHooks.requestAudioReadPermissionIfNeeded(MornyeAppHooks.getCurrentActivity());
            }

            job.outputPath = published;
            job.bytesTotal = finalBytes > 0 ? Math.max(job.bytesTotal, finalBytes) : job.bytesTotal;
            job.bytesReceived = job.bytesTotal;
            job.speedMbps = 0.0;
            job.progress = 1.0;
            job.stage = "completed";
            job.error = "";
            job.status = MornyeModels.Status.COMPLETED;
            job.updatedAt = System.currentTimeMillis();
            persistAndNotify();
            toast("Saved: " + displayName);
        } catch (Throwable t) {
            Log.e(TAG, "Download job failed for " + job.track.displayTitle(), t);
            cleanupDir(new File(stagingDir(), job.id));
            if (cancelledIds.contains(job.id)) {
                markCancelled(job);
            } else {
                failJob(job, t.getClass().getSimpleName() + ": " + t.getMessage());
            }
        } finally {
            cancelledIds.remove(job.id);
        }
    }

    private String computeTargetRelativeDir(MornyeModels.TrackSpec track) {
        String base = MornyeConfig.getRelativeMusicDir(appContext);
        if (!MornyeConfig.isAlbumSubfolders(appContext)) return base;
        if (track.album == null || track.album.trim().isEmpty()) return base;
        String artistSeg = MornyeNative.sanitizeFilename(
                !track.albumArtist.isEmpty() ? track.albumArtist : track.artist
        );
        String albumSeg = MornyeNative.sanitizeFilename(track.album);
        StringBuilder sb = new StringBuilder(base);
        if (artistSeg != null && !artistSeg.trim().isEmpty()) sb.append('/').append(artistSeg.trim());
        if (albumSeg != null && !albumSeg.trim().isEmpty()) sb.append('/').append(albumSeg.trim());
        return sb.toString();
    }

    private String buildDisplayFilename(MornyeModels.TrackSpec track, String ext) {
        String normalizedExt = ext.startsWith(".") ? ext : "." + ext;
        String built = "";
        try {
            JSONObject meta = new JSONObject();
            meta.put("title", track.title);
            meta.put("artist", track.artist);
            meta.put("artists", track.artist);
            meta.put("album", track.album);
            meta.put("album_artist", track.albumArtist);
            meta.put("track", track.trackNumber > 0 ? String.format(Locale.US, "%02d", track.trackNumber) : "");
            meta.put("disc", track.discNumber > 0 ? String.valueOf(track.discNumber) : "");
            meta.put("year", track.releaseDate.length() >= 4 ? track.releaseDate.substring(0, 4) : "");
            built = MornyeNative.buildFilename(MornyeConfig.getFilenameTemplate(appContext), meta.toString());
        } catch (Exception ignored) {
        }
        if (built == null || built.trim().isEmpty()) {
            String fallback = (!track.artist.isEmpty() && !track.title.isEmpty())
                    ? (track.artist + " - " + track.title)
                    : track.displayTitle();
            built = MornyeNative.sanitizeFilename(fallback);
        }
        if (built == null || built.trim().isEmpty()) built = "track_" + track.bestId();
        built = built.replace('/', '_').replace('\\', '_').trim();
        if (built.toLowerCase(Locale.US).endsWith(normalizedExt.toLowerCase(Locale.US))) {
            return built;
        }
        return built + normalizedExt;
    }

    private static String extensionOf(String filename, String fallback) {
        int dot = filename.lastIndexOf('.');
        if (dot >= 0 && dot < filename.length() - 1) {
            return filename.substring(dot).toLowerCase(Locale.US);
        }
        return fallback;
    }

    private void startPoller() {
        if (!polling.compareAndSet(false, true)) return;
        Runnable tick = new Runnable() {
            @Override
            public void run() {
                boolean anyActive = false;
                boolean changed = false;
                try {
                    if (engineInitialized.get()) {
                        JSONObject snap = new JSONObject(MornyeNative.allProgress());
                        JSONObject items = snap.optJSONObject("items");
                        if (items != null) {
                            synchronized (jobs) {
                                for (MornyeModels.DownloadJob j : jobs) {
                                    if (!j.isActive()) continue;
                                    anyActive = true;
                                    JSONObject p = items.optJSONObject(j.id);
                                    if (p != null) {
                                        long nowMs = android.os.SystemClock.elapsedRealtime();
                                        long prevRecv = j.bytesReceived;
                                        long prevTotal = j.bytesTotal;
                                        double prevProg = j.progress;
                                        String prevStage = j.stage;
                                        long recv = p.optLong("bytes_received", j.bytesReceived);
                                        long total = p.optLong("bytes_total", j.bytesTotal);
                                        double rustSpeed = p.optDouble("speed_mbps", 0.0);
                                        double prog = p.optDouble("progress", j.progress);
                                        if (total > 0 && prog <= 0.0 && recv > 0) {
                                            prog = Math.min(1.0, recv / (double) total);
                                        }
                                        j.progress = prog;
                                        j.bytesReceived = recv;
                                        j.bytesTotal = total;
                                        if (rustSpeed > 0.0) {
                                            j.speedMbps = rustSpeed;
                                        } else {
                                            long[] prev = speedSamples.get(j.id);
                                            if (prev == null) {
                                                if (recv > 0) speedSamples.put(j.id, new long[] { recv, nowMs });
                                            } else {
                                                long dtMs = nowMs - prev[1];
                                                long db = recv - prev[0];
                                                if (dtMs >= 150 && db > 0) {
                                                    double instant = (db / (1024.0 * 1024.0)) / (dtMs / 1000.0);
                                                    j.speedMbps = j.speedMbps > 0.0
                                                            ? (j.speedMbps * 0.65 + instant * 0.35)
                                                            : instant;
                                                    prev[0] = recv;
                                                    prev[1] = nowMs;
                                                } else if (dtMs >= 1500 && db <= 0) {
                                                    j.speedMbps = 0.0;
                                                    prev[0] = recv;
                                                    prev[1] = nowMs;
                                                }
                                            }
                                        }
                                        String st = p.optString("stage", "");
                                        if (!st.isEmpty()) j.stage = st;
                                        if (recv != prevRecv || total != prevTotal
                                                || Math.abs(prog - prevProg) >= 0.005
                                                || !j.stage.equals(prevStage)) {
                                            j.updatedAt = System.currentTimeMillis();
                                            changed = true;
                                        }
                                    }
                                }
                                // Prune speed samples for jobs no longer active.
                                if (!speedSamples.isEmpty()) {
                                    java.util.Set<String> activeIds = new java.util.HashSet<>();
                                    for (MornyeModels.DownloadJob j : jobs) {
                                        if (j.isActive()) activeIds.add(j.id);
                                    }
                                    speedSamples.keySet().retainAll(activeIds);
                                }
                            }
                        }
                    }
                    if (!anyActive) {
                        synchronized (jobs) {
                            for (MornyeModels.DownloadJob j : jobs) {
                                if (j.isActive()) {
                                    anyActive = true;
                                    break;
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                if (changed) {
                    notifyListeners();
                    updateNotification();
                }
                if (anyActive) {
                    mainHandler.postDelayed(this, 600);
                } else {
                    polling.set(false);
                }
            }
        };
        mainHandler.postDelayed(tick, 300);
    }

    private void setStatus(MornyeModels.DownloadJob job, MornyeModels.Status status, String stage) {
        job.status = status;
        job.stage = stage;
        job.updatedAt = System.currentTimeMillis();
        persistAndNotify();
    }

    private void markCancelled(MornyeModels.DownloadJob job) {
        job.status = MornyeModels.Status.CANCELLED;
        job.stage = "cancelled";
        job.updatedAt = System.currentTimeMillis();
        persistAndNotify();
    }

    private void handleVerificationRequired(MornyeModels.DownloadJob job, String service, String rawError) {
        String normalizedService = service == null ? "" : service.trim();
        if (normalizedService.isEmpty()) {
            failJob(job, rawError.isEmpty()
                    ? "Provider requires verification before downloading."
                    : rawError, "verification_required");
            return;
        }
        job.service = normalizedService;
        job.errorType = "verification_required";

        String key = retryKey(job.id, normalizedService);
        if (verifiedRetryKeys.contains(key)) {
            failJob(job, "Provider '" + normalizedService
                    + "' still requires verification after completing it once. Tap Verify to try again.",
                    "verification_required");
            return;
        }

        android.app.Activity activity = MornyeAppHooks.getCurrentActivity();
        if (activity == null) {
            String msg = "Provider '" + normalizedService
                    + "' requires verification. Open SongCraft Mornye and tap Verify.";
            failJob(job, msg, "verification_required");
            toast(msg);
            return;
        }

        String serviceKey = normalizedService.toLowerCase(Locale.US);
        Set<String> waiters = verificationWaiters.computeIfAbsent(
                serviceKey, k -> ConcurrentHashMap.newKeySet());
        waiters.add(job.id);
        job.error = "";
        job.stage = "awaiting_verification";
        job.status = MornyeModels.Status.PREPARING;
        job.updatedAt = System.currentTimeMillis();
        persistAndNotify();

        mainHandler.post(() -> {
            if (MornyeVerificationDialog.isShowingFor(normalizedService)) {
                return;
            }
            android.app.Activity live = MornyeAppHooks.getCurrentActivity();
            if (live == null) {
                finishVerificationWaiters(serviceKey, normalizedService, false,
                        "Provider '" + normalizedService
                                + "' requires verification. Open SongCraft Mornye and tap Verify.");
                return;
            }
            boolean started = MornyeVerificationDialog.show(live, normalizedService,
                    (verified, message) -> finishVerificationWaiters(
                            serviceKey, normalizedService, verified, message));
            if (!started && !MornyeVerificationDialog.isShowingFor(normalizedService)) {
                finishVerificationWaiters(serviceKey, normalizedService, false,
                        "Could not open verification for '" + normalizedService + "'. Tap Verify to retry.");
            }
        });
    }

    private void finishVerificationWaiters(
            String serviceKey,
            String service,
            boolean verified,
            String message
    ) {
        Set<String> waiters = verificationWaiters.remove(serviceKey);
        if (waiters == null || waiters.isEmpty()) return;
        for (String jobId : waiters) {
            if (cancelledIds.contains(jobId)) continue;
            if (verified) {
                verifiedRetryKeys.add(retryKey(jobId, service));
                MornyeModels.DownloadJob target = findJob(jobId);
                if (target != null && target.status != MornyeModels.Status.CANCELLED) {
                    target.status = MornyeModels.Status.FAILED;
                    retryInternal(jobId, false);
                }
            } else {
                MornyeModels.DownloadJob target = findJob(jobId);
                if (target != null && target.status != MornyeModels.Status.CANCELLED) {
                    failJob(target,
                            (message == null || message.isEmpty())
                                    ? "Verification cancelled for '" + service + "'. Tap Verify to try again."
                                    : message,
                            "verification_required");
                }
            }
        }
    }

    private MornyeModels.DownloadJob findJob(String jobId) {
        synchronized (jobs) {
            for (MornyeModels.DownloadJob j : jobs) {
                if (j.id.equals(jobId)) return j;
            }
        }
        return null;
    }

    private void failJob(MornyeModels.DownloadJob job, String error) {
        failJob(job, error, "");
    }

    private void failJob(MornyeModels.DownloadJob job, String error, String errorType) {
        job.status = MornyeModels.Status.FAILED;
        job.stage = "failed";
        job.error = error;
        job.errorType = errorType != null ? errorType : "";
        job.updatedAt = System.currentTimeMillis();
        persistAndNotify();
    }

    private void persistAndNotify() {
        synchronized (jobs) {
            saveQueueLocked();
        }
        notifyListeners();
        updateNotification();
    }

    private void loadQueue() {
        File f = new File(appContext.getFilesDir(), QUEUE_FILE);
        if (!f.isFile()) return;
        try (FileInputStream in = new FileInputStream(f)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
            JSONArray arr = new JSONArray(new String(out.toByteArray(), StandardCharsets.UTF_8));
            synchronized (jobs) {
                jobs.clear();
                for (int i = 0; i < arr.length(); i++) {
                    MornyeModels.DownloadJob j = MornyeModels.DownloadJob.fromJson(arr.getJSONObject(i));
                    if (j.isActive()) {
                        j.status = MornyeModels.Status.FAILED;
                        j.stage = "interrupted";
                        j.error = "Interrupted when Spotify closed; tap Retry to resume.";
                    }
                    jobs.add(j);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to load persisted Mornye queue", t);
        }
    }

    private void saveQueueLocked() {
        try {
            JSONArray arr = new JSONArray();
            int limit = Math.min(jobs.size(), 250);
            for (int i = 0; i < limit; i++) {
                arr.put(jobs.get(i).toJson());
            }
            File target = new File(appContext.getFilesDir(), QUEUE_FILE);
            File tmp = new File(appContext.getFilesDir(), QUEUE_FILE + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(arr.toString().getBytes(StandardCharsets.UTF_8));
                out.flush();
            }
            tmp.renameTo(target);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to save Mornye queue", t);
        }
    }

    private void updateNotification() {
        try {
            int active = 0;
            int percent = 0;
            String label = "";
            String detail = "";
            synchronized (jobs) {
                for (MornyeModels.DownloadJob j : jobs) {
                    if (j.isActive()) {
                        active++;
                        if (label.isEmpty()) {
                            label = j.track.displayTitle();
                            percent = (int) Math.round(Math.max(0.0, Math.min(1.0, j.progress)) * 100.0);
                            if (j.bytesTotal > 0) {
                                detail = formatBytes(j.bytesReceived) + " / " + formatBytes(j.bytesTotal);
                            } else if (j.bytesReceived > 0) {
                                detail = formatBytes(j.bytesReceived);
                            }
                            if (j.speedMbps > 0) {
                                detail = (detail.isEmpty() ? "" : detail + " · ")
                                        + String.format(Locale.US, "%.2f MB/s", j.speedMbps);
                            }
                        }
                    }
                }
            }
            MornyeDownloadService.syncState(appContext, active, label, detail, percent);
        } catch (Throwable ignored) {
        }
    }

    static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    private File downloadCoverToStaging(String coverUrl, File jobStage) {
        java.net.HttpURLConnection conn = null;
        try {
            java.net.URL url = new java.net.URL(coverUrl);
            String proto = url.getProtocol().toLowerCase(Locale.US);
            if (!"https".equals(proto) && !("http".equals(proto) && MornyeConfig.isAllowHttpFallback(appContext))) {
                return null;
            }
            conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(6_000);
            conn.setReadTimeout(8_000);
            conn.setInstanceFollowRedirects(true);
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return null;
            File out = new File(jobStage, "cover.img");
            try (java.io.InputStream in = conn.getInputStream();
                 FileOutputStream fos = new FileOutputStream(out)) {
                byte[] buf = new byte[16 * 1024];
                int total = 0;
                int n;
                while ((n = in.read(buf)) >= 0) {
                    total += n;
                    if (total > 8 * 1024 * 1024) return null; // cap 8 MB
                    fos.write(buf, 0, n);
                }
            }
            return out.length() > 0 ? out : null;
        } catch (Throwable t) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private void cleanupOrphanStaging() {
        try {
            File root = new File(appContext.getFilesDir(), "mornye_staging");
            File[] children = root.listFiles();
            if (children == null) return;
            for (File child : children) {
                cleanupDir(child);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void cleanupDir(File dir) {
        if (dir == null || !dir.exists()) return;
        File[] children = dir.listFiles();
        if (children != null) {
            for (File c : children) {
                if (c.isDirectory()) cleanupDir(c);
                else c.delete();
            }
        }
        dir.delete();
    }

    private void toast(String message) {
        mainHandler.post(() -> {
            try {
                Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
        });
    }
}
