package app.morphed.extension.twitch.unlock;

import static org.junit.Assert.assertEquals;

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
    public void anAddressWithoutATokenIsAskedAnewAsTheApp() {
        String json = StreamReload.tokenJson("https://usher.ttvnw.net/api/channel/hls/a.m3u8");
        assertEquals("", json);
        assertEquals("nothing said: asked anew", 0, StreamReload.secondsLeft(json, 1200));
        assertEquals("site@android", StreamReload.tokenType(json));
    }
}
