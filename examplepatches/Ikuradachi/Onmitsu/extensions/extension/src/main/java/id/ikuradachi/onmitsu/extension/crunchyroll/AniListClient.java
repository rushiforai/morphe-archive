package id.ikuradachi.onmitsu.extension.crunchyroll;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Pure Java client for AniList GraphQL and api.ani.zip lookups.
 * Intended to be called from the single background worker thread.
 */
final class AniListClient {
    static final String API_URL = "https://graphql.anilist.co";
    static final String EPISODES_URL = "https://api.ani.zip/mappings?anilist_id=";
    static final int API_TIMEOUT_MS = 20_000;
    static final int ANIZIP_TIMEOUT_MS = 5_000;
    static final int ANIZIP_MAX_FAILURES = 2;
    static final long ANIZIP_COOLDOWN_MS = TimeUnit.MINUTES.toMillis(5);
    static final long MAX_RETRY_AFTER_MS = TimeUnit.HOURS.toMillis(1);

    private static final String ENTRY_FIELDS = "id episodes format title{userPreferred} "
            + "startDate{year month day}";
    private static final String SCHEDULE_FIELDS = " airingSchedule(perPage:50){nodes{episode airingAt}}";

    /** AniList no longer accepts the token. */
    static final class DisconnectedException extends IOException {
        DisconnectedException() {
            super("AniList token rejected");
        }
    }

    /** AniList asked to wait. */
    static final class RateLimitException extends IOException {
        final long waitMs;

        RateLimitException(long waitMs) {
            super("AniList rate limit, waiting " + waitMs + " ms");
            this.waitMs = waitMs;
        }
    }

    /** Episode or AniList entry no longer exists; retrying cannot succeed. */
    static final class PermanentSyncException extends IOException {
        PermanentSyncException(String message) {
            super(message);
        }
    }

    /** Result of syncing one AniList entry; progress <= 0 means already up to date. */
    static final class SyncResult {
        final String title;
        final int progress;

        SyncResult(String title, int progress) {
            this.title = title;
            this.progress = progress;
        }
    }

    private final String apiUrl;
    private final String episodesUrl;
    private final Supplier<String> tokenSupplier;
    private final int apiTimeoutMs;
    private final int aniZipTimeoutMs;
    private final LongSupplier clock;
    private final BiConsumer<String, Throwable> warn;

    private final Map<String, JSONArray> searches = new HashMap<>();
    private final Map<Integer, String> titles = new HashMap<>();
    private long limitedUntil;
    private int aniZipFailures;
    private long aniZipDisabledUntil;
    private boolean episodeDataMissing;

    AniListClient(String apiUrl, String episodesUrl, Supplier<String> tokenSupplier,
                  int apiTimeoutMs, int aniZipTimeoutMs, LongSupplier clock,
                  BiConsumer<String, Throwable> warn) {
        this.apiUrl = apiUrl;
        this.episodesUrl = episodesUrl;
        this.tokenSupplier = tokenSupplier;
        this.apiTimeoutMs = apiTimeoutMs;
        this.aniZipTimeoutMs = aniZipTimeoutMs;
        this.clock = clock;
        this.warn = warn;
    }

    String fetchViewer(String token) throws Exception {
        String body = new JSONObject().put("query", "{Viewer{name}}").toString();
        return new JSONObject(request(apiUrl, body, token, apiTimeoutMs))
                .getJSONObject("data").getJSONObject("Viewer").getString("name");
    }

    SyncResult syncMedia(int mediaId, int number) throws Exception {
        JSONObject media = graphql("query($id:Int){Media(id:$id){episodes title{userPreferred} "
                + "mediaListEntry{status progress}}}", new JSONObject().put("id", mediaId), true)
                .optJSONObject("Media");
        if (media == null) throw new PermanentSyncException("AniList media not found: " + mediaId);
        Integer total = media.isNull("episodes") ? null : (Integer) media.getInt("episodes");
        JSONObject entry = media.optJSONObject("mediaListEntry");
        int progress = AniListMatcher.progressToSend(number, total,
                entry == null ? null : entry.optString("status"),
                entry == null ? 0 : entry.optInt("progress"));
        String title = media.getJSONObject("title").optString("userPreferred");
        if (progress > 0) {
            String status = total != null && progress == total ? "COMPLETED" : "CURRENT";
            int saved = graphql("mutation($id:Int,$progress:Int,$status:MediaListStatus){"
                            + "SaveMediaListEntry(mediaId:$id,progress:$progress,status:$status){progress}}",
                    new JSONObject().put("id", mediaId).put("progress", progress).put("status", status), true)
                    .getJSONObject("SaveMediaListEntry").getInt("progress");
            if (saved != progress) throw new IOException("AniList saved " + saved + ", not " + progress);
        }
        return new SyncResult(title, progress);
    }

