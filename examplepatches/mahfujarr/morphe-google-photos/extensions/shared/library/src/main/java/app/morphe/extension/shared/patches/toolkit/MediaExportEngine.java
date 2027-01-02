package app.morphe.extension.shared.patches.toolkit;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.patches.LocalCreationDownloader;
import app.morphe.extension.shared.requests.MediaExport;
import app.morphe.extension.shared.requests.TrustedGoogleMedia;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.NoRouteToHostException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import javax.net.ssl.SSLException;

/**
 * Persistent, two-lane, resumable 100 GB+ media export engine.
 * <p>
 * Runs detached from any Activity via {@link ExportForegroundService}:
 * - Large items (videos or >= 50 MB) download sequentially (1 concurrent) into resumable .part staging.
 * - Small items (< 50 MB) run dynamically across 1-3 workers based on metered status, errors, and thermal state.
 * - Safe Offload batches verified exports to Cloud Trash every 50 items without holding everything in memory.
 */
public final class MediaExportEngine {

    public interface EngineListener {
        void onProgressUpdated(ExportSessionLedger.SessionSnapshot snapshot);
        void onSessionFinished(ExportSessionLedger.SessionSnapshot snapshot);
    }

    private static final int LARGE_LANE_CONCURRENCY = 2;
    private static final int MAX_SMALL_LANE_CONCURRENCY = 5;
    private static final int MAX_ITEM_RETRIES = 3;
    private static final int SAFE_OFFLOAD_BATCH_SIZE = 50;
    private static final long TOKEN_REFRESH_MS = 45L * 60L * 1000L;
    private static final long MIN_STAGE_BUFFER_BYTES = 150L * 1024L * 1024L;

    private static volatile MediaExportEngine sInstance;

    private final Context appContext;
    private final ExportSessionLedger ledger;
    private final CopyOnWriteArrayList<EngineListener> listeners = new CopyOnWriteArrayList<>();

    private final Object controlLock = new Object();
    private final Object queueLock = new Object();
    private final Object tokenLock = new Object();
    private final Object trashLock = new Object();
    private final Object speedLock = new Object();

    private final ArrayDeque<ExportSessionLedger.Entry> largeQueue = new ArrayDeque<>();
    private final ArrayDeque<ExportSessionLedger.Entry> smallQueue = new ArrayDeque<>();
    private final List<ExportSessionLedger.Entry> awaitingReupload = new ArrayList<>();
    private final List<ExportSessionLedger.Entry> pendingTrashBatch = new ArrayList<>();
    private final java.util.Set<String> activeManualUploads = new java.util.LinkedHashSet<>();
    private final ArrayDeque<long[]> speedWindow = new ArrayDeque<>();

    private final AtomicInteger inFlightCount = new AtomicInteger(0);
    private final AtomicInteger consecutiveTimeouts = new AtomicInteger(0);
    private final AtomicLong sessionDownloadedDelta = new AtomicLong(0L);

    private volatile boolean runningLoop = false;
    private volatile boolean stopRequested = false;
    private volatile boolean cancelRequested = false;
    private volatile String activePauseReason = "";
    private volatile String statusBannerNote = "";
    private volatile String authToken = null;
    private volatile long lastTokenFetchMs = 0L;
    private volatile double currentSpeedMBs = 0.0;
    private volatile int dynamicSmallLimit = MAX_SMALL_LANE_CONCURRENCY;
    private volatile boolean preferPreAuth = true;
    private final AtomicInteger activeSmallWorkers = new AtomicInteger(0);
    private final ThermalGovernor thermalGovernor = new ThermalGovernor(MAX_SMALL_LANE_CONCURRENCY);

    private MediaExportEngine(Context context) {
        this.appContext = context.getApplicationContext();
        this.ledger = new ExportSessionLedger(this.appContext);
        this.ledger.loadFromDisk();
    }

    public static MediaExportEngine getInstance(Context context) {
        if (sInstance == null) {
            synchronized (MediaExportEngine.class) {
                if (sInstance == null) {
                    sInstance = new MediaExportEngine(context);
                }
            }
        }
        return sInstance;
    }

    public void addListener(EngineListener listener) {
        if (listener != null) listeners.addIfAbsent(listener);
    }

    public void removeListener(EngineListener listener) {
        listeners.remove(listener);
    }

    public ExportSessionLedger getLedger() {
        return ledger;
    }

    public boolean isRunning() {
        return runningLoop && ledger.state == ExportSessionLedger.SessionState.RUNNING;
    }

    public boolean hasResumableOrActiveSession() {
        ExportSessionLedger.SessionState st = ledger.state;
        if (st == ExportSessionLedger.SessionState.RUNNING || st == ExportSessionLedger.SessionState.PAUSED) {
            ExportSessionLedger.SessionSnapshot snap = getSnapshot();
            return (snap.pendingCount + snap.activeCount) > 0;
        }
        return false;
    }

    public ExportSessionLedger.SessionSnapshot getSnapshot() {
        return ledger.buildSnapshot(statusBannerNote, currentSpeedMBs);
    }

    public void prepareNewSession(StorageScanner.AccountInfo account,
                                  List<StorageScanner.MediaItem> items,
                                  boolean deleteFromCloudAfter) {
        synchronized (controlLock) {
            stopCurrentRunSync();
            synchronized (trashLock) {
                awaitingReupload.clear();
                pendingTrashBatch.clear();
                activeManualUploads.clear();
            }
            ledger.resetNewSession(account, items, deleteFromCloudAfter);
            activePauseReason = "";
            statusBannerNote = "";
            cancelRequested = false;
            stopRequested = false;
        }
    }

    /**
     * Prepares a Safe Offload session for an existing local folder whose stamped files have already
     * been matched to cloud originals (no downloads required).
     */
    public void prepareOffloadFolderSession(StorageScanner.AccountInfo account,
                                            java.util.Map<StorageScanner.MediaItem, String> matchedPaths) {
        if (account == null || matchedPaths == null || matchedPaths.isEmpty()) return;
        List<StorageScanner.MediaItem> items = new ArrayList<>(matchedPaths.keySet());
        prepareNewSession(account, items, true);
        for (ExportSessionLedger.Entry e : ledger.getAllEntriesCopy()) {
            String path = matchedPaths.get(e.item);
            if (path != null) {
                e.publishedUri = path;
                e.bytesDownloaded = new File(path).length();
                e.dedupTagged = true;
                e.usedThumbFallback = false;
                e.isTrashed = false;
                e.status = ExportSessionLedger.ItemStatus.PUBLISHED;
            }
        }
        ledger.markDirty();
        ledger.save(true);
    }

