package io.github.osamudazai666.skipintro;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fetches skip times for a video from AniSkip and TheIntroDB, in the background, once per video.
 * Same sources and merge rules as resolveSegments() in skip-intro.plugin.js.
 */
final class Lookup {
    private static final String ANISKIP_API = "https://api.aniskip.com/v2";
    private static final String TIDB_API = "https://api.theintrodb.org/v4";
    private static final double ANISKIP_LENGTH_TOLERANCE_S = 30;
    private static final double MIN_SEGMENT_S = 3;
    /** Wait this long for the core to report the file length before looking up without it. */
    private static final long WAIT_FOR_DURATION_MS = 8000;
    private static final long RETRY_AFTER_ERROR_MS = 60000;
    /** The rate limits clear after about 10 seconds. */
    private static final long RATE_LIMIT_WAIT_MS = 12000;
    /** A file length that differs more than this from the one used before needs a new lookup. */
    static final long SAME_DURATION_MS = 2000;

    /** Times in milliseconds; -1 when absent. */
    static final class Times {
        long introStartMs = -1, introEndMs = -1, outroStartMs = -1, outroEndMs = -1, durationMs;
        long recapStartMs = -1, recapEndMs = -1, previewStartMs = -1, previewEndMs = -1;
        /** The intro range is a recap ("previously on"), with no opening after it. */
        boolean introIsRecap;
        boolean matchedIntro, matchedCredits;
        /** A source failed, so look again after this time, which may find more; 0 when all answered. */
        long retryAfterMs;
        String source = "";

        Times() {}

        Times(Times other) {
            durationMs = other.durationMs;
            introStartMs = other.introStartMs;
            introEndMs = other.introEndMs;
            introIsRecap = other.introIsRecap;
            matchedIntro = other.matchedIntro;
            matchedCredits = other.matchedCredits;
            outroStartMs = other.outroStartMs;
            outroEndMs = other.outroEndMs;
            recapStartMs = other.recapStartMs;
            recapEndMs = other.recapEndMs;
            previewStartMs = other.previewStartMs;
            previewEndMs = other.previewEndMs;
            retryAfterMs = other.retryAfterMs;
            source = other.source;
        }

        boolean isEmpty() {
            return introStartMs < 0 && outroStartMs < 0 && previewStartMs < 0;
        }

        int typeAt(long position, long duration) {
            if (position < 0 || duration <= 0 || Math.abs(durationMs - duration) > SAME_DURATION_MS) return -1;
            if (recapStartMs >= 0 && position >= recapStartMs && position < recapEndMs - 500
                && recapEndMs <= duration) return SegmentActions.RECAP;
            if (introStartMs >= 0 && position >= introStartMs && position < introEndMs - 500
                && introEndMs <= duration) return introIsRecap ? SegmentActions.RECAP : SegmentActions.INTRO;
            if (outroStartMs >= 0 && position >= outroStartMs && position < outroEndMs - 500
                && outroEndMs <= duration) return SegmentActions.CREDITS;
            if (previewStartMs >= 0 && position >= previewStartMs && position < previewEndMs - 500
                && previewEndMs <= duration) return SegmentActions.PREVIEW;
            return -1;
        }

        long target(int type) {
            switch (type) {
                case SegmentActions.INTRO: return introEndMs;
                case SegmentActions.RECAP: return introIsRecap ? introEndMs : recapEndMs;
                case SegmentActions.CREDITS: return outroEndMs;
                case SegmentActions.PREVIEW: return previewEndMs;
                default: return -1;
            }
        }

        @Override
        public String toString() {
            return "intro " + introStartMs + "-" + introEndMs + " outro " + outroStartMs + " (" + source + ")";
        }
    }

    static final class Segment {
        final String type;
        final double start, end;
        final String source;
        /** How many people submitted these times. */
        final int votes;

        Segment(String type, double start, double end, String source, int votes) {
            this.type = type;
            this.start = start;
            this.end = end;
            this.source = source;
            this.votes = votes;
        }

        boolean isLate() {
            return type.equals("outro") || type.equals("preview");
        }

        /** Credits and previews belong in the second half of the file, intros and recaps in the first. */
        boolean isPlausible(double duration) {
            if (duration <= 0) return !isLate() || start >= 1;
            return isLate() == (start >= duration / 2);
        }
    }

    private static final class RateLimited extends java.io.IOException {
        RateLimited(String url) {
            super("rate limited by " + url);
        }
    }

