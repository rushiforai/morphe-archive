package app.tikkamasalla.stremio.oneahead;

import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;

import app.tikkamasalla.stremio.oneahead.demux.AudioDecoder;
import app.tikkamasalla.stremio.oneahead.demux.ByteBudget;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.oneahead.demux.MonoDownsampler;
import app.tikkamasalla.stremio.oneahead.demux.PcmSink;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;
import app.tikkamasalla.stremio.oneahead.demux.RangeSource;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Device cache and polite fetcher for official opening/ending songs. One show is
 * ever fetched per job; files already cached are never refetched. Old entries fall
 * out first when the cache passes its cap. Every network call keeps a 1.2 s gap
 * to the previous one (at most 50 requests a minute, well under the 90 limit),
 * and song bytes travel over the job's paced, budgeted reader like episode bytes.
 *
 * Show lookup is by exact id only, never a fuzzy title: the app's Kitsu id maps
 * to MAL through Kitsu's own mappings, MAL to AniList through an exact
 * Media(idMal) query, and AniList to the AnimeThemes slug through
 * findAnimeByExternalSite. An uncertain mapping resolves to nothing and the
 * caller does nothing. A wrong song must never be matched.
 */
public final class OneAheadThemeStore {
    static final String GRAPHQL_ANIME_THEMES = "https://graphql.animethemes.moe/";
    static final String GRAPHQL_ANILIST = "https://graphql.anilist.co";
    static final String KITSU_MAPPINGS = "https://kitsu.app/api/edge/anime/";
    static final String UA = "Stremio-OneAhead-ThemeMatch/1.0 (anime intro/credits backup; one show per run; polite)";
    /** Between two API requests, so the job stays far under 90 requests a minute. */
    static final long API_DELAY_MS = 1200;
    /** One show's songs are a few MB each; ten cached shows stay under this. */
    public static final long CACHE_CAP = 200_000_000L;
    /** One song over this is not a theme song; skipped, never buffered whole. */
    static final long SONG_CAP = 25_000_000L;
    /** SP-25 bounds for theme clips (1-2 MB songs): slow mirrors fail over, never stall ~30 s. */
    static final long CLIP_CONNECT_MS = 3000L, CLIP_READ_MS = 5000L;
    /**
     * Hard ceiling of one clip fetch (~12 s). Four parallel quarter-range requests
     * multiply the host's per-connection speed, so even the TV's ~170 KB/s link
     * lands a 1-2 MB song in seconds; past this the clip fails cleanly instead of
     * stalling the search ~30 s. Pause holds do not consume the budget (wait loops
     * only count active time).
     */
    static final long CLIP_TOTAL_MS = 12_000L;
    /** One clip downloads as this many parallel byte-range parts (quarters). */
    static final int CLIP_PARTS = 4;
    /**
     * A quiet race ends here: no source issued a request for this long (active time,
     * pause holds excluded), so nothing is loading and waiting longer cannot help.
     * Keeps the SP-25 fast promise for stuck hosts while slow links keep their ceiling.
     */
    static final long CLIP_STALL_MS = 12_000L;
    /** At most this many mirror sources race at once (primary + failovers); bounds threads and bandwidth. */
    static final int MAX_RACE_MIRRORS = 2;
    /**
     * Backoff between clip retries. Static 1-2 MB song files fail over to the next
     * candidate in seconds when a host persistently refuses (a Cloudflare 503 challenge
     * page, RST storms), instead of burning the whole {@link #CLIP_TOTAL_MS} budget in
     * the 5 s/15 s/45 s rate-limit sleeps that are meant for debrid CDNs. Retry COUNTS
     * are unchanged (still at most 3 limited + 3 errors per source); only the sleeps
     * shrink, and a server-sent Retry-After is still honoured in full.
     */
    static final long CLIP_BACKOFF_MS = 100L;
    static final double SILENCE_DB = -50.0;
    private static final int FP_MAGIC = 0x54465031; // "TFP1"
    private static final int FP_VERSION = 1;
    private static final float FP_STEP = 8.0f / 32767.0f;
    private static final int FP_MAX_LEN = 2_400_000;

    private static final java.util.Map<String, Long> lastCallByHost = new java.util.HashMap<String, Long>();
    private final File dir;

    public OneAheadThemeStore(File dir) {
        this.dir = dir;
        dir.mkdirs();
    }

    // ---- cached models ------------------------------------------------------

    /** One song entry of a cached show manifest. Mirrors the Python manifest. */
    public static final class Entry {
        public final String type, slug, episodes, audio;
        /** Null when the feed lists none; ranks last like the Python stage. */
        public final Integer sequence;
        /** Same recording on other hosts (later video nodes); may be empty, never null. */
        public final java.util.List<String> mirrors;
        public Entry(String type, Integer sequence, String slug, String episodes, String audio) {
            this(type, sequence, slug, episodes, audio, java.util.Collections.<String>emptyList());
        }
        public Entry(String type, Integer sequence, String slug, String episodes, String audio,
                java.util.List<String> mirrors) {
            this.type = type; this.sequence = sequence; this.slug = slug;
            this.episodes = episodes; this.audio = audio;
            this.mirrors = mirrors == null ? java.util.Collections.<String>emptyList()
                    : java.util.Collections.unmodifiableList(new java.util.ArrayList<String>(mirrors));
        }
        OneAheadThemeMatcher.Theme theme() {
            return new OneAheadThemeMatcher.Theme(type, sequence, slug, episodes);
        }
    }

    public static final class Show {
        public final String slug, name;
        public final List<Entry> themes;
        Show(String slug, String name, List<Entry> themes) {
            this.slug = slug; this.name = name; this.themes = themes;
        }
    }

    /** Decoded theme core at 8 kHz with the silence-trimmed edge counts. */
    public static final class Core {
        public final float[] pcm;
        public final int lead, trail;
        Core(float[] pcm, int lead, int trail) { this.pcm = pcm; this.lead = lead; this.trail = trail; }
    }

    private File manifestFile(String slug) { return new File(dir, slug + ".manifest.json"); }
    private File idsFile() { return new File(dir, "ids.json"); }

    private static String safe(String s) { return s == null ? "" : s; }

    // ---- exact show resolution -----------------------------------------------

    /**
     * The Kitsu id aside, every hop is an exact id lookup; a miss or a failure is "".
     * The caller's guard stops the chain when the job is no longer wanted.
     */
    public String resolveShow(String kitsuId, PlaybackGuard guard, ByteBudget budget) {
        try {
            if (kitsuId == null || kitsuId.isEmpty() || guard.isCancelled()) return "";
            JSONObject ids = readJson(idsFile());
            JSONObject hit = ids.optJSONObject("kitsu:" + kitsuId);
            if (hit != null && hit.optString("slug", "").length() > 0) return hit.optString("slug", "");
            if (guard.isCancelled()) return "";
            int mal = kitsuMal(kitsuId, guard, budget);
            if (mal <= 0 || guard.isCancelled()) return "";
            return slugFromMal(ids, "kitsu:" + kitsuId, mal, guard, budget);
        } catch (Exception bad) {
            return "";
        }
    }

    /**
     * Same chain entered at the MAL id the intro-skip lookup already chose for this
     * show (no Kitsu hop, no title search). A miss or a failure is "".
     */
    public String resolveShowFromMal(int mal, PlaybackGuard guard, ByteBudget budget) {
        try {
            if (mal <= 0 || guard.isCancelled()) return "";
            JSONObject ids = readJson(idsFile());
            JSONObject hit = ids.optJSONObject("mal:" + mal);
            if (hit != null && hit.optString("slug", "").length() > 0) return hit.optString("slug", "");
            return slugFromMal(ids, "mal:" + mal, mal, guard, budget);
        } catch (Exception bad) {
            return "";
        }
    }

    /** MAL -> AniList -> slug, cached in ids.json under the caller's key (and the mal key). */
    private String slugFromMal(JSONObject ids, String key, int mal, PlaybackGuard guard, ByteBudget budget)
            throws Exception {
        int anilist = anilistIdForMal(mal, guard, budget);
        if (anilist <= 0 || guard.isCancelled()) return "";
        List<String> slugs = animeThemesSlugs(anilist, guard, budget);
        String slug = chooseSlug(slugs);
        if (slug.isEmpty()) return "";
        JSONObject n = new JSONObject();
        n.put("mal", mal); n.put("anilist", anilist); n.put("slug", slug);
        ids.put(key, n);
        ids.put("mal:" + mal, n);
        writeJson(idsFile(), ids);
        return slug;
    }

    /** MAL id of a Kitsu anime entry from Kitsu's own mappings. 0 when none. */
    int kitsuMal(String kitsuId, PlaybackGuard guard, ByteBudget budget) throws Exception {
        String url = KITSU_MAPPINGS + kitsuId
                + "/mappings?filter%5BexternalSite%5D=myanimelist%2Fanime&page%5Blimit%5D=5";
        JSONObject got = new JSONObject(httpGet(url, budget));
        JSONArray data = got.optJSONArray("data");
        for (int i = 0; data != null && i < data.length(); i++) {
            JSONObject attributes = data.optJSONObject(i) == null
                    ? null : data.optJSONObject(i).optJSONObject("attributes");
            if (attributes == null || !"myanimelist/anime".equals(attributes.optString("externalSite"))) continue;
            try {
                int mal = Integer.parseInt(attributes.optString("externalId", ""));
                if (mal > 0) return mal;
            } catch (NumberFormatException bad) { /* next mapping */ }
        }
        return 0;
    }

    /** AniList id for a MAL id: one exact Media(idMal) query. 0 when none. */
    int anilistIdForMal(int mal, PlaybackGuard guard, ByteBudget budget) throws Exception {
        if (guard.isCancelled()) return 0;
        JSONObject body = new JSONObject()
                .put("query", "query ($id: Int) { Media(idMal: $id, type: ANIME) { id } }")
                .put("variables", new JSONObject().put("id", mal));
        JSONObject data = new JSONObject(httpPost(GRAPHQL_ANILIST, body.toString(), budget)).optJSONObject("data");
        JSONObject media = data == null ? null : data.optJSONObject("Media");
        return media == null ? 0 : media.optInt("id", 0);
    }

    /** AnimeThemes slugs for an AniList id, in answer order. Empty when none. */
    List<String> animeThemesSlugs(int anilistId, PlaybackGuard guard, ByteBudget budget) throws Exception {
        if (guard.isCancelled()) return new ArrayList<String>();
        JSONObject body = new JSONObject()
                .put("query", "query($id: [Int!]) { findAnimeByExternalSite(site: ANILIST, id: $id) { slug } }")
                .put("variables", new JSONObject().put("id", new JSONArray().put(anilistId)));
        List<String> out = new ArrayList<>();
        JSONObject data = new JSONObject(httpPost(GRAPHQL_ANIME_THEMES, body.toString(), budget)).optJSONObject("data");
        JSONArray found = data == null ? null : data.optJSONArray("findAnimeByExternalSite");
        for (int i = 0; found != null && i < found.length(); i++) {
            String slug = found.optJSONObject(i) == null ? "" : safe(found.optJSONObject(i).optString("slug", ""));
            if (!slug.isEmpty()) out.add(slug);
        }
        return out;
    }

    /**
     * Base entry among several AnimeThemes slugs: the slug that is a prefix of
     * every other returned slug, else the shortest slug. Empty when none.
     * The alternatives are logged once (one line per multi-entry answer).
     */
    static String chooseSlug(List<String> slugs) {
        if (slugs == null || slugs.isEmpty()) return "";
        String prefixPick = null;
        for (String s : slugs) {
            if (s == null || s.isEmpty()) continue;
            boolean prefixOfAll = true;
            for (String o : slugs) {
                if (o == null || o.isEmpty()) continue;
                if (o.equals(s)) continue;
                if (!o.startsWith(s)) { prefixOfAll = false; break; }
            }
            if (prefixOfAll) { prefixPick = s; break; }
        }
        String picked;
        if (prefixPick != null) {
            picked = prefixPick;
        } else {
            picked = "";
            for (String s : slugs) {
                if (s == null || s.isEmpty()) continue;
                if (picked.isEmpty() || s.length() < picked.length()) picked = s;
            }
        }
        if (slugs.size() > 1) {
            try { android.util.Log.i("OneAhead", "themes slug choice picked=" + picked + " from=" + slugs); }
            catch (Throwable ignored) { /* PC tests have no Log */ }
        }
        return picked;
    }

    /** One show's manifest, loaded from the cache or fetched once and kept. */
    public Show show(String slug, PlaybackGuard guard, ByteBudget budget) throws Exception {
        File f = manifestFile(slug);
        if (f.isFile()) {
            try {
                return readShow(new String(readAll(f), "UTF-8"));
            } catch (Exception bad) {
                f.delete();
            }
        }
        if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
        JSONObject body = new JSONObject().put("query",
                "query($slug: String!) { anime(slug: $slug) { slug title { romaji } "
                + "animethemes { type sequence slug "
                + "animethemeentries { episodes videos { nodes { audio { link size } } } } } } }")
                .put("variables", new JSONObject().put("slug", slug));
        JSONObject data = new JSONObject(httpPost(GRAPHQL_ANIME_THEMES, body.toString(), budget)).optJSONObject("data");
        JSONObject anime = data == null ? null : data.optJSONObject("anime");
        if (anime == null) throw new java.io.IOException("no anime for slug");
        Show show = readShowAnime(slug, anime);
        writeAll(f, showJson(show).getBytes("UTF-8"));
        return show;
    }

