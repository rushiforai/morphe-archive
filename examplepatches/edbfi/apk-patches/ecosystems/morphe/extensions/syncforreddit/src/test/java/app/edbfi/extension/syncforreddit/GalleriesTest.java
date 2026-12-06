// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.syncforreddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

public class GalleriesTest {
    private static final String URL = "https://oauth.reddit.com/api/info.json?id=t3_";

    @Test
    public void ownsOnlyTheGalleryRequest() {
        assertTrue(Galleries.handles(URL + "1xqmxz2"));
        assertFalse(Galleries.handles("https://oauth.reddit.com/api/info/?id=t1_abc"));
        assertFalse(Galleries.handles("https://oauth.reddit.com/comments/1xqmxz2"));
        assertFalse(Galleries.handles(null));
    }

    @Test
    public void answersWithTheRepairedListing() throws Exception {
        String post = "{\"kind\":\"t3\",\"data\":{\"id\":\"abc\",\"thumbnail\":\"self\","
                + "\"gallery_data\":{\"items\":[{\"media_id\":\"a\"},{\"media_id\":\"b\"}]},"
                + "\"media_metadata\":{\"a\":{\"status\":\"valid\",\"s\":{\"u\":\"https://i.redd.it/a.jpg\"}},"
                + "\"b\":{\"status\":\"failed\"}}}}";
        String page = "[{\"kind\":\"Listing\",\"data\":{\"children\":[" + post + "]}},"
                + "{\"kind\":\"Listing\",\"data\":{\"children\":[]}}]";
        byte[] answer = Galleries.listing(page.getBytes(StandardCharsets.UTF_8), "abc",
                url -> url.equals("https://i.redd.it/b.png"));
        JSONObject data = new JSONObject(new String(answer, StandardCharsets.UTF_8))
                .getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data");
        // Sync reads s.u for every item; without it the slide is blank.
        assertEquals("https://i.redd.it/b.png",
                data.getJSONObject("media_metadata").getJSONObject("b").getJSONObject("s").getString("u"));
        JSONArray items = data.getJSONObject("gallery_data").getJSONArray("items");
        assertEquals(2, items.length());
    }
}
