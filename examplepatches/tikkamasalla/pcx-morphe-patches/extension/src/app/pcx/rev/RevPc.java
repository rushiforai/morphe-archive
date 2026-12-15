package app.pcx.rev;

import android.content.Context;
import android.util.Log;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * The exact-code review mirror (per-product files keyed by the PC product code, no name matching).
 * The star numbers for tiles and the product-page row come from the index
 * (raw.githubusercontent.com/tikkamasalla/ca-grocery-reviews/main/index/pc-index.json.gz, one entry
 * {code: [avg, count]} per code that has a file): loaded once in a background thread, kept on disk and
 * refreshed every 24 h. A tile whose code the index lists shows those stars first; only when the code
 * is absent does the ChickAdvisor name match answer. The review texts of a listed product are its own
 * file (pc/&lt;first 2 characters&gt;/&lt;code&gt;.json.gz: merged average, count, per-star counts and up
 * to 300 reviews, already containing the Loblaw and ChickAdvisor texts), fetched when the lookup or
 * the sheet needs it. A code without a file (HTTP 404) is remembered for 24 h, so it is not asked
 * again until then.
 */
final class RevPc extends RevSource {
    private static final String TAG = "PCXREV";
    static final String MIRROR = "https://raw.githubusercontent.com/tikkamasalla/ca-grocery-reviews/main/pc/";
    static final String INDEX_URL = "https://raw.githubusercontent.com/tikkamasalla/ca-grocery-reviews/main/index/pc-index.json.gz";
    /** A code answered 404 is not asked again before this long. */
    static final long MISS_TTL = 24L * 3600 * 1000;
    /** The on-disk index copy is used without a request while younger than this; then it is fetched again. */
    static final long INDEX_TTL = 24L * 3600 * 1000;

    RevPc() {
        super('p', RevNet.GITHUB);
    }

    /** Any product with a code (the folder is its first two characters). */
    @Override boolean eligible(RevMatch.Prod p) {
        return p.code != null && p.code.length() >= 2;
    }

    /** The folder of a code in the mirror: its first two characters, case kept. */
    static String folder(String code) {
        return code.substring(0, 2);
    }

    /** Codes that answered 404 (no file), with the time of the answer. */
    private static final ConcurrentHashMap<String, Long> NOMATCH = new ConcurrentHashMap<>();

    @Override RevResult.Src find(RevMatch.Prod p) throws Exception {
        if (!eligible(p)) return null;
        Long t = NOMATCH.get(p.code);
        if (t != null && System.currentTimeMillis() - t.longValue() < MISS_TTL) return null;
        if (NOMATCH.size() > 4000) NOMATCH.clear();
        RevResult.Src s;
        try {
            byte[] gz = RevNet.fetchBytes(RevNet.GITHUB, MIRROR + folder(p.code) + "/" + p.code + ".json.gz", "application/octet-stream,*/*;q=0.5");
            s = parseMirror(gz);
        } catch (java.io.IOException e) {
            if ("HTTP 404".equals(e.getMessage())) {
                NOMATCH.put(p.code, Long.valueOf(System.currentTimeMillis()));
                Log.d(TAG, "nomatch p " + p.code + " (no file)");
                return null;
            }
            throw e;
        }
        if (s == null || s.count < 1) return null;
        s.id = id;
        s.detail = true;
        s.detailTs = System.currentTimeMillis();
        Log.d(TAG, "match p " + p.code + " " + s.avg + " (" + s.count + ")");
        return s;
    }

    /** The review texts: the product's own mirror file (the lookup already brings it; the sheet refills it for an index-only answer). */
    @Override void detail(RevResult.Src s) throws Exception {
        RevResult.Src got;
        try {
            byte[] gz = RevNet.fetchBytes(RevNet.GITHUB, MIRROR + folder(s.key) + "/" + s.key + ".json.gz", "application/octet-stream,*/*;q=0.5");
            got = parseMirror(gz);
        } catch (java.io.IOException e) {
            if ("HTTP 404".equals(e.getMessage())) {
                NOMATCH.put(s.key, Long.valueOf(System.currentTimeMillis()));
                s.reviews.clear();
                s.detail = true;
                s.detailTs = System.currentTimeMillis();
                return;
            }
            throw e;
        }
        if (got == null) throw new java.io.IOException("no review data");
        s.avg = got.avg;
        s.count = got.count;
        s.hist = got.hist;
        s.reviews.clear();
        s.reviews.addAll(got.reviews);
        s.detail = true;
        s.detailTs = System.currentTimeMillis();
    }

    /** A per-product mirror file (gzip JSON: code, avg, count, dist[5], reviews[{rating, title, body, author, date, lang}]). */
    static RevResult.Src parseMirror(byte[] gz) throws Exception {
        InputStream in = new GZIPInputStream(new ByteArrayInputStream(gz));
        ByteArrayOutputStream bo = new ByteArrayOutputStream(gz.length * 4);
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
        JSONObject j = new JSONObject(new String(bo.toByteArray(), "UTF-8"));
        RevResult.Src s = new RevResult.Src();
        s.id = 'p';
        s.key = str(j, "code");
        s.avg = j.optDouble("avg", 0);
        s.count = j.optInt("count", 0);
        JSONArray dist = j.optJSONArray("dist");
        for (int i = 0; i < 5 && dist != null && i < dist.length(); i++) {
            int v = dist.optInt(i);
            if (v > 0) s.hist[i + 1] = v;
        }
        JSONArray rv = j.optJSONArray("reviews");
        for (int i = 0; rv != null && i < rv.length(); i++) {
            JSONObject o = rv.optJSONObject(i);
            if (o == null) continue;
            RevResult.Review x = new RevResult.Review();
            x.stars = (int) Math.round(o.optDouble("rating", 0));
            x.title = str(o, "title").trim();
            x.text = str(o, "body").trim();
            x.time = time(str(o, "date"));
            x.who = str(o, "author").trim();
            if (x.stars < 1 || x.stars > 5 || (x.title.isEmpty() && x.text.isEmpty())) continue;
            s.reviews.add(x);
        }
        return s;
    }

