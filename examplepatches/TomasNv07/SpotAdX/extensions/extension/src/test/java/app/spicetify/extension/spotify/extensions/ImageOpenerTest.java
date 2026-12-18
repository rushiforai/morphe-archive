package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import java.util.Collections;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class ImageOpenerTest {
    private static final String IMAGES = "\"images\":[{\"url\":\"https://i.scdn.co/image/widest\"},"
            + "{\"url\":\"https://i.scdn.co/image/small\"}]";

    @Test
    public void portsTheDesktopExtensionOnSongArtistAndPlaylistMenus() {
        assertEquals(ImageOpener.ID,
                Extensions.port("Resxt/Spicetify-Extensions/image-opener/dist/image-opener.js"));
        Port port = new ImageOpener();

        assertEquals(Collections.singletonList("Open cover image"),
                LinksTest.titles(port.trackActions("spotify:track:t1")));
        assertEquals(Collections.singletonList("Open artist image"),
                LinksTest.titles(port.artistActions("spotify:artist:a1")));
        assertEquals(Collections.singletonList("Open cover image"),
                LinksTest.titles(port.playlistActions("spotify:playlist:p1")));
    }

    @Test
    public void opensTheWidestCoverOrPicture() throws Exception {
        Port port = new ImageOpener();
        Port.Action[] actions = {
            port.trackActions("spotify:track:t1").get(0),
            port.artistActions("spotify:artist:a1").get(0),
            port.playlistActions("spotify:playlist:p1").get(0),
        };
        // A track's images are its album's.
        String[] answers = {"{\"album\":{" + IMAGES + "}}", "{" + IMAGES + "}", "{" + IMAGES + "}"};

        for (int i = 0; i < actions.length; i++) {
            Activity activity = LinksTest.activity();
            LinksTest.ask(actions[i], activity, answers[i]);
            assertEquals("https://i.scdn.co/image/widest", LinksTest.opened(activity));
        }
    }

    @Test
    public void anItemWithoutAnImageSaysSo() throws Exception {
        LinksTest.ask(new ImageOpener().playlistActions("spotify:playlist:p1").get(0), LinksTest.activity(),
                "{\"images\":null}");

        RandomSongTest.awaitStatus(ImageOpener.ID, "Couldn't look it up: it has no image");
    }
}
