/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Applies the r/all subreddit filter to Reddit's own feeds (Home, Popular) by filtering the post list handed to
 * {@code com.reddit.domain.model.listing.Listing}. A listing whose posts all come from one subreddit is treated as
 * that subreddit's own page and left alone, so a filtered subreddit can still be opened directly.
 */
public final class FeedSubredditFilter {
    static final String KEY_MAIN_FEED_ENABLED = "main_feed_subreddit_filter_enabled";
    private static final Map<Class<?>, Method> SUBREDDIT_GETTERS = new ConcurrentHashMap<>();

    private FeedSubredditFilter() {}

    /** Called from the patched {@code Listing} constructor. Never throws; returns the original list on any error. */
    public static List<?> filterLinks(List<?> links) {
        try {
            if (links == null || links.isEmpty() || !RAllFeedHelper.isMainFeedSubredditFilterEnabled()) return links;
            SubredditFilter filter = RAllFeedHelper.getSubredditFilter();
            if (filter.isEmpty()) return links;
            List<String> subreddits = new ArrayList<>(links.size());
            for (Object link : links) subreddits.add(subredditOf(link));
            return filter(links, subreddits, filter);
        } catch (Throwable t) {
            return links;
        }
    }

    /** Pure filtering step: drops items whose subreddit matches, unless every known subreddit is the same one. */
    static <T> List<T> filter(List<T> items, List<String> subreddits, SubredditFilter filter) {
        String single = null;
        boolean mixed = false;
        for (String s : subreddits) {
            if (s == null) continue;
            String n = SubredditFilter.normalize(s);
            if (n == null) continue;
            if (single == null) single = n;
            else if (!single.equals(n)) { mixed = true; break; }
        }
        if (!mixed) return items;
        List<T> out = new ArrayList<>(items.size());
        for (int i = 0; i < items.size(); i++) {
            String s = subreddits.get(i);
            if (s == null || !filter.matches(s)) out.add(items.get(i));
        }
        return out.size() == items.size() ? items : out;
    }

    private static String subredditOf(Object item) {
        if (item == null) return null;
        try {
            Method m = SUBREDDIT_GETTERS.computeIfAbsent(item.getClass(), c -> {
                try {
                    Method g = c.getMethod("getSubreddit");
                    return g.getReturnType() == String.class ? g : null;
                } catch (NoSuchMethodException e) {
                    return null;
                }
            });
            return m == null ? null : (String) m.invoke(item);
        } catch (Throwable t) {
            return null;
        }
    }
}
