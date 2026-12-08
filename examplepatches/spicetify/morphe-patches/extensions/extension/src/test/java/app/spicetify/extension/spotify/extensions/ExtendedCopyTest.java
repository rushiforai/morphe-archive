package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class ExtendedCopyTest {
    @Test
    public void offersFourCopiesOnSongArtistAndPlaylistMenus() {
        assertEquals(ExtendedCopy.ID,
                Extensions.port("Pithaya/spicetify-apps/extensions/extended-copy/dist/extended-copy.js"));
        List<String> four = Arrays.asList("Copy name", "Copy ID", "Copy URI", "Copy link");
        Port port = new ExtendedCopy();

        assertEquals(four, LinksTest.titles(port.trackActions("spotify:track:t1")));
        assertEquals(four, LinksTest.titles(port.artistActions("spotify:artist:a1")));
        assertEquals(four, LinksTest.titles(port.playlistActions("spotify:playlist:p1")));
        assertTrue(port.playlistActions(Esperanto.LIKED_SONGS).isEmpty());
        assertTrue(port.trackActions("spotify:local:a:b:c:1").isEmpty());
    }

    @Test
    public void copiesTheIdTheUriAndALinkWithNoTracking() {
        Activity activity = LinksTest.activity();
        List<Port.Action> actions = new ExtendedCopy().artistActions("spotify:artist:a1");

        actions.get(1).run.accept(activity);
        assertEquals("a1", LinksTest.clipboard());
        actions.get(2).run.accept(activity);
        assertEquals("spotify:artist:a1", LinksTest.clipboard());
        actions.get(3).run.accept(activity);
        assertEquals("https://open.spotify.com/artist/a1", LinksTest.clipboard());
    }

    @Test
    public void copiesAPlaylistsNameFromTheWebApi() throws Exception {
        String asked = LinksTest.ask(new ExtendedCopy().playlistActions("spotify:playlist:p1").get(0),
                LinksTest.activity(), "{\"name\":\"Road trip\"}");

        assertEquals("https://api.spotify.com/v1/playlists/p1?fields=name,images", asked);
        LinksTest.awaitClipboard("Road trip");
    }
}
