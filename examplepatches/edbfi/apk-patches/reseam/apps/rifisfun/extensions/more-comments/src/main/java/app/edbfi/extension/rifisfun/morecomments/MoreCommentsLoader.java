// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.morecomments;

import android.net.Uri;
import android.util.Log;
import androidx.core.util.c;
import app.edbfi.behaviour.reddit.api.AppToken;
import app.edbfi.behaviour.reddit.api.MoreComments;
import app.edbfi.behaviour.reddit.api.MoreComments.Page;
import app.edbfi.behaviour.reddit.api.MoreComments.Wanted;
import app.edbfi.extension.shared.oauth.RedditUserAgent;
import app.reseam.runtime.Export;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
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
    static final int MAX_REDIRECTS = 5;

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
     * loader whose form didn't read. {@code stockUserAgent} is rif's own User-Agent; Spoof client's replaces it.
     */
    @Export
    public static InputStream answer(InputStream body, Object loader, Object wanted, String token, Uri uri,
            String stockUserAgent) throws IOException {
        if (!(wanted instanceof Wanted)) return body;
        if (uri == null || uri.getHost() == null) throw new IOException("No request URI for more comments");
        final String host = uri.getHost();
        final String userAgent = RedditUserAgent.orElse(stockUserAgent);
        final Thread caller = Thread.currentThread();
        try {
            JSONArray firstPage = new JSONArray(new String(readAll(body), StandardCharsets.UTF_8));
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
     * One comment page with rif's token and User-Agent, through the system's proxy. Redirects are followed by hand, at
     * most {@link #MAX_REDIRECTS}, and each hop must be an https Reddit API URL on {@code host}, the one rif's engine
     * sent the token to.
     */
    private static Page page(String url, String host, String token, String userAgent) throws IOException {
        try {
            for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
                if (!allowed(url, host)) throw new IOException("Not a Reddit API URL on " + host + ": " + url);
                HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
                try {
                    connection.setInstanceFollowRedirects(false);
                    connection.setConnectTimeout(MoreComments.PAGE_TIMEOUT_MS);
                    connection.setReadTimeout(MoreComments.PAGE_TIMEOUT_MS);
                    connection.setUseCaches(false);
                    connection.setRequestProperty("User-Agent", userAgent);
                    if (token != null && !token.isEmpty()) connection.setRequestProperty("Authorization", "bearer " + token);
                    int status = connection.getResponseCode();
                    String target = redirectTarget(url, status, connection.getHeaderField("Location"));
                    if (target != null) {
                        url = target;
                        continue;
                    }
                    InputStream in = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
                    byte[] page = in == null ? new byte[0] : readAll(in);
                    if (status != 200) Log.w(TAG, "Reddit returned " + status + " for " + url);
                    return new Page(status, connection.getHeaderField("X-Ratelimit-Remaining"),
                            connection.getHeaderField("X-Ratelimit-Reset"), page);
                } finally {
                    connection.disconnect();
                }
            }
            throw new IOException("Too many redirects, last to " + url);
        } catch (IOException error) {
            Log.w(TAG, "Comment page failed: " + url, error);
            throw error;
        }
    }

    /** Whether {@code url} is an https URL on {@code host} that takes Reddit's API token. */
    static boolean allowed(String url, String host) {
        try {
            URI uri = new URI(url);
            return "https".equalsIgnoreCase(uri.getScheme()) && host.equalsIgnoreCase(uri.getHost())
                    && uri.getRawUserInfo() == null && uri.getPort() == -1
                    && AppToken.usesAppToken(uri.getScheme(), uri.getHost(), uri.getPath());
        } catch (URISyntaxException error) {
            return false;
        }
    }

    /** Where a redirect reply to {@code url} points, or null for a reply that isn't a redirect. */
    static String redirectTarget(String url, int status, String location) throws IOException {
        boolean redirect = status == 301 || status == 302 || status == 303 || status == 307 || status == 308;
        if (!redirect || location == null) return null;
        try {
            return new URI(url).resolve(location.trim()).toString();
        } catch (URISyntaxException | IllegalArgumentException error) {
            throw new IOException("Bad redirect from " + url, error);
        }
    }

    private static byte[] readAll(InputStream input) throws IOException {
        try (InputStream stream = input) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[16 * 1024];
            for (int read; (read = stream.read(buffer)) != -1; ) output.write(buffer, 0, read);
            return output.toByteArray();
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
