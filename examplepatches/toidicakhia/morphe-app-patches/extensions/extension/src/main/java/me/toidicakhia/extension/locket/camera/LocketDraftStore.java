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
// Persistent local store for saved Moment drafts and media files.

package me.toidicakhia.extension.locket.camera;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Persists up to {@value #MAX_DRAFTS} captured photo/video Moment drafts in app-private storage
 * ({@code filesDir/locket_drafts/}) outside {@code cacheDir} so cache cleanup never evicts saved
 * drafts.
 *
 * <p>All media copies and {@code drafts.json} writes use atomic temp-file + {@code fd.sync()} +
 * rename. Each media file is capped at {@value #MAX_MEDIA_BYTES} bytes (25 MiB).
 */
@SuppressWarnings("unused")
public final class LocketDraftStore {

    private static final String TAG = "LocketDraftStore";

    public static final int MAX_DRAFTS = 25;
    public static final long MAX_MEDIA_BYTES = 25L * 1024L * 1024L;
    public static final int MAX_CAPTION_LENGTH = 5000;

    public static final String TYPE_PHOTO = "photo";
    public static final String TYPE_VIDEO = "video";

    private static final String DIR_NAME = "locket_drafts";
    private static final String INDEX_FILE_NAME = "drafts.json";
    /** Copy of an incomplete index; while it exists no media is swept. */
    private static final String BROKEN_INDEX_FILE_NAME = INDEX_FILE_NAME + ".broken";
    private static final long MAX_INDEX_FILE_BYTES = 4L * 1024L * 1024L;
    private static final int COPY_BUFFER_SIZE = 16384;

    private static final Object LOCK = new Object();
    private static final Object IO_LOCK = new Object();
    private static final AtomicInteger ID_SEQ = new AtomicInteger(0);
    private static final AtomicLong PERSIST_GEN = new AtomicLong(0L);
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketDraftsIO");
        t.setDaemon(true);
        return t;
    });

    private static final List<DraftRecord> DRAFTS = new ArrayList<>();
    private static volatile File draftsDir;
    private static boolean loaded;
    private static File indexNeedingBackup;
    private static volatile int cachedDraftCount;

    /**
     * Immutable snapshot describing one locally saved Moment draft.
     */
    public static final class DraftRecord {
        public final String id;
        public final String mediaType;
        public final String imageFileName;
        public final String videoFileName;
        public final long durationMs;
        public final long fileSize;
        public final String caption;
        public final long createdAtMs;
        public final long updatedAtMs;

        public DraftRecord(String id, String mediaType, String imageFileName, String videoFileName, long durationMs,
                long fileSize, String caption, long createdAtMs, long updatedAtMs) {
            this.id = id;
            this.mediaType = mediaType;
            this.imageFileName = imageFileName;
            this.videoFileName = videoFileName == null ? "" : videoFileName;
            this.durationMs = Math.max(0L, durationMs);
            this.fileSize = Math.max(0L, fileSize);
            this.caption = caption == null ? "" : caption;
            this.createdAtMs = createdAtMs;
            this.updatedAtMs = updatedAtMs;
        }

        public boolean isVideo() {
            return TYPE_VIDEO.equals(mediaType) && !videoFileName.isEmpty();
        }
    }

    private LocketDraftStore() {}

    /**
     * Initializes the persistent drafts directory under {@code appContext.getFilesDir()/locket_drafts}
     * and schedules an asynchronous index load. Safe to call repeatedly from any thread.
     */
    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        File filesDir = (app != null ? app : context).getFilesDir();
        if (filesDir == null) {
            return;
        }
        File dir = new File(filesDir, DIR_NAME);
        boolean shouldLoadAsync = false;
        synchronized (LOCK) {
            if (!dir.equals(draftsDir)) {
                draftsDir = dir;
                loaded = false;
                DRAFTS.clear();
                cachedDraftCount = 0;
                shouldLoadAsync = true;
            } else if (!loaded) {
                shouldLoadAsync = true;
            }
        }
        if (shouldLoadAsync) {
            IO_EXECUTOR.execute(LocketDraftStore::ensureLoaded);
        }
    }

    /**
     * Package-private directory initializer for deterministic pure-JVM unit tests.
     */
    static void initDir(File dir) {
        synchronized (LOCK) {
            draftsDir = dir;
            loaded = false;
            DRAFTS.clear();
            cachedDraftCount = 0;
        }
    }

    /**
     * Returns an unmodifiable snapshot of saved drafts ordered newest-first.
     */
    public static List<DraftRecord> listDrafts() {
        synchronized (LOCK) {
            if (loaded) {
                return DRAFTS.isEmpty()
                        ? Collections.emptyList()
                        : Collections.unmodifiableList(new ArrayList<>(DRAFTS));
            }
        }
        ensureLoaded();
        synchronized (LOCK) {
            if (DRAFTS.isEmpty()) {
                return Collections.emptyList();
            }
            return Collections.unmodifiableList(new ArrayList<>(DRAFTS));
        }
    }

    /**
     * Returns the number of saved drafts currently stored (blocking load if not yet loaded).
     */
    public static int getDraftCount() {
        synchronized (LOCK) {
            if (loaded) {
                return DRAFTS.size();
            }
        }
        ensureLoaded();
        synchronized (LOCK) {
            return DRAFTS.size();
        }
    }

    /**
     * Lock-free cached draft count safe to read inside UI draw passes (e.g. viewfinder pill).
     */
    public static int getDraftCountFast() {
        return cachedDraftCount;
    }

    /**
     * Resolves the persistent image/poster file on disk for {@code record}, or {@code null}.
     */
    public static File getImageFile(DraftRecord record) {
        File dir = draftsDir;
        if (dir == null || record == null || !isSafeFileName(record.imageFileName)) {
            return null;
        }
        return new File(dir, record.imageFileName);
    }

    /**
     * Resolves the persistent video file on disk for a video {@code record}, or {@code null}.
     */
    public static File getVideoFile(DraftRecord record) {
        File dir = draftsDir;
        if (dir == null || record == null || !record.isVideo() || !isSafeFileName(record.videoFileName)) {
            return null;
        }
        return new File(dir, record.videoFileName);
    }

    /**
     * Copies a photo ({@code videoFile == null}) or video ({@code imageFile} poster +
     * {@code videoFile} mp4) into persistent storage using atomic temp-file + {@code fsync} +
     * rename, enforces {@value #MAX_DRAFTS} eviction, and persists {@code drafts.json}.
     */
    public static DraftRecord saveFilesSync(File imageFile, File videoFile, long durationMs, String caption) {
        if (!isValidSourceFile(imageFile)) {
            logWarn("Rejected invalid draft image source file");
            return null;
        }
        boolean hasVideo = videoFile != null;
        if (hasVideo && !isValidSourceFile(videoFile)) {
            logWarn("Rejected invalid draft video source file");
            return null;
        }

        synchronized (IO_LOCK) {
            File dir = draftsDir;
            if (dir == null) {
                logWarn("Cannot save draft: store directory not initialized");
                return null;
            }
            ensureLoadedIoLocked();
            if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory()) {
                logWarn("Failed creating drafts directory: " + dir.getAbsolutePath());
                return null;
            }

            long nowMs = System.currentTimeMillis();
            String id = "d_" + nowMs + "_" + ID_SEQ.incrementAndGet();
            String imageFileName = id + ".jpg";
            String videoFileName = hasVideo ? (id + ".mp4") : "";
            File targetImage = new File(dir, imageFileName);
            File targetVideo = hasVideo ? new File(dir, videoFileName) : null;

            long imageBytes = copyFileAtomic(imageFile, targetImage);
            if (imageBytes <= 0L) {
                return null;
            }
            long videoBytes = 0L;
            if (hasVideo) {
                videoBytes = copyFileAtomic(videoFile, targetVideo);
                if (videoBytes <= 0L) {
                    deleteFileQuietly(targetImage);
                    return null;
                }
            }

            DraftRecord record = new DraftRecord(id, hasVideo ? TYPE_VIDEO : TYPE_PHOTO, imageFileName, videoFileName,
                    hasVideo ? Math.max(0L, durationMs) : 0L, imageBytes + videoBytes, sanitizeCaption(caption),
                    nowMs, nowMs);

            List<DraftRecord> evictedRecords = new ArrayList<>();
            List<File> evictedFiles = new ArrayList<>();
            String indexSnapshot;
            long gen;
            synchronized (LOCK) {
                if (!dir.equals(draftsDir)) {
                    deleteFileQuietly(targetImage);
                    deleteFileQuietly(targetVideo);
                    return null;
                }
                DRAFTS.add(0, record);
                while (DRAFTS.size() > MAX_DRAFTS) {
                    DraftRecord evicted = DRAFTS.remove(DRAFTS.size() - 1);
                    if (evicted != null) {
                        evictedRecords.add(evicted);
                        if (isSafeFileName(evicted.imageFileName)) {
                            evictedFiles.add(new File(dir, evicted.imageFileName));
                        }
                        if (evicted.isVideo() && isSafeFileName(evicted.videoFileName)) {
                            evictedFiles.add(new File(dir, evicted.videoFileName));
                        }
                    }
                }
                cachedDraftCount = DRAFTS.size();
                gen = PERSIST_GEN.incrementAndGet();
                indexSnapshot = serializeIndexLocked();
            }

            boolean persisted = writeIndexIoLocked(dir, gen, indexSnapshot, false);
            if (!persisted) {
                logWarn("Failed persisting drafts.json after saving " + id + "; rolling back");
                synchronized (LOCK) {
                    if (dir.equals(draftsDir)) {
                        DRAFTS.remove(record);
                        // evictedRecords were popped from tail in newest-to-oldest order; restore
                        // from the last removed to the first so original ordering is preserved.
                        for (int i = evictedRecords.size() - 1; i >= 0; i--) {
                            DraftRecord evicted = evictedRecords.get(i);
                            if (DRAFTS.size() < MAX_DRAFTS && !DRAFTS.contains(evicted)) {
                                DRAFTS.add(evicted);
                            }
                        }
                        cachedDraftCount = DRAFTS.size();
                    }
                }
                deleteFileQuietly(targetImage);
                deleteFileQuietly(targetVideo);
                return null;
            }
            for (File evictedFile : evictedFiles) {
                deleteFileQuietly(evictedFile);
            }
            logInfo("Saved draft " + id + " (" + record.mediaType + ", " + record.fileSize + " B)");
            return record;
        }
    }

    /**
     * Updates a draft's caption in place without changing its media files or ID.
     */
    public static boolean updateCaption(String draftId, String caption) {
        if (draftId == null || draftId.trim().isEmpty()) {
            return false;
        }
        String targetId = draftId.trim();
        String cleanCaption = sanitizeCaption(caption);
        synchronized (IO_LOCK) {
            File dir = draftsDir;
            ensureLoadedIoLocked();
            DraftRecord previous = null;
            DraftRecord replacement = null;
            String indexSnapshot = null;
            long gen = 0L;
            synchronized (LOCK) {
                for (int i = 0; i < DRAFTS.size(); i++) {
                    DraftRecord cur = DRAFTS.get(i);
                    if (!targetId.equals(cur.id)) {
                        continue;
                    }
                    previous = cur;
                    replacement = new DraftRecord(cur.id, cur.mediaType, cur.imageFileName, cur.videoFileName,
                            cur.durationMs, cur.fileSize, cleanCaption, cur.createdAtMs, System.currentTimeMillis());
                    DRAFTS.set(i, replacement);
                    gen = PERSIST_GEN.incrementAndGet();
                    indexSnapshot = serializeIndexLocked();
                    break;
                }
            }
            if (replacement == null) {
                return false;
            }
            if (dir != null && !writeIndexIoLocked(dir, gen, indexSnapshot, false)) {
                synchronized (LOCK) {
                    int idx = DRAFTS.indexOf(replacement);
                    if (idx >= 0) {
                        DRAFTS.set(idx, previous);
                    }
                }
                return false;
            }
            return true;
        }
    }

    /**
     * Deletes a single draft by ID (index entry plus image and optional video files on disk).
     */
    public static boolean deleteDraft(String draftId) {
        if (draftId == null || draftId.trim().isEmpty()) {
            return false;
        }
        String targetId = draftId.trim();
        synchronized (IO_LOCK) {
            File dir = draftsDir;
            ensureLoadedIoLocked();
            DraftRecord removed = null;
            int removedIndex = -1;
            File imageToDelete = null;
            File videoToDelete = null;
            String indexSnapshot;
            boolean empty;
            long gen;
            synchronized (LOCK) {
                for (int i = 0; i < DRAFTS.size(); i++) {
                    DraftRecord rec = DRAFTS.get(i);
                    if (targetId.equals(rec.id)) {
                        removed = DRAFTS.remove(i);
                        removedIndex = i;
                        break;
                    }
                }
                if (removed == null) {
                    return false;
                }
                if (dir != null) {
                    if (isSafeFileName(removed.imageFileName)) {
                        imageToDelete = new File(dir, removed.imageFileName);
                    }
                    if (removed.isVideo() && isSafeFileName(removed.videoFileName)) {
                        videoToDelete = new File(dir, removed.videoFileName);
                    }
                }
                cachedDraftCount = DRAFTS.size();
                gen = PERSIST_GEN.incrementAndGet();
                empty = DRAFTS.isEmpty();
                indexSnapshot = empty ? null : serializeIndexLocked();
            }
            if (dir != null) {
                if (!writeIndexIoLocked(dir, gen, indexSnapshot, empty)) {
                    synchronized (LOCK) {
                        if (dir.equals(draftsDir) && !DRAFTS.contains(removed)) {
                            int insertAt = Math.min(removedIndex, DRAFTS.size());
                            DRAFTS.add(insertAt, removed);
                            cachedDraftCount = DRAFTS.size();
                        }
                    }
                    return false;
                }
                deleteFileQuietly(imageToDelete);
                deleteFileQuietly(videoToDelete);
            }
            logInfo("Deleted draft " + targetId);
            return true;
        }
    }

    /**
     * Runs a store I/O task on the single-threaded {@link #IO_EXECUTOR}.
     */
    static void executeIo(Runnable task) {
        if (task != null) {
            IO_EXECUTOR.execute(task);
        }
    }

    /**
     * Deletes a draft asynchronously on {@link #IO_EXECUTOR} and invokes {@code onDone}.
     */
    public static void deleteDraftAsync(final String draftId, final Runnable onDone) {
        IO_EXECUTOR.execute(() -> {
            deleteDraft(draftId);
            runQuietly(onDone);
        });
    }

    /**
     * Deletes all saved drafts and all files inside the drafts directory.
     */
    public static void clearAll() {
        synchronized (IO_LOCK) {
            File dir = draftsDir;
            synchronized (LOCK) {
                PERSIST_GEN.incrementAndGet();
                DRAFTS.clear();
                cachedDraftCount = 0;
                indexNeedingBackup = null;
                loaded = dir != null;
            }
            if (dir != null && dir.isDirectory()) {
                File[] children = dir.listFiles();
                if (children != null) {
                    for (File child : children) {
                        deleteFileQuietly(child);
                    }
                }
            }
            logInfo("Cleared all saved drafts");
        }
    }

    /**
     * Clears all drafts asynchronously on {@link #IO_EXECUTOR} and invokes {@code onDone}.
     */
    public static void clearAllAsync(final Runnable onDone) {
        IO_EXECUTOR.execute(() -> {
            clearAll();
            runQuietly(onDone);
        });
    }

    /**
     * Removes drafts older than {@code maxAgeMs} (based on {@link DraftRecord#createdAtMs}),
     * deletes their media files, persists {@code drafts.json} if any were removed, and returns
     * the number of deleted drafts.
     */
    public static int pruneOlderThan(Context context, long maxAgeMs) {
        if (context == null || maxAgeMs <= 0L) {
            return 0;
        }
        initDirIfUnset(context);
        return pruneOlderThan(System.currentTimeMillis(), maxAgeMs);
    }

    /** Package-private clock-injectable overload for deterministic unit tests. */
    static int pruneOlderThan(long nowMs, long maxAgeMs) {
        if (maxAgeMs <= 0L) {
            return 0;
        }
        long cutoffMs = maxAgeMs >= nowMs ? 0L : nowMs - maxAgeMs;
        synchronized (IO_LOCK) {
            File dir = draftsDir;
            if (dir == null) {
                return 0;
            }
            ensureLoadedIoLocked();
            List<DraftRecord> previous;
            List<DraftRecord> removed = new ArrayList<>();
            List<File> filesToDelete = new ArrayList<>();
            String indexSnapshot;
            boolean empty;
            long gen;
            synchronized (LOCK) {
                if (!dir.equals(draftsDir) || DRAFTS.isEmpty()) {
                    return 0;
                }
                List<DraftRecord> kept = new ArrayList<>(DRAFTS.size());
                for (DraftRecord rec : DRAFTS) {
                    if (rec.createdAtMs < cutoffMs) {
                        removed.add(rec);
                        if (isSafeFileName(rec.imageFileName)) {
                            filesToDelete.add(new File(dir, rec.imageFileName));
                        }
                        if (rec.isVideo() && isSafeFileName(rec.videoFileName)) {
                            filesToDelete.add(new File(dir, rec.videoFileName));
                        }
                    } else {
                        kept.add(rec);
                    }
                }
                if (removed.isEmpty()) {
                    return 0;
                }
                previous = new ArrayList<>(DRAFTS);
                DRAFTS.clear();
                DRAFTS.addAll(kept);
                cachedDraftCount = DRAFTS.size();
                gen = PERSIST_GEN.incrementAndGet();
                empty = DRAFTS.isEmpty();
                indexSnapshot = empty ? null : serializeIndexLocked();
            }
            if (!writeIndexIoLocked(dir, gen, indexSnapshot, empty)) {
                synchronized (LOCK) {
                    if (dir.equals(draftsDir)) {
                        DRAFTS.clear();
                        DRAFTS.addAll(previous);
                        cachedDraftCount = DRAFTS.size();
                    }
                }
                return 0;
            }
            for (File file : filesToDelete) {
                deleteFileQuietly(file);
            }
            logInfo("Pruned " + removed.size() + " expired draft(s)");
            return removed.size();
        }
    }

    /**
     * Validates that a persisted file name cannot traverse outside {@code draftsDir}.
     */
    public static boolean isSafeFileName(String fileName) {
        return fileName != null
                && !fileName.isEmpty()
                && !".".equals(fileName)
                && !INDEX_FILE_NAME.equals(fileName)
                && !(INDEX_FILE_NAME + ".tmp").equals(fileName)
                && !fileName.contains("/")
                && !fileName.contains("\\")
                && !fileName.contains("..")
                && fileName.indexOf('\0') < 0;
    }

    private static void initDirIfUnset(Context context) {
        if (draftsDir != null || context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        File filesDir = (app != null ? app : context).getFilesDir();
        if (filesDir == null) {
            return;
        }
        File dir = new File(filesDir, DIR_NAME);
        synchronized (LOCK) {
            if (draftsDir == null) {
                draftsDir = dir;
                loaded = false;
            }
        }
    }

    private static boolean isValidSourceFile(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }
        long len = file.length();
        return len > 0L && len <= MAX_MEDIA_BYTES;
    }

    private static long copyFileAtomic(File sourceFile, File targetFile) {
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
            return -1L;
        }
        File tmpFile = new File(parent, targetFile.getName() + ".tmp");
        try {
            long total = 0L;
            try (FileInputStream in = new FileInputStream(sourceFile);
                    FileOutputStream fos = new FileOutputStream(tmpFile, false)) {
                byte[] buf = new byte[COPY_BUFFER_SIZE];
                int n;
                while ((n = in.read(buf)) >= 0) {
                    if (n == 0) {
                        continue;
                    }
                    total += n;
                    if (total > MAX_MEDIA_BYTES) {
                        logWarn("Draft media exceeded 25 MiB limit");
                        return -1L;
                    }
                    fos.write(buf, 0, n);
                }
                fos.flush();
                fos.getFD().sync();
            }
            if (total <= 0L) {
                deleteFileQuietly(tmpFile);
                return -1L;
            }
            if (!tmpFile.renameTo(targetFile)) {
                deleteFileQuietly(tmpFile);
                return -1L;
            }
            return total;
        } catch (IOException ex) {
            logWarn("Failed copying draft media: " + ex.getMessage());
            deleteFileQuietly(tmpFile);
            return -1L;
        } finally {
            if (tmpFile.exists()) {
                deleteFileQuietly(tmpFile);
            }
        }
    }

    private static void ensureLoaded() {
        synchronized (IO_LOCK) {
            ensureLoadedIoLocked();
        }
    }

    /**
     * Must be called while holding {@link #IO_LOCK} (lock order: IO_LOCK -> LOCK).
     */
    private static void ensureLoadedIoLocked() {
        File dir;
        synchronized (LOCK) {
            if (loaded || draftsDir == null) {
                return;
            }
            dir = draftsDir;
        }
        File indexFile = new File(dir, INDEX_FILE_NAME);
        if (!indexFile.exists()) {
            File backup = new File(dir, INDEX_FILE_NAME + ".bak");
            if (backup.isFile() && !backup.renameTo(indexFile)) {
                indexFile = backup;
            }
        }
        List<DraftRecord> parsed = new ArrayList<>();
        boolean indexReadOk = false;
        boolean indexExists = indexFile.isFile();
        if (indexExists) {
            String text = readUtf8Bounded(indexFile, MAX_INDEX_FILE_BYTES);
            if (text != null) {
                try {
                    JSONArray arr = new JSONArray(text.trim());
                    for (int i = 0; i < arr.length() && parsed.size() < MAX_DRAFTS; i++) {
                        JSONObject item = arr.optJSONObject(i);
                        if (item == null) {
                            continue;
                        }
                        String id = optCleanString(item, "id");
                        String mediaType = optCleanString(item, "mediaType");
                        String imageFileName = optCleanString(item, "imageFileName");
                        String videoFileName = optCleanString(item, "videoFileName");
                        if (id.isEmpty() || !isValidMediaType(mediaType) || !isSafeFileName(imageFileName)) {
                            continue;
                        }
                        File imageFile = new File(dir, imageFileName);
                        if (!imageFile.isFile()) {
                            continue;
                        }
                        long computedSize = imageFile.length();
                        if (TYPE_VIDEO.equals(mediaType)) {
                            if (!isSafeFileName(videoFileName)) {
                                continue;
                            }
                            File videoFile = new File(dir, videoFileName);
                            if (!videoFile.isFile()) {
                                continue;
                            }
                            computedSize += videoFile.length();
                        } else {
                            videoFileName = "";
                        }
                        long durationMs = Math.max(0L, item.optLong("durationMs", 0L));
                        long fileSize = Math.max(0L, item.optLong("fileSize", computedSize));
                        String caption = sanitizeCaption(optRawString(item, "caption"));
                        long created = item.optLong("createdAtMs", imageFile.lastModified());
                        long updated = item.optLong("updatedAtMs", created);
                        parsed.add(new DraftRecord(id, mediaType, imageFileName, videoFileName,
                                TYPE_VIDEO.equals(mediaType) ? durationMs : 0L, fileSize, caption, created, updated));
                    }
                    // Skipped entries may still own media; only a complete index proves a file is orphaned.
                    indexReadOk = parsed.size() == arr.length();
                } catch (JSONException ex) {
                    logWarn("Corrupt drafts.json; resetting index: " + ex.getMessage());
                    parsed.clear();
                }
            }
        }
        synchronized (LOCK) {
            if (loaded || !dir.equals(draftsDir)) {
                return;
            }
            DRAFTS.clear();
            DRAFTS.addAll(parsed);
            cachedDraftCount = DRAFTS.size();
            indexNeedingBackup = indexExists && !indexReadOk ? indexFile : null;
            loaded = true;
        }
        if (indexReadOk && !new File(dir, BROKEN_INDEX_FILE_NAME).exists()) {
            sweepOrphanFilesIoLocked(dir, parsed);
        }
    }

    private static void sweepOrphanFilesIoLocked(File dir, List<DraftRecord> referencedRecords) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        File[] children = dir.listFiles();
        if (children == null || children.length == 0) {
            return;
        }
        Set<String> referenced = new HashSet<>();
        referenced.add(INDEX_FILE_NAME);
        for (DraftRecord rec : referencedRecords) {
            if (isSafeFileName(rec.imageFileName)) {
                referenced.add(rec.imageFileName);
            }
            if (rec.isVideo() && isSafeFileName(rec.videoFileName)) {
                referenced.add(rec.videoFileName);
            }
        }
        int swept = 0;
        for (File child : children) {
            if (child == null || !child.isFile()) {
                continue;
            }
            String name = child.getName();
            if (referenced.contains(name)) {
                continue;
            }
            if (name.endsWith(".jpg") || name.endsWith(".mp4") || name.endsWith(".tmp")) {
                if (child.delete()) {
                    swept++;
                } else {
                    logWarn("Failed sweeping orphan draft file: " + name);
                }
            }
        }
        if (swept > 0) {
            logInfo("Swept " + swept + " orphaned draft file(s)");
        }
    }

    private static String serializeIndexLocked() {
        JSONArray arr = new JSONArray();
        for (DraftRecord rec : DRAFTS) {
            try {
                JSONObject item = new JSONObject();
                item.put("id", rec.id);
                item.put("mediaType", rec.mediaType);
                item.put("imageFileName", rec.imageFileName);
                item.put("videoFileName", rec.videoFileName);
                item.put("durationMs", rec.durationMs);
                item.put("fileSize", rec.fileSize);
                item.put("caption", rec.caption);
                item.put("createdAtMs", rec.createdAtMs);
                item.put("updatedAtMs", rec.updatedAtMs);
                arr.put(item);
            } catch (JSONException ignored) {
            }
        }
        return arr.toString();
    }

    /**
     * Must be called while holding {@link #IO_LOCK}.
     */
    private static boolean writeIndexIoLocked(File dir, long gen, String content, boolean empty) {
        if (gen != PERSIST_GEN.get()) {
            return true;
        }
        // Keep the original index before dropping any entries that may still own media.
        File source = indexNeedingBackup;
        if (source != null && dir.equals(source.getParentFile())) {
            File backup = new File(dir, BROKEN_INDEX_FILE_NAME);
            if (!backup.isFile()) {
                File part = new File(dir, BROKEN_INDEX_FILE_NAME + ".tmp");
                try {
                    Files.copy(source.toPath(), part.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    if (!part.renameTo(backup)) {
                        throw new IOException("Could not publish " + BROKEN_INDEX_FILE_NAME);
                    }
                } catch (IOException ex) {
                    deleteFileQuietly(part);
                    logWarn("Failed keeping the incomplete draft index: " + ex.getMessage());
                    return false;
                }
            }
            indexNeedingBackup = null;
        }
        File target = new File(dir, INDEX_FILE_NAME);
        if (empty) {
            deleteFileQuietly(new File(dir, INDEX_FILE_NAME + ".tmp"));
            File backup = new File(dir, INDEX_FILE_NAME + ".bak");
            return (!backup.exists() || backup.delete()) && (!target.exists() || target.delete());
        }
        return writeAtomicUtf8(target, INDEX_FILE_NAME + ".tmp", content);
    }

    private static boolean writeAtomicUtf8(File target, String tmpName, String content) {
        if (target == null || content == null) {
            return false;
        }
        byte[] data = content.getBytes(StandardCharsets.UTF_8);
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
            return false;
        }
        File tmp = new File(parent, tmpName != null ? tmpName : (target.getName() + ".tmp"));
        try (FileOutputStream fos = new FileOutputStream(tmp, false)) {
            fos.write(data);
            fos.flush();
            fos.getFD().sync();
        } catch (IOException ex) {
            logWarn("Failed writing temp file " + tmp.getName() + ": " + ex.getMessage());
            deleteFileQuietly(tmp);
            return false;
        }
        if (tmp.renameTo(target)) {
            return true;
        }
        File backup = new File(parent, target.getName() + ".bak");
        boolean backedUp = false;
        if (target.exists()) {
            deleteFileQuietly(backup);
            if (!target.renameTo(backup)) {
                logWarn("Failed creating backup before replacing " + target.getName());
                deleteFileQuietly(tmp);
                return false;
            }
            backedUp = true;
        }
        if (tmp.renameTo(target)) {
            if (backedUp) {
                deleteFileQuietly(backup);
            }
            return true;
        }
        if (backedUp && !backup.renameTo(target)) {
            logWarn("Failed restoring backup for " + target.getName());
        }
        logWarn("Failed replacing store file " + target.getName());
        deleteFileQuietly(tmp);
        return false;
    }

    private static String readUtf8Bounded(File file, long maxBytes) {
        if (file == null || !file.isFile()) {
            return null;
        }
        if (file.length() > maxBytes) {
            logWarn(file.getName() + " exceeded " + maxBytes + " byte safety cap");
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file);
                ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            long total = 0L;
            int n;
            while ((n = fis.read(buf)) >= 0) {
                total += n;
                if (total > maxBytes) {
                    logWarn(file.getName() + " stream exceeded " + maxBytes + " byte safety cap");
                    return null;
                }
                if (n > 0) {
                    baos.write(buf, 0, n);
                }
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            logWarn("Failed reading " + file.getName() + ": " + ex.getMessage());
            return null;
        }
    }

    private static boolean isValidMediaType(String mediaType) {
        return TYPE_PHOTO.equals(mediaType) || TYPE_VIDEO.equals(mediaType);
    }

    private static String optCleanString(JSONObject obj, String key) {
        if (obj == null || obj.isNull(key)) {
            return "";
        }
        String val = obj.optString(key, "");
        return val == null ? "" : val.trim();
    }

    private static String optRawString(JSONObject obj, String key) {
        if (obj == null || obj.isNull(key)) {
            return "";
        }
        String val = obj.optString(key, "");
        return val == null ? "" : val;
    }

    private static String sanitizeCaption(String caption) {
        if (caption == null) {
            return "";
        }
        if (caption.length() > MAX_CAPTION_LENGTH) {
            return caption.substring(0, MAX_CAPTION_LENGTH);
        }
        return caption;
    }

    private static void deleteFileQuietly(File file) {
        if (file != null && file.exists() && !file.delete()) {
            logWarn("Failed deleting file: " + file.getName());
        }
    }

    private static void runQuietly(Runnable action) {
        if (action == null) {
            return;
        }
        try {
            action.run();
        } catch (Throwable ex) {
            logWarn("Callback failed: " + ex.getMessage());
        }
    }

    private static void logInfo(String message) {
        try {
            LocketLogger.i(TAG, message);
        } catch (Throwable ignored) {
            // Headless JVM unit tests do not mock android.util.Log.
        }
    }

    private static void logWarn(String message) {
        try {
            LocketLogger.w(TAG, message);
        } catch (Throwable ignored) {
            // Headless JVM unit tests do not mock android.util.Log.
        }
    }
}
