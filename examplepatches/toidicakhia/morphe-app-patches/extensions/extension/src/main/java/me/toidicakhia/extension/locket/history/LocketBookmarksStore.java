/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
package me.toidicakhia.extension.locket.history;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Atomic Bookmarks Vault store persisting bookmarked moments in
 * {@code files/locket_bookmarks/index.json} and caching offline photo/video backups under
 * {@code files/locket_bookmarks/media/}.
 *
 * <p>Adapted from {@code RyuuseiAkira/locket-patches} (GPL-3.0).
 */
@SuppressWarnings("unused")
public final class LocketBookmarksStore {

    public static final String DIR_NAME = "locket_bookmarks";
    public static final String MEDIA_DIR_NAME = "media";
    public static final String INDEX_FILE_NAME = "index.json";
    public static final int MAX_BOOKMARKS = 1000;
    public static final String BOOKMARKS_GALLERY_DIR = "DCIM/Locket/Bookmarks";

    private static final String TAG = "LocketBookmarksStore";
    private static final int MAX_UID_LENGTH = 128;
    private static final int MAX_EXPORT_BITMAP_DIM = 2160;
    private static final long MAX_INDEX_FILE_BYTES = 8L * 1024L * 1024L;
    private static final long MAX_IMAGE_BYTES = 25L * 1024L * 1024L;
    private static final long MAX_VIDEO_BYTES = 100L * 1024L * 1024L;
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int PERMISSION_REQUEST_WRITE_STORAGE = 0x4C42;

