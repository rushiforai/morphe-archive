/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.os.SystemClock;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.mix.extension.syncforreddit.web.RedditWeb;
import app.mix.extension.syncforreddit.web.WebPages;
import okhttp3.Request;

/**
 * What only the website's subreddit page carries: the weekly visitor and contribution counts and the
 * community highlights. It loads in the background, since Sync shows no posts until the requests that
 * would use it have finished.
 */
final class SubredditPage {
    private static final String LOG_TAG = "MixSubredditPage";
    private static final long TTL_MS = 10 * 60 * 1000;
    private static final int MAX_PAGES = 20;
    // Cards are named after the highlighted post, e.g. highlight_card_t3_1vmfizy.
    private static final Pattern CARD_ID = Pattern.compile("highlight_card_t3_([a-z0-9]+)");
    private static final Pattern MOVED = Pattern.compile("location\\.replace\\((?:&quot;|\")[^\"&]*/r/(\\w+)");
    private static final Set<String> OPENING = new HashSet<>(Arrays.asList("about.json", "hot.json",
            "best.json", "new.json", "top.json", "rising.json", "controversial.json"));
    /** Combined feeds have no page of their own. */
    private static final Set<String> COMBINED = new HashSet<>(Arrays.asList("all", "popular", "mod", "friends"));
    private static final ExecutorService LOADER = Executors.newFixedThreadPool(2);
    private static final ExecutorService POSTS = Executors.newFixedThreadPool(6);
    private static final Set<String> LOADING = new HashSet<>();
    private static final Map<String, SubredditPage> PAGES = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, SubredditPage> eldest) {
            return size() > MAX_PAGES;
        }
    };

    /** Set when the highlights are part of the app, as only they need their posts. */
    static volatile boolean highlightsShown;

    final int visitors;
    final int contributions;
    /** The highlighted posts' IDs, in the website's order. */
    final List<String> highlights;
    private final Map<String, Highlight> posts = new ConcurrentHashMap<>();
    private final Set<String> loadingPosts = new HashSet<>();
    private final String authorization;
    private final long loadedAt = SystemClock.elapsedRealtime();

    private SubredditPage(int visitors, int contributions, List<String> highlights, String authorization) {
        this.visitors = visitors;
        this.contributions = contributions;
        this.highlights = highlights;
        this.authorization = authorization;
    }

    /** The subreddit whose about response or first posts the request loads, else null. */
    static String openedBy(Request request) {
        List<String> path = request.url().pathSegments();
        if (!"GET".equals(request.method()) || !RedditWeb.OAUTH_HOST.equals(request.url().host())
                || path.size() != 3 || !"r".equals(path.get(0)) || !OPENING.contains(path.get(2))
                || request.url().queryParameter("after") != null) return null;
        String subreddit = path.get(1);
        return subreddit.matches("\\w+") && !COMBINED.contains(key(subreddit)) ? subreddit : null;
    }

    /** The subreddit's page if it has loaded, without waiting for it. */
    static SubredditPage ready(String subreddit) {
        if (subreddit == null) return null;
        synchronized (PAGES) {
            SubredditPage page = PAGES.get(key(subreddit));
            return page != null && SystemClock.elapsedRealtime() - page.loadedAt < TTL_MS ? page : null;
        }
    }

    /** The highlights in order once all have loaded, using the pinned posts already known. */
    List<Highlight> loadedHighlights(Map<String, Highlight> pinned) {
        List<Highlight> loaded = new ArrayList<>();
        synchronized (loadingPosts) {
            if (!loadingPosts.isEmpty()) return loaded;
        }
        for (String id : highlights) {
            Highlight post = pinned.containsKey(id) ? pinned.get(id) : posts.get(id);
            if (post != null) loaded.add(post);
        }
        return loaded;
    }

    /** A page can differ between accounts, as in private subreddits. */
    boolean loadedFor(Request request) {
        return authorization.equals(authorization(request));
    }

    /** Starts loading the page unless it is loaded or on its way. */
    static void prepare(Request request, String subreddit) {
        String key = key(subreddit);
        SubredditPage page = ready(subreddit);
        if (page != null && page.loadedFor(request)) {
            // Tries again any highlight that failed.
            page.loadPosts(request, subreddit);
            return;
        }
        synchronized (PAGES) {
            if (!LOADING.add(key)) return;
        }
        LOADER.execute(() -> {
            SubredditPage loaded = null;
            try {
                loaded = load(request, subreddit);
            } catch (IOException | JSONException | RuntimeException error) {
                Log.w(LOG_TAG, "Subreddit page failed: " + error.getClass().getSimpleName());
            }
            synchronized (PAGES) {
                LOADING.remove(key);
                if (loaded != null) PAGES.put(key, loaded);
            }
            if (loaded == null) return;
            WeeklyStats.loaded(subreddit);
            loaded.loadPosts(request, subreddit);
        });
    }

    private static SubredditPage load(Request request, String subreddit) throws IOException, JSONException {
        String html = WebPages.get(request, "/r/" + subreddit + "/");
        if (html == null) {
            Log.w(LOG_TAG, "Subreddit page unavailable");
            return null;
        }
        // A name in the wrong case gets a page that only sends the browser to the right one.
        Matcher moved = MOVED.matcher(html);
        if (moved.find() && moved.group(1).equalsIgnoreCase(subreddit) && !moved.group(1).equals(subreddit)) {
            return load(request, moved.group(1));
        }
        Document document = Jsoup.parse(html);
        Element header = document.select("shreddit-subreddit-header").first();
        List<String> highlights = new ArrayList<>();
        for (Element card : document.select("community-highlight-card")) {
            Matcher id = CARD_ID.matcher(card.id());
            if (id.matches() && !highlights.contains(id.group(1))) highlights.add(id.group(1));
        }
        return new SubredditPage(count(header, "weekly-active-users"), count(header, "weekly-contributions"),
                highlights, authorization(request));
    }

    // One by one, since Reddit refuses to look up several at once.
    private void loadPosts(Request request, String subreddit) {
        // The filters may have changed since the posts loaded.
        for (Highlight post : new ArrayList<>(posts.values())) post.checkFilters();
        List<String> missing = new ArrayList<>();
        Map<String, Highlight> pinned = Highlights.pinned(subreddit);
        synchronized (loadingPosts) {
            if (!highlightsShown || !loadingPosts.isEmpty()) return;
            for (String id : highlights) {
                if (!posts.containsKey(id) && !pinned.containsKey(id)) missing.add(id);
            }
            loadingPosts.addAll(missing);
        }
        if (missing.isEmpty()) HighlightsRow.changed(subreddit);
        for (String id : missing) {
            POSTS.execute(() -> {
                try {
                    String thread = WebPages.api(request, "/comments/" + id + ".json", "limit=1");
                    if (thread != null) posts.put(id, new Highlight(new JSONArray(thread).getJSONObject(0)
                            .getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data")));
                } catch (IOException | JSONException error) {
                    Log.w(LOG_TAG, "Highlight failed: " + error.getClass().getSimpleName());
                } finally {
                    boolean finished;
                    synchronized (loadingPosts) {
                        loadingPosts.remove(id);
                        finished = loadingPosts.isEmpty();
                    }
                    if (finished) HighlightsRow.changed(subreddit);
                }
            });
        }
    }

    private static int count(Element header, String attribute) {
        if (header == null) return -1;
        try {
            return Integer.parseInt(header.attr(attribute).trim());
        } catch (NumberFormatException error) {
            return -1;
        }
    }

    private static String authorization(Request request) {
        String value = request.header("Authorization");
        return value == null ? "" : value;
    }

    private static String key(String subreddit) {
        return subreddit.toLowerCase(Locale.ROOT);
    }
}
