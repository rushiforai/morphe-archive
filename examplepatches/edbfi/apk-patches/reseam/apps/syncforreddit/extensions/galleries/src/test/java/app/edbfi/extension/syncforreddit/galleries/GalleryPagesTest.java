// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.syncforreddit.galleries;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public final class GalleryPagesTest {
    private static final String PAGE = "[{\"kind\":\"Listing\",\"data\":{\"children\":[{\"kind\":\"t3\",\"data\":{\"id\":\"abc\"}}]}},"
            + "{\"kind\":\"Listing\",\"data\":{\"children\":[]}}]";

    @Test
    public void asksForThePostsPageOnlyForTheGalleryRequest() {
        assertEquals("https://oauth.reddit.com/comments/abc.json?limit=1",
                GalleryPages.pageUrl("https://oauth.reddit.com/api/info.json?id=t3_ABC"));
        for (String other : new String[] {"https://oauth.reddit.com/api/info.json?id=t3_a,t3_b",
                "https://oauth.reddit.com/api/info.json?id=t3_", "https://example.com/api/info.json?id=t3_abc"}) {
            assertEquals(other, GalleryPages.pageUrl(other));
        }
    }

    @Test
    public void readsTheListingOfThePostItAskedFor() throws JSONException {
        JSONObject listing = new JSONObject(GalleryPages.listing(PAGE, "https://oauth.reddit.com/comments/abc.json?limit=1"));
        assertEquals("abc", listing.getJSONObject("data").getJSONArray("children").getJSONObject(0)
                .getJSONObject("data").getString("id"));
    }

    @Test
    public void failsForAnotherRequestOrPost() {
        for (String url : new String[] {"https://oauth.reddit.com/api/info.json?id=t3_abc",
                "https://oauth.reddit.com/comments/other.json?limit=1"}) {
            try {
                GalleryPages.listing(PAGE, url);
                fail("Answered " + url);
            } catch (JSONException expected) {
                // Sync's parser turns it into "Could not load gallery".
            }
        }
    }

    @Test
    public void repairsAGalleryAfterReadingItsListing() throws JSONException {
        String post = "{\"kind\":\"t3\",\"data\":{\"id\":\"abc\",\"thumbnail\":\"self\","
                + "\"gallery_data\":{\"items\":[{\"media_id\":\"a\"},{\"media_id\":\"b\"}]},"
                + "\"media_metadata\":{\"a\":{\"status\":\"valid\",\"s\":{\"u\":\"https://i.redd.it/a.jpg\"}},"
                + "\"b\":{\"status\":\"failed\"}}}}";
        String page = "[{\"kind\":\"Listing\",\"data\":{\"children\":[" + post + "]}}]";
        JSONObject data = new JSONObject(GalleryPages.listing(page, "https://oauth.reddit.com/comments/abc.json?limit=1",
                url -> url.equals("https://i.redd.it/b.png")))
                .getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data");
        // Sync reads s.u for every item; without it the slide is blank.
        assertEquals("https://i.redd.it/b.png",
                data.getJSONObject("media_metadata").getJSONObject("b").getJSONObject("s").getString("u"));
    }
}
