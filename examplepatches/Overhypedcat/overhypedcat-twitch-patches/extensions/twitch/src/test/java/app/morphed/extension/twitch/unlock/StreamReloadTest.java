package app.morphed.extension.twitch.unlock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.net.URLEncoder;

public class StreamReloadTest {
    private static String usher(String tokenJson) throws Exception {
        return "https://usher.ttvnw.net/api/channel/hls/a.m3u8?allow_source=true&sig=abc&token="
                + URLEncoder.encode(tokenJson, "UTF-8") + "&p=1";
    }

    @Test
    public void theTokensTimeLeftAndTypeAreReadFromTheAddress() throws Exception {
        String json = StreamReload.tokenJson(usher("{\"expires\":2000,\"player_type\":\"site\",\"platform\":\"android\"}"));
        assertEquals(800, StreamReload.secondsLeft(json, 1200));
        assertEquals("site@android", StreamReload.tokenType(json));
    }

    @Test
    public void aPreviewsStreamIsAskedAnewAsTheAppsOwnPlayer() throws Exception {
        String times = "{\"expires\":2000,\"platform\":\"android\",\"player_type\":";
        // A stream tapped on Home goes on in its preview's player; the unlock leaves preview tokens alone.
        assertEquals("mobile_player@android", StreamReload.newTokenType(usher(times + "\"mobile-feed\"}"), 1200));
        assertEquals("mobile_player@android", StreamReload.newTokenType(usher(times + "\"autoplay\"}"), 1200));
        assertNull("its own token serves", StreamReload.newTokenType(usher(times + "\"mobile_player\"}"), 1200));
        assertEquals("run out", "mobile_player@android", StreamReload.newTokenType(usher(times + "\"mobile_player\"}"), 1990));
    }

    @Test
    public void anAddressWithoutATokenIsAskedAnewAsTheApp() {
        String json = StreamReload.tokenJson("https://usher.ttvnw.net/api/channel/hls/a.m3u8");
        assertEquals("", json);
        assertEquals("nothing said: asked anew", 0, StreamReload.secondsLeft(json, 1200));
        assertEquals("site@android", StreamReload.tokenType(json));
    }

    @Test
    public void switchedOffOnlyTheUnlockedStreamIsLoadedAgain() {
        assertTrue("switched on: whatever is on screen", StreamReload.isFor(null, "boxyfresh"));
        assertTrue(StreamReload.isFor("boxyfresh", "boxyfresh"));
        assertFalse("another stream opened since", StreamReload.isFor("boxyfresh", "lol_nemesis"));
    }
}
