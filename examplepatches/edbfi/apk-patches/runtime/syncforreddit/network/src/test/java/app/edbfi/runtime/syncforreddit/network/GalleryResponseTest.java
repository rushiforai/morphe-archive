// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.syncforreddit.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import app.edbfi.runtime.net.http.Http;
import app.edbfi.runtime.reddit.media.ImageProbe;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public final class GalleryResponseTest {
    private static final String PAGE_URL = "https://oauth.reddit.com/comments/abc.json?limit=1";
    private static final Map<String, String> HEADERS = Collections.singletonMap("Date", "today");
    /** A post's page whose gallery has one image Reddit lists and one it marks as failed. */
    private static final String PAGE = "[{\"kind\":\"Listing\",\"data\":{\"children\":[{\"kind\":\"t3\",\"data\":{"
            + "\"id\":\"abc\",\"thumbnail\":\"self\",\"gallery_data\":{\"items\":[{\"media_id\":\"a\"},{\"media_id\":\"b\"}]},"
            + "\"media_metadata\":{\"a\":{\"status\":\"valid\",\"s\":{\"u\":\"https://i.redd.it/a.jpg\"}},"
            + "\"b\":{\"status\":\"failed\"}}}}]}},{\"kind\":\"Listing\",\"data\":{\"children\":[]}}]";

    private final List<String> asked = new ArrayList<>();
    private int status = 200;
    private final ImageProbe images = new ImageProbe((method, url, headers, body, followRedirects, timeoutMs, maxBytes) -> {
        asked.add(url);
        return new Http.Reply(status, new byte[0], Collections.emptyMap());
    }, 1, true);

    private static Request<?> request(String url) {
        return new Request<Object>() {
            @Override
            public String getUrl() {
                return url;
            }
        };
    }

    private static NetworkResponse response(String body) {
        return new NetworkResponse(200, body.getBytes(StandardCharsets.UTF_8), HEADERS, false, 12);
    }

    /** What Volley makes of a cache entry. */
    private static NetworkResponse cached(String body) {
        return new NetworkResponse(200, body.getBytes(StandardCharsets.UTF_8), HEADERS, false, 0);
    }

    private static JSONObject post(NetworkResponse response) throws JSONException {
        return new JSONObject(new String(response.data, StandardCharsets.UTF_8)).getJSONObject("data")
                .getJSONArray("children").getJSONObject(0).getJSONObject("data");
    }

    @Test
    public void asksForThePostsPageOnlyForTheGalleryRequest() {
        assertEquals(PAGE_URL, GalleryResponse.pageUrl("https://oauth.reddit.com/api/info.json?id=t3_ABC"));
        for (String other : new String[] {"https://oauth.reddit.com/api/info.json?id=t3_a,t3_b",
                "https://oauth.reddit.com/api/info.json?id=t3_", "https://example.com/api/info.json?id=t3_abc"}) {
            assertEquals(other, GalleryResponse.pageUrl(other));
        }
    }

    @Test
    public void turnsThePageIntoARepairedListing() throws JSONException {
        Request<?> request = request(PAGE_URL);
        NetworkResponse read = GalleryResponse.read(request, response(PAGE), images);
        // Sync reads s.u for every item; without it the slide is blank.
        assertEquals("https://i.redd.it/b.jpg", post(read).getJSONObject("media_metadata").getJSONObject("b")
                .getJSONObject("s").getString("u"));
        assertEquals(200, read.statusCode);
        assertSame(HEADERS, read.headers);
        assertEquals(12, read.networkTimeMs);
        assertTrue(request.shouldCache());
    }

    @Test
    public void readsACachedListingAsItIsWithThePositionSyncKeptInIt() throws JSONException {
        Request<?> request = request(PAGE_URL);
        NetworkResponse first = GalleryResponse.read(request, response(PAGE), images);
        asked.clear();
        // What MultiImageActivity does with the cache entry when you leave the gallery.
        NetworkResponse cached = cached(new JSONObject(new String(first.data, StandardCharsets.UTF_8))
                .put("position", 1).toString());
        assertSame(cached, GalleryResponse.read(request, cached, images));
        // A page an earlier bundle cached: Volley's one cache thread must not look its images up.
        NetworkResponse page = cached(PAGE);
        assertSame(page, GalleryResponse.read(request, page, images));
        assertTrue(asked.isEmpty());
    }

    @Test
    public void leavesAGalleryWithAFailedLookupUncached() throws JSONException {
        status = 429;
        Request<?> request = request(PAGE_URL);
        NetworkResponse read = GalleryResponse.read(request, response(PAGE), images);
        assertEquals(1, post(read).getJSONObject("gallery_data").getJSONArray("items").length());
        assertFalse(request.shouldCache());
    }

    @Test
    public void leavesAnythingElseToSyncsParser() {
        NetworkResponse empty = new NetworkResponse(200, null, HEADERS, false, 0);
        assertSame(empty, GalleryResponse.read(request(PAGE_URL), empty, images));
        for (String body : new String[] {"", "<html>", "[", "[]", PAGE.replace("\"abc\"", "\"other\"")}) {
            NetworkResponse response = response(body);
            assertSame(body, response, GalleryResponse.read(request(PAGE_URL), response, images));
        }
        NetworkResponse page = response(PAGE);
        assertSame(page, GalleryResponse.read(request("https://oauth.reddit.com/r/pics.json"), page, images));
    }
}
