package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.patches.backup.DcimFlagPlanner;

/**
 * Applies the "Decouple DCIM folders" switch to items Photos has already indexed. Photos only
 * recomputes the camera-folder flag of a folder when that folder is rescanned (for example when
 * its backup setting is toggled), so without this the switch appeared to do nothing until then.
 * Runs only when the user flips the switch; never on its own.
 */
public final class DcimFlagResync {
    private DcimFlagResync() {}

    private static final int CHUNK = 400;

    /** Returns the number of items whose flag was changed, or -1 if the library could not be opened. */
    public static int run(Context ctx, boolean decoupled) {
        if (ctx == null) return -1;
        Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        int changed = 0;
        boolean opened = false;
        List<StorageScanner.AccountInfo> accounts;
        try { accounts = StorageScanner.getAvailableAccounts(app); } catch (Throwable t) { return -1; }
        if (accounts == null) return -1;
        for (StorageScanner.AccountInfo acc : accounts) {
            SQLiteDatabase db = null;
            try {
                db = StorageScanner.openAccountDb(app, acc.accountId, true);
                if (db == null || !StorageScanner.hasTable(db, "local_media")
                        || !StorageScanner.hasColumn(db, "local_media", "in_camera_folder")
                        || !StorageScanner.hasColumn(db, "local_media", "filepath")) continue;
                opened = true;
                List<Long> ids = new ArrayList<>();
                try (Cursor c = db.rawQuery("SELECT rowid, filepath, in_camera_folder FROM local_media"
                        + " WHERE in_camera_folder = ? AND filepath LIKE '%/dcim/%'",
                        new String[]{decoupled ? "1" : "0"})) {
                    while (c != null && c.moveToNext()) {
                        if (DcimFlagPlanner.needsChange(c.getString(1), c.getInt(2), decoupled)) ids.add(c.getLong(0));
                    }
                }
                if (ids.isEmpty()) continue;
                db.beginTransaction();
                try {
                    for (int i = 0; i < ids.size(); i += CHUNK) {
                        StringBuilder sb = new StringBuilder("UPDATE local_media SET in_camera_folder = ")
                                .append(decoupled ? 0 : 1).append(" WHERE rowid IN (");
                        int end = Math.min(ids.size(), i + CHUNK);
                        for (int j = i; j < end; j++) { if (j > i) sb.append(','); sb.append(ids.get(j).longValue()); }
                        db.execSQL(sb.append(')').toString());
                    }
                    if (StorageScanner.hasTable(db, "media") && StorageScanner.hasColumn(db, "media", "in_camera_folder")
                            && StorageScanner.hasColumn(db, "media", "has_local")) {
                        db.execSQL("UPDATE media SET in_camera_folder = (SELECT l.in_camera_folder FROM local_media l WHERE l.dedup_key = media.dedup_key)"
                                + " WHERE has_local = 1 AND dedup_key IN (SELECT dedup_key FROM local_media)"
                                + " AND in_camera_folder != (SELECT l.in_camera_folder FROM local_media l WHERE l.dedup_key = media.dedup_key)");
                    }
                    db.setTransactionSuccessful();
                    changed += ids.size();
                } finally { db.endTransaction(); }
                try { ToolkitCloudOps.notifyUiChanges(app, acc.accountId); } catch (Throwable ignored) {}
            } catch (Throwable ignored) {
            } finally { if (db != null) try { db.close(); } catch (Throwable ignored) {} }
        }
        return opened ? changed : -1;
    }
}
