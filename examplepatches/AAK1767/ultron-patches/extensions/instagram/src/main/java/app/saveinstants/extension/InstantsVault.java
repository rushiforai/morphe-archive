/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Moved into the standalone Save Instants patch with its logic unchanged.
 */
package app.saveinstants.extension;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


/** Stores received Instant media captured while the Instagram item is constructed. */
public final class InstantsVault {
    private InstantsVault() {}

    private static volatile String lastCapturedBasePk;

    static String basePk(String id) {
        if (id == null) return "";
        int idx = id.indexOf('_');
        return idx > 0 ? id.substring(0, idx) : id;
    }

    static String cleanUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        int q = url.indexOf('?');
        return q > 0 ? url.substring(0, q) : url;
    }

    // The capture patch makes this true when it installs the constructor hook.
    static boolean captureAvailable() { return false; }

    /** Called by the Save Instants patch with the item's Media object. */
    public static void noteMedia(Object media) {
        if (media == null) return;
        try {
            if (!Utils.settingsReady() || !Settings.SAVE_INSTANTS.get()) return;

            Snapshot item = snapshot(media);
            Context context = Utils.getContext();
            if (item == null || context == null) return;

            String base = basePk(item.id);
            if (base.equals(lastCapturedBasePk) && (item.username == null || item.username.trim().isEmpty())) return;
            if (!allowsSender(item.username, Settings.SAVE_INSTANTS_ALLOWLIST.get())) return;

            Utils.runOnBackgroundThread(() -> {
                try {
                    Item saved = Database.get(context).capture(item);
                    lastCapturedBasePk = base;
                    if (Settings.KEEP_INSTANTS_OFFLINE.get()) VaultMedia.autoKeep(context, saved);
                } catch (RuntimeException failure) {
                    Logger.printException(() -> "Save Instants: could not write the vault", failure);
                }
            });
        } catch (Throwable failure) {
            Logger.printException(() -> "Save Instants: could not capture an Instant", failure);
        }
    }

    private static boolean allowsSender(String username, String allowlist) {
        if (allowlist == null || allowlist.trim().isEmpty()) return true;
        if (username == null || username.trim().isEmpty()) return false;
        for (String entry : allowlist.split(",")) {
            if (entry.trim().equalsIgnoreCase(username.trim())) return true;
        }
        return false;
    }

    /**
     * What an Instant's Media says about it: its id, who sent it, when, and the address of its video
     * or of its largest picture. Shared by capture and the viewer's download button.
     */
    static final class Snapshot {
        final String id;
        final String username;
        final String imageUrl;
        final String videoUrl;
        final Long takenAtMs;

        Snapshot(String id, String username, String imageUrl, String videoUrl, Long takenAtMs) {
            this.id = id;
            this.username = username;
            this.imageUrl = imageUrl;
            this.videoUrl = videoUrl;
            this.takenAtMs = takenAtMs;
        }
    }

    /** The {@link Snapshot} of [media], or null when it has no id or no address to fetch. Never throws. */
    static Snapshot snapshot(Object media) {
        if (media == null) return null;
        try {
            String id = InstagramMedia.mediaId(media);
            if (id == null || id.isEmpty()) return null;
            Object owner = InstagramMedia.owner(media);
            String username = owner == null ? null : InstagramMedia.username(owner);
            Long takenAt = InstagramMedia.takenAt(media);

            String videoUrl = null;
            List<?> videoVersions = InstagramMedia.videoVersions(media);
            if (videoVersions != null) {
                for (Object version : videoVersions) {
                    String url = InstagramMedia.versionUrl(version);
                    if (url != null && !url.isEmpty()) {
                        videoUrl = url;
                        break;
                    }
                }
            }

            String imageUrl = null;
            Object imageVersions = InstagramMedia.imageVersions(media);
            if (imageVersions != null) {
                List<?> candidates = InstagramMedia.imageCandidates(imageVersions);
                if (candidates != null) {
                    Object largest = null;
                    int largestSize = -1;
                    for (Object candidate : candidates) {
                        int size = InstagramMedia.candidateWidth(candidate) * InstagramMedia.candidateHeight(candidate);
                        if (size > largestSize) {
                            largestSize = size;
                            largest = candidate;
                        }
                    }
                    if (largest != null) imageUrl = InstagramMedia.candidateUrl(largest);
                }
            }
            if (videoUrl == null && imageUrl == null) return null;
            return new Snapshot(id, username, imageUrl, videoUrl, takenAt == null ? null : takenAt * 1000L);
        } catch (Throwable failure) {
            Logger.printException(() -> "Save Instants: could not read an Instant's media", failure);
            return null;
        }
    }
    static class Item {
        final String mediaId;
        final String username;
        final String imageUrl;
        final String videoUrl;
        final boolean isVideo;
        final Long takenAtMs;
        final long capturedAtMs;
        final boolean favorite;
        final String offlineName;
        final long offlineBytes;

        Item(String mediaId, String username, String imageUrl, String videoUrl, boolean isVideo,
                Long takenAtMs, long capturedAtMs, boolean favorite, String offlineName, long offlineBytes) {
            this.mediaId = mediaId;
            this.username = username == null ? "" : username;
            this.imageUrl = imageUrl;
            this.videoUrl = videoUrl;
            this.isVideo = isVideo;
            this.takenAtMs = takenAtMs;
            this.capturedAtMs = capturedAtMs;
            this.favorite = favorite;
            this.offlineName = offlineName;
            this.offlineBytes = offlineBytes;
        }

        String mediaUrl() {
            return isVideo ? videoUrl : imageUrl;
        }
    }

    static final class Database extends SQLiteOpenHelper {
        private static final String TABLE = "instants";
        private static final String[] COLUMNS = {"media_id", "username", "image_url", "video_url",
                "is_video", "taken_at_ms", "captured_at_ms", "favorite", "offline_name", "offline_bytes"};
        private static Database instance;

        private final Context context;

        static synchronized Database get(Context context) {
            if (instance == null) instance = new Database(context.getApplicationContext());
            return instance;
        }

        private Database(Context context) {
            super(context, "hushgram_instants.db", null, 2);
            this.context = context;
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE instants (" +
                    "media_id TEXT PRIMARY KEY," +
                    "username TEXT," +
                    "image_url TEXT," +
                    "video_url TEXT," +
                    "is_video INTEGER," +
                    "taken_at_ms INTEGER," +
                    "captured_at_ms INTEGER," +
                    "favorite INTEGER NOT NULL DEFAULT 0," +
                    "offline_name TEXT," +
                    "offline_bytes INTEGER NOT NULL DEFAULT 0)");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            if (oldVersion < 2) {
                db.execSQL("ALTER TABLE instants ADD COLUMN favorite INTEGER NOT NULL DEFAULT 0");
                db.execSQL("ALTER TABLE instants ADD COLUMN offline_name TEXT");
                db.execSQL("ALTER TABLE instants ADD COLUMN offline_bytes INTEGER NOT NULL DEFAULT 0");
            }
        }

        private static Item itemAt(Cursor row) {
            return new Item(row.getString(0), row.getString(1), row.getString(2), row.getString(3),
                    row.getInt(4) != 0, row.isNull(5) ? null : row.getLong(5), row.getLong(6),
                    row.getInt(7) != 0, row.getString(8), row.getLong(9));
        }

        private static List<Item> items(SQLiteDatabase db, String where, String[] args, String order) {
            List<Item> items = new ArrayList<>();
            try (Cursor rows = db.query(TABLE, COLUMNS, where, args, null, null, order)) {
                while (rows.moveToNext()) items.add(itemAt(rows));
            }
            return items;
        }

        Item item(String id) {
            List<Item> found = items(getReadableDatabase(), "media_id=?", new String[]{id}, null);
            return found.isEmpty() ? null : found.get(0);
        }

        private static int preference(Item item) {
            return (item.offlineName != null ? 4 : 0) + (item.favorite ? 2 : 0)
                    + (item.username.isEmpty() ? 0 : 1);
        }

        List<Item> allItems() {
            Map<String, Item> unique = new LinkedHashMap<>();
            for (Item item : items(getReadableDatabase(), null, null, "captured_at_ms DESC")) {
                String key = basePk(item.mediaId);
                Item previous = unique.get(key);
                if (previous == null || preference(item) > preference(previous)) unique.put(key, item);
            }
            return new ArrayList<>(unique.values());
        }

        synchronized Item capture(Snapshot captured) {
            SQLiteDatabase db = getWritableDatabase();
            String base = basePk(captured.id);
            String image = cleanUrl(captured.imageUrl);
            String video = cleanUrl(captured.videoUrl);
            Item previous = null;
            for (Item item : items(db, null, null, null)) {
                if (base.equals(basePk(item.mediaId))
                        || (image != null && image.equals(cleanUrl(item.imageUrl)))
                        || (video != null && video.equals(cleanUrl(item.videoUrl)))) {
                    if (previous == null || preference(item) > preference(previous)) previous = item;
                }
            }
            boolean isVideo = captured.videoUrl != null;
            if (previous == null) {
                ContentValues values = new ContentValues();
                values.put("media_id", captured.id);
                values.put("username", captured.username);
                values.put("image_url", captured.imageUrl);
                values.put("video_url", captured.videoUrl);
                values.put("is_video", isVideo);
                values.put("taken_at_ms", captured.takenAtMs);
                values.put("captured_at_ms", System.currentTimeMillis());
                db.insertOrThrow(TABLE, null, values);
                return item(captured.id);
            }
            ContentValues values = new ContentValues();
            if (previous.username.isEmpty() && captured.username != null) values.put("username", captured.username);
            if (captured.imageUrl != null) values.put("image_url", captured.imageUrl);
            if (captured.videoUrl != null) values.put("video_url", captured.videoUrl);
            if (captured.takenAtMs != null) values.put("taken_at_ms", captured.takenAtMs);
            boolean upgradesToVideo = isVideo && !previous.isVideo;
            if (upgradesToVideo) values.put("is_video", true);
            if (values.size() != 0) db.update(TABLE, values, "media_id=?", new String[]{previous.mediaId});
            return item(previous.mediaId);
        }

        long offlineBytes() {
            try (Cursor result = getReadableDatabase().rawQuery("SELECT SUM(offline_bytes) FROM instants", null)) {
                return result.moveToFirst() ? result.getLong(0) : 0L;
            }
        }

        /** Installs a complete file only if the Instant still exists and space is available. */
        synchronized void installOffline(Item requested, File staged, long limit) throws IOException {
            SQLiteDatabase db = getWritableDatabase();
            File promoted = null;
            String replaced = null;
            try {
                db.beginTransaction();
                try {
                    Item current = item(requested.mediaId);
                    if (current == null || requested.isVideo != current.isVideo) {
                        throw new IOException("The Instant was removed or changed");
                    }
                    if (VaultMedia.hasCompleteCopy(context, current)) return;
                    if (offlineBytes() - current.offlineBytes + staged.length() > limit) throw new VaultMedia.StorageFull();

                    promoted = VaultMedia.promote(context, staged);
                    ContentValues values = new ContentValues();
                    values.put("offline_name", promoted.getName());
                    values.put("offline_bytes", promoted.length());
                    db.update(TABLE, values, "media_id=?", new String[]{current.mediaId});
                    replaced = current.offlineName;
                    db.setTransactionSuccessful();
                } finally {
                    db.endTransaction();
                }
            } catch (IOException | RuntimeException failure) {
                VaultMedia.discard(promoted);
                throw failure;
            }
            VaultMedia.discard(context, replaced);
        }

        synchronized void favorite(List<Item> selected, boolean favorite) {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("favorite", favorite);
            db.beginTransaction();
            try {
                for (Item item : selected) db.update(TABLE, values, "media_id=?", new String[]{item.mediaId});
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        }

        synchronized int delete(List<Item> selected) {
            Set<String> keys = new HashSet<>();
            for (Item item : selected) keys.add(basePk(item.mediaId));
            List<Item> removed = new ArrayList<>();
            for (Item item : items(getReadableDatabase(), null, null, null)) {
                if (keys.contains(basePk(item.mediaId))) removed.add(item);
            }
            return deleteRows(removed);
        }

        synchronized int deleteOlderThan(long date) {
            return deleteRows(items(getReadableDatabase(), "favorite=0 AND captured_at_ms<?",
                    new String[]{Long.toString(date)}, null));
        }

        synchronized int clearAll() {
            return deleteRows(items(getReadableDatabase(), null, null, null));
        }

        private int deleteRows(List<Item> removed) {
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();
            try {
                for (Item item : removed) db.delete(TABLE, "media_id=?", new String[]{item.mediaId});
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            for (Item item : removed) VaultMedia.discard(context, item.offlineName);
            return removed.size();
        }

        /** Removes the oldest unstarred offline copies, keeping their vault entries. */
        synchronized int trimOffline(long limit) {
            SQLiteDatabase db = getWritableDatabase();
            long bytes = offlineBytes();
            List<Item> removed = new ArrayList<>();
            ContentValues values = new ContentValues();
            values.putNull("offline_name");
            values.put("offline_bytes", 0);
            db.beginTransaction();
            try {
                for (Item item : items(db, "favorite=0 AND offline_name IS NOT NULL", null, "captured_at_ms ASC")) {
                    if (bytes <= limit) break;
                    db.update(TABLE, values, "media_id=?", new String[]{item.mediaId});
                    bytes -= item.offlineBytes;
                    removed.add(item);
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            for (Item item : removed) VaultMedia.discard(context, item.offlineName);
            return removed.size();
        }

        /** Merges a validated backup in one transaction. */
        synchronized void restore(List<Item> restored, Map<String, File> staged) throws IOException {
            SQLiteDatabase db = getWritableDatabase();
            List<File> promoted = new ArrayList<>();
            List<String> replaced = new ArrayList<>();
            try {
                db.beginTransaction();
                try {
                    Map<String, Item> existing = new LinkedHashMap<>();
                    for (Item item : allItems()) existing.put(basePk(item.mediaId), item);
                    for (Item incoming : restored) {
                        Item current = existing.get(basePk(incoming.mediaId));
                        File currentFile = VaultMedia.offlineFile(context, current);
                        ContentValues values = new ContentValues();
                        values.put("is_video", incoming.isVideo || (current != null && current.isVideo));
                        values.put("favorite", incoming.favorite || (current != null && current.favorite));
                        if (current == null || current.username.isEmpty()) values.put("username", incoming.username);
                        if (current == null || current.takenAtMs == null) values.put("taken_at_ms", incoming.takenAtMs);
                        if (current == null || current.capturedAtMs == 0L) values.put("captured_at_ms", incoming.capturedAtMs);
                        if (incoming.offlineName != null && (currentFile == null || (incoming.isVideo && !VaultMedia.isVideo(currentFile)))) {
                            File file = VaultMedia.promote(context, staged.get(incoming.offlineName));
                            promoted.add(file);
                            values.put("offline_name", file.getName());
                            values.put("offline_bytes", file.length());
                            if (current != null) replaced.add(current.offlineName);
                        }
                        if (current == null) {
                            values.put("media_id", incoming.mediaId);
                            db.insertOrThrow(TABLE, null, values);
                        } else {
                            db.update(TABLE, values, "media_id=?", new String[]{current.mediaId});
                        }
                    }
                    db.setTransactionSuccessful();
                } finally {
                    db.endTransaction();
                }
            } catch (IOException | RuntimeException failure) {
                for (File file : promoted) VaultMedia.discard(file);
                throw failure;
            }
            for (String name : replaced) VaultMedia.discard(context, name);
        }
    }
}
