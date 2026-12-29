/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Size;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Backup doctor and Storage audit for Google Photos, read from Photos' own files inside its own process.
 *
 * Sources, all written by Photos itself and therefore stable across updates (every optional column is checked with
 * PRAGMA table_info and left out when missing):
 * - databases/gphotos&lt;account&gt;.db: local_media (what is on the phone), remote_media (the synced cloud library of
 *   the whole account, from every phone, with quota_charged_bytes per item), backup_item_status, backup_folders.
 * - shared_prefs/accounts.xml: "&lt;account&gt;.com.google.android.apps.photos.cloudstorage.quota.*", the account's
 *   storage figures exactly as Google last sent them.
 * - MediaStore: the real size, name and folder id of each file still on the phone.
 *
 * Retry writes only what Photos' own "reset failure" does (permanent_failure_reason, attempts, next attempt, and
 * FINISHED/FAILED back to PREVIEW_FINISHED), plus local_media.has_upload_permanently_failed, which Photos keeps equal to
 * "state is FAILED". Nothing is deleted.
 */
public final class PhotosLibrary {
    private PhotosLibrary() {
    }

    private static final Pattern DB_NAME = Pattern.compile("gphotos(\\d+)\\.db");
    private static final String QUOTA = ".com.google.android.apps.photos.cloudstorage.quota.";

    /** backup_item_status.state (Photos' enum, persisted as these numbers). */
    private static final int STATE_FINISHED = 1, STATE_PENDING = 2, STATE_FAILED = 3, STATE_PREVIEW_FINISHED = 4;

    public static final int FAILED = 0, WAITING = 1, FOLDER_OFF = 2, OTHER = 3;

    // ---- shared -------------------------------------------------------------------------------------------------

    static String failure(int code) {
        switch (code) {
            case 1: return "Upload failed on the phone";
            case 2: return "Upload failed on Google's side";
            case 3: return "Not a photo or video Photos can upload";
            case 4: return "Format not supported";
            case 5: return "Format not recognised";
            case 6: return "File too large";
            case 7: return "Resolution too high";
            case 8: return "File too large or resolution too high";
            case 9: case 10: case 11: return "Sync with the cloud copy failed";
            case 12: return "File changed while uploading";
            case 13: return "File no longer on the phone";
            default: return "Upload failed";
        }
    }

    private static String failureWhy(int code) {
        switch (code) {
            case 2: case 9: case 10: case 11: return "Usually temporary. Retry puts them back in the queue.";
            case 6: case 7: case 8: return "Google refused these; Photos stopped trying. Retry tries once more.";
            case 3: case 4: case 5: return "Photos cannot upload this kind of file.";
            case 13: return "The file was deleted or moved before it uploaded.";
            default: return "Photos stopped trying. Retry puts them back in the queue.";
        }
    }

    static final class Db {
        final int account;
        final File file;

        Db(int account, File file) {
            this.account = account;
            this.file = file;
        }
    }

    static List<Db> databases(Context context) {
        List<Db> out = new ArrayList<>();
        File dir = context.getDatabasePath("gphotos0.db").getParentFile();
        File[] files = dir == null ? null : dir.listFiles();
        if (files == null) return out;
        for (File file : files) {
            Matcher m = DB_NAME.matcher(file.getName());
            if (m.matches() && file.length() > 0) out.add(new Db(Integer.parseInt(m.group(1)), file));
        }
        return out;
    }

