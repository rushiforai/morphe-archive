package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.ReadHarness.MULTIGET;
import static app.spicetify.extension.spotify.extensions.ReadHarness.PLAY;
import static app.spicetify.extension.spotify.extensions.ReadHarness.PLAYLIST_GET;
import static app.spicetify.extension.spotify.extensions.ReadHarness.entities;
import static app.spicetify.extension.spotify.extensions.ReadHarness.page;
import static app.spicetify.extension.spotify.extensions.ReadHarness.track;
import static app.spicetify.extension.spotify.extensions.ReadHarness.trackUri;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class FindDuplicateTracksTest {
    private final List<String> uris = new ArrayList<>();
    private final Map<String, Catalog.Song> songs = new HashMap<>();

    @Test
    public void eachSongLandsInTheFirstKindOfDuplicateThatFitsIt() throws Exception {
        song("a", "Song", "A", 200_000, "X");
        uris.add("a");
        song("b1", "Other", "A", 100_000, "Y");
        song("b2", "Other (Remix)", "B", 150_000, "Y");
        song("c1", "Again", "C", 100_000, null);
        song("c2", "again", "C", 200_000, null);
        song("d1", "Twin", "D", 100_000, null);
        song("d2", "Twin", "E", 103_000, null);
        song("e1", "Road - Live", "F", 150_000, null);
        song("e2", "Road", "G", 152_000, null);
        song("f1", "Midnight City", "H", 240_000, null);
        song("f2", "Midnight Citty", "H", 300_000, null);
        song("g1", "Wonderwall", "I", 258_000, null);
        song("g2", "Wonderwal", "J", 100_000, null);
        // Nothing alike: another artist and length, and a title of version words alone.
        song("h", "Completely different", "A", 200_000, null);
        song("i1", "Live", "K", 100_000, null);
        song("i2", "Remix", "K", 100_000, null);
        // Never looked up: only its URI is compared.
        uris.add("spotify:track:unknown");
        uris.add("spotify:track:unknown");

        List<String> found = new ArrayList<>();
        for (FindDuplicateTracks.Group group : FindDuplicateTracks.groups(uris, songs)) {
            found.add(group.kind + " " + group.places);
        }

        assertEquals(Arrays.asList("Same track [1, 2]", "Same track [18, 19]", "Same recording [3, 4]",
                "Same title and artist [5, 6]", "Same title and length [7, 8]", "Similar title and length [9, 10]",
                "Similar title, same artist [11, 12]", "Similar title [13, 14]"), found);
    }

    @Test
    public void aPlaylistsMenuListsItsDuplicatesAndATapPlaysOneThere() throws Exception {
        ReadHarness harness = new ReadHarness();
        harness.run(new FindDuplicateTracks().playlistActions("spotify:playlist:p").get(0));
        harness.answer(PLAYLIST_GET, page(true, 3, trackUri(1), trackUri(2), trackUri(3)));
        // Two lengths 4 s apart, sent as zigzag sint32.
        harness.answer(MULTIGET, entities(
                track(1, "Twin", 1, "One", "First", 100_000, null),
                track(2, "Twin", 2, "Two", "Second", 104_000, null),
                track(3, "Solo", 1, "One", "First", 100_000, null)));

        Dialog sheet = ReadHarness.results("Find duplicates");
        assertTrue(ReadHarness.texts(sheet.getWindow().getDecorView()).contains("1 set of duplicates in 3 songs"));
        assertEquals(Arrays.asList("Same title and length | 2 songs", "Twin | One · First · #1",
                "Twin | Two · Second · #2"), ReadHarness.rows(sheet));

        ReadHarness.tap(sheet, 2);

        PlayerBridgeTest.FakeRequest play = harness.answer(PLAY, new byte[0]);
        assertArrayEquals(Esperanto.playContext("spotify:playlist:p", trackUri(2)), play.body);
    }

    private void song(String uri, String name, String artist, long millis, String isrc) {
        Catalog.Song song = new Catalog.Song();
        song.uri = uri;
        song.name = name;
        song.artists.add(artist);
        song.millis = millis;
        song.isrc = isrc;
        songs.put(uri, song);
        uris.add(uri);
    }
}
