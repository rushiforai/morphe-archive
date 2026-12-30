package app.template.extension.shazam;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;
import android.util.Log;
import android.widget.Toast;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.TimeZone;

/**
 * "Export song history": saves the songs in Shazam's own database on the phone as a CSV file, where the user chooses.
 * The database is only read, on a thread of its own; the place where a song was heard is not exported.
 *
 * <p>The patch checks the database's name, tables and columns, so a change in them fails there, not here.
 */
public final class SongHistoryExport {
    private static final String TAG = "Morphe-Shazam";

    private static final String DATABASE = "library.db";
    /** The songs the library shows: recognised (not waiting for a connection) and with a song. */
    private static final String SHOWN = " WHERE tag.status != 'UNSUBMITTED' AND tag.track_key IS NOT NULL";
    /** One row per song and artist; the rows of one song come together, its artists in the order they were stored. */
    private static final String SONGS =
            "SELECT tag.request_id, tag.timestamp, tag.track_key, track.track_title, artist.artist_name FROM tag"
                    + " LEFT JOIN track ON track.track_key = tag.track_key"
                    + " LEFT JOIN apple_artist_track ON apple_artist_track.track_key = tag.track_key"
                    + " LEFT JOIN artist ON artist.artist_id = apple_artist_track.artist_adam_id"
                    + SHOWN + " ORDER BY tag.timestamp DESC, tag.request_id, apple_artist_track.rowid";

    private static final String NO_SONGS = "There are no songs on this phone to export";
    private static final String NOT_READ = "The song history could not be read";

    private static final int IDLE = 0;
    /** Looking for songs, before the save dialog opens. */
    private static final int CHECKING = 1;
    /** Writing the file the user chose. */
    private static final int SAVING = 2;

    /** What is running. Only touched on the main thread. */
    private static int state = IDLE;

    private SongHistoryExport() {
    }

    /** Injection point: a tap on the settings row. Asks where to save, or says that there is nothing to export. */
    public static void start(Activity activity) {
        if (activity == null) return;
        Context app = activity.getApplicationContext();
        if (state == SAVING) show(app, "The export is still running");
        if (state != IDLE) return; // a second tap before the dialog opens is not worth a message
        WeakReference<Activity> screen = new WeakReference<>(activity);
        work(CHECKING, () -> {
            String problem = null;
            try {
                if (!hasSongs(app)) problem = NO_SONGS;
            } catch (Throwable t) {
                Log.e(TAG, "Could not read the song history", t);
                problem = NOT_READ;
            }
            String message = problem;
            return () -> {
                Activity current = screen.get();
                if (message != null) {
                    show(app, message);
                } else if (current != null && !current.isFinishing() && !current.isDestroyed()) {
                    SongHistorySaveDialog.open(current);
                }
            };
        });
    }

    /** Writes the file the user chose. Success is reported only after the whole file was written and closed. */
    static void save(Context app, Uri file) {
        work(SAVING, () -> {
            String message;
            boolean wasEmpty = isEmpty(app, file);
            try {
                List<SongHistoryCsv.Song> songs = read(app);
                if (songs.isEmpty()) {
                    message = NO_SONGS;
                    discard(app, file, wasEmpty);
                } else {
                    write(app, file, songs);
                    message = songs.size() == 1 ? "1 song exported" : songs.size() + " songs exported";
                }
            } catch (Throwable t) {
                Log.e(TAG, "Could not export the song history", t);
                message = discard(app, file, wasEmpty)
                        ? "The export failed. No file was saved"
                        : "The export failed. The file is not complete";
            }
            String result = message;
            return () -> show(app, result);
        });
    }

    static void show(Context app, String message) {
        Toast.makeText(app, message, Toast.LENGTH_LONG).show();
    }

    /** Something done off the main thread, which gives what is left to do on it. */
    private interface Task {
        Runnable run();
    }

    private static void work(int kind, Task task) {
        state = kind;
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            Runnable rest = task.run();
            main.post(() -> {
                state = IDLE;
                rest.run();
            });
        }, "song-history-export").start();
    }

    private static boolean hasSongs(Context app) {
        try (SQLiteDatabase database = open(app)) {
            if (database == null) return false;
            try (Cursor row = database.rawQuery("SELECT 1 FROM tag" + SHOWN + " LIMIT 1", null)) {
                return row.moveToFirst();
            }
        }
    }

    private static List<SongHistoryCsv.Song> read(Context app) {
        SongHistoryCsv.Songs songs = new SongHistoryCsv.Songs();
        try (SQLiteDatabase database = open(app)) {
            if (database == null) return songs.list;
            try (Cursor row = database.rawQuery(SONGS, null)) {
                while (row.moveToNext()) {
                    songs.add(row.getString(0), row.getLong(1), row.getString(2), row.getString(3), row.getString(4));
                }
            }
        }
        return songs.list;
    }

    /** The database for reading, or null when Shazam has not made it yet. */
    private static SQLiteDatabase open(Context app) {
        File file = app.getDatabasePath(DATABASE);
        if (!file.exists()) return null;
        // Android's own handler deletes a damaged database. This one leaves it alone; the query then throws.
        return SQLiteDatabase.openDatabase(
                file.getPath(), null, SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS, database -> { });
    }

    private static void write(Context app, Uri file, List<SongHistoryCsv.Song> songs) throws IOException {
        try (OutputStream stream = app.getContentResolver().openOutputStream(file, "wt")) {
            if (stream == null) throw new IOException("the chosen file cannot be opened");
            try (Writer out = new BufferedWriter(new OutputStreamWriter(stream, StandardCharsets.UTF_8))) {
                SongHistoryCsv.write(out, songs, TimeZone.getDefault());
            }
        }
    }

    /** True for the empty file the save dialog just made, false for one with contents or of unknown size. */
    private static boolean isEmpty(Context app, Uri file) {
        ContentResolver resolver = app.getContentResolver();
        try (Cursor row = resolver.query(file, new String[] {OpenableColumns.SIZE}, null, null, null)) {
            return row != null && row.moveToFirst() && !row.isNull(0) && row.getLong(0) == 0;
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Deletes the file, but only when it was empty before: anything else may be a file the user already had. */
    private static boolean discard(Context app, Uri file, boolean wasEmpty) {
        if (!wasEmpty) return false;
        try {
            return DocumentsContract.deleteDocument(app.getContentResolver(), file);
        } catch (Exception e) {
            return false;
        }
    }
}
