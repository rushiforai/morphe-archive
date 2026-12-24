// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.imgur.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class ImgurAlbumsTest {
    private static final String IMAGE_JSON =
            "{\"data\":{\"id\":\"AbC1234\",\"link\":\"https://i.imgur.com/AbC1234.png\",\"animated\":false,"
                    + "\"title\":null},\"success\":true,\"status\":200}";

    /** Imgur's API with fixed answers per path; records what was asked. */
    private static final class FakeApi implements ImgurAlbums.Api {
        final Map<String, Http.Reply> replies = new HashMap<>();
        final List<String> asked = new ArrayList<>();

        FakeApi answer(String path, int status, String body) {
            replies.put(path, new Http.Reply(status, body.getBytes(StandardCharsets.UTF_8), Collections.emptyMap()));
            return this;
        }

        @Override
        public Http.Reply get(String path) {
            asked.add(path);
            Http.Reply reply = replies.get(path);
            return reply != null ? reply : new Http.Reply(404, null, Collections.emptyMap());
        }
    }

    private static String album(String id, FakeApi api) throws Exception {
        return new String(ImgurAlbums.album(id, api), StandardCharsets.UTF_8);
    }

    @Test
    public void loadsTheAlbum() throws Exception {
        String body = "{\"data\":{\"id\":\"AbC1234\",\"images\":[]}}";
        FakeApi api = new FakeApi().answer("album/AbC1234", 200, body);
        assertEquals(body, album("AbC1234", api));
        assertEquals(Arrays.asList("album/AbC1234"), api.asked);
    }

    @Test
    public void loadsAGalleryImageAsAnAlbumOfOne() throws Exception {
        FakeApi api = new FakeApi().answer("image/AbC1234", 200, IMAGE_JSON);
        JSONObject data = new JSONObject(album("AbC1234", api)).getJSONObject("data");
        assertEquals("AbC1234", data.getJSONArray("images").getJSONObject(0).getString("id"));
        assertEquals(1, data.getJSONArray("images").length());
        // The viewer keys the album by its ID: without one it crashes.
        assertEquals("AbC1234", data.getString("id"));
        assertEquals("AbC1234", data.getString("cover"));
        assertEquals(Arrays.asList("album/AbC1234", "image/AbC1234"), api.asked);
    }

    @Test
    public void failsForAGalleryImageWithoutAnId() {
        FakeApi api = new FakeApi().answer("image/AbC1234", 200, "{\"data\":{\"id\":null}}");
        assertThrows(JSONException.class, () -> album("AbC1234", api));
        api.answer("image/AbC1234", 200, "{\"data\":{\"id\":\"../x\"}}");
        assertThrows(JSONException.class, () -> album("AbC1234", api));
    }

    @Test
    public void failsForAMissingAlbum() {
        assertThrows(IllegalStateException.class, () -> album("AbC1234", new FakeApi()));
    }

    @Test
    public void failsWithoutTryingTheImageWhenImgurRefuses() {
        FakeApi api = new FakeApi().answer("album/AbC1234", 429, "{}").answer("image/AbC1234", 200, IMAGE_JSON);
        assertThrows(IllegalStateException.class, () -> album("AbC1234", api));
        assertEquals(Arrays.asList("album/AbC1234"), api.asked);
    }

    @Test
    public void coverIsTheAlbumsCover() throws Exception {
        FakeApi api = new FakeApi()
                .answer("album/AbC1234", 200, "{\"data\":{\"cover\":\"CoVeR12\",\"images\":[{\"id\":\"FiRsT12\"}]}}");
        assertEquals("CoVeR12", ImgurAlbums.cover("AbC1234", api));
    }

    @Test
    public void coverIsTheFirstImageWithoutOne() throws Exception {
        FakeApi api = new FakeApi()
                .answer("album/AbC1234", 200, "{\"data\":{\"cover\":null,\"images\":[{\"id\":\"FiRsT12\"}]}}");
        assertEquals("FiRsT12", ImgurAlbums.cover("AbC1234", api));
        api.answer("album/AbC1234", 200, "{\"data\":{\"cover\":\"\",\"images\":[{\"id\":\"FiRsT12\"}]}}");
        assertEquals("FiRsT12", ImgurAlbums.cover("AbC1234", api));
    }

    @Test
    public void coverOfAGalleryImageIsTheImage() throws Exception {
        FakeApi api = new FakeApi().answer("image/AbC1234", 200, IMAGE_JSON);
        assertEquals("AbC1234", ImgurAlbums.cover("AbC1234", api));
    }

    @Test
    public void noCoverForAnEmptyOrMissingAlbum() {
        FakeApi empty = new FakeApi().answer("album/AbC1234", 200, "{\"data\":{\"cover\":null,\"images\":[]}}");
        assertThrows(IllegalStateException.class, () -> ImgurAlbums.cover("AbC1234", empty));
        assertThrows(IllegalStateException.class, () -> ImgurAlbums.cover("AbC1234", new FakeApi()));
        FakeApi refused = new FakeApi().answer("album/AbC1234", 403, "{}");
        assertThrows(IllegalStateException.class, () -> ImgurAlbums.cover("AbC1234", refused));
    }

    @Test
    public void neverPutsAnUnsafeIdInTheThumbnailUrl() {
        FakeApi api = new FakeApi()
                .answer("album/AbC1234", 200, "{\"data\":{\"cover\":\"../x\",\"images\":[{\"id\":\"a/b\"}]}}");
        assertThrows(IllegalStateException.class, () -> ImgurAlbums.cover("AbC1234", api));
    }

    @Test
    public void albumUsesCoverOrFirstValidImage() throws Exception {
        assertEquals("Cover1", ImgurAlbums.cover("AbC1234", new FakeApi()
                .answer("album/AbC1234", 200, "{\"data\":{\"cover\":\"Cover1\",\"images\":[{\"id\":\"Image2\"}]}}")));
        assertEquals("Image2", ImgurAlbums.cover("AbC1234", new FakeApi()
                .answer("album/AbC1234", 200, "{\"data\":{\"images\":[{\"id\":\"bad/id\"},{\"id\":\"Image2\"}]}}")));
        assertThrows(IllegalStateException.class, () -> ImgurAlbums.cover("AbC1234", new FakeApi()
                .answer("album/AbC1234", 200, "{\"data\":{\"images\":[]}}")));
    }

    @Test
    public void albumOfOneKeepsTheImage() throws Exception {
        String imageJson = "{\"data\":{\"id\":\"AbC1234\",\"link\":\"https://i.imgur.com/AbC1234.png\",\"mp4\":\"\","
                + "\"width\":640,\"height\":480,\"title\":null},\"success\":true,\"status\":200}";
        JSONObject album = new JSONObject(new String(ImgurAlbums.albumOf(imageJson.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8));
        JSONObject image = album.getJSONObject("data").getJSONArray("images").getJSONObject(0);
        assertEquals("AbC1234", image.getString("id"));
        assertEquals("", image.getString("mp4"));
    }

    @Test
    public void albumOfOneTakesTheImagesAlbumFields() throws Exception {
        String imageJson = "{\"data\":{\"id\":\"AbC1234\",\"datetime\":1700000000,\"nsfw\":false,"
                + "\"account_url\":\"someone\",\"title\":\"x\"}}";
        JSONObject album = new JSONObject(new String(ImgurAlbums.albumOf(imageJson.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8)).getJSONObject("data");
        assertEquals(1700000000, album.getInt("datetime"));
        assertEquals(false, album.getBoolean("nsfw"));
        assertEquals("someone", album.getString("account_url"));
        assertEquals(false, album.has("title"));
    }

    @Test
    public void networkFailuresStayIoExceptions() {
        ImgurAlbums.Api offline = path -> {
            throw new IOException("offline");
        };
        assertThrows(IOException.class, () -> ImgurAlbums.album("AbC1234", offline));
        assertThrows(IOException.class, () -> ImgurAlbums.cover("AbC1234", offline));
    }

    @Test
    public void answersImgurCantGiveAreNotIoExceptions() {
        // A refusal or a missing album is Imgur's answer, a malformed reply a bad payload: neither is the network's.
        assertThrows(IllegalStateException.class, () -> ImgurAlbums.cover("AbC1234",
                new FakeApi().answer("album/AbC1234", 500, "")));
        assertThrows(JSONException.class, () -> ImgurAlbums.cover("AbC1234",
                new FakeApi().answer("album/AbC1234", 200, "not json")));
        assertThrows(JSONException.class, () -> ImgurAlbums.cover("AbC1234",
                new FakeApi().answer("album/AbC1234", 200, "{\"success\":true}")));
        assertThrows(JSONException.class, () -> ImgurAlbums.album("AbC1234",
                new FakeApi().answer("image/AbC1234", 200, "<html>")));
    }

    @Test
    public void asksOnlyForValidIds() {
        FakeApi api = new FakeApi();
        assertThrows(IllegalArgumentException.class, () -> ImgurAlbums.album("../x", api));
        assertThrows(IllegalArgumentException.class, () -> ImgurAlbums.cover("a/b", api));
        assertThrows(IllegalArgumentException.class, () -> ImgurAlbums.cover(null, api));
        assertEquals(0, api.asked.size());
    }

    @Test
    public void thumbnailsAreImgursJpegsOfTheSize() {
        assertEquals("https://i.imgur.com/AbC1234l.jpg", ImgurAlbums.thumbnail("AbC1234", "l"));
        assertEquals("https://i.imgur.com/AbC1234m.jpg", ImgurAlbums.thumbnail("AbC1234", "m"));
        assertThrows(IllegalArgumentException.class, () -> ImgurAlbums.thumbnail("../x", "m"));
        assertThrows(IllegalArgumentException.class, () -> ImgurAlbums.thumbnail("AbC1234", "x"));
        assertThrows(IllegalArgumentException.class, () -> ImgurAlbums.thumbnail("AbC1234", null));
    }
}
