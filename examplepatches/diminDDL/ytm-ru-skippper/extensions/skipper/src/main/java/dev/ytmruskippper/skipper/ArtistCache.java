package dev.ytmruskippper.skipper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Remembers artist origins in a local database, see {@link CachePolicy} for how long.
 * While the cache is turned off, the database only lives in memory until the app closes.
 * A database error only costs the cached result. Used on the lookup thread, and by the settings for the statistics.
 */
final class ArtistCache {
    private static final String TAG = "YtmRuSkipper";
    private static final String FILE_NAME = "ytm_ru_skippper_artists.db";
    private static final String TABLE = "artists";
    private static final int TOP_COUNTRIES = 8;

    static final class Entry {
        final ArtistOrigin origin;
        final boolean needsConfirmation;

        Entry(ArtistOrigin origin, boolean needsConfirmation) {
            this.origin = origin;
            this.needsConfirmation = needsConfirmation;
        }
    }

    private static final class Database extends SQLiteOpenHelper {
        final boolean persistent;

        Database(Context context, boolean persistent) {
            super(context, persistent ? FILE_NAME : null, null, 1);
            this.persistent = persistent;
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE " + TABLE + " (name TEXT PRIMARY KEY, found INTEGER NOT NULL,"
                    + " country TEXT NOT NULL, confirmed INTEGER NOT NULL, last_read INTEGER NOT NULL)");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}
    }

    private Database database;

    /** Returns null when the artist is not cached. Reading an entry restarts its time to live. */
    synchronized Entry read(String artist) {
        try {
            SQLiteDatabase db = open();
            if (db == null) return null;
            CachePolicy policy = SkipperSettings.cachePolicy();
            String[] key = {SkipperSettings.normalize(artist)};
            long now = System.currentTimeMillis();
            try (Cursor row = db.query(TABLE, new String[]{"found", "country", "confirmed", "last_read"},
                    "name = ?", key, null, null, null)) {
                if (!row.moveToFirst() || policy.isExpired(now, row.getLong(3))) return null;
                ArtistOrigin origin = new ArtistOrigin(row.getInt(0) != 0, row.getString(1));
                ContentValues values = new ContentValues();
                values.put("last_read", now);
                db.update(TABLE, values, "name = ?", key);
                return new Entry(origin, policy.needsConfirmation(now, row.getLong(2), origin.hasCountry()));
            }
        } catch (SQLException | IllegalStateException error) {
            Log.w(TAG, "Could not read the artist cache", error);
            return null;
        }
    }

    /** Stores an origin that MusicBrainz just returned. */
    synchronized void write(String artist, ArtistOrigin origin) {
        try {
            SQLiteDatabase db = open();
            if (db == null) return;
            long now = System.currentTimeMillis();
            ContentValues values = new ContentValues();
            values.put("name", SkipperSettings.normalize(artist));
            values.put("found", origin.found ? 1 : 0);
            values.put("country", origin.country);
            values.put("confirmed", now);
            values.put("last_read", now);
            db.replace(TABLE, null, values);
        } catch (SQLException | IllegalStateException error) {
            Log.w(TAG, "Could not write the artist cache", error);
        }
    }

    synchronized void clear() {
        try {
            SQLiteDatabase db = open();
            if (db == null) return;
            db.delete(TABLE, null, null);
            // Otherwise the file keeps its size.
            db.execSQL("VACUUM");
        } catch (SQLException | IllegalStateException error) {
            Log.w(TAG, "Could not clear the artist cache", error);
        }
    }

    synchronized CacheStatistics statistics() {
        CacheStatistics statistics = new CacheStatistics();
        try {
            SQLiteDatabase db = open();
            if (db == null) return statistics;
            CachePolicy policy = SkipperSettings.cachePolicy();
            long now = System.currentTimeMillis();
            Map<String, Integer> countries = new HashMap<>();
            try (Cursor row = db.query(TABLE, new String[]{"found", "country", "confirmed", "last_read"},
                    null, null, null, null, null)) {
                while (row.moveToNext()) {
                    if (policy.isExpired(now, row.getLong(3))) continue;
                    String country = row.getString(1);
                    long confirmed = row.getLong(2);
                    statistics.artists++;
                    if (row.getInt(0) == 0) statistics.notFound++;
                    else if (country.isEmpty()) statistics.withoutCountry++;
                    else countries.merge(displayName(country), 1, Integer::sum);
                    if (policy.needsConfirmation(now, confirmed, !country.isEmpty())) statistics.toConfirm++;
                    if (statistics.oldest == 0 || confirmed < statistics.oldest) statistics.oldest = confirmed;
                }
            }
            List<Map.Entry<String, Integer>> sorted = new ArrayList<>(countries.entrySet());
            sorted.sort(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()));
            for (Map.Entry<String, Integer> country : sorted.subList(0, Math.min(TOP_COUNTRIES, sorted.size()))) {
                statistics.topCountries.put(country.getKey(), country.getValue());
            }
            statistics.countries = sorted.size();
            statistics.persistent = database.persistent;
            if (database.persistent) statistics.bytes = new File(db.getPath()).length();
        } catch (SQLException | IllegalStateException error) {
            Log.w(TAG, "Could not read the cache statistics", error);
        }
        return statistics;
    }

    /** The name of an ISO code. MusicBrainz areas are names already. */
    private static String displayName(String country) {
        return country.length() == 2 ? new Locale("", country).getDisplayCountry(Locale.ENGLISH) : country;
    }

    /** Opens the database that the settings ask for. Turning the cache off deletes the stored one. */
    private SQLiteDatabase open() {
        Context context = SkipperSettings.context();
        if (context == null) return null;
        boolean persistent = SkipperSettings.cacheEnabled();
        if (database != null && database.persistent == persistent) return database.getWritableDatabase();

        if (database != null) database.close();
        if (!persistent) context.deleteDatabase(FILE_NAME);
        database = new Database(context, persistent);
        SQLiteDatabase db = database.getWritableDatabase();
        long oldest = System.currentTimeMillis() - SkipperSettings.cachePolicy().timeToLiveMs;
        db.delete(TABLE, "last_read < ?", new String[]{Long.toString(oldest)});
        return db;
    }
}
