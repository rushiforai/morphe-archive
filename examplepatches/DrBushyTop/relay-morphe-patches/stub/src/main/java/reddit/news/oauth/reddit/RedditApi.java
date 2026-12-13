package reddit.news.oauth.reddit;

import java.util.Map;

import rx.Observable;

/** Relay's Retrofit interface for oauth.reddit.com. */
public interface RedditApi {
    /** GET {path} with query parameters; emits a RedditResponse holding a RedditListing. */
    Observable getListing(String path, Map map);

    /**
     * GET /api/subreddit_autocomplete_v2: Reddit's subreddit suggestions for a typed name. Emits a
     * Retrofit Result holding a RedditResponse with a RedditListing.
     */
    Observable getAutoCompleteSubredditsV2(String query, boolean includeOver18, boolean includeProfiles,
                                           int limit, boolean typeaheadActive);
}
