package app.pcx.rev;

import android.util.Log;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayDeque;

/**
 * Plain HTTP for the outside sources, one Gate each (the GitHub mirror of ChickAdvisor reviews, ChickAdvisor itself as its fallback, canadagroceryreviews.ca, Costco, Walmart). Sends only the product text in the URL and a normal mobile Chrome user agent: no
 * cookies, no account, no device id. Rules every request goes through:
 *  - spacing per source: at least 3 s between two requests to the same site;
 *  - a wall answer (HTTP 403, 429, 307, 412, 503, or a page without data) pauses THAT source for 15 minutes, doubling (30 min, 1 h, 2 h at
 *    most) for every further wall within 6 hours; the pause is kept in a file and survives app restarts. While a source is paused its requests
 *    are not made and its callers skip it without any message;
 *  - background requests (prefetch) together at most 60 an hour (kept in a file too).
 */
final class RevNet {
    private RevNet() {}

    private static final String TAG = "PCXREV";
    static final String UA = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";
    private static final int TIMEOUT_MS = 6000;
    private static final int MAX_CHARS = 4 * 1024 * 1024;

    /** Who is asking: the product page being looked at, the prefetch of tiles, or the name index crawl. */
    static final int PAGE = 0, PREFETCH = 1;
    private static final ThreadLocal<Integer> ORIGIN = new ThreadLocal<>();
    static final int HOURLY = 60;
    static final long PAGE_GAP_MS = 3000, BACKGROUND_GAP_MS = 3000, HOUR_MS = 3600L * 1000;
    private static final ArrayDeque<Long> SPENT = new ArrayDeque<>();
    private static boolean spentLoaded;

    static void origin(int o) {
        ORIGIN.set(o);
    }

    static int origin() {
        Integer o = ORIGIN.get();
        return o == null ? PAGE : o;
    }

    /** One outside source's connection state. */
    static final class Gate {
        final String name, file;
        /** Spacing of background requests (prefetch); the product page the owner is looking at uses PAGE_GAP_MS. */
        final long backgroundGap;
        private long lastStart;
        private volatile long blockedUntil;
        private int strikes;
        private long lastWall;
        private boolean loaded;

        Gate(String name, String file) {
            this(name, file, BACKGROUND_GAP_MS);
        }

        Gate(String name, String file, long backgroundGap) {
            this.name = name;
            this.file = file;
            this.backgroundGap = backgroundGap;
        }

        private synchronized void load() {
            if (loaded) return;
            String s = RevStore.readMisc(file);
            if (s == null && RevStore.ctx() == null) return;
            loaded = true;
            try {
                if (s != null) {
                    String[] p = s.split(" ");
                    blockedUntil = Long.parseLong(p[0]);
                    strikes = Integer.parseInt(p[1]);
                    lastWall = Long.parseLong(p[2]);
                }
            } catch (Throwable ignored) {
            }
        }

        boolean blocked() {
            load();
            return System.currentTimeMillis() < blockedUntil;
        }

        synchronized void wall(String why) {
            long now = System.currentTimeMillis();
            load();
            strikes = now - lastWall < 6L * 3600 * 1000 ? Math.min(strikes + 1, 4) : 1;
            lastWall = now;
            blockedUntil = now + (15L * 60 * 1000 << (strikes - 1));
            RevStore.writeMisc(file, blockedUntil + " " + strikes + " " + lastWall);
            Log.w(TAG, "BOTWALL " + name + " " + why + " strike " + strikes + ", paused until +" + ((blockedUntil - now) / 60000) + " min");
        }

        /** Spaces this source's requests (the caller's thread sleeps). */
        private synchronized void space(long gap) throws InterruptedException {
            long wait = lastStart + gap - System.currentTimeMillis();
            if (wait > 0) Thread.sleep(wait);
            lastStart = System.currentTimeMillis();
        }
    }

    static final Gate WALMART = new Gate("walmart", "pcxrev-wall.txt");
    static final Gate COSTCO = new Gate("costco", "pcxrev-wall-costco.txt");
    static final Gate CHICK = new Gate("chick", "pcxrev-wall-chick.txt");
    static final Gate GCR = new Gate("gcr", "pcxrev-wall-gcr.txt");
    /** The review-text mirror on GitHub (raw.githubusercontent.com), asked only when the reviews sheet of a ChickAdvisor product opens. */
    static final Gate GITHUB = new Gate("github", "pcxrev-wall-gh.txt");

    /** Background requests left in the current hour (all sources together). */
    static synchronized int budgetLeft() {
        loadSpent();
        prune();
        return HOURLY - SPENT.size();
    }

