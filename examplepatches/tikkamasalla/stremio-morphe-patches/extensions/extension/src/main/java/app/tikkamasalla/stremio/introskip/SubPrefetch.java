package app.tikkamasalla.stremio.introskip;

import android.content.Context;
import android.util.Log;

import app.tikkamasalla.stremio.progress.SubPick;
import app.tikkamasalla.stremio.subs.SdhLabels;
import app.tikkamasalla.stremio.subs.SdhPrefs;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Next-episode addon subtitle prefetch. After Prepare next stores its winner, one call on the same
 * low-priority worker asks the winner's addon for the episode's subtitle list (video id only, one attempt),
 * ranks it like the start paths (memory label, wanted language, SDH avoidance, full before forced) and
 * downloads the top file's body only. Memory only: one entry, replaced by the next prepare, never on disk.
 *
 * <p>Reuse is safe by construction. The player reuses exact-URL bodies only (LateSubs asks first; the order is
 * never touched, so the shown subtitle cannot change). Vimu reuses the list only when the capture holds none,
 * re-ranked there with the real profile language. Anything unknown leaves today's behaviour as it is.
 *
 * <p>Not sent (unknowable on the prepare worker): the OpenSubtitles-style file hash and the profile's
 * subtitle language. The request is the plain video-id one; no path assumes it equals the player's.
 */
public final class SubPrefetch {
    private static final String TAG = "SubPrefetch";
    /** A prepared start the stream no longer matches (for example after a fallback) never reuses the entry. */
    static final long TTL_MS = 30L * 60L * 1000L;
    static final int MAX_BYTES = 2 * 1024 * 1024;
    static final int CONNECT_MS = 5000;
    static final int READ_MS = 10000;
    static final int MAX_ROWS = 64;

    /** One subtitle row of an addon answer. */
    public static final class Sub {
        public final String url, name, lang;

        public Sub(String url, String name, String lang) {
            this.url = url == null ? "" : url;
            this.name = name == null ? "" : name;
            this.lang = lang == null ? "" : lang;
        }
    }

    /** The one cached preparation: the ranked list plus the top file's body. */
    public static final class Entry {
        public final String videoId, streamUrl, fileName;
        public final long sizeBytes, at;
        public final String[] names, langs, urls;
        public final int top;
        public final byte[] body;

        Entry(String videoId, String streamUrl, String fileName, long sizeBytes, long at,
              String[] names, String[] langs, String[] urls, int top, byte[] body) {
            this.videoId = videoId;
            this.streamUrl = streamUrl;
            this.fileName = fileName;
            this.sizeBytes = sizeBytes;
            this.at = at;
            this.names = names;
            this.langs = langs;
            this.urls = urls;
            this.top = top;
            this.body = body == null ? new byte[0] : body;
        }
    }

    /** Network for fetchCore; the app passes the real one, the self-test a fake. One attempt per call. */
    interface Http {
        String list(String url) throws Exception;

        byte[] body(String url) throws Exception;
    }

    private static volatile Entry cached;