    private static Show readShowAnime(String slug, JSONObject anime) {
        JSONObject title = anime.optJSONObject("title");
        String name = title == null ? "" : safe(title.optString("romaji", ""));
        List<Entry> themes = new ArrayList<>();
        JSONArray animethemes = anime.optJSONArray("animethemes");
        for (int i = 0; animethemes != null && i < animethemes.length(); i++) {
            JSONObject t = animethemes.optJSONObject(i);
            if (t == null) continue;
            JSONArray entries = t.optJSONArray("animethemeentries");
            // Entries of one theme share the theme slug (Conan OP57 1078-1092 and
            // OP57 1093-1101 carry different audio), so a multi-entry theme gets
            // suffixed entry slugs; a single-entry theme keeps the bare slug.
            String baseSlug = safe(t.optString("slug", ""));
            for (int j = 0; entries != null && j < entries.length(); j++) {
                JSONObject e = entries.optJSONObject(j);
                JSONObject videos = e == null ? null : e.optJSONObject("videos");
                JSONArray nodes = videos == null ? null : videos.optJSONArray("nodes");
                if (nodes == null || nodes.length() == 0) continue;
                // Every video node carries the same recording on another host: the first
                // is primary, the rest are failover mirrors, so one slow mirror never
                // stalls the clip behind a 15 s socket timeout plus same-URL retries.
                java.util.List<String> audios = new java.util.ArrayList<String>();
                for (int v = 0; v < nodes.length(); v++) {
                    JSONObject av = nodes.optJSONObject(v) == null
                            ? null : nodes.optJSONObject(v).optJSONObject("audio");
                    String link = av == null ? "" : safe(av.optString("link", ""));
                    if (!link.isEmpty() && !audios.contains(link)) audios.add(link);
                }
                if (audios.isEmpty()) continue;
                String entrySlug = entries.length() > 1 ? baseSlug + "-e" + (j + 1) : baseSlug;
                themes.add(new Entry(safe(t.optString("type", "")),
                        t.isNull("sequence") ? null : t.optInt("sequence", 0),
                        entrySlug, e.isNull("episodes") ? null : e.optString("episodes", null),
                        audios.get(0), audios.subList(1, audios.size())));
            }
        }
        return new Show(slug, name, themes);
    }

    /** The ranked theme's own entry (entry slugs are unique per show). */
    static Entry entryFor(OneAheadThemeMatcher.Theme t, List<Entry> entries) {
        if (t == null || entries == null) return null;
        for (Entry e : entries) if (e != null && t.slug.equals(e.slug)) return e;
        return null;
    }

    private static Show readShow(String json) throws Exception {
        JSONObject o = new JSONObject(json);
        List<Entry> themes = new ArrayList<>();
        JSONArray ts = o.optJSONArray("themes");
        for (int i = 0; ts != null && i < ts.length(); i++) {
            JSONObject t = ts.optJSONObject(i);
            if (t == null) continue;
            JSONArray ms = t.optJSONArray("mirrors");
            List<String> mirrors = new ArrayList<>();
            for (int m = 0; ms != null && m < ms.length(); m++) {
                String link = safe(ms.optString(m, ""));
                if (!link.isEmpty()) mirrors.add(link);
            }
            themes.add(new Entry(safe(t.optString("type", "")),
                    t.isNull("sequence") ? null : t.optInt("sequence", 0),
                    safe(t.optString("slug", "")), t.isNull("episodes") ? null : t.optString("episodes", null),
                    safe(t.optString("audio", "")), mirrors));
        }
        return new Show(safe(o.optString("slug", "")), safe(o.optString("name", "")), themes);
    }

    private static String showJson(Show show) throws Exception {
        JSONObject o = new JSONObject();
        o.put("slug", show.slug); o.put("name", show.name);
        JSONArray ts = new JSONArray();
        for (Entry t : show.themes) {
            JSONObject e = new JSONObject();
            e.put("type", t.type);
            if (t.sequence == null) e.put("sequence", JSONObject.NULL); else e.put("sequence", t.sequence);
            e.put("slug", t.slug);
            if (t.episodes == null) e.put("episodes", JSONObject.NULL); else e.put("episodes", t.episodes);
            e.put("audio", t.audio);
            if (!t.mirrors.isEmpty()) {
                JSONArray ma = new JSONArray();
                for (String m : t.mirrors) ma.put(m);
                e.put("mirrors", ma);
            }
            ts.put(e);
        }
        o.put("themes", ts);
        return o.toString(1);
    }

    // ---- theme audio ----------------------------------------------------------

    private File f32File(String slug, Entry t) { return new File(dir, slug + "-" + t.slug + ".f32"); }
    private File metaFile(String slug, Entry t) { return new File(dir, slug + "-" + t.slug + ".json"); }
    private File fpFile(String slug, Entry t) { return new File(dir, slug + "-" + t.slug + ".tfp"); }

    /** Package-private accessor so the worker feed can reuse the same directory without a second copy. */
    File dir() { return dir; }

