// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.morecomments;

import android.util.Log;
import app.edbfi.behaviour.reddit.api.MoreComments;
import app.reseam.runtime.Export;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Answers Sync's "View more" request, {@code POST /api/morechildren}, which Reddit refuses (403), at the start of
 * Volley's {@code BasicNetwork.performRequest}, on Volley's network threads. {@link MoreComments} builds the answer
 * from the comment pages {@code /comments/<post>/_/<comment>}, fetched with the request's own token and User-Agent.
 */
public final class MoreCommentsNetwork {
    private static final String TAG = "edbfi";
    private static final String API = "https://oauth.reddit.com";
    private static final String ENDPOINT = API + "/api/morechildren";
    // As in the app's own comment requests.
    private static final String FLAGS = "always_show_media=1&profile_img=true";

    private static ExecutorService pool;

    private MoreCommentsNetwork() {}

    static boolean handles(String url) {
        return url != null && url.startsWith(ENDPOINT);
    }

    /**
     * The answer to Sync's "View more" request, or null for any other request, which Volley then sends itself. Never
     * null for the endpoint: Sync's own request would only get Reddit's 403. A failure becomes an error response with
     * an empty body, which Sync's parser rejects before it changes the list, so the "View more" row stays.
     */
    @Export
    public static NetworkResponse answer(Request<?> request) {
        if (!handles(request.getUrl())) return null;
        try {
            MoreComments.Wanted wanted = MoreComments.wanted(MoreComments.form(request.getBody()));
            Map<String, String> headers = request.getHeaders();
            String answer = MoreComments.answer(wanted, API, FLAGS, null, url -> page(url, headers),
                    request::isCanceled, pool(), MoreComments.ANSWER_DEADLINE_MS).toString();
            return json(200, answer.getBytes(StandardCharsets.UTF_8));
        } catch (InterruptedException error) {
            // Volley stops its network threads this way.
            Thread.currentThread().interrupt();
            return json(502, new byte[0]);
        } catch (CancellationException error) {
            return json(502, new byte[0]);
        } catch (Exception error) {
            Log.w(TAG, "More comments failed", error);
            return json(502, new byte[0]);
        }
    }

    private static NetworkResponse json(int status, byte[] body) {
        Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        headers.put("Content-Type", "application/json");
        return new NetworkResponse(status, body, headers, false, 0);
    }

    /** One comment page with the request's own headers, through the system's proxy, following redirects. */
    private static MoreComments.Page page(String url, Map<String, String> headers) throws IOException {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setInstanceFollowRedirects(true);
            connection.setConnectTimeout(MoreComments.PAGE_TIMEOUT_MS);
            connection.setReadTimeout(MoreComments.PAGE_TIMEOUT_MS);
            connection.setUseCaches(false);
            for (Map.Entry<String, String> header : headers.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }
            int status = connection.getResponseCode();
            InputStream in = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            byte[] body = in == null ? new byte[0] : readAll(in);
            if (status != 200) Log.w(TAG, "Reddit returned " + status + " for " + url);
            return new MoreComments.Page(status, connection.getHeaderField("X-Ratelimit-Remaining"),
                    connection.getHeaderField("X-Ratelimit-Reset"), body);
        } catch (IOException error) {
            Log.w(TAG, "Comment page failed: " + url, error);
            throw error;
        } finally {
            if (connection != null) connection.disconnect();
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
