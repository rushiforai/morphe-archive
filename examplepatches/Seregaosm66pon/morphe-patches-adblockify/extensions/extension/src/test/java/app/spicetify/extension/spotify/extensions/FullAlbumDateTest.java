package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class FullAlbumDateTest {
    @Test
    public void portsTheDesktopExtensionOnSongMenus() {
        assertEquals(FullAlbumDate.ID,
                Extensions.port("huhridge/huh-spicetify-extensions/fullAlbumDate/fullAlbumDate.js"));
        Port port = new FullAlbumDate();

        assertEquals(Collections.singletonList("Album release date"),
                LinksTest.titles(port.trackActions("spotify:track:t1")));
        assertTrue(port.trackActions("spotify:local:Artist:Album:Title:180").isEmpty());
        assertTrue(port.artistActions("spotify:artist:a1").isEmpty());
    }

    @Test
    public void showsTheFullReleaseDateOfTheSongsAlbum() throws Exception {
        List<String> asked = InfoSheetTest.answer(new FullAlbumDate().trackActions("spotify:track:t1").get(0),
                LinksTest.activity(), "{\"album\":{\"name\":\"OK Computer\",\"release_date\":\"1997-05-21\","
                        + "\"release_date_precision\":\"day\"}}");

        assertEquals(Collections.singletonList("https://api.spotify.com/v1/tracks/t1"), asked);
        assertEquals(Arrays.asList("Album release date", "May 21, 1997", "OK Computer", "Close"),
                ExtensionMenusTest.texts(InfoSheetTest.sheet()));
    }
}