    private interface Source {
        List<Segment> fetch() throws Exception;
    }

    private static final Map<String, Times> results = new ConcurrentHashMap<>();
    private static final Map<String, Long> pending = new ConcurrentHashMap<>();
    private static final Map<String, Long> firstSeen = new ConcurrentHashMap<>();
    private static final Map<String, Long> retryAt = new ConcurrentHashMap<>();
    private static final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SkipIntro-lookup");
        t.setDaemon(true);
        return t;
    });

    private Lookup() {
    }

    static Times get(String key) {
        if (key == null) return null;
        Times t = AudioScan.apply(key, results.get(key));
        return t == null || t.isEmpty() ? null : t;
    }

    /** Starts a lookup for this video if none was made yet. Cheap; called for every player state. */
    static void request(PlayerInfo info) {
        final String key = info.key();
        if (pending.containsKey(key)) return;
        // The length can be missing at first, or be the one of a release that was watched before.
        Times known = results.get(key);
        if (known != null && Math.abs(info.durationMs - known.durationMs) <= SAME_DURATION_MS)
            AudioScan.request(info, known);
        if (known != null && known.retryAfterMs == 0
            && (info.durationMs <= 0 || Math.abs(info.durationMs - known.durationMs) <= SAME_DURATION_MS)) return;
        long now = System.currentTimeMillis();
        Long retry = retryAt.get(key);
        if (retry != null && now < retry) return;

        // The core reports the file length a moment after playback starts; AniSkip uses it to
        // pick times recorded on a release of the same length.
        Long seen = firstSeen.get(key);
        if (seen == null) {
            firstSeen.put(key, now);
            seen = now;
        }
        if ((info.durationMs <= 0 || info.streamUrl == null) && now - seen < WAIT_FOR_DURATION_MS) return;

        pending.put(key, now);
        final long durationMs = info.durationMs;
        executor.execute(() -> {
            try {
                Times t = resolve(info, durationMs);
                // An incomplete answer must not replace times that were found before.
                if (t.retryAfterMs == 0 || known == null || known.isEmpty()) results.put(key, t);
                if (t.retryAfterMs > 0) retryAt.put(key, System.currentTimeMillis() + t.retryAfterMs);
                else retryAt.remove(key);
                AudioScan.request(info, results.get(key));
            } catch (Throwable e) {
                retryAt.put(key, System.currentTimeMillis() + RETRY_AFTER_ERROR_MS);
                Log.w(SkipIntro.TAG, "lookup failed for " + info.videoId, e);
            } finally {
                pending.remove(key);
            }
        });
    }

    private static Times resolve(PlayerInfo info, long durationMs) throws Exception {
        VideoId q = VideoId.parse(info);
        double duration = durationMs / 1000.0;

        Chapters chapters = duration > 0 ? Chapters.fetch(info.streamUrl) : new Chapters();
        List<List<Segment>> lists = new ArrayList<>();
        lists.add(chapters.named(duration));
        Times local = toTimes(merge(lists, duration), durationMs);
        if ("local".equals(info.videoId) || (local.introStartMs >= 0 && local.outroStartMs >= 0)) return local;
        // Make the opening available while slower catalog lookups fill any gaps.
        if (!local.isEmpty()) results.putIfAbsent(info.key(), local);

        Map<String, Object> tidbParams = null;
        if (q.imdb != null) {
            tidbParams = new HashMap<>();
            tidbParams.put("imdb_id", q.imdb);
        } else if (q.tmdb > 0) {
            tidbParams = new HashMap<>();
            tidbParams.put("tmdb_id", q.tmdb);
        }
        if (tidbParams != null && q.isSeries()) {
            tidbParams.put("season", q.season);
            tidbParams.put("episode", q.episode);
        }

        // One source that fails must not hide what the others know.
        List<Exception> errors = new ArrayList<>();
        List<Segment> tidb = new ArrayList<>();
        if (tidbParams != null) {
            final Map<String, Object> p = tidbParams;
            tidb = fetch(() -> fetchTheIntroDB(p, duration), errors);
        }

        List<Segment> ani = new ArrayList<>();
        AnimeMap map = q.imdb != null || q.kitsu > 0 || q.mal > 0 || q.anilist > 0 ? AnimeMap.get() : null;
        AnimeMap.Match anime = map != null ? map.resolve(q) : null;
        if (anime == null && q.mal > 0) {
            anime = new AnimeMap.Match();
            anime.mal = q.mal;
            anime.ep = q.episode > 0 ? q.episode : 1;
        }
        if (anime != null && anime.mal > 0 && anime.ep > 0) {
            final AnimeMap.Match a = anime;
            ani = fetch(() -> fetchAniSkip(a.mal, a.ep, duration), errors);
        }
        if (tidbParams == null && anime != null && anime.tvdb > 0) {
            Map<String, Object> p = new HashMap<>();
            p.put("tvdb_id", anime.tvdb);
            p.put("season", anime.tvdbSeason);
            p.put("episode", anime.tvdbEpisode);
            tidb = fetch(() -> fetchTheIntroDB(p, duration), errors);
        }
        if (!tidb.isEmpty() && duration > 0) tidb = Chapters.align(tidb, chapters.starts(), duration);

        lists.add(ani);
        lists.add(tidb);
        Times t = toTimes(merge(lists, duration), durationMs);
        for (Exception e : errors) {
            t.retryAfterMs = Math.max(t.retryAfterMs, e instanceof RateLimited ? RATE_LIMIT_WAIT_MS : RETRY_AFTER_ERROR_MS);
        }
        return t;
    }

    private static List<Segment> fetch(Source source, List<Exception> errors) {
        try {
            return source.fetch();
        } catch (Exception e) {
            Log.w(SkipIntro.TAG, "source failed", e);
            errors.add(e);
            return new ArrayList<>();
        }
    }

    private static List<Segment> fetchAniSkip(int mal, int ep, double duration) throws Exception {
        String base = ANISKIP_API + "/skip-times/" + mal + "/" + ep
            + "?types=op&types=ed&types=mixed-op&types=mixed-ed&types=recap&episodeLength=";
        JSONArray results = null;
        if (duration > 0) {
            JSONObject json = json(base + String.format(Locale.ROOT, "%.3f", duration), true);
            if (json != null && json.optBoolean("found")) results = json.optJSONArray("results");
        }
        boolean filterLength = false;
        if (results == null || results.length() == 0) {
            JSONObject json = json(base + "0", true);
            results = json != null && json.optBoolean("found") ? json.optJSONArray("results") : null;
            filterLength = duration > 0;
        }
        List<Segment> out = new ArrayList<>();
        if (results == null) return out;

        // Best result per type: plain op/ed before mixed, then the closest episode length.
        Map<String, JSONObject> best = new HashMap<>();
        Map<String, Double> bestScore = new HashMap<>();
        for (int i = 0; i < results.length(); i++) {
            JSONObject r = results.optJSONObject(i);
            if (r == null) continue;
            String skipType = r.optString("skipType");
            String type = aniSkipType(skipType);
            JSONObject interval = r.optJSONObject("interval");
            if (type == null || interval == null) continue;
            double len = r.optDouble("episodeLength", 0);
            if (filterLength && len > 0 && Math.abs(len - duration) > ANISKIP_LENGTH_TOLERANCE_S) continue;
            double score = (skipType.startsWith("mixed") ? 1000 : 0) + (len > 0 && duration > 0 ? Math.abs(len - duration) : 500);
            Double prev = bestScore.get(type);
            if (prev == null || score < prev) {
                bestScore.put(type, score);
                best.put(type, r);
            }
        }
        for (Map.Entry<String, JSONObject> e : best.entrySet()) {
            JSONObject interval = e.getValue().getJSONObject("interval");
            out.add(new Segment(e.getKey(), interval.getDouble("startTime"), interval.getDouble("endTime"), "AniSkip", 1));
        }
        return out;
    }

    private static String aniSkipType(String skipType) {
        switch (skipType) {
            case "op":
            case "mixed-op":
                return "intro";
            case "ed":
            case "mixed-ed":
                return "outro";
            case "recap":
                return "recap";
            default:
                return null;
        }
    }

    private static List<Segment> fetchTheIntroDB(Map<String, Object> params, double duration) throws Exception {
        // "details" adds submission_count.
        StringBuilder url = new StringBuilder(TIDB_API).append("/media?details=true");
        for (Map.Entry<String, Object> e : params.entrySet()) {
            url.append('&').append(e.getKey()).append('=').append(URLEncoder.encode(String.valueOf(e.getValue()), "UTF-8"));
        }
        if (duration > 0) url.append("&duration_ms=").append(Math.round(duration * 1000));

        List<Segment> out = new ArrayList<>();
        JSONObject json = json(url.toString(), false);
        if (json == null) return out;
        String[][] fields = {{"intro", "intro"}, {"recap", "recap"}, {"credits", "outro"}, {"preview", "preview"}};
        for (String[] f : fields) {
            JSONArray arr = json.optJSONArray(f[0]);
            if (arr == null) continue;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject s = arr.optJSONObject(i);
                if (s == null) continue;
                double start = s.isNull("start_ms") ? 0 : s.optDouble("start_ms", 0) / 1000.0;
                double end;
                if (s.isNull("end_ms") || !s.has("end_ms")) {
                    // Open-ended credits run to the end of the file. Without a length, keep the start only.
                    end = duration > 0 ? duration : start + 60;
                } else {
                    end = s.optDouble("end_ms", 0) / 1000.0;
                }
                if (start == 0 && end == 0) continue;
                out.add(new Segment(f[1], start, end, "TheIntroDB", Math.max(1, s.optInt("submission_count", 1))));
            }
        }
        return out;
    }

    /** GETs JSON. AniSkip answers 404 when it has nothing, which is not an error. */
    private static JSONObject json(String url, boolean notFoundIsEmpty) throws Exception {
        Http.Response res = Http.get(url, 10000);
        if (res.status == 429) throw new RateLimited(url);
        if (res.status == 200) return new JSONObject(res.body);
        if (res.status == 404 || res.status == 204) return null;
        if (notFoundIsEmpty && res.status < 500) return null;
        throw new java.io.IOException("HTTP " + res.status + " for " + url);
    }

    /** One segment per type: the first source that has it, and there the entry with the most votes. */
    static Map<String, Segment> merge(List<List<Segment>> lists, double duration) {
        Map<String, Segment> chosen = new HashMap<>();
        for (List<Segment> list : lists) {
            Map<String, Segment> best = new HashMap<>();
            for (Segment s : list) {
                if (chosen.containsKey(s.type) || !s.isPlausible(duration)) continue;
                Segment prev = best.get(s.type);
                if (prev != null && prev.votes >= s.votes) continue;
                double start = Math.max(0, s.start);
                double end = Math.max(0, s.end);
                if (duration > 0) {
                    start = Math.min(start, duration);
                    end = Math.min(end, duration);
                }
                if (end - start < MIN_SEGMENT_S) continue;
                best.put(s.type, new Segment(s.type, start, end, s.source, s.votes));
            }
            chosen.putAll(best);
        }
        return chosen;
    }

    /**
     * Stremio's player has one intro range and one credits start. A recap right before the opening
     * becomes part of the intro, so one press skips both. Without an opening, the recap is the intro.
     */
    static Times toTimes(Map<String, Segment> segs, long durationMs) {
        Times t = new Times();
        t.durationMs = durationMs;
        Segment intro = segs.get("intro");
        Segment recap = segs.get("recap");
        Segment outro = segs.get("outro");
        Segment preview = segs.get("preview");
        StringBuilder source = new StringBuilder();

        double start = -1, end = -1;
        if (intro != null) {
            start = intro.start;
            end = intro.end;
            source.append(intro.source);
            if (recap != null && recap.start < intro.start && recap.end <= intro.start + 1) {
                if (intro.start - recap.end <= 5 && SegmentActions.joinRecap()) start = recap.start;
                else {
                    t.recapStartMs = Math.round(recap.start * 1000);
                    t.recapEndMs = Math.round(Math.min(recap.end, intro.start) * 1000);
                }
            }
        } else if (recap != null) {
            start = recap.start;
            end = recap.end;
            t.introIsRecap = true;
            source.append(recap.source);
        }
        if (start >= 0) {
            t.introStartMs = Math.round(start * 1000);
            t.introEndMs = Math.round(end * 1000);
        }
        if (preview != null) {
            t.previewStartMs = Math.round(preview.start * 1000);
            t.previewEndMs = Math.round(preview.end * 1000);
        }
        if (outro != null) {
            t.outroStartMs = Math.round(outro.start * 1000);
            t.outroEndMs = Math.round(outro.end * 1000);
            if (t.previewStartMs > t.outroStartMs) t.outroEndMs = Math.min(t.outroEndMs, t.previewStartMs);
            if (source.length() > 0 && !source.toString().equals(outro.source)) source.append(" + ");
            if (!source.toString().equals(outro.source)) source.append(outro.source);
        }
        t.source = source.toString();
        return t;
    }
}
