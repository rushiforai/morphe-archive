package io.github.forsigh.waze.extension.audioapps.radars;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Imports a Lufop "Zones de danger EU ASC" zip: choose it from the Lufop row ({@link SourceRows}), open it
 * with Waze or share it to Waze, and its points are added to the speed-camera map and alerts, next to Radarbot's.
 *
 * Every .asc file in the zip is one category of one country, named like FRFixeFR50.asc
 * (country, category, limit); each line is {@code lon, lat, "label"}.
 *
 * The points are kept as lufop.txt, one "lat6;lon6;limit;type" line each, in a folder of their own
 * (app_forsigh_lufop): Waze empties its files folder when its version changes, so a Waze or patch
 * update keeps the import. The next import replaces it.
 */
public final class LufopImportActivity extends Activity {
    private static final String TAG = "ForsighLufop";
    static final String CACHE = "lufop.txt";
    /** Started from the settings row: ask for the file first. */
    static final String PICK = "io.github.forsigh.lufop.PICK";

    /** The imported points, read once from lufop.txt; null until read. */
    private static List<int[]> rows;

    /**
     * The one hook in Forsigh's code: Radars.rebuild() calls this with a copy of its per-country
     * Radarbot rows, and the Lufop points join them as one more "country". A Lufop point next to a
     * Radarbot one is left out here, so rebuild()'s merge never changes a Radarbot camera's type,
     * limit or position: Lufop only adds the cameras Radarbot does not have.
     */
    public static void addTo(Map<String, List<int[]>> rb) {
        try {
            List<int[]> extra = notIn(rows(), rb.values());
            if (!extra.isEmpty()) rb.put("lufop", extra);
            Log.i(TAG, "lufop: " + extra.size() + " points added, Radarbot rows untouched");
        } catch (Throwable t) { // never at the expense of Radarbot's cameras, or of Waze
            Log.w(TAG, "lufop left out", t);
        }
    }

    /** Whether there is anything to show before (or without) Radarbot's own data. */
    public static boolean hasPoints() {
        return !rows().isEmpty();
    }

    /** Rebuild() merges two points up to 40 m apart; a little more, so none of ours is ever merged. */
    private static final double NEAR_M = 45;
    /** Grid cell in microdegrees of latitude (about 111 m). */
    private static final int CELL = 1000;

    /** The points of {@code mine} farther than {@link #NEAR_M} from every one of {@code theirs}. Pure. */
    static List<int[]> notIn(List<int[]> mine, Collection<List<int[]>> theirs) {
        if (mine.isEmpty()) return mine;
        HashMap<Long, List<int[]>> grid = new HashMap<>();
        for (List<int[]> rows : theirs) {
            for (int[] r : rows) {
                long k = cell(Math.floorDiv(r[0], CELL), Math.floorDiv(r[1], CELL));
                List<int[]> l = grid.get(k);
                if (l == null) grid.put(k, l = new ArrayList<>(2));
                l.add(r);
            }
        }
        List<int[]> out = new ArrayList<>();
        for (int[] m : mine) {
            if (!near(m, grid)) out.add(m);
        }
        return out;
    }

