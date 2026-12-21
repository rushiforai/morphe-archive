/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Scheduled and on-demand cleanup for Locket Extra logs, temporary caches, and optional drafts.

package me.toidicakhia.extension.locket.debug;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.camera.LocketDraftStore;

@SuppressWarnings("unused")
public final class LocketStorageCleaner {

    private static final String TAG = "LocketStorageCleaner";

    public static final long HOUR_MS = 3_600_000L;
    public static final long MIN_CACHE_SAFETY_GRACE_MS = HOUR_MS;
    public static final long AUTO_CLEANUP_THROTTLE_MS = HOUR_MS;

    private static final String LOGS_DIR_NAME = "logs";
    private static final String ACTIVE_LOG_NAME = "locket-extra.log";
    private static final String EXPORTED_LOG_PREFIX = "locket-extra-";
    private static final String LOG_SUFFIX = ".log";
    private static final String TMP_SUFFIX = ".tmp";
    private static final String MOTION_DIR_NAME = "locket_motion";
    private static final String NOCROP_DIR_NAME = "locket_nocrop";
    private static final String DRAFTS_DIR_NAME = "locket_drafts";
    private static final String BOOKMARKS_DIR_NAME = "locket_bookmarks";
    private static final String HOST_DRAFTS_DIR_NAME = "drafts";
    static final String[] FILES_APP_CACHE_SUBDIRS = {
        "image_cache", "coil_cache", "glide_cache", "image_manager_disk_cache", "video-cache"
    };
    private static final String EXIF_TMP_PREFIX = ".locket_scrub_";
    private static final String PENDING_CAPTURE_PREFIX = "capture.pending.";
    static final int MAX_SCAN_DEPTH = 6;
    private static final int MAX_SHALLOW_DEPTH = 2;

