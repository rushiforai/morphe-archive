// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketDraftStore.java
// Java / Android API 26+ / Thread-safe persistent local store for saved Moment drafts & media files

package io.github.ryuuseiakira.locket.extension;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Persists up to {@value #MAX_DRAFTS} captured photo/video Moment drafts in app-private storage
 * ({@code files/locket_patches_drafts/}) outside {@code cacheDir} so cache cleanup never touches
 * saved drafts.
 *
 * <p>All media copies and {@code drafts.json} writes use atomic temp-file + {@code fd.sync()} +
 * rename. Media bytes are capped at {@value #MAX_MEDIA_BYTES} bytes (25 MiB).
 */
@SuppressWarnings("unused")
public final class LocketDraftStore {

    public static final int MAX_DRAFTS = 25;
    public static final long MAX_MEDIA_BYTES = 25L * 1024L * 1024L;

    public static final String TYPE_CAPTURED_IMAGE = "capturedImage";
    public static final String TYPE_CAPTURED_VIDEO = "capturedVideo";
    public static final String TYPE_CAMERA_ROLL_IMAGE = "cameraRollImage";

    private static final String DIR_NAME = "locket_patches_drafts";
    private static final String INDEX_FILE_NAME = "drafts.json";
    private static final long MAX_INDEX_FILE_BYTES = 4L * 1024L * 1024L;
    private static final int MAX_CAPTION_LENGTH = 5000;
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
    private static volatile int cachedDraftCount;

    /** Immutable snapshot describing one locally saved Moment draft. */
    public static final class DraftRecord {
        public final String id;
        public final String mediaType;
        public final String fileName;
        public final int width;
        public final int height;
        public final double durationSec;
        public final long fileSize;
        public final boolean isMirrored;
        public final String caption;
        public final long createdAtMs;
        public final long updatedAtMs;

        public DraftRecord(
                String id,
                String mediaType,
                String fileName,
                int width,
                int height,
                double durationSec,
                long fileSize,
                boolean isMirrored,
                String caption,
                long createdAtMs,
                long updatedAtMs
        ) {
            this.id = id;
            this.mediaType = mediaType;
            this.fileName = fileName;
            this.width = width;
            this.height = height;
            this.durationSec = durationSec;
            this.fileSize = fileSize;
            this.isMirrored = isMirrored;
            this.caption = caption == null ? "" : caption;
            this.createdAtMs = createdAtMs;
            this.updatedAtMs = updatedAtMs;
        }

        public boolean isVideo() {
            return TYPE_CAPTURED_VIDEO.equals(mediaType);
        }
    }

    private LocketDraftStore() {
    }

    /**
     * Initializes the persistent drafts root under {@code appContext.getFilesDir()/locket_patches_drafts}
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
            IO_EXECUTOR.execute(() -> {
                synchronized (LOCK) {
                    ensureLoadedLocked();
                }
            });
        }
    }

    /** Package-private directory initializer for deterministic pure-JVM unit tests. */
    static void initDir(File dir) {
        synchronized (LOCK) {
            draftsDir = dir;
            loaded = false;
            DRAFTS.clear();
            cachedDraftCount = 0;
        }
    }

    /** Returns an unmodifiable snapshot of saved drafts ordered newest-first. */
    public static List<DraftRecord> listDrafts() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (DRAFTS.isEmpty()) {
                return Collections.emptyList();
            }
            return Collections.unmodifiableList(new ArrayList<>(DRAFTS));
        }
    }

    /** Returns the number of saved drafts currently stored (blocking load if not yet loaded). */
    public static int getDraftCount() {
        synchronized (LOCK) {
            ensureLoadedLocked();
            return DRAFTS.size();
        }
    }

    /** Lock-free cached draft count safe to read inside UI draw passes (e.g. viewfinder overlay). */
    static int getDraftCountFast() {
        return cachedDraftCount;
    }

    /** Resolves the persistent media file on disk for {@code record}, or {@code null} if invalid. */
    public static File getMediaFile(DraftRecord record) {
        File dir = draftsDir;
        if (dir == null || record == null || !isSafeFileName(record.fileName)) {
            return null;
        }
        return new File(dir, record.fileName);
    }

    /**
     * Parses a JS bridge save payload on {@link #IO_EXECUTOR}, copies the media file into
     * persistent storage (or updates metadata in place when re-saving an already-persisted draft),
     * enforces {@value #MAX_DRAFTS} eviction, and persists {@code drafts.json} atomically.
     */
    public static void saveFromBridgeJson(
            final Context ctx,
            final String json,
            final Runnable onSuccess,
            final Runnable onError
    ) {
        if (json == null || json.trim().isEmpty()) {
            runQuietly(onError);
            return;
        }
        final Context appCtx = ctx != null
                ? (ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx)
                : null;
        if (appCtx != null) {
            initDirIfUnset(appCtx);
        }
        IO_EXECUTOR.execute(() -> {
            DraftRecord saved = null;
            try {
                saved = saveFromBridgeJsonSync(appCtx, json);
            } catch (Throwable ex) {
                logWarn("Unexpected error saving draft: " + ex.getMessage());
            }
            if (saved != null) {
                runQuietly(onSuccess);
            } else {
                runQuietly(onError);
            }
        });
    }

    /** Package-private synchronous implementation of {@link #saveFromBridgeJson} for unit tests. */
    static DraftRecord saveFromBridgeJsonSync(Context ctx, String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        if (ctx != null) {
            initDirIfUnset(ctx);
        }
        File dir = draftsDir;
        if (dir == null) {
            logWarn("Cannot save draft: store directory not initialized");
            return null;
        }

        final JSONObject obj;
        try {
            obj = new JSONObject(json);
        } catch (JSONException ex) {
            logWarn("Malformed draft bridge JSON: " + ex.getMessage());
            return null;
        }

        String mediaType = optCleanString(obj, "type");
        if (!isValidMediaType(mediaType)) {
            logWarn("Rejected unsupported draft media type: " + mediaType);
            return null;
        }

        String rawUri = optCleanString(obj, "uri");
        String rawCroppedUri = optCleanString(obj, "croppedUri");
        String sourceSpec = TYPE_CAPTURED_VIDEO.equals(mediaType)
                ? (!rawCroppedUri.isEmpty() ? rawCroppedUri : rawUri)
                : (!rawUri.isEmpty() ? rawUri : rawCroppedUri);
        if (sourceSpec.isEmpty()) {
            logWarn("Rejected draft with empty source URI");
            return null;
        }

        int width = Math.max(0, obj.optInt("width", 0));
        int height = Math.max(0, obj.optInt("height", 0));
        double rawDuration = obj.optDouble("duration", 0.0d);
        double durationSec = (Double.isNaN(rawDuration) || Double.isInfinite(rawDuration) || rawDuration < 0.0d)
                ? 0.0d
                : rawDuration;
        long reportedFileSize = Math.max(0L, obj.optLong("fileSize", 0L));
        boolean isMirrored = obj.optBoolean("isMirrored", false);
        String caption = sanitizeCaption(optRawString(obj, "caption"));
        String existingDraftId = optCleanString(obj, "draftId");
        long nowMs = System.currentTimeMillis();

        // Check in-place metadata update when re-saving a draft whose persistent file is already in draftsDir.
        File sourceAsLocalFile = resolveLocalFile(sourceSpec);
        if (!existingDraftId.isEmpty() && !"DRAFT".equals(existingDraftId) && sourceAsLocalFile != null) {
            DraftRecord updatedInPlace = tryUpdateExistingInPlace(
                    dir,
                    existingDraftId,
                    sourceAsLocalFile,
                    width,
                    height,
                    durationSec,
                    isMirrored,
                    caption,
                    nowMs
            );
            if (updatedInPlace != null) {
                logInfo("Updated draft metadata in-place: " + updatedInPlace.id);
                return updatedInPlace;
            }
        }

        if (!dir.exists() && !dir.mkdirs()) {
            logWarn("Failed creating drafts directory: " + dir.getAbsolutePath());
            return null;
        }

        String id = "d_" + nowMs + "_" + ID_SEQ.incrementAndGet();
        String ext = TYPE_CAPTURED_VIDEO.equals(mediaType) ? ".mp4" : ".jpg";
        String fileName = id + ext;
        File targetFile = new File(dir, fileName);

        long copiedBytes = copySourceToTargetAtomic(ctx, sourceSpec, sourceAsLocalFile, targetFile);
        if (copiedBytes <= 0L) {
            return null;
        }

        long finalSize = copiedBytes > 0L ? copiedBytes : reportedFileSize;
        DraftRecord record = new DraftRecord(
                id,
                mediaType,
                fileName,
                width,
                height,
                durationSec,
                finalSize,
                isMirrored,
                caption,
                nowMs,
                nowMs
        );

        List<File> evictedFiles = new ArrayList<>();
        String indexSnapshot;
        long gen;
        synchronized (LOCK) {
            ensureLoadedLocked();
            DRAFTS.add(0, record);
            while (DRAFTS.size() > MAX_DRAFTS) {
                DraftRecord evicted = DRAFTS.remove(DRAFTS.size() - 1);
                if (evicted != null && isSafeFileName(evicted.fileName)) {
                    evictedFiles.add(new File(dir, evicted.fileName));
                }
            }
            cachedDraftCount = DRAFTS.size();
            gen = PERSIST_GEN.incrementAndGet();
            indexSnapshot = serializeIndexLocked();
        }

        boolean persisted = writeIndexLocked(dir, gen, indexSnapshot, false);
        if (!persisted) {
            logWarn("Failed persisting drafts.json after saving " + id);
        }
        for (File evictedFile : evictedFiles) {
            deleteFileQuietly(evictedFile);
        }
        logInfo("Saved draft " + id + " (" + mediaType + ", " + finalSize + " B)");
        return record;
    }

    /** Deletes a single draft by ID (both index entry and media file on disk). */
    public static boolean deleteDraft(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        String targetId = id.trim();
        File dir = draftsDir;
        File mediaToDelete = null;
        String indexSnapshot;
        boolean empty;
        long gen;
        synchronized (LOCK) {
            ensureLoadedLocked();
            DraftRecord removed = null;
            Iterator<DraftRecord> it = DRAFTS.iterator();
            while (it.hasNext()) {
                DraftRecord rec = it.next();
                if (targetId.equals(rec.id)) {
                    removed = rec;
                    it.remove();
                    break;
                }
            }
            if (removed == null) {
                return false;
            }
            if (dir != null && isSafeFileName(removed.fileName)) {
                mediaToDelete = new File(dir, removed.fileName);
            }
            cachedDraftCount = DRAFTS.size();
            gen = PERSIST_GEN.incrementAndGet();
            empty = DRAFTS.isEmpty();
            indexSnapshot = empty ? null : serializeIndexLocked();
        }
        if (dir != null) {
            writeIndexLocked(dir, gen, indexSnapshot, empty);
            deleteFileQuietly(mediaToDelete);
        }
        logInfo("Deleted draft " + targetId);
        return true;
    }

    /** Deletes a draft asynchronously on {@link #IO_EXECUTOR} and invokes {@code onDone} when complete. */
    static void deleteDraftAsync(final String id, final Runnable onDone) {
        IO_EXECUTOR.execute(() -> {
            deleteDraft(id);
            runQuietly(onDone);
        });
    }

    /** Deletes all saved drafts and all files inside the drafts directory. */
    public static void clearAll() {
        File dir = draftsDir;
        long gen;
        synchronized (LOCK) {
            gen = PERSIST_GEN.incrementAndGet();
            DRAFTS.clear();
            cachedDraftCount = 0;
            loaded = dir != null;
        }
        if (dir != null) {
            synchronized (IO_LOCK) {
                if (gen == PERSIST_GEN.get() && dir.isDirectory()) {
                    File[] children = dir.listFiles();
                    if (children != null) {
                        for (File child : children) {
                            deleteFileQuietly(child);
                        }
                    }
                }
            }
        }
        logInfo("Cleared all saved drafts");
    }

    /** Clears all drafts asynchronously on {@link #IO_EXECUTOR} and invokes {@code onDone} when complete. */
    static void clearAllAsync(final Runnable onDone) {
        IO_EXECUTOR.execute(() -> {
            clearAll();
            runQuietly(onDone);
        });
    }

    /**
     * Builds the JSON payload emitted via {@code LocketJsChannel.emitJson("draft", json)} to reload
     * {@code record} straight into Locket's {@code POSTCAPTURE} screen.
     *
     * <p>Path contract (verified against Locket's upload & preview handlers):
     * <ul>
     *   <li>{@code capturedVideo}: {@code croppedUri} is the raw absolute path WITHOUT {@code file://},
     *       {@code uri} is {@code "file://" + absPath}.</li>
     *   <li>{@code capturedImage}: {@code uri} is {@code "file://" + absPath}, plus {@code width},
     *       {@code height}, {@code isMirrored}.</li>
     *   <li>{@code cameraRollImage}: {@code uri} is {@code "file://" + absPath}, plus {@code width},
     *       {@code height}, {@code crop = null}.</li>
     * </ul>
     */
    public static String buildReloadPayloadJson(DraftRecord record) {
        if (record == null) {
            return "";
        }
        File mediaFile = getMediaFile(record);
        if (mediaFile == null) {
            return "";
        }
        String absPath = mediaFile.getAbsolutePath();
        String fileUri = "file://" + absPath;
        try {
            JSONObject obj = new JSONObject();
            obj.put("type", record.mediaType);
            obj.put("draftId", record.id);
            obj.put("caption", record.caption != null ? record.caption : "");
            if (TYPE_CAPTURED_VIDEO.equals(record.mediaType)) {
                obj.put("croppedUri", absPath);
                obj.put("uri", fileUri);
                obj.put("duration", record.durationSec);
                obj.put("fileSize", record.fileSize);
            } else if (TYPE_CAMERA_ROLL_IMAGE.equals(record.mediaType)) {
                obj.put("uri", fileUri);
                obj.put("width", record.width);
                obj.put("height", record.height);
                obj.put("crop", JSONObject.NULL);
            } else {
                obj.put("uri", fileUri);
                obj.put("width", record.width);
                obj.put("height", record.height);
                obj.put("isMirrored", record.isMirrored);
            }
            return obj.toString();
        } catch (JSONException ex) {
            logWarn("Failed building reload JSON for " + record.id + ": " + ex.getMessage());
            return "";
        }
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

    private static DraftRecord tryUpdateExistingInPlace(
            File dir,
            String existingId,
            File sourceLocalFile,
            int width,
            int height,
            double durationSec,
            boolean isMirrored,
            String caption,
            long nowMs
    ) {
        DraftRecord updated = null;
        String indexSnapshot = null;
        long gen = 0L;
        synchronized (LOCK) {
            ensureLoadedLocked();
            for (int i = 0; i < DRAFTS.size(); i++) {
                DraftRecord cur = DRAFTS.get(i);
                if (!existingId.equals(cur.id)) {
                    continue;
                }
                if (!isSafeFileName(cur.fileName)) {
                    return null;
                }
                File existingFile = new File(dir, cur.fileName);
                if (!existingFile.isFile() || !isSameFile(existingFile, sourceLocalFile)) {
                    return null;
                }
                updated = new DraftRecord(
                        cur.id,
                        cur.mediaType,
                        cur.fileName,
                        width > 0 ? width : cur.width,
                        height > 0 ? height : cur.height,
                        durationSec > 0.0d ? durationSec : cur.durationSec,
                        cur.fileSize > 0L ? cur.fileSize : existingFile.length(),
                        isMirrored,
                        caption,
                        cur.createdAtMs,
                        nowMs
                );
                DRAFTS.remove(i);
                DRAFTS.add(0, updated);
                gen = PERSIST_GEN.incrementAndGet();
                indexSnapshot = serializeIndexLocked();
                break;
            }
        }
        if (updated != null) {
            writeIndexLocked(dir, gen, indexSnapshot, false);
        }
        return updated;
    }

    private static long copySourceToTargetAtomic(
            Context ctx,
            String sourceSpec,
            File sourceLocalFile,
            File targetFile
    ) {
        File parent = targetFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            return -1L;
        }
        File tmpFile = new File(parent, targetFile.getName() + ".tmp");
        InputStream in = null;
        try {
            if (sourceSpec.startsWith("content://")) {
                if (ctx == null) {
                    logWarn("Cannot read content:// draft URI without Context");
                    return -1L;
                }
                ContentResolver cr = ctx.getContentResolver();
                if (cr == null) {
                    return -1L;
                }
                in = cr.openInputStream(Uri.parse(sourceSpec));
            } else if (sourceLocalFile != null && sourceLocalFile.isFile()) {
                long len = sourceLocalFile.length();
                if (len <= 0L || len > MAX_MEDIA_BYTES) {
                    logWarn("Source media size out of bounds: " + len);
                    return -1L;
                }
                in = new FileInputStream(sourceLocalFile);
            } else {
                logWarn("Draft source file not found: " + sourceSpec);
                return -1L;
            }
            if (in == null) {
                return -1L;
            }
            long total = 0L;
            try (FileOutputStream fos = new FileOutputStream(tmpFile)) {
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
            if (!atomicRename(tmpFile, targetFile)) {
                deleteFileQuietly(tmpFile);
                return -1L;
            }
            return total;
        } catch (Exception ex) {
            logWarn("Failed copying draft media: " + ex.getMessage());
            deleteFileQuietly(tmpFile);
            return -1L;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
            if (tmpFile.exists()) {
                deleteFileQuietly(tmpFile);
            }
        }
    }

    private static void ensureLoadedLocked() {
        if (loaded) {
            return;
        }
        File dir = draftsDir;
        if (dir == null) {
            return;
        }
        loaded = true;
        File indexFile = new File(dir, INDEX_FILE_NAME);
        if (!indexFile.isFile()) {
            cachedDraftCount = DRAFTS.size();
            return;
        }
        String text;
        synchronized (IO_LOCK) {
            text = readFileUtf8(indexFile);
        }
        if (text == null || text.trim().isEmpty()) {
            cachedDraftCount = DRAFTS.size();
            return;
        }
        DRAFTS.clear();
        try {
            JSONArray arr = new JSONArray(text.trim());
            for (int i = 0; i < arr.length() && DRAFTS.size() < MAX_DRAFTS; i++) {
                JSONObject item = arr.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                String id = optCleanString(item, "id");
                String mediaType = optCleanString(item, "mediaType");
                String fileName = optCleanString(item, "fileName");
                if (id.isEmpty() || !isValidMediaType(mediaType) || !isSafeFileName(fileName)) {
                    continue;
                }
                File mediaFile = new File(dir, fileName);
                if (!mediaFile.isFile()) {
                    continue;
                }
                int width = Math.max(0, item.optInt("width", 0));
                int height = Math.max(0, item.optInt("height", 0));
                double dur = item.optDouble("durationSec", 0.0d);
                if (Double.isNaN(dur) || Double.isInfinite(dur) || dur < 0.0d) {
                    dur = 0.0d;
                }
                long fileSize = Math.max(0L, item.optLong("fileSize", mediaFile.length()));
                boolean mirrored = item.optBoolean("isMirrored", false);
                String caption = sanitizeCaption(optRawString(item, "caption"));
                long created = item.optLong("createdAtMs", mediaFile.lastModified());
                long updated = item.optLong("updatedAtMs", created);
                DRAFTS.add(new DraftRecord(
                        id,
                        mediaType,
                        fileName,
                        width,
                        height,
                        dur,
                        fileSize,
                        mirrored,
                        caption,
                        created,
                        updated
                ));
            }
        } catch (JSONException ex) {
            logWarn("Corrupt drafts.json; resetting index: " + ex.getMessage());
            DRAFTS.clear();
        }
        cachedDraftCount = DRAFTS.size();
    }

    private static String serializeIndexLocked() {
        JSONArray arr = new JSONArray();
        for (DraftRecord rec : DRAFTS) {
            try {
                JSONObject item = new JSONObject();
                item.put("id", rec.id);
                item.put("mediaType", rec.mediaType);
                item.put("fileName", rec.fileName);
                item.put("width", rec.width);
                item.put("height", rec.height);
                item.put("durationSec", rec.durationSec);
                item.put("fileSize", rec.fileSize);
                item.put("isMirrored", rec.isMirrored);
                item.put("caption", rec.caption);
                item.put("createdAtMs", rec.createdAtMs);
                item.put("updatedAtMs", rec.updatedAtMs);
                arr.put(item);
            } catch (JSONException ignored) {
            }
        }
        return arr.toString();
    }

    private static boolean writeIndexLocked(File dir, long gen, String content, boolean empty) {
        synchronized (IO_LOCK) {
            if (gen != PERSIST_GEN.get()) {
                return true;
            }
            File target = new File(dir, INDEX_FILE_NAME);
            if (empty) {
                deleteFileQuietly(new File(dir, INDEX_FILE_NAME + ".tmp"));
                deleteFileQuietly(target);
                return true;
            }
            if (!dir.exists() && !dir.mkdirs()) {
                return false;
            }
            File tmp = new File(dir, INDEX_FILE_NAME + ".tmp");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(content.getBytes(StandardCharsets.UTF_8));
                fos.flush();
                fos.getFD().sync();
            } catch (IOException ex) {
                logWarn("Failed writing drafts.json.tmp: " + ex.getMessage());
                deleteFileQuietly(tmp);
                return false;
            }
            if (!atomicRename(tmp, target)) {
                deleteFileQuietly(tmp);
                return false;
            }
            return true;
        }
    }

    private static boolean atomicRename(File src, File dst) {
        if (src.renameTo(dst)) {
            return true;
        }
        if (dst.exists() && !dst.delete()) {
            return false;
        }
        return src.renameTo(dst);
    }

    private static boolean isValidMediaType(String mediaType) {
        return TYPE_CAPTURED_IMAGE.equals(mediaType)
                || TYPE_CAPTURED_VIDEO.equals(mediaType)
                || TYPE_CAMERA_ROLL_IMAGE.equals(mediaType);
    }

    private static boolean isSafeFileName(String fileName) {
        return fileName != null
                && !fileName.isEmpty()
                && !fileName.contains("/")
                && !fileName.contains("\\")
                && !fileName.contains("..");
    }

    private static File resolveLocalFile(String rawSpec) {
        if (rawSpec == null || rawSpec.isEmpty() || rawSpec.startsWith("content://")) {
            return null;
        }
        String path = rawSpec;
        if (path.startsWith("file://")) {
            path = path.substring("file://".length());
            path = percentDecodeUtf8(path);
        }
        if (path.isEmpty()) {
            return null;
        }
        return new File(path);
    }

    private static String percentDecodeUtf8(String input) {
        if (input == null || input.indexOf('%') < 0) {
            return input;
        }
        int len = input.length();
        ByteArrayOutputStream out = new ByteArrayOutputStream(len);
        for (int i = 0; i < len; i++) {
            char c = input.charAt(i);
            if (c == '%' && i + 2 < len) {
                int hi = Character.digit(input.charAt(i + 1), 16);
                int lo = Character.digit(input.charAt(i + 2), 16);
                if (hi >= 0 && lo >= 0) {
                    out.write((hi << 4) | lo);
                    i += 2;
                    continue;
                }
            }
            byte[] utf8 = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
            out.write(utf8, 0, utf8.length);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private static boolean isSameFile(File a, File b) {
        if (a == null || b == null) {
            return false;
        }
        try {
            return a.getCanonicalFile().equals(b.getCanonicalFile());
        } catch (IOException ignored) {
            return a.getAbsolutePath().equals(b.getAbsolutePath());
        }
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

    private static String readFileUtf8(File file) {
        if (file == null || file.length() > MAX_INDEX_FILE_BYTES) {
            logWarn("drafts.json exceeded 4 MiB safety cap");
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = fis.read(buf)) >= 0) {
                total += n;
                if (total > MAX_INDEX_FILE_BYTES) {
                    logWarn("drafts.json stream exceeded 4 MiB safety cap");
                    return null;
                }
                baos.write(buf, 0, n);
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            logWarn("Failed reading drafts.json: " + ex.getMessage());
            return null;
        }
    }

    private static void runQuietly(Runnable action) {
        if (action == null) {
            return;
        }
        try {
            action.run();
        } catch (RuntimeException ex) {
            logWarn("Callback failed: " + ex.getMessage());
        }
    }

    private static void logInfo(String message) {
        try {
            LocketPatchesLogger.info("Drafts", message);
        } catch (RuntimeException ignored) {
            // Headless JVM unit test without Android Log implementation.
        }
    }

    private static void logWarn(String message) {
        try {
            LocketPatchesLogger.warn("Drafts", message);
        } catch (RuntimeException ignored) {
            // Headless JVM unit test without Android Log implementation.
        }
    }
}
