// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.extension.shared.imgur;

import java.util.Map;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public final class ImgurTest {
    private static JSONObject post(String url, String thumbnail) throws Exception {
        return new JSONObject().put("url", url).put("thumbnail", thumbnail);
    }

    @Test
    public void scopesAuthorizationToTheExactHttpsApiAndPreservesOtherHeaders() {
        var original = Map.of("User-Agent", "fixture-app", "content-type", "application/x-www-form-urlencoded",
                "x-rapidapi-key", "obsolete", "X-RapidAPI-Host", "obsolete", "authorization", "obsolete");
        var unrelated = Map.of("User-Agent", "fixture-app", "content-type", "application/x-www-form-urlencoded");
        var expected = Map.of("User-Agent", "fixture-app", "content-type", "application/x-www-form-urlencoded",
                "Authorization", "Client-ID FixtureOnly");
        assertEquals(expected, Imgur.headers("https://api.imgur.com:443/3/image", original, "FixtureOnly"));
        for (String invalid : new String[] {"http://api.imgur.com/3/image", "https://api.imgur.com.invalid/3/image",
                "https://api.imgur.com:8443/3/image", "https://user@api.imgur.com/3/image",
                "https://api.imgur.com/30/image", "https://i.imgur.com/3/image"}) {
            assertEquals(invalid, unrelated, Imgur.headers(invalid, original, "FixtureOnly"));
        }
        assertEquals("obsolete", original.get("authorization"));
    }

    @Test
    public void postCoversTakeTheAlbumIdOfThumbnaillessAlbumPosts() throws Exception {
        assertEquals("https://imgur.com/a/AbCd123",
                Imgur.postCoverModel(post("https://imgur.com/gallery/album-title-AbCd123", ""), null));
        assertEquals("https://imgur.com/a/AbCd123",
                Imgur.postCoverModel(post("https://m.imgur.com/t/cats/AbCd123#0", "default"), null));
        // Not an album link, not Imgur's page, a title without an ID, or a post with its own thumbnail or cover.
        assertNull(Imgur.postCoverModel(post("https://imgur.com/AbCd123", ""), null));
        assertNull(Imgur.postCoverModel(post("https://imgur.com.invalid/a/AbCd123", ""), null));
        assertNull(Imgur.postCoverModel(post("https://imgur.com/a/x-mobile", ""), null));
        assertNull(Imgur.postCoverModel(post("https://imgur.com/a/AbCd123`", ""), null));
        assertNull(Imgur.postCoverModel(post("https://imgur.com/a/AbCd123", "https://b.thumbs.redditmedia.com/x.jpg"), null));
        assertEquals("kept", Imgur.postCoverModel(post("https://imgur.com/a/AbCd123", ""), "kept"));
        assertNull(Imgur.postCoverModel(post("https://imgur.com/a/AbCd123", "").put("over_18", true), null));
        assertNull(Imgur.postCoverModel(null, null));
    }

    @Test
    public void coverModelsLeaveEverythingButImgurAlbumPagesAlone() {
        for (String url : new String[] {"https://i.redd.it/x.jpg", "https://imgur.com/AbCd123",
                "https://imgur.com/a/", "https://imgur.com.invalid/a/AbCd123", "https://imgur.com/a/AbCd123`", null}) {
            assertEquals(url, Imgur.resolveCoverModel(url, "FixtureOnly"));
        }
        assertNull(Imgur.cover("https://imgur.com/AbCd123", "FixtureOnly", "l"));
    }
}
