package app.noam.extension.chesscom.lichesspuzzle;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteFullException;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.BufferedReader;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import app.noam.extension.chesscom.Utils;

/**
 * Lichess's puzzles on the phone: a pack from Lichess's open puzzle database (CC0), downloaded
 * once. Each puzzle is new, handed to chess.com's puzzle screen, or answered; the ones answered
 * wrong are kept to try again.
 */
final class PuzzleStore extends SQLiteOpenHelper {
    private static final String PACK_URL =
        "https://github.com/ImNoammm/Noams-Morphe-Patches/releases/download/lichess-puzzles/lichess_offline_puzzles_";
    /** The packs: file suffix, how they are named, and roughly how much they download. */
    static final String[] PACKS = {"20k", "50k", "100k", "500k", "all"};
    static final String[] PACK_NAMES = {"20k", "50k", "100k", "500k", "All"};
    static final String[] PACK_SIZES = {"1 MB", "2 MB", "5 MB", "23 MB", "280 MB"};

    /** How far a download is, 0..100, or -1 while the size is unknown. */
    interface Progress {
        void onProgress(int percent);
    }

    private static final int NEW = 0, GIVEN = 1, ANSWERED = 2;
    private static PuzzleStore instance;

    /** A puzzle as stored: its number here, Lichess's FEN and UCI moves, and its rating. */
    static final class Puzzle {
        final long number;
        final String fen;
        final String moves;
        final int rating;

        Puzzle(long number, String fen, String moves, int rating) {
            this.number = number;
            this.fen = fen;
            this.moves = moves;
            this.rating = rating;
        }
    }

    static synchronized PuzzleStore get(Context context) {
        if (instance == null) instance = new PuzzleStore(context.getApplicationContext());
        return instance;
    }

    private PuzzleStore(Context context) {
        super(context, "morphe_lichess_puzzles.db", null, 3);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE puzzles (number INTEGER PRIMARY KEY AUTOINCREMENT, id TEXT UNIQUE, fen TEXT, "
            + "moves TEXT, rating INTEGER, state INTEGER DEFAULT 0)");
        onUpgrade(db, 1, 3);
        indexThemes(db);
    }

    /**
     * Puzzles got their themes in version 2: the ones already here get them when downloaded again. Version 3 keeps how
     * each rated puzzle went at the first try, with its themes, so that stays when the puzzles are deleted.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE puzzles ADD COLUMN themes INTEGER DEFAULT 0");
            db.execSQL("CREATE TABLE missed (number INTEGER PRIMARY KEY)");
        }
        db.execSQL("CREATE TABLE tries (number INTEGER PRIMARY KEY, themes INTEGER, solved INTEGER)");
    }

    /** Slow with millions of puzzles, so an older database gets it with its next download, not when it opens. */
    private static void indexThemes(SQLiteDatabase db) {
        db.execSQL("DROP INDEX IF EXISTS puzzles_pick");
        db.execSQL("CREATE INDEX IF NOT EXISTS puzzles_themed ON puzzles (state, rating, themes)");
    }

    /** Whether the puzzles here came with their themes. */
    boolean themed() {
        return number("SELECT EXISTS (SELECT 1 FROM sqlite_master WHERE name = 'puzzles_themed')") == 1;
    }

    int count() {
        return number("SELECT COUNT(*) FROM puzzles");
    }

    /** Whether any puzzle is on the phone, without counting them all. */
    boolean any() {
        return number("SELECT EXISTS (SELECT 1 FROM puzzles)") == 1;
    }

    int solvedCount() {
        return number("SELECT COUNT(*) FROM puzzles WHERE state = " + ANSWERED + " AND number NOT IN (SELECT number FROM missed)");
    }

    int missedCount() {
        return number("SELECT COUNT(*) FROM missed");
    }

