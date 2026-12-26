// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import androidx.core.util.c;
import app.edbfi.behaviour.net.http.Http;
import app.edbfi.behaviour.reddit.api.MoreComments.Canceled;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class CommentRequestTest {
    private static final String ORIGIN = "https://oauth.reddit.com";

    private static c pair(String key, String value) {
        c pair = new c();
        pair.a = key;
        pair.b = value;
        return pair;
    }

    private static CommentRequest request(String children) {
        CommentRequest request = new CommentRequest(Arrays.asList(pair("link_id", "t3_1xsg0uh"),
                pair("id", "t1_19sfzx2qaf8ww"), pair("api_type", "json"), pair("r", "AskReddit"),
                pair("children", children), pair("sort", "confidence")));
        request.sending("token", ORIGIN);
        return request;
    }

    private static JSONObject comment(String id, String parent, JSONObject... replies) throws JSONException {
        JSONObject data = new JSONObject().put("id", id).put("name", "t1_" + id).put("parent_id", parent)
                .put("link_id", "t3_1xsg0uh").put("body", "comment " + id);
        if (replies.length == 0) {
            data.put("replies", "");
        } else {
            JSONArray children = new JSONArray();
            for (JSONObject reply : replies) children.put(reply);
            data.put("replies", new JSONObject().put("kind", "Listing")
                    .put("data", new JSONObject().put("children", children)));
        }
        return new JSONObject().put("kind", "t1").put("data", data);
    }

    private static InputStream page(JSONObject... comments) throws JSONException {
        JSONArray children = new JSONArray();
        for (JSONObject comment : comments) children.put(comment);
        JSONArray page = new JSONArray().put(new JSONObject().put("kind", "Listing"))
                .put(new JSONObject().put("kind", "Listing").put("data", new JSONObject().put("children", children)));
        return new ByteArrayInputStream(page.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static List<String> rows(JSONArray things) throws JSONException {
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < things.length(); i++) {
            JSONObject data = things.getJSONObject(i).getJSONObject("data");
            assertEquals("", data.get("replies"));
            rows.add(data.getString("id") + " under " + data.getString("parent_id"));
        }
        return rows;
    }

    @Test
    public void sendsTheAppsRequestAsAGetOfTheFirstCommentsPage() throws Exception {
        CommentRequest request = request("19sfzx2qaf8ww,19sgymk4pl9ls");
        assertEquals("https://oauth.reddit.com/comments/1xsg0uh/_/19sfzx2qaf8ww.json?limit=50&sort=confidence",
                request.firstPage(ORIGIN));
        assertNull(request.form());
    }

    @Test
    public void leavesAnUnexpectedFormToRif() throws Exception {
        List<List<?>> forms = Arrays.asList(Arrays.asList("Pair{link_id t3_abc}", "Pair{children a}"),
                Arrays.asList(pair("link_id", "t3_abc"), pair("children", "")));
        for (List<?> form : forms) {
            CommentRequest request = new CommentRequest(form);
            assertSame(form, request.form());
            InputStream body = page();
            assertSame(body, request.answer(body, "rif", () -> false));
        }
    }

    @Test
    public void reportsCancellationAsAnIoFailure() {
        IOException error = assertThrows(IOException.class, () ->
                request("a").answer(page(), "rif", () -> true));
        assertTrue(error.getCause() instanceof CancellationException);
    }

    @Test
    public void restoresTheInterruptWhenWaitingForACommentPage() {
        Thread caller = Thread.currentThread();
        CountDownLatch release = new CountDownLatch(1);
        Canceled interruptFromWorker = () -> {
            if (Thread.currentThread() == caller) return false;
            // Keep the worker's result pending so the interrupt reaches the caller while it waits.
            caller.interrupt();
            try {
                release.await();
            } catch (InterruptedException canceled) {
                Thread.currentThread().interrupt();
            }
            return true;
        };
        try {
            IOException error = assertThrows(IOException.class, () ->
                    request("a,b").answer(page(), "rif", interruptFromWorker));
            assertTrue(error.getCause() instanceof InterruptedException);
            assertTrue(caller.isInterrupted());
        } finally {
            release.countDown();
            Thread.interrupted();
        }
    }

    @Test
    public void answersOneCommentFromTheAppsOwnReplyAlone() throws Exception {
        InputStream body = request("a").answer(page(comment("a", "t1_p", comment("a1", "t1_a"))), "rif",
                () -> false);

        JSONObject answer = new JSONObject(new String(Http.read(body, Integer.MAX_VALUE), StandardCharsets.UTF_8));
        assertEquals(Arrays.asList("a under t1_p", "a1 under t1_a"),
                rows(answer.getJSONObject("json").getJSONObject("data").getJSONArray("things")));
    }
}
