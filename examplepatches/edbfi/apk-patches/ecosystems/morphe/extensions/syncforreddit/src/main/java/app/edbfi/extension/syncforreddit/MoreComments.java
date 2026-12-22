// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import android.util.Log;
import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.reddit.api.RedditApi;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

/**
 * Answers the app's {@code POST /api/morechildren}, which Reddit refuses this client (403), from the comment pages
 * {@code /comments/<post>/_/<comment>}, which it still serves; {@code app.edbfi.behaviour.reddit.api.MoreComments}
 * builds the answer.
 */
public final class MoreComments {
    private static final String HOST = "oauth.reddit.com";
    private static final String API = "https://" + HOST;
    private static final String ENDPOINT = API + "/api/morechildren";
    // As in the app's own comment requests.
    private static final String FLAGS = "always_show_media=1&profile_img=true";

    private static ExecutorService pool;

    private MoreComments() {}

    /** Turned on by the "Fix View more comments" patch. */
    public static boolean isEnabled() {
        return false;
    }

    static boolean handles(String url) {
        return url != null && url.startsWith(ENDPOINT);
    }

    /**
     * Never returns null: the app's own request would only get Reddit's 403. A failure becomes an error response with
     * an empty body, which the app's parser rejects before it changes the list, so the "View more" row stays.
     */
    static NetworkResponse answer(final Request<?> request) {
        try {
            app.edbfi.behaviour.reddit.api.MoreComments.Wanted wanted = app.edbfi.behaviour.reddit.api.MoreComments
                    .wanted(app.edbfi.behaviour.reddit.api.MoreComments.form(request.getBody()));
            final Map<String, String> headers = request.getHeaders();
            JSONObject answer = app.edbfi.behaviour.reddit.api.MoreComments.answer(wanted, API, FLAGS, null,
                    url -> page(url, headers), request::isCanceled, pool(),
                    app.edbfi.behaviour.reddit.api.MoreComments.ANSWER_DEADLINE_MS);
            return VolleyHook.json(200, answer.toString().getBytes(StandardCharsets.UTF_8));
        } catch (InterruptedException error) {
            // Volley stops its network threads this way.
            Thread.currentThread().interrupt();
            return VolleyHook.json(502, new byte[0]);
        } catch (CancellationException error) {
            return VolleyHook.json(502, new byte[0]);
        } catch (Exception error) {
            Log.w(VolleyHook.TAG, "More comments failed", error);
            return VolleyHook.json(502, new byte[0]);
        }
    }

    /** One comment page with the app's own token and User-Agent, following checked redirects ({@link RedditApi}). */
    private static app.edbfi.behaviour.reddit.api.MoreComments.Page page(String url, Map<String, String> headers)
            throws IOException {
        try {
            Http.Reply reply = RedditApi.get(Http.NETWORK, url, HOST, headers,
                    app.edbfi.behaviour.reddit.api.MoreComments.PAGE_TIMEOUT_MS);
            if (reply.status != 200) Log.w(VolleyHook.TAG, "Reddit returned " + reply.status + " for " + url);
            return RedditApi.commentPage(reply);
        } catch (IOException error) {
            Log.w(VolleyHook.TAG, "Comment page failed: " + url, error);
            throw error;
        }
    }

    private static synchronized ExecutorService pool() {
        if (pool == null) {
            pool = Executors.newFixedThreadPool(app.edbfi.behaviour.reddit.api.MoreComments.THREADS, task -> {
                Thread thread = new Thread(task, "edbfi-more-comments");
                thread.setDaemon(true);
                return thread;
            });
        }
        return pool;
    }
}
