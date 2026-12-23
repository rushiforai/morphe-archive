// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.runtime.rifisfun.imgur;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import app.edbfi.behaviour.imgur.api.ImgurAlbums;
import app.edbfi.runtime.net.http.Http;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

public final class ImgurLoaderTest {
    private static final String ALBUM_URL = "https://api.redditisfun.com/api/imgur/3/album/AbC1234";
    private static final String ALBUM = "{\"data\":{\"id\":\"AbC1234\",\"images\":[{\"id\":\"XyZ9876\"}]}}";
    private static final ImgurAlbums.Api IMGUR =
            path -> new ImgurAlbums.Reply(200, ALBUM.getBytes(StandardCharsets.UTF_8));
    private static final ImgurAlbums.Api REFUSING = path -> new ImgurAlbums.Reply(500, new byte[0]);
    private static final ImgurAlbums.Api OFFLINE = path -> {
        throw new IOException("offline");
    };

    @Test
    public void loadsAnAlbumAndACover() throws IOException {
        assertEquals(ALBUM, new String(Http.read(ImgurLoader.album(ALBUM_URL, IMGUR), 1024), StandardCharsets.UTF_8));
        assertEquals("https://i.imgur.com/XyZ9876l.jpg", ImgurLoader.cover("https://imgur.com/a/AbC1234", IMGUR));
    }

    @Test
    public void givesNothingForWhatItCantLoad() {
        // Each is a failed load, never a crash on rif's thread.
        for (ImgurAlbums.Api api : new ImgurAlbums.Api[] {REFUSING, OFFLINE}) {
            assertNull(ImgurLoader.album(ALBUM_URL, api));
            assertNull(ImgurLoader.cover("https://imgur.com/a/AbC1234", api));
        }
        assertNull(ImgurLoader.album("null", IMGUR));
        assertNull(ImgurLoader.cover("https://imgur.com/AbC1234", IMGUR));
    }
}
