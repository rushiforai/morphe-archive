package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.CEILING_SECONDS;
import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.awaitBridge;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class QueueTimeTest {
    private static final String GET_STATE = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/GetState";
    private static final String LOCAL = "spotify:local:Artist:Album:Title:100";

    private final Context context = RuntimeEnvironment.getApplication();
    private final FakeRouter router = new FakeRouter();
    private final CompletableFuture<String> line = new CompletableFuture<>();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, QueueTime.ID, false);
    }

    @Test
    public void addsTheRestOfTheSongAndTheQueueUpToWhereTheListEnds() throws Exception {
        QueueTime.timeLeft(line::complete);

        FakeRequest state = answer(PlayerStates.of("spotify:track:now").position(60_000)
                .next("spotify:track:a", 200_000).next(LOCAL, 0).next("spotify:delimiter", 0).next("spotify:track:z", 500_000));

        assertEquals("07:00 left, 2 songs after this one", line.get(CEILING_SECONDS, TimeUnit.SECONDS));
        assertEquals("SUB", state.action);
        assertArrayEquals(Esperanto.getState(QueueTime.MOST), state.body);
        awaitBridge();
        assertTrue("the one answer ends the subscription", state.cancelled);
    }

    @Test
    public void looksUpTheLengthsTheQueueDoesntGive() throws Exception {
        String a = "spotify:track:" + Esperanto.base62(RandomSongTest.gid(1));
        QueueTime.timeLeft(line::complete);
        answer(PlayerStates.of("spotify:track:now").position(60_000).next(a, 0).next("spotify:track:b", 0)
                .next("spotify:episode:e", 0));

        FakeRequest lookUp = router.next();
        assertEquals(ReadHarness.MULTIGET, lookUp.uri);
        assertArrayEquals(Catalog.multiget(Arrays.asList(a, "spotify:track:b")), lookUp.body);
        lookUp.callback.onResponse(200, ReadHarness.entities(ReadHarness.track(1, "A", 2, "B", "C", 100_000, null)));

        assertEquals("03:40 left, 3 songs after this one (not counting 2 of unknown length)",
                line.get(CEILING_SECONDS, TimeUnit.SECONDS));
    }

    @Test
    public void whereSpotifyHidesTheQueueItSaysWhy() throws Exception {
        QueueTime.timeLeft(line::complete);

        answer(PlayerStates.of("spotify:track:now").noQueueView("free_account").next("spotify:track:b", 0));

        assertEquals("Spotify doesn't allow seeing the queue now (free_account)", line.get(CEILING_SECONDS, TimeUnit.SECONDS));
        awaitBridge();
        assertEquals("and looks nothing up", 1, router.requests.size());
    }

    @Test
    public void withNothingLoadedItSaysSo() throws Exception {
        QueueTime.timeLeft(line::complete);

        router.next().callback.onResponse(200, new byte[0]);

        assertEquals("Nothing is playing", line.get(CEILING_SECONDS, TimeUnit.SECONDS));
    }

    @Test
    public void itsSheetShowsTheTimeLeft() throws Exception {
        Extensions.setOn(context, QueueTime.ID, true);
        LinearLayout rows = SpotifyStyle.column(Robolectric.buildActivity(Activity.class).setup().get());

        new QueueTime().settingsRows(rows, rows);
        answer(PlayerStates.of("spotify:track:now").position(60_000));
        awaitBridge();
        shadowOf(Looper.getMainLooper()).idle();

        List<String> texts = ReadHarness.texts(rows);
        assertTrue(texts.toString(), texts.contains("02:00 left, 0 songs after this one"));
    }

    private FakeRequest answer(PlayerStates state) throws Exception {
        FakeRequest request = router.next();
        assertEquals(GET_STATE, request.uri);
        request.callback.onResponse(200, state.bytes());
        return request;
    }
}
