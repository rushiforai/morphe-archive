// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.morecomments;

import android.net.Uri;
import android.util.Log;
import androidx.core.util.c;
import app.edbfi.behaviour.reddit.api.MoreComments;
import app.edbfi.behaviour.reddit.api.MoreComments.Page;
import app.edbfi.behaviour.reddit.api.MoreComments.Wanted;
import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.reddit.api.RedditApi;
import app.reseam.runtime.Export;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;

/**
 * rif's "load more comments" loader, which posts to {@code /api/morechildren.json}, which Reddit refuses (403). The
 * loader asks for the first wanted comment's page instead, through rif's request engine, and its reply is turned into
 * the endpoint's answer by {@link MoreComments}, which fetches the other pages with the engine's token.
 *
 * <p>The patch calls {@link #wanted} and {@link #pageUri} as the loader is made, keeps what the engine sends each
 * request with in fields of the loader, and passes them to {@link #answer} before the loader parses its reply.
 */
public final class MoreCommentsLoader {
    private static final String TAG = "edbfi";

    private static ExecutorService pool;

    private MoreCommentsLoader() {}

    /** What rif's form asks for, or null for a form that doesn't name a post and comments: rif's own request goes out. */
    @Export
    public static Object wanted(List<?> form) {
        try {
            Map<String, String> fields = new LinkedHashMap<>();
            for (Object entry : form) {
                c pair = (c) entry;
                fields.put((String) pair.a, (String) pair.b);
            }
            return MoreComments.wanted(fields);
        } catch (RuntimeException error) {
            Log.w(TAG, "Unexpected more comments form", error);
            return null;
        }
    }

    /** The first wanted comment's page on the endpoint's host, which rif's engine moves to oauth.reddit.com. */
    @Export
    public static Uri pageUri(Uri endpoint, Object wanted) {
        Wanted request = (Wanted) wanted;
        return Uri.parse(MoreComments.pageUrl(endpoint.getScheme() + "://" + endpoint.getEncodedAuthority(), null,
                request.post, request.ids.get(0), false, request.sort));
    }

    /**
     * The endpoint's answer, from the first page, {@code body}, and the others fetched on {@code uri}'s host with
     * {@code token}, the URI and token rif's engine sent the first page's request with. Returns {@code body} for a
     * loader whose form didn't read. {@code userAgent} is the one rif sends Reddit, Spoof client's when applied.
     */
    @Export
    public static InputStream answer(InputStream body, Object loader, Object wanted, String token, Uri uri,
            String userAgent) throws IOException {
        if (!(wanted instanceof Wanted)) return body;
        if (uri == null || uri.getHost() == null) throw new IOException("No request URI for more comments");
        final String host = uri.getHost();
        final Thread caller = Thread.currentThread();
        try {
            byte[] page = Http.read(body, RedditApi.MAX_BYTES);
            JSONArray firstPage = new JSONArray(new String(page, StandardCharsets.UTF_8));
            String answer = MoreComments.answer((Wanted) wanted, uri.getScheme() + "://" + uri.getEncodedAuthority(),
                    null, firstPage, url -> page(url, host, token, userAgent),
                    () -> isLoadCanceled(loader) || caller.isInterrupted(), pool(),
                    MoreComments.ANSWER_DEADLINE_MS).toString();
            return new ByteArrayInputStream(answer.getBytes(StandardCharsets.UTF_8));
        } catch (InterruptedException error) {
            // rif stopped the loader's thread: no failure to log.
            Thread.currentThread().interrupt();
            throw new IOException("More comments canceled", error);
        } catch (CancellationException error) {
            throw new IOException("More comments canceled", error);
        } catch (IOException error) {
            Log.w(TAG, "More comments failed", error);
            throw error;
        } catch (Exception error) {
            Log.w(TAG, "More comments failed", error);
            throw new IOException("More comments failed", error);
        }
    }

    /** Whether rif gave up on the loader's work: {@code AsyncTaskLoader.isLoadInBackgroundCanceled()}. */
    @Export
    public static boolean isLoadCanceled(Object loader) {
        // Bound at patch time to rif's renamed method.
        throw new AssertionError();
    }

    /**
     * One comment page with rif's token and User-Agent, through the system's proxy. Each hop must be an https Reddit
     * API URL on {@code host}, the one rif's engine sent the token to ({@link RedditApi}).
     */
    private static Page page(String url, String host, String token, String userAgent) throws IOException {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent", userAgent);
        if (token != null && !token.isEmpty()) headers.put("Authorization", "bearer " + token);
        try {
            Http.Reply reply = RedditApi.get(Http.NETWORK, url, host, headers, MoreComments.PAGE_TIMEOUT_MS);
            if (reply.status != 200) Log.w(TAG, "Reddit returned " + reply.status + " for " + url);
            return RedditApi.commentPage(reply);
        } catch (IOException error) {
            Log.w(TAG, "Comment page failed: " + url, error);
            throw error;
        }
    }

    private static synchronized ExecutorService pool() {
        if (pool == null) {
            pool = Executors.newFixedThreadPool(MoreComments.THREADS, task -> {
                Thread thread = new Thread(task, "edbfi-more-comments");
                thread.setDaemon(true);
                return thread;
            });
        }
        return pool;
    }
}
