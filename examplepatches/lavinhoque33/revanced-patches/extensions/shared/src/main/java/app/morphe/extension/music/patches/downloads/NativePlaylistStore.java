/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-20.
 * Modified by lavinhoque33, 2026-11-10
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.music.patches.androidauto.AndroidAutoPatch;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.downloads.PortableExport;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

// use Music's own asynchronous playlist transactions, not a second player/database.
@SuppressWarnings("unused")
public final class NativePlaylistStore {
    /** Implemented by Music's stock sideloaded-playlist repository at patch time. */
    public interface Database {
        Future<?> rvxCreatePlaylist(String title);
        Future<?> rvxAddPlaylistTracks(long playlistId, List<Long> mediaIds);
        Future<?> rvxDeletePlaylist(long playlistId);
    }

    private static volatile Database database;

    // downloads that belong to no native playlist are kept in one derived playlist.
    private static final String PREFERENCES = "rvx_native_playlists";
    private static final String UNSORTED = "rvx:not_in_playlist";
    private static final String DATABASE_NAME = "music_sideloaded_playlist_database";
    private static final Set<String> savedSources = ConcurrentHashMap.newKeySet();
    private static final AtomicBoolean refreshQueued = new AtomicBoolean();
    private static final AtomicBoolean refreshRequested = new AtomicBoolean();

    private NativePlaylistStore() {}

    /** Called at the end of Music's own repository constructor. */
    public static void onDatabase(Object instance) {
        database = (Database) instance;
        RawAudioStore.startCleanup();
        refreshUnsortedLater();
    }

    private static Database database() throws IOException {
        Database current = database;
        if (current == null) throw new IOException("Music's playlist database is not ready");
        return current;
    }

    static synchronized void save(String sourceId, String title, List<Long> mediaIds) throws Exception {
        Utils.verifyOffMainThread();
        Database store = database();
        SharedPreferences preferences = Utils.getContext().getSharedPreferences(PREFERENCES, 0);
        long previous = preferences.getLong(sourceId, -1);
        long created = ((Number) store.rvxCreatePlaylist(title).get()).longValue();
        boolean committed = false;
        try {
            int inserted = ((Number) store.rvxAddPlaylistTracks(created, mediaIds).get()).intValue();
            if (inserted != mediaIds.size()) throw new IOException("Music did not save every playlist position");
            // Publish only after every track is locally playable. A failed refresh keeps the old playlist.
            if (!preferences.edit().putLong(sourceId, created).commit()) {
                throw new IOException("Could not remember the native playlist");
            }
            committed = true;
            savedSources.add(sourceId);
        } finally {
            if (!committed) store.rvxDeletePlaylist(created).get();
        }
        if (previous >= 0) {
            try {
                store.rvxDeletePlaylist(previous).get();
            } catch (Exception ex) {
                Logger.printException(() -> "Could not remove the previous downloaded playlist", ex);
            }
        }
        AndroidAutoPatch.onNativeDownloadsChanged();
    }

    /** The native playlist of every playlist or album the app downloaded, by the id it was downloaded from. */
    static Map<String, Long> savedPlaylists() {
        Map<String, Long> playlists = new HashMap<>();
        for (Map.Entry<String, ?> entry : Utils.getContext().getSharedPreferences(PREFERENCES, 0).getAll().entrySet()) {
            if (entry.getValue() instanceof Long id && !entry.getKey().equals(UNSORTED)) {
                playlists.put(entry.getKey(), id);
            }
        }
        return playlists;
    }

    /** Initializes the native-source exclusion before the stream marker registry is published as ready. */
    static Map<String, Long> loadSavedSources() {
        Map<String, Long> playlists = savedPlaylists();
        savedSources.addAll(playlists.keySet());
        return playlists;
    }

    /** In-memory only; call after the stream marker registry has loaded. */
    static boolean hasSavedSource(String sourceId) {
        return savedSources.contains(sourceId);
    }

