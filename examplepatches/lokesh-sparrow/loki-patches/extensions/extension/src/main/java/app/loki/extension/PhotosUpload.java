/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import java.io.File;
import java.util.Set;

/** What Photos itself has on record about one upload, read from its own database (never written here). */
final class PhotosUpload {
    static final int NONE = 0, FINISHED = 1, PENDING = 2, FAILED = 3, PREVIEW_FINISHED = 4;

    /** backup_item_status.state, or NONE when Photos has no record of the item. */
    int state;
    /** backup_item_status.permanent_failure_reason. */
    int reason;
    /** When Photos tries again by itself, 0 when now. */
    long next;
    /** Photos still holds a request for it: it is in the queue and not lost. */
    boolean requested;

    private PhotosUpload() {
    }

    /** Null when the database could not be read: that says nothing about the upload. */
    static PhotosUpload read(Context context, int account, String key) {
        File file = context.getDatabasePath("gphotos" + account + ".db");
        PhotosUpload out = new PhotosUpload();
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING)) {
            Set<String> status = PhotosLibrary.columns(db, "backup_item_status");
            if (status.contains("state")) {
                try (Cursor c = db.rawQuery("SELECT state, "
                        + (status.contains("permanent_failure_reason") ? "permanent_failure_reason" : "0") + ", "
                        + (status.contains("next_attempt_timestamp") ? "next_attempt_timestamp" : "0")
                        + " FROM backup_item_status WHERE dedup_key = ?"
                        + (status.contains("in_locked_folder") ? " AND in_locked_folder = 0" : ""), new String[]{key})) {
                    if (c.moveToFirst()) {
                        out.state = c.getInt(0);
                        out.reason = c.getInt(1);
                        out.next = c.getLong(2);
                    }
                }
            }
            Set<String> requests = PhotosLibrary.columns(db, "upload_requests");
            if (requests.contains("dedup_key")) {
                try (Cursor c = db.rawQuery("SELECT 1 FROM upload_requests WHERE dedup_key = ?"
                        + (requests.contains("cancellation_type") ? " AND cancellation_type = 0" : "") + " LIMIT 1",
                        new String[]{key})) {
                    out.requested = c.moveToFirst();
                }
            }
            return out;
        } catch (Throwable error) {
            return null;
        }
    }

    static boolean online(Context context) {
        try {
            ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
            Network network = manager.getActiveNetwork();
            NetworkCapabilities can = network == null ? null : manager.getNetworkCapabilities(network);
            return can != null && can.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        } catch (Throwable error) {
            return true; // unknown: never blame the connection on a guess
        }
    }

    static boolean metered(Context context) {
        try {
            return context.getSystemService(ConnectivityManager.class).isActiveNetworkMetered();
        } catch (Throwable error) {
            return false;
        }
    }
}
