// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import android.util.Log;
import app.edbfi.runtime.reddit.api.RandomSubreddits;
import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.nio.charset.StandardCharsets;

/**
 * Answers Sync's request for a random subreddit, {@code /r/random.json}, which Reddit retired (404), on Volley's network
 * threads. Sync reads only the first post's subreddit from it, asks again if the user filters that one out, and else
 * opens it. {@code /r/randnsfw.json} goes on to Reddit and fails: it must never open a subreddit picked for Random.
 */
public final class RandomAnswer {
    private static final String API = "https://oauth.reddit.com";
    private static final String ENDPOINT = API + "/r/random.json";

    private RandomAnswer() {}

    /** Not the posts of r/random ({@code /r/random/hot.json}), which only an ordinary feed asks for. */
    static boolean handles(String url) {
        return url != null && (url.equals(ENDPOINT) || url.startsWith(ENDPOINT + "?"));
    }

    /** A listing with one post, which has nothing but the subreddit's name. */
    static byte[] listing(String subreddit) {
        return ("{\"data\":{\"children\":[{\"data\":{\"subreddit\":\"" + subreddit + "\"}}]}}").getBytes(StandardCharsets.UTF_8);
    }

    /**
     * The answer to Sync's request for a random subreddit, or null for any other request, which Volley then sends itself.
     * A failure becomes an error response, which Sync reports as "Error grabbing random subreddit".
     */
    public static NetworkResponse answer(Request<?> request, SyncHttp.Client client) {
        if (!handles(request.getUrl())) return null;
        try {
            String subreddit = RandomSubreddits.pick(new SyncHttp(client), API, request.getHeaders(), false);
            if (subreddit != null) return Answers.json(200, listing(subreddit));
        } catch (AuthFailureError error) {
            Log.w(Answers.TAG, "Random failed", error);
        }
        return Answers.failure();
    }
}
