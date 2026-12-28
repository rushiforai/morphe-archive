package app.ayufa.extension.twitch;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * On-device port of VideoAdBlockForTwitch v6.1's client-side ad swap.
 *
 * Upstream (https://github.com/muleyo/VideoAdBlockForTwitch, GPL-3.0) runs in the browser's
 * player worker and swaps an ad break for the same broadcast from another Twitch session that
 * has no ad (PS4/TV/embed/autoplay/...), keeping the quality and timeline continuous. This class
 * implements the same swap engine in Java for the on-device relay: the relay fetches Twitch's
 * own playlists directly and rewrites the media playlists it hands to the player.
 */
final class TwitchVaftSwap {
    private TwitchVaftSwap() {
    }

    // ---------------------------------------------------------------------
    // Constants (ported from chrome/swaplib.js and chrome/worker.js)
    // ---------------------------------------------------------------------

    private static final String CLIENT_ID = "kimne78kx3ncx6brgo4mv6wki5h1ko";
    private static final String TOKEN_HASH = "ed230aa1e33e07eebb8928504583da78a5173989fadfb1ac94be06a04f3cdbe9";
    private static final String USER_AGENT =
            "Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";

    private static final int CONNECT_TIMEOUT_MS = 4_500;
    private static final int READ_TIMEOUT_MS = 5_500;

    private static final Set<String> KEEP_RANGES = new HashSet<>(Arrays.asList(
            "timestamp", "twitch-session", "twitch-trigger", "twitch-assignment"));
    private static final int WINDOW_SECS = 30; // how much of what was already sent stays listed
    private static final int EDGE = 3; // segments behind the newest one to join the live stream at
    private static final int RESTART = 20; // further back than any session lags
    private static final double ARCHIVE_START = 2; // unused without a logged-in viewer, kept for parity

    private static final Pattern AD_RANGE = Pattern.compile(
            "CLASS=\"twitch-(?:stitched-ad|ad-quartile)\"|X-TV-TWITCH-STREAM-SOURCE=\"(?!live\")");
    private static final Pattern CLASS_ATTR = Pattern.compile("CLASS=\"([^\"]*)\"");
    private static final Pattern ID_ATTR = Pattern.compile("ID=\"([^\"]*)\"");
    private static final Pattern DURATION_ATTR = Pattern.compile("DURATION=([\\d.]+)");
    private static final Pattern CODECS_ATTR = Pattern.compile("CODECS=\"([^\"]+)\"");
    private static final Pattern VIDEO_CODEC = Pattern.compile("^(avc1|hev1|hvc1|av01)");
    private static final Pattern RESOLUTION_ATTR = Pattern.compile("RESOLUTION=\\d+x(\\d+)");
    private static final Pattern FPS_ATTR = Pattern.compile("FRAME-RATE=([\\d.]+)");
    private static final Pattern MAF_AD_LINE = Pattern.compile("^#EXT-X-DATERANGE:.*CLASS=\"twitch-maf-ad\"");

    private static final int AT_ONCE = 3;
    private static final long RETRY_AD = 4_000L;
    private static final long RETRY_FAIL = 20_000L;
    private static final long FRESH = 5_000L;
    private static final long HOLD = 10_000L;
    private static final long SHARE = 1_200L;
    private static final long WAIT_PLAYING = 1_500L;
    private static final long WAIT_START = 8_000L;
    private static final int TAIL = 2; // live segments behind the ad before a stream is used again
    private static final int SMOOTH = 6;

    private static final ExecutorService POOL = Executors.newCachedThreadPool(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ayufa-vaft-swap");
            t.setDaemon(true);
            return t;
        }
    });

    static final class Kind {
        final String id;
        final String type;
        final String platform;
        final boolean login;
        final boolean reopen;

        Kind(String id, String type, String platform, boolean login, boolean reopen) {
            this.id = id;
            this.type = type;
            this.platform = platform;
            this.login = login;
            this.reopen = reopen;
        }
    }

    private static final Kind[] KINDS = {
            new Kind("ps4", "site", "ps4", false, false),
            new Kind("tvos", "site", "tvos", false, false),
            new Kind("android", "site", "android", true, false),
            new Kind("mini", "picture-by-picture", "web", true, false),
            new Kind("embed", "embed", "web", false, false),
            new Kind("android-out", "site", "android", false, false),
            new Kind("autoplay", "autoplay", "android", true, false),
    };
    private static final Kind REOPENED = new Kind("mobile", "mobile_player", "web", false, true);

    // ---------------------------------------------------------------------
    // Variant (master playlist entry)
    // ---------------------------------------------------------------------

    static final class Variant {
        final String url;
        final int height;
        final int fps;
        final String video;
        final String codecs;

        Variant(String url, int height, int fps, String video, String codecs) {
            this.url = url;
            this.height = height;
            this.fps = fps;
            this.video = video == null ? "" : video;
            this.codecs = codecs == null ? "" : codecs;
        }

        String sig() {
            return height + "p" + fps + "|" + codecs;
        }

        String key() {
            return url + "|" + height + "|" + fps + "|" + video + "|" + codecs;
        }
    }

    /** Builds a Variant from an #EXT-X-STREAM-INF line and its URL. */
    static Variant variantFromStreamInf(String url, String streamInf) {
        if (url == null || !url.startsWith("https://")) return null;
        String codecs = "";
        String video = "";
        int height = 0;
        int fps = 0;
        if (streamInf != null) {
            Matcher cm = CODECS_ATTR.matcher(streamInf);
            if (cm.find()) codecs = cm.group(1);
            Matcher vm = VIDEO_CODEC.matcher(codecs);
            if (vm.find()) video = vm.group(1);
            Matcher rm = RESOLUTION_ATTR.matcher(streamInf);
            if (rm.find()) height = parseIntSafe(rm.group(1), 0);
            Matcher fm = FPS_ATTR.matcher(streamInf);
            if (fm.find()) {
                try {
                    fps = (int) Math.round(Double.parseDouble(fm.group(1)));
                } catch (Throwable ignored) {
                    fps = 0;
                }
            }
        }
        if ("hvc1".equals(video)) video = "hev1";
        return new Variant(url, height, fps, video, codecs);
    }

    // ---------------------------------------------------------------------
    // Playlist parsing / rendering (ported from swaplib.js)
    // ---------------------------------------------------------------------

    static final class Segment {
        String url;
        double dur;
        String title = "";
        String pdtRaw;
        boolean disc;
        String map;
        Integer live;
        boolean ad;
        double at = Double.NaN;
    }

    static final class DateRange {
        String raw;
        String cls;
        String id;
        double dur;
    }

    static final class ParsedMedia {
        int mediaSeq = 0;
        Integer targetDuration = null;
        String version = null;
        String elapsed = null;
        String total = null;
        final List<Segment> segments = new ArrayList<>();
        final List<DateRange> dateranges = new ArrayList<>();
        final List<String> prefetch = new ArrayList<>();
        boolean announced = false;
    }

    private static String keyOf(Segment s) {
        if (s.live != null) return "L" + s.live;
        return "A" + String.valueOf(s.pdtRaw) + s.title;
    }

    static ParsedMedia parseMedia(String text) {
        ParsedMedia out = new ParsedMedia();
        String pdtRaw = null;
        String map = null;
        String extinf = null;
        boolean disc = false;
        Integer live = null;
        boolean marked = false;
        boolean adNext = false;
        String[] lines = text.split("\n", -1);
        for (String raw : lines) {
            String l = raw.endsWith("\r") ? raw.substring(0, raw.length() - 1) : raw;
            if (l.startsWith("#EXT-X-MEDIA-SEQUENCE:")) {
                out.mediaSeq = parseIntSafe(l.substring(22).trim(), 0);
            } else if (l.startsWith("#EXT-X-TWITCH-LIVE-SEQUENCE:")) {
                int n = parseIntSafe(l.substring(28).trim(), 0);
                live = n != 0 ? n : null;
                adNext = false;
            } else if (l.startsWith("#EXT-X-TARGETDURATION:")) {
                int n = parseIntSafe(l.substring(22).trim(), 0);
                out.targetDuration = n != 0 ? n : null;
            } else if (l.startsWith("#EXT-X-VERSION:")) {
                out.version = l.substring(15);
            } else if (l.startsWith("#EXT-X-TWITCH-ELAPSED-SECS:")) {
                out.elapsed = l;
            } else if (l.startsWith("#EXT-X-TWITCH-TOTAL-SECS:")) {
                out.total = l;
            } else if (l.startsWith("#EXT-X-MAP:")) {
                map = l;
            } else if (l.startsWith("#EXT-X-DATERANGE:")) {
                DateRange dr = new DateRange();
                dr.raw = l;
                Matcher cm = CLASS_ATTR.matcher(l);
                dr.cls = cm.find() ? cm.group(1) : "";
                Matcher im = ID_ATTR.matcher(l);
                dr.id = im.find() ? im.group(1) : "";
                Matcher dm = DURATION_ATTR.matcher(l);
                dr.dur = dm.find() ? parseDoubleSafe(dm.group(1), 0) : 0;
                out.dateranges.add(dr);
                if (AD_RANGE.matcher(l).find()) {
                    marked = true;
                    adNext = true;
                } else if ("twitch-stream-source".equals(dr.cls)) {
                    adNext = false;
                }
            } else if (l.equals("#EXT-X-DISCONTINUITY")) {
                disc = true;
            } else if (l.startsWith("#EXT-X-PROGRAM-DATE-TIME:")) {
                pdtRaw = l.substring(25);
            } else if (l.startsWith("#EXTINF:")) {
                extinf = l.substring(8);
            } else if (l.startsWith("#EXT-X-TWITCH-PREFETCH:")) {
                if (!adNext) out.prefetch.add(l);
            } else if (!l.isEmpty() && !l.startsWith("#") && extinf != null) {
                Segment s = new Segment();
                s.url = l;
                int comma = extinf.indexOf(',');
                s.dur = parseFloatPrefix(extinf);
                s.title = comma < 0 ? "" : extinf.substring(comma + 1).trim();
                s.pdtRaw = pdtRaw;
                s.disc = disc;
                s.map = map;
                s.live = live;
                out.segments.add(s);
                if (live != null) live = live + 1;
                pdtRaw = null;
                extinf = null;
                disc = false;
            }
        }
        double at = out.elapsed != null ? parseDoubleSafe(out.elapsed.substring(27).trim(), Double.NaN) : Double.NaN;
        Segment prev = null;
        for (Segment s : out.segments) {
            at += s.dur;
            s.at = at;
            s.ad = s.title != null && !s.title.isEmpty() && !"live".equalsIgnoreCase(s.title)
                    && (marked || s.title.contains("|"));
            if (s.ad) s.live = null;
            else if (prev != null && prev.ad) s.disc = false;
            prev = s;
        }
        out.announced = marked;
        return out;
    }

    private static boolean hasAd(ParsedMedia p) {
        for (Segment s : p.segments) {
            if (s.ad) return true;
        }
        return false;
    }

    private static String liveSource(ParsedMedia p) {
        String out = "";
        for (DateRange r : p.dateranges) {
            if ("twitch-stream-source".equals(r.cls) && r.raw.contains("STREAM-SOURCE=\"live\"")) out = r.raw;
        }
        return out;
    }

    // the live segments behind the last ad: the break is over once there are a few
    private static List<Segment> liveTail(ParsedMedia p) {
        int i = p.segments.size();
        while (i > 0 && !p.segments.get(i - 1).ad) i--;
        return new ArrayList<>(p.segments.subList(i, p.segments.size()));
    }

    // client-side ad breaks ("twitch-maf-ad") are dropped: they only stall the player
    static String dropMaf(String text) {
        if (text == null || !text.contains("twitch-maf-ad")) return text;
        String[] lines = text.split("\n", -1);
        StringBuilder sb = new StringBuilder(text.length());
        boolean first = true;
        for (String l : lines) {
            if (MAF_AD_LINE.matcher(l).find()) continue;
            if (!first) sb.append('\n');
            sb.append(l);
            first = false;
        }
        return sb.toString();
    }

    // An ad is announced a poll before its first segment: hide the announcement and the ad's first pieces.
    private static String dropAnnouncement(String text) {
        boolean adNext = false;
        String[] lines = text.split("\n", -1);
        StringBuilder sb = new StringBuilder(text.length());
        boolean first = true;
        for (String l : lines) {
            if (l.startsWith("#EXT-X-DATERANGE:") && AD_RANGE.matcher(l).find()) {
                adNext = true;
                continue;
            }
            if (l.startsWith("#EXTINF:") || l.startsWith("#EXT-X-TWITCH-LIVE-SEQUENCE:")) adNext = false;
            if (adNext && (l.startsWith("#EXT-X-TWITCH-PREFETCH:") || l.equals("#EXT-X-DISCONTINUITY"))) continue;
            if (!first) sb.append('\n');
            sb.append(l);
            first = false;
        }
        return sb.toString();
    }

    static List<Variant> parseMaster(String text) {
        List<Variant> out = new ArrayList<>();
        if (text == null) return out;
        String[] rows = text.split("\n", -1);
        for (int i = 0; i < rows.length; i++) {
            String l = stripCr(rows[i]);
            if (!l.startsWith("#EXT-X-STREAM-INF:")) continue;
            String url = i + 1 < rows.length ? stripCr(rows[i + 1]).trim() : "";
            Variant v = variantFromStreamInf(url, l);
            if (v != null) out.add(v);
        }
        return out;
    }

    // The quality of another session closest to the one the player shows: never more than it, same codec if possible.
    static Variant pickVariant(List<Variant> variants, Variant want) {
        if (want == null || variants == null || variants.isEmpty()) return null;
        if (want.video.isEmpty()) {
            for (Variant v : variants) {
                if (v.video.isEmpty()) return v;
            }
            return null;
        }
        Variant best = null;
        int bestScore = Integer.MIN_VALUE;
        for (Variant v : variants) {
            if (v.video.isEmpty() || v.height <= 0) continue;
            int score = (v.height <= want.height ? v.height : -v.height) * 100
                    + (v.video.equals(want.video) ? 20 : 0)
                    + (v.video.equals("avc1") ? 5 : 0)
                    + (v.fps == want.fps ? 2 : 0);
            if (best == null || score > bestScore) {
                best = v;
                bestScore = score;
            }
        }
        return best;
    }

    // ---------------------------------------------------------------------
    // Timeline: one continuous numbering across the player's qualities
    // ---------------------------------------------------------------------

    static final class Timeline {
        private static final class Entry {
            final int n;
            final String key;
            final String sig;
            final Integer live;
            final String url;
            final double dur;
            final String title;
            final String pdtRaw;
            final String map;
            final boolean disc;

            Entry(int n, String key, String sig, Integer live, String url, double dur,
                  String title, String pdtRaw, String map, boolean disc) {
                this.n = n;
                this.key = key;
                this.sig = sig;
                this.live = live;
                this.url = url;
                this.dur = dur;
                this.title = title;
                this.pdtRaw = pdtRaw;
                this.map = map;
                this.disc = disc;
            }
        }

        private static final class Tip {
            final String key;
            final Integer live;

            Tip(String key, Integer live) {
                this.key = key;
                this.live = live;
            }
        }

        private final LinkedHashMap<String, Integer> nums = new LinkedHashMap<>();
        private final Set<Integer> cuts = new HashSet<>();
        private volatile Integer last = null;
        private Tip tip = null;
        private int maxLive = -1;
        private double at = Double.NEGATIVE_INFINITY;
        private volatile String lastKind = null;
        private int ahead = 0;
        private int run = 0;
        private final Map<Integer, List<Entry>> sent = new HashMap<>();
        volatile boolean active = false;

        Integer lastNum() {
            return last;
        }

        String lastKind() {
            return lastKind;
        }

        synchronized boolean hasSent(int quality) {
            List<Entry> list = sent.get(quality);
            return list != null && !list.isEmpty();
        }

        synchronized void resetSent() {
            sent.clear();
        }

        synchronized void note(ParsedMedia site) {
            for (int i = 0; i < site.segments.size(); i++) {
                Segment s = site.segments.get(i);
                int n = site.mediaSeq + i;
                nums.put(keyOf(s), n);
                if (last == null || n >= last) {
                    last = n;
                    lastKind = s.ad ? "ad" : "live";
                    tip = new Tip(keyOf(s), s.live);
                }
                if (s.live != null && s.live > maxLive) maxLive = s.live;
                if (s.live != null && s.at > at) at = s.at;
            }
            ahead = site.prefetch.size();
            prune();
        }

        private void prune() {
            if (nums.size() < 400) return;
            java.util.Iterator<Map.Entry<String, Integer>> it = nums.entrySet().iterator();
            while (it.hasNext() && nums.size() > 200) {
                it.next();
                it.remove();
            }
            if (last != null) {
                java.util.Iterator<Integer> ci = cuts.iterator();
                while (ci.hasNext()) {
                    if (ci.next() < last - 200) ci.remove();
                }
            }
        }

        synchronized void add(int quality, List<Segment> segs, String sig) {
            active = true;
            List<Entry> list = sent.get(quality);
            if (list == null) {
                list = new ArrayList<>();
                sent.put(quality, list);
            }
            if (segs == null || segs.isEmpty()) return;
            Segment newest = segs.get(segs.size() - 1);
            // the broadcast started counting over: by the old count nothing would ever be new again
            if (newest.live != null && newest.live < maxLive - RESTART) {
                nums.clear();
                maxLive = newest.live - EDGE;
            }
            // from an ad or the recording back to live: join near the edge, not at the start of the list
            if (lastKind != null && !"live".equals(lastKind) && newest.live != null
                    && !nums.containsKey(keyOf(newest))) {
                maxLive = Math.max(maxLive, newest.live - EDGE);
            }
            for (int i = 0; i < segs.size(); i++) {
                Segment s = segs.get(i);
                String key = keyOf(s);
                Integer n = nums.get(key);
                Tip oldTip = null;
                if (n == null) {
                    if (s.live != null && s.live <= maxLive) continue; // passed already, in another form
                    oldTip = tip;
                    if (oldTip != null && !(s.live != null && oldTip.live != null && s.live == oldTip.live + 1)) {
                        // not what the prefetched segments were: their numbers are used up
                        if (last != null) last = last + ahead;
                        ahead = 0;
                    }
                    ahead = Math.max(0, ahead - 1);
                    int num = last == null ? (s.live != null ? s.live : 0) : last + 1;
                    n = num;
                    nums.put(key, n);
                    last = n;
                    tip = new Tip(key, s.live);
                    lastKind = s.ad ? "ad" : "live";
                    if (s.live != null) maxLive = s.live;
                    if (!s.ad && s.at > at) at = s.at;
                }
                Entry prev = list.isEmpty() ? null : list.get(list.size() - 1);
                if (prev != null && n <= prev.n) continue;
                if (prev != null && n != prev.n + 1) list.clear();
                if (oldTip != null) {
                    boolean follows;
                    if (s.live != null) {
                        follows = oldTip.live != null && s.live == oldTip.live + 1;
                    } else {
                        follows = i > 0 && keyOf(segs.get(i - 1)).equals(oldTip.key);
                    }
                    if (!follows) cuts.add(n);
                }
                boolean cut = cuts.contains(n) || (prev != null && !prev.sig.equals(sig));
                list.add(new Entry(n, key, sig, s.live, s.url, s.dur, s.title, s.pdtRaw, s.map, s.disc || cut));
            }
            double secs = 0;
            int from = list.size();
            while (from > 0 && (secs < WINDOW_SECS || list.size() - from < 3)) {
                from--;
                secs += list.get(from).dur;
            }
            if (from > 0) list.subList(0, from).clear();
            prune();
        }

        synchronized boolean natural(int quality, ParsedMedia site) {
            List<Entry> list = sent.get(quality);
            Map<Integer, String> byNum = new HashMap<>();
            if (list != null) {
                for (Entry e : list) byNum.put(e.n, e.url);
            }
            for (int i = 0; i < site.segments.size(); i++) {
                Segment s = site.segments.get(i);
                int n = site.mediaSeq + i;
                Integer mine = nums.get(keyOf(s));
                if (mine == null || mine != n) return false;
                String u = byNum.get(n);
                if (u != null && !u.equals(s.url)) return false;
            }
            return true;
        }

        void addAd(int quality, List<Segment> segs, String sig) {
            int at = -1;
            if ("ad".equals(lastKind)) {
                synchronized (this) {
                    for (int i = 0; i < segs.size(); i++) {
                        Segment s = segs.get(i);
                        if (s.ad && nums.containsKey(keyOf(s))) {
                            at = i;
                            break;
                        }
                    }
                }
            }
            List<Segment> use;
            if (at < 0) {
                use = segs.size() > EDGE ? new ArrayList<>(segs.subList(segs.size() - EDGE, segs.size())) : segs;
            } else {
                use = new ArrayList<>(segs.subList(at, segs.size()));
            }
            add(quality, use, sig);
        }

        synchronized String render(int quality, ParsedMedia site, List<String> prefetch, boolean ranges, String source) {
            List<Entry> list = sent.get(quality);
            if (list == null || list.isEmpty()) return null;
            // a list without them does not undo the ones the player has loaded already
            if (last != null && list.get(list.size() - 1).n == last) {
                ahead = Math.max(ahead, prefetch == null ? 0 : prefetch.size());
            }
            // the recording's pieces are longer than this says; the player polls by it
            int td = site.targetDuration != null ? site.targetDuration : 6;
            boolean anyMap = false;
            for (Entry e : list) {
                if (e.map != null) {
                    anyMap = true;
                    break;
                }
            }
            String version;
            if (anyMap) {
                version = String.valueOf(Math.max(6, parseIntSafe(site.version == null ? "" : site.version.trim(), 0)));
            } else {
                version = site.version != null ? site.version : "3";
            }
            StringBuilder sb = new StringBuilder(1024);
            sb.append("#EXTM3U\n");
            sb.append("#EXT-X-VERSION:").append(version).append('\n');
            sb.append("#EXT-X-TARGETDURATION:").append(td).append('\n');
            sb.append("#EXT-X-MEDIA-SEQUENCE:").append(list.get(0).n).append('\n');
            if (list.get(0).live != null) {
                sb.append("#EXT-X-TWITCH-LIVE-SEQUENCE:").append(list.get(0).live).append('\n');
            }
            if (site.elapsed != null) sb.append(site.elapsed).append('\n');
            if (site.total != null) sb.append(site.total).append('\n');
            for (DateRange r : site.dateranges) {
                if (ranges || KEEP_RANGES.contains(r.cls)) sb.append(r.raw).append('\n');
            }
            if (!ranges && source != null && !source.isEmpty()) sb.append(source).append('\n');
            String map = null;
            for (Entry e : list) {
                if (e.disc) sb.append("#EXT-X-DISCONTINUITY\n");
                if (e.map != null && !e.map.equals(map)) {
                    sb.append(e.map).append('\n');
                    map = e.map;
                }
                if (e.pdtRaw != null) sb.append("#EXT-X-PROGRAM-DATE-TIME:").append(e.pdtRaw).append('\n');
                sb.append("#EXTINF:").append(formatDur(e.dur)).append(',').append(e.title == null ? "" : e.title).append('\n');
                sb.append(e.url).append('\n');
            }
            if (prefetch != null) {
                for (String p : prefetch) sb.append(p).append('\n');
            }
            return sb.toString();
        }
    }

    // ---------------------------------------------------------------------
    // Per-playback stream state (ported from worker.js)
    // ---------------------------------------------------------------------

    private static final class SourceOut {
        Kind kind;
        boolean archive;
        int height;
        String sig = "";
        List<Segment> segments = Collections.emptyList();
        List<String> prefetch = Collections.emptyList();
        String source = "";
    }

    private static final class KindState {
        List<Variant> variants;
        long badUntil;
        final Map<String, Cached> last = new HashMap<>();
        Future<List<Variant>> opening;
    }

    private static final class Cached {
        final long at;
        final SourceOut out;

        Cached(long at, SourceOut out) {
            this.at = at;
            this.out = out;
        }
    }

    private static final class Found {
        final String wantKey;
        final SourceOut out;
        final long at;

        Found(String wantKey, SourceOut out, long at) {
            this.wantKey = wantKey;
            this.out = out;
            this.at = at;
        }
    }

    private static final class Search {
        final String wantKey;
        final Future<SourceOut> run;

        Search(String wantKey, Future<SourceOut> run) {
            this.wantKey = wantKey;
            this.run = run;
        }
    }

    static final class Stream {
        final String channel;
        final String codecs;
        final Timeline time = new Timeline();
        final Map<String, KindState> sessions = new HashMap<>();
        volatile Kind current;
        volatile Search search;
        volatile Found found;
        volatile String lastGood;
        long lastBreak;
        volatile long failingSince;
        volatile boolean inBreak;
        volatile boolean reopening;

        Stream(String channel, String codecs) {
            this.channel = channel;
            this.codecs = codecs == null || codecs.isEmpty() ? "h264" : codecs;
        }
    }

    /** Called when a (new) master playlist request starts a fresh player session. */
    static void noteMaster(TwitchTurboFallback.Session session, String codecs) {
        session.vaftStream = new Stream(session.channel, codecs);
    }

    private static final class Look {
        final Kind kind;
        final SourceOut out;

        Look(Kind kind, SourceOut out) {
            this.kind = kind;
            this.out = out;
        }
    }

    private static List<Kind> usableKinds() {
        // The viewer's OAuth token is not available on-device: signed-in kinds and the
        // recording are skipped, and autoplay is tried without a login (same as upstream when signed out).
        List<Kind> out = new ArrayList<>();
        for (Kind k : KINDS) {
            if (!k.login) out.add(k);
        }
        out.add(new Kind("autoplay", "autoplay", "android", false, false));
        return out;
    }

    // ---------------------------------------------------------------------
    // HTTP (direct, like the browser extension's fetch with credentials omitted)
    // ---------------------------------------------------------------------

    private static final class Http {
        final int code;
        final String text;

        Http(int code, String text) {
            this.code = code;
            this.text = text;
        }
    }

    private static Http fetch(String url, boolean post, String body, Map<String, String> headers) {
        String target = url;
        boolean usePost = post;
        // Upstream uses the browser's fetch(), which follows redirects. Twitch's CDN occasionally
        // answers a playlist with a 302 to another edge, so follow up to a few hops here.
        for (int hop = 0; hop < 5; hop++) {
            HttpURLConnection conn = null;
            try {
                URL u = new URL(target);
                conn = (HttpURLConnection) u.openConnection(Proxy.NO_PROXY);
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setUseCaches(false);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestProperty("User-Agent", USER_AGENT);
                conn.setRequestProperty("Accept", "*/*");
                conn.setRequestProperty("Accept-Encoding", "identity");
                if (headers != null) {
                    for (Map.Entry<String, String> e : headers.entrySet()) {
                        conn.setRequestProperty(e.getKey(), e.getValue());
                    }
                }
                if (usePost) {
                    conn.setRequestMethod("POST");
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/json");
                    byte[] payload = body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8);
                    conn.setFixedLengthStreamingMode(payload.length);
                    OutputStream out = conn.getOutputStream();
                    out.write(payload);
                    out.close();
                } else {
                    conn.setRequestMethod("GET");
                }
                int code = conn.getResponseCode();
                if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                    String location = conn.getHeaderField("Location");
                    if (location != null && !location.isEmpty() && hop < 4) {
                        URL next = new URL(u, location);
                        String protocol = next.getProtocol();
                        if ("https".equalsIgnoreCase(protocol) || "http".equalsIgnoreCase(protocol)) {
                            if (code == 303 || ((code == 301 || code == 302) && usePost)) usePost = false;
                            target = next.toString();
                            continue;
                        }
                    }
                }
                InputStream in = null;
                try {
                    in = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
                    String text = "";
                    if (in != null) {
                        ByteArrayOutputStream buf = new ByteArrayOutputStream();
                        byte[] chunk = new byte[4096];
                        int n;
                        while ((n = in.read(chunk)) > 0) buf.write(chunk, 0, n);
                        text = new String(buf.toByteArray(), StandardCharsets.UTF_8);
                    }
                    return new Http(code, text);
                } finally {
                    if (in != null) {
                        try {
                            in.close();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            } catch (Throwable ignored) {
                return new Http(0, null);
            } finally {
                if (conn != null) {
                    try {
                        conn.disconnect();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return new Http(0, null);
    }

    private static JSONObject gql(JSONObject body) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Client-ID", CLIENT_ID);
        Http res = fetch("https://gql.twitch.tv/gql", true, body.toString(), headers);
        if (res.code != 200 || res.text == null) return new JSONObject();
        try {
            JSONObject json = new JSONObject(res.text);
            JSONObject data = json.optJSONObject("data");
            return data != null ? data : new JSONObject();
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    private static JSONObject tokenRequest(String login, boolean isLive, String vodId, String playerType, String platform) {
        try {
            JSONObject variables = new JSONObject();
            variables.put("isLive", isLive);
            variables.put("login", login == null ? "" : login);
            variables.put("isVod", vodId != null);
            variables.put("vodID", vodId == null ? "" : vodId);
            variables.put("playerType", playerType);
            variables.put("platform", platform);
            JSONObject persisted = new JSONObject();
            persisted.put("version", 1);
            persisted.put("sha256Hash", TOKEN_HASH);
            JSONObject extensions = new JSONObject();
            extensions.put("persistedQuery", persisted);
            JSONObject root = new JSONObject();
            root.put("operationName", "PlaybackAccessToken");
            root.put("variables", variables);
            root.put("extensions", extensions);
            return root;
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    private static String enc(String s) {
        try {
            return URLEncoder.encode(s == null ? "" : s, "UTF-8");
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static List<Variant> openSession(Stream stream, Kind kind) throws Exception {
        JSONObject data = gql(tokenRequest(stream.channel, true, null, kind.type, kind.platform));
        JSONObject t = data.optJSONObject("streamPlaybackAccessToken");
        if (t == null || t.optString("value", "").isEmpty()) throw new Exception("no token");
        String value = t.optString("value", "");
        String sig = t.optString("signature", "");
        String usher = "https://usher.ttvnw.net/api/v2/channel/hls/" + stream.channel + ".m3u8"
                + "?allow_source=true"
                + "&fast_bread=true"
                + "&p=" + (int) (Math.random() * 10_000_000)
                + "&platform=" + enc(kind.platform)
                + "&player_backend=mediaplayer"
                + "&player_type=" + enc(kind.type)
                + "&playlist_include_framerate=true"
                + "&reassignments_supported=true"
                + "&sig=" + enc(sig)
                + "&token=" + enc(value)
                + "&supported_codecs=" + enc(stream.codecs)
                + "&transcode_mode=cbr_v1"
                + "&ttvpbp=1";
        Http res = fetch(usher, false, null, null);
        if (res.code != 200 || res.text == null) throw new Exception("usher " + res.code);
        List<Variant> list = parseMaster(res.text);
        if (list.isEmpty()) throw new Exception("no variant");
        return list;
    }

    private static final Long UNDEFINED = Long.MIN_VALUE;

    private static SourceOut look(Stream stream, Kind kind, Variant want) {
        KindState s;
        synchronized (stream) {
            s = stream.sessions.get(kind.id);
            if (s == null) {
                s = new KindState();
                stream.sessions.put(kind.id, s);
            }
        }
        synchronized (s) {
            if (s.badUntil > System.currentTimeMillis()) return null;
        }
        try {
            boolean isNew;
            List<Variant> variants;
            synchronized (s) {
                isNew = s.variants == null;
                variants = s.variants;
            }
            if (isNew) {
                Future<List<Variant>> open = null;
                synchronized (s) {
                    if (s.opening == null) {
                        s.opening = POOL.submit(() -> openSession(stream, kind));
                    }
                    open = s.opening;
                }
                try {
                    variants = open.get();
                } finally {
                    synchronized (s) {
                        if (s.opening == open) s.opening = null;
                    }
                }
                synchronized (s) {
                    s.variants = variants;
                }
            }
            Variant v = pickVariant(variants, want);
            if (v == null) return null;
            synchronized (s) {
                Cached had = s.last.get(v.url);
                if (had != null && System.currentTimeMillis() - had.at < SHARE) return had.out;
            }
            Http res = fetch(v.url, false, null, null);
            if (res.code != 200 || res.text == null) throw new Exception("playlist " + res.code);
            ParsedMedia p = parseMedia(dropMaf(res.text));
            // ads it is through with stay listed for half a minute: what counts is the live part behind them
            List<Segment> segments = liveTail(p);
            if (segments.size() < Math.min(TAIL, p.segments.size()) || segments.isEmpty()
                    || segments.get(segments.size() - 1).live == null) {
                if (kind.reopen) {
                    synchronized (s) {
                        s.variants = null;
                    }
                    if (!isNew) return look(stream, kind, want);
                }
                synchronized (s) {
                    s.badUntil = System.currentTimeMillis() + (kind.reopen ? SHARE : RETRY_AD);
                }
                return null;
            }
            SourceOut out = new SourceOut();
            out.kind = kind;
            out.height = v.height;
            out.sig = v.sig();
            out.segments = segments;
            out.prefetch = p.prefetch;
            out.source = liveSource(p);
            synchronized (s) {
                s.last.put(v.url, new Cached(System.currentTimeMillis(), out));
            }
            return out;
        } catch (Throwable err) {
            synchronized (s) {
                s.variants = null;
                s.badUntil = System.currentTimeMillis() + RETRY_FAIL;
            }
            return null;
        }
    }

    // The first clean one in the wanted quality, without waiting for the slower ones; else the highest of all.
    private static Look bestOf(List<Kind> kinds, Stream stream, Variant want) {
        if (kinds.isEmpty()) return null;
        ExecutorCompletionService<Look> ecs = new ExecutorCompletionService<>(POOL);
        for (final Kind kind : kinds) {
            ecs.submit(() -> new Look(kind, look(stream, kind, want)));
        }
        Look best = null;
        try {
            for (int left = kinds.size(); left > 0; left--) {
                Future<Look> f;
                try {
                    f = ecs.take();
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return best;
                }
                Look r;
                try {
                    r = f.get();
                } catch (Throwable ignored) {
                    continue;
                }
                if (r == null) continue;
                if (r.out != null && (best == null || r.out.height > best.out.height)) best = r;
                if (left - 1 == 0 || (r.out != null && r.out.height >= want.height)) return best;
            }
        } catch (Throwable ignored) {
        }
        return best;
    }

    private static final class LookOut {
        final Kind kind;
        final SourceOut out;

        LookOut(Kind kind, SourceOut out) {
            this.kind = kind;
            this.out = out;
        }
    }

    // The best session without the ad: the one in use while it stays clean, else the likeliest alone, then a few at a time.
    private static SourceOut findLive(Stream stream, Variant want) {
        Kind cur = stream.current;
        if (cur != null) {
            SourceOut out = look(stream, cur, want);
            if (out != null) return out;
            if (stream.current == cur) stream.current = null;
        }
        List<Kind> kinds = usableKinds();
        final String lastGood = stream.lastGood;
        // what was clean last time is the likeliest to be clean again
        Collections.sort(kinds, new Comparator<Kind>() {
            @Override
            public int compare(Kind a, Kind b) {
                return (b.id.equals(lastGood) ? 1 : 0) - (a.id.equals(lastGood) ? 1 : 0);
            }
        });
        for (int i = 0, n = 1; i < kinds.size(); i += n, n = AT_ONCE) {
            List<Kind> batch = new ArrayList<>(kinds.subList(i, Math.min(i + n, kinds.size())));
            // bestOf returns the Look via the SourceOut's kind, so keep kind association
            Look best = bestOf(batch, stream, want);
            if (best != null && best.out != null) {
                stream.current = best.kind;
                stream.lastGood = best.kind.id;
                return best.out;
            }
        }
        return null;
    }

    private static SourceOut findSource(Stream stream, Variant want) {
        SourceOut live = findLive(stream, want);
        if (live != null && !(stream.reopening && live.segments.size() < SMOOTH)) {
            stream.reopening = false;
            return live;
        }
        // The recording (lookArchive in upstream) needs the viewer's login token, which is not
        // available on-device, so it is skipped just like upstream when signed out.
        SourceOut out = look(stream, REOPENED, want);
        stream.reopening = out != null;
        return out != null ? out : live;
    }

    // One search at a time per stream and quality; polls that come meanwhile share it.
    private static Future<SourceOut> find(Stream stream, final Variant want) {
        final String wantKey = want.key();
        synchronized (stream) {
            if (stream.search != null && stream.search.wantKey.equals(wantKey)) return stream.search.run;
            final Stream st = stream;
            Future<SourceOut> run = POOL.submit(() -> {
                try {
                    SourceOut out = findSource(st, want);
                    st.found = new Found(wantKey, out, System.currentTimeMillis());
                    return out;
                } catch (Throwable ignored) {
                    return null;
                }
            });
            final Search search = new Search(wantKey, run);
            stream.search = search;
            POOL.submit(() -> {
                try {
                    run.get();
                } catch (Throwable ignored) {
                } finally {
                    synchronized (st) {
                        if (st.search == search) st.search = null;
                    }
                }
            });
            return run;
        }
    }

    /** Returns SourceOut, null (no source) or UNDEFINED (search did not finish in time). */
    private static Object within(Future<SourceOut> run, long ms) {
        try {
            return run.get(ms, TimeUnit.MILLISECONDS);
        } catch (TimeoutException te) {
            return UNDEFINED;
        } catch (ExecutionException ee) {
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ---------------------------------------------------------------------
    // Swap logic (ported from worker.js cover / swap / mediaPlaylist)
    // ---------------------------------------------------------------------

    private static String renderLive(Stream stream, int quality, ParsedMedia site, List<Segment> segments,
                                     String sig, List<String> prefetch, String source) {
        stream.time.add(quality, segments, sig);
        return stream.time.render(quality, site, prefetch, false, source);
    }

    private static String cover(Stream stream, int quality, Variant want, ParsedMedia site) {
        Timeline time = stream.time;
        boolean hasAd = hasAd(site);
        boolean ad = hasAd || site.announced;
        if (ad && !stream.inBreak) {
            // sessions of an earlier break would get as many ads as the player's own, new ones get fewer
            synchronized (stream) {
                stream.sessions.clear();
            }
            stream.current = null;
            stream.reopening = false;
            stream.found = null;
        }
        stream.inBreak = ad;
        String own = want == null ? "" : want.sig();
        if (!hasAd) {
            stream.failingSince = 0;
            if (site.announced && stream.search == null) find(stream, want);
            if (!time.active) {
                time.note(site);
                return null;
            }
            String out = renderLive(stream, quality, site, site.segments, own, site.prefetch, liveSource(site));
            if (!time.natural(quality, site)) return out;
            time.active = false;
            time.resetSent();
            time.note(site);
            return null;
        }
        List<Segment> tail = liveTail(site);
        if (tail.size() >= TAIL && tail.get(tail.size() - 1).live != null) {
            // the ad is over, it is only still listed
            stream.current = null;
            if (!time.active) {
                time.note(site);
                return null;
            }
            return renderLive(stream, quality, site, tail, own, site.prefetch, liveSource(site));
        }
        if (want == null) {
            time.note(site);
            return null;
        }
        long timeout = time.lastNum() == null ? WAIT_START : WAIT_PLAYING;
        Object src = within(find(stream, want), timeout);
        Found found = stream.found;
        if (src == UNDEFINED && found != null && found.wantKey.equals(want.key())
                && System.currentTimeMillis() - found.at < FRESH) {
            src = found.out;
        }
        List<Segment> head = new ArrayList<>();
        for (Segment s : site.segments) {
            if (s.ad) break;
            if (s.live != null) head.add(s);
        }
        if (src != UNDEFINED && src != null) {
            stream.failingSince = 0;
        } else if (src == null) {
            if (stream.failingSince == 0) stream.failingSince = System.currentTimeMillis();
            boolean playing = !head.isEmpty() || time.hasSent(quality);
            if (playing && !"ad".equals(time.lastKind())
                    && System.currentTimeMillis() - stream.failingSince < HOLD) {
                src = UNDEFINED;
            }
        }
        if (src == null && !time.active) {
            time.note(site);
            return null;
        }
        if (!head.isEmpty() && !"archive".equals(time.lastKind())) {
            time.add(quality, head, own);
        }
        if (src instanceof SourceOut) {
            SourceOut so = (SourceOut) src;
            // the ad is covered by another source
            if (!so.archive) {
                return renderLive(stream, quality, site, so.segments, so.sig, so.prefetch, so.source);
            }
        }
        // its numbers have to follow what was swapped in before
        if (src == null) {
            time.addAd(quality, site.segments, own);
            return time.render(quality, site, Collections.<String>emptyList(), true, "");
        }
        return time.render(quality, site, Collections.<String>emptyList(), false, "");
    }

    private static String mediaPlaylist(Stream stream, int quality, Variant want, String raw) {
        String text = dropMaf(raw);
        if (want == null) return text;
        ParsedMedia site = parseMedia(text);
        String out = cover(stream, quality, want, site);
        if (out != null) return out;
        return site.announced && !hasAd(site) ? dropAnnouncement(text) : text;
    }

    // ---------------------------------------------------------------------
    // Relay entry point
    // ---------------------------------------------------------------------

    /**
     * Fetches the site (Twitch) media playlist for the variant, runs the VAFT swap and returns the
     * playlist body for the player, or null when upstream could not be fetched.
     */
    static String handleMedia(TwitchTurboFallback.Session session, int index) {
        try {
            if (index < 0) return null;
            List<Variant> vars;
            synchronized (session) {
                vars = new ArrayList<>(session.vaftVariants);
            }
            if (index >= vars.size() || vars.get(index) == null) return null;
            Variant want = vars.get(index);
            Http res = fetch(want.url, false, null, null);
            if (res.code != 200 || res.text == null || !looksLikeMedia(res.text)) {
                // Media playlist URLs expire: refresh the master once and retry with the new URL.
                TwitchTurboFallback.refreshMasterVaft(session);
                synchronized (session) {
                    vars = new ArrayList<>(session.vaftVariants);
                }
                if (index < vars.size() && vars.get(index) != null) {
                    want = vars.get(index);
                    res = fetch(want.url, false, null, null);
                }
            }
            if (res.code != 200 || res.text == null || !looksLikeMedia(res.text)) return null;
            Stream stream = session.vaftStream;
            if (stream == null) {
                noteMaster(session, "h264");
                stream = session.vaftStream;
            }
            return mediaPlaylist(stream, index, want, res.text);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean looksLikeMedia(String text) {
        return text != null && text.startsWith("#EXTM3U") && !text.contains("#EXT-X-STREAM-INF");
    }

    private static String stripCr(String s) {
        return s != null && s.endsWith("\r") ? s.substring(0, s.length() - 1) : s;
    }

    private static int parseIntSafe(String s, int def) {
        if (s == null) return def;
        try {
            return Integer.parseInt(s.trim());
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static double parseDoubleSafe(String s, double def) {
        if (s == null) return def;
        try {
            return Double.parseDouble(s.trim());
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static double parseFloatPrefix(String s) {
        if (s == null) return 0;
        Matcher m = Pattern.compile("^\\s*([\\d.]+)").matcher(s);
        if (!m.find()) return 0;
        return parseDoubleSafe(m.group(1), 0);
    }

    private static String formatDur(double dur) {
        if (Double.isNaN(dur) || Double.isInfinite(dur)) return "0.000";
        return String.format(Locale.ROOT, "%.3f", dur);
    }
}
