package app.patchlab.youtube.downloads;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

import app.patchlab.settings.PatchLabPrefs;
import app.patchlab.youtube.net.PatchLabHttp;
import app.patchlab.youtube.player.AdvancedPlayerController;

/**
 * PatchLab High-Speed Downloads Engine & Task Manager for YouTube.
 *
 * Key capabilities:
 * - Multi-connection parallel segmented Range downloading (2 MB chunks across 1x-6x concurrent
 *   Cronet/BoringSSL connections via thread-safe FileChannel positional writes) + simultaneous
 *   Video & Audio track downloading for muxed HD/4K videos.
 * - True Pause / Resume (preserves completed chunks on disk), Cancel, Retry, and persisted
 *   download history with contentUri for direct Open & Share from DownloadManagerPanel.
 * - Verified Innertube clients (VISIONOS_1.06 -> ANDROID_VR_PICO -> IOS_20.10.4) with
 *   coordinated HTTP 403/410 URL refresh and client fallback mid-download.
 * - Lossless native MediaExtractor + MediaMuxer muxing (4 MB buffer) and 256 KB MediaStore
 *   publishing into Download/PatchLab.
 */
public final class DownloadsEngine {
    private static final String TAG = "PatchLab-Downloads";
    private static final String CHANNEL_ID = "patchlab_downloads";
    private static final String FOLDER_RELATIVE_PATH = "Download/PatchLab";
    private static final String HISTORY_PREFS = "patchlab_downloads_history";
    private static final String HISTORY_KEY = "tasks_v1";
    private static final int MAX_HISTORY_ITEMS = 60;

    private static final String PLAYER_ENDPOINT =
            "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false";
    private static final String VISITOR_ENDPOINT =
            "https://youtubei.googleapis.com/youtubei/v1/visitor_id?prettyPrint=false&fields=responseContext.visitorData";

    private static final long CACHE_TTL_MS = 10L * 60L * 1000L;
    private static final long PARALLEL_CHUNK_BYTES = 2L * 1024L * 1024L; // 2 MB parallel segments
    private static final long SEQUENTIAL_CHUNK_BYTES = 4L * 1024L * 1024L;
    private static final int READ_BUFFER_BYTES = 128 * 1024;
    private static final int PUBLISH_BUFFER_BYTES = 256 * 1024;
    private static final int MUX_BUFFER_BYTES = 4 * 1024 * 1024;
    private static final int MAX_CHUNK_RETRIES = 3;

    private static final int PROTO_FIELD_OFFLINE_DOWNLOAD_ACTION = 382320942;
    private static final int PROTO_FIELD_OFFLINE_UPSELL_ENDPOINT = 133724106;
    private static final Pattern HEIGHT_PATTERN = Pattern.compile("(\\d{3,4})p");

    // Public task lifecycle states
    public static final int STATE_QUEUED = 0;
    public static final int STATE_DOWNLOADING = 1;
    public static final int STATE_PAUSED = 2;
    public static final int STATE_MUXING = 3;
    public static final int STATE_COMPLETED = 4;
    public static final int STATE_FAILED = 5;
    public static final int STATE_CANCELLED = 6;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // Dedicated non-blocking executors (leaf chunks NEVER submit nested work -> zero deadlock risk)
    private static final ExecutorService FETCH_EXECUTOR =
            Executors.newFixedThreadPool(2, namedDaemonFactory("PatchLab-DL-Fetch"));
    private static final ExecutorService DOWNLOAD_EXECUTOR =
            Executors.newFixedThreadPool(2, namedDaemonFactory("PatchLab-DL-Task"));
    private static final ExecutorService AUDIO_EXECUTOR =
            Executors.newFixedThreadPool(2, namedDaemonFactory("PatchLab-DL-Audio"));
    private static final ExecutorService CHUNK_EXECUTOR =
            Executors.newFixedThreadPool(16, namedDaemonFactory("PatchLab-DL-Chunk"));

    private static final AtomicInteger NEXT_NOTIF_ID = new AtomicInteger(0x504C1000);
    private static final AtomicInteger ACTIVE_DOWNLOADS = new AtomicInteger(0);
    private static final AtomicLong LAST_COMPLETED_UPTIME_MS = new AtomicLong(0L);

    private static final ConcurrentHashMap<String, String> VISITOR_CACHE =
            new ConcurrentHashMap<String, String>();

    private static final CopyOnWriteArrayList<DownloadTask> TASKS =
            new CopyOnWriteArrayList<DownloadTask>();
    private static volatile boolean historyLoaded = false;
    private static final Object HISTORY_LOCK = new Object();
    private static final AtomicLong LAST_PANEL_NOTIFY_MS = new AtomicLong(0L);

