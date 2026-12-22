// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.edbfi.runtime.net.http.Http;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

/** rif's request hook for the endpoint; the answer itself is tested in the shared behaviour. */
public class MoreCommentsTest {
    private static final String ENDPOINT = "https://oauth.reddit.com/api/morechildren.json";

    /** The app's form, as the request hook reads it. */
    private static Map<String, String> appForm(String children) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("link_id", "t3_1xsg0uh");
        form.put("id", "t1_19sfzx2qaf8ww");
        form.put("api_type", "json");
        form.put("r", "AskReddit");
        form.put("children", children);
        form.put("sort", "confidence");
        return form;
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
        RequestHook.Request request = new RequestHook.Request(null, ENDPOINT, "token", appForm("19sfzx2qaf8ww,19sgymk4pl9ls"));
        MoreComments.HANDLER.rewrite(request);
        assertEquals("https://oauth.reddit.com/comments/1xsg0uh/_/19sfzx2qaf8ww.json?limit=50&sort=confidence",
                request.url);
        assertFalse(request.sendsForm());
    }

    @Test
    public void answersOneCommentFromTheAppsOwnReplyAlone() throws Exception {
        RequestHook.Request request = new RequestHook.Request(null, ENDPOINT, "token", appForm("a"));
        InputStream body = MoreComments.HANDLER.response(request,
                page(comment("a", "t1_p", comment("a1", "t1_a"))));

        JSONObject answer = new JSONObject(new String(Http.read(body, Integer.MAX_VALUE), StandardCharsets.UTF_8));
        assertEquals(Arrays.asList("a under t1_p", "a1 under t1_a"),
                rows(answer.getJSONObject("json").getJSONObject("data").getJSONArray("things")));
    }

    @Test
    public void asksForPagesOnTheAppsHost() {
        assertEquals("https://oauth.reddit.com", MoreComments.origin(ENDPOINT));
    }

    @Test
    public void ownsOnlyTheMoreChildrenEndpoint() {
        assertTrue(MoreComments.handles(ENDPOINT));
        assertTrue(MoreComments.handles("https://oauth.reddit.com/api/morechildren"));
        assertFalse(MoreComments.handles("https://oauth.reddit.com/comments/abc.json?q=/api/morechildren"));
        assertFalse(MoreComments.handles("https://oauth.reddit.com/api/morechildrenx"));
        assertFalse(MoreComments.handles("http://oauth.reddit.com/api/morechildren.json"));
        assertFalse(MoreComments.handles("https://example.com/api/morechildren.json"));
        assertFalse(MoreComments.handles(null));
    }
}