    Map<Integer, AniListMatcher.Ref> matchEpisodes(
            List<AniListMatcher.Episode> episodes, String series, String season) throws Exception {
        episodeDataMissing = false;
        Map<Integer, AniListMatcher.Entry> found = new LinkedHashMap<>();
        Map<Integer, AniListMatcher.Ref> best = Collections.emptyMap();
        for (String query : AniListMatcher.queries(series, season == null ? "" : season)) {
            searches.put(query, search(found, "$q:String", "search:$q", new JSONObject().put("q", query)));
            Map<Integer, AniListMatcher.Ref> matches = AniListMatcher.match(episodes, found.values());
            if (matches.size() > best.size()) best = matches;
            if (best.size() == episodes.size()) return best;
        }

        // Long franchises have more entries than one search returns: look near the missing date.
        LocalDate missing = null;
        int dated = 0;
        for (int i = 0; i < episodes.size(); i++) {
            if (best.containsKey(i) || episodes.get(i).date == null) continue;
            if (dated++ == 0) missing = episodes.get(i).date;
        }
        if ((dated > 1 || best.isEmpty() && dated == 1) && series != null && !series.isEmpty()) {
            search(found, "$q:String,$from:FuzzyDateInt,$to:FuzzyDateInt",
                    "search:$q,startDate_greater:$from,startDate_lesser:$to",
                    new JSONObject().put("q", series)
                            .put("from", fuzzy(missing.minusDays(4))).put("to", fuzzy(missing.plusDays(4))));
            Map<Integer, AniListMatcher.Ref> matches = AniListMatcher.match(episodes, found.values());
            if (matches.size() > best.size()) best = matches;
        }
        return best;
    }

    Map<Integer, AniListMatcher.Ref> matchChosen(
            List<AniListMatcher.Episode> episodes, String choice) throws Exception {
        episodeDataMissing = false;
        Map<Integer, AniListMatcher.Entry> found = new HashMap<>();
        JSONArray ids = new JSONArray("[" + choice + "]");
        search(found, "$ids:[Int]", "id_in:$ids", new JSONObject().put("ids", ids));
        if (found.size() != ids.length()) {
            throw new PermanentSyncException("AniList entry missing: " + choice);
        }
        // Counting in order is only safe when ani.zip has nothing better.
        return episodeDataMissing ? AniListMatcher.match(episodes, found.values())
                : AniListMatcher.matchChosen(episodes, found.values());
    }

    void addOptions(Map<Integer, AniListSyncHelper.Option> options, String query) throws Exception {
        JSONArray results = searches.get(query);
        if (results == null) {
            results = query("$q:String", "search:$q", ENTRY_FIELDS, new JSONObject().put("q", query));
            searches.put(query, results);
        }
        for (int i = 0; i < results.length(); i++) {
            JSONObject media = results.getJSONObject(i);
            int id = media.getInt("id");
            String details = media.isNull("format") ? "" : media.getString("format").replace('_', ' ');
            if (!media.isNull("episodes")) details += " \u00b7 " + media.getInt("episodes") + " ep";
            JSONObject start = media.getJSONObject("startDate");
            if (!start.isNull("year")) details += " \u00b7 " + start.getInt("year");
            options.put(id, new AniListSyncHelper.Option(id,
                    media.getJSONObject("title").optString("userPreferred") + "\n" + details));
        }
    }

    /** Whether ani.zip was unavailable during the last match, so a missing match is not final. */
    boolean episodeDataMissing() {
        return episodeDataMissing;
    }

    String title(int mediaId) {
        return titles.get(mediaId);
    }

    void clearSearches() {
        searches.clear();
    }

    void reset() {
        searches.clear();
        titles.clear();
        limitedUntil = 0;
        aniZipFailures = 0;
        aniZipDisabledUntil = 0;
    }

    JSONArray query(String variables, String filter, String fields, JSONObject values) throws Exception {
        int perPage = values.has("ids") ? 50 : 10;
        return graphql("query(" + variables + "){Page(perPage:" + perPage + "){media(type:ANIME," + filter + "){"
                + fields + "}}}", values, false).getJSONObject("Page").getJSONArray("media");
    }

