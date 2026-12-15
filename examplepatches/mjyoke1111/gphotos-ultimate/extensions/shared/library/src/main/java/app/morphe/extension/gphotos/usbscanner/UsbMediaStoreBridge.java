package app.morphe.extension.gphotos.usbscanner;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.text.TextUtils;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Runtime MediaStore compatibility bridge for Google Photos.
 * - Passthrough mode by default (zero SQLite overhead until a USB/SAF/custom folder is added
 *   or "Always mirror MediaStore" is enabled).
 * - Instant USB mount/unmount detection via StorageVolumeCallback (API 30+) + media broadcasts.
 * - Strict LRU cache eviction (256 MB default) for SAF materialization fallback.
 * - Settings entry hook to launch UsbScannerActivity directly from Google Photos Settings.
 */
public final class UsbMediaStoreBridge {

    private static final ThreadLocal<Integer> INTERNAL_QUERY_DEPTH = new ThreadLocal<Integer>() {
        @Override
        protected Integer initialValue() {
            return 0;
        }
    };

    private static final long RESUME_SCAN_DEBOUNCE_MS = 30_000L;
    private static final long RESUME_SCAN_SETTLE_DELAY_MS = 1_500L;
    private static final long EJECT_GRACE_DELAY_MS = 6_000L;
    private static final long FINGERPRINT_MARKER_TTL_MS = 5_000L;
    private static final long COOL_NORMAL_BPS = 20L * 1024L * 1024L;        // Cool: 20 MB/s
    private static final long COOL_WARM_BPS = 12L * 1024L * 1024L;          // Cool (moderate thermal): 12 MB/s
    private static final long COOL_HOT_BPS = 6L * 1024L * 1024L;            // Cool (severe thermal): 6 MB/s
    private static final long BALANCED_NORMAL_BPS = 35L * 1024L * 1024L;    // Balanced: 35 MB/s (default)
    private static final long BALANCED_WARM_BPS = 20L * 1024L * 1024L;      // Balanced (moderate thermal): 20 MB/s
    private static final long BALANCED_HOT_BPS = 10L * 1024L * 1024L;       // Balanced (severe thermal): 10 MB/s
    private static final long COOL_MODE_PACE_CHUNK_BYTES = 256L * 1024L;    // Smooth 256 KB pacing window
    private static final long BREATHER_EVERY_BYTES = 24L * 1024L * 1024L;   // Brief breather every 24 MB read
    private static final long BREATHER_NORMAL_MS = 20L;                     // 20ms breather (40ms warm, 80ms hot)
    private static final long THERMAL_CACHE_TTL_MS = 5_000L;
    private static final int SHA1_FLUSH_BATCH_THRESHOLD = 50;

    private static final ThreadLocal<Long> FINGERPRINT_STREAM_ID = new ThreadLocal<>();
    private static final ThreadLocal<Long> FINGERPRINT_STREAM_TS = new ThreadLocal<>();
    private static final ThreadLocal<Integer> ON_DEMAND_FINGERPRINT_DEPTH = new ThreadLocal<Integer>() {
        @Override
        protected Integer initialValue() {
            return 0;
        }
    };
    private static final Semaphore FINGERPRINT_USB_LOCK = new Semaphore(1, true);
    private static final int MAX_PENDING_SHA1_WRITES = 512;
    private static final class Sha1WriteQueue {
        final ConcurrentHashMap<Long, byte[]> pending = new ConcurrentHashMap<>();
    }
    private static final Sha1WriteQueue SHA1_QUEUE = new Sha1WriteQueue();
    private static final Set<Long> PENDING_SHA1_NEW_IDS = ConcurrentHashMap.newKeySet();
    private static final AtomicBoolean SHA1_FLUSH_SCHEDULED = new AtomicBoolean(false);
    private static final AtomicLong SHA1_CACHE_HITS = new AtomicLong(0L);
    private static final AtomicLong BYTES_SINCE_BREATHER = new AtomicLong(0L);

    private static final String PHOTOS_BACKUP_PREFS = "photos.backup.backup_prefs";
    private static final String KEY_BACKUP_LOCAL_FOLDERS = "photos.backup.backup_local_folders";
    private static final String KEY_BACKUP_ACCOUNT_ID = "photos.backup.account_id";
    private static final long BACKUP_PREFS_CACHE_TTL_MS = 3_000L;

    private static volatile Set<Integer> cachedBackupBuckets = Collections.emptySet();
    private static volatile boolean cachedMainBackupEnabled = false;
    private static volatile long cachedBackupPrefsTsMs = 0L;
    private static SharedPreferences.OnSharedPreferenceChangeListener backupPrefsListener;

    private static volatile int cachedThermalStatus = 0;
    private static volatile long cachedThermalTimestampMs = 0L;

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final AtomicBoolean RECEIVER_REGISTERED = new AtomicBoolean(false);
    private static final AtomicBoolean SCAN_IN_PROGRESS = new AtomicBoolean(false);
    private static final AtomicBoolean SCAN_SCHEDULED = new AtomicBoolean(false);
    private static final AtomicLong COMPLETED_SCAN_COUNT = new AtomicLong(0L);
    private static final AtomicLong LAST_SCAN_TIMESTAMP_MS = new AtomicLong(0L);
    private static final AtomicLong DRAIN_NUDGE_TOKEN = new AtomicLong(0L);
    private static final ConcurrentHashMap<String, ScheduledFuture<?>> PENDING_EJECTS = new ConcurrentHashMap<>();

    private static volatile Context appContext;
    private static volatile ScheduledExecutorService executor;

    private UsbMediaStoreBridge() {
    }

    /**
     * Fixes Google Photos' O(N^2) SQLite query planner bug in LOAD_COLLECTIONS_TAB_DEVICE_FOLDERS:
     * Rewrites "JOIN local_media LatestItem" -> "CROSS JOIN local_media LatestItem" so SQLite
     * executes the Bounds subquery ONCE (outer loop = ~3 buckets) instead of re-executing Bounds
     * 10,644 times (~113M row scans / 4-minute skeleton freeze!).
     */
    public static String optimizeDeviceFoldersSql(String sql) {
        if (sql == null) return null;
        if (sql.contains("AS Bounds")
                && sql.contains("JOIN local_media LatestItem")
                && !sql.contains("CROSS JOIN local_media LatestItem")) {
            return sql.replace("JOIN local_media LatestItem", "CROSS JOIN local_media LatestItem");
        }
        return sql;
    }

