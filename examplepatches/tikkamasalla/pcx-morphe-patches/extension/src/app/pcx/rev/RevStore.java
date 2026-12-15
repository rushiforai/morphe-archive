package app.pcx.rev;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONObject;

/**
 * On-device cache in the app's private files dir (pcxrev12/): one JSON file per PC product code for the merged outside lookup (including "no match"),
 * and zero.tsv with the product codes known to be Zero Sugar / Diet. Entries live 14 days. Nothing here ever leaves the device.
 */
final class RevStore {
    private RevStore() {}

    static final long TTL = 14L * 24 * 3600 * 1000;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static volatile Context app;
    private static volatile boolean pruned;
    /** code -> {kind, timestamp}; kind is RevMatch.ZERO or DIET. */
    private static final ConcurrentHashMap<String, long[]> ZERO = new ConcurrentHashMap<>();
    private static volatile boolean zeroLoaded;

    static void init(Context c) {
        if (c != null && app == null) app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
    }

    static Context ctx() {
        if (app == null) {
            try {
                Object a = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
                if (a instanceof Context) app = (Context) a;
            } catch (Throwable ignored) {
            }
        }
        return app;
    }

    private static volatile boolean oldGone;
    /** Parsed results of this process (code -> result), so tiles are checked without touching the disk. */
    private static final ConcurrentHashMap<String, RevResult> MEM = new ConcurrentHashMap<>();

    private static File dir() {
        Context c = ctx();
        if (c == null) return null;
        // pcxrev12: results kept by earlier versions (pcxrev .. pcxrev11; pcxrev10 holds results fetched before the review files grew; pcxrev7 holds review files cut at 10 reviews, pcxrev8 was matched by the older index rule, pcxrev9 was also the name of a test build's cache; pcxrev11 holds results without the exact-code mirror) are dropped, so every product is looked up again;
        // the brand listings and the Google wall file of the old ChickAdvisor lookup go with them
        if (!oldGone) {
            oldGone = true;
            for (String o : new String[] {"pcxrev", "pcxrev2", "pcxrev3", "pcxrev4", "pcxrev5", "pcxrev6", "pcxrev7", "pcxrev8", "pcxrev9", "pcxrev10", "pcxrev11"}) {
                File old = new File(c.getFilesDir(), o);
                File[] fs = old.listFiles();
                if (fs != null) for (File f : fs) f.delete();
                old.delete();
            }
            File[] top = c.getFilesDir().listFiles();
            if (top != null) for (File f : top) if (f.getName().startsWith("pcxrev-brand-") || f.getName().equals("pcxrev-wall-cse.txt")) f.delete();
        }
        File d = new File(c.getFilesDir(), "pcxrev12");
        if (!d.isDirectory() && !d.mkdirs()) return null;
        return d;
    }

    private static String safe(String code) {
        return code.replaceAll("[^A-Za-z0-9_-]", "_");
    }

    static RevResult get(String code) {
        try {
            if (code == null) return null;
            RevResult m = MEM.get(code);
            if (m != null && System.currentTimeMillis() - m.ts <= TTL) return m;
            File d = dir();
            if (d == null) return null;
            File f = new File(d, safe(code) + ".json");
            if (!f.isFile()) return null;
            RevResult r = RevResult.fromJson(new JSONObject(read(f)));
            if (System.currentTimeMillis() - r.ts > TTL) return null;
            if (MEM.size() > 400) MEM.clear();
            MEM.put(code, r);
            return r;
        } catch (Throwable t) {
            return null;
        }
    }

    static void put(RevResult r) {
        try {
            if (MEM.size() > 400) MEM.clear();
            MEM.put(r.code, r);
            RevTiles.forget(r.code);
            File d = dir();
            if (d == null) return;
            write(new File(d, safe(r.code) + ".json"), r.toJson().toString());
            prune(d);
        } catch (Throwable ignored) {
        }
    }

