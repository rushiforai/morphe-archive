package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.ReadHarness.GET_ENTITY;
import static app.spicetify.extension.spotify.extensions.ReadHarness.MULTIGET;
import static app.spicetify.extension.spotify.extensions.ReadHarness.PLAY;
import static app.spicetify.extension.spotify.extensions.ReadHarness.album;
import static app.spicetify.extension.spotify.extensions.ReadHarness.albumUri;
import static app.spicetify.extension.spotify.extensions.ReadHarness.artist;
import static app.spicetify.extension.spotify.extensions.ReadHarness.artistUri;
import static app.spicetify.extension.spotify.extensions.ReadHarness.entities;
import static app.spicetify.extension.spotify.extensions.ReadHarness.track;
import static app.spicetify.extension.spotify.extensions.ReadHarness.trackUri;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class AllOfArtistTest {
    private static final int ALBUM = 1;
    private static final int SINGLE = 2;
    private static final int BAND = 1;

    @Test
    public void playsEveryRecordingOfTheirsOnceOldestFirstFromItsFullestRelease() throws Exception {
        ReadHarness harness = new ReadHarness();
        String band = artistUri(BAND);
        harness.run(new AllOfArtist().artistActions(band).get(0));

        PlayerBridgeTest.FakeRequest read = harness.answer(GET_ENTITY, entities(artist(BAND, "Band",
                new int[] {10}, new int[] {11}, new int[] {12}, new int[] {13})));
        assertArrayEquals(Esperanto.getEntity(band), read.body);
        PlayerBridgeTest.FakeRequest releases = harness.answer(MULTIGET, entities(
                album(10, "First Album", ALBUM, 2001, 1, 101, 102),
                album(11, "Single", SINGLE, 2000, 6, 103),
                album(12, "Best Of", Catalog.COMPILATION, 2010, 1, 104, 105),
                album(13, "Various Hits", Catalog.COMPILATION, 1999, 1, 106, 107)));
        assertArrayEquals(Catalog.multiget(Arrays.asList(albumUri(10), albumUri(11), albumUri(12), albumUri(13))),
                releases.body);
        PlayerBridgeTest.FakeRequest tracks = harness.answer(MULTIGET, entities(
                track(106, "Not theirs", 9, "Someone", "Various Hits", 1000, "W"),
                track(107, "Hit", BAND, "Band", "Various Hits", 1000, "Z"),
                track(103, "Opener", BAND, "Band", "Single", 1000, "X"),
                track(101, "Opener", BAND, "Band", "First Album", 1000, "X"),
                track(102, "Closer", BAND, "Band", "First Album", 1000, "Y"),
                track(104, "Closer", BAND, "Band", "Best Of", 1000, "Y"),
                track(105, "Hit", BAND, "Band", "Best Of", 1000, "Z")));
        assertArrayEquals("looked up oldest release first", Catalog.multiget(uris(106, 107, 103, 101, 102, 104, 105)),
                tracks.body);

        // The single's copy gives way to the album's, and compilations never replace anything.
        PlayerBridgeTest.FakeRequest play = harness.answer(PLAY, new byte[0]);
        assertArrayEquals(Esperanto.playOrder(band, uris(107, 101, 102)), play.body);
        Dialog sheet = ReadHarness.results("All of Artist");
        assertTrue(ReadHarness.texts(sheet.getWindow().getDecorView()).contains("Playing 3 songs by Band, oldest first"));
        assertEquals(Arrays.asList("Hit | Band · Various Hits · 1999", "Opener | Band · First Album · 2001",
                "Closer | Band · First Album · 2001"), ReadHarness.rows(sheet));

        ReadHarness.tap(sheet, 1);

        PlayerBridgeTest.FakeRequest from = harness.answer(PLAY, new byte[0]);
        assertArrayEquals(Esperanto.playOrder(band, uris(101, 102)), from.body);
    }

    private static List<String> uris(int... gids) {
        String[] uris = new String[gids.length];
        for (int i = 0; i < gids.length; i++) uris[i] = trackUri(gids[i]);
        return Arrays.asList(uris);
    }
}
