// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import android.util.Log;
import app.edbfi.behaviour.reddit.api.MoreComments;
import app.edbfi.runtime.reddit.api.CommentPages;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CancellationException;

/**
 * Answers Sync's "View more" request, {@code POST /api/morechildren}, which Reddit refuses (403), on Volley's network
 * threads, from the comment pages ({@link CommentPages}) fetched with the request's own token and User-Agent.
 */
public final class MoreCommentsAnswer {
    private static final String API = "https://oauth.reddit.com";
    private static final String ENDPOINT = API + "/api/morechildren";
    // As in Sync's own comment requests.
    private static final String FLAGS = "always_show_media=1&profile_img=true";

    private MoreCommentsAnswer() {}

    /** The fields of a form-encoded request body. */
    static Map<String, String> form(byte[] body) throws UnsupportedEncodingException {
        Map<String, String> form = new HashMap<>();
        if (body == null) return form;
        for (String field : new String(body, StandardCharsets.UTF_8).split("&")) {
            int equals = field.indexOf('=');
            if (equals <= 0) continue;
            form.put(URLDecoder.decode(field.substring(0, equals), "UTF-8"),
                    URLDecoder.decode(field.substring(equals + 1), "UTF-8"));
        }
        return form;
    }

    static boolean handles(String url) {
        return url != null && url.startsWith(ENDPOINT);
    }

    /**
     * The answer to Sync's "View more" request, or null for any other request, which Volley then sends itself. Never
     * null for the endpoint: Sync's own request would only get Reddit's 403. A failure becomes an error response with
     * an empty body, which Sync's parser rejects before it changes the list, so the "View more" row stays.
     */
    public static NetworkResponse answer(Request<?> request, SyncHttp.Client client) {
        if (!handles(request.getUrl())) return null;
        try {
            MoreComments.Wanted wanted = MoreComments.wanted(form(request.getBody()));
            return Answers.json(200, CommentPages.answer(new SyncHttp(client), wanted, API,
                    FLAGS, null, request.getHeaders(), request::isCanceled));
        } catch (InterruptedException error) {
            // Volley stops its network threads this way.
            Thread.currentThread().interrupt();
        } catch (CancellationException error) {
            // Sync gave up on it: no failure to log.
        } catch (Exception error) {
            Log.w(Answers.TAG, "More comments failed", error);
        }
        return Answers.failure();
    }
}
