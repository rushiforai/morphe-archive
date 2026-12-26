// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.api;

import android.net.Uri;
import android.util.Log;
import androidx.core.util.c;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.reddit.api.MoreComments;
import app.edbfi.behaviour.reddit.api.MoreComments.Wanted;
import app.edbfi.behaviour.reddit.api.PostPage;
import app.edbfi.runtime.reddit.api.CommentPages;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;

/**
 * One request of rif's more-comments loader, which keeps it until it parses the reply. rif sends the first comment page
 * through its own engine. This then reads the other pages with the same headers.
 */
public final class CommentRequest {
    private static final String TAG = "edbfi";

    private final List<?> form;
    /** Null for an unexpected form, whose request stays rif's. */
    private final Wanted wanted;
    private String token;
    private String origin;

    public CommentRequest(List<?> form) {
        this.form = form;
        this.wanted = wanted(form);
    }

    /** AndroidX Pair and its fields are renamed in rif. */
    private static Wanted wanted(List<?> form) {
        try {
            Map<String, String> fields = new LinkedHashMap<>();
            for (Object entry : form) {
                c pair = (c) entry;
                fields.put((String) pair.a, (String) pair.b);
            }
            return MoreComments.wanted(fields);
        } catch (RuntimeException error) {
            // The exception message can contain the entire form.
            Log.w(TAG, "Unexpected more comments form (" + error.getClass().getSimpleName() + ")");
            return null;
        }
    }

    /** What rif requests instead of {@code endpoint}. */
    public Uri uri(Uri endpoint) {
        return wanted == null ? endpoint : Uri.parse(firstPage(origin(endpoint)));
    }

    String firstPage(String origin) {
        return MoreComments.pageUrl(origin, null, wanted.post, wanted.ids.get(0), false, wanted.sort);
    }

    /** The form rif sends. Without one it sends a GET, as the page needs. */
    public List<?> form() {
        return wanted == null ? form : null;
    }

    /**
     * rif's engine sends each request, retries included, with this token to this URI. It has a token only for requests
     * it moved to https://oauth.reddit.com, so the token goes nowhere else.
     */
    public void sending(String token, Uri uri) {
        sending(token, origin(uri));
    }

    void sending(String token, String origin) {
        this.token = token;
        this.origin = origin;
    }

    private static String origin(Uri uri) {
        return uri.getScheme() + "://" + uri.getEncodedAuthority();
    }

    /** The endpoint's answer from the first page in {@code body} and the other pages. */
    public InputStream answer(InputStream body, String userAgent, MoreComments.Canceled canceled) throws IOException {
        if (wanted == null) return body;
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent", userAgent);
        if (token != null && !token.isEmpty()) headers.put("Authorization", "bearer " + token);
        try {
            return new ByteArrayInputStream(CommentPages.answer(Http.NETWORK, wanted, origin, null,
                    Http.read(body, PostPage.MAX_BYTES), headers, canceled));
        } catch (InterruptedException error) {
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
}