    private int number(String query) {
        try (Cursor cursor = getReadableDatabase().rawQuery(query, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    /** Removes every puzzle from the phone. */
    void clear() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM puzzles");
        db.execSQL("DELETE FROM missed");
    }

    /** Puzzles stored per transaction, so nothing else waits on the database for longer than one. */
    private static final int BATCH = 2_000;

    /**
     * Downloads and imports a pack (puzzles already here keep whether they were solved); never on
     * the main thread. Returns null when it worked, or what went wrong.
     */
    String download(int pack, Progress progress) {
        HttpURLConnection connection = null;
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            connection = (HttpURLConnection) new URL(PACK_URL + PACKS[pack] + ".csv.gz").openConnection();
            connection.setConnectTimeout(15_000);
            connection.setReadTimeout(30_000);
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                Utils.log("Lichess puzzle pack answered " + connection.getResponseCode());
                return OFFLINE;
            }
            indexThemes(db);
            long total = connection.getContentLength();
            try (CountingStream in = new CountingStream(connection.getInputStream(), total, progress);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(new GZIPInputStream(in)))) {
                reader.readLine();
                db.beginTransaction();
                ContentValues values = new ContentValues();
                int batch = 0;
                String line;
                while ((line = reader.readLine()) != null) {
                    // PuzzleId,FEN,Moves,Rating,Themes
                    String[] f = line.split(",");
                    if (f.length < 4) continue;
                    values.put("id", f[0]);
                    values.put("fen", f[1]);
                    values.put("moves", f[2]);
                    values.put("rating", Integer.parseInt(f[3]));
                    values.put("themes", f.length > 4 ? Themes.bits(f[4]) : 0);
                    if (db.insertWithOnConflict("puzzles", null, values, SQLiteDatabase.CONFLICT_IGNORE) < 0) {
                        db.update("puzzles", values, "id = ?", new String[]{f[0]});
                    }
                    if (++batch == BATCH) {
                        db.setTransactionSuccessful();
                        db.endTransaction();
                        db.beginTransaction();
                        batch = 0;
                    }
                }
                db.setTransactionSuccessful();
            }
            return null;
        } catch (SQLiteFullException e) {
            Utils.logError("Lichess puzzle pack failed", e);
            return "Not enough free space on this phone for that pack.";
        } catch (IOException e) {
            Utils.logError("Lichess puzzle pack failed", e);
            return OFFLINE;
        } catch (Throwable e) {
            Utils.logError("Lichess puzzle pack failed", e);
            return "Couldn't store the Lichess puzzles.";
        } finally {
            try {
                if (db != null && db.inTransaction()) db.endTransaction();
            } catch (Throwable e) {
                Utils.logError("Lichess puzzle pack not finished", e);
            }
            if (connection != null) connection.disconnect();
        }
    }

    private static final String OFFLINE = "Couldn't download Lichess puzzles. Check your connection.";

    /** The download's bytes as they arrive, reported as a percentage. */
    private static final class CountingStream extends FilterInputStream {
        private final long total;
        private final Progress progress;
        private long read;
        private int reported = -2;

        CountingStream(InputStream in, long total, Progress progress) {
            super(in);
            this.total = total;
            this.progress = progress;
        }

        @Override
        public int read() throws IOException {
            int b = super.read();
            if (b >= 0) advance(1);
            return b;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            int n = super.read(buffer, offset, length);
            if (n > 0) advance(n);
            return n;
        }

        private void advance(int n) {
            read += n;
            int percent = total > 0 ? (int) Math.min(100, read * 100 / total) : -1;
            if (percent != reported && progress != null) {
                reported = percent;
                progress.onProgress(percent);
            }
        }
    }

    /**
     * New puzzles within a distance of the rating, now marked as given; of these themes' bits only, unless there are
     * none. Too few puzzles there make it look further away.
     */
    List<Puzzle> take(int rating, int distance, int count, long themes) {
        List<Puzzle> puzzles = new ArrayList<>();
        String themed = themes == 0 ? "" : " AND (themes & " + themes + ") <> 0";
        for (int window = distance; window <= 3200 && puzzles.size() < count; window *= 2) {
            take("state = " + NEW + " AND rating BETWEEN " + (rating - window) + " AND " + (rating + window) + themed,
                count, puzzles);
        }
        return puzzles;
    }

    /** Puzzles answered wrong in an earlier session, now marked as given. */
    List<Puzzle> takeMissed(int count) {
        List<Puzzle> puzzles = new ArrayList<>();
        take("state <> " + GIVEN + " AND number IN (SELECT number FROM missed)", count, puzzles);
        return puzzles;
    }

    private void take(String which, int count, List<Puzzle> puzzles) {
        SQLiteDatabase db = getWritableDatabase();
        // Choosing needs the index only, however many there are to choose from.
        try (Cursor cursor = db.rawQuery("SELECT number, fen, moves, rating FROM puzzles WHERE number IN (SELECT number "
                + "FROM puzzles WHERE " + which + " ORDER BY RANDOM() LIMIT " + (count - puzzles.size()) + ")", null)) {
            while (cursor.moveToNext()) {
                Puzzle puzzle = new Puzzle(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3));
                puzzles.add(puzzle);
                db.execSQL("UPDATE puzzles SET state = " + GIVEN + " WHERE number = " + puzzle.number);
            }
        }
    }

    int rating(long number) {
        try (Cursor cursor = getReadableDatabase().rawQuery("SELECT rating FROM puzzles WHERE number = " + number, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : -1;
        }
    }

    /** Solved before, or missed in a streak that's over. */
    boolean done(long number) {
        return number("SELECT EXISTS (SELECT 1 FROM puzzles WHERE number = " + number + " AND state = " + ANSWERED + ")") == 1;
    }

    boolean missed(long number) {
        return number("SELECT EXISTS (SELECT 1 FROM missed WHERE number = " + number + ")") == 1;
    }

    /** A rated puzzle's first try. */
    void tried(long number, boolean solved) {
        getWritableDatabase().execSQL("INSERT OR IGNORE INTO tries SELECT number, themes, " + (solved ? 1 : 0)
            + " FROM puzzles WHERE number = " + number);
    }

    /** For each theme's bit, how many rated puzzles with it were tried and how many of them solved at the first try. */
    Map<Long, int[]> tries() {
        Map<Long, int[]> tries = new HashMap<>();
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT themes, COUNT(*), SUM(solved) FROM tries GROUP BY themes", null)) {
            while (cursor.moveToNext()) {
                for (long bits = cursor.getLong(0); bits != 0; bits &= bits - 1) {
                    long bit = Long.lowestOneBit(bits);
                    int[] theme = tries.get(bit);
                    if (theme == null) tries.put(bit, theme = new int[2]);
                    theme[0] += cursor.getInt(1);
                    theme[1] += cursor.getInt(2);
                }
            }
        }
        return tries;
    }

    /** A given puzzle was answered. A missed one stays given, so it doesn't come back in the same session. */
    void answered(long number, boolean correct) {
        SQLiteDatabase db = getWritableDatabase();
        if (correct) {
            db.execSQL("UPDATE puzzles SET state = " + ANSWERED + " WHERE number = " + number);
            db.execSQL("DELETE FROM missed WHERE number = " + number);
        } else {
            db.execSQL("INSERT OR IGNORE INTO missed VALUES (" + number + ")");
        }
    }

    /** The given puzzles, once chess.com's queue no longer has them: as they were before. */
    void ungive() {
        getWritableDatabase().execSQL("UPDATE puzzles SET state = CASE WHEN number IN (SELECT number FROM missed) THEN "
            + ANSWERED + " ELSE " + NEW + " END WHERE state = " + GIVEN);
    }
}
