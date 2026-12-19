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
public class WhatsThatGenreTest {
    @Test
    public void portsTheDesktopExtensionOnSongAndArtistMenus() {
        assertEquals(WhatsThatGenre.ID, Extensions.port("LucasOe/spicetify-genres/dist/whatsThatGenre.js"));
        Port port = new WhatsThatGenre();

        assertEquals(Collections.singletonList("Artist genres"),
                LinksTest.titles(port.trackActions("spotify:track:t1")));
        assertEquals(Collections.singletonList("Artist genres"),
                LinksTest.titles(port.artistActions("spotify:artist:a1")));
        assertTrue(port.playlistActions("spotify:playlist:p1").isEmpty());
    }

    @Test
    public void aSongShowsItsFirstArtistsGenres() throws Exception {
        List<String> asked = InfoSheetTest.answer(new WhatsThatGenre().trackActions("spotify:track:t1").get(0),
                LinksTest.activity(), "{\"artists\":[{\"id\":\"a1\"},{\"id\":\"a2\"}]}",
                "{\"name\":\"Radiohead\",\"genres\":[\"art rock\",\"post-britpop\"]}");

        assertEquals(Arrays.asList("https://api.spotify.com/v1/tracks/t1", "https://api.spotify.com/v1/artists/a1"),
                asked);
        assertEquals(Arrays.asList("Radiohead", "Art Rock", "Post-Britpop", "Close"),
                ExtensionMenusTest.texts(InfoSheetTest.sheet()));
    }

    @Test
    public void anArtistWithoutGenresSaysSo() throws Exception {
        InfoSheetTest.answer(new WhatsThatGenre().artistActions("spotify:artist:a1").get(0), LinksTest.activity(),
                "{\"name\":\"New band\",\"genres\":[]}");

        assertEquals(Arrays.asList("New band", "Spotify lists no genres for this artist", "Close"),
                ExtensionMenusTest.texts(InfoSheetTest.sheet()));
    }
}
