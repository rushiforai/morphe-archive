/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Favourite, archive and albums go with a moved item: what the old copy has is put on the new one with Photos' own
 * tasks (the ones behind its star, Archive and Add to album buttons), so Google's servers record it too.
 *
 * Shared albums are not copied: adding to one shows the item to other people, which the user has to decide.
 */
final class PhotosCarry {
    private static final String FAVORITE = "com.google.android.apps.photos.favorites.FavoritesTask";
    private static final String ARCHIVE = "com.google.android.apps.photos.archive.ArchiveTask";
    private static final String ALBUM = "com.google.android.apps.photos.album.tasks.AddMediaToAlbumTask";

    private PhotosCarry() {
    }

    /**
     * Puts the old copy's favourite and albums on the new one and notes on the job that it has to be archived.
     * Returns what could not be carried, ready to add to the item's note; empty when nothing was lost.
     */
    static String carry(Context context, PhotosFreeMove.Job job, boolean keptOnPhone) {
        int account = job.account;
        String oldKey = job.dedupKey;
        String newKey = job.copyKey;
        context = context.getApplicationContext();
        List<String> lost = new ArrayList<>();
        boolean favorite = false;
        boolean archived = false;
        LinkedHashSet<String[]> albums = new LinkedHashSet<>();
        String mediaKey = null;
        File file = context.getDatabasePath("gphotos" + account + ".db");
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING)) {
            try (Cursor c = db.rawQuery("SELECT MAX(is_favorite), MAX(is_archived) FROM remote_media WHERE dedup_key = ?",
                    new String[]{oldKey})) {
                if (c.moveToFirst()) {
                    favorite = c.getInt(0) == 1;
                    archived = c.getInt(1) == 1;
                }
            }
            // An item in an album has one more row, with the album as its collection.
            try (Cursor c = db.rawQuery("SELECT DISTINCT a.collection_media_key, COALESCE(a.title_text, a.title) "
                    + "FROM remote_media r JOIN collections a ON a.collection_media_key = r.collection_id "
                    // Own albums only (type 1, never a shared one): adding to a shared album would publish the item.
                    + "WHERE r.dedup_key = ? AND a.type = 1 AND a.collection_media_key NOT IN "
                    + "(SELECT media_key FROM envelopes WHERE media_key IS NOT NULL)", new String[]{oldKey})) {
                while (c.moveToNext()) albums.add(new String[]{c.getString(0), c.getString(1)});
            }
            // The new copy's own row in the library, not one it has in an album.
            try (Cursor c = db.rawQuery("SELECT media_key FROM remote_media WHERE dedup_key = ? AND collection_id NOT IN "
                    + "(SELECT collection_media_key FROM collections) LIMIT 1", new String[]{newKey})) {
                if (c.moveToFirst()) mediaKey = c.getString(0);
            }
        } catch (Throwable error) {
            LokiLog.note("photos carry: could not read the old copy: " + error);
            return ". Favourite, archive and albums could not be checked";
        }

        for (String[] album : albums) {
            try {
                if (mediaKey == null) throw new IllegalStateException("no media key yet");
                addToAlbum(context, account, album[0], mediaKey);
            } catch (Throwable error) {
                LokiLog.note("photos carry: album failed: " + PhotosInternals.root(error));
                lost.add("album " + album[1]);
            }
        }
        if (favorite) {
            try {
                favorite(context, account, newKey);
            } catch (Throwable error) {
                LokiLog.note("photos carry: favourite failed: " + PhotosInternals.root(error));
                lost.add("favourite");
            }
        }
        if (archived) {
            // For an item that is also on the phone, Photos archives only the phone's side; it waits for that file to go.
            if (keptOnPhone) lost.add("archive (the file stays on this phone)");
            else job.archive = true;
        }
        LokiLog.debug("photos carry: favourite " + favorite + ", archive " + archived + ", albums " + albums.size()
                + ", lost " + lost);
        return lost.isEmpty() ? "" : ". Not carried over: " + String.join(", ", lost);
    }

    /** True when Photos no longer lists this item as a file on the phone. */
    static boolean onlyInCloud(Context context, int account, String key) {
        File file = context.getDatabasePath("gphotos" + account + ".db");
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING);
             Cursor c = db.rawQuery("SELECT COUNT(*) FROM local_media WHERE dedup_key = ? "
                     + "AND COALESCE(trash_timestamp, 0) = 0", new String[]{key})) {
            return c.moveToFirst() && c.getInt(0) == 0;
        } catch (Throwable error) {
            LokiLog.note("photos carry: could not check the phone's list: " + error);
            return false;
        }
    }

    static boolean archive(Context context, int account, String key) {
        try {
            archiveNow(context.getApplicationContext(), account, key);
            return true;
        } catch (Throwable error) {
            LokiLog.note("photos carry: archive failed: " + PhotosInternals.root(error));
            return false;
        }
    }

    private static void favorite(Context context, int account, String key) throws Exception {
        List<Object> media = media(context, account, key);
        for (Constructor<?> c : Class.forName(FAVORITE).getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length != 4 || p[0] != int.class || p[2] != boolean.class) continue;
            c.setAccessible(true);
            run(context, c.newInstance(account, media, true, firstConstant(p[3])));
            return;
        }
        throw new IllegalStateException("FavoritesTask changed");
    }

    private static void archiveNow(Context context, int account, String key) throws Exception {
        List<Object> media = media(context, account, key);
        for (Constructor<?> c : Class.forName(ARCHIVE).getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length != 3 || p[0] != int.class || p[2] != int.class) continue;
            c.setAccessible(true);
            // 2 is Photos' "the user did this"; with 1 ("unknown") the change did not reach Google.
            run(context, c.newInstance(account, new LinkedHashSet<>(media), 2));
            return;
        }
        throw new IllegalStateException("ArchiveTask changed");
    }

    /** The task takes a builder: account, then the album (its first text field) and the media keys (its list). */
    private static void addToAlbum(Context context, int account, String album, String mediaKey) throws Exception {
        for (Constructor<?> c : Class.forName(ALBUM).getDeclaredConstructors()) {
            if (c.getParameterTypes().length != 1) continue;
            Constructor<?> make = c.getParameterTypes()[0].getDeclaredConstructor(int.class);
            make.setAccessible(true);
            Object builder = make.newInstance(account);
            Field title = null;
            Field items = null;
            for (Field f : builder.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType() == String.class && (title == null || f.getName().compareTo(title.getName()) < 0)) title = f;
                if (f.getType() == List.class) items = f;
            }
            if (title == null || items == null) throw new IllegalStateException("album builder changed");
            title.setAccessible(true);
            items.setAccessible(true);
            title.set(builder, album);
            items.set(builder, new ArrayList<>(Collections.singletonList(mediaKey)));
            c.setAccessible(true);
            run(context, c.newInstance(builder));
            return;
        }
        throw new IllegalStateException("AddMediaToAlbumTask changed");
    }

    private static List<Object> media(Context context, int account, String key) throws Exception {
        List<Object> media = PhotosInternals.allMedia(context, account, Collections.singletonList(key));
        if (media.isEmpty()) throw new IllegalStateException("the new copy has no media row yet");
        return media;
    }

    private static void run(Context context, Object task) throws Exception {
        if (!PhotosInternals.run(context, task)) throw new IllegalStateException(PhotosInternals.lastError);
    }

    /** Photos' first ready-made group strategy; a single item is not a group, so any of them does. */
    private static Object firstConstant(Class<?> type) throws Exception {
        for (Field f : type.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && f.getType() == type) {
                f.setAccessible(true);
                return f.get(null);
            }
        }
        throw new IllegalStateException("no " + type.getName() + " constant");
    }
}
