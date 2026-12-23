// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import app.edbfi.behaviour.reddit.media.GalleryListing;
import app.edbfi.behaviour.reddit.media.GalleryRepair;
import app.edbfi.runtime.net.http.Http;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class GalleriesTest {
    private static final String INFO = "https://oauth.reddit.com/api/info.json?raw_json=1&id=t3_";
    private static final String FAILED = "{\"status\":\"failed\"}";
    private static final String VALID = "{\"status\":\"valid\",\"e\":\"Image\",\"m\":\"image/jpg\","
            + "\"s\":{\"u\":\"https://preview.redd.it/ok.jpg\",\"x\":10,\"y\":10}}";

    /** Answers HEAD requests for the URLs it was given, and notes each one asked. */
    private static final class FakeProbe implements GalleryRepair.Probe {
        final Set<String> existing;
        final List<String> asked = new ArrayList<>();

        FakeProbe(String... existing) {
            this.existing = new HashSet<>(Arrays.asList(existing));
        }

        @Override
        public boolean exists(String url) {
            asked.add(url);
            return existing.contains(url);
        }
    }

    private static JSONObject gallery(String media, String... ids) throws JSONException {
        JSONArray items = new JSONArray();
        for (String id : ids) items.put(new JSONObject().put("media_id", id));
        return new JSONObject().put("id", "1xnx8tw").put("thumbnail", "self")
                .put("media_metadata", new JSONObject("{" + media + "}"))
                .put("gallery_data", new JSONObject().put("items", items));
    }

    @Test
    public void rewritesTheRequestToThePostsPage() throws Exception {
        RequestHook.Request request = new RequestHook.Request(null, INFO + "1xnx8tw", "token", null);
        assertTrue(Galleries.HANDLER.handles(request));
        Galleries.HANDLER.rewrite(request);
        assertEquals("https://oauth.reddit.com/comments/1xnx8tw.json?limit=1&raw_json=1", request.url);
        assertTrue(request.sendsForm());
        assertFalse(Galleries.HANDLER.handles(new RequestHook.Request(null, "https://oauth.reddit.com/hot.json", "token", null)));
        // Off as built, so the hook leaves the request alone without the patch.
        assertFalse(Galleries.HANDLER.isOn());
    }

    @Test
    public void answersWithTheRepairedListingAlone() throws Exception {
        String post = "{\"kind\":\"t3\",\"data\":" + gallery("\"a\":" + VALID + ",\"b\":" + FAILED, "a", "b") + "}";
        String page = "[{\"kind\":\"Listing\",\"data\":{\"children\":[" + post + "]}},"
                + "{\"kind\":\"Listing\",\"data\":{\"children\":[{\"kind\":\"t1\",\"data\":{\"id\":\"c\"}}]}}]";
        FakeProbe probe = new FakeProbe("https://i.redd.it/b.png");
        byte[] answer = GalleryListing.read(page.getBytes(StandardCharsets.UTF_8), "1xnx8tw", probe);
        // The listing the app's parsers read, as /api/info sends it: data.children[0].data, without the comments.
        JSONObject listing = new JSONObject(new String(answer, StandardCharsets.UTF_8));
        JSONArray children = listing.getJSONObject("data").getJSONArray("children");
        assertEquals(1, children.length());
        JSONObject data = children.getJSONObject(0).getJSONObject("data");
        assertEquals("1xnx8tw", data.getString("id"));
        assertEquals("https://i.redd.it/b.png",
                data.getJSONObject("media_metadata").getJSONObject("b").getJSONObject("s").getString("u"));
    }

    @Test
    public void repairsOnlyForTheViewer() throws Exception {
        String post = "{\"kind\":\"t3\",\"data\":" + gallery("\"a\":" + VALID + ",\"b\":" + FAILED, "a", "b") + "}";
        String page = "[{\"kind\":\"Listing\",\"data\":{\"children\":[" + post + "]}}]";
        // Another class of the app asks: the failed image stays, and no request looks for it.
        RequestHook.Request request = new RequestHook.Request(new Object(), INFO + "1xnx8tw", "token", null);
        InputStream answer = Galleries.HANDLER.response(request,
                new ByteArrayInputStream(page.getBytes(StandardCharsets.UTF_8)));
        JSONObject data = new JSONObject(new String(Http.read(answer, Integer.MAX_VALUE), StandardCharsets.UTF_8))
                .getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data");
        assertEquals("failed", data.getJSONObject("media_metadata").getJSONObject("b").getString("status"));
        assertEquals(2, data.getJSONObject("gallery_data").getJSONArray("items").length());
    }

    @Test
    public void refusesAnAnswerAboutAnotherPost() {
        String page = "[{\"kind\":\"Listing\",\"data\":{\"children\":[{\"kind\":\"t3\",\"data\":{\"id\":\"other\"}}]}}]";
        try {
            GalleryListing.read(page.getBytes(StandardCharsets.UTF_8), "abc", new FakeProbe());
            fail("Answered for another post");
        } catch (JSONException expected) {
            // The app treats the request as failed.
        }
    }
}
