// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.reddit.api;

import android.util.Log;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.reddit.api.PopularSubreddits;
import java.io.IOException;
import java.util.Map;
import java.util.Random;

/** The app's picks for Random ({@link PopularSubreddits}), kept while its process lives and never stored. */
public final class RandomSubreddits {
    private static final String TAG = "edbfi";
    private static final PopularSubreddits POPULAR = new PopularSubreddits(new Random());

    private RandomSubreddits() {}

    /**
     * {@link PopularSubreddits#pick}, or null for a failure too. With {@code startOver} it picks again at once when every
     * subreddit has come: only for an app that never asks again by itself. Blocks.
     */
    public static String pick(Http.Transport transport, String origin, Map<String, String> headers, boolean startOver) {
        try {
            String subreddit = POPULAR.pick(transport, origin, headers);
            if (subreddit == null && startOver) subreddit = POPULAR.pick(transport, origin, headers);
            Log.i(TAG, subreddit == null ? "Random has shown every popular subreddit once" : "Random: r/" + subreddit);
            return subreddit;
        } catch (IOException error) {
            Log.w(TAG, "Random failed", error);
            return null;
        }
    }
}
