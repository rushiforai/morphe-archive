/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketFavoritesStore.java
// Java / Android API 26+ / Offline pinned Favorites Vault (immune to remote deletes, searchable & exportable)

package app.zaxor.extension.locket;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Permanent offline vault (`filesDir/zaxor_favorites`) storing user-starred `★` moments alongside
 * downloaded local media copies so favorite memories survive even if remotely deleted.
 */
@SuppressWarnings("unused")
public final class LocketFavoritesStore {

    private static final String FAV_DIR_NAME = "zaxor_favorites";
    private static final String INDEX_FILE = "favorites_index.tsv";
    private static final int MAX_FAVORITES = 500;
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 15_000;
    private static final long MAX_IMG_BYTES = 20L * 1024L * 1024L;
    private static final long MAX_VIDEO_BYTES = 50L * 1024L * 1024L;

    public static final class FavoriteItem {
        public final String uid;
        public final String authorUid;
        public final String authorName;
        public final String caption;
        public final long timestampMs;
        public final String mediaUrl;
        public final String localFileName;
        public final boolean isVideo;

        public FavoriteItem(String uid, String authorUid, String authorName, String caption,
                            long timestampMs, String mediaUrl, String localFileName, boolean isVideo) {
            this.uid = uid != null ? uid : "";
            this.authorUid = authorUid != null ? authorUid : "";
            this.authorName = authorName != null ? authorName : "";
            this.caption = caption != null ? caption : "";
            this.timestampMs = Math.max(0L, timestampMs);
            this.mediaUrl = mediaUrl != null ? mediaUrl : "";
            this.localFileName = localFileName != null ? localFileName : "";
            this.isVideo = isVideo;
        }
    }

