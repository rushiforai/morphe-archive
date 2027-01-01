package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RecommendationEngine {
    private static final String MB = "https://musicbrainz.org/ws/2/artist";
    private static final String ARTIST = "https://musicbrainz.org/artist/";
    private static final Pattern MBID = Pattern.compile("[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}");
    private static final Pattern DISCOGS = Pattern.compile(
            "https?://(?:www\\.)?discogs\\.com/artist/([1-9][0-9]*)(?:-.*|/)?");

    public static final class DiscogsException extends IOException {
        DiscogsException(String message) {
            super(message);
        }
    }

    public static final class Response {
        public final List<Result> items;
        public final boolean discogsFailed;

        private Response(List<Result> items, boolean discogsFailed) {
            this.items = items;
            this.discogsFailed = discogsFailed;
        }
    }

    public static final class Result {
        public final String artist, album, reason, source, url;

        private Result(Candidate candidate) {
            artist = candidate.artist;
            album = candidate.album;
            reason = candidate.reason;
            url = candidate.url;
            source = album.isEmpty() ? "MusicBrainz"
                    : candidate.musicBrainzScore > 0 ? "MusicBrainz + Discogs" : "Discogs";
        }
    }

    private static final class Candidate {
        final String artist;
        String album = "", reason, url;
        int musicBrainzScore;

        Candidate(String artist) {
            this.artist = artist;
        }

        int score() {
            return musicBrainzScore + (album.isEmpty() ? 0 : 50);
        }
    }

    interface Catalog {
        JSONObject get(String address) throws IOException, JSONException, InterruptedException;
    }

    private final Set<String> excluded = new HashSet<>();
    private final Map<String, Candidate> candidates = new LinkedHashMap<>();
    private final String seedId;

    private RecommendationEngine(JSONObject seed) {
        seedId = seed.optString("id");
        excluded.add(key(seed.optString("name")));
        for (JSONObject alias : items(seed.optJSONArray("aliases"))) excluded.add(key(alias.optString("name")));
        Collections.addAll(excluded, "", "various", "various artists", "unknown artist", "no artist",
                "[unknown]", "[anonymous]", "[traditional]", "[no artist]");
    }

    public static Response recommend(String artist, String discogsToken)
            throws IOException, JSONException, InterruptedException {
        String token = discogsToken == null ? "" : discogsToken.trim();
        if (!token.isEmpty() && !token.matches("[A-Za-z0-9._~-]{1,128}")) {
            throw new DiscogsException("Invalid Discogs token");
        }
        return find(artist, !token.isEmpty(), new RecommendationHttp(token)::get);
    }

    static Response find(String artist, boolean discogs, Catalog catalog)
            throws IOException, JSONException, InterruptedException {
        if (artist == null || artist.trim().isEmpty()) return new Response(Collections.emptyList(), false);
        JSONObject seed = null;
        String requested = key(artist);
        for (JSONObject hit : items(search(catalog, "artist:" + quote(artist.trim()), 10))) {
            if (!MBID.matcher(hit.optString("id")).matches()) continue;
            if (key(hit.optString("name")).equals(requested)) {
                seed = hit;
                break;
            }
            for (JSONObject alias : items(hit.optJSONArray("aliases"))) {
                if (seed == null && key(alias.optString("name")).equals(requested)) seed = hit;
            }
        }
        if (seed == null) return new Response(Collections.emptyList(), false);
        RecommendationEngine engine = new RecommendationEngine(seed);
        engine.excluded.add(requested);
        return engine.discover(seed, discogs, catalog);
    }

    private Response discover(JSONObject seed, boolean discogs, Catalog catalog)
            throws IOException, JSONException, InterruptedException {
        JSONObject details = seed;
        String discogsId = null;
        try {
            details = catalog.get(MB + "/" + seedId + "?inc=artist-rels+url-rels+genres+tags&fmt=json");
            discogsId = relationships(details.getJSONArray("relations"));
        } catch (IOException | JSONException e) {
            if (tags(seed.optJSONArray("tags")).isEmpty()) throw e;
            details = seed;
        }

        Map<String, Integer> votes = tags(details.optJSONArray("genres"));
        Map<String, Integer> counts = votes.isEmpty() ? tags(details.optJSONArray("tags")) : votes;
        List<String> genres = new ArrayList<>(counts.keySet());
        genres.sort((a, b) -> Integer.compare(counts.get(b), counts.get(a)));
        if (genres.size() > 3) genres = genres.subList(0, 3);

        boolean discogsFailed = false;
        if (discogs && discogsId != null) {
            try {
                JSONObject response = catalog.get("https://api.discogs.com/artists/" + discogsId
                        + "/releases?sort=year&sort_order=desc&per_page=100");
                releases(response.getJSONArray("releases"));
            } catch (IOException | JSONException e) {
                discogsFailed = true;
            }
        }
        if (!genres.isEmpty()) {
            StringBuilder query = new StringBuilder();
            for (String tag : genres) {
                if (query.length() > 0) query.append(" OR ");
                query.append("tag:").append(quote(tag));
            }
            try {
                similar(search(catalog, query.toString(), 50), genres);
            } catch (IOException | JSONException e) {
                if (candidates.isEmpty()) throw e;
            }
        }

        List<Candidate> ranked = new ArrayList<>(candidates.values());
        ranked.sort((a, b) -> Integer.compare(b.score(), a.score()));
        List<Result> results = new ArrayList<>();
        for (Candidate candidate : ranked) {
            results.add(new Result(candidate));
            if (results.size() == 15) break;
        }
        return new Response(results, discogsFailed);
    }

    private String relationships(JSONArray relations) {
        String discogsId = null;
        for (JSONObject relation : items(relations)) {
            String type = relation.optString("type");
            JSONObject url = relation.optJSONObject("url");
            if ("discogs".equals(type) && url != null) {
                Matcher match = DISCOGS.matcher(url.optString("resource"));
                if (match.matches()) discogsId = match.group(1);
            }
            JSONObject artist = relation.optJSONObject("artist");
            if (artist == null) continue;
            switch (type) {
                case "collaboration":
                case "subgroup":
                case "member of band":
                case "supporting musician":
                case "instrumental supporting musician":
                case "vocal supporting musician":
                    addArtist(artist, type, type.contains("supporting") ? 32 : 54);
                    break;
            }
        }
        return discogsId;
    }

    private void similar(JSONArray artists, List<String> genres) {
        for (JSONObject hit : items(artists)) {
            Map<String, Integer> tags = tags(hit.optJSONArray("tags"));
            List<String> shared = new ArrayList<>();
            int score = 0;
            for (String genre : genres) {
                Integer count = tags.get(genre);
                if (count == null) continue;
                shared.add(genre);
                score += 20 + Math.min(count, 12);
            }
            if (score > 0) addArtist(hit, String.join(", ", shared), score);
        }
    }

    private void addArtist(JSONObject artist, String reason, int score) {
        String id = artist.optString("id");
        String name = artist.optString("name").trim();
        if (!MBID.matcher(id).matches() || seedId.equals(id) || excluded.contains(key(name))) return;
        Candidate candidate = candidates.computeIfAbsent(key(name), ignored -> new Candidate(name));
        if (score <= candidate.musicBrainzScore) return;
        candidate.musicBrainzScore = score;
        if (candidate.album.isEmpty()) {
            candidate.reason = reason;
            candidate.url = ARTIST + id;
        }
    }

    private void releases(JSONArray releases) {
        for (JSONObject release : items(releases)) {
            String role = release.optString("role").trim();
            String type = release.optString("type");
            long id = release.optLong("id");
            String name = release.optString("artist").replaceFirst("\\s*\\([0-9]+\\)$", "").trim();
            String title = release.optString("title").trim();
            if (id <= 0 || role.isEmpty() || role.equalsIgnoreCase("Main") || title.isEmpty()
                    || excluded.contains(key(name)) || !("master".equals(type) || "release".equals(type))) continue;
            Candidate candidate = candidates.computeIfAbsent(key(name), ignored -> new Candidate(name));
            if (!candidate.album.isEmpty()) continue;
            candidate.album = title;
            candidate.reason = role;
            candidate.url = "https://www.discogs.com/" + type + "/" + id;
        }
    }

    private static Map<String, Integer> tags(JSONArray array) {
        Map<String, Integer> votes = new LinkedHashMap<>();
        for (JSONObject tag : items(array)) {
            String name = tag.optString("name").trim();
            int count = tag.optInt("count");
            if (count > 0 && !name.isEmpty() && name.length() <= 64) votes.put(name, count);
        }
        return votes;
    }

    private static List<JSONObject> items(JSONArray array) {
        if (array == null) return Collections.emptyList();
        List<JSONObject> items = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject value = array.optJSONObject(i);
            if (value != null) items.add(value);
        }
        return items;
    }

    private static String key(String name) {
        return Normalizer.normalize(name, Normalizer.Form.NFKC).trim().toLowerCase(Locale.ROOT);
    }

    private static String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private static JSONArray search(Catalog catalog, String query, int limit)
            throws IOException, JSONException, InterruptedException {
        return catalog.get(MB + "?query=" + URLEncoder.encode(query, "UTF-8")
                + "&limit=" + limit + "&fmt=json").getJSONArray("artists");
    }
}
