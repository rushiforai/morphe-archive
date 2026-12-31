/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.provider.MediaStore;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * SD cards and USB drives in Google Photos: shown, never backed up unless the user switches it on.
 *
 * Photos lists every volume Android indexes (it reads MediaStore's "external" view, which covers all of them), and
 * backs up an item when it is camera roll (in_camera_folder, decided per file by its camera-folder check) or its
 * folder is chosen (backup_folders). With the switch off:
 * - the camera-folder check answers "not camera" for any file on a removable volume, so DCIM on an SD card or a
 *   camera's USB stick is no longer auto-backed-up camera roll;
 * - removable folders are taken out of backup_folders and their items out of camera roll, when Photos starts, when
 *   a drive is mounted, and when the switch changes.
 * Items stay in Photos (read only: view, share, edit a copy). Switch on: Photos' own rules apply again.
 */
public final class PhotosRemovable extends BroadcastReceiver {
    public static final String KEY = "photos_removable_backup";
    static final String FLAG = "app.loki.menu.removable";

    /** FAT/exFAT and NTFS volume ids as Android mounts them under /storage. */
    private static final Pattern VOLUME_ID = Pattern.compile("^/storage/([0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}|[0-9A-Fa-f]{16})(/|$)");
    private static final String SQL_REMOVABLE = "(filepath LIKE '/storage/%' AND filepath NOT LIKE '/storage/emulated/%' "
            + "AND filepath NOT LIKE '/storage/self/%')";

    private static volatile Boolean flag;
    private static volatile boolean sanitizedThisRun;
    private static volatile long rootsAt;
    private static volatile List<String> roots = new ArrayList<>();

    public static boolean backupOn(Context context) {
        if (context == null) return false;
        if (!LokiPrefs.store(context).contains(KEY)) decide(context);
        // Undecided only when Photos' database could not be read: then nothing is changed.
        return LokiPrefs.store(context).getBoolean(KEY, true);
    }

    /**
     * Sets the switch the first time, from what Photos is already doing: a copy that was backing up an SD card or USB
     * drive before this patch keeps doing so; otherwise removable storage is not backed up.
     */
    private static synchronized void decide(Context context) {
        if (LokiPrefs.store(context).contains(KEY)) return;
        boolean had = false;
        for (PhotosLibrary.Db db : PhotosLibrary.databases(context)) {
            try (SQLiteDatabase sql = SQLiteDatabase.openDatabase(db.file.getAbsolutePath(), null,
                    SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING)) {
                if (!PhotosFreeMove.PhotosLibraryColumns.has(sql, "local_media", "filepath")) continue;
                String where = "in_camera_folder = 1";
                if (PhotosFreeMove.PhotosLibraryColumns.has(sql, "backup_folders", "bucket_id")) {
                    where += " OR CAST(bucket_id AS TEXT) IN (SELECT bucket_id FROM backup_folders)";
                }
                try (Cursor c = sql.rawQuery("SELECT 1 FROM local_media WHERE " + SQL_REMOVABLE + " AND (" + where
                        + ") LIMIT 1", null)) {
                    had |= c.moveToFirst();
                }
            } catch (Throwable error) {
                LokiLog.note("photos removable: could not read what is backed up: " + error);
                return;
            }
        }
        LokiPrefs.store(context).edit().putBoolean(KEY, had).apply();
    }

    public static void setBackup(Context context, boolean on) {
        LokiPrefs.store(context).edit().putBoolean(KEY, on).apply();
        new Thread(() -> sanitize(context.getApplicationContext()), "loki-photos-removable").start();
    }

    private static boolean applied(Context context) {
        Boolean known = flag;
        if (known == null) flag = known = MenuInfo.on(context, FLAG);
        return known;
    }

    /** Mount points of removable volumes (SD card, USB drive), refreshed at most every 30 seconds. */
    static List<String> roots(Context context) {
        long now = System.currentTimeMillis();
        if (now - rootsAt < 30_000L) return roots;
        List<String> out = new ArrayList<>();
        try {
            StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
            for (StorageVolume v : sm.getStorageVolumes()) {
                if (!v.isRemovable() || v.isPrimary()) continue;
                File dir = Build.VERSION.SDK_INT >= 30 ? v.getDirectory() : null;
                if (dir != null) out.add(dir.getAbsolutePath().toLowerCase(Locale.US));
            }
        } catch (Throwable ignored) {
        }
        roots = out;
        rootsAt = now;
        return out;
    }

    static boolean removable(Context context, String path) {
        if (path == null) return false;
        String lower = path.toLowerCase(Locale.US);
        if (lower.startsWith("/storage/emulated/") || lower.startsWith("/storage/self/")) return false;
        for (String root : roots(context)) if (lower.equals(root) || lower.startsWith(root + "/")) return true;
        return VOLUME_ID.matcher(path).find();
    }

    /**
     * Called first by the camera-folder check.
     *
     * @return 0 ("not camera roll") for a file on a removable volume while backup of those is off, -1 otherwise.
     */
    public static int cameraFolder(String path) {
        try {
            Context context = LokiLog.application();
            if (context == null || !applied(context)) return -1;
            if (!sanitizedThisRun) {
                sanitizedThisRun = true;
                new Thread(() -> sanitize(context), "loki-photos-removable").start();
            }
            if (backupOn(context) || !removable(context, path)) return -1;
            return 0;
        } catch (Throwable error) {
            return -1;
        }
    }

    /** Brings Photos' database in line with the switch. Returns a one-line summary. */
    public static synchronized String sanitize(Context context) {
        if (context == null || !applied(context)) return "";
        boolean on = backupOn(context);
        int folders = 0, camera = 0;
        for (PhotosLibrary.Db db : PhotosLibrary.databases(context)) {
            try (SQLiteDatabase sql = SQLiteDatabase.openDatabase(db.file.getAbsolutePath(), null,
                    SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING)) {
                if (!PhotosFreeMove.PhotosLibraryColumns.has(sql, "local_media", "filepath")) continue;
                sql.beginTransaction();
                try {
                    if (!on) {
                        if (PhotosFreeMove.PhotosLibraryColumns.has(sql, "backup_folders", "bucket_id")) {
                            sql.execSQL("DELETE FROM backup_folders WHERE bucket_id IN (SELECT DISTINCT CAST(bucket_id AS TEXT) "
                                    + "FROM local_media WHERE bucket_id IS NOT NULL AND " + SQL_REMOVABLE + ")");
                            folders += changes(sql);
                        }
                        sql.execSQL("UPDATE local_media SET in_camera_folder = 0 WHERE in_camera_folder = 1 AND " + SQL_REMOVABLE);
                        camera += changes(sql);
                    } else {
                        // Photos' own rule (the one its database upgrade uses): anything under DCIM is camera roll;
                        // with "Only real camera photos count as Camera" on, only DCIM/Camera.
                        String rule = PhotosDevice.cameraOnly(context) ? "LOWER(filepath) LIKE '%/dcim/camera/%'"
                                : "LOWER(filepath) LIKE '%/dcim/%'";
                        sql.execSQL("UPDATE local_media SET in_camera_folder = 1 WHERE in_camera_folder = 0 AND "
                                + SQL_REMOVABLE + " AND " + rule);
                        camera += changes(sql);
                    }
                    if (PhotosFreeMove.PhotosLibraryColumns.has(sql, "media", "in_camera_folder")) {
                        sql.execSQL("UPDATE media SET in_camera_folder = (EXISTS (SELECT 1 FROM local_media l WHERE "
                                + "l.dedup_key = media.dedup_key AND l.in_camera_folder = 1)) WHERE dedup_key IN "
                                + "(SELECT dedup_key FROM local_media WHERE " + SQL_REMOVABLE + ")");
                    }
                    sql.setTransactionSuccessful();
                } finally {
                    sql.endTransaction();
                }
            } catch (Throwable error) {
                LokiLog.note("photos removable: " + error);
            }
        }
        String line = on ? "SD/USB backup on: " + camera + " DCIM items back in camera roll"
                : "SD/USB backup off: " + folders + " folders unselected, " + camera + " items out of camera roll";
        LokiLog.debug("photos removable: " + line);
        return line;
    }

    private static int changes(SQLiteDatabase sql) {
        try (Cursor c = sql.rawQuery("SELECT changes()", null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    /** A drive was mounted: tidy up its folders before Photos backs anything up. */
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_MEDIA_MOUNTED.equals(intent.getAction())) return;
        PendingResult pending = goAsync();
        Context app = context.getApplicationContext();
        new Thread(() -> {
            try {
                rootsAt = 0;
                sanitize(app);
            } finally {
                pending.finish();
            }
        }, "loki-photos-removable").start();
    }

    // ---- what the page shows ----------------------------------------------------------------------------------

    public static final class Volume {
        public String name;
        public String path;
        public boolean indexed;
        public int photos, videos;
    }

    public static List<Volume> volumes(Context context) {
        List<Volume> out = new ArrayList<>();
        try {
            StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
            Set<String> indexed = new HashSet<>();
            if (Build.VERSION.SDK_INT >= 29) indexed.addAll(MediaStore.getExternalVolumeNames(context));
            for (StorageVolume v : sm.getStorageVolumes()) {
                if (!v.isRemovable() || v.isPrimary()) continue;
                Volume vol = new Volume();
                vol.name = v.getDescription(context);
                File dir = Build.VERSION.SDK_INT >= 30 ? v.getDirectory() : null;
                vol.path = dir == null ? "" : dir.getAbsolutePath();
                String store = Build.VERSION.SDK_INT >= 30 ? v.getMediaStoreVolumeName() : null;
                vol.indexed = store != null && indexed.contains(store);
                if (vol.indexed) {
                    vol.photos = count(context, MediaStore.Images.Media.getContentUri(store));
                    vol.videos = count(context, MediaStore.Video.Media.getContentUri(store));
                }
                out.add(vol);
            }
        } catch (Throwable error) {
            LokiLog.note("photos removable: volumes: " + error);
        }
        return out;
    }

    private static int count(Context context, Uri uri) {
        try (Cursor c = context.getContentResolver().query(uri, new String[]{MediaStore.MediaColumns._ID}, null, null, null)) {
            return c == null ? 0 : c.getCount();
        } catch (Throwable error) {
            return 0;
        }
    }
}
