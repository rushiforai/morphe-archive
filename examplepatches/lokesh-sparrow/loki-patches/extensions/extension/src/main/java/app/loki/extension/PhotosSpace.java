/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.File;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** What takes space on this phone: the photo and video files by size, and files that are the same byte for byte. */
public final class PhotosSpace {
    private static final int LARGEST = 200;

    /** One read of the phone. Nothing here changes a file. */
    public static final class Result {
        public final List<PhotosLibrary.Item> largest = new ArrayList<>();
        /** Each list is one file's content, found more than once; the first is the one to keep. */
        public final List<List<PhotosLibrary.Item>> duplicates = new ArrayList<>();
        /** Keys ({@link PhotosLibrary.Item#dedupKey}, here the file's address) of files Google Photos has a copy of. */
        public final Set<String> backedUp = new HashSet<>();
        public long duplicateBytes;
        public String error;
    }

    private PhotosSpace() {
    }

    public static Result read(Context context) {
        Result out = new Result();
        try {
            List<PhotosLibrary.Item> files = files(context);
            Set<String> backed = backedUpIds(context);
            for (PhotosLibrary.Item item : files) {
                if (backed.contains(item.uri.getLastPathSegment())) out.backedUp.add(item.dedupKey);
            }
            Collections.sort(files, (x, y) -> Long.compare(y.bytes, x.bytes));
            out.largest.addAll(files.subList(0, Math.min(LARGEST, files.size())));
            duplicates(context, files, out);
        } catch (Throwable error) {
            out.error = PhotosInternals.root(error);
            LokiLog.note("photos space: " + out.error);
        }
        return out;
    }

    private static List<PhotosLibrary.Item> files(Context context) {
        List<PhotosLibrary.Item> out = new ArrayList<>();
        for (boolean video : new boolean[]{false, true}) {
            Uri base = video ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            String[] columns = {MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME,
                    MediaStore.MediaColumns.RELATIVE_PATH, MediaStore.MediaColumns.SIZE, MediaStore.MediaColumns.DATE_MODIFIED};
            // Android leaves trashed and unfinished files out of this query by itself.
            try (Cursor c = context.getContentResolver().query(base, columns, null, null, null)) {
                while (c != null && c.moveToNext()) {
                    PhotosLibrary.Item item = new PhotosLibrary.Item();
                    item.uri = ContentUris.withAppendedId(base, c.getLong(0));
                    item.dedupKey = item.uri.toString();
                    item.name = c.getString(1);
                    item.folder = c.getString(2);
                    item.bytes = c.getLong(3);
                    item.localBytes = item.bytes;
                    item.time = c.getLong(4) * 1000L;
                    item.video = video;
                    if (item.bytes > 0) out.add(item);
                }
            }
        }
        return out;
    }

    /** MediaStore ids of the files Photos says are on the phone and also in Google Photos (not in Trash). */
    private static Set<String> backedUpIds(Context context) {
        Set<String> out = new HashSet<>();
        for (int account = 0; account < 8; account++) {
            File file = context.getDatabasePath("gphotos" + account + ".db");
            if (!file.exists()) continue;
            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                    SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING);
                 Cursor c = db.rawQuery("SELECT content_uri FROM local_media WHERE dedup_key IN (SELECT dedup_key FROM "
                         + "remote_media WHERE COALESCE(trash_timestamp, 0) = 0 "
                         // Someone else's copy in a shared album is not the user's backup.
                         + "AND COALESCE(collection_id, '') NOT IN (SELECT media_key FROM envelopes "
                         + "WHERE media_key IS NOT NULL))", null)) {
                while (c.moveToNext()) {
                    if (!c.isNull(0)) out.add(Uri.parse(c.getString(0)).getLastPathSegment());
                }
            } catch (Throwable error) {
                LokiLog.note("photos space: could not read account " + account + ": " + error);
            }
        }
        return out;
    }

    /** Only files of exactly the same size can be the same file, so only those are read. */
    private static void duplicates(Context context, List<PhotosLibrary.Item> bySize, Result out) {
        Map<Long, List<PhotosLibrary.Item>> sizes = new HashMap<>();
        for (PhotosLibrary.Item item : bySize) {
            List<PhotosLibrary.Item> same = sizes.get(item.bytes);
            if (same == null) sizes.put(item.bytes, same = new ArrayList<>());
            same.add(item);
        }
        for (List<PhotosLibrary.Item> same : sizes.values()) {
            if (same.size() < 2) continue;
            Map<String, List<PhotosLibrary.Item>> contents = new HashMap<>();
            for (PhotosLibrary.Item item : same) {
                String hash = hash(context, item.uri);
                if (hash == null) continue;
                List<PhotosLibrary.Item> copies = contents.get(hash);
                if (copies == null) contents.put(hash, copies = new ArrayList<>());
                copies.add(item);
            }
            for (List<PhotosLibrary.Item> copies : contents.values()) {
                if (copies.size() < 2) continue;
                // Keep the camera folder's file, else the oldest.
                Collections.sort(copies, (x, y) -> camera(x) != camera(y) ? (camera(x) ? -1 : 1) : Long.compare(x.time, y.time));
                out.duplicates.add(copies);
                out.duplicateBytes += copies.get(0).bytes * (copies.size() - 1);
            }
        }
        Collections.sort(out.duplicates, (x, y) -> Long.compare(y.get(0).bytes * (y.size() - 1), x.get(0).bytes * (x.size() - 1)));
    }

    private static boolean camera(PhotosLibrary.Item item) {
        return item.folder != null && item.folder.startsWith("DCIM/Camera");
    }

    private static String hash(Context context, Uri uri) {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] block = new byte[1 << 16];
            for (int n = in.read(block); n > 0; n = in.read(block)) digest.update(block, 0, n);
            return new java.math.BigInteger(1, digest.digest()).toString(16);
        } catch (Throwable error) {
            return null; // unreadable: never offered for removal
        }
    }
}
