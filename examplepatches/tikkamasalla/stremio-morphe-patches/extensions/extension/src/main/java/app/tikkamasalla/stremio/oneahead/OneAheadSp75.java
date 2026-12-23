package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.AudioDecoder;
import app.tikkamasalla.stremio.oneahead.demux.AudioWindowReader;
import app.tikkamasalla.stremio.oneahead.demux.ByteBudget;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.oneahead.demux.DemuxLog;
import app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource;
import app.tikkamasalla.stremio.oneahead.demux.MonoDownsampler;
import app.tikkamasalla.stremio.oneahead.demux.PcmSink;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;
import app.tikkamasalla.stremio.oneahead.demux.RangeSource;
import app.tikkamasalla.stremio.oneahead.demux.TrackChooser;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.DoubleSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** SP-75 P1: fetch+cache live-action theme songs. Plex first, then <=4 tvt (exact/near first,
 * credit/ending/outro/sfx skipped). MP3s must decode 12-300 s. live/ ns, 100 MB LRU, 14 d
 * neg-cache, per-host breaker, allowlist every hop, gateless source, 0 retries. */
public final class OneAheadSp75 {
    private OneAheadSp75() {}

    static final String CINEMETA_SERIES = "https://v3-cinemeta.strem.io/meta/series/";
    static final String PLEX_BASE = "https://tvthemes.plexapp.com/";
    static final String TVT_SEARCH = "https://televisiontunes.com/search.php?q=";
    static final String TVT_AUDIO = "https://televisiontunes.com/uploads/audio/";
    static final String UA = "Mozilla/5.0";
    static final String[] SKIP_WORDS = {"credit", "ending", "outro", "sfx"};
    static final String[] ALLOW_HOSTS = {"tvthemes.plexapp.com", "televisiontunes.com",
            "www.televisiontunes.com"};
    static final int MAX_HOPS = 3, MAX_CAND = 4;
    /** SP-309b: episode-screen & async prewarm cap (2 clips ~2-4 MB in ~5-10 s instead of 44 s for 4). */
    public static final int SP309_SCREEN_MAX_TVT = 2;
    static final long HTML_CAP = 512 * 1024L, FILE_CAP = 5_000_000L, SHOW_CAP = 15_000_000L;
    static final long HTML_CONN_MS = 4000L, HTML_READ_MS = 6000L, HTML_TOTAL_MS = 8000L;
    static final long MP3_CONN_MS = 4000L, MP3_READ_MS = 6000L, MP3_TOTAL_MS = 12000L;
    /** SP-313: built-in song list downloads (known slugs, no search): shorter connect, longer read. */
    static final long TVTMAP_CONN_MS = 3000L, TVTMAP_READ_MS = 8000L;
    /** Connect/read timeouts of this thread's MP3 downloads (HEAD and body); null = MP3_*_MS. */
    private static final ThreadLocal<long[]> DL_TIMEOUTS = new ThreadLocal<>();
    static long dlConnMs() { long[] t = DL_TIMEOUTS.get(); return t == null ? MP3_CONN_MS : t[0]; }
    static long dlReadMs() { long[] t = DL_TIMEOUTS.get(); return t == null ? MP3_READ_MS : t[1]; }
    static final long SHOW_TOTAL_MS = 90_000L, NEG_TTL_MS = 14L * 24 * 3600 * 1000L;
    static volatile long LIVE_QUOTA_BYTES = 100_000_000L;
    static final double MIN_CLIP_SEC = 12.0, MAX_CLIP_SEC = 300.0;
    static final long BREAK_BASE_MS = 3600_000L, BREAK_MAX_MS = 24L * 3600_000L;

    /** Test seam: sees every log line (PC tests have no android.util.Log). */
    static volatile java.util.function.Consumer<String> logSink;

    private static void log(String msg) {
        java.util.function.Consumer<String> sink = logSink;
        if (sink != null) { try { sink.accept(msg); } catch (Throwable ignored) { } }
        try { android.util.Log.i("OneAhead", msg); } catch (Throwable ignored) { /* PC tests have no Log */ }
    }

    /** One stored clip: original MP3 bytes on disk plus its index row. */
    public static final class Clip {
        public final String source, url, page, file;
        public final long bytes;
        Clip(String source, String url, String page, String file, long bytes) {
            this.source = source; this.url = url; this.page = page; this.file = file; this.bytes = bytes;
        }
    }

    /** Outcome of one ensure call (fetch or cache hit). Never carries a URL or page name. */
    public static final class Result {
        public final String imdb, tvdb;
        public final boolean plexOk;
        public final int tvtCands, tvtFetched;
        public final long bytes, ms;
        public final boolean fromCache;
        Result(String imdb, String tvdb, boolean plexOk, int tvtCands, int tvtFetched,
                long bytes, long ms, boolean fromCache) {
            this.imdb = imdb; this.tvdb = tvdb; this.plexOk = plexOk;
            this.tvtCands = tvtCands; this.tvtFetched = tvtFetched;
            this.bytes = bytes; this.ms = ms; this.fromCache = fromCache;
        }
    }

    // ---- pure helpers (no IO) ------------------------------------------------