    private static final Object LOCK = new Object();
    private static final Object IO_LOCK = new Object();
    private static final Object MEDIA_FILE_LOCK = new Object();
    private static final AtomicLong PERSIST_GEN = new AtomicLong(0L);
    private static final AtomicInteger PART_SEQ = new AtomicInteger(0);
    private static volatile Handler cachedMainHandler;

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketBookmarksIO");
        t.setDaemon(true);
        return t;
    });

    private static final ExecutorService MEDIA_EXECUTOR = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "LocketBookmarksMedia");
        t.setDaemon(true);
        return t;
    });

    private static final LinkedHashMap<String, BookmarkEntry> ENTRIES = new LinkedHashMap<>();
    private static final Set<String> BOOKMARKED_FAST_SET = ConcurrentHashMap.newKeySet();
    private static final Map<String, Long> UID_GENERATIONS = new HashMap<>();
    private static final Set<String> REMOVED_BEFORE_LOAD = new HashSet<>();
    private static volatile File rootFilesDir;
    private static volatile boolean loaded;

    private LocketBookmarksStore() {}

    public interface SaveCallback {
        void onComplete(boolean success, String message);
    }

    public static final class BookmarkEntry {
        public final String canonicalUid;
        public final String userUid;
        public final String senderName;
        public final String thumbnailUrl;
        public final String videoUrl;
        public final String caption;
        public final long dateSeconds;
        public final long bookmarkedAtMs;
        public final String localImagePath;
        public final String localVideoPath;

        public BookmarkEntry(String canonicalUid, String userUid, String senderName, String thumbnailUrl,
                String videoUrl, String caption, long dateSeconds, long bookmarkedAtMs,
                String localImagePath, String localVideoPath) {
            this.canonicalUid = cleanUid(canonicalUid);
            this.userUid = safeTrim(userUid);
            this.senderName = safeTrim(senderName);
            this.thumbnailUrl = sanitizeHttpsUrl(thumbnailUrl);
            this.videoUrl = sanitizeHttpsUrl(videoUrl);
            this.caption = safeTrim(caption);
            this.dateSeconds = Math.max(0L, dateSeconds);
            this.bookmarkedAtMs = Math.max(0L, bookmarkedAtMs);
            this.localImagePath = safeTrim(localImagePath);
            this.localVideoPath = safeTrim(localVideoPath);
        }

        public boolean isVideo() {
            return !videoUrl.isEmpty() || !localVideoPath.isEmpty();
        }

        public BookmarkEntry withLocalPaths(String newImagePath, String newVideoPath) {
            return new BookmarkEntry(canonicalUid, userUid, senderName, thumbnailUrl, videoUrl, caption, dateSeconds,
                    bookmarkedAtMs, newImagePath != null ? newImagePath : localImagePath,
                    newVideoPath != null ? newVideoPath : localVideoPath);
        }
    }

    public interface ToggleCallback {
        void onComplete(boolean added);
    }

    /** Resolves a local cached media path confined to {@code files/locket_bookmarks/media}. */
    static File resolveLocalMediaFile(Context context, String rawPath) {
        if (rawPath == null || rawPath.trim().isEmpty()) {
            return null;
        }
        if (context != null) {
            ensureInitialized(context);
        }
        File mediaDir;
        synchronized (LOCK) {
            mediaDir = getMediaDirLocked();
        }
        return resolveExistingLocalFile(rawPath.trim(), mediaDir);
    }

    public static void toggleBookmarkAsync(Context context, LocketHistoryMoment moment, ToggleCallback cb) {
        final Context appCtx =
                context != null && context.getApplicationContext() != null ? context.getApplicationContext() : context;
        IO_EXECUTOR.execute(() -> {
            final boolean added;
            try {
                added = toggleBookmark(appCtx, moment);
            } catch (RuntimeException error) {
                LocketLogger.w(TAG, "Bookmark toggle failed", error);
                postToMain(() -> LocketUiKit.toast(appCtx, LocketStrings.t("locket.failed_to_save_bookmark")));
                return;
            }
            if (cb != null) {
                postToMain(() -> cb.onComplete(added));
            }
        });
    }

    public static void removeBookmarkAsync(Context context, String uid, Runnable onDone) {
        final Context appCtx =
                context != null && context.getApplicationContext() != null ? context.getApplicationContext() : context;
        IO_EXECUTOR.execute(() -> {
            try {
                removeBookmark(appCtx, uid);
            } catch (RuntimeException error) {
                LocketLogger.w(TAG, "Bookmark removal failed", error);
                postToMain(() -> LocketUiKit.toast(appCtx, LocketStrings.t("locket.action_failed")));
            }
            if (onDone != null) {
                postToMain(onDone);
            }
        });
    }

    private static void postToMain(Runnable task) {
        if (task == null) {
            return;
        }
        Handler h = cachedMainHandler;
        if (h == null) {
            try {
                Looper main = Looper.getMainLooper();
                if (main != null) {
                    h = new Handler(main);
                    cachedMainHandler = h;
                }
            } catch (Throwable ignored) {
            }
        }
        if (h != null) {
            h.post(task);
        } else {
            task.run();
        }
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        if (rootFilesDir != null && loaded) {
            return;
        }
        Context app = context.getApplicationContext();
        File dir = (app != null ? app : context).getFilesDir();
        if (dir == null) {
            return;
        }
        final boolean needLoad;
        synchronized (LOCK) {
            if (!dir.equals(rootFilesDir)) {
                rootFilesDir = dir;
                loaded = false;
                ENTRIES.clear();
                BOOKMARKED_FAST_SET.clear();
                UID_GENERATIONS.clear();
                REMOVED_BEFORE_LOAD.clear();
            }
            needLoad = !loaded;
        }
        if (needLoad) {
            IO_EXECUTOR.execute(LocketBookmarksStore::ensureLoaded);
        }
    }

    /** Deterministic initializer for pure-JVM unit tests. */
    static void initDir(File filesDir) {
        synchronized (LOCK) {
            rootFilesDir = filesDir;
            loaded = false;
            ENTRIES.clear();
            BOOKMARKED_FAST_SET.clear();
            UID_GENERATIONS.clear();
            REMOVED_BEFORE_LOAD.clear();
        }
        if (filesDir != null) {
            ensureLoaded();
        } else {
            flushIoForTest();
        }
    }

    static void flushIoForTest() {
        try {
            IO_EXECUTOR.submit(() -> {}).get(5L, TimeUnit.SECONDS);
        } catch (Exception ignored) {
        }
    }

    /**
     * Toggles bookmark membership for a {@link LocketHistoryMoment}.
     *
     * @return {@code true} if added to bookmarks, {@code false} if removed or invalid.
     */
    public static boolean toggleBookmark(Context context, LocketHistoryMoment moment) {
        if (moment == null || cleanUid(moment.uid).isEmpty()) {
            return false;
        }
        ensureInitialized(context);
        ensureLoaded();
        String displayName = moment.resolvedDisplayName();
        BookmarkEntry entry = new BookmarkEntry(moment.uid, moment.authorUid, displayName, moment.thumbnailUrl,
                moment.videoUrl, moment.caption, moment.dateSeconds, System.currentTimeMillis(), "", "");
        final boolean added;
        final BookmarkEntry removedEntry;
        final long uidGen;
        final List<BookmarkEntry> evictedEntries;
        final List<Long> evictedGens;
        final File mediaDir;
        synchronized (LOCK) {
            mediaDir = getMediaDirLocked();
            uidGen = nextUidGenLocked(entry.canonicalUid);
            if (ENTRIES.containsKey(entry.canonicalUid)) {
                removedEntry = ENTRIES.remove(entry.canonicalUid);
                BOOKMARKED_FAST_SET.remove(entry.canonicalUid);
                if (!loaded) {
                    REMOVED_BEFORE_LOAD.add(entry.canonicalUid);
                }
                evictedEntries = Collections.emptyList();
                evictedGens = Collections.emptyList();
                added = false;
            } else {
                removedEntry = null;
                ENTRIES.put(entry.canonicalUid, entry);
                BOOKMARKED_FAST_SET.add(entry.canonicalUid);
                REMOVED_BEFORE_LOAD.remove(entry.canonicalUid);
                evictedEntries = trimToCapLocked();
                evictedGens = new ArrayList<>(evictedEntries.size());
                for (BookmarkEntry evicted : evictedEntries) {
                    evictedGens.add(nextUidGenLocked(evicted.canonicalUid));
                }
                added = true;
            }
            schedulePersistLocked();
        }

        for (int i = 0; i < evictedEntries.size(); i++) {
            deleteCachedMediaAsync(evictedEntries.get(i), mediaDir, evictedGens.get(i));
        }
        if (added) {
            if (mediaDir != null && context != null) {
                scheduleMediaCacheDownload(entry, mediaDir, uidGen);
            }
            LocketLogger.d(TAG, "Bookmarked moment uid=" + entry.canonicalUid);
        } else {
            if (removedEntry != null) {
                deleteCachedMediaAsync(removedEntry, mediaDir, uidGen);
            }
            LocketLogger.d(TAG, "Removed bookmark uid=" + entry.canonicalUid);
        }
        return added;
    }

    /** Lock-free UI-thread check against already-loaded bookmarks set (never blocks on LOCK or disk). */
    public static boolean isBookmarkedFast(String uid) {
        String clean = cleanUid(uid);
        return !clean.isEmpty() && BOOKMARKED_FAST_SET.contains(clean);
    }

    /** Lock-free UI-thread count against already-loaded bookmarks set (never blocks on LOCK or disk). */
    public static int getCountFast() {
        return BOOKMARKED_FAST_SET.size();
    }

    /** Lock-free UI-thread snapshot against already-loaded bookmarks set (never blocks on LOCK or disk). */
    public static Set<String> getBookmarkedUidsFastSnapshot() {
        if (BOOKMARKED_FAST_SET.isEmpty()) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(new LinkedHashSet<>(BOOKMARKED_FAST_SET));
    }

    public static int getCount(Context context) {
        ensureInitialized(context);
        ensureLoaded();
        synchronized (LOCK) {
            return ENTRIES.size();
        }
    }

    public static List<BookmarkEntry> listBookmarks(Context context) {
        ensureInitialized(context);
        ensureLoaded();
        List<BookmarkEntry> out;
        synchronized (LOCK) {
            out = new ArrayList<>(ENTRIES.values());
        }
        Collections.sort(out, (a, b) -> {
            int c = Long.compare(b.bookmarkedAtMs, a.bookmarkedAtMs);
            if (c != 0) {
                return c;
            }
            c = Long.compare(b.dateSeconds, a.dateSeconds);
            if (c != 0) {
                return c;
            }
            return a.canonicalUid.compareTo(b.canonicalUid);
        });
        return Collections.unmodifiableList(out);
    }

    public static boolean removeBookmark(Context context, String uid) {
        String clean = cleanUid(uid);
        if (clean.isEmpty()) {
            return false;
        }
        ensureInitialized(context);
        ensureLoaded();
        final BookmarkEntry removed;
        final File mediaDir;
        final long uidGen;
        synchronized (LOCK) {
            mediaDir = getMediaDirLocked();
            removed = ENTRIES.remove(clean);
            if (removed != null) {
                BOOKMARKED_FAST_SET.remove(clean);
                if (!loaded) {
                    REMOVED_BEFORE_LOAD.add(clean);
                }
                uidGen = nextUidGenLocked(clean);
                schedulePersistLocked();
            } else {
                uidGen = 0L;
            }
        }
        if (removed == null) {
            return false;
        }
        deleteCachedMediaAsync(removed, mediaDir, uidGen);
        return true;
    }

    /**
     * Exports a bookmarked moment to {@value #BOOKMARKS_GALLERY_DIR} using cached offline media
     * when available (with caption-pill rendering for photos) or HTTPS fallback.
     */
    public static void saveBookmarkToGallery(Context context, BookmarkEntry entry, SaveCallback callback) {
        saveBookmarkToGalleryImpl(context, entry, callback, false);
    }

    /**
     * Localized counterpart of {@link #saveBookmarkToGallery(Context, BookmarkEntry, SaveCallback)}.
     * Callback messages are resolved through {@link LocketStrings} for the active display language.
     */
    public static void saveBookmarkToGalleryLocalized(Context context, BookmarkEntry entry, SaveCallback callback) {
        saveBookmarkToGalleryImpl(context, entry, callback, true);
    }

    private static void saveBookmarkToGalleryImpl(Context context, BookmarkEntry entry, SaveCallback callback,
            boolean localized) {
        if (context == null || entry == null) {
            deliverSaveCallback(callback, false,
                    localized ? LocketStrings.t("locket.nothing_to_save") : "Nothing to save");
            return;
        }
        if (Build.VERSION.SDK_INT < 29) {
            if (context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                if (context instanceof Activity) {
                    try {
                        ((Activity) context)
                                .requestPermissions(
                                        new String[] {Manifest.permission.WRITE_EXTERNAL_STORAGE},
                                        PERMISSION_REQUEST_WRITE_STORAGE);
                    } catch (RuntimeException ignored) {
                    }
                }
                deliverSaveCallback(callback, false,
                        localized
                                ? LocketStrings.t("locket.grant_storage_permission_and_try_again")
                                : "Grant storage permission and try again");
                return;
            }
        }
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        MEDIA_EXECUTOR.execute(() -> {
            try {
                ensureInitialized(appCtx);
                final File mediaDir;
                synchronized (LOCK) {
                    mediaDir = getMediaDirLocked();
                }
                boolean isVideo = entry.isVideo();
                long tsMs = entry.dateSeconds > 0L ? entry.dateSeconds * 1000L : System.currentTimeMillis();

                File localFile =
                        resolveExistingLocalFile(isVideo ? entry.localVideoPath : entry.localImagePath, mediaDir);
                if (localFile == null && isVideo && entry.videoUrl.isEmpty()) {
                    // Video entry with missing local video & empty videoUrl -> fall back to photo/thumbnail.
                    isVideo = false;
                    localFile = resolveExistingLocalFile(entry.localImagePath, mediaDir);
                }

                boolean saved;
                if (localFile != null) {
                    String ext = isVideo ? ".mp4" : ".jpg";
                    String mime = isVideo ? "video/mp4" : "image/jpeg";
                    String fileName = buildGalleryFileName(tsMs, entry.canonicalUid, ext);
                    byte[] rendered = (!isVideo && !entry.caption.isEmpty())
                            ? renderPhotoWithCaptionPill(localFile, entry.caption)
                            : null;
                    if (rendered != null && rendered.length > 0) {
                        try (ByteArrayInputStream bais = new ByteArrayInputStream(rendered)) {
                            saved = LocketGallerySaver.saveStreamToRelativePath(appCtx, bais, BOOKMARKS_GALLERY_DIR,
                                    fileName, mime, false, tsMs, MAX_IMAGE_BYTES, TAG);
                        }
                    } else {
                        try (FileInputStream fis = new FileInputStream(localFile)) {
                            saved = LocketGallerySaver.saveStreamToRelativePath(appCtx, fis, BOOKMARKS_GALLERY_DIR,
                                    fileName, mime, isVideo, tsMs, isVideo ? MAX_VIDEO_BYTES : MAX_IMAGE_BYTES, TAG);
                        }
                    }
                } else {
                    String remoteUrl = isVideo ? entry.videoUrl : entry.thumbnailUrl;
                    if (!LocketVipStore.isAllowedMediaUrl(remoteUrl)) {
                        deliverSaveCallback(callback, false,
                                localized
                                        ? LocketStrings.t("locket.media_not_available_offline")
                                        : "Media not available offline");
                        return;
                    }
                    saved = downloadHttpsToGallery(appCtx, remoteUrl, entry.canonicalUid, isVideo,
                            tsMs, isVideo ? "" : entry.caption);
                }
                deliverSaveCallback(callback, saved,
                        saved
                                ? (localized
                                        ? LocketStrings.t("locket.saved_to_s", BOOKMARKS_GALLERY_DIR)
                                        : "Saved to " + BOOKMARKS_GALLERY_DIR)
                                : (localized
                                        ? LocketStrings.t("locket.failed_to_save_bookmark")
                                        : "Failed to save bookmark"));
            } catch (IOException | RuntimeException ex) {
                LocketLogger.w(TAG, "Bookmark export failed", ex);
                deliverSaveCallback(callback, false,
                        localized ? LocketStrings.t("locket.save_failed") : "Save failed");
            }
        });
    }

    /**
     * Returns {@code true} iff {@code candidate}'s canonical path is strictly inside {@code rootDir}.
     */
    public static boolean isPathConfinedToDir(File candidate, File rootDir) {
        if (candidate == null || rootDir == null) {
            return false;
        }
        try {
            String rootCanon = rootDir.getCanonicalPath();
            String fileCanon = candidate.getCanonicalPath();
            String prefix = rootCanon.endsWith(File.separator) ? rootCanon : (rootCanon + File.separator);
            return fileCanon.startsWith(prefix) && fileCanon.length() > prefix.length();
        } catch (IOException | SecurityException ex) {
            return false;
        }
    }

    public static String sanitizeFileStem(String uid) {
        if (uid == null || uid.isEmpty()) {
            return "bookmark";
        }
        StringBuilder sb = new StringBuilder(Math.min(48, uid.length()));
        for (int i = 0; i < uid.length() && sb.length() < 48; i++) {
            char c = uid.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_') {
                sb.append(c);
            } else {
                sb.append('_');
            }
        }
        String stem = sb.toString();
        if (stem.isEmpty()) {
            stem = "bookmark";
        }
        return stem + "_" + shortHash(uid);
    }

    private static String shortHash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(8);
            for (int i = 0; i < 4 && i < digest.length; i++) {
                hex.append(String.format(Locale.US, "%02x", digest[i] & 0xFF));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ignored) {
            return String.format(Locale.US, "%08x", input.hashCode());
        }
    }

    /** Runs a task on the dedicated bookmarks IO executor. */
    public static void executeIo(Runnable task) {
        if (task != null) {
            IO_EXECUTOR.execute(task);
        }
    }

    private static void ensureInitialized(Context context) {
        if (context == null) {
            Context app = LocketSettings.getAppContext();
            if (app != null) {
                setRootDirOnly(app);
            }
            return;
        }
        setRootDirOnly(context);
    }

    private static void setRootDirOnly(Context context) {
        Context app = context.getApplicationContext();
        File dir = (app != null ? app : context).getFilesDir();
        if (dir == null) {
            return;
        }
        synchronized (LOCK) {
            if (rootFilesDir == null) {
                rootFilesDir = dir;
            }
        }
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        final File dir;
        final long genBeforeLoad;
        synchronized (LOCK) {
            if (loaded) {
                return;
            }
            dir = rootFilesDir;
            if (dir == null) {
                return;
            }
            genBeforeLoad = PERSIST_GEN.get();
        }

        // Perform disk I/O and JSON parsing OUTSIDE LOCK.
        File indexFile = new File(new File(dir, DIR_NAME), INDEX_FILE_NAME);
        File mediaDir = new File(new File(dir, DIR_NAME), MEDIA_DIR_NAME);
        String raw;
        synchronized (IO_LOCK) {
            raw = LocketVipStore.readUtf8Bounded(indexFile, MAX_INDEX_FILE_BYTES);
        }
        LinkedHashMap<String, BookmarkEntry> parsed = parseIndexJson(raw, mediaDir);

        synchronized (LOCK) {
            if (loaded || !dir.equals(rootFilesDir)) {
                return;
            }
            loaded = true;
            if (PERSIST_GEN.get() == genBeforeLoad) {
                ENTRIES.clear();
                ENTRIES.putAll(parsed);
            } else {
                for (Map.Entry<String, BookmarkEntry> e : parsed.entrySet()) {
                    if (ENTRIES.size() < MAX_BOOKMARKS && !REMOVED_BEFORE_LOAD.contains(e.getKey())) {
                        ENTRIES.putIfAbsent(e.getKey(), e.getValue());
                    }
                }
            }
            REMOVED_BEFORE_LOAD.clear();
            BOOKMARKED_FAST_SET.clear();
            BOOKMARKED_FAST_SET.addAll(ENTRIES.keySet());
        }
    }

    private static LinkedHashMap<String, BookmarkEntry> parseIndexJson(String raw, File mediaDir) {
        LinkedHashMap<String, BookmarkEntry> parsed = new LinkedHashMap<>();
        if (raw == null || raw.trim().isEmpty()) {
            return parsed;
        }
        try {
            JSONArray arr = new JSONArray(raw.trim());
            for (int i = 0; i < arr.length() && parsed.size() < MAX_BOOKMARKS; i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                BookmarkEntry entry = fromJson(obj, mediaDir);
                if (entry != null && !entry.canonicalUid.isEmpty()) {
                    parsed.put(entry.canonicalUid, entry);
                }
            }
        } catch (JSONException ex) {
            LocketLogger.w(TAG, "Failed parsing bookmarks index", ex);
        }
        return parsed;
    }

    private static long nextUidGenLocked(String uid) {
        Long prev = UID_GENERATIONS.get(uid);
        long next = (prev == null ? 0L : prev) + 1L;
        UID_GENERATIONS.put(uid, next);
        return next;
    }

    private static long getUidGenLocked(String uid) {
        Long cur = UID_GENERATIONS.get(uid);
        return cur == null ? 0L : cur;
    }

    private static List<BookmarkEntry> trimToCapLocked() {
        if (ENTRIES.size() <= MAX_BOOKMARKS) {
            return Collections.emptyList();
        }
        List<BookmarkEntry> evicted = new ArrayList<>();
        Iterator<Map.Entry<String, BookmarkEntry>> it = ENTRIES.entrySet().iterator();
        while (ENTRIES.size() > MAX_BOOKMARKS && it.hasNext()) {
            BookmarkEntry removed = it.next().getValue();
            evicted.add(removed);
            BOOKMARKED_FAST_SET.remove(removed.canonicalUid);
            it.remove();
        }
        return evicted;
    }

    private static void schedulePersistLocked() {
        final File target = getIndexFileLocked();
        if (target == null) {
            return;
        }
        final long gen = PERSIST_GEN.incrementAndGet();
        final byte[] data = serializeEntries(ENTRIES.values()).getBytes(StandardCharsets.UTF_8);
        IO_EXECUTOR.execute(() -> {
            synchronized (IO_LOCK) {
                if (gen == PERSIST_GEN.get()) {
                    LocketVipStore.writeAtomicBytes(target, INDEX_FILE_NAME + ".tmp", data);
                }
            }
        });
    }

    private static String serializeEntries(Iterable<BookmarkEntry> entries) {
        JSONArray arr = new JSONArray();
        for (BookmarkEntry e : entries) {
            if (e == null || e.canonicalUid.isEmpty()) {
                continue;
            }
            try {
                JSONObject obj = new JSONObject();
                obj.put("canonicalUid", e.canonicalUid);
                obj.put("userUid", e.userUid);
                obj.put("senderName", e.senderName);
                obj.put("thumbnailUrl", e.thumbnailUrl);
                obj.put("videoUrl", e.videoUrl);
                obj.put("caption", e.caption);
                obj.put("dateSeconds", e.dateSeconds);
                obj.put("bookmarkedAtMs", e.bookmarkedAtMs);
                obj.put("localImagePath", e.localImagePath);
                obj.put("localVideoPath", e.localVideoPath);
                arr.put(obj);
            } catch (JSONException ignored) {
            }
        }
        return arr.toString();
    }

    private static BookmarkEntry fromJson(JSONObject obj, File mediaDir) {
        String uid = cleanUid(obj.optString("canonicalUid", ""));
        if (uid.isEmpty()) {
            return null;
        }
        String localImg = confinePathOrEmpty(obj.optString("localImagePath", ""), mediaDir);
        String localVid = confinePathOrEmpty(obj.optString("localVideoPath", ""), mediaDir);
        return new BookmarkEntry(uid, obj.optString("userUid", ""), obj.optString("senderName", ""),
                obj.optString("thumbnailUrl", ""), obj.optString("videoUrl", ""), obj.optString("caption", ""),
                obj.optLong("dateSeconds", 0L), obj.optLong("bookmarkedAtMs", 0L), localImg, localVid);
    }

    private static String confinePathOrEmpty(String path, File mediaDir) {
        if (path == null || path.trim().isEmpty() || mediaDir == null) {
            return "";
        }
        String trimmed = path.trim();
        return isPathConfinedToDir(new File(trimmed), mediaDir) ? trimmed : "";
    }

    private static void scheduleMediaCacheDownload(BookmarkEntry entry, File mediaDir, long expectedGen) {
        MEDIA_EXECUTOR.execute(() -> {
            try {
                if (!mediaDir.exists() && !mediaDir.mkdirs() && !mediaDir.isDirectory()) {
                    return;
                }
                String stem = sanitizeFileStem(entry.canonicalUid);
                String localImg = entry.localImagePath;
                String localVid = entry.localVideoPath;

                if (!entry.thumbnailUrl.isEmpty() && LocketVipStore.isAllowedMediaUrl(entry.thumbnailUrl)) {
                    File imgDest = new File(mediaDir, stem + ".jpg");
                    if (isPathConfinedToDir(imgDest, mediaDir)
                            && downloadToFile(entry.thumbnailUrl, imgDest, MAX_IMAGE_BYTES,
                                    entry.canonicalUid, expectedGen)) {
                        localImg = imgDest.getAbsolutePath();
                    }
                }
                if (!entry.videoUrl.isEmpty() && LocketVipStore.isAllowedMediaUrl(entry.videoUrl)) {
                    File vidDest = new File(mediaDir, stem + ".mp4");
                    if (isPathConfinedToDir(vidDest, mediaDir)
                            && downloadToFile(entry.videoUrl, vidDest, MAX_VIDEO_BYTES,
                                    entry.canonicalUid, expectedGen)) {
                        localVid = vidDest.getAbsolutePath();
                    }
                }

                if (!localImg.equals(entry.localImagePath) || !localVid.equals(entry.localVideoPath)) {
                    boolean deleteOrphans = false;
                    synchronized (MEDIA_FILE_LOCK) {
                        synchronized (LOCK) {
                            BookmarkEntry cur = ENTRIES.get(entry.canonicalUid);
                            if (cur != null && getUidGenLocked(entry.canonicalUid) == expectedGen) {
                                ENTRIES.put(entry.canonicalUid, cur.withLocalPaths(localImg, localVid));
                                schedulePersistLocked();
                            } else if (cur == null) {
                                deleteOrphans = true;
                            }
                        }
                        if (deleteOrphans) {
                            deleteIfConfined(localImg, mediaDir);
                            deleteIfConfined(localVid, mediaDir);
                        }
                    }
                }
            } catch (Throwable t) {
                LocketLogger.w(TAG, "Offline media cache failed for " + entry.canonicalUid, t);
            }
        });
    }

    private static boolean downloadToFile(String url, File dest, long maxBytes, String canonicalUid, long expectedGen) {
        HttpURLConnection conn = null;
        File tmp = new File(dest.getParentFile(),
                dest.getName() + ".part." + Thread.currentThread().getId() + "." + PART_SEQ.incrementAndGet());
        boolean committed = false;
        try {
            conn = LocketVipStore.openValidatedMediaConnection(url, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
            if (conn == null) {
                return false;
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return false;
            }
            try (InputStream in = conn.getInputStream();
                    FileOutputStream fos = new FileOutputStream(tmp, false)) {
                if (!LocketGallerySaver.copyBoundedNonEmpty(in, fos, maxBytes, false)) {
                    return false;
                }
                fos.flush();
                fos.getFD().sync();
            }
            synchronized (MEDIA_FILE_LOCK) {
                synchronized (LOCK) {
                    if (!ENTRIES.containsKey(canonicalUid) || getUidGenLocked(canonicalUid) != expectedGen) {
                        return false;
                    }
                }
                if (!tmp.renameTo(dest)) {
                    if (dest.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        dest.delete();
                    }
                    if (!tmp.renameTo(dest)) {
                        return false;
                    }
                }
            }
            committed = true;
            return true;
        } catch (IOException ignored) {
            return false;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
            if (!committed && tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }
    }

    private static boolean downloadHttpsToGallery(Context appCtx, String url, String canonicalUid, boolean isVideo,
            long tsMs, String caption)
            throws IOException {
        HttpURLConnection conn = LocketVipStore.openValidatedMediaConnection(url, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
        if (conn == null) {
            return false;
        }
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return false;
            }
            String contentType = conn.getContentType();
            String finalUrl = conn.getURL() != null ? conn.getURL().toString() : url;
            String[] extAndMime = LocketVipStore.resolveExtensionAndMime(isVideo, finalUrl, contentType);
            long cap = isVideo ? MAX_VIDEO_BYTES : MAX_IMAGE_BYTES;
            if (!isVideo && caption != null && !caption.isEmpty()) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                try (InputStream in = conn.getInputStream()) {
                    if (!LocketGallerySaver.copyBoundedNonEmpty(in, baos, cap, false)) {
                        return false;
                    }
                }
                byte[] rawBytes = baos.toByteArray();
                byte[] rendered = renderPhotoBytesWithCaptionPill(rawBytes, caption);
                boolean useRendered = rendered != null && rendered.length > 0;
                byte[] payload = useRendered ? rendered : rawBytes;
                String outExt = useRendered ? ".jpg" : extAndMime[0];
                String outMime = useRendered ? "image/jpeg" : extAndMime[1];
                String fileName = buildGalleryFileName(tsMs, canonicalUid, outExt);
                try (ByteArrayInputStream bais = new ByteArrayInputStream(payload)) {
                    return LocketGallerySaver.saveStreamToRelativePath(appCtx, bais, BOOKMARKS_GALLERY_DIR, fileName,
                            outMime, false, tsMs, cap, TAG);
                }
            }
            String fileName = buildGalleryFileName(tsMs, canonicalUid, extAndMime[0]);
            try (InputStream in = conn.getInputStream()) {
                return LocketGallerySaver.saveStreamToRelativePath(appCtx, in, BOOKMARKS_GALLERY_DIR, fileName,
                        extAndMime[1], isVideo, tsMs, cap, TAG);
            }
        } finally {
            conn.disconnect();
        }
    }

    private static byte[] renderPhotoWithCaptionPill(File imageFile, String caption) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(imageFile.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            int sample = 1;
            while ((bounds.outWidth / sample) > MAX_EXPORT_BITMAP_DIM
                    || (bounds.outHeight / sample) > MAX_EXPORT_BITMAP_DIM) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inMutable = true;
            Bitmap decoded = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), opts);
            if (decoded == null) {
                return null;
            }
            try {
                return drawCaptionPillAndCompress(decoded, caption);
            } finally {
                if (!decoded.isRecycled()) {
                    decoded.recycle();
                }
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] renderPhotoBytesWithCaptionPill(byte[] rawBytes, String caption) {
        if (rawBytes == null || rawBytes.length == 0) {
            return null;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            int sample = 1;
            while ((bounds.outWidth / sample) > MAX_EXPORT_BITMAP_DIM
                    || (bounds.outHeight / sample) > MAX_EXPORT_BITMAP_DIM) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inMutable = true;
            Bitmap decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length, opts);
            if (decoded == null) {
                return null;
            }
            try {
                return drawCaptionPillAndCompress(decoded, caption);
            } finally {
                if (!decoded.isRecycled()) {
                    decoded.recycle();
                }
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] drawCaptionPillAndCompress(Bitmap source, String caption) {
        if (source == null || caption == null || caption.trim().isEmpty()) {
            return null;
        }
        Bitmap out = (source.isMutable() && source.getConfig() == Bitmap.Config.ARGB_8888)
                ? source
                : source.copy(Bitmap.Config.ARGB_8888, true);
        if (out == null) {
            return null;
        }
        try {
            Canvas canvas = new Canvas(out);
            int w = out.getWidth();
            int h = out.getHeight();
            float textSize = Math.max(24f, w * 0.042f);
            TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            tp.setColor(0xFFFFFFFF);
            tp.setTextSize(textSize);
            tp.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

            int maxTextWidth = Math.max(120, Math.round(w * 0.78f));
            StaticLayout layout = StaticLayout.Builder.obtain(caption.trim(), 0, caption.trim().length(),
                            tp, maxTextWidth)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setMaxLines(3)
                    .build();

            float contentW = 0f;
            for (int i = 0; i < layout.getLineCount(); i++) {
                contentW = Math.max(contentW, layout.getLineWidth(i));
            }
            float padH = textSize * 0.85f;
            float padV = textSize * 0.45f;
            float pillW = Math.min(w * 0.88f, contentW + padH * 2f);
            float pillH = layout.getHeight() + padV * 2f;
            float left = (w - pillW) / 2f;
            float bottom = h - Math.max(28f, h * 0.055f);
            float top = bottom - pillH;

            Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            pillPaint.setColor(0xB3000000);
            RectF rect = new RectF(left, top, left + pillW, bottom);
            float radius = Math.min(pillH / 2f, textSize * 1.1f);
            canvas.drawRoundRect(rect, radius, radius, pillPaint);

            canvas.save();
            canvas.translate((w - maxTextWidth) / 2f, top + padV);
            layout.draw(canvas);
            canvas.restore();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            out.compress(Bitmap.CompressFormat.JPEG, 93, baos);
            return baos.toByteArray();
        } finally {
            if (out != source && !out.isRecycled()) {
                out.recycle();
            }
        }
    }

    private static void deleteCachedMediaAsync(BookmarkEntry entry, File mediaDir, long expectedGen) {
        if (entry == null || mediaDir == null) {
            return;
        }
        IO_EXECUTOR.execute(() -> {
            synchronized (MEDIA_FILE_LOCK) {
                synchronized (LOCK) {
                    if (ENTRIES.containsKey(entry.canonicalUid) || getUidGenLocked(entry.canonicalUid) != expectedGen) {
                        return;
                    }
                    UID_GENERATIONS.remove(entry.canonicalUid);
                }
                deleteIfConfined(entry.localImagePath, mediaDir);
                deleteIfConfined(entry.localVideoPath, mediaDir);
            }
        });
    }

    private static void deleteIfConfined(String path, File mediaDir) {
        if (path == null || path.isEmpty() || mediaDir == null) {
            return;
        }
        File f = new File(path);
        if (isPathConfinedToDir(f, mediaDir) && f.isFile()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    private static File resolveExistingLocalFile(String path, File mediaDir) {
        if (path == null || path.isEmpty() || mediaDir == null) {
            return null;
        }
        File f = new File(path);
        return (isPathConfinedToDir(f, mediaDir) && f.isFile() && f.length() > 0L) ? f : null;
    }

    private static String buildGalleryFileName(long tsMs, String uid, String ext) {
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date(tsMs));
        String hash = String.format(Locale.US, "%06x", (uid != null ? uid.hashCode() : 0) & 0x00FFFFFF);
        return "Locket_Bookmark_" + ts + "_" + hash + ext;
    }

    private static void deliverSaveCallback(SaveCallback cb, boolean ok, String msg) {
        if (cb == null) {
            return;
        }
        postToMain(() -> cb.onComplete(ok, msg));
    }

    private static File getIndexFileLocked() {
        if (rootFilesDir == null) {
            return null;
        }
        return new File(new File(rootFilesDir, DIR_NAME), INDEX_FILE_NAME);
    }

    private static File getMediaDirLocked() {
        if (rootFilesDir == null) {
            return null;
        }
        return new File(new File(rootFilesDir, DIR_NAME), MEDIA_DIR_NAME);
    }

    private static String cleanUid(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_UID_LENGTH) {
            return "";
        }
        return trimmed;
    }

    private static String sanitizeHttpsUrl(String url) {
        if (url == null) {
            return "";
        }
        String t = url.trim();
        return LocketVipStore.isAllowedMediaUrl(t) ? t : "";
    }

    private static String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }
}
