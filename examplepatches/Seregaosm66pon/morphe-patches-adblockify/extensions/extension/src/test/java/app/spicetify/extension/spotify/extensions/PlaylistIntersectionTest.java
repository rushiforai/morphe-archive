package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.ReadHarness.LIBRARY;
import static app.spicetify.extension.spotify.extensions.ReadHarness.MULTIGET;
import static app.spicetify.extension.spotify.extensions.ReadHarness.PLAY;
import static app.spicetify.extension.spotify.extensions.ReadHarness.PLAYLIST_GET;
import static app.spicetify.extension.spotify.extensions.ReadHarness.entities;
import static app.spicetify.extension.spotify.extensions.ReadHarness.library;
import static app.spicetify.extension.spotify.extensions.ReadHarness.page;
import static app.spicetify.extension.spotify.extensions.ReadHarness.track;
import static app.spicetify.extension.spotify.extensions.ReadHarness.trackUri;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import java.util.Arrays;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class PlaylistIntersectionTest {
    private static final String HERE = "spotify:playlist:here";

    @Test
    public void picksAnotherListAndShowsTheSongsBothHoldWhichPlayInThisOne() throws Exception {
        ReadHarness harness = new ReadHarness();
        harness.run(new PlaylistIntersection().playlistActions(HERE).get(0));
        harness.answer(LIBRARY, library(HERE, "Here", "spotify:playlist:there", "There"));

        Dialog picker = ReadHarness.results("Compare with a playlist");
        assertEquals("every list but this one", Arrays.asList("Liked Songs", "There"), ReadHarness.rows(picker));
        ReadHarness.tap(picker, 1);
        assertFalse(picker.isShowing());

        harness.answer(PLAYLIST_GET, page(true, 4, trackUri(1), trackUri(2), trackUri(3), "spotify:local:A:B:C:61"));
        PlayerBridgeTest.FakeRequest there = harness.answer(PLAYLIST_GET,
                page(null, 3, trackUri(3), "spotify:local:A:B:C:61", trackUri(1)));
        assertArrayEquals(Esperanto.playlistContents("spotify:playlist:there", 0, LibraryRead.PAGE), there.body);
        PlayerBridgeTest.FakeRequest lookup = harness.answer(MULTIGET, entities(
                track(3, "Three", 7, "Seven", "Album", 1000, null),
                track(1, "One", 7, "Seven", "Album", 1000, null)));
        assertArrayEquals("only the shared tracks; a local file names itself",
                Catalog.multiget(Arrays.asList(trackUri(1), trackUri(3))), lookup.body);

        Dialog sheet = ReadHarness.results("Songs in common");
        assertTrue(ReadHarness.texts(sheet.getWindow().getDecorView()).contains("3 songs are also in There"));
        assertEquals(Arrays.asList("One | Seven · #1 here, #3 there", "Three | Seven · #3 here, #1 there",
                "C | A · #4 here, #2 there"), ReadHarness.rows(sheet));

        ReadHarness.tap(sheet, 1);

        PlayerBridgeTest.FakeRequest play = harness.answer(PLAY, new byte[0]);
        assertArrayEquals(Esperanto.playContext(HERE, trackUri(3)), play.body);
        assertTrue("the sheet stays for another", sheet.isShowing());
    }

    @Test
    public void fromLikedSongsItOffersOnlyThePlaylists() throws Exception {
        ReadHarness harness = new ReadHarness();
        harness.run(new PlaylistIntersection().playlistActions(Esperanto.LIKED_SONGS).get(0));
        harness.answer(LIBRARY, library(HERE, "Here"));

        assertEquals(Arrays.asList("Here"), ReadHarness.rows(ReadHarness.results("Compare with a playlist")));
    }
}