    public void prepareResumeSession() {
        synchronized (controlLock) {
            if (ledger.state == ExportSessionLedger.SessionState.IDLE) {
                ledger.loadFromDisk();
            }
            boolean hasPendingOffload = false;
            if (ledger.deleteFromCloudAfter) {
                for (ExportSessionLedger.Entry e : ledger.getAllEntriesCopy()) {
                    if (e.isOffloadCandidate()) {
                        hasPendingOffload = true;
                        break;
                    }
                }
            }
            if (ledger.state == ExportSessionLedger.SessionState.PAUSED
                    || (ledger.state == ExportSessionLedger.SessionState.COMPLETED && hasPendingOffload)) {
                ledger.state = ExportSessionLedger.SessionState.RUNNING;
                ledger.pauseReason = "";
                activePauseReason = "";
                statusBannerNote = "";
                cancelRequested = false;
                stopRequested = false;
                ledger.save(true);
            }
        }
    }

    public boolean prepareRetryFailed() {
        synchronized (controlLock) {
            stopCurrentRunSync();
            int count = ledger.prepareRetryFailed();
            activePauseReason = "";
            statusBannerNote = "";
            cancelRequested = false;
            stopRequested = false;
            return count > 0;
        }
    }

    public void pauseSession(String reason) {
        synchronized (controlLock) {
            if (!runningLoop && ledger.state != ExportSessionLedger.SessionState.RUNNING) return;
            activePauseReason = reason != null ? reason : "Paused by user";
            stopRequested = true;
            cancelRequested = false;
            ledger.state = ExportSessionLedger.SessionState.PAUSED;
            ledger.pauseReason = activePauseReason;
            statusBannerNote = activePauseReason;
            ledger.save(true);
        }
        synchronized (queueLock) {
            queueLock.notifyAll();
        }
        stopOffload();
        notifyProgress();
    }

    public void cancelSession() {
        synchronized (controlLock) {
            stopRequested = true;
            cancelRequested = true;
            activePauseReason = "Cancelled by user";
            statusBannerNote = "Cancelling...";
            ledger.state = ExportSessionLedger.SessionState.CANCELLED;
            ledger.save(true);
        }
        synchronized (queueLock) {
            queueLock.notifyAll();
        }
        stopOffload();
        notifyProgress();
    }

    /** A paused, cancelled or cleared session must neither upload copies nor trash originals. */
    private boolean isOffloadStopped() {
        return stopRequested
                || ledger.state == ExportSessionLedger.SessionState.IDLE
                || ledger.state == ExportSessionLedger.SessionState.PAUSED
                || ledger.state == ExportSessionLedger.SessionState.CANCELLED;
    }

    private void stopOffload() {
        SafeOffloadJobService.cancelVerification(appContext);
        synchronized (trashLock) {
            awaitingReupload.clear();
            pendingTrashBatch.clear();
        }
        withdrawActiveManualUploads();
    }

    private void withdrawActiveManualUploads() {
        List<String> toCancel;
        synchronized (trashLock) {
            if (activeManualUploads.isEmpty()) return;
            toCancel = new ArrayList<>(activeManualUploads);
            activeManualUploads.clear();
        }
        StorageScanner.AccountInfo account = ledger.toAccountInfo();
        if (account != null) {
            ManualBackupScheduler.cancel(appContext, account.accountId, toCancel);
        }
    }

    public void clearSession() {
        synchronized (controlLock) {
            stopCurrentRunSync();
            stopOffload();
            ledger.clearFinishedLedger();
            statusBannerNote = "";
            currentSpeedMBs = 0.0;
        }
        notifyProgress();
    }

