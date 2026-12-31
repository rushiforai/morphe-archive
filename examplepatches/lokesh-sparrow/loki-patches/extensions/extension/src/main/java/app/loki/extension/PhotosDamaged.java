/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Finds videos that "Make them free" replaced with Google's small streaming copy (v3.12.2 and earlier): a video in the
 * library whose bigger original, with the same moment and length, is in Trash. Only reads; {@link #restore} takes the
 * originals out of Trash and deletes nothing.
 */
public final class PhotosDamaged {
    private PhotosDamaged() {
    }

    public static final class Video {
        public int account;
        /** The original's key in Trash, or null when only the small copy is left. */
        public String originalKey;
        public String name;
        public long takenAt;
        public int width, height;
        public long bytes;
        public int originalWidth, originalHeight;
        public long originalBytes;
    }

    public static final class Result {
        /** Small copy in the library, original still in Trash. */
        public final List<Video> restorable = new ArrayList<>();
        /** Small videos uploaded since the move feature appeared, with no original in Trash: to be looked at. */
        public final List<Video> small = new ArrayList<>();
        public int checked;
        /** Small copies whose original is back in the library. */
        public int restored;
        public String error;
    }

    /** Move to free storage first shipped on 15 December 2026; nothing uploaded before that can be its copy. */
    private static final long FEATURE_FIRST_SHIPPED = 1_797_292_800_000L;

    private static final String VIDEOS = "SELECT dedup_key, filename, capture_timestamp, width, height, size_bytes, "
            + "duration, server_creation_timestamp, COALESCE(trash_timestamp, 0) FROM remote_media "
            + "WHERE duration > 0 AND width > 0 AND height > 0";

    public static Result read(Context context) {
        Result out = new Result();
        try {
            for (int account = 0; account < 8; account++) {
                File file = context.getDatabasePath("gphotos" + account + ".db");
                if (!file.exists()) continue;
                try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                        SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING)) {
                    scan(db, account, out);
                }
            }
            Collections.sort(out.restorable, (x, y) -> Long.compare(y.takenAt, x.takenAt));
            Collections.sort(out.small, (x, y) -> Long.compare(y.takenAt, x.takenAt));
        } catch (Throwable error) {
            out.error = PhotosInternals.root(error);
            LokiLog.note("photos damaged: " + out.error);
        }
        return out;
    }

    private static final class Row {
        String key, name;
        long takenAt, bytes, duration, uploaded;
        int width, height;
    }

    private static void scan(SQLiteDatabase db, int account, Result out) {
        List<Row> live = new ArrayList<>();
        List<Row> trashed = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        try (Cursor c = db.rawQuery(VIDEOS, null)) {
            while (c.moveToNext()) {
                Row r = new Row();
                r.key = c.getString(0);
                r.name = c.getString(1);
                r.takenAt = c.getLong(2);
                r.width = c.getInt(3);
                r.height = c.getInt(4);
                r.bytes = c.getLong(5);
                r.duration = c.getLong(6);
                r.uploaded = c.getLong(7);
                boolean inTrash = c.getLong(8) > 0;
                if (r.key == null || !seen.add(r.key + inTrash)) continue; // the same item again, inside an album
                (inTrash ? trashed : live).add(r);
            }
        }
        out.checked += live.size();
        for (Row copy : live) {
            if (hasBiggerTwin(live, copy)) {
                out.restored++; // a full copy is in the library already: only the small one is left over
                continue;
            }
            Row original = null;
            for (Row t : trashed) {
                // By moment or by name: up to 3.12.1 a copy could be dated the day it was made.
                if (Math.abs(t.duration - copy.duration) > 1_500L) continue;
                if (Math.abs(t.takenAt - copy.takenAt) > 2_000L && !sameName(t.name, copy.name)) continue;
                if (pixels(t) <= pixels(copy) && t.bytes <= copy.bytes * 2) continue;
                if (original == null || t.bytes > original.bytes) original = t;
            }
            boolean smallPicture = Math.min(copy.width, copy.height) <= 480;
            if (original == null && !(smallPicture && copy.uploaded >= FEATURE_FIRST_SHIPPED && !fromChat(copy.name))) {
                continue;
            }
            Video v = new Video();
            v.account = account;
            v.name = copy.name;
            v.takenAt = copy.takenAt;
            v.width = copy.width;
            v.height = copy.height;
            v.bytes = copy.bytes;
            if (original == null) {
                out.small.add(v);
            } else {
                v.originalKey = original.key;
                v.originalWidth = original.width;
                v.originalHeight = original.height;
                v.originalBytes = original.bytes;
                out.restorable.add(v);
            }
        }
    }

    private static boolean sameName(String one, String other) {
        return one != null && !one.isEmpty() && one.equalsIgnoreCase(other);
    }

    private static boolean hasBiggerTwin(List<Row> live, Row copy) {
        for (Row other : live) {
            if (other != copy && (Math.abs(other.takenAt - copy.takenAt) <= 2_000L || sameName(other.name, copy.name))
                    && Math.abs(other.duration - copy.duration) <= 1_500L && pixels(other) > pixels(copy)) return true;
        }
        return false;
    }

    private static long pixels(Row r) {
        return (long) r.width * r.height;
    }

    /** WhatsApp's videos are small to begin with. */
    private static boolean fromChat(String name) {
        return name != null && name.startsWith("VID-") && name.contains("-WA");
    }

    /** Takes the originals out of Trash. The small copies stay, for the user to delete. Returns how many came back. */
    public static int restore(Context context, List<Video> videos) {
        int done = 0;
        for (int account = 0; account < 8; account++) {
            List<String> keys = new ArrayList<>();
            for (Video v : videos) if (v.account == account && v.originalKey != null) keys.add(v.originalKey);
            if (!keys.isEmpty()) done += PhotosInternals.restoreFromTrash(context, account, keys);
        }
        return done;
    }
}
