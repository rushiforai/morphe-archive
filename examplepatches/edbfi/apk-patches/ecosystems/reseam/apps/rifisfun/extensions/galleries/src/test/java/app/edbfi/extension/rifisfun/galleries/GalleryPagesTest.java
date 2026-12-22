// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.rifisfun.galleries;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import org.junit.Test;

public final class GalleryPagesTest {
    private static final String URL = "https://www.reddit.com/comments/abc.json?limit=1&raw_json=1";

    private static byte[] page(String id, String padding) {
        return ("[{\"kind\":\"Listing\",\"data\":{\"children\":[{\"kind\":\"t3\",\"data\":{\"id\":\"" + id
                + "\",\"selftext\":\"" + padding + "\"}}]}},{\"kind\":\"Listing\",\"data\":{\"children\":[]}}]")
                .getBytes(StandardCharsets.UTF_8);
    }

    @Test
    public void readsTheListingOfThePostItAskedForWhateverItsSize() throws Exception {
        String padding = "x".repeat(3 * 1024 * 1024);
        byte[] body = GalleryPages.readAll(new ByteArrayInputStream(page("abc", padding)));
        JSONObject post = new JSONObject(new String(GalleryPages.listing(body, URL), StandardCharsets.UTF_8))
                .getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data");
        assertEquals("abc", post.getString("id"));
        assertEquals(padding, post.getString("selftext"));
    }

    @Test
    public void failsForAnotherRequestPostOrBody() {
        String[][] cases = {
            {"https://www.reddit.com/api/info.json?raw_json=1&id=t3_abc", "abc"},
            {URL, "other"},
            {null, "abc"},
        };
        for (String[] each : cases) {
            try {
                GalleryPages.listing(page(each[1], ""), each[0]);
                fail("Answered " + each[0] + " with " + each[1]);
            } catch (IOException expected) {
                // rif reports the gallery or video as failed instead of showing the page.
            }
        }
        try {
            GalleryPages.listing("<html>".getBytes(StandardCharsets.UTF_8), URL);
            fail("Answered with a page that isn't JSON");
        } catch (IOException expected) {
            // As above.
        }
    }

    @Test
    public void readsThePostALookupAskedForAndLeavesOtherLookupsAlone() throws Exception {
        InputStream answer = GalleryPages.things(new ByteArrayInputStream(page("abc", "")),
                "https://www.reddit.com/comments/abc.json?limit=1");
        assertEquals("abc", new JSONObject(new String(GalleryPages.readAll(answer), StandardCharsets.UTF_8))
                .getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data").getString("id"));
        for (String other : new String[] {"https://www.reddit.com/api/info.json?id=t3_abc,t1_def", null}) {
            InputStream body = new ByteArrayInputStream(page("abc", ""));
            assertSame(body, GalleryPages.things(body, other));
        }
    }

    @Test
    public void repairsAGalleryAfterReadingItsListing() throws Exception {
        String post = "{\"kind\":\"t3\",\"data\":{\"id\":\"abc\",\"thumbnail\":\"self\","
                + "\"gallery_data\":{\"items\":[{\"media_id\":\"a\"},{\"media_id\":\"b\"},{\"media_id\":\"c\"}]},"
                + "\"media_metadata\":{\"a\":{\"status\":\"valid\",\"s\":{\"u\":\"https://i.redd.it/a.jpg\"}},"
                + "\"b\":{\"status\":\"failed\"},\"c\":{\"status\":\"failed\"}}}}";
        byte[] page = ("[{\"kind\":\"Listing\",\"data\":{\"children\":[" + post + "]}}]").getBytes(StandardCharsets.UTF_8);
        byte[] listing = GalleryPages.listing(page, URL, url -> url.equals("https://i.redd.it/b.png"));
        JSONObject data = new JSONObject(new String(listing, StandardCharsets.UTF_8))
                .getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data");
        assertEquals("https://i.redd.it/b.png",
                data.getJSONObject("media_metadata").getJSONObject("b").getJSONObject("s").getString("u"));
        assertEquals(2, data.getJSONObject("gallery_data").getJSONArray("items").length());
    }
}
