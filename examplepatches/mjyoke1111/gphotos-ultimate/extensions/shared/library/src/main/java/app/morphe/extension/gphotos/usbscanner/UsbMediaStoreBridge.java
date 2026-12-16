package app.morphe.extension.gphotos.usbscanner;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.database.*;
import android.net.Uri;
import android.os.*;
import android.os.Process;
import android.os.storage.*;
import android.text.TextUtils;
import android.util.Log;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Runtime MediaStore compatibility bridge for Google Photos with LRU SAF cache & SHA-1 fingerprint cache. */
public final class UsbMediaStoreBridge {
    private static ThreadLocal<Integer> intLocal() {
        return new ThreadLocal<Integer>() { @Override protected Integer initialValue() { return 0; } };
    }

    private static final ThreadLocal<Integer> INTERNAL_QUERY_DEPTH = intLocal(), ON_DEMAND_FINGERPRINT_DEPTH = intLocal();
    private static final ThreadLocal<Long> FINGERPRINT_STREAM_ID = new ThreadLocal<>(), FINGERPRINT_STREAM_TS = new ThreadLocal<>();

    private static final long RESUME_SCAN_DEBOUNCE_MS = 30_000L, RESUME_SCAN_SETTLE_DELAY_MS = 1_500L,
            EJECT_GRACE_DELAY_MS = 6_000L, FINGERPRINT_MARKER_TTL_MS = 5_000L,
            COOL_MODE_PACE_CHUNK_BYTES = 256L * 1024L, BREATHER_EVERY_BYTES = 24L * 1024L * 1024L;
    private static final int SHA1_FLUSH_BATCH_THRESHOLD = 50, MAX_PENDING_SHA1_WRITES = 512;
    private static final String PHOTOS_BACKUP_PREFS = "photos.backup.backup_prefs",
            KEY_BACKUP_LOCAL_FOLDERS = "photos.backup.backup_local_folders",
            KEY_BACKUP_ACCOUNT_ID = "photos.backup.account_id";

    private static final Semaphore FINGERPRINT_USB_LOCK = new Semaphore(1, true);
    private static final ConcurrentHashMap<Long, byte[]> PENDING_SHA1 = new ConcurrentHashMap<>();
    private static final Set<Long> PENDING_SHA1_NEW_IDS = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<String, ScheduledFuture<?>> PENDING_EJECTS = new ConcurrentHashMap<>();
    private static final AtomicBoolean SHA1_FLUSH_SCHEDULED = new AtomicBoolean(false),
            INITIALIZED = new AtomicBoolean(false), RECEIVER_REGISTERED = new AtomicBoolean(false),
            SCAN_IN_PROGRESS = new AtomicBoolean(false), SCAN_SCHEDULED = new AtomicBoolean(false);
    private static final AtomicLong SHA1_CACHE_HITS = new AtomicLong(0L), BYTES_SINCE_BREATHER = new AtomicLong(0L),
            COMPLETED_SCAN_COUNT = new AtomicLong(0L), LAST_SCAN_TIMESTAMP_MS = new AtomicLong(0L), DRAIN_NUDGE_TOKEN = new AtomicLong(0L);

    private static volatile Set<Integer> cachedBackupBuckets = Collections.emptySet();
    private static volatile boolean cachedMainBackupEnabled;
    private static volatile long cachedBackupPrefsTsMs, cachedThermalTimestampMs;
    private static volatile int cachedThermalStatus;
    private static SharedPreferences.OnSharedPreferenceChangeListener backupPrefsListener;
    private static volatile Context appContext;
    private static volatile ScheduledExecutorService executor;

    private UsbMediaStoreBridge() {}

    public static String optimizeDeviceFoldersSql(String sql) {
        return (sql != null && sql.contains("AS Bounds") && sql.contains("JOIN local_media LatestItem")
                && !sql.contains("CROSS JOIN local_media LatestItem"))
                ? sql.replace("JOIN local_media LatestItem", "CROSS JOIN local_media LatestItem") : sql;
    }

    private static UsbScannerDatabase.ScannedMediaRecord resolveActiveRecord(Context ctx, Uri uri, long minId) {
        if (ctx == null || uri == null || !isMediaStoreUri(uri) || !UsbScannerConfig.isScannerActive(ctx)) return null;
        long id = parseMediaStoreId(uri);
        if (id < minId) return null;
        try {
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
            UsbScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
            if (rec == null) rec = db.getRecordById(id);
            return (rec != null && rec.isDeleted == 0) ? rec : null;
        } catch (Throwable ignored) { return null; }
    }

    private static UsbScannerDatabase.ScannedMediaRecord activeExtRecord(Uri uri) {
        return !isInInternalQuery() ? resolveActiveRecord(appContext, uri, 1L) : null;
    }

    private static File openLocalFile(UsbScannerDatabase.ScannedMediaRecord rec) {
        if (TextUtils.isEmpty(rec.realFilePath)) return null;
        File f = new File(rec.realFilePath);
        return (f.isFile() && f.canRead()) ? f : null;
    }

    public static boolean tryPopulateCachedFingerprint(Uri uri, ContentValues cv) {
        UsbScannerDatabase.ScannedMediaRecord rec = cv != null ? resolveActiveRecord(appContext, uri, UsbScannerConfig.SYNTHETIC_ID_BASE) : null;
        if (rec != null && rec.sizeBytes > 0L && rec.sha1Fingerprint != null && rec.sha1Fingerprint.length == 20) {
            cv.put("fingerprint", rec.sha1Fingerprint);
            cv.put("fingerprint_size", rec.sizeBytes);
            if (Build.VERSION.SDK_INT >= 30 && rec.generationModified > 0L) cv.put("fingerprint_generation_modified", rec.generationModified);
            SHA1_CACHE_HITS.incrementAndGet();
            return true;
        }
        return false;
    }