    private void stopCurrentRunSync() {
        if (!runningLoop) return;
        stopRequested = true;
        synchronized (queueLock) {
            queueLock.notifyAll();
        }
        long deadline = System.currentTimeMillis() + 5000L;
        while (runningLoop && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(50L);
            } catch (InterruptedException ignored) {
                break;
            }
        }
    }

    /**
     * Blocking execution loop called from {@link ExportForegroundService}'s worker thread.
     */
    public ExportSessionLedger.SessionSnapshot executeBlocking() {
        synchronized (controlLock) {
            if (runningLoop) {
                return getSnapshot();
            }
            runningLoop = true;
            stopRequested = false;
            cancelRequested = false;
        }

        try {
            ledger.state = ExportSessionLedger.SessionState.RUNNING;
            sessionDownloadedDelta.set(0L);
            consecutiveTimeouts.set(0);
            preferPreAuth = true;
            synchronized (speedLock) {
                speedWindow.clear();
            }
            currentSpeedMBs = 0.0;

            List<ExportSessionLedger.Entry> all = ledger.getAllEntriesCopy();
            synchronized (queueLock) {
                largeQueue.clear();
                smallQueue.clear();
                List<ExportSessionLedger.Entry> largePending = new ArrayList<>();
                List<ExportSessionLedger.Entry> smallPending = new ArrayList<>();
                List<ExportSessionLedger.Entry> unTrashedPublished = new ArrayList<>();
                for (ExportSessionLedger.Entry e : all) {
                    if (e.status == ExportSessionLedger.ItemStatus.ACTIVE) {
                        e.status = ExportSessionLedger.ItemStatus.PENDING;
                    }
                    if (e.status == ExportSessionLedger.ItemStatus.PENDING) {
                        if (e.isLarge) largePending.add(e);
                        else smallPending.add(e);
                    } else if (ledger.deleteFromCloudAfter && e.isOffloadCandidate()) {
                        unTrashedPublished.add(e);
                    }
                }
                // Re-queue offloadable exports for re-upload verification before cloud trash.
                if (!unTrashedPublished.isEmpty()) {
                    synchronized (trashLock) {
                        for (ExportSessionLedger.Entry e : unTrashedPublished) {
                            if (!awaitingReupload.contains(e) && !pendingTrashBatch.contains(e)) {
                                awaitingReupload.add(e);
                            }
                        }
                    }
                }
                // Largest files ordered first within the single-slot large lane to avoid late stragglers.
                largePending.sort((a, b) -> Long.compare(b.estimatedBytes(), a.estimatedBytes()));
                largeQueue.addAll(largePending);
                smallQueue.addAll(smallPending);
            }

            if (largeQueue.isEmpty() && smallQueue.isEmpty()) {
                if (ledger.deleteFromCloudAfter) {
                    verifyAwaitingReuploads();
                    flushTrashBatch(true);
                }
                return finishSessionState();
            }

            refreshAuthToken(false);
            updateDynamicConcurrency();

            Thread tickerThread = new Thread(() -> {
                int ticks = 0;
                while (runningLoop && !stopRequested) {
                    updateSpeedAndThermals();
                    if (ledger.deleteFromCloudAfter && (++ticks % 20 == 0)) {
                        verifyAwaitingReuploads();
                        flushTrashBatch(false);
                    }
                    ledger.save(false);
                    notifyProgress();
                    try {
                        Thread.sleep(750L);
                    } catch (InterruptedException ignored) {
                        break;
                    }
                }
            }, "MorpheExportTicker");
            tickerThread.start();

            List<Thread> workers = new ArrayList<>();
            for (int i = 0; i < LARGE_LANE_CONCURRENCY; i++) {
                Thread t = new Thread(() -> runWorkerLoop(true), "MorpheExportLarge-" + i);
                workers.add(t);
                t.start();
            }
            for (int i = 0; i < MAX_SMALL_LANE_CONCURRENCY; i++) {
                final int workerIndex = i;
                Thread t = new Thread(() -> runSmallWorkerLoop(workerIndex), "MorpheExportSmall-" + i);
                workers.add(t);
                t.start();
            }

            for (Thread w : workers) {
                try {
                    w.join();
                } catch (InterruptedException ignored) {}
            }
            runningLoop = false;
            try {
                tickerThread.interrupt();
                tickerThread.join(1000L);
            } catch (InterruptedException ignored) {}

            // Verify any remaining Safe Offload re-uploads and flush confirmed trash batches. Reads the
            // ledger again: a pause resumed before this run ended has emptied the queues.
            if (ledger.deleteFromCloudAfter) {
                verifyPendingSafeOffloadOnce();
            }
            return finishSessionState();
        } finally {
            runningLoop = false;
        }
    }

    private ExportSessionLedger.SessionSnapshot finishSessionState() {
        if (cancelRequested) {
            ledger.resetActiveToPendingForPause();
            ledger.state = ExportSessionLedger.SessionState.CANCELLED;
            statusBannerNote = "Export cancelled";
            ledger.save(true);
            ledger.sweepUnusedStageFiles();
        } else if (stopRequested) {
            ledger.resetActiveToPendingForPause();
            ledger.state = ExportSessionLedger.SessionState.PAUSED;
            ledger.pauseReason = activePauseReason.isEmpty() ? "Paused" : activePauseReason;
            statusBannerNote = ledger.pauseReason;
            ledger.save(true);
        } else {
            ledger.state = ExportSessionLedger.SessionState.COMPLETED;
            statusBannerNote = "";
            ledger.save(true);
            ledger.sweepUnusedStageFiles();
        }
        ExportSessionLedger.SessionSnapshot snap = getSnapshot();
        for (EngineListener l : listeners) {
            try {
                l.onSessionFinished(snap);
            } catch (Throwable ignored) {}
        }
        return snap;
    }

    private void runWorkerLoop(boolean isLargeLane) {
        while (!stopRequested) {
            ExportSessionLedger.Entry entry = null;
            synchronized (queueLock) {
                while (!stopRequested) {
                    ArrayDeque<ExportSessionLedger.Entry> primary = isLargeLane ? largeQueue : smallQueue;
                    entry = primary.pollFirst();
                    if (entry != null) {
                        inFlightCount.incrementAndGet();
                        break;
                    }
                    // If queues AND active items are all empty, work is completely done.
                    if (largeQueue.isEmpty() && smallQueue.isEmpty() && inFlightCount.get() == 0) {
                        queueLock.notifyAll();
                        return;
                    }
                    try {
                        queueLock.wait(500L);
                    } catch (InterruptedException ignored) {
                        return;
                    }
                }
            }
            if (stopRequested || entry == null) return;
            try {
                processEntry(entry);
            } finally {
                synchronized (queueLock) {
                    inFlightCount.decrementAndGet();
                    queueLock.notifyAll();
                }
            }
        }
    }

    private void runSmallWorkerLoop(int slotIndex) {
        while (!stopRequested) {
            if (slotIndex >= dynamicSmallLimit) {
                synchronized (queueLock) {
                    if (smallQueue.isEmpty() && largeQueue.isEmpty() && inFlightCount.get() == 0) {
                        return;
                    }
                    try {
                        queueLock.wait(500L);
                    } catch (InterruptedException ignored) {
                        return;
                    }
                }
                continue;
            }
            ExportSessionLedger.Entry entry = null;
            synchronized (queueLock) {
                while (!stopRequested) {
                    if (slotIndex >= dynamicSmallLimit) {
                        entry = null;
                        break;
                    }
                    entry = smallQueue.pollFirst();
                    if (entry != null) {
                        inFlightCount.incrementAndGet();
                        break;
                    }
                    if (largeQueue.isEmpty() && smallQueue.isEmpty() && inFlightCount.get() == 0) {
                        queueLock.notifyAll();
                        return;
                    }
                    try {
                        queueLock.wait(500L);
                    } catch (InterruptedException ignored) {
                        return;
                    }
                }
            }
            if (stopRequested) return;
            if (entry == null) continue;
            activeSmallWorkers.incrementAndGet();
            try {
                processEntry(entry);
            } finally {
                activeSmallWorkers.decrementAndGet();
                synchronized (queueLock) {
                    inFlightCount.decrementAndGet();
                    queueLock.notifyAll();
                }
            }
        }
    }

    private void processEntry(ExportSessionLedger.Entry entry) {
        entry.status = ExportSessionLedger.ItemStatus.ACTIVE;
        entry.error = "";
        ledger.markDirty();

        StorageScanner.AccountInfo account = ledger.toAccountInfo();
        File stageFile = ledger.getStageFile(entry);

        try {
            if (!ensureStageSpace(entry)) {
                pauseSession("Paused: Low device storage");
                entry.status = ExportSessionLedger.ItemStatus.PENDING;
                synchronized (queueLock) {
                    (entry.isLarge ? largeQueue : smallQueue).addFirst(entry);
                }
                return;
            }

            boolean staged = false;
            // 1. Direct file path
            if (entry.item.remoteUrl != null
                    && (entry.item.remoteUrl.startsWith("/") || entry.item.remoteUrl.startsWith("file://"))) {
                String localPath = entry.item.remoteUrl.startsWith("file://")
                        ? entry.item.remoteUrl.substring(7)
                        : entry.item.remoteUrl;
                File src = new File(localPath);
                if (src.exists() && src.canRead()) {
                    staged = copyStreamToStage(new FileInputStream(src), stageFile, entry);
                }
            }

            // 2. Local full-quality original (local_media dedup_key, filename+timestamp ±2s, or MediaStore)
            if (!staged) {
                try {
                    String localSource = LocalOriginalStaging.resolveLocalOriginal(appContext, account, entry.item);
                    if (localSource != null) {
                        if (localSource.startsWith("content://")) {
                            InputStream is = appContext.getContentResolver().openInputStream(Uri.parse(localSource));
                            if (is != null) {
                                staged = copyStreamToStage(is, stageFile, entry);
                            }
                        } else {
                            String path = localSource.startsWith("file://")
                                    ? localSource.substring(7) : localSource;
                            File lf = new File(path);
                            if (lf.exists() && lf.canRead()) {
                                staged = copyStreamToStage(new FileInputStream(lf), stageFile, entry);
                            }
                        }
                    }
                } catch (Throwable t) {
                    entry.error = "Local original read failed: " + t.getMessage();
                }
            }

            // 3. Authenticated resumable remote download
            if (!staged && !stopRequested && entry.item.remoteUrl != null
                    && TrustedGoogleMedia.isMediaUrl(entry.item.remoteUrl)) {
                staged = downloadRemoteWithResume(entry, stageFile);
            }

            if (stopRequested) {
                entry.status = ExportSessionLedger.ItemStatus.PENDING;
                entry.bytesDownloaded = stageFile.exists() ? stageFile.length() : entry.bytesDownloaded;
                synchronized (queueLock) {
                    (entry.isLarge ? largeQueue : smallQueue).addFirst(entry);
                }
                ledger.markDirty();
                return;
            }

            // 4. Thumbnail fallback for non-video, non-quota items outside Safe Offload
            if (!staged && !entry.isVideo && entry.item.quotaBytes <= 0L && !ledger.deleteFromCloudAfter) {
                try {
                    int accId = account != null ? account.accountId : -1;
                    Bitmap bm = NativeToolkitDialog.fetchThumbSync(appContext, entry.item.remoteUrl, accId);
                    if (bm != null) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        bm.compress(Bitmap.CompressFormat.JPEG, 95, baos);
                        byte[] bmBytes = baos.toByteArray();
                        try (FileOutputStream fos = new FileOutputStream(stageFile)) {
                            fos.write(bmBytes);
                            fos.flush();
                        }
                        entry.bytesDownloaded = bmBytes.length;
                        entry.expectedBytes = bmBytes.length;
                        entry.usedThumbFallback = true;
                        staged = stageFile.exists() && stageFile.length() > 0L;
                    }
                } catch (Throwable ignored) {}
            }

            if (!staged || !stageFile.exists() || stageFile.length() == 0L) {
                throw new IOException(entry.error != null && !entry.error.isEmpty()
                        ? entry.error
                        : "Source media not found or inaccessible");
            }

            // 5. Break cloud dedup on quota-consuming items across all supported containers
            if (entry.item.quotaBytes > 0L) {
                boolean tagged = false;
                try {
                    tagged = DedupBreaker.tag(stageFile, "morphe-reupload:" + entry.item.dedupKey);
                } catch (Throwable t) {
                    Logger.printException(() -> "DedupBreaker tag skipped", t);
                }
                entry.dedupTagged = tagged;
            } else {
                entry.dedupTagged = true;
            }

            // 6. Atomic publish to MediaStore / Pictures/GooglePhotos_Export (preserving capture time)
            long committedBytes = stageFile.length();
            String publishedUri = MediaExport.publish(
                    appContext, stageFile, entry.sanitizedFilename, entry.resolvedMime, entry.item.captureTimestamp);

            try {
                stageFile.delete();
            } catch (Throwable ignored) {}

            entry.publishedUri = publishedUri;
            entry.bytesDownloaded = committedBytes;
            if (entry.expectedBytes <= 0L) entry.expectedBytes = committedBytes;
            entry.status = ExportSessionLedger.ItemStatus.PUBLISHED;
            entry.error = entry.dedupTagged
                    ? ""
                    : "Exported safely (cloud trash skipped: unsupported dedup format)";
            consecutiveTimeouts.set(0);
            statusBannerNote = "";
            ledger.markDirty();

            if (ledger.deleteFromCloudAfter && entry.isOffloadCandidate()) {
                enqueueForReuploadVerification(entry);
            }
        } catch (Throwable t) {
            if (stopRequested) {
                entry.status = ExportSessionLedger.ItemStatus.PENDING;
                entry.bytesDownloaded = stageFile.exists() ? stageFile.length() : entry.bytesDownloaded;
                synchronized (queueLock) {
                    (entry.isLarge ? largeQueue : smallQueue).addFirst(entry);
                }
                ledger.markDirty();
                return;
            }
            handleEntryFailure(entry, stageFile, t);
        }
    }

    private void handleEntryFailure(ExportSessionLedger.Entry entry, File stageFile, Throwable t) {
        if (isTransientNetworkError(t)) {
            int timeouts = consecutiveTimeouts.incrementAndGet();
            if (timeouts >= 3) {
                waitUntilConnectivityRestored();
            }
            if (!stopRequested) {
                entry.status = ExportSessionLedger.ItemStatus.PENDING;
                entry.error = "Waiting on connection: " + safeMsg(t);
                synchronized (queueLock) {
                    (entry.isLarge ? largeQueue : smallQueue).addLast(entry);
                }
                ledger.markDirty();
                return;
            }
        }

        if (entry.retryCount < MAX_ITEM_RETRIES && !stopRequested) {
            entry.retryCount++;
            entry.status = ExportSessionLedger.ItemStatus.PENDING;
            entry.error = "Retry " + entry.retryCount + "/" + MAX_ITEM_RETRIES + ": " + safeMsg(t);
            synchronized (queueLock) {
                (entry.isLarge ? largeQueue : smallQueue).addLast(entry);
            }
        } else {
            entry.status = ExportSessionLedger.ItemStatus.FAILED;
            entry.error = safeMsg(t);
            try {
                if (stageFile.exists()) stageFile.delete();
            } catch (Throwable ignored) {}
        }
        ledger.markDirty();
    }

    private boolean copyStreamToStage(InputStream input, File stageFile, ExportSessionLedger.Entry entry) throws IOException {
        try (InputStream in = input;
             FileOutputStream out = new FileOutputStream(stageFile)) {
            byte[] buf = new byte[262144];
            long written = 0L;
            int len;
            while ((len = in.read(buf)) > 0) {
                if (stopRequested) {
                    out.flush();
                    entry.bytesDownloaded = written;
                    return false;
                }
                out.write(buf, 0, len);
                written += len;
                entry.bytesDownloaded = written;
                sessionDownloadedDelta.addAndGet(len);
            }
            out.flush();
            entry.bytesDownloaded = written;
            return written > 0L;
        }
    }

    private boolean downloadRemoteWithResume(ExportSessionLedger.Entry entry, File stageFile) throws Exception {
        String dlUrl = entry.item.remoteUrl;
        if (dlUrl.contains("=")) {
            dlUrl = dlUrl.replaceAll("=.*$", entry.isVideo ? "=dv" : "=d");
        } else {
            dlUrl = dlUrl + (entry.isVideo ? "=dv" : "=d");
        }

        long existingLen = stageFile.exists() ? stageFile.length() : 0L;
        if (entry.expectedBytes > 0L && existingLen > entry.expectedBytes) {
            stageFile.delete();
            existingLen = 0L;
        }
        if (entry.expectedBytes > 0L && existingLen == entry.expectedBytes && existingLen > 0L) {
            entry.bytesDownloaded = existingLen;
            return true;
        }

        long serverTotal = -1L;
        long totalWritten = existingLen;
        entry.bytesDownloaded = totalWritten;

        int sameItemResumes = 0;
        int fullRestartCount = 0;
        final int maxSameItemResumes = 8;
        boolean refreshedAuth = false;
        final byte[] buf = new byte[262144];

        while (!stopRequested) {
            if ((System.currentTimeMillis() - lastTokenFetchMs) > TOKEN_REFRESH_MS) {
                refreshAuthToken(false);
            }
            boolean sendPreAuth = preferPreAuth && authToken != null && !authToken.isEmpty();
            HttpURLConnection conn = TrustedGoogleMedia.open(dlUrl, authToken, totalWritten, sendPreAuth);
            try {
                int code = conn.getResponseCode();
                if ((code == 401 || code == 403) && !refreshedAuth && authToken != null) {
                    conn.disconnect();
                    refreshedAuth = true;
                    refreshAuthToken(true);
                    conn = TrustedGoogleMedia.open(dlUrl, authToken, totalWritten, true);
                    code = conn.getResponseCode();
                }
                if ((code == 400 || code == 401 || code == 403 || code == 404) && authToken != null) {
                    conn.disconnect();
                    conn = TrustedGoogleMedia.open(dlUrl, null, totalWritten, false);
                    code = conn.getResponseCode();
                    if (code < 400) {
                        preferPreAuth = false;
                    }
                }

                if (totalWritten > 0L && code == 416) {
                    long rangeTotal = ToolkitBatchPlanner.parseContentRangeTotal(conn.getHeaderField("Content-Range"));
                    if (rangeTotal > 0L && totalWritten >= rangeTotal) {
                        entry.expectedBytes = totalWritten;
                        return true;
                    }
                    if (fullRestartCount < 1) {
                        fullRestartCount++;
                        if (stageFile.exists()) stageFile.delete();
                        totalWritten = 0L;
                        existingLen = 0L;
                        serverTotal = -1L;
                        entry.bytesDownloaded = 0L;
                        continue;
                    }
                }
                if (code >= 400) {
                    throw new TrustedGoogleMedia.DownloadException(
                            (code == 401 || code == 403)
                                    ? TrustedGoogleMedia.Reason.AUTH_FAILED
                                    : TrustedGoogleMedia.Reason.HTTP_ERROR,
                            "HTTP " + code);
                }

                boolean appendMode = (totalWritten > 0L && code == 206);
                if (totalWritten > 0L && code != 206) {
                    if (fullRestartCount >= 1) {
                        throw new IOException("Server did not support range resume (HTTP " + code + ")");
                    }
                    fullRestartCount++;
                    totalWritten = 0L;
                    existingLen = 0L;
                    entry.bytesDownloaded = 0L;
                }

                long cl = conn.getContentLengthLong();
                if (!appendMode) {
                    if (cl > 0L) {
                        serverTotal = cl;
                        entry.expectedBytes = cl;
                    } else {
                        serverTotal = -1L;
                    }
                } else {
                    long rangeTotal = ToolkitBatchPlanner.parseContentRangeTotal(conn.getHeaderField("Content-Range"));
                    if (rangeTotal > 0L) {
                        serverTotal = rangeTotal;
                        entry.expectedBytes = rangeTotal;
                    } else if (cl > 0L && serverTotal <= 0L) {
                        serverTotal = totalWritten + cl;
                    }
                }

                long passBytes = 0L;
                try (InputStream in = conn.getInputStream();
                     FileOutputStream out = new FileOutputStream(stageFile, appendMode)) {
                    int len;
                    while ((len = in.read(buf)) > 0) {
                        if (stopRequested) {
                            out.flush();
                            entry.bytesDownloaded = totalWritten;
                            return false;
                        }
                        out.write(buf, 0, len);
                        totalWritten += len;
                        passBytes += len;
                        entry.bytesDownloaded = totalWritten;
                        sessionDownloadedDelta.addAndGet(len);
                    }
                    out.flush();
                }

                if (ToolkitBatchPlanner.isTransferComplete(totalWritten, serverTotal, true)) {
                    if (serverTotal <= 0L || totalWritten != entry.expectedBytes) {
                        entry.expectedBytes = totalWritten;
                    }
                    return true;
                }

                if (passBytes >= 65536L) {
                    sameItemResumes = 0;
                    consecutiveTimeouts.set(0);
                }
                if (sameItemResumes >= maxSameItemResumes) {
                    throw new IOException("Truncated download at " + totalWritten + " / " + serverTotal + " bytes");
                }
                sameItemResumes++;
                sleepInterruptibly(Math.min(4000L, 1000L * sameItemResumes));
            } catch (IOException ioe) {
                if (stopRequested) return false;
                if (ioe instanceof TrustedGoogleMedia.DownloadException) throw ioe;
                if (isTransientNetworkError(ioe)) {
                    if (sameItemResumes < maxSameItemResumes && totalWritten > existingLen) {
                        sameItemResumes++;
                        existingLen = totalWritten;
                        sleepInterruptibly(1500L);
                        continue;
                    }
                }
                throw ioe;
            } finally {
                conn.disconnect();
            }
        }
        return false;
    }

    private void enqueueForReuploadVerification(ExportSessionLedger.Entry entry) {
        boolean shouldCheck = false;
        synchronized (trashLock) {
            if (!awaitingReupload.contains(entry)) {
                awaitingReupload.add(entry);
            }
            if (awaitingReupload.size() >= SAFE_OFFLOAD_BATCH_SIZE) {
                shouldCheck = true;
            }
        }
        if (shouldCheck) {
            verifyAwaitingReuploads();
            flushTrashBatch(false);
        }
    }

    private static java.util.Map<String, String> publishedUrisByOriginal(List<ExportSessionLedger.Entry> entries) {
        java.util.Map<String, String> origToUri = new java.util.LinkedHashMap<>();
        for (ExportSessionLedger.Entry e : entries) {
            if (e.item.dedupKey != null && !e.item.dedupKey.isEmpty()
                    && e.publishedUri != null && !e.publishedUri.isEmpty()) {
                origToUri.put(e.item.dedupKey, e.publishedUri);
            }
        }
        return origToUri;
    }

    private void verifyAwaitingReuploads() {
        if (isOffloadStopped()) return;
        List<ExportSessionLedger.Entry> snapshot;
        synchronized (trashLock) {
            if (awaitingReupload.isEmpty()) return;
            snapshot = new ArrayList<>(awaitingReupload);
        }
        StorageScanner.AccountInfo account = ledger.toAccountInfo();
        if (account == null) return;

        java.util.Map<String, String> origToUri = publishedUrisByOriginal(snapshot);
        if (origToUri.isEmpty()) return;

        java.util.Set<String> verifiedKeys =
                StorageScanner.findVerifiedReuploadDedupKeys(appContext, account, origToUri);
        java.util.Map<String, String> copyKeysByOrig =
                StorageScanner.resolveExportedCopyDedupKeys(appContext, account, origToUri);

        List<String> keysToSchedule = new ArrayList<>();
        List<ExportSessionLedger.Entry> carryQueue = new ArrayList<>();
        java.util.Map<String, String> verifiedCopyByOrig = new java.util.HashMap<>();
        int activeWindowSize;
        boolean hasRemainingAwaiting;
        synchronized (trashLock) {
            for (ExportSessionLedger.Entry e : snapshot) {
                String origDk = e.item.dedupKey;
                String copyDk = origDk != null ? copyKeysByOrig.get(origDk) : null;
                if (origDk != null && verifiedKeys != null && verifiedKeys.contains(origDk)) {
                    if (copyDk != null && !copyDk.isEmpty()) {
                        activeManualUploads.remove(copyDk);
                        verifiedCopyByOrig.put(origDk, copyDk);
                    }
                    carryQueue.add(e);
                } else if (copyDk != null && !activeManualUploads.contains(copyDk)) {
                    keysToSchedule.add(copyDk);
                }
            }
            activeWindowSize = activeManualUploads.size();
        }

        for (ExportSessionLedger.Entry e : carryQueue) {
            String origDk = e.item.dedupKey;
            String copyDk = origDk != null ? verifiedCopyByOrig.get(origDk) : null;
            if (copyDk != null) {
                LibraryCarry.applyToCopy(appContext, account, e.item, copyDk);
            }
            synchronized (trashLock) {
                if (awaitingReupload.remove(e) && !e.isTrashed && !pendingTrashBatch.contains(e)) {
                    pendingTrashBatch.add(e);
                }
            }
        }

        if (!keysToSchedule.isEmpty()) {
            List<String> started = ManualBackupScheduler.startWindowed(
                    appContext, account.accountId, keysToSchedule, activeWindowSize);
            if (!started.isEmpty()) {
                synchronized (trashLock) {
                    activeManualUploads.addAll(started);
                }
            }
        }

        // Stopped while this pass was running: withdraw what it has just scheduled.
        if (isOffloadStopped()) {
            stopOffload();
            return;
        }

        synchronized (trashLock) {
            hasRemainingAwaiting = !awaitingReupload.isEmpty();
        }
        if (ledger.deleteFromCloudAfter && hasRemainingAwaiting) {
            SafeOffloadJobService.scheduleVerification(appContext);
        } else {
            SafeOffloadJobService.cancelVerification(appContext);
        }
    }

    /**
     * Runs one background verification + metadata carry + trash pass on persisted Safe Offload items.
     *
     * @return {@code true} if items still remain awaiting upload confirmation or trash retry.
     */
    public boolean verifyPendingSafeOffloadOnce() {
        if (!ledger.deleteFromCloudAfter || isOffloadStopped()) {
            SafeOffloadJobService.cancelVerification(appContext);
            return false;
        }
        List<ExportSessionLedger.Entry> all = ledger.getAllEntriesCopy();
        synchronized (trashLock) {
            for (ExportSessionLedger.Entry e : all) {
                if (e.isOffloadCandidate()
                        && !awaitingReupload.contains(e)
                        && !pendingTrashBatch.contains(e)) {
                    awaitingReupload.add(e);
                }
            }
        }
        verifyAwaitingReuploads();
        flushTrashBatch(true);
        synchronized (trashLock) {
            return !awaitingReupload.isEmpty() || !pendingTrashBatch.isEmpty();
        }
    }

    private void flushTrashBatch(boolean finalFlush) {
        while (!isOffloadStopped()) {
            List<ExportSessionLedger.Entry> batchToFlush = null;
            synchronized (trashLock) {
                if (!pendingTrashBatch.isEmpty()
                        && (finalFlush || pendingTrashBatch.size() >= SAFE_OFFLOAD_BATCH_SIZE)) {
                    int take = Math.min(SAFE_OFFLOAD_BATCH_SIZE, pendingTrashBatch.size());
                    batchToFlush = new ArrayList<>(pendingTrashBatch.subList(0, take));
                    pendingTrashBatch.subList(0, take).clear();
                }
            }
            if (batchToFlush == null) break;
            if (!commitTrashBatch(batchToFlush)) {
                // Stop flushing further chunks on failure; failed batch was returned for retry.
                break;
            }
        }
    }

    /**
     * Keeps only the entries whose uploaded copy is still there; the others wait for verification
     * again. An entry may sit in the trash queue until a batch fills up or a failed request is
     * retried, and its copy can be deleted meanwhile.
     */
    private List<ExportSessionLedger.Entry> keepStillVerified(StorageScanner.AccountInfo account,
                                                              List<ExportSessionLedger.Entry> queued) {
        java.util.Set<String> verifiedKeys = StorageScanner.findVerifiedReuploadDedupKeys(
                appContext, account, publishedUrisByOriginal(queued));
        List<ExportSessionLedger.Entry> verified = new ArrayList<>(queued.size());
        // Stopped meanwhile: the queues are emptied and get rebuilt from the ledger on resume.
        if (isOffloadStopped()) return verified;
        boolean returned = false;
        synchronized (trashLock) {
            for (ExportSessionLedger.Entry e : queued) {
                if (verifiedKeys.contains(e.item.dedupKey)) {
                    verified.add(e);
                } else if (!e.isTrashed && !awaitingReupload.contains(e)) {
                    awaitingReupload.add(e);
                    returned = true;
                }
            }
        }
        if (returned) SafeOffloadJobService.scheduleVerification(appContext);
        return verified;
    }

    private boolean commitTrashBatch(List<ExportSessionLedger.Entry> queued) {
        StorageScanner.AccountInfo account = ledger.toAccountInfo();
        if (account == null || queued.isEmpty()) return false;
        List<ExportSessionLedger.Entry> batch = keepStillVerified(account, queued);
        if (batch.isEmpty()) return true;
        List<StorageScanner.MediaItem> items = new ArrayList<>(batch.size());
        for (ExportSessionLedger.Entry e : batch) {
            items.add(e.item);
        }
        try {
            StorageScanner.ActionResult res = StorageScanner.executeDatabaseAction(appContext, account, "toTrash", items, null);
            if (res != null && res.success) {
                for (ExportSessionLedger.Entry e : batch) {
                    e.isTrashed = true;
                }
                ledger.markDirty();
                ledger.save(true);
                return true;
            }
            Logger.printInfo(() -> "Safe Offload trash batch failed (will retry): " + (res != null ? res.message : "null"));
        } catch (Throwable t) {
            Logger.printException(() -> "Safe Offload trash batch error (will retry)", t);
        }
        synchronized (trashLock) {
            for (int i = batch.size() - 1; i >= 0; i--) {
                ExportSessionLedger.Entry e = batch.get(i);
                if (!e.isTrashed && !pendingTrashBatch.contains(e)) {
                    pendingTrashBatch.add(0, e);
                }
            }
        }
        return false;
    }

    private void refreshAuthToken(boolean invalidateCurrent) {
        synchronized (tokenLock) {
            StorageScanner.AccountInfo acc = ledger.toAccountInfo();
            String accName = acc != null ? acc.accountName : null;
            try {
                if (invalidateCurrent && authToken != null) {
                    LocalCreationDownloader.invalidateAuthToken(appContext, authToken);
                }
                authToken = LocalCreationDownloader.getAuthToken(appContext, accName);
                lastTokenFetchMs = System.currentTimeMillis();
            } catch (Throwable t) {
                Logger.printInfo(() -> "Auth token refresh failed: " + t.getMessage());
            }
        }
    }

    private void waitUntilConnectivityRestored() {
        statusBannerNote = "Waiting for internet connection...";
        notifyProgress();
        while (!stopRequested) {
            sleepInterruptibly(3000L);
            if (stopRequested) break;
            if (isNetworkConnected(appContext) && canResolveHost()) {
                consecutiveTimeouts.set(0);
                statusBannerNote = "";
                notifyProgress();
                return;
            }
        }
    }

    private boolean canResolveHost() {
        try {
            return java.net.InetAddress.getByName("lh3.googleusercontent.com") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void updateSpeedAndThermals() {
        long now = System.currentTimeMillis();
        long deltaTotal = sessionDownloadedDelta.get();
        double speed = 0.0;
        synchronized (speedLock) {
            speedWindow.addLast(new long[]{now, deltaTotal});
            while (!speedWindow.isEmpty() && (now - speedWindow.peekFirst()[0]) > 8000L) {
                speedWindow.pollFirst();
            }
            if (speedWindow.size() >= 2) {
                long[] oldest = speedWindow.peekFirst();
                long[] newest = speedWindow.peekLast();
                long dBytes = newest[1] - oldest[1];
                long dMs = newest[0] - oldest[0];
                if (dMs > 0L) {
                    speed = (dBytes / (1024.0 * 1024.0)) / (dMs / 1000.0);
                }
            }
        }
        currentSpeedMBs = speed;
        thermalGovernor.update(appContext);
        updateDynamicConcurrency();
    }

    private void updateDynamicConcurrency() {
        int thermalCap = thermalGovernor.getTargetConcurrency();
        boolean metered = isMeteredConnection(appContext);
        int timeouts = consecutiveTimeouts.get();

        int target = MAX_SMALL_LANE_CONCURRENCY;
        if (metered) target = Math.min(target, 2);
        if (timeouts >= 4) target = 1;
        else if (timeouts >= 2) target = Math.min(target, 2);
        target = Math.max(1, Math.min(target, thermalCap));

        int prev = dynamicSmallLimit;
        dynamicSmallLimit = target;
        if (target > prev) {
            synchronized (queueLock) {
                queueLock.notifyAll();
            }
        }
    }

    private boolean ensureStageSpace(ExportSessionLedger.Entry entry) {
        try {
            File stage = ledger.getStageDir();
            StatFs sf = new StatFs(stage.getPath());
            long avail = sf.getAvailableBytes();
            long remainingForEntry = Math.max(0L, entry.expectedBytes - entry.bytesDownloaded);
            if (avail < remainingForEntry + MIN_STAGE_BUFFER_BYTES) {
                return false;
            }
            File ext = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
            if (ext != null && ext.exists()) {
                StatFs extSf = new StatFs(ext.getPath());
                if (extSf.getAvailableBytes() < Math.max(remainingForEntry, entry.expectedBytes) + (100L * 1024L * 1024L)) {
                    return false;
                }
            }
        } catch (Throwable ignored) {}
        return true;
    }

    private void notifyProgress() {
        if (listeners.isEmpty()) return;
        ExportSessionLedger.SessionSnapshot snap = getSnapshot();
        for (EngineListener l : listeners) {
            try {
                l.onProgressUpdated(snap);
            } catch (Throwable ignored) {}
        }
    }

    @SuppressLint("MissingPermission")
    public static boolean isNetworkConnected(Context context) {
        if (context == null) return true;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network net = cm.getActiveNetwork();
                if (net == null) return false;
                NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            }
            @SuppressWarnings("deprecation")
            android.net.NetworkInfo info = cm.getActiveNetworkInfo();
            @SuppressWarnings("deprecation")
            boolean connected = info != null && info.isConnected();
            return connected;
        } catch (Throwable ignored) {
            return true;
        }
    }

    @SuppressLint("MissingPermission")
    public static boolean isMeteredConnection(Context context) {
        if (context == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isTransientNetworkError(Throwable t) {
        for (Throwable cur = t; cur != null; cur = cur.getCause()) {
            if (cur instanceof UnknownHostException
                    || cur instanceof ConnectException
                    || cur instanceof NoRouteToHostException
                    || cur instanceof SocketTimeoutException
                    || cur instanceof SocketException
                    || cur instanceof EOFException
                    || cur instanceof SSLException) {
                return true;
            }
            String msg = cur.getMessage();
            if (msg != null && (msg.contains("No address associated with hostname")
                    || msg.contains("Connection refused")
                    || msg.contains("Network unreachable")
                    || msg.contains("Connection reset")
                    || msg.contains("Broken pipe")
                    || msg.contains("Software caused connection abort")
                    || msg.contains("Failed to connect to")
                    || msg.contains("timed out"))) {
                return true;
            }
        }
        return false;
    }

    public static String formatBytes(long b) {
        if (b >= 1024L * 1024L * 1024L) return String.format(Locale.US, "%.1f GB", b / (1024.0 * 1024.0 * 1024.0));
        if (b >= 1024L * 1024L) return String.format(Locale.US, "%.1f MB", b / (1024.0 * 1024.0));
        if (b >= 1024L) return String.format(Locale.US, "%d KB", b / 1024L);
        return b + " B";
    }

    public static String formatEta(long etaSec) {
        if (etaSec <= 0L) return "";
        if (etaSec >= 3600L) {
            long h = etaSec / 3600L;
            long m = (etaSec % 3600L) / 60L;
            return "~" + h + "h " + m + "m left";
        }
        if (etaSec >= 60L) return "~" + (etaSec / 60L) + "m left";
        return "~" + etaSec + "s left";
    }

    /**
     * Produces plain-language notification lines without CPU temperature or worker telemetry.
     */
    public static String[] formatNotificationText(ExportSessionLedger.SessionSnapshot snap) {
        int remaining = snap.pendingCount + snap.activeCount;
        String speedStr = snap.speedMBs >= 0.1 ? String.format(Locale.US, "%.1f MB/s", snap.speedMBs) : "";
        String etaStr = formatEta(snap.etaSeconds);
        String failStr = snap.failedCount > 0 ? (" • " + snap.failedCount + " failed") : "";

        String title;
        if (snap.state == ExportSessionLedger.SessionState.PAUSED) {
            title = "Export paused • " + remaining + " left";
        } else if (snap.statusNote != null && !snap.statusNote.isEmpty()) {
            title = snap.statusNote + " • " + remaining + " left";
        } else {
            String prefix = snap.deleteFromCloudAfter ? "Safe Offload" : "Downloading";
            title = prefix + " • " + remaining + " left"
                    + (speedStr.isEmpty() ? "" : " • " + speedStr)
                    + failStr;
        }

        String summary = snap.doneCount + " / " + snap.totalCount
                + " (" + formatBytes(snap.downloadedBytes) + " / " + formatBytes(snap.totalEstimatedBytes) + ")"
                + (etaStr.isEmpty() ? "" : " • " + etaStr);

        StringBuilder expanded = new StringBuilder();
        expanded.append("Progress: ").append(snap.doneCount).append(" / ").append(snap.totalCount)
                .append(" (").append(formatBytes(snap.downloadedBytes))
                .append(" / ").append(formatBytes(snap.totalEstimatedBytes)).append(")");
        if (!speedStr.isEmpty() || !etaStr.isEmpty()) {
            expanded.append("\nSpeed: ").append(speedStr.isEmpty() ? "Measuring..." : speedStr);
            if (!etaStr.isEmpty()) expanded.append(" • ").append(etaStr);
        }
        if (snap.deleteFromCloudAfter && snap.trashedCount > 0) {
            expanded.append("\nCloud freed: ").append(snap.trashedCount).append(" items");
        }
        if (snap.statusNote != null && !snap.statusNote.isEmpty()) {
            expanded.append("\nStatus: ").append(snap.statusNote);
        }
        if (snap.activeEntries != null && !snap.activeEntries.isEmpty()) {
            int shown = 0;
            for (ExportSessionLedger.EntrySnapshot ae : snap.activeEntries) {
                if (shown >= 3) break;
                if (ae.isLarge || ae.totalBytes >= 10L * 1024L * 1024L || snap.activeEntries.size() == 1) {
                    int pct = ae.totalBytes > 0L ? (int) Math.min(100L, (ae.bytesDownloaded * 100L) / ae.totalBytes) : 0;
                    String lineName = ae.filename.length() > 28
                            ? ae.filename.substring(0, 13) + "…" + ae.filename.substring(ae.filename.length() - 12)
                            : ae.filename;
                    expanded.append("\n• ").append(lineName)
                            .append(" • ").append(formatBytes(ae.bytesDownloaded));
                    if (ae.totalBytes > 0L) {
                        expanded.append(" / ").append(formatBytes(ae.totalBytes)).append(" (").append(pct).append("%)");
                    }
                    shown++;
                }
            }
        }
        return new String[]{title, summary, expanded.toString()};
    }

    private static String safeMsg(Throwable t) {
        if (t == null) return "Unknown error";
        String m = t.getMessage();
        return (m != null && !m.isEmpty()) ? m : t.getClass().getSimpleName();
    }

    private static void sleepInterruptibly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {}
    }
}