    private static ThreadFactory namedDaemonFactory(final String prefix) {
        final AtomicInteger seq = new AtomicInteger(1);
        return new ThreadFactory() {
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, prefix + "-" + seq.getAndIncrement());
                t.setDaemon(true);
                return t;
            }
        };
    }

    // ---- Public Task Model for DownloadManagerPanel ----

    public static final class DownloadTask {
        public final String id;
        public final int notifId;
        public final String videoId;
        public final String title;
        public final String qualityLabel;
        public final String subtitle;
        public final int kind; // 0 = muxed video+audio, 1 = audio only, 2 = video only
        public final int height;
        public final String outExtension;
        public final String outMime;
        public final String fileName;
        public final long createdAtMs;

        public volatile int state;
        public volatile int parallelThreads;
        public volatile long totalBytes;
        public final AtomicLong downloadedBytes = new AtomicLong(0L);
        public volatile long speedBytesPerSec;
        public volatile long avgSpeedBytesPerSec;
        public volatile long peakSpeedBytesPerSec;
        public volatile long etaSeconds = -1L;
        public volatile String contentUri;
        public volatile String filePath;
        public volatile String errorMessage;
        public volatile long finishedAtMs;

        final AtomicBoolean paused = new AtomicBoolean(false);
        final AtomicBoolean cancelled = new AtomicBoolean(false);
        final AtomicBoolean running = new AtomicBoolean(false);

        // Speed EMA tracking
        private final Object speedLock = new Object();
        private long speedSampleBytes = 0L;
        private long speedSampleUptimeMs = 0L;
        private double emaBps = 0.0;
        private long activeTransferStartMs = 0L;
        private long accumulatedTransferMs = 0L;
        private long lastNotifMs = 0L;

        // Resumable runtime session (transient, null for history-restored tasks)
        transient DownloadSession session;

        DownloadTask(String id, int notifId, String videoId, String title, String qualityLabel,
                     String subtitle, int kind, int height, String outExtension, String outMime,
                     String fileName, long totalBytes, int parallelThreads, long createdAtMs) {
            this.id = id;
            this.notifId = notifId;
            this.videoId = videoId;
            this.title = title;
            this.qualityLabel = qualityLabel;
            this.subtitle = subtitle;
            this.kind = kind;
            this.height = height;
            this.outExtension = outExtension;
            this.outMime = outMime;
            this.fileName = fileName;
            this.totalBytes = totalBytes;
            this.parallelThreads = parallelThreads;
            this.createdAtMs = createdAtMs;
            this.state = STATE_QUEUED;
        }

        public long getDownloadedBytes() {
            return downloadedBytes.get();
        }

        public int getProgressPercent() {
            if (state == STATE_COMPLETED) return 100;
            long tot = totalBytes;
            if (tot <= 0L) return 0;
            long done = downloadedBytes.get();
            if (done <= 0L) return 0;
            return (int) Math.min(100L, (done * 100L) / tot);
        }

        public boolean isActive() {
            return state == STATE_QUEUED || state == STATE_DOWNLOADING || state == STATE_MUXING;
        }

        public boolean isPaused() {
            return state == STATE_PAUSED;
        }

        void beginTransferTiming() {
            synchronized (speedLock) {
                long now = SystemClock.uptimeMillis();
                activeTransferStartMs = now;
                speedSampleUptimeMs = now;
                speedSampleBytes = downloadedBytes.get();
                emaBps = 0.0;
                speedBytesPerSec = 0L;
            }
        }

        void pauseTransferTiming() {
            synchronized (speedLock) {
                if (activeTransferStartMs > 0L) {
                    accumulatedTransferMs += Math.max(0L, SystemClock.uptimeMillis() - activeTransferStartMs);
                    activeTransferStartMs = 0L;
                }
                speedBytesPerSec = 0L;
                etaSeconds = -1L;
            }
        }

        void finalizeTransferTiming(long finalBytes) {
            synchronized (speedLock) {
                if (activeTransferStartMs > 0L) {
                    accumulatedTransferMs += Math.max(0L, SystemClock.uptimeMillis() - activeTransferStartMs);
                    activeTransferStartMs = 0L;
                }
                long ms = Math.max(1L, accumulatedTransferMs);
                avgSpeedBytesPerSec = (finalBytes * 1000L) / ms;
                if (avgSpeedBytesPerSec > peakSpeedBytesPerSec) {
                    peakSpeedBytesPerSec = avgSpeedBytesPerSec;
                }
                speedBytesPerSec = 0L;
                etaSeconds = 0L;
            }
        }

        void addDownloadedBytes(long delta) {
            if (delta <= 0L) return;
            long done = downloadedBytes.addAndGet(delta);
            long now = SystemClock.uptimeMillis();
            synchronized (speedLock) {
                if (speedSampleUptimeMs == 0L) {
                    speedSampleUptimeMs = now;
                    speedSampleBytes = done;
                } else {
                    long dt = now - speedSampleUptimeMs;
                    if (dt >= 350L) {
                        long dBytes = Math.max(0L, done - speedSampleBytes);
                        double instBps = (dBytes * 1000.0) / (double) dt;
                        emaBps = (emaBps <= 1.0) ? instBps : (0.60 * instBps + 0.40 * emaBps);
                        long bps = Math.round(emaBps);
                        speedBytesPerSec = bps;
                        if (bps > peakSpeedBytesPerSec) peakSpeedBytesPerSec = bps;
                        long rem = totalBytes - done;
                        etaSeconds = (bps > 0L && rem > 0L) ? Math.max(1L, rem / bps) : (rem <= 0L ? 0L : -1L);
                        speedSampleUptimeMs = now;
                        speedSampleBytes = done;
                    }
                }
            }
            if (now - lastNotifMs >= 450L) {
                lastNotifMs = now;
                updateProgressNotification(this);
            }
            notifyPanelThrottled();
        }
    }

    private static final class StreamResumeState {
        final StreamInfo originalStream;
        volatile ClientProfile client;
        volatile String url;
        volatile String itag;
        volatile long totalBytes;
        volatile long chunkSize;
        volatile AtomicIntegerArray completedChunks;
        final File tempFile;
        final AtomicInteger urlGeneration = new AtomicInteger(0);
        final Object refreshLock = new Object();
        final Set<String> failedClientIds = Collections.synchronizedSet(new HashSet<String>());
        volatile boolean refreshedSameClient = false;
        volatile boolean finished = false;

        StreamResumeState(StreamInfo stream, ClientProfile client, File tempFile) {
            this.originalStream = stream;
            this.client = client;
            this.url = stream.url;
            this.itag = stream.itag;
            this.totalBytes = stream.sizeBytes;
            this.tempFile = tempFile;
        }
    }

    private static final class DownloadSession {
        final DownloadOption option;
        final StreamResumeState videoState;
        final StreamResumeState audioState;
        final File muxedTempFile;

        DownloadSession(DownloadOption option, StreamResumeState videoState,
                        StreamResumeState audioState, File muxedTempFile) {
            this.option = option;
            this.videoState = videoState;
            this.audioState = audioState;
            this.muxedTempFile = muxedTempFile;
        }

        void deleteTempFiles() {
            if (videoState != null) deleteQuietly(videoState.tempFile);
            if (audioState != null) deleteQuietly(audioState.tempFile);
            deleteQuietly(muxedTempFile);
        }
    }

    private static final class PublishResult {
        final String contentUri;
        final String filePath;

        PublishResult(String contentUri, String filePath) {
            this.contentUri = contentUri;
            this.filePath = filePath;
        }
    }

    private static final class PausedException extends IOException {
        PausedException() { super("Download paused"); }
    }

    private static final class CancelledException extends IOException {
        CancelledException() { super("Download cancelled"); }
    }

    private static final class StreamSwitchedException extends IOException {
        StreamSwitchedException() { super("Stream changed during URL refresh"); }
    }

    private static final class CachedPlayer {
        final JSONObject json;
        final ClientProfile client;
        final long fetchedAtElapsedMs;

        CachedPlayer(JSONObject json, ClientProfile client, long fetchedAtElapsedMs) {
            this.json = json;
            this.client = client;
            this.fetchedAtElapsedMs = fetchedAtElapsedMs;
        }
    }

    private static final Map<String, CachedPlayer> RESPONSE_CACHE =
            Collections.synchronizedMap(new LinkedHashMap<String, CachedPlayer>(12, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CachedPlayer> eldest) {
                    return size() > 8;
                }
            });

    private static final class ClientProfile {
        final String id;
        final String clientName;
        final String headerClientId;
        final String clientVersion;
        final String userAgent;
        final String deviceMake;
        final String deviceModel;
        final String osName;
        final String osVersion;
        final int androidSdkVersion;

        ClientProfile(String id, String clientName, String headerClientId, String clientVersion,
                      String userAgent, String deviceMake, String deviceModel,
                      String osName, String osVersion, int androidSdkVersion) {
            this.id = id;
            this.clientName = clientName;
            this.headerClientId = headerClientId;
            this.clientVersion = clientVersion;
            this.userAgent = userAgent;
            this.deviceMake = deviceMake;
            this.deviceModel = deviceModel;
            this.osName = osName;
            this.osVersion = osVersion;
            this.androidSdkVersion = androidSdkVersion;
        }
    }

    // Verified working clients matching SpoofVideoStreamsHelper order
    // (VISIONOS first avoids SABR/PO-token HTTP 403 on newer 4K/HD videos; ANDROID_VR + IOS fallbacks)
    private static final ClientProfile[] CLIENTS = new ClientProfile[]{
            new ClientProfile(
                    "VISIONOS_1.06", "VISIONOS", "101", "1.06",
                    "com.google.visionosyoutube/1.06 (RealityDevice17,1; U; CPU visionOS 26_6_2 like Mac OS X; en_US) gzip",
                    "Apple", "RealityDevice17,1", "visionOS", "26.6.2", 0),
            new ClientProfile(
                    "ANDROID_VR_PICO", "ANDROID_VR", "28", "1.64.34",
                    "com.google.android.apps.youtube.vr.pico/1.64.34 (Linux; U; Android 10; en_US; A8110 Build/5.13.7) gzip",
                    "Pico", "A8110", "Android", "10", 29),
            new ClientProfile(
                    "IOS_20.10.4", "IOS", "5", "20.10.4",
                    "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X; en_US)",
                    "Apple", "iPhone16,2", "iPhone", "18.3.2.22D82", 0),
    };

    private DownloadsEngine() {}

    // ---- Public API ----

    public static void clearCache() {
        RESPONSE_CACHE.clear();
    }

    public static int getActiveDownloadCount() {
        return ACTIVE_DOWNLOADS.get();
    }

    public static List<DownloadTask> getAllTasksSnapshot() {
        ensureHistoryLoaded();
        return new ArrayList<DownloadTask>(TASKS);
    }

    public static int getActiveCount() {
        ensureHistoryLoaded();
        int n = 0;
        for (DownloadTask t : TASKS) {
            if (t.isActive()) n++;
        }
        return n;
    }

    public static int getPausedCount() {
        ensureHistoryLoaded();
        int n = 0;
        for (DownloadTask t : TASKS) {
            if (t.isPaused()) n++;
        }
        return n;
    }

    public static int getCompletedCount() {
        ensureHistoryLoaded();
        int n = 0;
        for (DownloadTask t : TASKS) {
            if (t.state == STATE_COMPLETED) n++;
        }
        return n;
    }

    public static long getAggregateSpeedBps() {
        long sum = 0L;
        for (DownloadTask t : TASKS) {
            if (t.state == STATE_DOWNLOADING) {
                sum += Math.max(0L, t.speedBytesPerSec);
            }
        }
        return sum;
    }

    public static int getAggregateProgressPercent() {
        long done = 0L;
        long total = 0L;
        int activeNoSize = 0;
        for (DownloadTask t : TASKS) {
            if (t.state == STATE_DOWNLOADING || t.state == STATE_QUEUED || t.state == STATE_MUXING) {
                if (t.totalBytes > 0L) {
                    done += Math.min(t.totalBytes, t.downloadedBytes.get());
                    total += t.totalBytes;
                } else {
                    activeNoSize++;
                }
            }
        }
        if (total > 0L) {
            return (int) Math.min(100L, (done * 100L) / total);
        }
        return activeNoSize > 0 ? -1 : 0;
    }

    public static boolean hasRecentlyCompleted() {
        long ts = LAST_COMPLETED_UPTIME_MS.get();
        return ts > 0L && (SystemClock.uptimeMillis() - ts) < 4500L;
    }

    public static String getManagerSummaryText() {
        ensureHistoryLoaded();
        int active = getActiveCount();
        int paused = getPausedCount();
        int completed = getCompletedCount();
        long bps = getAggregateSpeedBps();
        StringBuilder sb = new StringBuilder();
        if (active > 0) {
            sb.append(active).append(' ').append(PatchLabPrefs.tr(active == 1 ? "activa" : "activas"));
            if (bps > 0L) sb.append(" · ").append(formatSpeed(bps));
        }
        if (paused > 0) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(paused).append(' ').append(PatchLabPrefs.tr("en pausa"));
        }
        if (completed > 0) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(completed).append(' ').append(PatchLabPrefs.tr(completed == 1 ? "completada" : "completadas"));
        }
        if (sb.length() == 0) {
            sb.append(PatchLabPrefs.downloadsSpeedModeLabel(PatchLabPrefs.getDownloadsParallelThreads()))
                    .append(" · ").append(FOLDER_RELATIVE_PATH);
        }
        return sb.toString();
    }

    public static void pauseDownload(String taskId) {
        DownloadTask t = findTask(taskId);
        if (t == null) return;
        if (t.state == STATE_DOWNLOADING || t.state == STATE_QUEUED) {
            t.paused.set(true);
            t.state = STATE_PAUSED;
            t.pauseTransferTiming();
            updatePausedNotification(t);
            notifyPanelNow();
            Log.i(TAG, "Paused download id=" + t.id + " done=" + t.getDownloadedBytes() + "/" + t.totalBytes);
        }
    }

    public static void resumeDownload(String taskId) {
        final DownloadTask t = findTask(taskId);
        if (t == null) return;
        if (t.state != STATE_PAUSED) return;
        if (t.session == null) {
            retryDownload(taskId);
            return;
        }
        t.paused.set(false);
        t.cancelled.set(false);
        t.errorMessage = null;
        t.parallelThreads = PatchLabPrefs.getDownloadsParallelThreads();
        t.state = STATE_QUEUED;
        notifyPanelNow();
        submitTaskExecution(t);
        Log.i(TAG, "Resumed download id=" + t.id + " from " + t.getDownloadedBytes() + "/" + t.totalBytes);
    }

    public static void cancelDownload(String taskId) {
        DownloadTask t = findTask(taskId);
        if (t == null) return;
        if (t.state == STATE_COMPLETED) return;
        t.cancelled.set(true);
        t.paused.set(false);
        t.state = STATE_CANCELLED;
        t.pauseTransferTiming();
        if (!t.running.get() && t.session != null) {
            t.session.deleteTempFiles();
            t.session = null;
        }
        t.finishedAtMs = System.currentTimeMillis();
        cancelNotification(t.notifId);
        persistHistoryAsync();
        notifyPanelNow();
        Log.i(TAG, "Cancelled download id=" + t.id);
    }

    public static void retryDownload(final String taskId) {
        final DownloadTask old = findTask(taskId);
        if (old == null) return;
        if (old.isActive()) return;

        // If live session is still attached with valid option, reuse it cleanly from scratch
        if (old.session != null && old.session.option != null) {
            DownloadOption opt = old.session.option;
            ClientProfile cli = old.session.videoState != null ? old.session.videoState.client : CLIENTS[0];
            old.session.deleteTempFiles();
            old.session = null;
            TASKS.remove(old);
            enqueueDownload(opt, old.title, old.videoId, cli);
            return;
        }

        // Restored from history: re-fetch player JSON for videoId and pick closest matching option
        old.state = STATE_QUEUED;
        old.errorMessage = null;
        old.downloadedBytes.set(0L);
        old.speedBytesPerSec = 0L;
        old.etaSeconds = -1L;
        notifyPanelNow();

        FETCH_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    CachedPlayer fresh = fetchPlayerResponse(old.videoId, true);
                    if (fresh == null || fresh.json == null) {
                        throw new IOException("Could not load video metadata");
                    }
                    List<DownloadOption> opts = buildOptions(fresh.json);
                    DownloadOption picked = pickMatchingOption(opts, old.kind, old.height, old.outExtension);
                    if (picked == null) {
                        throw new IOException("No downloadable stream found");
                    }
                    TASKS.remove(old);
                    enqueueDownload(picked, old.title, old.videoId, fresh.client);
                } catch (Throwable t) {
                    old.state = STATE_FAILED;
                    old.errorMessage = t.getMessage() != null ? t.getMessage() : "Error";
                    old.finishedAtMs = System.currentTimeMillis();
                    persistHistoryAsync();
                    notifyPanelNow();
                }
            }
        });
    }

    public static void removeTask(String taskId, boolean deleteFile) {
        DownloadTask t = findTask(taskId);
        if (t == null) return;
        if (t.isActive()) {
            cancelDownload(taskId);
        }
        if (t.session != null) {
            t.session.deleteTempFiles();
            t.session = null;
        }
        if (deleteFile) {
            deletePublishedMedia(t);
        }
        TASKS.remove(t);
        persistHistoryAsync();
        notifyPanelNow();
    }

    public static void clearFinishedHistory() {
        ensureHistoryLoaded();
        List<DownloadTask> toRemove = new ArrayList<DownloadTask>();
        for (DownloadTask t : TASKS) {
            if (t.state == STATE_COMPLETED || t.state == STATE_FAILED || t.state == STATE_CANCELLED) {
                toRemove.add(t);
            }
        }
        if (!toRemove.isEmpty()) {
            TASKS.removeAll(toRemove);
            persistHistoryAsync();
            notifyPanelNow();
        }
    }

    private static DownloadTask findTask(String id) {
        if (id == null) return null;
        ensureHistoryLoaded();
        for (DownloadTask t : TASKS) {
            if (id.equals(t.id)) return t;
        }
        return null;
    }

    private static void deletePublishedMedia(DownloadTask t) {
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx != null && t.contentUri != null && !t.contentUri.isEmpty()) {
                ctx.getContentResolver().delete(Uri.parse(t.contentUri), null, null);
            }
        } catch (Throwable ignored) {}
        try {
            if (t.filePath != null && !t.filePath.isEmpty()) {
                deleteQuietly(new File(t.filePath));
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Shows the PatchLab quality sheet for a video.
     *
     * @return true when handled by PatchLab (caller skips native YouTube download flow),
     *         false when disabled or no live Activity is available (native flow runs).
     */
    public static boolean show(final Activity activity, final String videoId) {
        Log.i(TAG, "show(activity=" + (activity != null) + ", videoId=" + videoId
                + ") enabled=" + PatchLabPrefs.isDownloadsEnabled());
        if (!PatchLabPrefs.isDownloadsEnabled()) return false;
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        if (videoId == null || videoId.trim().isEmpty()) {
            toast(PatchLabPrefs.tr("Abre un video para descargar"));
            return true;
        }
        final String vid = videoId.trim();

        final Dialog[] loadingHolder = new Dialog[1];
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    loadingHolder[0] = showLoadingDialog(activity);
                }
            }
        });

        FETCH_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                CachedPlayer result = null;
                try {
                    result = fetchPlayerResponse(vid, false);
                } catch (Throwable t) {
                    Log.w(TAG, "fetch failed for " + vid + ": " + t.getMessage());
                }
                final CachedPlayer finalRes = result;
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        dismissQuietly(loadingHolder[0]);
                        try {
                            if (activity.isFinishing() || activity.isDestroyed()) return;
                            if (finalRes == null || finalRes.json == null) {
                                toast(PatchLabPrefs.tr("No se pudo obtener el video. Revisa tu conexión."));
                                return;
                            }
                            JSONObject sd = finalRes.json.optJSONObject("streamingData");
                            int fLen = (sd != null && sd.optJSONArray("formats") != null)
                                    ? sd.optJSONArray("formats").length() : 0;
                            int aLen = (sd != null && sd.optJSONArray("adaptiveFormats") != null)
                                    ? sd.optJSONArray("adaptiveFormats").length() : 0;
                            Log.i(TAG, "fetchPlayerResponse(" + vid + ") via " + finalRes.client.id
                                    + " -> formats=" + fLen + "+" + aLen);
                            showQualitySheet(activity, vid, finalRes);
                        } catch (Throwable t) {
                            Log.w(TAG, "show failed: " + t.getMessage());
                            toast(PatchLabPrefs.tr("No se pudo obtener el video. Revisa tu conexión."));
                        }
                    }
                });
            }
        });
        return true;
    }

    /** Downloads the video currently being watched, if any. */
    public static boolean showForCurrentVideo(Activity activity) {
        String vid = AdvancedPlayerController.getActiveVideoId();
        if (vid == null || vid.isEmpty()) {
            toast(PatchLabPrefs.tr("No hay ningún video en reproducción"));
            return false;
        }
        return show(activity, vid);
    }

    /**
     * Called from YouTube's Command router (`ResolveCommandFingerprint`).
     * Intercepts `OfflineDownloadActionCommand` (382320942) and `OfflineUpsellCommand` (133724106).
     */
    public static boolean maybeInterceptCommand(byte[] protoBytes) {
        if (protoBytes == null || protoBytes.length < 6) return false;
        if (!PatchLabPrefs.isDownloadsEnabled()) return false;
        try {
            String videoId = extractDownloadVideoIdFromCommand(protoBytes);
            if (videoId == null || videoId.isEmpty()) return false;
            Activity act = AdvancedPlayerController.getActiveActivity();
            if (act == null || act.isFinishing() || act.isDestroyed()) return false;
            Log.i(TAG, "Intercepted Download command for videoId=" + videoId);
            return show(act, videoId);
        } catch (Throwable t) {
            Log.w(TAG, "maybeInterceptCommand error: " + t.getMessage());
            return false;
        }
    }

    private static String extractDownloadVideoIdFromCommand(byte[] buf) {
        int pos = 0;
        final int end = buf.length;
        while (pos < end) {
            long tag = readVarint(buf, pos, end);
            if (tag < 0) return null;
            pos = advanceVarint(buf, pos, end);
            if (pos < 0) return null;
            long fieldNum = tag >>> 3;
            int wireType = (int) (tag & 7L);
            if (wireType == 0) {
                pos = advanceVarint(buf, pos, end);
                if (pos < 0) return null;
            } else if (wireType == 1) {
                pos += 8;
            } else if (wireType == 5) {
                pos += 4;
            } else if (wireType == 2) {
                long lenL = readVarint(buf, pos, end);
                if (lenL < 0) return null;
                pos = advanceVarint(buf, pos, end);
                if (pos < 0) return null;
                if (lenL > (long) (end - pos)) return null;
                int len = (int) lenL;
                if (fieldNum == PROTO_FIELD_OFFLINE_DOWNLOAD_ACTION
                        || fieldNum == PROTO_FIELD_OFFLINE_UPSELL_ENDPOINT) {
                    String vid = extractVideoIdFromSubMessage(buf, pos, pos + len);
                    if (vid != null && !vid.isEmpty()) return vid;
                }
                pos += len;
            } else {
                return null;
            }
        }
        return null;
    }

    private static String extractVideoIdFromSubMessage(byte[] buf, int start, int end) {
        int pos = start;
        String videoId = null;
        while (pos < end) {
            long tag = readVarint(buf, pos, end);
            if (tag < 0) return null;
            pos = advanceVarint(buf, pos, end);
            if (pos < 0) return null;
            long fieldNum = tag >>> 3;
            int wireType = (int) (tag & 7L);
            if (wireType == 0) {
                pos = advanceVarint(buf, pos, end);
                if (pos < 0) return null;
            } else if (wireType == 1) {
                pos += 8;
            } else if (wireType == 5) {
                pos += 4;
            } else if (wireType == 2) {
                long lenL = readVarint(buf, pos, end);
                if (lenL < 0) return null;
                pos = advanceVarint(buf, pos, end);
                if (pos < 0) return null;
                if (lenL > (long) (end - pos)) return null;
                int len = (int) lenL;
                if (fieldNum == 1 && len > 0 && len <= 64) {
                    videoId = new String(buf, pos, len, StandardCharsets.UTF_8).trim();
                } else if (fieldNum == 2 && len > 0) {
                    return null;
                }
                pos += len;
            } else {
                return null;
            }
        }
        return videoId;
    }

    private static long readVarint(byte[] buf, int pos, int end) {
        long result = 0L;
        int shift = 0;
        while (pos < end && shift < 64) {
            int b = buf[pos++] & 0xFF;
            result |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return result;
            shift += 7;
        }
        return -1L;
    }

    private static int advanceVarint(byte[] buf, int pos, int end) {
        int steps = 0;
        while (pos < end && steps < 10) {
            if ((buf[pos++] & 0x80) == 0) return pos;
            steps++;
        }
        return -1;
    }

    // ---- Player response fetching ----

    private static CachedPlayer fetchPlayerResponse(String videoId, boolean bypassCache) {
        return fetchPlayerResponseExcluding(videoId, bypassCache, null);
    }

    private static CachedPlayer fetchPlayerResponseExcluding(String videoId, boolean bypassCache,
                                                             Set<String> excludeClientIds) {
        if (!bypassCache && (excludeClientIds == null || excludeClientIds.isEmpty())) {
            CachedPlayer cached = RESPONSE_CACHE.get(videoId);
            if (cached != null
                    && (SystemClock.elapsedRealtime() - cached.fetchedAtElapsedMs) < CACHE_TTL_MS) {
                return cached;
            }
        }

        String hl = "en";
        String gl = "US";
        try {
            Locale loc = Locale.getDefault();
            if (loc != null) {
                if (loc.getLanguage() != null && !loc.getLanguage().isEmpty()) hl = loc.getLanguage();
                if (loc.getCountry() != null && !loc.getCountry().isEmpty()) gl = loc.getCountry();
            }
        } catch (Throwable ignored) {}

        for (ClientProfile client : CLIENTS) {
            if (excludeClientIds != null && excludeClientIds.contains(client.id)) {
                continue;
            }
            CachedPlayer entry = fetchPlayerResponseForClient(videoId, client, hl, gl);
            if (entry != null) {
                RESPONSE_CACHE.put(videoId, entry);
                return entry;
            }
        }
        return null;
    }

    private static CachedPlayer fetchPlayerResponseForClient(String videoId, ClientProfile client,
                                                             String hl, String gl) {
        try {
            int maxAttempts = "VISIONOS".equals(client.clientName) ? 2 : 1;
            for (int attempt = 0; attempt < maxAttempts; attempt++) {
                JSONObject response = requestPlayerResponse(videoId, client, hl, gl);
                if (response != null) {
                    return new CachedPlayer(response, client, SystemClock.elapsedRealtime());
                }
                VISITOR_CACHE.remove(client.id);
            }
        } catch (Throwable t) {
            Log.w(TAG, "client " + client.id + " failed: " + t.getMessage());
        }
        return null;
    }

    private static JSONObject buildClientJson(ClientProfile client, String hl, String gl, String visitorData)
            throws Exception {
        JSONObject c = new JSONObject();
        c.put("clientName", client.clientName);
        c.put("clientVersion", client.clientVersion);
        c.put("deviceMake", client.deviceMake);
        c.put("deviceModel", client.deviceModel);
        c.put("osName", client.osName);
        c.put("osVersion", client.osVersion);
        if (client.androidSdkVersion > 0) {
            c.put("androidSdkVersion", client.androidSdkVersion);
        }
        c.put("hl", hl);
        c.put("gl", gl);
        if (visitorData != null && !visitorData.isEmpty()) {
            c.put("visitorData", visitorData);
        }
        return c;
    }

    private static String ensureVisitorId(ClientProfile client, String hl, String gl) {
        String cached = VISITOR_CACHE.get(client.id);
        if (cached != null && !cached.isEmpty()) return cached;
        HttpURLConnection conn = null;
        try {
            JSONObject context = new JSONObject();
            context.put("client", buildClientJson(client, hl, gl, null));
            JSONObject body = new JSONObject();
            body.put("context", context);

            conn = PatchLabHttp.openConnection(new URL(VISITOR_ENDPOINT));
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("User-Agent", client.userAgent);
            conn.setRequestProperty("X-Youtube-Client-Name", client.headerClientId);
            conn.setRequestProperty("X-Youtube-Client-Version", client.clientVersion);

            byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(payload.length);
            OutputStream os = conn.getOutputStream();
            os.write(payload);
            os.flush();
            os.close();

            if (conn.getResponseCode() == 200) {
                String txt = readAllUtf8(conn);
                JSONObject j = new JSONObject(txt);
                JSONObject rc = j.optJSONObject("responseContext");
                String vd = rc != null ? rc.optString("visitorData", "") : "";
                if (!vd.isEmpty()) {
                    VISITOR_CACHE.put(client.id, vd);
                    return vd;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "visitor_id fetch failed for " + client.id + ": " + t.getMessage());
        } finally {
            disconnectQuietly(conn);
        }
        return null;
    }

    private static JSONObject requestPlayerResponse(String videoId, ClientProfile client, String hl, String gl)
            throws Exception {
        String visitor = ensureVisitorId(client, hl, gl);

        JSONObject context = new JSONObject();
        context.put("client", buildClientJson(client, hl, gl, visitor));
        JSONObject body = new JSONObject();
        body.put("context", context);
        body.put("videoId", videoId);
        body.put("contentCheckOk", true);
        body.put("racyCheckOk", true);

        HttpURLConnection conn = PatchLabHttp.openConnection(new URL(PLAYER_ENDPOINT));
        try {
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("User-Agent", client.userAgent);
            conn.setRequestProperty("X-Youtube-Client-Name", client.headerClientId);
            conn.setRequestProperty("X-Youtube-Client-Version", client.clientVersion);
            if (visitor != null && !visitor.isEmpty()) {
                conn.setRequestProperty("X-Goog-Visitor-Id", visitor);
            }

            byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(payload.length);
            OutputStream os = conn.getOutputStream();
            os.write(payload);
            os.flush();
            os.close();

            int code = conn.getResponseCode();
            if (code != 200) return null;
            String rawText = readAllUtf8(conn);
            if (rawText.contains("pcm2=yes")) {
                Log.w(TAG, client.id + " returned pcm2=yes A/B flag, rotating visitor");
                return null;
            }
            JSONObject response = new JSONObject(rawText);
            JSONObject status = response.optJSONObject("playabilityStatus");
            String state = status != null ? status.optString("status", "") : "";
            if (!"OK".equals(state) && !"PLAYABLE".equals(state)) {
                Log.w(TAG, client.id + " playability=" + state);
                return null;
            }
            JSONObject sd = response.optJSONObject("streamingData");
            if (sd == null) return null;
            JSONArray adaptive = sd.optJSONArray("adaptiveFormats");
            JSONArray formats = sd.optJSONArray("formats");
            if ((adaptive == null || adaptive.length() == 0)
                    && (formats == null || formats.length() == 0)) {
                return null;
            }
            return response;
        } finally {
            disconnectQuietly(conn);
        }
    }

    private static String readAllUtf8(HttpURLConnection conn) throws IOException {
        InputStream raw = conn.getInputStream();
        String enc = conn.getContentEncoding();
        InputStream is = (enc != null && enc.toLowerCase(Locale.US).contains("gzip"))
                ? new GZIPInputStream(raw) : raw;
        ByteArrayOutputStream baos = new ByteArrayOutputStream(16384);
        byte[] buf = new byte[16384];
        int n;
        try {
            while ((n = is.read(buf)) > 0) {
                baos.write(buf, 0, n);
            }
        } finally {
            try { is.close(); } catch (Throwable ignored) {}
        }
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }

    // ---- Stream model & option building ----

    private static final class StreamInfo {
        final String itag;
        final String url;
        final String mimeType;
        final String baseMime;
        final String codec;
        final int height;
        final int fps;
        final long bitrate;
        final long sizeBytes;
        final boolean isAudio;
        final boolean isDrc;
        final boolean isDefaultAudio;
        final String qualityLabel;

        StreamInfo(String itag, String url, String mimeType, String baseMime, String codec,
                   int height, int fps, long bitrate, long sizeBytes,
                   boolean isAudio, boolean isDrc, boolean isDefaultAudio, String qualityLabel) {
            this.itag = itag;
            this.url = url;
            this.mimeType = mimeType;
            this.baseMime = baseMime;
            this.codec = codec;
            this.height = height;
            this.fps = fps;
            this.bitrate = bitrate;
            this.sizeBytes = sizeBytes;
            this.isAudio = isAudio;
            this.isDrc = isDrc;
            this.isDefaultAudio = isDefaultAudio;
            this.qualityLabel = qualityLabel;
        }
    }

    private static final class DownloadOption {
        final int kind; // 0 = muxed video+audio, 1 = audio only, 2 = video only
        final String title;
        final String subtitle;
        final StreamInfo primary;
        final StreamInfo pairedAudio;
        final String outExtension;
        final String outMime;
        final int height;
        final long totalSizeBytes;

        DownloadOption(int kind, String title, String subtitle, StreamInfo primary,
                       StreamInfo pairedAudio, String outExtension, String outMime,
                       int height, long totalSizeBytes) {
            this.kind = kind;
            this.title = title;
            this.subtitle = subtitle;
            this.primary = primary;
            this.pairedAudio = pairedAudio;
            this.outExtension = outExtension;
            this.outMime = outMime;
            this.height = height;
            this.totalSizeBytes = totalSizeBytes;
        }
    }

    private static List<StreamInfo> parseAdaptiveStreams(JSONObject response) {
        List<StreamInfo> list = new ArrayList<StreamInfo>();
        JSONObject sd = response.optJSONObject("streamingData");
        if (sd == null) return list;
        JSONArray arr = sd.optJSONArray("adaptiveFormats");
        if (arr == null) return list;

        for (int i = 0; i < arr.length(); i++) {
            JSONObject f = arr.optJSONObject(i);
            if (f == null) continue;
            if (f.has("drmFamilies")) continue;
            String url = extractStreamUrl(f);
            if (url.isEmpty()) continue;
            String mime = f.optString("mimeType", "");
            boolean isVideo = mime.startsWith("video/");
            boolean isAudio = mime.startsWith("audio/");
            if (!isVideo && !isAudio) continue;

            String baseMime = stripMimeParams(mime);
            String codec = codecOf(mime);
            int height = f.optInt("height", 0);
            String ql = f.optString("qualityLabel", "");
            if (height <= 0 && !ql.isEmpty()) height = parseHeightFromLabel(ql);
            int fps = f.optInt("fps", 0);
            long bitrate = f.optLong("averageBitrate", f.optLong("bitrate", 0L));
            long size = parseLong(f.optString("contentLength", ""), 0L);
            boolean isDrc = f.optBoolean("isDrc", false);
            JSONObject audioTrack = f.optJSONObject("audioTrack");
            boolean isDefaultAudio = (audioTrack == null)
                    || audioTrack.optBoolean("audioIsDefault", true);

            list.add(new StreamInfo(
                    f.optString("itag", ""), url, mime, baseMime, codec,
                    height, fps, bitrate, size, isAudio, isDrc, isDefaultAudio, ql));
        }
        return list;
    }

    private static List<DownloadOption> buildOptions(JSONObject response) {
        List<StreamInfo> adaptive = parseAdaptiveStreams(response);
        List<StreamInfo> mp4Audio = new ArrayList<StreamInfo>();
        List<StreamInfo> webmAudio = new ArrayList<StreamInfo>();
        List<StreamInfo> videoStreams = new ArrayList<StreamInfo>();

        for (StreamInfo s : adaptive) {
            if (s.isAudio) {
                if ("audio/mp4".equals(s.baseMime)) mp4Audio.add(s);
                else if ("audio/webm".equals(s.baseMime)) webmAudio.add(s);
            } else {
                videoStreams.add(s);
            }
        }

        StreamInfo bestMp4Audio = pickBestAudio(mp4Audio);
        StreamInfo bestWebmAudio = pickBestAudio(webmAudio);

        Collections.sort(videoStreams, new Comparator<StreamInfo>() {
            @Override
            public int compare(StreamInfo a, StreamInfo b) {
                if (b.height != a.height) return Integer.compare(b.height, a.height);
                int ca = codecPriority(a.codec);
                int cb = codecPriority(b.codec);
                if (cb != ca) return Integer.compare(cb, ca);
                return Integer.compare(b.fps, a.fps);
            }
        });

        List<DownloadOption> options = new ArrayList<DownloadOption>();

        Map<Integer, StreamInfo> bestByHeight = new LinkedHashMap<Integer, StreamInfo>();
        for (StreamInfo v : videoStreams) {
            if (v.height < 144) continue;
            boolean isMp4Compat = "video/mp4".equals(v.baseMime) && bestMp4Audio != null;
            boolean isWebmCompat = "video/webm".equals(v.baseMime) && bestWebmAudio != null;
            if (!isMp4Compat && !isWebmCompat) continue;

            StreamInfo existing = bestByHeight.get(v.height);
            if (existing == null || codecPriority(v.codec) > codecPriority(existing.codec)) {
                bestByHeight.put(v.height, v);
            }
        }

        int videoCount = 0;
        for (StreamInfo v : bestByHeight.values()) {
            if (videoCount >= 6) break;
            boolean isMp4 = "video/mp4".equals(v.baseMime) && bestMp4Audio != null;
            StreamInfo aud = isMp4 ? bestMp4Audio : bestWebmAudio;
            String ext = isMp4 ? ".mp4" : ".webm";
            String outMime = isMp4 ? "video/mp4" : "video/webm";
            String container = isMp4 ? "MP4" : "WebM";
            String qLabel = !v.qualityLabel.isEmpty() ? v.qualityLabel : (v.height + "p");
            long totalBytes = (v.sizeBytes > 0 && aud.sizeBytes > 0)
                    ? (v.sizeBytes + aud.sizeBytes)
                    : Math.max(v.sizeBytes, aud.sizeBytes);

            StringBuilder sub = new StringBuilder();
            sub.append(container);
            if (!v.codec.isEmpty()) sub.append(" · ").append(v.codec).append("+").append(aud.codec);
            if (totalBytes > 0) sub.append(" · ").append(formatSize(totalBytes));
            sub.append(" · ").append(PatchLabPrefs.tr("video y audio"));

            options.add(new DownloadOption(
                    0, "Video " + qLabel, sub.toString(),
                    v, aud, ext, outMime, v.height, totalBytes));
            videoCount++;
        }

        if (bestMp4Audio != null) {
            options.add(makeAudioOption(bestMp4Audio, ".m4a", "audio/mp4", "M4A"));
        }
        if (bestWebmAudio != null) {
            options.add(makeAudioOption(bestWebmAudio, ".webm", "audio/webm", "WebM"));
        }

        if (options.isEmpty()) {
            for (int i = 0; i < Math.min(4, videoStreams.size()); i++) {
                StreamInfo v = videoStreams.get(i);
                boolean isMp4 = "video/mp4".equals(v.baseMime);
                String qLabel = !v.qualityLabel.isEmpty() ? v.qualityLabel : (v.height + "p");
                StringBuilder sub = new StringBuilder(isMp4 ? "MP4" : "WebM");
                if (!v.codec.isEmpty()) sub.append(" · ").append(v.codec);
                if (v.sizeBytes > 0) sub.append(" · ").append(formatSize(v.sizeBytes));
                options.add(new DownloadOption(
                        2, "Solo video " + qLabel, sub.toString(),
                        v, null, isMp4 ? ".mp4" : ".webm", v.baseMime, v.height, v.sizeBytes));
            }
        }

        return options;
    }

    private static DownloadOption pickMatchingOption(List<DownloadOption> options, int kind,
                                                     int height, String ext) {
        if (options == null || options.isEmpty()) return null;
        DownloadOption best = null;
        int bestDiff = Integer.MAX_VALUE;
        for (DownloadOption o : options) {
            if (o.kind != kind) continue;
            if (kind == 1) {
                if (ext != null && ext.equals(o.outExtension)) return o;
                if (best == null) best = o;
            } else {
                int diff = Math.abs(o.height - height);
                if (best == null || diff < bestDiff) {
                    best = o;
                    bestDiff = diff;
                }
            }
        }
        return best != null ? best : options.get(0);
    }

    private static DownloadOption makeAudioOption(StreamInfo a, String ext, String outMime, String container) {
        long kbps = a.bitrate > 0 ? Math.round(a.bitrate / 1000.0) : 0L;
        String title = PatchLabPrefs.tr("Audio") + " (" + container + ")"
                + (kbps > 0 ? (" · " + kbps + " kbps") : "");
        StringBuilder sub = new StringBuilder();
        sub.append(container);
        if (!a.codec.isEmpty()) sub.append(" · ").append(a.codec);
        if (a.sizeBytes > 0) sub.append(" · ").append(formatSize(a.sizeBytes));
        return new DownloadOption(1, title, sub.toString(), a, null, ext, outMime, 0, a.sizeBytes);
    }

    private static StreamInfo pickBestAudio(List<StreamInfo> list) {
        if (list.isEmpty()) return null;
        StreamInfo best = null;
        for (StreamInfo s : list) {
            if (best == null) { best = s; continue; }
            if (s.isDefaultAudio != best.isDefaultAudio) {
                if (s.isDefaultAudio) best = s;
                continue;
            }
            if (s.isDrc != best.isDrc) {
                if (!s.isDrc) best = s;
                continue;
            }
            if (s.bitrate > best.bitrate) best = s;
        }
        return best;
    }

    private static int codecPriority(String codec) {
        if ("H.264".equals(codec)) return 3;
        if ("VP9".equals(codec)) return 2;
        if ("AV1".equals(codec)) return 1;
        return 0;
    }

    private static String extractStreamUrl(JSONObject f) {
        String url = f.optString("url", "");
        if (!url.isEmpty()) return url;
        String cipher = f.optString("signatureCipher", f.optString("cipher", ""));
        if (cipher.isEmpty()) return "";
        if (cipher.contains("&s=") || cipher.startsWith("s=")) return "";
        int idx = cipher.indexOf("url=");
        if (idx < 0) return "";
        String rest = cipher.substring(idx + 4);
        int amp = rest.indexOf('&');
        String raw = amp >= 0 ? rest.substring(0, amp) : rest;
        try {
            return URLDecoder.decode(raw, "UTF-8");
        } catch (Throwable t) {
            return raw;
        }
    }

    private static String stripMimeParams(String mime) {
        if (mime == null) return "application/octet-stream";
        int semi = mime.indexOf(';');
        return (semi >= 0 ? mime.substring(0, semi) : mime).trim().toLowerCase(Locale.US);
    }

    private static String codecOf(String mime) {
        if (mime == null) return "";
        int idx = mime.indexOf("codecs=");
        if (idx < 0) return "";
        String rest = mime.substring(idx + 7).trim();
        if (rest.startsWith("\"")) {
            rest = rest.substring(1);
            int endQuote = rest.indexOf('"');
            if (endQuote >= 0) rest = rest.substring(0, endQuote);
        }
        int comma = rest.indexOf(',');
        if (comma >= 0) rest = rest.substring(0, comma);
        rest = rest.trim().toLowerCase(Locale.US);
        if (rest.startsWith("avc1") || rest.startsWith("avc3")) return "H.264";
        if (rest.startsWith("vp9") || rest.startsWith("vp09")) return "VP9";
        if (rest.startsWith("vp8")) return "VP8";
        if (rest.startsWith("av01")) return "AV1";
        if (rest.startsWith("mp4a")) return "AAC";
        if (rest.startsWith("opus")) return "Opus";
        if (rest.isEmpty()) return "";
        return rest.split("[.,]")[0].toUpperCase(Locale.US);
    }

    private static int parseHeightFromLabel(String qualityLabel) {
        if (qualityLabel == null) return 0;
        Matcher m = HEIGHT_PATTERN.matcher(qualityLabel);
        if (m.find()) {
            try { return Integer.parseInt(m.group(1)); } catch (Throwable ignored) {}
        }
        return 0;
    }

    private static long parseLong(String s, long def) {
        if (s == null || s.isEmpty()) return def;
        try { return Long.parseLong(s.trim()); } catch (Throwable t) { return def; }
    }

    public static String formatSize(long bytes) {
        if (bytes < 0L) bytes = 0L;
        if (bytes >= 1024L * 1024L * 1024L) {
            return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        }
        if (bytes >= 1024L * 1024L) {
            return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
        }
        return String.format(Locale.US, "%.0f KB", bytes / 1024.0);
    }

    public static String formatSpeed(long bytesPerSec) {
        if (bytesPerSec <= 0L) return "0 KB/s";
        if (bytesPerSec >= 1024L * 1024L) {
            return String.format(Locale.US, "%.1f MB/s", bytesPerSec / (1024.0 * 1024.0));
        }
        return String.format(Locale.US, "%.0f KB/s", bytesPerSec / 1024.0);
    }

    public static String formatEta(long seconds) {
        if (seconds < 0L) return "—";
        if (seconds < 60L) return "~" + seconds + "s";
        long mins = seconds / 60L;
        long rem = seconds % 60L;
        if (mins < 60L) return String.format(Locale.US, "~%dm %02ds", mins, rem);
        long hrs = mins / 60L;
        long remM = mins % 60L;
        return String.format(Locale.US, "~%dh %02dm", hrs, remM);
    }

    // ---- Native PatchLab Quality Sheet UI ----

    private static Dialog showLoadingDialog(Activity activity) {
        try {
            boolean dark = isDarkTheme(activity);
            int bg = dark ? (PatchLabPrefs.isAmoledTheme() ? 0xFF0A0A0A : 0xFF1D1D1D) : 0xFFFFFFFF;
            int fg = dark ? 0xFFF1F1F1 : 0xFF1F1F1F;

            Dialog dlg = new Dialog(activity);
            dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.HORIZONTAL);
            box.setGravity(Gravity.CENTER_VERTICAL);
            int pad = dp(activity, 20);
            box.setPadding(pad, pad, pad, pad);
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(bg);
            gd.setCornerRadius(dp(activity, 16));
            box.setBackground(gd);

            ProgressBar pb = new ProgressBar(activity);
            LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(dp(activity, 28), dp(activity, 28));
            pblp.rightMargin = dp(activity, 16);
            box.addView(pb, pblp);

            TextView tv = new TextView(activity);
            tv.setText(PatchLabPrefs.tr("Obteniendo calidades…"));
            tv.setTextColor(fg);
            tv.setTextSize(15f);
            box.addView(tv);

            dlg.setContentView(box);
            if (dlg.getWindow() != null) {
                dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
            dlg.setCancelable(true);
            dlg.show();
            return dlg;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void showQualitySheet(final Activity activity, final String videoId,
                                         final CachedPlayer player) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        final List<DownloadOption> options = buildOptions(player.json);
        if (options.isEmpty()) {
            toast(PatchLabPrefs.tr("Este video no tiene formatos descargables"));
            return;
        }
        JSONObject details = player.json.optJSONObject("videoDetails");
        final String title = details != null ? details.optString("title", "") : "";
        final String author = details != null ? details.optString("author", "") : "";

        final int defaultIdx = preferredIndex(options);
        final boolean dark = isDarkTheme(activity);
        final int surface = dark ? (PatchLabPrefs.isAmoledTheme() ? 0xFF000000 : 0xFF1D1D1D) : 0xFFFFFFFF;
        final int cardBg = dark ? (PatchLabPrefs.isAmoledTheme() ? 0xFF12151C : 0xFF252930) : 0xFFF1F5FB;
        final int textColor = dark ? 0xFFF1F1F1 : 0xFF1F1F1F;
        final int mutedColor = dark ? 0xFFB0B0B0 : 0xFF5F6368;
        final int accent = dark ? PatchLabPrefs.getAccentColor() : 0xFF1A73E8;
        final int lineColor = dark ? 0xFF303030 : 0xFFE0E0E0;

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable rootBg = new GradientDrawable();
        rootBg.setColor(surface);
        rootBg.setCornerRadius(dp(activity, 20));
        rootBg.setStroke(dp(activity, 1), lineColor);
        root.setBackground(rootBg);

        // Header
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(activity, 20), dp(activity, 18), dp(activity, 20), dp(activity, 12));

        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleTv = new TextView(activity);
        titleTv.setText(PatchLabPrefs.tr("Descargar con PatchLab"));
        titleTv.setTextColor(accent);
        titleTv.setTextSize(18f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        titleTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        topRow.addView(titleTv);

        int threads = PatchLabPrefs.getDownloadsParallelThreads();
        TextView speedBadge = new TextView(activity);
        speedBadge.setText(threads + "x");
        speedBadge.setTextColor(accent);
        speedBadge.setTextSize(12f);
        speedBadge.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        speedBadge.setPadding(dp(activity, 9), dp(activity, 3), dp(activity, 9), dp(activity, 3));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(cardBg);
        badgeBg.setCornerRadius(dp(activity, 10));
        badgeBg.setStroke(dp(activity, 1), accent);
        speedBadge.setBackground(badgeBg);
        topRow.addView(speedBadge);
        header.addView(topRow);

        if (!TextUtils.isEmpty(title)) {
            TextView vidTitleTv = new TextView(activity);
            vidTitleTv.setText(title);
            vidTitleTv.setTextColor(textColor);
            vidTitleTv.setTextSize(14f);
            vidTitleTv.setMaxLines(2);
            vidTitleTv.setEllipsize(TextUtils.TruncateAt.END);
            vidTitleTv.setPadding(0, dp(activity, 6), 0, 0);
            header.addView(vidTitleTv);
        }
        TextView authorTv = new TextView(activity);
        String metaLine = (!TextUtils.isEmpty(author) ? (author + " · ") : "")
                + PatchLabPrefs.downloadsSpeedModeLabel(threads) + " · " + FOLDER_RELATIVE_PATH;
        authorTv.setText(metaLine);
        authorTv.setTextColor(mutedColor);
        authorTv.setTextSize(12f);
        authorTv.setPadding(0, dp(activity, 2), 0, 0);
        header.addView(authorTv);
        root.addView(header);

        View topLine = new View(activity);
        topLine.setBackgroundColor(lineColor);
        root.addView(topLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 1)));

        // Scrollable list of quality cards
        ScrollView scroll = new ScrollView(activity);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(activity, 14), dp(activity, 10), dp(activity, 14), dp(activity, 10));

        int lastKind = -1;
        for (int i = 0; i < options.size(); i++) {
            final DownloadOption opt = options.get(i);
            if (opt.kind != lastKind) {
                lastKind = opt.kind;
                TextView sec = new TextView(activity);
                String secLabel = opt.kind == 0 ? PatchLabPrefs.tr("Video con audio")
                        : (opt.kind == 1 ? PatchLabPrefs.tr("Solo audio (música)")
                        : PatchLabPrefs.tr("Solo video"));
                sec.setText(secLabel);
                sec.setTextColor(accent);
                sec.setTextSize(12.5f);
                sec.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                sec.setPadding(dp(activity, 6), dp(activity, i == 0 ? 2 : 12), dp(activity, 6), dp(activity, 6));
                list.addView(sec);
            }

            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(activity, 14), dp(activity, 11), dp(activity, 14), dp(activity, 11));
            GradientDrawable rbg = new GradientDrawable();
            rbg.setColor(cardBg);
            rbg.setCornerRadius(dp(activity, 12));
            if (i == defaultIdx) {
                rbg.setStroke(dp(activity, 1), accent);
            }
            row.setBackground(rbg);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(activity, 8);
            row.setLayoutParams(rlp);

            TextView nameTv = new TextView(activity);
            nameTv.setText((i == defaultIdx ? "★ " : "") + opt.title);
            nameTv.setTextColor(textColor);
            nameTv.setTextSize(15f);
            nameTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            row.addView(nameTv);

            TextView subTv = new TextView(activity);
            subTv.setText(opt.subtitle);
            subTv.setTextColor(mutedColor);
            subTv.setTextSize(12.5f);
            subTv.setPadding(0, dp(activity, 2), 0, 0);
            row.addView(subTv);

            row.setClickable(true);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    startDownloadWithGate(activity, opt, title, videoId, player.client);
                }
            });
            list.addView(row);
        }

        scroll.addView(list);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(scroll, scLp);

        View botLine = new View(activity);
        botLine.setBackgroundColor(lineColor);
        root.addView(botLine, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 1)));

        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 10));

        int activeCount = getActiveCount();
        String mgrLabel = PatchLabPrefs.tr("Panel de descargas")
                + (activeCount > 0 ? (" (" + activeCount + ")") : "");
        TextView mgrBtn = new TextView(activity);
        mgrBtn.setText(mgrLabel);
        mgrBtn.setTextColor(accent);
        mgrBtn.setTextSize(13.5f);
        mgrBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        mgrBtn.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        mgrBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        mgrBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                DownloadManagerPanel.show(activity);
            }
        });
        footer.addView(mgrBtn);

        TextView cancelBtn = new TextView(activity);
        cancelBtn.setText(PatchLabPrefs.tr("Cancelar").toUpperCase(Locale.ROOT));
        cancelBtn.setTextColor(mutedColor);
        cancelBtn.setTextSize(13.5f);
        cancelBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        cancelBtn.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { dialog.dismiss(); }
        });
        footer.addView(cancelBtn);
        root.addView(footer);

        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int screenW = activity.getResources().getDisplayMetrics().widthPixels;
            int screenH = activity.getResources().getDisplayMetrics().heightPixels;
            int dlgW = Math.min(screenW - dp(activity, 28), dp(activity, 460));
            int dlgH = Math.min((int) (screenH * 0.78f), dp(activity, 620));
            dialog.getWindow().setLayout(dlgW, dlgH);
        }
        try {
            dialog.show();
        } catch (Throwable t) {
            Log.w(TAG, "sheet show failed: " + t.getMessage());
        }
    }

    private static int preferredIndex(List<DownloadOption> options) {
        int pref = PatchLabPrefs.getDownloadsDefaultQuality();
        if (pref <= 0) return 0;
        for (int i = 0; i < options.size(); i++) {
            DownloadOption o = options.get(i);
            if (o.kind == 0 && o.height > 0 && o.height <= pref) {
                return i;
            }
        }
        return 0;
    }

    private static void startDownloadWithGate(final Activity activity, final DownloadOption option,
                                              final String title, final String videoId,
                                              final ClientProfile client) {
        if (PatchLabPrefs.isDownloadsWifiOnly() && !isWifiConnected(activity)) {
            new AlertDialog.Builder(activity)
                    .setTitle(PatchLabPrefs.tr("¿Descargar con datos móviles?"))
                    .setMessage(PatchLabPrefs.tr("Las descargas están configuradas para solo Wi-Fi."))
                    .setPositiveButton(PatchLabPrefs.tr("Descargar"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            enqueueDownload(option, title, videoId, client);
                        }
                    })
                    .setNegativeButton(PatchLabPrefs.tr("Cancelar"), null)
                    .show();
            return;
        }
        enqueueDownload(option, title, videoId, client);
    }

    // ---- High-Speed Parallel Download & Native MediaMuxer Execution ----

    private static void enqueueDownload(final DownloadOption option, final String title,
                                        final String videoId, final ClientProfile client) {
        ensureHistoryLoaded();
        Context ctx = PatchLabPrefs.getAppContext();
        if (ctx == null) return;

        long now = System.currentTimeMillis();
        int notifId = NEXT_NOTIF_ID.incrementAndGet();
        int threads = PatchLabPrefs.getDownloadsParallelThreads();

        String safeTitle = !TextUtils.isEmpty(title) ? title : ("video_" + videoId);
        String base = sanitizeFileName(safeTitle);
        String qualityTag = option.kind == 1 ? PatchLabPrefs.tr("Audio")
                : (option.height > 0 ? (option.height + "p") : "");
        String fileName = base + (qualityTag.isEmpty() ? "" : (" [" + qualityTag + "]")) + option.outExtension;

        long totalEst = option.totalSizeBytes;
        if (option.pairedAudio != null) {
            totalEst = Math.max(totalEst, option.primary.sizeBytes + option.pairedAudio.sizeBytes);
        } else {
            totalEst = Math.max(totalEst, option.primary.sizeBytes);
        }

        File tmpDir = new File(ctx.getCacheDir(), "patchlab_dl_tmp");
        if (!tmpDir.exists()) tmpDir.mkdirs();

        String id = "dl_" + now + "_" + (notifId & 0xFFFF);
        StreamResumeState vState = new StreamResumeState(
                option.primary, client, new File(tmpDir, (option.pairedAudio != null ? "v_" : "s_") + id + ".tmp"));
        StreamResumeState aState = option.pairedAudio != null
                ? new StreamResumeState(option.pairedAudio, client, new File(tmpDir, "a_" + id + ".tmp"))
                : null;
        File muxTmp = option.pairedAudio != null
                ? new File(tmpDir, "m_" + id + option.outExtension)
                : null;

        DownloadTask task = new DownloadTask(
                id, notifId, videoId, safeTitle, option.title, option.subtitle,
                option.kind, option.height, option.outExtension, option.outMime,
                fileName, totalEst, threads, now);
        task.session = new DownloadSession(option, vState, aState, muxTmp);

        TASKS.add(0, task);
        trimTaskList();

        toast(PatchLabPrefs.tr("Descargando") + " " + option.title + " (" + threads + "x)…");
        notifyPanelNow();
        submitTaskExecution(task);
    }

    private static void submitTaskExecution(final DownloadTask task) {
        if (!task.running.compareAndSet(false, true)) return;
        ACTIVE_DOWNLOADS.incrementAndGet();
        DOWNLOAD_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    executeTask(task);
                } catch (PausedException pe) {
                    task.state = STATE_PAUSED;
                    task.pauseTransferTiming();
                    updatePausedNotification(task);
                    notifyPanelNow();
                } catch (CancelledException ce) {
                    task.state = STATE_CANCELLED;
                    task.pauseTransferTiming();
                    task.finishedAtMs = System.currentTimeMillis();
                    if (task.session != null) {
                        task.session.deleteTempFiles();
                        task.session = null;
                    }
                    cancelNotification(task.notifId);
                    persistHistoryAsync();
                    notifyPanelNow();
                } catch (Throwable t) {
                    Log.w(TAG, "download failed for " + task.videoId + ": " + t.getMessage(), t);
                    task.state = STATE_FAILED;
                    task.pauseTransferTiming();
                    task.finishedAtMs = System.currentTimeMillis();
                    String msg = t.getMessage();
                    task.errorMessage = !TextUtils.isEmpty(msg) ? msg : "Connection error";
                    if (task.session != null) {
                        task.session.deleteTempFiles();
                        task.session = null;
                    }
                    if (msg != null && msg.startsWith("HTTP ")) {
                        toast(PatchLabPrefs.tr("La descarga falló") + " (" + msg + ").");
                    } else {
                        toast(PatchLabPrefs.tr("La descarga falló. Revisa tu conexión."));
                    }
                    notifyFinished(task.notifId, task.qualityLabel, false, null);
                    persistHistoryAsync();
                    notifyPanelNow();
                } finally {
                    task.running.set(false);
                    ACTIVE_DOWNLOADS.decrementAndGet();
                    notifyPanelNow();
                }
            }
        });
    }

    private static void executeTask(final DownloadTask task) throws Exception {
        Context ctx = PatchLabPrefs.getAppContext();
        if (ctx == null) return;
        final DownloadSession session = task.session;
        if (session == null) throw new IOException("Missing download session");

        checkControlFlags(task);
        recomputeTaskDownloadedBytes(task, session);
        task.state = STATE_DOWNLOADING;
        task.beginTransferTiming();
        updateProgressNotification(task);
        notifyPanelNow();

        int threads = Math.max(1, Math.min(6, task.parallelThreads));

        if (session.audioState != null) {
            // Download Video and Audio tracks CONCURRENTLY!
            Future<Throwable> audioFuture = null;
            if (!session.audioState.finished) {
                final int audioThreads = (threads >= 4 && session.audioState.totalBytes > 6L * 1024L * 1024L) ? 2 : 1;
                audioFuture = AUDIO_EXECUTOR.submit(new Callable<Throwable>() {
                    @Override
                    public Throwable call() {
                        try {
                            downloadStreamParallel(task, session.audioState, audioThreads, session);
                            return null;
                        } catch (Throwable t) {
                            return t;
                        }
                    }
                });
            }

            Throwable videoErr = null;
            if (!session.videoState.finished) {
                try {
                    downloadStreamParallel(task, session.videoState, threads, session);
                } catch (Throwable t) {
                    videoErr = t;
                }
            }

            Throwable audioErr = null;
            if (audioFuture != null) {
                try {
                    audioErr = audioFuture.get();
                } catch (Throwable t) {
                    audioErr = t;
                }
            }

            // Re-throw highest-priority control/error signal
            if (task.cancelled.get()) throw new CancelledException();
            if (task.paused.get()) throw new PausedException();
            if (videoErr != null) {
                if (videoErr instanceof Exception) throw (Exception) videoErr;
                throw new IOException(videoErr);
            }
            if (audioErr != null) {
                if (audioErr instanceof Exception) throw (Exception) audioErr;
                throw new IOException(audioErr);
            }

            long finalBytes = session.videoState.tempFile.length() + session.audioState.tempFile.length();
            task.finalizeTransferTiming(finalBytes);

            checkControlFlags(task);
            task.state = STATE_MUXING;
            updateStatusNotification(task.notifId, PatchLabPrefs.tr("Combinando video y audio…"), task.fileName);
            notifyPanelNow();

            int muxFormat = ".webm".equals(task.outExtension)
                    ? MediaMuxer.OutputFormat.MUXER_OUTPUT_WEBM
                    : MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4;
            muxVideoAndAudio(session.videoState.tempFile, session.audioState.tempFile, session.muxedTempFile, muxFormat);

            PublishResult pub = publishFileToDownloads(ctx, session.muxedTempFile, task.fileName, task.outMime);
            finishTaskSuccess(task, pub, session.muxedTempFile.length());
            session.deleteTempFiles();
            task.session = null;
        } else {
            if (!session.videoState.finished) {
                downloadStreamParallel(task, session.videoState, threads, session);
            }
            checkControlFlags(task);
            long finalBytes = session.videoState.tempFile.length();
            task.finalizeTransferTiming(finalBytes);

            PublishResult pub = publishFileToDownloads(ctx, session.videoState.tempFile, task.fileName, task.outMime);
            finishTaskSuccess(task, pub, finalBytes);
            session.deleteTempFiles();
            task.session = null;
        }
    }

    private static void finishTaskSuccess(DownloadTask task, PublishResult pub, long finalSize) {
        task.contentUri = pub.contentUri;
        task.filePath = pub.filePath;
        if (finalSize > 0L) {
            task.totalBytes = Math.max(task.totalBytes, finalSize);
            task.downloadedBytes.set(task.totalBytes);
        }
        task.state = STATE_COMPLETED;
        task.finishedAtMs = System.currentTimeMillis();
        LAST_COMPLETED_UPTIME_MS.set(SystemClock.uptimeMillis());
        Log.i(TAG, "Published download: " + task.fileName
                + " (" + finalSize + " bytes, threads=" + task.parallelThreads
                + "x, avg=" + formatSpeed(task.avgSpeedBytesPerSec)
                + ", peak=" + formatSpeed(task.peakSpeedBytesPerSec) + ")");
        notifyFinished(task.notifId, task.fileName, true,
                formatSize(finalSize) + " · " + formatSpeed(task.avgSpeedBytesPerSec));
        toast(PatchLabPrefs.tr("Descarga completa") + ": " + task.fileName);
        persistHistoryAsync();
        notifyPanelNow();
    }

    private static void checkControlFlags(DownloadTask task) throws PausedException, CancelledException {
        if (task.cancelled.get()) throw new CancelledException();
        if (task.paused.get()) throw new PausedException();
    }

    /**
     * Multi-connection parallel segmented Range downloader with true Pause/Resume and coordinated
     * HTTP 403/410 URL refresh / client fallback.
     */
    private static void downloadStreamParallel(final DownloadTask task,
                                               final StreamResumeState st,
                                               final int requestedThreads,
                                               final DownloadSession session) throws Exception {
        final int maxRestarts = 3;
        for (int restart = 0; restart < maxRestarts; restart++) {
            checkControlFlags(task);
            try {
                runStreamDownloadPass(task, st, requestedThreads, session);
                st.finished = true;
                return;
            } catch (StreamSwitchedException sse) {
                Log.i(TAG, "Restarting stream pass after client/itag switch for " + task.videoId);
                st.completedChunks = null;
                deleteQuietly(st.tempFile);
                recomputeTaskDownloadedBytes(task, session);
            }
        }
        throw new IOException("Too many stream client switches");
    }

    private static void runStreamDownloadPass(final DownloadTask task,
                                              final StreamResumeState st,
                                              final int requestedThreads,
                                              final DownloadSession session) throws Exception {
        final long chunkSize = requestedThreads > 1 ? PARALLEL_CHUNK_BYTES : SEQUENTIAL_CHUNK_BYTES;
        if (st.chunkSize <= 0L) st.chunkSize = chunkSize;
        final long effChunkSize = st.chunkSize;

        // Fresh download (or chunk 0 not completed yet): probe chunk 0 first to determine exact
        // total length, verify HTTP 206 vs 200 support, and handle immediate 403/410 fallback.
        if (st.completedChunks == null || st.completedChunks.length() == 0 || st.completedChunks.get(0) == 0) {
            long firstEnd = (st.totalBytes > 0L)
                    ? Math.min(st.totalBytes - 1L, effChunkSize - 1L)
                    : (effChunkSize - 1L);

            while (true) {
                checkControlFlags(task);
                int gen = st.urlGeneration.get();
                HttpURLConnection conn = openRangeStream(st.url, st.client.userAgent, 0L, firstEnd);
                int code = conn.getResponseCode();

                if (code == 403 || code == 410) {
                    disconnectQuietly(conn);
                    refreshStreamUrl(task.videoId, st, gen, false);
                    firstEnd = (st.totalBytes > 0L)
                            ? Math.min(st.totalBytes - 1L, effChunkSize - 1L)
                            : (effChunkSize - 1L);
                    continue;
                }
                if (code != 200 && code != 206) {
                    disconnectQuietly(conn);
                    throw new IOException("HTTP " + code);
                }

                long crTotal = parseContentRangeTotal(conn.getHeaderField("Content-Range"));
                if (crTotal > 0L) {
                    st.totalBytes = crTotal;
                } else if (code == 200 && conn.getContentLengthLong() > 0L) {
                    st.totalBytes = conn.getContentLengthLong();
                }
                updateTaskTotalEstimate(task, session);

                if (code == 200) {
                    // Server ignored Range and returned entire body: stream sequentially once
                    streamFullHttp200Body(task, conn, st.tempFile);
                    AtomicIntegerArray single = new AtomicIntegerArray(1);
                    single.set(0, 1);
                    st.completedChunks = single;
                    if (st.tempFile.length() <= 0L) {
                        throw new IOException("Empty downloaded stream for itag=" + st.itag);
                    }
                    return;
                }

                // HTTP 206 Partial Content!
                if (st.totalBytes <= 0L) {
                    // Unknown total length: write chunk 0 and continue sequentially
                    writeFirstAndSequentialChunks(task, st, conn, effChunkSize);
                    return;
                }

                int numChunks = (int) ((st.totalBytes + effChunkSize - 1L) / effChunkSize);
                if (st.completedChunks == null || st.completedChunks.length() != numChunks) {
                    st.completedChunks = new AtomicIntegerArray(numChunks);
                }

                RandomAccessFile raf = new RandomAccessFile(st.tempFile, "rw");
                try {
                    if (raf.length() != st.totalBytes) {
                        raf.setLength(st.totalBytes);
                    }
                    FileChannel ch = raf.getChannel();
                    long written = drainInputToChannel(task, conn, ch, 0L);
                    if (written <= 0L) throw new IOException("Empty chunk 0");
                    st.completedChunks.set(0, 1);
                } finally {
                    disconnectQuietly(conn);
                    try { raf.close(); } catch (Throwable ignored) {}
                }
                break;
            }
        }

        // Now download all remaining incomplete chunks in parallel!
        final AtomicIntegerArray done = st.completedChunks;
        final int numChunks = done.length();
        final ConcurrentLinkedQueue<Integer> pending = new ConcurrentLinkedQueue<Integer>();
        for (int i = 0; i < numChunks; i++) {
            if (done.get(i) == 0) pending.add(Integer.valueOf(i));
        }
        if (pending.isEmpty()) {
            if (st.tempFile.length() <= 0L) throw new IOException("Empty file for itag=" + st.itag);
            return;
        }

        final int workerCount = Math.max(1, Math.min(requestedThreads, pending.size()));
        final RandomAccessFile raf = new RandomAccessFile(st.tempFile, "rw");
        try {
            if (st.totalBytes > 0L && raf.length() < st.totalBytes) {
                raf.setLength(st.totalBytes);
            }
            final FileChannel channel = raf.getChannel();
            final AtomicReference<Throwable> firstError = new AtomicReference<Throwable>(null);

            if (workerCount == 1) {
                runChunkWorkerLoop(task, st, effChunkSize, pending, channel, firstError);
            } else {
                List<Future<?>> futures = new ArrayList<Future<?>>(workerCount);
                for (int w = 0; w < workerCount; w++) {
                    futures.add(CHUNK_EXECUTOR.submit(new Runnable() {
                        @Override
                        public void run() {
                            runChunkWorkerLoop(task, st, effChunkSize, pending, channel, firstError);
                        }
                    }));
                }
                for (Future<?> f : futures) {
                    try {
                        f.get();
                    } catch (Throwable t) {
                        firstError.compareAndSet(null, t);
                    }
                }
            }

            Throwable err = firstError.get();
            if (task.cancelled.get()) throw new CancelledException();
            if (task.paused.get()) throw new PausedException();
            if (err != null) {
                if (err instanceof Exception) throw (Exception) err;
                throw new IOException(err);
            }
            channel.force(false);
        } finally {
            try { raf.close(); } catch (Throwable ignored) {}
        }

        if (st.tempFile.length() <= 0L) {
            throw new IOException("Empty downloaded stream for itag=" + st.itag);
        }
    }

    private static void runChunkWorkerLoop(final DownloadTask task,
                                           final StreamResumeState st,
                                           final long chunkSize,
                                           final ConcurrentLinkedQueue<Integer> pending,
                                           final FileChannel channel,
                                           final AtomicReference<Throwable> firstError) {
        byte[] buf = new byte[READ_BUFFER_BYTES];
        while (firstError.get() == null) {
            if (task.cancelled.get() || task.paused.get()) return;
            Integer idxObj = pending.poll();
            if (idxObj == null) return;
            int chunkIdx = idxObj.intValue();
            long start = (long) chunkIdx * chunkSize;
            long end = Math.min(st.totalBytes - 1L, start + chunkSize - 1L);
            if (start > end) {
                st.completedChunks.set(chunkIdx, 1);
                continue;
            }

            boolean ok = false;
            Throwable lastErr = null;
            for (int attempt = 0; attempt < MAX_CHUNK_RETRIES && firstError.get() == null; attempt++) {
                if (task.cancelled.get() || task.paused.get()) return;
                HttpURLConnection conn = null;
                long chunkWritten = 0L;
                try {
                    int gen = st.urlGeneration.get();
                    conn = openRangeStream(st.url, st.client.userAgent, start, end);
                    int code = conn.getResponseCode();

                    if (code == 403 || code == 410) {
                        disconnectQuietly(conn);
                        conn = null;
                        boolean switched = refreshStreamUrl(task.videoId, st, gen, true);
                        if (switched) {
                            firstError.compareAndSet(null, new StreamSwitchedException());
                            return;
                        }
                        continue;
                    }
                    if (code == 416) {
                        disconnectQuietly(conn);
                        conn = null;
                        st.completedChunks.set(chunkIdx, 1);
                        ok = true;
                        break;
                    }
                    if (code != 206) {
                        throw new IOException("HTTP " + code);
                    }

                    InputStream is = conn.getInputStream();
                    long writePos = start;
                    long expectedLen = end - start + 1L;
                    try {
                        int n;
                        while ((n = is.read(buf)) > 0) {
                            if (task.cancelled.get() || task.paused.get()) {
                                if (chunkWritten > 0L) {
                                    task.downloadedBytes.addAndGet(-chunkWritten);
                                }
                                return;
                            }
                            if (firstError.get() != null) return;
                            int toWrite = (int) Math.min(n, Math.max(0L, expectedLen - chunkWritten));
                            if (toWrite > 0) {
                                writeFullyToChannel(channel, buf, toWrite, writePos);
                                writePos += toWrite;
                                chunkWritten += toWrite;
                                task.addDownloadedBytes(toWrite);
                            }
                            if (chunkWritten >= expectedLen) break;
                        }
                    } finally {
                        try { is.close(); } catch (Throwable ignored) {}
                    }

                    if (chunkWritten < expectedLen) {
                        if (chunkWritten > 0L) task.downloadedBytes.addAndGet(-chunkWritten);
                        throw new IOException("Truncated chunk " + chunkIdx + " (" + chunkWritten + "/" + expectedLen + ")");
                    }
                    st.completedChunks.set(chunkIdx, 1);
                    ok = true;
                    break;
                } catch (Throwable t) {
                    lastErr = t;
                    if (chunkWritten > 0L && st.completedChunks.get(chunkIdx) == 0) {
                        task.downloadedBytes.addAndGet(-chunkWritten);
                    }
                    if (t instanceof StreamSwitchedException) {
                        firstError.compareAndSet(null, t);
                        return;
                    }
                    if (attempt + 1 < MAX_CHUNK_RETRIES && !task.cancelled.get() && !task.paused.get()) {
                        try { Thread.sleep(300L * (attempt + 1)); } catch (InterruptedException ie) { return; }
                    }
                } finally {
                    disconnectQuietly(conn);
                }
            }

            if (!ok) {
                firstError.compareAndSet(null, lastErr != null ? lastErr : new IOException("Chunk " + chunkIdx + " failed"));
                return;
            }
        }
    }

    /**
     * Thread-safe URL refresh on HTTP 403/410. Returns true if the stream/client/size switched
     * and requires restarting from byte 0.
     */
    private static boolean refreshStreamUrl(String videoId, StreamResumeState st,
                                            int seenGeneration, boolean hadProgress) throws IOException {
        synchronized (st.refreshLock) {
            if (st.urlGeneration.get() != seenGeneration) {
                // Another chunk worker already refreshed the URL cleanly
                return false;
            }
            RESPONSE_CACHE.remove(videoId);
            CachedPlayer fresh = null;
            if (hadProgress && !st.refreshedSameClient) {
                st.refreshedSameClient = true;
                Log.w(TAG, "stream HTTP 403/410 for itag=" + st.itag + " on " + st.client.id + ", refreshing same client");
                fresh = fetchPlayerResponseForClient(videoId, st.client, "en", "US");
            }
            if (fresh == null) {
                st.failedClientIds.add(st.client.id);
                Log.w(TAG, "stream HTTP 403/410 for itag=" + st.itag + " on " + st.client.id
                        + ", falling back (excluded=" + st.failedClientIds + ")");
                fresh = fetchPlayerResponseExcluding(videoId, true, st.failedClientIds);
            }
            StreamInfo freshStream = fresh != null ? findMatchingStream(fresh.json, st.originalStream) : null;
            if (fresh == null || freshStream == null) {
                throw new IOException("HTTP 403");
            }
            boolean switched = !fresh.client.id.equals(st.client.id)
                    || !freshStream.itag.equals(st.itag)
                    || (st.totalBytes > 0L && freshStream.sizeBytes > 0L && freshStream.sizeBytes != st.totalBytes);
            st.client = fresh.client;
            st.url = freshStream.url;
            st.itag = freshStream.itag;
            if (freshStream.sizeBytes > 0L) st.totalBytes = freshStream.sizeBytes;
            st.urlGeneration.incrementAndGet();
            Log.i(TAG, "Refreshed stream URL via " + st.client.id + " itag=" + st.itag + " switched=" + switched);
            return switched;
        }
    }

    private static void streamFullHttp200Body(DownloadTask task, HttpURLConnection conn, File destFile)
            throws Exception {
        FileOutputStream fos = new FileOutputStream(destFile);
        byte[] buf = new byte[READ_BUFFER_BYTES];
        InputStream is = conn.getInputStream();
        try {
            int n;
            while ((n = is.read(buf)) > 0) {
                checkControlFlags(task);
                fos.write(buf, 0, n);
                task.addDownloadedBytes(n);
            }
            fos.flush();
        } finally {
            try { is.close(); } catch (Throwable ignored) {}
            try { fos.close(); } catch (Throwable ignored) {}
            disconnectQuietly(conn);
        }
    }

    private static void writeFirstAndSequentialChunks(DownloadTask task, StreamResumeState st,
                                                      HttpURLConnection firstConn, long chunkSize) throws Exception {
        FileOutputStream fos = new FileOutputStream(st.tempFile);
        byte[] buf = new byte[READ_BUFFER_BYTES];
        long offset = 0L;
        try {
            InputStream is = firstConn.getInputStream();
            try {
                int n;
                while ((n = is.read(buf)) > 0) {
                    checkControlFlags(task);
                    fos.write(buf, 0, n);
                    offset += n;
                    task.addDownloadedBytes(n);
                }
            } finally {
                try { is.close(); } catch (Throwable ignored) {}
                disconnectQuietly(firstConn);
            }

            while (true) {
                checkControlFlags(task);
                HttpURLConnection c = openRangeStream(st.url, st.client.userAgent, offset, offset + chunkSize - 1L);
                try {
                    int code = c.getResponseCode();
                    if (code == 416) break;
                    if (code != 206 && code != 200) throw new IOException("HTTP " + code);
                    long crTotal = parseContentRangeTotal(c.getHeaderField("Content-Range"));
                    if (crTotal > 0L) st.totalBytes = crTotal;
                    long readThis = 0L;
                    InputStream cis = c.getInputStream();
                    try {
                        int n;
                        while ((n = cis.read(buf)) > 0) {
                            checkControlFlags(task);
                            fos.write(buf, 0, n);
                            offset += n;
                            readThis += n;
                            task.addDownloadedBytes(n);
                        }
                    } finally {
                        try { cis.close(); } catch (Throwable ignored) {}
                    }
                    if (code == 200 || readThis <= 0L || (st.totalBytes > 0L && offset >= st.totalBytes)) break;
                } finally {
                    disconnectQuietly(c);
                }
            }
            fos.flush();
        } finally {
            try { fos.close(); } catch (Throwable ignored) {}
        }
    }

    private static long drainInputToChannel(DownloadTask task, HttpURLConnection conn,
                                            FileChannel ch, long startPos) throws Exception {
        byte[] buf = new byte[READ_BUFFER_BYTES];
        long pos = startPos;
        long totalWritten = 0L;
        InputStream is = conn.getInputStream();
        try {
            int n;
            while ((n = is.read(buf)) > 0) {
                if (task.cancelled.get() || task.paused.get()) {
                    if (totalWritten > 0L) task.downloadedBytes.addAndGet(-totalWritten);
                    checkControlFlags(task);
                }
                writeFullyToChannel(ch, buf, n, pos);
                pos += n;
                totalWritten += n;
                task.addDownloadedBytes(n);
            }
        } finally {
            try { is.close(); } catch (Throwable ignored) {}
        }
        return totalWritten;
    }

    private static void writeFullyToChannel(FileChannel ch, byte[] buf, int len, long pos) throws IOException {
        ByteBuffer bb = ByteBuffer.wrap(buf, 0, len);
        long p = pos;
        while (bb.hasRemaining()) {
            int w = ch.write(bb, p);
            if (w <= 0) throw new IOException("FileChannel zero write");
            p += w;
        }
    }

    private static void updateTaskTotalEstimate(DownloadTask task, DownloadSession session) {
        long tot = 0L;
        if (session.videoState != null && session.videoState.totalBytes > 0L) tot += session.videoState.totalBytes;
        if (session.audioState != null && session.audioState.totalBytes > 0L) tot += session.audioState.totalBytes;
        if (tot > 0L) task.totalBytes = tot;
    }

    private static void recomputeTaskDownloadedBytes(DownloadTask task, DownloadSession session) {
        long done = 0L;
        done += completedBytesOf(session.videoState);
        done += completedBytesOf(session.audioState);
        task.downloadedBytes.set(done);
    }

    private static long completedBytesOf(StreamResumeState st) {
        if (st == null) return 0L;
        if (st.finished) return st.tempFile.length();
        AtomicIntegerArray flags = st.completedChunks;
        if (flags == null || st.chunkSize <= 0L) return 0L;
        long sum = 0L;
        int len = flags.length();
        for (int i = 0; i < len; i++) {
            if (flags.get(i) == 0) continue;
            long start = (long) i * st.chunkSize;
            long end = st.totalBytes > 0L ? Math.min(st.totalBytes, start + st.chunkSize) : (start + st.chunkSize);
            sum += Math.max(0L, end - start);
        }
        return sum;
    }

    private static HttpURLConnection openRangeStream(String url, String userAgent,
                                                     long start, long end) throws Exception {
        HttpURLConnection c = PatchLabHttp.openConnection(new URL(url));
        c.setRequestMethod("GET");
        c.setConnectTimeout(15000);
        c.setReadTimeout(25000);
        c.setRequestProperty("User-Agent", userAgent);
        c.setRequestProperty("Range", "bytes=" + start + "-" + end);
        return c;
    }

    private static long parseContentRangeTotal(String cr) {
        if (cr == null) return -1L;
        int slash = cr.lastIndexOf('/');
        if (slash < 0 || slash + 1 >= cr.length()) return -1L;
        String tail = cr.substring(slash + 1).trim();
        if ("*".equals(tail)) return -1L;
        return parseLong(tail, -1L);
    }

    private static StreamInfo findMatchingStream(JSONObject response, StreamInfo target) {
        if (target == null) return null;
        List<StreamInfo> all = parseAdaptiveStreams(response);
        if (target.itag != null && !target.itag.isEmpty()) {
            for (StreamInfo s : all) {
                if (target.itag.equals(s.itag)) return s;
            }
        }
        List<StreamInfo> sameContainer = new ArrayList<StreamInfo>();
        for (StreamInfo s : all) {
            if (s.isAudio == target.isAudio && target.baseMime.equals(s.baseMime)) {
                sameContainer.add(s);
            }
        }
        if (sameContainer.isEmpty()) return null;
        if (target.isAudio) return pickBestAudio(sameContainer);
        StreamInfo best = null;
        int bestDiff = Integer.MAX_VALUE;
        for (StreamInfo s : sameContainer) {
            int diff = Math.abs(s.height - target.height);
            if (best == null || diff < bestDiff
                    || (diff == bestDiff && codecPriority(s.codec) > codecPriority(best.codec))) {
                best = s;
                bestDiff = diff;
            }
        }
        return best;
    }

    /**
     * Lossless native remux using Android MediaExtractor + MediaMuxer (4 MB buffer).
     */
    private static void muxVideoAndAudio(File videoFile, File audioFile,
                                         File outFile, int muxFormat) throws Exception {
        MediaExtractor vExt = new MediaExtractor();
        MediaExtractor aExt = new MediaExtractor();
        MediaMuxer muxer = null;
        boolean started = false;
        try {
            vExt.setDataSource(videoFile.getAbsolutePath());
            aExt.setDataSource(audioFile.getAbsolutePath());

            int vSrcTrack = findTrackByPrefix(vExt, "video/");
            int aSrcTrack = findTrackByPrefix(aExt, "audio/");
            if (vSrcTrack < 0) throw new IOException("No video track found in stream");
            if (aSrcTrack < 0) throw new IOException("No audio track found in stream");

            vExt.selectTrack(vSrcTrack);
            aExt.selectTrack(aSrcTrack);

            MediaFormat vFmt = vExt.getTrackFormat(vSrcTrack);
            MediaFormat aFmt = aExt.getTrackFormat(aSrcTrack);

            muxer = new MediaMuxer(outFile.getAbsolutePath(), muxFormat);
            int vDstTrack = muxer.addTrack(vFmt);
            int aDstTrack = muxer.addTrack(aFmt);
            muxer.start();
            started = true;

            ByteBuffer buffer = ByteBuffer.allocate(MUX_BUFFER_BYTES);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();

            copySamples(vExt, muxer, vDstTrack, buffer, info);
            copySamples(aExt, muxer, aDstTrack, buffer, info);
        } finally {
            try { vExt.release(); } catch (Throwable ignored) {}
            try { aExt.release(); } catch (Throwable ignored) {}
            if (muxer != null) {
                if (started) {
                    try { muxer.stop(); } catch (Throwable ignored) {}
                }
                try { muxer.release(); } catch (Throwable ignored) {}
            }
        }
    }

    private static int findTrackByPrefix(MediaExtractor ext, String prefix) {
        int count = ext.getTrackCount();
        for (int i = 0; i < count; i++) {
            MediaFormat fmt = ext.getTrackFormat(i);
            String mime = fmt.getString(MediaFormat.KEY_MIME);
            if (mime != null && mime.startsWith(prefix)) return i;
        }
        return -1;
    }

    private static void copySamples(MediaExtractor ext, MediaMuxer muxer, int dstTrack,
                                    ByteBuffer buffer, MediaCodec.BufferInfo info) {
        long lastPts = -1L;
        while (true) {
            buffer.clear();
            int size = ext.readSampleData(buffer, 0);
            if (size < 0) break;
            long pts = ext.getSampleTime();
            if (pts < 0) pts = lastPts >= 0 ? (lastPts + 1L) : 0L;
            if (pts < lastPts) pts = lastPts;
            lastPts = pts;

            info.offset = 0;
            info.size = size;
            info.presentationTimeUs = pts;
            info.flags = mapSampleFlags(ext.getSampleFlags());
            muxer.writeSampleData(dstTrack, buffer, info);
            ext.advance();
        }
    }

    private static int mapSampleFlags(int extractorFlags) {
        int flags = 0;
        if ((extractorFlags & MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
            flags |= MediaCodec.BUFFER_FLAG_KEY_FRAME;
        }
        if ((extractorFlags & MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME) != 0) {
            flags |= MediaCodec.BUFFER_FLAG_PARTIAL_FRAME;
        }
        return flags;
    }

    /**
     * Publishes a finished file into Download/PatchLab via MediaStore (API 29+ with IS_PENDING)
     * or falls back to external app Movies/PatchLab storage. Returns URI & path for Open/Share.
     */
    private static PublishResult publishFileToDownloads(Context ctx, File srcFile,
                                                        String fileName, String cleanMime) throws Exception {
        ContentResolver resolver = ctx.getContentResolver();
        Uri target = null;
        File fallbackFile = null;
        OutputStream os = null;
        boolean published = false;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, cleanMime);
                values.put(MediaStore.Downloads.RELATIVE_PATH, FOLDER_RELATIVE_PATH);
                values.put(MediaStore.Downloads.IS_PENDING, 1);
                target = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (target != null) {
                    os = resolver.openOutputStream(target);
                }
            }
            if (os == null) {
                target = null;
                File dir = new File(ctx.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "PatchLab");
                if (!dir.exists()) dir.mkdirs();
                fallbackFile = uniqueFile(dir, fileName);
                os = new FileOutputStream(fallbackFile);
            }

            InputStream is = new FileInputStream(srcFile);
            byte[] buf = new byte[PUBLISH_BUFFER_BYTES];
            int n;
            try {
                while ((n = is.read(buf)) > 0) {
                    os.write(buf, 0, n);
                }
            } finally {
                try { is.close(); } catch (Throwable ignored) {}
            }
            os.flush();
            os.close();
            os = null;

            if (target != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues done = new ContentValues();
                done.put(MediaStore.Downloads.IS_PENDING, 0);
                resolver.update(target, done, null, null);
            }
            published = true;
            String uriStr = target != null ? target.toString() : null;
            String pathStr = fallbackFile != null
                    ? fallbackFile.getAbsolutePath()
                    : (Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath()
                            + "/PatchLab/" + fileName);
            return new PublishResult(uriStr, pathStr);
        } finally {
            try { if (os != null) os.close(); } catch (Throwable ignored) {}
            if (!published && target != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try { resolver.delete(target, null, null); } catch (Throwable ignored) {}
            }
        }
    }

    private static File uniqueFile(File dir, String name) {
        File f = new File(dir, name);
        int i = 1;
        String base = name;
        String ext = "";
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            base = name.substring(0, dot);
            ext = name.substring(dot);
        }
        while (f.exists()) {
            f = new File(dir, base + " (" + i + ")" + ext);
            i++;
        }
        return f;
    }

    private static String sanitizeFileName(String title) {
        String s = title.replaceAll("[^A-Za-z0-9 .\\-_\\[\\]()áéíóúñÁÉÍÓÚÜü]", "_")
                .replaceAll("\\s+", " ").trim();
        if (s.length() > 80) s = s.substring(0, 80).trim();
        return s.isEmpty() ? "video" : s;
    }

    // ---- Persisted History (lazy load, async save) ----

    private static void ensureHistoryLoaded() {
        if (historyLoaded) return;
        synchronized (HISTORY_LOCK) {
            if (historyLoaded) return;
            historyLoaded = true;
            try {
                Context ctx = PatchLabPrefs.getAppContext();
                if (ctx == null) return;
                SharedPreferences sp = ctx.getSharedPreferences(HISTORY_PREFS, Context.MODE_PRIVATE);
                String raw = sp.getString(HISTORY_KEY, "");
                if (raw == null || raw.isEmpty()) return;
                JSONArray arr = new JSONArray(raw);
                for (int i = 0; i < arr.length() && i < MAX_HISTORY_ITEMS; i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    int st = o.optInt("state", STATE_COMPLETED);
                    // Only restore terminal tasks; stale in-flight tasks from prior process become FAILED
                    if (st == STATE_QUEUED || st == STATE_DOWNLOADING || st == STATE_MUXING || st == STATE_PAUSED) {
                        st = STATE_FAILED;
                    }
                    DownloadTask t = new DownloadTask(
                            o.optString("id", "hist_" + i),
                            0,
                            o.optString("videoId", ""),
                            o.optString("title", ""),
                            o.optString("qualityLabel", ""),
                            o.optString("subtitle", ""),
                            o.optInt("kind", 0),
                            o.optInt("height", 0),
                            o.optString("outExtension", ".mp4"),
                            o.optString("outMime", "video/mp4"),
                            o.optString("fileName", ""),
                            o.optLong("totalBytes", 0L),
                            o.optInt("parallelThreads", 4),
                            o.optLong("createdAtMs", 0L));
                    t.state = st;
                    t.downloadedBytes.set(o.optLong("downloadedBytes", t.totalBytes));
                    t.avgSpeedBytesPerSec = o.optLong("avgSpeedBytesPerSec", 0L);
                    t.contentUri = o.optString("contentUri", null);
                    t.filePath = o.optString("filePath", null);
                    t.errorMessage = o.optString("errorMessage", null);
                    t.finishedAtMs = o.optLong("finishedAtMs", 0L);
                    TASKS.add(t);
                }
            } catch (Throwable t) {
                Log.w(TAG, "history load skipped: " + t.getMessage());
            }
        }
    }

    private static void trimTaskList() {
        while (TASKS.size() > MAX_HISTORY_ITEMS) {
            DownloadTask last = TASKS.get(TASKS.size() - 1);
            if (!last.isActive() && !last.isPaused()) {
                TASKS.remove(last);
            } else {
                break;
            }
        }
    }

    private static void persistHistoryAsync() {
        FETCH_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                synchronized (HISTORY_LOCK) {
                    try {
                        Context ctx = PatchLabPrefs.getAppContext();
                        if (ctx == null) return;
                        JSONArray arr = new JSONArray();
                        int count = 0;
                        for (DownloadTask t : TASKS) {
                            if (count >= MAX_HISTORY_ITEMS) break;
                            if (t.state != STATE_COMPLETED && t.state != STATE_FAILED && t.state != STATE_CANCELLED) {
                                continue;
                            }
                            JSONObject o = new JSONObject();
                            o.put("id", t.id);
                            o.put("videoId", t.videoId);
                            o.put("title", t.title);
                            o.put("qualityLabel", t.qualityLabel);
                            o.put("subtitle", t.subtitle);
                            o.put("kind", t.kind);
                            o.put("height", t.height);
                            o.put("outExtension", t.outExtension);
                            o.put("outMime", t.outMime);
                            o.put("fileName", t.fileName);
                            o.put("state", t.state);
                            o.put("totalBytes", t.totalBytes);
                            o.put("downloadedBytes", t.downloadedBytes.get());
                            o.put("parallelThreads", t.parallelThreads);
                            o.put("avgSpeedBytesPerSec", t.avgSpeedBytesPerSec);
                            if (t.contentUri != null) o.put("contentUri", t.contentUri);
                            if (t.filePath != null) o.put("filePath", t.filePath);
                            if (t.errorMessage != null) o.put("errorMessage", t.errorMessage);
                            o.put("createdAtMs", t.createdAtMs);
                            o.put("finishedAtMs", t.finishedAtMs);
                            arr.put(o);
                            count++;
                        }
                        ctx.getSharedPreferences(HISTORY_PREFS, Context.MODE_PRIVATE)
                                .edit().putString(HISTORY_KEY, arr.toString()).apply();
                    } catch (Throwable ignored) {}
                }
            }
        });
    }

    // ---- Panel notifications ----

    private static void notifyPanelThrottled() {
        long now = SystemClock.uptimeMillis();
        long prev = LAST_PANEL_NOTIFY_MS.get();
        if (now - prev >= 250L && LAST_PANEL_NOTIFY_MS.compareAndSet(prev, now)) {
            DownloadManagerPanel.onTasksChanged();
        }
    }

    private static void notifyPanelNow() {
        LAST_PANEL_NOTIFY_MS.set(SystemClock.uptimeMillis());
        DownloadManagerPanel.onTasksChanged();
    }

    // ---- Connectivity, Notifications & Helpers ----

    private static boolean isWifiConnected(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            Network net = cm.getActiveNetwork();
            if (net == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(net);
            return caps != null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
        } catch (Throwable t) {
            return true;
        }
    }

    private static NotificationManager notificationManager() {
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx == null) return null;
            NotificationManager nm = (NotificationManager)
                    ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        PatchLabPrefs.tr("Descargas de PatchLab"),
                        NotificationManager.IMPORTANCE_LOW);
                nm.createNotificationChannel(channel);
            }
            return nm;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void updateProgressNotification(DownloadTask task) {
        NotificationManager nm = notificationManager();
        Context ctx = PatchLabPrefs.getAppContext();
        if (nm == null || ctx == null) return;
        long written = task.downloadedBytes.get();
        long total = task.totalBytes;
        int pct = task.getProgressPercent();
        StringBuilder text = new StringBuilder();
        text.append(task.qualityLabel).append(" · ").append(formatSize(written));
        if (total > 0L) text.append(" / ").append(formatSize(total));
        if (task.speedBytesPerSec > 0L) text.append(" · ").append(formatSpeed(task.speedBytesPerSec));
        Notification.Builder b = new Notification.Builder(ctx, CHANNEL_ID)
                .setContentTitle(total > 0L
                        ? (PatchLabPrefs.tr("Descargando") + " " + pct + "% (" + task.parallelThreads + "x)")
                        : PatchLabPrefs.tr("Descargando…"))
                .setContentText(text.toString())
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setProgress(100, pct, total <= 0L)
                .setOngoing(true);
        try { nm.notify(task.notifId, b.build()); } catch (Throwable ignored) {}
    }

    private static void updatePausedNotification(DownloadTask task) {
        NotificationManager nm = notificationManager();
        Context ctx = PatchLabPrefs.getAppContext();
        if (nm == null || ctx == null) return;
        Notification n = new Notification.Builder(ctx, CHANNEL_ID)
                .setContentTitle(PatchLabPrefs.tr("Pausado") + " (" + task.getProgressPercent() + "%)")
                .setContentText(task.fileName)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setProgress(100, task.getProgressPercent(), false)
                .setOngoing(false)
                .setAutoCancel(true)
                .build();
        try { nm.notify(task.notifId, n); } catch (Throwable ignored) {}
    }

    private static void updateStatusNotification(int notifId, String title, String text) {
        NotificationManager nm = notificationManager();
        Context ctx = PatchLabPrefs.getAppContext();
        if (nm == null || ctx == null) return;
        Notification n = new Notification.Builder(ctx, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(text)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setProgress(0, 0, true)
                .setOngoing(true)
                .build();
        try { nm.notify(notifId, n); } catch (Throwable ignored) {}
    }

    private static void notifyFinished(int notifId, String name, boolean ok, String detail) {
        NotificationManager nm = notificationManager();
        Context ctx = PatchLabPrefs.getAppContext();
        if (nm == null || ctx == null) return;
        Notification n = new Notification.Builder(ctx, CHANNEL_ID)
                .setContentTitle(ok ? PatchLabPrefs.tr("Descarga completa")
                        : PatchLabPrefs.tr("La descarga falló"))
                .setContentText(detail != null ? (name + " · " + detail) : name)
                .setSmallIcon(ok ? android.R.drawable.stat_sys_download_done
                        : android.R.drawable.stat_notify_error)
                .setAutoCancel(true)
                .setOngoing(false)
                .build();
        try { nm.notify(notifId, n); } catch (Throwable ignored) {}
    }

    private static void cancelNotification(int notifId) {
        if (notifId == 0) return;
        NotificationManager nm = notificationManager();
        if (nm != null) {
            try { nm.cancel(notifId); } catch (Throwable ignored) {}
        }
    }

    private static void toast(final String msg) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                Context ctx = PatchLabPrefs.getAppContext();
                if (ctx != null) Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static boolean isDarkTheme(Context ctx) {
        String mode = PatchLabPrefs.getThemeMode();
        if ("light".equals(mode)) return false;
        if ("dark".equals(mode) || "amoled".equals(mode) || PatchLabPrefs.isAmoledTheme()) return true;
        int ui = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return ui == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    private static void dismissQuietly(Dialog d) {
        if (d != null) {
            try { d.dismiss(); } catch (Throwable ignored) {}
        }
    }

    private static void disconnectQuietly(HttpURLConnection c) {
        if (c != null) {
            try { c.disconnect(); } catch (Throwable ignored) {}
        }
    }

    private static void deleteQuietly(File f) {
        if (f != null && f.exists()) {
            try { f.delete(); } catch (Throwable ignored) {}
        }
    }
}