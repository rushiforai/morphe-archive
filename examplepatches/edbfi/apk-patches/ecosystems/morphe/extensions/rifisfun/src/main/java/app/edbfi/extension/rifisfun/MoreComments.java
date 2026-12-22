// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.util.Log;
import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.reddit.api.RedditApi;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Answers the app's {@code POST /api/morechildren.json}, which Reddit refuses (403), from the comment pages
 * {@code /comments/<post>/_/<comment>.json}, which it still serves; {@code app.edbfi.behaviour.reddit.api.MoreComments}
 * builds the answer.
 *
 * <p>The app's own request becomes a GET of the first wanted comment's page, so it still goes through the app's
 * throttle and rate-limit reading; the other pages are fetched from the reply, with the request's token.
 */
public final class MoreComments {
    static final RequestHook.Handler HANDLER = new RequestHook.Handler() {
        @Override
        protected boolean isOn() {
            return isEnabled();
        }

        @Override
        protected boolean handles(RequestHook.Request request) {
            return MoreComments.handles(request.appUrl);
        }

        @Override
        protected void rewrite(RequestHook.Request request) {
            app.edbfi.behaviour.reddit.api.MoreComments.Wanted wanted =
                    app.edbfi.behaviour.reddit.api.MoreComments.wanted(request.form);
            request.url = app.edbfi.behaviour.reddit.api.MoreComments.pageUrl(origin(request.appUrl), null,
                    wanted.post, wanted.ids.get(0), false, wanted.sort);
            request.sendWithoutForm();
        }

        @Override
        protected InputStream response(final RequestHook.Request request, InputStream body) throws Exception {
            app.edbfi.behaviour.reddit.api.MoreComments.Wanted wanted =
                    app.edbfi.behaviour.reddit.api.MoreComments.wanted(request.form);
            byte[] page = Http.read(body, RedditApi.MAX_BYTES);
            JSONArray firstPage = new JSONArray(new String(page, StandardCharsets.UTF_8));
            final Thread caller = Thread.currentThread();
            JSONObject answer = app.edbfi.behaviour.reddit.api.MoreComments.answer(wanted, origin(request.appUrl),
                    null, firstPage, url -> page(request, url),
                    () -> request.isCancelled() || caller.isInterrupted(), pool(),
                    app.edbfi.behaviour.reddit.api.MoreComments.ANSWER_DEADLINE_MS);
            return new ByteArrayInputStream(answer.toString().getBytes(StandardCharsets.UTF_8));
        }
    };

    private static final String PATH = "/api/morechildren";

    private static ExecutorService pool;

    private MoreComments() {}

    /** Turned on by the "Fix load more comments" patch. */
    public static boolean isEnabled() {
        return false;
    }

    /** Whether the URL is the endpoint, with or without {@code .json}, on a Reddit API host. Cheap for other URLs. */
    static boolean handles(String url) {
        if (url == null || !url.contains(PATH)) return false;
        try {
            return app.edbfi.behaviour.reddit.api.MoreComments.isEndpoint(new URI(url).getPath())
                    && RequestHook.isRedditApi(url);
        } catch (URISyntaxException error) {
            return false;
        }
    }

    /** The scheme and host of the app's URL, where the comment pages are read with the same token. */
    static String origin(String url) {
        URI uri = URI.create(url);
        return uri.getScheme() + "://" + uri.getHost();
    }

    /** One comment page with the request's token and Reddit's User-Agent, following checked redirects. */
    private static app.edbfi.behaviour.reddit.api.MoreComments.Page page(RequestHook.Request request, String url)
            throws IOException {
        try {
            Http.Reply reply = request.get(url, app.edbfi.behaviour.reddit.api.MoreComments.PAGE_TIMEOUT_MS);
            if (reply.status != 200) Log.w(App.TAG, "Reddit returned " + reply.status + " for " + url);
            return RedditApi.commentPage(reply);
        } catch (IOException error) {
            Log.w(App.TAG, "Comment page failed: " + url, error);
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