    /**
     * True when another process is currently downloading/decoding this song: a fresh
     * {@code <id>.ogg.tmp} or {@code <id>.*.ogg.tmp} (unique per-process tmp, see {@link #uniqueTmp}).
     * Stale tmps older than 45 s are not inflight (a crashed process must not block the other forever).
     */
    static boolean hasInflightOgg(File dir, String id) {
        try {
            if (dir == null || id == null || id.isEmpty()) return false;
            long now = System.currentTimeMillis();
            File[] fs;
            try { fs = dir.listFiles(); } catch (Exception e) { return false; }
            if (fs == null) {
                try {
                    File direct = new File(dir, id + ".ogg.tmp");
                    if (direct.isFile() && now - direct.lastModified() < 45_000L) return true;
                } catch (Exception ignored) { }
                return false;
            }
            String prefix = id + ".";
            for (File f : fs) {
                try {
                    String n = f.getName();
                    if (!n.startsWith(prefix) || !n.endsWith(".ogg.tmp")) continue;
                    if (!f.isFile()) continue;
                    if (now - f.lastModified() < 45_000L) return true;
                } catch (Exception ignored) { /* next file */ }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Unique temp file per process/thread/moment so two processes downloading the same song
     * never truncate each other's {@code .ogg} while it is being decoded, and two writers of
     * the same {@code .tfp}/{@code .json}/{@code .f32} never collide on a fixed {@code .tmp} name.
     * Callers rename the result over the target (see {@link #moveTemp}); the ogg pattern stays
     * {@code <base>.<token>.ogg.tmp} so {@link #hasInflightOgg} still recognises it.
     */
    static File uniqueTmp(File dir, String baseName, String ext) {
        long nano = System.nanoTime();
        long tid = Thread.currentThread().getId();
        int rnd = (int) (Math.random() * 0xFFFFFF);
        String token = Long.toHexString(nano) + "." + tid + "." + Integer.toHexString(rnd);
        String e = ext == null ? "" : ext;
        return new File(dir, baseName + "." + token + e + ".tmp");
    }

    /**
     * Prepared live-matcher fingerprints of one song, cached on disk as quantized prepared arrays
     * (.tfp, not raw audio) so later episodes start matching at once with no download, decode, or
     * prep FFTs. Reuses a legacy .f32 cache if one already exists.
     */
    public ThemeLive.Clip clip(String slug, Entry t, RangeSource ogg, ByteBudget budget, PlaybackGuard guard)
            throws DemuxException, java.io.IOException {
        return clip(slug, t, ogg, budget, guard, true);
    }

    ThemeLive.Clip clip(String slug, Entry t, RangeSource ogg, ByteBudget budget, PlaybackGuard guard, boolean writeCache)
            throws DemuxException, java.io.IOException {
        return clip(slug, t, ogg, budget, guard, writeCache, OneAheadPlanner.PACE_INTERNAL_BPS);
    }

    // ---- SP-181: a lazy clip whose full core starts preparing at once, for the caller that asks for it ----
    private static final ThreadLocal<Boolean> SP181_WARM = new ThreadLocal<Boolean>();

    /** As clip(); warmFull: a lazy clip made by this call starts its full-core prep on its own thread at once. */
    ThemeLive.Clip clip(String slug, Entry t, RangeSource ogg, ByteBudget budget, PlaybackGuard guard,
            boolean writeCache, long paceBps, boolean warmFull)
            throws DemuxException, java.io.IOException {
        if (!warmFull) return clip(slug, t, ogg, budget, guard, writeCache, paceBps);
        SP181_WARM.set(Boolean.TRUE);
        try {
            return clip(slug, t, ogg, budget, guard, writeCache, paceBps);
        } finally {
            SP181_WARM.remove();
        }
    }

    /** A lazy clip; warm when this thread's clip() call asked for it and the heap has room for one more compare. */
    static ThemeLive.Clip sp181Lazy(String id, float[] core, int lead, int trail) {
        boolean warm = Boolean.TRUE.equals(SP181_WARM.get());
        if (warm) {
            try {
                warm = app.tikkamasalla.stremio.oneahead.HeapGate.fits(app.tikkamasalla.stremio.oneahead.HeapGate.DETECT_BYTES);
            } catch (Throwable bad) {
                warm = false;
            }
        }
        return warm ? ThemeLive.Clip.lazyWarm(id, core, lead, trail) : ThemeLive.Clip.lazy(id, core, lead, trail);
    }

    ThemeLive.Clip clip(String slug, Entry t, RangeSource ogg, ByteBudget budget, PlaybackGuard guard,
            boolean writeCache, long paceBps)
            throws DemuxException, java.io.IOException {
        String id = slug + "-" + t.slug;
        lastFetchMs = -1; lastDecodeMs = -1; lastPrefixMs = -1; lastClipHow = "";
        lastDecodePausedMs = -1; sp179LastDecoder = ""; sp179LastPrio = SP179_NONE; sp179LastDownMs = -1; // SP-179: per clip
        ThemeLive.Clip hit180 = sp180ClipFromCaches(slug, t, id, writeCache);
        if (hit180 != null) return hit180;
        if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
        // SP-180: one fetch + decode of a song at a time in this process. The live stage's clip() and a job's
        // core() both came here for the same song of a show seen for the first time and each downloaded and
        // decoded it side by side (TV 12-04: the same 3,725,835 bytes twice, 0.3 s apart). The later caller
        // waits for the earlier one and reads what it left in the caches.
        final String key180 = sp180Key(f32File(slug, t));
        Object flight180 = SP180_ENABLED ? sp180Begin(key180) : null;
        if (SP180_ENABLED && flight180 == null) {
            sp180Wait(key180, id, guard, SP180_WAIT_MS);
            hit180 = sp180ClipFromCaches(slug, t, id, writeCache);
            if (hit180 != null) return hit180;
            if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            flight180 = sp180Begin(key180); // null again: yet another caller took the turn; fetch as before SP-180
        }
        final Object mine180 = flight180;
        File tmp = null;
        try {
            if (!app.tikkamasalla.stremio.oneahead.HeapGate.fits(
                    app.tikkamasalla.stremio.oneahead.HeapGate.FETCH_BYTES))
                throw new DemuxException(DemuxException.Kind.CANCELLED, "low heap");
            long t0 = System.currentTimeMillis();
            tmp = sp180Fetch(slug, t, ogg, budget, guard, paceBps);
            lastFetchMs = System.currentTimeMillis() - t0;
            lastClipHow = "network";
            // SP-180: the song is free for a waiting caller once the decoded core is in the cache
            return clipFromOgg(slug, t, tmp, guard, writeCache, new Runnable() {
                @Override public void run() { sp180End(key180, mine180); }
            });
        } catch (DemuxException bad) {
            throw bad;
        } catch (Exception bad) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, bad.getClass().getSimpleName());
        } finally {
            if (tmp != null) tmp.delete();
            sp180End(key180, mine180);
        }
    }

    /** SP-180: clip()'s two cache answers, in the order clip() has always asked them; null = a fetch is needed. */
    private ThemeLive.Clip sp180ClipFromCaches(String slug, Entry t, String id, boolean writeCache)
            throws DemuxException, java.io.IOException {
        File fp = fpFile(slug, t);
        if (fp.isFile()) {
            ThemeLive.Clip cached = readClip(fp, id);
            if (cached != null) { touch(fp); lastClipHow = "prepared-cache"; return cached; }
            fp.delete();
        }
        File f32 = f32File(slug, t), meta = metaFile(slug, t);
        if (f32.isFile() && meta.isFile()) {
            Core existing = readCore(f32, meta);
            if (existing != null) {
                long t2 = System.currentTimeMillis();
                ThemeLive.Clip c = writeCache
                        ? new ThemeLive.Clip(id, existing.pcm, existing.lead, existing.trail)
                        : sp181Lazy(id, existing.pcm, existing.lead, existing.trail);
                lastPrefixMs = System.currentTimeMillis() - t2;
                if (writeCache) { writeClip(fp, c); evict(); }
                touch(f32); touch(meta);
                lastClipHow = "core-cache";
                return c;
            }
            f32.delete(); meta.delete();
        }
        return null;
    }

    /** SP-180: core()'s cache answer; null = a fetch is needed. */
    private Core sp180CoreFromCache(File f32, File meta) throws DemuxException, java.io.IOException {
        if (f32.isFile() && meta.isFile()) {
            Core c = readCore(f32, meta);
            if (c != null) { touch(f32); touch(meta); return c; }
            f32.delete(); meta.delete();
        }
        return null;
    }

    // ---- SP-180: one fetch + decode of a song at a time ----
    static final boolean SP180_ENABLED = true;
    /** The longest a caller waits for another caller's fetch + decode of the same song (a fetch is 4-8 s, an
     * in-process decode 5-8 s, the codec-service fallback up to 36 s on the TV). */
    static final long SP180_WAIT_MS = 30_000L;
    private static final java.util.HashMap<String, Object> SP180_FLIGHTS = new java.util.HashMap<String, Object>();
    /** Callers that waited for another caller and found its flight ended (for the tests and the log). */
    static final java.util.concurrent.atomic.AtomicInteger SP180_SHARED = new java.util.concurrent.atomic.AtomicInteger();

    /** Test seam: replaces the network fetch of a song on the PC (null in production). */
    interface OggFetch {
        File fetch(String id) throws Exception;
    }

    static volatile OggFetch sp180FetchForTest;

    static String sp180Key(File coreFile) {
        try { return coreFile.getCanonicalPath(); } catch (Exception bad) { return coreFile.getAbsolutePath(); }
    }

    /** The token of a new flight of this song, or null when one is already in the air. */
    static Object sp180Begin(String key) {
        if (key == null) return null;
        synchronized (SP180_FLIGHTS) {
            if (SP180_FLIGHTS.containsKey(key)) return null;
            Object token = new Object();
            SP180_FLIGHTS.put(key, token);
            return token;
        }
    }

    /** Ends the flight this token began (a null or foreign token ends nothing; ending twice is harmless). */
    static void sp180End(String key, Object token) {
        if (key == null || token == null) return;
        synchronized (SP180_FLIGHTS) {
            if (SP180_FLIGHTS.get(key) == token) {
                SP180_FLIGHTS.remove(key);
                SP180_FLIGHTS.notifyAll();
            }
        }
    }

    static int sp180InFlight() {
        synchronized (SP180_FLIGHTS) { return SP180_FLIGHTS.size(); }
    }

    /**
     * Waits while another caller's flight of this song is in the air: true when it ended, false when this
     * caller was cancelled or interrupted or maxMs passed. The guard is asked outside the table's lock.
     */
    static boolean sp180Wait(String key, String id, PlaybackGuard guard, long maxMs) {
        final long t0 = System.nanoTime();
        String how = "ended";
        while (true) {
            synchronized (SP180_FLIGHTS) {
                if (!SP180_FLIGHTS.containsKey(key)) break;
                try {
                    SP180_FLIGHTS.wait(50L);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    how = "interrupted";
                    break;
                }
                if (!SP180_FLIGHTS.containsKey(key)) break;
            }
            boolean cancelled = false;
            try { cancelled = guard != null && guard.isCancelled(); } catch (Throwable ignored) { }
            if (cancelled) { how = "cancelled"; break; }
            if ((System.nanoTime() - t0) / 1_000_000L >= maxMs) { how = "timeout"; break; }
        }
        long ms = (System.nanoTime() - t0) / 1_000_000L;
        boolean ended = "ended".equals(how);
        if (ended) SP180_SHARED.incrementAndGet();
        try {
            android.util.Log.i("OneAhead", "themes clip shared song=" + id + " waited_ms=" + ms + " result=" + how);
        } catch (Throwable ignored) { /* PC tests have no Log */ }
        return ended;
    }

    private File sp180Fetch(String slug, Entry t, RangeSource ogg, ByteBudget budget, PlaybackGuard guard, long paceBps)
            throws DemuxException, java.io.IOException {
        OggFetch seam = sp180FetchForTest;
        if (seam == null) return fetchEntryOgg(slug, t, ogg, budget, guard, paceBps);
        try {
            return seam.fetch(slug + "-" + t.slug);
        } catch (DemuxException bad) {
            throw bad;
        } catch (java.io.IOException bad) {
            throw bad;
        } catch (RuntimeException bad) {
            throw bad;
        } catch (Exception bad) {
            throw new java.io.IOException(bad);
        }
    }

    /** Test seam: replaces the Android song decode on the PC (null in production). */
    interface OggDecode {
        float[] decode(File ogg, PlaybackGuard guard) throws Exception;
    }

    static volatile OggDecode oggDecodeForTest;
    /** SP-120 timings of the last clip() of this store instance, for the stage's log line (ms; -1 = step not run). */
    volatile long lastFetchMs = -1, lastDecodeMs = -1, lastPrefixMs = -1;
    /** SP-179: of lastDecodeMs, the ms the playback guard paused the decode. */
    volatile long lastDecodePausedMs = -1;
    /** SP-120: where the last clip() came from: "prepared-cache" (.tfp), "core-cache" (.f32) or "network". */
    volatile String lastClipHow = "";

    /**
     * The downloaded song to a clip: decode, trim, prepare. SP-120: a live cold start (writeCache false)
     * keeps the decoded core on disk at once (raw samples, no transform), so the next episode and the fast
     * search need no second download or decode even if the prepared cache is never written; the prepared
     * cache (.tfp, both speeds' full-core preps) is written later by {@link #cacheClip}, off the path of
     * the first match.
     */
    ThemeLive.Clip clipFromOgg(String slug, Entry t, File ogg, PlaybackGuard guard, boolean writeCache)
            throws Exception {
        return clipFromOgg(slug, t, ogg, guard, writeCache, null);
    }

    /** SP-180: as above; coreWritten runs once the decoded core is in the core cache (or could not be written),
     * before this caller's own prefix is prepared. Not called for a clip that writes the prepared cache. */
    ThemeLive.Clip clipFromOgg(String slug, Entry t, File ogg, PlaybackGuard guard, boolean writeCache, Runnable coreWritten)
            throws Exception {
        String id = slug + "-" + t.slug;
        long t0 = System.currentTimeMillis();
        OggDecode seam = oggDecodeForTest;
        long paused179 = SP179_PAUSED_MS.get();
        float[] pcm = seam != null ? seam.decode(ogg, guard) : decodeOgg8k(ogg, guard);
        lastDecodePausedMs = SP179_PAUSED_MS.get() - paused179;
        int[] trim = trimSilence(pcm);
        float[] core = Arrays.copyOfRange(pcm, trim[0], trim[1]);
        long t1 = System.currentTimeMillis();
        lastDecodeMs = t1 - t0;
        if (!writeCache) {
            try {
                writeCoreFiles(f32File(slug, t), metaFile(slug, t), core, pcm.length, trim[0], pcm.length - trim[1]);
                evict();
            } catch (Exception ignored) {
                // the core cache is optional
            }
            if (coreWritten != null) {
                try { coreWritten.run(); } catch (Throwable ignored) { /* a hand-over only */ }
            }
        }
        long t2 = System.currentTimeMillis();
        ThemeLive.Clip c = writeCache
                ? new ThemeLive.Clip(id, core, trim[0], pcm.length - trim[1])
                : sp181Lazy(id, core, trim[0], pcm.length - trim[1]);
        lastPrefixMs = System.currentTimeMillis() - t2;
        if (writeCache) { writeClip(fpFile(slug, t), c); evict(); }
        return c;
    }

    private static void writeCoreFiles(File f32, File meta, float[] core, int total, int lead, int trail)
            throws Exception {
        writeF32(f32, core);
        JSONObject m = new JSONObject();
        m.put("sr", OneAheadThemeMatcher.SR);
        m.put("total", total);
        m.put("lead", lead);
        m.put("trail", trail);
        m.put("core", core.length);
        writeJson(meta, m);
    }

    /** Writes a lazy clip's prepared .tfp cache on disk if not already present (best effort). */
    void cacheClip(String slug, Entry t, ThemeLive.Clip c) {
        cacheClip(slug, t, c, null);
    }

    /**
     * SP-120 (review): as above, but the preps the file needs (up to two full-core transforms, seconds each
     * on the TV) run one at a time with {@code abort} asked before each and before the write, so a viewer
     * who left stops the work at the next step instead of after all of it. Null = never abort.
     * True when the file is on disk afterwards.
     */
    boolean cacheClip(String slug, Entry t, ThemeLive.Clip c, java.util.function.BooleanSupplier abort) {
        if (c == null) return false;
        File fp = fpFile(slug, t);
        if (fp.isFile()) return true;
        try {
            for (int k = 0; k < 2; k++) { // the clip's two prepared copies, as writeClip stores them
                if (abort != null && abort.getAsBoolean()) return false;
                c.pre(k);
                if (abort != null && abort.getAsBoolean()) return false;
                c.thp(k);
            }
            if (abort != null && abort.getAsBoolean()) return false;
            writeClip(fp, c);
            evict();
            return fp.isFile();
        } catch (Exception ignored) {
            return false; // cache is optional
        }
    }

    static void writeClip(File f, ThemeLive.Clip c) throws java.io.IOException {
        File parent = f.getParentFile();
        if (parent != null) parent.mkdirs();
        File tmp = uniqueTmp(parent, f.getName(), "");
        DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp), 32768));
        try {
            out.writeInt(FP_MAGIC);
            out.writeInt(FP_VERSION);
            out.writeInt(OneAheadThemeMatcher.SR);
            out.writeInt(c.lead);
            out.writeInt(c.trail);
            out.writeInt(OneAheadThemeMatcher.SPEEDS.length);
            for (int k = 0; k < OneAheadThemeMatcher.SPEEDS.length; k++) {
                out.writeDouble(OneAheadThemeMatcher.SPEEDS[k]);
                writeQ16(out, c.thp(k));
                writeQ16(out, c.pre(k));
            }
            out.flush();
        } catch (java.io.IOException bad) {
            try { out.close(); } catch (java.io.IOException ignored) { /* ending */ }
            tmp.delete();
            throw bad;
        }
        out.close();
        moveTemp(tmp, f);
    }

    private static void writeQ16(DataOutputStream out, float[] a) throws java.io.IOException {
        out.writeInt(a.length);
        byte[] buf = new byte[16384];
        int i = 0;
        while (i < a.length) {
            int n = Math.min(a.length - i, buf.length / 2);
            for (int j = 0; j < n; j++) {
                int v = Math.round(a[i + j] / FP_STEP);
                if (v > 32767) v = 32767;
                else if (v < -32767) v = -32767;
                buf[2 * j] = (byte) (v >>> 8);
                buf[2 * j + 1] = (byte) v;
            }
            out.write(buf, 0, n * 2);
            i += n;
        }
    }

    static ThemeLive.Clip readClip(File f, String id) {
        if (f == null || !f.isFile()) return null;
        try {
            DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(f), 32768));
            try {
                if (in.readInt() != FP_MAGIC || in.readInt() != FP_VERSION
                        || in.readInt() != OneAheadThemeMatcher.SR) return null;
                int lead = in.readInt(), trail = in.readInt(), nSpd = in.readInt();
                if (lead < 0 || trail < 0 || nSpd != OneAheadThemeMatcher.SPEEDS.length) return null;
                float[][] thp = new float[nSpd][], pre = new float[nSpd][];
                for (int k = 0; k < nSpd; k++) {
                    if (Math.abs(in.readDouble() - OneAheadThemeMatcher.SPEEDS[k]) > 1e-9) return null;
                    thp[k] = readQ16(in);
                    pre[k] = readQ16(in);
                    if (thp[k] == null || pre[k] == null) return null;
                }
                if (in.read() != -1) return null;
                return new ThemeLive.Clip(id, lead, trail, thp, pre);
            } finally {
                in.close();
            }
        } catch (Exception bad) {
            return null;
        }
    }

    private static float[] readQ16(DataInputStream in) throws java.io.IOException {
        int n = in.readInt();
        if (n < 0 || n > FP_MAX_LEN) return null;
        float[] a = new float[n];
        byte[] buf = new byte[16384];
        int i = 0;
        while (i < n) {
            int take = Math.min(n - i, buf.length / 2);
            in.readFully(buf, 0, take * 2);
            for (int j = 0; j < take; j++) {
                short v = (short) (((buf[2 * j] & 0xFF) << 8) | (buf[2 * j + 1] & 0xFF));
                a[i + j] = v * FP_STEP;
            }
            i += take;
        }
        return a;
    }

    /**
     * The decoded 8 kHz core of one song, downloading and decoding once. Songs cost
     * no second fetch: the ogg streams to a temp file, decodes to f32, is trimmed
     * and kept, and the ogg is removed. The guard stops the work when the job is
     * no longer wanted; the heap gate refuses the download while memory is short.
     */
    public Core core(String slug, Entry t, RangeSource ogg, ByteBudget budget, PlaybackGuard guard)
            throws DemuxException, java.io.IOException {
        return core(slug, t, ogg, budget, guard, OneAheadPlanner.PACE_INTERNAL_BPS);
    }

    public Core core(String slug, Entry t, RangeSource ogg, ByteBudget budget, PlaybackGuard guard, long paceBps)
            throws DemuxException, java.io.IOException {
        File f32 = f32File(slug, t), meta = metaFile(slug, t);
        Core hit180 = sp180CoreFromCache(f32, meta);
        if (hit180 != null) return hit180;
        if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
        // SP-180: the same turn-taking as clip(); the song is this job's or the live stage's, never both at once
        final String key180 = sp180Key(f32);
        Object flight180 = SP180_ENABLED ? sp180Begin(key180) : null;
        if (SP180_ENABLED && flight180 == null) {
            sp180Wait(key180, slug + "-" + t.slug, guard, SP180_WAIT_MS);
            hit180 = sp180CoreFromCache(f32, meta);
            if (hit180 != null) return hit180;
            if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            flight180 = sp180Begin(key180);
        }
        final Object mine180 = flight180;
        File tmp = null;
        try {
            if (!app.tikkamasalla.stremio.oneahead.HeapGate.fits(
                    app.tikkamasalla.stremio.oneahead.HeapGate.FETCH_BYTES))
                throw new DemuxException(DemuxException.Kind.CANCELLED, "low heap");
            tmp = sp180Fetch(slug, t, ogg, budget, guard, paceBps);
            OggDecode seam180 = oggDecodeForTest; // null in production
            float[] pcm = seam180 != null ? seam180.decode(tmp, guard) : decodeOgg8k(tmp, guard);
            int[] trim = trimSilence(pcm);
            float[] core = Arrays.copyOfRange(pcm, trim[0], trim[1]);
            writeF32(f32, core);
            JSONObject m = new JSONObject();
            m.put("sr", OneAheadThemeMatcher.SR);
            m.put("total", pcm.length);
            m.put("lead", trim[0]);
            m.put("trail", pcm.length - trim[1]);
            m.put("core", core.length);
            writeJson(meta, m);
            evict();
            return new Core(core, trim[0], pcm.length - trim[1]);
        } catch (DemuxException bad) {
            throw bad;
        } catch (Exception bad) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, bad.getClass().getSimpleName());
        } finally {
            if (tmp != null) tmp.delete();
            sp180End(key180, mine180);
        }
    }

    /** Coarse source kind for clip timing logs; never the URL itself. */
    static String hostKind(String url) {
        String h;
        try {
            h = new java.net.URL(url).getHost();
        } catch (Exception bad) {
            return "unknown";
        }
        if (h == null || h.isEmpty()) return "unknown";
        h = h.toLowerCase(java.util.Locale.US);
        if (h.contains("animethemes")) return "animethemes";
        return h.endsWith(".moe") ? "moe" : "other";
    }

    private static void clipLog(String hostKind, long bytes, long firstMs, long totalMs,
            int reqs, int retries, int timeouts, String result) {
        try {
            android.util.Log.i("OneAhead", "themes clip hostKind=" + hostKind + " bytes=" + bytes
                    + " firstMs=" + firstMs + " totalMs=" + totalMs + " reqs=" + reqs
                    + " retries=" + retries + " timeouts=" + timeouts + " result=" + result);
        } catch (Throwable ignored) { /* PC tests have no Log */ }
    }

    private static void clipReqLog(String hostKind, String status, long bytes, long ms, int reqs) {
        try {
            android.util.Log.i("OneAhead", "themes clip req hostKind=" + hostKind + " status=" + status
                    + " bytes=" + bytes + " ms=" + ms + " reqs=" + reqs);
        } catch (Throwable ignored) { /* PC tests have no Log */ }
    }

    /**
     * Per-request outcome for the clip request log: the HTTP status when the failure
     * names one ("RATE_LIMITED:HTTP 503"), the Demux kind when it does not ("CANCELLED"),
     * else the exception class. Built from kinds and codes only, never a URL or host.
     */
    static String statusOf(Throwable bad) {
        if (bad instanceof DemuxException) {
            String kind = ((DemuxException) bad).kind.name();
            String m = bad.getMessage();
            if (m != null) {
                int h = m.indexOf("HTTP ");
                if (h >= 0 && h + 8 <= m.length()) {
                    String code = m.substring(h + 5, h + 8);
                    if (Character.isDigit(code.charAt(0)) && Character.isDigit(code.charAt(1))
                            && Character.isDigit(code.charAt(2))) return kind + ":HTTP " + code;
                }
            }
            return kind;
        }
        return bad == null ? "none" : bad.getClass().getSimpleName();
    }

    /** One thread-confined source per part attempt; attempts run on threads, never shared. */
    interface PartSources {
        RangeSource make(int urlIndex);
    }

    /**
     * Per-part pace: the caller's rate split across the parallel part connections, so
     * the parts together stay within the same politeness budget one stream would use.
     */
    static long partPace(long paceBps) {
        return Math.max(512_000L, paceBps / CLIP_PARTS);
    }

    private static void clipPartsLog(int parts, long bytes, long ms, String result, String err) {
        try {
            android.util.Log.i("OneAhead", "themes clip parts=" + parts + " bytes=" + bytes
                    + " ms=" + ms + " result=" + result + " err=" + err);
        } catch (Throwable ignored) { /* PC tests have no Log */ }
    }

    /** Clip-sized timeouts on a range source: tight sockets, fast refusal failover. */
    static void tightTimeouts(RangeSource ogg) {
        try {
            if (ogg instanceof app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource) {
                app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource h =
                        (app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource) ogg;
                h.connectTimeoutMs = Math.min(h.connectTimeoutMs, CLIP_CONNECT_MS);
                h.readTimeoutMs = Math.min(h.readTimeoutMs, CLIP_READ_MS);
                h.backoffUnitMs = Math.min(h.backoffUnitMs, CLIP_BACKOFF_MS);
            }
        } catch (Throwable ignored) { /* timeouts stay as the caller set them */ }
    }

    /** Song bytes to disk, capped at SONG_CAP; returns {bytes, firstMs, totalMs, reqs, retries, timeouts}. */
    static long[] downloadTimed(RangeSource ogg, File dst, ByteBudget budget, String kind)
            throws DemuxException, java.io.IOException {
        if (ogg.length() > SONG_CAP) throw new DemuxException(DemuxException.Kind.MALFORMED, "song too large");
        tightTimeouts(ogg);
        long t0 = System.currentTimeMillis(), firstMs = -1L, bytes = 0L;
        int reqs0 = ogg.requests(), timeouts = 0, chunks = 0;
        OutputStream out = new FileOutputStream(dst);
        try {
            byte[] buf = new byte[128 * 1024];
            long pos = 0;
            while (true) {
                long r0 = System.currentTimeMillis();
                int reqsBefore = ogg.requests();
                int n;
                try {
                    n = ogg.read(pos, buf, 0, buf.length);
                } catch (DemuxException | RuntimeException bad) {
                    // One line per request (host kind only, never the address): the next TV
                    // round shows the real per-request reason instead of a bare fail line.
                    clipReqLog(kind, statusOf(bad), 0L, System.currentTimeMillis() - r0,
                            Math.max(0, ogg.requests() - reqsBefore));
                    throw bad;
                }
                long ms = System.currentTimeMillis() - r0;
                int reqsDelta = Math.max(0, ogg.requests() - reqsBefore);
                if (ms > CLIP_READ_MS) timeouts++;
                if (n <= 0) {
                    clipReqLog(kind, "empty", 0L, ms, reqsDelta);
                    break;
                }
                if (firstMs < 0) firstMs = System.currentTimeMillis() - t0;
                // The source paces, budgets and guards every read; the cap counts song bytes only.
                if (pos + n > SONG_CAP) throw new DemuxException(DemuxException.Kind.MALFORMED, "song too large");
                out.write(buf, 0, n);
                pos += n;
                chunks++;
                clipReqLog(kind, "ok", (long) n, ms, reqsDelta);
            }
            bytes = pos;
        } finally {
            out.close();
        }
        if (firstMs < 0) firstMs = System.currentTimeMillis() - t0;
        int reqs = Math.max(0, ogg.requests() - reqs0);
        return new long[]{bytes, firstMs, System.currentTimeMillis() - t0, reqs,
                Math.max(0, reqs - chunks), timeouts};
    }

    /**
     * First-success-wins download across one entry's mirrors. Each mirror streams to its
     * own temp file on its own thread; the winner's file is returned for the caller to
     * decode (caller deletes it), losers are aborted and removed. The winner logs one
     * timing line (kinds, never URLs), a total loss logs one fail line. The race ends at
     * the first success, when every source has failed, or at {@link #CLIP_TOTAL_MS};
     * a quiet {@link #CLIP_STALL_MS} with no new request from any source ends it early.
     */
    static File raceDownload(final java.util.List<RangeSource> sources, final java.util.List<String> kinds,
            final File dir, final String idBase, final ByteBudget budget, final PlaybackGuard guard)
            throws DemuxException, java.io.IOException {
        final int n = sources.size();
        final File[] tmps = new File[n];
        final Object lock = new Object();
        final int[] win = {-1};
        final Throwable[] fails = new Throwable[n];
        final boolean[] finished = new boolean[n];
        final Thread[] threads = new Thread[n];
        for (int i = 0; i < n; i++) tmps[i] = uniqueTmp(dir, idBase, ".ogg");
        for (int i = 0; i < n; i++) {
            final int k = i;
            threads[k] = new Thread(new Runnable() {
                @Override public void run() {
                    try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                    try {
                        long[] st = downloadTimed(sources.get(k), tmps[k], budget, kinds.get(k));
                        synchronized (lock) {
                            finished[k] = true;
                            if (win[0] < 0) {
                                win[0] = k;
                                clipLog(kinds.get(k), st[0], st[1], st[2], (int) st[3], (int) st[4], (int) st[5], "ok");
                            }
                            lock.notifyAll();
                        }
                    } catch (Throwable bad) {
                        synchronized (lock) {
                            finished[k] = true;
                            fails[k] = bad;
                            lock.notifyAll();
                        }
                    }
                }
            }, "theme-clip-race");
            threads[k].setDaemon(true);
            threads[k].setPriority(Thread.MIN_PRIORITY);
        }
        for (Thread t : threads) t.start();
        long t0 = System.currentTimeMillis();
        long activeMs = 0L, prevMs = t0;
        long lastReqs = -1L, activeAtChangeMs = 0L;
        boolean stalled = false;
        synchronized (lock) {
            while (win[0] < 0 && activeMs < CLIP_TOTAL_MS) {
                if (guard.isCancelled()) break;
                boolean allDone = true;
                for (int i = 0; i < n; i++) if (!finished[i]) { allDone = false; break; }
                if (allDone) break;
                // A slow link still moves: while any source issues requests the clip is
                // loading, so only a quiet CLIP_STALL_MS (no new request from any source)
                // ends the race early; the hard ceiling above stays for a trickling host.
                // Request counts are monotonic, so an unlocked read is safe here.
                long reqs = 0;
                for (int i = 0; i < n; i++) reqs += sources.get(i).requests();
                if (reqs != lastReqs) { lastReqs = reqs; activeAtChangeMs = activeMs; }
                else if (activeMs - activeAtChangeMs >= CLIP_STALL_MS) { stalled = true; break; }
                try { lock.wait(25L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                long now = System.currentTimeMillis();
                if (!guard.shouldPause()) activeMs += now - prevMs;
                prevMs = now;
            }
        }
        int w = win[0];
        for (int i = 0; i < n; i++) {
            if (i == w) continue;
            try { sources.get(i).abort(); } catch (Throwable ignored) { }
            threads[i].interrupt();
            try { threads[i].join(500L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            try { tmps[i].delete(); } catch (Throwable ignored) { }
        }
        if (w >= 0) return tmps[w];
        if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
        int reqs = 0;
        for (int i = 0; i < n; i++) reqs += sources.get(i).requests();
        Throwable firstErr = null;
        for (int i = 0; i < n; i++) if (fails[i] != null) { firstErr = fails[i]; break; }
        clipLog(kinds.get(0), 0L, -1L, System.currentTimeMillis() - t0, reqs, 0, 0,
                "fail err=" + (stalled && firstErr == null ? "stall" : statusOf(firstErr)));
        for (int i = 0; i < n; i++) {
            if (fails[i] instanceof DemuxException) throw (DemuxException) fails[i];
            if (fails[i] instanceof java.io.IOException) throw (java.io.IOException) fails[i];
        }
        throw new DemuxException(DemuxException.Kind.IO, "clip fetch failed");
    }

    /** Quarter-range download of one entry; caller decodes and deletes the file. */
    private File fetchEntryOgg(String slug, Entry t, RangeSource primary, ByteBudget budget, PlaybackGuard guard,
            long paceBps)
            throws DemuxException, java.io.IOException {
        // One URL per candidate mirror (primary first, capped like the old race).
        // Parts are thread-confined (one connection each, never shared), so every
        // part builds its own source here; the passed primary is not reused.
        final java.util.List<String> urls = new java.util.ArrayList<String>();
        final java.util.List<String> kinds = new java.util.ArrayList<String>();
        urls.add(t.audio);
        kinds.add(hostKind(t.audio));
        for (String m : t.mirrors) {
            if (urls.size() >= MAX_RACE_MIRRORS) break;
            if (m == null || m.isEmpty() || m.equals(t.audio)) continue;
            urls.add(m);
            kinds.add(hostKind(m));
        }
        final long per = partPace(paceBps);
        PartSources factory = new PartSources() {
            @Override public RangeSource make(int urlIndex) {
                return OneAheadAndroid.source(urls.get(urlIndex), guard, budget, per);
            }
        };        return downloadParts(urls, kinds, factory, dir, slug + "-" + t.slug, budget, guard);
    }

    /**
     * One 1-byte probe bounded by the shared pause-aware {@link #CLIP_TOTAL_MS} budget.
     * The blocking read runs on a MIN_PRIORITY daemon worker; the caller waits
     * pause-aware and aborts the live source plus interrupts on cap/cancel.
     * Updates {@code activeBudget[0]} with unpaused ms spent. Returns the size.
     */
    static long probeSizeBounded(final int u, final PartSources factory, final String kind,
            final PlaybackGuard guard, final long[] activeBudget)
            throws DemuxException, java.io.IOException {
        final RangeSource p = factory.make(u);
        tightTimeouts(p);
        final long r0 = System.currentTimeMillis();
        final int[] got = {-2};
        final Throwable[] bad = {null};
        final long[] len = {-1L};
        Thread w = new Thread(new Runnable() {
            @Override public void run() {
                try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                try {
                    int r = p.read(0, new byte[1], 0, 1);
                    synchronized (got) { got[0] = r; len[0] = p.length(); }
                } catch (Throwable b) {
                    synchronized (got) { bad[0] = b; }
                }
            }
        }, "theme-clip-probe");
        w.setDaemon(true);
        w.setPriority(Thread.MIN_PRIORITY);
        w.start();
        long prevMs = System.currentTimeMillis();
        while (w.isAlive()) {
            if (guard.isCancelled()) {
                try { p.abort(); } catch (Throwable ignored) { /* ending */ }
                w.interrupt();
                try { w.join(500L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            }
            if (activeBudget[0] >= CLIP_TOTAL_MS) {
                try { p.abort(); } catch (Throwable ignored) { /* ending */ }
                w.interrupt();
                try { w.join(500L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                clipReqLog(kind, "cap", 0L, System.currentTimeMillis() - r0, p.requests());
                throw new DemuxException(DemuxException.Kind.IO, "cap reached");
            }
            try { Thread.sleep(25L); } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                try { p.abort(); } catch (Throwable ignored) { /* ending */ }
                w.interrupt();
                throw new DemuxException(DemuxException.Kind.CANCELLED, "interrupted");
            }
            long now = System.currentTimeMillis();
            if (!guard.shouldPause()) activeBudget[0] += now - prevMs;
            prevMs = now;
        }
        Throwable b;
        int r;
        long l;
        synchronized (got) { b = bad[0]; r = got[0]; l = len[0]; }
        if (b != null) {
            clipReqLog(kind, statusOf(b), 0L, System.currentTimeMillis() - r0, p.requests());
            if (b instanceof DemuxException) throw (DemuxException) b;
            if (b instanceof java.io.IOException) throw (java.io.IOException) b;
            throw new DemuxException(DemuxException.Kind.IO, b.getClass().getSimpleName());
        }
        if (r <= 0) {
            DemuxException empty = new DemuxException(DemuxException.Kind.IO, "empty clip");
            clipReqLog(kind, statusOf(empty), 0L, System.currentTimeMillis() - r0, p.requests());
            throw empty;
        }
        clipReqLog(kind, "ok", 1L, System.currentTimeMillis() - r0, p.requests());
        return l;
    }

    /**
     * Single-stream fallback bounded by the same shared budget: the blocking
     * {@link #downloadSingle} runs on a MIN_PRIORITY daemon worker with a live
     * abort reference; the caller enforces the remaining active budget plus cancel.
     */
    static File downloadSingleBounded(final RangeSource src, final String kind, final long total,
            final File dir, final String idBase, final ByteBudget budget, final PlaybackGuard guard,
            final long t0, final long[] activeBudget)
            throws DemuxException, java.io.IOException {
        tightTimeouts(src);
        final File[] out = {null};
        final Throwable[] bad = {null};
        Thread w = new Thread(new Runnable() {
            @Override public void run() {
                try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                try {
                    out[0] = downloadSingle(src, kind, total, dir, idBase, budget, guard, t0);
                } catch (Throwable b) {
                    synchronized (bad) { bad[0] = b; }
                }
            }
        }, "theme-clip-single");
        w.setDaemon(true);
        w.setPriority(Thread.MIN_PRIORITY);
        w.start();
        long prevMs = System.currentTimeMillis();
        while (w.isAlive()) {
            if (guard.isCancelled()) {
                try { src.abort(); } catch (Throwable ignored) { /* ending */ }
                w.interrupt();
                try { w.join(500L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            }
            if (activeBudget[0] >= CLIP_TOTAL_MS) {
                try { src.abort(); } catch (Throwable ignored) { /* ending */ }
                w.interrupt();
                try { w.join(500L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                throw new DemuxException(DemuxException.Kind.IO, "cap reached");
            }
            try { Thread.sleep(25L); } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                try { src.abort(); } catch (Throwable ignored) { /* ending */ }
                w.interrupt();
                throw new DemuxException(DemuxException.Kind.CANCELLED, "interrupted");
            }
            long now = System.currentTimeMillis();
            if (!guard.shouldPause()) activeBudget[0] += now - prevMs;
            prevMs = now;
        }
        Throwable b;
        synchronized (bad) { b = bad[0]; }
        if (b != null) {
            if (b instanceof DemuxException) throw (DemuxException) b;
            if (b instanceof java.io.IOException) throw (java.io.IOException) b;
            throw new DemuxException(DemuxException.Kind.IO, b.getClass().getSimpleName());
        }
        return out[0];
    }

    /**
     * One clip as {@link #CLIP_PARTS} parallel byte-range parts. A 1-byte probe at 0
     * learns the size from the first 206 {@code Content-Range} and fails over to the
     * next mirror; each part then streams its quarter on its own connection into one
     * pre-sized temp, renamed atomically on success. A failed part retries once on
     * the next mirror; a part still missing at {@link #CLIP_TOTAL_MS} fails the clip
     * cleanly. NO_RANGE_SUPPORT on any part means the server ignores Range: drop the
     * parts and fall back to one single stream. Kinds only, never URLs or hosts.
     */
    static File downloadParts(final java.util.List<String> urls, final java.util.List<String> kinds,
            final PartSources factory, final File dir, final String idBase,
            final ByteBudget budget, final PlaybackGuard guard)
            throws DemuxException, java.io.IOException {
        final long t0 = System.currentTimeMillis();
        final long[] activeBudget = {0L};
        int probeUrl = -1;
        Throwable probeErr = null;
        long total = -1;
        for (int u = 0; u < urls.size(); u++) {
            if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            if (activeBudget[0] >= CLIP_TOTAL_MS) {
                probeErr = new DemuxException(DemuxException.Kind.IO, "cap reached");
                break;
            }
            try {
                total = probeSizeBounded(u, factory, kinds.get(u), guard, activeBudget);
                probeUrl = u;
                break;
            } catch (DemuxException bad) {
                if (bad.kind == DemuxException.Kind.CANCELLED) throw bad;
                if (activeBudget[0] >= CLIP_TOTAL_MS
                        || (bad.kind == DemuxException.Kind.IO && "cap reached".equals(bad.getMessage()))) {
                    probeErr = bad;
                    break;
                }
                probeErr = bad;
            } catch (java.io.IOException bad) {
                probeErr = bad;
            }
        }
        if (probeUrl < 0) {
            if (probeErr == null) probeErr = new DemuxException(DemuxException.Kind.IO, "cap reached");
            clipPartsLog(0, 0L, System.currentTimeMillis() - t0, "fail", statusOf(probeErr));
            if (probeErr instanceof DemuxException) throw (DemuxException) probeErr;
            if (probeErr instanceof java.io.IOException) throw (java.io.IOException) probeErr;
            throw new DemuxException(DemuxException.Kind.IO, "clip fetch failed");
        }
        if (total <= 0) {
            // Size unknown: cannot quarter; whole-file single stream starting at probeUrl.
            Throwable singleErr = null;
            int steps = Math.min(2, urls.size());
            for (int step = 0; step < steps; step++) {
                int u = (probeUrl + step) % urls.size();
                if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                if (activeBudget[0] >= CLIP_TOTAL_MS) {
                    singleErr = new DemuxException(DemuxException.Kind.IO, "cap reached");
                    break;
                }
                try {
                    return downloadSingleBounded(factory.make(u), kinds.get(u), -1L,
                            dir, idBase, budget, guard, t0, activeBudget);
                } catch (DemuxException bad) {
                    if (bad.kind == DemuxException.Kind.CANCELLED) throw bad;
                    if (activeBudget[0] >= CLIP_TOTAL_MS) { singleErr = bad; break; }
                    singleErr = bad;
                } catch (java.io.IOException bad) {
                    singleErr = bad;
                }
            }
            clipPartsLog(1, 0L, System.currentTimeMillis() - t0, "fail", statusOf(singleErr));
            if (singleErr instanceof DemuxException) throw (DemuxException) singleErr;
            if (singleErr instanceof java.io.IOException) throw (java.io.IOException) singleErr;
            throw new DemuxException(DemuxException.Kind.IO, "clip fetch failed");
        }
        if (total > SONG_CAP) throw new DemuxException(DemuxException.Kind.MALFORMED, "song too large");
        // Try each candidate URL as a complete self-consistent file, starting at probeUrl:
        // parts only ever read from one URL (never mix ranges across URLs).
        Throwable lastErr = null;
        int partSteps = Math.min(2, urls.size());
        for (int step = 0; step < partSteps; step++) {
        final int fixedU = (probeUrl + step) % urls.size();
        long sizeU;
        if (step == 0) {
            sizeU = total;
        } else {
            if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            if (activeBudget[0] >= CLIP_TOTAL_MS) {
                lastErr = new DemuxException(DemuxException.Kind.IO, "cap reached");
                break;
            }
            try {
                sizeU = probeSizeBounded(fixedU, factory, kinds.get(fixedU), guard, activeBudget);
            } catch (DemuxException bad) {
                if (bad.kind == DemuxException.Kind.CANCELLED) throw bad;
                if (activeBudget[0] >= CLIP_TOTAL_MS) { lastErr = bad; break; }
                lastErr = bad;
                continue;
            } catch (java.io.IOException bad) {
                lastErr = bad;
                continue;
            }
            if (sizeU <= 0) {
                try {
                    return downloadSingleBounded(factory.make(fixedU), kinds.get(fixedU), -1L,
                            dir, idBase, budget, guard, t0, activeBudget);
                } catch (DemuxException bad) {
                    if (bad.kind == DemuxException.Kind.CANCELLED) throw bad;
                    if (activeBudget[0] >= CLIP_TOTAL_MS) { lastErr = bad; break; }
                    lastErr = bad;
                    continue;
                } catch (java.io.IOException bad) {
                    lastErr = bad;
                    continue;
                }
            }
            if (sizeU > SONG_CAP) {
                lastErr = new DemuxException(DemuxException.Kind.MALFORMED, "song too large");
                continue;
            }
        }
        final long size = sizeU;
        final long base = size / CLIP_PARTS, rem = size % CLIP_PARTS;
        final File assembling = uniqueTmp(dir, idBase, ".ogg");
        java.io.RandomAccessFile sizeRaf = new java.io.RandomAccessFile(assembling, "rw");
        try { sizeRaf.setLength(size); } finally { try { sizeRaf.close(); } catch (java.io.IOException ignored) { } }
        final int attempts = 2;
        final Thread[] threads = new Thread[CLIP_PARTS];
        final Throwable[] errs = new Throwable[CLIP_PARTS];
        final long[] partBytes = new long[CLIP_PARTS];
        final boolean[] done = new boolean[CLIP_PARTS];
        final RangeSource[] live = new RangeSource[CLIP_PARTS];
        final Object lock = new Object();
        final java.util.concurrent.atomic.AtomicBoolean rangeUnsupported =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        for (int i = 0; i < CLIP_PARTS; i++) {
            final int part = i;
            final long start = part * base + Math.min(part, rem);
            final long len = base + (part < rem ? 1 : 0);
            threads[part] = new Thread(new Runnable() {
                @Override public void run() {
                    try { OneAheadAndroid.lowerPriority(); } catch (Throwable ignored) { /* PC tests */ }
                    long p0 = System.currentTimeMillis();
                    long wrote = 0;
                    for (int a = 0; a < attempts; a++) {
                        final int u = fixedU;
                        RangeSource src = factory.make(u);
                        tightTimeouts(src);
                        synchronized (lock) { live[part] = src; }
                        try {
                            java.io.RandomAccessFile raf = new java.io.RandomAccessFile(assembling, "rw");
                            try {
                                // One request per remainder: each request pays the host's
                                // ~1 s time-to-first-byte, so small chunks would queue
                                // several of them sequentially per part; a part-sized
                                // buffer streams its quarter over one connection. A
                                // dropped connection returns partial bytes and the loop
                                // re-requests just the rest.
                                long off = start, left = len;
                                while (left > 0) {
                                    if (Thread.currentThread().isInterrupted())
                                        throw new DemuxException(DemuxException.Kind.CANCELLED, "interrupted");
                                    byte[] buf = new byte[(int) Math.min(left, SONG_CAP)];
                                    long r0 = System.currentTimeMillis();
                                    int reqsBefore = src.requests();
                                    int n = src.read(off, buf, 0, (int) left);
                                    if (n <= 0) throw new DemuxException(DemuxException.Kind.IO, "short part");
                                    raf.seek(off);
                                    raf.write(buf, 0, n);
                                    off += n;
                                    left -= n;
                                    wrote += n;
                                }
                            } finally {
                                try { raf.close(); } catch (java.io.IOException ignored) { /* ending */ }
                            }
                            synchronized (lock) {
                                done[part] = true;
                                partBytes[part] = wrote;
                                live[part] = null;
                                lock.notifyAll();
                            }
                            clipReqLog(kinds.get(u), "ok", wrote, System.currentTimeMillis() - p0, src.requests());
                            return;
                        } catch (Throwable bad) {
                            clipReqLog(kinds.get(u), statusOf(bad), wrote,
                                    System.currentTimeMillis() - p0, src.requests());
                            if (bad instanceof DemuxException
                                    && ((DemuxException) bad).kind
                                            == DemuxException.Kind.NO_RANGE_SUPPORT)
                                rangeUnsupported.set(true);
                            synchronized (lock) { live[part] = null; }
                            if (a + 1 >= attempts || rangeUnsupported.get()) {
                                synchronized (lock) {
                                    partBytes[part] = wrote;
                                    errs[part] = bad;
                                    lock.notifyAll();
                                }
                                return;
                            }
                        }
                    }
                }
            }, "theme-clip-part");
            threads[part].setDaemon(true);
            threads[part].setPriority(Thread.MIN_PRIORITY);
        }
        for (Thread t : threads) t.start();
        long prevMs = System.currentTimeMillis();
        boolean capped = false, cancelled = false;
        synchronized (lock) {
            while (true) {
                if (guard.isCancelled()) { cancelled = true; break; }
                boolean settled = true;
                for (int i = 0; i < CLIP_PARTS; i++) {
                    if (!done[i] && errs[i] == null) { settled = false; break; }
                }
                if (settled || rangeUnsupported.get()) break;
                if (activeBudget[0] >= CLIP_TOTAL_MS) { capped = true; break; }
                try { lock.wait(25L); } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
                long now = System.currentTimeMillis();
                if (!guard.shouldPause()) activeBudget[0] += now - prevMs;
                prevMs = now;
            }
        }
        boolean allDone = true;
        for (int i = 0; i < CLIP_PARTS; i++) if (!done[i]) { allDone = false; break; }
        if (allDone) {
            for (int i = 0; i < CLIP_PARTS; i++) {
                try { threads[i].join(500L); } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
            long bytes = 0;
            for (int i = 0; i < CLIP_PARTS; i++) bytes += partBytes[i];
            File out = uniqueTmp(dir, idBase, ".ogg");
            moveTemp(assembling, out);
            clipPartsLog(CLIP_PARTS, bytes, System.currentTimeMillis() - t0, "ok", "none");
            return out;
        }
        for (int i = 0; i < CLIP_PARTS; i++) {
            RangeSource s;
            synchronized (lock) { s = live[i]; }
            if (s != null) try { s.abort(); } catch (Throwable ignored) { }
            threads[i].interrupt();
        }
        for (int i = 0; i < CLIP_PARTS; i++) {
            try { threads[i].join(2000L); } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
        try { assembling.delete(); } catch (Throwable ignored) { }
        if (rangeUnsupported.get()) {
            // Same URL ignores Range (200 with the full body): whole-file single
            // stream for this URL within the shared budget (never mix ranges).
            try {
                return downloadSingleBounded(factory.make(fixedU), kinds.get(fixedU), size,
                        dir, idBase, budget, guard, t0, activeBudget);
            } catch (DemuxException bad) {
                if (bad.kind == DemuxException.Kind.CANCELLED) throw bad;
                if (capped || cancelled || guard.isCancelled()
                        || activeBudget[0] >= CLIP_TOTAL_MS) throw bad;
                lastErr = bad;
                continue;
            } catch (java.io.IOException bad) {
                if (capped || cancelled || guard.isCancelled()
                        || activeBudget[0] >= CLIP_TOTAL_MS) {
                    lastErr = bad;
                    break;
                }
                lastErr = bad;
                continue;
            }
        }
        Throwable firstErr = null;
        for (int i = 0; i < CLIP_PARTS; i++) if (errs[i] != null) { firstErr = errs[i]; break; }
        if (capped || cancelled || guard.isCancelled()) {
            // Cap/cancel decides (budget gone): no further failover.
            if (cancelled || guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            throw new DemuxException(DemuxException.Kind.IO, "cap reached");
        }
        if (firstErr != null) {
            if (firstErr instanceof DemuxException
                    && ((DemuxException) firstErr).kind == DemuxException.Kind.CANCELLED) {
                throw (DemuxException) firstErr;
            }
            // This URL failed as a whole: fail over to the next URL (if any).
            lastErr = firstErr;
            continue;
        }
        lastErr = new DemuxException(DemuxException.Kind.IO, "clip fetch failed");
        continue;
        } // end for (int step ...) over candidate URLs as whole files
        if (lastErr == null) {
            lastErr = activeBudget[0] >= CLIP_TOTAL_MS
                    ? new DemuxException(DemuxException.Kind.IO, "cap reached")
                    : new DemuxException(DemuxException.Kind.IO, "clip fetch failed");
        }
        clipPartsLog(CLIP_PARTS, 0L, System.currentTimeMillis() - t0, "fail", statusOf(lastErr));
        if (lastErr instanceof DemuxException) throw (DemuxException) lastErr;
        if (lastErr instanceof java.io.IOException) throw (java.io.IOException) lastErr;
        throw new DemuxException(DemuxException.Kind.IO, "clip fetch failed");
    }

    /**
     * Single-stream fallback for a Range-ignoring server: the whole body goes over
     * one connection in one read (such a server only serves from 0). Unknown size
     * falls back to the chunked download.
     */
    static File downloadSingle(RangeSource src, String kind, long total, File dir, String idBase,
            ByteBudget budget, PlaybackGuard guard, long t0)
            throws DemuxException, java.io.IOException {
        tightTimeouts(src);
        File out = uniqueTmp(dir, idBase, ".ogg");
        if (total <= 0) {
            long[] st = downloadTimed(src, out, budget, kind);
            clipPartsLog(1, st[0], System.currentTimeMillis() - t0, "ok", "none");
            return out;
        }
        if (total > SONG_CAP) throw new DemuxException(DemuxException.Kind.MALFORMED, "song too large");
        byte[] all = new byte[(int) total];
        int got = 0;
        long r0 = System.currentTimeMillis();
        int reqs0 = src.requests();
        while (got < total) {
            if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
            int n = src.read(got, all, got, (int) (total - got));
            if (n <= 0) throw new DemuxException(DemuxException.Kind.IO, "short clip");
            got += n;
        }
        OutputStream o = new FileOutputStream(out);
        try { o.write(all, 0, got); } finally { o.close(); }
        clipReqLog(kind, "ok", got, System.currentTimeMillis() - r0, Math.max(0, src.requests() - reqs0));
        clipPartsLog(1, got, System.currentTimeMillis() - t0, "ok", "none");
        return out;
    }

    /**
     * Ogg/vorbis to 8 kHz mono float through a software decoder and the job's
     * resampler. A software decoder is picked by name so the player's hardware
     * decoders are never contended; the guard stops the loop when the player
     * needs the machine or the job is cancelled, and no progress for 30 s ends
     * the decode instead of hanging the worker thread.
     */
    static float[] decodeOgg8k(File ogg, PlaybackGuard guard) throws Exception {
        // SP-179: the decode may run at the default priority behind SP179_ENABLED (off: the first commit's idea;
        // the TV showed priority was not the cause, and the in-process decode is real processor work).
        int old179 = sp179Raise();
        try {
            return sp179DecodeOgg8k(ogg, guard);
        } finally {
            sp179Restore(old179);
        }
    }

    /** SP-179: the priority raise. OFF (outside review): the in-process decode is 1-2 s of real processor work
     * at the start of playback, so the job's lowest priority stands; kept as a switch for a measurement. */
    static volatile boolean SP179_ENABLED = false;
    /** SP-179: 'no priority was changed'. */
    static final int SP179_NONE = Integer.MIN_VALUE;
    /** SP-179: ms the playback guard paused a clip decode, in all (the clip line shows one decode's share). */
    static final java.util.concurrent.atomic.AtomicLong SP179_PAUSED_MS = new java.util.concurrent.atomic.AtomicLong();
    /** SP-179: the thread priority the last clip decode ran at (the Android nice value; SP179_NONE: unchanged or unknown). */
    static volatile int sp179LastPrio = SP179_NONE;

    /** SP-179 (pure): the priority to decode at: the default one when the caller's is lower (a larger nice value). */
    static int sp179Target(boolean enabled, int current, int dflt) {
        return enabled && current > dflt ? dflt : current;
    }

    /** SP-179: raises the calling thread to the default priority; returns the old one, or SP179_NONE. Never throws. */
    static int sp179Raise() {
        try {
            int tid = android.os.Process.myTid();
            int old = android.os.Process.getThreadPriority(tid);
            int want = sp179Target(SP179_ENABLED, old, android.os.Process.THREAD_PRIORITY_DEFAULT);
            sp179LastPrio = want;
            if (want == old) return SP179_NONE;
            android.os.Process.setThreadPriority(tid, want);
            return old;
        } catch (Throwable notAndroid) {
            sp179LastPrio = SP179_NONE;
            return SP179_NONE;
        }
    }

    /** SP-179: puts the caller's priority back. Never throws. */
    static void sp179Restore(int old) {
        if (old == SP179_NONE) return;
        try { android.os.Process.setThreadPriority(android.os.Process.myTid(), old); } catch (Throwable ignored) { }
    }

    /** SP-179 (third commit): the PLAYING episode's song clip is 2-4 MB and the opening waits for it: it is
     * fetched at this pace (bits per second), not at the job's 4 Mbit/s (8 s on the TV). */
    static final long SP179_CLIP_PACE_BPS = 64_000_000L;
    /** OFF (TV 12-04 + second review): at 64 Mbit/s the download took 8.0 and 3.6 s as before: the source's own
     * speed limits it, so the higher pace only widens the burst at the start of playback. Kept as a switch. */
    static volatile boolean SP179_FAST_FETCH = false;
    /** SP-179 (pure): the pace for the playing episode's clip. */
    static long sp179ClipPace(boolean enabled, long normal) {
        return enabled ? Math.max(normal, SP179_CLIP_PACE_BPS) : normal;
    }
    /** SP-179: of the last in-process clip decode, the ms spent in the 8 kHz downsampler (-1: not measured). */
    static volatile long sp179LastDownMs = -1;

    /** SP-179 (second commit): switch for the in-process decode (false = the codec service, as before). */
    static volatile boolean SP179_INPROC = true;
    /** SP-179: the decoder the last clip decode used: "ffmpeg" (in this process) or "codec" (the codec service). */
    static volatile String sp179LastDecoder = "";

    /** SP-179: the packets of an Ogg file in order (the first logical stream; a packet may span pages). Pure. */
    static final class Sp179Ogg {
        private final InputStream in;
        private final byte[] hdr = new byte[27], lace = new byte[255];
        private final ByteArrayOutputStream pending = new ByteArrayOutputStream(2048);
        private int nsegs, seg, serial;
        private boolean haveSerial, eof, lastPage;
        /** True when the file ended in the middle of a page or packet, or sync was lost: what was read is not the whole clip. */
        boolean bad;

        Sp179Ogg(InputStream in) { this.in = in; }

        /** The next packet (possibly empty), or null at the end; a packet cut off by the end is dropped. */
        byte[] nextPacket() throws java.io.IOException {
            pending.reset();
            while (true) {
                while (seg >= nsegs) {
                    if (lastPage) { if (pending.size() > 0) bad = true; eof = true; return null; } // the end-of-stream page is done
                    if (!page()) { if (pending.size() > 0) bad = true; return null; }
                }
                int len = lace[seg++] & 0xFF;
                if (len > 0) {
                    byte[] b = new byte[len];
                    if (!full(b, len)) { eof = true; bad = true; return null; }
                    pending.write(b, 0, len);
                }
                if (len < 255) return pending.toByteArray();
            }
        }

        private boolean page() throws java.io.IOException {
            while (true) {
                if (eof) return false;
                int got = some(hdr, 27);
                if (got == 0) { eof = true; return false; } // a clean end
                if (got < 27 || hdr[0] != 'O' || hdr[1] != 'g' || hdr[2] != 'g' || hdr[3] != 'S') { eof = true; bad = true; return false; }
                int n = hdr[26] & 0xFF;
                if (n > 0 && !full(lace, n)) { eof = true; bad = true; return false; }
                int s = (hdr[14] & 0xFF) | (hdr[15] & 0xFF) << 8 | (hdr[16] & 0xFF) << 16 | (hdr[17] & 0xFF) << 24;
                if (!haveSerial) { serial = s; haveSerial = true; }
                if (s == serial) { nsegs = n; seg = 0; lastPage = (hdr[5] & 4) != 0; return true; }
                long skip = 0; // a page of another logical stream: not ours
                for (int i = 0; i < n; i++) skip += lace[i] & 0xFF;
                byte[] junk = new byte[(int) Math.min(skip, 65536L)];
                while (skip > 0) {
                    int want = (int) Math.min(skip, junk.length);
                    if (!full(junk, want)) { eof = true; bad = true; return false; }
                    skip -= want;
                }
            }
        }

        private boolean full(byte[] b, int n) throws java.io.IOException { return some(b, n) == n; }

        /** Reads up to n bytes; fewer only at the end of the file. */
        private int some(byte[] b, int n) throws java.io.IOException {
            int at = 0;
            while (at < n) {
                int r = in.read(b, at, n - at);
                if (r < 0) break;
                at += r;
            }
            return at;
        }
    }

    /** SP-179 (pure): {channels, pre-skip in 48 kHz samples} of an OpusHead packet, or null when it is none. */
    static int[] sp179OpusHead(byte[] p) {
        if (p == null || p.length < 19 || p[0] != 'O' || p[1] != 'p' || p[2] != 'u' || p[3] != 's'
                || p[4] != 'H' || p[5] != 'e' || p[6] != 'a' || p[7] != 'd') return null;
        int ch = p[9] & 0xFF;
        if (ch < 1 || ch > 8) return null;
        return new int[]{ch, (p[10] & 0xFF) | (p[11] & 0xFF) << 8};
    }

    /** SP-179 (pure): the play time of one Opus packet in microseconds, from its first byte(s); 0 when it cannot be told. */
    static long sp179OpusPacketUs(byte[] p) {
        if (p == null || p.length < 1) return 0L;
        int toc = p[0] & 0xFF, config = toc >> 3, code = toc & 3;
        long frameUs;
        if (config < 12) frameUs = new long[]{10_000L, 20_000L, 40_000L, 60_000L}[config & 3];
        else if (config < 16) frameUs = (config & 1) == 0 ? 10_000L : 20_000L;
        else frameUs = new long[]{2_500L, 5_000L, 10_000L, 20_000L}[config & 3];
        int frames = code == 0 ? 1 : code < 3 ? 2 : p.length >= 2 ? p[1] & 0x3F : 0;
        return frameUs * frames;
    }

    /** SP-128 test seam: overrides the in-process FFmpeg factory on pure-JVM tests (null in production). */
    static volatile AudioDecoder.Factory sp128InProcFactoryForTest;

    /** SP-128: rejects MediaCodec inside SoftwareDecoders so in-process stays strictly in-process and falls back cleanly on null. */
    private static final AudioDecoder.Factory SP128_NO_MEDIACODEC = new AudioDecoder.Factory() {
        @Override public boolean canDecode(String mime) { return false; }
        @Override public boolean isSoftware(String mime) { return false; }
        @Override public AudioDecoder create(app.tikkamasalla.stremio.oneahead.demux.TrackInfo track,
                AudioDecoder.Output output) throws DemuxException {
            throw new DemuxException(DemuxException.Kind.DECODER_MISSING, "in-process only");
        }
    };

    private static AudioDecoder.Factory sp128InProcFactory() {
        AudioDecoder.Factory seam = sp128InProcFactoryForTest;
        if (seam != null) return seam;
        return new app.tikkamasalla.stremio.oneahead.demux.SoftwareDecoders(
                SP128_NO_MEDIACODEC,
                new app.tikkamasalla.stremio.oneahead.demux.AppFfmpegDecoder.Factory(m -> { }));
    }

    /** SP-128 (pure): {channels, sampleRate} of a Vorbis identification header packet, or null. */
    static int[] sp128VorbisHead(byte[] p) {
        if (p == null || p.length < 30 || p[0] != 1
                || p[1] != 'v' || p[2] != 'o' || p[3] != 'r' || p[4] != 'b' || p[5] != 'i' || p[6] != 's') {
            return null;
        }
        int ver = (p[7] & 0xFF) | ((p[8] & 0xFF) << 8) | ((p[9] & 0xFF) << 16) | ((p[10] & 0xFF) << 24);
        if (ver != 0) return null;
        int ch = p[11] & 0xFF;
        int rate = (p[12] & 0xFF) | ((p[13] & 0xFF) << 8) | ((p[14] & 0xFF) << 16) | ((p[15] & 0xFF) << 24);
        if (ch < 1 || ch > 8 || rate < 8000 || rate > 192000) return null;
        return new int[]{ch, rate};
    }

    private static boolean sp128VorbisMagic(byte[] p, int type) {
        return p != null && p.length >= 7 && (p[0] & 0xFF) == type
                && p[1] == 'v' && p[2] == 'o' && p[3] == 'r' && p[4] == 'b' && p[5] == 'i' && p[6] == 's';
    }

    /**
     * SP-128 (pure): packs Vorbis identification, comment, and setup packets into the Xiph-laced
     * CodecPrivate expected by {@link app.tikkamasalla.stremio.oneahead.demux.CodecConfig#csd}.
     * Replaces the comment body with a minimal 7-byte header so embedded album art never bloats
     * CodecPrivate (AppFfmpegDecoder drops the comment slot when building FFmpeg extradata).
     */
    static byte[] sp128VorbisCodecPrivate(byte[] id, byte[] comment, byte[] setup) {
        if (id == null || id.length < 30 || id.length > 0xFFFF || !sp128VorbisMagic(id, 1)) return null;
        if (!sp128VorbisMagic(comment, 3)) return null;
        if (setup == null || setup.length < 7 || setup.length > 0xFFFF || !sp128VorbisMagic(setup, 5)) return null;
        byte[] minComment = new byte[]{3, 'v', 'o', 'r', 'b', 'i', 's'};
        ByteArrayOutputStream o = new ByteArrayOutputStream(id.length + setup.length + 32);
        o.write(2);
        int rem = id.length;
        while (rem >= 255) { o.write(255); rem -= 255; }
        o.write(rem);
        o.write(minComment.length);
        o.write(id, 0, id.length);
        o.write(minComment, 0, minComment.length);
        o.write(setup, 0, setup.length);
        return o.toByteArray();
    }

    /**
     * SP-128: fast 8 kHz mono float downsampler for theme song decodes. For 48 kHz 16-bit PCM
     * (100% of Opus and most Vorbis/AAC), applies a 64-tap symmetric Kaiser low-pass FIR (6:1
     * exact decimation, 32 symmetric MACs/sample vs 192 in MonoDownsampler: flat 0-2000 Hz,
     * >70 dB stopband >= 5.4 kHz, zero short[] round-trip). Any other sample rate or encoding
     * delegates cleanly to {@link MonoDownsampler}.
     */
    static final class Sp128Down8k implements AudioDecoder.Output {
        private static final int TAPS = 64, HALF = TAPS / 2, DEC = 6, CHUNK = 4096;
        private static final float[] H = kaiserLowPass(TAPS, 3700.0 / 48000.0, 7.0);

        private final List<float[]> chunks = new ArrayList<>();
        private int total;
        long downNs;
        private int mode; // 0 = unset, 1 = fast 48->8k 6:1, 2 = MonoDownsampler fallback
        private MonoDownsampler fallback;
        private long decodedFrames;
        private short[] shorts = new short[CHUNK * 2];
        private final float[] buf = new float[TAPS + CHUNK];
        private int bufLen;
        private float[] outChunk = new float[4096];
        private int outPos;

        private static double besselI0(double x) {
            double sum = 1.0, term = 1.0, y = x * x * 0.25;
            for (int k = 1; k <= 25; k++) {
                term *= y / (k * k);
                sum += term;
                if (term < 1e-12 * sum) break;
            }
            return sum;
        }

        private static float[] kaiserLowPass(int taps, double fc, double beta) {
            double[] d = new double[taps];
            double mid = (taps - 1) * 0.5;
            double invI0 = 1.0 / besselI0(beta);
            double sum = 0.0;
            for (int i = 0; i < taps; i++) {
                double n = i - mid;
                double sinc = Math.abs(n) < 1e-9 ? 2.0 * fc : Math.sin(2.0 * Math.PI * fc * n) / (Math.PI * n);
                double u = (i - mid) / mid;
                double w = besselI0(beta * Math.sqrt(Math.max(0.0, 1.0 - u * u))) * invI0;
                d[i] = sinc * w;
                sum += d[i];
            }
            float[] f = new float[taps];
            for (int i = 0; i < taps; i++) f[i] = (float) (d[i] / sum);
            return f;
        }

        @Override
        public void onDecoded(ByteBuffer pcm, int encoding, int channels, int sampleRate, long ptsUs)
                throws DemuxException {
            long t0 = System.nanoTime();
            try {
                if (sampleRate <= 0 || channels <= 0) {
                    throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "bad format " + sampleRate + "/" + channels);
                }
                if (mode == 0) {
                    if (sampleRate == 48000 && encoding == AudioDecoder.PCM_16BIT) {
                        mode = 1;
                        bufLen = HALF - 1; // 31 leading zeros: y[m] centered at input sample 6*m + 0.5
                        Arrays.fill(buf, 0, bufLen, 0f);
                    } else {
                        mode = 2;
                        fallback = new MonoDownsampler(OneAheadThemeMatcher.SR, (mono, count, sr, p) -> {
                            float[] x = new float[count];
                            for (int i = 0; i < count; i++) x[i] = mono[i] / 32768f;
                            chunks.add(x);
                            total += count;
                        }, null);
                    }
                }
                if (mode == 1) {
                    if (sampleRate != 48000 || encoding != AudioDecoder.PCM_16BIT) {
                        throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "format switch");
                    }
                    feedFast6(pcm, channels);
                } else {
                    int width = encoding == AudioDecoder.PCM_16BIT ? 2 : encoding == 21 ? 3 : 4;
                    int frames = (pcm.limit() - pcm.position()) / Math.max(width * channels, 1);
                    if (frames > 0) {
                        long synthPts = decodedFrames * 1_000_000L / sampleRate;
                        fallback.onDecoded(pcm, encoding, channels, sampleRate, synthPts);
                        decodedFrames += frames;
                    }
                }
            } finally {
                downNs += System.nanoTime() - t0;
            }
        }

        private void feedFast6(ByteBuffer pcm, int channels) {
            int avail = (pcm.limit() - pcm.position()) / (2 * channels);
            if (avail <= 0) return;
            ByteBuffer view = pcm.duplicate().order(pcm.order());
            int bytePos = view.position();
            final float scale = 1f / 32768f;
            for (int done = 0; done < avail; ) {
                int take = Math.min(avail - done, CHUNK);
                int samples = take * channels;
                if (shorts.length < samples) shorts = new short[samples];
                view.limit(bytePos + (done + take) * channels * 2);
                view.position(bytePos + done * channels * 2);
                view.asShortBuffer().get(shorts, 0, samples);
                int dst = bufLen;
                if (channels == 1) {
                    for (int i = 0; i < take; i++) buf[dst + i] = shorts[i] * scale;
                } else if (channels == 2) {
                    float halfScale = 0.5f * scale;
                    for (int i = 0; i < take; i++) buf[dst + i] = (shorts[2 * i] + shorts[2 * i + 1]) * halfScale;
                } else if (channels >= 6) {
                    for (int i = 0; i < take; i++) {
                        int o = i * channels;
                        float front = shorts[o] + shorts[o + 1];
                        float rear = shorts[o + 4] + shorts[o + 5];
                        buf[dst + i] = (0.3f * front + 0.3f * shorts[o + 2] + 0.05f * rear) * scale;
                    }
                } else {
                    float invCh = scale / channels;
                    for (int i = 0; i < take; i++) {
                        int o = i * channels;
                        float sum = 0f;
                        for (int c = 0; c < channels; c++) sum += shorts[o + c];
                        buf[dst + i] = sum * invCh;
                    }
                }
                bufLen += take;
                decimate6();
                done += take;
            }
        }

        private void decimate6() {
            float[] x = buf, h = H;
            int len = bufLen, p = 0;
            for (; p + TAPS <= len; p += DEC) {
                float a0 = 0f, a1 = 0f, a2 = 0f, a3 = 0f;
                for (int k = 0; k < HALF; k += 4) {
                    a0 += h[k] * (x[p + k] + x[p + TAPS - 1 - k]);
                    a1 += h[k + 1] * (x[p + k + 1] + x[p + TAPS - 2 - k]);
                    a2 += h[k + 2] * (x[p + k + 2] + x[p + TAPS - 3 - k]);
                    a3 += h[k + 3] * (x[p + k + 3] + x[p + TAPS - 4 - k]);
                }
                if (outPos == outChunk.length) {
                    chunks.add(outChunk);
                    total += outPos;
                    outChunk = new float[4096];
                    outPos = 0;
                }
                outChunk[outPos++] = (a0 + a1) + (a2 + a3);
            }
            bufLen = len - p;
            if (p > 0 && bufLen > 0) System.arraycopy(x, p, x, 0, bufLen);
        }

        float[] finish() throws DemuxException {
            long t0 = System.nanoTime();
            try {
                if (mode == 1) {
                    Arrays.fill(buf, bufLen, bufLen + HALF, 0f);
                    bufLen += HALF;
                    decimate6();
                    if (outPos > 0) {
                        chunks.add(Arrays.copyOf(outChunk, outPos));
                        total += outPos;
                        outPos = 0;
                    }
                } else if (mode == 2 && fallback != null) {
                    fallback.flushBlock();
                }
            } finally {
                downNs += System.nanoTime() - t0;
            }
            float[] out = new float[total];
            int at = 0;
            for (float[] c : chunks) { System.arraycopy(c, 0, out, at, c.length); at += c.length; }
            return out;
        }
    }

    /** SP-128: local-file RangeSource for demuxing downloaded MP4/M4A/MKV/WebM theme songs in-process. */
    private static final class Sp128FileSource implements RangeSource {
        private final java.io.RandomAccessFile raf;
        private final long len;
        private long fetched;
        private int reqs;

        Sp128FileSource(File f) throws java.io.IOException {
            this.raf = new java.io.RandomAccessFile(f, "r");
            this.len = raf.length();
        }

        @Override
        public int read(long pos, byte[] dst, int off, int want) throws DemuxException {
            if (pos < 0 || pos >= len || want <= 0) return 0;
            try {
                raf.seek(pos);
                int n = raf.read(dst, off, (int) Math.min(want, len - pos));
                if (n > 0) { fetched += n; reqs++; return n; }
                return 0;
            } catch (java.io.IOException e) {
                throw new DemuxException(DemuxException.Kind.IO, e.getMessage());
            }
        }

        @Override public long length() { return len; }
        @Override public long bytesFetched() { return fetched; }
        @Override public int requests() { return reqs; }

        void close() {
            try { raf.close(); } catch (java.io.IOException ignored) { }
        }
    }

    private static void sp128GuardStep(PlaybackGuard guard) throws DemuxException {
        if (guard == null) return;
        if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
        while (guard.shouldPause() && !guard.isCancelled()) {
            SP179_PAUSED_MS.addAndGet(250L);
            try { Thread.sleep(250); } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new DemuxException(DemuxException.Kind.CANCELLED, "interrupted");
            }
        }
        if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
    }

    /**
     * SP-179 / SP-128: decodes a downloaded theme song in THIS process with the app's own FFmpeg
     * (guarded by {@link app.tikkamasalla.stremio.oneahead.demux.SoftwareDecoders} SP-110 crash
     * guard), avoiding Android's codec-service IPC overhead (21-36 s on TV).
     * Supports Ogg Opus, Ogg Vorbis (SP-282), and MKV/WebM or MP4/M4A containers (Vorbis, Opus,
     * AAC, FLAC, MP3). Returns null when the file format is unsupported, FFmpeg is unavailable or
     * disabled by the crash guard, or anything fails: the caller then falls back cleanly to the
     * existing MediaExtractor + MediaCodec path. A cancelled job throws DemuxException.CANCELLED.
     */
    static float[] sp179InProcess(File ogg, PlaybackGuard guard) throws DemuxException {
        if (!SP179_INPROC || ogg == null || !ogg.isFile()) return null;
        byte[] magic = new byte[12];
        try (InputStream probe = new FileInputStream(ogg)) {
            int got = 0;
            while (got < magic.length) {
                int r = probe.read(magic, got, magic.length - got);
                if (r < 0) break;
                got += r;
            }
            if (got < 12) return null;
        } catch (Throwable bad) {
            return null;
        }
        boolean isOgg = magic[0] == 'O' && magic[1] == 'g' && magic[2] == 'g' && magic[3] == 'S';
        boolean isMkv = magic[0] == 0x1A && magic[1] == 0x45 && (magic[2] & 0xFF) == 0xDF && (magic[3] & 0xFF) == 0xA3;
        boolean isMp4 = magic[4] == 'f' && magic[5] == 't' && magic[6] == 'y' && magic[7] == 'p';
        if (!isOgg && !isMkv && !isMp4) return null;

        AudioDecoder.Factory factory = sp128InProcFactory();
        Sp128Down8k down = new Sp128Down8k();
        int skip8k;
        try {
            if (isOgg) {
                skip8k = sp128DecodeOgg(ogg, guard, factory, down);
            } else {
                skip8k = sp128DecodeContainer(ogg, guard, factory, down);
            }
            if (skip8k < 0) return null;
            float[] out = down.finish();
            if (out.length == 0 || skip8k >= out.length) return null;
            sp179LastDecoder = "ffmpeg";
            sp179LastDownMs = down.downNs / 1_000_000L;
            return skip8k > 0 ? Arrays.copyOfRange(out, skip8k, out.length) : out;
        } catch (DemuxException e) {
            if (e.kind == DemuxException.Kind.CANCELLED) throw e;
            return null;
        } catch (Throwable notHere) {
            return null; // no Android, no app decoder, a broken file: the codec service path decides
        }
    }

    /** Returns >= 0 pre-skip samples at 8 kHz on success, or -1 to fall back to MediaCodec. */
    private static int sp128DecodeOgg(File ogg, PlaybackGuard guard, AudioDecoder.Factory f, Sp128Down8k down)
            throws Exception {
        AudioDecoder dec = null;
        try (InputStream in = new BufferedInputStream(new FileInputStream(ogg), 1 << 16)) {
            Sp179Ogg r = new Sp179Ogg(in);
            byte[] head = r.nextPacket();
            if (head == null) return -1;
            app.tikkamasalla.stremio.oneahead.demux.TrackInfo ti = new app.tikkamasalla.stremio.oneahead.demux.TrackInfo();
            ti.number = 1;
            boolean isOpus = false;
            int skip8k = 0;
            int[] opus = sp179OpusHead(head);
            if (opus != null) {
                if (r.nextPacket() == null) return -1; // OpusTags comment packet
                if (!f.canDecode("audio/opus")) return -1;
                ti.codecId = "A_OPUS";
                ti.mime = "audio/opus";
                ti.codecPrivate = head;
                ti.channels = opus[0];
                ti.sampleRate = 48000;
                isOpus = true;
                skip8k = (int) ((long) opus[1] * OneAheadThemeMatcher.SR / 48000L);
            } else {
                int[] vorbis = sp128VorbisHead(head);
                if (vorbis == null) return -1;
                byte[] comment = r.nextPacket();
                byte[] setup = r.nextPacket();
                byte[] xiph = sp128VorbisCodecPrivate(head, comment, setup);
                if (xiph == null || !f.canDecode("audio/vorbis")) return -1;
                ti.codecId = "A_VORBIS";
                ti.mime = "audio/vorbis";
                ti.codecPrivate = xiph;
                ti.channels = vorbis[0];
                ti.sampleRate = vorbis[1];
            }
            dec = f.create(ti, down);
            long pts = 0L;
            int n = 0;
            byte[] p;
            while ((p = r.nextPacket()) != null) {
                if ((n++ & 31) == 0) sp128GuardStep(guard);
                if (p.length == 0) continue;
                dec.queue(p, 0, p.length, pts);
                if (isOpus) pts += sp179OpusPacketUs(p);
            }
            dec.drainToEnd();
            return r.bad ? -1 : skip8k;
        } finally {
            if (dec != null) {
                try { dec.release(); } catch (Throwable ignored) { }
            }
        }
    }

    /** Demuxes a downloaded MKV/WebM or MP4/M4A file and decodes its audio in-process. Returns >= 0 skip8k or -1. */
    private static int sp128DecodeContainer(File file, PlaybackGuard guard, AudioDecoder.Factory f, Sp128Down8k down)
            throws Exception {
        Sp128FileSource src = new Sp128FileSource(file);
        AudioDecoder dec = null;
        try {
            app.tikkamasalla.stremio.oneahead.demux.Demuxer demux =
                    app.tikkamasalla.stremio.oneahead.demux.Demuxers.open(src, m -> { });
            app.tikkamasalla.stremio.oneahead.demux.TrackInfo chosen = null;
            for (app.tikkamasalla.stremio.oneahead.demux.TrackInfo t : demux.tracks()) {
                if (t != null && t.mime != null && f.canDecode(t.mime)) { chosen = t; break; }
            }
            if (chosen == null) return -1;
            demux.select(chosen);
            final AudioDecoder active = f.create(chosen, down);
            dec = active;
            final int[] n = {0};
            app.tikkamasalla.stremio.oneahead.demux.Demuxer.ReadStats st =
                    demux.read(0L, Long.MAX_VALUE / 2, (data, off, len, ptsUs) -> {
                        if ((n[0]++ & 31) == 0) sp128GuardStep(guard);
                        if (len > 0) active.queue(data, off, len, ptsUs);
                    });
            active.drainToEnd();
            if (st.truncated || st.frames == 0) return -1;
            if ("audio/opus".equals(chosen.mime)) {
                int[] opus = sp179OpusHead(chosen.codecPrivate);
                if (opus != null) return (int) ((long) opus[1] * OneAheadThemeMatcher.SR / 48000L);
                if (chosen.codecDelayNs > 0) return (int) (chosen.codecDelayNs * OneAheadThemeMatcher.SR / 1_000_000_000L);
            }
            return 0;
        } finally {
            if (dec != null) {
                try { dec.release(); } catch (Throwable ignored) { }
            }
            src.close();
        }
    }

    private static float[] sp179DecodeOgg8k(File ogg, PlaybackGuard guard) throws Exception {
        float[] inProc179 = sp179InProcess(ogg, guard); // Ogg Opus: in this process, no round trip per packet
        if (inProc179 != null) return inProc179;
        sp179LastDecoder = "codec";
        final List<float[]> chunks = new ArrayList<>();
        final int[] total = {0};
        PcmSink sink = new PcmSink() {
            @Override
            public void onPcm(short[] mono, int count, int sampleRate, long ptsUs) {
                float[] f = new float[count];
                for (int i = 0; i < count; i++) f[i] = mono[i] / 32768f;
                chunks.add(f);
                total[0] += count;
            }
        };
        MonoDownsampler down = new MonoDownsampler(OneAheadThemeMatcher.SR, sink, null);
        MediaExtractor ex = new MediaExtractor();
        try {
            ex.setDataSource(ogg.getAbsolutePath());
            int track = -1;
            String mime = null;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                String m = ex.getTrackFormat(i).getString(MediaFormat.KEY_MIME);
                if (m != null && m.startsWith("audio/")) { track = i; mime = m; break; }
            }
            if (track < 0) throw new DemuxException(DemuxException.Kind.NO_TRACK, "no audio track");
            ex.selectTrack(track);
            MediaFormat fmt = ex.getTrackFormat(track);
            MediaCodec codec = MediaCodec.createByCodecName(softwareCodec(mime));
            try {
                codec.configure(fmt, null, null, 0);
                codec.start();
                MediaFormat outFmt = fmt;
                MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
                boolean inEos = false, outEos = false;
                long decodedFrames = 0;
                long lastProgress = System.currentTimeMillis();
                while (!outEos) {
                    if (guard.isCancelled()) throw new DemuxException(DemuxException.Kind.CANCELLED, "cancelled");
                    while (guard.shouldPause() && !guard.isCancelled()) {
                        lastProgress = System.currentTimeMillis();
                        SP179_PAUSED_MS.addAndGet(250L); // SP-179: counted, to tell a paused decode from a slow one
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
                        ByteBuffer buf = codec.getInputBuffer(in);
                        int n = ex.readSampleData(buf, 0);
                        if (n < 0) {
                            codec.queueInputBuffer(in, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inEos = true;
                        } else {
                            codec.queueInputBuffer(in, 0, n, ex.getSampleTime(), 0);
                            ex.advance();
                        }
                    }
                    while (!outEos) {
                        int o = codec.dequeueOutputBuffer(info, progressed ? 0 : 2000);
                        if (o == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                            progressed = true;
                            outFmt = codec.getOutputFormat();
                        } else if (o >= 0) {
                            progressed = true;
                            ByteBuffer buf = codec.getOutputBuffer(o);
                            if (buf != null && info.size > 0) {
                                buf.position(info.offset);
                                buf.limit(info.offset + info.size);
                                buf.order(ByteOrder.nativeOrder());
                                int enc = outFmt.containsKey(MediaFormat.KEY_PCM_ENCODING)
                                        ? outFmt.getInteger(MediaFormat.KEY_PCM_ENCODING)
                                        : android.media.AudioFormat.ENCODING_PCM_16BIT;
                                if (enc != android.media.AudioFormat.ENCODING_PCM_16BIT
                                        && enc != android.media.AudioFormat.ENCODING_PCM_FLOAT)
                                    throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "encoding " + enc);
                                int ch = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                                int rate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                                int width = enc == android.media.AudioFormat.ENCODING_PCM_FLOAT ? 4 : 2;
                                long ptsUs = decodedFrames * 1_000_000L / Math.max(rate, 1);
                                down.onDecoded(buf, enc == android.media.AudioFormat.ENCODING_PCM_FLOAT
                                        ? AudioDecoder.PCM_FLOAT : AudioDecoder.PCM_16BIT, ch, rate, ptsUs);
                                decodedFrames += info.size / Math.max(width * ch, 1);
                            }
                            codec.releaseOutputBuffer(o, false);
                            if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outEos = true;
                        } else {
                            break;
                        }
                    }
                    long now = System.currentTimeMillis();
                    if (progressed) lastProgress = now;
                    else if (now - lastProgress > 30000)
                        throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "decoder timeout");
                }
                down.flushBlock();
            } finally {
                try { codec.stop(); } catch (RuntimeException ignored) { /* ending anyway */ }
                codec.release();
            }
        } finally {
            ex.release();
        }
        float[] out = new float[total[0]];
        int at = 0;
        for (float[] c : chunks) { System.arraycopy(c, 0, out, at, c.length); at += c.length; }
        if (at == 0) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "no samples");
        return out;
    }

    /** A software decoder for the mime, never a hardware one the player may use. */
    private static String softwareCodec(String mime) throws DemuxException {
        try {
            android.media.MediaCodecList list =
                    new android.media.MediaCodecList(android.media.MediaCodecList.REGULAR_CODECS);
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

    /** Leading/trailing silence cut, the same -50 dB rule as the Python cache. */
    static int[] trimSilence(float[] x) {
        double thr = Math.pow(10.0, SILENCE_DB / 20.0);
        int a = 0, b = x.length;
        while (a < b && Math.abs(x[a]) <= thr) a++;
        while (b > a && Math.abs(x[b - 1]) <= thr) b--;
        if (a >= b) { a = 0; b = x.length; }
        return new int[]{a, b};
    }

    private Core readCore(File f32, File meta) {
        try {
            JSONObject m = new JSONObject(new String(readAll(meta), "UTF-8"));
            int coreLen = m.optInt("core", -1), lead = m.optInt("lead", -1), trail = m.optInt("trail", -1);
            byte[] raw = readAll(f32);
            if (coreLen <= 0 || lead < 0 || trail < 0 || raw.length != coreLen * 4) return null;
            float[] pcm = new float[coreLen];
            ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer().get(pcm);
            return new Core(pcm, lead, trail);
        } catch (Exception bad) {
            return null;
        }
    }

    private static void writeF32(File f, float[] pcm) throws java.io.IOException {
        ByteBuffer b = ByteBuffer.allocate(pcm.length * 4).order(ByteOrder.LITTLE_ENDIAN);
        b.asFloatBuffer().put(pcm);
        writeAll(f, b.array());
    }

    /** Oldest song files fall out first when the cache passes its cap. */
    synchronized void evict() {
        File[] fs = dir.listFiles((d, n) -> n.endsWith(".f32") || n.endsWith(".tfp"));
        if (fs == null) return;
        long total = 0;
        for (File f : fs) total += f.length();
        Arrays.sort(fs, Comparator.comparingLong(File::lastModified));
        for (File f : fs) {
            if (total <= CACHE_CAP) break;
            long len = f.length();
            boolean isF32 = f.getName().endsWith(".f32");
            if (f.delete()) total -= len;
            if (isF32) {
                String base = f.getName().substring(0, f.getName().length() - 4);
                new File(dir, base + ".json").delete();
            }
        }
    }

    private static void touch(File f) { f.setLastModified(System.currentTimeMillis()); }

    // ---- small HTTP ------------------------------------------------------------

    /** Polite pacing per API host (1.2 s between calls to the same host, no cross-host sleep). */
    private static void pace(String url) throws java.io.IOException {
        String host = "";
        try { String h = new URL(url).getHost(); if (h != null) host = h.toLowerCase(java.util.Locale.US); }
        catch (Exception ignored) { /* fallback key */ }
        long wait;
        synchronized (lastCallByHost) {
            Long prev = lastCallByHost.get(host);
            long now = System.currentTimeMillis();
            long next = prev == null ? now : Math.max(now, prev.longValue() + API_DELAY_MS);
            lastCallByHost.put(host, next);
            wait = next - now;
        }
        if (wait > 0) {
            try { Thread.sleep(wait); }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new java.io.IOException("interrupted");
            }
        }
    }

    private static String httpGet(String url, ByteBudget budget) throws java.io.IOException {
        pace(url);
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000); c.setReadTimeout(15000);
        c.setRequestProperty("User-Agent", UA);
        c.setRequestProperty("Accept", "application/json");
        String body = readResponse(c);
        if (budget != null) budget.add(body.getBytes("UTF-8").length);
        return body;
    }

    private static String httpPost(String url, String body, ByteBudget budget) throws java.io.IOException {
        pace(url);
        byte[] raw = body.getBytes("UTF-8");
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000); c.setReadTimeout(15000);
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json");
        c.setRequestProperty("User-Agent", UA);
        OutputStream o = c.getOutputStream();
        try { o.write(raw); } finally { o.close(); }
        String back = readResponse(c);
        if (budget != null) budget.add(back.getBytes("UTF-8").length);
        return back;
    }

    private static String readResponse(HttpURLConnection c) throws java.io.IOException {
        int code = c.getResponseCode();
        InputStream in = code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream();
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while (in != null && (n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() > 2 * 1024 * 1024) throw new java.io.IOException("response too large");
            }
            if (code < 200 || code >= 300) throw new java.io.IOException("http " + code);
            return out.toString("UTF-8");
        } finally {
            if (in != null) try { in.close(); } catch (java.io.IOException ignored) { /* ending anyway */ }
        }
    }

    // ---- small files -------------------------------------------------------------

    private JSONObject readJson(File f) {
        try {
            if (f.isFile()) return new JSONObject(new String(readAll(f), "UTF-8"));
        } catch (Exception ignored) { /* a bad cache file is a miss */ }
        return new JSONObject();
    }

    private static void writeJson(File f, JSONObject o) {
        try {
            f.getParentFile().mkdirs();
            writeAll(f, o.toString(1).getBytes("UTF-8"));
        } catch (Exception ignored) { /* the cache is optional */ }
    }

    private static byte[] readAll(File f) throws java.io.IOException {
        InputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toByteArray();
        } finally { in.close(); }
    }

    private static void writeAll(File f, byte[] raw) throws java.io.IOException {
        f.getParentFile().mkdirs();
        File tmp = uniqueTmp(f.getParentFile(), f.getName(), "");
        OutputStream o = new FileOutputStream(tmp);
        try { o.write(raw); } finally { o.close(); }
        moveTemp(tmp, f);
    }

    private static void moveTemp(File tmp, File f) throws java.io.IOException {
        if (!tmp.renameTo(f)) {
            FileInputStream in = new FileInputStream(tmp);
            try {
                OutputStream dst = new FileOutputStream(f);
                try {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) dst.write(buf, 0, n);
                } finally { dst.close(); }
            } finally { in.close(); tmp.delete(); }
        }
    }
}
