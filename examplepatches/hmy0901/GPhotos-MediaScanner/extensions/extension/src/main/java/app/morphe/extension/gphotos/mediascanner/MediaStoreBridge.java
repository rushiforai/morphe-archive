package app.morphe.extension.gphotos.mediascanner;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import android.text.TextUtils;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Runtime MediaStore compatibility bridge injected into Google Photos.
 * Intercepts MediaStore ContentResolver queries, stream descriptors, MIME type lookups,
 * and permission checks, unifying native MediaStore entries with files discovered
 * directly on the filesystem and via Storage Access Framework (SAF) document trees.
 */
public final class MediaStoreBridge {

    private static final ThreadLocal<Integer> INTERNAL_QUERY_DEPTH = new ThreadLocal<Integer>() {
        @Override
        protected Integer initialValue() {
            return 0;
        }
    };

    private static final long RESUME_SCAN_DEBOUNCE_MS = 30_000L;
    private static final long RESUME_SCAN_SETTLE_DELAY_MS = 1_500L;

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final AtomicBoolean RECEIVER_REGISTERED = new AtomicBoolean(false);
    private static final AtomicBoolean SCAN_IN_PROGRESS = new AtomicBoolean(false);
    private static final AtomicBoolean SCAN_SCHEDULED = new AtomicBoolean(false);
    private static final AtomicLong COMPLETED_SCAN_COUNT = new AtomicLong(0L);
    private static final AtomicLong LAST_SCAN_TIMESTAMP_MS = new AtomicLong(0L);

    private static volatile Context appContext;
    private static volatile ScheduledExecutorService executor;
    private static volatile FileSystemAndSafScanner.ScanSummary lastScanSummary;
    private static volatile boolean autoBackgroundScanEnabled = true;

    private MediaStoreBridge() {
    }

    public static void resetForTesting(Context context, boolean enableAutoBackgroundScan) {
        autoBackgroundScanEnabled = enableAutoBackgroundScan;
        COMPLETED_SCAN_COUNT.set(0L);
        LAST_SCAN_TIMESTAMP_MS.set(0L);
        SCAN_SCHEDULED.set(false);
        lastScanSummary = null;
        MediaScannerConfig.setTestOverrideBypass200MbLimit(null);
        MediaScannerConfig.invalidatePermissionCache();
        if (context != null) {
            Context app = context.getApplicationContext();
            appContext = (app != null) ? app : context;
            INITIALIZED.set(true);
        }
    }

    public static boolean isAutoBackgroundScanEnabled() {
        return autoBackgroundScanEnabled;
    }

    public static boolean isMainThread() {
        return MediaScannerConfig.isMainThread();
    }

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

    /**
     * Hook entrypoint called from ContentResolverWrapper.<init>(Context) and HomeActivity.
     */
    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = (app != null) ? app : context;

