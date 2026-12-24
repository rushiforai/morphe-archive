// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.runtime.rifisfun.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

import app.edbfi.behaviour.net.http.Http;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import org.junit.Test;

public final class PostListingsTest {
    private static final String REQUEST = "https://www.reddit.com/comments/abc.json?limit=1";

    private static byte[] page(String id, String padding) {
        return ("[{\"kind\":\"Listing\",\"data\":{\"children\":[{\"kind\":\"t3\",\"data\":{\"id\":\"" + id
                + "\",\"selftext\":\"" + padding + "\"}}]}},{\"kind\":\"Listing\",\"data\":{\"children\":[]}}]")
                .getBytes(StandardCharsets.UTF_8);
    }

    @Test
    public void readsTheListingOfThePostItAskedForWhateverItsSize() throws Exception {
        String padding = "x".repeat(3 * 1024 * 1024);
        InputStream body = PostListings.read(new ByteArrayInputStream(page("abc", padding)), REQUEST, false);
        JSONObject post = new JSONObject(new String(Http.read(body, Integer.MAX_VALUE), StandardCharsets.UTF_8))
                .getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data");
        assertEquals("abc", post.getString("id"));
        assertEquals(padding, post.getString("selftext"));
    }

    @Test
    public void reportsBadPagesAsIoFailures() {
        assertThrows(IOException.class,
                () -> PostListings.read(new ByteArrayInputStream(page("other", "")), REQUEST, false));
        assertThrows(IOException.class, () -> PostListings.read(new ByteArrayInputStream(new byte[0]), REQUEST, false));
    }

    @Test
    public void leavesRepliesToOtherRequestsAlone() throws Exception {
        InputStream body = new ByteArrayInputStream(page("abc", ""));
        assertSame(body, PostListings.read(body, "https://www.reddit.com/api/info.json?id=t3_abc,t1_def", false));
    }

    @Test
    public void repairsOnlyForTheViewer() throws Exception {
        String post = "{\"kind\":\"t3\",\"data\":{\"id\":\"abc\",\"gallery_data\":{\"items\":["
                + "{\"media_id\":\"a\"},{\"media_id\":\"b\"}]},\"media_metadata\":{\"a\":{\"status\":\"valid\"},"
                + "\"b\":{\"status\":\"failed\"}}}}";
        String page = "[{\"kind\":\"Listing\",\"data\":{\"children\":[" + post + "]}}]";
        // Another loader asks: the failed image stays, and no request looks for it.
        InputStream answer = PostListings.read(
                new ByteArrayInputStream(page.getBytes(StandardCharsets.UTF_8)), REQUEST, false);
        JSONObject data = new JSONObject(new String(Http.read(answer, Integer.MAX_VALUE), StandardCharsets.UTF_8))
                .getJSONObject("data").getJSONArray("children").getJSONObject(0).getJSONObject("data");
        assertEquals("failed", data.getJSONObject("media_metadata").getJSONObject("b").getString("status"));
        assertEquals(2, data.getJSONObject("gallery_data").getJSONArray("items").length());
    }
}