    /** Subtitle addon bases learned from playback (persistent MRU, max 4, most recent first). */
    static final String BASES_FILE = "sub_prefetch_bases";
    static final String BASES_KEY = "bases";
    static final int MAX_BASES = 4;
    private static volatile List<String> memBases = new ArrayList<String>();
    /** OP-26d: fallback public Stremio subtitle addon when no addon base has been learned yet. */
    static final String FALLBACK_SUB_BASE = "https://opensubtitles-v3.strem.io";
    /** OP-26d: minimum parsed cues for a real episode subtitle (rejects 1-cue "not set up yet" stub addons). */
    static final int RECAP_MIN_CUES = 10;
    private static final int RECAP_ATTEMPT_CAP = 64;
    private static final java.util.LinkedHashMap<String, Boolean> RECAP_ATTEMPTED =
            new java.util.LinkedHashMap<String, Boolean>(RECAP_ATTEMPT_CAP + 4, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(java.util.Map.Entry<String, Boolean> e) {
                    return size() > RECAP_ATTEMPT_CAP;
                }
            };
    private static final java.util.concurrent.ExecutorService RECAP_EXEC =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "op26d-sub");
                t.setPriority(Thread.MIN_PRIORITY);
                t.setDaemon(true);
                return t;
            });

    private SubPrefetch() {
    }

    /**
     * Addon base (scheme+host+path prefix up to /subtitles/) from a subtitle URL the app
     * really used. Accepts direct addon file URLs, proxied streaming-server URLs
     * (.../subtitles.vtt?from=&lt;encoded&gt;), list URLs (.../subtitles/type/id.json) and
     * transport URLs (.../manifest.json). "" when not an http(s) addon URL.
     * Pure, JVM-testable.
     */
    static String baseFromSubtitleUrl(String url) {
        try {
            if (url == null) return "";
            String u = unwrapProxy(url);
            if (u == null) return "";
            u = u.trim();
            if (u.length() == 0) return "";
            String lower = u.toLowerCase(java.util.Locale.ROOT);
            if (!lower.startsWith("http://") && !lower.startsWith("https://")) return "";
            int sub = lower.indexOf("/subtitles/");
            if (sub >= 0) {
                String base = u.substring(0, sub);
                while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
                return NextPrepCore.addonBase(base);
            }
            // Direct file URL: scheme+host (+port) is the addon base (subtitlesync serves
            // both the list and the files from the same host). Transport URLs handled by addonBase.
            if (lower.endsWith("/manifest.json")) return NextPrepCore.addonBase(u);
            int scheme = u.indexOf("://");
            if (scheme < 0) return "";
            int slash = u.indexOf('/', scheme + 3);
            String base = slash < 0 ? u : u.substring(0, slash);
            while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
            return NextPrepCore.addonBase(base);
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Host for `sub-prefetch ask host=&lt;h&gt;` logging (hostname only, lowercased). Pure. */
    static String hostOf(String base) {
        try {
            if (base == null) return "";
            String b = base.trim();
            int scheme = b.indexOf("://");
            String rest = scheme >= 0 ? b.substring(scheme + 3) : b;
            int slash = rest.indexOf('/');
            if (slash >= 0) rest = rest.substring(0, slash);
            int colon = rest.indexOf(':');
            if (colon >= 0) rest = rest.substring(0, colon);
            return rest.toLowerCase(java.util.Locale.ROOT);
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * MRU ordering for learned bases: base first, deduped, max 4. Pure, JVM-testable.
     * Existing entries keep their relative order behind the new head.
     */
    static List<String> orderBases(List<String> existing, String base) {
        List<String> out = new ArrayList<String>();
        try {
            if (base != null && base.length() > 0) out.add(base);
            if (existing != null) {
                for (int i = 0; i < existing.size() && out.size() < MAX_BASES; i++) {
                    String e = existing.get(i);
                    if (e == null || e.length() == 0 || e.equals(base)) continue;
                    boolean dup = false;
                    for (int j = 0; j < out.size(); j++) {
                        if (out.get(j).equals(e)) {
                            dup = true;
                            break;
                        }
                    }
                    if (!dup) out.add(e);
                }
            }
            while (out.size() > MAX_BASES) out.remove(out.size() - 1);
        } catch (Throwable ignored) {
            // Best effort.
        }
        return out;
    }

    /** In-memory bases (always updated, even when no Context is available). */
    static List<String> memBases() {
        try {
            return new ArrayList<String>(memBases);
        } catch (Throwable ignored) {
            return new ArrayList<String>();
        }
    }

    /** Persistent bases (SharedPreferences) plus in-memory ones, MRU first, max 4. */
    static List<String> loadBases(Context ctx) {
        try {
            List<String> out = new ArrayList<String>();
            if (ctx != null) {
                String raw = ctx.getSharedPreferences(BASES_FILE, Context.MODE_PRIVATE)
                        .getString(BASES_KEY, "");
                if (raw != null && raw.length() > 0) {
                    String[] parts = raw.split("\n");
                    for (int i = 0; i < parts.length && out.size() < MAX_BASES; i++) {
                        String p = parts[i] == null ? "" : parts[i].trim();
                        if (p.length() == 0) continue;
                        if (NextPrepCore.addonBase(p).length() == 0) continue;
                        boolean dup = false;
                        for (int j = 0; j < out.size(); j++) {
                            if (out.get(j).equals(p)) {
                                dup = true;
                                break;
                            }
                        }
                        if (!dup) out.add(p);
                    }
                }
            }
            for (String m : memBases()) {
                if (out.size() >= MAX_BASES) break;
                boolean dup = false;
                for (String e : out) {
                    if (e.equals(m)) {
                        dup = true;
                        break;
                    }
                }
                if (!dup && m.length() > 0) out.add(m);
            }
            return out;
        } catch (Throwable ignored) {
            return memBases();
        }
    }

    static void saveBases(Context ctx, List<String> bases) {
        try {
            memBases = new ArrayList<String>(bases);
            if (ctx == null) return;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < bases.size() && i < MAX_BASES; i++) {
                if (i > 0) sb.append('\n');
                sb.append(bases.get(i));
            }
            ctx.getSharedPreferences(BASES_FILE, Context.MODE_PRIVATE).edit()
                    .putString(BASES_KEY, sb.toString()).apply();
        } catch (Throwable ignored) {
            // Memory only.
        }
    }

    /**
     * Remember one subtitle addon base (from any subtitle URL the app used). Updates the
     * in-memory MRU always; persists when a Context is available. Never throws.
     */
    public static void rememberBase(Context ctx, String base) {
        try {
            if (base == null || base.length() == 0) return;
            if (NextPrepCore.addonBase(base).length() == 0) return;
            Context c = ctx != null ? ctx : appCtx();
            List<String> cur = loadBases(c);
            List<String> next = orderBases(cur, base);
            saveBases(c, next);
        } catch (Throwable ignored) {
            // Learning is best effort.
        }
    }

    /** Application context without a passed Context (ActivityThread), or null. */
    static Context appCtx() {
        try {
            Class<?> thread = Class.forName("android.app.ActivityThread");
            java.lang.reflect.Method current = thread.getMethod("currentApplication");
            Object app = current.invoke(null);
            return app instanceof Context ? (Context) app : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Remember the addon base of one subtitle URL (file, proxied or list URL). */
    public static void rememberFromUrl(Context ctx, String url) {
        try {
            String base = baseFromSubtitleUrl(url);
            if (base.length() > 0) rememberBase(ctx, base);
        } catch (Throwable ignored) {
            // Learning is best effort.
        }
    }

    /** Remember the addon bases of several subtitle URLs (listings, tries, captures). */
    public static void rememberFromUrls(Context ctx, List<String> urls) {
        try {
            if (urls == null) return;
            for (int i = 0; i < urls.size(); i++) rememberFromUrl(ctx, urls.get(i));
        } catch (Throwable ignored) {
            // Learning is best effort.
        }
    }

    /** Same protocol shape as the stream request, but the subtitles resource, video id only, no extras. */
    public static String subtitlesUrl(String transportUrl, String type, String videoId) {
        try {
            String base = NextPrepCore.addonBase(transportUrl);
            if (base.length() == 0 || type == null || type.length() == 0
                    || videoId == null || videoId.length() == 0) return "";
            return base + "/subtitles/" + NextPrepCore.encodeComponent(type) + "/"
                    + NextPrepCore.encodeComponent(videoId) + ".json";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * The addon's subtitle rows, same org.json pattern as NextPrepCore.parseStreams. Lenient on key names
     * (url/URL, lang/language, label/name/title/id); a row without an http(s) url is dropped.
     */
    static List<Sub> parseList(String body) {
        List<Sub> out = new ArrayList<Sub>();
        try {
            if (body == null) return out;
            org.json.JSONArray arr = new org.json.JSONObject(body).optJSONArray("subtitles");
            if (arr == null) return out;
            for (int i = 0; i < arr.length() && out.size() < MAX_ROWS; i++) {
                org.json.JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String url = o.optString("url", "");
                if (url.length() == 0) url = o.optString("URL", "");
                if (!(url.startsWith("http://") || url.startsWith("https://"))) continue;
                String lang = o.optString("lang", "");
                if (lang.length() == 0) lang = o.optString("language", "");
                lang = SdhLabels.normLang(lang);
                if (lang == null) lang = "";
                String name = o.optString("label", "");
                if (name.length() == 0) name = o.optString("name", "");
                if (name.length() == 0) name = o.optString("title", "");
                if (name.length() == 0) name = o.optString("id", "");
                name = name.trim();
                if (name.length() == 0) name = "Subtitle " + (out.size() + 1);
                out.add(new Sub(url, name, lang));
            }
        } catch (Throwable ignored) {
            // Whatever parsed so far.
        }
        return out;
    }

    /**
     * Index of the subtitle the start paths would show: the remembered label in the remembered language first,
     * else the first row of the wanted language (memory, else profile, else English), full dialogue before
     * forced/signs. SDH rows are dropped only when avoidance is on. -1 when none is in the wanted language.
     */
    public static int pickTop(List<Sub> list, String userLang, String memLang, String memLabel,
                              boolean avoidSdh) {
        try {
            if (list == null || list.isEmpty()) return -1;
            int n = list.size();
            boolean[] ok = new boolean[n];
            int[] kind = new int[n];
            for (int i = 0; i < n; i++) {
                ok[i] = !avoidSdh || !SdhLabels.isSdhLabel(list.get(i).name);
                kind[i] = SdhLabels.kindOf(list.get(i).name, 0, 0);
            }
            String want = SdhLabels.normLang(memLang);
            if (want == null || want.length() == 0) want = SdhLabels.normLang(userLang);
            if (want == null || want.length() == 0) want = "en";
            if (memLabel != null && memLabel.trim().length() > 0
                    && memLang != null && TrackMemory.lang2(memLang).length() > 0) {
                String ml = alnum(memLabel);
                for (int i = 0; i < n; i++) {
                    if (!ok[i]) continue;
                    if (TrackMemory.sameLang(list.get(i).lang, memLang)
                            && alnum(list.get(i).name).equals(ml)) return i;
                }
            }
            int full = -1, any = -1;
            for (int i = 0; i < n; i++) {
                if (!ok[i] || !TrackMemory.sameLang(list.get(i).lang, want)) continue;
                if (any < 0) any = i;
                if (full < 0 && kind[i] == SdhLabels.KIND_FULL) full = i;
            }
            return full >= 0 ? full : any;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** Lowercase alphanumerics only, like the Vimu memory-label compare. */
    static String alnum(String s) {
        try {
            if (s == null) return "";
            String lower = s.toLowerCase(java.util.Locale.ROOT);
            StringBuilder sb = new StringBuilder(lower.length());
            for (int i = 0; i < lower.length(); i++) {
                char c = lower.charAt(i);
                if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * The whole background fetch (no Android): the list, the pick, the top body. Null means fetch everything
     * again at start, exactly as today. An oversize body keeps the list with an empty body.
     */
    static Entry fetchCore(boolean enabled, boolean subOff, String transport, String type, String videoId,
                           String streamUrl, String fileName, long sizeBytes, String userLang,
                           String memLang, String memLabel, boolean avoidSdh, Http http, long nowMs) {
        try {
            if (!enabled || subOff || http == null) return null;
            String url = subtitlesUrl(transport, type, videoId);
            if (url.length() == 0) return null;
            List<Sub> subs = parseList(http.list(url));
            if (subs.isEmpty()) return null;
            int top = pickTop(subs, userLang, memLang, memLabel, avoidSdh);
            if (top < 0) return null;
            byte[] file = null;
            try {
                file = http.body(subs.get(top).url);
            } catch (Throwable ignored) {
                return null;
            }
            if (file == null) return null;
            if (file.length > MAX_BYTES) file = new byte[0];
            String[] names = new String[subs.size()];
            String[] langs = new String[subs.size()];
            String[] urls = new String[subs.size()];
            for (int i = 0; i < subs.size(); i++) {
                names[i] = subs.get(i).name;
                langs[i] = subs.get(i).lang;
                urls[i] = unwrapProxy(subs.get(i).url);
            }
            return new Entry(videoId, streamUrl == null ? "" : streamUrl, fileName == null ? "" : fileName,
                    sizeBytes, nowMs, names, langs, urls, top, file);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** True when the entry names this exact start (a fallback stream never matches). */
    static boolean sameStream(Entry e, String videoId, String streamUrl, String fileName, long sizeBytes) {
        try {
            if (e == null || videoId == null || !videoId.equals(e.videoId)) return false;
            if (streamUrl == null || !streamUrl.equals(e.streamUrl)) return false;
            if (fileName != null && fileName.length() > 0 && e.fileName.length() > 0
                    && !fileName.equals(e.fileName)) return false;
            if (sizeBytes > 0 && e.sizeBytes > 0 && sizeBytes != e.sizeBytes) return false;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static Entry lookup(String videoId, String streamUrl, String fileName, long sizeBytes, long nowMs) {
        try {
            Entry e = cached;
            if (e == null || nowMs - e.at > TTL_MS) return null;
            return sameStream(e, videoId, streamUrl, fileName, sizeBytes) ? e : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Called once from NextPrep.run0 after the winner is stored, on its MIN_PRIORITY worker: no new threads,
     * no pools. The profile language is unavailable here, so the body is ranked memory-first else English-first;
     * the Vimu hand-off re-ranks with the real one later.
     *
     * <p>Asks the learned subtitle addon bases (see {@link #rememberFromUrl}), never the winning
     * stream addon: stream addons (Comet/Torrentio/Sootio) serve no subtitles. One tiny JSON list
     * per base plus the top file's body only (existing ceilings kept). Logs one ask per base
     * plus HIT/MISS, or none-known when nothing was ever learned.
     */
    public static void prefetch(Context ctx, String type, String videoId, String streamUrl, String fileName,
                                long sizeBytes, String addonTransport) {
        try {
            if (ctx == null || !NextPrep.enabled(ctx)) return;
            List<String> bases = loadBases(ctx);
            if (bases.isEmpty()) {
                Log.i(TAG, "sub-prefetch none-known");
                return;
            }
            String memLang = "", memLabel = "";
            boolean subOff = false;
            try {
                TrackMemory.Entry mem = TrackMemory.load(ctx, TrackMemory.showKey(videoId));
                if (mem != null) {
                    subOff = mem.subOff;
                    memLang = mem.subLang;
                    memLabel = mem.subLabel;
                }
            } catch (Throwable ignored) {
                // No memory.
            }
            if (subOff) {
                Log.i(TAG, "sub-prefetch MISS reason=off");
                return;
            }
            boolean avoidSdh = SdhPrefs.isAvoidEnabled(ctx);
            Http http = new Http() {
                @Override public String list(String url) throws Exception {
                    return new String(httpGetBytes(url), "UTF-8");
                }

                @Override public byte[] body(String url) throws Exception {
                    return httpGetBytes(url);
                }
            };
            for (int b = 0; b < bases.size(); b++) {
                String base = bases.get(b);
                String host = hostOf(base);
                Log.i(TAG, "sub-prefetch ask host=" + host + " id=" + videoId);
                long t0 = System.currentTimeMillis();
                String url = subtitlesUrl(base, type, videoId);
                if (url.length() == 0) {
                    Log.i(TAG, "sub-prefetch MISS reason=no-url");
                    continue;
                }
                String listBody;
                try {
                    listBody = http.list(url);
                } catch (Throwable ignored) {
                    Log.i(TAG, "sub-prefetch MISS reason=list-fail");
                    continue;
                }
                List<Sub> subs = parseList(listBody);
                if (subs.isEmpty()) {
                    Log.i(TAG, "sub-prefetch MISS reason=list-empty");
                    continue;
                }
                int top = pickTop(subs, "", memLang, memLabel, avoidSdh);
                if (top < 0) {
                    Log.i(TAG, "sub-prefetch MISS reason=no-pick");
                    continue;
                }
                byte[] file;
                try {
                    file = http.body(subs.get(top).url);
                } catch (Throwable ignored) {
                    Log.i(TAG, "sub-prefetch MISS reason=body-fail");
                    continue;
                }
                if (file == null) {
                    Log.i(TAG, "sub-prefetch MISS reason=body-fail");
                    continue;
                }
                if (file.length > MAX_BYTES) file = new byte[0];
                String[] names = new String[subs.size()];
                String[] langs = new String[subs.size()];
                String[] urls = new String[subs.size()];
                for (int i = 0; i < subs.size(); i++) {
                    names[i] = subs.get(i).name;
                    langs[i] = subs.get(i).lang;
                    urls[i] = unwrapProxy(subs.get(i).url);
                }
                Entry e = new Entry(videoId, streamUrl == null ? "" : streamUrl,
                        fileName == null ? "" : fileName, sizeBytes, System.currentTimeMillis(),
                        names, langs, urls, top, file);
                cached = e;
                long ms = System.currentTimeMillis() - t0;
                Log.i(TAG, "sub-prefetch HIT n=" + e.urls.length + " ms=" + ms);
                return;
            }
        } catch (Throwable ignored) {
            // Today's behaviour.
        }
    }

    /** The entry for a start naming this exact stream, or null (do exactly what is done today). */
    public static Entry entryFor(String videoId, String streamUrl, String fileName, long sizeBytes) {
        try {
            Entry e = lookup(videoId, streamUrl, fileName, sizeBytes, System.currentTimeMillis());
            if (e == null) return null;
            Log.i(TAG, "sub-prefetch hit vid=" + e.videoId + " n=" + e.urls.length + " bytes=" + e.body.length);
            return e;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** The prefetched body of this exact subtitle file, or null (fetch it as today). */
    public static byte[] bodyForUrl(String url) {
        try {
            Entry e = cached;
            long now = System.currentTimeMillis();
            if (e == null || now - e.at > TTL_MS || url == null || e.body.length == 0) return null;
            String want = unwrapProxy(url);
            String have = unwrapProxy(e.urls[e.top]);
            if (want == null || !want.equals(have)) return null;
            Log.i(TAG, "sub-prefetch hit vid=" + e.videoId + " n=" + e.urls.length + " bytes=" + e.body.length);
            return e.body;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * The player asks LateSubs for the proxied form
     * {@code <streamingServerUrl>/subtitles.<vtt|srt>?from=<url-encoded addon url>} (ass/ssa pass
     * through unchanged), while the prefetch stores the direct addon url. Unwraps that one proxy
     * shape to the direct form so both sides compare the same key: when the path ends with
     * {@code /subtitles.vtt} or {@code /subtitles.srt} and a {@code from} query parameter is present,
     * returns its URL-decoded value, else the input unchanged.
     */
    public static String unwrapProxy(String url) {
        try {
            if (url == null) return null;
            int hash = url.indexOf('#');
            int q = url.indexOf('?');
            if (q < 0 || (hash >= 0 && hash < q)) return url;
            String path = url.substring(0, q);
            if (!path.endsWith("/subtitles.vtt") && !path.endsWith("/subtitles.srt")) return url;
            String query = hash < 0 ? url.substring(q + 1) : url.substring(q + 1, hash);
            int start = 0;
            while (start <= query.length()) {
                int amp = query.indexOf('&', start);
                String part = amp < 0 ? query.substring(start) : query.substring(start, amp);
                if (part.startsWith("from=")) {
                    String value = part.substring(5);
                    if (value.length() == 0) return url;
                    String decoded = java.net.URLDecoder.decode(value, "UTF-8");
                    return decoded.length() == 0 ? url : decoded;
                }
                if (amp < 0) break;
                start = amp + 1;
            }
            return url;
        } catch (Throwable ignored) {
            return url;
        }
    }

    /**
     * Parser mime for a prefetched body. LateSubs picks the parser from the request mime
     * (DefaultSubtitleParserFactory by sample mime, not by content), which follows the proxied url
     * the player built — so a direct addon body in the other text format would be misparsed. Sniffs
     * the prefetched bytes instead: WEBVTT header means vtt, a cue arrow without it means subrip;
     * anything else (ass/ssa, unknown) keeps the request mime.
     */
    public static String prefetchedMime(byte[] body, String requestMime) {
        try {
            if (body == null || body.length == 0) return requestMime;
            int n = Math.min(body.length, 4096);
            int i = 0;
            if (n >= 3 && (body[0] & 0xFF) == 0xEF && (body[1] & 0xFF) == 0xBB
                    && (body[2] & 0xFF) == 0xBF) i = 3; // UTF-8 BOM
            while (i < n && (body[i] == ' ' || body[i] == '\t' || body[i] == '\r' || body[i] == '\n')) i++;
            if (startsWithAscii(body, i, n, "WEBVTT")) return "text/vtt";
            for (int j = i; j + 2 < n; j++) {
                if (body[j] == '-' && body[j + 1] == '-' && body[j + 2] == '>') return "application/x-subrip";
            }
            return requestMime;
        } catch (Throwable ignored) {
            return requestMime;
        }
    }

    private static boolean startsWithAscii(byte[] body, int at, int n, String word) {
        if (at + word.length() > n) return false;
        for (int k = 0; k < word.length(); k++) {
            if (body[at + k] != (byte) word.charAt(k)) return false;
        }
        return true;
    }

    private static byte[] httpGetBytes(String url) throws Exception {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(CONNECT_MS);
            conn.setReadTimeout(READ_MS);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "Stremio");
            int status = conn.getResponseCode();
            if (status != 200) throw new IllegalStateException("http=" + status);
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() > MAX_BYTES) throw new IllegalStateException("too-large");
            }
            in.close();
            return out.toByteArray();
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                    // Closed.
                }
            }
        }
    }

    /** OP-26d: true only for TV series episode ids (prefix:season:episode, both >= 1; rejects movies). */
    public static boolean isSeriesVideoId(String videoId) {
        if (videoId == null || videoId.isEmpty()) return false;
        String[] p = videoId.split(":");
        if (p.length != 3 || p[0].isEmpty()) return false;
        try {
            return Integer.parseInt(p[1]) >= 1 && Integer.parseInt(p[2]) >= 1;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** OP-26d: previous episode id in the same season ("tt123:4:3" -> "tt123:4:2"), else null. */
    public static String prevEpisodeVideoId(String videoId) {
        if (!isSeriesVideoId(videoId)) return null;
        String[] p = videoId.split(":");
        int ep = Integer.parseInt(p[2]);
        if (ep <= 1) return null;
        return p[0] + ":" + p[1] + ":" + (ep - 1);
    }

    /**
     * OP-26d pure/JVM-testable core: fetches external subtitles for current episode (E) and
     * previous episode (E-1) from learned subtitle addon bases (plus OpenSubtitles v3 fallback)
     * and feeds them into SubCues so OP-26c cross-episode recap detection works even on
     * embedded-subtitle MKVs or when subtitles are turned off.
     *
     * @return bitmask: 1 if current episode loaded, 2 if previous episode loaded, 3 if both.
     */
    static int fetchForRecapCore(String videoId, List<String> bases, String userLang, Http http) {
        try {
            if (!isSeriesVideoId(videoId) || http == null) return 0;
            List<String> cands = new ArrayList<String>();
            if (bases != null) {
                for (int i = 0; i < bases.size(); i++) {
                    String b = bases.get(i);
                    if (b != null && !b.isEmpty() && !cands.contains(b)) cands.add(b);
                }
            }
            if (!cands.contains(FALLBACK_SUB_BASE)) cands.add(FALLBACK_SUB_BASE);
            int mask = 0;
            if (!app.tikkamasalla.stremio.subs.SubCues.hasTimed(videoId)) {
                if (fetchOneForRecap(videoId, cands, userLang, http)) mask |= 1;
            }
            String prev = prevEpisodeVideoId(videoId);
            if (prev != null && !app.tikkamasalla.stremio.subs.SubCues.hasTimed(prev)) {
                if (fetchOneForRecap(prev, cands, userLang, http)) mask |= 2;
            }
            return mask;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static boolean fetchOneForRecap(String vid, List<String> candBases, String userLang, Http http) {
        for (int i = 0; i < candBases.size(); i++) {
            String base = candBases.get(i);
            try {
                String listUrl = subtitlesUrl(base, "series", vid);
                if (listUrl.isEmpty()) continue;
                List<Sub> subs = parseList(http.list(listUrl));
                if (subs.isEmpty()) continue;
                int top = pickTop(subs, userLang, null, null, false);
                if (top < 0 && userLang != null && !userLang.equalsIgnoreCase("en")) {
                    top = pickTop(subs, "en", null, null, false);
                }
                if (top < 0) continue;
                byte[] raw = http.body(subs.get(top).url);
                if (raw == null || raw.length == 0 || raw.length > MAX_BYTES) continue;
                String text = new String(raw, "UTF-8");
                java.util.List<app.tikkamasalla.stremio.subs.SubCues.Cue> parsed =
                        app.tikkamasalla.stremio.subs.SubCues.parseTimed(text);
                if (parsed == null || parsed.size() < RECAP_MIN_CUES) continue;
                if (!app.tikkamasalla.stremio.subs.SubCues.hasTimed(vid)) {
                    app.tikkamasalla.stremio.subs.SubCues.noteTrack(vid, text, true);
                }
                if (app.tikkamasalla.stremio.subs.SubCues.hasTimed(vid)) return true;
            } catch (Throwable ignored) {
                // Try next addon base.
            }
        }
        return false;
    }

    /**
     * OP-26d: non-blocking background fetch of external E + E-1 subtitles for TV series recaps.
     * Called on episode screen and series playback open; deduped per videoId; zero impact on playback.
     */
    public static void fetchForRecapAsync(final Context ctx, final String videoId) {
        try {
            if (!isSeriesVideoId(videoId)) return;
            Context appC = ctx != null ? ctx.getApplicationContext() : appCtx();
            if (appC != null && (!IntroSkipPrefs.isEnabled(appC) || !IntroSkipPrefs.isRecapsEnabled(appC))) {
                return;
            }
            final String prev = prevEpisodeVideoId(videoId);
            boolean needCur = !app.tikkamasalla.stremio.subs.SubCues.hasTimed(videoId);
            boolean needPrev = prev != null && !app.tikkamasalla.stremio.subs.SubCues.hasTimed(prev);
            if (!needCur && !needPrev) return;
            synchronized (RECAP_ATTEMPTED) {
                if (RECAP_ATTEMPTED.containsKey(videoId)) return;
                RECAP_ATTEMPTED.put(videoId, Boolean.TRUE);
            }
            final List<String> bases = loadBases(appC);
            final Http realHttp = new Http() {
                @Override
                public String list(String url) throws Exception {
                    return new String(httpGetBytes(url), "UTF-8");
                }
                @Override
                public byte[] body(String url) throws Exception {
                    return httpGetBytes(url);
                }
            };
            RECAP_EXEC.execute(() -> {
                long t0 = System.currentTimeMillis();
                try {
                    int mask = fetchForRecapCore(videoId, bases, "en", realHttp);
                    long dt = Math.max(0L, System.currentTimeMillis() - t0);
                    Log.i(TAG, "op26d sub-fetch cur=" + ((mask & 1) != 0 ? 1 : 0)
                            + " prev=" + ((mask & 2) != 0 ? 1 : 0) + " ms=" + dt);
                } catch (Throwable ignored) {
                    // Best effort; never disrupts playback.
                }
            });
        } catch (Throwable ignored) {
            // Best effort.
        }
    }

    /** Forgets everything (tests). */
    static void reset() {
        cached = null;
        synchronized (RECAP_ATTEMPTED) {
            RECAP_ATTEMPTED.clear();
        }
    }

    /** Test hook: a stored entry without the network. */
    static void setForTest(Entry e) {
        cached = e;
    }
}
