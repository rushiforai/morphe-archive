/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.os.SystemClock;
import android.util.Log;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.mix.extension.syncforreddit.web.WebViewTransport;
import okhttp3.Request;

/**
 * What only the website's subreddit page carries: the weekly visitor and contribution counts and the
 * community highlights. Whichever features use it share one load per subreddit, reused for a while.
 */
final class SubredditPage {
    private static final long TTL_MS = 10 * 60 * 1000;
    private static final long LOAD_TIMEOUT_MS = 20_000;
    private static final long WAIT_MS = 15_000;
    private static final String HOST = "oauth.reddit.com";
    private static final int MAX_PAGES = 20;
    // Cards are named after the highlighted post, e.g. highlight_card_t3_1vmfizy.
    private static final Pattern CARD_ID = Pattern.compile("highlight_card_t3_([a-z0-9]+)");
    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor();
    private static final Map<String, Load> pages = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Load> eldest) {
            return size() > MAX_PAGES;
        }
    };

    final int visitors;
    final int contributions;
    final List<String> highlights;

    private SubredditPage(int visitors, int contributions, List<String> highlights) {
        this.visitors = visitors;
        this.contributions = contributions;
        this.highlights = highlights;
    }

    /** The subreddit an API GET for r/<name>/<resource> is about, or null for any other request. */
    static String subreddit(Request request, String resource) {
        List<String> path = request.url().pathSegments();
        return "GET".equals(request.method()) && HOST.equals(request.url().host()) && path.size() == 3
                && "r".equals(path.get(0)) && resource.equals(path.get(2)) ? path.get(1) : null;
    }

    /** The subreddit's page, joining a load already under way for it or starting one. */
    static SubredditPage get(String subreddit) {
        String key = subreddit.toLowerCase(Locale.ROOT);
        Future<SubredditPage> load;
        synchronized (pages) {
            Load entry = pages.get(key);
            if (entry == null || SystemClock.elapsedRealtime() - entry.startedAt > TTL_MS) {
                entry = new Load(LOADER.submit(() -> load(subreddit)));
                pages.put(key, entry);
            }
            load = entry.page;
        }
        try {
            return load.get(WAIT_MS, TimeUnit.MILLISECONDS);
        } catch (Exception error) {
            return null;
        }
    }

    private static SubredditPage load(String subreddit) {
        WebViewTransport.Result page = WebViewTransport.page(
                "https://www.reddit.com/r/" + subreddit + "/", LOAD_TIMEOUT_MS);
        if (page == null || page.status != 200 || page.body == null) {
            Log.w("MixSync", "Subreddit page unavailable: HTTP " + (page == null ? 0 : page.status));
            return null;
        }
        Document document = Jsoup.parse(page.body);
        Element header = document.select("shreddit-subreddit-header").first();
        Set<String> highlights = new LinkedHashSet<>();
        for (Element card : document.select("community-highlight-card")) {
            Matcher id = CARD_ID.matcher(card.id());
            if (id.matches()) highlights.add(id.group(1));
        }
        return new SubredditPage(count(header, "weekly-active-users"),
                count(header, "weekly-contributions"),
                Collections.unmodifiableList(new ArrayList<>(highlights)));
    }

    private static int count(Element header, String attribute) {
        if (header == null) return -1;
        try {
            return Integer.parseInt(header.attr(attribute).trim());
        } catch (NumberFormatException error) {
            return -1;
        }
    }

    private static final class Load {
        final Future<SubredditPage> page;
        final long startedAt = SystemClock.elapsedRealtime();

        Load(Future<SubredditPage> page) {
            this.page = page;
        }
    }
}