    private static SQLiteDatabase open(File file, boolean write) {
        return SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                (write ? SQLiteDatabase.OPEN_READWRITE : SQLiteDatabase.OPEN_READONLY) | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING);
    }

    static Set<String> columns(SQLiteDatabase db, String table) {
        Set<String> out = new HashSet<>();
        try (Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            int name = c.getColumnIndex("name");
            while (c.moveToNext()) out.add(c.getString(name));
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static String day(long millis) {
        return millis <= 0 ? "unknown date" : new SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(new Date(millis));
    }

    public static String size(long bytes) {
        if (bytes >= 1L << 30) return String.format(Locale.ROOT, "%.2f GB", bytes / (double) (1L << 30));
        if (bytes >= 1L << 20) return String.format(Locale.ROOT, "%.1f MB", bytes / (double) (1L << 20));
        if (bytes >= 1L << 10) return String.format(Locale.ROOT, "%d KB", bytes >> 10);
        return bytes + " B";
    }

    private static int year(long millis) {
        if (millis <= 0) return 0;
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(millis);
        return calendar.get(Calendar.YEAR);
    }

    /** What MediaStore knows about a file on the phone. */
    static final class Stored {
        long size;
        String name;
        long bucket;
    }

    /** Every file MediaStore indexes, keyed by its content URI as Photos stores it (content://media/<vol>/…/<id>). */
    private static Map<String, Stored> mediaStore(Context context, Set<String> volumes) {
        Map<String, Stored> out = new HashMap<>();
        ContentResolver resolver = context.getContentResolver();
        for (String volume : volumes) {
            for (String kind : new String[]{"images", "video"}) {
                Uri base = Uri.parse("content://media/" + volume + "/" + kind + "/media");
                try (Cursor c = resolver.query(base, new String[]{MediaStore.MediaColumns._ID, MediaStore.MediaColumns.SIZE,
                        MediaStore.MediaColumns.DISPLAY_NAME, "bucket_id"}, null, null, null)) {
                    if (c == null) continue;
                    while (c.moveToNext()) {
                        Stored s = new Stored();
                        s.size = c.getLong(1);
                        s.name = c.getString(2);
                        s.bucket = c.isNull(3) ? 0 : c.getLong(3);
                        String id = c.getString(0);
                        out.put(base + "/" + id, s);
                        out.put("content://media/external/" + kind + "/media/" + id, s);
                    }
                } catch (Throwable t) {
                    LokiLog.note("photos library: mediastore " + volume + "/" + kind + ": " + t);
                }
            }
        }
        return out;
    }

    private static Set<String> volumes(Context context) {
        Set<String> out = new HashSet<>();
        out.add("external");
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                out.addAll(MediaStore.getExternalVolumeNames(context));
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    /** One photo or video in a report. */
    public static final class Item {
        public int account;
        public String dedupKey;
        public String name;
        public String folder;
        public long time;
        public long bytes;
        /** Size of the file on this phone (0 when the item is not on this phone). */
        public long localBytes;
        public boolean video;
        public Uri uri;
        public Bitmap thumb;
        /** Google's id for the cloud copy (remote_media.media_key); null when unknown. */
        public String mediaKey;
        public String mime;

        /**
         * The item through Photos' own media provider - what Photos hands to other apps when you share a backed-up
         * photo. With "REQUIRE_ORIGINAL_BYTES" Photos downloads Google's exact original; "SMALL" is a thumbnail.
         * Format (MediaContentIdentifier): account / type / mediakey:/KEY / size / NONE / mime / random.
         */
        public Uri cloudUri(Context context, String size) {
            if (mediaKey == null) return null;
            String type = mime == null || mime.isEmpty() ? (video ? "video/mp4" : "image/jpeg") : mime;
            return new Uri.Builder().scheme("content").authority(context.getPackageName() + ".contentprovider")
                    .appendPath(Integer.toString(account)).appendPath(video ? "2" : "1")
                    .appendPath("mediakey:/" + mediaKey).appendPath(size).appendPath("NONE").appendPath(type)
                    .appendPath(Integer.toString((int) (Math.random() * Integer.MAX_VALUE))).build();
        }

        String line() {
            return name + " \u00b7 " + folder + " \u00b7 " + day(time) + (bytes > 0 ? " \u00b7 " + size(bytes) : "");
        }
    }

    /** Small thumbnails for the rows that are shown; MediaStore makes them, so it is fast and needs no decoding here. */
    private static final java.util.concurrent.ExecutorService CLOUD_THUMBS = java.util.concurrent.Executors.newFixedThreadPool(2, r -> {
        Thread thread = new Thread(r, "loki-photos-cloud-thumb");
        thread.setDaemon(true);
        return thread;
    });

    /** A thumbnail from Google through Photos' provider; gives up after 8 seconds so a page never waits on it. */
    private static Bitmap cloudThumb(Context context, Item item) {
        java.util.concurrent.Future<Bitmap> job = CLOUD_THUMBS.submit(() -> {
            try (java.io.InputStream in = context.getContentResolver().openInputStream(item.cloudUri(context, "SMALL"))) {
                android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options();
                o.inSampleSize = 2;
                return android.graphics.BitmapFactory.decodeStream(in, null, o);
            }
        });
        try {
            return job.get(8, java.util.concurrent.TimeUnit.SECONDS);
        } catch (Throwable error) {
            job.cancel(true);
            return null;
        }
    }

    public static void thumbs(Context context, List<Item> items, int max) {
        if (Build.VERSION.SDK_INT < 29) return;
        int done = 0;
        for (Item item : items) {
            if (done >= max) break;
            if (item.thumb != null || (item.uri == null && item.mediaKey == null)) continue;
            try {
                if (item.uri != null) {
                    item.thumb = context.getContentResolver().loadThumbnail(item.uri, new Size(144, 144), null);
                } else {
                    item.thumb = cloudThumb(context, item);
                }
            } catch (Throwable ignored) {
            }
            done++;
        }
    }

    // ---- Backup doctor ------------------------------------------------------------------------------------------

    public static final class Group {
        public final String title;
        public final int kind;
        public final String why;
        public final List<Item> items = new ArrayList<>();
        public final Map<String, Integer> folders = new LinkedHashMap<>();
        public int attempts;
        public long nextAttempt;

        Group(String title, int kind, String why) {
            this.title = title;
            this.kind = kind;
            this.why = why;
        }
    }

    public static final class Doctor {
        public int onPhone;
        public int notBackedUp;
        public final int[] byKind = new int[4];
        public final List<Group> groups = new ArrayList<>();
        public int account = -1;
        public String error;
        public long readAt;

        public String report() {
            StringBuilder out = new StringBuilder("Backup doctor \u2014 ").append(new Date(readAt)).append('\n');
            if (error != null) return out.append("Could not read the library: ").append(error).toString();
            out.append(notBackedUp).append(" of ").append(onPhone).append(" items on this phone are not backed up\n")
                    .append("Failed ").append(byKind[FAILED]).append(" \u00b7 Waiting ").append(byKind[WAITING])
                    .append(" \u00b7 Folder off ").append(byKind[FOLDER_OFF]).append(" \u00b7 Other ").append(byKind[OTHER]).append('\n');
            for (Group group : groups) {
                out.append("\n").append(group.title).append(" (").append(group.items.size()).append(")\n");
                for (Item item : group.items) out.append("  ").append(item.line()).append('\n');
            }
            return out.toString().trim();
        }
    }

    public static Doctor doctor(Context context) {
        Doctor result = new Doctor();
        result.readAt = System.currentTimeMillis();
        long now = result.readAt;
        Map<String, Group> groups = new LinkedHashMap<>();
        try {
            Map<String, Stored> stored = mediaStore(context, volumes(context));
            for (Db db : databases(context)) {
                try (SQLiteDatabase sql = open(db.file, false)) {
                    Set<String> local = columns(sql, "local_media");
                    Set<String> status = columns(sql, "backup_item_status");
                    if (!local.contains("dedup_key") || !local.contains("content_uri")) continue;
                    if (result.account < 0) result.account = db.account;
                    boolean hasStatus = status.contains("state") && status.contains("dedup_key");
                    Set<Long> foldersOn = new HashSet<>();
                    if (columns(sql, "backup_folders").contains("bucket_id")) {
                        try (Cursor c = sql.rawQuery("SELECT bucket_id FROM backup_folders", null)) {
                            while (c.moveToNext()) foldersOn.add(c.getLong(0));
                        }
                    }
                    String alive = (local.contains("trash_timestamp") ? " AND (l.trash_timestamp IS NULL OR l.trash_timestamp = 0)" : "")
                            + (local.contains("is_pending") ? " AND (l.is_pending IS NULL OR l.is_pending = 0)" : "");
                    try (Cursor c = sql.rawQuery("SELECT COUNT(DISTINCT l.dedup_key) FROM local_media l WHERE 1" + alive, null)) {
                        if (c.moveToFirst()) result.onPhone += c.getInt(0);
                    }
                    StringBuilder q = new StringBuilder("SELECT l.dedup_key, l.content_uri, l.capture_timestamp, l.type")
                            .append(local.contains("folder_name") ? ", l.folder_name" : ", NULL")
                            .append(local.contains("in_camera_folder") ? ", l.in_camera_folder" : ", 0")
                            .append(local.contains("has_upload_permanently_failed") ? ", l.has_upload_permanently_failed" : ", 0");
                    if (hasStatus) {
                        q.append(", b.state")
                                .append(status.contains("permanent_failure_reason") ? ", b.permanent_failure_reason" : ", 0")
                                .append(status.contains("upload_attempt_count") ? ", b.upload_attempt_count" : ", 0")
                                .append(status.contains("next_attempt_timestamp") ? ", b.next_attempt_timestamp" : ", 0")
                                .append(local.contains("bucket_id") ? ", l.bucket_id" : ", NULL")
                                .append(" FROM local_media l LEFT JOIN backup_item_status b ON b.dedup_key = l.dedup_key")
                                .append(status.contains("in_locked_folder") ? " AND b.in_locked_folder = 0" : "");
                    } else {
                        q.append(", NULL, 0, 0, 0").append(local.contains("bucket_id") ? ", l.bucket_id" : ", NULL")
                                .append(" FROM local_media l");
                    }
                    q.append(" WHERE NOT EXISTS (SELECT 1 FROM remote_media r WHERE r.dedup_key = l.dedup_key)").append(alive)
                            .append(" GROUP BY l.dedup_key ORDER BY l.capture_timestamp DESC");
                    try (Cursor c = sql.rawQuery(q.toString(), null)) {
                        while (c.moveToNext()) {
                            Item item = new Item();
                            item.account = db.account;
                            item.dedupKey = c.getString(0);
                            String uri = c.getString(1);
                            item.uri = uri == null ? null : Uri.parse(uri);
                            item.time = c.getLong(2);
                            String type = c.isNull(3) ? "" : c.getString(3).toLowerCase(Locale.ROOT);
                            item.video = isVideo(type, null);
                            item.folder = c.isNull(4) ? "?" : c.getString(4);
                            Stored s = uri == null ? null : stored.get(uri);
                            item.name = s != null && s.name != null ? s.name : (item.video ? "Video" : "Photo");
                            item.bytes = s == null ? 0 : s.size;
                            boolean camera = c.getInt(5) == 1;
                            // Photos backs up camera roll plus the folders chosen in backup_folders; anything else is a
                            // folder that is off - also when no folder is chosen at all.
                            long bucket = c.isNull(11) ? (s == null ? 0 : s.bucket) : c.getLong(11);
                            boolean folderOff = !camera && !foldersOn.contains(bucket);

                            boolean hasState = !c.isNull(7);
                            int state = hasState ? c.getInt(7) : 0;
                            String key, title, why;
                            int kind;
                            if ((hasState && state == STATE_FAILED) || c.getInt(6) == 1) {
                                int code = c.getInt(8);
                                kind = FAILED;
                                key = "f" + code;
                                title = failure(code);
                                why = failureWhy(code);
                            } else if (folderOff) {
                                kind = FOLDER_OFF;
                                key = "folder";
                                title = "Folder not backed up";
                                why = "You have not chosen these folders for backup (WhatsApp, Screenshots and the like). "
                                        + "Normal, unless you want them backed up.";
                            } else if (hasState && state == STATE_PENDING && c.getInt(9) > 0 && c.getLong(10) > now) {
                                kind = WAITING;
                                key = "retry";
                                title = "Retrying";
                                why = "Photos tries again later. Try now resets the wait.";
                            } else if (hasState && state == STATE_PENDING) {
                                kind = WAITING;
                                key = "queue";
                                title = "Waiting in the upload queue";
                                why = "Uploads when backup runs: Wi-Fi, charging and data settings apply.";
                            } else if (hasState && (state == STATE_FINISHED || state == STATE_PREVIEW_FINISHED)) {
                                // Photos' own upload record says done, and Photos shows the item as backed up; only
                                // its copy of Google's library list has not caught up yet. Counted as backed up.
                                continue;
                            } else {
                                kind = OTHER;
                                key = "notqueued";
                                title = "Not queued yet";
                                why = "In a backed-up folder, but Photos has not queued them: backup is paused, off, or "
                                        + "waiting for Wi-Fi or charging.";
                            }
                            Group group = groups.get(key);
                            if (group == null) {
                                group = new Group(title, kind, why);
                                groups.put(key, group);
                            }
                            if (key.equals("retry")) {
                                group.attempts = Math.max(group.attempts, c.getInt(9));
                                long next = c.getLong(10);
                                if (group.nextAttempt == 0 || next < group.nextAttempt) group.nextAttempt = next;
                            }
                            group.items.add(item);
                            Integer n = group.folders.get(item.folder);
                            group.folders.put(item.folder, n == null ? 1 : n + 1);
                            result.byKind[kind]++;
                            result.notBackedUp++;
                        }
                    }
                }
            }
            result.groups.addAll(groups.values());
            Collections.sort(result.groups, (a, b) -> a.kind != b.kind ? Integer.compare(a.kind, b.kind)
                    : Integer.compare(b.items.size(), a.items.size()));
            for (Group group : result.groups) thumbs(context, group.items, 3);
        } catch (Throwable t) {
            result.error = t.getClass().getSimpleName() + ": " + t.getMessage();
            LokiLog.error(context, "photos backup doctor", t);
        }
        return result;
    }

    /** How many items the last retry handed to Photos' "Back up now". */
    public static volatile int lastHandedOver;

    /**
     * Puts items back in Photos' upload queue, exactly as Photos' own failure reset does, then starts Photos' own
     * "Back up now" for them. Returns how many status rows changed.
     */
    public static int retry(Context context, List<Item> items) {
        Map<Integer, List<String>> byAccount = new HashMap<>();
        for (Item item : items) {
            List<String> keys = byAccount.get(item.account);
            if (keys == null) byAccount.put(item.account, keys = new ArrayList<>());
            keys.add(item.dedupKey);
        }
        int changed = 0;
        for (Db db : databases(context)) {
            List<String> keys = byAccount.get(db.account);
            if (keys == null) continue;
            try (SQLiteDatabase sql = open(db.file, true)) {
                Set<String> status = columns(sql, "backup_item_status");
                Set<String> local = columns(sql, "local_media");
                boolean locked = status.contains("in_locked_folder");
                sql.beginTransaction();
                try {
                    for (String key : keys) {
                        ContentValues values = new ContentValues();
                        if (status.contains("permanent_failure_reason")) values.put("permanent_failure_reason", 0);
                        if (status.contains("logged_upload_started")) values.put("logged_upload_started", 0L);
                        if (status.contains("next_attempt_timestamp")) values.put("next_attempt_timestamp", 0L);
                        if (status.contains("upload_attempt_count")) values.put("upload_attempt_count", 0L);
                        String where = "dedup_key = ?" + (locked ? " AND in_locked_folder = 0" : "");
                        changed += sql.update("backup_item_status", values, where, new String[]{key});
                        ContentValues state = new ContentValues();
                        state.put("state", STATE_PREVIEW_FINISHED);
                        sql.update("backup_item_status", state, where + " AND state IN (" + STATE_FINISHED + ", " + STATE_FAILED + ")",
                                new String[]{key});
                        if (local.contains("has_upload_permanently_failed")) {
                            ContentValues flag = new ContentValues();
                            flag.put("has_upload_permanently_failed", 0);
                            sql.update("local_media", flag, "dedup_key = ? AND has_upload_permanently_failed = 1", new String[]{key});
                        }
                    }
                    sql.setTransactionSuccessful();
                } finally {
                    sql.endTransaction();
                }
            } catch (Throwable t) {
                LokiLog.error(context, "photos backup retry", t);
            }
        }
        LokiLog.debug("photos backup retry: " + changed + " of " + items.size() + " reset");
        // Then Photos' own "Back up now" for them, so the uploader starts at once instead of at its next run.
        lastHandedOver = 0;
        for (Map.Entry<Integer, List<String>> e : byAccount.entrySet()) {
            int n = PhotosInternals.backUpNow(context, e.getKey(), e.getValue());
            if (n > 0) lastHandedOver += n;
        }
        return changed;
    }

    /** One item back to pending, the same reset as {@link #retry}; the caller asks for the upload. */
    static void requeue(Context context, int account, String key) {
        try (SQLiteDatabase sql = open(context.getDatabasePath("gphotos" + account + ".db"), true)) {
            Set<String> status = columns(sql, "backup_item_status");
            ContentValues values = new ContentValues();
            values.put("state", STATE_PENDING);
            for (String column : new String[]{"permanent_failure_reason", "logged_upload_started", "next_attempt_timestamp",
                    "upload_attempt_count"}) {
                if (status.contains(column)) values.put(column, 0L);
            }
            sql.update("backup_item_status", values, "dedup_key = ? AND state = " + STATE_FAILED
                    + (status.contains("in_locked_folder") ? " AND in_locked_folder = 0" : ""), new String[]{key});
            if (columns(sql, "local_media").contains("has_upload_permanently_failed")) {
                ContentValues flag = new ContentValues();
                flag.put("has_upload_permanently_failed", 0);
                sql.update("local_media", flag, "dedup_key = ?", new String[]{key});
            }
        } catch (Throwable error) {
            LokiLog.note("photos: could not reset the upload: " + error);
        }
    }

    /** Photos' own Backup screen (its "Back up now" lives there). */
    public static Intent backupScreen(Context context, int account) {
        return new Intent().setClassName(context, "com.google.android.apps.photos.backup.overview.impl.BackupOverviewActivity")
                .putExtra("account_id", Math.max(account, 0));
    }

    /** Photos' own "Backup device folders" screen. */
    public static Intent folderScreen(Context context) {
        return new Intent().setClassName(context, "com.google.android.apps.photos.backup.settings.FolderBackupSettingsActivity");
    }

    // ---- Storage audit ------------------------------------------------------------------------------------------

    /** Free bytes measured, free bytes estimated, charged bytes, and the counts behind them. */
    public static final class Split {
        public final String name;
        public long free, estimate, charged;
        public int items, freeItems, estimated, unknown, chargedItems;

        Split(String name) {
            this.name = name;
        }

        public long total() {
            return free + estimate + charged;
        }
    }

    public static final class Account {
        public String name;
        public long usage = -1, limit = -1, photos = -1;
    }

    public static final class Audit {
        public final Split all = new Split("Library");
        public final Split thisPhone = new Split("This phone");
        public final Split other = new Split("Other devices");
        public final List<Split> byFolder = new ArrayList<>();
        public final List<Split> byYear = new ArrayList<>();
        public final List<Split> byType = new ArrayList<>();
        public final List<Item> largest = new ArrayList<>();
        public final List<Account> accounts = new ArrayList<>();
        public String error;
        public long readAt;

        public String report() {
            StringBuilder out = new StringBuilder("Storage audit \u2014 ").append(new Date(readAt)).append('\n');
            if (error != null) return out.append("Could not read the library: ").append(error).toString();
            out.append("Library: ").append(approx(all)).append(", ").append(all.items).append(" items\n");
            line(out, all);
            out.append('\n');
            line(out, thisPhone);
            line(out, other);
            for (Account account : accounts) {
                if (account.usage < 0) continue;
                out.append("\nGoogle account ").append(account.name == null ? "" : account.name).append(": ")
                        .append(size(account.usage)).append(account.limit > 0 ? " of " + size(account.limit) : "").append(" used");
                if (account.photos >= 0) out.append(" (Photos ").append(size(account.photos)).append(")");
            }
            out.append("\n\nBy folder\n");
            for (Split s : byFolder) line(out, s);
            out.append("\nBy year\n");
            for (Split s : byYear) line(out, s);
            out.append("\nLargest charged\n");
            for (Item item : largest.subList(0, Math.min(50, largest.size()))) out.append("  ").append(size(item.bytes)).append(" \u00b7 ").append(item.name)
                    .append(" \u00b7 ").append(item.folder).append(" \u00b7 ").append(day(item.time)).append('\n');
            return out.toString().trim();
        }

        private static void line(StringBuilder out, Split s) {
            out.append("  ").append(s.name).append(": ").append(approx(s)).append(" \u2014 free ").append(size(s.free));
            if (s.estimate > 0) out.append(" + \u2248").append(size(s.estimate)).append(" estimated");
            if (s.unknown > 0) out.append(" + ").append(s.unknown).append(" not sized");
            out.append(", charged ").append(size(s.charged)).append(" (").append(s.chargedItems).append(" items)\n");
        }
    }

    public static String approx(Split s) {
        return (s.estimate > 0 ? "\u2248 " : "") + size(s.total());
    }

    private static final class Raw {
        int account;
        String dedup;
        long time;
        long charged;
        boolean video;
        Stored local;
        String folder;
        Uri uri;
        String mediaKey;
        String mime;
        /** The file name Google has for it. */
        String name;
    }

    public static Audit audit(Context context) {
        Audit result = new Audit();
        result.readAt = System.currentTimeMillis();
        try {
            Map<String, Stored> stored = mediaStore(context, volumes(context));
            SharedPreferences prefs = context.getSharedPreferences("accounts", 0);
            List<Raw> raws = new ArrayList<>();
            for (Db db : databases(context)) {
                Account account = new Account();
                account.name = prefs.getString(db.account + ".account_name", null);
                account.usage = longPref(prefs, db.account + QUOTA + "storage_quota_usage");
                account.limit = longPref(prefs, db.account + QUOTA + "storage_quota_limit");
                account.photos = longPref(prefs, db.account + QUOTA + "photos_storage_quota_usage");
                result.accounts.add(account);
                try (SQLiteDatabase sql = open(db.file, false)) {
                    Set<String> remote = columns(sql, "remote_media");
                    Set<String> local = columns(sql, "local_media");
                    if (!remote.contains("dedup_key")) continue;
                    // Where each item lives on this phone, if it does.
                    Map<String, String[]> onPhone = new HashMap<>();
                    if (local.contains("dedup_key") && local.contains("content_uri")) {
                        String alive = local.contains("trash_timestamp") ? " WHERE (trash_timestamp IS NULL OR trash_timestamp = 0)" : "";
                        try (Cursor c = sql.rawQuery("SELECT dedup_key, content_uri, "
                                + (local.contains("folder_name") ? "folder_name" : "NULL") + " FROM local_media" + alive, null)) {
                            while (c.moveToNext()) onPhone.put(c.getString(0), new String[]{c.getString(1), c.getString(2)});
                        }
                    }
                    String where = remote.contains("trash_timestamp") ? " WHERE (trash_timestamp IS NULL OR trash_timestamp = 0)" : "";
                    // One row per photo or video: the same content can appear more than once (copies, shared albums).
                    try (Cursor c = sql.rawQuery("SELECT dedup_key, MAX(capture_timestamp), MAX(COALESCE("
                            + (remote.contains("quota_charged_bytes") ? "quota_charged_bytes" : "0") + ", 0)), MAX("
                            + (remote.contains("mime_type") ? "mime_type" : "''") + "), MAX("
                            + (remote.contains("media_key") ? "media_key" : "NULL") + "), MAX("
                            + (remote.contains("type") ? "type" : "NULL") + "), MAX("
                            + (remote.contains("filename") ? "filename" : "NULL") + ") FROM remote_media" + where
                            + " GROUP BY dedup_key", null)) {
                        while (c.moveToNext()) {
                            Raw raw = new Raw();
                            raw.account = db.account;
                            raw.dedup = c.getString(0);
                            raw.time = c.getLong(1);
                            raw.charged = Math.max(0, c.getLong(2));
                            String mime = c.isNull(3) ? "" : c.getString(3);
                            raw.video = isVideo(c.isNull(5) ? null : c.getString(5), mime);
                            raw.mime = mime;
                            raw.name = c.isNull(6) ? null : c.getString(6);
                            raw.mediaKey = c.isNull(4) ? null : c.getString(4);
                            String[] here = onPhone.get(raw.dedup);
                            if (here != null) {
                                raw.local = here[0] == null ? null : stored.get(here[0]);
                                raw.folder = here[1];
                                raw.uri = here[0] == null ? null : Uri.parse(here[0]);
                            }
                            raws.add(raw);
                        }
                    }
                }
            }

            // Averages of measured free items, for the estimate: by type and year, then by type.
            Map<String, long[]> avg = new HashMap<>();
            for (Raw raw : raws) {
                if (raw.charged > 0 || raw.local == null || raw.local.size <= 0) continue;
                add(avg, (raw.video ? "v" : "p") + year(raw.time), raw.local.size);
                add(avg, raw.video ? "v" : "p", raw.local.size);
            }

            Map<String, Split> folders = new HashMap<>();
            Map<Integer, Split> years = new HashMap<>();
            Split photos = new Split("Photos"), videos = new Split("Videos");
            List<Item> charged = new ArrayList<>();
            for (Raw raw : raws) {
                boolean here = raw.local != null;
                long bytes = 0;
                int mode;  // 0 charged, 1 measured, 2 estimated, 3 unknown
                if (raw.charged > 0) {
                    mode = 0;
                    bytes = raw.charged;
                } else if (here && raw.local.size > 0) {
                    mode = 1;
                    bytes = raw.local.size;
                } else {
                    long[] a = avg.get((raw.video ? "v" : "p") + year(raw.time));
                    if (a == null || a[1] < 5) a = avg.get(raw.video ? "v" : "p");
                    if (a != null && a[1] > 0) {
                        mode = 2;
                        bytes = a[0] / a[1];
                    } else {
                        mode = 3;
                    }
                }
                String folder = here ? (raw.folder == null ? "Other folders" : raw.folder) : "Other devices";
                Split f = folders.get(folder);
                if (f == null) folders.put(folder, f = new Split(folder));
                int y = year(raw.time);
                Split ys = years.get(y);
                if (ys == null) years.put(y, ys = new Split(y == 0 ? "Unknown year" : String.valueOf(y)));
                for (Split s : new Split[]{result.all, here ? result.thisPhone : result.other, f, ys, raw.video ? videos : photos}) {
                    count(s, mode, bytes);
                }
                if (mode == 0) {
                    Item item = new Item();
                    item.account = raw.account;
                    item.dedupKey = raw.dedup;
                    item.localBytes = here && raw.local.size > 0 ? raw.local.size : 0;
                    item.bytes = raw.charged;
                    item.time = raw.time;
                    item.video = raw.video;
                    item.folder = folder;
                    item.uri = here ? raw.uri : null;
                    item.mediaKey = raw.mediaKey;
                    item.mime = raw.mime;
                    item.name = here && raw.local.name != null ? raw.local.name
                            : raw.name != null && raw.name.lastIndexOf('.') > 0 ? raw.name
                            : (raw.video ? "VID_" : "IMG_") + new java.text.SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT)
                            .format(new java.util.Date(raw.time)) + extension(raw.mime, raw.video);
                    charged.add(item);
                }
            }
            result.byFolder.addAll(folders.values());
            Collections.sort(result.byFolder, (a, b) -> Long.compare(b.total(), a.total()));
            result.byYear.addAll(years.values());
            Collections.sort(result.byYear, (a, b) -> b.name.compareTo(a.name));
            result.byType.add(photos);
            result.byType.add(videos);
            Collections.sort(charged, (a, b) -> Long.compare(b.bytes, a.bytes));
            result.largest.addAll(charged);
        } catch (Throwable t) {
            result.error = t.getClass().getSimpleName() + ": " + t.getMessage();
            LokiLog.error(context, "photos storage audit", t);
        }
        return result;
    }

    /**
     * Photos stores a media type as its number (1 image, 2 video, 3 photosphere, 4 animation) or, in older rows, its
     * name; mime_type is often empty, so it only decides when the type does not.
     */
    static boolean isVideo(String type, String mime) {
        if (type != null) {
            String v = type.trim().toLowerCase(Locale.ROOT);
            if (v.equals("2") || v.contains("video")) return true;
            if (!v.isEmpty() && !v.equals("0") && !v.equals("unknown")) return false;
        }
        return mime != null && mime.toLowerCase(Locale.ROOT).startsWith("video");
    }

    static String extension(String mime, boolean video) {
        if (mime == null) return video ? ".mp4" : ".jpg";
        switch (mime.toLowerCase(Locale.ROOT)) {
            case "image/heic": case "image/heif": return ".heic";
            case "image/png": return ".png";
            case "image/webp": return ".webp";
            case "image/gif": return ".gif";
            case "video/quicktime": return ".mov";
            case "video/x-matroska": return ".mkv";
            case "video/webm": return ".webm";
            default: return video ? ".mp4" : ".jpg";
        }
    }

    private static void count(Split s, int mode, long bytes) {
        s.items++;
        if (mode == 0) {
            s.charged += bytes;
            s.chargedItems++;
        } else if (mode == 1) {
            s.free += bytes;
            s.freeItems++;
        } else if (mode == 2) {
            s.estimate += bytes;
            s.estimated++;
            s.freeItems++;
        } else {
            s.unknown++;
            s.freeItems++;
        }
    }

    private static void add(Map<String, long[]> map, String key, long bytes) {
        long[] a = map.get(key);
        if (a == null) map.put(key, a = new long[2]);
        a[0] += bytes;
        a[1]++;
    }

    private static long longPref(SharedPreferences prefs, String key) {
        try {
            return prefs.getLong(key, -1);
        } catch (ClassCastException e) {
            try {
                return Long.parseLong(String.valueOf(prefs.getAll().get(key)));
            } catch (Throwable ignored) {
                return -1;
            }
        }
    }
}