    /** Small state file next to (not inside) the result dir, so clearing the results keeps it. Null when missing. */
    static String readMisc(String name) {
        try {
            Context c = ctx();
            File f = c == null ? null : new File(c.getFilesDir(), name);
            return f != null && f.isFile() ? read(f).trim() : null;
        } catch (Throwable t) {
            return null;
        }
    }

    static void writeMisc(String name, String s) {
        try {
            Context c = ctx();
            if (c != null) write(new File(c.getFilesDir(), name), s);
        } catch (Throwable ignored) {
        }
    }

    /** Once per process: delete result files older than the TTL. */
    private static void prune(File d) {
        if (pruned) return;
        pruned = true;
        File[] fs = d.listFiles();
        if (fs == null) return;
        long now = System.currentTimeMillis();
        for (File f : fs) if (f.getName().endsWith(".json") && now - f.lastModified() > TTL) f.delete();
    }

    static String read(File f) throws Exception {
        FileInputStream in = new FileInputStream(f);
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(in, UTF8));
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[8192];
            int n;
            while ((n = br.read(buf)) > 0) sb.append(buf, 0, n);
            return sb.toString();
        } finally {
            in.close();
        }
    }

    static void write(File f, String s) throws Exception {
        File tmp = new File(f.getPath() + ".tmp");
        FileOutputStream out = new FileOutputStream(tmp);
        try {
            OutputStreamWriter w = new OutputStreamWriter(out, UTF8);
            w.write(s);
            w.flush();
        } finally {
            out.close();
        }
        if (!tmp.renameTo(f)) {
            f.delete();
            tmp.renameTo(f);
        }
    }

    // ---- zero / diet product codes ----

    private static void loadZero() {
        if (zeroLoaded) return;
        synchronized (ZERO) {
            if (zeroLoaded) return;
            try {
                File d = dir();
                if (d == null) return;
                File f = new File(d, "zero.tsv");
                if (f.isFile()) {
                    long now = System.currentTimeMillis();
                    for (String line : read(f).split("\n")) {
                        String[] p = line.split("\t");
                        if (p.length < 3) continue;
                        long ts = Long.parseLong(p[2]);
                        if (now - ts <= TTL) ZERO.put(p[0], new long[] {Long.parseLong(p[1]), ts});
                    }
                }
                zeroLoaded = true;
            } catch (Throwable ignored) {
                zeroLoaded = true;
            }
        }
    }

    /** RevMatch.ZERO, DIET, or REG when the code is not known as zero sugar. Refreshes the entry's age when it is used. */
    static int zero(String code) {
        if (code == null || ctx() == null) return RevMatch.REG;
        loadZero();
        long[] e = ZERO.get(code);
        if (e == null) return RevMatch.REG;
        long now = System.currentTimeMillis();
        if (now - e[1] > TTL) {
            ZERO.remove(code);
            return RevMatch.REG;
        }
        return (int) e[0];
    }

    /** Records the product page's verdict for the code (REG forgets it). Written to disk on every change (a few lines). */
    static void zeroPut(String code, int kind) {
        if (code == null || ctx() == null) return;
        loadZero();
        long[] old = ZERO.get(code);
        boolean changed;
        if (kind == RevMatch.REG) {
            changed = ZERO.remove(code) != null;
        } else {
            ZERO.put(code, new long[] {kind, System.currentTimeMillis()});
            changed = old == null || old[0] != kind || System.currentTimeMillis() - old[1] > 24L * 3600 * 1000;
        }
        if (changed) saveZeroSoon();
    }

    private static synchronized void saveZeroSoon() {
        try {
            File d = dir();
            if (d == null) return;
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, long[]> e : ZERO.entrySet()) {
                sb.append(e.getKey()).append('\t').append(e.getValue()[0]).append('\t').append(e.getValue()[1]).append('\n');
            }
            write(new File(d, "zero.tsv"), sb.toString());
        } catch (Throwable ignored) {
        }
    }
}