    public static void onFingerprintComputed(Uri uri, ContentValues cv) {
        FINGERPRINT_STREAM_ID.remove(); FINGERPRINT_STREAM_TS.remove();
        Context ctx = appContext;
        UsbScannerDatabase.ScannedMediaRecord rec = cv != null ? resolveActiveRecord(ctx, uri, UsbScannerConfig.SYNTHETIC_ID_BASE) : null;
        if (rec == null || rec.sourceType == UsbScannerDatabase.SOURCE_NATIVE_MEDIASTORE) return;
        byte[] fp = cv.getAsByteArray("fingerprint");
        Long fpSize = cv.getAsLong("fingerprint_size");
        if (fp == null || fp.length != 20 || (fpSize != null && fpSize > 0L && rec.sizeBytes > 0L && fpSize != rec.sizeBytes)) return;

        boolean wasUnhashed = (rec.sha1Fingerprint == null || rec.sha1Fingerprint.length != 20);
        byte[] copy = Arrays.copyOf(fp, 20);
        rec.sha1Fingerprint = copy;
        PENDING_SHA1.put(rec.id, copy);
        if (wasUnhashed) PENDING_SHA1_NEW_IDS.add(rec.id);
        if (PENDING_SHA1.size() >= MAX_PENDING_SHA1_WRITES) flushPendingSha1Writes(ctx);
        else scheduleSha1CacheFlush(ctx);
    }

    public static long getSha1CacheHits() { return SHA1_CACHE_HITS.get(); }

    private static void scheduleSha1CacheFlush(Context ctx) {
        ensureSchedulerStarted();
        boolean full = PENDING_SHA1.size() >= SHA1_FLUSH_BATCH_THRESHOLD;
        if (SHA1_FLUSH_SCHEDULED.compareAndSet(false, true)) {
            if (full) executor.execute(() -> flushPendingSha1Writes(ctx));
            else executor.schedule(() -> flushPendingSha1Writes(ctx), 2L, TimeUnit.SECONDS);
        }
    }

    private static void flushPendingSha1Writes(Context ctx) {
        SHA1_FLUSH_SCHEDULED.set(false);
        if (ctx == null || PENDING_SHA1.isEmpty()) return;
        Map<Long, byte[]> batch = new HashMap<>();
        Set<Long> newIds = new HashSet<>();
        for (Long id : PENDING_SHA1.keySet()) {
            byte[] removed = PENDING_SHA1.remove(id);
            if (removed != null) { batch.put(id, removed); if (PENDING_SHA1_NEW_IDS.remove(id)) newIds.add(id); }
        }
        if (!batch.isEmpty()) {
            UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
            int bumped = db.updateSha1FingerprintsBatch(batch, newIds);
            if (bumped > 0) {
                db.rebuildSnapshotIfDirty();
                if (PENDING_SHA1.isEmpty() && bumped < SHA1_FLUSH_BATCH_THRESHOLD) UsbMediaScannerEngine.notifyMediaStoreObserversNow(ctx.getContentResolver());
                else UsbMediaScannerEngine.notifyMediaStoreObserversThrottled(ctx.getContentResolver(), 4_000L);
            }
        }
        if (!PENDING_SHA1.isEmpty()) scheduleSha1CacheFlush(ctx);
    }

    private static boolean consumeFingerprintStreamMarker(long id) {
        Long mid = FINGERPRINT_STREAM_ID.get(), mts = FINGERPRINT_STREAM_TS.get();
        FINGERPRINT_STREAM_ID.remove(); FINGERPRINT_STREAM_TS.remove();
        return mid != null && mts != null && mid == id && (SystemClock.elapsedRealtime() - mts) <= FINGERPRINT_MARKER_TTL_MS;
    }

