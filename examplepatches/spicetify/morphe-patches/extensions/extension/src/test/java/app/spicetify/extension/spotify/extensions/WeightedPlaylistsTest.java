package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.awaitBridge;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class WeightedPlaylistsTest {
    private static final String SONG = "spotify:track:a";
    private static final long SEED = 42;

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();
    private final WeightedPlaylists port = new WeightedPlaylists();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
        Extensions.status(WeightedPlaylists.ID, "not run");
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, WeightedPlaylists.ID, false);
    }

    @Test
    public void eachNextSongIsDrawnInProportionToItsWeight() {
        Random random = new Random(SEED);
        int heavyFirst = 0;
        int middleSecond = 0;
        int heavyThenMiddle = 0;
        for (int i = 0; i < 20_000; i++) {
            List<String> songs = new ArrayList<>(Arrays.asList("light", "middle", "heavy"));
            WeightedPlaylists.order(songs, song -> song.equals("heavy") ? 5 : song.equals("middle") ? 2 : 1, random);
            if (songs.get(0).equals("heavy")) {
                heavyFirst++;
                heavyThenMiddle++;
                if (songs.get(1).equals("middle")) middleSecond++;
            }
        }
        assertEquals("5 of 8", 5.0 / 8, heavyFirst / 20_000.0, 0.02);
        assertEquals("2 of the 3 left", 2.0 / 3, (double) middleSecond / heavyThenMiddle, 0.02);
    }

    @Test
    public void everySongStaysInTheListOnceEach() {
        List<String> songs = new ArrayList<>(Arrays.asList("a", "b", "a", "c"));

        WeightedPlaylists.order(songs, song -> song.equals("b") ? 10 : 0.25, new Random(SEED));

        Collections.sort(songs);
        assertEquals(Arrays.asList("a", "a", "b", "c"), songs);
    }

    @Test
    public void aSongsMenuShowsItsWeightAndItsSheetSetsIt() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Port.Action weight = port.trackActions(SONG).get(0);
        assertEquals("Shuffle weight: 1x", weight.title);

        weight.run.accept(activity);
        tap(ShadowDialog.getLatestDialog(), "5x");

        assertEquals(5, WeightedPlaylists.weight(context, SONG), 0);
        assertEquals("Shuffle weight: 5x", port.trackActions(SONG).get(0).title);
        weight.run.accept(activity);
        tap(ShadowDialog.getLatestDialog(), "1x");
        assertFalse("1 is the default, so nothing is kept",
                context.getSharedPreferences("spicetify_extensions", Context.MODE_PRIVATE)
                        .contains("weighted_playlists:" + SONG));
    }

    @Test
    public void onlySongsGetAWeight() {
        assertTrue(port.trackActions("spotify:episode:e").isEmpty());
    }

    @Test
    public void weightedShuffleReadsThePlaylistAsShufflePlusDoesAndPlaysItByWeight() throws Exception {
        Extensions.setOn(context, WeightedPlaylists.ID, true);
        WeightedPlaylists.setWeight(context, "spotify:track:c", 10);
        WeightedPlaylists.setWeight(context, "spotify:track:a", 0.25f);
        String playlist = "spotify:playlist:p";
        List<String> songs = Arrays.asList("spotify:track:a", "spotify:track:b", "spotify:track:c");
        assertEquals("Weighted shuffle", port.playlistActions(playlist).get(0).title);

        WeightedPlaylists.shuffle(context, playlist, 0, new Random(SEED));

        FakeRequest get = router.next();
        assertArrayEquals(Esperanto.playlistGet(playlist, 0, 500), get.body);
        get.callback.onResponse(200, RandomSongTest.playlistPage(3, songs.toArray(new String[0])));
        List<String> expected = new ArrayList<>(songs);
        WeightedPlaylists.order(expected, song -> WeightedPlaylists.weight(context, song), new Random(SEED));
        FakeRequest play = router.next();
        assertArrayEquals(Esperanto.playOrder(playlist, expected), play.body);
        play.callback.onResponse(200, new byte[0]);
        RandomSongTest.awaitStatus(WeightedPlaylists.ID, "Shuffled 3 songs");
    }

    @Test
    public void offNothingShuffles() throws Exception {
        WeightedPlaylists.shuffle(context, "spotify:playlist:p", 0, new Random(SEED));

        awaitBridge();
        assertTrue(router.requests.isEmpty());
    }

    /** Taps the row of {@code sheet} that shows {@code text}. */
    private static void tap(Dialog sheet, String text) {
        View found = find(sheet.getWindow().getDecorView(), text);
        while (!found.hasOnClickListeners()) found = (View) found.getParent();
        found.performClick();
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static View find(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) return view;
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                View found = find(((ViewGroup) view).getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }
}