        if (INITIALIZED.compareAndSet(false, true)) {
            Log.i(MediaScannerConfig.TAG, "Initializing Morphe Google Photos Independent Media Scanner");
            registerRescanReceiver(appContext);
            if (autoBackgroundScanEnabled) {
                ensureSchedulerStarted();
                triggerAsyncScan(false);
            }
        }
    }

    /**
     * Hook entrypoint called from HomeActivity.onStart().
     * Debounces resume scans (30s) and delays scheduling by 1.5s so UI / Backup Settings
     * navigation transitions complete before background filesystem traversal runs.
     */
    public static void onActivityStarted(Activity activity) {
        if (activity == null) return;
        init(activity);
        MediaScannerConfig.invalidatePermissionCache();
        long now = System.currentTimeMillis();
        if (now - LAST_SCAN_TIMESTAMP_MS.get() > RESUME_SCAN_DEBOUNCE_MS) {
            triggerDelayedAsyncScan(false, RESUME_SCAN_SETTLE_DELAY_MS);
        }
    }

    /**
     * Single-argument hook entrypoint safe against R8 parameter register reuse before RETURN
     * in arek.b(Context)Z / apzp.a(Context)Z.
     */
    public static boolean checkMediaReadPermission(boolean originalGranted) {
        return checkMediaReadPermission(appContext, originalGranted);
    }

    /**
     * Hook entrypoint for Google Photos' global local-media read permission check
     * (arek.b(Context) in v7.96 / apzp.a(Context) in v7.92 / ContentResolverWrapper.o(Uri)).
     */
    public static boolean checkMediaReadPermission(Context context, boolean originalGranted) {
        Context ctx = context != null ? context : appContext;
        if (ctx != null && appContext == null) {
            init(ctx);
        }
        if (!MediaScannerConfig.hasAnyMediaAccess(ctx)) {
            return false;
        }
        return originalGranted || MediaScannerConfig.hasSafPersistedPermissions(ctx)
                || MediaScannerConfig.hasStorageRuntimePermission(ctx);
    }

    public static void triggerAsyncScan(final boolean forceFullMetadata) {
        triggerDelayedAsyncScan(forceFullMetadata, 0L);
    }

    public static void triggerDelayedAsyncScan(final boolean forceFullMetadata, long delayMs) {
        ensureSchedulerStarted();
        if (delayMs > 0L) {
            if (!SCAN_SCHEDULED.compareAndSet(false, true)) {
                return;
            }
            executor.schedule(new Runnable() {
                @Override
                public void run() {
                    SCAN_SCHEDULED.set(false);
                    runScanInternal(forceFullMetadata, false);
                }
            }, delayMs, TimeUnit.MILLISECONDS);
            return;
        }
        executor.execute(new Runnable() {
            @Override
            public void run() {
                runScanInternal(forceFullMetadata, false);
            }
        });
    }

    public static FileSystemAndSafScanner.ScanSummary triggerSynchronousScan(
            Context context,
            boolean forceFullMetadata
    ) {
        if (context != null) {
            Context app = context.getApplicationContext();
            appContext = (app != null) ? app : context;
        }
        return runScanInternal(forceFullMetadata, true);
    }

    public static FileSystemAndSafScanner.ScanSummary getLastScanSummary() {
        return lastScanSummary;
    }

    private static FileSystemAndSafScanner.ScanSummary runScanInternal(
            boolean forceFullMetadata,
            boolean bypassNotifyThrottle
    ) {
        Context ctx = appContext;
        if (ctx == null) return null;
        if (!SCAN_IN_PROGRESS.compareAndSet(false, true)) {
            return lastScanSummary;
        }
        try {
            MediaScannerDatabase db = MediaScannerDatabase.getInstance(ctx);
            FileSystemAndSafScanner scanner = new FileSystemAndSafScanner(db);
            ContentResolver resolver = ctx.getContentResolver();
            FileSystemAndSafScanner.ScanSummary summary = scanner.runScan(
                    ctx, resolver, forceFullMetadata, bypassNotifyThrottle
            );
            lastScanSummary = summary;
            LAST_SCAN_TIMESTAMP_MS.set(System.currentTimeMillis());
            COMPLETED_SCAN_COUNT.incrementAndGet();
            if (summary != null && summary.hasChanges()) {
                Log.i(MediaScannerConfig.TAG, "Scan completed with changes: " + summary);
            }
            return summary;
        } catch (Throwable t) {
            Log.e(MediaScannerConfig.TAG, "Background media scan failed", t);
            return lastScanSummary;
        } finally {
            SCAN_IN_PROGRESS.set(false);
        }
    }

    private static void ensureInitialScanIfBackgroundThread(boolean mainThread) {
        if (COMPLETED_SCAN_COUNT.get() > 0L) {
            return;
        }
        if (!mainThread && appContext != null) {
            runScanInternal(false, false);
        } else if (autoBackgroundScanEnabled) {
            triggerDelayedAsyncScan(false, RESUME_SCAN_SETTLE_DELAY_MS);
        }
    }

    // ==================== ContentResolver Query Hooks ====================

    public static Cursor query(
            ContentResolver resolver,
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder
    ) {
        return query(resolver, uri, projection, selection, selectionArgs, sortOrder, null);
    }

    public static Cursor query(
            ContentResolver resolver,
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder,
            CancellationSignal cancellationSignal
    ) {
        if (resolver == null) return null;
        if (isInInternalQuery() || !isMediaStoreUri(uri)) {
            return resolver.query(uri, projection, selection, selectionArgs, sortOrder, cancellationSignal);
        }

        Context ctx = appContext;
        if (ctx == null) {
            return resolver.query(uri, projection, selection, selectionArgs, sortOrder, cancellationSignal);
        }
        if (!MediaScannerConfig.hasAnyMediaAccess(ctx)) {
            return new MatrixCursor(projection != null ? projection : new String[0]);
        }

        boolean mainThread = isMainThread();
        ensureInitialScanIfBackgroundThread(mainThread);
        MediaScannerDatabase db = MediaScannerDatabase.getInstance(ctx);

        if (mainThread) {
            // UI / Backup-Settings queries must never perform synchronous SAF disk copying
            // or stall waiting on a background scan write lock.
            return db.queryMediaStoreNonBlocking(
                    uri,
                    projection,
                    selection,
                    selectionArgs,
                    sortOrder,
                    null,
                    false,
                    false
            );
        }

        // Android 10 File-path opener quirk: wtr.n / byjh.b queries single-item URI for {"_data"}
        // to open new File(_data). For SAF-backed items, materialize on demand to local cache file.
        Cursor safMaterialized = maybeMaterializeSafDataCursor(ctx, resolver, db, uri, projection);
        if (safMaterialized != null) {
            return safMaterialized;
        }

        return db.queryMediaStore(
                uri,
                projection,
                selection,
                selectionArgs,
                sortOrder,
                null,
                false,
                false
        );
    }

    public static Cursor query(
            ContentResolver resolver,
            Uri uri,
            String[] projection,
            Bundle queryArgs,
            CancellationSignal cancellationSignal
    ) {
        if (resolver == null) return null;
        if (isInInternalQuery() || !isMediaStoreUri(uri)) {
            if (Build.VERSION.SDK_INT >= 26) {
                return resolver.query(uri, projection, queryArgs, cancellationSignal);
            }
            return resolver.query(uri, projection, null, null, null, cancellationSignal);
        }

        Context ctx = appContext;
        if (ctx == null) {
            if (Build.VERSION.SDK_INT >= 26) {
                return resolver.query(uri, projection, queryArgs, cancellationSignal);
            }
            return resolver.query(uri, projection, null, null, null, cancellationSignal);
        }
        if (!MediaScannerConfig.hasAnyMediaAccess(ctx)) {
            return new MatrixCursor(projection != null ? projection : new String[0]);
        }

        boolean mainThread = isMainThread();
        ensureInitialScanIfBackgroundThread(mainThread);
        MediaScannerDatabase db = MediaScannerDatabase.getInstance(ctx);

        if (mainThread) {
            return db.queryMediaStoreWithBundleNonBlocking(uri, projection, queryArgs);
        }

        Cursor safMaterialized = maybeMaterializeSafDataCursor(ctx, resolver, db, uri, projection);
        if (safMaterialized != null) {
            return safMaterialized;
        }

        return db.queryMediaStoreWithBundle(uri, projection, queryArgs);
    }

    // ==================== ContentResolver Stream & Type Hooks ====================

    public static InputStream openInputStream(
            ContentResolver resolver,
            Uri uri
    ) throws FileNotFoundException {
        if (resolver == null) {
            throw new FileNotFoundException("ContentResolver is null");
        }
        if (!isInInternalQuery() && isMediaStoreUri(uri)) {
            Context ctx = appContext;
            if (ctx != null) {
                if (!MediaScannerConfig.hasAnyMediaAccess(ctx)) {
                    throw new FileNotFoundException("Media access permission lost for " + uri);
                }
                long id = parseMediaStoreId(uri);
                if (id > 0L) {
                    MediaScannerDatabase db = MediaScannerDatabase.getInstance(ctx);
                    MediaScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
                    if (rec == null) {
                        rec = db.getRecordById(id);
                    }
                    if (rec != null && rec.isDeleted == 0) {
                        if (!TextUtils.isEmpty(rec.realFilePath)) {
                            File file = new File(rec.realFilePath);
                            if (file.isFile() && file.canRead()) {
                                return new FileInputStream(file);
                            }
                        }
                        if (!TextUtils.isEmpty(rec.safUri)) {
                            enterInternalQuery();
                            try {
                                InputStream is = resolver.openInputStream(Uri.parse(rec.safUri));
                                if (is != null) return is;
                            } finally {
                                exitInternalQuery();
                            }
                        }
                    }
                }
            }
        }
        return resolver.openInputStream(uri);
    }

    public static ParcelFileDescriptor openFileDescriptor(
            ContentResolver resolver,
            Uri uri,
            String mode
    ) throws FileNotFoundException {
        return openFileDescriptor(resolver, uri, mode, null);
    }

    public static ParcelFileDescriptor openFileDescriptor(
            ContentResolver resolver,
            Uri uri,
            String mode,
            CancellationSignal signal
    ) throws FileNotFoundException {
        if (resolver == null) {
            throw new FileNotFoundException("ContentResolver is null");
        }
        String effectiveMode = !TextUtils.isEmpty(mode) ? mode : "r";
        if (!isInInternalQuery() && isMediaStoreUri(uri)) {
            Context ctx = appContext;
            if (ctx != null) {
                if (!MediaScannerConfig.hasAnyMediaAccess(ctx)) {
                    throw new FileNotFoundException("Media access permission lost for " + uri);
                }
                long id = parseMediaStoreId(uri);
                if (id > 0L) {
                    MediaScannerDatabase db = MediaScannerDatabase.getInstance(ctx);
                    MediaScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
                    if (rec == null) {
                        rec = db.getRecordById(id);
                    }
                    if (rec != null && rec.isDeleted == 0) {
                        if (!TextUtils.isEmpty(rec.realFilePath)) {
                            File file = new File(rec.realFilePath);
                            if (file.isFile() && file.canRead()) {
                                return ParcelFileDescriptor.open(file, ParcelFileDescriptor.parseMode(effectiveMode));
                            }
                        }
                        if (!TextUtils.isEmpty(rec.safUri)) {
                            enterInternalQuery();
                            try {
                                ParcelFileDescriptor pfd = resolver.openFileDescriptor(
                                        Uri.parse(rec.safUri), effectiveMode, signal);
                                if (pfd != null) return pfd;
                            } catch (Throwable ignored) {
                            } finally {
                                exitInternalQuery();
                            }
                            // Fallback: materialize SAF stream to temp file only off the Main Thread
                            if (!isMainThread()) {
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
        }
        return resolver.openFileDescriptor(uri, effectiveMode, signal);
    }

    public static AssetFileDescriptor openAssetFileDescriptor(
            ContentResolver resolver,
            Uri uri,
            String mode
    ) throws FileNotFoundException {
        return openAssetFileDescriptor(resolver, uri, mode, null);
    }

    public static AssetFileDescriptor openAssetFileDescriptor(
            ContentResolver resolver,
            Uri uri,
            String mode,
            CancellationSignal signal
    ) throws FileNotFoundException {
        if (resolver == null) {
            throw new FileNotFoundException("ContentResolver is null");
        }
        String effectiveMode = !TextUtils.isEmpty(mode) ? mode : "r";
        if (!isInInternalQuery() && isMediaStoreUri(uri)) {
            Context ctx = appContext;
            if (ctx != null) {
                if (!MediaScannerConfig.hasAnyMediaAccess(ctx)) {
                    throw new FileNotFoundException("Media access permission lost for " + uri);
                }
                long id = parseMediaStoreId(uri);
                if (id > 0L) {
                    MediaScannerDatabase db = MediaScannerDatabase.getInstance(ctx);
                    MediaScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
                    if (rec == null) {
                        rec = db.getRecordById(id);
                    }
                    if (rec != null && rec.isDeleted == 0) {
                        if (!TextUtils.isEmpty(rec.realFilePath)) {
                            File file = new File(rec.realFilePath);
                            if (file.isFile() && file.canRead()) {
                                ParcelFileDescriptor pfd = ParcelFileDescriptor.open(
                                        file, ParcelFileDescriptor.parseMode(effectiveMode));
                                return new AssetFileDescriptor(pfd, 0, file.length());
                            }
                        }
                        if (!TextUtils.isEmpty(rec.safUri)) {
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
                                return new AssetFileDescriptor(pfd, 0, AssetFileDescriptor.UNKNOWN_LENGTH);
                            }
                        }
                    }
                }
            }
        }
        return resolver.openAssetFileDescriptor(uri, effectiveMode, signal);
    }

    public static String getType(ContentResolver resolver, Uri uri) {
        if (resolver == null || uri == null) return null;
        if (!isInInternalQuery() && isMediaStoreUri(uri)) {
            Context ctx = appContext;
            if (ctx != null) {
                long id = parseMediaStoreId(uri);
                if (id > 0L) {
                    MediaScannerDatabase db = MediaScannerDatabase.getInstance(ctx);
                    MediaScannerDatabase.ScannedMediaRecord rec = db.getActiveRecordByIdFast(id);
                    if (rec == null) {
                        rec = db.getRecordById(id);
                    }
                    if (rec != null && rec.isDeleted == 0 && !TextUtils.isEmpty(rec.mimeType)) {
                        return rec.mimeType;
                    }
                }
            }
        }
        return resolver.getType(uri);
    }

    // ==================== URI & SAF Materialization Helpers ====================

    public static boolean isMediaStoreUri(Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme();
        String authority = uri.getAuthority();
        if (!"content".equalsIgnoreCase(scheme) || !"media".equalsIgnoreCase(authority)) {
            return false;
        }
        String path = uri.getPath();
        if (path == null) return false;
        String lower = path.toLowerCase(Locale.US);
        return lower.contains("/file")
                || lower.contains("/images/media")
                || lower.contains("/video/media");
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
            Context ctx,
            ContentResolver resolver,
            MediaScannerDatabase db,
            Uri uri,
            String[] projection
    ) {
        if (projection == null || projection.length != 1 || !"_data".equals(projection[0])) {
            return null;
        }
        long id = parseMediaStoreId(uri);
        if (id <= 0L) return null;
        MediaScannerDatabase.ScannedMediaRecord rec = db.getRecordById(id);
        if (rec == null || rec.isDeleted != 0) return null;
        if (rec.sourceType != MediaScannerDatabase.SOURCE_SAF || TextUtils.isEmpty(rec.safUri)) {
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

    private static File materializeSafRecordToCache(
            Context ctx,
            ContentResolver resolver,
            MediaScannerDatabase.ScannedMediaRecord rec
    ) {
        if (ctx == null || resolver == null || rec == null || TextUtils.isEmpty(rec.safUri)) {
            return null;
        }
        File cacheDir = new File(ctx.getCacheDir(), "morphe_saf_media");
        if (!cacheDir.exists()) {
            cacheDir.mkdirs();
        }
        String safeName = (rec.displayName != null ? rec.displayName : ("media_" + rec.id))
                .replaceAll("[^a-zA-Z0-9._-]", "_");
        File outFile = new File(cacheDir, rec.id + "_" + safeName);
        if (outFile.isFile() && outFile.length() > 0 && outFile.length() == rec.sizeBytes) {
            return outFile;
        }
        enterInternalQuery();
        try (InputStream is = resolver.openInputStream(Uri.parse(rec.safUri));
             FileOutputStream fos = new FileOutputStream(outFile)) {
            if (is == null) return null;
            byte[] buf = new byte[16384];
            int r;
            while ((r = is.read(buf)) > 0) {
                fos.write(buf, 0, r);
            }
            fos.flush();
            return outFile;
        } catch (Throwable t) {
            Log.w(MediaScannerConfig.TAG, "Failed materializing SAF URI to cache: " + rec.safUri, t);
            return null;
        } finally {
            exitInternalQuery();
        }
    }

    private static synchronized void ensureSchedulerStarted() {
        if (executor != null) return;
        ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor(
                new java.util.concurrent.ThreadFactory() {
                    @Override
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                                } catch (Throwable ignored) {
                                }
                                r.run();
                            }
                        }, "MorpheMediaScannerWorker");
                        t.setDaemon(true);
                        return t;
                    }
                }
        );
        ses.scheduleWithFixedDelay(
                new Runnable() {
                    @Override
                    public void run() {
                        runScanInternal(false, false);
                    }
                },
                MediaScannerConfig.DEFAULT_SCAN_INTERVAL_SEC,
                MediaScannerConfig.DEFAULT_SCAN_INTERVAL_SEC,
                TimeUnit.SECONDS
        );
        executor = ses;
    }

    private static void registerRescanReceiver(Context context) {
        if (context == null || !RECEIVER_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        try {
            IntentFilter filter = new IntentFilter(MediaScannerConfig.ACTION_RESCAN);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    if (intent == null) return;
                    String addRoot = intent.getStringExtra("add_root");
                    if (!TextUtils.isEmpty(addRoot)) {
                        MediaScannerConfig.addCustomScanRoot(ctx, addRoot);
                    }
                    String removeRoot = intent.getStringExtra("remove_root");
                    if (!TextUtils.isEmpty(removeRoot)) {
                        MediaScannerConfig.removeCustomScanRoot(ctx, removeRoot);
                    }
                    String addSaf = intent.getStringExtra("add_saf_uri");
                    if (!TextUtils.isEmpty(addSaf)) {
                        MediaScannerConfig.addCustomSafTreeUri(ctx, Uri.parse(addSaf));
                    }
                    boolean fullScan = intent.getBooleanExtra("full_scan", false);
                    MediaScannerConfig.invalidatePermissionCache();
                    triggerAsyncScan(fullScan);
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            } else {
                context.registerReceiver(receiver, filter);
            }
        } catch (Throwable t) {
            Log.w(MediaScannerConfig.TAG, "Could not register ACTION_RESCAN receiver", t);
        }
    }
}
