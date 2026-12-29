// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.api;

import app.edbfi.behaviour.reddit.links.RedditHost;
import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * rif's request for the posts of {@code /r/random}, with or without a sort: {@code /r/random/.json},
 * {@code /r/random/top/.json?t=week}. {@code /r/randnsfw} is not one: it must never show a subreddit picked for Random.
 */
public final class RandomFeed {
    private static final Pattern PATH = Pattern.compile(
            "/r/(?i:random)((?:/(?:best|hot|new|rising|controversial|top|gilded))?/?(?:\\.json)?)");

    private final URI uri;
    private final String rest;

    private RandomFeed(URI uri, String rest) {
        this.uri = uri;
        this.rest = rest;
    }

    /** The request with this URL, or null for any other. */
    public static RandomFeed parse(String url) {
        URI uri = RedditHost.parse(url);
        if (uri == null || uri.getRawPath() == null) return null;
        Matcher path = PATH.matcher(uri.getRawPath());
        return path.matches() ? new RandomFeed(uri, path.group(1)) : null;
    }

    /** Where rif sends it, and the token with it. */
    public String origin() {
        return uri.getScheme() + "://" + uri.getRawAuthority();
    }

    /** The same request for a subreddit's posts, its sort and query kept. */
    public String of(String subreddit) {
        return origin() + "/r/" + subreddit + rest + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
    }
}
