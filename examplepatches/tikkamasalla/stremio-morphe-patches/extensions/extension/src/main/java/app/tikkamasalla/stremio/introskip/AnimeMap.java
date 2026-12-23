package app.tikkamasalla.stremio.introskip;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * SP-322: the anime id map. A Stremio episode (IMDb series id + season + episode) -> the anime entry
 * it belongs to (MAL id, AniList id) and the episode number within that entry, precomputed on the
 * server by tools/animemap/gen_animemap.py from the public ID lists (Anime-Lists season layout,
 * MAL/AniList ids agreed by Kometa, Fribb and manami, checked against Cinemeta's own season layout).
 * Shape: {"v":1,"m":{"tt..":[[season,from,to,delta,mal,anilist],..]}}: episode E of that season with
 * from <= E <= to (to 0 = open, still airing) is episode E + delta of the entry.
 *
 * Two layers: the built-in copy (AnimeMapData, generated) and a newer copy of the same file from the
 * public fingerprints branch (anime/map.json), fetched at most once per 3 days on its own thread and
 * kept on disk; the newer copy replaces the built-in one unless it lists under half as many shows
 * (two attempts per refresh, 6 h before a failed refresh is tried again). Never blocks a caller on the
 * network: lookups read what is loaded. Never logs a URL or host.
 */
final class AnimeMap {
    private AnimeMap() {}

    static final String REMOTE = "https://raw.githubusercontent.com/tikkamasalla/stremio-morphe-patches/fingerprints/anime/map.json";
    static final String FILE = "anime-map.json";
    static final long REFRESH_MS = 3L * 24 * 3600 * 1000;
    /** A failed refresh is not retried in this process before this (negative cache). */
    static final long FAIL_RETRY_MS = 6L * 3600 * 1000;
    static final int CONN_MS = 4000, READ_MS = 8000, MAX_BYTES = 8 * 1024 * 1024;

    /** Test seams: the built-in JSON (null = AnimeMapData) and the network (null = HTTP). */
    static volatile String jsonOverride;
    interface Fetch { byte[] get(String url) throws Exception; }
    static volatile Fetch fetchOverride;

    private static final Object LOCK = new Object();
    private static volatile Map<String, int[][]> builtIn;
    private static volatile Map<String, int[][]> remote;
    private static volatile boolean diskRead;
    private static volatile long lastAttempt;
    private static volatile boolean refreshing;

    /**
     * {mal, episode within the entry, anilist} for this episode, or null when the map does not place
     * it (show unknown, season dropped by the generator's checks, or episode outside every piece).
     */
    static int[] lookup(android.content.Context ctx, String imdb, int season, int episode) {
        int[][] pieces = pieces(ctx, imdb);
        if (pieces == null || season < 1 || episode < 1) return null;
        for (int[] p : pieces) {
            if (p[0] != season || episode < p[1] || (p[2] > 0 && episode > p[2])) continue;
            int inEntry = episode + p[3];
            if (inEntry < 1 || p[4] <= 0) return null;
            return new int[]{p[4], inEntry, p[5]};
        }
        return null;
    }

    /**
     * SP-322b: the entry a release group's "S{season}E{episode}" usually holds: the season-th distinct anime entry
     * of the show in map order (1st Season = S1, 2nd Season = S2, ...), episode within it unchanged. Many files
     * are numbered that way while Stremio follows TVDB, which can put two entries in one season (Bungo Stray Dogs:
     * TVDB season 1 = 1st + 2nd Season, so a file named S02E01 is the 2nd Season's first episode, Stremio's S2E1
     * the 3rd Season's). {mal, episode}, or null when it is the same entry as the map's own answer, the show has
     * fewer entries, or the episode is past that entry's known length.
     */
    static int[] releaseOrder(android.content.Context ctx, String imdb, int season, int episode) {
        int[][] pieces = pieces(ctx, imdb);
        if (pieces == null || season < 1 || episode < 1) return null;
        int[][] sorted = pieces.clone();
        java.util.Arrays.sort(sorted, new java.util.Comparator<int[]>() {
            @Override public int compare(int[] a, int[] b) { return a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]; }
        });
        java.util.List<Integer> order = new java.util.ArrayList<Integer>();
        for (int[] p : sorted) if (!order.contains(p[4])) order.add(p[4]);
        if (season > order.size()) return null;
        int mal = order.get(season - 1), last = 0;
        for (int[] p : sorted) {
            if (p[4] != mal) continue;
            if (p[2] == 0) { last = -1; break; } // still open: length unknown
            last = Math.max(last, p[2] + p[3]);
        }
        int[] own = lookup(ctx, imdb, season, episode);
        if ((own != null && own[0] == mal) || (last > 0 && episode > last)) return null;
        return new int[]{mal, episode};
    }

    /** True when the map lists this show at all: it is an anime, whatever Cinemeta's genres say. */
    static boolean knows(android.content.Context ctx, String imdb) {
        return pieces(ctx, imdb) != null;
    }

    /** Like knows(), but never loads or fetches anything: false until a lookup has loaded the map (any thread). */
    static boolean knowsLoaded(String imdb) {
        Map<String, int[][]> r = remote, b = builtIn;
        if (imdb == null || b == null) return false;
        return (r != null && r.size() * 2 >= b.size() ? r : b).containsKey(imdb);
    }

    private static int[][] pieces(android.content.Context ctx, String imdb) {
        if (imdb == null || !imdb.startsWith("tt")) return null;
        try {
            if (ctx != null) {
                readDiskOnce(ctx);
                refreshAsync(ctx);
            }
            Map<String, int[][]> r = remote, b = builtIn();
            // The fetched copy is a whole newer map: it replaces the built-in one unless it is cut short.
            return (r != null && r.size() * 2 >= b.size() ? r : b).get(imdb);
        } catch (Throwable bad) {
            return null;
        }
    }

    static Map<String, int[][]> builtIn() {
        Map<String, int[][]> m = builtIn;
        if (m != null) return m;
        synchronized (LOCK) {
            if (builtIn != null) return builtIn;
            Map<String, int[][]> out;
            try {
                String json = jsonOverride;
                out = parse(json != null ? json : builtInJson());
            } catch (Throwable bad) {
                out = null;
            }
            builtIn = out != null ? out : new HashMap<String, int[][]>(); // a bad map is an empty map
            return builtIn;
        }
    }

    /** The map in a JSON text, or null when it is not a v1 map. Malformed shows are skipped. */
    static Map<String, int[][]> parse(String json) throws Exception {
        JSONObject o = new JSONObject(json);
        JSONObject m = o.optInt("v", 0) == 1 ? o.optJSONObject("m") : null;
        if (m == null) return null;
        Map<String, int[][]> out = new HashMap<>(m.length() * 2);
        Iterator<String> it = m.keys();
        while (it.hasNext()) {
            String id = it.next();
            JSONArray a = m.optJSONArray(id);
            if (a == null || a.length() == 0 || !id.matches("tt[0-9]{5,10}")) continue;
            int[][] ps = new int[a.length()][];
            boolean ok = true;
            for (int i = 0; i < a.length() && ok; i++) {
                JSONArray p = a.optJSONArray(i);
                ok = p != null && p.length() >= 6;
                if (!ok) break;
                ps[i] = new int[6];
                for (int j = 0; j < 6; j++) ps[i][j] = p.optInt(j, -1);
                ok = ps[i][0] >= 1 && ps[i][1] >= 1 && ps[i][2] >= 0 && ps[i][4] > 0;
            }
            if (ok) out.put(id, ps);
        }
        return out;
    }

    static String builtInJson() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (String c : AnimeMapData.CHUNKS) sb.append(c);
        byte[] gz = unbase64(sb.toString());
        return new String(readAll(new GZIPInputStream(new ByteArrayInputStream(gz)), Integer.MAX_VALUE), "UTF-8");
    }

    private static void readDiskOnce(android.content.Context ctx) {
        if (diskRead) return;
        synchronized (LOCK) {
            if (diskRead) return;
            diskRead = true;
            try {
                File f = file(ctx);
                if (f.isFile() && f.length() > 0 && f.length() <= MAX_BYTES) {
                    byte[] b = readAll(new java.io.FileInputStream(f), MAX_BYTES);
                    Map<String, int[][]> m = parse(new String(b, "UTF-8"));
                    if (m != null && !m.isEmpty()) remote = m;
                }
            } catch (Throwable ignored) {
                // the built-in copy serves
            }
        }
    }

    /** Starts one background refresh when the disk copy is missing or older than 3 days. */
    static void refreshAsync(final android.content.Context ctx) {
        final File f = file(ctx);
        long now = System.currentTimeMillis();
        if (refreshing || (f.isFile() && now - f.lastModified() < REFRESH_MS)
                || (lastAttempt > 0 && now - lastAttempt < FAIL_RETRY_MS)) return;
        synchronized (LOCK) {
            if (refreshing) return;
            refreshing = true;
            lastAttempt = now;
        }
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    refreshNow(f);
                } finally {
                    refreshing = false;
                }
            }
        }, "sp322-animemap");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    /** Two attempts; a valid v1 map with at least one show replaces the disk copy atomically. */
    static boolean refreshNow(File f) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                Fetch fx = fetchOverride;
                byte[] b = fx != null ? fx.get(REMOTE) : httpGet(REMOTE);
                if (b == null || b.length == 0 || b.length > MAX_BYTES) continue;
                Map<String, int[][]> m = parse(new String(b, "UTF-8"));
                if (m == null || m.isEmpty()) return false; // a bad file is final for now
                File tmp = new File(f.getPath() + ".tmp");
                FileOutputStream o = new FileOutputStream(tmp);
                try {
                    o.write(b);
                } finally {
                    o.close();
                }
                if (!tmp.renameTo(f)) return false;
                remote = m;
                return true;
            } catch (Throwable retry) {
                // once more
            }
        }
        return false;
    }

    private static File file(android.content.Context ctx) {
        android.content.Context app = ctx.getApplicationContext();
        return new File((app != null ? app : ctx).getFilesDir(), FILE);
    }

    private static byte[] httpGet(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setConnectTimeout(CONN_MS);
            c.setReadTimeout(READ_MS);
            c.setInstanceFollowRedirects(false);
            if (c.getResponseCode() != 200) return null;
            return readAll(c.getInputStream(), MAX_BYTES);
        } finally {
            c.disconnect();
        }
    }

    private static byte[] readAll(InputStream in, int cap) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream(64 * 1024);
        byte[] buf = new byte[16 * 1024];
        int n;
        try {
            while ((n = in.read(buf)) > 0) {
                bos.write(buf, 0, n);
                if (bos.size() > cap) throw new java.io.IOException("too large");
            }
        } finally {
            in.close();
        }
        return bos.toByteArray();
    }

    /** Standard-alphabet Base64 (java.util.Base64 needs API 26). */
    static byte[] unbase64(String s) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(s.length() / 4 * 3 + 3);
        int acc = 0, bits = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int v;
            if (c >= 'A' && c <= 'Z') v = c - 'A';
            else if (c >= 'a' && c <= 'z') v = c - 'a' + 26;
            else if (c >= '0' && c <= '9') v = c - '0' + 52;
            else if (c == '+') v = 62;
            else if (c == '/') v = 63;
            else if (c == '=') break;
            else continue;
            acc = (acc << 6) | v;
            bits += 6;
            if (bits >= 8) {
                bits -= 8;
                out.write((acc >> bits) & 0xFF);
            }
        }
        return out.toByteArray();
    }

    static void resetForTest() {
        synchronized (LOCK) {
            builtIn = null;
            remote = null;
            diskRead = false;
            lastAttempt = 0;
            refreshing = false;
        }
    }
}
