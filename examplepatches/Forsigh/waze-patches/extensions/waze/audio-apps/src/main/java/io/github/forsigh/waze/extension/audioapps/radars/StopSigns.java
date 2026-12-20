package io.github.forsigh.waze.extension.audioapps.radars;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import io.github.forsigh.waze.extension.audioapps.settings.ForsighSettings;
import io.github.forsigh.waze.extension.audioapps.settings.Tr;

/**
 * OpenStreetMap stop signs for the map overlay.
 *
 * Packs are imported from a SQLite file or fetched on request for a named city or country.
 * Both write the same private SQLite file; there is no bundled pack. The map path never touches
 * the network.
 */
public final class StopSigns {
    private static final String TAG = "ForsighRadars";
    public static final String KEY_ON = "stop_signs_on";
    private static final String FILE_NAME = "stop_signs.db";
    private static final String PREFS_VERSION = "stop_signs_data_version";
    private static final String PREFS_REGION = "stop_signs_region";
    private static final String CUSTOM_PREFIX = "custom:";
    private static final int QUERY_FACTOR = 4;

    /** Keep packs outside Waze's files dir, which Waze cleans during startup on 5.30. */
    private static File packFile(Context context, String name) {
        File dir = context.getNoBackupFilesDir();
        if (dir == null) dir = context.getFilesDir();
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, name);
    }

    private static final Object LOCK = new Object();
    private static SQLiteDatabase database;
    private static boolean failed;
    private static long lastFailMs;

    private StopSigns() {
    }

    /** True when the user's Stop signs switch is on. */
    public static boolean enabled(Context context) {
        try {
            return context != null && ForsighSettings.isEnabled(context, KEY_ON, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Called by the panel after its switch wrote {@link #KEY_ON}. */
    public static void onToggle() {
        MapIcons.invalidate();
    }

    /** True when a user-imported or fetched pack is active. */
    public static boolean hasCustom(Context context) {
        return context != null
                && packFile(context, FILE_NAME).isFile()
                && ForsighSettings.text(context, PREFS_VERSION, "").startsWith(CUSTOM_PREFIX);
    }

    /** Short label the panel shows for the active stop-sign pack. */
    public static String packLabel(Context context) {
        Tr.init(context);
        if (!hasCustom(context)) return Tr.t("No pack yet");
        String region = ForsighSettings.text(context, PREFS_REGION, "");
        return region.isEmpty() ? Tr.t("Custom pack imported") : Tr.f("Custom pack (%1$s)", region);
    }

    /**
     * Imports an offline SQLite pack from the system file picker. The file must have a
     * {@code stop_signs} table with {@code lat_e6} and {@code lon_e6}; it is copied to a temp
     * file, checked, then swapped in atomically. Returns false and leaves the old pack alone when
     * the file is not usable.
     */
    public static boolean importDatabase(Context context, java.io.InputStream in) {
        if (context == null || in == null) return false;
        File temp = packFile(context, FILE_NAME + ".import");
        SQLiteDatabase check = null;
        Cursor cursor = null;
        try {
            FileOutputStream out = new FileOutputStream(temp);
            try {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                out.getFD().sync();
            } finally {
                out.close();
            }
            Log.i(TAG, "stop signs: import copied " + temp.length() + " bytes");
            check = SQLiteDatabase.openDatabase(temp.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
            String quick = null;
            cursor = check.rawQuery("PRAGMA quick_check", null);
            if (cursor.moveToFirst()) quick = cursor.getString(0);
            cursor.close();
            cursor = null;
            if (!"ok".equalsIgnoreCase(quick)) return false;
            boolean lat = false, lon = false;
            cursor = check.rawQuery("PRAGMA table_info(stop_signs)", null);
            while (cursor.moveToNext()) {
                String column = cursor.getString(1);
                if ("lat_e6".equals(column)) lat = true;
                if ("lon_e6".equals(column)) lon = true;
            }
            cursor.close();
            cursor = null;
            if (!lat || !lon) return false;
            cursor = check.rawQuery(
                    "SELECT MIN(lat_e6), MAX(lat_e6), MIN(lon_e6), MAX(lon_e6), COUNT(*) FROM stop_signs",
                    null);
            if (!cursor.moveToFirst()) return false;
            long minLat = cursor.getLong(0), maxLat = cursor.getLong(1);
            long minLon = cursor.getLong(2), maxLon = cursor.getLong(3);
            long count = cursor.getLong(4);
            if (count <= 0 || minLat < -90_000_000L || maxLat > 90_000_000L
                    || minLon < -180_000_000L || maxLon > 180_000_000L) {
                return false;
            }
            String region = "";
            try {
                cursor = check.rawQuery("SELECT value FROM meta WHERE key = 'region'", null);
                if (cursor.moveToFirst()) region = cursor.getString(0);
                cursor.close();
                cursor = null;
            } catch (Throwable ignored) {
                cursor = null;
            }
            check.close();
            check = null;
            return installTemp(context, temp, region, count, "imported");
        } catch (Throwable t) {
            Log.w(TAG, "stop signs: import failed", t);
            return false;
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable ignored) {
                }
            }
            if (check != null) {
                try {
                    check.close();
                } catch (Throwable ignored) {
                }
            }
            if (temp.exists()) {
                try {
                    temp.delete();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /** Swap a validated temp SQLite pack into place and make it the active one. */
    private static boolean installTemp(Context context, File temp, String region, long count, String source) {
        synchronized (LOCK) {
            if (database != null) {
                try {
                    database.close();
                } catch (Throwable ignored) {
                }
                database = null;
            }
            File target = packFile(context, FILE_NAME);
            if (target.exists() && !target.delete()) return false;
            if (!temp.renameTo(target)) return false;
            failed = false;
            ForsighSettings.setText(context, PREFS_VERSION, CUSTOM_PREFIX + System.currentTimeMillis());
            ForsighSettings.setText(context, PREFS_REGION, region);
        }
        MapIcons.invalidate();
        Log.i(TAG, "stop signs: " + source + " custom pack, " + count + " nodes (" + region + ")");
        return true;
    }

    /** Callback for {@link #fetchArea}; runs on the fetch thread. */
    public interface FetchDone {
        void done(boolean ok, int count, String message);
    }

    private static final class UserError extends Exception {
        UserError(String message) {
            super(message);
        }
    }

    /**
     * Fetches OpenStreetMap {highway=stop} nodes for a named city or country from Overpass,
     * builds the same SQLite schema and installs it. Explicit user action only; the map path
     * itself stays offline.
     */
    public static void fetchArea(final Context context, final String rawRegion, final FetchDone done) {
        if (context == null) return;
        final Context app = context.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                Tr.init(app);
                boolean ok = false;
                int count = 0;
                String message = "";
                File temp = packFile(app, FILE_NAME + ".fetch");
                SQLiteDatabase db = null;
                try {
                    String region = rawRegion == null ? "" : rawRegion.trim();
                    if (region.length() < 2) throw new UserError(Tr.t("Enter a city or country name"));
                    JSONArray elements = null;
                    for (int attempt = 0; attempt < 2 && elements == null; attempt++) {
                        byte[] body = downloadQuery(areaQuery(region, attempt == 1));
                        JSONObject root = new JSONObject(new String(body, "UTF-8"));
                        JSONArray found = root.optJSONArray("elements");
                        if (found != null && found.length() > 0) elements = found;
                    }
                    if (elements == null || elements.length() == 0) {
                        throw new UserError(Tr.f("No stop signs found for %1$s", region));
                    }
                    if (temp.exists()) temp.delete();
                    db = SQLiteDatabase.openOrCreateDatabase(temp, null);
                    db.execSQL("CREATE TABLE stop_signs (id INTEGER PRIMARY KEY, lat_e6 INTEGER NOT NULL, lon_e6 INTEGER NOT NULL)");
                    db.execSQL("CREATE TABLE meta (key TEXT PRIMARY KEY, value TEXT)");
                    db.beginTransaction();
                    try {
                        for (int i = 0; i < elements.length(); i++) {
                            JSONObject element = elements.optJSONObject(i);
                            if (element == null || !"node".equals(element.optString("type"))) continue;
                            double lat = element.optDouble("lat", Double.NaN);
                            double lon = element.optDouble("lon", Double.NaN);
                            if (!(lat >= -90.0 && lat <= 90.0 && lon >= -180.0 && lon <= 180.0)) continue;
                            db.execSQL("INSERT OR IGNORE INTO stop_signs (id, lat_e6, lon_e6) VALUES (?,?,?)",
                                    new Object[] {element.optLong("id", i + 1), Math.round(lat * 1e6), Math.round(lon * 1e6)});
                            count++;
                        }
                        db.setTransactionSuccessful();
                    } finally {
                        db.endTransaction();
                    }
                    if (count <= 0) throw new UserError(Tr.f("No stop signs found for %1$s", region));
                    db.execSQL("CREATE INDEX idx_stop_signs_lat_lon ON stop_signs(lat_e6, lon_e6)");
                    String date = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new java.util.Date());
                    String[][] meta = {
                            {"source", "overpass"},
                            {"source_date", date},
                            {"license", "ODbL-1.0"},
                            {"attribution", "OpenStreetMap contributors"},
                            {"region", region},
                            {"nodes", String.valueOf(count)}
                    };
                    for (String[] row : meta) {
                        db.execSQL("INSERT INTO meta (key, value) VALUES (?,?)", row);
                    }
                    db.close();
                    db = null;
                    ok = installTemp(app, temp, region, count, "fetched");
                    message = ok ? Tr.f("Fetched %1$d stop signs for %2$s", count, region)
                            : Tr.f("Could not install stop signs for %1$s", region);
                } catch (UserError e) {
                    message = e.getMessage();
                } catch (Throwable t) {
                    message = Tr.t("Stop sign fetch failed");
                    Log.w(TAG, "stop signs: fetch failed", t);
                } finally {
                    if (db != null) {
                        try {
                            db.close();
                        } catch (Throwable ignored) {
                        }
                    }
                    if (temp.exists()) {
                        try {
                            temp.delete();
                        } catch (Throwable ignored) {
                        }
                    }
                }
                if (done != null) done.done(ok, count, message);
            }
        }, "StopSignsFetch").start();
    }

    private static String escapeQuery(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String areaQuery(String region, boolean englishName) {
        String escaped = escapeQuery(region);
        String filter = englishName
                ? "\"name:en\"=\"" + escaped + "\"][admin_level=2"
                : "name=\"" + escaped + "\"";
        return "[out:json][timeout:30];area[" + filter + "]->.a;node[\"highway\"=\"stop\"](area.a);out body;";
    }

    private static byte[] downloadQuery(String query) throws IOException {
        String[] endpoints = {
                "https://overpass.openstreetmap.fr/api/interpreter",
                "https://overpass-api.de/api/interpreter",
                "https://overpass.kumi.systems/api/interpreter",
                "https://overpass.private.coffee/api/interpreter"
        };
        IOException last = null;
        for (String endpoint : endpoints) {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(endpoint + "?data=" + URLEncoder.encode(query, "UTF-8"));
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(35000);
                connection.setRequestProperty("User-Agent", "ForsighWazePatches/0.30");
                connection.setRequestProperty("Accept", "application/json");
                int code = connection.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) throw new IOException("Overpass HTTP " + code);
                InputStream in = connection.getInputStream();
                try {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n, total = 0;
                    while ((n = in.read(buf)) > 0) {
                        total += n;
                        if (total > 16 * 1024 * 1024) throw new IOException("Overpass reply too large");
                        out.write(buf, 0, n);
                    }
                    byte[] bytes = out.toByteArray();
                    if (bytes.length == 0 || bytes[0] != '{') throw new IOException("Overpass did not return JSON");
                    return bytes;
                } finally {
                    in.close();
                }
            } catch (IOException e) {
                last = e;
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
        throw last == null ? new IOException("Overpass unavailable") : last;
    }

    /**
     * Stop-sign coordinates in a box, nearest to the box centre first:
     * {lat_e6, lon_e6}. Empty when the switch is off, the pack is missing or the
     * query fails.
     */
    public static List<int[]> inBox(double minLat, double minLon, double maxLat, double maxLon, int limit) {
        List<int[]> out = new ArrayList<>();
        if (limit <= 0 || !(minLat <= maxLat) || !(minLon <= maxLon)) return out;
        Context context = Contexts.app();
        if (context == null || !enabled(context)) return out;
        SQLiteDatabase db = ensureDatabase(context);
        if (db == null) return out;
        int latMin = (int) Math.floor(minLat * 1e6);
        int latMax = (int) Math.ceil(maxLat * 1e6);
        int lonMin = (int) Math.floor(minLon * 1e6);
        int lonMax = (int) Math.ceil(maxLon * 1e6);
        int queryLimit = Math.max(1, Math.min(1000, limit * QUERY_FACTOR));
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT lat_e6, lon_e6 FROM stop_signs WHERE lat_e6 >= ? AND lat_e6 <= ? " +
                            "AND lon_e6 >= ? AND lon_e6 <= ? LIMIT ?",
                    new String[] {String.valueOf(latMin), String.valueOf(latMax),
                            String.valueOf(lonMin), String.valueOf(lonMax), String.valueOf(queryLimit)});
            while (cursor.moveToNext()) {
                out.add(new int[] {cursor.getInt(0), cursor.getInt(1)});
            }
        } catch (Throwable t) {
            Log.w(TAG, "stop signs: query failed", t);
            return new ArrayList<>();
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();
                } catch (Throwable ignored) {
                }
            }
        }
        final double centerLat = (minLat + maxLat) / 2.0;
        final double centerLon = (minLon + maxLon) / 2.0;
        final double cos = Math.max(0.1, Math.cos(Math.toRadians(centerLat)));
        Collections.sort(out, new Comparator<int[]>() {
            @Override
            public int compare(int[] a, int[] b) {
                double da = distance(a[0] - centerLat * 1e6, (a[1] - centerLon * 1e6) * cos);
                double db = distance(b[0] - centerLat * 1e6, (b[1] - centerLon * 1e6) * cos);
                return Double.compare(da, db);
            }
        });
        if (out.size() > limit) return new ArrayList<>(out.subList(0, limit));
        return out;
    }

    private static double distance(double dLat, double dLon) {
        return dLat * dLat + dLon * dLon;
    }

    private static SQLiteDatabase ensureDatabase(Context context) {
        SQLiteDatabase current = database;
        if (current != null && current.isOpen()) return current;
        synchronized (LOCK) {
            if (database != null && database.isOpen()) return database;
            if (failed && System.currentTimeMillis() - lastFailMs < 30_000L) return null;
            File target = packFile(context, FILE_NAME);
            try {
                String installed = ForsighSettings.text(context, PREFS_VERSION, "");
                boolean custom = installed.startsWith(CUSTOM_PREFIX);
                if (target.isFile() && (target.length() == 0L || !custom)) {
                    // Drop a pack left by an older build that still embedded a stock region.
                    target.delete();
                    ForsighSettings.setText(context, PREFS_VERSION, "");
                    ForsighSettings.setText(context, PREFS_REGION, "");
                }
                if (!target.isFile() || target.length() == 0L) {
                    Log.i(TAG, "stop signs: no pack yet");
                    return null;
                }
                database = SQLiteDatabase.openDatabase(target.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
                failed = false;
                Log.i(TAG, "stop signs: pack ready (" + target.length() + " bytes)");
                return database;
            } catch (Throwable t) {
                failed = true;
                lastFailMs = System.currentTimeMillis();
                Log.w(TAG, "stop signs: pack unavailable", t);
                return null;
            }
        }
    }
}