    private static final AtomicBoolean CLEANUP_IN_PROGRESS = new AtomicBoolean(false);
    private static final ExecutorService CLEANER_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "LocketStorageCleaner");
        thread.setDaemon(true);
        return thread;
    });

    enum Category {
        LOG,
        EXT_CACHE,
        PENDING_CAPTURE,
        APP_CACHE,
        PROTECTED
    }

    private enum WalkScope {
        FILES_ROOT,
        FILES_EXIF_ONLY,
        FILES_LOGS,
        FILES_DRAFTS,
        FILES_HOST_DRAFTS,
        FILES_APP_CACHE,
        CACHE_ROOT,
        EXT_CACHE_TREE,
        EXTERNAL_CACHE_ROOT,
        EXTERNAL_DOWNLOADS
    }

    private interface StorageVisitor {
        boolean onFile(File file, Category category, boolean isActiveLog, boolean requiresGrace);

        boolean onPendingDir(File dir);

        boolean canDeleteEmptyDir(WalkScope scope, int depth, boolean deletedAnyInDir);
    }

    private LocketStorageCleaner() {}

    public static final class Policy {
        public final int logAutoDeleteHours;
        public final int cacheAutoDeleteHours;
        public final int draftAutoDeleteHours;
        public final boolean includeAppCache;
        public final boolean manualClean;

        public Policy(int logAutoDeleteHours, int cacheAutoDeleteHours,
                int draftAutoDeleteHours, boolean includeAppCache) {
            this(logAutoDeleteHours, cacheAutoDeleteHours, draftAutoDeleteHours, includeAppCache, false);
        }

        public Policy(int logAutoDeleteHours, int cacheAutoDeleteHours, int draftAutoDeleteHours,
                boolean includeAppCache, boolean manualClean) {
            this.logAutoDeleteHours = Math.max(0, logAutoDeleteHours);
            this.cacheAutoDeleteHours = Math.max(0, cacheAutoDeleteHours);
            this.draftAutoDeleteHours = Math.max(0, draftAutoDeleteHours);
            this.includeAppCache = includeAppCache;
            this.manualClean = manualClean;
        }

        public static Policy fromSettings() {
            return new Policy(LocketSettings.getLogAutoDeleteHours(), LocketSettings.getCacheAutoDeleteHours(),
                    LocketSettings.getDraftAutoDeleteHours(), LocketSettings.isAutoCleanAppCacheEnabled(), false);
        }

        public static Policy forManualClean(boolean includeAppCache) {
            return new Policy(0, 0, 0, includeAppCache, true);
        }

        public boolean hasScheduledWork() {
            return logAutoDeleteHours > 0 || cacheAutoDeleteHours > 0 || draftAutoDeleteHours > 0;
        }
    }

    public static final class CleanupResult {
        public final int deletedLogFiles;
        public final long freedLogBytes;
        public final int deletedCacheFiles;
        public final long freedCacheBytes;
        public final int deletedAppCacheFiles;
        public final long freedAppCacheBytes;
        public final int deletedDrafts;

        public CleanupResult(int deletedLogFiles, long freedLogBytes, int deletedCacheFiles, long freedCacheBytes,
                int deletedAppCacheFiles, long freedAppCacheBytes, int deletedDrafts) {
            this.deletedLogFiles = deletedLogFiles;
            this.freedLogBytes = freedLogBytes;
            this.deletedCacheFiles = deletedCacheFiles;
            this.freedCacheBytes = freedCacheBytes;
            this.deletedAppCacheFiles = deletedAppCacheFiles;
            this.freedAppCacheBytes = freedAppCacheBytes;
            this.deletedDrafts = deletedDrafts;
        }

        public int totalDeletedFiles() {
            return deletedLogFiles + deletedCacheFiles + deletedAppCacheFiles + deletedDrafts;
        }

        public long totalFreedBytes() {
            return freedLogBytes + freedCacheBytes + freedAppCacheBytes;
        }

        CleanupResult withDeletedDrafts(int drafts) {
            return new CleanupResult(deletedLogFiles, freedLogBytes, deletedCacheFiles, freedCacheBytes,
                    deletedAppCacheFiles, freedAppCacheBytes, drafts);
        }
    }

    public static final class UsageStats {
        public final long logBytes;
        public final long extensionCacheBytes;
        public final long appCacheBytes;

        public UsageStats(long logBytes, long extensionCacheBytes, long appCacheBytes) {
            this.logBytes = Math.max(0L, logBytes);
            this.extensionCacheBytes = Math.max(0L, extensionCacheBytes);
            this.appCacheBytes = Math.max(0L, appCacheBytes);
        }

        public long totalBytes(boolean includeAppCache) {
            return logBytes + extensionCacheBytes + (includeAppCache ? appCacheBytes : 0L);
        }
    }

    public interface CleanupCallback {
        void onComplete(CleanupResult result);
    }

    public interface UsageCallback {
        void onMeasured(UsageStats stats);
    }

    static boolean shouldRunScheduledCleanup(Policy policy, long nowMs, long lastRunMs) {
        if (policy == null || !policy.hasScheduledWork()) {
            return false;
        }
        return !(lastRunMs > 0L && nowMs >= lastRunMs && (nowMs - lastRunMs) < AUTO_CLEANUP_THROTTLE_MS);
    }

    public static void maybeRunScheduledCleanupAsync(Context context) {
        if (context == null) {
            return;
        }
        final Context app = resolveAppContext(context);
        final Policy policy = Policy.fromSettings();
        final long nowMs = System.currentTimeMillis();
        long lastRunMs = LocketSettings.getLastAutoCleanupMs();
        if (!shouldRunScheduledCleanup(policy, nowMs, lastRunMs)) {
            return;
        }
        if (!CLEANUP_IN_PROGRESS.compareAndSet(false, true)) {
            return;
        }
        try {
            CLEANER_EXECUTOR.execute(() -> {
                try {
                    CleanupResult result = runCleanup(app, policy, System.currentTimeMillis());
                    LocketSettings.setLastAutoCleanupMs(app, System.currentTimeMillis());
                    if (result.totalDeletedFiles() > 0) {
                        LocketLogger.i(
                                TAG,
                                "Auto-cleanup removed " + result.totalDeletedFiles()
                                        + " item(s), freed " + formatBytes(result.totalFreedBytes())
                                        + " (logs=" + result.deletedLogFiles + ", cache=" + result.deletedCacheFiles
                                        + ", appCache=" + result.deletedAppCacheFiles
                                        + ", drafts=" + result.deletedDrafts + ")");
                    } else {
                        LocketLogger.d(TAG, "Auto-cleanup checked storage; nothing expired");
                    }
                } catch (Throwable error) {
                    LocketLogger.w(TAG, "Scheduled storage cleanup failed", error);
                } finally {
                    CLEANUP_IN_PROGRESS.set(false);
                }
            });
        } catch (Throwable error) {
            CLEANUP_IN_PROGRESS.set(false);
        }
    }

    public static void cleanNowAsync(Context context, CleanupCallback callback) {
        if (context == null) {
            if (callback != null) {
                callback.onComplete(new CleanupResult(0, 0L, 0, 0L, 0, 0L, 0));
            }
            return;
        }
        final Context app = resolveAppContext(context);
        final Policy policy = Policy.forManualClean(LocketSettings.isAutoCleanAppCacheEnabled());
        CLEANER_EXECUTOR.execute(() -> {
            CleanupResult result = new CleanupResult(0, 0L, 0, 0L, 0, 0L, 0);
            try {
                result = runCleanup(app, policy, System.currentTimeMillis());
                LocketSettings.setLastAutoCleanupMs(app, System.currentTimeMillis());
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Manual storage cleanup failed", error);
            }
            if (callback != null) {
                callback.onComplete(result);
            }
        });
    }

    public static UsageStats measureUsage(Context context) {
        if (context == null) {
            return new UsageStats(0L, 0L, 0L);
        }
        Context app = resolveAppContext(context);
        return measureUsage(safeFilesDir(app), safeCacheDir(app),
                safeExternalCacheDir(app), safeExternalDownloadsDir(app));
    }

    public static void measureUsageAsync(Context context, UsageCallback callback) {
        if (callback == null) {
            return;
        }
        if (context == null) {
            callback.onMeasured(new UsageStats(0L, 0L, 0L));
            return;
        }
        final Context app = resolveAppContext(context);
        CLEANER_EXECUTOR.execute(() -> {
            UsageStats stats = new UsageStats(0L, 0L, 0L);
            try {
                stats = measureUsage(app);
            } catch (Throwable ignored) {
            }
            callback.onMeasured(stats);
        });
    }

    public static UsageStats measureUsage(File filesDir, File cacheDir,
            File externalCacheDir, File externalDownloadsDir) {
        final long[] logBytes = {0L};
        final long[] extCacheBytes = {0L};
        final long[] appCacheBytes = {0L};

        visitStorage(filesDir, cacheDir, externalCacheDir, externalDownloadsDir, new StorageVisitor() {
            @Override
            public boolean onFile(File file, Category category, boolean isActiveLog, boolean requiresGrace) {
                long size = safeLength(file);
                switch (category) {
                    case LOG:
                        logBytes[0] += size;
                        break;
                    case EXT_CACHE:
                    case PENDING_CAPTURE:
                        extCacheBytes[0] += size;
                        break;
                    case APP_CACHE:
                        appCacheBytes[0] += size;
                        break;
                    case PROTECTED:
                    default:
                        break;
                }
                return false;
            }

            @Override
            public boolean onPendingDir(File dir) {
                extCacheBytes[0] += sumTreeBytes(dir, 0);
                return false;
            }

            @Override
            public boolean canDeleteEmptyDir(WalkScope scope, int depth, boolean deletedAnyInDir) {
                return false;
            }
        });

        return new UsageStats(logBytes[0], extCacheBytes[0], appCacheBytes[0]);
    }

    static long pruneAppCache(Context context) {
        if (context == null) {
            return 0L;
        }
        Context app = resolveAppContext(context);
        return pruneAppCache(safeFilesDir(app), safeCacheDir(app),
                safeExternalCacheDir(app), System.currentTimeMillis());
    }

    static long pruneAppCache(File filesDir, File cacheDir, File externalCacheDir, long nowMs) {
        final long graceCutoff = nowMs - MIN_CACHE_SAFETY_GRACE_MS;
        final Counter appCache = new Counter();
        visitStorage(filesDir, cacheDir, externalCacheDir, null, new StorageVisitor() {
            @Override
            public boolean onFile(File file, Category category, boolean isActiveLog, boolean requiresGrace) {
                if (category != Category.APP_CACHE) {
                    return false;
                }
                if (isOlderThan(file, graceCutoff)) {
                    return deleteFileAndCount(file, appCache);
                }
                return false;
            }

            @Override
            public boolean onPendingDir(File dir) {
                return false;
            }

            @Override
            public boolean canDeleteEmptyDir(WalkScope scope, int depth, boolean deletedAnyInDir) {
                if (depth == 0) {
                    return false;
                }
                switch (scope) {
                    case CACHE_ROOT:
                    case FILES_APP_CACHE:
                    case EXTERNAL_CACHE_ROOT:
                        return true;
                    default:
                        return false;
                }
            }
        });
        return appCache.bytes;
    }

    public static CleanupResult pruneStorage(File filesDir, File cacheDir, File externalCacheDir,
            File externalDownloadsDir, Policy policy, long nowMs) {
        return pruneStorageInternal(filesDir, cacheDir, externalCacheDir, externalDownloadsDir, policy, nowMs, null);
    }

    private static CleanupResult runCleanup(Context app, Policy policy, long nowMs) {
        CleanupResult result = pruneStorageInternal(
                safeFilesDir(app),
                safeCacheDir(app),
                safeExternalCacheDir(app),
                safeExternalDownloadsDir(app),
                policy,
                nowMs,
                () -> {
                    LocketLogger.clear();
                    LocketLogger.flushQuietly(500L);
                });

        int deletedDrafts = 0;
        if (!policy.manualClean && policy.draftAutoDeleteHours > 0) {
            try {
                deletedDrafts = LocketDraftStore.pruneOlderThan(app, policy.draftAutoDeleteHours * HOUR_MS);
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Draft auto-delete failed", error);
            }
        }
        return deletedDrafts > 0 ? result.withDeletedDrafts(deletedDrafts) : result;
    }

    static CleanupResult pruneStorageInternal(File filesDir, File cacheDir, File externalCacheDir,
            File externalDownloadsDir, Policy policy, long nowMs, Runnable clearActiveLogAction) {
        if (policy == null) {
            return new CleanupResult(0, 0L, 0, 0L, 0, 0L, 0);
        }

        final boolean pruneLogs = policy.manualClean || policy.logAutoDeleteHours > 0;
        final boolean pruneExtCache = policy.manualClean || policy.cacheAutoDeleteHours > 0;
        final boolean pruneAppCache = pruneExtCache && policy.includeAppCache;

        final long logCutoff = policy.manualClean ? Long.MAX_VALUE : nowMs - policy.logAutoDeleteHours * HOUR_MS;
        final long graceCutoff = nowMs - MIN_CACHE_SAFETY_GRACE_MS;
        final long scheduledCutoff = nowMs - Math.max(MIN_CACHE_SAFETY_GRACE_MS, policy.cacheAutoDeleteHours * HOUR_MS);
        final long extTempCutoff = policy.manualClean ? Long.MAX_VALUE : scheduledCutoff;
        final long pendingCutoff = policy.manualClean ? graceCutoff : scheduledCutoff;
        final long appCacheCutoff = policy.manualClean ? graceCutoff : scheduledCutoff;

        final Counter logs = new Counter();
        final Counter extCache = new Counter();
        final Counter appCache = new Counter();
        final boolean[] activeLogCleared = {false};

        visitStorage(filesDir, cacheDir, externalCacheDir, externalDownloadsDir, new StorageVisitor() {
            @Override
            public boolean onFile(File file, Category category, boolean isActiveLog, boolean requiresGrace) {
                switch (category) {
                    case LOG:
                        if (!pruneLogs) {
                            return false;
                        }
                        if (isActiveLog) {
                            if (policy.manualClean || isOlderThan(file, logCutoff)) {
                                long size = safeLength(file);
                                if (!activeLogCleared[0] && clearActiveLogAction != null) {
                                    clearActiveLogAction.run();
                                    activeLogCleared[0] = true;
                                }
                                if (file.exists()) {
                                    file.delete();
                                }
                                if (!file.exists() || safeLength(file) < size) {
                                    logs.record(size);
                                    return true;
                                }
                            }
                            return false;
                        }
                        if (policy.manualClean || isOlderThan(file, logCutoff)) {
                            return deleteFileAndCount(file, logs);
                        }
                        return false;

                    case EXT_CACHE:
                        if (!pruneExtCache) {
                            return false;
                        }
                        long cutoff = requiresGrace ? pendingCutoff : extTempCutoff;
                        if (isOlderThan(file, cutoff)) {
                            return deleteFileAndCount(file, extCache);
                        }
                        return false;

                    case PENDING_CAPTURE:
                        if (!pruneExtCache) {
                            return false;
                        }
                        if (isOlderThan(file, pendingCutoff)) {
                            return deleteFileAndCount(file, extCache);
                        }
                        return false;

                    case APP_CACHE:
                        if (!pruneAppCache) {
                            return false;
                        }
                        if (isOlderThan(file, appCacheCutoff)) {
                            return deleteFileAndCount(file, appCache);
                        }
                        return false;

                    case PROTECTED:
                    default:
                        return false;
                }
            }

            @Override
            public boolean onPendingDir(File dir) {
                if (!pruneExtCache) {
                    return false;
                }
                if (isTreeOlderThan(dir, pendingCutoff, 0)) {
                    deleteTreeAndCount(dir, extCache, 0);
                    return true;
                }
                return false;
            }

            @Override
            public boolean canDeleteEmptyDir(WalkScope scope, int depth, boolean deletedAnyInDir) {
                if (depth == 0) {
                    return false;
                }
                switch (scope) {
                    case EXT_CACHE_TREE:
                        return pruneExtCache;
                    case FILES_HOST_DRAFTS:
                        return deletedAnyInDir;
                    case CACHE_ROOT:
                        return pruneAppCache || deletedAnyInDir;
                    case FILES_APP_CACHE:
                    case EXTERNAL_CACHE_ROOT:
                        return pruneAppCache;
                    default:
                        return false;
                }
            }
        });

        // On manual clean, always clear the in-memory logger even if locket-extra.log was not on disk.
        if (policy.manualClean && !activeLogCleared[0] && clearActiveLogAction != null) {
            clearActiveLogAction.run();
        }

        return new CleanupResult(logs.count, logs.bytes, extCache.count, extCache.bytes, appCache.count,
                appCache.bytes, 0);
    }

    private static void visitStorage(File filesDir, File cacheDir, File externalCacheDir,
            File externalDownloadsDir, StorageVisitor visitor) {
        if (filesDir != null) {
            walkDir(filesDir, WalkScope.FILES_ROOT, 0, visitor);
        }
        if (externalDownloadsDir != null) {
            walkDir(externalDownloadsDir, WalkScope.EXTERNAL_DOWNLOADS, 0, visitor);
        }
        if (cacheDir != null) {
            walkDir(cacheDir, WalkScope.CACHE_ROOT, 0, visitor);
        }
        if (externalCacheDir != null && !externalCacheDir.equals(cacheDir)) {
            walkDir(externalCacheDir, WalkScope.EXTERNAL_CACHE_ROOT, 0, visitor);
        }
    }

    private static boolean walkDir(File dir, WalkScope scope, int depth, StorageVisitor visitor) {
        if (dir == null || !dir.isDirectory() || depth > maxDepthFor(scope) || isSymlink(dir)) {
            return false;
        }
        File[] children = listFilesSafe(dir);
        if (children == null) {
            return false;
        }
        boolean deletedAny = false;
        for (File child : children) {
            if (isSymlink(child)) {
                continue;
            }
            if (child.isDirectory()) {
                if (walkChildDirectory(child, scope, depth, visitor)) {
                    deletedAny = true;
                }
            } else if (child.isFile()) {
                Category category = classifyRegularFile(child, scope);
                if (category != Category.PROTECTED) {
                    boolean activeLog = (scope == WalkScope.FILES_LOGS && isActiveLog(child));
                    boolean grace = requiresGrace(child, category, scope);
                    if (visitor.onFile(child, category, activeLog, grace)) {
                        deletedAny = true;
                    }
                }
            }
        }
        if (visitor.canDeleteEmptyDir(scope, depth, deletedAny)) {
            File[] remaining = listFilesSafe(dir);
            if (remaining != null && remaining.length == 0 && dir.delete()) {
                return true;
            }
        }
        return deletedAny;
    }

    private static boolean walkChildDirectory(File child, WalkScope scope, int depth, StorageVisitor visitor) {
        String name = child.getName();
        switch (scope) {
            case FILES_ROOT:
                if (LOGS_DIR_NAME.equals(name)) {
                    walkDir(child, WalkScope.FILES_LOGS, 0, visitor);
                } else if (DRAFTS_DIR_NAME.equals(name)) {
                    walkDir(child, WalkScope.FILES_DRAFTS, 0, visitor);
                } else if (BOOKMARKS_DIR_NAME.equals(name)) {
                    // Offline bookmarks vault is user-owned data; never descend or auto-delete.
                    return false;
                } else if (HOST_DRAFTS_DIR_NAME.equals(name)) {
                    walkDir(child, WalkScope.FILES_HOST_DRAFTS, 0, visitor);
                } else if (isFilesAppCacheSubdir(name)) {
                    walkDir(child, WalkScope.FILES_APP_CACHE, 0, visitor);
                } else if (depth < MAX_SHALLOW_DEPTH) {
                    walkDir(child, WalkScope.FILES_EXIF_ONLY, depth + 1, visitor);
                }
                return false;

            case FILES_EXIF_ONLY:
                if (depth < MAX_SHALLOW_DEPTH) {
                    walkDir(child, WalkScope.FILES_EXIF_ONLY, depth + 1, visitor);
                }
                return false;

            case FILES_HOST_DRAFTS:
                if (isPendingCaptureName(name)) {
                    return visitor.onPendingDir(child);
                }
                if (depth < MAX_SHALLOW_DEPTH) {
                    return walkDir(child, WalkScope.FILES_HOST_DRAFTS, depth + 1, visitor);
                }
                return false;

            case FILES_APP_CACHE:
                if (isPendingCaptureName(name)) {
                    return false;
                }
                if (depth < MAX_SCAN_DEPTH) {
                    return walkDir(child, WalkScope.FILES_APP_CACHE, depth + 1, visitor);
                }
                return false;

            case CACHE_ROOT:
                if (depth == 0 && (MOTION_DIR_NAME.equals(name) || NOCROP_DIR_NAME.equals(name))) {
                    walkDir(child, WalkScope.EXT_CACHE_TREE, 0, visitor);
                    return false;
                }
                if (isPendingCaptureName(name)) {
                    return visitor.onPendingDir(child);
                }
                if (depth < MAX_SCAN_DEPTH) {
                    return walkDir(child, WalkScope.CACHE_ROOT, depth + 1, visitor);
                }
                return false;

            case EXT_CACHE_TREE:
                if (depth < MAX_SCAN_DEPTH) {
                    return walkDir(child, WalkScope.EXT_CACHE_TREE, depth + 1, visitor);
                }
                return false;

            case EXTERNAL_CACHE_ROOT:
                if (isPendingCaptureName(name)) {
                    return false;
                }
                if (depth < MAX_SCAN_DEPTH) {
                    return walkDir(child, WalkScope.EXTERNAL_CACHE_ROOT, depth + 1, visitor);
                }
                return false;

            case FILES_LOGS:
            case FILES_DRAFTS:
            case EXTERNAL_DOWNLOADS:
            default:
                return false;
        }
    }

    private static boolean isFilesAppCacheSubdir(String name) {
        if (name == null) {
            return false;
        }
        for (String subdir : FILES_APP_CACHE_SUBDIRS) {
            if (subdir.equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static int maxDepthFor(WalkScope scope) {
        switch (scope) {
            case FILES_LOGS:
            case FILES_DRAFTS:
            case EXTERNAL_DOWNLOADS:
                return 0;
            case FILES_ROOT:
            case FILES_EXIF_ONLY:
            case FILES_HOST_DRAFTS:
                return MAX_SHALLOW_DEPTH;
            case FILES_APP_CACHE:
            case CACHE_ROOT:
            case EXT_CACHE_TREE:
            case EXTERNAL_CACHE_ROOT:
            default:
                return MAX_SCAN_DEPTH;
        }
    }

    private static Category classifyRegularFile(File file, WalkScope scope) {
        String name = file.getName();
        switch (scope) {
            case FILES_LOGS:
                return (isActiveLog(file) || isExportedLog(file) || isTmpFile(file))
                        ? Category.LOG
                        : Category.PROTECTED;

            case EXTERNAL_DOWNLOADS:
                return isExportedLog(file) ? Category.LOG : Category.PROTECTED;

            case FILES_DRAFTS:
                // Only orphan *.tmp files inside locket_drafts (never drafts.json or indexed media)
                return isTmpFile(file) ? Category.EXT_CACHE : Category.PROTECTED;

            case FILES_HOST_DRAFTS:
                if (isPendingCaptureName(name)) {
                    return Category.PENDING_CAPTURE;
                }
                return isExifScrubTemp(file) ? Category.EXT_CACHE : Category.PROTECTED;

            case FILES_ROOT:
            case FILES_EXIF_ONLY:
                // Protects custom imported fonts (akira_custom_font.ttf), VIP store files,
                // bookmarks, databases, and all other user data under filesDir.
                return isExifScrubTemp(file) ? Category.EXT_CACHE : Category.PROTECTED;

            case FILES_APP_CACHE:
                if (isPendingCaptureName(name) || isExifScrubTemp(file)) {
                    return Category.PROTECTED;
                }
                return Category.APP_CACHE;

            case EXT_CACHE_TREE:
                return Category.EXT_CACHE;

            case CACHE_ROOT:
                if (isPendingCaptureName(name)) {
                    return Category.PENDING_CAPTURE;
                }
                if (isExifScrubTemp(file)) {
                    return Category.EXT_CACHE;
                }
                return Category.APP_CACHE;

            case EXTERNAL_CACHE_ROOT:
                if (isPendingCaptureName(name) || isExifScrubTemp(file)) {
                    return Category.PROTECTED;
                }
                return Category.APP_CACHE;

            default:
                return Category.PROTECTED;
        }
    }

    private static boolean requiresGrace(File file, Category category, WalkScope scope) {
        if (category == Category.PENDING_CAPTURE || category == Category.APP_CACHE) {
            return true;
        }
        if (category == Category.EXT_CACHE) {
            return scope == WalkScope.FILES_DRAFTS || isExifScrubTemp(file);
        }
        return false;
    }

    public static String formatBytes(long bytes) {
        if (bytes <= 0L) {
            return "0 B";
        }
        if (bytes < 1024L) {
            return bytes + " B";
        }
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        }
        return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    private static boolean isTreeOlderThan(File file, long cutoffMs, int depth) {
        if (file == null || depth > MAX_SCAN_DEPTH || isSymlink(file)) {
            return false;
        }
        if (!isOlderThan(file, cutoffMs)) {
            return false;
        }
        if (file.isDirectory()) {
            File[] children = listFilesSafe(file);
            if (children != null) {
                for (File child : children) {
                    if (!isTreeOlderThan(child, cutoffMs, depth + 1)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static void deleteTreeAndCount(File target, Counter counter, int depth) {
        if (target == null || depth > MAX_SCAN_DEPTH || isSymlink(target)) {
            return;
        }
        if (target.isDirectory()) {
            File[] children = listFilesSafe(target);
            if (children != null) {
                for (File child : children) {
                    deleteTreeAndCount(child, counter, depth + 1);
                }
            }
            target.delete();
        } else if (isRegularFile(target)) {
            deleteFileAndCount(target, counter);
        }
    }

    private static long sumTreeBytes(File file, int depth) {
        if (file == null || !file.exists() || depth > MAX_SCAN_DEPTH || isSymlink(file)) {
            return 0L;
        }
        if (file.isFile()) {
            return safeLength(file);
        }
        long total = 0L;
        File[] children = listFilesSafe(file);
        if (children != null) {
            for (File child : children) {
                total += sumTreeBytes(child, depth + 1);
            }
        }
        return total;
    }

    private static boolean deleteFileAndCount(File file, Counter counter) {
        long size = safeLength(file);
        if (file.delete()) {
            counter.record(size);
            return true;
        }
        return false;
    }

    private static boolean isActiveLog(File file) {
        return ACTIVE_LOG_NAME.equals(file.getName());
    }

    private static boolean isExportedLog(File file) {
        String name = file.getName();
        return name.startsWith(EXPORTED_LOG_PREFIX) && name.endsWith(LOG_SUFFIX) && !ACTIVE_LOG_NAME.equals(name);
    }

    private static boolean isTmpFile(File file) {
        return file.getName().endsWith(TMP_SUFFIX);
    }

    private static boolean isExifScrubTemp(File file) {
        String name = file.getName();
        return name.startsWith(EXIF_TMP_PREFIX) && name.endsWith(TMP_SUFFIX);
    }

    private static boolean isPendingCaptureName(String name) {
        return name != null && name.startsWith(PENDING_CAPTURE_PREFIX);
    }

    private static boolean isOlderThan(File file, long cutoffMs) {
        if (cutoffMs == Long.MAX_VALUE) {
            return true;
        }
        long modified = file.lastModified();
        return modified > 0L && modified < cutoffMs;
    }

    private static boolean isRegularFile(File file) {
        return file != null && file.isFile() && !isSymlink(file);
    }

    static boolean isSymlink(File file) {
        if (file == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT == 0 || Build.VERSION.SDK_INT >= 26) {
            try {
                return Files.isSymbolicLink(file.toPath());
            } catch (SecurityException | InvalidPathException error) {
                return true;
            } catch (Throwable ignored) {
                // Fall through to canonical-path comparison if java.nio.file is unavailable.
            }
        }
        return isSymlinkByCanonicalPath(file);
    }

    static boolean isSymlinkByCanonicalPath(File file) {
        if (file == null) {
            return false;
        }
        try {
            File parent = file.getParentFile();
            File candidate =
                    parent == null ? file.getAbsoluteFile() : new File(parent.getCanonicalFile(), file.getName());
            return !candidate.getCanonicalPath().equals(candidate.getAbsolutePath());
        } catch (IOException | SecurityException error) {
            // Fail closed: treat unverifiable paths as symlinks so they are never traversed/deleted.
            return true;
        }
    }

    private static File[] listFilesSafe(File dir) {
        if (dir == null || !dir.isDirectory()) {
            return null;
        }
        try {
            return dir.listFiles();
        } catch (SecurityException ignored) {
            return null;
        }
    }

    private static long safeLength(File file) {
        try {
            return Math.max(0L, file.length());
        } catch (SecurityException ignored) {
            return 0L;
        }
    }

    private static Context resolveAppContext(Context context) {
        try {
            Context app = context.getApplicationContext();
            return app != null ? app : context;
        } catch (RuntimeException ignored) {
            return context;
        }
    }

    private static File safeFilesDir(Context context) {
        try {
            return context.getFilesDir();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static File safeCacheDir(Context context) {
        try {
            return context.getCacheDir();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static File safeExternalCacheDir(Context context) {
        try {
            return context.getExternalCacheDir();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static File safeExternalDownloadsDir(Context context) {
        try {
            return context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static final class Counter {
        int count;
        long bytes;

        void record(long freedBytes) {
            count++;
            bytes += Math.max(0L, freedBytes);
        }
    }
}
