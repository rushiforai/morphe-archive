package app.patchlab.music.aidj;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Retrieves 100% REAL, verified YouTube Music track candidates (never fabricated by LLMs)
 * from YouTube Music's public WEB_REMIX search & radio/next endpoints plus local history/queue.
 */
public final class MusicCandidateRetrieval {

    public static final class CandidateTrack {
        public final String candidateId; // e.g. "cand_01" assigned per planning cycle
        public final String videoId;     // verified 11-char YouTube Music videoId
        public final String title;
        public final String artist;
        public final String source;      // "ytm_search", "ytm_radio", "history_favorite", "history_throwback", "queue"
        public final boolean isDiscovery;

        public CandidateTrack(String candidateId, String videoId, String title, String artist, String source, boolean isDiscovery) {
            this.candidateId = candidateId;
            this.videoId = videoId;
            this.title = title;
            this.artist = artist;
            this.source = source;
            this.isDiscovery = isDiscovery;
        }

        public JSONObject toCompactJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("id", candidateId);
                o.put("title", title);
                o.put("artist", artist);
                o.put("source", source);
                o.put("is_new", isDiscovery);
            } catch (Throwable ignored) {}
            return o;
        }
    }

    private static final String YTM_SEARCH_URL = "https://music.youtube.com/youtubei/v1/search?prettyPrint=false";
    private static final String YTM_NEXT_URL = "https://music.youtube.com/youtubei/v1/next?prettyPrint=false";
    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{11}$");
    private static final long CACHE_TTL_MS = 25L * 60L * 1000L;

    private static final class CachedList {
        final long ts;
        final List<CandidateTrack> items;
        CachedList(List<CandidateTrack> items) { this.ts = System.currentTimeMillis(); this.items = items; }
    }

    private final Map<String, CachedList> searchCache = new LinkedHashMap<String, CachedList>(24, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, CachedList> eldest) { return size() > 24; }
    };

    public static boolean isValidVideoId(String id) {
        return id != null && VIDEO_ID_PATTERN.matcher(id).matches();
    }

    /**
     * Searches real YouTube Music songs using WEB_REMIX InnerTube client.
     */
    public List<CandidateTrack> searchSongs(String query, int maxResults, ListeningProfileEngine profile) {
        String cleanQ = DjSecurity.sanitizeMetadata(query, 80);
        if (cleanQ.isEmpty()) return new ArrayList<>();
        String cacheKey = "s:" + cleanQ.toLowerCase(java.util.Locale.ROOT);
        synchronized (searchCache) {
            CachedList hit = searchCache.get(cacheKey);
            if (hit != null && (System.currentTimeMillis() - hit.ts) < CACHE_TTL_MS) {
                return new ArrayList<>(hit.items);
            }
        }

        List<CandidateTrack> out = new ArrayList<>();
        HttpURLConnection conn = null;
        try {
            JSONObject body = new JSONObject();
            body.put("context", buildAndroidMusicContext());
            body.put("query", cleanQ);
            // Songs filter param in YTM InnerTube
            body.put("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV");

            conn = (HttpURLConnection) new URL(YTM_SEARCH_URL).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(9000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Safari/537.36");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (conn.getResponseCode() != 200) return out;
            String resp = readAll(conn);
            extractTracksFromInnerTubeJson(resp, "ytm_search", maxResults, profile, out);
            if (!out.isEmpty()) {
                synchronized (searchCache) { searchCache.put(cacheKey, new CachedList(out)); }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        return out;
    }

    /**
     * Fetches real YouTube Music radio/related songs for a verified videoId via /youtubei/v1/next.
     */
    public List<CandidateTrack> fetchRelatedRadio(String seedVideoId, int maxResults, ListeningProfileEngine profile) {
        if (!isValidVideoId(seedVideoId)) return new ArrayList<>();
        String cacheKey = "r:" + seedVideoId;
        synchronized (searchCache) {
            CachedList hit = searchCache.get(cacheKey);
            if (hit != null && (System.currentTimeMillis() - hit.ts) < CACHE_TTL_MS) {
                return new ArrayList<>(hit.items);
            }
        }
        List<CandidateTrack> out = new ArrayList<>();
        HttpURLConnection conn = null;
        try {
            JSONObject body = new JSONObject();
            body.put("context", buildAndroidMusicContext());
            body.put("videoId", seedVideoId);
            body.put("playlistId", "RDAMVM" + seedVideoId);
            body.put("isAudioOnly", true);

            conn = (HttpURLConnection) new URL(YTM_NEXT_URL).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(9000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Safari/537.36");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (conn.getResponseCode() != 200) return out;
            String resp = readAll(conn);
            extractTracksFromInnerTubeJson(resp, "ytm_radio", maxResults, profile, out);
            if (!out.isEmpty()) {
                synchronized (searchCache) { searchCache.put(cacheKey, new CachedList(out)); }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        return out;
    }

    private static JSONObject buildAndroidMusicContext() throws Exception {
        return new JSONObject().put("client", new JSONObject()
                .put("clientName", "WEB_REMIX")
                .put("clientVersion", "1.20250303.01.00")
                .put("hl", "es")
                .put("gl", "US"));
    }

    /**
     * Walks InnerTube JSON safely extracting verified 11-char videoId + title + artist pairs.
     */
    public static void extractTracksFromInnerTubeJson(
            String jsonStr, String source, int maxResults,
            ListeningProfileEngine profile, List<CandidateTrack> out
    ) {
        if (jsonStr == null || jsonStr.isEmpty()) return;
        try {
            JSONObject root = new JSONObject(jsonStr);
            java.util.Set<String> seen = new java.util.HashSet<>();
            walkJson(root, source, maxResults, profile, seen, out);
        } catch (Throwable ignored) {}
    }

    private static void walkJson(
            Object node, String source, int maxResults,
            ListeningProfileEngine profile, java.util.Set<String> seen, List<CandidateTrack> out
    ) {
        if (node == null || out.size() >= maxResults) return;
        if (node instanceof JSONObject) {
            JSONObject o = (JSONObject) node;
            // Pattern A: playlistPanelVideoRenderer (from /next radio)
            if (o.has("videoId") && o.has("title")) {
                String vid = o.optString("videoId", "");
                if (isValidVideoId(vid) && !seen.contains(vid)) {
                    String title = extractRunsText(o.optJSONObject("title"));
                    String artist = extractRunsText(o.optJSONObject("longBylineText"));
                    if (artist.isEmpty()) artist = extractRunsText(o.optJSONObject("shortBylineText"));
                    int bullet = artist.indexOf('\u2022');
                    if (bullet > 0) artist = artist.substring(0, bullet).trim();
                    title = DjSecurity.sanitizeMetadata(title, 100);
                    artist = DjSecurity.sanitizeMetadata(artist, 80);
                    if (!title.isEmpty()) {
                        seen.add(vid);
                        boolean isNew = profile == null || !profile.hasHeardTrack(vid, title, artist);
                        out.add(new CandidateTrack("", vid, title, artist, source, isNew));
                    }
                }
            }
            // Pattern B: musicResponsiveListItemRenderer (from /search)
            if (o.has("flexColumns") && o.has("overlay")) {
                String vid = findNestedVideoId(o);
                if (isValidVideoId(vid) && !seen.contains(vid)) {
                    JSONArray cols = o.optJSONArray("flexColumns");
                    String title = cols != null && cols.length() > 0 ? extractFlexColumnText(cols.optJSONObject(0)) : "";
                    String artist = cols != null && cols.length() > 1 ? extractFlexColumnText(cols.optJSONObject(1)) : "";
                    int bullet = artist.indexOf('\u2022');
                    if (bullet > 0) artist = artist.substring(0, bullet).trim();
                    title = DjSecurity.sanitizeMetadata(title, 100);
                    artist = DjSecurity.sanitizeMetadata(artist, 80);
                    if (!title.isEmpty()) {
                        seen.add(vid);
                        boolean isNew = profile == null || !profile.hasHeardTrack(vid, title, artist);
                        out.add(new CandidateTrack("", vid, title, artist, source, isNew));
                    }
                }
            }
            java.util.Iterator<String> it = o.keys();
            while (it.hasNext() && out.size() < maxResults) {
                walkJson(o.opt(it.next()), source, maxResults, profile, seen, out);
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length() && out.size() < maxResults; i++) {
                walkJson(arr.opt(i), source, maxResults, profile, seen, out);
            }
        }
    }

    private static String findNestedVideoId(JSONObject obj) {
        Matcher m = Pattern.compile("\"videoId\"\\s*:\\s*\"([A-Za-z0-9_-]{11})\"").matcher(obj.toString());
        return m.find() ? m.group(1) : "";
    }

    private static String extractFlexColumnText(JSONObject col) {
        if (col == null) return "";
        JSONObject r = col.optJSONObject("musicResponsiveListItemFlexColumnRenderer");
        if (r == null) return "";
        return extractRunsText(r.optJSONObject("text"));
    }

    private static String extractRunsText(JSONObject obj) {
        if (obj == null) return "";
        if (obj.has("simpleText")) return obj.optString("simpleText", "");
        JSONArray runs = obj.optJSONArray("runs");
        if (runs == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < runs.length(); i++) {
            JSONObject r = runs.optJSONObject(i);
            if (r != null) sb.append(r.optString("text", ""));
        }
        return sb.toString().trim();
    }

    private static String readAll(HttpURLConnection conn) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            char[] buf = new char[8192];
            int n;
            int total = 0;
            while ((n = br.read(buf)) != -1 && total < 1_500_000) {
                sb.append(buf, 0, n);
                total += n;
            }
        }
        return sb.toString();
    }
}