    /** Lower-case, drop a leading "the ", keep alphanumerics only. */
    static String norm(String s) {
        if (s == null) return "";
        String t = s.toLowerCase(Locale.US).trim();
        if (t.startsWith("the ")) t = t.substring(4);
        StringBuilder sb = new StringBuilder(t.length());
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
        }
        return sb.toString();
    }

    private static final Pattern HREF =
            Pattern.compile("href\\s*=\\s*\"((?:https?://televisiontunes\\.com)?/([^\"]+)\\.html)\"");

    static List<String> tvtCandidates(String html, String showName, int max) {
        List<String> out = new ArrayList<>();
        try {
            if (html == null || html.isEmpty() || max <= 0) return out;
            String want = norm(showName);
            if (want.isEmpty()) return out;
            Set<String> seen = new LinkedHashSet<>();
            Matcher m = HREF.matcher(html);
            while (m.find()) {
                String page = m.group(2);
                if (page == null || page.isEmpty() || page.contains("/") || page.contains("\"")) continue;
                if (!norm(page.replace('_', ' ')).contains(want)) continue;
                String pl = page.toLowerCase(Locale.US);
                boolean skip = false;
                for (String w : SKIP_WORDS) if (pl.contains(w)) { skip = true; break; }
                if (skip || !seen.add(page)) continue;
                out.add(page);
            }
            final String fw = want;
            java.util.Collections.sort(out, (a, b) -> {
                String an = norm(a.replace('_', ' ')), bn = norm(b.replace('_', ' '));
                int ra = an.equals(fw) ? 0 : an.startsWith(fw) ? 1 : 2;
                int rb = bn.equals(fw) ? 0 : bn.startsWith(fw) ? 1 : 2;
                if (ra != rb) return ra - rb;
                return a.length() != b.length() ? a.length() - b.length() : a.compareTo(b);
            });
            if (out.size() > max) out = new ArrayList<>(out.subList(0, max));
        } catch (Throwable ignored) { }
        return out;
    }

    /** Path segment encoder: UTF-8, spaces as %20 (never +), dash untouched. */
    static String encodeSeg(String s) {
        try {
            return URLEncoder.encode(s == null ? "" : s, "UTF-8").replace("+", "%20");
        } catch (Exception bad) {
            return "";
        }
    }

    /** First audio URL for a page: "___" becomes " - ", then every "_" a space. */
    static String audioFirst(String page) {
        if (page == null || page.isEmpty()) return "";
        return TVT_AUDIO + encodeSeg(page.replace("___", " - ").replace('_', ' ')) + ".mp3";
    }

    /** Fallback audio URL for a page: every "_" a space. */
    static String audioFallback(String page) {
        if (page == null || page.isEmpty()) return "";
        return TVT_AUDIO + encodeSeg(page.replace('_', ' ')) + ".mp3";
    }

    static String plexUrl(String tvdb) {
        if (tvdb == null || !tvdb.matches("[0-9]+")) return "";
        return PLEX_BASE + tvdb + ".mp3";
    }

    /** IMDb id of this job, or "" when the show is not a tt... show. */
    static String imdbOf(String metaId, String videoId) {
        String m = metaId != null && metaId.startsWith("tt") ? metaId.split(":")[0] : "";
        if (!m.isEmpty()) return m;
        String v = PlayingChecks.metaIdOf(videoId);
        return v != null && v.startsWith("tt") ? v : "";
    }

    /** True for anime by either the in-memory intro-skip flag or the shared cross-process hint. */
    static boolean knownAnime(File themesDir, String imdb) {
        try {
            if (imdb != null && !imdb.isEmpty()
                    && app.tikkamasalla.stremio.introskip.IntroSkipBridge.themeAnimeKnown(imdb)) return true;
        } catch (Throwable ignored) { /* no in-memory cache here: try the shared file */ }
        try {
            if (Boolean.TRUE.equals(OneAheadThemes.sharedAnimeKnown(themesDir, imdb))) return true;
        } catch (Throwable ignored) { }
        return false;
    }

    // ---- test seams ----------------------------------------------------------

    /** Plain-text GET for the small meta/search documents (production: HttpURLConnection). */
    interface HttpText { String get(String url) throws java.io.IOException; }

    /** One paced, budgeted, guarded source per file (production: gateless HttpRangeSource). */
    interface SourceFactory {
        RangeSource make(String url, PlaybackGuard guard, ByteBudget budget, long pace);
    }

    /** One HEAD probe for redirect resolution (production: HttpURLConnection, no body). */
    static final class HeadResp {
        final int code; final String location; final long retryAfterMs;
        HeadResp(int c, String l, long r) { code = c; location = l; retryAfterMs = r; }
    }
    interface HeadFetch { HeadResp head(String url) throws java.io.IOException; }

    static volatile HttpText httpOverride;
    static volatile SourceFactory sourceOverride;
    static volatile HeadFetch headOverride;

    static File liveDir(File themesDir) {
        return themesDir == null ? null : new File(themesDir, "live");
    }
    static HttpRangeSource sp75Source(String url, PlaybackGuard guard, ByteBudget budget, long pace) {
        HttpRangeSource src = new HttpRangeSource(url, guard, budget, pace, null, UA);
        src.setLinkGate(null);
        src.setUrlCache(null);
        src.connectTimeoutMs = dlConnMs();
        src.readTimeoutMs = dlReadMs();
        src.failFastOnRateLimit = true;
        src.maxErrors = 0;
        return src;
    }

    // ---- redirect safety: allowlist on EVERY hop, <=3 hops, https-upgrade only ---

    static String hostOf(String url) {
        try { return new URL(url).getHost().toLowerCase(Locale.US); }
        catch (Exception bad) { return ""; }
    }

    static boolean allowedHost(String host) {
        if (host == null) return false;
        String h = host.toLowerCase(Locale.US);
        for (String a : ALLOW_HOSTS) if (h.equals(a)) return true;
        return false;
    }

    static String redirectTarget(String cur, String loc) { // absolute target, "" when bad
        try {
            if (loc == null || loc.isEmpty()) return "";
            return new URL(new URL(cur), loc).toString();
        } catch (Exception bad) { return ""; }
    }

    static boolean redirectOk(String from, String to) { // https + allowlisted target
        try {
            URL f = new URL(from), t = new URL(to);
            if (!"https".equals(t.getProtocol().toLowerCase(Locale.US))) return false;
            String fs = f.getProtocol().toLowerCase(Locale.US);
            return ("https".equals(fs) || "http".equals(fs)) && allowedHost(t.getHost());
        } catch (Exception bad) { return false; }
    }

    static boolean initialOk(String url) { // initial theme URL: https + allowlisted
        try {
            URL u = new URL(url);
            return "https".equals(u.getProtocol().toLowerCase(Locale.US)) && allowedHost(u.getHost());
        } catch (Exception bad) { return false; }
    }

    static HeadResp headLive(String url) throws java.io.IOException {
        HeadFetch o = headOverride;
        if (o != null) return o.head(url);
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout((int) dlConnMs());
            c.setReadTimeout((int) dlReadMs());
            c.setRequestMethod("HEAD");
            c.setRequestProperty("User-Agent", UA);
            return new HeadResp(c.getResponseCode(), c.getHeaderField("Location"),
                    parseRetryAfterMs(c.getHeaderField("Retry-After")));
        } finally { try { c.disconnect(); } catch (Throwable ignored) { } }
    }

    static String resolveFinal(String url) {
        try {
            if (!initialOk(url)) return "";
            String cur = url;
            for (int i = 0; i <= MAX_HOPS; i++) {
                HeadResp h;
                try { h = headLive(cur); }
                catch (java.io.IOException bad) {
                    if (isTransient(bad)) noteTransient(hostOf(cur), 0);
                    return "";
                }
                if (h.code < 300 || h.code >= 400) {
                    if (h.code == 405 || h.code == 501) return i == 0 ? cur : "";
                    if (h.code == 403 || h.code == 429 || (h.code >= 500 && h.code <= 599)) {
                        noteTransient(hostOf(cur), h.retryAfterMs);
                        return "";
                    }
                    return cur;
                }
                if (i == MAX_HOPS) return "";
                String next = redirectTarget(cur, h.location);
                if (next.isEmpty() || !redirectOk(cur, next)) return "";
                cur = next;
            }
            return "";
        } catch (Throwable bad) { return ""; }
    }

    static long parseRetryAfterMs(String v) {
        try { return Math.max(0, Long.parseLong(v.trim()) * 1000L); }
        catch (RuntimeException bad) { return v == null ? 0 : 60_000L; }
    }

    // ---- per-host breaker ----

    private static final java.util.Map<String, long[]> breaker = new java.util.HashMap<>();

    static synchronized boolean breakerBlocked(String host) {
        long[] b = host == null ? null : breaker.get(host);
        return b != null && System.currentTimeMillis() < b[0];
    }

    static synchronized void noteSuccess(String host) { if (host != null) breaker.remove(host); }

    static synchronized void noteTransient(String host, long retryAfterMs) {
        if (host == null || host.isEmpty()) return;
        long[] b = breaker.get(host);
        long back = b == null ? BREAK_BASE_MS : Math.min(b[1] * 2, BREAK_MAX_MS);
        long wait = Math.max(back, Math.min(Math.max(0, retryAfterMs), BREAK_MAX_MS));
        breaker.put(host, new long[]{System.currentTimeMillis() + wait, wait});
    }

    static synchronized void breakerClear() { breaker.clear(); } // tests only

    // ---- small HTTPS (meta + search) ------------------------------------------

    static String httpGet(String url) throws java.io.IOException {
        HttpText o = httpOverride;
        if (o != null) return o.get(url);
        return httpGetChecked(url, false, System.currentTimeMillis() + HTML_TOTAL_MS);
    }

    static String httpGetChecked(String url, boolean checkAllow, long deadlineMs)
            throws java.io.IOException {
        HttpText o = httpOverride;
        if (o != null) return o.get(url);
        String cur = url;
        if (checkAllow && !initialOk(cur)) throw new java.io.IOException("host not allowed");
        long t0 = System.currentTimeMillis();
        for (int hop = 0; ; hop++) {
            if (System.currentTimeMillis() > Math.min(deadlineMs, t0 + HTML_TOTAL_MS))
                throw new java.io.IOException("html timeout");
            HttpURLConnection c = (HttpURLConnection) new URL(cur).openConnection();
            try {
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout((int) HTML_CONN_MS);
                c.setReadTimeout((int) HTML_READ_MS);
                c.setRequestProperty("User-Agent", UA);
                c.setRequestProperty("Accept", "text/html,application/json");
                int code = c.getResponseCode();
                if (code < 300 || code >= 400) {
                    InputStream in = code >= 200 && code < 300
                            ? c.getInputStream() : c.getErrorStream();
                    if (in == null) throw new java.io.IOException("empty body");
                    ByteArrayOutputStream bos = new ByteArrayOutputStream(); // streaming abort
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        if (bos.size() + n > HTML_CAP) throw new java.io.IOException("html too large");
                        bos.write(buf, 0, n);
                        if (System.currentTimeMillis() > deadlineMs)
                            throw new java.io.IOException("html timeout");
                    }
                    if (code < 200 || code >= 300) throw new java.io.IOException("http " + code);
                    noteSuccess(hostOf(cur));
                    return bos.toString("UTF-8");
                }
                String next = redirectTarget(cur, c.getHeaderField("Location"));
                if (next.isEmpty()) throw new java.io.IOException("bad redirect");
                if (hop == MAX_HOPS) throw new java.io.IOException("too many redirects");
                boolean ok;
                if (checkAllow) ok = redirectOk(cur, next);
                else try {
                    String fs = new URL(cur).getProtocol().toLowerCase(Locale.US);
                    String ts = new URL(next).getProtocol().toLowerCase(Locale.US);
                    ok = "https".equals(ts) && ("https".equals(fs) || "http".equals(fs));
                } catch (Exception bad) { ok = false; }
                if (!ok) throw new java.io.IOException("redirect refused");
                cur = next;
            } finally {
                try { c.disconnect(); } catch (Throwable ignored) { }
            }
        }
    }

    static void count(Throwable bad, int[] fails, String host) {
        if (isTransient(bad)) { if (host != null) noteTransient(host, 0); fails[1]++; return; }
        String m = String.valueOf(bad.getMessage());
        if (m.contains("404") || m.contains("410") || m.contains("empty clip")) fails[0]++;
    }

    static boolean isTransient(Throwable bad) {
        if (bad instanceof DemuxException
                && ((DemuxException) bad).kind == DemuxException.Kind.RATE_LIMITED) return true;
        String m = bad == null ? "" : String.valueOf(bad.getMessage());
        return m.contains("403") || m.contains("429") || m.contains("503") || m.contains("509")
                || m.contains("500") || m.contains("502") || m.contains("504")
                || m.contains("timed out") || m.contains("timeout") || m.contains("RATE_LIMITED")
                || m.contains("SocketTimeout") || m.contains("UnknownHost")
                || m.contains("ConnectException");
    }

    /** tvdb_id + name from the Cinemeta series meta document; empty strings when unknown. */
    static String[] cinemetaIds(String imdb) throws java.io.IOException {
        String body = httpGet(CINEMETA_SERIES + imdb + ".json");
        JSONObject meta;
        try {
            meta = new JSONObject(body).optJSONObject("meta");
        } catch (Exception bad) {
            throw new java.io.IOException("bad meta");
        }
        if (meta == null) return new String[]{"", ""};
        Object v = meta.opt("tvdb_id");
        String tvdb = "";
        if (v instanceof Number) {
            long n = ((Number) v).longValue();
            if (n > 0) tvdb = String.valueOf(n);
        } else if (v != null) {
            String t = String.valueOf(v).trim();
            if (t.matches("[0-9]+") && !t.equals("0")) tvdb = t;
        }
        String name = meta.optString("name", "");
        if (name == null) name = "";
        return new String[]{tvdb, name.trim()};
    }

    // ---- MP3 download (one request at a time, capped) --------------------------

    static byte[] fetchBytes(RangeSource src, ByteBudget budget, PlaybackGuard guard, long deadlineMs)
            throws DemuxException, java.io.IOException {
        if (src.length() >= 0 && src.length() > FILE_CAP)
            throw new DemuxException(DemuxException.Kind.MALFORMED, "song too large");
        long fileDeadline = Math.min(deadlineMs, System.currentTimeMillis() + MP3_TOTAL_MS);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[64 * 1024];
        long pos = 0;
        while (true) {
            if (guard.isCancelled() || System.currentTimeMillis() > fileDeadline)
                throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            budget.check(Math.min(buf.length, 64 * 1024));
            int n = src.read(pos, buf, 0, buf.length);
            if (n <= 0) break;
            if (pos + n > FILE_CAP) throw new DemuxException(DemuxException.Kind.MALFORMED, "song too large");
            bos.write(buf, 0, n);
            pos += n;
            if (pos > SHOW_CAP) throw new DemuxException(DemuxException.Kind.MALFORMED, "show too large");
            if (src.length() >= 0 && pos >= src.length()) break;
            if (bos.size() > FILE_CAP) throw new DemuxException(DemuxException.Kind.MALFORMED, "song too large");
        }
        if (bos.size() == 0) throw new DemuxException(DemuxException.Kind.IO, "empty clip");
        byte[] raw = bos.toByteArray();
        double sec = mp3Seconds(raw);
        if (sec < 0) throw new DemuxException(DemuxException.Kind.MALFORMED, "bad mp3 magic");
        if (sec < MIN_CLIP_SEC) throw new DemuxException(DemuxException.Kind.MALFORMED, "clip too short");
        if (sec > MAX_CLIP_SEC) throw new DemuxException(DemuxException.Kind.MALFORMED, "clip too long");
        return raw;
    }

    static double mp3Seconds(byte[] raw) {
        try {
            if (raw == null || raw.length < 128) return -1;
            int off = 0;
            if (raw.length > 10 && raw[0] == 'I' && raw[1] == 'D' && raw[2] == '3')
                off = 10 + ((raw[6] & 0x7F) << 21 | (raw[7] & 0x7F) << 14
                        | (raw[8] & 0x7F) << 7 | (raw[9] & 0x7F));
            if (off + 4 >= raw.length) return -1;
            int[][] sr = {{11025, 12000, 8000}, {0, 0, 0}, {22050, 24000, 16000}, {44100, 48000, 32000}};
            int[] bhi = {32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320};
            int[] blo = {8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160};
            double sec = 0;
            int frames = 0, end = raw.length - 128;
            while (off + 4 < raw.length && off < end && sec <= MAX_CLIP_SEC + 1) {
                if ((raw[off] & 0xFF) != 0xFF || (raw[off + 1] & 0xE0) != 0xE0) break;
                int b1 = raw[off + 1] & 0xFF, b2 = raw[off + 2] & 0xFF;
                int ver = (b1 >> 3) & 3, brx = (b2 >> 4) & 15, srx = (b2 >> 2) & 3;
                if (ver == 1 || ((b1 >> 1) & 3) != 1 || brx == 0 || brx == 15 || srx == 3) break;
                int s = sr[ver][srx], br = (ver == 3 ? bhi : blo)[brx - 1];
                if (s <= 0 || br <= 0) break;
                int flen = (ver == 3 ? 144 : 72) * br * 1000 / s + ((b2 >> 1) & 1);
                if (flen < 21 || off + flen > raw.length) break;
                sec += (double) (ver == 3 ? 1152 : 576) / s;
                off += flen;
                frames++;
            }
            return frames >= 10 ? sec : -1;
        } catch (Throwable ignored) { return -1; }
    }

    private static void writeFile(File f, byte[] raw) throws java.io.IOException {
        File p = f.getParentFile();
        if (p != null) p.mkdirs();
        File tmp = new File(p, f.getName() + "." + Long.toHexString(System.nanoTime()) + ".tmp");
        OutputStream o = new FileOutputStream(tmp);
        try { o.write(raw); } finally { o.close(); }
        if (!tmp.renameTo(f)) {
            FileOutputStream dst = new FileOutputStream(f);
            try {
                dst.write(raw);
            } finally { dst.close(); tmp.delete(); }
        }
    }

    static String safeBase(String imdb) {
        return (imdb == null ? "show" : imdb).replaceAll("[^A-Za-z0-9]", "_");
    }

    // ---- main entry: fetch once per show ----------------------------------------

    public static Result ensureForShow(File themesDir, String imdb, PlaybackGuard guard,
            ByteBudget budget, long pace) {
        return ensureForShow(themesDir, imdb, guard, budget, pace, MAX_CAND);
    }

    public static Result ensureForShow(File themesDir, String imdb, PlaybackGuard guard,
            ByteBudget budget, long pace, int maxTvt) {
        String tName = Thread.currentThread().getName();
        if (imdb != null && !imdb.isEmpty()
                && !tName.equals("oneahead-sp309-prewarm") && !tName.equals("oneahead-sp309-screen")
                && SP309_PREWARM_INFLIGHT.contains(imdb)) {
            return null;
        }
        long t0 = System.currentTimeMillis();
        if (themesDir == null || imdb == null || imdb.isEmpty() || guard == null || budget == null) return null;
        try { if (knownAnime(themesDir, imdb)) return null; }
        catch (Throwable ignored) { return null; }
        File live = liveDir(themesDir);
        boolean negUnlisted = false;
        // Cache hit first: the index plus every listed file with its size, no network.
        try {
            boolean purged = purgeSearchClips(themesDir, imdb); // SP-335: what the old search stored is not used (also with a cache that no longer reads)
            Result hit = purged ? null : readCache(live, imdb);
            if (hit != null) {
                log(line(imdb, hit.tvdb, hit.plexOk, hit.tvtCands, hit.tvtFetched, hit.bytes, System.currentTimeMillis() - t0));
                tfcCheckLater(themesDir, imdb); // SP-336
                return new Result(hit.imdb, hit.tvdb, hit.plexOk, hit.tvtCands, hit.tvtFetched, hit.bytes, System.currentTimeMillis() - t0, true);
            }
            if (negFresh(live, imdb)) {
                // SP-343: a show not on the list may still have been published since (asked at most once a day, see tfcFetchUnlisted)
                if (TvtMap.lookup(imdb) == null && TvtMap.size() > 0) negUnlisted = true;
                else {
                    log(line(imdb, "", false, 0, 0, 0, System.currentTimeMillis() - t0));
                    return new Result(imdb, "", false, 0, 0, 0, System.currentTimeMillis() - t0, true);
                }
            }
        } catch (Throwable ignored) { /* a bad cache is a miss */ }
        // SP-315: a listed show first takes its compact fingerprints (.tfc): no MP3, no decode, no Plex.
        Result mapped = tfcFetch(themesDir, imdb, guard, t0);
        boolean tfc = mapped != null;
        // SP-313: a show on the built-in song list skips Cinemeta, Plex and the search (and is the
        // fallback of a listed show whose fingerprints all failed).
        if (mapped == null) mapped = tvtMapFetch(themesDir, imdb, guard, budget, pace, maxTvt, t0);
        if (mapped != null) return tvtMapFill(themesDir, imdb, guard, budget, pace, mapped, t0, !tfc);
        if (negUnlisted) { // the 14-day negative cache still keeps Cinemeta and Plex quiet
            log(line(imdb, "", false, 0, 0, 0, System.currentTimeMillis() - t0));
            return new Result(imdb, "", false, 0, 0, 0, System.currentTimeMillis() - t0, true);
        }
        if (guard.isCancelled() || System.currentTimeMillis() > t0 + SHOW_TOTAL_MS) return null;
        long deadlineMs = t0 + SHOW_TOTAL_MS;
        String tvdb = "", name = "";
        int[] fails = new int[2]; // 0 = permanent (neg-cache), 1 = transient (breaker)
        long tStep = System.currentTimeMillis();
        try {
            String[] ids = cinemetaIds(imdb);
            tvdb = ids[0]; name = ids[1];
        } catch (Throwable bad) { count(bad, fails, hostOf(CINEMETA_SERIES)); }
        step("cinemeta", imdb, tStep, name.isEmpty() ? "none" : "ok");
        boolean plexOk = false;
        List<Clip> clips = new ArrayList<>();
        long total = 0;
        try {
            String plex = plexUrl(tvdb);
            if (!plex.isEmpty() && total < SHOW_CAP && !guard.isCancelled()
                    && System.currentTimeMillis() <= deadlineMs) {
                tStep = System.currentTimeMillis();
                try {
                    byte[] raw = download(plex, guard, budget, pace, deadlineMs);
                    total += raw.length;
                    if (live != null) live.mkdirs();
                    writeFile(new File(live, safeBase(imdb) + ".sp75.plex.mp3"), raw);
                    clips.add(new Clip("plex", plex, "", safeBase(imdb) + ".sp75.plex.mp3", raw.length));
                    plexOk = true;
                } catch (Throwable bad) { count(bad, fails, null); }
                step("plex", imdb, tStep, plexOk ? "ok" : "fail");
            }
            if (!name.isEmpty() && total < SHOW_CAP && !guard.isCancelled()
                    && System.currentTimeMillis() <= deadlineMs) {
                // SP-335: runtime TVT substring search retired; only the built-in list may fetch TVT clips.
                log("sp335 tvt-search retired show=" + imdb);
            }
        } catch (Throwable ignored) { /* partial clips still stored below */ }
        long ms = System.currentTimeMillis() - t0;
        if (!clips.isEmpty()) {
            try { writeIndex(live, imdb, tvdb, name, clips); } catch (Throwable ignored) { }
            try { enforceQuota(live); } catch (Throwable ignored) { }
        } else if (fails[1] == 0 && fails[0] > 0) {
            try { writeNeg(live, imdb); } catch (Throwable ignored) { }
        }
        log(line(imdb, tvdb, plexOk, 0, tvtCount(clips), total, ms));
        return new Result(imdb, tvdb, plexOk, 0, tvtCount(clips), total, ms, false);
    }

    private static int tvtCount(List<Clip> clips) {
        int n = 0;
        for (Clip c : clips) if ("tvt".equals(c.source)) n++;
        return n;
    }

    static byte[] download(String url, PlaybackGuard guard, ByteBudget budget,
            long pace, long deadlineMs) throws DemuxException, java.io.IOException {
        String host = hostOf(url);
        if (breakerBlocked(host)) throw new DemuxException(DemuxException.Kind.RATE_LIMITED, "breaker");
        String fin = resolveFinal(url);
        if (fin.isEmpty())
            throw new DemuxException(DemuxException.Kind.MALFORMED, "redirect refused");
        SourceFactory f = sourceOverride;
        RangeSource src = f != null ? f.make(fin, guard, budget, pace) : sp75Source(fin, guard, budget, pace);
        try {
            byte[] raw = fetchBytes(src, budget, guard, deadlineMs);
            noteSuccess(hostOf(fin));
            return raw;
        } catch (DemuxException bad) {
            String m = bad.getMessage();
            if (isTransient(bad) && m != null && !m.contains("breaker")) noteTransient(host, 0);
            throw bad;
        }
    }

    // ---- negative cache + quota -----

    static boolean negFresh(File live, String imdb) {
        try {
            File f = new File(live, safeBase(imdb) + ".sp75neg");
            if (!f.isFile()) return false;
            long at = Long.parseLong(
                    new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8").trim());
            if (System.currentTimeMillis() - at < NEG_TTL_MS) return true;
            try { f.delete(); } catch (Throwable ignored) { }
            return false;
        } catch (Throwable ignored) { return false; }
    }

    static void writeNeg(File live, String imdb) throws Exception {
        if (live != null) live.mkdirs();
        writeFile(new File(live, safeBase(imdb) + ".sp75neg"),
                String.valueOf(System.currentTimeMillis()).getBytes("UTF-8"));
    }

    static void enforceQuota(File live) {
        try {
            File[] fs = live == null ? null : live.listFiles();
            if (fs == null) return;
            long total = 0;
            for (File f : fs) if (f.isFile()) total += f.length();
            while (total > LIVE_QUOTA_BYTES) {
                File oldest = null;
                for (File f : fs)
                    if (f.isFile() && (oldest == null || f.lastModified() < oldest.lastModified()))
                        oldest = f;
                if (oldest == null) return;
                long n = oldest.length();
                if (!oldest.delete()) return;
                total -= n;
            }
        } catch (Throwable ignored) { }
    }

    /** SP-313: one per-step timing line on the cold path (ids only: no URL, host or title). */
    private static void step(String what, String id, long since, String detail) {
        log("sp75 step " + what + " id=" + id + " ms=" + (System.currentTimeMillis() - since)
                + " " + detail);
    }

    // ---- SP-313: built-in song list (no Cinemeta, no Plex, no search) ----

    /**
     * For a show on the built-in list: download its listed TelevisionTunes clips directly (3 s
     * connect / 8 s read, same helper, URL rule and size caps as the search path), write each
     * under the names the search path uses, and finish clip i's .tfp before clip i+1 downloads.
     * The index is rewritten after every clip so a half-done fetch is already usable. Returns
     * null (nothing stored, old path runs) when the show is not listed or every download failed.
     * Never throws.
     */
    static Result tvtMapFetch(File themesDir, String imdb, PlaybackGuard guard, ByteBudget budget,
            long pace, int maxTvt, long t0) {
        List<Clip> clips = new ArrayList<>();
        long total = 0;
        boolean indexOk = false;
        String why = "all-failed";
        TvtMap.Hit hit = null;
        try {
            DL_TIMEOUTS.set(new long[]{TVTMAP_CONN_MS, TVTMAP_READ_MS});
            hit = TvtMap.lookup(imdb);
            if (hit == null) { log("sp75 tvtmap miss reason=not-listed list="
                    + TvtMap.size() + " show=" + imdb); return null; }
            File live = liveDir(themesDir);
            long deadlineMs = t0 + SHOW_TOTAL_MS;
            int n = Math.min(hit.slugs.length, Math.max(1, Math.min(MAX_CAND, maxTvt)));
            for (int i = 0; i < n; i++) {
                if (guard.isCancelled()) { why = "cancelled"; break; }
                if (System.currentTimeMillis() > deadlineMs || total >= SHOW_CAP) { why = "deadline"; break; }
                String page = hit.slugs[i];
                String first = audioFirst(page), second = audioFallback(page);
                long tDl = System.currentTimeMillis();
                byte[] raw = null;
                String used = "";
                try {
                    raw = download(first, guard, budget, pace, deadlineMs);
                    used = first;
                } catch (Throwable firstBad) {
                    if (!isTransient(firstBad) && !second.equals(first)
                            && String.valueOf(firstBad.getMessage()).contains("404")) {
                        try {
                            raw = download(second, guard, budget, pace, deadlineMs);
                            used = second;
                        } catch (Throwable ignored) { }
                    }
                }
                long dlMs = System.currentTimeMillis() - tDl;
                if (raw == null) { log("sp75 tvtmap clip i=" + i + " dl_ms=" + dlMs + " fail"); continue; }
                if (total + raw.length > SHOW_CAP) { why = "show-cap"; break; }
                String fn = safeBase(imdb) + ".sp75.tvt" + clips.size() + ".mp3";
                try {
                    if (live != null) live.mkdirs();
                    writeFile(new File(live, fn), raw);
                } catch (Throwable ignored) { continue; }
                Clip clip = new Clip("tvt", used, page, fn, raw.length);
                clips.add(clip);
                total += raw.length;
                try { writeIndex(live, imdb, "", "", clips); indexOk = true; }
                catch (Throwable ignored) { indexOk = false; }
                long tBuild = System.currentTimeMillis();
                liveClipFor(themesDir, clip, guard); // this clip's .tfp is done before the next download
                log("sp75 tvtmap clip i=" + i + " dl_ms=" + dlMs + " build_ms="
                        + (System.currentTimeMillis() - tBuild) + " bytes=" + raw.length);
            }
        } catch (Throwable bad) {
            why = "error";
        } finally {
            DL_TIMEOUTS.remove();
        }
        if (clips.isEmpty() || !indexOk) {
            if (hit != null) log("sp75 tvtmap miss reason=" + (clips.isEmpty() ? why : "index-write")
                    + " show=" + imdb);
            return null;
        }
        try { enforceQuota(liveDir(themesDir)); } catch (Throwable ignored) { }
        long ms = System.currentTimeMillis() - t0;
        log("sp75 tvtmap hit src=" + hit.src + " n=" + clips.size() + " ms=" + ms + " show=" + imdb);
        return new Result(imdb, "", false, clips.size(), clips.size(), total, ms, false);
    }

    // ---- SP-315: compact fingerprints (.tfc) for a listed show (no MP3, no decode, no Plex) ----

    /** At most this many clips of one show are fetched (the list holds up to 4 slugs per show). */
    static final int TFC_MAX_CLIPS = 6;

    /** Shared state of one show's parallel fingerprint fetch; guarded by its own monitor. */
    private static final class TfcRun {
        final File live;
        final String imdb;
        final String[] slugs, urls;
        final PlaybackGuard guard;
        final boolean onPrewarm;
        final Clip[] stored;
        int count;
        long bytes;
        boolean indexed, released, closed;
        volatile String miss = ""; // SP-343: why the last clip that failed failed (TfcSource reason)
        TfcRun(File live, String imdb, String[] slugs, String[] urls, PlaybackGuard guard, boolean onPrewarm) {
            this.live = live; this.imdb = imdb; this.slugs = slugs; this.urls = urls;
            this.guard = guard; this.onPrewarm = onPrewarm; this.stored = new Clip[urls.length];
        }
    }

    /**
     * For a listed show: fetch every listed clip's .tfc in parallel, validate it with the SP-314 reader and
     * store it as {@code <imdb>.sp75.tvt<i>.tfc} (the index lists it as a "tvt" clip). The index is rewritten and
     * the prewarm mark dropped as soon as the FIRST clip is stored, so the live matcher is ready then while the
     * others are still on the way. A clip already stored (and valid) is not fetched again. A failed clip is skipped.
     * Returns null (nothing stored, the SP-313 path runs) when the show is not listed or every clip failed.
     * No MP3 request, no decode, no Plex request. Never throws.
     */
    static Result tfcFetch(File themesDir, String imdb, PlaybackGuard guard, long t0) {
        try {
            // SP-336 (review): a play still running on a dropped clip may have stored times from it after the drop;
            // they go now, before anything of this play can match (also for a show no longer listed or all 404)
            if (new File(liveDir(themesDir), safeBase(imdb) + ".sp75.redo").delete()) Tt27Forget.dropThemeDerived(themesDir.getParentFile(), imdb);
            TvtMap.Hit hit = TvtMap.lookup(imdb);
            if (hit == null) return TvtMap.size() == 0 ? null : tfcFetchUnlisted(themesDir, imdb, guard, t0); // SP-343 (a list that failed to load is not "unlisted")
            int n = Math.min(hit.slugs.length, TFC_MAX_CLIPS);
            String[] urls = new String[n];
            for (int i = 0; i < n; i++) urls[i] = TfcSource.url(imdb, i);
            if (n == 0 || urls[0] == null) return tfcFallback("bad-id");
            if (guard.isCancelled()) return tfcFallback("cancelled");
            File live = liveDir(themesDir);
            live.mkdirs();
            String tn = Thread.currentThread().getName();
            boolean onPrewarm = tn.equals("oneahead-sp309-prewarm") || tn.equals("oneahead-sp309-screen");
            final TfcRun run = new TfcRun(live, imdb, java.util.Arrays.copyOf(hit.slugs, n), urls, guard, onPrewarm);
            long deadlineMs = t0 + SHOW_TOTAL_MS;
            Thread[] ths = new Thread[n];
            for (int i = 0; i < n; i++) {
                final int k = i;
                ths[i] = new Thread(() -> tfcOne(run, k), "oneahead-tfc-" + i);
                ths[i].setDaemon(true);
                ths[i].start();
            }
            boolean interrupted = false;
            join:
            for (Thread t : ths) {
                while (t.isAlive()) {
                    if (guard.isCancelled() || System.currentTimeMillis() >= deadlineMs) break join;
                    try { t.join(100); } catch (InterruptedException stop) { interrupted = true; break join; }
                }
            }
            int count;
            long bytes;
            boolean indexed;
            // From here on a worker still on the way stores nothing and writes no index (the job has moved on).
            synchronized (run) { run.closed = true; count = run.count; bytes = run.bytes; indexed = run.indexed; }
            if (count == 0) {
                return tfcFallback(interrupted || guard.isCancelled() ? "cancelled"
                        : System.currentTimeMillis() > deadlineMs ? "deadline" : "all-failed");
            }
            if (!indexed) return tfcFallback("index-write");
            try { enforceQuota(live); } catch (Throwable ignored) { }
            long ms = System.currentTimeMillis() - t0;
            log("sp75 tfc hit n=" + count + " ms=" + ms + " bytes=" + bytes);
            return new Result(imdb, "", false, count, count, bytes, ms, false);
        } catch (Throwable bad) {
            return tfcFallback("error");
        }
    }

    /** SP-343: a show that is not on the built-in list asks the public store for at most this many files (-0, -1, -2). */
    static final int UNLISTED_MAX = 3;
    /** SP-343: the page a clip fetched for an unlisted show carries (no slug names it; never a TelevisionTunes page). */
    static final String UNLISTED_PAGE = "sp343_unlisted";

    /** SP-343: how long a show with this many misses in a row is not asked again: 5 min, 1 h, then a day (on-demand fingerprints appear a minute or two after a first play). */
    static long missWaitMs(int misses) { return misses <= 1 ? 5 * 60_000L : misses == 2 ? 3600_000L : TFC_CHECK_MS; }
    static String missWaitText(int misses) { return misses <= 1 ? "5 min" : misses == 2 ? "1 h" : "24 h"; }

    /**
     * SP-343: a show NOT on the built-in list (and not anime: the caller already returned for anime) asks the public
     * fingerprint store for {@code <id>-0}, then -1, -2, stopping at the first miss, on the same job and with the
     * same fetch, validation, storage and index code as a listed show (sequential: a miss ends it). No website
     * search, no match gate. Only a 404 on the first file counts as "this show has nothing": it is remembered on disk
     * with a back-off ({@code <id>.sp75.nofp} holds the time and the miss count, so it survives a restart): asked again after 5 min, then 1 h, then daily; a hit resets it; offline, a timeout or a bad file is
     * not a miss. Returns null (nothing stored, the old path runs) on a miss, a failure or inside the back-off.
     */
    private static Result tfcFetchUnlisted(File themesDir, String imdb, PlaybackGuard guard, long t0) {
        File live = liveDir(themesDir), nofp = new File(live, safeBase(imdb) + ".sp75.nofp");
        try {
            long now = System.currentTimeMillis(), at = 0;
            int misses = 0;
            try {
                String[] f = new String(java.nio.file.Files.readAllBytes(nofp.toPath()), "UTF-8").trim().split("\\s+");
                at = Long.parseLong(f[0]);
                misses = f.length > 1 ? Integer.parseInt(f[1]) : 1;
            } catch (Throwable none) { at = 0; }
            if (at > 0 && now >= at && now - at < missWaitMs(misses)) return null; // asked lately: no request (nothing is polled: the next play asks again)
            String[] urls = new String[UNLISTED_MAX], slugs = new String[UNLISTED_MAX];
            for (int i = 0; i < UNLISTED_MAX; i++) { urls[i] = TfcSource.url(imdb, i); slugs[i] = UNLISTED_PAGE; }
            if (urls[0] == null || guard.isCancelled()) return null;
            live.mkdirs();
            String tn = Thread.currentThread().getName();
            TfcRun run = new TfcRun(live, imdb, slugs, urls, guard, tn.equals("oneahead-sp309-prewarm") || tn.equals("oneahead-sp309-screen"));
            for (int i = 0; i < UNLISTED_MAX && !guard.isCancelled() && System.currentTimeMillis() < t0 + SHOW_TOTAL_MS; i++) {
                tfcOne(run, i);
                if (run.stored[i] == null) break; // the first miss ends it
            }
            int count;
            long bytes;
            boolean indexed;
            synchronized (run) { run.closed = true; count = run.count; bytes = run.bytes; indexed = run.indexed; }
            if (count == 0) {
                if ("404".equals(run.miss)) {
                    writeFile(nofp, (System.currentTimeMillis() + " " + Math.min(misses + 1, 3)).getBytes("UTF-8"));
                    log("sp343 unlisted none id=" + imdb + " (asked again after " + missWaitText(misses + 1) + ")");
                }
                return null;
            }
            if (!indexed) return tfcFallback("index-write");
            nofp.delete();
            try { enforceQuota(live); } catch (Throwable ignored) { }
            log("sp343 unlisted fetch id=" + imdb + " files=" + count);
            return new Result(imdb, "", false, count, count, bytes, System.currentTimeMillis() - t0, false);
        } catch (Throwable bad) {
            return tfcFallback("error");
        }
    }

    /** tvdb and name the show's index already holds ("" when there is none or it is unreadable). */
    private static String[] indexIds(File live, String imdb) {
        try {
            File idx = new File(live, safeBase(imdb) + ".sp75.json");
            if (!idx.isFile()) return new String[]{"", ""};
            JSONObject o = new JSONObject(new String(java.nio.file.Files.readAllBytes(idx.toPath()), "UTF-8"));
            return new String[]{o.optString("tvdb", ""), o.optString("name", "")};
        } catch (Throwable ignored) {
            return new String[]{"", ""};
        }
    }

    private static Result tfcFallback(String why) {
        log("sp75 tfc fallback reason=" + why);
        return null;
    }

    /**
     * SP-335: a stored TVT clip is used only when its show is on the built-in list and its page is one of the show's
     * listed slugs (fingerprints and Plex clips are not touched here: SP-336 and the Plex path own them). A clip the
     * retired runtime search stored on a device is dropped the first time it is met, with the show's stored clips, its
     * index and the skip times derived from them; the next play fetches what the list names. An empty list (failed
     * to load) drops nothing. Returns true when it dropped. Never throws.
     */
    static boolean purgeSearchClips(File themesDir, String imdb) {
        try {
            if (TvtMap.size() == 0) return false;
            TvtMap.Hit hit = TvtMap.lookup(imdb);
            boolean stale = false;
            for (Clip c : listClips(themesDir, imdb)) {
                if ("plex".equals(c.source) || isTfc(c)) continue;
                boolean listed = false;
                if (hit != null) for (String s : hit.slugs) if (s.equals(c.page)) listed = true;
                if (!listed) stale = true;
            }
            if (!stale) return false;
            File live = liveDir(themesDir);
            final String pre = safeBase(imdb) + ".sp75.";
            File[] all = live.listFiles((d, nm) -> nm.startsWith(pre));
            if (all != null) for (File f : all) if (!f.getName().endsWith(".sp75.redo")) f.delete(); // an unconsumed mark stays
            int dropped = Tt27Forget.dropThemeDerived(themesDir.getParentFile(), imdb);
            log("sp335 purge show=" + imdb + " dropped_derived=" + dropped);
            try { writeFile(new File(live, safeBase(imdb) + ".sp75.redo"), new byte[]{1}); } catch (Throwable noMark) { } // as SP-336: see tfcFetch
            return true;
        } catch (Throwable bad) {
            return false;
        }
    }

    /** SP-336: a show's stored fingerprints are compared with the published ones at most this often (file age). */
    static final long TFC_CHECK_MS = 24L * 3600_000L;
    private static final java.util.Set<String> SP336_INFLIGHT =
            java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<String, Boolean>());
    /** SP-336: last check per show in this process (a file system that keeps no modification time checks once per run). */
    private static final java.util.Map<String, Long> SP336_LAST = new java.util.concurrent.ConcurrentHashMap<>();

    /** SP-336: on a cache hit, when the show's oldest stored .tfc is a day old, check it on a background thread. */
    static void tfcCheckLater(final File themesDir, final String imdb) {
        try {
            long oldest = Long.MAX_VALUE;
            for (Clip c : listClips(themesDir, imdb)) if (isTfc(c)) oldest = Math.min(oldest, new File(liveDir(themesDir), c.file).lastModified());
            long now = System.currentTimeMillis(), last = SP336_LAST.getOrDefault(imdb, Long.MIN_VALUE / 2);
            if (oldest == Long.MAX_VALUE || now - oldest < TFC_CHECK_MS || now - last < TFC_CHECK_MS || !SP336_INFLIGHT.add(imdb)) return;
            Thread t = new Thread(() -> { try { tfcCheck(themesDir, imdb); } finally { SP336_INFLIGHT.remove(imdb); } }, "oneahead-sp336-check");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            try { t.start(); } catch (Throwable notStarted) { SP336_INFLIGHT.remove(imdb); } // (review) no stuck show
        } catch (Throwable ignored) { /* the stored clips stay in use */ }
    }

    /**
     * SP-336: a stored .tfc was never fetched again, so a TV kept a clip the database had since replaced (Downton S1E3 on
     * 12-18: the 73 s 1.0x clip, not the re-speeded one) or removed as another show's song. Each stored clip is compared
     * with the built-in list (same slug at the same index) and with the published bytes. When any clip is replaced,
     * removed (404) or the show is no longer listed, every stored clip of the show and its index go, and so do the skip
     * times derived from them (Tt27Forget.dropThemeDerived): the next play fetches the list's clips again and re-derives
     * them. No answer (offline, timeout): kept. A clip found unchanged is not checked again for a day. Returns the outcome.
     */
    static String tfcCheck(File themesDir, String imdb) {
        String why = "none";
        try {
            File live = liveDir(themesDir);
            List<Clip> tfc = new ArrayList<>();
            for (Clip c : listClips(themesDir, imdb)) if (isTfc(c)) tfc.add(c);
            if (tfc.isEmpty()) return why;
            if (TvtMap.size() == 0) return "no-list"; // a list that failed to load is not "every show removed"
            TvtMap.Hit hit = TvtMap.lookup(imdb);
            boolean unl = hit == null; // SP-343: clips fetched for a show that is not listed are compared with the published bytes only
            for (Clip c : tfc) if (!UNLISTED_PAGE.equals(c.page)) unl = false;
            why = hit == null && !unl ? "unlisted" : "same";
            int n = hit == null ? 0 : Math.min(hit.slugs.length, TFC_MAX_CLIPS);
            for (int k = 0; k < tfc.size() && "same".equals(why); k++) {
                Clip c = tfc.get(k);
                int i = -1;
                try { i = Integer.parseInt(c.file.substring(c.file.lastIndexOf(".tvt") + 4, c.file.length() - 4)); } catch (RuntimeException bad) { }
                if (i < 0 || (unl ? i >= UNLISTED_MAX : i >= n || !hit.slugs[i].equals(c.page))) { why = "removed"; break; }
                TfcSource.Res res = TfcSource.fetchValid(TfcSource.url(imdb, i), "sp336-" + safeBase(imdb), PlaybackGuard.NONE);
                if ("404".equals(res.reason)) why = "removed";
                else if (res.data == null) why = "offline";
                else if (!java.util.Arrays.equals(res.data, java.nio.file.Files.readAllBytes(new File(live, c.file).toPath()))) why = "changed";
            }
            if (unl && "same".equals(why) && tfc.size() < UNLISTED_MAX // SP-343: a file published after the first fetch (-1 next to -0)
                    && TfcSource.fetchValid(TfcSource.url(imdb, tfc.size()), "sp343-" + safeBase(imdb), PlaybackGuard.NONE).data != null) why = "changed";
            int dropped = 0;
            if ("same".equals(why) || "offline".equals(why)) {
                long now = System.currentTimeMillis();
                for (Clip c : tfc) if (!new File(live, c.file).setLastModified(now)) SP336_LAST.put(imdb, now);
            } else {
                final String pre = safeBase(imdb) + ".sp75.tvt"; // (review) also a clip a late worker stored unindexed
                File[] all = live.listFiles((d, nm) -> nm.startsWith(pre) && nm.endsWith(".tfc"));
                if (all != null) for (File f : all) if (f.delete()) dropped++;
                new File(live, safeBase(imdb) + ".sp75.json").delete();
                dropped += Tt27Forget.dropThemeDerived(themesDir.getParentFile(), imdb);
                writeFile(new File(live, safeBase(imdb) + ".sp75.redo"), new byte[]{1}); // (review) see tfcFetch
            }
            log("sp336 tfc check show=" + imdb + " why=" + why + " clips=" + tfc.size() + " dropped=" + dropped);
        } catch (Throwable bad) {
            why = "error";
        }
        return why;
    }

    /** One clip of a listed show: reuse a valid stored file, else fetch + validate + store; then index it. */
    private static void tfcOne(TfcRun r, int i) {
        long t = System.currentTimeMillis();
        try {
            String base = safeBase(r.imdb) + ".sp75.tvt" + i;
            String id = "sp309-" + base, fn = base + ".tfc";
            File f = new File(r.live, fn);
            byte[] data = null;
            boolean reused = false;
            if (f.isFile()) {
                try {
                    byte[] have = java.nio.file.Files.readAllBytes(f.toPath());
                    if (have.length > 0 && have.length <= ThemeCompact.MAX_BYTES
                            && ThemeCompact.decode(have, id) != null) { data = have; reused = true; }
                    else f.delete();
                } catch (Throwable ignored) { data = null; }
            }
            if (data == null) {
                TfcSource.Res res = TfcSource.fetchValid(r.urls[i], id, r.guard);
                if (res.data == null) { r.miss = res.reason; log("sp75 tfc miss reason=" + res.reason + " i=" + i); return; }
                data = res.data;
                synchronized (r) { if (r.closed) return; }
                writeFile(f, data);
            }
            boolean drop = false;
            synchronized (r) {
                if (r.closed) return; // the job gave up (deadline, cancel): the file stays, the index is not touched
                r.stored[i] = new Clip("tvt", "", r.slugs[i], fn, data.length);
                r.count++;
                r.bytes += data.length;
                List<Clip> cur = new ArrayList<>();
                for (Clip c : r.stored) if (c != null) cur.add(c);
                try {
                    String[] ids = indexIds(r.live, r.imdb); // keep the tvdb a fill or an earlier run stored
                    writeIndex(r.live, r.imdb, ids[0], ids[1], cur);
                    r.indexed = true;
                    if (!r.released) { r.released = true; drop = r.onPrewarm; }
                } catch (Throwable bad) { /* an earlier index (if any) still lists the earlier clips */ }
            }
            // Ready now: the first stored clip drops the in-flight mark, the others are still on the way.
            if (drop) SP309_PREWARM_INFLIGHT.remove(r.imdb);
            log("sp75 tfc clip i=" + i + " ms=" + (System.currentTimeMillis() - t) + " bytes=" + data.length
                    + (reused ? " stored=1" : ""));
        } catch (Throwable bad) {
            log("sp75 tfc miss reason=error i=" + i);
        }
    }

    /**
     * SP-313 fill: once the listed clips are stored and built, finish on the same job what the old
     * path would have stored for the show (Cinemeta tvdb + name, then the Plex clip, old
     * timeouts) and rewrite the index in the old order (plex first, then the tvt clips) so P2
     * ({@link #maybeLocateAndSkip}) still finds a tvdb and a Plex clip. The tvt clips are usable
     * the whole time (the prewarm in-flight mark is dropped before the first request). A failed
     * fill leaves clips and index as they are: logged, no neg-cache, never throws.
     */
    static Result tvtMapFill(File themesDir, String imdb, PlaybackGuard guard, ByteBudget budget,
            long pace, Result mapped, long t0) {
        return tvtMapFill(themesDir, imdb, guard, budget, pace, mapped, t0, true);
    }

    /** {@code withPlex} false (SP-315, fingerprint clips): Cinemeta tvdb + name only, no Plex request. */
    static Result tvtMapFill(File themesDir, String imdb, PlaybackGuard guard, ByteBudget budget,
            long pace, Result mapped, long t0, boolean withPlex) {
        long tF = System.currentTimeMillis();
        try {
            String tn = Thread.currentThread().getName();
            if (tn.equals("oneahead-sp309-prewarm") || tn.equals("oneahead-sp309-screen"))
                SP309_PREWARM_INFLIGHT.remove(imdb);
            long deadlineMs = t0 + SHOW_TOTAL_MS; // the show's one 90 s budget, shared with the clips
            if (guard.isCancelled() || tF > deadlineMs) return tvtMapFillFail("cancelled", imdb, mapped);
            String tvdb, name;
            try {
                String[] ids = cinemetaIds(imdb);
                tvdb = ids[0]; name = ids[1];
            } catch (Throwable bad) {
                count(bad, new int[2], hostOf(CINEMETA_SERIES));
                step("cinemeta", imdb, tF, "fail");
                return tvtMapFillFail("cinemeta", imdb, mapped);
            }
            step("cinemeta", imdb, tF, name.isEmpty() ? "none" : "ok");
            List<Clip> clips = new ArrayList<>(), tvt = new ArrayList<>();
            for (Clip c : listClips(themesDir, imdb)) if ("tvt".equals(c.source)) tvt.add(c);
            if (tvt.isEmpty()) return tvtMapFillFail("no-clips", imdb, mapped);
            File live = liveDir(themesDir);
            long total = 0;
            for (Clip c : tvt) total += c.bytes;
            boolean plexOk = false;
            String plex = withPlex ? plexUrl(tvdb) : "";
            if (!plex.isEmpty() && total < SHOW_CAP && !guard.isCancelled()
                    && System.currentTimeMillis() <= deadlineMs) {
                long tP = System.currentTimeMillis();
                try {
                    byte[] raw = download(plex, guard, budget, pace, deadlineMs);
                    if (total + raw.length <= SHOW_CAP) {
                        String fn = safeBase(imdb) + ".sp75.plex.mp3";
                        writeFile(new File(live, fn), raw);
                        clips.add(new Clip("plex", plex, "", fn, raw.length));
                        total += raw.length;
                        plexOk = true;
                    }
                } catch (Throwable bad) { count(bad, new int[2], null); }
                step("plex", imdb, tP, plexOk ? "ok" : "fail");
            }
            // A cancelled/expired job must not store "tvdb, no Plex": readCache would hit forever.
            if (!plex.isEmpty() && !plexOk && (guard.isCancelled() || System.currentTimeMillis() > deadlineMs))
                return tvtMapFillFail("cancelled", imdb, mapped);
            clips.addAll(tvt);
            writeIndex(live, imdb, tvdb, name, clips);
            try { enforceQuota(live); } catch (Throwable ignored) { }
            long ms = System.currentTimeMillis() - tF;
            log("sp75 tvtmap fill ok ms=" + ms + " tvdb=" + (tvdb.isEmpty() ? 0 : 1) + " plex="
                    + (plexOk ? 1 : 0) + " show=" + imdb);
            return new Result(imdb, tvdb, plexOk, tvt.size(), tvt.size(), total,
                    mapped.ms + ms, false);
        } catch (Throwable bad) {
            return tvtMapFillFail("error", imdb, mapped);
        }
    }

    private static Result tvtMapFillFail(String why, String imdb, Result mapped) {
        log("sp75 tvtmap fill fail reason=" + why + " show=" + imdb);
        return mapped;
    }

    static String line(String imdb, String tvdb, boolean plexOk, int cands, int fetched, long bytes, long ms) {
        return "sp75 themes show=" + imdb + " tvdb=" + (tvdb == null || tvdb.isEmpty() ? "none" : tvdb)
                + " plex=" + (plexOk ? "ok" : "none") + " tvt=" + cands + "/" + fetched
                + " bytes=" + bytes + " ms=" + ms;
    }

    private static void writeIndex(File dir, String imdb, String tvdb, String name, List<Clip> clips)
            throws Exception {
        JSONObject o = new JSONObject();
        o.put("imdb", imdb);
        o.put("tvdb", tvdb);
        o.put("name", name);
        JSONArray arr = new JSONArray();
        for (Clip c : clips) {
            JSONObject e = new JSONObject();
            e.put("source", c.source);
            e.put("url", c.url);
            e.put("page", c.page);
            e.put("file", c.file);
            e.put("bytes", c.bytes);
            e.put("duration", -1); // unknown at fetch time; P2 decodes as it needs
            arr.put(e);
        }
        o.put("clips", arr);
        writeFile(new File(dir, safeBase(imdb) + ".sp75.json"), o.toString(1).getBytes("UTF-8"));
    }

    /** Stored result when the index and every listed file match; null on any miss. */
    static Result readCache(File dir, String imdb) {
        try {
            File idx = new File(dir, safeBase(imdb) + ".sp75.json");
            if (!idx.isFile()) return null;
            String s = new String(java.nio.file.Files.readAllBytes(idx.toPath()), "UTF-8");
            JSONObject o = new JSONObject(s);
            JSONArray arr = o.optJSONArray("clips");
            if (arr == null || arr.length() == 0) return null;
            boolean plexOk = false;
            int tvt = 0;
            long bytes = 0;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject e = arr.optJSONObject(i);
                if (e == null) return null;
                String fn = e.optString("file", "");
                long want = e.optLong("bytes", -1);
                if (fn.isEmpty() || want <= 0) return null;
                File f = new File(dir, fn);
                if (!f.isFile() || f.length() != want) return null;
                bytes += want;
                if ("plex".equals(e.optString("source", ""))) plexOk = true;
                else tvt++;
            }
            return new Result(imdb, o.optString("tvdb", ""), plexOk, tvt, tvt, bytes, 0, true);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ---- P2: locate the theme song in the playing episode and auto-skip -------

    /** Source tag of the P2 auto-skip segment (stored result + hand-off). */
    static final String LIVE_SOURCE = "theme-live";
    /** Playing-head window (s): first min(this, duration); never a partial head. */
    static final double HEAD_WIN_S = 600.0;
    /** Full-band reader rate before the Chromaprint resample (MonoDownsampler output). */
    static final int HEAD_RATE = 48000;
    /** Decoder-tail rounding accepted on the head read (s); anything shorter is partial. */
    static final double HEAD_TAIL_TOL_S = 0.5;

    /** Decoded mono PCM plus its sample rate. */
    static final class Pcm {
        final short[] s;
        final int rate;
        Pcm(short[] s, int rate) { this.s = s; this.rate = rate; }
    }

    /** Test seam: playing-head PCM (production reads the episode URL, gateless). */
    interface HeadPcmFactory { Pcm head(String url, double winSec) throws Exception; }

    /** Test seam: clip-file PCM (production decodes the cached MP3 on the worker). */
    interface ClipPcmFactory { Pcm clip(File mp3) throws Exception; }

    static volatile HeadPcmFactory headPcmOverride;
    static volatile ClipPcmFactory clipPcmOverride;
    /** Test seam: 8 kHz float mono PCM for SP-309c ThemeLive .tfp build. */
    interface Clip8kFactory { float[] clip8k(File mp3) throws Exception; }
    static volatile Clip8kFactory clip8kOverride;
    /** SP-309c: duration bounds for live-action TelevisionTunes ThemeLive .tfp clips. */
    static final double LIVE_TFP_MIN_S = 15.0, LIVE_TFP_MAX_S = 135.0;

    /** Chromaprint codes plus the code-aligned silence mask of one audio. */
    static final class Codes {
        final int[] codes;
        final boolean[] sil;
        Codes(int[] codes, boolean[] sil) { this.codes = codes; this.sil = sil; }
    }

    /** Live-action code cache: themes/live/chroma/<show>/<clip>.chroma (+ .chrmask). */
    static File chromaDir(File themesDir) {
        return themesDir == null ? null : new File(liveDir(themesDir), "chroma");
    }

    /** Code-store key of one cached clip (the index file name without .mp3). */
    /** SP-315: true for a clip stored as a compact fingerprint (.tfc) instead of an MP3. */
    static boolean isTfc(Clip c) {
        return c != null && c.file != null && c.file.endsWith(".tfc");
    }

    static String clipKey(Clip c) {
        String f = c == null || c.file == null ? "" : c.file;
        return f.endsWith(".mp3") || f.endsWith(".tfc") ? f.substring(0, f.length() - 4) : f;
    }

    /** Clips the P1 index lists for this show, in index order; empty when nothing cached. */
    static List<Clip> listClips(File themesDir, String imdb) {
        List<Clip> out = new ArrayList<>();
        try {
            File live = liveDir(themesDir);
            File idx = new File(live, safeBase(imdb) + ".sp75.json");
            if (!idx.isFile()) return out;
            JSONObject o = new JSONObject(
                    new String(java.nio.file.Files.readAllBytes(idx.toPath()), "UTF-8"));
            JSONArray arr = o.optJSONArray("clips");
            if (arr == null) return out;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject e = arr.optJSONObject(i);
                if (e == null) continue;
                out.add(new Clip(e.optString("source", ""), e.optString("url", ""),
                        e.optString("page", ""), e.optString("file", ""),
                        e.optLong("bytes", 0)));
            }
        } catch (Throwable ignored) { }
        return out;
    }

    /** S:E tag of a Stremio video id for the locate line ("" when it does not parse). */
    static String epTag(String videoId) {
        try {
            int[] se = app.tikkamasalla.stremio.introskip.StreamRanker.requestOf(videoId);
            if (se == null || se.length < 2 || se[0] < 1 || se[1] <= 0) return "";
            return se[0] + ":" + se[1];
        } catch (Throwable bad) {
            return "";
        }
    }

    /** Gated episode-head source: every range read counts against the shared 2-slot
     * TorBox cap (fail-fast, no retries) and reuses the resolved-URL cache. Never gateless. */
    static HttpRangeSource sp75HeadSource(String url, PlaybackGuard guard, ByteBudget budget, long pace) {
        HttpRangeSource src = new HttpRangeSource(url, guard, budget, pace, null, UA);
        src.failFastOnRateLimit = true;
        src.maxErrors = 0;
        return src;
    }

    /** Episode key of one playing head, scoped to the playing file as well as the
     * episode: video id + fileSize + headHash (the pair OneAheadResult keys on) + window.
     * Another release of the same episode has a different identity, so its cached codes
     * can never be reused for this file; the header beside the codes enforces the same
     * rule for blobs SP-68's runner tap writes. Any mismatch is a miss. */
    static String headEpisodeKey(String videoId, long fileSize, long headHash, double winSec) {
        String base = videoId == null ? "" : videoId;
        long winMs = Math.round(Math.max(0.0, winSec) * 1000.0);
        return base + "_" + fileSize + "_" + Long.toHexString(headHash) + "_" + winMs;
    }

    /** Window length of one head key in ms (must match {@link #headEpisodeKey}). */
    static long headWinMs(double winSec) {
        return Math.round(Math.max(0.0, winSec) * 1000.0);
    }

    /** Codes-shortfall tolerance (s) on a store hit: the encoder emits fewer codes than
     * the window (one 4096-sample frame plus the 5-tap chroma filter and classifier
     * delays, about 2.8 s at 11025 Hz), so a hit must only cover winSec within this. */
    static final double HEAD_CODE_TOL_S = 5.0;

    /** Silence-mask sidecar of one stored head (a sibling of the ChromaCodeStore blob). */
    static File headMaskFile(File themesDir, String imdb, String epKey) {
        try {
            File dir = chromaDir(themesDir);
            if (dir == null) return null;
            File blob = ChromaCodeStore.fileFor(dir, imdb == null ? "" : imdb,
                    epKey == null ? "" : epKey);
            if (blob == null || blob.getParentFile() == null) return null;
            return new File(blob.getParentFile(), ChromaCodeStore.sanitize(epKey) + ".chrmask");
        } catch (Throwable bad) {
            return null;
        }
    }

    /** Throws CANCELLED when the job died; sleeps while the player needs the decoder. */
    static void pollGuard(PlaybackGuard guard) throws DemuxException {
        if (guard == null || guard.isCancelled())
            throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
        while (guard.shouldPause() && !guard.isCancelled()) {
            try { Thread.sleep(250); }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new DemuxException(DemuxException.Kind.CANCELLED, "interrupted");
            }
        }
        if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
    }

    /** Head codes + silence mask from a previous read of THIS playing file (runner tap
     * or P2); null on any miss: unknown identity, a blob whose stored identity or
     * window differs (another release, legacy no-identity blob), or codes too short
     * for the window. The store-first lookup that keeps repeat jobs off TorBox. */
    static Codes loadHeadCodes(File themesDir, String imdb, String videoId,
            long fileSize, long headHash, double winSec) {
        try {
            if (videoId == null || videoId.isEmpty()) return null;
            if (fileSize <= 0 || headHash == 0) return null;
            String epKey = headEpisodeKey(videoId, fileSize, headHash, winSec);
            File dir = chromaDir(themesDir);
            if (dir == null) return null;
            int[] codes = ChromaCodeStore.loadHead(dir, imdb == null ? "" : imdb, epKey,
                    fileSize, headHash, headWinMs(winSec));
            if (codes == null || codes.length == 0) return null;
            if (codes.length * ChromaPrint.SECONDS_PER_CODE < winSec - HEAD_CODE_TOL_S) return null;
            File maskFile = headMaskFile(themesDir, imdb, epKey);
            if (maskFile == null || !maskFile.isFile() || maskFile.length() != codes.length) return null;
            byte[] mb = java.nio.file.Files.readAllBytes(maskFile.toPath());
            boolean[] sil = new boolean[mb.length];
            for (int i = 0; i < mb.length; i++) sil[i] = mb[i] != 0;
            return new Codes(codes, sil);
        } catch (Throwable bad) {
            return null;
        }
    }

    /** Stores one head read under the playing file's identity; never throws (a miss
     * re-reads). Refuses unknown identity: nothing unscoped is ever stored. */
    static void saveHeadCodes(File themesDir, String imdb, String videoId,
            long fileSize, long headHash, double winSec, Codes c) {
        try {
            if (videoId == null || videoId.isEmpty()) return;
            if (fileSize <= 0 || headHash == 0) return;
            if (c == null || c.codes == null || c.sil == null) return;
            if (c.codes.length == 0 || c.sil.length != c.codes.length) return;
            String epKey = headEpisodeKey(videoId, fileSize, headHash, winSec);
            File dir = chromaDir(themesDir);
            if (dir == null) return;
            ChromaCodeStore.saveHead(dir, imdb == null ? "" : imdb, epKey,
                    fileSize, headHash, headWinMs(winSec), c.codes);
            byte[] mb = new byte[c.sil.length];
            for (int i = 0; i < mb.length; i++) mb[i] = (byte) (c.sil[i] ? 1 : 0);
            File maskFile = headMaskFile(themesDir, imdb, epKey);
            if (maskFile == null) return;
            if (maskFile.getParentFile() != null) maskFile.getParentFile().mkdirs();
            File tmp = new File(maskFile.getParentFile(), maskFile.getName() + ".tmp");
            java.nio.file.Files.write(tmp.toPath(), mb);
            if (!tmp.renameTo(maskFile)) maskFile.delete();
        } catch (Throwable ignored) { /* a code miss re-reads; never fatal */ }
    }

    /** Incremental equivalent of {@link ChromaPrint#silenceMask}: feed 11025 Hz mono in any
     * chunk sizes; {@link #finish} returns the identical mask (same frame windows, same
     * 3-frame run rule, truncated to the code count like the one-shot). */
    static final class StreamingSilence {
        final List<Boolean> below = new ArrayList<>();
        final short[] pending = new short[ChromaPrint.FRAME_SIZE];
        int pend;
        long fed;
        final double thrSq;

        StreamingSilence() {
            double thr = 32768.0 * Math.pow(10.0, ChromaPrint.SILENCE_DBFS / 20.0);
            thrSq = thr * thr * ChromaPrint.FRAME_SIZE;
        }

        void feed(short[] pcm, int off, int len) {
            int end = off + len;
            while (off < end) {
                int n = Math.min(pending.length - pend, end - off);
                System.arraycopy(pcm, off, pending, pend, n);
                pend += n;
                off += n;
                while (pend >= ChromaPrint.FRAME_SIZE) {
                    long sumSq = 0;
                    for (int i = 0; i < ChromaPrint.FRAME_SIZE; i++) {
                        long v = pending[i];
                        sumSq += v * v;
                    }
                    below.add(sumSq < thrSq);
                    int keep = pend - ChromaPrint.HOP;
                    System.arraycopy(pending, ChromaPrint.HOP, pending, 0, keep);
                    pend = keep;
                }
            }
            fed += len;
        }

        boolean[] finish() {
            boolean[] sil = new boolean[below.size()];
            int run = 0;
            for (int f = 0; f <= below.size(); f++) {
                if (f < below.size() && below.get(f)) {
                    run++;
                } else {
                    if (run >= ChromaPrint.SILENCE_MIN_FRAMES)
                        java.util.Arrays.fill(sil, f - run, f, true);
                    run = 0;
                }
            }
            return java.util.Arrays.copyOf(sil, Math.min(sil.length, ChromaPrint.codeCount((int) fed)));
        }
    }

    /** Gap-tracking full-band head collector: 48 kHz chunks stream straight into the
     * resampler (never retained); the window must arrive whole, never partial. Array index
     * i is exactly i / HEAD_RATE on the episode clock: any hole, overlap, pre-roll or
     * wrong-rate chunk is a gap, and a gap is a DROP. */
    static final class HeadSink implements PcmSink {
        final ChromaResampler resampler = new ChromaResampler(HEAD_RATE);
        final ChromaPrint.StreamingEncoder encoder = new ChromaPrint.StreamingEncoder();
        final StreamingSilence silence = new StreamingSilence();
        final PlaybackGuard guard;
        long total;
        boolean gap;

        HeadSink(PlaybackGuard guard) {
            this.guard = guard == null ? PlaybackGuard.NONE : guard;
        }

        @Override public void onPcm(short[] mono, int count, int sampleRate, long ptsUs) throws DemuxException {
            pollGuard(guard);
            if (sampleRate != HEAD_RATE || ptsUs < 0) { gap = true; return; }
            int at = (int) Math.round(ptsUs / 1e6 * HEAD_RATE);
            if (at < 0) { gap = true; return; }
            if (Math.abs((long) at - total) > 2) { gap = true; return; }
            resampler.feed(mono, 0, count);
            total += count;
        }

        /** True only for a gap-free window covering [0, need) within decoder-tail tolerance. */
        boolean complete(int need) {
            return !gap && total >= need - (int) (HEAD_TAIL_TOL_S * HEAD_RATE);
        }

        /** Encodes everything accepted so far; null when shorter than one frame.
         * Checks the guard every 64k-sample chunk, so a pause sleeps and a cancel drops
         * within one chunk, not after the whole 600 s pass. No second full-length copy
         * in this file (the one copy left is ChromaResampler.finish()'s own). */
        Codes codes() throws DemuxException {
            short[] s;
            try { s = resampler.finish(); } catch (Throwable bad) { return null; }
            if (s == null || s.length < ChromaPrint.FRAME_SIZE) return null;
            for (int off = 0; off < s.length; ) {
                pollGuard(guard);
                int n = Math.min(65536, s.length - off);
                encoder.feed(s, off, n);
                silence.feed(s, off, n);
                off += n;
            }
            int[] out = encoder.finish();
            if (out == null || out.length == 0) return null;
            boolean[] sil = silence.finish();
            if (sil == null || sil.length != out.length) return null;
            return new Codes(out, sil);
        }
    }

    /**
     * First winSec seconds of the episode as Chromaprint codes. The store comes first
     * (SP-68's runner tap writes every episode it reads there, P2 saves its own gated reads
     * too, so repeat jobs add zero TorBox traffic) scoped to the playing file's identity
     * (fileSize + headHash) and window: a cached head from another release is a miss, never
     * reused. ONLY on a miss is the head read through
     * the shared gate and URL cache under the 2-request cap (fail-fast, no retries). The
     * window must arrive gap-free and whole, else the caller drops (never a partial head).
     */
    static Codes readHeadCodes(File themesDir, String imdb, String videoId, long fileSize, long headHash,
            String url, double winSec, PlaybackGuard guard, ByteBudget budget, long pace) throws Exception {
        Codes hit = loadHeadCodes(themesDir, imdb, videoId, fileSize, headHash, winSec);
        if (hit != null) return hit;
        HeadPcmFactory o = headPcmOverride;
        if (o != null) {
            Codes c = toCodes(o.head(url, winSec));
            if (c == null) throw new DemuxException(DemuxException.Kind.MALFORMED, "partial head");
            return c;
        }
        HttpRangeSource src = sp75HeadSource(url, guard, budget, pace);
        AudioWindowReader r = new AudioWindowReader(src,
                OneAheadAndroid.decoders(msg -> log(msg)), guard, budget, HEAD_RATE, msg -> log(msg));
        try {
            r.prepare(new TrackChooser.Request(null, 0));
            HeadSink sink = new HeadSink(guard);
            AudioWindowReader.SliceResult res = r.read(0, winSec, sink);
            if (!res.ok() || sink.gap) {
                throw new DemuxException(DemuxException.Kind.MALFORMED, "untrusted head");
            }
            int need = (int) Math.round(winSec * HEAD_RATE);
            if (!sink.complete(need)) {
                throw new DemuxException(DemuxException.Kind.MALFORMED, "partial head");
            }
            Codes c = sink.codes();
            if (c == null) throw new DemuxException(DemuxException.Kind.MALFORMED, "partial head");
            try { saveHeadCodes(themesDir, imdb, videoId, fileSize, headHash, winSec, c); }
            catch (Throwable ignored) { }
            return c;
        } finally {
            r.release();
        }
    }

    /** Software MP3 decode of one cached clip to 11025 Hz mono (production path, worker only). */
    static Pcm decodeMp3To11025(File mp3, PlaybackGuard guard) throws Exception {
        ClipPcmFactory o = clipPcmOverride;
        if (o != null) return o.clip(mp3);
        return decodeMp3ToRate(mp3, ChromaPrint.SAMPLE_RATE, guard);
    }

    static Pcm decodeMp3ToRate(File mp3, int targetRate, PlaybackGuard guard) throws Exception {
        final int maxSamp = targetRate * 180;
        final List<short[]> chunks = new ArrayList<>();
        final int[] total = {0};
        PcmSink sink = new PcmSink() {
            @Override public void onPcm(short[] mono, int count, int sampleRate, long ptsUs) {
                int avail = maxSamp - total[0];
                if (avail <= 0) return;
                int take = Math.min(count, avail);
                short[] cp = new short[take];
                System.arraycopy(mono, 0, cp, 0, take);
                chunks.add(cp);
                total[0] += take;
            }
        };
        MonoDownsampler down = new MonoDownsampler(targetRate, sink, null);
        android.media.MediaExtractor ex = new android.media.MediaExtractor();
        try {
            ex.setDataSource(mp3.getAbsolutePath());
            int track = -1;
            String mime = null;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                String m = ex.getTrackFormat(i).getString(android.media.MediaFormat.KEY_MIME);
                if (m != null && m.startsWith("audio/")) { track = i; mime = m; break; }
            }
            if (track < 0) throw new DemuxException(DemuxException.Kind.NO_TRACK, "no audio track");
            ex.selectTrack(track);
            android.media.MediaFormat fmt = ex.getTrackFormat(track);
            android.media.MediaCodec codec =
                    android.media.MediaCodec.createByCodecName(softwareCodecName(mime));
            try {
                codec.configure(fmt, null, null, 0);
                codec.start();
                android.media.MediaFormat outFmt = fmt;
                android.media.MediaCodec.BufferInfo info = new android.media.MediaCodec.BufferInfo();
                boolean inEos = false, outEos = false;
                long decodedFrames = 0, lastProgress = System.currentTimeMillis();
                while (!outEos) {
                    if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                    while (guard.shouldPause() && !guard.isCancelled()) {
                        lastProgress = System.currentTimeMillis();
                        try { Thread.sleep(250); } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new DemuxException(DemuxException.Kind.CANCELLED, "interrupted");
                        }
                    }
                    boolean progressed = false;
                    for (int k = 0; k < 4 && !inEos; k++) {
                        int in = codec.dequeueInputBuffer(0);
                        if (in < 0) break;
                        progressed = true;
                        java.nio.ByteBuffer buf = codec.getInputBuffer(in);
                        int n = ex.readSampleData(buf, 0);
                        if (n < 0) {
                            codec.queueInputBuffer(in, 0, 0, 0,
                                    android.media.MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inEos = true;
                        } else {
                            codec.queueInputBuffer(in, 0, n, ex.getSampleTime(), 0);
                            ex.advance();
                        }
                    }
                    while (!outEos) {
                        int out = codec.dequeueOutputBuffer(info, progressed ? 0 : 2000);
                        if (out == android.media.MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                            progressed = true;
                            outFmt = codec.getOutputFormat();
                        } else if (out >= 0) {
                            progressed = true;
                            java.nio.ByteBuffer buf = codec.getOutputBuffer(out);
                            if (buf != null && info.size > 0) {
                                buf.position(info.offset);
                                buf.limit(info.offset + info.size);
                                buf.order(java.nio.ByteOrder.nativeOrder());
                                int enc = outFmt.containsKey(android.media.MediaFormat.KEY_PCM_ENCODING)
                                        ? outFmt.getInteger(android.media.MediaFormat.KEY_PCM_ENCODING)
                                        : android.media.AudioFormat.ENCODING_PCM_16BIT;
                                if (enc != android.media.AudioFormat.ENCODING_PCM_16BIT
                                        && enc != android.media.AudioFormat.ENCODING_PCM_FLOAT) {
                                    throw new DemuxException(DemuxException.Kind.DECODER_FAILED,
                                            "encoding " + enc);
                                }
                                int ch = outFmt.getInteger(android.media.MediaFormat.KEY_CHANNEL_COUNT);
                                int rate = outFmt.getInteger(android.media.MediaFormat.KEY_SAMPLE_RATE);
                                long ptsUs = decodedFrames * 1000000L / Math.max(rate, 1);
                                down.onDecoded(buf,
                                        enc == android.media.AudioFormat.ENCODING_PCM_FLOAT
                                                ? AudioDecoder.PCM_FLOAT : AudioDecoder.PCM_16BIT,
                                        ch, rate, ptsUs);
                                int width = enc == android.media.AudioFormat.ENCODING_PCM_FLOAT ? 4 : 2;
                                decodedFrames += info.size / Math.max(width * ch, 1);
                            }
                            codec.releaseOutputBuffer(out, false);
                            if ((info.flags & android.media.MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                outEos = true;
                            }
                        } else {
                            break;
                        }
                    }
                    long now = System.currentTimeMillis();
                    if (progressed) lastProgress = now;
                    else if (now - lastProgress > 30000) {
                        throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "decoder timeout");
                    }
                }
                down.flushBlock();
            } finally {
                try { codec.stop(); } catch (RuntimeException ignored) { }
                codec.release();
            }
        } finally {
            ex.release();
        }
        short[] all = new short[total[0]];
        int at = 0;
        for (short[] c : chunks) { System.arraycopy(c, 0, all, at, c.length); at += c.length; }
        if (at == 0) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "no samples");
        return new Pcm(all, targetRate);
    }

    /** A software decoder for the mime, never a hardware one the player may use. */
    private static String softwareCodecName(String mime) throws DemuxException {
        try {
            android.media.MediaCodecList list = new android.media.MediaCodecList(
                    android.media.MediaCodecList.REGULAR_CODECS);
            for (android.media.MediaCodecInfo info : list.getCodecInfos()) {
                if (info.isEncoder()) continue;
                boolean hardware = false;
                try { hardware = info.isHardwareAccelerated(); } catch (Throwable old) { /* API < 29 */ }
                if (hardware) continue;
                for (String type : info.getSupportedTypes()) {
                    if (type.equalsIgnoreCase(mime)) return info.getName();
                }
            }
        } catch (Throwable bad) {
            throw new DemuxException(DemuxException.Kind.DECODER_MISSING, bad.getClass().getSimpleName());
        }
        throw new DemuxException(DemuxException.Kind.DECODER_MISSING, "no software decoder");
    }

    /** Resample to 11025 Hz mono, encode with the streaming encoder, mask silence. */
    static Codes toCodes(Pcm pcm) {
        if (pcm == null || pcm.s == null || pcm.s.length == 0 || pcm.rate <= 0) return null;
        short[] s11025 = pcm.rate == ChromaPrint.SAMPLE_RATE ? pcm.s
                : ChromaResampler.convert(pcm.rate, pcm.s);
        if (s11025 == null || s11025.length < ChromaPrint.FRAME_SIZE) return null;
        ChromaPrint.StreamingEncoder e = new ChromaPrint.StreamingEncoder();
        e.feed(s11025, 0, s11025.length);
        int[] codes = e.finish();
        if (codes == null || codes.length == 0) return null;
        boolean[] sil = ChromaPrint.silenceMask(s11025);
        if (sil == null || sil.length != codes.length) return null;
        return new Codes(codes, sil);
    }

    /** Clip codes from the live-action ChromaCodeStore namespace, decoding once on a miss. */
    static Codes clipCodes(File themesDir, String imdb, Clip c, PlaybackGuard guard) {
        try {
            if (c == null || c.file == null || c.file.isEmpty() || isTfc(c)) return null; // no audio to code
            File dir = chromaDir(themesDir);
            if (dir == null) return null;
            String key = clipKey(c);
            int[] cached = ChromaCodeStore.load(dir, imdb, key);
            File maskFile = new File(ChromaCodeStore.fileFor(dir, imdb, key).getParentFile(),
                    key + ".chrmask");
            if (cached != null && cached.length > 0 && maskFile.isFile()
                    && maskFile.length() == cached.length) {
                byte[] mb = java.nio.file.Files.readAllBytes(maskFile.toPath());
                boolean[] sil = new boolean[mb.length];
                for (int i = 0; i < mb.length; i++) sil[i] = mb[i] != 0;
                return new Codes(cached, sil);
            }
            File mp3 = new File(liveDir(themesDir), c.file);
            if (!mp3.isFile()) return null;
            Pcm pcm = decodeMp3To11025(mp3, guard);
            Codes codes = toCodes(pcm);
            if (codes == null) return null;
            try {
                ChromaCodeStore.save(dir, imdb, key, codes.codes);
                byte[] mb = new byte[codes.sil.length];
                for (int i = 0; i < mb.length; i++) mb[i] = (byte) (codes.sil[i] ? 1 : 0);
                File tmp = new File(maskFile.getParentFile(), maskFile.getName() + ".tmp");
                java.nio.file.Files.write(tmp.toPath(), mb);
                if (!tmp.renameTo(maskFile)) maskFile.delete();
            } catch (Throwable ignored) { /* a code miss re-decodes; never fatal */ }
            return codes;
        } catch (Throwable bad) {
            return null;
        }
    }

    /**
     * P2 locate-and-skip for the episode playing now. Called from OneAheadTrigger right after
     * {@code OneAheadThemes.maybeFill} (the P1 fetch just refreshed the live/ cache). Entry
     * guards: live-action only (not anime), a certain show (S:E parses), TVDB id present, the
     * outcome has no intro yet, and the show has cached Plex/tvt clips. The head is the first
     * min(600 s, duration): the ChromaCodeStore episode codes come first (zero TorBox when the
     * runner tap or a previous job stored them for this exact file and window); ONLY on a miss the already-probed URL is read
     * through the shared gate and URL cache under the 2-request cap, fail-fast. A partial head
     * drops. Only a Plex match publishes (televisiontunes only confirms it); the handover
     * samples the live playhead immediately before the hand-off and needs it 2 s before the
     * skip start with the job uncancelled, else the decision drops with no buttons and nothing
     * shown. Never throws: every refusal returns {@code o}.
     */
    public static OneAheadRunner.Outcome maybeLocateAndSkip(File themesDir, String videoId, String metaId,
            String url, long fileSize, long headHash, double durationSec, double playheadSec,
            DoubleSupplier livePlayhead, boolean hasIntro, OneAheadRunner runner, OneAheadRunner.Outcome o,
            PlaybackGuard guard, long pace) {
        if (o == null || runner == null || guard == null) return o;
        long t0 = System.currentTimeMillis();
        String imdb = imdbOf(metaId, videoId);
        String tag = epTag(videoId);
        try {
            if (guard.isCancelled()) return o;
            // Not anime: the anime theme path above and below owns those shows.
            String kitsu = OneAheadThemes.kitsuOf(metaId, videoId);
            int[] themeIds = kitsu.isEmpty() ? OneAheadThemes.themeIdsOf(metaId, videoId) : null;
            int mal = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
            if (!kitsu.isEmpty() || mal > 0) return o;
            if (imdb.isEmpty() || tag.isEmpty()) return o;
            if (hasIntro || hasStoredIntro(o)) {
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "none", null, "drop:resolved",
                        System.currentTimeMillis() - t0));
                return o;
            }
            // Never override: a stored intro for this exact file stands even when the fresh
            // outcome lost it (refs-lost rerun); the theme fills only a truly missing type.
            try {
                OneAheadResult stored = runner.results().load(videoId, fileSize, headHash);
                if (stored != null && stored.segments != null) {
                    for (OneAheadResult.Segment s : stored.segments) {
                        if (s != null && "intro".equals(s.type)) {
                            log(ThemeLiveFuzzy.locateLine(imdb, tag, "none", null, "drop:resolved",
                                    System.currentTimeMillis() - t0));
                            return o;
                        }
                    }
                }
            } catch (Throwable ignored) { /* a bad store is a miss: continue below */ }
            Result idx = readCache(liveDir(themesDir), imdb);
            if (idx == null || idx.tvdb == null || idx.tvdb.isEmpty()) {
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "none", null, "drop:no-tvdb",
                        System.currentTimeMillis() - t0));
                return o;
            }
            List<Clip> clips = listClips(themesDir, imdb);
            Clip plex = null;
            List<Clip> tvts = new ArrayList<>();
            for (Clip c : clips) {
                if ("plex".equals(c.source)) { if (plex == null) plex = c; }
                else if ("tvt".equals(c.source) && !isTfc(c)) tvts.add(c); // a fingerprint has no audio to code
            }
            if (plex == null) {
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "none", null, "drop:no-clips",
                        System.currentTimeMillis() - t0));
                return o;
            }
            if (!(durationSec > 0)) {
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "none", null, "drop:no-duration",
                        System.currentTimeMillis() - t0));
                return o;
            }
            double winSec = Math.min(HEAD_WIN_S, durationSec);
            ByteBudget tb = runner.themeBudget();
            Codes head;
            try {
                pollGuard(guard);
                head = readHeadCodes(themesDir, imdb, videoId, fileSize, headHash, url, winSec, guard, tb, pace);
            } catch (Throwable bad) {
                if (bad instanceof DemuxException
                        && ((DemuxException) bad).kind == DemuxException.Kind.CANCELLED) {
                    log(ThemeLiveFuzzy.locateLine(imdb, tag, "none", null, "drop:cancelled",
                            System.currentTimeMillis() - t0));
                    try { runner.themeSpent(tb.used()); } catch (Throwable ignored) { }
                    return o;
                }
                String why = String.valueOf(bad.getMessage()).contains("partial head")
                        || String.valueOf(bad.getMessage()).contains("untrusted head")
                        ? "drop:partial-head" : "drop:head-fail";
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "none", null, why,
                        System.currentTimeMillis() - t0));
                try { runner.themeSpent(tb.used()); } catch (Throwable ignored) { }
                return o;
            }
            pollGuard(guard);
            Codes plexCodes = clipCodes(themesDir, imdb, plex, guard);
            if (plexCodes == null) {
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "plex", null, "drop:clip-fail",
                        System.currentTimeMillis() - t0));
                try { runner.themeSpent(tb.used()); } catch (Throwable ignored) { }
                return o;
            }
            pollGuard(guard);
            ThemeLiveFuzzy.Match m = ThemeLiveFuzzy.match(
                    plexCodes.codes, plexCodes.sil, head.codes, head.sil);
            if (!m.pass) {
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "plex", m, "drop:" + m.why,
                        System.currentTimeMillis() - t0));
                try { runner.themeSpent(tb.used()); } catch (Throwable ignored) { }
                return o;
            }
            double[] skip = ThemeLiveFuzzy.edges(m.offsetS, m.span.a0, m.span.a1);
            if (skip == null) {
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "plex", m, "drop:short-skip",
                        System.currentTimeMillis() - t0));
                try { runner.themeSpent(tb.used()); } catch (Throwable ignored) { }
                return o;
            }
            // Televisiontunes confirms a Plex match (conflict still vetoes); SP-309 promotes a
            // confirming full-length TVT match over Plex's 30 s preview stub when longer (<= 135 s).
            double[] bestSkip = skip;
            for (Clip t : tvts) {
                pollGuard(guard);
                Codes tc;
                try {
                    tc = clipCodes(themesDir, imdb, t, guard);
                } catch (Throwable bad) {
                    continue;
                }
                if (tc == null) continue;
                pollGuard(guard);
                ThemeLiveFuzzy.Match tm = ThemeLiveFuzzy.match(tc.codes, tc.sil, head.codes, head.sil);
                if (!tm.pass) continue;
                double[] te = ThemeLiveFuzzy.edges(tm.offsetS, tm.span.a0, tm.span.a1);
                if (te == null) continue;
                if (!ThemeLiveFuzzy.tvtConfirms(skip[0], skip[1], te[0], te[1])) {
                    log(ThemeLiveFuzzy.locateLine(imdb, tag, "tvt", tm, "drop:tvt-conflict",
                            System.currentTimeMillis() - t0));
                    log(ThemeLiveFuzzy.locateLine(imdb, tag, "plex", m, "drop:tvt-conflict",
                            System.currentTimeMillis() - t0));
                    try { runner.themeSpent(tb.used()); } catch (Throwable ignored) { }
                    return o;
                }
                bestSkip = ThemeLiveFuzzy.sp309ChooseSpan(bestSkip, te);
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "tvt", tm, "confirm",
                        System.currentTimeMillis() - t0));
            }
            skip = bestSkip;
            // Live handover: the playhead is sampled here, after the whole fetch / head /
            // decode / match job, so a segment that was timely at job start but is now past
            // the lead drops silently instead of seeking late. A cancelled job drops too.
            double live = livePlayhead != null ? livePlayhead.getAsDouble() : playheadSec;
            if (guard.isCancelled() || !ThemeLiveFuzzy.publishDue(live, skip[0])) {
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "plex", m,
                        guard.isCancelled() ? "drop:cancelled" : "drop:late",
                        System.currentTimeMillis() - t0));
                try { runner.themeSpent(tb.used()); } catch (Throwable ignored) { }
                return o;
            }
            OneAheadResult result = new OneAheadResult(videoId, fileSize, headHash,
                    OneAheadResult.DETECTOR_VERSION);
            result.fileDurationSec = durationSec > 0 ? durationSec : winSec;
            if (o.status == OneAheadRunner.Status.DONE && o.result != null
                    && o.result.segments != null) {
                result.fileDurationSec = o.result.fileDurationSec > 0
                        ? o.result.fileDurationSec : result.fileDurationSec;
                for (OneAheadResult.Segment s : o.result.segments) result.segments.add(s);
            }
            result.segments.add(new OneAheadResult.Segment("intro", skip[0], skip[1], false, LIVE_SOURCE));
            try {
                runner.results().saveMerged(result);
            } catch (Throwable bad) {
                log(ThemeLiveFuzzy.locateLine(imdb, tag, "plex", m, "drop:save-failed",
                        System.currentTimeMillis() - t0));
                try { runner.themeSpent(tb.used()); } catch (Throwable ignored) { }
                return o;
            }
            OneAheadRunner.Outcome out = new OneAheadRunner.Outcome(OneAheadRunner.Status.DONE, "ok",
                    result, o.bytesFetched + tb.used(), o.requests);
            try { runner.themeSpent(tb.used()); } catch (Throwable ignored) { }
            log(ThemeLiveFuzzy.locateLine(imdb, tag, "plex", m, "publish",
                    System.currentTimeMillis() - t0));
            return out;
        } catch (Throwable bad) {
            if (bad instanceof DemuxException
                    && ((DemuxException) bad).kind == DemuxException.Kind.CANCELLED) {
                try {
                    log(ThemeLiveFuzzy.locateLine(imdb, tag, "none", null, "drop:cancelled",
                            System.currentTimeMillis() - t0));
                } catch (Throwable ignored) { }
            }
            return o;
        }
    }

    /** True when the outcome already carries an intro segment (nothing left to fill). */
    static boolean hasStoredIntro(OneAheadRunner.Outcome o) {
        try {
            if (o == null || o.status != OneAheadRunner.Status.DONE || o.result == null
                    || o.result.segments == null) return false;
            for (OneAheadResult.Segment s : o.result.segments) {
                if (s != null && "intro".equals(s.type)) return true;
            }
        } catch (Throwable ignored) { }
        return false;
    }

    private static final Set<String> SP309_PREWARM_INFLIGHT =
            java.util.Collections.synchronizedSet(new java.util.HashSet<String>());

    /** SP-309: fast local-only check whether cached Plex/TelevisionTunes clips exist on disk for this live-action show. */
    public static boolean sp309HasCachedClips(File themesDir, String metaId, String videoId) {
        if (themesDir == null) return false;
        String kitsu = OneAheadThemes.kitsuOf(metaId, videoId);
        int[] themeIds = kitsu.isEmpty() ? OneAheadThemes.themeIdsOf(metaId, videoId) : null;
        int mal = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
        if (!kitsu.isEmpty() || mal > 0) return false;
        String imdb = imdbOf(metaId, videoId);
        if (imdb.isEmpty() || SP309_PREWARM_INFLIGHT.contains(imdb)) return false;
        try {
            List<Clip> clips = listClips(themesDir, imdb);
            return clips != null && !clips.isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * SP-309: non-blocking background prewarm of Plex/TelevisionTunes theme MP3s at the start of a
     * live-action playingAudio job (gateless external source, zero TorBox budget, zero stall).
     */
    public static void sp309PrewarmAsync(final File themesDir, String metaId, String videoId,
                                         final PlaybackGuard guard, final long pace) {
        if (themesDir == null || guard == null || guard.isCancelled()) return;
        String kitsu = OneAheadThemes.kitsuOf(metaId, videoId);
        int[] themeIds = kitsu.isEmpty() ? OneAheadThemes.themeIdsOf(metaId, videoId) : null;
        int mal = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
        if (!kitsu.isEmpty() || mal > 0) return;
        final String imdb = imdbOf(metaId, videoId);
        if (imdb.isEmpty() || sp309HasCachedClips(themesDir, metaId, videoId)) return;
        if (!SP309_PREWARM_INFLIGHT.add(imdb)) return;
        final ByteBudget isolatedBudget = new ByteBudget(SHOW_CAP, 0L, null);
        Thread t = new Thread(() -> {
            try {
                if (!guard.isCancelled()) ensureForShow(themesDir, imdb, guard, isolatedBudget, pace, SP309_SCREEN_MAX_TVT);
            } catch (Throwable ignored) {
            } finally {
                SP309_PREWARM_INFLIGHT.remove(imdb);
            }
        }, "oneahead-sp309-prewarm");
        t.setPriority(Thread.MIN_PRIORITY);
        t.setDaemon(true);
        try {
            t.start();
        } catch (Throwable ignored) {
            SP309_PREWARM_INFLIGHT.remove(imdb);
        }
    }

    /**
     * SP-309: live-action external theme rescue (runs even when next-episode is queued if this
     * playing episode STILL has no intro and clips are already cached on disk). Evaluates Plex+TVT
     * full-span fusion AND strict solo TelevisionTunes clips (for shows where Plex is absent or
     * truncated/multi-peak, e.g. Sopranos, The Wire, Mindhunter, Doctor Who, Dark).
     */
    public static OneAheadRunner.Outcome sp309LocateSoloTvt(File themesDir, String videoId, String metaId,
            String url, long fileSize, long headHash, double durationSec, double playheadSec,
            DoubleSupplier livePlayhead, boolean hasIntro, OneAheadRunner runner, OneAheadRunner.Outcome o,
            PlaybackGuard guard, long pace) {
        if (o == null || runner == null || guard == null || themesDir == null) return o;
        long t0 = System.currentTimeMillis();
        String imdb = imdbOf(metaId, videoId);
        String tag = epTag(videoId);
        try {
            if (guard.isCancelled() || hasIntro || hasStoredIntro(o)) return o;
            String kitsu = OneAheadThemes.kitsuOf(metaId, videoId);
            int[] themeIds = kitsu.isEmpty() ? OneAheadThemes.themeIdsOf(metaId, videoId) : null;
            int mal = themeIds == null || themeIds.length < 1 ? 0 : themeIds[0];
            if (!kitsu.isEmpty() || mal > 0 || imdb.isEmpty() || tag.isEmpty()) return o;
            try {
                OneAheadResult stored = runner.results().load(videoId, fileSize, headHash);
                if (stored != null && stored.segments != null) {
                    for (OneAheadResult.Segment s : stored.segments) {
                        if (s != null && "intro".equals(s.type)) return o;
                    }
                }
            } catch (Throwable ignored) { }
            List<Clip> clips = listClips(themesDir, imdb);
            if (clips == null || clips.isEmpty() || !(durationSec > 0)) return o;
            Clip plex = null;
            List<Clip> tvts = new ArrayList<>();
            for (Clip c : clips) {
                if ("plex".equals(c.source)) { if (plex == null) plex = c; }
                else if ("tvt".equals(c.source) && !isTfc(c)) tvts.add(c); // a fingerprint has no audio to code
            }
            if (plex == null && tvts.isEmpty()) return o;

            double winSec = Math.min(HEAD_WIN_S, durationSec);
            ByteBudget tb = runner.themeBudget();
            try {
                pollGuard(guard);
                Codes head = readHeadCodes(themesDir, imdb, videoId, fileSize, headHash, url, winSec, guard, tb, pace);
                if (head == null) return o;
                pollGuard(guard);

                // 1. Try Plex first (if present) + promote confirming full-length TVT span; Plex-vs-TVT conflict vetoes.
                double[] bestSkip = null;
                ThemeLiveFuzzy.Match bestMatch = null;
                String bestSrc = null;
                if (plex != null) {
                    Codes pc = null;
                    try { pc = clipCodes(themesDir, imdb, plex, guard); } catch (Throwable ignored) { }
                    if (pc != null) {
                        ThemeLiveFuzzy.Match pm = ThemeLiveFuzzy.match(pc.codes, pc.sil, head.codes, head.sil);
                        double[] pe = pm.pass ? ThemeLiveFuzzy.edges(pm.offsetS, pm.span.a0, pm.span.a1) : null;
                        if (pe != null) {
                            double[] upgraded = pe;
                            ThemeLiveFuzzy.Match upgradedMatch = pm;
                            for (Clip t : tvts) {
                                pollGuard(guard);
                                Codes tc;
                                try { tc = clipCodes(themesDir, imdb, t, guard); } catch (Throwable bad) { continue; }
                                if (tc == null) continue;
                                ThemeLiveFuzzy.Match tm = ThemeLiveFuzzy.match(tc.codes, tc.sil, head.codes, head.sil);
                                if (!tm.pass) continue;
                                double[] te = ThemeLiveFuzzy.edges(tm.offsetS, tm.span.a0, tm.span.a1);
                                if (te == null) continue;
                                if (!ThemeLiveFuzzy.tvtConfirms(pe[0], pe[1], te[0], te[1])) {
                                    log("sp309 locate show=" + imdb + " ep=" + tag
                                            + " clip=plex decision=drop:tvt-conflict ms=" + (System.currentTimeMillis() - t0));
                                    return o;
                                }
                                double[] next = ThemeLiveFuzzy.sp309ChooseSpan(upgraded, te);
                                if (next == te) {
                                    upgraded = te;
                                    upgradedMatch = tm;
                                }
                            }
                            bestSkip = upgraded;
                            bestMatch = upgradedMatch;
                            bestSrc = (upgraded != pe) ? "plex+tvt" : "plex";
                        }
                    }
                }

                // 2. If Plex absent/failed (e.g. 30 s multi-peak or gate-fail), try strict solo TelevisionTunes clips
                if (bestSkip == null && !tvts.isEmpty()) {
                    List<double[]> tvtPassEdges = new ArrayList<>();
                    List<ThemeLiveFuzzy.Match> tvtPassMatches = new ArrayList<>();
                    for (Clip t : tvts) {
                        pollGuard(guard);
                        Codes tc;
                        try { tc = clipCodes(themesDir, imdb, t, guard); } catch (Throwable bad) { continue; }
                        if (tc == null) continue;
                        ThemeLiveFuzzy.Match tm = ThemeLiveFuzzy.match(tc.codes, tc.sil, head.codes, head.sil);
                        double[] te = tm.pass ? ThemeLiveFuzzy.edges(tm.offsetS, tm.span.a0, tm.span.a1) : null;
                        if (ThemeLiveFuzzy.soloTvtPass(tm, te)) {
                            tvtPassEdges.add(te);
                            tvtPassMatches.add(tm);
                        }
                    }
                    if (!tvtPassEdges.isEmpty()) {
                        int bestIdx = 0;
                        for (int i = 1; i < tvtPassEdges.size(); i++) {
                            double lenI = tvtPassEdges.get(i)[1] - tvtPassEdges.get(i)[0];
                            double lenB = tvtPassEdges.get(bestIdx)[1] - tvtPassEdges.get(bestIdx)[0];
                            if (lenI > lenB) bestIdx = i;
                        }
                        double[] cand = tvtPassEdges.get(bestIdx);
                        boolean conflict = false;
                        for (int i = 0; i < tvtPassEdges.size(); i++) {
                            if (i == bestIdx) continue;
                            double[] oth = tvtPassEdges.get(i);
                            if (!ThemeLiveFuzzy.tvtConfirms(cand[0], cand[1], oth[0], oth[1])) {
                                conflict = true;
                                break;
                            }
                        }
                        if (!conflict) {
                            bestSkip = cand;
                            bestMatch = tvtPassMatches.get(bestIdx);
                            bestSrc = "tvt-solo";
                        }
                    }
                }

                if (bestSkip == null) return o;
                double live = livePlayhead != null ? livePlayhead.getAsDouble() : playheadSec;
                if (guard.isCancelled() || !ThemeLiveFuzzy.publishDue(live, bestSkip[0])) {
                    log("sp309 locate show=" + imdb + " ep=" + tag + " clip=" + bestSrc + " decision="
                            + (guard.isCancelled() ? "drop:cancelled" : "drop:late")
                            + " ms=" + (System.currentTimeMillis() - t0));
                    return o;
                }
                OneAheadResult result = new OneAheadResult(videoId, fileSize, headHash, OneAheadResult.DETECTOR_VERSION);
                result.fileDurationSec = durationSec > 0 ? durationSec : winSec;
                if (o.status == OneAheadRunner.Status.DONE && o.result != null && o.result.segments != null) {
                    result.fileDurationSec = o.result.fileDurationSec > 0 ? o.result.fileDurationSec : result.fileDurationSec;
                    for (OneAheadResult.Segment s : o.result.segments) result.segments.add(s);
                }
                result.segments.add(new OneAheadResult.Segment("intro", bestSkip[0], bestSkip[1], false, LIVE_SOURCE));
                try {
                    runner.results().saveMerged(result);
                } catch (Throwable bad) {
                    return o;
                }
                OneAheadRunner.Outcome out = new OneAheadRunner.Outcome(OneAheadRunner.Status.DONE, "ok",
                        result, o.bytesFetched + tb.used(), o.requests);
                log(String.format(Locale.US, "sp309 locate show=%s ep=%s clip=%s span=%.1f-%.1f core=%.1f mean=%.1f hi=%.2f decision=publish ms=%d",
                        imdb, tag, bestSrc, bestSkip[0], bestSkip[1],
                        bestMatch.span.coreS, bestMatch.span.mean, bestMatch.span.hi,
                        System.currentTimeMillis() - t0));
                return out;
            } finally {
                try { runner.themeSpent(tb.used()); } catch (Throwable ignored) { }
            }
        } catch (Throwable ignored) {
            return o;
        }
    }

    /**
     * SP-309b: episode-screen prewarm for live-action shows (called from sp196 when mal == 0,
     * 12-25 s before first picture, capped at 2 TVT clips so clips are already cached at Play).
     */
    public static void sp309PrewarmScreen(final File themesDir, final String imdb, final String videoId) {
        if (themesDir == null || imdb == null || !imdb.startsWith("tt") || videoId == null || videoId.indexOf(':') <= 0) return;
        try { if (knownAnime(themesDir, imdb)) return; } catch (Throwable ignored) { return; }
        final boolean alreadyDownloaded = sp309HasCachedClips(themesDir, imdb, videoId);
        if (alreadyDownloaded && hasAnyTvtTfp(themesDir, imdb)) return;
        if (!SP309_PREWARM_INFLIGHT.add(imdb)) return;
        final ByteBudget isolatedBudget = new ByteBudget(SHOW_CAP, 0L, null);
        log("sp309 screen-prewarm start max=" + SP309_SCREEN_MAX_TVT);
        Thread t = new Thread(() -> {
            try {
                if (!alreadyDownloaded) {
                    ensureForShow(themesDir, imdb, PlaybackGuard.NONE, isolatedBudget, 0L, SP309_SCREEN_MAX_TVT);
                }
                List<Clip> cached = sortedTvtClips(themesDir, imdb);
                int built = 0;
                for (Clip c : cached) {
                    if (built >= ThemeLiveStage.MAX_LIVE_CANDS) break;
                    try {
                        if (liveClipFor(themesDir, c, PlaybackGuard.NONE) != null) built++;
                    } catch (Throwable ignored) { }
                }
            } catch (Throwable ignored) {
            } finally {
                SP309_PREWARM_INFLIGHT.remove(imdb);
            }
        }, "oneahead-sp309-screen");
        t.setPriority(Thread.MIN_PRIORITY);
        t.setDaemon(true);
        try {
            t.start();
        } catch (Throwable ignored) {
            SP309_PREWARM_INFLIGHT.remove(imdb);
        }
    }


    // ---- SP-309c: 8 kHz ThemeLive.Clip (.tfp) bridge for live-action TelevisionTunes themes ----

    static File liveTfpFile(File themesDir, Clip c) {
        if (themesDir == null || c == null || c.file == null || c.file.isEmpty()) return null;
        return new File(liveDir(themesDir), clipKey(c) + ".tfp");
    }

    private static boolean hasAnyTvtTfp(File themesDir, String imdb) {
        List<Clip> clips = listClips(themesDir, imdb);
        for (Clip c : clips) {
            if (!"tvt".equals(c.source)) continue;
            File tfp = liveTfpFile(themesDir, c);
            if (tfp != null && tfp.isFile()) return true;
            if (isTfc(c) && new File(liveDir(themesDir), c.file).isFile()) return true; // SP-315: already a clip
        }
        return false;
    }

    /** Cached TelevisionTunes clips sorted largest file first (full-length TV intros before short stubs). */
    private static List<Clip> sortedTvtClips(File themesDir, String imdb) {
        List<Clip> out = new ArrayList<>();
        File live = liveDir(themesDir);
        if (live == null) return out;
        for (Clip c : listClips(themesDir, imdb)) {
            if (!"tvt".equals(c.source) || c.file == null || c.file.isEmpty()) continue;
            File mp3 = new File(live, c.file);
            File tfp = liveTfpFile(themesDir, c);
            if ((tfp != null && tfp.isFile()) || mp3.isFile()) out.add(c);
        }
        java.util.Collections.sort(out, (a, b) -> {
            long la = new File(live, a.file).length();
            long lb = new File(live, b.file).length();
            return Long.compare(lb, la);
        });
        return out;
    }

    static float[] decodeMp3To8k(File mp3, PlaybackGuard guard) throws Exception {
        Clip8kFactory o = clip8kOverride;
        if (o != null) return o.clip8k(mp3);
        Pcm p = decodeMp3ToRate(mp3, OneAheadThemeMatcher.SR, guard);
        if (p == null || p.s == null || p.s.length == 0) return null;
        float[] f = new float[p.s.length];
        for (int i = 0; i < p.s.length; i++) f[i] = p.s[i] * (1.0f / 32768.0f);
        return f;
    }

    /** Builds or loads the 8 kHz ThemeLive.Clip (.tfp, both 1.0x and 0.95904x speeds) for one TVT clip. */
    static ThemeLive.Clip liveClipFor(File themesDir, Clip c, PlaybackGuard guard) {
        try {
            if (themesDir == null || c == null || !"tvt".equals(c.source)
                    || c.file == null || c.file.isEmpty()) return null;
            if (guard != null && guard.isCancelled()) return null;
            String id = "sp309-" + clipKey(c);
            if (isTfc(c)) { // SP-315: a stored compact fingerprint: no audio, no decode, read it as it is
                File tf = new File(liveDir(themesDir), c.file);
                try {
                    ThemeLive.Clip cc = ThemeCompact.decode(java.nio.file.Files.readAllBytes(tf.toPath()), id);
                    if (cc == null) tf.delete();
                    return cc;
                } catch (Throwable bad) { return null; }
            }
            File tfp = liveTfpFile(themesDir, c);
            if (tfp != null && tfp.isFile()) {
                ThemeLive.Clip cached = OneAheadThemeStore.readClip(tfp, id);
                if (cached != null) return cached;
                try { tfp.delete(); } catch (Throwable ignored) { }
            }
            File mp3 = new File(liveDir(themesDir), c.file);
            if (!mp3.isFile()) return null;
            long tDec = System.currentTimeMillis();
            float[] pcm = decodeMp3To8k(mp3, guard == null ? PlaybackGuard.NONE : guard);
            step("decode", id, tDec, pcm == null ? "fail" : "ok");
            if (guard != null && guard.isCancelled()) return null;
            if (pcm == null || pcm.length == 0) return null;
            double durS = pcm.length / (double) OneAheadThemeMatcher.SR;
            if (durS < LIVE_TFP_MIN_S || durS > LIVE_TFP_MAX_S) return null;
            int[] trim = OneAheadThemeStore.trimSilence(pcm);
            if (trim == null || trim[1] <= trim[0]) return null;
            double coreS = (trim[1] - trim[0]) / (double) OneAheadThemeMatcher.SR;
            if (coreS < 12.0) return null;
            float[] core = java.util.Arrays.copyOfRange(pcm, trim[0], trim[1]);
            ThemeLive.Clip clip = new ThemeLive.Clip(id, core, trim[0], pcm.length - trim[1]);
            if (tfp != null) {
                long tW = System.currentTimeMillis();
                try { OneAheadThemeStore.writeClip(tfp, clip); } catch (Throwable ignored) { }
                step("tfpwrite", id, tW, "ok");
            }
            return clip;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * SP-309c: fast stat-only readiness for ThemeLiveStage.admit & ThemeLivePrelisten.start.
     * True iff TV series (non-anime) with at least one cached full-length TelevisionTunes clip on disk.
     */
    public static boolean sp309LiveReady(File storeDir, String videoId) {
        try {
            if (storeDir == null || videoId == null || videoId.indexOf(':') <= 0) return false;
            String meta = PlayingChecks.metaIdOf(videoId);
            if (!OneAheadThemes.kitsuOf(meta, videoId).isEmpty()) return false;
            int[] ids = OneAheadThemes.themeIdsOf(meta, videoId);
            if (ids != null && ids.length >= 1 && ids[0] > 0) return false;
            String imdb = imdbOf(meta, videoId);
            if (imdb.isEmpty() || !imdb.startsWith("tt") || SP309_PREWARM_INFLIGHT.contains(imdb)) return false;
            File themesDir = new File(storeDir, "themes");
            if (knownAnime(themesDir, imdb)) return false;
            return !sortedTvtClips(themesDir, imdb).isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * SP-309c: loads up to {@code maxClips} cached full-length TelevisionTunes clips as 8 kHz
     * ThemeLive.Clip instances (from .tfp cache in ~2 ms, or decodes once from cached .mp3).
     */
    public static List<ThemeLive.Clip> sp309LoadLiveClips(File storeDir, String videoId,
                                                          PlaybackGuard guard, int maxClips) {
        List<ThemeLive.Clip> out = new ArrayList<>();
        if (storeDir == null || videoId == null || videoId.indexOf(':') <= 0 || maxClips <= 0) return out;
        long t0 = System.currentTimeMillis();
        try {
            String meta = PlayingChecks.metaIdOf(videoId);
            if (!OneAheadThemes.kitsuOf(meta, videoId).isEmpty()) return out;
            int[] ids = OneAheadThemes.themeIdsOf(meta, videoId);
            if (ids != null && ids.length >= 1 && ids[0] > 0) return out;
            String imdb = imdbOf(meta, videoId);
            if (imdb.isEmpty() || !imdb.startsWith("tt")) return out;
            File themesDir = new File(storeDir, "themes");
            if (knownAnime(themesDir, imdb)) return out;
            List<Clip> cands = sortedTvtClips(themesDir, imdb);
            for (Clip c : cands) {
                if (out.size() >= maxClips) break;
                if (guard != null && guard.isCancelled()) break;
                ThemeLive.Clip clip = liveClipFor(themesDir, c, guard);
                if (clip != null) out.add(clip);
            }
            if (!out.isEmpty()) {
                log("sp309 live-clips ready count=" + out.size()
                        + " ms=" + Math.max(0L, System.currentTimeMillis() - t0));
            }
        } catch (Throwable ignored) { }
        return out;
    }
}