    // ---- the pc index (code -> [avg, count]) ----

    /** The loaded index (null until loaded); read without locking, replaced as a whole. */
    private static volatile HashMap<String, double[]> INDEX;
    private static volatile long loadedAt = -1;
    private static volatile boolean loading;

    static boolean loaded() {
        return INDEX != null;
    }

    /** Starts the index load once (a tile or product page that needs it calls this; a low-priority thread of its own does the work, never the main thread or the thread that parses network responses). */
    static void ensure() {
        if (INDEX != null && System.currentTimeMillis() - loadedAt < INDEX_TTL) return;
        synchronized (RevPc.class) {
            if (loading) return;
            if (INDEX != null && System.currentTimeMillis() - loadedAt < INDEX_TTL) return;
            loading = true;
        }
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                loadIndex();
            }
        }, "pcx-rev-pcindex");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    /** Average and count for the code from the loaded index, or null (not loaded, or no file for the code). */
    static double[] stars(String code) {
        HashMap<String, double[]> m = INDEX;
        if (m == null || code == null) return null;
        double[] v = m.get(code);
        return v != null && v[1] >= 1 ? v : null;
    }

    private static File idxFile() {
        Context c = RevStore.ctx();
        return c == null ? null : new File(c.getFilesDir(), "pcxrev-pc-index.json.gz");
    }

    private static File idxTsFile() {
        Context c = RevStore.ctx();
        return c == null ? null : new File(c.getFilesDir(), "pcxrev-pc-index-ts.txt");
    }

    private static byte[] readBytes(File f) throws Exception {
        FileInputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream((int) Math.min(f.length(), 8 * 1024 * 1024));
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            return bo.toByteArray();
        } finally {
            in.close();
        }
    }

    private static void loadIndex() {
        try {
            File f = idxFile();
            long now = System.currentTimeMillis();
            // a fresh disk copy answers without a request
            if (f != null && f.isFile()) {
                long ts = readTs();
                if (now - ts < INDEX_TTL) {
                    try {
                        HashMap<String, double[]> m = parseIndex(readBytes(f));
                        INDEX = m;
                        loadedAt = System.currentTimeMillis();
                        Log.d(TAG, "pc index from disk: " + m.size() + " codes");
                        PcxRev.indexReady();
                        return;
                    } catch (Exception e) {
                        Log.w(TAG, "pc index disk copy unreadable: " + e);
                    }
                }
            }
            try {
                byte[] gz = RevNet.fetchBytes(RevNet.GITHUB, INDEX_URL, "application/octet-stream,*/*;q=0.5");
                HashMap<String, double[]> m = parseIndex(gz);
                INDEX = m;
                loadedAt = System.currentTimeMillis();
                if (f != null) {
                    try {
                        FileOutputStream out = new FileOutputStream(f);
                        try {
                            out.write(gz);
                        } finally {
                            out.close();
                        }
                        RevStore.writeMisc("pcxrev-pc-index-ts.txt", String.valueOf(System.currentTimeMillis()));
                    } catch (Exception e) {
                        Log.w(TAG, "pc index disk save failed: " + e);
                    }
                }
                Log.d(TAG, "pc index loaded: " + m.size() + " codes");
                PcxRev.indexReady();
            } catch (Exception e) {
                Log.w(TAG, "pc index fetch failed: " + e);
                // a stale disk copy still answers
                if (f != null && f.isFile()) {
                    try {
                        HashMap<String, double[]> m = parseIndex(readBytes(f));
                        INDEX = m;
                        loadedAt = System.currentTimeMillis();
                        Log.d(TAG, "pc index from stale disk copy: " + m.size() + " codes");
                        PcxRev.indexReady();
                    } catch (Exception e2) {
                        loadedAt = System.currentTimeMillis();
                    }
                } else {
                    loadedAt = System.currentTimeMillis();
                }
            }
        } finally {
            synchronized (RevPc.class) {
                loading = false;
            }
        }
    }

    private static long readTs() {
        try {
            String s = RevStore.readMisc("pcxrev-pc-index-ts.txt");
            return s == null ? 0 : Long.parseLong(s.trim());
        } catch (Throwable t) {
            return 0;
        }
    }

    /** The index file (gzip JSON object {code: [avg, count]}). */
    static HashMap<String, double[]> parseIndex(byte[] gz) throws Exception {
        InputStream in = new GZIPInputStream(new ByteArrayInputStream(gz));
        ByteArrayOutputStream bo = new ByteArrayOutputStream(Math.min(gz.length * 4, 8 * 1024 * 1024));
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
        JSONObject j = new JSONObject(new String(bo.toByteArray(), "UTF-8"));
        HashMap<String, double[]> m = new HashMap<>(Math.max(16, j.length() * 2));
        Iterator<String> ks = j.keys();
        while (ks.hasNext()) {
            String k = ks.next();
            JSONArray a = j.optJSONArray(k);
            if (a != null && a.length() >= 2) m.put(k, new double[] {a.optDouble(0), a.optDouble(1)});
        }
        return m;
    }

    /** Test hook: the parsed reviews of a mirror file (used by the Oracle proof check through the desktop harness). */
    static ArrayList<RevResult.Review> reviewsOf(byte[] gz) throws Exception {
        return parseMirror(gz).reviews;
    }
}
