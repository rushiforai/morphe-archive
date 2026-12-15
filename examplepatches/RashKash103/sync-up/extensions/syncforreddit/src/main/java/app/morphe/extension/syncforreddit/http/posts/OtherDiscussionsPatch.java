package app.morphe.extension.syncforreddit.http.posts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.requests.PatchedditInterceptor;
import app.morphe.extension.syncforreddit.api.RedditCredentials;
import okhttp3.HttpUrl;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Finds the other posts of a link through Reddit search, which is where Reddit still answers.
 *
 * <p>Sync's <i>Other discussions</i> opens a feed built on
 * {@code https://ssl.reddit.com/submit.json?url=<the link>}, which once listed every post of that
 * link. Reddit now redirects it to its website, and refuses {@code /api/info?url=} beside it to
 * third-party apps with a block page, so the feed comes up empty. A search for
 * {@code url:<the link>} on {@code oauth.reddit.com} lists the same posts, this one included,
 * and is asked instead. Sync's own paging and media parameters are carried across, so the feed
 * loads further pages as any other does.
 *
 * @noinspection unused
 */
public class OtherDiscussionsPatch extends PatchedditInterceptor {
    private static final String OAUTH_HOST = "oauth.reddit.com";

    /** What Sync carries on a feed request, all of which a search understands too. */
    private static final String[] CARRIED = {
            "after", "before", "count", "limit", "sr_detail", "always_show_media", "raw_json",
    };

    @Override
    public boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    @NonNull
    @Override
    protected Response doIntercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        HttpUrl search = searchFor(request.url());
        if (search == null) {
            return chain.proceed(request);
        }

        Request.Builder asked = request.newBuilder().url(search).get();
        // The old request went to another host, so it may not carry the account's token.
        if (request.header("Authorization") == null) {
            String authorization = RedditCredentials.authorization();
            if (authorization != null) {
                asked.header("Authorization", authorization);
            }
        }
        Logger.printInfo(() -> "other discussions: searching for " + search.queryParameter("q"));
        return chain.proceed(asked.build());
    }

    /**
     * @return The search to ask in place of an <i>Other discussions</i> request, or null where
     *         this is not one.
     */
    @Nullable
    static HttpUrl searchFor(HttpUrl url) {
        String host = url.host().toLowerCase(Locale.ROOT);
        if (!host.equals("reddit.com") && !host.endsWith(".reddit.com")) {
            return null;
        }
        if (!url.encodedPath().equals("/submit.json")) {
            return null;
        }
        String link = url.queryParameter("url");
        if (link == null || link.trim().isEmpty()) {
            return null;
        }
        HttpUrl.Builder search = new HttpUrl.Builder()
                .scheme("https")
                .host(OAUTH_HOST)
                .encodedPath("/search.json")
                .addQueryParameter("q", "url:" + link.trim())
                .addQueryParameter("include_over_18", "on");
        for (String name : CARRIED) {
            String value = url.queryParameter(name);
            if (value != null) {
                search.addQueryParameter(name, value);
            }
        }
        return search.build();
    }
}
