package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.EsperantoTest.namedEntity;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.os.Looper;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class LuckyLpTest {
    private static final int ALBUM = 2;
    private static final int PLAYLIST = 4;
    private static final String PLAY = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/Play";

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        Extensions.status(LuckyLp.ID, "not run");
    }

    @Test
    public void theSheetsRowPlaysOneOfTheSavedAlbums() throws Exception {
        tapTheRow();
        answerLibrary(namedEntity("spotify:playlist:p", "P", null, PLAYLIST),
                namedEntity("spotify:album:blue", "Blue", null, ALBUM));

        FakeRequest play = router.next();
        assertEquals(PLAY, play.uri);
        assertArrayEquals(Esperanto.playContext("spotify:album:blue", null), play.body);
        play.callback.onResponse(200, new byte[0]);
        RandomSongTest.awaitToast("Playing Blue");
        RandomSongTest.awaitStatus(LuckyLp.ID, "Playing Blue");
    }

    @Test
    public void withNoSavedAlbumItSaysSoAndPlaysNothing() throws Exception {
        tapTheRow();

        answerLibrary(namedEntity("spotify:playlist:p", "P", null, PLAYLIST));

        RandomSongTest.awaitToast("You have no saved albums");
        assertEquals("only the library", 1, router.requests.size());
    }

    @Test
    public void aLibraryThatCantBeReadIsTold() throws Exception {
        tapTheRow();

        router.next().callback.onResponse(500, new byte[0]);

        RandomSongTest.awaitToast("Couldn't play an album: status 500");
    }

    /** Builds its sheet's rows and taps the one it shows while on. */
    private void tapTheRow() {
        LinearLayout rows = new LinearLayout(context);
        LinearLayout whileOn = new LinearLayout(context);
        Extensions.settingsRows(LuckyLp.ID, rows, whileOn);
        assertEquals("nothing outside the switch", 0, rows.getChildCount());
        whileOn.getChildAt(0).performClick();
    }

    /** Answers the library fetch, then runs the main looper, where the pick is made. */
    private void answerLibrary(Wire.Writer... entities) throws Exception {
        router.next().callback.onResponse(200, EsperantoTest.yourLibrary(false, entities));
        LibraryTest.awaitFetch();
        shadowOf(Looper.getMainLooper()).idle();
    }
}
