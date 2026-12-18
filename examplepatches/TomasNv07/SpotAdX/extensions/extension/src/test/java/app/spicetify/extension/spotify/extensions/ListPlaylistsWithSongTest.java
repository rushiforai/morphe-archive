package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.ReadHarness.LIBRARY;
import static app.spicetify.extension.spotify.extensions.ReadHarness.PLAYLIST_GET;
import static app.spicetify.extension.spotify.extensions.ReadHarness.library;
import static app.spicetify.extension.spotify.extensions.ReadHarness.page;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Dialog;
import android.content.Intent;
import android.text.format.DateFormat;
import java.util.Arrays;
import java.util.Date;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class ListPlaylistsWithSongTest {
    private static final String SONG = ReadHarness.trackUri(1);

    @Test
    public void listsThePlaylistsTheUserCanAddToThatHoldTheSongAndATapOpensOne() throws Exception {
        ReadHarness harness = new ReadHarness();
        ListPlaylistsWithSong port = new ListPlaylistsWithSong();
        assertTrue("songs only", port.trackActions("spotify:episode:x").isEmpty());

        harness.run(port.trackActions(SONG).get(0));
        harness.answer(LIBRARY, library("spotify:playlist:mine", "Mine", "spotify:playlist:theirs", "Theirs",
                "spotify:playlist:broken", "Broken", "spotify:playlist:long", "Long"));
        PlayerBridgeTest.FakeRequest first = harness.answer(PLAYLIST_GET,
                page(true, 3, "spotify:track:a", SONG, SONG));
        assertArrayEquals(Esperanto.playlistContents("spotify:playlist:mine", 0, LibraryRead.PAGE), first.body);
        // Someone else's: its first page says so, and the rest of it isn't read.
        harness.answer(PLAYLIST_GET, page(false, 600, "spotify:track:a"));
        harness.request().callback.onResponse(500, new byte[0]);
        harness.answer(PLAYLIST_GET, page(true, 3, "spotify:track:a", "spotify:track:b"));
        PlayerBridgeTest.FakeRequest second = harness.answer(PLAYLIST_GET, page(true, 3, SONG));
        assertArrayEquals(Esperanto.playlistContents("spotify:playlist:long", 2, LibraryRead.PAGE), second.body);

        Dialog sheet = ReadHarness.results("Playlists with this song");
        assertTrue(ReadHarness.texts(sheet.getWindow().getDecorView())
                .contains("In 2 of the 2 playlists you can add to; 1 couldn't be read"));
        java.text.DateFormat date = DateFormat.getMediumDateFormat(harness.activity);
        assertEquals(Arrays.asList("Mine | #2, added " + date.format(new Date(1_000_000_001_000L)),
                "Long | #3, added " + date.format(new Date(1_000_000_000_000L))), ReadHarness.rows(sheet));

        ReadHarness.tap(sheet, 1);

        assertFalse(sheet.isShowing());
        Intent opened = shadowOf(harness.activity).getNextStartedActivity();
        assertEquals(Intent.ACTION_VIEW, opened.getAction());
        assertEquals("spotify:playlist:long", opened.getDataString());
        assertEquals("only Spotify may open it", harness.activity.getPackageName(), opened.getPackage());
    }
}
