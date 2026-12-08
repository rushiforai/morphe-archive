package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import java.util.Collections;
import java.util.Locale;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class WikiFyTest {
    @Test
    public void portsTheDesktopExtensionOnArtistMenusOnly() {
        assertEquals(WikiFy.ID, Extensions.port("rxri/spicetify-extensions/wikify/wikify.js"));
        Port port = new WikiFy();

        assertEquals(Collections.singletonList("View Wiki"),
                LinksTest.titles(port.artistActions("spotify:artist:a1")));
        assertTrue(port.trackActions("spotify:track:t1").isEmpty());
        assertTrue(port.playlistActions("spotify:playlist:p1").isEmpty());
    }

    @Test
    public void viewWikiOpensTheArtistsPageInThePhonesLanguage() throws Exception {
        Locale before = Locale.getDefault();
        // Hebrew, whose old code iw has no Wikipedia.
        Locale.setDefault(Locale.forLanguageTag("he-IL"));
        try {
            Activity activity = LinksTest.activity();

            String asked = LinksTest.ask(new WikiFy().artistActions("spotify:artist:a1").get(0), activity,
                    "{\"name\":\"AC/DC & Co\"}");

            assertEquals("https://api.spotify.com/v1/artists/a1", asked);
            assertEquals("https://he.wikipedia.org/wiki/Special:Search?go=Go&search=AC%2FDC%20%26%20Co",
                    LinksTest.opened(activity));
        } finally {
            Locale.setDefault(before);
        }
    }
}