    private static final Object LOCK = new Object();
    private static final ExecutorService DOWNLOADER = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ZaxorFavoritesDl");
            t.setDaemon(true);
            return t;
        }
    });

    private static volatile File appFilesDir;
    private static boolean loaded;
    private static final Map<String, FavoriteItem> ITEMS = new LinkedHashMap<>();

    private LocketFavoritesStore() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        File files = (app != null ? app : context).getFilesDir();
        if (files != null) {
            initDir(files);
        }
    }

    static void initDir(File filesDir) {
        synchronized (LOCK) {
            if (filesDir != null && !filesDir.equals(appFilesDir)) {
                appFilesDir = filesDir;
                loaded = false;
                ITEMS.clear();
            }
            ensureLoadedLocked();
        }
    }

    public static boolean isFavorite(String momentUid) {
        if (momentUid == null || momentUid.isEmpty()) {
            return false;
        }
        synchronized (LOCK) {
            ensureLoadedLocked();
            return ITEMS.containsKey(momentUid);
        }
    }

    public static int getCount(Context context) {
        init(context);
        synchronized (LOCK) {
            ensureLoadedLocked();
            return ITEMS.size();
        }
    }

    public static List<FavoriteItem> listFavorites(Context context, String query) {
        init(context);
        String q = query == null ? "" : query.trim().toLowerCase(Locale.US);
        List<FavoriteItem> out = new ArrayList<>();
        synchronized (LOCK) {
            ensureLoadedLocked();
            for (FavoriteItem item : ITEMS.values()) {
                if (q.isEmpty()
                        || item.authorName.toLowerCase(Locale.US).contains(q)
                        || item.caption.toLowerCase(Locale.US).contains(q)
                        || item.authorUid.toLowerCase(Locale.US).contains(q)) {
                    out.add(item);
                }
            }
        }
        Collections.sort(out, (a, b) -> Long.compare(b.timestampMs, a.timestampMs));
        return out;
    }

    public static File resolveLocalFile(Context context, FavoriteItem item) {
        init(context);
        if (appFilesDir == null || item == null || item.localFileName.isEmpty()) {
            return null;
        }
        File dir = new File(appFilesDir, FAV_DIR_NAME);
        File f = new File(dir, item.localFileName);
        return f.isFile() ? f : null;
    }

    /** Lists all locally cached favorite image files (used by VIP Widget `favorites_slideshow`). */
    public static List<File> listCachedFavoriteImages(Context context) {
        init(context);
        List<File> out = new ArrayList<>();
        if (appFilesDir == null) {
            return out;
        }
        File dir = new File(appFilesDir, FAV_DIR_NAME);
        List<FavoriteItem> items = listFavorites(context, "");
        for (FavoriteItem it : items) {
            if (!it.isVideo && !it.localFileName.isEmpty() && !it.localFileName.endsWith(".mp4")) {
                File f = new File(dir, it.localFileName);
                if (f.isFile() && f.length() > 100L) {
                    out.add(f);
                }
            }
        }
        return out;
    }

    /** Toggles favorite status of a moment and archives its thumbnail offline in background when pinned. */
    public static boolean toggleFavorite(Context context, LocketBulkSaveManager.MomentItem moment, String authorName) {
        if (moment == null || moment.uid == null || moment.uid.isEmpty()) {
            return false;
        }
        init(context);
        boolean nowPinned;
        FavoriteItem created = null;
        synchronized (LOCK) {
            ensureLoadedLocked();
            if (ITEMS.containsKey(moment.uid)) {
                FavoriteItem removed = ITEMS.remove(moment.uid);
                if (removed != null && !removed.localFileName.isEmpty() && appFilesDir != null) {
                    File lf = new File(new File(appFilesDir, FAV_DIR_NAME), removed.localFileName);
                    if (lf.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        lf.delete();
                    }
                }
                nowPinned = false;
            } else {
                if (ITEMS.size() >= MAX_FAVORITES) {
                    String oldestKey = ITEMS.keySet().iterator().next();
                    FavoriteItem evicted = ITEMS.remove(oldestKey);
                    if (evicted != null && !evicted.localFileName.isEmpty() && appFilesDir != null) {
                        File ef = new File(new File(appFilesDir, FAV_DIR_NAME), evicted.localFileName);
                        if (ef.exists()) {
                            //noinspection ResultOfMethodCallIgnored
                            ef.delete();
                        }
                    }
                }
                boolean video = moment.isVideo();
                String ext = video ? ".mp4" : ".jpg";
                String safeName = "fav_" + sanitizeKey(moment.uid) + ext;
                String mediaUrl = video
                        ? moment.downloadUrl()
                        : ((moment.thumbnailUrl != null && !moment.thumbnailUrl.isEmpty())
                                ? moment.thumbnailUrl : moment.downloadUrl());
                created = new FavoriteItem(
                        moment.uid,
                        moment.authorUid,
                        authorName != null ? authorName : "",
                        moment.caption,
                        moment.timestampMs,
                        mediaUrl,
                        safeName,
                        video
                );
                ITEMS.put(moment.uid, created);
                nowPinned = true;
            }
            persistLocked();
        }
        if (nowPinned && created != null && !created.mediaUrl.isEmpty() && appFilesDir != null) {
            final FavoriteItem target = created;
            final File base = appFilesDir;
            DOWNLOADER.execute(() -> downloadOfflineCopy(base, target));
        }
        LocketPatchesLogger.info("Favorites", (nowPinned ? "Pinned " : "Unpinned ") + moment.uid);
        return nowPinned;
    }

    public static void removeFavorite(Context context, String uid) {
        if (uid == null || uid.isEmpty()) {
            return;
        }
        init(context);
        synchronized (LOCK) {
            ensureLoadedLocked();
            FavoriteItem removed = ITEMS.remove(uid);
            if (removed != null && !removed.localFileName.isEmpty() && appFilesDir != null) {
                File lf = new File(new File(appFilesDir, FAV_DIR_NAME), removed.localFileName);
                if (lf.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    lf.delete();
                }
            }
            persistLocked();
        }
    }

    public static String exportFavoriteToGallery(Context context, FavoriteItem item) throws IOException {
        if (context == null || item == null) {
            throw new IOException("Invalid favorite item");
        }
        File local = resolveLocalFile(context, item);
        if (local == null) {
            if (!item.mediaUrl.isEmpty() && appFilesDir != null) {
                downloadOfflineCopy(appFilesDir, item);
                local = resolveLocalFile(context, item);
            }
        }
        if (local == null || !local.isFile()) {
            throw new IOException("Favorite media not downloaded yet");
        }
        boolean exportVideo = item.isVideo && local.getName().endsWith(".mp4");
        String mime = exportVideo ? "video/mp4" : "image/jpeg";
        String ext = exportVideo ? ".mp4" : ".jpg";
        long maxBytes = exportVideo ? MAX_VIDEO_BYTES : MAX_IMG_BYTES;
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(
                new Date(item.timestampMs > 0 ? item.timestampMs : System.currentTimeMillis()));
        String displayName = "Locket_Fav_" + stamp + ext;
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = context.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            String relDir = (exportVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_DCIM) + "/Locket";
            cv.put("relative_path", relDir);
            cv.put("is_pending", 1);
            Uri collection = exportVideo
                    ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            Uri uri = cr.insert(collection, cv);
            if (uri == null) {
                throw new IOException("MediaStore insert null");
            }
            try (FileInputStream fis = new FileInputStream(local);
                 OutputStream os = cr.openOutputStream(uri)) {
                if (os == null) throw new IOException("openOutputStream null");
                copyBounded(fis, os, maxBytes);
            } catch (IOException ex) {
                cr.delete(uri, null, null);
                throw ex;
            }
            ContentValues fin = new ContentValues();
            fin.put("is_pending", 0);
            cr.update(uri, fin, null, null);
            return relDir + "/" + displayName;
        }
        if (context.checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE")
                != PackageManager.PERMISSION_GRANTED) {
            throw new IOException("Storage permission not granted");
        }
        String legacyRoot = exportVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_DCIM;
        File dir = new File(Environment.getExternalStoragePublicDirectory(legacyRoot), "Locket");
        if (!dir.exists() && !dir.mkdirs()) {
            if (!exportVideo) {
                dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Locket");
                legacyRoot = Environment.DIRECTORY_PICTURES;
            }
            if (!dir.exists() && !dir.mkdirs()) {
                throw new IOException("Cannot create " + legacyRoot + "/Locket");
            }
        }
        File dst = new File(dir, displayName);
        try (FileInputStream fis = new FileInputStream(local);
             FileOutputStream fos = new FileOutputStream(dst)) {
            copyBounded(fis, fos, maxBytes);
        }
        MediaScannerConnection.scanFile(
                context.getApplicationContext(),
                new String[]{dst.getAbsolutePath()},
                new String[]{mime},
                null
        );
        return legacyRoot + "/Locket/" + displayName;
    }

    /** Executes {@link #exportFavoriteToGallery} on the store's background worker so UI never hits NetworkOnMainThreadException. */
    public static void exportFavoriteToGalleryAsync(Context context, FavoriteItem item, Runnable onStart,
                                                    ExportCallback callback) {
        if (onStart != null) {
            onStart.run();
        }
        final Context appCtx = context != null ? context.getApplicationContext() : null;
        DOWNLOADER.execute(() -> {
            try {
                String path = exportFavoriteToGallery(appCtx != null ? appCtx : context, item);
                if (callback != null) {
                    callback.onComplete(path, null);
                }
            } catch (Throwable t) {
                if (callback != null) {
                    callback.onComplete(null, t);
                }
            }
        });
    }

    public interface ExportCallback {
        void onComplete(String savedPath, Throwable error);
    }

    private static void downloadOfflineCopy(File baseFilesDir, FavoriteItem item) {
        if (baseFilesDir == null || item == null || item.mediaUrl.isEmpty()) {
            return;
        }
        File dir = new File(baseFilesDir, FAV_DIR_NAME);
        if (!dir.exists() && !dir.mkdirs()) {
            return;
        }
        File dst = new File(dir, item.localFileName);
        File tmp = new File(dir, item.localFileName + ".tmp");
        HttpURLConnection conn = null;
        try {
            conn = LocketVipStore.openSafeHttpsGet(
                    item.mediaUrl, "Locket/1.247.3 Android", null, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS, 3);
            if (conn.getResponseCode() == 200) {
                long cap = item.isVideo ? MAX_VIDEO_BYTES : MAX_IMG_BYTES;
                try (InputStream is = conn.getInputStream();
                     FileOutputStream fos = new FileOutputStream(tmp)) {
                    copyBounded(is, fos, cap);
                }
                if (tmp.length() > 100L) {
                    if (dst.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        dst.delete();
                    }
                    //noinspection ResultOfMethodCallIgnored
                    tmp.renameTo(dst);
                } else if (tmp.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                }
            }
        } catch (Throwable t) {
            LocketPatchesLogger.debug("Favorites", "Offline copy skipped: " + t.getMessage());
            if (tmp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static void ensureLoadedLocked() {
        if (loaded || appFilesDir == null) {
            return;
        }
        loaded = true;
        File idx = new File(new File(appFilesDir, FAV_DIR_NAME), INDEX_FILE);
        if (!idx.isFile()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(idx), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] parts = line.split("\t", -1);
                if (parts.length < 8) continue;
                String uid = unescapeField(parts[0]);
                if (uid.isEmpty()) continue;
                long ts = 0L;
                try {
                    ts = Long.parseLong(parts[4]);
                } catch (NumberFormatException ignored) {
                }
                ITEMS.put(uid, new FavoriteItem(
                        uid,
                        unescapeField(parts[1]),
                        unescapeField(parts[2]),
                        unescapeField(parts[3]),
                        ts,
                        unescapeField(parts[5]),
                        unescapeField(parts[6]),
                        "1".equals(parts[7])
                ));
            }
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Favorites", "Index load error: " + t.getMessage());
        }
    }

    private static void persistLocked() {
        if (appFilesDir == null) {
            return;
        }
        File dir = new File(appFilesDir, FAV_DIR_NAME);
        if (!dir.exists() && !dir.mkdirs()) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (FavoriteItem it : ITEMS.values()) {
            sb.append(escapeField(it.uid)).append('\t')
                    .append(escapeField(it.authorUid)).append('\t')
                    .append(escapeField(it.authorName)).append('\t')
                    .append(escapeField(it.caption)).append('\t')
                    .append(it.timestampMs).append('\t')
                    .append(escapeField(it.mediaUrl)).append('\t')
                    .append(escapeField(it.localFileName)).append('\t')
                    .append(it.isVideo ? "1" : "0").append('\n');
        }
        File idx = new File(dir, INDEX_FILE);
        try (FileOutputStream fos = new FileOutputStream(idx)) {
            fos.write(sb.toString().getBytes(StandardCharsets.UTF_8));
            fos.flush();
        } catch (Throwable t) {
            LocketPatchesLogger.warn("Favorites", "Persist failed: " + t.getMessage());
        }
    }

    private static String escapeField(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "");
    }

    private static String unescapeField(String s) {
        if (s == null || s.isEmpty()) return "";
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                if (n == 't') out.append('\t');
                else if (n == 'n') out.append('\n');
                else out.append(n);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String sanitizeKey(String uid) {
        String clean = uid.replaceAll("[^a-zA-Z0-9_-]", "");
        if (clean.length() > 28) {
            clean = clean.substring(0, 28);
        }
        return clean.isEmpty() ? Integer.toHexString(uid.hashCode()) : clean;
    }

    private static void copyBounded(InputStream in, OutputStream out, long maxBytes) throws IOException {
        byte[] buf = new byte[16384];
        long total = 0L;
        int r;
        while ((r = in.read(buf)) != -1) {
            total += r;
            if (total > maxBytes) {
                throw new IOException("File exceeds size cap");
            }
            out.write(buf, 0, r);
        }
        out.flush();
    }
}
