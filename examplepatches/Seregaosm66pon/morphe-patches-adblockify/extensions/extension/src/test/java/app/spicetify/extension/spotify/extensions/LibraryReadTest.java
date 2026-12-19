package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.ReadHarness.PLAYLIST_GET;
import static app.spicetify.extension.spotify.extensions.ReadHarness.page;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class LibraryReadTest {
    @Test
    public void eachToolPortsItsDesktopExtension() {
        assertEquals(ListPlaylistsWithSong.ID, Extensions.port(
                "huhridge/huh-spicetify-extensions/listPlaylistsWithSong/listPlaylistsWithSong.js"));
        assertEquals(PlaylistIntersection.ID, Extensions.port(
                "huhridge/huh-spicetify-extensions/playlistIntersection/playlistIntersection.js"));
        assertEquals(FindDuplicateTracks.ID,
                Extensions.port("veryboringhwl/spicetify-extensions/dist/findDupeTracks.mjs"));
        assertEquals(AllOfArtist.ID, Extensions.port("pl4neta/allOfArtist/allOfArtist.js"));
    }

    @Test
    public void stopEndsTheReadAndShowsNothingMore() throws Exception {
        ReadHarness harness = new ReadHarness();
        harness.run(new FindDuplicateTracks().playlistActions("spotify:playlist:p").get(0));
        PlayerBridgeTest.FakeRequest first = harness.request();
        Dialog progress = ShadowDialog.getLatestDialog();

        button(progress.getWindow().getDecorView(), "Stop").performClick();
        shadowOf(Looper.getMainLooper()).idle();

        RandomSongTest.awaitStatus(FindDuplicateTracks.ID, "Stopped");
        assertFalse(progress.isShowing());
        first.callback.onResponse(200, page(true, 2, "spotify:track:a", "spotify:track:a"));
        PlayerBridgeTest.awaitBridge();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals("nothing more was asked", 1, harness.router.requests.size());
        assertEquals("and no results", progress, ShadowDialog.getLatestDialog());
    }

    @Test
    public void aReadThatFailsSaysWhy() throws Exception {
        ReadHarness harness = new ReadHarness();
        harness.run(new FindDuplicateTracks().playlistActions("spotify:playlist:p").get(0));

        harness.request().callback.onResponse(500, new byte[0]);

        RandomSongTest.awaitToast("Find duplicates failed: status 500");
        assertFalse(ShadowDialog.getLatestDialog().isShowing());
        assertEquals(PLAYLIST_GET, harness.router.requests.get(0).uri);
    }

    @Test
    public void aLongResultsSheetMakesViewsOnlyForTheRowsOnScreenAndKeepsItsButtonThere() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        List<LibraryRead.Row> rows = new ArrayList<>();
        for (int i = 0; i < 10_000; i++) rows.add(new LibraryRead.Row("Song " + i, "Artist", sheet -> {}));

        LibraryRead.show(activity, "test_long", "Long", new LibraryRead.Found("10000 songs", rows));
        View window = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        window.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1500, View.MeasureSpec.AT_MOST));
        window.layout(0, 0, window.getMeasuredWidth(), window.getMeasuredHeight());

        ListView list = ReadHarness.list(window);
        assertTrue("rows on screen: " + list.getChildCount(), list.getChildCount() > 0 && list.getChildCount() < 100);
        Button close = button(window, "Close");
        android.graphics.Rect where = new android.graphics.Rect();
        close.getDrawingRect(where);
        ((ViewGroup) window).offsetDescendantRectToMyCoords(close, where);
        assertTrue("the button is on screen: " + where, close.getHeight() > 0 && where.bottom <= 1500);
    }

    @Test
    public void aLocalFilesNamesComeFromItsUri() {
        Catalog.Song song = Catalog.local("spotify:local:Some+Artist:An%3AAlbum:Title:61");

        assertEquals("Some Artist", song.artists.get(0));
        assertEquals("An:Album", song.album);
        assertEquals("Title", song.name);
        assertEquals(61_000, song.millis);
        assertEquals(null, Catalog.local("spotify:local:short"));
        assertEquals(null, Catalog.local("spotify:local:a:b:c:notanumber"));
    }

    private static Button button(View view, String label) {
        if (view instanceof Button && label.contentEquals(((Button) view).getText())) return (Button) view;
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                Button found = button(((ViewGroup) view).getChildAt(i), label);
                if (found != null) return found;
            }
        }
        return null;
    }
}
