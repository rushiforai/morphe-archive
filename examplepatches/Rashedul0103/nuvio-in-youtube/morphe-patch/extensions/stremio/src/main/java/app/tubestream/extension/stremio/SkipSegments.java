package app.tubestream.extension.stremio;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Intro, recap and outro times from IntroDB and AniSkip. No Android types. */
final class SkipSegments {
    static final class Segment {
        final String label;   // "intro", "recap" or "outro"
        final long startMs;
        final long endMs;     // -1 when it runs to the end of the video

        Segment(String label, long startMs, long endMs) {
            this.label = label;
            this.startMs = startMs;
            this.endMs = endMs;
        }
    }

    /** Which video to ask about. */
    static final class Target {
        String imdb;          // "tt..."
        String animeSite;     // "mal" or "kitsu"
        String animeId;
        int season = -1;
        int episode = -1;
        boolean movie;
    }

    private SkipSegments() {}

    /** Reads ids such as "tt123:2:5", "kitsu:44:3" or "tmdb:9:1:4" (with imdbHint). Null if unusable. */
    static Target target(String videoId, String type, String imdbHint) {
        if (videoId == null) return null;
        String[] p = videoId.split(":");
        Target t = new Target();
        t.movie = "movie".equals(type);
        if (p.length >= 2 && (p[0].equals("kitsu") || p[0].equals("mal"))) {
            t.animeSite = p[0];
            t.animeId = p[1];
            t.episode = p.length >= 3 ? number(p[p.length - 1]) : 1;
            return number(t.animeId) >= 0 && t.episode >= 0 ? t : null;
        }
        if (p[0].matches("tt\\d+")) t.imdb = p[0];
        else if (imdbHint != null && imdbHint.matches("tt\\d+")) t.imdb = imdbHint;
        else return null;
        if (t.movie) return t;
        if (p.length < 3) return null;
        t.season = number(p[p.length - 2]);
        t.episode = number(p[p.length - 1]);
        return t.season >= 0 && t.episode >= 0 ? t : null;
    }

    static String introDbUrl(Target t) {
        String base = "https://api.introdb.app/segments?imdb_id=" + t.imdb;
        return t.movie ? base + "&is_movie=true" : base + "&season=" + t.season + "&episode=" + t.episode;
    }

    static String aniSkipUrl(String malId, int episode, long durationMs) {
        return "https://api.aniskip.com/v2/skip-times/" + malId + "/" + episode
            + "?types[]=op&types[]=ed&types[]=mixed-op&types[]=mixed-ed&types[]=recap&episodeLength="
            + Math.max(0L, durationMs / 1000L);
    }

    static List<Segment> parseIntroDb(JSONObject root) {
        List<Segment> out = new ArrayList<>();
        if (root == null) return out;
        for (String key : new String[]{"recap", "intro", "outro"}) {
            JSONObject s = root.optJSONObject(key);
            if (s == null) continue;
            add(out, key, millis(s, "start_ms", "start_sec"), millis(s, "end_ms", "end_sec"));
        }
        return out;
    }

    static List<Segment> parseAniSkip(JSONObject root) {
        List<Segment> out = new ArrayList<>();
        JSONArray results = root != null ? root.optJSONArray("results") : null;
        for (int i = 0; results != null && i < results.length(); i++) {
            JSONObject r = results.optJSONObject(i);
            JSONObject in = r != null ? r.optJSONObject("interval") : null;
            if (in == null) continue;
            String kind = r.optString("skipType", "");
            String label = kind.endsWith("op") ? "intro" : kind.endsWith("ed") ? "outro"
                : kind.equals("recap") ? "recap" : null;
            if (label == null) continue;
            add(out, label, Math.round(in.optDouble("startTime", -1) * 1000),
                Math.round(in.optDouble("endTime", -1) * 1000));
        }
        return out;
    }

    /** The segment to offer at this position; the last second is not worth a button. */
    static Segment at(List<Segment> list, long positionMs, long durationMs) {
        for (Segment s : list) {
            long end = s.endMs < 0 ? durationMs : s.endMs;
            if (positionMs >= s.startMs && positionMs < end - 1000L) return s;
        }
        return null;
    }

    private static void add(List<Segment> out, String label, long start, long end) {
        if (label.equals("intro") || label.equals("recap")) {
            // A missing start means "from the beginning"; a missing end cannot be skipped
            if (end <= 0) return;
            start = Math.max(0L, start);
        } else {
            if (start <= 0) return;
            if (end <= 0) end = -1;
        }
        if (end < 0 || end > start) out.add(new Segment(label, start, end));
    }

    private static long millis(JSONObject s, String msKey, String secKey) {
        if (!s.isNull(msKey)) return s.optLong(msKey, -1);
        double sec = s.isNull(secKey) ? -1 : s.optDouble(secKey, -1);
        return sec < 0 ? -1 : Math.round(sec * 1000);
    }

    private static int number(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
