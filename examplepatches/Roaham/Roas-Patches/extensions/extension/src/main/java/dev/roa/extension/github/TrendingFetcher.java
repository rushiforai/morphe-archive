package dev.roa.extension.github;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;

/**
 * Obtiene repositorios en tendencia desde múltiples fuentes públicas (con caché en memoria de 15 min
 * y respaldo automático a GitHub Search API).
 */
public final class TrendingFetcher {
    public static final String[] SOURCES = {"github_trending", "oss_insight", "github_search", "hn_github"};
    public static final String[] PERIODS = {"daily", "weekly", "monthly"};
    public static final String[] LANGUAGES = {"all", "kotlin", "typescript", "rust", "python", "go", "java", "c++", "swift"};

    private static final long CACHE_TTL_MS = 15L * 60L * 1000L;
    private static final int TIMEOUT_MS = 10_000;
    private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android 14) RoasPatches/1.0";

    private static final Map<String, CacheEntry> CACHE = new HashMap<>();

    public static final class TrendingRepo {
        public final String ownerRepo;
        public final String description;
        public final String language;
        public final String starsTotal;
        public final String starsPeriod;
        public final String sourceTag;
        public final String url;

        public TrendingRepo(
                String ownerRepo,
                String description,
                String language,
                String starsTotal,
                String starsPeriod,
                String sourceTag,
                String url
        ) {
            this.ownerRepo = ownerRepo;
            this.description = description;
            this.language = language;
            this.starsTotal = starsTotal;
            this.starsPeriod = starsPeriod;
            this.sourceTag = sourceTag;
            this.url = url;
        }
    }

    public static final class FetchResult {
        public final List<TrendingRepo> repos;
        public final String actualSource;
        public final boolean fromCache;

        FetchResult(List<TrendingRepo> repos, String actualSource, boolean fromCache) {
            this.repos = repos;
            this.actualSource = actualSource;
            this.fromCache = fromCache;
        }
    }

    private static final class CacheEntry {
        final List<TrendingRepo> repos;
        final String actualSource;
        final long timestamp;

        CacheEntry(List<TrendingRepo> repos, String actualSource, long timestamp) {
            this.repos = repos;
            this.actualSource = actualSource;
            this.timestamp = timestamp;
        }
    }

    public static String sourceLabel(String source) {
        if ("oss_insight".equals(source)) return "oss-insight";
        if ("github_search".equals(source)) return "gh-search";
        if ("hn_github".equals(source)) return "hn";
        return "trending";
    }

    public static FetchResult fetch(String source, String period, String language, boolean forceRefresh) {
        String key = source + "|" + period + "|" + language;
        if (!forceRefresh) {
            synchronized (CACHE) {
                CacheEntry entry = CACHE.get(key);
                if (entry != null && (System.currentTimeMillis() - entry.timestamp) < CACHE_TTL_MS) {
                    return new FetchResult(entry.repos, entry.actualSource, true);
                }
            }
        }

        List<TrendingRepo> repos = new ArrayList<>();
        String actualSource = source;

        try {
            if ("oss_insight".equals(source)) {
                repos = fetchOssInsight(period, language);
            } else if ("github_search".equals(source)) {
                repos = fetchGitHubSearch(period, language);
            } else if ("hn_github".equals(source)) {
                repos = fetchHackerNewsGitHub();
            } else {
                repos = fetchGitHubTrending(period, language);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Trending source failed: " + source, ex);
        }

        if (repos.isEmpty() && !"github_search".equals(source)) {
            try {
                repos = fetchGitHubSearch(period, language);
                actualSource = "github_search";
            } catch (Exception ex) {
                Logger.printException(() -> "Fallback GitHub Search failed", ex);
            }
        }

        if (!repos.isEmpty()) {
            synchronized (CACHE) {
                CACHE.put(key, new CacheEntry(repos, actualSource, System.currentTimeMillis()));
            }
        }
        return new FetchResult(repos, actualSource, false);
    }

    private static List<TrendingRepo> fetchGitHubTrending(String period, String language) throws Exception {
        String langPath = "all".equals(language) ? "" : "/" + URLEncoder.encode(language, "UTF-8");
        String url = "https://github.com/trending" + langPath + "?since=" + URLEncoder.encode(period, "UTF-8");
        String html = httpGet(url, "text/html");

        List<TrendingRepo> list = new ArrayList<>();
        Pattern articlePattern = Pattern.compile("<article[^>]*class=\"[^\"]*Box-row[^\"]*\"[^>]*>(.*?)</article>", Pattern.DOTALL);
        Pattern repoHrefPattern = Pattern.compile("<h2[^>]*>.*?<a[^>]*href=\"/([^/\"\\s]+/[^/\"\\s]+)\"", Pattern.DOTALL);
        Pattern descPattern = Pattern.compile("<p[^>]*class=\"[^\"]*col-9[^\"]*\"[^>]*>(.*?)</p>", Pattern.DOTALL);
        Pattern langPattern = Pattern.compile("itemprop=\"programmingLanguage\"[^>]*>(.*?)</span>", Pattern.DOTALL);
        Pattern starsPattern = Pattern.compile("/stargazers\"[^>]*>.*?([0-9][0-9,]*)\\s*</a>", Pattern.DOTALL);
        Pattern periodStarsPattern = Pattern.compile("([0-9][0-9,]*)\\s+stars?\\s+(?:today|this week|this month)", Pattern.CASE_INSENSITIVE);

        Matcher m = articlePattern.matcher(html);
        while (m.find() && list.size() < 25) {
            String block = m.group(1);
            if (block == null) continue;

            Matcher rm = repoHrefPattern.matcher(block);
            if (!rm.find()) continue;
            String ownerRepo = rm.group(1).trim();

            String desc = "";
            Matcher dm = descPattern.matcher(block);
            if (dm.find()) {
                desc = cleanHtml(dm.group(1));
            }

            String lang = "";
            Matcher lm = langPattern.matcher(block);
            if (lm.find()) {
                lang = cleanHtml(lm.group(1));
            }

            String totalStars = "";
            Matcher sm = starsPattern.matcher(block);
            if (sm.find()) {
                totalStars = sm.group(1).trim();
            }

            String periodStars = "";
            Matcher pm = periodStarsPattern.matcher(block);
            if (pm.find()) {
                periodStars = "+" + pm.group(1).trim();
            }

            list.add(new TrendingRepo(ownerRepo, desc, lang, totalStars, periodStars, "trending", "https://github.com/" + ownerRepo));
        }
        return list;
    }

    private static List<TrendingRepo> fetchOssInsight(String period, String language) throws Exception {
        String apiPeriod = "past_24_hours";
        if ("weekly".equals(period)) apiPeriod = "past_week";
        else if ("monthly".equals(period)) apiPeriod = "past_month";

        StringBuilder sb = new StringBuilder("https://api.ossinsight.io/v1/trends/repos?period=").append(apiPeriod);
        if (!"all".equals(language)) {
            sb.append("&language=").append(URLEncoder.encode(capitalizeLang(language), "UTF-8"));
        }

        JSONObject root = new JSONObject(httpGet(sb.toString(), "application/json"));
        JSONObject data = root.optJSONObject("data");
        JSONArray rows = data != null ? data.optJSONArray("rows") : null;
        List<TrendingRepo> list = new ArrayList<>();
        if (rows == null) return list;

        for (int i = 0; i < rows.length() && list.size() < 25; i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row == null) continue;
            String name = row.optString("repo_name", "").trim();
            if (name.isEmpty()) continue;
            String desc = row.optString("description", "").trim();
            String lang = row.optString("primary_language", "").trim();
            String stars = row.optString("stars", "").trim();
            String periodStars = stars.isEmpty() ? "" : ("+" + stars);
            list.add(new TrendingRepo(name, desc, lang, "", periodStars, "oss-insight", "https://github.com/" + name));
        }
        return list;
    }

    private static List<TrendingRepo> fetchGitHubSearch(String period, String language) throws Exception {
        Calendar cal = Calendar.getInstance();
        if ("weekly".equals(period)) {
            cal.add(Calendar.DAY_OF_YEAR, -7);
        } else if ("monthly".equals(period)) {
            cal.add(Calendar.DAY_OF_YEAR, -30);
        } else {
            cal.add(Calendar.DAY_OF_YEAR, -2);
        }
        String since = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
        String query = "created:>=" + since;
        if (!"all".equals(language)) {
            query += " language:" + language;
        }
        String url = "https://api.github.com/search/repositories?q="
                + URLEncoder.encode(query, "UTF-8")
                + "&sort=stars&order=desc&per_page=25";

        JSONObject root = new JSONObject(httpGet(url, "application/vnd.github+json"));
        JSONArray items = root.optJSONArray("items");
        List<TrendingRepo> list = new ArrayList<>();
        if (items == null) return list;

        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            String fullName = item.optString("full_name", "").trim();
            if (fullName.isEmpty()) continue;
            String desc = item.isNull("description") ? "" : item.optString("description", "").trim();
            String lang = item.isNull("language") ? "" : item.optString("language", "").trim();
            String stars = String.valueOf(item.optInt("stargazers_count", 0));
            list.add(new TrendingRepo(fullName, desc, lang, stars, "", "gh-search", "https://github.com/" + fullName));
        }
        return list;
    }

    private static List<TrendingRepo> fetchHackerNewsGitHub() throws Exception {
        String url = "https://hn.algolia.com/api/v1/search_by_date?tags=story&query=github.com&hitsPerPage=45";
        JSONObject root = new JSONObject(httpGet(url, "application/json"));
        JSONArray hits = root.optJSONArray("hits");
        List<TrendingRepo> list = new ArrayList<>();
        if (hits == null) return list;

        Set<String> seen = new HashSet<>();
        for (int i = 0; i < hits.length() && list.size() < 25; i++) {
            JSONObject hit = hits.optJSONObject(i);
            if (hit == null) continue;
            String hitUrl = hit.optString("url", "");
            if (!hitUrl.startsWith("https://github.com/")) continue;
            String ownerRepo = GitHubNavigator.normalizeOwnerRepo(hitUrl);
            if (ownerRepo.isEmpty() || !seen.add(ownerRepo)) continue;
            String title = hit.optString("title", "").trim();
            int points = hit.optInt("points", 0);
            String ptsLabel = points > 0 ? (points + " pts") : "";
            list.add(new TrendingRepo(ownerRepo, title, "", ptsLabel, "", "hn", "https://github.com/" + ownerRepo));
        }
        return list;
    }

    private static String httpGet(String urlStr, String accept) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestProperty("User-Agent", USER_AGENT);
        conn.setRequestProperty("Accept", accept);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IllegalStateException("HTTP " + code + " for " + urlStr);
            }
            InputStream in = conn.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            reader.close();
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    private static String cleanHtml(String raw) {
        if (raw == null) return "";
        String stripped = raw.replaceAll("<[^>]+>", " ");
        stripped = stripped
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&#x27;", "'")
                .replace("&nbsp;", " ");
        return stripped.replaceAll("\\s+", " ").trim();
    }

    private static String capitalizeLang(String lang) {
        if ("c++".equals(lang)) return "C++";
        if ("typescript".equals(lang)) return "TypeScript";
        if ("go".equals(lang)) return "Go";
        return lang.substring(0, 1).toUpperCase(Locale.US) + lang.substring(1);
    }

    private TrendingFetcher() {
    }
}
