package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class WhatItMeansTest {
    @Test
    public void portsTheDesktopExtensionOnSongMenusOnly() {
        assertEquals(WhatItMeans.ID,
                Extensions.port("SrPictus/Pic-studio/extensions/what-it-means/what-it-means.js"));
        Port port = new WhatItMeans();

        assertEquals(Collections.singletonList("What It Means"),
                LinksTest.titles(port.trackActions("spotify:track:t1")));
        assertTrue(port.artistActions("spotify:artist:a1").isEmpty());
        assertTrue(port.playlistActions("spotify:playlist:p1").isEmpty());
    }

    @Test
    public void searchesGeniusForTheTitleWithoutSpotifysExtrasAndTheFirstArtist() throws Exception {
        String[][] cases = {
            {"Bohemian Rhapsody - Remastered 2011", "Bohemian%20Rhapsody"},
            {"Under Pressure (feat. David Bowie)", "Under%20Pressure"},
            {"Innuendo (2011 Remaster)", "Innuendo"},
            {"Stay [with Someone]", "Stay"},
            {"Without You (Without Me)", "Without%20You%20(Without%20Me)"},
            {"(From the Film)", "(From%20the%20Film)"}, // nothing would be left, so it's kept
        };

        for (String[] song : cases) {
            JSONArray artists = new JSONArray()
                    .put(new JSONObject().put("name", "Queen"))
                    .put(new JSONObject().put("name", "David Bowie"));

            assertEquals(song[0], "https://genius.com/search?q=" + song[1] + "%20Queen",
                    WhatItMeans.page(new JSONObject().put("name", song[0]).put("artists", artists)));
        }
    }
}
