// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class GalleryListingTest {
    private static final String FAILED = "{\"status\":\"failed\"}";
    private static final String VALID = "{\"status\":\"valid\",\"e\":\"Image\",\"m\":\"image/jpg\","
            + "\"s\":{\"u\":\"https://preview.redd.it/ok.jpg\",\"x\":10,\"y\":10}}";

    private static JSONObject gallery(String media, String... ids) throws JSONException {
        JSONArray items = new JSONArray();
        for (String id : ids) items.put(new JSONObject().put("media_id", id));
        return new JSONObject().put("id", "1xnx8tw").put("thumbnail", "self")
                .put("media_metadata", new JSONObject("{" + media + "}"))
                .put("gallery_data", new JSONObject().put("items", items));
    }

    @Test
    public void answersWithTheRepairedListingAlone() throws Exception {
        String post = "{\"kind\":\"t3\",\"data\":" + gallery("\"a\":" + VALID + ",\"b\":" + FAILED + ",\"c\":" + FAILED, "a", "b", "c") + "}";
        String page = "[{\"kind\":\"Listing\",\"data\":{\"children\":[" + post + "]}},"
                + "{\"kind\":\"Listing\",\"data\":{\"children\":[{\"kind\":\"t1\",\"data\":{\"id\":\"c\"}}]}}]";
        GalleryRepair.Probe probe = "https://i.redd.it/b.png"::equals;
        byte[] answer = GalleryListing.read(page.getBytes(StandardCharsets.UTF_8), "1xnx8tw", probe);
        // The listing the app's parsers read, as /api/info sends it: data.children[0].data, without the comments.
        JSONObject listing = new JSONObject(new String(answer, StandardCharsets.UTF_8));
        JSONArray children = listing.getJSONObject("data").getJSONArray("children");
        assertEquals(1, children.length());
        JSONObject data = children.getJSONObject(0).getJSONObject("data");
        assertEquals("1xnx8tw", data.getString("id"));
        assertEquals(2, data.getJSONObject("gallery_data").getJSONArray("items").length());
        assertEquals("https://i.redd.it/b.png",
                data.getJSONObject("media_metadata").getJSONObject("b").getJSONObject("s").getString("u"));
    }

    @Test
    public void refusesAnAnswerAboutAnotherPost() {
        String page = "[{\"kind\":\"Listing\",\"data\":{\"children\":[{\"kind\":\"t3\",\"data\":{\"id\":\"other\"}}]}}]";
        try {
            GalleryListing.read(page.getBytes(StandardCharsets.UTF_8), "abc", null);
            fail("Answered for another post");
        } catch (JSONException expected) {
            // The app treats the request as failed.
        }
    }
}
