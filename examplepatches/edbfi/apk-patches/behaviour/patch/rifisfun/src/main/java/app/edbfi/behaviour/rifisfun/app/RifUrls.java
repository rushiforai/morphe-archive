// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.app;

/** URLs the patches replace in rif is fun, and what they put there: a typo in those would only fail in the app. */
public final class RifUrls {
    private RifUrls() {}

    /** The login's redirect URI, which Spoof client's option replaces. */
    public static final String STOCK_REDIRECT = "redditisfun://auth";

    public static final String STOCK_AUTHORIZE = "https://old.reddit.com/api/v1/authorize.compact";

    /**
     * The login page. rif sent old.reddit.com's compact one, which now redirects to the full one; www.reddit.com serves
     * Reddit's current login on the same page.
     */
    public static final String AUTHORIZE = "https://www.reddit.com/api/v1/authorize";

    public static final String STOCK_YOUTUBE_ORIGIN = "https://www.youtube.com";

    /**
     * YouTube's embedded player wants the embedding app named in the Referer, {@code https://<app ID>}; a WebView page
     * sets it with its base URL. rif's player page claimed to be www.youtube.com, which YouTube now refuses.
     */
    public static final String YOUTUBE_ORIGIN = "https://com.andrewshu.android.reddit";
}