    /**
     * Entry-point hook for Google Photos' FingerprintScanner (`aoqz.c`):
     * If a 20-byte SHA-1 fingerprint is already persisted in `morphe_usb_media_scanner.db` for this
     * unchanged USB/SAF file, populates ContentValues directly in RAM (<0.01ms, 0 USB bytes read)
     * and returns true so FingerprintScanner skips reading the USB pendrive completely.
     */
    public static boolean tryPopulateCachedFingerprint(Uri uri, ContentValues cv) {
        Context ctx = appContext;
        if (ctx == null || uri == null || cv == null || !isMediaStoreUri(uri) || !UsbScannerConfig.isScannerActive(ctx)) {
            return false;
        }
        long id = parseMediaStoreId(uri);
        if (id < UsbScannerConfig.SYNTHETIC_ID_BASE) {
            return false;
        }
        try {
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
            UsbScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
            if (rec == null) rec = db.getRecordById(id);
            if (rec != null && rec.isDeleted == 0 && rec.sizeBytes > 0L
                    && rec.sha1Fingerprint != null && rec.sha1Fingerprint.length == 20) {
                cv.put("fingerprint", rec.sha1Fingerprint);
                cv.put("fingerprint_size", rec.sizeBytes);
                if (Build.VERSION.SDK_INT >= 30 && rec.generationModified > 0L) {
                    cv.put("fingerprint_generation_modified", rec.generationModified);
                }
                long hits = SHA1_CACHE_HITS.incrementAndGet();
                if (hits == 1L || (hits % 1000L) == 0L) {
                    Log.i(UsbScannerConfig.TAG, "SHA-1 cache hits=" + hits + " (0 USB bytes read for cached items)");
                }
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Exit-point hook for Google Photos' FingerprintScanner (`aoqz.c`):
     * Persists freshly computed 20-byte SHA-1 fingerprints for USB/SAF items into SQLite (batched)
     * so replugging the USB drive never re-reads or overheats the pendrive.
     */
    public static void onFingerprintComputed(Uri uri, ContentValues cv) {
        FINGERPRINT_STREAM_ID.remove();
        FINGERPRINT_STREAM_TS.remove();
        Context ctx = appContext;
        if (ctx == null || uri == null || cv == null || !isMediaStoreUri(uri) || !UsbScannerConfig.isScannerActive(ctx)) {
            return;
        }
        long id = parseMediaStoreId(uri);
        if (id < UsbScannerConfig.SYNTHETIC_ID_BASE) {
            return;
        }
        try {
            byte[] fp = cv.getAsByteArray("fingerprint");
            if (fp == null || fp.length != 20) return;

            UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
            UsbScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
            if (rec == null || rec.isDeleted != 0 || rec.sourceType == UsbScannerDatabase.SOURCE_NATIVE_MEDIASTORE) {
                return;
            }
            Long fpSize = cv.getAsLong("fingerprint_size");
            if (fpSize != null && fpSize > 0L && rec.sizeBytes > 0L && fpSize != rec.sizeBytes) {
                return;
            }

            boolean wasUnhashed = (rec.sha1Fingerprint == null || rec.sha1Fingerprint.length != 20);
            byte[] copy = Arrays.copyOf(fp, 20);
            rec.sha1Fingerprint = copy;
            SHA1_QUEUE.pending.put(id, copy);
            if (wasUnhashed) {
                PENDING_SHA1_NEW_IDS.add(id);
            }
            if (SHA1_QUEUE.pending.size() >= MAX_PENDING_SHA1_WRITES) {
                flushPendingSha1Writes(ctx);
            } else {
                scheduleSha1CacheFlush(ctx);
            }
        } catch (Throwable ignored) {
        }
    }

    public static long getSha1CacheHits() {
        return SHA1_CACHE_HITS.get();
    }

    private static void scheduleSha1CacheFlush(Context ctx) {
        ensureSchedulerStarted();
        if (SHA1_QUEUE.pending.size() >= SHA1_FLUSH_BATCH_THRESHOLD) {
            if (SHA1_FLUSH_SCHEDULED.compareAndSet(false, true)) {
                executor.execute(() -> flushPendingSha1Writes(ctx));
            }
            return;
        }
        if (SHA1_FLUSH_SCHEDULED.compareAndSet(false, true)) {
            executor.schedule(() -> flushPendingSha1Writes(ctx), 2L, TimeUnit.SECONDS);
        }
    }

    private static void flushPendingSha1Writes(Context ctx) {
        SHA1_FLUSH_SCHEDULED.set(false);
        if (ctx == null || SHA1_QUEUE.pending.isEmpty()) return;
        Map<Long, byte[]> batch = new HashMap<>();
        Set<Long> newIds = new HashSet<>();
        for (Map.Entry<Long, byte[]> e : SHA1_QUEUE.pending.entrySet()) {
            Long id = e.getKey();
            byte[] removed = SHA1_QUEUE.pending.remove(id);
            if (removed != null) {
                batch.put(id, removed);
                if (PENDING_SHA1_NEW_IDS.remove(id)) {
                    newIds.add(id);
                }
            }
        }
        if (!batch.isEmpty()) {
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
            int bumped = db.updateSha1FingerprintsBatch(batch, newIds);
            if (bumped > 0) {
                db.rebuildSnapshotIfDirty();
                // Trigger Google Photos AllPhotosScan on these newly hashed IDs so local_media
                // immediately flips fake:<id> -> real dedup_key (instant Back up now!).
                if (SHA1_QUEUE.pending.isEmpty() && bumped < SHA1_FLUSH_BATCH_THRESHOLD) {
                    UsbMediaScannerEngine.notifyMediaStoreObserversNow(ctx.getContentResolver());
                } else {
                    UsbMediaScannerEngine.notifyMediaStoreObserversThrottled(ctx.getContentResolver(), 4_000L);
                }
            }
        }
        if (!SHA1_QUEUE.pending.isEmpty()) {
            scheduleSha1CacheFlush(ctx);
        }
    }

    private static boolean consumeFingerprintStreamMarker(long id) {
        Long markedId = FINGERPRINT_STREAM_ID.get();
        Long markedTs = FINGERPRINT_STREAM_TS.get();
        FINGERPRINT_STREAM_ID.remove();
        FINGERPRINT_STREAM_TS.remove();
        if (markedId == null || markedTs == null || markedId != id) {
            return false;
        }
        return (SystemClock.elapsedRealtime() - markedTs) <= FINGERPRINT_MARKER_TTL_MS;
    }

    private static int getCurrentThermalStatusCached(Context ctx) {
        if (Build.VERSION.SDK_INT < 29 || ctx == null) return 0;
        long now = SystemClock.elapsedRealtime();
        if (cachedThermalTimestampMs > 0L && (now - cachedThermalTimestampMs) < THERMAL_CACHE_TTL_MS) {
            return cachedThermalStatus;
        }
        int status = 0;
        try {
            PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                status = pm.getCurrentThermalStatus();
            }
        } catch (Throwable ignored) {
        }
        cachedThermalStatus = status;
        cachedThermalTimestampMs = now;
        return status;
    }

    private static long getCoolModeBytesPerSec(Context ctx) {
        int mode = UsbScannerConfig.getHashingSpeedMode(ctx);
        if (mode == UsbScannerConfig.HASHING_MODE_FAST) {
            return Long.MAX_VALUE;
        }
        int thermal = getCurrentThermalStatusCached(ctx);
        if (mode == UsbScannerConfig.HASHING_MODE_COOL) {
            if (thermal >= 3) return COOL_HOT_BPS;
            if (thermal >= 2) return COOL_WARM_BPS;
            return COOL_NORMAL_BPS;
        }
        // HASHING_MODE_BALANCED (default)
        if (thermal >= 3) return BALANCED_HOT_BPS;
        if (thermal >= 2) return BALANCED_WARM_BPS;
        return BALANCED_NORMAL_BPS;
    }

    /**
     * Single-stream paced InputStream used ONLY for background FingerprintScanner SHA-1 reads
     * on USB/external drives when Hashing Speed is Cool or Balanced. Uses byte-based breathers
     * (every 24 MB read) instead of per-file sleeps so thousands of small photos hash fast while
     * keeping drive temperature nominal. Viewing, playback, thumbnails & uploads stay full speed.
     */
    private static final class CoolModeInputStream extends FilterInputStream {
        private final Context ctx;
        private final Semaphore lock;
        private final AtomicBoolean released = new AtomicBoolean(false);
        private long windowStartMs;
        private long windowBytes;

        CoolModeInputStream(InputStream in, Context ctx, Semaphore lock) {
            super(in);
            this.ctx = ctx;
            this.lock = lock;
            this.windowStartMs = SystemClock.elapsedRealtime();
        }

        @Override
        public int read() throws IOException {
            int b = super.read();
            if (b >= 0) paceBytes(1);
            return b;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int n = super.read(b, off, len);
            if (n > 0) paceBytes(n);
            return n;
        }

        private void paceBytes(int n) {
            windowBytes += n;
            long accumBreather = BYTES_SINCE_BREATHER.addAndGet(n);
            if (windowBytes < COOL_MODE_PACE_CHUNK_BYTES) {
                return;
            }
            long bps = getCoolModeBytesPerSec(ctx);
            if (bps != Long.MAX_VALUE) {
                long expectedMs = (windowBytes * 1000L) / bps;
                long now = SystemClock.elapsedRealtime();
                long elapsedMs = Math.max(0L, now - windowStartMs);
                long sleepMs = expectedMs > elapsedMs ? Math.min(expectedMs - elapsedMs, 400L) : 0L;
                if (accumBreather >= BREATHER_EVERY_BYTES) {
                    BYTES_SINCE_BREATHER.set(0L);
                    int thermal = getCurrentThermalStatusCached(ctx);
                    long breather = thermal >= 3 ? (BREATHER_NORMAL_MS * 4L)
                            : (thermal >= 2 ? (BREATHER_NORMAL_MS * 2L) : BREATHER_NORMAL_MS);
                    sleepMs += breather;
                }
                if (sleepMs > 0L) {
                    try {
                        Thread.sleep(sleepMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
            windowBytes = 0L;
            windowStartMs = SystemClock.elapsedRealtime();
        }

        @Override
        public void close() throws IOException {
            try {
                super.close();
            } finally {
                releasePermit();
            }
        }

        private void releasePermit() {
            if (!released.compareAndSet(false, true)) return;
            lock.release();
        }

        @Override
        protected void finalize() throws Throwable {
            try {
                releasePermit();
            } finally {
                super.finalize();
            }
        }
    }

    public static void enterOnDemandFingerprint() {
        ON_DEMAND_FINGERPRINT_DEPTH.set(ON_DEMAND_FINGERPRINT_DEPTH.get() + 1);
    }

    public static void exitOnDemandFingerprint() {
        int d = ON_DEMAND_FINGERPRINT_DEPTH.get();
        ON_DEMAND_FINGERPRINT_DEPTH.set(Math.max(0, d - 1));
    }

    public static boolean isInOnDemandFingerprint() {
        return ON_DEMAND_FINGERPRINT_DEPTH.get() > 0;
    }

    private static void refreshBackupFolderCache(Context ctx, boolean force) {
        if (ctx == null) return;
        long now = SystemClock.elapsedRealtime();
        if (!force && cachedBackupPrefsTsMs > 0L && (now - cachedBackupPrefsTsMs) < BACKUP_PREFS_CACHE_TTL_MS) {
            return;
        }
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PHOTOS_BACKUP_PREFS, Context.MODE_PRIVATE);
            Set<String> raw = prefs.getStringSet(KEY_BACKUP_LOCAL_FOLDERS, null);
            Set<Integer> parsed = new HashSet<>();
            if (raw != null) {
                for (String s : raw) {
                    if (TextUtils.isEmpty(s)) continue;
                    try {
                        parsed.add(Integer.parseInt(s.trim()));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            boolean mainEnabled = prefs.getInt(KEY_BACKUP_ACCOUNT_ID, -1) >= 0;
            cachedBackupBuckets = Collections.unmodifiableSet(parsed);
            cachedMainBackupEnabled = mainEnabled;
            cachedBackupPrefsTsMs = now;
        } catch (Throwable ignored) {
        }
    }

    public static Set<Integer> getBackupEnabledBucketIds(Context ctx) {
        refreshBackupFolderCache(ctx, false);
        return cachedBackupBuckets;
    }

    public static boolean isMainBackupEnabled(Context ctx) {
        refreshBackupFolderCache(ctx, false);
        return cachedMainBackupEnabled;
    }

    private static boolean isRecordBackupEnabled(Context ctx, UsbScannerDatabase.ScannedMediaRecord rec) {
        if (ctx == null || rec == null) return false;
        refreshBackupFolderCache(ctx, false);
        if (cachedBackupBuckets.contains(rec.bucketId)) {
            return true;
        }
        return cachedMainBackupEnabled
                && rec.relativePath != null
                && rec.relativePath.toLowerCase(Locale.US).contains("dcim/camera");
    }

    private static void registerBackupPrefsListener(Context ctx) {
        if (ctx == null) return;
        refreshBackupFolderCache(ctx, true);
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PHOTOS_BACKUP_PREFS, Context.MODE_PRIVATE);
            if (backupPrefsListener != null) return;
            backupPrefsListener = (sp, key) -> {
                if (!KEY_BACKUP_LOCAL_FOLDERS.equals(key) && !KEY_BACKUP_ACCOUNT_ID.equals(key)) {
                    return;
                }
                Set<Integer> prevBuckets = cachedBackupBuckets;
                refreshBackupFolderCache(ctx, true);
                Set<Integer> nowBuckets = cachedBackupBuckets;
                Set<Integer> newlyEnabled = new HashSet<>();
                for (Integer b : nowBuckets) {
                    if (!prevBuckets.contains(b)) {
                        newlyEnabled.add(b);
                    }
                }
                if (!newlyEnabled.isEmpty() && UsbScannerConfig.isScannerActive(ctx)) {
                    Log.i(UsbScannerConfig.TAG, "Backup enabled for folder bucket(s): " + newlyEnabled + " -> triggering SHA-1 hash");
                    triggerHashForBuckets(ctx, newlyEnabled);
                }
            };
            prefs.registerOnSharedPreferenceChangeListener(backupPrefsListener);
        } catch (Throwable t) {
            Log.w(UsbScannerConfig.TAG, "Could not register backup folder listener", t);
        }
    }

    public static void triggerHashForBuckets(Context ctx, Set<Integer> bucketIds) {
        if (ctx == null) return;
        ensureSchedulerStarted();
        executor.execute(() -> {
            try {
                UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
                int bumped = db.bumpUnhashedExternalGenerations(bucketIds);
                if (bumped > 0) {
                    db.rebuildSnapshotIfDirty();
                    Log.i(UsbScannerConfig.TAG, "Nudged " + bumped + " unhashed external item(s) for SHA-1 fingerprinting");
                    UsbMediaScannerEngine.notifyMediaStoreObserversNow(ctx.getContentResolver());
                }
            } catch (Throwable t) {
                Log.w(UsbScannerConfig.TAG, "Failed nudging unhashed items for SHA-1", t);
            }
        });
    }

    /**
     * Enables SHA-1 content fingerprinting (dedup_key) for SAF/USB OTG media on Android 11-17.
     * When "Only hash backed-up folders" is ON, background bulk scans skip unbacked-up USB folders
     * (0 USB bytes read, 0 heat!), while single-item on-demand "Back up now" requests (`aorr.B`)
     * are ALWAYS allowed so individual backup works immediately in any folder.
     */
    public static String resolveFingerprintPath(Uri uri, String existingPath) {
        Context ctx = appContext;
        if (ctx == null || uri == null || !isMediaStoreUri(uri) || !UsbScannerConfig.isScannerActive(ctx)) {
            return existingPath;
        }
        long id = parseMediaStoreId(uri);
        if (id < UsbScannerConfig.SYNTHETIC_ID_BASE) {
            return existingPath;
        }
        try {
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
            UsbScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
            if (rec == null) rec = db.getRecordById(id);
            if (rec != null && rec.isDeleted == 0 && rec.sizeBytes > 0L) {
                // Smart folder filter: during background bulk scans, skip unbacked-up USB folders!
                if (UsbScannerConfig.isHashOnlyBackedUpFoldersEnabled(ctx)
                        && !isInOnDemandFingerprint()
                        && !isRecordBackupEnabled(ctx, rec)) {
                    return null;
                }
                FINGERPRINT_STREAM_ID.set(id);
                FINGERPRINT_STREAM_TS.set(SystemClock.elapsedRealtime());
                if (!TextUtils.isEmpty(existingPath)) {
                    return existingPath;
                }
                return !TextUtils.isEmpty(rec.dataPath) ? rec.dataPath : uri.toString();
            }
        } catch (Throwable ignored) {
        }
        return existingPath;
    }

    /**
     * Fixes Android 11-17 USB OTG `local_media.size_bytes = 0` in AllPhotosScanConsumer (`baul`),
     * which calls `new File(_data).length()` on virtual `/storage/<UUID>/...` paths that have no
     * FUSE mount. When `size_bytes == 0`, Android 14+ `UserInitBackupScheduler` (`ujj`) computes
     * `totalBytes == 0` and refuses to schedule `UserInitiatedBackupJobService` (immediate backup!).
     */
    public static long resolveFileLength(File file) {
        if (file == null) return 0L;
        long len = file.length();
        if (len > 0L) return len;
        Context ctx = appContext;
        if (ctx == null || !UsbScannerConfig.isScannerActive(ctx)) return len;
        try {
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
            long dbLen = db.getSizeBytesByDataPathFast(file.getPath());
            if (dbLen > 0L) return dbLen;
        } catch (Throwable ignored) {
        }
        return len;
    }

    // ==================== Settings Integration Hooks ====================

    // ==================== Lifecycle & Internal Guard ====================

    public static void enterInternalQuery() {
        INTERNAL_QUERY_DEPTH.set(INTERNAL_QUERY_DEPTH.get() + 1);
    }

    public static void exitInternalQuery() {
        int d = INTERNAL_QUERY_DEPTH.get();
        INTERNAL_QUERY_DEPTH.set(Math.max(0, d - 1));
    }

    public static boolean isInInternalQuery() {
        return INTERNAL_QUERY_DEPTH.get() > 0;
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = (app != null) ? app : context;

        if (INITIALIZED.compareAndSet(false, true)) {
            Log.i(UsbScannerConfig.TAG, "Initializing Morphe External Storage & USB Media Scanner");
            registerReceiversAndVolumeCallback(appContext);
            registerBackupPrefsListener(appContext);
            ensureSchedulerStarted();
            if (UsbScannerConfig.isScannerActive(appContext)) {
                triggerDelayedAsyncScan(false, 500L);
            }
        }
    }

    public static void onActivityStarted(Activity activity) {
        if (activity == null) return;
        init(activity);
        UsbScannerConfig.invalidateCache();
        if (!UsbScannerConfig.isScannerActive(appContext)) {
            return;
        }
        if (UsbMediaScannerEngine.PROGRESS.enriching) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - LAST_SCAN_TIMESTAMP_MS.get() > RESUME_SCAN_DEBOUNCE_MS) {
            triggerDelayedAsyncScan(false, RESUME_SCAN_SETTLE_DELAY_MS);
        }
    }

    public static boolean checkMediaReadPermission(boolean originalGranted) {
        Context ctx = appContext;
        if (ctx == null) return originalGranted;
        if (originalGranted) return true;
        return UsbScannerConfig.isScannerActive(ctx) && UsbScannerConfig.hasAnyMediaAccess(ctx);
    }

    public static void triggerAsyncScan(final boolean forceFullExif) {
        triggerDelayedAsyncScan(forceFullExif, 0L);
    }

    public static void triggerDelayedAsyncScan(final boolean forceFullExif, long delayMs) {
        DRAIN_NUDGE_TOKEN.incrementAndGet(); // Cancel any pending post-eject drain nudges
        ensureSchedulerStarted();
        if (delayMs > 0L) {
            if (!SCAN_SCHEDULED.compareAndSet(false, true)) return;
            executor.schedule(() -> {
                SCAN_SCHEDULED.set(false);
                runScanInternal(forceFullExif);
            }, delayMs, TimeUnit.MILLISECONDS);
            return;
        }
        executor.execute(() -> runScanInternal(forceFullExif));
    }

    private static void runScanInternal(boolean forceFullExif) {
        Context ctx = appContext;
        if (ctx == null) return;
        if (!UsbScannerConfig.isScannerActive(ctx)) {
            UsbMediaScannerEngine.PROGRESS.phase = "Passthrough (no USB/custom folder)";
            return;
        }
        if (!SCAN_IN_PROGRESS.compareAndSet(false, true)) {
            return;
        }
        try {
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
            UsbMediaScannerEngine engine = new UsbMediaScannerEngine(db);
            engine.runFastPhase1Scan(ctx, ctx.getContentResolver(), forceFullExif);
            LAST_SCAN_TIMESTAMP_MS.set(System.currentTimeMillis());
            COMPLETED_SCAN_COUNT.incrementAndGet();
        } catch (Throwable t) {
            Log.e(UsbScannerConfig.TAG, "Background USB media scan failed", t);
        } finally {
            SCAN_IN_PROGRESS.set(false);
        }
    }

    private static void ensureInitialScanIfBackgroundThread(boolean mainThread) {
        if (COMPLETED_SCAN_COUNT.get() > 0L) return;
        if (!mainThread && appContext != null) {
            runScanInternal(false);
        } else {
            triggerDelayedAsyncScan(false, RESUME_SCAN_SETTLE_DELAY_MS);
        }
    }

    // ==================== ContentResolver Query Hooks ====================

    public static Cursor query(
            ContentResolver resolver, Uri uri, String[] projection,
            String selection, String[] selectionArgs, String sortOrder
    ) {
        return query(resolver, uri, projection, selection, selectionArgs, sortOrder, null);
    }

    public static Cursor query(
            ContentResolver resolver, Uri uri, String[] projection,
            String selection, String[] selectionArgs, String sortOrder,
            CancellationSignal cancellationSignal
    ) {
        if (resolver == null) return null;
        Context ctx = appContext;
        if (isInInternalQuery() || !isMediaStoreUri(uri) || ctx == null || !UsbScannerConfig.isScannerActive(ctx)) {
            return resolver.query(uri, projection, selection, selectionArgs, sortOrder, cancellationSignal);
        }
        if (!UsbScannerConfig.hasAnyMediaAccess(ctx)) {
            return new MatrixCursor(projection != null ? projection : new String[0]);
        }

        boolean mainThread = UsbScannerConfig.isMainThread();
        ensureInitialScanIfBackgroundThread(mainThread);
        UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);

        if (mainThread) {
            return db.queryMediaStoreNonBlocking(uri, projection, selection, selectionArgs,
                    sortOrder, null, false, false);
        }

        Cursor safMaterialized = maybeMaterializeSafDataCursor(ctx, resolver, db, uri, projection);
        if (safMaterialized != null) return safMaterialized;

        return db.queryMediaStore(uri, projection, selection, selectionArgs,
                sortOrder, null, false, false);
    }

    public static Cursor query(
            ContentResolver resolver, Uri uri, String[] projection,
            Bundle queryArgs, CancellationSignal cancellationSignal
    ) {
        if (resolver == null) return null;
        Context ctx = appContext;
        if (isInInternalQuery() || !isMediaStoreUri(uri) || ctx == null || !UsbScannerConfig.isScannerActive(ctx)) {
            if (Build.VERSION.SDK_INT >= 26) {
                return resolver.query(uri, projection, queryArgs, cancellationSignal);
            }
            return resolver.query(uri, projection, null, null, null, cancellationSignal);
        }
        if (!UsbScannerConfig.hasAnyMediaAccess(ctx)) {
            return new MatrixCursor(projection != null ? projection : new String[0]);
        }

        boolean mainThread = UsbScannerConfig.isMainThread();
        ensureInitialScanIfBackgroundThread(mainThread);
        UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);

        if (mainThread) {
            return db.queryMediaStoreWithBundleNonBlocking(uri, projection, queryArgs);
        }

        Cursor safMaterialized = maybeMaterializeSafDataCursor(ctx, resolver, db, uri, projection);
        if (safMaterialized != null) return safMaterialized;

        return db.queryMediaStoreWithBundle(uri, projection, queryArgs);
    }

    // ==================== ContentResolver Stream & Descriptor Hooks ====================

    public static InputStream openInputStream(ContentResolver resolver, Uri uri) throws FileNotFoundException {
        if (resolver == null) throw new FileNotFoundException("ContentResolver is null");
        Context ctx = appContext;
        if (!isInInternalQuery() && isMediaStoreUri(uri) && ctx != null && UsbScannerConfig.isScannerActive(ctx)) {
            long id = parseMediaStoreId(uri);
            if (id > 0L) {
                boolean coolModeHash = consumeFingerprintStreamMarker(id)
                        && UsbScannerConfig.isCoolModeHashingEnabled(ctx);
                UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
                UsbScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
                if (rec == null) rec = db.getRecordById(id);
                if (rec != null && rec.isDeleted == 0) {
                    if (!TextUtils.isEmpty(rec.realFilePath)) {
                        File f = new File(rec.realFilePath);
                        if (f.isFile() && f.canRead()) {
                            return openPossiblyCoolStream(ctx, coolModeHash, () -> new FileInputStream(f));
                        }
                    }
                    if (!TextUtils.isEmpty(rec.safUri)) {
                        final Uri targetSafUri = Uri.parse(rec.safUri);
                        InputStream is = openPossiblyCoolStream(ctx, coolModeHash, () -> {
                            enterInternalQuery();
                            try {
                                return resolver.openInputStream(targetSafUri);
                            } finally {
                                exitInternalQuery();
                            }
                        });
                        if (is != null) return is;
                    }
                }
            }
        }
        return resolver.openInputStream(uri);
    }

    private interface StreamOpener {
        InputStream open() throws FileNotFoundException;
    }

    private static InputStream openPossiblyCoolStream(
            Context ctx, boolean coolModeHash, StreamOpener opener
    ) throws FileNotFoundException {
        if (!coolModeHash) {
            return opener.open();
        }
        boolean acquired = false;
        try {
            FINGERPRINT_USB_LOCK.acquire();
            acquired = true;
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            return opener.open();
        }
        try {
            InputStream raw = opener.open();
            if (raw == null) {
                FINGERPRINT_USB_LOCK.release();
                return null;
            }
            return new CoolModeInputStream(raw, ctx, FINGERPRINT_USB_LOCK);
        } catch (Throwable t) {
            if (acquired) {
                FINGERPRINT_USB_LOCK.release();
            }
            if (t instanceof FileNotFoundException) throw (FileNotFoundException) t;
            if (t instanceof RuntimeException) throw (RuntimeException) t;
            if (t instanceof Error) throw (Error) t;
            throw new FileNotFoundException(t.getMessage());
        }
    }

    public static ParcelFileDescriptor openFileDescriptor(
            ContentResolver resolver, Uri uri, String mode
    ) throws FileNotFoundException {
        return openFileDescriptor(resolver, uri, mode, null);
    }

    public static ParcelFileDescriptor openFileDescriptor(
            ContentResolver resolver, Uri uri, String mode, CancellationSignal signal
    ) throws FileNotFoundException {
        if (resolver == null) throw new FileNotFoundException("ContentResolver is null");
        String effectiveMode = !TextUtils.isEmpty(mode) ? mode : "r";
        Context ctx = appContext;
        if (!isInInternalQuery() && isMediaStoreUri(uri) && ctx != null && UsbScannerConfig.isScannerActive(ctx)) {
            long id = parseMediaStoreId(uri);
            if (id > 0L) {
                UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
                UsbScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
                if (rec == null) rec = db.getRecordById(id);
                if (rec != null && rec.isDeleted == 0) {
                    if (!TextUtils.isEmpty(rec.realFilePath)) {
                        File f = new File(rec.realFilePath);
                        if (f.isFile() && f.canRead()) {
                            return ParcelFileDescriptor.open(f, ParcelFileDescriptor.parseMode(effectiveMode));
                        }
                    }
                    if (!TextUtils.isEmpty(rec.safUri)) {
                        if (isWriteMode(effectiveMode)) {
                            throw new FileNotFoundException("Read-only USB/SAF media cannot be opened in write mode: " + uri);
                        }
                        enterInternalQuery();
                        try {
                            ParcelFileDescriptor pfd = resolver.openFileDescriptor(
                                    Uri.parse(rec.safUri), effectiveMode, signal);
                            if (pfd != null) return pfd;
                        } catch (Throwable ignored) {
                        } finally {
                            exitInternalQuery();
                        }
                        if (!UsbScannerConfig.isMainThread()) {
                            File materialized = materializeSafRecordToCache(ctx, resolver, rec);
                            if (materialized != null && materialized.isFile()) {
                                return ParcelFileDescriptor.open(
                                        materialized, ParcelFileDescriptor.parseMode(effectiveMode));
                            }
                        }
                    }
                }
            }
        }
        return resolver.openFileDescriptor(uri, effectiveMode, signal);
    }

    public static AssetFileDescriptor openAssetFileDescriptor(
            ContentResolver resolver, Uri uri, String mode
    ) throws FileNotFoundException {
        return openAssetFileDescriptor(resolver, uri, mode, null);
    }

    public static AssetFileDescriptor openAssetFileDescriptor(
            ContentResolver resolver, Uri uri, String mode, CancellationSignal signal
    ) throws FileNotFoundException {
        if (resolver == null) throw new FileNotFoundException("ContentResolver is null");
        String effectiveMode = !TextUtils.isEmpty(mode) ? mode : "r";
        Context ctx = appContext;
        if (!isInInternalQuery() && isMediaStoreUri(uri) && ctx != null && UsbScannerConfig.isScannerActive(ctx)) {
            long id = parseMediaStoreId(uri);
            if (id > 0L) {
                UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
                UsbScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
                if (rec == null) rec = db.getRecordById(id);
                if (rec != null && rec.isDeleted == 0) {
                    if (!TextUtils.isEmpty(rec.realFilePath)) {
                        File f = new File(rec.realFilePath);
                        if (f.isFile() && f.canRead()) {
                            ParcelFileDescriptor pfd = ParcelFileDescriptor.open(
                                    f, ParcelFileDescriptor.parseMode(effectiveMode));
                            return new AssetFileDescriptor(pfd, 0, f.length());
                        }
                    }
                    if (!TextUtils.isEmpty(rec.safUri)) {
                        if (isWriteMode(effectiveMode)) {
                            throw new FileNotFoundException("Read-only USB/SAF media cannot be opened in write mode: " + uri);
                        }
                        enterInternalQuery();
                        try {
                            AssetFileDescriptor afd = resolver.openAssetFileDescriptor(
                                    Uri.parse(rec.safUri), effectiveMode, signal);
                            if (afd != null) return afd;
                        } catch (Throwable ignored) {
                        } finally {
                            exitInternalQuery();
                        }
                        ParcelFileDescriptor pfd = openFileDescriptor(resolver, uri, effectiveMode, signal);
                        if (pfd != null) {
                            long length = rec.sizeBytes > 0L ? rec.sizeBytes : AssetFileDescriptor.UNKNOWN_LENGTH;
                            return new AssetFileDescriptor(pfd, 0, length);
                        }
                    }
                }
            }
        }
        return resolver.openAssetFileDescriptor(uri, effectiveMode, signal);
    }

    public static AssetFileDescriptor openTypedAssetFileDescriptor(
            ContentResolver resolver, Uri uri, String mimeTypeFilter, Bundle opts
    ) throws FileNotFoundException {
        return openTypedAssetFileDescriptor(resolver, uri, mimeTypeFilter, opts, null);
    }

    public static AssetFileDescriptor openTypedAssetFileDescriptor(
            ContentResolver resolver, Uri uri, String mimeTypeFilter, Bundle opts, CancellationSignal signal
    ) throws FileNotFoundException {
        if (resolver == null) throw new FileNotFoundException("ContentResolver is null");
        Context ctx = appContext;
        if (!isInInternalQuery() && isMediaStoreUri(uri) && ctx != null && UsbScannerConfig.isScannerActive(ctx)) {
            long id = parseMediaStoreId(uri);
            if (id > 0L) {
                UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
                UsbScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
                if (rec == null) rec = db.getRecordById(id);
                if (rec != null && rec.isDeleted == 0) {
                    if (!TextUtils.isEmpty(rec.realFilePath)) {
                        File f = new File(rec.realFilePath);
                        if (f.isFile() && f.canRead()) {
                            ParcelFileDescriptor pfd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
                            return new AssetFileDescriptor(pfd, 0, f.length());
                        }
                    }
                    if (!TextUtils.isEmpty(rec.safUri)) {
                        enterInternalQuery();
                        try {
                            AssetFileDescriptor afd = resolver.openTypedAssetFileDescriptor(
                                    Uri.parse(rec.safUri), mimeTypeFilter, opts, signal);
                            if (afd != null) return afd;
                        } catch (Throwable ignored) {
                        } finally {
                            exitInternalQuery();
                        }
                        // Fallback to untyped read-only AssetFileDescriptor with exact sizeBytes
                        return openAssetFileDescriptor(resolver, uri, "r", signal);
                    }
                }
            }
        }
        return resolver.openTypedAssetFileDescriptor(uri, mimeTypeFilter, opts, signal);
    }

    private static boolean isWriteMode(String mode) {
        if (TextUtils.isEmpty(mode)) return false;
        String lower = mode.toLowerCase(Locale.US);
        return lower.indexOf('w') >= 0 || lower.indexOf('t') >= 0;
    }

    public static String getType(ContentResolver resolver, Uri uri) {
        if (resolver == null || uri == null) return null;
        Context ctx = appContext;
        if (!isInInternalQuery() && isMediaStoreUri(uri) && ctx != null && UsbScannerConfig.isScannerActive(ctx)) {
            long id = parseMediaStoreId(uri);
            if (id > 0L) {
                UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
                UsbScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
                if (rec == null) rec = db.getRecordById(id);
                if (rec != null && rec.isDeleted == 0 && !TextUtils.isEmpty(rec.mimeType)) {
                    return rec.mimeType;
                }
            }
        }
        return resolver.getType(uri);
    }

    // ==================== URI & Bounded LRU SAF Cache ====================

    public static boolean isMediaStoreUri(Uri uri) {
        if (uri == null) return false;
        if (!"content".equalsIgnoreCase(uri.getScheme()) || !"media".equalsIgnoreCase(uri.getAuthority())) {
            return false;
        }
        String path = uri.getPath();
        if (path == null) return false;
        String lower = path.toLowerCase(Locale.US);
        return lower.contains("/file") || lower.contains("/images/media") || lower.contains("/video/media");
    }

    public static long parseMediaStoreId(Uri uri) {
        if (uri == null) return -1L;
        String path = uri.getPath();
        if (TextUtils.isEmpty(path)) return -1L;
        int slash = path.lastIndexOf('/');
        if (slash < 0 || slash == path.length() - 1) return -1L;
        String tail = path.substring(slash + 1);
        for (int i = 0; i < tail.length(); i++) {
            char c = tail.charAt(i);
            if (c < '0' || c > '9') return -1L;
        }
        try {
            return Long.parseLong(tail);
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    private static Cursor maybeMaterializeSafDataCursor(
            Context ctx, ContentResolver resolver, UsbScannerDatabase db, Uri uri, String[] projection
    ) {
        if (projection == null || projection.length != 1 || !"_data".equals(projection[0])) {
            return null;
        }
        long id = parseMediaStoreId(uri);
        if (id <= 0L) return null;
        UsbScannerDatabase.ScannedMediaRecord rec = db.getRecordById(id);
        if (rec == null || rec.isDeleted != 0) return null;
        if (rec.sourceType != UsbScannerDatabase.SOURCE_SAF || TextUtils.isEmpty(rec.safUri)) {
            return null;
        }
        // Never copy videos on a ["_data"] probe (causes multi-second stalls on 70MB+ USB videos;
        // ExoPlayer/MediaCodec streams videos directly through openFileDescriptor / openAssetFileDescriptor).
        // Only materialize small images (<= 15 MB) if a legacy photo component queries ["_data"].
        if (rec.mediaType == UsbScannerConfig.MEDIA_TYPE_VIDEO || rec.sizeBytes > 15L * 1024L * 1024L) {
            return null;
        }
        File materialized = materializeSafRecordToCache(ctx, resolver, rec);
        if (materialized != null && materialized.isFile()) {
            MatrixCursor mc = new MatrixCursor(new String[]{"_data"}, 1);
            mc.addRow(new Object[]{materialized.getAbsolutePath()});
            return mc;
        }
        return null;
    }

    public static File getSafCacheDir(Context ctx) {
        return new File(ctx.getCacheDir(), "morphe_saf_media");
    }

    public static long getSafCacheSizeBytes(Context ctx) {
        if (ctx == null) return 0L;
        File dir = getSafCacheDir(ctx);
        File[] files = dir.listFiles();
        if (files == null) return 0L;
        long total = 0L;
        for (File f : files) {
            if (f.isFile()) total += f.length();
        }
        return total;
    }

    public static long clearSafCache(Context ctx) {
        if (ctx == null) return 0L;
        File dir = getSafCacheDir(ctx);
        File[] files = dir.listFiles();
        if (files == null) return 0L;
        long freed = 0L;
        for (File f : files) {
            if (f.isFile()) {
                long len = f.length();
                if (f.delete()) freed += len;
            }
        }
        return freed;
    }

    private static synchronized void evictSafCacheIfNeeded(Context ctx, File keepFile) {
        File dir = getSafCacheDir(ctx);
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) return;

        long limitBytes = UsbScannerConfig.getSafCacheLimitBytes(ctx);
        long total = 0L;
        for (File f : files) {
            if (f.isFile()) total += f.length();
        }
        if (total <= limitBytes) return;

        // Sort oldest-modified first (LRU eviction)
        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        long targetBytes = (long) (limitBytes * 0.75);
        for (File f : files) {
            if (total <= targetBytes) break;
            if (keepFile != null && f.equals(keepFile)) continue;
            if (f.isFile()) {
                long len = f.length();
                if (f.delete()) {
                    total -= len;
                }
            }
        }
    }

    private static File materializeSafRecordToCache(
            Context ctx, ContentResolver resolver, UsbScannerDatabase.ScannedMediaRecord rec
    ) {
        if (ctx == null || resolver == null || rec == null || TextUtils.isEmpty(rec.safUri)) {
            return null;
        }
        if (rec.sizeBytes > UsbScannerConfig.MAX_SAF_MATERIALIZE_BYTES) {
            return null;
        }
        File cacheDir = getSafCacheDir(ctx);
        if (!cacheDir.exists()) cacheDir.mkdirs();

        String safeName = (rec.displayName != null ? rec.displayName : ("media_" + rec.id))
                .replaceAll("[^a-zA-Z0-9._-]", "_");
        File outFile = new File(cacheDir, rec.id + "_" + safeName);
        if (outFile.isFile() && outFile.length() > 0 && (rec.sizeBytes <= 0 || outFile.length() == rec.sizeBytes)) {
            outFile.setLastModified(System.currentTimeMillis());
            return outFile;
        }

        evictSafCacheIfNeeded(ctx, outFile);

        enterInternalQuery();
        try (InputStream is = resolver.openInputStream(Uri.parse(rec.safUri));
             FileOutputStream fos = new FileOutputStream(outFile)) {
            if (is == null) return null;
            byte[] buf = new byte[32768];
            int r;
            while ((r = is.read(buf)) > 0) {
                fos.write(buf, 0, r);
            }
            fos.flush();
            evictSafCacheIfNeeded(ctx, outFile);
            return outFile;
        } catch (Throwable t) {
            Log.w(UsbScannerConfig.TAG, "Failed materializing SAF URI to cache: " + rec.safUri, t);
            try {
                outFile.delete();
            } catch (Throwable ignored) {
            }
            return null;
        } finally {
            exitInternalQuery();
        }
    }

    // ==================== Scheduler & Instant USB Mount/Unmount Listeners ====================

    private static synchronized void ensureSchedulerStarted() {
        if (executor != null) return;
        ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(() -> {
                try {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                } catch (Throwable ignored) {
                }
                r.run();
            }, "MorpheUsbScannerWorker");
            t.setDaemon(true);
            return t;
        });
        ses.scheduleWithFixedDelay(
                () -> {
                    Context ctx = appContext;
                    // Don't interrupt an active Phase 2 EXIF pass; StorageVolumeCallback handles instant plug/unplug!
                    if (ctx != null
                            && UsbScannerConfig.isScannerActive(ctx)
                            && !UsbMediaScannerEngine.PROGRESS.enriching) {
                        runScanInternal(false);
                    }
                },
                UsbScannerConfig.DEFAULT_SCAN_INTERVAL_SEC,
                UsbScannerConfig.DEFAULT_SCAN_INTERVAL_SEC,
                TimeUnit.SECONDS
        );
        executor = ses;
    }

    private static void registerReceiversAndVolumeCallback(Context context) {
        if (context == null || !RECEIVER_REGISTERED.compareAndSet(false, true)) return;

        // 1. Custom ADB/IPC Rescan Broadcast
        try {
            IntentFilter rescanFilter = new IntentFilter();
            rescanFilter.addAction(UsbScannerConfig.ACTION_RESCAN);
            rescanFilter.addAction(UsbScannerConfig.LEGACY_ACTION_RESCAN);
            BroadcastReceiver rescanReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    if (intent == null) return;
                    String addRoot = intent.getStringExtra("add_root");
                    if (!TextUtils.isEmpty(addRoot)) UsbScannerConfig.addCustomScanRoot(ctx, addRoot);
                    String removeRoot = intent.getStringExtra("remove_root");
                    if (!TextUtils.isEmpty(removeRoot)) UsbScannerConfig.removeCustomScanRoot(ctx, removeRoot);
                    String addSaf = intent.getStringExtra("add_saf_uri");
                    if (!TextUtils.isEmpty(addSaf)) UsbScannerConfig.addCustomSafTreeUri(ctx, Uri.parse(addSaf));
                    boolean fullScan = intent.getBooleanExtra("full_scan", false);
                    UsbScannerConfig.invalidateCache();
                    triggerAsyncScan(fullScan);
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(rescanReceiver, rescanFilter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerLegacyReceiver(context, rescanReceiver, rescanFilter);
            }
        } catch (Throwable t) {
            Log.w(UsbScannerConfig.TAG, "Could not register ACTION_RESCAN receiver", t);
        }

        // 2. Instant USB / SD Media Mount & Unmount Broadcast
        try {
            IntentFilter mediaFilter = new IntentFilter();
            mediaFilter.addAction(Intent.ACTION_MEDIA_MOUNTED);
            mediaFilter.addAction(Intent.ACTION_MEDIA_UNMOUNTED);
            mediaFilter.addAction(Intent.ACTION_MEDIA_EJECT);
            mediaFilter.addAction(Intent.ACTION_MEDIA_BAD_REMOVAL);
            mediaFilter.addDataScheme("file");
            BroadcastReceiver mediaReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    String action = intent != null ? intent.getAction() : null;
                    Log.i(UsbScannerConfig.TAG, "Media volume broadcast: " + action);
                    UsbScannerConfig.invalidateCache();
                    if (!UsbScannerConfig.isScannerActive(ctx)) return;

                    boolean isUnmount = Intent.ACTION_MEDIA_EJECT.equals(action)
                            || Intent.ACTION_MEDIA_UNMOUNTED.equals(action)
                            || Intent.ACTION_MEDIA_BAD_REMOVAL.equals(action);
                    String path = (intent != null && intent.getData() != null)
                            ? intent.getData().getPath() : null;
                    String volName = extractVolumeNameFromMountPath(path);
                    if (isUnmount) {
                        if (!TextUtils.isEmpty(volName)) {
                            scheduleVolumeEjectWithGrace(ctx, volName);
                            return;
                        }
                    } else if (Intent.ACTION_MEDIA_MOUNTED.equals(action) && !TextUtils.isEmpty(volName)) {
                        if (cancelPendingEject(ctx, volName)) {
                            return;
                        }
                    }
                    triggerDelayedAsyncScan(false, 400L);
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(mediaReceiver, mediaFilter, Context.RECEIVER_EXPORTED);
            } else {
                context.registerReceiver(mediaReceiver, mediaFilter);
            }
        } catch (Throwable t) {
            Log.w(UsbScannerConfig.TAG, "Could not register media mount receiver", t);
        }

        // 3. Android 11+ (API 30+) Instant StorageVolumeCallback (catches USB OTG mount/unmount immediately!)
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
                if (sm != null) {
                    ensureSchedulerStarted();
                    sm.registerStorageVolumeCallback(executor, new StorageManager.StorageVolumeCallback() {
                        @Override
                        public void onStateChanged(StorageVolume volume) {
                            String state = volume != null ? volume.getState() : "unknown";
                            String desc = volume != null ? volume.getDescription(context) : "volume";
                            String uuid = volume != null ? volume.getUuid() : null;
                            Log.i(UsbScannerConfig.TAG, "StorageVolume state changed: "
                                    + desc + " (" + uuid + ") -> " + state);
                            UsbScannerConfig.invalidateCache();
                            if (!UsbScannerConfig.isScannerActive(context)) return;

                            boolean isUnmount = Environment.MEDIA_EJECTING.equals(state)
                                    || Environment.MEDIA_UNMOUNTED.equals(state)
                                    || Environment.MEDIA_REMOVED.equals(state)
                                    || Environment.MEDIA_BAD_REMOVAL.equals(state);
                            if (isUnmount && !TextUtils.isEmpty(uuid)) {
                                scheduleVolumeEjectWithGrace(context, uuid);
                            } else if (Environment.MEDIA_MOUNTED.equals(state)
                                    || Environment.MEDIA_MOUNTED_READ_ONLY.equals(state)) {
                                if (!TextUtils.isEmpty(uuid) && cancelPendingEject(context, uuid)) {
                                    return;
                                }
                                triggerDelayedAsyncScan(false, 400L);
                            }
                        }
                    });
                }
            } catch (Throwable t) {
                Log.w(UsbScannerConfig.TAG, "Could not register StorageVolumeCallback", t);
            }
        }
    }

    /**
     * Schedules gentle follow-up ContentObserver nudges after a large bulk removal (>500 items)
     * so Google Photos' budgeted MediaStoreSync doesn't pause halfway until the user navigates.
     */
    public static void scheduleBulkRemovalDrainNudges(Context context, int deletedCount) {
        if (context == null || deletedCount <= 0) return;
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        UsbMediaScannerEngine.notifyMediaStoreObserversNow(appCtx.getContentResolver());
        if (deletedCount < 500) return;

        ensureSchedulerStarted();
        final long myToken = DRAIN_NUDGE_TOKEN.incrementAndGet();
        final long[] delaysSec = new long[]{4L, 8L, 13L, 19L, 26L};
        for (long delaySec : delaysSec) {
            executor.schedule(() -> {
                if (DRAIN_NUDGE_TOKEN.get() != myToken) return;
                if (UsbMediaScannerEngine.PROGRESS.running) return;
                UsbMediaScannerEngine.notifyMediaStoreObserversNow(appCtx.getContentResolver());
            }, delaySec, TimeUnit.SECONDS);
        }
    }

    /**
     * Cancels a pending eject grace timer when the same USB drive reconnects within 6 seconds
     * (accidental cable wiggle / loose OTG adapter): 0 rows deleted, 0 Photos re-sync churn!
     */
    private static boolean cancelPendingEject(Context context, String volumeUuid) {
        if (TextUtils.isEmpty(volumeUuid)) return false;
        String key = volumeUuid.trim().toLowerCase(Locale.US);
        ScheduledFuture<?> pending = PENDING_EJECTS.remove(key);
        if (pending != null && pending.cancel(false)) {
            Log.i(UsbScannerConfig.TAG, "Cancelled pending eject for " + volumeUuid
                    + " (reconnected within 6s grace — 0 rows deleted!)");
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(context);
            UsbMediaScannerEngine.PROGRESS.totalActive = db.getActiveMediaCount();
            UsbMediaScannerEngine.PROGRESS.phase = "Reconnected (" + db.getActiveMediaCount() + " items intact)";
            return true;
        }
        return false;
    }

    /**
     * Schedules volume soft-delete after a 6-second accidental-unplug grace window.
     * If the drive stays unplugged after 6s, marks rows deleted in ~10ms and triggers drain nudges.
     */
    private static void scheduleVolumeEjectWithGrace(Context context, String volumeUuid) {
        if (context == null || TextUtils.isEmpty(volumeUuid)) return;
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final String key = volumeUuid.trim().toLowerCase(Locale.US);

        UsbMediaScannerEngine.cancelEnrichment();
        ensureSchedulerStarted();

        ScheduledFuture<?> prev = PENDING_EJECTS.remove(key);
        if (prev != null) prev.cancel(false);

        UsbMediaScannerEngine.PROGRESS.phase = "USB unplugged (" + volumeUuid + ") — 6s grace...";
        Log.i(UsbScannerConfig.TAG, "Scheduled 6s unplug grace timer for volume " + volumeUuid);

        ScheduledFuture<?> future = executor.schedule(() -> {
            PENDING_EJECTS.remove(key);
            if (isVolumeCurrentlyMounted(appCtx, volumeUuid)) {
                Log.i(UsbScannerConfig.TAG, "Volume " + volumeUuid + " is mounted again; skipping eject delete");
                return;
            }
            try {
                UsbScannerDatabase db = UsbScannerDatabase.getInstance(appCtx);
                int affected = db.markVolumeDeletedFast(volumeUuid);
                UsbMediaScannerEngine.PROGRESS.totalActive = db.getActiveMediaCount();
                if (affected > 0) {
                    UsbMediaScannerEngine.PROGRESS.phase = "Ejected " + volumeUuid + " (" + db.getActiveMediaCount() + " active)";
                    scheduleBulkRemovalDrainNudges(appCtx, affected);
                }
            } catch (Throwable t) {
                Log.w(UsbScannerConfig.TAG, "Volume eject failed, falling back to scan", t);
                triggerDelayedAsyncScan(false, 500L);
            }
        }, EJECT_GRACE_DELAY_MS, TimeUnit.MILLISECONDS);
        PENDING_EJECTS.put(key, future);
    }

    private static boolean isVolumeCurrentlyMounted(Context context, String volumeUuid) {
        if (context == null || TextUtils.isEmpty(volumeUuid)) return false;
        String needle = volumeUuid.trim().toLowerCase(Locale.US);
        for (StorageVolume sv : UsbScannerConfig.getMountedRemovableVolumes(context)) {
            if (sv == null) continue;
            String u = sv.getUuid();
            if (u != null && needle.equals(u.trim().toLowerCase(Locale.US))) {
                return true;
            }
        }
        return false;
    }

    private static String extractVolumeNameFromMountPath(String path) {
        if (TextUtils.isEmpty(path)) return null;
        String clean = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        int slash = clean.lastIndexOf('/');
        if (slash >= 0 && slash < clean.length() - 1) {
            return clean.substring(slash + 1);
        }
        return null;
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private static void registerLegacyReceiver(
            Context context, BroadcastReceiver receiver, IntentFilter filter) {
        context.registerReceiver(receiver, filter);
    }
}
