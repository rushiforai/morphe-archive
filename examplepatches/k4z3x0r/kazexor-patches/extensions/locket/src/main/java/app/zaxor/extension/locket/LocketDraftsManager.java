/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketDraftsManager.java
// Java / Android API 26+ / Bounded private local camera drafts vault with MediaStore DCIM/Locket export

package app.zaxor.extension.locket;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Bounded app-private vault (`filesDir/zaxor_drafts`) archiving captured & graded camera snapshots
 * asynchronously so cancelling the Locket review screen never loses a great shot.
 */
@SuppressWarnings("unused")
public final class LocketDraftsManager {

    private static final String DRAFTS_DIR_NAME = "zaxor_drafts";
    private static final int DEFAULT_MAX_DRAFTS = 30;
    private static final long DEDUP_MIN_INTERVAL_MS = 1200L;

    public static final class DraftItem {
        public final String id;
        public final File imageFile;
        public final long timestampMs;
        public final int width;
        public final int height;
        public final String summaryTag;

        public DraftItem(String id, File imageFile, long timestampMs, int width, int height, String summaryTag) {
            this.id = id;
            this.imageFile = imageFile;
            this.timestampMs = timestampMs;
            this.width = width;
            this.height = height;
            this.summaryTag = summaryTag != null ? summaryTag : "";
        }
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ZaxorDraftsVault");
            t.setDaemon(true);
            return t;
        }
    });

    private static volatile File appFilesDir;
    private static volatile long lastArchiveMs;

    private LocketDraftsManager() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        File files = (app != null ? app : context).getFilesDir();
        if (files != null) {
            appFilesDir = files;
        }
    }

    static void initDirForTesting(File filesDir) {
        appFilesDir = filesDir;
        lastArchiveMs = 0L;
    }

    public static boolean isAutoArchiveActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_DRAFTS_VAULT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.LOCAL_DRAFTS_VAULT)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.DRAFTS_AUTO_ARCHIVE);
    }

    /** Copies [bitmap] synchronously and writes it + JSON metadata asynchronously to the drafts ring-buffer. */
    public static void archiveCaptureAsync(Bitmap bitmap, String summaryTag) {
        archiveCaptureAsync(bitmap, summaryTag, false);
    }

    /**
     * Copies [bitmap] synchronously and writes it + JSON metadata asynchronously to the drafts
     * ring-buffer. Pass {@code bypassDedup = true} for completed multi-shot composites (Dual-Cam,
     * Half-Frame, Live Burst) so rapid final snaps are never dropped by the 1.2s dedup window.
     */
    public static void archiveCaptureAsync(Bitmap bitmap, String summaryTag, boolean bypassDedup) {
        if (bitmap == null || bitmap.isRecycled() || !isAutoArchiveActive()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (!bypassDedup && (now - lastArchiveMs < DEDUP_MIN_INTERVAL_MS)) {
            return;
        }
        lastArchiveMs = now;
        final File base = appFilesDir;
        if (base == null) {
            return;
        }
        final Bitmap copy;
        try {
            copy = bitmap.copy(Bitmap.Config.ARGB_8888, false);
        } catch (Throwable t) {
            return;
        }
        if (copy == null) {
            return;
        }
        final int maxItems = Math.max(10, Math.min(80,
                LocketPatchesSettings.getOptionInt(LocketPatchOption.DRAFTS_MAX_ITEMS)));
        final String tag = summaryTag != null ? summaryTag : "";
        EXECUTOR.execute(() -> {
            try {
                saveDraftSync(base, copy, now, tag, maxItems);
            } catch (Throwable t) {
                LocketPatchesLogger.warn("DraftsVault", "Failed archiving draft: " + t.getMessage());
            } finally {
                if (!copy.isRecycled()) {
                    copy.recycle();
                }
            }
        });
    }

    /** Synchronous persistence helper (also used directly in unit tests). */
    public static DraftItem saveDraftSync(File baseFilesDir, Bitmap bitmap, long timestampMs,
                                          String summaryTag, int maxItems) throws IOException {
        if (baseFilesDir == null || bitmap == null || bitmap.isRecycled()) {
            throw new IOException("Invalid draft arguments");
        }
        File dir = new File(baseFilesDir, DRAFTS_DIR_NAME);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Unable to create drafts dir");
        }
        String id = "draft_" + timestampMs;
        File jpg = new File(dir, id + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(jpg)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, fos);
            fos.flush();
        }
        JSONObject meta = new JSONObject();
        try {
            meta.put("id", id);
            meta.put("timestampMs", timestampMs);
            meta.put("width", bitmap.getWidth());
            meta.put("height", bitmap.getHeight());
            meta.put("tag", summaryTag != null ? summaryTag : "");
        } catch (Exception ignored) {
        }
        File metaFile = new File(dir, id + ".json");
        try (FileOutputStream fos = new FileOutputStream(metaFile)) {
            fos.write(meta.toString().getBytes(StandardCharsets.UTF_8));
            fos.flush();
        }
        pruneOldDrafts(dir, maxItems > 0 ? maxItems : DEFAULT_MAX_DRAFTS);
        LocketPatchesLogger.info("DraftsVault", "Archived local draft " + id + " (" + bitmap.getWidth() + "x" + bitmap.getHeight() + ")");
        return new DraftItem(id, jpg, timestampMs, bitmap.getWidth(), bitmap.getHeight(), summaryTag);
    }

    public static List<DraftItem> listDrafts(Context context) {
        init(context);
        return listDraftsInDir(appFilesDir);
    }

    static List<DraftItem> listDraftsInDir(File baseFilesDir) {
        List<DraftItem> list = new ArrayList<>();
        if (baseFilesDir == null) {
            return list;
        }
        File dir = new File(baseFilesDir, DRAFTS_DIR_NAME);
        File[] files = dir.listFiles();
        if (files == null) {
            return list;
        }
        for (File f : files) {
            if (!f.isFile() || !f.getName().endsWith(".jpg")) {
                continue;
            }
            String id = f.getName().substring(0, f.getName().length() - 4);
            long ts = f.lastModified();
            int w = 0;
            int h = 0;
            String tag = "";
            File metaFile = new File(dir, id + ".json");
            if (metaFile.isFile()) {
                try (FileInputStream fis = new FileInputStream(metaFile)) {
                    byte[] buf = new byte[(int) Math.min(8192L, metaFile.length())];
                    int r = fis.read(buf);
                    if (r > 0) {
                        JSONObject o = new JSONObject(new String(buf, 0, r, StandardCharsets.UTF_8));
                        ts = o.optLong("timestampMs", ts);
                        w = o.optInt("width", 0);
                        h = o.optInt("height", 0);
                        tag = o.optString("tag", "");
                    }
                } catch (Throwable ignored) {
                }
            }
            list.add(new DraftItem(id, f, ts, w, h, tag));
        }
        Collections.sort(list, (a, b) -> Long.compare(b.timestampMs, a.timestampMs));
        return list;
    }

    public static int getDraftCount(Context context) {
        return listDrafts(context).size();
    }

    public static boolean deleteDraft(DraftItem item) {
        if (item == null || item.imageFile == null) {
            return false;
        }
        File meta = new File(item.imageFile.getParentFile(), item.id + ".json");
        if (meta.exists()) {
            //noinspection ResultOfMethodCallIgnored
            meta.delete();
        }
        return item.imageFile.delete();
    }

    public static int clearAllDrafts(Context context) {
        init(context);
        if (appFilesDir == null) {
            return 0;
        }
        File dir = new File(appFilesDir, DRAFTS_DIR_NAME);
        File[] files = dir.listFiles();
        if (files == null) {
            return 0;
        }
        int deleted = 0;
        for (File f : files) {
            if (f.isFile()) {
                boolean isJpg = f.getName().endsWith(".jpg");
                if (f.delete() && isJpg) {
                    deleted++;
                }
            }
        }
        return deleted;
    }

    /** Exports a local draft JPEG straight into `DCIM/Locket` so it shows first in Locket's Gallery picker. */
    public static String exportDraftToGallery(Context context, DraftItem item) throws IOException {
        if (context == null || item == null || item.imageFile == null || !item.imageFile.isFile()) {
            throw new IOException("Draft file missing");
        }
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String displayName = "Locket_Draft_" + stamp + ".jpg";
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = context.getContentResolver();
            String relDir = Environment.DIRECTORY_DCIM + "/Locket";
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
            cv.put("relative_path", relDir);
            cv.put("is_pending", 1);
            Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) {
                relDir = Environment.DIRECTORY_PICTURES + "/Locket";
                cv.put("relative_path", relDir);
                uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            }
            if (uri == null) {
                throw new IOException("MediaStore insert returned null");
            }
            try (FileInputStream fis = new FileInputStream(item.imageFile);
                 OutputStream os = cr.openOutputStream(uri)) {
                if (os == null) {
                    throw new IOException("openOutputStream null");
                }
                copyStream(fis, os);
            } catch (IOException ex) {
                cr.delete(uri, null, null);
                throw ex;
            }
            ContentValues fin = new ContentValues();
            fin.put("is_pending", 0);
            cr.update(uri, fin, null, null);
            return relDir + "/" + displayName;
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
        String legacyRel = "DCIM/Locket/";
        if (!dir.exists() && !dir.mkdirs()) {
            dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Locket");
            legacyRel = "Pictures/Locket/";
            if (!dir.exists() && !dir.mkdirs()) {
                throw new IOException("Cannot create DCIM/Locket or Pictures/Locket");
            }
        }
        File dst = new File(dir, displayName);
        try (FileInputStream fis = new FileInputStream(item.imageFile);
             FileOutputStream fos = new FileOutputStream(dst)) {
            copyStream(fis, fos);
        }
        MediaScannerConnection.scanFile(context.getApplicationContext(), new String[]{dst.getAbsolutePath()}, new String[]{"image/jpeg"}, null);
        return legacyRel + displayName;
    }

    private static void pruneOldDrafts(File dir, int maxItems) {
        List<File> jpgs = new ArrayList<>();
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".jpg")) {
                jpgs.add(f);
            }
        }
        if (jpgs.size() <= maxItems) {
            return;
        }
        Collections.sort(jpgs, (a, b) -> Long.compare(a.lastModified(), b.lastModified()));
        int toDelete = jpgs.size() - maxItems;
        for (int i = 0; i < toDelete; i++) {
            File f = jpgs.get(i);
            String id = f.getName().substring(0, f.getName().length() - 4);
            File meta = new File(dir, id + ".json");
            if (meta.exists()) {
                //noinspection ResultOfMethodCallIgnored
                meta.delete();
            }
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    private static void copyStream(FileInputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[16384];
        int r;
        while ((r = in.read(buf)) != -1) {
            out.write(buf, 0, r);
        }
        out.flush();
    }
}
