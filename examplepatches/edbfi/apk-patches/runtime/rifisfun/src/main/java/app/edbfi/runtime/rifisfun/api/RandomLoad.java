// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.api;

import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.rifisfun.api.RandomFeed;
import app.edbfi.runtime.reddit.api.RandomSubreddits;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sends rif's requests for {@code /r/random} to a random subreddit instead. rif still thinks of the feed as r/random and
 * takes the subreddit's name from its posts, as it did when Reddit redirected it.
 */
public final class RandomLoad {
    /** rif's User-Agent, asked for only when it is needed: every request of rif's loaders comes past here. */
    public interface UserAgent {
        String get();
    }

    /** Changes the URL of the request rif is about to send. */
    public interface Request {
        void setUrl(String url);
    }

    private RandomLoad() {}

    /**
     * Changes {@code request}, which rif sends to {@code url} with {@code token} (null or empty for none), if it is for
     * Random. It stays as it is when there is no subreddit for it, so that rif reports Reddit's failure.
     */
    public static void redirect(Request request, String url, String token, UserAgent userAgent) {
        RandomFeed feed = RandomFeed.parse(url);
        if (feed == null) return;
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent", userAgent.get());
        if (token != null && !token.isEmpty()) headers.put("Authorization", "bearer " + token);
        String subreddit = RandomSubreddits.pick(Http.NETWORK, feed.origin(), headers, true);
        if (subreddit != null) request.setUrl(feed.of(subreddit));
    }
}