    /** Adds the found entries that are new, with their episode dates and names. */
    JSONArray search(Map<Integer, AniListMatcher.Entry> found, String variables,
                     String filter, JSONObject values) throws Exception {
        JSONArray results = query(variables, filter, ENTRY_FIELDS + SCHEDULE_FIELDS, values);
        for (int i = 0; i < results.length(); i++) {
            JSONObject media = results.getJSONObject(i);
            int id = media.getInt("id");
            titles.put(id, media.getJSONObject("title").optString("userPreferred"));
            if (found.containsKey(id)) continue;
            JSONObject start = media.getJSONObject("startDate");
            AniListMatcher.Entry entry = new AniListMatcher.Entry(id,
                    media.isNull("episodes") ? null : (Integer) media.getInt("episodes"),
                    start.isNull("year") || start.isNull("month") || start.isNull("day") ? null
                            : LocalDate.of(start.getInt("year"), start.getInt("month"), start.getInt("day")));

            if (clock.getAsLong() < aniZipDisabledUntil) {
                episodeDataMissing = true;
            } else {
                try {
                    JSONObject episodes = new JSONObject(request(episodesUrl + id, null, null, aniZipTimeoutMs))
                            .optJSONObject("episodes");
                    aniZipFailures = 0;
                    if (episodes != null) {
                        for (Iterator<String> keys = episodes.keys(); keys.hasNext(); ) {
                            String key = keys.next();
                            if (!key.matches("\\d{1,5}")) continue; // specials: S1, S2...
                            JSONObject episode = episodes.getJSONObject(key);
                            JSONObject title = episode.optJSONObject("title");
                            entry.add(Integer.parseInt(key), parseDate(episode.optString("airdate")),
                                    title == null || title.isNull("en") ? "" : title.getString("en"));
                        }
                    }
                } catch (Exception e) {
                    episodeDataMissing = true;
                    warn.accept("ani.zip failed for " + id, e);
                    if (++aniZipFailures >= ANIZIP_MAX_FAILURES) {
                        aniZipDisabledUntil = clock.getAsLong() + ANIZIP_COOLDOWN_MS;
                        aniZipFailures = 0;
                        warn.accept("ani.zip paused for 5 minutes after consecutive failures", null);
                    }
                }
            }
            JSONObject schedule = media.optJSONObject("airingSchedule");
            JSONArray airings = schedule == null ? null : schedule.optJSONArray("nodes");
            if (airings != null) {
                for (int j = 0; j < airings.length(); j++) {
                    JSONObject airing = airings.getJSONObject(j);
                    entry.add(airing.getInt("episode"), Instant.ofEpochSecond(airing.getLong("airingAt"))
                            .atOffset(ZoneOffset.ofHours(9)).toLocalDate(), "");
                }
            }
            found.put(id, entry);
        }
        return results;
    }

    JSONObject graphql(String query, JSONObject variables, boolean asUser) throws Exception {
        String token = asUser ? tokenSupplier.get() : null;
        if (asUser && token == null) throw new DisconnectedException();
        long wait = limitedUntil - clock.getAsLong();
        if (wait > 0) throw new RateLimitException(wait);
        String body = new JSONObject().put("query", query).put("variables", variables).toString();
        JSONObject response = new JSONObject(request(apiUrl, body, token, apiTimeoutMs));
        JSONArray errors = response.optJSONArray("errors");
        if (errors != null && errors.length() > 0) {
            JSONObject first = errors.getJSONObject(0);
            String msg = first.optString("message", "GraphQL error");
            if (asUser && msg.contains("Invalid token")) throw new DisconnectedException();
            if (first.optInt("status") == 404 || "Not Found.".equals(msg)) {
                throw new PermanentSyncException("AniList not found: " + msg);
            }
            throw new IOException("AniList error: " + msg);
        }
        JSONObject data = response.optJSONObject("data");
        if (data == null) throw new IOException("AniList error: missing data");
        return data;
    }

    /** GET, or POST when there is a body. A missing page is an empty object. */
    private String request(String url, String body, String token, int timeoutMs) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(timeoutMs);
            connection.setReadTimeout(timeoutMs);
            // The default value contains the device model.
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            connection.setRequestProperty("Accept", "application/json");
            if (token != null) connection.setRequestProperty("Authorization", "Bearer " + token);
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }
            int code = connection.getResponseCode();
            if (code == 404 && body == null) return "{}";
            if (code == 429) {
                long seconds = connection.getHeaderFieldInt("Retry-After", 60);
                long waitMs = Math.min(TimeUnit.SECONDS.toMillis(Math.max(seconds, 1)), MAX_RETRY_AFTER_MS);
                if (url.equals(apiUrl)) limitedUntil = clock.getAsLong() + waitMs;
                throw new RateLimitException(waitMs);
            }
            String text = read(code < 400 ? connection.getInputStream() : connection.getErrorStream());
            // AniList reports a bad token as 400 "Invalid token" and a missing one as 401.
            if (token != null && (code == 401 || code == 400 && text.contains("Invalid token"))) {
                throw new DisconnectedException();
            }
            if (code == 404 && url.equals(apiUrl) && text.trim().startsWith("{")) return text;
            if (code >= 400) throw new IOException("HTTP " + code + " from " + connection.getURL().getHost());
            return text;
        } finally {
            connection.disconnect();
        }
    }

    private static String read(InputStream in) {
        if (in == null) return "";
        try (Scanner scanner = new Scanner(in, "UTF-8").useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        }
    }

    static LocalDate parseDate(String text) {
        if (text == null || text.length() < 10) return null;
        try {
            return LocalDate.parse(text.substring(0, 10));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static int fuzzy(LocalDate date) {
        return Integer.parseInt(date.format(DateTimeFormatter.BASIC_ISO_DATE));
    }
}