    private static boolean near(int[] m, HashMap<Long, List<int[]>> grid) {
        double cos = Math.max(0.05, Math.cos(Math.toRadians(m[0] / 1e6)));
        int reach = (int) Math.ceil(NEAR_M / (CELL * 0.11132 * cos)); // cells to look at, east and west
        int y = Math.floorDiv(m[0], CELL), x = Math.floorDiv(m[1], CELL);
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -reach; dx <= reach; dx++) {
                List<int[]> l = grid.get(cell(y + dy, x + dx));
                if (l == null) continue;
                for (int[] r : l) {
                    double north = (r[0] - m[0]) * 0.11132, east = (r[1] - m[1]) * 0.11132 * cos;
                    if (north * north + east * east <= NEAR_M * NEAR_M) return true;
                }
            }
        }
        return false;
    }

    private static long cell(int y, int x) {
        return ((long) y << 32) ^ (x & 0xffffffffL);
    }

    private static synchronized List<int[]> rows() {
        if (rows != null) return rows;
        List<int[]> out = new ArrayList<>();
        takeDropped();
        try {
            File f = file(Contexts.app());
            if (f.length() > 0) {
                try (BufferedReader r = new BufferedReader(new InputStreamReader(
                        new java.io.FileInputStream(f), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = r.readLine()) != null) {
                        String[] p = line.split(";");
                        if (p.length < 4) continue;
                        out.add(new int[] {Integer.parseInt(p[0]), Integer.parseInt(p[1]),
                                Integer.parseInt(p[2]), Integer.parseInt(p[3]), RadarExtras.LUFOP, -1});
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "lufop.txt unreadable", t);
        }
        rows = out;
        return out;
    }

    /** A zip left by the computer (ordi/) in Android/data/com.waze/files: imported at the next start, then deleted. */
    private static void takeDropped() {
        try {
            Context app = Contexts.app();
            File zip = new File(app.getExternalFilesDir(null), "lufop.zip");
            if (!zip.isFile()) return;
            try {
                importZip(app, new java.io.FileInputStream(zip), new TreeMap<String, Integer>());
            } finally {
                //noinspection ResultOfMethodCallIgnored
                zip.delete();
            }
        } catch (Throwable t) { // the zones already there stay
            Log.w(TAG, "dropped zip not imported", t);
        }
    }

    /** After an import: drop the cached points and have Radars redraw (rebuild() reads them again). */
    private static void reload() {
        synchronized (LufopImportActivity.class) {
            rows = null;
        }
        Radars.rebuild();
        SourceRows.refresh();
    }

    /** Where the imported points live; outside the files folder Waze clears on updates. */
    static File file(Context context) {
        return new File(context.getDir("forsigh_lufop", Context.MODE_PRIVATE), CACHE);
    }
    private static final int MAX_POINTS = 500_000;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!PICK.equals(getIntent().getAction())) {
            read(uriOf(getIntent()));
        } else if (state == null) {
            try {
                startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("*/*")
                        .addCategory(Intent.CATEGORY_OPENABLE), 1);
            } catch (Throwable t) {
                read(null);
            }
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (result == RESULT_OK && data != null) read(data.getData());
        else finish();
    }

    private void read(Uri uri) {
        final Context app = getApplicationContext();
        final InputStream zip;
        try { // here and not in the thread: the right to read the file ends with this activity
            zip = getContentResolver().openInputStream(uri);
        } catch (Throwable t) {
            toast(app, BlitzerSettings.text("Lufop: no file received", "Lufop : aucun fichier reçu"));
            finish();
            return;
        }
        importFrom(app, zip);
        finish();
    }

    /** Reads the zip in the background, says what came of it, and redraws the cameras. */
    static void importFrom(final Context app, final InputStream zip) {
        toast(app, BlitzerSettings.text("Lufop: reading the file…", "Lufop : lecture du fichier…"));
        new Thread(new Runnable() {
            @Override
            public void run() {
                String message;
                try {
                    TreeMap<String, Integer> perCountry = new TreeMap<>();
                    int n = importZip(app, zip, perCountry);
                    message = n == 0
                            ? BlitzerSettings.text("Lufop: no cameras in this file. It takes the zip \"Zones de danger EU ASC\".",
                            "Lufop : aucun radar dans ce fichier. Il faut le zip « Zones de danger EU ASC ».")
                            : "Lufop: " + n + BlitzerSettings.text(" zones imported ", " zones importées ") + perCountry.keySet();
                    if (n > 0) reload();
                } catch (Throwable t) {
                    Log.w(TAG, "import failed", t);
                    message = BlitzerSettings.text("Lufop: the file could not be read (", "Lufop : fichier illisible (")
                            + t.getClass().getSimpleName() + ")";
                }
                toast(app, message);
            }
        }, "LufopImport").start();
    }

    private static Uri uriOf(Intent intent) {
        if (intent == null) return null;
        if (Intent.ACTION_SEND.equals(intent.getAction())) {
            Object extra = intent.getParcelableExtra(Intent.EXTRA_STREAM);
            return extra instanceof Uri ? (Uri) extra : null;
        }
        return intent.getData();
    }

    static void toast(final Context context, final String text) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(context, text, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Reads the zip, writes lufop.txt, returns the number of points kept. */
    static int importZip(Context context, InputStream raw, TreeMap<String, Integer> perCountry) throws Exception {
        File out = file(context);
        File tmp = new File(out.getPath() + ".tmp");
        int kept = 0;
        long made = 0;
        try (ZipInputStream zip = new ZipInputStream(raw);
             Writer w = new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8)) {
            ZipEntry e;
            while ((e = zip.getNextEntry()) != null && kept < MAX_POINTS) {
                if (e.isDirectory()) continue;
                String name = e.getName();
                name = name.substring(name.lastIndexOf('/') + 1);
                if (!name.toLowerCase(Locale.ROOT).endsWith(".asc") || name.length() < 7) continue;
                String cc = name.substring(0, 2).toUpperCase(Locale.ROOT);
                String base = name.substring(2, name.length() - 4);
                int type = typeOf(base);
                if (type == SKIP) continue;
                int limit = limitOf(base);
                made = Math.max(made, e.getTime());
                // not closed: closing the reader would close the zip stream
                BufferedReader r = new BufferedReader(new InputStreamReader(zip, StandardCharsets.ISO_8859_1));
                String line;
                while ((line = r.readLine()) != null && kept < MAX_POINTS) {
                    String[] f = line.split(",", 3);
                    if (f.length < 2) continue;
                    try {
                        double lon = Double.parseDouble(f[0].trim());
                        double lat = Double.parseDouble(f[1].trim());
                        if (lat < -90 || lat > 90 || lon < -180 || lon > 180 || (lat == 0 && lon == 0)) continue;
                        w.write(Math.round(lat * 1e6) + ";" + Math.round(lon * 1e6) + ";" + limit + ";" + type + "\n");
                        kept++;
                        Integer c = perCountry.get(cc);
                        perCountry.put(cc, c == null ? 1 : c + 1);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        if (kept == 0) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return 0;
        }
        //noinspection ResultOfMethodCallIgnored
        out.delete();
        if (!tmp.renameTo(out)) throw new java.io.IOException("rename failed");
        //noinspection ResultOfMethodCallIgnored
        if (made > 0) out.setLastModified(made); // the row gives the age of Lufop's data, not of the import
        Log.i(TAG, "imported " + kept + " " + perCountry);
        return kept;
    }

    private static final int SKIP = -2;

    /** Lufop category (file name without the country) to a Radarbot type index; SKIP for trucks only. */
    private static int typeOf(String base) {
        String b = base.toLowerCase(Locale.ROOT);
        String t;
        if (b.contains("poidlourd") || b.contains("poidslourd")) return SKIP;
        else if (b.contains("feurouge")) t = "S";
        else if (b.contains("troncon")) t = "SC";
        else if (b.contains("tunnel")) t = "U";
        else if (b.contains("passageniveau")) t = "PN";
        else if (b.contains("mobile")) t = "ME";
        else if (b.contains("chantier") || b.contains("temporaire")) t = "FT";
        else t = "F";
        for (int i = 0; i < Radars.TYPES.length; i++) {
            if (Radars.TYPES[i].equals(t)) return i;
        }
        return -1;
    }

    /** Trailing digits of the category name: FixeFR50 -> 50; 0 when absent or not a speed. */
    private static int limitOf(String base) {
        int end = base.length(), start = end;
        while (start > 0 && Character.isDigit(base.charAt(start - 1))) start--;
        if (start == end || end - start > 3) return 0;
        int v = Integer.parseInt(base.substring(start, end));
        return v >= 5 && v <= 200 ? v : 0;
    }
}