    private static int getCurrentThermalStatusCached(Context ctx) {
        if (Build.VERSION.SDK_INT < 29 || ctx == null) return 0;
        long now = SystemClock.elapsedRealtime();
        if (cachedThermalTimestampMs > 0L && (now - cachedThermalTimestampMs) < 5_000L) return cachedThermalStatus;
        int status = 0;
        try { PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE); if (pm != null) status = pm.getCurrentThermalStatus(); } catch (Throwable ignored) {}
        cachedThermalTimestampMs = now;
        return cachedThermalStatus = status;
    }

    private static long getCoolModeBytesPerSec(Context ctx) {
        int mode = UsbScannerConfig.getHashingSpeedMode(ctx);
        if (mode == UsbScannerConfig.HASHING_MODE_FAST) return Long.MAX_VALUE;
        int t = getCurrentThermalStatusCached(ctx);
        if (mode == UsbScannerConfig.HASHING_MODE_COOL) return t >= 3 ? 6L << 20 : (t >= 2 ? 12L << 20 : 20L << 20);
        return t >= 3 ? 10L << 20 : (t >= 2 ? 20L << 20 : 35L << 20);
    }

    private static final class CoolModeInputStream extends FilterInputStream {
        private final Context ctx;
        private final Semaphore lock;
        private final AtomicBoolean released = new AtomicBoolean(false);
        private long windowStartMs = SystemClock.elapsedRealtime(), windowBytes;

        CoolModeInputStream(InputStream in, Context ctx, Semaphore lock) { super(in); this.ctx = ctx; this.lock = lock; }

        @Override public int read() throws IOException { int b = super.read(); if (b >= 0) paceBytes(1); return b; }
        @Override public int read(byte[] b, int off, int len) throws IOException { int n = super.read(b, off, len); if (n > 0) paceBytes(n); return n; }

        private void paceBytes(int n) {
            windowBytes += n;
            long accum = BYTES_SINCE_BREATHER.addAndGet(n);
            if (windowBytes < COOL_MODE_PACE_CHUNK_BYTES) return;
            long bps = getCoolModeBytesPerSec(ctx);
            if (bps != Long.MAX_VALUE) {
                long expMs = (windowBytes * 1000L) / bps, elapsed = Math.max(0L, SystemClock.elapsedRealtime() - windowStartMs);
                long sleepMs = expMs > elapsed ? Math.min(expMs - elapsed, 400L) : 0L;
                if (accum >= BREATHER_EVERY_BYTES) {
                    BYTES_SINCE_BREATHER.set(0L);
                    int th = getCurrentThermalStatusCached(ctx);
                    sleepMs += th >= 3 ? 80L : (th >= 2 ? 40L : 20L);
                }
                if (sleepMs > 0L) try { Thread.sleep(sleepMs); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
            windowBytes = 0L; windowStartMs = SystemClock.elapsedRealtime();
        }

        @Override public void close() throws IOException {
            try { super.close(); } finally { if (released.compareAndSet(false, true)) lock.release(); }
        }
        @Override protected void finalize() throws Throwable {
            try { if (released.compareAndSet(false, true)) lock.release(); } finally { super.finalize(); }
        }
    }

    public static void enterOnDemandFingerprint() { ON_DEMAND_FINGERPRINT_DEPTH.set(ON_DEMAND_FINGERPRINT_DEPTH.get() + 1); }
    public static void exitOnDemandFingerprint() { ON_DEMAND_FINGERPRINT_DEPTH.set(Math.max(0, ON_DEMAND_FINGERPRINT_DEPTH.get() - 1)); }
    public static boolean isInOnDemandFingerprint() { return ON_DEMAND_FINGERPRINT_DEPTH.get() > 0; }
    public static void enterInternalQuery() { INTERNAL_QUERY_DEPTH.set(INTERNAL_QUERY_DEPTH.get() + 1); }
    public static void exitInternalQuery() { INTERNAL_QUERY_DEPTH.set(Math.max(0, INTERNAL_QUERY_DEPTH.get() - 1)); }
    public static boolean isInInternalQuery() { return INTERNAL_QUERY_DEPTH.get() > 0; }

    private static void refreshBackupFolderCache(Context ctx, boolean force) {
        if (ctx == null) return;
        long now = SystemClock.elapsedRealtime();
        if (!force && cachedBackupPrefsTsMs > 0L && (now - cachedBackupPrefsTsMs) < 3_000L) return;
        try {
            SharedPreferences p = ctx.getSharedPreferences(PHOTOS_BACKUP_PREFS, Context.MODE_PRIVATE);
            Set<String> raw = p.getStringSet(KEY_BACKUP_LOCAL_FOLDERS, null);
            Set<Integer> parsed = new HashSet<>();
            if (raw != null) for (String s : raw) try { if (!TextUtils.isEmpty(s)) parsed.add(Integer.parseInt(s.trim())); } catch (NumberFormatException ignored) {}
            cachedBackupBuckets = Collections.unmodifiableSet(parsed);
            cachedMainBackupEnabled = p.getInt(KEY_BACKUP_ACCOUNT_ID, -1) >= 0;
            cachedBackupPrefsTsMs = now;
        } catch (Throwable ignored) {}
    }

    public static Set<Integer> getBackupEnabledBucketIds(Context ctx) { refreshBackupFolderCache(ctx, false); return cachedBackupBuckets; }
    public static boolean isMainBackupEnabled(Context ctx) { refreshBackupFolderCache(ctx, false); return cachedMainBackupEnabled; }

    private static boolean isRecordBackupEnabled(Context ctx, UsbScannerDatabase.ScannedMediaRecord rec) {
        if (ctx == null || rec == null) return false;
        refreshBackupFolderCache(ctx, false);
        return cachedBackupBuckets.contains(rec.bucketId) || (cachedMainBackupEnabled
                && rec.relativePath != null && rec.relativePath.toLowerCase(Locale.US).contains("dcim/camera"));
    }

    private static void registerBackupPrefsListener(Context ctx) {
        if (ctx == null || backupPrefsListener != null) return;
        refreshBackupFolderCache(ctx, true);
        try {
            backupPrefsListener = (sp, key) -> {
                if (!KEY_BACKUP_LOCAL_FOLDERS.equals(key) && !KEY_BACKUP_ACCOUNT_ID.equals(key)) return;
                Set<Integer> prev = cachedBackupBuckets;
                refreshBackupFolderCache(ctx, true);
                Set<Integer> newly = new HashSet<>();
                for (Integer b : cachedBackupBuckets) if (!prev.contains(b)) newly.add(b);
                if (!newly.isEmpty() && UsbScannerConfig.isScannerActive(ctx)) triggerHashForBuckets(ctx, newly);
            };
            ctx.getSharedPreferences(PHOTOS_BACKUP_PREFS, Context.MODE_PRIVATE).registerOnSharedPreferenceChangeListener(backupPrefsListener);
        } catch (Throwable t) { Log.w(UsbScannerConfig.TAG, "Could not register backup folder listener", t); }
    }

    public static void triggerHashForBuckets(Context ctx, Set<Integer> bucketIds) {
        if (ctx == null) return;
        ensureSchedulerStarted();
        executor.execute(() -> {
            try {
                UsbScannerDatabase db = UsbScannerDatabase.getInstance(ctx);
                if (db.bumpUnhashedExternalGenerations(bucketIds) > 0) {
                    db.rebuildSnapshotIfDirty();
                    UsbMediaScannerEngine.notifyMediaStoreObserversNow(ctx.getContentResolver());
                }
            } catch (Throwable t) { Log.w(UsbScannerConfig.TAG, "Failed nudging unhashed items for SHA-1", t); }
        });
    }

    public static String resolveFingerprintPath(Uri uri, String existingPath) {
        Context ctx = appContext;
        UsbScannerDatabase.ScannedMediaRecord rec = resolveActiveRecord(ctx, uri, UsbScannerConfig.SYNTHETIC_ID_BASE);
        if (rec == null || rec.sizeBytes <= 0L) return existingPath;
        if (UsbScannerConfig.isHashOnlyBackedUpFoldersEnabled(ctx) && !isInOnDemandFingerprint() && !isRecordBackupEnabled(ctx, rec)) return null;
        FINGERPRINT_STREAM_ID.set(rec.id);
        FINGERPRINT_STREAM_TS.set(SystemClock.elapsedRealtime());
        return !TextUtils.isEmpty(existingPath) ? existingPath : (!TextUtils.isEmpty(rec.dataPath) ? rec.dataPath : uri.toString());
    }

    public static long resolveFileLength(File file) {
        if (file == null) return 0L;
        long len = file.length();
        if (len > 0L || appContext == null || !UsbScannerConfig.isScannerActive(appContext)) return len;
        try { long dbLen = UsbScannerDatabase.getInstance(appContext).getSizeBytesByDataPathFast(file.getPath()); if (dbLen > 0L) return dbLen; }
        catch (Throwable ignored) {}
        return len;
    }

    public static void init(Context context) {
        if (context == null) return;
        appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (INITIALIZED.compareAndSet(false, true)) {
            registerReceiversAndVolumeCallback(appContext);
            registerBackupPrefsListener(appContext);
            ensureSchedulerStarted();
            if (UsbScannerConfig.isScannerActive(appContext)) triggerDelayedAsyncScan(false, 500L);
        }
    }

    public static void onActivityStarted(Activity activity) {
        if (activity == null) return;
        init(activity);
        UsbScannerConfig.invalidateCache();
        if (UsbScannerConfig.isScannerActive(appContext) && !UsbMediaScannerEngine.PROGRESS.enriching
                && System.currentTimeMillis() - LAST_SCAN_TIMESTAMP_MS.get() > RESUME_SCAN_DEBOUNCE_MS) {
            triggerDelayedAsyncScan(false, RESUME_SCAN_SETTLE_DELAY_MS);
        }
    }

    public static boolean checkMediaReadPermission(boolean originalGranted) {
        if (originalGranted) return true;
        Context ctx = appContext;
        return ctx != null && UsbScannerConfig.isScannerActive(ctx) && UsbScannerConfig.hasAnyMediaAccess(ctx);
    }

    public static void triggerAsyncScan(boolean forceFullExif) { triggerDelayedAsyncScan(forceFullExif, 0L); }

    public static void triggerDelayedAsyncScan(boolean forceFullExif, long delayMs) {
        DRAIN_NUDGE_TOKEN.incrementAndGet();
        ensureSchedulerStarted();
        if (delayMs > 0L) {
            if (!SCAN_SCHEDULED.compareAndSet(false, true)) return;
            executor.schedule(() -> { SCAN_SCHEDULED.set(false); runScanInternal(forceFullExif); }, delayMs, TimeUnit.MILLISECONDS);
        } else executor.execute(() -> runScanInternal(forceFullExif));
    }

    private static void runScanInternal(boolean forceFullExif) {
        Context ctx = appContext;
        if (ctx == null) return;
        if (!UsbScannerConfig.isScannerActive(ctx)) { UsbMediaScannerEngine.PROGRESS.phase = "Passthrough (no USB/custom folder)"; return; }
        if (!SCAN_IN_PROGRESS.compareAndSet(false, true)) return;
        try {
            new UsbMediaScannerEngine(UsbScannerDatabase.getInstance(ctx)).runFastPhase1Scan(ctx, ctx.getContentResolver(), forceFullExif);
            LAST_SCAN_TIMESTAMP_MS.set(System.currentTimeMillis());
            COMPLETED_SCAN_COUNT.incrementAndGet();
        } catch (Throwable t) { Log.e(UsbScannerConfig.TAG, "Background USB media scan failed", t); }
        finally { SCAN_IN_PROGRESS.set(false); }
    }

    private static UsbScannerDatabase prepareQuery(ContentResolver r, Uri u) {
        Context ctx = appContext;
        if (r == null || isInInternalQuery() || !isMediaStoreUri(u) || ctx == null || !UsbScannerConfig.isScannerActive(ctx)) return null;
        if (COMPLETED_SCAN_COUNT.get() <= 0L) {
            if (!UsbScannerConfig.isMainThread()) runScanInternal(false);
            else triggerDelayedAsyncScan(false, RESUME_SCAN_SETTLE_DELAY_MS);
        }
        return UsbScannerDatabase.getInstance(ctx);
    }

    public static Cursor query(ContentResolver r, Uri u, String[] p, String s, String[] a, String o) { return query(r, u, p, s, a, o, null); }

    public static Cursor query(ContentResolver r, Uri u, String[] p, String s, String[] a, String o, CancellationSignal sig) {
        UsbScannerDatabase db = prepareQuery(r, u);
        if (db == null) return r != null ? r.query(u, p, s, a, o, sig) : null;
        Context ctx = appContext;
        if (!UsbScannerConfig.hasAnyMediaAccess(ctx)) return new MatrixCursor(p != null ? p : new String[0]);
        if (UsbScannerConfig.isMainThread()) return db.queryMediaStoreNonBlocking(u, p, s, a, o, null, false, false);
        Cursor saf = maybeMaterializeSafDataCursor(ctx, r, db, u, p);
        return saf != null ? saf : db.queryMediaStore(u, p, s, a, o, null, false, false);
    }

    public static Cursor query(ContentResolver r, Uri u, String[] p, Bundle args, CancellationSignal sig) {
        UsbScannerDatabase db = prepareQuery(r, u);
        if (db == null) return r == null ? null : (Build.VERSION.SDK_INT >= 26 ? r.query(u, p, args, sig) : r.query(u, p, null, null, null, sig));
        Context ctx = appContext;
        if (!UsbScannerConfig.hasAnyMediaAccess(ctx)) return new MatrixCursor(p != null ? p : new String[0]);
        if (UsbScannerConfig.isMainThread()) return db.queryMediaStoreWithBundleNonBlocking(u, p, args);
        Cursor saf = maybeMaterializeSafDataCursor(ctx, r, db, u, p);
        return saf != null ? saf : db.queryMediaStoreWithBundle(u, p, args);
    }

    private interface SafOp<T> { T open() throws FileNotFoundException; }

    private static <T> T runInternalSaf(SafOp<T> op) throws FileNotFoundException {
        enterInternalQuery();
        try { return op.open(); } finally { exitInternalQuery(); }
    }

    private static <T> T tryInternalSaf(SafOp<T> op) {
        enterInternalQuery();
        try { return op.open(); } catch (Throwable ignored) { return null; } finally { exitInternalQuery(); }
    }

    public static InputStream openInputStream(ContentResolver resolver, Uri uri) throws FileNotFoundException {
        if (resolver == null) throw new FileNotFoundException("ContentResolver is null");
        Context ctx = appContext;
        UsbScannerDatabase.ScannedMediaRecord rec = activeExtRecord(uri);
        if (rec != null) {
            boolean cool = consumeFingerprintStreamMarker(rec.id) && UsbScannerConfig.isCoolModeHashingEnabled(ctx);
            File f = openLocalFile(rec);
            if (f != null) return openPossiblyCoolStream(ctx, cool, () -> new FileInputStream(f));
            if (!TextUtils.isEmpty(rec.safUri)) {
                Uri target = Uri.parse(rec.safUri);
                InputStream is = openPossiblyCoolStream(ctx, cool, () -> runInternalSaf(() -> resolver.openInputStream(target)));
                if (is != null) return is;
            }
        }
        return resolver.openInputStream(uri);
    }

    private static InputStream openPossiblyCoolStream(Context ctx, boolean cool, SafOp<InputStream> opener) throws FileNotFoundException {
        if (!cool) return opener.open();
        try { FINGERPRINT_USB_LOCK.acquire(); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return opener.open(); }
        try {
            InputStream raw = opener.open();
            if (raw == null) { FINGERPRINT_USB_LOCK.release(); return null; }
            return new CoolModeInputStream(raw, ctx, FINGERPRINT_USB_LOCK);
        } catch (Throwable t) {
            FINGERPRINT_USB_LOCK.release();
            if (t instanceof FileNotFoundException) throw (FileNotFoundException) t;
            if (t instanceof RuntimeException) throw (RuntimeException) t;
            if (t instanceof Error) throw (Error) t;
            throw new FileNotFoundException(t.getMessage());
        }
    }

    public static ParcelFileDescriptor openFileDescriptor(ContentResolver r, Uri u, String m) throws FileNotFoundException { return openFileDescriptor(r, u, m, null); }

    public static ParcelFileDescriptor openFileDescriptor(ContentResolver resolver, Uri uri, String mode, CancellationSignal signal) throws FileNotFoundException {
        if (resolver == null) throw new FileNotFoundException("ContentResolver is null");
        String effMode = !TextUtils.isEmpty(mode) ? mode : "r";
        UsbScannerDatabase.ScannedMediaRecord rec = activeExtRecord(uri);
        if (rec != null) {
            File f = openLocalFile(rec);
            if (f != null) return ParcelFileDescriptor.open(f, ParcelFileDescriptor.parseMode(effMode));
            if (!TextUtils.isEmpty(rec.safUri)) {
                if (isWriteMode(effMode)) throw new FileNotFoundException("Read-only USB/SAF media: " + uri);
                ParcelFileDescriptor pfd = tryInternalSaf(() -> resolver.openFileDescriptor(Uri.parse(rec.safUri), effMode, signal));
                if (pfd != null) return pfd;
                if (!UsbScannerConfig.isMainThread()) {
                    File mat = materializeSafRecordToCache(appContext, resolver, rec);
                    if (mat != null && mat.isFile()) return ParcelFileDescriptor.open(mat, ParcelFileDescriptor.parseMode(effMode));
                }
            }
        }
        return resolver.openFileDescriptor(uri, effMode, signal);
    }

    public static AssetFileDescriptor openAssetFileDescriptor(ContentResolver r, Uri u, String m) throws FileNotFoundException { return openAssetFileDescriptor(r, u, m, null); }

    public static AssetFileDescriptor openAssetFileDescriptor(ContentResolver resolver, Uri uri, String mode, CancellationSignal signal) throws FileNotFoundException {
        if (resolver == null) throw new FileNotFoundException("ContentResolver is null");
        String effMode = !TextUtils.isEmpty(mode) ? mode : "r";
        UsbScannerDatabase.ScannedMediaRecord rec = activeExtRecord(uri);
        if (rec != null) {
            File f = openLocalFile(rec);
            if (f != null) return new AssetFileDescriptor(ParcelFileDescriptor.open(f, ParcelFileDescriptor.parseMode(effMode)), 0, f.length());
            if (!TextUtils.isEmpty(rec.safUri)) {
                if (isWriteMode(effMode)) throw new FileNotFoundException("Read-only USB/SAF media: " + uri);
                AssetFileDescriptor afd = tryInternalSaf(() -> resolver.openAssetFileDescriptor(Uri.parse(rec.safUri), effMode, signal));
                if (afd != null) return afd;
                ParcelFileDescriptor pfd = openFileDescriptor(resolver, uri, effMode, signal);
                if (pfd != null) return new AssetFileDescriptor(pfd, 0, rec.sizeBytes > 0L ? rec.sizeBytes : AssetFileDescriptor.UNKNOWN_LENGTH);
            }
        }
        return resolver.openAssetFileDescriptor(uri, effMode, signal);
    }

    public static AssetFileDescriptor openTypedAssetFileDescriptor(ContentResolver r, Uri u, String f, Bundle o) throws FileNotFoundException {
        return openTypedAssetFileDescriptor(r, u, f, o, null);
    }

    public static AssetFileDescriptor openTypedAssetFileDescriptor(ContentResolver resolver, Uri uri, String mimeFilter, Bundle opts, CancellationSignal signal) throws FileNotFoundException {
        if (resolver == null) throw new FileNotFoundException("ContentResolver is null");
        UsbScannerDatabase.ScannedMediaRecord rec = activeExtRecord(uri);
        if (rec != null) {
            File f = openLocalFile(rec);
            if (f != null) return new AssetFileDescriptor(ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY), 0, f.length());
            if (!TextUtils.isEmpty(rec.safUri)) {
                AssetFileDescriptor afd = tryInternalSaf(() -> resolver.openTypedAssetFileDescriptor(Uri.parse(rec.safUri), mimeFilter, opts, signal));
                return afd != null ? afd : openAssetFileDescriptor(resolver, uri, "r", signal);
            }
        }
        return resolver.openTypedAssetFileDescriptor(uri, mimeFilter, opts, signal);
    }

    private static boolean isWriteMode(String mode) {
        if (TextUtils.isEmpty(mode)) return false;
        String l = mode.toLowerCase(Locale.US);
        return l.indexOf('w') >= 0 || l.indexOf('t') >= 0;
    }

    public static String getType(ContentResolver resolver, Uri uri) {
        if (resolver == null || uri == null) return null;
        UsbScannerDatabase.ScannedMediaRecord rec = activeExtRecord(uri);
        return (rec != null && !TextUtils.isEmpty(rec.mimeType)) ? rec.mimeType : resolver.getType(uri);
    }

    public static boolean isMediaStoreUri(Uri uri) {
        if (uri == null || !"content".equalsIgnoreCase(uri.getScheme()) || !"media".equalsIgnoreCase(uri.getAuthority())) return false;
        String p = uri.getPath();
        if (p == null) return false;
        String l = p.toLowerCase(Locale.US);
        return l.contains("/file") || l.contains("/images/media") || l.contains("/video/media");
    }

    public static long parseMediaStoreId(Uri uri) { return UsbScannerDatabase.parseTrailingUriId(uri != null ? uri.getPath() : null); }

    private static Cursor maybeMaterializeSafDataCursor(Context ctx, ContentResolver resolver, UsbScannerDatabase db, Uri uri, String[] proj) {
        if (proj == null || proj.length != 1 || !"_data".equals(proj[0])) return null;
        long id = parseMediaStoreId(uri);
        UsbScannerDatabase.ScannedMediaRecord rec = id > 0L ? db.getRecordById(id) : null;
        if (rec == null || rec.isDeleted != 0 || rec.sourceType != UsbScannerDatabase.SOURCE_SAF || TextUtils.isEmpty(rec.safUri)
                || rec.mediaType == UsbScannerConfig.MEDIA_TYPE_VIDEO || rec.sizeBytes > 15L * 1024L * 1024L) return null;
        File mat = materializeSafRecordToCache(ctx, resolver, rec);
        if (mat != null && mat.isFile()) {
            MatrixCursor mc = new MatrixCursor(new String[]{"_data"}, 1);
            mc.addRow(new Object[]{mat.getAbsolutePath()});
            return mc;
        }
        return null;
    }

    public static File getSafCacheDir(Context ctx) { return new File(ctx.getCacheDir(), "morphe_saf_media"); }

    private static long walkSafCache(Context ctx, boolean deleteAll) {
        if (ctx == null) return 0L;
        File[] files = getSafCacheDir(ctx).listFiles();
        long total = 0L;
        if (files != null) for (File f : files) if (f.isFile()) { long l = f.length(); if (!deleteAll || f.delete()) total += l; }
        return total;
    }

    public static long getSafCacheSizeBytes(Context ctx) { return walkSafCache(ctx, false); }
    public static long clearSafCache(Context ctx) { return walkSafCache(ctx, true); }

    private static synchronized void evictSafCacheIfNeeded(Context ctx, File keepFile) {
        File[] files = getSafCacheDir(ctx).listFiles();
        if (files == null || files.length == 0) return;
        long limit = UsbScannerConfig.getSafCacheLimitBytes(ctx), total = 0L;
        for (File f : files) if (f.isFile()) total += f.length();
        if (total <= limit) return;
        Arrays.sort(files, (a, b) -> Long.compare(a.lastModified(), b.lastModified()));
        long target = (long) (limit * 0.75);
        for (File f : files) {
            if (total <= target) break;
            if ((keepFile == null || !f.equals(keepFile)) && f.isFile()) { long len = f.length(); if (f.delete()) total -= len; }
        }
    }

    private static File materializeSafRecordToCache(Context ctx, ContentResolver resolver, UsbScannerDatabase.ScannedMediaRecord rec) {
        if (ctx == null || resolver == null || rec == null || TextUtils.isEmpty(rec.safUri)
                || rec.sizeBytes > UsbScannerConfig.MAX_SAF_MATERIALIZE_BYTES) return null;
        File cacheDir = getSafCacheDir(ctx);
        if (!cacheDir.exists()) cacheDir.mkdirs();
        String safeName = (rec.displayName != null ? rec.displayName : ("media_" + rec.id)).replaceAll("[^a-zA-Z0-9._-]", "_");
        File outFile = new File(cacheDir, rec.id + "_" + safeName);
        if (outFile.isFile() && outFile.length() > 0 && (rec.sizeBytes <= 0 || outFile.length() == rec.sizeBytes)) {
            outFile.setLastModified(System.currentTimeMillis()); return outFile;
        }
        evictSafCacheIfNeeded(ctx, outFile);
        enterInternalQuery();
        try (InputStream is = resolver.openInputStream(Uri.parse(rec.safUri)); FileOutputStream fos = new FileOutputStream(outFile)) {
            if (is == null) return null;
            byte[] buf = new byte[32768]; int r;
            while ((r = is.read(buf)) > 0) fos.write(buf, 0, r);
            fos.flush(); evictSafCacheIfNeeded(ctx, outFile);
            return outFile;
        } catch (Throwable t) { try { outFile.delete(); } catch (Throwable ignored) {} return null; }
        finally { exitInternalQuery(); }
    }

    private static synchronized void ensureSchedulerStarted() {
        if (executor != null) return;
        ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(() -> { try { Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND); } catch (Throwable ignored) {} r.run(); }, "MorpheUsbScannerWorker");
            t.setDaemon(true); return t;
        });
        ses.scheduleWithFixedDelay(() -> {
            Context ctx = appContext;
            if (ctx != null && UsbScannerConfig.isScannerActive(ctx) && !UsbMediaScannerEngine.PROGRESS.enriching) runScanInternal(false);
        }, UsbScannerConfig.DEFAULT_SCAN_INTERVAL_SEC, UsbScannerConfig.DEFAULT_SCAN_INTERVAL_SEC, TimeUnit.SECONDS);
        executor = ses;
    }

    private static void handleVolumeTransition(Context ctx, boolean isUnmount, String volUuid, boolean checkMountMatch) {
        if (isUnmount) { if (!TextUtils.isEmpty(volUuid)) { scheduleVolumeEjectWithGrace(ctx, volUuid); return; } }
        else if (checkMountMatch && !TextUtils.isEmpty(volUuid) && cancelPendingEject(ctx, volUuid)) return;
        triggerDelayedAsyncScan(false, 400L);
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private static void registerCompatReceiver(Context ctx, BroadcastReceiver rx, IntentFilter filter, boolean exported, String tag) {
        try {
            if (Build.VERSION.SDK_INT >= 33) ctx.registerReceiver(rx, filter, exported ? Context.RECEIVER_EXPORTED : Context.RECEIVER_NOT_EXPORTED);
            else ctx.registerReceiver(rx, filter);
        } catch (Throwable t) { Log.w(UsbScannerConfig.TAG, "Could not register " + tag, t); }
    }

    private static void registerReceiversAndVolumeCallback(Context context) {
        if (context == null || !RECEIVER_REGISTERED.compareAndSet(false, true)) return;
        IntentFilter rf = new IntentFilter();
        rf.addAction(UsbScannerConfig.ACTION_RESCAN); rf.addAction(UsbScannerConfig.LEGACY_ACTION_RESCAN);
        registerCompatReceiver(context, new BroadcastReceiver() {
            @Override public void onReceive(Context ctx, Intent intent) {
                if (intent == null) return;
                String addR = intent.getStringExtra("add_root"), remR = intent.getStringExtra("remove_root"), addS = intent.getStringExtra("add_saf_uri");
                if (!TextUtils.isEmpty(addR)) UsbScannerConfig.addCustomScanRoot(ctx, addR);
                if (!TextUtils.isEmpty(remR)) UsbScannerConfig.removeCustomScanRoot(ctx, remR);
                if (!TextUtils.isEmpty(addS)) UsbScannerConfig.addCustomSafTreeUri(ctx, Uri.parse(addS));
                UsbScannerConfig.invalidateCache();
                triggerAsyncScan(intent.getBooleanExtra("full_scan", false));
            }
        }, rf, false, "ACTION_RESCAN");

        IntentFilter mf = new IntentFilter();
        mf.addAction(Intent.ACTION_MEDIA_MOUNTED); mf.addAction(Intent.ACTION_MEDIA_UNMOUNTED);
        mf.addAction(Intent.ACTION_MEDIA_EJECT); mf.addAction(Intent.ACTION_MEDIA_BAD_REMOVAL);
        mf.addDataScheme("file");
        registerCompatReceiver(context, new BroadcastReceiver() {
            @Override public void onReceive(Context ctx, Intent intent) {
                UsbScannerConfig.invalidateCache();
                if (!UsbScannerConfig.isScannerActive(ctx)) return;
                String a = intent != null ? intent.getAction() : null;
                boolean unm = Intent.ACTION_MEDIA_EJECT.equals(a) || Intent.ACTION_MEDIA_UNMOUNTED.equals(a) || Intent.ACTION_MEDIA_BAD_REMOVAL.equals(a);
                String p = (intent != null && intent.getData() != null) ? intent.getData().getPath() : null;
                handleVolumeTransition(ctx, unm, UsbScannerDatabase.parseTrailingUriPathSegment(p), Intent.ACTION_MEDIA_MOUNTED.equals(a));
            }
        }, mf, true, "media mount");

        if (Build.VERSION.SDK_INT >= 30) {
            try {
                StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
                if (sm != null) {
                    ensureSchedulerStarted();
                    sm.registerStorageVolumeCallback(executor, new StorageManager.StorageVolumeCallback() {
                        @Override public void onStateChanged(StorageVolume volume) {
                            UsbScannerConfig.invalidateCache();
                            if (!UsbScannerConfig.isScannerActive(context)) return;
                            String st = volume != null ? volume.getState() : "", uuid = volume != null ? volume.getUuid() : null;
                            boolean unm = Environment.MEDIA_EJECTING.equals(st) || Environment.MEDIA_UNMOUNTED.equals(st)
                                    || Environment.MEDIA_REMOVED.equals(st) || Environment.MEDIA_BAD_REMOVAL.equals(st);
                            boolean mnt = Environment.MEDIA_MOUNTED.equals(st) || Environment.MEDIA_MOUNTED_READ_ONLY.equals(st);
                            if (unm || mnt) handleVolumeTransition(context, unm, uuid, mnt);
                        }
                    });
                }
            } catch (Throwable t) { Log.w(UsbScannerConfig.TAG, "Could not register StorageVolumeCallback", t); }
        }
    }

    public static void scheduleBulkRemovalDrainNudges(Context context, int deletedCount) {
        if (context == null || deletedCount <= 0) return;
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        UsbMediaScannerEngine.notifyMediaStoreObserversNow(appCtx.getContentResolver());
        if (deletedCount < 500) return;
        ensureSchedulerStarted();
        final long tok = DRAIN_NUDGE_TOKEN.incrementAndGet();
        for (long sec : new long[]{4L, 8L, 13L, 19L, 26L}) {
            executor.schedule(() -> {
                if (DRAIN_NUDGE_TOKEN.get() == tok && !UsbMediaScannerEngine.PROGRESS.running) UsbMediaScannerEngine.notifyMediaStoreObserversNow(appCtx.getContentResolver());
            }, sec, TimeUnit.SECONDS);
        }
    }

    private static boolean cancelPendingEject(Context context, String volumeUuid) {
        if (TextUtils.isEmpty(volumeUuid)) return false;
        ScheduledFuture<?> pending = PENDING_EJECTS.remove(volumeUuid.trim().toLowerCase(Locale.US));
        if (pending != null && pending.cancel(false)) {
            int active = UsbScannerDatabase.getInstance(context).getActiveMediaCount();
            UsbMediaScannerEngine.PROGRESS.totalActive = active;
            UsbMediaScannerEngine.PROGRESS.phase = "Reconnected (" + active + " items intact)";
            return true;
        }
        return false;
    }

    private static void scheduleVolumeEjectWithGrace(Context context, String volumeUuid) {
        if (context == null || TextUtils.isEmpty(volumeUuid)) return;
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final String key = volumeUuid.trim().toLowerCase(Locale.US);
        UsbMediaScannerEngine.cancelEnrichment();
        ensureSchedulerStarted();
        ScheduledFuture<?> prev = PENDING_EJECTS.remove(key);
        if (prev != null) prev.cancel(false);
        UsbMediaScannerEngine.PROGRESS.phase = "USB unplugged (" + volumeUuid + ") — 6s grace...";
        PENDING_EJECTS.put(key, executor.schedule(() -> {
            PENDING_EJECTS.remove(key);
            if (isVolumeCurrentlyMounted(appCtx, volumeUuid)) return;
            try {
                UsbScannerDatabase db = UsbScannerDatabase.getInstance(appCtx);
                int affected = db.markVolumeDeletedFast(volumeUuid);
                UsbMediaScannerEngine.PROGRESS.totalActive = db.getActiveMediaCount();
                if (affected > 0) {
                    UsbMediaScannerEngine.PROGRESS.phase = "Ejected " + volumeUuid + " (" + db.getActiveMediaCount() + " active)";
                    scheduleBulkRemovalDrainNudges(appCtx, affected);
                }
            } catch (Throwable t) { triggerDelayedAsyncScan(false, 500L); }
        }, EJECT_GRACE_DELAY_MS, TimeUnit.MILLISECONDS));
    }

    private static boolean isVolumeCurrentlyMounted(Context context, String volumeUuid) {
        if (context == null || TextUtils.isEmpty(volumeUuid)) return false;
        String needle = volumeUuid.trim().toLowerCase(Locale.US);
        for (StorageVolume sv : UsbScannerConfig.getMountedRemovableVolumes(context)) {
            if (sv != null && sv.getUuid() != null && needle.equals(sv.getUuid().trim().toLowerCase(Locale.US))) return true;
        }
        return false;
    }
}
