package app.drbushytop.extension.relay;

import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import reddit.news.oauth.reddit.RedditApi;
import reddit.news.oauth.reddit.model.RedditListing;
import reddit.news.oauth.reddit.model.RedditResponse;
import reddit.news.oauth.reddit.model.RedditSubreddit;
import retrofit2.Response;
import retrofit2.adapter.rxjava.Result;
import rx.Observable;
import rx.Subscription;
import rx.schedulers.Schedulers;

/**
 * Adds NSFW subreddits to the suggestions Relay shows while a subreddit name is typed.
 *
 * <p>Reddit's suggestions ({@code /api/subreddit_autocomplete_v2}) now leave NSFW subreddits out
 * unless the typed text already reads as NSFW, so they only show up after a few letters, if at
 * all. Reddit's full subreddit search still finds them. When Relay asks for NSFW suggestions
 * (its "Show NSFW content" setting is on), that search runs alongside, and its NSFW subreddits
 * whose names start with the typed text are added: the biggest ones, as many as Relay asked
 * Reddit for. The list is then ordered by subscribers, with an exact name match first. Relay keeps
 * the suggestions it got while the box is open and shows those that start with the typed text.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class NsfwSubredditSuggestions {
    private static final String TAG = "RelayNsfwSuggestions";

    /** Shorter text matches too many subreddits for the search to be of use. */
    private static final int MIN_LENGTH = 2;

    /** Subreddits the search returns; NSFW name matches are taken from these. */
    private static final String SEARCH_LIMIT = "50";

    /** How long the suggestions wait for the search after they arrive; then they're shown without it. */
    private static final long SEARCH_WAIT_MS = 3000;

    /** Stands in for the search's result when it fails: the suggestions are shown unchanged. */
    private static final Object NO_RESULTS = new Object();

    private NsfwSubredditSuggestions() {
    }

    private static void debug(String message) {
        if (Log.isLoggable(TAG, Log.DEBUG)) Log.d(TAG, message);
    }

    /**
     * Stands in for {@code RedditApi#getAutoCompleteSubredditsV2} in Relay's subreddit search box.
     */
    public static Observable getAutoCompleteSubredditsV2(RedditApi api, String query, boolean includeOver18,
                                                         boolean includeProfiles, int limit,
                                                         boolean typeaheadActive) {
        Observable suggestions =
                api.getAutoCompleteSubredditsV2(query, includeOver18, includeProfiles, limit, typeaheadActive);
        if (!includeOver18 || query == null || query.trim().length() < MIN_LENGTH) {
            return suggestions;
        }
        String typed = query.trim();
        Map<String, String> params = new HashMap<>();
        params.put("q", typed);
        params.put("include_over_18", "on");
        params.put("sort", "relevance");
        params.put("limit", SEARCH_LIMIT);
        // The search starts now on an IO thread, alongside the suggestions, which Relay loads on its
        // own thread one text at a time. The suggestions then wait for it on that thread, so results
        // still reach Relay in the order the texts were typed.
        CountDownLatch searched = new CountDownLatch(1);
        AtomicReference<Object> found = new AtomicReference<>(NO_RESULTS);
        Subscription search = api.getListing("subreddits/search", params)
                .U(Schedulers.d())
                .T(response -> {
                    found.set(response);
                    searched.countDown();
                }, error -> {
                    Log.w(TAG, "Subreddit search failed: " + error);
                    searched.countDown();
                });
        return suggestions.z(result -> {
            try {
                if (!searched.await(SEARCH_WAIT_MS, TimeUnit.MILLISECONDS)) {
                    Log.w(TAG, "Subreddit search took too long");
                    search.e();
                    return result;
                }
            } catch (InterruptedException e) {
                // Relay dropped this text (the box was closed): pass the suggestions on as they are.
                search.e();
                Thread.currentThread().interrupt();
                return result;
            }
            return merge(result, found.get(), typed, limit);
        });
    }

    private static Object merge(Object result, Object found, String typed, int limit) {
        try {
            RedditListing suggestions = listing(result);
            if (suggestions == null || suggestions.children == null) return result;
            // Reddit's own suggestions all stay; at most as many NSFW ones as Relay asked for are added.
            List matches = nsfwMatches(found, typed, suggestions.children, limit);
            if (matches.isEmpty()) return result;

            List<RedditSubreddit> subreddits = new ArrayList<>();
            List others = new ArrayList();
            for (Object child : suggestions.children) {
                if (child instanceof RedditSubreddit) subreddits.add((RedditSubreddit) child);
                else others.add(child);
            }
            subreddits.addAll(matches);
            String key = typed.toLowerCase(Locale.ROOT);
            // Stable: subreddits with as many subscribers keep Reddit's order.
            Collections.sort(subreddits, (a, b) -> {
                boolean aExact = key.equals(lower(a.displayName));
                boolean bExact = key.equals(lower(b.displayName));
                if (aExact != bExact) return aExact ? -1 : 1;
                return Integer.compare(b.subscribers, a.subscribers);
            });
            List merged = new ArrayList(subreddits);
            merged.addAll(others);
            suggestions.children = merged;
            debug("Added " + matches.size() + " NSFW subreddits for \"" + typed + "\"");
        } catch (RuntimeException e) {
            Log.w(TAG, "Couldn't add NSFW subreddits", e);
        }
        return result;
    }

    /** The listing in a successful suggestions response, or null. */
    private static RedditListing listing(Object result) {
        if (!(result instanceof Result)) return null;
        Result wrapped = (Result) result;
        if (wrapped.c()) return null;
        Response response = wrapped.d();
        if (response == null || !response.f()) return null;
        Object body = response.a();
        if (!(body instanceof RedditResponse)) return null;
        Object data = ((RedditResponse) body).data;
        return data instanceof RedditListing ? (RedditListing) data : null;
    }

    /** NSFW subreddits in the search results whose names start with the typed text. */
    private static List nsfwMatches(Object found, String typed, List shown, int limit) {
        List<RedditSubreddit> matches = new ArrayList<>();
        if (!(found instanceof RedditResponse)) return matches;
        Object data = ((RedditResponse) found).data;
        if (!(data instanceof RedditListing) || ((RedditListing) data).children == null) return matches;

        Set<String> seen = new HashSet<>();
        for (Object child : shown) {
            if (child instanceof RedditSubreddit) seen.add(lower(((RedditSubreddit) child).displayName));
        }
        String prefix = typed.toLowerCase(Locale.ROOT);
        for (Object child : ((RedditListing) data).children) {
            if (!(child instanceof RedditSubreddit)) continue;
            RedditSubreddit subreddit = (RedditSubreddit) child;
            String name = lower(subreddit.displayName);
            if (!subreddit.over18 || subreddit.quarantine || name == null || !name.startsWith(prefix)) continue;
            if (seen.add(name)) matches.add(subreddit);
        }
        Collections.sort(matches, (a, b) -> Integer.compare(b.subscribers, a.subscribers));
        return matches.size() > limit ? new ArrayList<>(matches.subList(0, limit)) : matches;
    }

    private static String lower(String name) {
        return name == null ? null : name.toLowerCase(Locale.ROOT);
    }
}
