// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.reddit.api;

import android.os.SystemClock;
import android.util.Log;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.reddit.api.MoreComments;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.json.JSONArray;

/** Answers the apps' {@code /api/morechildren} ({@link MoreComments}) from comment pages fetched with their token. */
public final class CommentPages {
    private static final String TAG = "edbfi";
    private static final int IDLE_SECONDS = 30;
    private static final ExecutorService POOL = pool();

    private CommentPages() {}

    /**
     * The endpoint's answer for {@code wanted}, from comment pages on {@code origin}, the one the app sent its token to,
     * requested over {@code transport} with {@code headers}, the token and Reddit's User-Agent among them. {@code flags}
     * is the query the app's own comment requests start with, and {@code firstPage} the first wanted comment's page when
     * the app already has it; either may be null. Blocks for at most {@link MoreComments#ANSWER_DEADLINE_MS}. Throws
     * when no comment could be loaded, and {@link java.util.concurrent.CancellationException} soon after the app gives up.
     */
    public static byte[] answer(Http.Transport transport, MoreComments.Wanted wanted, String origin, String flags,
            byte[] firstPage, Map<String, String> headers, MoreComments.Canceled canceled) throws Exception {
        String host = URI.create(origin).getHost();
        JSONArray first = firstPage == null ? null : new JSONArray(new String(firstPage, StandardCharsets.UTF_8));
        // Tells accounts apart without keeping their tokens.
        int account = Objects.hashCode(headers.get("Authorization"));
        return MoreComments.answer(wanted, origin, flags, first, url -> page(transport, url, host, headers), account,
                SystemClock::elapsedRealtime, canceled, POOL, MoreComments.ANSWER_DEADLINE_MS)
                .toString().getBytes(StandardCharsets.UTF_8);
    }

    /** One comment page, following redirects only on {@code host} ({@link RedditApi}). */
    private static Http.Reply page(Http.Transport transport, String url, String host,
            Map<String, String> headers) throws IOException {
        try {
            Http.Reply reply = RedditApi.get(transport, url, host, headers, MoreComments.PAGE_TIMEOUT_MS);
            if (reply.status != 200) Log.w(TAG, "Reddit returned " + reply.status + " for " + url);
            return reply;
        } catch (IOException error) {
            Log.w(TAG, "Comment page failed: " + url, error);
            throw error;
        }
    }

    /** {@link MoreComments#THREADS} threads, which end once idle. */
    private static ExecutorService pool() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(MoreComments.THREADS, MoreComments.THREADS, IDLE_SECONDS,
                TimeUnit.SECONDS, new LinkedBlockingQueue<>(), task -> {
                    Thread thread = new Thread(task, "edbfi-more-comments");
                    thread.setDaemon(true);
                    return thread;
                });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }
}
