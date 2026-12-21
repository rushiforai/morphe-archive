package cv.nguoiquanli.nqlpatches.extension.soundcloud.lyrics;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LyricsProviders {

    public interface Callback {
        void onResult(LyricsModels.LyricsData data, boolean fromNetworkError);
    }

    private static final int TIMEOUT_MS = 3500;
    private static final long OVERALL_DEADLINE_MS = 8500L;
    private static final String USER_AGENT = "MorpheSoundCloudLyrics/1.0 (Android)";
    private static final Pattern LRC_TS = Pattern.compile("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?]");
    private static final Pattern SINGLE_TS = Pattern.compile("(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?");
    private static final Pattern INLINE_WORD_TAG = Pattern.compile("<\\d{1,3}:\\d{2}(?:[.:]\\d{1,3})?>");

    private static final ExecutorService EXEC = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "morphe-lyrics-net");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<String, List<Callback>> IN_FLIGHT = new ConcurrentHashMap<>();

    public static void fetchAsync(Context ctx, LyricsModels.TrackInfo track, Callback cb) {
        if (track == null || !track.isValid() || cb == null) return;
        final String key = LyricsNormalizer.buildCacheKey(track.artist, track.title);

        LyricsModels.LyricsData cached = LyricsCache.get(ctx, key);
        if (cached != null) {
            MAIN.post(() -> cb.onResult(cached, false));
            return;
        }

        synchronized (IN_FLIGHT) {
            List<Callback> waiters = IN_FLIGHT.get(key);
            if (waiters != null) {
                waiters.add(cb);
                return;
            }
            List<Callback> list = new ArrayList<>();
            list.add(cb);
            IN_FLIGHT.put(key, list);
        }

        EXEC.execute(() -> {
            boolean networkError = false;
            LyricsModels.LyricsData result = null;
            try {
                FetchOutcome outcome = fetchFromSources(track);
                result = outcome.data;
                networkError = outcome.networkError;
                if (result != null && result.hasContent()) {
                    LyricsCache.put(ctx, key, result);
                } else if (!networkError) {
                    LyricsModels.LyricsData nf = LyricsModels.LyricsData.notFoundMarker(track.title, track.artist);
                    LyricsCache.put(ctx, key, nf);
                    result = nf;
                }
            } catch (Throwable t) {
                networkError = true;
            }

            List<Callback> notifyList;
            synchronized (IN_FLIGHT) {
                notifyList = IN_FLIGHT.remove(key);
            }
            if (notifyList != null) {
                final LyricsModels.LyricsData finalRes = result;
                final boolean finalErr = networkError;
                MAIN.post(() -> {
                    for (Callback c : notifyList) {
                        c.onResult(finalRes, finalErr);
                    }
                });
            }
        });
    }

    public static void searchManualAsync(
            Context ctx,
            String cacheKey,
            String manualQuery,
            long durationMs,
            Callback cb) {
        if (manualQuery == null || manualQuery.trim().isEmpty() || cb == null) return;
        final String q = manualQuery.trim();
        EXEC.execute(() -> {
            boolean networkError = false;
            LyricsModels.LyricsData found = null;
            try {
                long deadline = android.os.SystemClock.elapsedRealtime() + OVERALL_DEADLINE_MS;
                String[] split = LyricsNormalizer.resolveEffectiveArtistAndTitle("", q);
                String qArtist = split[2].equals("1") ? split[0] : "";
                String qTitle = split[2].equals("1") ? split[1] : q;

                boolean anyResponded = false;
                boolean anyErr = false;
                LyricsModels.LyricsData plainBest = null;

                HttpResult lrSearch = httpGet("https://lrclib.net/api/search?q=" + enc(q));
                if (lrSearch.networkError) anyErr = true;
                else anyResponded = true;

                if (lrSearch.body != null && !lrSearch.body.isEmpty()) {
                    try {
                        JSONArray arr = new JSONArray(lrSearch.body);
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject obj = arr.optJSONObject(i);
                            if (obj == null || obj.optBoolean("instrumental", false)) continue;
                            List<LyricsModels.Line> synced = sanitizeSyncedLines(parseLrc(obj.optString("syncedLyrics", "")));
                            String plain = obj.optString("plainLyrics", "").trim();
                            if (synced.isEmpty() && plain.isEmpty()) continue;
                            double durSec = obj.optDouble("duration", 0.0);
                            long origDurMs = durSec > 0.0 ? Math.round(durSec * 1000.0) : 0L;
                            LyricsModels.LyricsData item = new LyricsModels.LyricsData(
                                    synced,
                                    plain,
                                    obj.optString("trackName", qTitle),
                                    obj.optString("artistName", qArtist),
                                    LyricsModels.Source.LRCLIB.label,
                                    origDurMs);
                            if (item.isSynced()) {
                                found = item;
                                break;
                            }
                            if (plainBest == null) plainBest = item;
                        }
                    } catch (Throwable ignored) {}
                }

                if (found == null && android.os.SystemClock.elapsedRealtime() < deadline) {
                    HttpResult itRes = httpGet("https://itunes.apple.com/search?term=" + enc(q) + "&entity=song&limit=3");
                    if (itRes.networkError) anyErr = true;
                    else anyResponded = true;
                    if (itRes.body != null && !itRes.body.isEmpty()) {
                        try {
                            JSONArray resArr = new JSONObject(itRes.body).optJSONArray("results");
                            if (resArr != null && resArr.length() > 0) {
                                JSONObject item = resArr.optJSONObject(0);
                                long id = item != null ? item.optLong("trackId", 0L) : 0L;
                                long origDurMs = item != null ? item.optLong("trackTimeMillis", 0L) : 0L;
                                if (id > 0L) {
                                    LyricsModels.LyricsData ly = fetchLyricallyById(
                                            String.valueOf(id),
                                            item.optString("trackName", qTitle),
                                            item.optString("artistName", qArtist),
                                            origDurMs);
                                    if (ly != null && ly.hasContent()) {
                                        if (ly.isSynced()) found = ly;
                                        else if (plainBest == null) plainBest = ly;
                                    }
                                }
                            }
                        } catch (Throwable ignored) {}
                    }
                }

                if (found == null) found = plainBest;
                networkError = !anyResponded && anyErr;

                if (found != null && found.hasContent() && cacheKey != null && !cacheKey.isEmpty()) {
                    LyricsCache.put(ctx, cacheKey, found);
                }
            } catch (Throwable t) {
                networkError = true;
            }
            final LyricsModels.LyricsData res = found;
            final boolean err = networkError;
            MAIN.post(() -> cb.onResult(res, err));
        });
    }

    private static final class FetchOutcome {
        final LyricsModels.LyricsData data;
        final boolean networkError;

        FetchOutcome(LyricsModels.LyricsData data, boolean networkError) {
            this.data = data;
            this.networkError = networkError;
        }
    }

    private static FetchOutcome fetchFromSources(LyricsModels.TrackInfo track) {
        long deadline = android.os.SystemClock.elapsedRealtime() + OVERALL_DEADLINE_MS;
        boolean speedModified = LyricsNormalizer.isSpeedModifiedTitle(track.title);
        List<LyricsNormalizer.SearchCandidate> candidates =
                LyricsNormalizer.buildSearchCandidates(track.artist, track.title);

        boolean anyServerResponded = false;
        boolean anyNetworkError = false;
        LyricsModels.LyricsData plainFallback = null;

        int lrclibTries = Math.min(candidates.size(), 3);
        for (int i = 0; i < lrclibTries; i++) {
            if (android.os.SystemClock.elapsedRealtime() > deadline) break;
            LyricsNormalizer.SearchCandidate cand = candidates.get(i);

            if (!speedModified) {
                HttpResult exact = queryLrclibGet(cand, track.durationMs);
                if (exact.networkError) anyNetworkError = true;
                else anyServerResponded = true;

                LyricsModels.LyricsData parsed = parseLrclibObject(exact.body, cand, track.durationMs, true, false);
                if (parsed != null) {
                    if (parsed.isSynced()) return new FetchOutcome(parsed, false);
                    if (plainFallback == null) plainFallback = parsed;
                }
            }

            if (android.os.SystemClock.elapsedRealtime() > deadline) break;
            HttpResult search = queryLrclibSearch(cand);
            if (search.networkError) anyNetworkError = true;
            else anyServerResponded = true;

            LyricsModels.LyricsData bestSearch = parseLrclibArray(search.body, cand, track.durationMs, speedModified);
            if (bestSearch != null) {
                if (bestSearch.isSynced()) return new FetchOutcome(bestSearch, false);
                if (plainFallback == null) plainFallback = bestSearch;
            }
        }

        int lyrTries = Math.min(candidates.size(), 2);
        for (int i = 0; i < lyrTries; i++) {
            if (android.os.SystemClock.elapsedRealtime() > deadline) break;
            LyricsNormalizer.SearchCandidate cand = candidates.get(i);
            HttpResult lyRes = queryLyrically(cand, track.durationMs, speedModified);
            if (lyRes.networkError) anyNetworkError = true;
            else anyServerResponded = true;

            if (lyRes.data != null && lyRes.data.hasContent()) {
                if (lyRes.data.isSynced()) return new FetchOutcome(lyRes.data, false);
                if (plainFallback == null) plainFallback = lyRes.data;
            }
        }

        if (plainFallback != null) {
            return new FetchOutcome(plainFallback, false);
        }

        boolean onlyNetworkFailure = !anyServerResponded && anyNetworkError;
        return new FetchOutcome(null, onlyNetworkFailure);
    }

    // ---------------------------------------------------------------- LRCLIB

    private static HttpResult queryLrclibGet(LyricsNormalizer.SearchCandidate cand, long durationMs) {
        if (cand.artist.isEmpty() || cand.title.isEmpty()) return HttpResult.empty();
        try {
            StringBuilder url = new StringBuilder("https://lrclib.net/api/get?track_name=")
                    .append(enc(cand.title))
                    .append("&artist_name=").append(enc(cand.artist));
            if (durationMs > 1000L) {
                url.append("&duration=").append(Math.round(durationMs / 1000.0));
            }
            return httpGet(url.toString());
        } catch (Throwable t) {
            return HttpResult.error();
        }
    }

    private static HttpResult queryLrclibSearch(LyricsNormalizer.SearchCandidate cand) {
        if (cand.title.isEmpty()) return HttpResult.empty();
        try {
            String q = cand.artist.isEmpty() ? cand.title : (cand.artist + " " + cand.title);
            return httpGet("https://lrclib.net/api/search?q=" + enc(q));
        } catch (Throwable t) {
            return HttpResult.error();
        }
    }

    private static LyricsModels.LyricsData parseLrclibArray(
            String body, LyricsNormalizer.SearchCandidate cand, long durationMs, boolean allowSpeedMismatch) {
        if (body == null || body.isEmpty()) return null;
        try {
            JSONArray arr = new JSONArray(body);
            LyricsModels.LyricsData plainBest = null;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                LyricsModels.LyricsData data = parseLrclibJson(obj, cand, durationMs, false, allowSpeedMismatch);
                if (data == null) continue;
                if (data.isSynced()) return data;
                if (plainBest == null) plainBest = data;
            }
            return plainBest;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static LyricsModels.LyricsData parseLrclibObject(
            String body, LyricsNormalizer.SearchCandidate cand, long durationMs, boolean trustedExact, boolean allowSpeedMismatch) {
        if (body == null || body.isEmpty()) return null;
        try {
            return parseLrclibJson(new JSONObject(body), cand, durationMs, trustedExact, allowSpeedMismatch);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static LyricsModels.LyricsData parseLrclibJson(
            JSONObject obj,
            LyricsNormalizer.SearchCandidate cand,
            long durationMs,
            boolean trustedExact,
            boolean allowSpeedMismatch) {
        if (obj.optBoolean("instrumental", false)) return null;
        String tName = obj.optString("trackName", "");
        String aName = obj.optString("artistName", "");
        double durSec = obj.optDouble("duration", 0.0);

        if (!LyricsNormalizer.isRelevantMatch(
                cand.artist, cand.title, trustedExact ? 0L : durationMs, aName, tName, durSec, allowSpeedMismatch)) {
            return null;
        }

        List<LyricsModels.Line> synced = sanitizeSyncedLines(parseLrc(obj.optString("syncedLyrics", "")));
        String plain = obj.optString("plainLyrics", "").trim();
        if (synced.isEmpty() && plain.isEmpty()) return null;

        long origDurMs = durSec > 0.0 ? Math.round(durSec * 1000.0) : 0L;
        return new LyricsModels.LyricsData(
                synced,
                plain,
                tName.isEmpty() ? cand.title : tName,
                aName.isEmpty() ? cand.artist : aName,
                LyricsModels.Source.LRCLIB.label,
                origDurMs);
    }

    // ---------------------------------------------------------------- Lyrically (iTunes ID + Paxsenix)

    private static HttpResult queryLyrically(
            LyricsNormalizer.SearchCandidate cand, long durationMs, boolean allowSpeedMismatch) {
        try {
            String term = cand.artist.isEmpty() ? cand.title : (cand.artist + " " + cand.title);
            HttpResult itunesRes = httpGet("https://itunes.apple.com/search?term=" + enc(term) + "&entity=song&limit=5");
            if (itunesRes.networkError) return HttpResult.error();
            if (itunesRes.body == null || itunesRes.body.isEmpty()) return HttpResult.empty();

            JSONArray results = new JSONObject(itunesRes.body).optJSONArray("results");
            if (results == null || results.length() == 0) return HttpResult.empty();

            String bestId = null;
            String bestTitle = cand.title;
            String bestArtist = cand.artist;
            long bestOrigDurMs = 0L;
            for (int i = 0; i < results.length(); i++) {
                JSONObject item = results.optJSONObject(i);
                if (item == null) continue;
                long idNum = item.optLong("trackId", 0L);
                if (idNum <= 0L) continue;
                String name = item.optString("trackName", "");
                String artist = item.optString("artistName", "");
                long durMs = item.optLong("trackTimeMillis", 0L);
                double durSec = durMs / 1000.0;
                if (LyricsNormalizer.isRelevantMatch(
                        cand.artist, cand.title, durationMs, artist, name, durSec, allowSpeedMismatch)) {
                    bestId = String.valueOf(idNum);
                    if (!name.isEmpty()) bestTitle = name;
                    if (!artist.isEmpty()) bestArtist = artist;
                    bestOrigDurMs = durMs;
                    break;
                }
            }
            if (bestId == null) return HttpResult.empty();

            LyricsModels.LyricsData data = fetchLyricallyById(bestId, bestTitle, bestArtist, bestOrigDurMs);
            if (data == null || !data.hasContent()) return HttpResult.empty();
            return new HttpResult(200, null, false, data);
        } catch (Throwable t) {
            return HttpResult.empty();
        }
    }

    private static LyricsModels.LyricsData fetchLyricallyById(
            String id, String bestTitle, String bestArtist, long origDurMs) {
        try {
            HttpResult lyrRes = httpGet("https://lyrics.paxsenix.org/apple-music/lyrics?id=" + enc(id));
            if (lyrRes.networkError || lyrRes.body == null || lyrRes.body.isEmpty()) return null;

            JSONObject root = new JSONObject(lyrRes.body);
            List<LyricsModels.Line> lines = new ArrayList<>();
            StringBuilder plain = new StringBuilder();

            JSONArray content = root.optJSONArray("content");
            if (content != null) {
                for (int i = 0; i < content.length(); i++) {
                    JSONObject row = content.optJSONObject(i);
                    if (row == null) continue;
                    String lineText = extractLyricallyText(row);
                    if (lineText.isEmpty()) continue;
                    if (plain.length() > 0) plain.append('\n');
                    plain.append(lineText);

                    long ts = extractLyricallyTimestampMs(row);
                    if (ts >= 0L) {
                        lines.add(new LyricsModels.Line(ts, lineText));
                    }
                }
            }

            if (lines.isEmpty()) {
                String rawLrc = root.optString("lrc", root.optString("syncedLyrics", ""));
                if (!rawLrc.isEmpty()) lines = parseLrc(rawLrc);
            }
            if (plain.length() == 0) {
                String rawPlain = root.optString("plain", root.optString("lyrics", "")).trim();
                if (!rawPlain.isEmpty()) plain.append(rawPlain);
            }

            // CRITICAL: Apple Music unsynced ("Line") lyrics return timestamp=0 on every row!
            // Reject fake all-zero timestamps so unsynced songs render cleanly as plain lyrics.
            lines = sanitizeSyncedLines(lines);

            if (lines.isEmpty() && plain.length() == 0) return null;
            Collections.sort(lines, Comparator.comparingLong(a -> a.timeMs));

            return new LyricsModels.LyricsData(
                    lines,
                    plain.toString().trim(),
                    bestTitle,
                    bestArtist,
                    LyricsModels.Source.LYRICALLY.label,
                    origDurMs);
        } catch (Throwable t) {
            return null;
        }
    }

    private static long extractLyricallyTimestampMs(JSONObject row) {
        long ts = parseFlexibleTimestamp(row.opt("timestamp"));
        if (ts > 0L) return ts;
        long st = parseFlexibleTimestamp(row.opt("startTime"));
        if (st > 0L) return st;
        long bg = parseFlexibleTimestamp(row.opt("begin"));
        if (bg > 0L) return bg;

        Object textObj = row.opt("text");
        if (textObj instanceof JSONArray) {
            JSONArray words = (JSONArray) textObj;
            for (int i = 0; i < words.length(); i++) {
                JSONObject w = words.optJSONObject(i);
                if (w != null) {
                    long wt = parseFlexibleTimestamp(w.opt("timestamp"));
                    if (wt > 0L) return wt;
                }
            }
        }
        return ts == 0L ? 0L : -1L;
    }

    private static long parseFlexibleTimestamp(Object val) {
        if (val == null || val == JSONObject.NULL) return -1L;
        if (val instanceof Number) {
            return ((Number) val).longValue();
        }
        if (val instanceof String) {
            String s = ((String) val).trim();
            if (s.isEmpty()) return -1L;
            try {
                if (s.indexOf(':') < 0) {
                    return Math.round(Double.parseDouble(s));
                }
            } catch (Throwable ignored) {}
            Matcher m = SINGLE_TS.matcher(s);
            if (m.find()) {
                try {
                    long mins = Long.parseLong(m.group(1));
                    long secs = Long.parseLong(m.group(2));
                    String frac = m.group(3);
                    long ms = 0L;
                    if (frac != null) {
                        if (frac.length() == 1) ms = Long.parseLong(frac) * 100L;
                        else if (frac.length() == 2) ms = Long.parseLong(frac) * 10L;
                        else ms = Long.parseLong(frac.substring(0, 3));
                    }
                    return mins * 60_000L + secs * 1000L + ms;
                } catch (Throwable ignored) {}
            }
        }
        return -1L;
    }

    private static List<LyricsModels.Line> sanitizeSyncedLines(List<LyricsModels.Line> lines) {
        if (lines == null || lines.size() < 3) return Collections.emptyList();
        Set<Long> nonZeroTimes = new HashSet<>();
        for (LyricsModels.Line ln : lines) {
            if (ln.timeMs > 0L) nonZeroTimes.add(ln.timeMs);
        }
        // If fewer than 2 distinct non-zero timestamps exist, it's broken/all-zero [00:00.00]
        if (nonZeroTimes.size() < 2) return Collections.emptyList();
        return lines;
    }

    private static String extractLyricallyText(JSONObject row) {
        Object textObj = row.opt("text");
        if (textObj instanceof String) return ((String) textObj).trim();
        if (textObj instanceof JSONArray) {
            JSONArray words = (JSONArray) textObj;
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < words.length(); j++) {
                JSONObject w = words.optJSONObject(j);
                if (w != null) {
                    String part = w.optString("text", "");
                    if (!part.isEmpty()) sb.append(part);
                    if (!w.optBoolean("part", false) && !part.endsWith(" ")) sb.append(' ');
                }
            }
            return sb.toString().trim();
        }
        return "";
    }

    // ---------------------------------------------------------------- LRC Parser & HTTP

    public static List<LyricsModels.Line> parseLrc(String lrc) {
        List<LyricsModels.Line> out = new ArrayList<>();
        if (lrc == null || lrc.trim().isEmpty()) return out;
        String cleanedLrc = lrc.replace("\uFEFF", "");
        String[] rows = cleanedLrc.split("\\r?\\n");
        for (String row : rows) {
            String trimmed = row.trim();
            if (!trimmed.startsWith("[")) continue;
            Matcher m = LRC_TS.matcher(trimmed);
            List<Long> stamps = new ArrayList<>();
            int pos = 0;
            while (pos < trimmed.length()) {
                while (pos < trimmed.length() && Character.isWhitespace(trimmed.charAt(pos))) pos++;
                if (pos >= trimmed.length() || trimmed.charAt(pos) != '[') break;
                m.region(pos, trimmed.length());
                if (!m.lookingAt()) break;
                try {
                    long mins = Long.parseLong(m.group(1));
                    long secs = Long.parseLong(m.group(2));
                    String frac = m.group(3);
                    long ms = 0L;
                    if (frac != null) {
                        if (frac.length() == 1) ms = Long.parseLong(frac) * 100L;
                        else if (frac.length() == 2) ms = Long.parseLong(frac) * 10L;
                        else ms = Long.parseLong(frac.substring(0, 3));
                    }
                    stamps.add(mins * 60_000L + secs * 1000L + ms);
                    pos = m.end();
                } catch (Throwable ignored) {
                    break;
                }
            }
            if (stamps.isEmpty()) continue;
            String text = INLINE_WORD_TAG.matcher(trimmed.substring(pos)).replaceAll("").trim();
            if (text.isEmpty()) continue;
            for (long t : stamps) out.add(new LyricsModels.Line(t, text));
        }
        Collections.sort(out, Comparator.comparingLong(a -> a.timeMs));
        return out;
    }

    private static String enc(String s) throws Exception {
        return URLEncoder.encode(s, "UTF-8");
    }

    private static HttpResult httpGet(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setRequestProperty("Accept", "application/json");
            int code = conn.getResponseCode();
            if (code == 404) return HttpResult.empty();
            if (code < 200 || code >= 300) return HttpResult.error();

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
            }
            return new HttpResult(code, sb.toString().trim(), false, null);
        } catch (Throwable t) {
            return HttpResult.error();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static final class HttpResult {
        final int code;
        final String body;
        final boolean networkError;
        final LyricsModels.LyricsData data;

        HttpResult(int code, String body, boolean networkError, LyricsModels.LyricsData data) {
            this.code = code;
            this.body = body;
            this.networkError = networkError;
            this.data = data;
        }

        static HttpResult empty() {
            return new HttpResult(404, null, false, null);
        }

        static HttpResult error() {
            return new HttpResult(0, null, true, null);
        }
    }

    private LyricsProviders() {}
}