    private static void loadSpent() {
        if (spentLoaded) return;
        String s = RevStore.readMisc("pcxrev-budget.txt");
        if (s == null && RevStore.ctx() == null) return;
        spentLoaded = true;
        try {
            if (s != null) for (String t : s.split(" ")) if (!t.isEmpty()) SPENT.addLast(Long.parseLong(t));
        } catch (Throwable ignored) {
        }
    }

    private static void prune() {
        long now = System.currentTimeMillis();
        while (!SPENT.isEmpty() && (now - SPENT.peekFirst() > HOUR_MS || SPENT.peekFirst() > now)) SPENT.pollFirst();
    }

    private static synchronized boolean spend() {
        loadSpent();
        prune();
        if (SPENT.size() >= HOURLY) return false;
        SPENT.addLast(System.currentTimeMillis());
        StringBuilder sb = new StringBuilder();
        for (Long t : SPENT) sb.append(t).append(' ');
        RevStore.writeMisc("pcxrev-budget.txt", sb.toString().trim());
        return true;
    }

    /** Opens the GET of the url through the source's gate (spacing, wall pause, background budget) and checks the status. The caller reads and disconnects. */
    private static HttpURLConnection open(Gate g, String url, String accept) throws IOException, InterruptedException {
        if (g.blocked()) throw new IOException("paused");
        int o = origin();
        if (o != PAGE && !spend()) throw new IOException("budget");
        g.space(o == PAGE ? PAGE_GAP_MS : g.backgroundGap);
        if (g.blocked()) throw new IOException("paused");
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setConnectTimeout(TIMEOUT_MS);
            c.setReadTimeout(TIMEOUT_MS);
            c.setInstanceFollowRedirects(true);
            c.setRequestProperty("User-Agent", UA);
            c.setRequestProperty("Accept", accept);
            c.setRequestProperty("Accept-Language", "en-CA,en;q=0.9");
            int code = c.getResponseCode();
            if (code != 200) {
                if (code == 403 || code == 429 || code == 307 || code == 412 || code == 503) g.wall("HTTP " + code);
                throw new IOException("HTTP " + code);
            }
            return c;
        } catch (IOException e) {
            c.disconnect();
            throw e;
        }
    }

    private static void logGet(Gate g, String url, String what, long t0) {
        int q = url.indexOf('?');
        Log.d(TAG, "GET " + g.name + " " + (q < 0 ? url : url.substring(0, q)).replaceFirst("^https://[^/]+", "") + (q < 0 ? "" : "?" + url.substring(q + 1).replaceAll("(passkey|cse_tok)=[^&]*&?", "")) + " o=" + origin() + " -> " + what + " in " + (System.currentTimeMillis() - t0) + " ms");
    }

    /** A GET of the url through the source's gate. Throws IOException("paused") when the source is paused or the hour's background budget is used. */
    static String fetch(Gate g, String url, String accept, String defaultCharset) throws IOException, InterruptedException {
        long t0 = System.currentTimeMillis();
        HttpURLConnection c = open(g, url, accept);
        try {
            String cs = defaultCharset;
            String ct = c.getContentType();
            if (ct != null) {
                int i = ct.toLowerCase().indexOf("charset=");
                if (i >= 0) cs = ct.substring(i + 8).trim().replace("\"", "").split(";")[0];
            }
            InputStream in = c.getInputStream();
            InputStreamReader r;
            try {
                r = new InputStreamReader(in, cs);
            } catch (Throwable e) {
                r = new InputStreamReader(in, "UTF-8");
            }
            StringBuilder sb = new StringBuilder(64 * 1024);
            char[] buf = new char[16384];
            int n;
            while ((n = r.read(buf)) > 0 && sb.length() < MAX_CHARS) sb.append(buf, 0, n);
            logGet(g, url, sb.length() + " chars", t0);
            return sb.toString();
        } finally {
            c.disconnect();
        }
    }

    /** The same GET, the body as it comes (a gzip file of the mirror), at most 1 MB. */
    static byte[] fetchBytes(Gate g, String url, String accept) throws IOException, InterruptedException {
        long t0 = System.currentTimeMillis();
        HttpURLConnection c = open(g, url, accept);
        try {
            InputStream in = c.getInputStream();
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream(16 * 1024);
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0 && bo.size() < 8 * 1024 * 1024) bo.write(buf, 0, n);
            logGet(g, url, bo.size() + " bytes", t0);
            return bo.toByteArray();
        } finally {
            c.disconnect();
        }
    }
}
