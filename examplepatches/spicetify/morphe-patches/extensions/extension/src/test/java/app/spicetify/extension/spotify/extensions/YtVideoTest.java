package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import java.util.Collections;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class YtVideoTest {
    @Test
    public void portsTheDesktopExtensionOnSongMenusOnly() {
        assertEquals(YtVideo.ID, Extensions.port("bojanraic/spicetify-extensions/yt-video/dist/yt-video.js"));
        Port port = new YtVideo();

        assertEquals(Collections.singletonList("Watch on YouTube"),
                LinksTest.titles(port.trackActions("spotify:track:t1")));
        assertTrue(port.artistActions("spotify:artist:a1").isEmpty());
        assertTrue(port.playlistActions("spotify:playlist:p1").isEmpty());
    }

    @Test
    public void searchesYouTubeWithTheDesktopExtensionsQuery() throws Exception {
        Activity activity = LinksTest.activity();

        String asked = LinksTest.ask(new YtVideo().trackActions("spotify:track:t1").get(0), activity,
                "{\"name\":\"Song\",\"artists\":[{\"name\":\"First\"},{\"name\":\"Second\"}]}");

        assertEquals("https://api.spotify.com/v1/tracks/t1", asked);
        assertEquals("https://www.youtube.com/results?search_query=First%20-%20Song%20music%20video",
                LinksTest.opened(activity));
    }
}