    /** The MediaStore ids of every native playlist's tracks in position order, by playlist id. */
    static Map<Long, List<Long>> readPlaylistTracks() {
        Utils.verifyOffMainThread();
        Map<Long, List<Long>> playlists = new HashMap<>();
        File file = Utils.getContext().getDatabasePath(DATABASE_NAME);
        if (!file.isFile()) return playlists;
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null,
                SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS);
             Cursor cursor = db.rawQuery("SELECT playlist_id, audio_media_id FROM music_sideloaded_playlist_track"
                     + " ORDER BY playlist_id, position", null)) {
            while (cursor.moveToNext()) {
                playlists.computeIfAbsent(cursor.getLong(0), id -> new ArrayList<>()).add(cursor.getLong(1));
            }
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not read the downloaded playlists", ex);
        }
        return playlists;
    }

    /** Read membership, including loose downloads not yet materialized by Music's lazy playlist repository. */
    static List<PortableExport.Request> publishedPlaylistsForExport(Map<Long, Uri> published) {
        Utils.verifyOffMainThread();
        if (published.isEmpty()) return List.of();
        var context = Utils.getContext();
        return exportPlaylists(context.getDatabasePath(DATABASE_NAME), context.getSharedPreferences(PREFERENCES, 0),
                published, NativeAudioStore.downloadedNewestFirst());
    }

    static List<PortableExport.Request> exportPlaylists(File file, SharedPreferences preferences,
                                                        Map<Long, Uri> published, List<Long> newestFirst) {
        List<PortableExport.Request> playlists = new ArrayList<>();
        Set<Long> assigned = new HashSet<>();
        if (file.isFile()) readExportMembership(file, preferences, published, assigned, playlists);

        List<Uri> loose = new ArrayList<>();
        for (long id : newestFirst) {
            Uri uri = published.get(id);
            if (uri != null && !assigned.contains(id)) loose.add(uri);
        }
        if (!loose.isEmpty()) playlists.add(new PortableExport.Request(str("morphe_music_not_in_playlist"), true, loose));
        return playlists;
    }

    private static void readExportMembership(File file, SharedPreferences preferences, Map<Long, Uri> published,
                                             Set<Long> assigned, List<PortableExport.Request> playlists) {
        long derivedPlaylist = preferences.getLong(UNSORTED, -1);
        Set<Long> saved = new HashSet<>();
        preferences.getAll().forEach((key, value) -> {
            if (value instanceof Long id && id >= 0 && !key.equals(UNSORTED)) saved.add(id);
        });

        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null,
                SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS);
             Cursor cursor = db.rawQuery("SELECT p.id, p.title, t.audio_media_id FROM music_sideloaded_playlist p"
                     + " JOIN music_sideloaded_playlist_track t ON p.id = t.playlist_id"
                     + " ORDER BY p.title COLLATE NOCASE, p.id, t.position", null)) {
            long playlistId = -1;
            String title = "";
            List<Uri> tracks = new ArrayList<>();
            while (cursor.moveToNext()) {
                long id = cursor.getLong(0);
                if (id == derivedPlaylist) continue;
                long mediaId = cursor.getLong(2);
                Uri uri = published.get(mediaId);
                if (uri == null) continue;
                // Membership of a user-created playlist also makes the track non-loose.
                assigned.add(mediaId);
                if (!saved.contains(id)) continue;
                if (id != playlistId) {
                    if (!tracks.isEmpty()) playlists.add(new PortableExport.Request(title, true, tracks));
                    tracks.clear();
                    playlistId = id;
                    title = cursor.getString(1);
                    if (title == null || title.isBlank()) title = str("rvx_export_playlist");
                }
                tracks.add(uri);
            }
            if (!tracks.isEmpty()) playlists.add(new PortableExport.Request(title, true, tracks));
        }
    }

    private static boolean filesChosen() {
        return Settings.DOWNLOAD_METHOD.get() == DownloadMethod.DEVICE_FILES;
    }

    /** Refreshes "Not in a playlist" in the background; requests made while one is queued are merged. */
    static void refreshUnsortedLater() {
        if (filesChosen()) refreshRequested.set(true);
        // The constructor hook drains pending work, even if the download method changed in the meantime.
        if (database == null || !refreshRequested.getAndSet(false) || !refreshQueued.compareAndSet(false, true)) return;
        Utils.submitOnBackgroundThread(() -> {
            refreshQueued.set(false);
            try {
                refreshUnsorted();
                AndroidAutoPatch.onNativeDownloadsChanged();
            } catch (Exception ex) {
                Logger.printException(() -> "Could not update the Not in a playlist playlist", ex);
            }
            return null;
        });
    }

    /**
     * Rebuilds the derived playlist: every downloaded track that is in no other native playlist, including
     * playlists the user made in Device files, newest first. It is removed when empty and left alone when
     * already current. Manual edits to it are overwritten.
     */
    private static synchronized void refreshUnsorted() throws Exception {
        Utils.verifyOffMainThread();
        SharedPreferences preferences = Utils.getContext().getSharedPreferences(PREFERENCES, 0);
        long current = preferences.getLong(UNSORTED, -1);
        Set<Long> inPlaylists = new HashSet<>();
        List<Long> existing = new ArrayList<>();
        boolean exists = false;
        File file = Utils.getContext().getDatabasePath(DATABASE_NAME);
        if (file.isFile()) {
            // Read-only, so Android leaves the journal mode alone; every write still goes through Music's repository.
            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(file.getPath(), null,
                    SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS);
                 Cursor cursor = db.rawQuery("SELECT playlist_id, audio_media_id FROM music_sideloaded_playlist_track"
                         + " ORDER BY playlist_id, position", null)) {
                while (cursor.moveToNext()) {
                    if (cursor.getLong(0) == current) existing.add(cursor.getLong(1));
                    else inPlaylists.add(cursor.getLong(1));
                }
                exists = current >= 0 && DatabaseUtils.longForQuery(db,
                        "SELECT COUNT(*) FROM music_sideloaded_playlist WHERE id = ?",
                        new String[]{Long.toString(current)}) > 0;
            }
        }
        List<Long> wanted = new ArrayList<>();
        for (long id : NativeAudioStore.downloadedNewestFirst()) if (!inPlaylists.contains(id)) wanted.add(id);
        if (wanted.isEmpty()) {
            if (exists) database().rvxDeletePlaylist(current).get();
            if (current >= 0 && !preferences.edit().remove(UNSORTED).commit()) {
                throw new IOException("Could not forget the Not in a playlist playlist");
            }
            return;
        }
        if (exists && wanted.equals(existing)) return;
        save(UNSORTED, str("morphe_music_not_in_playlist"), wanted);
    }
}
